# SPDX-License-Identifier: GPL-3.0-only
# Top block of a biome on open ground: walks the pack's surface rules with random noise values. python3 ground_of.py <part of a name> ...
import json,sys,random,collections,pickle
R=json.load(open('kubejs/data/minecraft/worldgen/noise_settings/overworld.json'))['surface_rule']; seen=collections.Counter()
def block(biome,y,depth=0,steep=False):
	mem={}
	def noise(n):
		if n not in mem: mem[n]=random.gauss(0,.35)
		return mem[n]
	def yv(a): return a.get('absolute',a.get('above_bottom',0)-64 if 'above_bottom' in a else 320-a.get('below_top',0))
	def ok(c):
		t=c['type'].split(':')[1]
		if t=='biome': b=c['biome_is']; return biome in ([b] if isinstance(b,str) else b)
		if t=='noise_threshold': return c['min_threshold']<=noise(c['noise'])<=c['max_threshold']
		if t=='y_above': return y>=yv(c['anchor'])+random.randint(0,2)*c.get('surface_depth_multiplier',0)
		if t=='water': return True
		if t=='not': return not ok(c['invert'])
		if t=='stone_depth': return c['surface_type']=='floor' and depth<=c['offset']+(3 if c['add_surface_depth'] else 0)
		if t=='above_preliminary_surface': return True
		if t=='steep': return steep
		if t=='hole': return False
		if t=='temperature': return False
		if t=='vertical_gradient': return False
		seen[t]+=1; return False
	def run(r):
		t=r['type'].split(':')[1]
		if t=='sequence':
			for q in r['sequence']:
				v=run(q)
				if v: return v
			return None
		if t=='condition': return run(r['then_run']) if ok(r['if_true']) else None
		if t=='block': return r['result_state']['Name']
		if t=='bandlands': return 'minecraft:terracotta(bands)'
		seen[t]+=1
	return run(R) or 'stone'
def shares(b,ys=(66,75,85,100,120),n=60):
	c=collections.Counter(block(b,y,steep=random.random()<.12) for y in ys for _ in range(n)); s=sum(c.values()); return [(k.split(':')[-1],round(v/s*100)) for k,v in c.most_common(5)]
if __name__=='__main__':
	random.seed(1); NM,tot=pickle.load(open(sys.argv[1],'rb'))
	for b in NM:
		if any(k in b for k in ('cave','ocean','river','deep_dark')): continue
		print(b.split(':')[1].ljust(26),shares(b))
	print(seen)
