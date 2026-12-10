// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.effect.LineRules;
import com.SaintAlfonzo.creativecommon.effect.LineShocks;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

import org.patryk3211.powergrid.collections.ModdedConfigs;
import org.patryk3211.powergrid.electricity.sim.ElectricWire;
import org.patryk3211.powergrid.electricity.sim.node.IElectricNode;
import org.patryk3211.powergrid.electricity.wire.BlockWireEntity;
import org.patryk3211.powergrid.electricity.wire.EntityWireInteraction;
import org.patryk3211.powergrid.electricity.wire.HangingWireEntity;
import org.patryk3211.powergrid.electricity.wire.WireEntity;

/**
 * Create: Power Grid's wires as a source for player lines (TODO electrified-blocks #8, plan_shocked_electrified.md R100,
 * Creative Common's {@code effect/LineShocks}). Its wires are entities: the server's are kept per level as they join and
 * leave, with the sections their boxes cover. A line is tested against each wire whose box it crosses: a hanging wire
 * along its own sagging curve, a block wire along its block segments. A wire is live as Power Grid's own shock reads it:
 * the current an entity of its configured resistance would carry from the wire's higher end is over the damage
 * threshold; the tier follows that damage as Power Grid's wire touches do ({@link ShockRules#powerGridLevel}). Loaded only
 * with Power Grid. A shock through a line deals Power Grid's own current-based damage (R114).
 */
public final class PowerGridLines implements LineShocks.Source {

	private static final int STALE = 100;
	/** Points along a hanging wire's curve. */
	private static final int CURVE_POINTS = 16;

	private static final class Wires {
		final Set<WireEntity> all = Collections.newSetFromMap(new IdentityHashMap<>());
		final LongOpenHashSet sections = new LongOpenHashSet();
		long built = Long.MIN_VALUE;
		boolean dirty = true;
	}

	private final Map<Level, Wires> levels = new WeakHashMap<>();

	private PowerGridLines() {}

	public static void register() {
		PowerGridLines source = new PowerGridLines();
		MinecraftForge.EVENT_BUS.addListener(source::onJoin);
		MinecraftForge.EVENT_BUS.addListener(source::onLeave);
		LineShocks.addSource(source);
	}

