"""Command builders for perf suite scenarios: each returns a list of console commands (sent over RCON, so every
command stays under rcon.MAX_COMMAND). Positions are block coordinates; the flat lab's surface is y = -60."""
import random

FLAT_Y = -60


def walls(x0, z0, x1, z1, y, block, height=1):
	top = y + height - 1
	return [f"fill {x0} {y} {z0} {x1} {top} {z0} {block}", f"fill {x0} {y} {z1} {x1} {top} {z1} {block}",
			f"fill {x0} {y} {z0} {x0} {top} {z1} {block}", f"fill {x1} {y} {z0} {x1} {top} {z1} {block}"]


def clear(x0, y0, z0, x1, y1, z1):
	return [f"fill {x0} {y0} {z0} {x1} {y1} {z1} air"]


def summon_scatter(types, n, x0, z0, x1, z1, y, nbt="{PersistenceRequired:1b}", seed=1):
	"""n mobs spread evenly over `types`, at seeded random spots inside the box."""
	rnd = random.Random(seed)
	out = []
	for i in range(n):
		t = types[i % len(types)]
		out.append(f"summon {t} {rnd.uniform(x0 + 1, x1 - 1):.1f} {y} {rnd.uniform(z0 + 1, z1 - 1):.1f} {nbt}")
	return out


def item_grid(items, n, x0, z0, y, spacing=1.5, cols=25):
	"""n item entities that never despawn and can't be picked up, far enough apart not to merge."""
	out = []
	for i in range(n):
		item = items[i % len(items)]
		x, z = x0 + (i % cols) * spacing, z0 + (i // cols) * spacing
		out.append(f'summon item {x:.1f} {y} {z:.1f} {{Item:{{id:"{item}",Count:1b}},Age:-32768s,PickupDelay:32767s}}')
	return out


def stacks_nbt(item, slots, count=64):
	return "{Items:[" + ",".join(f'{{Slot:{s}b,id:"{item}",Count:{count}b}}' for s in range(slots)) + "]}"


def gamerules_fixed(time=6000):
	"""Reproducible world state: no day or weather cycle, fixed time."""
	return ["gamerule doDaylightCycle false", "gamerule doWeatherCycle false", f"time set {time}", "weather clear"]


def grid_fill(x0, z0, n, width, y, block):
	"""n copies of `block` (state and NBT allowed) packed in rows of `width` along x from (x0, z0), rows along z:
	one fill for the full rows, one for the rest."""
	out = []
	rows, rest = divmod(n, width)
	if rows:
		out.append(f"fill {x0} {y} {z0} {x0 + width - 1} {y} {z0 + rows - 1} {block}")
	if rest:
		out.append(f"fill {x0} {y} {z0 + rows} {x0 + rest - 1} {y} {z0 + rows} {block}")
	return out


def side_for(n, per_block=1.0, least=8):
	"""Side of a square holding n things at per_block blocks of side each (pens, boxes, fields)."""
	import math
	return max(least, int(math.ceil(math.sqrt(n) * per_block)))
