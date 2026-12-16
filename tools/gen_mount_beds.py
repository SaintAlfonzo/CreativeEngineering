#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Writes the models, blockstates, loot tables and names of the 2x2 pet beds into Creative Compat.

    python3 tools/gen_mount_beds.py [--check]

Large Pet Bed (16 colors) and Hay Bed, pets/MountBedBlock, plan_pet_overhaul.md PET-36 and PET-52. No textures are made:
the models tile Domestication Innovation's pet bed textures and vanilla hay and planks at their own pixel size. One block
of the four carries the whole model (blocks may draw up to 32 pixels); which one depends on the facing, since the model
turns around the middle of its own block.
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / 'development/creativeCompat/src/main/resources'
COLORS = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple',
          'blue', 'brown', 'green', 'red', 'black']
DI = 'domesticationinnovation:block/pet_bed_'
# facing -> (y rotation, the part that draws); part = east half + 2 * south half
CARRIER = {'north': (0, 0), 'east': (90, 1), 'south': (180, 3), 'west': (270, 2)}


def box(a, b, **faces):
    """faces: north=(texture, [u1, v1, u2, v2], rotation or None)"""
    out = {}
    for side, (texture, uv, *rotation) in faces.items():
        out[side] = {'uv': uv, 'texture': '#' + texture}
        if rotation:
            out[side]['rotation'] = rotation[0]
    return {'from': a, 'to': b, 'faces': out}


def slab(y0, y1, sides, top, bottom, front=None):
    """A 32x32 slab from 16 pixel tiles; sides and front = (texture, v1, v2)."""
    out = []
    for x in (0, 16):
        for z in (0, 16):
            f = {'up': (top, [0, 0, 16, 16]), 'down': (bottom, [0, 0, 16, 16])}
            side = (sides[0], [0, sides[1], 16, sides[2]])
            if z == 0:
                f['north'] = (front[0], [0, front[1], 16, front[2]]) if front else side
            else:
                f['south'] = side
            f['west' if x == 0 else 'east'] = side
            out.append(box([x, y0, z], [x + 16, y1, z + 16], **f))
    return out


def large_bed():
    out = slab(0, 5, ('1', 11, 16), '1', '1', ('0', 11, 16))
    for z in (0, 16):                                   # side walls
        left = {'up': ('2', [0, 8, 16, 12], 90), 'west': ('1', [0, 8, 16, 11]), 'east': ('2', [16, 13, 0, 16])}
        right = {'up': ('2', [0, 12, 16, 8], 90), 'east': ('1', [0, 8, 16, 11]), 'west': ('2', [0, 13, 16, 16])}
        if z == 0:
            left['north'], right['north'] = ('0', [12, 8, 16, 11]), ('0', [0, 8, 4, 11])
        else:
            left['south'], right['south'] = ('0', [0, 8, 4, 11]), ('0', [16, 8, 12, 11])
        out += [box([0, 5, z], [4, 8, z + 16], **left), box([28, 5, z], [32, 8, z + 16], **right)]
    for x in (4, 12, 20):                               # back wall
        out.append(box([x, 5, 28], [x + 8, 8, 32], north=('2', [4, 13, 12, 16]), south=('1', [4, 4, 12, 7]),
                       up=('2', [4, 8, 12, 4])))
    rows = [(2, 12, 0, 10), (12, 22, 0, 10), (22, 28, 4, 10)]
    for x in (4, 12, 20):                               # cushion
        for z0, z1, v0, v1 in rows:
            f = {'up': ('bed', [0, v0, 8, v1])}
            if z0 == 2:
                f['north'] = ('bed', [8, 0, 16, 2])
            out.append(box([x, 5, z0], [x + 8, 7, z1], **f))
    return out


def hay_bed():
    return (slab(0, 3, ('planks', 0, 3), 'planks', 'planks')
            + slab(3, 7, ('hay', 12, 16), 'top', 'top'))


def half(elements):
    """The same bed at half size, for the item."""
    return [dict(e, **{'from': [v / 2 for v in e['from']], 'to': [v / 2 for v in e['to']]}) for e in elements]


def files():
    out = {}

    def put(path, data):
        out[RES / path] = json.dumps(data, indent='\t') + '\n'

    models = 'assets/creativecompat/models/'
    wood = {'0': DI + 'front', '1': DI + 'bottom', '2': DI + 'inside', 'particle': DI + 'front'}
    hay = {'planks': 'minecraft:block/oak_planks', 'hay': 'minecraft:block/hay_block_side', 'top': 'minecraft:block/hay_block_top',
           'particle': 'minecraft:block/hay_block_side'}
    for name, textures, elements in (('large_pet_bed', wood, large_bed()), ('hay_bed', hay, hay_bed())):
        put(models + f'block/{name}.json', {'parent': 'block/block', 'ambientocclusion': False, 'textures': textures, 'elements': elements})
        put(models + f'block/{name}_item.json', {'parent': 'block/block', 'textures': textures, 'elements': half(elements)})
        put(models + f'block/{name}_part.json', {'textures': {'particle': textures['particle']}})
    for block in [f'large_pet_bed_{c}' for c in COLORS] + ['hay_bed']:
        if block == 'hay_bed':
            model = item = 'hay_bed'
            put(models + 'item/hay_bed.json', {'parent': 'creativecompat:block/hay_bed_item'})
        else:
            seat = {'bed': DI + 'seat_' + block[len('large_pet_bed_'):]}
            model = block
            put(models + f'block/{block}.json', {'parent': 'creativecompat:block/large_pet_bed', 'textures': seat})
            put(models + f'item/{block}.json', {'parent': 'creativecompat:block/large_pet_bed_item', 'textures': seat})
        part_model = 'creativecompat:block/' + ('hay_bed_part' if block == 'hay_bed' else 'large_pet_bed_part')
        variants = {}
        for facing, (y, carrier) in CARRIER.items():
            for part in range(4):
                v = {'model': f'creativecompat:block/{model}' if part == carrier else part_model}
                if part == carrier and y:
                    v['y'] = y
                variants[f'facing={facing},part={part}'] = v
        put(f'assets/creativecompat/blockstates/{block}.json', {'variants': variants})
        put(f'data/creativecompat/loot_tables/blocks/{block}.json', {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': f'creativecompat:{block}'}],
            'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'creativecompat:{block}', 'properties': {'part': '0'}},
                           {'condition': 'minecraft:survives_explosion'}]}]})
    return out


def names():
    out = {f'block.creativecompat.large_pet_bed_{c}': 'Large ' + c.replace('_', ' ').title() + ' Pet Bed' for c in COLORS}
    out['block.creativecompat.hay_bed'] = 'Hay Bed'
    return out


def main():
    check = '--check' in sys.argv
    stale = 0
    for path, text in files().items():
        if path.exists() and path.read_text() == text:
            continue
        stale += 1
        if not check:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
    lang = RES / 'assets/creativecompat/lang/en_us.json'
    text = lang.read_text()
    missing = {k: v for k, v in names().items() if json.loads(text).get(k) != v}
    if missing and not check:
        body = text.rstrip()[:-1].rstrip()
        lang.write_text(body + ',\n' + ',\n'.join(f'  {json.dumps(k)}: {json.dumps(v)}' for k, v in missing.items()) + '\n}\n')
    print(f'{len(files())} files, {stale} {"stale" if check else "written"}, {len(missing)} names {"missing" if check else "added"}')
    return 1 if check and (stale or missing) else 0


if __name__ == '__main__':
    sys.exit(main())
