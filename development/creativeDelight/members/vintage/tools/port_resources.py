#!/usr/bin/env python3
"""Copy Vintage Delight 0.1.6's assets and data into the port and convert them to 1.19.2 Forge formats.

    python3 tools/port_resources.py            (run from anywhere; rewrites src/main/resources/{assets,data})

Sources: the upstream 0.1.6 jar (MIT), read directly, plus files from the KOTS 0.3.1 jar (GPL-3.0): the Cucumber
Dough texture and model (its recipes are written below) and the block loot of Magic Peanut, Smooth Salt Block,
Vine Tile, Cheese Wheel, Cheese Pizza and Meat Pizza. Plan: feature_writeup/vintage_delight.md.

  * purged: every file and entry naming the gearo berry, the Dehydrated effect (lang, effect icon) or the pitcher
    plant (S1, S3, S8); the 1.20-only sniffer_diggable_block tag; the Galosphere / Spelunkery recipes; the Diet tags
  * not shipped: the biome modifiers of the four wild plants (the pack places them; salt_patch stays); the seven
    chest-loot GLMs and their global_loot_modifiers entries (the tables ship, wired to nothing; the straw modifier
    stays, in the fragment data/vintagedelight/glm_entries.json); the chests/mixed_seeds table loses its 1.20 armor trim pool
  * KOTS jar ids: the separate mason_jar / *_mason_jar items are gone; the jar item is the block's own item, so every
    reference is renamed to the block id (vintagedelight:mason_jar -> empty_mason_jar, relish_mason_jar -> relish_jar,
    sweet_berry_mason_jar -> sweet_berry_jam_jar, ...)
  * KOTS Cucumber Dough: cucumber + #forge:dough -> 2 dough; the knife cuts the dough (not the cucumber) into noodles
  * recipes: century egg takes #forge:eggs (was the sniffer egg); Goblin's Piss takes a fermented spider eye (was a
    gearo berry); no 1.20 'category' / 'show_notification'
  * upstream id bugs fixed: Frost Fermenta's minecraft:rotten_tomato -> farmersdelight:rotten_tomato; the
    pickled_ghost_pepper potato cannon type names vintagedelight:pickled_pepper
  * worldgen: wild cucumbers stand on #minecraft:dirt (was dirt, grass, coarse dirt, sand, red sand); the magic vine
    tree uses KOTS's switchable vintagedelight:configurable_alter_ground decorator and 1.19.2 leaf states
  * Moonlight soft fluids: 1.19.2 texture ids (no 'block/'), KOTS jar ids, no gearo jam; honey_vd holds the honey jar
    (upstream lists the apple sauce bottle and jar)
  * worldgen: the farmersdelight:biome_tag filter key is 'biome_tag' (upstream 'tag')
  * advancements: not ported (the pack has no advancements, design rule DR-C14, plan_rules_fixes.md V-03)
  * loot tables lose 'random_sequence'; lang: purged keys out, jar item keys moved to the block keys, the fermenting
    jar is named Pickling Jar (S7), 1.19.2 creative tab key, KOTS keys (cucumber dough, ghost pepper soil tooltip)
  * new: block tag #vintagedelight:ghost_pepper_soil (soul soil; the pack adds the rest)
At the end it lists every item id and tag a recipe, loot table or tag names that the pack's last dumps do not know
(kubejs/exported), and fails if a purged name is left anywhere.
"""
import json
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import re
import shutil
import sys
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
MOD = os.path.dirname(HERE)
INSTANCE = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(MOD))))
JAR = os.path.expanduser('~/.local/share/atlauncher/downloads/vintagedelight-0.1.6.jar')
KOTS = os.path.expanduser('~/.local/share/atlauncher/downloads/vintagedelight-kots-0.3.1.jar')
OUT = os.path.join(MOD, 'src', 'main', 'resources')
OWN = os.path.join(MOD, 'src', 'own')  # pack-owned files laid over the output (own_files)
NS = 'vintagedelight'

PURGED = re.compile(r'gearo|dehydrat|pitcher|sniffer', re.I)

# KOTS jar rename: upstream item id -> the jar block's id (the one item per jar)
JAR_IDS = {
    'mason_jar': 'empty_mason_jar',
    'relish_mason_jar': 'relish_jar',
    'apple_sauce_mason_jar': 'apple_sauce_jar',
    'honey_mason_jar': 'honey_jar',
    'sweet_berry_mason_jar': 'sweet_berry_jam_jar',
    'glow_berry_mason_jar': 'glow_berry_jam_jar',
    'pepper_jam_mason_jar': 'pepper_jam_jar',
    'nut_mash_mason_jar': 'nut_mash_jar',
    'vinegar_mason_jar': 'vinegar_jar',
}

