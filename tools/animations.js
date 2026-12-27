// Moving parts of the backpacks, used by backpacks.js. For every backpack: base = replaces the still boxes,
// parts = boxes of the moving parts, render = functions of the renderer in assets/ko_backpacked/ko_backpacked/<name>.json
const id=n=>'ko_backpacked:'+n;
const tick={type:id('tick_count')};
const op=(o,...v)=>v.reduce((a,b)=>({type:id('and'),first:a,second:b,op:o}));
const add=(...v)=>op('add',...v),mul=(...v)=>op('multiply',...v),clamp=(v,lo,hi)=>op('max',op('min',v,hi),lo);
const wave=(wavelength,amplitude=1,shift=0,waveform='sine')=>({type:id('waveform'),waveform,wavelength,amplitude,phase:-shift*2*Math.PI*wavelength});
// Time inside a loop of len ticks
const loop=(len,shift=0)=>op('positive_modulo',shift?add(tick,shift):tick,len);
const entity=property=>({type:id('entity_data'),property});
const test=(first,comparison,second)=>({type:id('test_value'),first,second,comparison});
const lt=(a,b)=>test(a,'less_than',b),gt=(a,b)=>test(a,'greater_than_or_equal',b);
const both=(first,second)=>({type:id('and'),first,second}),not=c=>({type:id('inverted'),condition:c});
const between=(v,from,to)=>both(gt(v,from),lt(v,to));
const when=(condition,...functions)=>({type:id('conditional'),condition,functions:functions.flat()});
const either=(c,a,b)=>[when(c,...a),when(not(c),...b)];
// 0 → 1 → 0 between the ticks from and to of a loop, ease = ticks to reach 1
const pulse=(len,from,to,ease)=>clamp(op('min',op('divide',add(loop(len),-from),ease),op('divide',add(to,mul(loop(len),-1)),ease)),0,1);
// Eyes look aside, stay there and return: -1..1
const look=(len=130,shift=0)=>clamp(add(wave(len,1.6,shift),wave(len*.37,.9,shift)),-1,1);
const blink=len=>lt(loop(len),4);

// A tongue of fire: 16 wide, 10 high
const flame=f=>Array.from({length:10},(_,y)=>Array.from({length:16},(_,x)=>{const h=5.2+2.6*Math.sin(x*.9+f*2.1)+1.6*Math.sin(x*1.9-f*2.9)-Math.abs(x-7.5)*.34,d=y-(10-h);
  return d<0?'.':d<1.6?'o':d<3.4?'y':'w'}).join(''));
const mirror=boxes=>boxes.map(([x,y,z,w,h,d,c,m,o])=>[-x-w,y,z,w,h,d,c,m,o&&{...o,f:o.f.map(r=>[...r].reverse().join(''))}]);
const axolotl=(()=>{const shift=boxes=>boxes.map(([x,...b])=>[x-.6,...b]);
  const left=shift([[-.9,-.7,-.25,3,1.3,.5,'#ff9fc4'],[-2.7,-.9,-.3,1.9,1.7,.6,'#ffaccd','cloth',{r:2,f:['pppp','kppk','pppp'],pal:{p:'#ffaccd',k:'#2a1830'}}],[-1.2,.7,-.15,.5,.8,.3,'#e8559a'],[-2,.7,-.15,.5,.9,.3,'#e8559a'],[-2.8,.7,-.15,.5,.8,.3,'#e8559a'],[-.3,-1.3,-.2,.5,.7,.4,'#f287b2'],[1.3,-1.3,-.2,.5,.7,.4,'#f287b2']]);
  const left_tail=shift([[2,-.6,-.12,2,1.4,.24,'#f287b2']]);return{left,left_tail,right:mirror(left),right_tail:mirror(left_tail)}})();
