#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes the plots of the temperature test world (temperature #162): one command per line, relative to the origin.

/cdevplots temperature [x y z] (Creative Devtools, plots/PlotCommand.java) runs them in any world;
tools/test_world/build_temperature_world.sh saves a superflat with them. Edit the plots here, then rerun:
    python3 tools/test_world/gen_temperature_plots.py
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "development/creativeDevtools/src/main/resources/data/creativedevtools/plots/temperature.mcfunction")

# y 0 is the ground's top block, people stand at y 1
LINES = []
BOX = [0, 0, 0, 0]


def cmd(s):
    LINES.append(s)


def at(x, y, z):
    BOX[0], BOX[1] = min(BOX[0], x), min(BOX[1], z)
    BOX[2], BOX[3] = max(BOX[2], x), max(BOX[3], z)
    return f"~{x} ~{y} ~{z}"


def put(x, y, z, block):
    cmd(f"setblock {at(x, y, z)} {block if ':' in block else 'minecraft:' + block}")


def fill(x0, y0, z0, x1, y1, z1, block, mode=""):
    cmd(f"fill {at(x0, y0, z0)} {at(x1, y1, z1)} {block if ':' in block.split('[')[0] else 'minecraft:' + block}{' ' + mode if mode else ''}")


def sign(x, z, *lines, y=1, run=None, rot=0):
    """A sign facing south (rot 0); run = a command its click runs."""
    assert len(lines) <= 4, lines
    parts = []
    for i, text in enumerate(lines):
        assert len(text) <= 19, (len(text), text)
        t = {"text": text}
        if i == 0 and run:
            t["clickEvent"] = {"action": "run_command", "value": run}
        if run:
            t["color"] = "dark_blue"
        parts.append(f"Text{i + 1}:'" + json.dumps(t, separators=(",", ":")).replace("'", "\\'") + "'")
    put(x, y, z, f"oak_sign[rotation={rot}]{{{','.join(parts)}}}")


def ground():
    fill(-2, 0, -2, 61, 0, 62, "smooth_stone")
    fill(62, 0, -2, 125, 0, 62, "smooth_stone")


def controls():
    """Signs that change season, time and weather: click to run (operator not needed, signs run as level 2)."""
    sign(2, 0, "TEMPERATURE", "click the signs", "below to change", "the weather")
    rows = [
        ("Mid winter", "/season set MID_WINTER"), ("Mid spring", "/season set MID_SPRING"),
        ("Mid summer", "/season set MID_SUMMER"), ("Mid autumn", "/season set MID_AUTUMN"),
        ("Noon", "/time set noon"), ("Midnight", "/time set midnight"),
        ("Clear", "/weather clear"), ("Rain or snow", "/weather rain"), ("Thunder", "/weather thunder"),
    ]
    for i, (name, run) in enumerate(rows):
        sign(5 + 2 * i, 0, "[ " + name + " ]", run=run)
    more = [
        ("Survival", "/gamemode survival @p"), ("Creative", "/gamemode creative @p"),
        ("Thermometer", "/give @p cold_sweat:thermometer"), ("Show the room", "/elementstemp room"),
        ("Read here", "/elementstemp"), ("Spicy", "/effect give @p creativeatmosphere:spicy 60"),
        ("Clear effects", "/effect clear @p"), ("Goat fur coat", "/give @p cold_sweat:goat_fur_chestplate"),
        ("Waterskin", "/give @p cold_sweat:filled_waterskin"),
    ]
    for i, (name, run) in enumerate(more):
        sign(25 + 2 * i, 0, "[ " + name + " ]", run=run)


def snow(x, z):
    sign(x, z, "SNOW PILES", "1 to 8 layers,", "then 2, 3 and 6", "blocks deep")
    for i in range(8):
        put(x + i, 1, z - 3, f"snow[layers={i + 1}]")
    for i, deep in enumerate((2, 3, 6)):
        fill(x + 5 * i, 1, z - 9, x + 3 + 5 * i, deep, z - 6, "snow[layers=8]")
    sign(x + 14, z - 2, "Without warm boots", "you stand at half", "the pile; boots", "keep you on top")
    sign(x + 16, z - 2, "A fall of over", "7 blocks goes in", "deeper; under it", "you stop on top")


def powder(x, z):
    sign(x, z, "POWDER SNOW", "walk sideways,", "climb slowly on", "a side, low jumps")
    fill(x, -1, z - 5, x + 3, 0, z - 2, "powder_snow")
    fill(x + 5, 1, z - 5, x + 8, 1, z - 2, "powder_snow")
    for i in range(3):
        fill(x + 10 + i, 1, z - 5, x + 10 + i, 1 + i, z - 2, "powder_snow")


