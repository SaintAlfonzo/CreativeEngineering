// SPDX-License-Identifier: GPL-3.0-only
// Cheapest ways from one cell. cost: per step into a cell; block: may not be entered; goal: stop at the first one at least gd cells away; skip: not walked through beyond 3 cells;
// target: candidates at least far cells away (1, or a weight in 16ths: more = avoided), the one with the lowest cost per distance wins (search goes on to 2.2 times its cost). Returns the goal or the best target, -1 if none.
#include <stdlib.h>
#include <math.h>
typedef struct{double c;int p;} It;
static void push(It**h,int*n,int*m,double c,int p){if(*n==*m){*m*=2;*h=realloc(*h,*m*sizeof(It));}int i=(*n)++;while(i&&(*h)[(i-1)/2].c>c){(*h)[i]=(*h)[(i-1)/2];i=(i-1)/2;}(*h)[i].c=c;(*h)[i].p=p;}
static It pop(It*h,int*n){It r=h[0],x=h[--*n];int i=0;for(;;){int k=2*i+1;if(k>=*n)break;if(k+1<*n&&h[k+1].c<h[k].c)k++;if(h[k].c>=x.c)break;h[i]=h[k];i=k;}h[i]=x;return r;}
int route(int n,const float*cost,const unsigned char*block,int s,double maxc,const unsigned char*goal,double gd,const unsigned char*skip,const unsigned char*target,double far,double*dist,int*prev,unsigned char*seen){
  static const int A[16]={-1,-1,-1,0,0,1,1,1,-2,-2,-1,-1,1,1,2,2},B[16]={-1,0,1,-1,1,-1,0,1,-1,1,-2,2,-2,2,-1,1}; int hn=0,hm=1<<16,best=-1; double bq=1e18,bc=0; It*h=malloc(hm*sizeof(It)); int si=s/n,sj=s%n;
  for(int i=0;i<n*n;i++){dist[i]=1e18;prev[i]=-1;seen[i]=0;} dist[s]=0; push(&h,&hn,&hm,0,s);
  while(hn){It t=pop(h,&hn);int p=t.p;if(seen[p])continue;if(t.c>maxc)break;if(best>=0&&t.c>bc*2.2)break;seen[p]=1;int i=p/n,j=p%n;double d=hypot(i-si,j-sj);
    if(goal&&goal[p]&&d>=gd){best=p;break;} if(skip&&skip[p]&&d>3)continue;
    if(target&&target[p]&&d>=far){double q=t.c/d*(target[p]==1?1.:target[p]/16.);if(q<bq){bq=q;best=p;bc=t.c;}}
    for(int k=0;k<16;k++){int a=i+A[k],b=j+B[k];if(a<0||b<0||a>=n||b>=n)continue;int v=a*n+b;if(block[v]||seen[v])continue;double e=t.c+cost[v]*(k<8?(A[k]&&B[k]?1.4142135623730951:1.):2.23606797749979);if(e<dist[v]){dist[v]=e;prev[v]=p;push(&h,&hn,&hm,e,v);}}}
  free(h);return best;}
