// SPDX-License-Identifier: GPL-3.0-only
import net.minecraft.world.level.levelgen.*; import net.minecraft.world.level.levelgen.synth.PerlinNoise; import net.minecraft.util.RandomSource;
import java.io.*; import java.nio.*; import java.nio.file.*; import java.util.*; import java.util.stream.*;
/** Lines on stdin: out seed firstOctave amps(,) sizeFactor offX offZ centerX centerZ width pixels -> float32 continentalness after Tectonic's spline.
 *  pixels = 0: "centerX" is a file of int32 x,z pairs. sizeFactor stretches the continents; offX/offZ is the constant added to shift_x/shift_z, in blocks. */
public class Cont {
  static final double[] L={-1.05,-.7,-.05,1}, V={-1.2,-.95,-.19,1}, D={.2,.2,1.8,1.2};
  static double tec(double x){ if(x<L[0]) return V[0]+D[0]*(x-L[0]); int n=3; if(x>=L[n]) return V[n]+D[n]*(x-L[n]); int i=x<L[1]?0:x<L[2]?1:2;
    double w=L[i+1]-L[i], t=(x-L[i])/w, a=D[i]*w-(V[i+1]-V[i]), b=-D[i+1]*w+(V[i+1]-V[i]); return V[i]+t*(V[i+1]-V[i])+t*(1-t)*(a+t*(b-a)); }
  record Noise(PerlinNoise a,PerlinNoise b,double f){ // NormalNoise without the registries
    static Noise of(RandomSource r,int o,double... amp){ var l=it.unimi.dsi.fastutil.doubles.DoubleArrayList.wrap(amp); var a=PerlinNoise.create(r,o,l); var b=PerlinNoise.create(r,o,l);
      int lo=99,hi=-99; for(int i=0;i<amp.length;i++) if(amp[i]!=0){lo=Math.min(lo,i);hi=Math.max(hi,i);} return new Noise(a,b,(1/6.0)/(.1*(1+1.0/(hi-lo+1)))); }
    double getValue(double x,double y,double z){ double k=1.0181268882175227; return (a.getValue(x,y,z)+b.getValue(x*k,y*k,z*k))*f; } }
  public static void main(String[] z) throws Exception { var in=new BufferedReader(new InputStreamReader(System.in)); String s;
    while((s=in.readLine())!=null){ String[] a=s.trim().split(" "); long seed=Long.parseLong(a[1]); var f=new XoroshiroRandomSource(seed).forkPositional();
      double[] amp=Arrays.stream(a[3].split(",")).mapToDouble(Double::parseDouble).toArray();
      Noise c=Noise.of(f.fromHashOf(a.length>12?a[12]:"minecraft:continentalness"),Integer.parseInt(a[2]),amp), o=Noise.of(f.fromHashOf("minecraft:offset"),-3,1,1,1,0);
      boolean raw=a.length>11; double q=.25/Double.parseDouble(a[4]), ox=.25*Double.parseDouble(a[5]), oz=.25*Double.parseDouble(a[6]); int px=Integer.parseInt(a[10]); int[] X,Z; int n;
      if(px==0){ var b=ByteBuffer.wrap(Files.readAllBytes(Path.of(a[7]))).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer(); n=b.remaining()/2; X=new int[n]; Z=new int[n]; for(int i=0;i<n;i++){X[i]=b.get();Z[i]=b.get();} }
      else { n=px*px; X=new int[n]; Z=new int[n]; double w=Double.parseDouble(a[9]),cx=Double.parseDouble(a[7]),cz=Double.parseDouble(a[8]); for(int i=0;i<n;i++){X[i]=(int)Math.floor(cx-w/2+(i%px+.5)*w/px); Z[i]=(int)Math.floor(cz-w/2+(i/px+.5)*w/px);} }
      float[] r=new float[n];
      IntStream.range(0,(n+4095)/4096).parallel().forEach(k->{ for(int i=k*4096;i<Math.min(n,k*4096+4096);i++){ int x=X[i]>>2<<2, y=Z[i]>>2<<2;
        double sx=o.getValue(x*.25,0,y*.25)*4+ox, sz=o.getValue(y*.25,x*.25,0)*4+oz; double v=c.getValue(x*q+sx*q*4,0,y*q+sz*q*4); r[i]=(float)(raw?v:tec(v)); } });
      var b=ByteBuffer.allocate(4*n).order(ByteOrder.LITTLE_ENDIAN); b.asFloatBuffer().put(r); Files.write(Path.of(a[0]),b.array()); } } }
