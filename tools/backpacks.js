// Generates the models and textures of the backpacks: node tools/backpacks.js
// A backpack is a list of boxes [x, y, z, width, height, depth, colour, material, options], +z looks away from the player.
// options: f/s/u = pixel pictures of the front, side and top; pal = colours of the letters; r = pixels per unit of the pictures
const fs = require('fs'), path = require('path'), png = require('./png.js');
const ANIMATIONS=require('./animations.js');
const hex=c=>[parseInt(c.slice(1,3),16),parseInt(c.slice(3,5),16),parseInt(c.slice(5,7),16)];
const mul=(c,k)=>c.map(v=>Math.max(0,Math.min(255,v*k)));
const rnd=(a,b,c)=>{let n=Math.sin(a*127.1+b*311.7+c*74.7)*43758.5453;return n-Math.floor(n)};
function texel(b,face,u,v,W,H){
  const o=b[8]||{},m=b[7]||'cloth';let c=hex(b[6]);
  const seed=b[0]*3+b[1]*7+b[2]*11;
  const pic=o[face==='f'?'f':face==='u'?'u':face==='s'?'s':'x'],q=o.r||1;
  if(pic){const r=pic[Math.floor(v*q)];const ch=r&&r[Math.floor(u*q)];if(ch&&ch!=='.'){return [hex(o.pal[ch]),o.glow&&o.glow.includes(ch)]}}
  if(m==='decal')return [c,false,0]; // Only the picture, transparent around it
  const T=2,tu=Math.floor(u*T),tv=Math.floor(v*T),n=rnd(tu,tv,seed+(face==='f'?1:face==='u'?2:3));
  const e=u<.5||v<.5||u>=W-.5||v>=H-.5;
  if(m==='ball'){ // A smooth ball: the light depends on the place on the ball and not on the box
    const h=face==='u'?-.1:face==='d'?0:(b[1]+H-v)/10,x=face==='f'?(b[0]+u)/5:face==='s'?.8:.3;return [mul(c,Math.min(1.04,.86+.2*h)-.08*x*x),false]}
  if(m==='glow')return [mul(c,.92+n*.2),true];
  if(m==='leather'){let k=.9+n*.16;if(e)k*=.78;c=mul(c,k);
    if(o.stitch&&W>2&&H>2){const i=u>=1&&u<1.5||u<W-1&&u>=W-1.5||v>=1&&v<1.5||v<H-1&&v>=H-1.5;const ins=u>=1&&u<W-1&&v>=1&&v<H-1;if(i&&ins&&(tu+tv)%4<2)c=hex(o.stitch)}}
  else if(m==='wool'){c=mul(c,.86+Math.floor(n*4)*.07)}
  else if(m==='wood'){const p=Math.floor(v/2);c=mul(c,(v%2<.5?.7:.95)+rnd(Math.floor(u/2),p,seed)*.12+n*.05)}
  else if(m==='metal'){c=mul(c,e?1.18:(u+v)%5<1?1.1:.92+n*.06)}
  else if(m==='roll'){c=mul(c,(Math.floor(v*2)%4===0?.72:.95)+n*.08)}
  else {c=mul(c,.92+n*.12);if(e)c=mul(c,.86)}
  return [c,false];
}
const face=(rows,pal,glow)=>({f:rows,pal,glow});
// Leather family
function A(p){const b=[
 [-4.5,0,0,9,9,4.5,p.m,p.mt||'leather',{stitch:p.s}],
 [-5,6.5,-.5,10,4,5.7,p.f,p.ft||'leather',{stitch:p.s}],
 [-4.5,10.5,0,9,.8,4.7,p.f,p.ft||'leather'],
 [-3,1,4.5,6,4,1.5,p.k||p.m,p.mt||'leather',{stitch:p.s}],
 [-3.6,4,5.3,1.2,6,.4,p.b,'cloth'],[2.4,4,5.3,1.2,6,.4,p.b,'cloth'],
 [-3.9,5,5.5,1.8,1.6,.6,p.a,'metal'],[2.1,5,5.5,1.8,1.6,.6,p.a,'metal'],
 [-1.5,11.3,1.5,.7,1.3,1,p.b,'cloth'],[.8,11.3,1.5,.7,1.3,1,p.b,'cloth'],[-1.5,12.3,1.5,3,.7,1,p.b,'cloth'],
 [4.5,1,1,1.4,4,2.6,p.k||p.m,p.mt||'leather',{stitch:p.s}]];return b.concat(p.A||[])}
