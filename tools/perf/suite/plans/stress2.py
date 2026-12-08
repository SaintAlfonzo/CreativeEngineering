# SPDX-License-Identifier: GPL-3.0-only
"""Stress round 2, STRS- (feature_writeup/plan_performance.md PFR-14, PFR-21; rows performance-and-server #36 to #39;
tests in feature_writeup/perf_stress.md section 5). Fault rule and ramps as round 1 (plans/stress.py, PFR-3, PFR-5).

  R2  flat lab: #36 the round 1 ramps that reached their cap, rerun from the old cap to 4x it (STRS-11, -12, -14 to
      -25); #39 the scenes round 1 had no command route for (STRS-40 to -44, plans/stress2_scenes.py)
  M   normal world: #37 moving players into new land: STRS-35 bots at horse speed (10 blocks/s), STRS-36 bots at
      elytra speed (30 blocks/s), each step on fresh land 20000 blocks east of the last
  K   flat lab: #38 the soak (PFR-21: 6 h of mixed load, restart under load at 5 h; 10 h since 2026-12-08): STRS-50 builds the mix and holds
      30 min, STRS-51 is nine more 30 min windows with the bots shuttling over a fixed band, STRS-52 restarts the
      world under load, STRS-53 respawns the bots and holds ten 30 min windows (5 h; the owner extended the soak by
      4 h on 2026-12-08), STRS-54 times a save-all flush.
      Every soak window reads live heap after a forced GC at its start and end.

    python3 tools/perf/suite/perf_suite.py plan stress2 --check-ids
    setsid nohup python3 tools/perf/suite/perf_suite.py run stress2 r2a --groups R2 > /dev/null 2>&1 &
"""
import math

from builders import FLAT_Y, gamerules_fixed
import stress
from stress import strs, ramp

try:
	from stress2_scenes import SCENES_39
except ImportError:  # #39 scenes not written yet
	SCENES_39 = []

# ---------------------------------------------------------------- #36 higher caps: start at round 1's cap (in units)
# round 1 caps (r1206ps, scratch_run_2026-12-06b.md 8); each ramp runs old cap, 2x, 4x
ROUND1_CAP = {"STRS-11": 32, "STRS-12": 16, "STRS-14": 32, "STRS-15": 64, "STRS-16": 32, "STRS-17": 32,
			  "STRS-18": 64, "STRS-19": 32, "STRS-20": 16, "STRS-21": 64, "STRS-22": 16, "STRS-23": 16,
			  "STRS-24": 8, "STRS-25": 8}