SKIP_PREFIXES = (
    'META-INF/', 'net/', '.cache/', 'pack.mcmeta', 'logo.png', 'vintagedelight.',
    'data/diet/',
    'data/vintagedelight/advancements/',  # no advancements in the pack (DR-C14, V-03)
    'data/vintagedelight/recipes/integration/',  # Galosphere and Spelunkery only
    'assets/vintagedelight/textures/mob_effect/',  # the Dehydrated icon
)
SKIP_FILES = {
    'data/minecraft/tags/blocks/sniffer_diggable_block.json',  # 1.20 tag
    'data/vintagedelight/recipes/cutting/cucumber_cutting.json',  # KOTS: the dough is cut, not the cucumber
    # the empty jar's sprite is under empty_mason_jar already
    'assets/vintagedelight/models/item/mason_jar.json',
    # upstream leftovers that name nothing registered: a typo'd model, a stray blockstate, models of unshipped ores
    'assets/vintagedelight/models/item/vinega_jar.json',
    'assets/vintagedelight/blockstates/nut_mash_mason_jar.json',
    'assets/vintagedelight/models/item/salt_ore.json',
    'assets/vintagedelight/models/item/deepslate_salt_ore.json',
}
KEEP_MODIFIERS = {'salt_patch'}


def skipped(path):
    base = path.rsplit('/', 1)[-1]
    if path.endswith('/') or path.startswith(SKIP_PREFIXES) or path in SKIP_FILES:
        return True
    if PURGED.search(base):
        return True
    if path.startswith('data/vintagedelight/forge/biome_modifier/') and base[:-5] not in KEEP_MODIFIERS:
        return True
    if path.startswith('data/vintagedelight/loot_modifiers/add_loot_'):
        return True
    return False


def out_path(path):
    """Item models of the old *_mason_jar items become the jar block item's model (same 2D sprite)."""
    if path.startswith('assets/vintagedelight/models/item/'):
        base = path.rsplit('/', 1)[-1][:-5]
        if base in JAR_IDS and base != 'mason_jar':
            return f'assets/vintagedelight/models/item/{JAR_IDS[base]}.json'
    return path


def rename_ids(text):
    for old, new in JAR_IDS.items():
        text = text.replace(f'"{NS}:{old}"', f'"{NS}:{new}"')
    return text


def drop_purged(value):
    """Removes list entries (and dict values) that name a purged thing; returns None if the whole value goes."""
    if isinstance(value, str):
        return None if PURGED.search(value) else value
    if isinstance(value, list):
        out = []
        for v in value:
            r = drop_purged(v)
            if r is not None:
                out.append(r)
        return out
    if isinstance(value, dict):
        if any(isinstance(v, str) and PURGED.search(v) for v in value.values()):
            return None
        out = {}
        for k, v in value.items():
            r = drop_purged(v)
            if r is None:
                return None
            out[k] = r
        return out
    return value


def convert_recipe(name, d):
    d.pop('category', None)
    d.pop('show_notification', None)
    if name == 'fermenting/century_egg_from_fermenting':
        d['ingredients'] = [{'tag': 'forge:eggs'} if i.get('item') == 'minecraft:sniffer_egg' else i for i in d['ingredients']]
    if name == 'fermenting/goblins_piss':
        d['ingredients'] = [{'item': 'minecraft:fermented_spider_eye'} if i.get('item') == f'{NS}:gearo_berry' else i
                            for i in d['ingredients']]
    if name == 'fermenting/frost_fermenta':
        # upstream names minecraft:rotten_tomato, which does not exist; FD's rotten tomato is meant
        d['ingredients'] = [{'item': 'farmersdelight:rotten_tomato'} if i.get('item') == 'minecraft:rotten_tomato' else i
                            for i in d['ingredients']]
    if d.get('type') == 'farmersdelight:cooking':
        d.setdefault('cookingtime', 200)
    return d


def convert_tag(d):
    d['values'] = [v for v in d['values'] if not PURGED.search(v if isinstance(v, str) else v.get('id', ''))]
    # upstream's #forge:protein names #forge:protein/peanut, which nothing defines; a missing required reference would
    # fail the whole forge:protein tag for every mod, so the reference is optional
    d['values'] = [{'id': v, 'required': False} if v == '#forge:protein/peanut' else v for v in d['values']]
    return d if d['values'] else None


