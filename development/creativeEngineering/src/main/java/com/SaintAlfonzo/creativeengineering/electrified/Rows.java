// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.List;

import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import blusunrize.immersiveengineering.common.items.HammerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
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
	/** The chestplate, which has the gloves in it. */
	private static final TagKey<Item> GLOVED_CHEST = item("faraday_chestplate");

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
		return WirePower.tier(level, end, on) == row.tier() && WirePower.available(level, end) > 0;
	}

	static RowRules.Circuit circuit(Level level, Row row, int poweredEnds) {
		boolean closed = true;
		if (!row.pylon()) {
			for (int i = 0; closed && i < row.length(); i++) closed = Conductors.closed(level.getBlockState(row.at(i)));
		}
		return RowRules.circuit(closed, poweredEnds);
	}

	private static void drain(Level level, Row row) {
		drain(level, row, row.startEnd(), row.dir());
		drain(level, row, row.farEnd(), row.dir().getOpposite());
	}

	private static void drain(Level level, Row row, BlockPos end, Direction on) {
		if (!row.pylon() && level.getBlockState(end).getBlock() instanceof PylonBlock) {
			Row pylon = PylonBlock.find(level, end);
			if (pylon != null) drain(level, pylon);
		} else if (powered(level, row, end, on)) {
			WirePower.drain(level, end, ElectrifiedConfig.energy(row.tier()));
		}
	}

	// ---------------------------------------------------------------- ticks

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		// END: Immersive Engineering moves energy at START, so its sources are filled again by now
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		RowData data = RowData.get(level);
		if (data.idle()) return;
		data.rebuildPylons(level);
		long time = level.getGameTime();
		if (time % SCAN_TICKS == 0) scanPylons(level, data);
		List<Row> rows = new ArrayList<>(data.rows());
		for (Row row : rows) {
			if (!level.isPositionEntityTicking(row.first()) || !level.isPositionEntityTicking(row.at(row.length() - 1))) continue;
			if (row.pylon()) feedTaps(level, row);
			if (time % CONTACT_TICKS == 0) contact(level, row);
		}
		if (time % SYNC_TICKS == 0) RowSync.refresh(level, rows);
	}

	private static void scanPylons(ServerLevel level, RowData data) {
		for (Row pylon : List.copyOf(data.rows())) {
			if (!pylon.pylon() || !level.isLoaded(pylon.first())) continue;
			for (int i = 0; i < pylon.length(); i++) {
				BlockState state = level.getBlockState(pylon.at(i));
				if (!(state.getBlock() instanceof PylonBlock)) break;
				for (Direction side : Direction.Plane.HORIZONTAL) {
					if (!PylonBlock.open(state, side)) continue;
					Row row = RowData.find(level, pylon.at(i).relative(side), side, pylon.tier());
					if (row != null) data.add(row);
				}
			}
		}
	}

	/** Energy from the connectors on a pylon's top and bottom to the ones on its sides. */
	private static void feedTaps(ServerLevel level, Row pylon) {
		List<IEnergyStorage> taps = null;
		for (int i = 0; i < pylon.length(); i++) {
			for (Direction side : Direction.Plane.HORIZONTAL) {
				BlockPos at = pylon.at(i).relative(side);
				if (WirePower.tier(level, at, side.getOpposite()) != pylon.tier()) continue;
				IEnergyStorage tap = energy(level, at, side.getOpposite());
				if (tap == null) continue;
				if (taps == null) taps = new ArrayList<>();
				taps.add(tap);
			}
		}
		if (taps == null) return;
		double keep = 1 - RowRules.pylonLoss(WirePower.lossPer16(pylon.tier()), pylon.length());
		for (Direction end : new Direction[] {Direction.DOWN, Direction.UP}) {
			BlockPos at = end == Direction.DOWN ? pylon.startEnd() : pylon.farEnd();
			IEnergyStorage input = WirePower.tier(level, at, end.getOpposite()) == pylon.tier() ? energy(level, at, end.getOpposite()) : null;
			if (input == null) continue;
			int left = (int) (input.extractEnergy(Integer.MAX_VALUE, true) * keep);
			int given = 0;
			for (IEnergyStorage tap : taps) given += tap.receiveEnergy(left - given, false);
			if (given > 0) input.extractEnergy(Mth.ceil(given / keep), false);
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
		int ends = poweredEnds(level, row);
		RowRules.Circuit circuit = circuit(level, row, ends);
		if (circuit != RowRules.Circuit.LIVE) return;
		for (LivingEntity entity : near) touch(level, row, entity, RowRules.topShocks(circuit, ends));
	}

	private static boolean canShock(LivingEntity entity) {
		return entity.isAlive() && !entity.isSpectator() && !(entity instanceof Player player && player.getAbilities().invulnerable)
				&& !Shocked.fullFaraday(entity);
	}

	private static void touch(ServerLevel level, Row row, LivingEntity entity, boolean topLive) {
		AABB body = entity.getBoundingBox().inflate(0.03);
		for (int i = 0; i < row.length(); i++) {
			BlockPos pos = row.at(i);
			BlockState state = level.getBlockState(pos);
			for (AABB part : state.getCollisionShape(level, pos).toAabbs()) {
				AABB box = part.move(pos);
				if (!box.intersects(body)) continue;
				if (entity.getY() >= box.maxY - 0.01) {
					if (topLive) stand(level, row, entity);
				} else if (!covered(state, box, entity)) {
					side(level, row, entity, box);
				}
				return;
			}
		}
	}

	/** True when the touched face of a pylon is covered with rubber. */
	private static boolean covered(BlockState state, AABB box, LivingEntity entity) {
		if (!(state.getBlock() instanceof PylonBlock)) return false;
		Direction side = Direction.getNearest(entity.getX() - box.getCenter().x, 0, entity.getZ() - box.getCenter().z);
		return side.getAxis().isHorizontal() && !PylonBlock.open(state, side);
	}

	/** On top: Shocked, renewed once a second. */
	private static void stand(ServerLevel level, Row row, LivingEntity entity) {
		var effect = entity.getEffect(Shocked.EFFECT.get());
		int ticks = ElectrifiedConfig.SHOCK_SECONDS.get() * 20;
		if (effect != null && (effect.getAmplifier() + 1 > row.tier() || effect.getAmplifier() + 1 == row.tier() && effect.getDuration() > ticks - 20)) return;
		if (!Shocked.shock(entity, row.tier(), ticks)) return;
		sparks(level, entity.getX(), entity.getY(), entity.getZ());
		drain(level, row);
	}

	/** From a side or below: damage and a push away from the touched face. */
	private static void side(ServerLevel level, Row row, LivingEntity entity, AABB box) {
		if (!entity.hurt(source(), (float) ElectrifiedConfig.damage(row.tier()))) return;
		double x = Mth.clamp(entity.getX(), box.minX, box.maxX), z = Mth.clamp(entity.getZ(), box.minZ, box.maxZ);
		Shocked.push(entity, x, z, ElectrifiedConfig.PUSH.get());
		sparks(level, x, Mth.clamp(entity.getY(0.5), box.minY, box.maxY), z);
		drain(level, row);
	}

	/** Immersive Engineering's wire shock (its death message and damage tag), without the Shocked its wires give. */
	private static DamageSource source() {
		return new DamageSource("ieWireShock").bypassArmor();
	}

	private static void sparks(ServerLevel level, double x, double y, double z) {
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 8, 0.2, 0.2, 0.2, 0.1);
	}

	// ---------------------------------------------------------------- players

	@SubscribeEvent
	public static void onMine(PlayerInteractEvent.LeftClickBlock event) {
		handTouch(event.getEntity(), event.getPos(), event.getFace());
	}

	@SubscribeEvent
	public static void onUse(PlayerInteractEvent.RightClickBlock event) {
		handTouch(event.getEntity(), event.getPos(), event.getFace());
	}

	private static void handTouch(Player player, BlockPos pos, Direction face) {
		if (!(player.level instanceof ServerLevel level) || !canShock(player)) return;
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof PylonBlock && face != null && face.getAxis().isHorizontal() && !PylonBlock.open(state, face)) return;
		RowData data = RowData.get(level);
		if (data.idle()) return;
		for (Row row : data.through(pos)) {
			if (circuit(level, row, poweredEnds(level, row)) != RowRules.Circuit.LIVE) continue;
			if (!safeHands(player)) side(level, row, player, new AABB(pos));
			return;
		}
	}

	private static boolean safeHands(LivingEntity entity) {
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
			// a row that meets a pylon is not hammered: the pylon finds it
			List<Row> hammered = old.stream().filter(r -> !pylonEnd(level, r)).toList();
			hammered.forEach(data::remove);
			if (!hammered.isEmpty()) done(event, level, pos, "freed");
			return;
		}
		for (Direction on : Direction.values()) {
			int tier = WirePower.tier(level, pos, on);
			if (tier == 0) continue;
			BlockPos start = pos.relative(on);
			Row row = RowData.find(level, start, on, tier);
			// One full block between two connectors is Immersive Engineering's Feedthrough
			if (row == null || row.length() == 1 && level.getBlockState(start).isCollisionShapeFullBlock(level, start)) return;
			data.add(row);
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