const verity=(()=>{
  const eye=(x,h=4,y=3)=>Array.from({length:h},(_,i)=>[[x,y+i],[x+1,y+i]]).flat();
  const faces={
    smile:[...eye(4),...eye(10),[1,8],[2,8],[13,8],[14,8],[2,9],[13,9],[2,10],[3,10],[12,10],[13,10],[3,11],[4,11],[11,11],[12,11],...[4,5,6,7,8,9,10,11].map(x=>[x,12]),...[5,6,7,8,9,10].map(x=>[x,13])],
    blink:[[3,6],[4,6],[5,6],[6,6],[9,6],[10,6],[11,6],[12,6],[2,8],[13,8],[2,9],[13,9],[3,10],[12,10],[4,11],[11,11],...[5,6,7,8,9,10].map(x=>[x,12])],
    wink:[...eye(4),[9,5],[10,4],[11,4],[12,5],[2,9],[3,10],[4,11],...[5,6,7,8,9].map(x=>[x,12]),[10,11],[11,10],[12,9],['r',7,13],['r',8,13],['r',9,13],['r',8,14]],
    laugh:[[3,6],[4,5],[5,5],[6,6],[9,6],[10,5],[11,5],[12,6],...[3,4,5,6,7,8,9,10,11,12].map(x=>[x,9]),...[3,4,5,6,7,8,9,10,11,12].map(x=>[x,10]),...[4,5,10,11].map(x=>[x,11]),...[6,7,8,9].map(x=>['r',x,11]),...[5,10].map(x=>[x,12]),...[6,7,8,9].map(x=>['r',x,12])],
    bored:[...[3,4,5,6,9,10,11,12].map(x=>[x,4]),...eye(5,2,5),...eye(11,2,5),...[5,6,7,8,9,10].map(x=>[x,11])],
    // Monsters are near: wide eyes and a trembling mouth
    scared:[...[4,5,10,11].flatMap(x=>[[x,2],[x,7]]),...[3,6,9,12].flatMap(x=>[3,4,5,6].map(y=>[x,y])),...['w',].flatMap(c=>[4,5,10,11].flatMap(x=>[3,4,5,6].map(y=>[c,x,y]))),[4,5],[11,5],...[4,6,8,10].map(x=>[x,11]),...[5,7,9,11].map(x=>[x,12])],
    hurt:[[3,3],[4,4],[5,5],[4,6],[3,7],[12,3],[11,4],[10,5],[11,6],[12,7],...[6,7,8,9].flatMap(x=>[[x,9],[x,13]]),...[5,10].flatMap(x=>[10,11,12].map(y=>[x,y])),...[6,7,8,9].flatMap(x=>[10,11,12].map(y=>['r',x,y]))]};
  const parts={};
  for(const n in faces){const g=Array.from({length:16},()=>Array(16).fill('.'));for(const p of faces[n]){const [c,x,y]=p.length>2?p:['k',...p];g[y][x]=c}
    const rows=g.map(r=>r.join('')),o={r:2,pal:{k:'#120d05',r:'#d8434e',w:'#ffffff'}};
    parts[n]=[[-4,1,9,8,8,.03,'#000000','decal',{...o,f:rows}],[-3,2,10,6,6,.03,'#000000','decal',{...o,f:rows.slice(2,14).map(r=>r.slice(2,14))}]]}
  return parts})();

// The crystal of the End: a core in two glass frames, every frame is the 12 edges of a cube around the centre
const CRYSTAL=[0,13.4,3];
const frame=(size,t,colour)=>{const h=size/2,[X,Y,Z]=CRYSTAL,ends=[-h,h-t],boxes=[];
  for(const a of ends)for(const b of ends)boxes.push([X+a,Y-h,Z+b,t,size,t,colour,'glow'],[X-h+t,Y+a,Z+b,size-2*t,t,t,colour,'glow'],[X+a,Y+b,Z-h+t,t,t,size-2*t,colour,'glow']);return boxes};
const core=(()=>{const rows=['pmmd','mwpm','mpmd','dmdp'],o={r:2,f:rows,s:rows,u:rows,pal:{p:'#ff8df5',m:'#e04fe0',d:'#a32bc4',w:'#ffe6ff'}};return[[-1,12.4,2,2,2,2,'#e04fe0','glow',o]]})();

