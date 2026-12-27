// Draws the icon of the mod from the model of the first backpack: node tools/icon.js
const fs=require('fs'),path=require('path'),{read,write}=require('./png.js');
const ASSETS=path.join(__dirname,'../common/src/main/resources/assets/ko_backpacked');
const tex=read(path.join(ASSETS,'textures/backpack/standard.png')),boxes=JSON.parse(fs.readFileSync(path.join(ASSETS,'models/ko_backpacked/standard.json'))).components;
const SIZE=128,AA=4,yaw=.6,pitch=.42,[cy,sy,cp,sp]=[Math.cos(yaw),Math.sin(yaw),Math.cos(pitch),Math.sin(pitch)];
// The camera looks at the front (+z), from the right and from above
const right=[cy,0,-sy],up=[-sy*sp,cp,-cy*sp],back=[sy*cp,sp,cy*cp],dot=(a,b)=>a.reduce((s,v,i)=>s+v*b[i],0);
const points=boxes.flatMap(b=>[0,1,2,3,4,5,6,7].map(i=>[0,1,2].map(k=>(i>>k&1?b.to:b.from)[k])));
const range=axis=>{const v=points.map(p=>dot(p,axis));return[Math.min(...v),Math.max(...v)]};
const [x0,x1]=range(right),[y0,y1]=range(up),scale=Math.max(x1-x0,y1-y0)*1.06/SIZE;
const FACES=[['east','west',.68],['up','down',1.08],['south','north',.94]];
const ray=(px,py)=>{const o=[0,1,2].map(i=>right[i]*px+up[i]*py+back[i]*100);let best=[-Infinity];
  for(const b of boxes)for(let k=0;k<3;k++){const t=(o[k]-b.to[k])/back[k],p=o.map((v,i)=>v-back[i]*t),face=b.faces[FACES[k][0]];if(!face||-t<=best[0]||[0,1,2].some(i=>i!==k&&(p[i]<b.from[i]||p[i]>b.to[i])))continue;
    const f=i=>(p[i]-b.from[i])/(b.to[i]-b.from[i]),[u,v]=k===0?[1-f(2),1-f(1)]:k===1?[f(0),f(2)]:[f(0),1-f(1)],[a,c,d,e]=face.uv;
    const X=Math.min(tex.w-1,Math.floor((a+(d-a)*u)/16*tex.w)),Y=Math.min(tex.h-1,Math.floor((c+(e-c)*v)/16*tex.h)),q=(Y*tex.w+X)*4;if(tex.data[q+3]>127)best=[-t,[0,1,2].map(i=>Math.min(255,tex.data[q+i]*FACES[k][2]))]}
  return best[1]};
const out=Buffer.alloc(SIZE*SIZE*4);
for(let y=0;y<SIZE;y++)for(let x=0;x<SIZE;x++){const sum=[0,0,0];let n=0;
  for(let i=0;i<AA*AA;i++){const c=ray((x0+x1)/2+(x+(i%AA+.5)/AA-SIZE/2)*scale,(y0+y1)/2-(y+((i/AA|0)+.5)/AA-SIZE/2)*scale);if(c){n++;c.forEach((v,k)=>sum[k]+=v)}}
  if(n)out.set([...sum.map(v=>Math.round(v/n)),Math.round(n/AA/AA*255)],(y*SIZE+x)*4)}
write(path.join(ASSETS,'icon.png'),SIZE,SIZE,out);