def water(x, z):
    names = [("plain", None), ("over magma", "magma_block"), ("over a campfire", "campfire[lit=true]"), ("beside blue ice", "blue_ice"), ("over lava", "lava")]
    sign(x, z, "WATER", "warmer over heat,", "colder by ice;", "wet stays cold")
    for i, (name, below) in enumerate(names):
        a = x + 5 * i
        fill(a, -1, z - 6, a + 3, 0, z - 3, "smooth_stone")
        fill(a + 1, -2, z - 5, a + 2, -2, z - 4, "smooth_stone")
        if below == "blue_ice":
            fill(a + 1, 0, z - 6, a + 2, 0, z - 6, "blue_ice")
        elif below == "lava":
            fill(a + 1, -3, z - 5, a + 2, -3, z - 4, "lava")
        elif below:
            fill(a + 1, -2, z - 5, a + 2, -2, z - 4, below)
        if below == "lava":
            fill(a + 1, -2, z - 5, a + 2, -2, z - 4, "stone")
        fill(a + 1, -1, z - 5, a + 2, 0, z - 4, "water")
        sign(a + 1, z - 2, *(["Water"] + [name]))
    sign(x + 22, z, "WETNESS", "any water 25%", "one block 50%", "eyes under 100%")


def floors(x, z):
    sign(x, z, "HEATED FLOORS", "magma under 0, 1", "2 and 3 blocks:", "hot warm mild off")
    for i in range(4):
        a = x + 5 * i
        fill(a, -5, z - 6, a + 3, 0, z - 3, "stone")
        fill(a, -1 - i, z - 6, a + 3, -1 - i, z - 3, "magma_block")
        sign(a + 1, z - 2, f"{i} between")


def magma(x, z):
    sign(x, z, "MAGMA AIR", "on it burning,", "beside hot, then", "warm to 5 blocks")
    put(x + 1, 1, z - 3, "magma_block")
    put(x + 1, 0, z - 5, "magma_block")
    for i in range(6):
        put(x + 2 + i, 0, z - 3, ["red", "orange", "yellow", "yellow", "lime", "light_gray"][i] + "_concrete")


CLOTHES = [
    ("Warm", "leather", "minecraft:leather_{}"),
    ("Very warm", "goat fur", "cold_sweat:goat_fur_{}"),
    ("Cool", "iron", "minecraft:iron_{}"),
    ("Cool, strong", "diamond", "minecraft:diamond_{}"),
    ("Temperate", "netherite", "minecraft:netherite_{}"),
    ("Temperate", "felsic", "felsic_gear:felsic_{}"),
    ("Immune", "dragon", "dragonloot:dragon_{}"),
    ("Slime, warm", "slime", "immersive_armors:slime_{}"),
    ("Less rain cold", "prismarine", "immersive_armors:prismarine_{}"),
    ("Slightly cool", "bone", "immersive_armors:bone_{}"),
]


def clothes(x, z):
    sign(x, z, "CLOTHING", "right click a", "stand to take", "its armor")
    for i, (kind, name, form) in enumerate(CLOTHES):
        a = x + 2 + 3 * i
        items = []
        for slot in ("boots", "leggings", "chestplate", "helmet"):
            items.append('{id:"%s",Count:1b}' % form.format(slot))
        cmd(f"summon minecraft:armor_stand {at(a, 1, z - 3)} {{ShowArms:1b,ArmorItems:[{','.join(items)}]}}")
        sign(a, z - 1, kind, "(" + name + ")")


def hut(x, z, w, h, d, name, *text, roof="stone", inside=()):
    """A closed stone room of w x h x d blocks of air with a door to the south."""
    fill(x, 0, z - d - 1, x + w + 1, h + 1, z, "stone", "hollow")
    if roof != "stone":
        fill(x + 1, h + 1, z - d, x + w, h + 1, z - 1, roof)
    door = x + (w + 1) // 2
    put(door, 1, z, "oak_door[half=lower,facing=north]")
    put(door, 2, z, "oak_door[half=upper,facing=north]")
    for dx, dy, dz, block in inside:
        put(x + 1 + dx, 1 + dy, z - d + dz, block)
    sign(door + 1, z + 1, name, *text)


