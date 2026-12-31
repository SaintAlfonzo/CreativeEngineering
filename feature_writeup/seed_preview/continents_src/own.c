// SPDX-License-Identifier: GPL-3.0-only
// Which seed reaches a cell the cheapest: h x w cells, cost per step into a cell, seeds as cell numbers; own: number of the seed. Build: gcc -O2 -shared -fPIC -o own.so own.c -lm
#include <stdlib.h>
typedef struct{float c;int p;} It;
static void push(It**h,int*n,int*m,float c,int p){if(*n==*m){*m*=2;*h=realloc(*h,*m*sizeof(It));}int i=(*n)++;while(i&&(*h)[(i-1)/2].c>c){(*h)[i]=(*h)[(i-1)/2];i=(i-1)/2;}(*h)[i].c=c;(*h)[i].p=p;}
static It pop(It*h,int*n){It r=h[0],x=h[--*n];int i=0;for(;;){int k=2*i+1;if(k>=*n)break;if(k+1<*n&&h[k+1].c<h[k].c)k++;if(h[k].c>=x.c)break;h[i]=h[k];i=k;}h[i]=x;return r;}
void own(int H,int W,const float*cost,int ns,const int*seed,int*own){
  static const int A[8]={-1,1,0,0,-1,-1,1,1},B[8]={0,0,-1,1,-1,1,-1,1}; int hn=0,hm=1<<18; It*h=malloc(hm*sizeof(It)); float*d=malloc(sizeof(float)*H*W); char*done=calloc(H*W,1);
  for(int i=0;i<H*W;i++){d[i]=1e18f;own[i]=-1;} for(int k=0;k<ns;k++){int p=seed[k];d[p]=0;own[p]=k;push(&h,&hn,&hm,0,p);}
  while(hn){It t=pop(h,&hn);int p=t.p;if(done[p])continue;done[p]=1;int i=p/W,j=p%W;
    for(int k=0;k<8;k++){int a=i+A[k],b=j+B[k];if(a<0||b<0||a>=H||b>=W)continue;int v=a*W+b;if(done[v])continue;
      if(k>3&&(cost[i*W+b]>20||cost[a*W+j]>20))continue; /* no slipping through a wall at a corner */
      float e=t.c+cost[v]*(k<4?1.f:1.41421356f);if(e<d[v]){d[v]=e;own[v]=own[p];push(&h,&hn,&hm,e,v);}}}
  free(h);free(d);free(done);}