def engineering_fans_grid(ctx, x, z):
	"""STRS-18 at round 2 sizes: round 1's banks (64 rows: motor -> fan -> dragon head, 16 apples per row) laid out
	in a grid instead of one line east, so x256 (64 banks) fits one forceload. Bank pitch 8 in x, 66 in z."""
	n = 16 * ctx.scale
	rows = 64
	banks = int(math.ceil(n / rows))
	brows = max(1, int(math.ceil(math.sqrt(banks * 8 / 66))))
	bcols = int(math.ceil(banks / brows))
	x0 = x - bcols * 4
	cmds = []
	for b in range(banks):
		r = min(rows, n - b * rows)
		bx = x0 + (b % bcols) * 8
		za = z - brows * 33 + (b // bcols) * 66
		zb = za + r - 1
		cmds += [f"fill {bx + 2} {FLAT_Y} {za} {bx + 2} {FLAT_Y} {zb} minecraft:dragon_wall_head[facing=east]",
				 f"fill {bx + 1} {FLAT_Y} {za} {bx + 1} {FLAT_Y} {zb} create:encased_fan[facing=east]",
				 f"fill {bx} {FLAT_Y} {za} {bx} {FLAT_Y} {zb} create:creative_motor[facing=east]"]
		cmds += [f'summon item {bx + 4.5} {FLAT_Y} {za + j + 0.5} {{Item:{{id:"minecraft:apple",Count:16b}},'
				 f'{stress.ITEM_TAIL}}}' for j in range(r)]
	return max(bcols * 4, brows * 33) + 6, cmds


def create_presses_grid(ctx, x, z):
	"""STRS-20 at round 2 sizes: round 1's rows (32 presses on one axis, a creative motor at the west end) in bands
	of up to 64 rows, bands 34 apart in x, so x64 (256 rows) fits one forceload."""
	n = 128 * ctx.scale
	rows = n // 32
	bands = int(math.ceil(rows / 64))
	y = FLAT_Y + 2
	cmds = []
	for b in range(bands):
		r = min(64, rows - b * 64)
		x0 = x - bands * 17 + b * 34
		z0 = z - 32
		cmds += [f"fill {x0 + 1} {y} {z0} {x0 + 32} {y} {z0 + r - 1} create:mechanical_press[facing=east]",
				 f"fill {x0} {y} {z0} {x0} {y} {z0 + r - 1} create:creative_motor[facing=east]"]
	return max(bands * 17, 32) + 4, cmds


def ie_heaters_grid(ctx, x, z):
	"""STRS-23 at round 2 sizes: round 1's columns (creative energy -> furnace heater -> furnace, 32 per column, 3
	apart in x) in up to 64 columns per band, bands 34 apart in z, so x64 (128 columns) fits one forceload."""
	n = 64 * ctx.scale
	rows = 32
	cols = int(math.ceil(n / rows))
	bands = int(math.ceil(cols / 64))
	cmds = []
	for c in range(cols):
		r = min(rows, n - c * rows)
		cx = x - min(cols, 64) * 3 // 2 + (c % 64) * 3
		z0 = z - bands * 17 + (c // 64) * 34
		cmds += [f"fill {cx + 2} {FLAT_Y} {z0} {cx + 2} {FLAT_Y} {z0 + r - 1} {stress.FURNACE}",
				 f"fill {cx + 1} {FLAT_Y} {z0} {cx + 1} {FLAT_Y} {z0 + r - 1} immersiveengineering:furnace_heater[facing=west]",
				 f"fill {cx} {FLAT_Y} {z0} {cx} {FLAT_Y} {z0 + r - 1} createaddition:creative_energy"]
	return max(min(cols, 64) * 3 // 2, bands * 17) + 6, cmds


GRID = {"STRS-18": (8, engineering_fans_grid), "STRS-20": (10, create_presses_grid), "STRS-23": (13, ie_heaters_grid)}


def higher_caps():
	out = []
	for sc in stress.R["scenarios"]:
		c = ROUND1_CAP.get(sc["id"])
		if c:
			d = dict(sc, ramp=ramp(c, 4 * c), title=sc["title"] + f", round 2 x{c} to x{4 * c}")
			if sc["id"] in GRID:
				d.update(stress.scene(*GRID[sc["id"]]))
			out.append(d)
	return out


R2 = dict(stress.R, id="R2", level="pgR2",
		  title="flat lab, round 2 ramps: higher caps (#36) and new scenes (#39)",
		  scenarios=higher_caps() + SCENES_39)


# ---------------------------------------------------------------- #37 moving players into new land

FLY_Y = 200


def fan_out(speed, leg):
	"""N bots (N = ctx.scale) on a ring of radius 64 around this step's origin, each flying straight out along its
	own bearing for `leg` blocks at `speed` blocks per tick. Origin: 20000 blocks east per ramp step (fresh land)."""
	def origin(ctx):
		return 20000 * (ctx.ramp_i + 1), 0

	def spots(ctx, r):
		ox, oz = origin(ctx)
		n = ctx.scale
		return [(f"bot{i + 1}", round(ox + r * math.cos(2 * math.pi * i / n)),
				 round(oz + r * math.sin(2 * math.pi * i / n))) for i in range(n)]

	def prep(ctx):
		return [f"pbot spawn {b} {x} {FLY_Y} {z}" for b, x, z in spots(ctx, 64)]

	def start(ctx):
		return [f"pbot path {b} {x} {FLY_Y} {z} {speed}" for b, x, z in spots(ctx, 64 + leg)]

	return dict(prep=prep, prep_wait=60, settle=30, start=start)


def moving(sid, title, speed, r):
	# leg: farther than the window lets them fly, so they keep loading new land to the end
	return dict(id=sid, title=title, ramp=r, **fan_out(speed, int(speed * 20 * 150)))


M = dict(
	id="M", title="normal world, bots flying apart into new land (#37)", world="normal", level="pgM",
	init=lambda ctx: gamerules_fixed(6000) + ["gamerule doMobSpawning true"],
	scenarios=[
		moving("STRS-35", "bots flying apart at horse speed, 10 blocks/s, into new land (unit 1 bot)", 0.5,
			   ramp(1, 64)),  # r2m: x4 faulted on its first step; r2m1 runs x1 and x2
		moving("STRS-36", "bots flying apart at elytra speed, 30 blocks/s, into new land (unit 1 bot)", 1.5,
			   ramp(1, 16)),
	],
)


# ---------------------------------------------------------------- #38 soak: the mix, moving bots, restart under load
# Mix at about half of each scene's round 1 fault line or cap, all on one site (the soak's bots keep it loaded):
SOAK_MIX = [  # (builder, scale, dx, dz) offsets from the site center
	(stress.common_effects, 4, -150, -150),      # 256 penned animals under Common effects
	(stress.elements_float, 4, 0, -150),         # 512 floating items
	(stress.delight_grills, 8, 150, -150),       # 512 lit grills
	(stress.brewing_kegs, 8, -150, 0),           # 512 kegs
	(stress.flesh_mobs, 8, 0, 0),                # 128 flesh mobs
	(stress.create_bearings, 16, 150, 0),        # 256 bearing contraptions
	(stress.ie_conveyors, 4, -150, 150),         # 512 belts, 128 riding items
	(stress.pnc_tubes, 2, 0, 150),               # 512 pressure tubes
	(stress.compat_corpses, 4, 150, 150),        # 256 corpses
]
SOAK_SITE = (60000, 0)
SOAK_BOTS = 8          # 4 parked on the mix, 4 shuttling 2000 blocks north and back
SHUTTLE = 2000


class _Scaled:
	def __init__(self, ctx, scale):
		self._ctx, self.scale = ctx, scale

	def __getattr__(self, k):
		return getattr(self._ctx, k)


def soak_prep(ctx):
	x, z = SOAK_SITE
	return ["forceload remove all", f"forceload add {x - 240} {z - 240} {x + 240} {z + 240}"] + soak_bots(ctx)


def soak_bots(ctx):
	x, z = SOAK_SITE
	park = [(x - 150, z - 150), (x + 150, z - 150), (x - 150, z + 150), (x + 150, z + 150)]
	cmds = [f"pbot spawn park{i + 1} {px} {FLAT_Y + 10} {pz}" for i, (px, pz) in enumerate(park)]
	cmds += [f"pbot spawn shuttle{i + 1} {x - 300 + 200 * i} {FLY_Y} {z - 300}" for i in range(SOAK_BOTS - 4)]
	return cmds


def soak_setup(ctx):
	x, z = SOAK_SITE
	cmds = []
	for build, scale, dx, dz in SOAK_MIX:
		cmds += build(_Scaled(ctx, scale), x + dx, z + dz)[1]
	# the forceload stays: the parked bots hold the mix, the forceload holds it across the restart's reboot
	return cmds


def shuttle(leg):
	"""Even windows fly the shuttles north, odd ones back (0.5 blocks/tick: 2000 blocks in 200 s, then hover)."""
	def start(ctx):
		x, z = SOAK_SITE
		tz = z - 300 - SHUTTLE if leg % 2 == 0 else z - 300
		return [f"pbot path shuttle{i + 1} {x - 300 + 200 * i} {FLY_Y} {tz} 0.5" for i in range(SOAK_BOTS - 4)]
	return start


SOAK_WIN = 1800


def soak_window(sid, title, leg, **kw):
	d = dict(id=sid, title=title, keep_bots=True, live_heap=True, settle=0, measure=SOAK_WIN, slices=300,
			 start=shuttle(leg))
	d.update(kw)
	return d


K = dict(
	id="K", title="flat lab, 10 h soak under mixed load with a restart at 5 h (#38, PFR-21, extended 4 h by the owner 2026-12-08)", world="flat", level="pgK",
	props={"difficulty": "normal", "spawn-monsters": "false", "spawn-animals": "true"},
	init=lambda ctx: gamerules_fixed(6000) + ["gamerule doMobSpawning false", "gamerule doFireTick false"],
	scenarios=(
		[dict(id="STRS-50", title="soak: build the mix, park 4 bots, first 30 min window", prep=soak_prep, prep_wait=60,
			  setup=soak_setup, settle=120, measure=SOAK_WIN, slices=300, live_heap=True, start=shuttle(0))]
		+ [soak_window(f"STRS-51.{i}", f"soak window {i + 2} of 10 before the restart", i) for i in range(1, 10)]
		+ [dict(id="STRS-52", title="soak: restart of the world under load", kind="restart", repeat=1)]
		+ [soak_window("STRS-53.0", "soak after the restart, window 1 of 10 (bots respawned)", 0,
					   setup=soak_bots, settle=120)]
		+ [soak_window(f"STRS-53.{i}", f"soak after the restart, window {i + 1} of 10", i) for i in range(1, 10)]
		+ [dict(id="STRS-54", title="soak: save-all flush at the end", kind="save", keep_bots=True, settle=0,
				measure=120)]
	),
)

GROUPS = [R2, M, K]