def convert_loot(name, d):
    d.pop('random_sequence', None)
    if name == 'chests/mixed_seeds':
        # the second pool is a single 1.20 eye armor trim template
        d['pools'] = [p for p in d['pools'] if 'armor_trim' not in json.dumps(p)]
    return d


def convert_advancement(d):
    d.pop('sends_telemetry_event', None)
    criteria = {}
    for key, c in d['criteria'].items():
        if PURGED.search(json.dumps(c)):
            continue
        cond = c.get('conditions', {})
        if c.get('trigger') == 'minecraft:placed_block' and isinstance(cond.get('location'), list):
            blocks = [x['block'] for x in cond['location'] if x.get('condition') == 'minecraft:block_state_property']
            c['conditions'] = {'block': blocks[0]}
        if cond.get('items') == [{'tag': f'{NS}:jam_jars'}]:  # upstream names a tag that does not exist
            cond['items'] = [{'tag': 'forge:jam_jars'}]
        criteria[key] = c
    d['criteria'] = criteria
    if 'requirements' in d:
        d['requirements'] = [[k for k in r if k in criteria] for r in d['requirements']]
        d['requirements'] = [r for r in d['requirements'] if r]
    icon = d.get('display', {}).get('icon', {})
    if PURGED.search(icon.get('item', '')):
        icon['item'] = f'{NS}:sweet_berry_jam_jar'
    return d


def convert_configured_feature(name, d):
    if name == 'patch_wild_cucumbers':
        for part in ('primary_feature', 'secondary_feature'):
            preds = d['config'][part]['placement'][0]['predicate']['predicates']
            d['config'][part]['placement'][0]['predicate']['predicates'] = [
                {'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:dirt', 'offset': [0, -1, 0]}
                if p.get('offset') == [0, -1, 0] else p for p in preds]
    if name == 'patch_salt':
        # The beach salt patch lays The Salt's raw rock salt block under its layers (item_merges.md;
        # seasoning #31, SQ-SALT-04), and its layers also stand on the pack's grass-like soils. Salt is a Creative
        # Delight member too, so the block is registered whenever this one is.
        d['config']['secondary_feature']['feature']['config']['to_place']['state']['Name'] = 'salt:raw_rock_salt_block'
        preds = d['config']['primary_feature']['placement'][0]['predicate']['predicates']
        d['config']['primary_feature']['placement'][0]['predicate']['predicates'] = [
            {'type': 'minecraft:any_of', 'predicates': [
                p, {'type': 'minecraft:matching_block_tag', 'offset': [0, -1, 0],
                    'tag': 'creativeworldgen:worldgen/grass_like_soils'}]}
            if p.get('offset') == [0, -1, 0] else p for p in preds]
    if name == 'magic_vine_tree':
        # 1.19.2 leaves have no waterlogged property
        d['config']['foliage_provider']['state'].get('Properties', {}).pop('waterlogged', None)
        for dec in d['config']['decorators']:
            if dec['type'] == 'minecraft:alter_ground':
                dec['type'] = f'{NS}:configurable_alter_ground'
    return d


def convert_soft_fluid(name, d):
    for key in ('still_texture', 'flowing_texture'):
        if key in d:
            d[key] = d[key].replace('moonlight:block/soft_fluids/', 'moonlight:soft_fluids/')
    if name == 'honey_vd':
        # upstream copy-paste of apple_sauce (vintageport #9): the honey jar holds honey, drunk as a honey bottle, with
        # Moonlight's honey look and name. The bottle stays Moonlight's own honey fluid.
        d = {
            'containers': [{'filled': [f'{NS}:honey_jar'], 'empty': f'{NS}:empty_mason_jar', 'capacity': 3}],
            'flowing_texture': 'moonlight:soft_fluids/honey_liquid',
            'food': {'divider': 1, 'item': 'minecraft:honey_bottle'},
            'from_mod': NS,
            'still_texture': 'moonlight:soft_fluids/honey_liquid',
            'tint_method': 'no_tint',
            'translation_key': 'fluid.supplementaries.honey',
        }
    # Mason jars only (dishes/jams #1, owner): a jar holds one bottle's worth, and the jam, relish, nut mash,
    # vinegar and apple sauce bottles are removed or merged items, so their bottle containers go and the jar is the
    # food item
    gone = {f'{NS}:{b}' for b in ('sweet_berry_jam_bottle', 'glow_berry_jam_bottle', 'pepper_jam_bottle',
                                  'relish_bottle', 'nut_mash_bottle', 'vinegar_bottle', 'apple_sauce_bottle')}
    jar = None
    kept = []
    for c in d.get('containers', []):
        if any(f in gone for f in c.get('filled', [])):
            continue
        if c.get('empty') == f'{NS}:empty_mason_jar':
            c['capacity'] = 1
            jar = c['filled'][0]
        kept.append(c)
    d['containers'] = kept
    food = d.get('food')
    if food and jar and (food.get('item') in gone or food.get('item') == jar):
        d['food'] = {'divider': 1, 'item': jar}
    return d


