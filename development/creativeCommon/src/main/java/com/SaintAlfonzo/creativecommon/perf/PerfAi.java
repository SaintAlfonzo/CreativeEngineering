// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.GoalStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PathSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PathfindStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * Entity pathfinding and AI goals (T2, perf.md 3.8). Normal: path searches per entity type (PathFinder.findPath, which
 * every PathNavigation's createPath ends in). Deep: goal canUse checks and goal ticks per entity type and goal class
 * (WrappedGoal), and slow searches with a position. Brain behaviors (villagers, piglins) stay in the CPU samples.
 * Server thread only.
 */
public final class PerfAi {
	private PerfAi() {}

	private static final Object PATH_SCOPE = new Object();

	static final PerfStat.Table PATH = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(type((EntityType<?>) key), null, null, 0);
		}
	};
	static final PerfStat.Table CAN_USE = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(scope instanceof EntityType<?> t ? type(t) : "?", ((Class<?>) key).getName(), "canUse", 0);
		}
	};
	static final PerfStat.Table GOAL_TICK = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(scope instanceof EntityType<?> t ? type(t) : "?", ((Class<?>) key).getName(), "tick", 0);
		}
	};
	private static final Object NO_TYPE = new Object();

	/** The entity Level.guardEntityTick is ticking (set only while goals are recorded). */
	public static Entity currentEntity;

	static String type(EntityType<?> t) {
		ResourceLocation rl = Registry.ENTITY_TYPE.getKey(t);
		return rl == null ? "?" : rl.toString();
	}

	private static boolean server() {
		return Thread.currentThread() == PerfEvents.serverThread();
	}

	// ── path searches ──

	public static void pathStart(Mob mob) {
		PerfT2.seen(PerfT2.HOOK_PATHFIND);
		if (!PerfT2.pathfinding || mob == null || !server()) return;
		PerfTimer.push(mob);
	}

	public static void pathEnd(Mob mob, boolean found) {
		if (!PerfT2.pathfinding || mob == null || !server()) return;
		long dt = PerfTimer.pop(mob);
		if (dt < 0) return;
		PerfStat s = PATH.get(PATH_SCOPE, mob.getType());
		s.add(PATH, dt, PerfTimer.lastSelf);
		if (!found) s.x1++;
		if (PerfT2.deepPaths && dt >= PerfT2.SLOW_PATH_NANOS) {
			PathSlow e = new PathSlow();
			if (e.isEnabled()) {
				BlockPos p = mob.blockPosition();
				e.dimension = mob.level.dimension().location().toString();
				e.entityType = type(mob.getType());
				e.x = p.getX();
				e.y = p.getY();
				e.z = p.getZ();
				e.found = found;
				e.searchTime = dt;
				e.commit();
			}
		}
	}

	// ── goals (deep) ──

	public static void goalStart(Object wrapped) {
		PerfT2.seen(PerfT2.HOOK_GOAL);
		if (!PerfT2.goals || !server() || !PerfT2.timeThis(PerfT2.K_GOAL, false)) return;
		PerfTimer.push(wrapped);
	}

	public static void goalEnd(Object wrapped, Object goal, boolean tick) {
		if (!PerfT2.goals || !server() || goal == null) return;
		long dt = PerfTimer.pop(wrapped);
		Entity e = currentEntity;
		Object scope = e == null ? NO_TYPE : e.getType();
		PerfStat.Table t = tick ? GOAL_TICK : CAN_USE;
		PerfStat st = t.get(scope, goal.getClass());
		if (dt < 0) {
			st.count(t);
			return;
		}
		PerfT2.deepTimers++;
		st.add(t, dt, PerfTimer.lastSelf);
	}

	// ── per second ──

	static void flush() {
		PATH.flush(s -> {
			PathfindStats e = new PathfindStats();
			e.entityType = s.a;
			e.calls = s.calls;
			e.noPath = s.x1;
			e.time = s.nanos;
			e.longest = s.longest;
			e.commit();
		});
		PerfStat.Table.Sink goal = s -> {
			GoalStats e = new GoalStats();
			e.entityType = s.a;
			e.goal = s.b;
			e.phase = s.c;
			e.calls = s.calls;
			e.timed = s.timed;
			e.time = s.scaled(s.nanos);
			e.longest = s.longest;
			e.commit();
		};
		CAN_USE.flush(goal);
		GOAL_TICK.flush(goal);
		if (!PerfT2.goals) currentEntity = null;
	}

	static void clear() {
		PATH.clear();
		CAN_USE.clear();
		GOAL_TICK.clear();
		currentEntity = null;
	}
}
