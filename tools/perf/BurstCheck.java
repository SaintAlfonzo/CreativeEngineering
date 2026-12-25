// SPDX-License-Identifier: GPL-3.0-only
// Is this laptop start a slow one: java -Xmx400m tools/perf/BurstCheck.java   (about 45 s, nothing else running)
// Times one fixed piece of work back to back, 20 times a second as a server tick does, and 20 times a second with two
// other cores kept busy. Compare the numbers between two laptop starts (perf.md, idle tick time and reboots).
import java.util.*;
public class BurstCheck {
  static int[] next; static long sink;
  static void work(){ int p=(int)(sink&1023); long h=1; for(int i=0;i<60000;i++){ p=next[p]; h=h*31+p; h^=h>>>17; } sink+=h; }
  static double[] run(int n,long gapMs) throws Exception { double[] t=new double[n]; for(int i=0;i<n;i++){ long a=System.nanoTime(); work(); t[i]=(System.nanoTime()-a)/1e6; if(gapMs>0) Thread.sleep(gapMs);} Arrays.sort(t); return t; }
  static void show(String s,double[] t){ System.out.printf("%-34s median %.2f ms  p10 %.2f  p95 %.2f%n",s,t[t.length/2],t[t.length/10],t[t.length*95/100]); }
  public static void main(String[] x) throws Exception {
    int n=6_000_000; next=new int[n]; int[] o=new int[n]; for(int i=0;i<n;i++)o[i]=i; Random r=new Random(1);
    for(int i=n-1;i>0;i--){int j=r.nextInt(i+1);int k=o[i];o[i]=o[j];o[j]=k;} for(int i=0;i<n;i++) next[o[i]]=o[(i+1)%n];
    run(1500,0);
    for(int rep=0;rep<2;rep++){ show("back to back",run(1000,0)); show("20 a second",run(200,48));
      boolean[] stop={false}; List<Thread> ts=new ArrayList<>(); for(int i=0;i<2;i++){Thread t=new Thread(()->{long h=1;while(!Thread.currentThread().isInterrupted()){h=h*31+7;if(h==0)sink++;}});t.setDaemon(true);t.start();ts.add(t);}
      show("20 a second, two busy threads",run(200,48)); for(Thread t:ts)t.interrupt(); for(Thread t:ts)t.join(); }
  }
}