def convert_placed_feature(d):
    # farmersdelight:biome_tag reads 'biome_tag' in FD 1.2.4; upstream writes 'tag' (vintage_delight.md 2.1)
    for mod in d.get('placement', []):
        if mod.get('type') == 'farmersdelight:biome_tag' and 'tag' in mod:
            mod['biome_tag'] = mod.pop('tag')
    return d


def load_lang(raw):
    text = raw.decode('utf-8')
    text = '\n'.join(line for line in text.splitlines() if not line.strip().startswith('//'))
    text = re.sub(r',(\s*})', r'\1', text)
    return json.loads(text)


def convert_lang(d, english):
    out = {}
    for k, v in d.items():
        if PURGED.search(k) or k.startswith('item.minecraft.'):
            continue
        m = re.fullmatch(r'item\.vintagedelight\.([a-z_]+)', k)
        if m and m.group(1) in JAR_IDS:
            if m.group(1) == 'mason_jar':
                continue  # block.vintagedelight.empty_mason_jar names the empty jar
            k = f'block.{NS}.{JAR_IDS[m.group(1)]}'
        if english:
            v = v.replace('Fermenting Jar', 'Pickling Jar')
        out[k] = v
    if 'creativetab.vintage_tab' in out:
        out[f'itemGroup.{NS}_tab'] = out.pop('creativetab.vintage_tab')
    if english:
        out[f'item.{NS}.cucumber_dough'] = 'Cucumber Dough'
        out[f'item.{NS}.ghost_pepper.planting_soil'] = 'Plant on Soul Soil, Rich Soul Soil or Fertile Soul Soil'
        out[f'item.{NS}.mixed_seeds'] = 'Mixed Seeds'
        out[f'item.{NS}.mixed_seeds.tooltip'] = 'Plants a random crop'
    return out


def write_json(rel, d):
    path = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')


