# SPDX-License-Identifier: GPL-3.0-only
# one sheet of Oceanic Delight's sea grapes: every texture and the blocks as placed (STP-232). Run from the instance folder
import io,sys; sys.path.insert(0,'tools')
import structure_render as S
from PIL import Image,ImageDraw
R=S.R; INK=(24,24,28); fo=lambda n:S.font(n); look=S.Look(44,'plains',0); ns='oceanic_delight:'; N=112; BG=(206,222,232)
def raw(p): return Image.open(io.BytesIO(R.asset('assets/oceanic_delight/textures/'+p+'.png')[0])).convert('RGBA')      # with every picture of a moving texture
def tex(p,i=0):
	im=raw(p); w=im.width; im=im.crop((0,i*w,w,(i+1)*w)).convert('RGBA'); c=Image.new('RGBA',(w,w),BG+(255,)); c.alpha_composite(im); return c.resize((N,N),Image.NEAREST)
def strip(p):
	im=raw(p); n=im.height//im.width; o=Image.new('RGBA',(n*(N//2)+(n-1)*4,N//2),S.BACK[:3]+(255,))
	for i in range(n): o.paste(tex(p,i).resize((N//2,N//2),Image.NEAREST),(i*(N//2+4),0))
	return o
def block(*st): return S.draw({(0,y,0):(ns+n,tuple(sorted(p.items()))) for y,(n,p) in enumerate(st)},look)
up,low=dict(position='0'),dict(position='1')
rows=[('Items',[(tex('item/sea_grape'),'Sea Grape (also the\nplant and fruit items)'),(tex('item/wild_sea_grape'),'Wild Sea Grape'),(tex('item/sea_grape_juice'),'Sea Grape Juice')]),
('Block textures',[(tex('block/wild_sea_grape'),'Wild plant'),(tex('block/sea_grape_plant_upper'),'Crop, top'),(tex('block/sea_grape_plant'),'Crop, lower parts'),(tex('block/sea_grape_bulb'),'Fruit'),(tex('block/sea_grape_crate_side'),'Crate, side'),(tex('block/sea_grape_crate_top'),'Crate, top')]),
('Both crop textures move, 8 pictures each',[(strip('block/sea_grape_plant_upper'),'Top'),(strip('block/sea_grape_plant'),'Lower parts')]),
('As placed, water left out',[(block(('wild_sea_grape',{})),'Wild, in kelp forests'),(block(('sea_grape_plant',up)),'Crop, planted'),(block(('sea_grape_plant',low),('sea_grape_plant',low),('sea_grape_plant',up)),'Crop, three high'),(block(('sea_grape_plant',low),('sea_grape_plant',low),('sea_grape_plant',low),('sea_grape_fruit',{})),'Ripe, with the fruit'),(block(('sea_grape_crate',{})),'Crate')])]
pad=30; cw=lambda c,t:max(c.width,max(int(fo(15).getlength(l)) for l in t.split('\n')))+pad; w=max(sum(cw(*q) for q in r) for _,r in rows)+pad; hs=[max(c.height for c,_ in r)+96 for _,r in rows]; im=Image.new('RGB',(w,66+sum(hs)),S.BACK); d=ImageDraw.Draw(im); d.text((18,14),'Sea grapes (Oceanic Delight)',font=fo(30),fill=INK); y=66
for (t,r),h in zip(rows,hs):
	d.text((18,y),t,font=fo(20),fill=INK); x=pad
	for c,l in r:
		k=cw(c,l); im.paste(c,(int(x+(k-pad-c.width)/2),y+h-58-c.height),c)
		for i,a in enumerate(l.split('\n')): d.text((x+(k-pad-fo(15).getlength(a))/2,y+h-52+19*i),a,font=fo(15),fill=(60,60,64))
		x+=k
	y+=h
o=S.OUT/'sea_grapes.png'; im.save(o,optimize=True); print(o.name,im.size,[m for m in R.notes][:6])