def rooms(x, z):
    sign(x, z + 4, "ROOMS", "read one with", "/elementstemp room", "walls show blue")
    hut(x, z, 5, 3, 5, "Closed hut", "no heater:", "1.25 levels", "milder")
    hut(x + 9, z, 5, 3, 5, "One campfire", "warm in winter", inside=[(0, 0, 0, "campfire[lit=true]")])
    hut(x + 18, z, 5, 3, 5, "Blue ice", "cools a warm", "room", inside=[(0, 0, 0, "blue_ice"), (1, 0, 0, "blue_ice")])
    hut(x + 27, z, 5, 3, 5, "Glass roof", "still a room", roof="glass")
    hut(x + 36, z, 5, 3, 5, "Leaves roof", "no room", roof="oak_leaves[persistent=true]")
    z2 = z - 12
    hut(x, z2, 16, 6, 14, "Hall, one campfire", "1344 blocks:", "a seventh of", "its heat", inside=[(1, 0, 1, "campfire[lit=true]")])
    hut(x + 20, z2, 16, 9, 16, "Too big", "2304 blocks:", "over the limit,", "only a roof", inside=[(1, 0, 1, "campfire[lit=true]")])
    fill(x + 39, 4, z2 - 8, x + 46, 4, z2 - 1, "oak_planks")
    for px, pz in ((39, 8), (46, 8), (39, 1), (46, 1)):
        fill(x + px, 1, z2 - pz, x + px, 3, z2 - pz, "oak_fence")
    sign(x + 43, z2 + 1, "Only a roof", "half a level", "milder, dry")


def machines(x, z):
    """Rooms with a Hearth, a Boiler and an Icebox, fed by a hopper; the lever on the wall turns each off."""
    for i, (name, block, fuel, top) in enumerate([
            ("Hearth", "hearth_bottom", "minecraft:coal", True), ("Boiler", "boiler", "minecraft:coal", False),
            ("Icebox", "icebox", "minecraft:snow_block", False)]):
        a = x + 10 * i
        hut(a, z, 6, 4, 6, name, "heats its room" if name != "Icebox" else "cools its room", "lever: off")
        bx, bz = a + 3, z - 6
        if top:
            put(bx, 2, bz, "cold_sweat:hearth_top[facing=south]")
        put(bx, 1, bz, f"cold_sweat:{block}[facing=south]")
        put(bx + 1, 1, bz, 'hopper[facing=west]{Items:[{Slot:0b,id:"%s",Count:64b},{Slot:1b,id:"%s",Count:64b},{Slot:2b,id:"%s",Count:64b}]}' % (fuel, fuel, fuel))
        put(bx - 1, 1, bz, "lever[face=floor,facing=north]")


def glass(x, z):
    sign(x, z, "GLASS", "frosts in cold,", "fast in freezing;", "honeycomb stops it")
    for i, g in enumerate(("glass", "red_stained_glass", "light_blue_stained_glass")):
        fill(x + 3 * i, 1, z - 4, x + 1 + 3 * i, 2, z - 4, g)
    fill(x + 9, 1, z - 4, x + 11, 2, z - 4, "glass_pane[east=true,west=true]")


def ice(x, z):
    sign(x, z, "ICICLES", "landing hurts and", "breaks 1 to 4 by", "the fall")
    for i in range(3):
        a = x + 2 * i
        put(a, 1, z - 3, "immersive_weathering:icicle[vertical_direction=up,thickness=base]")
        put(a, 2, z - 3, "immersive_weathering:icicle[vertical_direction=up,thickness=middle]")
        put(a, 3, z - 3, "immersive_weathering:icicle[vertical_direction=up,thickness=frustum]")
        put(a, 4, z - 3, "immersive_weathering:icicle[vertical_direction=up,thickness=tip]")
    put(x + 7, 1, z - 3, "frostbittenbackport:ice_crystal[facing=up]")
    put(x + 8, 1, z - 3, "frostbittenbackport:ice_crystal[facing=up]")


def main():
    ground()
    controls()
    snow(2, 14)
    powder(22, 14)
    water(40, 14)
    floors(68, 14)
    magma(92, 14)
    glass(104, 14)
    ice(104, 6)
    clothes(2, 20)
    rooms(2, 56)
    machines(56, 56)
    text = ["# SPDX-License-Identifier: GPL-3.0-only",
            "# Written by tools/test_world/gen_temperature_plots.py; do not edit.",
            "#box " + " ".join(map(str, BOX))] + LINES
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        f.write("\n".join(text) + "\n")
    print(f"{len(LINES)} commands, box {BOX}")


if __name__ == "__main__":
    main()