def kots_files():
    with zipfile.ZipFile(KOTS) as jar:
        for rel in ('assets/vintagedelight/textures/item/cucumber_dough.png', 'assets/vintagedelight/models/item/cucumber_dough.json'):
            out = os.path.join(OUT, rel)
            os.makedirs(os.path.dirname(out), exist_ok=True)
            open(out, 'wb').write(jar.read(rel))
        # KOTS block loot for blocks 0.1.6 ships none for (vintageport #18): the first three drop themselves, the
        # wheel and pizzas drop their remaining slices (4 at bites 0 down to 1 at bites 3)
        for block in ('magic_peanut', 'smooth_salt_block', 'vine_tile', 'cheese_wheel', 'cheese_pizza', 'meat_pizza'):
            d = json.loads(jar.read(f'data/{NS}/loot_table/blocks/{block}.json'))
            write_json(f'data/{NS}/loot_tables/blocks/{block}.json', convert_loot('blocks/' + block, d))
    write_json(f'data/{NS}/recipes/cucumber_dough.json', {
        'type': 'minecraft:crafting_shapeless',
        'ingredients': [{'item': f'{NS}:cucumber'}, {'tag': 'forge:dough'}],
        'result': {'item': f'{NS}:cucumber_dough', 'count': 2},
    })
    write_json(f'data/{NS}/recipes/cutting/cucumber_dough_cutting.json', {
        'type': 'farmersdelight:cutting',
        'ingredients': [{'item': f'{NS}:cucumber_dough'}],
        'result': [{'item': f'{NS}:cucumber_noodles'}],
        'tool': {'tag': 'forge:tools/knives'},
    })
    write_json(f'data/{NS}/tags/blocks/ghost_pepper_soil.json', {'replace': False, 'values': ['minecraft:soul_soil']})
    # Mixed Seeds (pack addition, -10; vintage_delight.md 2.3a): upstream ships only the texture. The plant list tag
    # ships empty; the pack fills it.
    write_json(f'assets/{NS}/models/item/mixed_seeds.json',
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/mixed_seeds'}})
    write_json(f'data/{NS}/tags/items/mixed_seeds_plants.json', {'replace': False, 'values': []})


def own_ids():
    items, blocks = set(), set()
    src = os.path.join(MOD, 'src/main/java/net/ribs/vintagedelight')
    for line in open(os.path.join(src, 'item/ModItems.java')):
        for m in re.finditer(r'ITEMS\.register\("([a-z_]+)"', line):
            items.add(f'{NS}:' + m.group(1))
        m = re.search(r'hat\("([a-z_]+)"\)', line)
        if m and 'private' not in line:
            items.add(f'{NS}:{m.group(1)}_chefs_hat')
    for line in open(os.path.join(src, 'block/ModBlocks.java')):
        m = re.search(r'(registerBlock|BLOCKS\.register)\("([a-z_]+)"', line)
        if m:
            blocks.add(f'{NS}:' + m.group(2))
            if m.group(1) == 'registerBlock':
                items.add(f'{NS}:' + m.group(2))
    # The pack jam line (jam/PackJams.java, resources from tools/gen_pack_jams.py)
    import gen_pack_jams as g
    for name, _, _, new_jar, _ in g.JAMS:
        ids = [f'{name}_jam_block', f'{name}_jello_block', f'{name}_jello']
        if new_jar:
            ids.append(f'{name}_jam_jar')
        items.update(f'{NS}:{i}' for i in ids)
        blocks.update(f'{NS}:{i}' for i in ids if not i.endswith('_jello'))
        for c in (f'{name}_cauldron', f'{name}_jam_cauldron', f'{name}_jello_cauldron'):
            items.add(f'{NS}:{c}')
            blocks.add(f'{NS}:{c}')
    items.add(f'{NS}:nut_milk_jar')
    blocks.add(f'{NS}:nut_milk_jar')
    blocks.update(f'{NS}:fd_{f}_jam_jar' for f in g.FD_JAMS)
    return items, blocks


def own_tags(kind):
    tags = set()
    root = os.path.join(OUT, 'data')
    for ns in os.listdir(root):
        base = os.path.join(root, ns, 'tags', kind)
        for r, _, files in os.walk(base):
            for f in files:
                tags.add(f'{ns}:' + os.path.relpath(os.path.join(r, f), base)[:-5])
    return tags


def check_refs():
    """Item ids and tags named in recipes, loot tables and item tags that neither the pack's dumps nor the port know."""
    exported = os.path.join(INSTANCE, 'kubejs/exported')
    entries = json.load(open(os.path.join(exported, 'display_names.json')))['entries']
    names = {e['id'] for group in entries.values() for e in group}
    item_tags = set(json.load(open(os.path.join(exported, 'tags/item_tags.json'))))
    items, blocks = own_ids()
    item_tags |= own_tags('items')
    missing = []
    data = os.path.join(OUT, 'data')
    for root, _, files in os.walk(data):
        rel_root = os.path.relpath(root, data)
        if not any(s in rel_root for s in ('/recipes', '/loot_tables', '/tags/items', 'potato_cannon', 'moonlight')):
            continue
        for f in files:
            rel = os.path.join(rel_root, f)
            text = open(os.path.join(root, f)).read()
            conditional = '"forge:mod_loaded"' in text
            refs = re.findall(r'"(item|tag|name|id)":\s*"([^"]+)"', text)
            if '/tags/items' in rel_root or 'potato_cannon' in rel_root or 'moonlight' in rel_root:
                refs += [('item', v) for v in re.findall(r'"([a-z0-9_]+:[a-z0-9_/]+)"', text)]
            for kind, ref in refs:
                if kind == 'name' and ('/loot_tables' not in rel_root or ':' not in ref):
                    continue
                if kind == 'id' or ':' not in ref:
                    continue
                if ref.startswith('#'):
                    kind, ref = 'tag', ref[1:]
                known = (ref in item_tags) if kind == 'tag' else (ref in names or ref in items)
                if not known and ref.startswith(('moonlight:', 'minecraft:soft_fluids')):
                    known = True
                if not known:
                    missing.append(f'{rel}: {kind} {ref}' + (' (mod_loaded-gated)' if conditional else ''))
    return sorted(set(missing))



def own_files():
    """Pack-owned files in src/own (same layout as resources), laid over the converted output last: a new file is
    copied; a tag file that already exists gets its values appended (no duplicates); a lang file gets its keys set.
    Holds the -09 grape and cherry jam jars (dishes/jams #4) so a rerun of this script keeps them."""
    for root, _, files in os.walk(OWN):
        for f in files:
            src = os.path.join(root, f)
            rel = os.path.relpath(src, OWN)
            dst = os.path.join(OUT, rel)
            if os.path.exists(dst) and f.endswith('.json') and ('/tags/' in rel or '/lang/' in rel):
                cur = json.load(open(dst, encoding='utf-8'))
                add = json.load(open(src, encoding='utf-8'))
                if '/tags/' in rel:
                    cur['values'] = cur.get('values', []) + [v for v in add['values'] if v not in cur.get('values', [])]
                else:
                    cur.update(add)
                write_json(rel, cur)
            else:
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(src, dst)


def main():
    for sub in ('assets', 'data'):
        shutil.rmtree(os.path.join(OUT, sub), ignore_errors=True)
    counts = {}
    with zipfile.ZipFile(JAR) as jar:
        for path in jar.namelist():
            if skipped(path):
                continue
            raw = jar.read(path)
            kind = path.split('/')[2] if path.startswith('data/') and path.count('/') > 2 else path.split('/')[0]
            name = path.rsplit('/', 1)[-1][:-5]
            if not path.endswith('.json'):
                out = os.path.join(OUT, path)
                os.makedirs(os.path.dirname(out), exist_ok=True)
                open(out, 'wb').write(raw)
                counts[kind] = counts.get(kind, 0) + 1
                continue
            if '/lang/' in path:
                write_json(path, convert_lang(load_lang(raw), path.endswith('en_us.json')))
                counts[kind] = counts.get(kind, 0) + 1
                continue
            d = json.loads(rename_ids(raw.decode('utf-8')))
            path = out_path(path)
            if path == 'data/forge/loot_modifiers/global_loot_modifiers.json':
                # The pack's jars ship no Forge list: a fragment Creative Loot's GlmMerge reads (plan_rules_fixes.md section 5)
                path = 'data/vintagedelight/glm_entries.json'
                d = {'entries': [e for e in d['entries'] if 'add_loot_' not in e]}
            elif '/recipes/' in path:
                rel = path.split('/recipes/', 1)[1][:-5]
                d = convert_recipe(rel, d)
            elif '/tags/' in path:
                d = convert_tag(d)
                if d is None:  # only purged entries (forge:berries, forge:fruits, minecraft:fox_food)
                    continue
            elif '/loot_tables/' in path:
                d = convert_loot(path.split('/loot_tables/', 1)[1][:-5], d)
            elif '/advancements/' in path:
                d = convert_advancement(d)
            elif '/configured_feature/' in path:
                d = convert_configured_feature(name, d)
            elif '/soft_fluids/' in path:
                d = convert_soft_fluid(name, d)
            elif '/placed_feature/' in path:
                d = convert_placed_feature(d)
            elif path == f'assets/{NS}/models/item/salt.json':
                # the salt layer's item shows the one-layer block, as snow and ash layers do (upstream: salt dust's icon)
                d = {'parent': f'{NS}:block/salt_height2'}
            elif '/potato_cannon_projectile_types/' in path:
                # upstream names vintagedelight:pickled_ghost_pepper, which does not exist; the item is pickled_pepper
                d['items'] = [f'{NS}:pickled_pepper' if i == f'{NS}:pickled_ghost_pepper' else i for i in d['items']]
            write_json(path, d)
            counts[kind] = counts.get(kind, 0) + 1
    kots_files()
    own_files()
    print('written:', ', '.join(f'{k} {v}' for k, v in sorted(counts.items())))
    leftovers = []
    for root, _, files in os.walk(OUT):
        for f in files:
            full = os.path.join(root, f)
            if f.endswith('.json') and (PURGED.search(open(full, encoding='utf-8').read()) or re.search(r'vintagedelight:[a-z_]*mason_jar"', open(full, encoding='utf-8').read().replace('vintagedelight:empty_mason_jar"', ''))):
                leftovers.append(os.path.relpath(full, OUT))
            elif PURGED.search(f):
                leftovers.append(os.path.relpath(full, OUT))
    if leftovers:
        print('STILL NAMES A PURGED THING OR AN OLD JAR ID:', *leftovers, sep='\n  ')
    missing = check_refs()
    if missing:
        print('UNKNOWN to the pack dumps (dead inputs or outputs):', *missing, sep='\n  ')
    return 1 if leftovers else 0


if __name__ == '__main__':
    sys.exit(main())
