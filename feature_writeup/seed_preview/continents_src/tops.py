# SPDX-License-Identifier: GPL-3.0-only
import zipfile,json,collections
def rules():
    z=zipfile.ZipFile('mods/Terralith_1.19.3_v2.3.12.jar'); return json.loads(z.read('data/minecraft/worldgen/noise_settings/overworld.json'))['surface_rule']
def tops():
    out=collections.defaultdict(list)
    def walk(r,bio,floor,ok):
        t=r['type'].split(':')[-1]
        if t=='sequence':
            for x in r['sequence']: walk(x,bio,floor,ok)
        elif t=='condition':
            c=r['if_true']; ct=c['type'].split(':')[-1]; b,f,o=bio,floor,ok
            if ct=='biome':
                s=c['biome_is']; s=set([s] if isinstance(s,str) else s); b=s if bio is None else bio&s
            elif ct=='stone_depth' and c.get('surface_type','floor')=='floor' and c.get('offset',0)==0 and not c.get('add_surface_depth'): f=True
            elif ct=='stone_depth' and c.get('surface_type')=='ceiling': o=False
            elif ct in('vertical_gradient',): o=False
            elif ct=='not' and c['invert']['type'].split(':')[-1]=='above_preliminary_surface': o=False
            walk(r['then_run'],b,f,o)
        elif t=='block' and bio and floor and ok:
            n=r['result_state']['Name'].split(':')[-1]
            for x in bio: out[x].append(n)
        elif t=='bandlands' and bio and ok:
            for x in bio: out[x].append('bandlands')
    walk(rules(),None,False,True); return out
if __name__=='__main__':
    b=json.load(open('kubejs/exported/biome_data.json'))
    for k,v in sorted(tops().items()): print(k,'S' if b.get(k,{}).get('snows') else 'A' if b.get(k,{}).get('arid') else '-',','.join(v[:9]))