	private void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WireEntity wire)) return;
		Wires wires = levels.computeIfAbsent(event.getLevel(), k -> new Wires());
		wires.all.add(wire);
		wires.dirty = true;
	}

	private void onLeave(EntityLeaveLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WireEntity wire)) return;
		Wires wires = levels.get(event.getLevel());
		if (wires != null && wires.all.remove(wire)) wires.dirty = true;
	}

	@Override
	public boolean mayHave(ServerLevel level, long section) {
		Wires wires = levels.get(level);
		if (wires == null || wires.all.isEmpty()) return false;
		long now = level.getGameTime();
		if (wires.dirty || now < wires.built || now - wires.built >= STALE) {
			wires.dirty = false;
			wires.built = now;
			wires.sections.clear();
			for (WireEntity wire : wires.all) {
				AABB box = wire.getBoundingBox();
				for (int x = Mth.floor(box.minX) >> 4; x <= Mth.floor(box.maxX) >> 4; x++) {
					for (int y = Mth.floor(box.minY) >> 4; y <= Mth.floor(box.maxY) >> 4; y++) {
						for (int z = Mth.floor(box.minZ) >> 4; z <= Mth.floor(box.maxZ) >> 4; z++) {
							wires.sections.add(LineRules.section(x << 4, y << 4, z << 4));
						}
					}
				}
			}
		}
		return wires.sections.contains(section);
	}

	@Override
	public LineShocks.Hit hit(ServerLevel level, double[] a, double[] b, LongArrayList cells) {
		Wires wires = levels.get(level);
		if (wires == null || wires.all.isEmpty()) return null;
		AABB line = new AABB(a[0], a[1], a[2], b[0], b[1], b[2]).inflate(LineRules.WIRE_REACH + 0.1);
		LineShocks.Hit best = null;
		for (WireEntity wire : wires.all) {
			if (wire.isRemoved() || !wire.getBoundingBox().intersects(line)) continue;
			double[] touch = touch(wire, a, b);
			if (touch == null || best != null && touch[0] <= best.s()) continue;
			int tier = tier(wire);
			if (tier > 0) best = new LineShocks.Hit(tier, touch[0], touch[1], touch[2], touch[3], discharge(wire));
		}
		return best;
	}

	/** Where the segment touches the wire: {s along the segment, x, y, z on the wire}, or null. */
	private static double[] touch(WireEntity wire, double[] a, double[] b) {
		Vec3 origin = wire.position();
		if (wire instanceof BlockWireEntity block) {
			double first = -1;
			for (AABB box : block.boundingBoxes) {
				AABB at = box.move(origin).inflate(LineRules.WIRE_REACH);
				double s = LineRules.entry(a, b, at.minX, at.minY, at.minZ, at.maxX, at.maxY, at.maxZ);
				if (s >= 0 && (first < 0 || s < first)) first = s;
			}
			return first < 0 ? null : new double[] {first, a[0] + (b[0] - a[0]) * first, a[1] + (b[1] - a[1]) * first, a[2] + (b[2] - a[2]) * first};
		}
		if (!(wire instanceof HangingWireEntity hanging) || hanging.terminalPos1 == null || hanging.terminalPos2 == null) return null;
		double reach = LineRules.WIRE_REACH + (hanging.curveParams != null ? hanging.curveParams.thickness * 0.5 : 0.05);
		double[] prev = null, best = null;
		for (int i = 0; i <= CURVE_POINTS; i++) {
			double[] point = curvePoint(hanging, origin, i);
			if (prev != null) {
				double[] near = LineRules.closest(a, b, prev, point);
				if (near[0] <= reach * reach && (best == null || near[1] > best[0])) {
					double t = near[2];
					best = new double[] {near[1], prev[0] + (point[0] - prev[0]) * t, prev[1] + (point[1] - prev[1]) * t,
							prev[2] + (point[2] - prev[2]) * t};
				}
			}
			prev = point;
		}
		return best;
	}

	/** Point {@code i} of {@link #CURVE_POINTS} along a hanging wire (Power Grid's CurveParameters frame: the entity sits at the middle, at the first end's height). */
	private static double[] curvePoint(HangingWireEntity wire, Vec3 origin, int i) {
		Vec3 t1 = wire.terminalPos1, t2 = wire.terminalPos2;
		double f = (double) i / CURVE_POINTS;
		double dx = t2.x - t1.x, dz = t2.z - t1.z;
		double span = Math.sqrt(dx * dx + dz * dz);
		if (wire.curveParams == null || span <= 0) return new double[] {t1.x + dx * f, t1.y + (t2.y - t1.y) * f, t1.z + dz * f};
		double local = (f - 0.5) * span;
		return new double[] {origin.x + local * dx / span, origin.y + wire.curveParams.apply(local), origin.z + local * dz / span};
	}

	/** Tier of a Power Grid wire for a line: the shock an entity touching it would take, 0 when below the damage threshold. */
	private static int tier(WireEntity wire) {
		float damage = damage(wire);
		return damage <= 0 ? 0 : ShockRules.powerGridLevel(damage);
	}

	/**
	 * Power Grid's own damage of a touch (EntityWireInteraction.postTick): the current an entity of its configured
	 * resistance would carry from the wire's higher end over the damage threshold, 0 below it.
	 */
	private static float damage(WireEntity wire) {
		ElectricWire electric = wire.isRemoved() ? null : wire.getWire();
		if (electric == null) return 0;
		double volts = Math.max(volts(electric.getNode1()), volts(electric.getNode2()));
		double resistance = EntityWireInteraction.entityResistance();
		double threshold = ModdedConfigs.server().electricity.entityCurrentDamageThreshold.get();
		if (resistance <= 0 || threshold <= 0) return 0;
		double current = volts / resistance;
		return current < threshold ? 0 : (float) (current / threshold);
	}

	/**
	 * A line shock from a Power Grid wire (R114): its own current-based damage, read when the shock lands. Nothing is
	 * drained: Power Grid draws a touch's energy through its circuit simulation, which a line is not part of.
	 */
	private static LineShocks.Discharge discharge(WireEntity wire) {
		return new LineShocks.Discharge() {
			@Override
			public float damage(LivingEntity target) {
				return PowerGridLines.damage(wire);
			}

			@Override
			public void drain() {}
		};
	}

	private static double volts(IElectricNode node) {
		return node == null ? 0 : Math.abs(node.getVoltage());
	}
}
