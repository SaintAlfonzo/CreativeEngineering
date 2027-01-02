# SPDX-License-Identifier: GPL-3.0-only
# one sheet of every kelp with its item, plant and blocks (STP-199); what all kelps share stands in the last row
import sys; sys.path.insert(0,'tools')
import structure_render as S
from PIL import Image,ImageDraw
R=S.R; look=S.Look(26,'plains',0); INK=(24,24,28); fo=lambda n:S.font(n)
def item(rid,n=64):
	ns,p=rid.split(':'); im=R.texture(f'{ns}:item/{p}'); return im.crop((0,0,im.width,im.width)).resize((n,n),Image.NEAREST)
def block(*st): return S.draw({(0,y,0):(n,tuple(sorted(p.items()))) for y,(n,p) in enumerate(st)},look)
STAIR=dict(facing='north',half='bottom',shape='straight',waterlogged='false'); WALL=dict(up='true',east='low',west='low',north='none',south='none',waterlogged='false')
ua='upgrade_aquatic:'; cols=['Item','Plant','Storage block']+[a+b for a in ('Kelpy\ncobblestone','Kelpy\nstone bricks') for b in ('',' stairs',' slab',' wall',' vertical slab')]
def row(k):
	pre='' if k=='vanilla' else k+'_'; own='minecraft:' if k=='vanilla' else ua; out=[item(f'{own}{pre}kelp'),block((f'{own}{pre}kelp_plant',{}),(f'{own}{pre}kelp',{'age':'0'})),block((f'{ua}{pre}kelp_block',{}))]
	for full,part in (('kelpy_cobblestone','kelpy_cobblestone'),('kelpy_stone_bricks','kelpy_stone_brick')): out+=[block((f'{ua}{pre}{full}',{})),block((f'{ua}{pre}{part}_stairs',STAIR)),block((f'{ua}{pre}{part}_slab',dict(type='bottom',waterlogged='false'))),block((f'{ua}{pre}{part}_wall',WALL)),block((f'{ua}{pre}{part}_vertical_slab',dict(type='north',waterlogged='false')))]
	return out
rows=[(n,row(k)) for n,k in (('Kelp (vanilla)','vanilla'),('Ochre kelp','ochre'),('Polar kelp','polar'),('Thorny kelp','thorny'),('Tongue kelp','tongue'))]
more=[('Dried kelp',item('minecraft:dried_kelp')),('Dried kelp block',block(('minecraft:dried_kelp_block',{}))),('Kelp seat',block(('interiors:kelp_seat',{}))),('Kelp chair',block(('interiors:kelp_chair',dict(facing='south')))),('Kelp floor chair',block(('interiors:kelp_floor_chair',dict(facing='south'))))]
w=max(max(c.width for _,r in rows for c in r),118)+14; h=max(c.height for _,r in rows for c in r)+22; x0=190; y0=130; im=Image.new('RGB',(x0+w*len(cols)+20,y0+h*len(rows)+h+42),S.BACK); d=ImageDraw.Draw(im); d.text((18,14),'The five kelps and their blocks',font=fo(30),fill=INK)
for j,c in enumerate(cols):
	t=c if '\n' in c else c.replace(' ','\n',1); a=t.split('\n'); a=a if len(a)<2 or len(a[1])<14 else [a[0],*a[1].rsplit(' ',2)[:1],' '.join(a[1].rsplit(' ',2)[1:])] if 'vertical' in a[1] else [a[0],*a[1].rsplit(' ',1)]
	for i,l in enumerate(a): d.text((x0+w*j+(w-fo(15).getlength(l))/2,y0-20*len(a)-6+20*i),l,font=fo(15),fill=INK)
def put(c,x,y): im.paste(c,(int(x+(w-c.width)/2),int(y+h-12-c.height)),c)
for i,(n,r) in enumerate(rows):
	y=y0+h*i; i%2==0 and d.rectangle((0,y,im.width,y+h-1),fill=tuple(v-10 for v in S.BACK[:3])); d.text((18,y+h/2-10),n,font=fo(19),fill=INK)
	for j,c in enumerate(r): put(c,x0+w*j,y)
y=y0+h*len(rows)+14; d.line((18,y,im.width-18,y),fill=(150,150,150)); d.text((18,y+h/2-14),'Made from\ndried kelp',font=fo(19),fill=INK)
for j,(n,c) in enumerate(more): put(c,x0+w*j,y); d.text((x0+w*j+(w-fo(15).getlength(n))/2,y+h-6),n,font=fo(15),fill=INK)
o=S.OUT/'kelp_sets.png'; im.save(o,optimize=True); print(o.name,im.size,[m for m in R.notes][:6])