const drip=['yyyyyyyy','yyy.yyyy','y.y.yy.y','y....y..','.....y..'];
const P={
 std:{n:'Стандартный',m:'#94602f',f:'#7a4a24',k:'#a87038',s:'#e6c79a',b:'#4d2f18',a:'#e0ad45',r:'#b5483a'},
 honey:{n:'Банка мёда',m:'#d98f22',f:'#a8662a',k:'#eab23c',s:'#ffe6a3',b:'#5a3517',a:'#fff0c2',r:'#f0c14a',l:'#ffb52e',
  C:[[-5,0,0,10,10,5,'#f4bd35','wool',{f:['yyyyyyyyyy','yykyyyykyy','yykyyyykyy','yppyyyyppy','yyyykkyyyy','kkkkkkkkkk','kkkkkkkkkk','yyyyyyyyyy','kkkkkkkkkk','yyyyyyyyyy'],s:['yyyyy','yyyyy','yyyyy','yyyyy','yyyyy','kkkkk','kkkkk','yyyyy','kkkkk','yyyyy'],pal:{y:'#f4bd35',k:'#2f2013',p:'#f58d6b'}}],[-3.5,10,3.5,.8,2.4,.8,'#2f2013','cloth'],[2.7,10,3.5,.8,2.4,.8,'#2f2013','cloth'],[-3.8,12,3.2,1.4,1.2,1.4,'#2f2013','cloth'],[2.4,12,3.2,1.4,1.2,1.4,'#2f2013','cloth'],[5,5,0,4,4.5,.6,'#dff1ff','glow'],[-9,5,0,4,4.5,.6,'#dff1ff','glow'],[-1,-1.2,1.8,2,1.2,1.6,'#2f2013','cloth']]},
 piglin:{n:'Пиглинский',m:'#5a3a2e',f:'#3f2a2a',k:'#6e4838',s:'#f0c04a',b:'#2a1b18',a:'#ffcf3d',r:'#7d2230',l:'#ff8a2b',
  C:[[-5,0,0,10,9.5,5,'#e59a83','cloth',{f:['pppppppppp','pppppppppp','pwwppppwwp','pwwppppwwp'],pal:{p:'#e59a83',w:'#ffffff'}}],[-2,2.4,5,4,3,1.6,'#d17c6c','cloth',{f:['dddd','dkkd','dkkd'],pal:{d:'#d17c6c',k:'#7d3a34'}}],[-3.4,2,5,1,2,1,'#fff6dc','cloth'],[2.4,2,5,1,2,1,'#fff6dc','cloth'],[-6.6,3.6,1.5,1.6,5,2.6,'#d17c6c','cloth'],[5,3.6,1.5,1.6,5,2.6,'#d17c6c','cloth'],[5.2,2.4,2.2,1.2,1.4,1.2,'#ffcf3d','metal'],[-5.3,9.3,-.3,10.6,1.6,5.6,'#ffcf3d','metal'],[-1,10.9,4,2,1.4,1.2,'#d8324a','glow']]},
 end:{n:'Кристалл Края',m:'#2b2140',f:'#43325f',k:'#352a4e',s:'#c58cff',b:'#15101f',a:'#d9b8ff',r:'#d9dba0',l:'#e58cff',
  C:[[-5,0,0,10,10,5,'#1b1722','cloth',{f:['kkkkkkkkkk','kkkkkkkkkk','kkkkkkkkkk','kkkkkkkkkk','pppkkkkppp','kkkkkkkkkk'],pal:{k:'#1b1722',p:'#0e0b13'}}],[-3,1,5,6,2.6,1,'#2c2536','cloth'],[-2,10,.6,4,.8,4,'#3a3346','cloth'],[-6.2,-2,1.6,1.2,9,1.8,'#1b1722','cloth'],[5,-2,1.6,1.2,9,1.8,'#1b1722','cloth']]},
 sheep:{n:'Плюшевая овечка',m:'#efe9de',f:'#fbf8f1',k:'#dcd2c2',s:'#d88fa3',b:'#b98a6b',a:'#e8b04a',mt:'wool',ft:'wool',r:'#e7a4b5',l:'#ffe9a8',
  C:[[-5.4,1,0,10.8,10,5,'#f6f2ea','wool'],[-3.2,2.4,5,6.4,5.4,1.6,'#d9b8a4','cloth',{f:['wwwwww','ssssss','kwssws'.replace('s','s'),'ssssss','sspps.','ssssss'],pal:{w:'#f6f2ea',s:'#d9b8a4',k:'#2b2020',p:'#d98a95'}}],[-5,5.6,4.6,2,1.2,1.4,'#d9b8a4','cloth'],[3,5.6,4.6,2,1.2,1.4,'#d9b8a4','cloth'],[-3.4,11,1,6.8,1.2,3.4,'#ffffff','wool'],[-4,0,1,2,1.2,3,'#c9a48f','cloth'],[2,0,1,2,1.2,3,'#c9a48f','cloth']]}};
