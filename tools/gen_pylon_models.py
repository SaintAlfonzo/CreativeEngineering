# SPDX-License-Identifier: GPL-3.0-only
# Generates Creative Engineering's pylon blockstates and models (axis, gap at index 0, rubber faces; plan_shocked_electrified R68, R69, R81).
# Run from the repo root: python3 tools/gen_pylon_models.py. Face mapping must match PylonBlock.face.
import json, os, sys
R = 'development/creativeEngineering/src/main/resources/assets/creativeengineering'
NS = 'creativeengineering'
MAX = 64
TIERS = ['lv', 'mv', 'hv']
AXES = ['x', 'y', 'z']
VEC = {'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
# texture right / up on each face with uv rotation 0 (FaceInfo + BlockFaceUV)
RIGHT = {'north': (-1, 0, 0), 'south': (1, 0, 0), 'west': (0, 0, 1), 'east': (0, 0, -1), 'up': (1, 0, 0), 'down': (1, 0, 0)}
UP = {'north': (0, 1, 0), 'south': (0, 1, 0), 'west': (0, 1, 0), 'east': (0, 1, 0), 'up': (0, 0, -1), 'down': (0, 0, 1)}
AXV = {'x': (1, 0, 0), 'y': (0, 1, 0), 'z': (0, 0, 1)}
neg = lambda v: tuple(-c for c in v)

def face_of(axis, upright):  # PylonBlock.face
    if axis == 'x': return {'east': 'up', 'west': 'down'}.get(upright, upright)
    if axis == 'z': return {'north': 'up', 'south': 'down'}.get(upright, upright)
    return upright

def rotation(face, axis):
    t = AXV[axis]
    for r, d in ((0, UP[face]), (90, RIGHT[face]), (180, neg(UP[face])), (270, neg(RIGHT[face]))):
        if d == t: return r
    raise ValueError((face, axis))

def box(axis, gap):
    f = [0, 0, 0]
    if gap: f['xyz'.index(axis)] = 1
    return f, [16, 16, 16]

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as fh:
        json.dump(data, fh, indent=2)
        fh.write('\n')

def side_model(tex, particle, face, axis, gap):
    f, t = box(axis, gap)
    fc = {'uv': [0, 0, 16, 15 if gap else 16], 'texture': '#side', 'cullface': face}
    r = rotation(face, axis)
    if r: fc['rotation'] = r
    return {'parent': 'block/block', 'textures': {'side': tex, 'particle': particle},
            'elements': [{'from': f, 'to': t, 'faces': {face: fc}}]}

def core_model(top, particle, axis, gap):
    f, t = box(axis, gap)
    pos = {'x': 'east', 'y': 'up', 'z': 'south'}[axis]
    negf = {'x': 'west', 'y': 'down', 'z': 'north'}[axis]
    faces = {pos: {'uv': [0, 0, 16, 16], 'texture': '#top', 'cullface': pos},
             negf: {'uv': [0, 0, 16, 16], 'texture': '#top'}}
    if not gap: faces[negf]['cullface'] = negf
    return {'parent': 'block/block', 'textures': {'top': top, 'particle': particle},
            'elements': [{'from': f, 'to': t, 'faces': faces}]}

def tex(name): return f'{NS}:block/pylon/{name}'

rest = '|'.join(str(i) for i in range(1, MAX))
for tier in TIERS + ['rubber']:
    for axis in AXES:
        for face in VEC:
            if face in {'x': ('east', 'west'), 'y': ('up', 'down'), 'z': ('north', 'south')}[axis]: continue
            for gap in (False, True):
                name = f'pylon/{tier}_{face}_{axis}' + ('_gap' if gap else '')
                part = tex(f'pylon_{tier}_side')
                write(f'{R}/models/block/{name}.json', side_model(part, part, face, axis, gap))
for tier in TIERS:
    for axis in AXES:
        for gap in (False, True):
            write(f'{R}/models/block/pylon/{tier}_core_{axis}' + ('_gap' if gap else '') + '.json',
                  core_model(tex(f'pylon_{tier}_top'), tex(f'pylon_{tier}_side'), axis, gap))
    parts = []
    for axis in AXES:
        for gap in (False, True):
            idx = '0' if gap else rest
            g = '_gap' if gap else ''
            parts.append({'when': {'axis': axis, 'index': idx}, 'apply': {'model': f'{NS}:block/pylon/{tier}_core_{axis}{g}'}})
            for upright in ('north', 'east', 'south', 'west'):
                face = face_of(axis, upright)
                for ins in (False, True):
                    t = 'rubber' if ins else tier
                    parts.append({'when': {'axis': axis, 'index': idx, f'insulated_{upright}': str(ins).lower()},
                                  'apply': {'model': f'{NS}:block/pylon/{t}_{face}_{axis}{g}'}})
    write(f'{R}/blockstates/pylon_{tier}.json', {'multipart': parts})
print('ok')