module.exports={
 cogwheel:{parts:P=>({wheel:P.robot_wheel,eye:[[-.5,10.85,3.55,1,.9,.2,'#8dfcff','glow']]}),
  render:({part,move,turn})=>[part(),...[-1.65,1.65].map(x=>when(not(blink(90)),move([add(x,mul(look(120),.55)),0,0],part('eye')))),
   turn([0,4.5,4.9],{z:add(mul(tick,4),mul(entity('walk_position'),16))},part('wheel'))]},

 end_crystal:{parts:{outer:frame(3.8,.4,'#e6dcff'),inner:frame(2.9,.3,'#d9a6ff'),core,eyes:[[-5,5,5,3,1,.12,'#d05cff','glow'],[2,5,5,3,1,.12,'#d05cff','glow']],pupils:[[-4,5,5.05,1,1,.14,'#ffe3ff','glow'],[3,5,5.05,1,1,.14,'#ffe3ff','glow']],spark:[[-.25,0,0,.5,.5,.5,'#b04cff','glow']]},
  render:({part,move,turn})=>[part(),when(not(blink(110)),part('eyes'),move([look(140),0,0],part('pupils'))),
   move([0,wave(20,.4),0],...[['outer',3],['inner',-4],['core',5]].map(([p,speed])=>turn(CRYSTAL,{y:add(mul(tick,speed),mul(entity('walk_position'),8))},turn(CRYSTAL,{x:55},turn(CRYSTAL,{y:45},part(p)))))),
   ...[0,1,2,3,4].map(i=>move([wave(53+i*9,7.2,i*.2),add(1.5+i*2.2,wave(37+i*6,1.6,i*.3)),add(3.4,wave(53+i*9,3.6,i*.2+.25))],part('spark'))),
   when(lt(loop(4),1),{type:id('spawn_particle'),particle:{type:'minecraft:portal'},position:{x:wave(7.3,.45),y:wave(11.9,.45),z:add(.25,wave(5.1,.25))},motion:{x:wave(9.7,.5),y:wave(6.1,.4),z:wave(13.3,.5)}})]},

 honey_jar:{parts:{left:[[-9,5,0,4,4.5,.6,'#dff1ff','glow']],right:[[5,5,0,4,4.5,.6,'#dff1ff','glow']],
   feelers:[[-3.5,10,3.5,.8,2.4,.8,'#2f2013','cloth'],[-3.8,12,3.2,1.4,1.2,1.4,'#2f2013','cloth']],feeler2:[[2.7,10,3.5,.8,2.4,.8,'#2f2013','cloth'],[2.4,12,3.2,1.4,1.2,1.4,'#2f2013','cloth']]},
  // The wings flutter in short bursts and move slowly between them
  render:({part,turn})=>{const flap=add(wave(40,7),mul(wave(4,20),pulse(100,0,36,6)));return[part(),turn([-5,7,.3],{y:add(flap,-6)},part('left')),turn([5,7,.3],{y:add(mul(flap,-1),6)},part('right')),
   turn([-3.1,10,3.9],{z:wave(34,9),x:wave(47,7)},part('feelers')),turn([3.1,10,3.9],{z:wave(34,9,.4),x:wave(47,7,.3)},part('feeler2'))]}},

 piglin_pack:{parts:{pupil:[[-.5,5.5,5,1,2,.15,'#221512']],lids:[[-4,5.5,5,2,2,.2,'#d98a74'],[2,5.5,5,2,2,.2,'#d98a74']],nose:[[-2,2.4,5,4,3,1.6,'#d17c6c','cloth',{f:['dddd','dkkd','dkkd'],pal:{d:'#d17c6c',k:'#7d3a34'}}]]},
  render:({part,move,turn})=>{const sniff=pulse(110,20,56,6);return[part(),...either(blink(80),[part('lids')],[-3,3].map(x=>move([add(x,mul(look(120),.5)),0,0],part('pupil')))),
   move([0,mul(wave(7,.35),sniff),0],turn([0,3.9,5.8],{z:mul(wave(14,6),sniff)},part('nose')))]}},

 bamboo_basket:{parts:{bamboo:[[-6.4,1,5.1,12.8,1.2,1.2,'#74a83d','cloth',{f:['ggdgggdgggdgg'],pal:{g:'#7cb342',d:'#4f7d28'}}],[4.6,2.2,5.4,2.2,1,.5,'#5b9132'],[-6.6,2.2,5.4,1.6,.8,.5,'#5b9132'],[-4.4,.2,4.8,2.4,2.6,1.8,'#2b2a30','wool'],[2,.2,4.8,2.4,2.6,1.8,'#2b2a30','wool']],
   mouth:[[-1.1,2.5,5,2.2,.9,.95,'#5a2a2e'],[-1.4,2.1,5,2.8,.7,1,'#ffffff']],lids:[[-4,5,5,3,2,.2,'#2b2a30','wool'],[1,5,5,3,2,.2,'#2b2a30','wool']]},
  render:({part,move,turn})=>{const eat=pulse(170,10,95,10),bite=mul(add(.5,wave(8,.5)),eat);return[part(),when(blink(100),part('lids')),
   move([0,add(.35,mul(bite,-.6)),0],part('mouth')),
   move([mul(eat,1.2),add(mul(eat,1.5),mul(bite,-.35)),mul(eat,.75)],turn([0,1.6,5.7],{z:mul(eat,add(7,wave(16,3)))},part('bamboo')))]}},

 cardboard_box:{parts:{cat:[[-3.4,6.4,.8,6.8,5,3.8,'#e09a48','cloth',{r:2,f:['oooddooooddooo','oooddoddoddooo','ooooooddoooooo','oggggooooggggo','oggggooooggggo','oggggooooggggo','wwoooowwoooowo'.replace(/o$/,'w'),'wwwwwwppwwwwww','owwwwkwwkwwwwo','ooowwwkkwwwooo'],s:['odod','oooo','oood','oooo','oooo'].map(r=>r+r+''),pal:{o:'#e09a48',d:'#b8702c',k:'#6b4326',g:'#c4dc57',w:'#fbf1e0',p:'#e5808a'}}],
    [-3.4,11.4,1.8,1.9,1.6,1.2,'#e09a48','cloth',{f:['o.','pp'],pal:{o:'#b8702c',p:'#f0b0a8'}}],[1.5,11.4,1.8,1.9,1.6,1.2,'#e09a48','cloth',{f:['.o','pp'],pal:{o:'#b8702c',p:'#f0b0a8'}}]],
   pupil:[[-.35,8.4,4.6,.7,1.5,.12,'#1f2a20']],lids:[[-2.9,8.4,4.6,1.95,1.5,.14,'#c98238'],[1.05,8.4,4.6,1.95,1.5,.14,'#c98238']],paws:[[-3,6.3,4.9,1.7,1.4,1,'#fbf1e0'],[1.3,6.3,4.9,1.7,1.4,1,'#fbf1e0']]},
  render:({part,move})=>{const hide=pulse(220,130,212,14),peek=pulse(220,150,176,8);return[part(),
   when(lt(hide,.98),move([0,mul(hide,-1.7),mul(hide,-1.8)],part('paws'))),
   move([0,add(mul(hide,-6.3),mul(peek,2.4)),0],part('cat'),...either(blink(70),[part('lids')],[-1.95,2].map(x=>move([add(x,mul(look(110),.55)),0,0],part('pupil')))))]}},

 mini_chest:{parts:{lid:[[-5.1,6.8,-.2,10.2,3.6,5.8,'#94642f','wood',{f:['bbbbbbbbbb','bwwbbbbwwb','bwwbbbbwwb','bbbbbbbbbb'],pal:{b:'#94642f',w:'#ffe08a'},glow:'w'}],[-5.4,6.7,-.3,1.2,3.9,6,'#4b4f58','metal'],[4.2,6.7,-.3,1.2,3.9,6,'#4b4f58','metal'],[-.9,8.8,5.5,1.8,2,.6,'#e0b04a','metal'],...[-4.6,-2.4,1.4,3.6].map(x=>[x,5.7,4.7,1,1.2,.6,'#f4ecd6'])],
   pupil:[[-.5,7.95,5.62,1,1,.15,'#5a0f1c']],tongue:[[-1.3,2.4,5.2,2.6,2.9,.8,'#d9596c','cloth',{f:['ppp','pdp','pdp'],pal:{p:'#dc6074',d:'#b8435a'}}],[-1.3,4.6,1.6,2.6,.7,4.4,'#d9596c']]},
  render:({part,move,turn})=>{const open=pulse(120,30,96,7),lick=pulse(120,38,90,8);return[part(),
   when(gt(lick,.02),move([mul(wave(26,.7),lick),0,add(-3.7,mul(lick,3.7))],turn([0,5,5],{x:mul(wave(13,5),lick)},part('tongue')))),
   turn([0,6.8,-.2],{x:mul(open,add(-22,wave(12,3)))},part('lid'),when(not(blink(85)),...[-3,3].map(x=>move([add(x,mul(look(100),.5)),mul(wave(61,.3),1),0],part('pupil')))))]}},

 trash_can:{parts:{lid:[[-5,10,-.3,10,1.3,5.8,'#9aa7aa','metal'],[-3.4,11.3,.6,6.8,.7,4,'#8c999c','metal'],[-1.4,12,2,.6,1,.8,'#59646a','metal'],[.8,12,2,.6,1,.8,'#59646a','metal'],[-1.4,12.9,2,2.8,.6,.8,'#59646a','metal']],
   eyes:[[-3.2,8.3,4.7,2.2,1.4,.12,'#ffd84a','glow'],[1,8.3,4.7,2.2,1.4,.12,'#ffd84a','glow']],pupil:[[-.4,8.45,4.75,.8,1.1,.15,'#14181a']]},
  // Two quick claps while it grumbles, then one long look around
  render:({part,move,turn})=>{const gape=op('max',op('max',pulse(150,20,30,4),pulse(150,32,42,4)),pulse(150,70,125,8));return[part(),
   when(not(blink(75)),part('eyes'),...[-2.1,2.1].map(x=>move([add(x,mul(look(115),.65)),0,0],part('pupil')))),turn([0,10,-.3],{x:mul(gape,add(-20,wave(18,2)))},part('lid'))]}},

 wandering_bag:{parts:{muzzle:[[-1.6,8.6,6.2,3.2,1.2,1.3,'#fff6e2','cloth',{f:['wkkkkw','wwkkww'],r:2,pal:{w:'#fff6e2',k:'#6b4a3a'}}]],jaw:[[-1.4,7.4,6.2,2.8,1.1,1.1,'#fff6e2','cloth',{f:['kkkkkk','wwwwww'],r:2,pal:{w:'#fff6e2',k:'#6b4a3a'}}]],lids:[[-2.1,9.9,6.2,1.1,1.1,.12,'#d9c49c'],[1,9.9,6.2,1.1,1.1,.12,'#d9c49c']]},
  // The jaw of a llama goes round: aside and down
  render:({part,move})=>{const chew=pulse(150,0,112,8);return[part(),when(blink(90),part('lids')),move([0,mul(wave(12,.12,.25),chew),0],part('muzzle')),
   move([mul(wave(12,.75),chew),mul(add(wave(12,.35,.25),-.35),chew),0],part('jaw'))]}},

 sculk_heart:{parts:{left:[[-6.8,10.6,1,2.2,1.2,1.2,'#0e333d'],[-7.6,11.6,1,1.4,3.6,1.2,'#1a9aa6','glow']],right:[[4.6,10.6,1,2.2,1.2,1.2,'#0e333d'],[6.2,11.6,1,1.4,3.6,1.2,'#1a9aa6','glow']],
   tips:[[-7.65,11.55,.95,1.5,3.7,1.3,'#8ff8ff','glow']],tips2:[[6.15,11.55,.95,1.5,3.7,1.3,'#8ff8ff','glow']],
   heart:[[-1.6,2.9,4.5,3.2,3.2,.35,'#19b8c4','cloth',{r:2,f:['.cccc.','cgggcc','cgwggc','cgggcc','.cccc.','..cc..'],pal:{c:'#1ec4cf',g:'#7df3f5',w:'#e6ffff'},glow:'cgw'}]],
   light:[[-4.5,0,4.5,9,11,.04,'#000000','decal',{lit:true,f:['.........','.c.....c.','.........','.........','...ccc...','...c.c...','...ccc...','.........','.........','.c.......','.......c.'],pal:{c:'#8ff8ff'}}]]},
  render:({part,turn,grow})=>{const beat=op('max',pulse(70,0,14,5),pulse(70,18,34,6)),on=gt(beat,.15),ear=s=>({z:mul(s,add(wave(46,8),mul(beat,wave(5,6)))),x:wave(61,6)});return[part(),when(on,part('light')),
   grow([0,4.5,4.6],add(1,mul(beat,.22)),part('heart')),turn([-4.8,11.2,1.6],ear(1),part('left'),when(on,part('tips'))),turn([4.8,11.2,1.6],ear(-1),part('right'),when(on,part('tips2')))]}},

 nether_forge:{parts:{...Object.fromEntries([0,1,2,3].map(f=>['fire'+f,[[-4,0,5,8,5,.04,'#000000','decal',{lit:true,r:2,f:flame(f),pal:{o:'#e2461b',y:'#ff9a26',w:'#ffe27a'}}]]])),puff:[[-.7,-.7,-.7,1.4,1.4,1.4,'#8b8488','wool']],ember:[[-3.9,16.6,1.5,2,.5,2,'#ff7a1f','glow']]},
  render:({part,move,grow})=>[part(),...[0,1,2,3].map(f=>when(between(loop(16),f*4,f*4+4),part('fire'+f))),grow([-2.9,16.6,2.5],add(1,wave(23,.12)),part('ember')),
   // Puffs of smoke rise from the chimney and melt away
   ...[0,1,2].map(i=>{const t=op('divide',loop(48,i*16),48);return move([add(-2.9,mul(t,wave(31,1,i*.3))),add(17,mul(t,4.5)),add(2.5,mul(t,-.8))],grow([0,0,0],op('max',add(1.1,mul(t,-1.1)),.01),part('puff')))}),
   when(lt(loop(9),1),{type:id('spawn_particle'),particle:{type:'minecraft:smoke'},position:{x:-.145,y:.4,z:.125},motion:{y:.03}})]},

 aquarium:{parts:{...axolotl,bubble:[[-.25,0,0,.5,.5,.3,'#e4fbff','glow']],small:[[-.17,0,0,.34,.34,.25,'#c8f2ff','glow']]},
  // It must stay in the frame: x -4.2..4.2, y 1.6..10 and z 5.1..5.4. So it turns by getting narrow, as a turn in depth would stick out
  render:({part,move,turn,grow})=>{const way=mul(wave(200,1,.25),9),wide=clamp(op('max',way,mul(way,-1)),.12,1);const fish=(view,tail)=>[part(view),turn([tail,0,0],{z:wave(12,11)},part(view+'_tail'))];
   return[part(),move([wave(200,1.75),add(5.9,wave(63,.7)),5.2],grow([0,0,0],[mul(wide,.62),.62,.62],turn([0,0,0],{z:wave(63,5,.25)},...either(gt(way,0),fish('right',-1.4),fish('left',1.4))))),
   ...[[-3.4,0,'bubble',60],[2.9,25,'bubble',74],[-1.2,40,'small',52],[1.1,8,'small',66],[3.5,50,'small',58]].map(([x,s,p,len],i)=>move([add(x,wave(17+i*3,.25)),add(2.2,mul(op('divide',loop(len,s),len),6.8)),5.08],part(p)))]}},

 verity:{parts:verity,
  render:({part,move})=>{const t=loop(400),calm=[
    ...either(lt(loop(75),4),[when(not(between(t,300,340)),part('blink'))],[when(lt(t,150),part('smile')),when(between(t,150,190),part('wink')),when(between(t,190,240),part('smile')),when(between(t,240,300),part('bored')),when(gt(t,340),part('smile'))]),when(between(t,300,340),move([0,wave(6,.15),0],part('laugh')))];
   return[part(),...either(gt(entity('recently_hurt'),1),[move([wave(3,.12),0,0],part('hurt'))],either(gt(entity('monster_nearby'),1),[move([wave(4,.1),0,0],part('scared'))],calm))]}},
};