P.sheep.C[1][8].f=['wwwwww','ssssss','kwsswk','ssssss','ssppss','ssssss'];
// New backpacks
const N={
 sculk:[[-4.5,0,0,9,11,4.5,'#0d2f38','leather',{f:['ttttttttt','tctttttct','ttttttttt','bbtttttbb','ttbdddbtt','bbtdddtbb','ttbdddbtt','bbtttttbb','ttttttttt','tcttttttt','tttttttct'],pal:{t:'#0e333d',c:'#136a74',d:'#0a5560',b:'#cfc7a0'}}],[-5.2,9.6,-.4,10.4,2,5.4,'#092229','leather'],[-6.8,10.6,1,2.2,1.2,1.2,'#0e333d','cloth'],[-7.6,11.6,1,1.4,3.6,1.2,'#23c7d2','glow'],[4.6,10.6,1,2.2,1.2,1.2,'#0e333d','cloth'],[6.2,11.6,1,1.4,3.6,1.2,'#23c7d2','glow'],[-5.6,1,1,1.2,6,2.6,'#0b2830','leather'],[4.4,1,1,1.2,6,2.6,'#0b2830','leather',{s:['...','.c.','...','c..','...','.c.'],pal:{c:'#19b8c4'},glow:'c'}]],
 aqua:[[-5,0,0,10,1.6,5.4,'#6a4a30','wood'],[-5,10,0,10,1.4,5.4,'#6a4a30','wood'],[-4.6,1.6,.3,9.2,8.4,4.8,'#3f9fd8','glow',{f:['llllllllll','bbbbbbbbbb','bbbbbbbbbb','bbbbbbbbbb','bbbbbbbbbb','bbbbbbbbbb','cbbbbbbbbb','cbcbbbbbbb','cocbbbbboo','sssssssssss'],s:['lllll','bbbbb','bwbbb','bbbbb','bbbob','bbooo','bbbob','bcbob','ccbob','sssss'],pal:{l:'#a9e4ff',b:'#3f9fd8',w:'#d9f5ff',p:'#ff9fc4',P:'#e87aa8',k:'#2a1830',c:'#58c472',o:'#ff7a4d',s:'#e5d199'},glow:'lbwpPkcos'}],[-5,1.6,4.6,.8,8.4,.8,'#e0ad45','metal'],[4.2,1.6,4.6,.8,8.4,.8,'#e0ad45','metal'],[4.2,1.6,0,.8,8.4,.8,'#e0ad45','metal'],[-5,1.6,0,.8,8.4,.8,'#e0ad45','metal'],[-1.4,11.4,1.8,2.8,1,1.6,'#e0ad45','metal']],
 forge:[[-5,0,0,10,10,5,'#4a2028','wood',{f:['..........','..........','.kkkkkkkk.','.kkkkkkkk.','..........','..kkkkkk..','.kkkkkkkk.','.kkkkkkkk.','.kkkkkkkk.','.kkkkkkkk.'],pal:{k:'#1c0d10',o:'#e2461b',y:'#ff9a26',w:'#ffe27a'},glow:'oyw'}],[-5.5,9.6,-.4,11,1.4,5.8,'#2f1419','metal'],[-5.5,-.6,-.4,11,1.2,5.8,'#2f1419','metal'],[-4.4,11,1,3,5,3,'#4a2028','wood'],[-4.8,15.6,.6,3.8,1,3.8,'#2f1419','metal'],[-3.9,16.6,1.5,2,.5,2,'#ff7a1f','glow'],[1.4,11,1.4,3,1,2.4,'#6b6f78','metal'],[2.2,12,2,1.4,1,1.2,'#6b6f78','metal'],[5,3,1.6,.8,6,.8,'#7a5430','wood'],[4.9,8,.8,1.4,2,2.6,'#6b6f78','metal']],
 shroom:[[-3.8,0,0,7.6,6,4.8,'#e8dcc4','cloth',{f:['........','.gg.....','.gg..dd.','.....dd.','.....dk.','.....dd.'],pal:{g:'#ffd76a',d:'#7a5230',k:'#e0ad45'},glow:'g'}],[-6,6,-1,12,3,7,'#c8322f','cloth',{f:['rwwrrrrrwwr.','rwwrrwwrwwrr','rrrrrwwrrrrr'],s:['rrwwrrr','rrwwrwr','rrrrrrr'],u:['rrrrrrrrrrrr','rwwrrrrrrrrr','rwwrrrrrrwwr','rrrrrrrrrwwr','rrrrrrrrrrrr','rrwwrrrrrrrr','rrwwrrrrrrrr'],pal:{r:'#c8322f',w:'#fff3e6'}}],[-4.4,9,.2,8.8,2.4,4.8,'#d53b36','cloth',{f:['rrrrwwrrr','rrrrwwrrr','rrrrrrrrr'],u:['rrrrrrrrr','rwwrrrrrr','rwwrrrwwr','rrrrrrwwr','rrrrrrrrr'],pal:{r:'#d53b36',w:'#fff3e6'}}],[-5.4,0,3,1,2,1,'#e8dcc4','cloth'],[-5.9,2,2.5,2,1.2,2,'#9a6b4a','cloth'],[-4.6,-.6,-.4,9.2,.8,6,'#5f8f3e','wool']],
};
Object.assign(N,{
 classic:[...A({m:'#66733f',f:'#7a5530',k:'#737f49',s:'#d9c08c',b:'#3f2a18',a:'#c9a04a',mt:'cloth',ft:'leather'}),[-5.4,-2.3,.8,10.8,2.3,2.6,'#b9a57e','roll'],[-3.6,-2.4,.7,.9,2.5,2.8,'#3f2a18'],[2.7,-2.4,.7,.9,2.5,2.8,'#3f2a18'],[3,8.6,5.2,1,3.4,.3,'#e8e2d2'],[3.3,11.6,5.2,.5,1,.3,'#a7472f']],
 vintage:[[-5.5,0,0,11,8.6,4.4,'#7d4030','leather',{stitch:'#d9a878'}],
  ...[[-5.7,-.2],[3.7,-.2],[-5.7,6.8],[3.7,6.8]].map(([x,y])=>[x,y,3,2,2,1.7,'#d8a640','metal']),
  [-3.4,-.1,-.1,1.2,8.9,4.8,'#4a2419'],[2.2,-.1,-.1,1.2,8.9,4.8,'#4a2419'],[-3.7,5,4.5,1.8,1.6,.5,'#d8a640','metal'],[1.9,5,4.5,1.8,1.6,.5,'#d8a640','metal'],
  [-1.6,8.6,1.6,.8,1.2,1.2,'#4a2419'],[.8,8.6,1.6,.8,1.2,1.2,'#4a2419'],[-1.6,9.6,1.6,3.2,.8,1.2,'#4a2419'],
  [-1.8,1.2,4.3,3.6,2.6,.25,'#6d9fae','cloth',{f:['bbbybb','bbwbbb','bwwwgb','ggwggg','gggggg'].map(r=>r+r[5]),r:2,pal:{b:'#7fb6c4',w:'#f1efe4',y:'#f2cf5a',g:'#4f8055'}}],
  [-1.2,5.4,4.3,2.6,2,.25,'#d8b06a','cloth',{f:['yyyyy','yryry','yyryy','yryry'],r:2,pal:{y:'#e0c07c',r:'#b13f34'}}]],
 panda:[[-5,0,0,10,10,5,'#f1ece1','wool',{f:['wwwwwwwwww','wwwwwwwwww','wwwwwwwwww','wkkwwwwkkw','kkgwwwwgkk','kkkwwwwkkk','wkwwwwwwkw','wwwwwwwwww','wwwwwwwwww','wwwwwwwwww'],pal:{w:'#f1ece1',k:'#2b2a30',g:'#ffffff'}}],
  [-5.7,8.6,1.4,3,2.8,1.8,'#2b2a30','wool'],[2.7,8.6,1.4,3,2.8,1.8,'#2b2a30','wool'],
  [-1.7,3,5,3.4,2.4,1,'#ffffff','cloth',{f:['.kk.','....'],pal:{k:'#2b2a30'}}],
  [-6.4,1,5.1,12.8,1.2,1.2,'#74a83d','cloth',{f:['ggdgggdgggdgg'],pal:{g:'#7cb342',d:'#4f7d28'}}],[4.6,2.2,5.4,2.2,1,.5,'#5b9132'],[-6.6,2.2,5.4,1.6,.8,.5,'#5b9132'],
  [-4.4,.2,4.8,2.4,2.6,1.8,'#2b2a30','wool'],[2,.2,4.8,2.4,2.6,1.8,'#2b2a30','wool'],[-4.2,-1,1.2,2.6,1,3.4,'#2b2a30','wool'],[1.6,-1,1.2,2.6,1,3.4,'#2b2a30','wool']],
 catbox:[[-5,0,0,10,7,5,'#bd9058','cloth',{u:['..........','.iiiiiiii.','.iiiiiiii.','.iiiiiiii.','..........'],f:['..........','....tt....','....tt....','....tt....','.k......aa','k.k.....aa','.k.k......'],s:['.....','..t..','..t..','.....','.....'],pal:{t:'#d8b98a',k:'#7a5630',a:'#7a5630',i:'#4a3219'}}],
  [-6.8,6.4,.3,1.8,.6,4.4,'#a87c48'],[5,6.4,.3,1.8,.6,4.4,'#a87c48'],[-4.7,5,5,9.4,2,.5,'#a87c48'],
  [-3.4,6.4,.8,6.8,5,3.8,'#e09a48','cloth',{f:['oodoodo','ooooooo','okoooko','ogwwwgo','owwpwwo'],s:['odod','oooo','oood','oooo'],pal:{o:'#e09a48',d:'#b8702c',k:'#1f2a20',g:'#e09a48',w:'#fbf1e0',p:'#e5808a'}}],
  [-3.4,11.4,1.8,1.9,1.6,1.2,'#e09a48','cloth',{f:['o.','pp'],pal:{o:'#b8702c',p:'#f0b0a8'}}],[1.5,11.4,1.8,1.9,1.6,1.2,'#e09a48','cloth',{f:['.o','pp'],pal:{o:'#b8702c',p:'#f0b0a8'}}],
  [-3,6.3,4.9,1.7,1.4,1,'#fbf1e0'],[1.3,6.3,4.9,1.7,1.4,1,'#fbf1e0']],
 robot:[[-4.6,0,0,9.2,9.4,4,'#80552f','wood'],[-5,-.2,-.2,10,1.4,4.5,'#d09a3c','metal'],[-5,8.6,-.2,10,1.4,4.5,'#d09a3c','metal'],
  [-3.6,10,.8,7.2,2.6,2.8,'#b9743f','metal',{r:2,f:['cccccccccccccc','ckkkkkcckkkkkc','ckkkkkcckkkkkc','ckkkkkcckkkkkc','cccccccccccccc'],pal:{c:'#c98149',k:'#3a1f12'}}],[-.4,12.6,1.8,.8,1.6,.8,'#8a8f98','metal'],[-.8,14.1,1.4,1.6,1.2,1.6,'#ff6a3a','glow'],
  [-6.2,1.2,1,1.4,6.6,1.4,'#c98149','metal'],[4.8,1.2,1,1.4,6.6,1.4,'#c98149','metal'],[-6.4,7.6,.8,1.8,1,1.8,'#d09a3c','metal'],[4.6,7.6,.8,1.8,1,1.8,'#d09a3c','metal']],
 robot_wheel:[[-3,3.5,4.2,6,2,1.1,'#a9743c','wood'],[-1,1.5,4.2,2,6,1.1,'#a9743c','wood'],[-3,3.5,4.25,6,2,1,'#a9743c','wood',{rot:45}],[-1,1.5,4.25,2,6,1,'#a9743c','wood',{rot:45}],[-2.2,2.3,4.1,4.4,4.4,1.3,'#8a5a2c','wood'],[-.9,3.6,4,1.8,1.8,1.8,'#e2b24a','metal']],
 mimic:[[-5,0,0,10,5,5.4,'#94642f','wood'],[-4.5,4.6,.2,9,2.4,4.6,'#4a1220'],[-5.1,6.8,-.2,10.2,3.6,5.8,'#94642f','wood',{f:['bbbbbbbbbb','bwwbbbbwwb','bwkbbbbkwb','bbbbbbbbbb'],pal:{b:'#94642f',w:'#ffe08a',k:'#5a0f1c'},glow:'w'}],
  ...[-4.6,-2.4,1.4,3.6].map(x=>[x,5.7,4.7,1,1.2,.6,'#f4ecd6']),...[-3.5,2.5].map(x=>[x,4.9,4.7,1,1.2,.6,'#f4ecd6']),
  
  [-5.3,-.1,-.1,1.2,5.2,5.7,'#4b4f58','metal'],[4.1,-.1,-.1,1.2,5.2,5.7,'#4b4f58','metal'],[-5.4,6.7,-.3,1.2,3.9,6,'#4b4f58','metal'],[4.2,6.7,-.3,1.2,3.9,6,'#4b4f58','metal'],[-.9,8.8,5.5,1.8,2,.6,'#e0b04a','metal']],
 rocket:[[-3.5,1.6,.4,7,8.4,4.6,'#ece7dc','cloth',{f:['wwwwwww','wwgggww','wgcccgw','wgcCcgw','wgcccgw','wwgggww','wwwwwww','rrrrrrr'],s:['wwwww','wwwww','wwwww','wwwww','wwwww','wwwww','wwwww','rrrrr'],pal:{w:'#ece7dc',g:'#c9963f',c:'#5cc3e8',C:'#d8f6ff',r:'#cf3b34'}}],
  [-3,10,.8,6,1.8,3.8,'#cf3b34'],[-2.1,11.8,1.3,4.2,1.5,2.8,'#cf3b34'],[-1.1,13.3,1.9,2.2,1.4,1.6,'#e2574c'],[-.4,14.7,2.4,.8,1,.7,'#c9963f','metal'],
  [-5.6,-.2,1.8,2.1,4.4,1.8,'#cf3b34'],[3.5,-.2,1.8,2.1,4.4,1.8,'#cf3b34'],[-5.2,4.2,1.8,1.7,1.6,1.8,'#cf3b34'],[3.5,4.2,1.8,1.7,1.6,1.8,'#cf3b34'],[-.8,-.2,4.8,1.6,3.8,1.6,'#b8302b'],[-2.2,.2,1,4.4,1.5,3.2,'#4f545e','metal']],
 bin:[[-4.5,0,0,9,8,5,'#8c999c','metal',{f:['.........','.........','.........','..kkkkk..','.k.....k.','.........'],pal:{k:'#3a4346'}}],[-4.8,-.1,-.2,9.6,1.2,5.5,'#6b777a','metal'],[-4.8,6.4,-.2,9.6,1,5.5,'#6b777a','metal'],
  [-4.1,8,.3,8.2,2,4.4,'#14181a','cloth',{}],
  [-5,10,-.3,10,1.3,5.8,'#9aa7aa','metal'],[-3.4,11.3,.6,6.8,.7,4,'#8c999c','metal'],[-1.4,12,2,.6,1,.8,'#59646a','metal'],[.8,12,2,.6,1,.8,'#59646a','metal'],[-1.4,12.9,2,2.8,.6,.8,'#59646a','metal'],
  [2.6,9.2,4.6,1.8,.8,1.2,'#6fae3a'],[3.4,6.8,5.1,1,2.6,.5,'#7fc244'],[-5.4,4,1.6,.9,1.6,2,'#59646a','metal'],[4.5,4,1.6,.9,1.6,2,'#59646a','metal']],
 turtle:[[-5.2,.4,0,10.4,9.4,1.4,'#d6c68c'],[-4.8,.8,1.4,9.6,8.6,2.2,'#4d8a3e','cloth',{f:['ddddddddd','dgggdgggd','dgGgdgGgd','dgggdgggd','ddddddddd','dgggdgggd','dgGgdgGgd','dgggdgggd','ddddddddd'].map(r=>r+'d'),pal:{d:'#35652c',g:'#5a9b46',G:'#78b85a'}}],
  [-3.4,2.2,3.6,6.8,5.8,1.3,'#5a9b46','cloth',{f:['ddddddd','dggdggd','dgGdGgd','ddddddd','dgGdGgd','dggdggd'],pal:{d:'#35652c',g:'#66a950',G:'#8ccb66'}}],
  [-2,9.4,.6,4,3.4,3.4,'#8cc466','cloth',{f:['aaaaaaaa','akaaaaka','akaaaaka','apaaaapa','aakkkkaa','aaaaaaaa','bbbbbbbb'],r:2,pal:{a:'#8cc466',k:'#24331c',p:'#e59a86',b:'#d6c68c'}}],
  [-7,6.4,.4,2.4,3,1,'#8cc466'],[4.6,6.4,.4,2.4,3,1,'#8cc466'],[-6.4,-.2,.4,2.4,2.2,1,'#8cc466'],[4,-.2,.4,2.4,2.2,1,'#8cc466'],[-.6,-.8,.5,1.2,1.4,.8,'#8cc466']],
 llama:[[-5,0,0,10,8,5,'#ead9bb','wool'],[-5.3,2.4,-.1,10.6,5.8,5.4,'#2f5cab','cloth',{f:['yyyyyyyyyy','bbbbbbbbbb','brbbrbbrbb','rwrrwrrwrr','brbbrbbrbb','ybybybybyb'].map(r=>r+r[0]),s:['yyyyy','bbbbb','brbbr','rwrrw','brbbr','ybyby'].map(r=>r+r[0]),pal:{y:'#f0c24a',b:'#2f5cab',r:'#c8413a',w:'#f7efdc'}}],
  [-2.6,7,2.6,5.2,5.4,3.6,'#ead9bb','cloth',{f:['wwwwwwwwww','wwwwwwwwww','wkkwwwwkkw','wkgwwwwgkw','wwwwwwwwww','wpwwwwwwpw'],r:2,pal:{w:'#f3e6cc',k:'#2c1d16',g:'#ffffff',p:'#e8a99a'}}],
  [-2.5,12.4,3.8,1.2,2.2,1.1,'#ead9bb'],[1.3,12.4,3.8,1.2,2.2,1.1,'#ead9bb'],[-1.2,12.4,3.4,2.4,.8,2,'#f7efdc','wool'],[-2.8,11.2,2.4,5.6,.7,4,'#c8413a'],
  [-6.8,.8,1,1.8,4,3.2,'#7a4a24','leather',{stitch:'#e6c79a'}],[5,.8,1,1.8,4,3.2,'#7a4a24','leather',{stitch:'#e6c79a'}]],
 verity:[[-5,2,2,10,6,6],[-3,0,2,6,10,6],[-4,1,1,8,8,8],[-3,2,0,6,6,10],[-4.5,1.5,2,9,7,6],[-3.5,.5,2,7,9,6]].map(b=>[...b,'#ffe22e','ball']),
});
const std=A(P.std);
// name: [boxes, scale, colour of the straps, light of the glowing parts is always on]
const PACKS={
 standard:[std,.85,'#4d2f18'],classic:[N.classic,.82,'#3f2a18'],vintage:[N.vintage,.9,'#4a2419'],bamboo_basket:[N.panda,.85,'#2b2a30'],cardboard_box:[N.catbox,.85,'#7a5630'],
 cogwheel:[N.robot,.85,'#5a3a20'],
 end_crystal:[P.end.C,.82,'#2c2536'],
 honey_jar:[P.honey.C,.78,'#2f2013'],mini_chest:[N.mimic,.85,'#4b2f16'],piglin_pack:[P.piglin.C,.85,'#7d3a34'],rocket:[N.rocket,.85,'#4f545e'],sheep_plush:[P.sheep.C,.85,'#c9a48f'],
 trash_can:[N.bin,.85,'#59646a'],turtle_shell:[N.turtle,.88,'#35652c'],wandering_bag:[N.llama,.8,'#7a4a24'],
 sculk_heart:[N.sculk,.8,'#092229'],nether_forge:[N.forge,.8,'#2f1419'],mushroom_house:[N.shroom,.85,'#7a5230'],aquarium:[N.aqua,.85,'#6a4a30'],verity:[N.verity,.85,'#2a2410']};

