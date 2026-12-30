# SPDX-License-Identifier: GPL-3.0-only
import zipfile,json,io,re,os,csv,sys
import numpy as np
from PIL import Image
sys.path.insert(0,os.path.dirname(__file__)); from tops import tops
Z=zipfile.ZipFile(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.19.2/client.jar'))
def avg(n):
    a=np.array(Image.open(io.BytesIO(Z.read(f'assets/minecraft/textures/block/{n}.png'))).convert('RGBA'),float).reshape(-1,4); a=a[a[:,3]>0]; return a[:,:3].mean(0)
CM={k:np.array(Image.open(io.BytesIO(Z.read(f'assets/minecraft/textures/colormap/{k}.png'))).convert('RGB'),float) for k in('grass','foliage')}
TX={k:avg(k) for k in 'sand red_sand stone snow ice gravel granite basalt_top calcite terracotta mycelium_top grass_block_top oak_leaves'.split()}
T=zipfile.ZipFile('mods/Terralith_1.19.3_v2.3.12.jar'); EFF={}
for i in T.namelist():
    p=i.split('/')
    if len(p)>4 and p[0]=='data' and p[2:4]==['worldgen','biome'] and i.endswith('.json'): EFF[p[1]+':'+'/'.join(p[4:])[:-5]]=json.loads(T.read(i))['effects']
EFF.setdefault('minecraft:mangrove_swamp',{'grass_color_modifier':'swamp','foliage_color':9285927,'water_color':3832426})
DATA=json.load(open('kubejs/exported/biome_data.json')); TOP=tops()
rgb=lambda i: np.array([(i>>16)&255,(i>>8)&255,i&255],float)
def tint(b,kind):
    e=EFF.get(b,{}); d=DATA[b]
    if kind+'_color' in e: c=rgb(e[kind+'_color'])
    else:
        t=min(1,max(0,d['temperature'])); h=min(1,max(0,d['downfall']))*t; c=CM[kind][int((1-h)*255),int((1-t)*255)]
    if kind=='grass':
        m=e.get('grass_color_modifier')
        if m=='swamp': c=rgb(0x6A7039)
        elif m=='dark_forest': c=(c+rgb(0x28340A))/2
    return c
def color(b):
    n=b.split(':')[1]; d=DATA[b]; top=TOP.get(b,[]); h=lambda *w:any(x in n for x in w)
    trees=h('forest','taiga','jungle','grove','swamp','shield','rainforest','valley_clearing') and not h('clearing')
    own=TX['oak_leaves']*tint(b,'foliage')/255 if trees else TX['grass_block_top']*tint(b,'grass')/255
    if h('ocean','river'):
        w=rgb(EFF.get(b,{}).get('water_color',4159204))*(.62 if h('deep_') else .95)
        return ('water tint + ice',w*.35+TX['ice']*.65) if d['snows'] and not h('deep_') else ('water tint, frozen' if d['snows'] else 'water tint',w*.6+TX['ice']*.4 if d['snows'] else w)
    if d['snows']: return ('snow',TX['snow']*(.78 if trees else .9)+own*(.22 if trees else .1))
    if 'bandlands' in top or h('badlands','mesa','bryce'): return ('red sand',TX['red_sand']*.6+TX['terracotta']*.25+own*.15)
    if h('beach') and not h('gravel') or 'desert' in n and 'gravel' not in n or h('ancient_sands','sandstone') : return ('sand',TX['sand']*(.7 if h('lush','oasis') else .92)+own*(.3 if h('lush','oasis') else .08))
    for w,t in (('basalt','basalt_top'),('volcanic','basalt_top'),('caldera','basalt_top'),('granite','granite'),('white_cliffs','calcite'),('gravel','gravel')):
        if w in n: return ('stone: '+t.replace('_top',''),TX[t]*.9+own*.1)
    if h('peaks','cliffs','stony','spires','rocky_mountains','haze_mountain','windswept_hills','painted_mountains') or [x for x in top if x in('stone','gravel')]==top!=[]: return ('stone',TX['stone']*.88+own*.12)
    if h('mushroom'): return ('mycelium',TX['mycelium_top'])
    return ('leaf tint' if trees else 'grass tint',own)
COL={b:color(b) for b in DATA}
if __name__=='__main__':
    with open('feature_writeup/seed_preview/biome_colors.csv','w',newline='') as f:
        w=csv.writer(f,lineterminator='\n'); w.writerow(['biome','color','from'])
        for b,(k,c) in sorted(COL.items()): w.writerow([b,'#%02x%02x%02x'%tuple(int(round(min(255,x))) for x in c),k])
    import collections; print(collections.Counter(k for k,_ in COL.values()))
