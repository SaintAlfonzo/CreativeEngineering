# SPDX-License-Identifier: GPL-3.0-only
import sys; from pangea import *; import pickle; from famcol import colors,SEA; from survey import NM      # a jungle coast up close, one color per biome with hill shading: python3 coastpic.py out.png 34 35 36
FC=colors(); W_=420; PX=3
def panel(no):
	s=seed_of(no); w,_=pickle.load(open(f'{D}pangea_{s}.pkl','rb')); q=STEP//FS; v0=(J0-I0)*q; h,wd=w['zone'].shape; b=w['bf'][:h*2,v0:v0+wd*2]; y=w['yf'][:h*2,v0:v0+wd*2].astype(np.float32); land=y>=62
	C=np.zeros((256,3),np.float32)
	for i,n in enumerate(NM): C[i]=FC[n][2] if n in FC else SEA.get(n,(58,98,160))
	C[LY.IX['basalt_cliffs']]=(240,60,40); m=(b==LY.IX['basalt_cliffs'])&land; k=np.cumsum(np.cumsum(np.pad(m,((1,0),(1,0))).astype(np.int64),0),1); t=k[W_:,W_:]-k[:-W_,W_:]-k[W_:,:-W_]+k[:-W_,:-W_]; i,j=np.unravel_index(t.argmax(),t.shape)
	a=C[b[i:i+W_,j:j+W_]]; z=y[i:i+W_,j:j+W_]; l=land[i:i+W_,j:j+W_]; g=np.clip(1+(np.roll(z,-1,0)-np.roll(z,1,0)+np.roll(z,-1,1)-np.roll(z,1,1))*-.012,.6,1.35); a=np.where(l[...,None],a*g[...,None],(46,96,168)); im=Image.fromarray(np.clip(a,0,255).astype(np.uint8)).resize((W_*PX,)*2,Image.NEAREST)
	return no,im,((J0-720)*STEP+j*FS,(I0-720)*STEP+i*FS)
if __name__=='__main__':
	R=[panel(int(v)) for v in sys.argv[2:]]; G=30; P=W_*PX; O=Image.new('RGB',(len(R)*(P+G)+G,P+150),(250,250,248)); d=ImageDraw.Draw(O); f=lambda n: ImageFont.truetype('DejaVuSans.ttf',n)
	d.text((G,14),'Basalt cliffs (red) on the jungle coast; each square is %s x %s blocks'%((f'{W_*FS:,}',)*2),font=f(34),fill=(24,24,28))
	for i,(no,im,p) in enumerate(R): d.text((G+i*(P+G),74),f'Seed {no}, from x {p[0]:,}, z {p[1]:,}',font=f(28),fill=(24,24,28)); O.paste(im,(G+i*(P+G),120))
	O.save(sys.argv[1]); print(O.size)