// ---- output
const ASSETS=path.join(__dirname,'../common/src/main/resources/assets/ko_backpacked');
const r4=n=>Math.round(n*1e4)/1e4;
// Every face gets its own area of the texture, repeated pixels around it prevent seams in the distance
function build(name,groups){
  const faces=[];
  for(const g of groups)for(const b of g.boxes){const [,,,W,H,D]=b;b.faces={};
    for(const [id,w,h,pic,flip] of b[7]==='decal'?[['south',W,H,'f']]:[['south',W,H,'f'],['north',W,H,'n'],['east',D,H,'s'],['west',D,H,'s',true],['up',W,D,'u'],['down',W,D,'d']]){
      const pw=Math.max(1,Math.round(w*2)),ph=Math.max(1,Math.round(h*2)),px=[];
      for(let y=0;y<ph;y++)for(let x=0;x<pw;x++){const [c,,a=255]=texel(b,pic,((flip?pw-1-x:x)+.5)/pw*w,(y+.5)/ph*h,w,h);px.push([...c,a])}
      const key=px.join();let f=faces.find(o=>o.key===key&&o.pw===pw);
      if(!f)faces.push(f={key,pw,ph,px});b.faces[id]=f}
    // Glowing pixels of a picture are drawn once more at full brightness
    if(b[8]&&b[8].glow&&b[8].f){const pw=Math.round(W*2),ph=Math.round(H*2),px=[];for(let y=0;y<ph;y++)for(let x=0;x<pw;x++){const [c,on]=texel(b,'f',(x+.5)/pw*W,(y+.5)/ph*H,W,H);px.push([...c,on?255:0])}faces.push(b.glow={pw,ph,px})}}
  faces.sort((a,b)=>b.ph-a.ph||b.pw-a.pw);
  let size=64,ok=false;
  while(!ok){let x=0,y=0,row=0;ok=true;for(const f of faces){if(x+f.pw+2>size){x=0;y+=row;row=0}if(y+f.ph+2>size){ok=false;size*=2;break}f.x=x+1;f.y=y+1;x+=f.pw+2;row=Math.max(row,f.ph+2)}}
  const img=Buffer.alloc(size*size*4);
  for(const f of faces)for(let y=-1;y<=f.ph;y++)for(let x=-1;x<=f.pw;x++){const c=f.px[Math.min(f.ph-1,Math.max(0,y))*f.pw+Math.min(f.pw-1,Math.max(0,x))];const i=((f.y+y)*size+f.x+x)*4;for(let k=0;k<4;k++)img[i+k]=Math.round(c[k])}
  png.write(path.join(ASSETS,'textures/backpack',name+'.png'),size,size,img);
  const uv=f=>[f.x,f.y,f.x+f.pw,f.y+f.ph].map(v=>r4(v/size*16));
  for(const g of groups){
    const {s,dy}=g,pt=(x,y,z)=>[r4(8+x*s),r4((y-dy)*s),r4(8+z*s)];
    const components=g.boxes.flatMap(b=>{const [x,y,z,W,H,D,,m,o]=b;
      const c=g.raw?{from:[x,y,z],to:[x+W,y+H,z+D]}:{from:pt(x,y,z),to:pt(x+W,y+H,z+D)};
      if(o&&o.rot)c.rotation={angle:o.rot,axis:'z',origin:pt(x+W/2,y+H/2,z+D/2)};
      if(m==='glow'||o&&o.lit){c.light_emission=15;c.shade_direction_override='up'}else if(m==='ball')c.shade_direction_override='up';
      c.faces={};for(const id in b.faces)c.faces[id]={uv:uv(b.faces[id]),texture:'#t'};
      const top=b.glow&&{from:[c.from[0],c.from[1],r4(c.to[2]+.01)],to:[c.to[0],c.to[1],r4(c.to[2]+.01)],light_emission:15,shade_direction_override:'up',faces:{south:{uv:uv(b.glow),texture:'#t'}}};
      return top?[c,top]:[c]});
    fs.writeFileSync(path.join(ASSETS,'models/ko_backpacked',g.file+'.json'),JSON.stringify({'fabric:type':'ko_backpacked:open_model',textures:{t:'ko_backpacked:backpack/'+name,particle:'ko_backpacked:backpack/'+name},components},null,1)+'\n');
  }
  return size;
}
const straps=c=>[[5,1,4,1,8,4],[4,1,4,1,1,4],[10,1,4,1,8,4],[11,1,4,1,1,4]].map(b=>[...b,c,'cloth']);
// Functions of the renderer in the coordinates of the boxes
const tools=(name,s,dy)=>{
  const k=s/16,scaled=v=>typeof v==='number'?r4(v*k):{type:'ko_backpacked:and',first:v,second:r4(k),op:'multiply'};
  const push=(...functions)=>({type:'ko_backpacked:push_matrix',functions:functions.flat()});
  const shift=([x,y,z])=>({type:'ko_backpacked:translate_matrix',x:scaled(x),y:scaled(y),z:scaled(z)});
  // The matrix starts in the centre of the block
  const at=([x,y,z],sign)=>({type:'ko_backpacked:translate_matrix',x:r4(sign*x*k),y:r4(sign*((y-dy)*k-.5)),z:r4(sign*z*k)});
  const part=p=>({type:'ko_backpacked:draw_model',model:'ko_backpacked:ko_backpacked/'+(p?name+'_'+p:name)});
  return{part,move:(v,...f)=>push(shift(v),...f),turn:(p,angles,...f)=>push(at(p,1),{type:'ko_backpacked:rotate_matrix',...angles},at(p,-1),...f),
    grow:(p,v,...f)=>push(at(p,1),{type:'ko_backpacked:scale_matrix',...(Array.isArray(v)?{x:v[0],y:v[1],z:v[2]}:{x:v,y:v,z:v})},at(p,-1),...f)}};
if(require.main===module)for(const [name,[still,s,strap]] of Object.entries(PACKS)){
  const anim=ANIMATIONS[name]||{},parts=typeof anim.parts==='function'?anim.parts(N):anim.parts||{};
  const moving=Object.values(parts).flat().map(b=>b.slice(0,6).join()),boxes=still.filter(b=>!moving.includes(b.slice(0,6).join()));
  const dy=Math.min(...boxes.map(b=>b[1])),groups=[{file:name,boxes,s,dy},...Object.entries(parts).map(([p,b])=>({file:name+'_'+p,boxes:b,s,dy})),{file:name+'_straps',boxes:straps(strap),raw:true}];
  if(anim.render){const f=path.join(ASSETS,'ko_backpacked',name+'.json'),j=JSON.parse(fs.readFileSync(f,'utf8'));j.renderer={type:'ko_backpacked:advanced',functions:anim.render(tools(name,s,dy)).flat()};fs.writeFileSync(f,JSON.stringify(j,null,4)+'\n')}
  const h=Math.max(...boxes.map(b=>b[1]+b[4]));
  console.log(name,'texture',build(name,groups),'height',r4((h-dy)*s),'parts',Object.keys(parts).length);
}
module.exports={PACKS};
