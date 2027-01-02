# SPDX-License-Identifier: GPL-3.0-only
# sheets of the sea ruin pieces that hold magma; magma hidden by walls is shown by a second picture of the floor: all blocks above the highest magma left out
import sys; sys.path.insert(0,'tools')
import structure_render as S
FAM=dict(vanilla_cold=('Vanilla cold sea ruins with magma (brick, cracked and mossy version of a ruin are laid over each other)',['minecraft:underwater_ruin/big_brick','minecraft:underwater_ruin/big_cracked','minecraft:underwater_ruin/big_mossy','minecraft:underwater_ruin/brick_','minecraft:underwater_ruin/cracked_','minecraft:underwater_ruin/mossy_'],6),vanilla_warm=('Vanilla warm sea ruins with magma',['minecraft:underwater_ruin/big_warm','minecraft:underwater_ruin/warm_'],4),hopo_towns=('Hopo sunken town buildings with magma',['hopo:underwater_ruins/'],3))
for k,(title,pre,cols) in FAM.items():
	look=S.Look(6,'plains',0); cells=[]
	for l in [t for p in pre for t in S.templates(p)]:
		b={}; S.place(l,(0,0,0),0,b); b=S.dried(b); m=[p for p,v in b.items() if 'magma' in str(v)]
		if not m: continue
		top=max(p[1] for p in m); cut={p:v for p,v in b.items() if p[1]<=top}; a,c=S.draw(b,look),S.draw(cut,look); from PIL import Image
		im=Image.new('RGBA',(a.width+c.width+10,max(a.height,c.height)),(0,0,0,0)); im.paste(a,(0,im.height-a.height)); im.paste(c,(a.width+10,im.height-c.height)); cells.append((im,f'{l.split("/",1)[1].replace("/"," ").replace("_"," ")}: {len(m)} magma'))
	S.sheet(cells,title+f': {len(cells)} pieces, each whole and cut open at the magma',S.OUT/f'sea_ruins_magma_{k}.png',cols)
