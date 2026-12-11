// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.compat.AlexsLines;
import com.mojang.logging.LogUtils;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Player lines touching live power (TODO electrified-blocks #8, plan_shocked_electrified.md R98 to R101, R103, R105,
 * R108; SE-31 breakdown in plan_shocked_electrified_decisions.md). A fishing rod or feather on a stick line, a bolt from
 * a crossbow with Allurement's Reeling, Alex's Mobs' squid grapple and vine lasso, and a lead a player holds are
 * tracked lines: one is added when its end joins the level (or a mob is leashed to a player,
 * {@code mixin/MobLeashLineMixin}) and dropped once it is no longer used; nothing searches for them.
 * <p>
 * Every 4 ticks (staggered by the end's id) a line is a straight segment from the holder's hand to its end. The check
 * runs only while either end is in a 16 x 16 x 16 section that may hold live power (each {@link Source} keeps that per
 * section), then walks the whole segment block by block ({@link LineRules#walk}) and asks every source for a live touch.
 * A lead is checked again only once either end moved a block. A squid grapple is tracked only when its launch has live
 * power within two chunks.
 * <p>
 * A touch acts by {@link LineRules#effect}: LV pulls the line end onto the power line, stuck there, and holds the
 * player ({@link WireHold#lineContact}) with a zap a second; the hold's end breaks the line instead of a throw. When
 * Faraday pieces stop the hold, the end only sticks: no hold, no zap, and reeling in or switching items frees it at no
 * cost (R117). MV and HV break the line at once with an MV shock. A zap and an MV shock deal the touched source's own
 * damage, scaled by the energy it holds, and drain it as its own touches do ({@link Discharge}, R114). A broken line
 * costs its item 20 % durability. Leads and tied lassos burn out at LV and are destroyed above. A death from a line
 * shock reads a message from the electric pool, a fishing rod's also "went fishing for volts" (R108, R119).
 * <p>
 * Sources: Creative Engineering's rows, pylons and Immersive Engineering wires, Creative Compat's Power Grid wires
 * ({@link #addSource}). Without a source nothing is tracked. Server thread.
 */
public final class LineShocks {

	private static final Logger LOGGER = LogUtils.getLogger();

	/** Electric (damage tag creativecommon:electric), so the full Faraday set and the immunity stop it. */
	private static final DamageSource SOURCE = new DamageSource("creativecommon.line_shock").bypassArmor();

	private static final ResourceLocation FEATHER_ON_A_STICK = new ResourceLocation("domesticationinnovation", "feather_on_a_stick");
	private static final ResourceLocation REELING = new ResourceLocation("allurement", "reeling");

	/**
	 * A live touch: its tier, where along the line it is (0 at the hand, 1 at the end), the point on the power line and the
	 * source's shock there.
	 */
	public record Hit(int tier, double s, double x, double y, double z, Discharge discharge) {}

	/** The touched source's own shock (R114): read when a shock lands, not when the line is tested. */
	public interface Discharge {
		/** Damage the source deals {@code target} now, by its own formula and the energy it holds; 0 when it holds none. */
		float damage(LivingEntity target);

		/** The shock landed: takes the energy the source's own shock takes (R95; burn-out only on a drain to 0, R106). */
		void drain();
	}

	/** Live power that lines can touch. */
	public interface Source {
		/** True when the section ({@link LineRules#section}) may hold live power of this source. Cheap; cached by the source. */
		boolean mayHave(ServerLevel level, long section);

		/**
		 * The live touch of segment {@code a}-{@code b} farthest along it, or null. {@code cells} are the blocks the
		 * segment passes through ({@link BlockPos#asLong}), in order from {@code a}.
		 */
		@Nullable
		Hit hit(ServerLevel level, double[] a, double[] b, LongArrayList cells);
	}

	private static final List<Source> SOURCES = new CopyOnWriteArrayList<>();
	private static final List<Line> LINES = new ArrayList<>();
	/** The line of each end entity, so an end is tracked once. */
	private static final Map<Entity, Line> TRACKED = new IdentityHashMap<>();
	private static final LongArrayList CELLS = new LongArrayList();

	private static boolean alexs;
	private static Item feather;
	private static Enchantment reeling;
	private static boolean resolved;

	/** Timing for the debug log (the /perf listener stats time {@link #onLevelTick} as a whole). */
	private static long nanos, checks, cells;

	private LineShocks() {}

	public static void register() {
		alexs = ModList.get().isLoaded("alexsmobs");
	}

	/** Adds a source of live power (Creative Engineering, Creative Compat at their setup). */
	public static void addSource(Source source) {
		SOURCES.add(source);
	}

	// ---------------------------------------------------------------- lines

	/** A tracked line from a player's hand to its end entity. */
	public abstract static class Line {
		public final LineRules.Kind kind;
		public final ServerPlayer holder;
		public final Entity end;
		/** The point on a power line the end is stuck to while the holder is held, else null. */
		Vec3 stuck;
		long stuckAt;
		/** The touch the end is stuck to (its source's shock), while {@link #stuck} is set. */
		Hit hit;
		/** Stuck without a hold: Faraday pieces stopped it (R117); no zap, and its end frees the line at no cost. */
		boolean idle;
		boolean finished;
		/** A lead's ends at its last check that touched nothing (R100: kept while neither end moved a block). */
		long holderBlock = Long.MIN_VALUE, endBlock = Long.MIN_VALUE;

		protected Line(LineRules.Kind kind, ServerPlayer holder, Entity end) {
			this.kind = kind;
			this.holder = holder;
			this.end = end;
		}

		/** True while the line is used: its end is there and the holder holds its item. */
		protected abstract boolean inUse();

		/** Breaks the line ({@code effect} is why): the projectile goes, a bolt loses its reel, a lead drops. */
		protected abstract void cut(LineRules.Effect effect);

		/** The hand whose item takes the durability of a broken line, or null (a thrown lasso, a lead). */
		@Nullable
		protected InteractionHand hand() {
			return null;
		}

		/** Called once the line is no longer used, unbroken (the holder switched items, the end landed or left). */
		protected void stopped() {}

		/** A line that follows this one once it is no longer used (a vine lasso that tied a mob), or null. */
		@Nullable
		protected Line next() {
			return null;
		}

		protected Vec3 from() {
			return new Vec3(holder.getX(), holder.getEyeY() - 0.45, holder.getZ());
		}

		protected Vec3 to() {
			return end instanceof LivingEntity ? new Vec3(end.getX(), end.getY(0.5), end.getZ()) : end.position();
		}

		/** Keeps the end on the power line. */
		protected void hold(Vec3 at) {
			end.setNoGravity(true);
			end.setDeltaMovement(Vec3.ZERO);
			end.setPos(at.x, at.y, at.z);
			end.hurtMarked = true;
		}

		protected void unhold() {
			end.setNoGravity(false);
		}
	}

	private static void track(Line line) {
		Line old = TRACKED.put(line.end, line);
		if (old != null) old.finished = true;
		LINES.add(line);
	}

	/** A mob was leashed to {@code holder} (mixin/MobLeashLineMixin): its lead is tracked while a player holds it. */
	public static void leashed(Mob mob, Entity holder) {
		if (SOURCES.isEmpty() || !(holder instanceof ServerPlayer player)) return;
		Line line = TRACKED.get(mob);
		if (line != null && !line.finished && line.holder == player) return;
		track(new LeadLine(player, mob));
	}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || SOURCES.isEmpty() || event.loadedFromDisk()) return;
		Entity entity = event.getEntity();
		if (entity instanceof FishingHook hook) {
			if (hook.getPlayerOwner() instanceof ServerPlayer player) track(new RodLine(player, hook));
		} else if (entity instanceof AbstractArrow arrow) {
			if (arrow.shotFromCrossbow() && arrow.getKnockback() < 0 && arrow.getOwner() instanceof ServerPlayer player
					&& reelingHand(player) != null) {
				track(new BoltLine(player, arrow));
			}
		} else if (alexs) {
			Line line = AlexsLines.join(entity);
			if (line != null) track(line);
		}
	}

	// ---------------------------------------------------------------- ticks

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LINES.isEmpty()) return;
		long start = System.nanoTime();
		long time = level.getGameTime();
		List<Line> follow = null;
		for (Iterator<Line> it = LINES.iterator(); it.hasNext();) {
			Line line = it.next();
			if (line.finished) {
				it.remove();
				TRACKED.remove(line.end, line);
				continue;
			}
			if (line.holder.level != level && line.end.level != level) continue;
			boolean due = LineRules.due(time, line.end.getId());
			if ((due || line.stuck != null) && !used(line)) {
				line.finished = true;
				it.remove();
				TRACKED.remove(line.end, line);
				if (line.stuck != null) {
					// the holder let go (switched items): the line breaks without durability loss (R98)
					WireHold.dropLine(line.holder);
					line.stuck = null;
					if (!line.end.isRemoved()) line.unhold();
				}
				line.stopped();
				Line next = line.next();
				if (next != null) (follow == null ? follow = new ArrayList<>() : follow).add(next);
				continue;
			}
			if (line.stuck != null) {
				held(level, line, time, due);
				continue;
			}
			if (!due || line.holder.isCreative() || line.holder.isSpectator() || Shocked.immune(line.holder)) continue;
			Hit hit = test(level, line);
			if (hit != null) touch(level, line, hit);
		}
		if (follow != null) follow.forEach(LineShocks::track);
		nanos += System.nanoTime() - start;
		if (time % 1200 == 0 && checks > 0) {
			LOGGER.debug("Line shocks: {} lines, {} checks, {} cells walked, {} us in the last minute", LINES.size(), checks, cells, nanos / 1000);
			nanos = checks = cells = 0;
		}
	}

	private static boolean used(Line line) {
		return !line.holder.isRemoved() && line.holder.isAlive() && line.holder.level == line.end.level && line.inUse();
	}

	/**
	 * A line stuck to a power line: the end stays on it, the holder is zapped once a second while the source is live. A line
	 * stuck without a hold (R117) only stays, and comes free unbroken once the source is dead.
	 */
	private static void held(ServerLevel level, Line line, long time, boolean due) {
		line.hold(line.stuck);
		if (line.idle) {
			if (due && test(level, line) == null) {
				line.stuck = null;
				line.hit = null;
				line.idle = false;
				line.unhold();
			}
			return;
		}
		if (LineRules.zapDue(time - line.stuckAt)) {
			shock(line.holder, 1, line.hit.discharge(), false, fishing(line));
			sparks(level, line.stuck);
		}
		// a live source keeps the hold; a dead one lets it end (WireHold), and the line comes free unbroken
		if (!due) return;
		Hit hit = test(level, line);
		if (hit == null) return;
		line.hit = hit;
		WireHold.keepAlive(line.holder);
	}

	/** The live touch of a line farthest along it, or null. */
	@Nullable
	private static Hit test(ServerLevel level, Line line) {
		Vec3 from = line.from(), to = line.to();
		// a stuck end sits on the surface of what it touches: reach a little past it
		if (line.stuck != null) to = line.stuck.add(line.stuck.subtract(from).normalize().scale(0.1));
		if (line.kind.tied()) {
			long h = line.holder.blockPosition().asLong(), e = line.end.blockPosition().asLong();
			if (h == line.holderBlock && e == line.endBlock) return null;
			line.holderBlock = h;
			line.endBlock = e;
		}
		if (!mayHave(level, to) && !mayHave(level, from)) return null;
		double[] a = {from.x, from.y, from.z};
		double[] b = LineRules.clamp(from.x, from.y, from.z, to.x, to.y, to.z, line.kind.reach);
		CELLS.clear();
		int n = LineRules.walk(a[0], a[1], a[2], b[0], b[1], b[2], (int) (line.kind.reach * 3) + 4, (x, y, z) -> {
			CELLS.add(BlockPos.asLong(x, y, z));
			return false;
		});
		checks++;
		cells += n;
		Hit best = null;
		for (Source source : SOURCES) {
			Hit hit = source.hit(level, a, b, CELLS);
			if (hit != null && (best == null || hit.s() > best.s())) best = hit;
		}
		return best;
	}

	private static boolean mayHave(ServerLevel level, Vec3 at) {
		long section = LineRules.section(Mth.floor(at.x), Mth.floor(at.y), Mth.floor(at.z));
		for (Source source : SOURCES) {
			if (source.mayHave(level, section)) return true;
		}
		return false;
	}

	/** True when a section within {@code chunks} chunks of {@code pos} (and four sections up or down) may hold live power. */
	public static boolean anyNear(ServerLevel level, BlockPos pos, int chunks) {
		for (int dx = -chunks; dx <= chunks; dx++) {
			for (int dz = -chunks; dz <= chunks; dz++) {
				for (int dy = -4; dy <= 4; dy++) {
					long section = LineRules.section(pos.getX() + dx * 16, pos.getY() + dy * 16, pos.getZ() + dz * 16);
					for (Source source : SOURCES) {
						if (source.mayHave(level, section)) return true;
					}
				}
			}
		}
		return false;
	}

	// ---------------------------------------------------------------- effects

	private static void touch(ServerLevel level, Line line, Hit hit) {
		LineRules.Effect effect = LineRules.effect(line.kind, hit.tier());
		Vec3 at = new Vec3(hit.x(), hit.y(), hit.z());
		sparks(level, at);
		ServerPlayer holder = line.holder;
		if (effect == LineRules.Effect.HOLD && WireHold.faradayStops(holder, hit.tier())) {
			// Faraday pieces stop the hold: the end sticks to the power line, no hold and no zap (R117)
			stick(level, line, hit, at);
			line.idle = true;
			return;
		}
		if (effect == LineRules.Effect.HOLD
				&& WireHold.lineContact(holder, hit.tier(), hit.x(), hit.z(), release -> released(line, release))) {
			stick(level, line, hit, at);
			shock(holder, 1, hit.discharge(), false, fishing(line));
			return;
		}
		// MV and HV, or an LV hold that cannot start (already held): the line breaks at once
		shock(holder, LineRules.holderLevel(effect, hit.tier()), hit.discharge(), LineRules.holderSlight(effect), fishing(line));
		int mob = LineRules.heldLevel(effect);
		if (mob > 0 && line.end instanceof LivingEntity living) shock(living, mob, null, true);
		breakLine(line, effect, true);
	}

	private static void stick(ServerLevel level, Line line, Hit hit, Vec3 at) {
		line.stuck = at;
		line.stuckAt = level.getGameTime();
		line.hit = hit;
		line.hold(at);
	}

	/** A line hold ended (WireHold): any end but a dead source breaks the line; a switch of items costs no durability. */
	private static void released(Line line, LineRules.Release release) {
		if (line.finished) return;
		if (line.stuck != null) {
			line.stuck = null;
			line.hit = null;
			if (!line.end.isRemoved()) line.unhold();
		}
		if (LineRules.releaseBreaks(release)) breakLine(line, LineRules.Effect.HOLD, LineRules.releaseCosts(release));
	}

	private static void breakLine(Line line, LineRules.Effect effect, boolean wear) {
		line.finished = true;
		if (line.stuck != null) {
			line.stuck = null;
			WireHold.dropLine(line.holder);
			line.unhold();
		}
		if (wear) wear(line);
		if (!line.end.isRemoved()) line.cut(effect);
	}

	/** A broken line costs its item 20 % of its durability (R98, R101). */
	private static void wear(Line line) {
		InteractionHand hand = line.hand();
		if (hand == null) return;
		ItemStack stack = line.holder.getItemInHand(hand);
		int cost = LineRules.durabilityCost(stack.isDamageableItem() ? stack.getMaxDamage() : 0);
		if (cost > 0 && !line.holder.getAbilities().instabuild) stack.hurtAndBreak(cost, line.holder, p -> p.broadcastBreakEvent(hand));
	}

	/**
	 * Shocked at {@code level}; a slight shock lasts 1 s without damage, the others last a wire's time with the source's
	 * electric damage ({@code discharge}, R114), which drains the source once it lands.
	 */
	private static void shock(LivingEntity entity, int level, @Nullable Discharge discharge, boolean slight) {
		shock(entity, level, discharge, slight, false);
	}

	/** As above; {@code fishing}: the line is a fishing rod's, whose deaths also draw "went fishing for volts" (R119). */
	private static void shock(LivingEntity entity, int level, @Nullable Discharge discharge, boolean slight, boolean fishing) {
		if (level <= 0 || !entity.isAlive() || Shocked.immune(entity)) return;
		if (entity instanceof Player player && player.getAbilities().invulnerable) return;
		Shocked.shock(entity, level, slight ? LineRules.SLIGHT_TICKS : CommonConfig.SHOCKED.wireSeconds.get() * 20);
		ShockDeaths.mark(entity);
		if (discharge == null) return;
		float damage = LineRules.damage(slight, discharge.damage(entity));
		if (damage <= 0) return;
		ShockDeaths.blame(entity, fishing ? ShockRules.POOL_FISHING : ShockRules.POOL, 1);
		if (entity.hurt(SOURCE, damage)) discharge.drain();
	}

	/** True for a vanilla fishing rod's line (not a feather on a stick, whose FeatherEntity is a FishingHook too). */
	private static boolean fishing(Line line) {
		return line.kind == LineRules.Kind.ROD && line.end.getType() == EntityType.FISHING_BOBBER;
	}

	private static void sparks(ServerLevel level, Vec3 at) {
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 8, 0.15, 0.15, 0.15, 0.1);
	}

	// ---------------------------------------------------------------- vanilla lines

	private static void resolve() {
		if (resolved) return;
		resolved = true;
		ModList mods = ModList.get();
		Item item = mods.isLoaded("domesticationinnovation") ? ForgeRegistries.ITEMS.getValue(FEATHER_ON_A_STICK) : null;
		feather = item == null || item == Items.AIR ? null : item;
		// null when Allurement is absent: no bolt is a line then
		reeling = mods.isLoaded("allurement") ? ForgeRegistries.ENCHANTMENTS.getValue(REELING) : null;
	}

	private static boolean rod(ItemStack stack) {
		resolve();
		return stack.getItem() instanceof FishingRodItem || stack.canPerformAction(ToolActions.FISHING_ROD_CAST)
				|| feather != null && stack.is(feather);
	}

	/** The hand holding a crossbow with Reeling, or null. */
	@Nullable
	private static InteractionHand reelingHand(Player player) {
		resolve();
		if (reeling == null) return null;
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.getItem() instanceof CrossbowItem && EnchantmentHelper.getItemEnchantmentLevel(reeling, stack) > 0) return hand;
		}
		return null;
	}

	/** Fishing rod or feather on a stick (its FeatherEntity is a FishingHook): rod hand to hook. */
	private static final class RodLine extends Line {
		RodLine(ServerPlayer holder, FishingHook hook) {
			super(LineRules.Kind.ROD, holder, hook);
		}

		@Override
		protected boolean inUse() {
			return !end.isRemoved() && hand() != null;
		}

		@Override
		protected InteractionHand hand() {
			for (InteractionHand hand : InteractionHand.values()) {
				if (rod(holder.getItemInHand(hand))) return hand;
			}
			return null;
		}

		@Override
		protected void cut(LineRules.Effect effect) {
			end.discard();
		}
	}

	/** A bolt from a crossbow with Reeling while it flies: the crossbow holder to the bolt. */
	private static final class BoltLine extends Line {
		BoltLine(ServerPlayer holder, AbstractArrow arrow) {
			super(LineRules.Kind.BOLT, holder, arrow);
		}

		@Override
		protected boolean inUse() {
			return !end.isRemoved() && hand() != null && (stuck != null || end.getDeltaMovement().lengthSqr() > 1.0E-4);
		}

		@Override
		protected InteractionHand hand() {
			return reelingHand(holder);
		}

		/** The reel is broken: the bolt flies on without pulling. */
		@Override
		protected void cut(LineRules.Effect effect) {
			((AbstractArrow) end).setKnockback(0);
		}

		@Override
		protected void stopped() {
			if (!end.isRemoved()) ((AbstractArrow) end).setKnockback(0);
		}
	}

	/** A lead a player holds: player to mob. */
	private static final class LeadLine extends Line {
		LeadLine(ServerPlayer holder, Mob mob) {
			super(LineRules.Kind.LEAD, holder, mob);
		}

		@Override
		protected boolean inUse() {
			return end.isAlive() && ((Mob) end).getLeashHolder() == holder;
		}

		/** Burnt out, the lead drops; destroyed, it does not (R101, R105). */
		@Override
		protected void cut(LineRules.Effect effect) {
			((Mob) end).dropLeash(true, LineRules.dropsItem(effect));
		}
	}
}
