// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.effect.LineShocks;
import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.SaintAlfonzo.creativecommon.effect.WireHold;
import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.common.items.HammerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Electrified rows and pylons at work: hammering a connector builds or frees a row, live ones shock what touches them,
 * pylons feed the rows on their faces and the connectors on their sides. {@link RowData} stores them.
 */
public final class Rows {

	/** Worn in a Curios slot: mining and using live blocks is safe. */
	private static final TagKey<Item> GLOVES = item("faraday_gloves");
	/**
	 * Chestplates that give the gloves' safe hands: the Faraday chestplate, which has the gloves in it
	 * (#creativecommon:faraday_chestplate), and the Dragon Loot chestplates (R110). Filled by conductive_tags.js.
	 */
	private static final TagKey<Item> GLOVED_CHEST =
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeEngineering.MODID, "gloved_chest"));
	/** Held items that never start an item hold on a live block (R89). */
	private static final TagKey<Item> INSULATED =
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeEngineering.MODID, "insulated"));

	/** How a hand reaches a block (R97): mining it, using it, or placing a block against it. */
	enum Reach { MINE, USE, PLACE }

	/**
	 * The right-click on a block running now ({@code mixin/ServerPlayerGameModeRowUseMixin}): who, where, which face, and
	 * whether a placement against it was already handled. Server thread.
	 */
	private static ServerPlayer usePlayer;
	private static BlockPos usePos;
	private static Direction useFace;
	private static boolean useDone;

	/** Players held by the item they swung at a live block, and that block (R89). Server thread. */
	private static final Map<ServerPlayer, BlockPos> ITEM_HELD = new WeakHashMap<>();

	private static final int CONTACT_TICKS = 4;
	private static final int SYNC_TICKS = 20;
	private static final int SCAN_TICKS = 40;

	private Rows() {}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativecommon", name));
	}

	// ---------------------------------------------------------------- power

	static int poweredEnds(Level level, Row row) {
		return (powered(level, row, row.startEnd(), row.dir()) ? 1 : 0)
				+ (powered(level, row, row.farEnd(), row.dir().getOpposite()) ? 1 : 0);
	}

	private static boolean powered(Level level, Row row, BlockPos end, Direction on) {
		if (!row.pylon() && level.getBlockState(end).getBlock() instanceof PylonBlock) {
			Row pylon = PylonBlock.find(level, end);
			return pylon != null && poweredEnds(level, pylon) > 0;
		}
		return WirePower.tier(level, end, on) == row.tier() && WirePower.available(level, end);
	}

	/** The live, dead and cut parts of a row from its baked makeup and its powered ends (R102). */
	static RowRules.Flow flow(ServerLevel level, Row row) {
		return RowRules.flow(RowData.get(level).makeup(level, row),
				powered(level, row, row.startEnd(), row.dir()), powered(level, row, row.farEnd(), row.dir().getOpposite()));
	}

	/** Index of {@code pos} in {@code row}, or -1 when it is not one of its blocks. */
	static int index(Row row, BlockPos pos) {
		Direction.Axis axis = row.dir().getAxis();
		int i = axis.choose(pos.getX() - row.first().getX(), pos.getY() - row.first().getY(), pos.getZ() - row.first().getZ());
		return i >= 0 && i < row.length() && row.at(i).equals(pos) ? i : -1;
	}

	/**
	 * Read-only live query: the tier of a row or pylon whose block at {@code pos} is live, 0 when none is (dead, cut, or no
	 * row). Touches nothing and shocks nothing. Server side.
	 */
	static int liveTier(ServerLevel level, BlockPos pos) {
		RowData data = RowData.get(level);
		if (data.idle()) return 0;
		int tier = 0;
		for (Row row : data.through(pos)) {
			int i = index(row, pos);
			if (i >= 0 && row.tier() > tier && flow(level, row).part(i) == RowRules.Part.LIVE) tier = row.tier();
		}
		return tier;
	}

	/**
	 * The shock a player line takes from the live row or pylon block at {@code pos} ({@link #liveTier}'s row, R114): the
	 * damage of a side touch, scaled by the energy its sources can deliver, and the drain of a touch that lands (R95).
	 * Read when the shock lands.
	 */
	static LineShocks.Discharge lineDischarge(ServerLevel level, BlockPos pos) {
		return new LineShocks.Discharge() {
			private Row row;
			private Map<ConnectionPoint, WirePower.Source> sources;

			private boolean read() {
				row = null;
				sources = null;
				RowData data = RowData.get(level);
				if (data.idle()) return false;
				for (Row at : data.through(pos)) {
					int i = index(at, pos);
					if (i < 0 || row != null && at.tier() <= row.tier()) continue;
					RowRules.Flow flow = flow(level, at);
					if (flow.part(i) != RowRules.Part.LIVE) continue;
					row = at;
					sources = sources(level, at, flow, i);
				}
				return row != null;
			}

			@Override
			public float damage(LivingEntity target) {
				if (!read()) return 0;
				return (float) RowRules.damage(ElectrifiedConfig.damage(row.tier()), WirePower.delivered(sources.values()),
						WirePower.transferRate(row.tier()));
			}

			@Override
			public void drain() {
				if (sources != null) WirePower.drain(sources.values(), 1);
			}
		};
	}

	/** The sources that power block {@code i} of a row: those wired to the ends that reach it, through the pylon for an end at one. */
	private static Map<ConnectionPoint, WirePower.Source> sources(Level level, Row row, RowRules.Flow flow, int i) {
		Map<ConnectionPoint, WirePower.Source> found = new HashMap<>();
		if (flow.fromStart(i)) sources(level, row, row.startEnd(), row.dir(), found);
		if (flow.fromFar(i)) sources(level, row, row.farEnd(), row.dir().getOpposite(), found);
		return found;
	}

	private static void sources(Level level, Row row, Map<ConnectionPoint, WirePower.Source> into) {
		sources(level, row, row.startEnd(), row.dir(), into);
		sources(level, row, row.farEnd(), row.dir().getOpposite(), into);
	}

	private static void sources(Level level, Row row, BlockPos end, Direction on, Map<ConnectionPoint, WirePower.Source> into) {
		if (!row.pylon() && level.getBlockState(end).getBlock() instanceof PylonBlock) {
			Row pylon = PylonBlock.find(level, end);
			if (pylon != null) sources(level, pylon, into);
		} else if (WirePower.tier(level, end, on) == row.tier()) {
			WirePower.sources(level, end, into);
		}
	}

	// ---------------------------------------------------------------- ticks

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		// END: Immersive Engineering moves energy at START, so its sources are filled again by now
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		RowData data = RowData.get(level);
		if (!ITEM_HELD.isEmpty() && level.getGameTime() % CONTACT_TICKS == 0) itemHolds(level, data);
		if (data.idle()) return;
		data.rebuildPylons(level);
		long time = level.getGameTime();
		if (time % SCAN_TICKS == 0) scanPylons(level, data);
		for (Row row : List.copyOf(data.rows())) {
			if (!level.isPositionEntityTicking(row.first()) || !level.isPositionEntityTicking(row.at(row.length() - 1))) continue;
			if (row.pylon()) feedTaps(level, row);
			if (time % CONTACT_TICKS == 0) contact(level, row);
		}
		Set<BlockPos> moved = data.takeChangedEnds();
		if (!moved.isEmpty()) {
			// players learn the embedded ends before Immersive Engineering resends the wires that meet them
			RowSync.refresh(level, data);
			Embeds.moveWires(level, moved);
		} else if (time % SYNC_TICKS == 0) {
			RowSync.refresh(level, data);
		}
	}

	private static void scanPylons(ServerLevel level, RowData data) {
		for (Row pylon : List.copyOf(data.rows())) {
			if (!pylon.pylon() || !level.isLoaded(pylon.first())) continue;
			for (int i = 0; i < pylon.length(); i++) {
				BlockState state = level.getBlockState(pylon.at(i));
				if (!(state.getBlock() instanceof PylonBlock)) break;
				for (Direction side : PylonBlock.sides(state)) {
					if (!PylonBlock.open(state, side)) continue;
					Row row = RowData.find(level, pylon.at(i).relative(side), side, pylon.tier());
					// a connector hammered free of its pylon row stays free (R80)
					if (row != null && !data.freed(row.startEnd()) && !data.freed(row.farEnd())) data.add(level, row);
				}
			}
		}
	}

	/** Energy from the connectors on a pylon's two axis ends to the ones on its faces, without loss inside the pylon (R69). */
	private static void feedTaps(ServerLevel level, Row pylon) {
		List<IEnergyStorage> taps = null;
		for (int i = 0; i < pylon.length(); i++) {
			for (Direction side : Direction.values()) {
				if (side.getAxis() == pylon.dir().getAxis()) continue;
				BlockPos at = pylon.at(i).relative(side);
				if (WirePower.tier(level, at, side.getOpposite()) != pylon.tier()) continue;
				IEnergyStorage tap = energy(level, at, side.getOpposite());
				if (tap == null) continue;
				if (taps == null) taps = new ArrayList<>();
				taps.add(tap);
			}
		}
		if (taps == null) return;
		for (Direction facing : new Direction[] {pylon.dir(), pylon.dir().getOpposite()}) {
			BlockPos at = facing == pylon.dir() ? pylon.startEnd() : pylon.farEnd();
			IEnergyStorage input = WirePower.tier(level, at, facing) == pylon.tier() ? energy(level, at, facing) : null;
			if (input == null) continue;
			int left = input.extractEnergy(Integer.MAX_VALUE, true);
			int given = 0;
			for (IEnergyStorage tap : taps) given += tap.receiveEnergy(left - given, false);
			if (given > 0) input.extractEnergy(given, false);
		}
	}

	private static IEnergyStorage energy(Level level, BlockPos pos, Direction side) {
		BlockEntity entity = level.getBlockEntity(pos);
		return entity == null ? null : entity.getCapability(ForgeCapabilities.ENERGY, side).orElse(null);
	}

	// ---------------------------------------------------------------- touch

	private static void contact(ServerLevel level, Row row) {
		List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, row.box().inflate(0.05).expandTowards(0, 0.5, 0), Rows::canShock);
		if (near.isEmpty()) return;
		RowRules.Flow flow = flow(level, row);
		if (!flow.anyLive()) return;
		for (LivingEntity entity : near) touch(level, row, entity, flow);
	}

	static boolean canShock(LivingEntity entity) {
		return entity.isAlive() && !entity.isSpectator() && !(entity instanceof Player player && player.getAbilities().invulnerable)
				&& !Shocked.fullFaraday(entity);
	}

	/** The first live row block {@code entity} touches shocks it; its top needs both ends feeding it. */
	private static void touch(ServerLevel level, Row row, LivingEntity entity, RowRules.Flow flow) {
		AABB body = entity.getBoundingBox().inflate(0.03);
		for (int i = 0; i < row.length(); i++) {
			if (flow.part(i) != RowRules.Part.LIVE) continue;
			BlockPos pos = row.at(i);
			BlockState state = level.getBlockState(pos);
			for (AABB part : state.getCollisionShape(level, pos).toAabbs()) {
				AABB box = part.move(pos);
				if (!box.intersects(body)) continue;
				if (entity.getY() >= box.maxY - 0.01) {
					// the top of a sideways pylon is one of its faces, and can be covered
					if (RowRules.topShocks(flow.part(i), flow.feeds(i)) && !(state.getBlock() instanceof PylonBlock && PylonBlock.covered(state, Direction.UP))) {
						stand(level, row, entity, sources(level, row, flow, i));
					}
				} else if (!covered(state, box, entity)) {
					side(level, row, entity, box, sources(level, row, flow, i));
				}
				return;
			}
		}
	}

	/** True when the touched face of a pylon is covered with rubber. */
	private static boolean covered(BlockState state, AABB box, LivingEntity entity) {
		if (!(state.getBlock() instanceof PylonBlock)) return false;
		Direction.Axis axis = state.getValue(PylonBlock.AXIS);
		double x = entity.getX() - box.getCenter().x, y = entity.getY(0.5) - box.getCenter().y, z = entity.getZ() - box.getCenter().z;
		// the nearest face around the axis
		Direction side = Direction.getNearest(axis == Direction.Axis.X ? 0 : x, axis == Direction.Axis.Y ? 0 : y, axis == Direction.Axis.Z ? 0 : z);
		return PylonBlock.covered(state, side);
	}

	/** On top: Shocked, renewed once a second. */
	private static void stand(ServerLevel level, Row row, LivingEntity entity, Map<ConnectionPoint, WirePower.Source> sources) {
		if (Shocked.immune(entity)) return;
		var effect = entity.getEffect(Shocked.EFFECT.get());
		int ticks = ElectrifiedConfig.SHOCK_SECONDS.get() * 20;
		if (effect != null && (effect.getAmplifier() + 1 > row.tier() || effect.getAmplifier() + 1 == row.tier() && effect.getDuration() > ticks - 20)) return;
		if (sources.isEmpty()) return;
		if (!Shocked.shock(entity, row.tier(), ticks)) return;
		sparks(level, entity.getX(), entity.getY(), entity.getZ());
		WirePower.drain(sources.values(), 1);
	}

	/**
	 * From a side or below: damage and a push away from the touched face. As Immersive Engineering's live wires
	 * (WireDamageHandler): the damage scales with the energy the sources can deliver, up to the wire's transfer rate, and a
	 * shock that lands takes what the sources hold, and the push is a tenth of the damage, up to 12 (R88). A held entity
	 * is not pushed.
	 */
	private static void side(ServerLevel level, Row row, LivingEntity entity, AABB box, Map<ConnectionPoint, WirePower.Source> sources) {
		if (Shocked.immune(entity)) return;
		float damage = (float) RowRules.damage(ElectrifiedConfig.damage(row.tier()), WirePower.delivered(sources.values()),
				WirePower.transferRate(row.tier()));
		if (damage <= 0 || !entity.hurt(source(), damage)) return;
		double x = Mth.clamp(entity.getX(), box.minX, box.maxX), z = Mth.clamp(entity.getZ(), box.minZ, box.maxZ);
		if (!WireHold.held(entity)) Shocked.push(entity, x, z, RowRules.push(damage));
		sparks(level, x, Mth.clamp(entity.getY(0.5), box.minY, box.maxY), z);
		// as Immersive Engineering: the shock takes what the connected network's sources hold (R95)
		WirePower.drain(sources.values(), 1);
	}

	/**
	 * The shock of a live row or pylon: its own death message, "was electrocuted" (R112), electric (damage tag
	 * creativecommon:electric) and through armor as Immersive Engineering's wire shock, without the Shocked its wires give.
	 */
	private static DamageSource source() {
		return new DamageSource("creativeengineering.electrocuted").bypassArmor();
	}

	private static void sparks(ServerLevel level, double x, double y, double z) {
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 8, 0.2, 0.2, 0.2, 0.1);
	}

	// ---------------------------------------------------------------- players

	@SubscribeEvent
	public static void onMine(PlayerInteractEvent.LeftClickBlock event) {
		handTouch(event.getEntity(), event.getPos(), event.getFace(), Reach.MINE);
	}

	/**
	 * A right-click on a block starts on the server ({@code ServerPlayerGameMode.useItemOn}). Only what then reaches the
	 * block counts as touching it (R97): a placement against it ({@link #onPlace}) or a use that the block or the item on
	 * it took ({@link #useEnd}); an item used only in the air (a bow or trident drawn while aiming at it) does not.
	 */
	public static void useStart(ServerPlayer player, BlockHitResult hit) {
		usePlayer = player;
		usePos = hit.getBlockPos();
		useFace = hit.getDirection();
		useDone = false;
	}

	/** The right-click of {@link #useStart} ended with {@code result}: a use the block or the item took touches the block. */
	public static void useEnd(ServerPlayer player, InteractionResult result) {
		if (player != usePlayer) return;
		boolean done = useDone;
		BlockPos pos = usePos;
		Direction face = useFace;
		usePlayer = null;
		if (!done && result != null && result.consumesAction()) handTouch(player, pos, face, Reach.USE);
	}

	/** A block placed against a live part of a row or pylon is refused, and the player shocked just before (R97). */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onPlace(BlockEvent.EntityPlaceEvent event) {
		if (usePlayer == null || useDone || event.getEntity() != usePlayer) return;
		useDone = true;
		if (handTouch(usePlayer, usePos, useFace, Reach.PLACE)) event.setCanceled(true);
	}

	/**
	 * A hand reaching a block (R97): mining it, from a click or from the attack button held on it ({@link RowSync}, R74),
	 * using it or placing a block against it; a right-click needs the clicked face live (the top needs both ends
	 * powered). An item that is not insulated in either hand rolls for the hold of a live wire of the row's tier (R89,
	 * R96); empty hands only shock. True when the block was live there and the hands not protected (a placement is then
	 * refused).
	 */
	static boolean handTouch(Player player, BlockPos pos, Direction face, Reach reach) {
		if (!(player.level instanceof ServerLevel level) || !canShock(player)) return false;
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof PylonBlock && face != null && PylonBlock.covered(state, face)) return false;
		RowData data = RowData.get(level);
		if (data.idle()) return false;
		for (Row row : data.through(pos)) {
			int i = index(row, pos);
			if (i < 0) continue;
			RowRules.Flow flow = flow(level, row);
			if (!RowRules.handShocks(reach != Reach.MINE, face == Direction.UP, flow.part(i), flow.feeds(i))) continue;
			if (safeHands(player)) return false;
			AABB box = new AABB(pos);
			if (player instanceof ServerPlayer server && (bare(player.getItemInHand(InteractionHand.MAIN_HAND))
					|| bare(player.getItemInHand(InteractionHand.OFF_HAND)))) {
				double x = Mth.clamp(player.getX(), box.minX, box.maxX), z = Mth.clamp(player.getZ(), box.minZ, box.maxZ);
				if (WireHold.contact(player, row.tier(), x, z)) {
					ITEM_HELD.put(server, pos.immutable());
					RowSync.sendItemHeld(server, true);
				}
			}
			side(level, row, player, box, sources(level, row, flow, i));
			return true;
		}
		return false;
	}

	/** An item that conducts: held, and not tagged insulated (R89). */
	private static boolean bare(ItemStack stack) {
		return !stack.isEmpty() && !stack.is(INSULATED);
	}

	/**
	 * Item holds in {@code level}: one that ended is told to its player; one whose block is still live stays (the button
	 * need not stay down).
	 */
	private static void itemHolds(ServerLevel level, RowData data) {
		var it = ITEM_HELD.entrySet().iterator();
		while (it.hasNext()) {
			var entry = it.next();
			ServerPlayer player = entry.getKey();
			if (player.isRemoved()) {
				it.remove();
				continue;
			}
			if (player.level != level) continue;
			if (!WireHold.held(player)) {
				it.remove();
				RowSync.sendItemHeld(player, false);
				continue;
			}
			if (data.idle()) continue;
			if (liveTier(level, entry.getValue()) > 0) WireHold.keepAlive(player);
		}
	}

	static boolean safeHands(LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.CHEST).is(GLOVED_CHEST)
				|| ModList.get().isLoaded("curios") && CuriosApi.getCuriosHelper().findFirstCurio(entity, s -> s.is(GLOVES)).isPresent();
	}

	/** The Engineer's Hammer on a connector: embeds it and the one at the other end, or frees both. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onHammer(PlayerInteractEvent.RightClickBlock event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getItemStack().getItem() instanceof HammerItem)) return;
		BlockPos pos = event.getPos();
		RowData data = RowData.get(level);
		List<Row> old = data.endingAt(pos);
		if (!old.isEmpty()) {
			old.forEach(data::remove);
			// a row to a pylon stays free: the pylon scan skips it until this connector is hammered again (R80)
			if (old.stream().anyMatch(r -> pylonEnd(level, r))) data.setFreed(pos, true);
			done(event, level, pos, "freed");
			return;
		}
		boolean wasFreed = data.freed(pos);
		data.setFreed(pos, false);
		for (Direction on : Direction.values()) {
			int tier = WirePower.tier(level, pos, on);
			if (tier == 0) continue;
			BlockPos start = pos.relative(on);
			Row row = RowData.find(level, start, on, tier);
			// One full block between two connectors is Immersive Engineering's Feedthrough (R76)
			if (row == null || row.length() == 1 && !pylonEnd(level, row) && level.getBlockState(start).isCollisionShapeFullBlock(level, start)) {
				if (wasFreed) done(event, level, pos, "unfreed");
				return;
			}
			data.add(level, row);
			done(event, level, pos, "embedded");
			return;
		}
	}

	private static boolean pylonEnd(Level level, Row row) {
		return level.getBlockState(row.startEnd()).getBlock() instanceof PylonBlock
				|| level.getBlockState(row.farEnd()).getBlock() instanceof PylonBlock;
	}

	private static void done(PlayerInteractEvent.RightClickBlock event, ServerLevel level, BlockPos pos, String what) {
		level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4F, 1.6F);
		event.getEntity().displayClientMessage(Component.translatable("message." + CreativeEngineering.MODID + ".row_" + what), true);
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
	}
}
