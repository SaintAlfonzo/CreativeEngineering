# SPDX-License-Identifier: GPL-3.0-only
# one sheet of Subterrestrial's ocean cabins (STP-231): whole, cut open along the middle, every piece and what it holds. Run from the instance folder
import sys; sys.path.insert(0,'tools')
import structure_render as S
from collections import Counter
from PIL import Image,ImageDraw
INK=(24,24,28); fo=lambda n:S.font(n); SID='subterrestrial:ocean_cabin'; look=lambda v,px=13:S.Look(px,'plains',v)
WORK={'minecraft:enchanting_table':'enchanting table','minecraft:stonecutter':'stonecutter','minecraft:anvil':'anvil','minecraft:chipped_anvil':'anvil','minecraft:damaged_anvil':'anvil','minecraft:jukebox':'jukebox'}
def work(b): return next((v for s in b.values() for k,v in WORK.items() if s[0]==k),None)
def opened(b):                                             # cut along the middle and seen from the open side: the half with the workstation stays
	e=[sorted({p[i] for p in b}) for i in range(3)]; ax=0 if len(e[0])<len(e[2]) else 2; mid=(e[ax][0]+e[ax][-1])/2; at=[p[ax] for p,s in b.items() if s[0] in WORK] or [p[ax] for p,s in b.items() if s[0]=='minecraft:chest'] or [mid]; low=at[0]<=mid
	return S.draw({p:st for p,st in b.items() if (p[ax]<=mid if low else p[ax]>=mid)},look(0 if low else 1))
def dry(b): return {p:(st[0],tuple((k,'false' if k=='waterlogged' else v) for k,v in st[1])) for p,st in b.items() if st[0] not in ('minecraft:water','minecraft:flowing_water','minecraft:sand','minecraft:gravel')}
whole={}
for seed in range(1,400):
	b,n=S.build(SID,seed,'minecraft:sand'); b=dry(b); k=work(b)
	if k and k not in whole: whole[k]=b
	if len(whole)==4: break
whole=[(k,whole[k]) for k in dict.fromkeys(WORK.values()) if k in whole]; size=lambda b:(lambda e:f'{max(e[0],e[2])} x {min(e[0],e[2])} blocks, {e[1]} high')(S.extent(b))
rows=[]
rows.append(('As it generates, sand of the sea floor left out',[(S.draw(b,look(0)),size(b)) for k,b in whole]))
rows.append(('The same four cut open along the middle',[(opened(b),'With '+('an ' if k[0] in 'ae' else 'a ')+k) for k,b in whole]))
P=[]
for t in S.templates('subterrestrial:cabin/ocean/'):
	b={}; S.place(t,(0,0,0),0,b); c=Counter(st[0] for st in b.values()); print(t,S.template(t)[0],c.most_common(40)); print('   loot',{(n or {}).get('LootTable') for _,_,n in S.template(t)[1]}-{None},[ (n or {}).get('id') for _,_,n in S.template(t)[1] if n and 'jigsaw' not in str(n.get('id'))][:12])
	b=dry(b); k=work(b); P.append((opened(b),(k.capitalize() if k else 'Entrance on top')+', '+size(b)))
rows.append(('Every piece before decay, cut open',P))
pad=26; cw=lambda c,l:int(max(c.width,fo(15).getlength(l)))+pad; w=max(sum(cw(*q) for q in r) for _,r in rows)+pad; w=max(w,900); hs=[max(c.height for c,_ in r)+84 for _,r in rows]; im=Image.new('RGB',(w,70+sum(hs)),S.BACK); d=ImageDraw.Draw(im); d.text((18,14),'Ocean cabin (Subterrestrial)',font=fo(30),fill=INK); y=70
for (t,r),h in zip(rows,hs):
	d.text((18,y),t,font=fo(20),fill=INK); x=pad
	for c,l in r: k=cw(c,l)-pad; im.paste(c,(x+(k-c.width)//2,y+h-44-c.height),c); d.text((x+(k-fo(15).getlength(l))/2,y+h-38),l,font=fo(15),fill=(60,60,64)); x+=k+pad
	y+=h
o=S.OUT/'ocean_cabins.png'; im.save(o,optimize=True); print(o.name,im.size,[m for m in S.R.notes][:6])
