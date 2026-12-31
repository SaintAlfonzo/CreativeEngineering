# SPDX-License-Identifier: GPL-3.0-only
import sys,glob,zlib,random,sqlite3,os,re      # KB on disk per finished chunk of a save, sea and land apart, and the size of Distant Horizons' own file: python3 worldsize.py save ...
def chunks(f):
    b=open(f,'rb').read()
    if len(b)<8192: return
    for i in range(1024):
        o=int.from_bytes(b[4*i:4*i+3],'big'); n=b[4*i+3]
        if o and n and o*4096+5<=len(b): yield n*4096,b[o*4096:o*4096+n*4096]
random.seed(2)
for w in sys.argv[1:]:
    F=glob.glob(w+'/region/*.mca'); random.shuffle(F); S={'sea':[],'land':[]}
    for f in F[:70]:
        for k,(sz,c) in enumerate(chunks(f)):
            if k%6: continue
            L=int.from_bytes(c[:4],'big')
            try: d=zlib.decompress(c[5:4+L])
            except Exception: continue
            m=re.search(rb'\x08\x00\x06Status..([a-z_:]+)',d,re.S)
            if m and m.group(1).endswith(b'full'): S['sea' if d.count(b'ocean')>=8 else 'land'].append(sz/1024)
    print(os.path.basename(w)[:16],{k:(len(v),round(sum(v)/max(len(v),1),1)) for k,v in S.items()},end=' ')
    for f in glob.glob(w+'/data/DistantHorizons.sqlite'):
        q=sqlite3.connect('file:%s?mode=ro&immutable=1'%f.replace(' ','%20').replace('?','%3f') if '?' not in f else 'file:'+f.replace('?','%3f').replace(' ','%20')+'?mode=ro&immutable=1',uri=True)
        T=[r[0] for r in q.execute("select name from sqlite_master where type='table'")]
        n=[r for r in q.execute('select DetailLevel,count(*) from FullData group by DetailLevel')] if 'FullData' in T else T
        print('DH MB',round(os.path.getsize(f)/1e6),n[:3])
    print()
