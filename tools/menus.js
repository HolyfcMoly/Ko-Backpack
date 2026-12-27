// Generates the icons of the menus and the frames of the backpack menu: node tools/menus.js
// 1. draws the icons, 2. draws the dock and the panels of the default frame, 3. recolours all sprites for every frame, 4. draws the animated decorations
const fs=require('fs'),path=require('path'),{read,write}=require('./png.js');
const SPRITES=path.join(__dirname,'../common/src/main/resources/assets/ko_backpacked/textures/gui/sprites');
const hex=c=>[1,3,5].map(i=>parseInt(c.slice(i,i+2),16));

// ---- icons. Letters of the colours: d dark, m middle, l light brown; w white, s its shade, o its outline
const PAL={d:'#6a5239',m:'#9f8462',l:'#c9aa84',w:'#f6ece1',s:'#cdbfb2',o:'#8f8273',k:'#2c1f0f',g:'#8be83a',G:'#56a821',r:'#ec4a3f',R:'#a8242b',y:'#ffd24a',Y:'#c98b1c',t:'#4fd0c8',b:'#4a3a28',B:'#6a5540',f:'#fff8ee',K:'#5a3310',c:'#7df3f5'};
const icon=(name,rows,swap={})=>{const w=Math.max(...rows.map(r=>r.length)),h=rows.length,b=Buffer.alloc(w*h*4);
  const p=path.join(SPRITES,name+'.png');if(fs.existsSync(p)){const old=read(p);if(old.w!==w||old.h!==h)throw new Error(name+' must be '+old.w+'x'+old.h+' and not '+w+'x'+h)}
  rows.forEach((r,y)=>{if(r.length!==w)throw new Error(name+' row '+y);[...r].forEach((c,x)=>{c=swap[c]||c;if(c!=='.')b.set([...hex(PAL[c]),255],(y*w+x)*4)})});write(p,w,h,b)};
// Draws a border around the filled pixels, for icons that lie on dark buttons
const outline=(rows,c='o')=>{const at=(x,y)=>rows[y]&&rows[y][x]||'.';return rows.map((r,y)=>[...r].map((v,x)=>v!=='.'?v:[[1,0],[-1,0],[0,1],[0,-1]].some(([a,b])=>at(x+a,y+b)!=='.')?c:'.').join(''))};
const B='backpack/',flip=rows=>rows.map(r=>[...r].reverse().join(''));

icon(B+'player_inventory',['...dddd...','..dllmmd..','..dlmmmd..','..dmmmmd..','...dddd...','.dddddddd.','dllmmmmmmd','dlmmmmmmmd','dmmmmmmmmd','dddddddddd']);
icon(B+'sort',['..d.......','..d.dddddd','..d.llllll','..d.......','..d..ddddd','..d..lllll','..d.......','d.d.d..ddd','.ddd...lll','..d.......']);
icon(B+'customise',['...dddd...','..d....d..','.dddddddd.','.dllmmmmd.','.dlmmmmmd.','.ddyddydd.','ddmmmmmmdd','dddllllddd','ddmllllmdd','.dddddddd.'],{y:'l'});
icon(B+'menus',['dddddddddd','dllmmmmmmd','dldddddddd'.slice(0,8)+'md','dmd.l..dmd','dmdlll.dmd','dmd.l.ldmd','dmd..llddd'.slice(0,7)+'dmd','dmddddddmd','dmmmmmmmmd','dddddddddd']);
icon(B+'management',['.dddd.dddd','.dllm.dllm'.replace(/m/g,'d'),'.dmmd.dmmd','.dddd.dddd','..........','.dddd.....','.dlld..d..','.dmmd.ddd.','.dddd..d..','..........']);
for(const n of ['customise','menus']){const p=read(path.join(SPRITES,B+n+'.png'));for(let i=0;i<p.data.length;i+=4)if(p.data[i+3]){const v=p.data[i]<120?hex(PAL.w):p.data[i]<180?hex(PAL.o):hex(PAL.s);p.data.set(v,i)}write(path.join(SPRITES,B+n+'_light.png'),p.w,p.h,p.data)}
const gear=['....dd....','.dd.dd.dd.','.dmmmmmmd.','..mmddmm..','ddmd..dmdd','ddmd..dmdd','..mmddmm..','.dmmmmmmd.','.dd.dd.dd.','....dd....'];
icon(B+'config',gear);icon(B+'settings',gear,{d:'s',m:'w'});
// Sliders instead of the spanner
const sliders=['..........','...ll.....','dddllddddd','...mm.....','......ll..','ddddddlldd','......mm..','.ll.......','dllddddddd','.mm.......'];
icon(B+'augment_settings',sliders,{l:'d',m:'d',d:'m'});icon(B+'augment_settings_disabled',sliders,{l:'l',m:'l',d:'l'});icon(B+'augment_settings_focused',sliders,{l:'f',m:'f',d:'d'});
// Gems instead of the round lamps
const gem=['...oooo...','..oLLLLo..','.oLLLLLLo.','oLfLLLLDDo','oLLLLLLDDo','oLLLLLDDDo','oLLLLLDDDo','.oLLLDDDo.','..oDDDDo..','...oooo...'];
for(const [n,L,D] of [['on','g','G'],['off','r','R']]){icon(B+'augment_toggle_'+n,gem,{L,D,o:'d'});icon(B+'augment_toggle_'+n+'_focused',gem,{L,D,o:'f'})}
// Locks with a round body and a keyhole
const shut=['...dddd...','..dd..dd..','..d....d..','.dddddddd.','dllmmmmmmd','dlmmddmmmd','dmmmddmmmd','dmmmmdmmmd'.replace('mmmmd','mmmdd').slice(0,10),'.dmmmmmmd.','..dddddd..'];
const open=['.....dddd.','....dd..dd','....d....d','.dddddddd.','dllmmmmmmd','dlmmddmmmd','dmmmddmmmd','dmmmddmmmd','.dmmmmmmd.','..dddddd..'];
icon(B+'lock_enabled',shut);icon(B+'lock_disabled',open);icon(B+'lock_purchasable',['....dddd..','...dd..dd.','...d....d.','.dddddddd.','dllmmmmmmd','dlmmffmmmd','dmffffffmd','dmmmffmmmd','.dmmffmmd.','..dddddd..'],{});
const lock=['....kkkk....','...kwssbk...','..kwk..kbk..','..ksk..kbk..','.kkkkkkkkkk.','kswwBBBBBBbk','kwBBBkkBBBbk','kwBBBkkBBBbk','kBBBBBkBBBbk','kBBBBBkBBbbk','.kbbbbbbbbk.','..kkkkkkkk..'];
icon(B+'lock',lock);icon(B+'lock_outlined',outline(['.'.repeat(14),...lock.map(r=>'.'+r+'.'),'.'.repeat(14)],'f'));
const next=['kkkkkkkkkkkk','kBBBBBBBBBBk','kBbbbbbbbbBk','kBbbwwbbbbBk','kBbbbwwbbbBk','kBbbbbwwbbBk','kBbbbbwwbbBk','kBbbbwwbbbBk','kBbbwwbbbbBk','kBbbbbbbbbBk','kBBBBBBBBBBk','kkkkkkkkkkkk'];
icon(B+'next',next);icon(B+'previous',flip(next));
// A feather
icon(B+'rename',['......dddd','....ddmmld','...dmmmld.','..dmmmld..','..dmmldd..','.dmmldd...','.dmld.....','.ddd......','.d........','d..ddddddd']);
icon(B+'editbox/search',['............','..oooo......','.offsso.....','offs..so....','ofs...so....','ofs...so....','.osssso.....','..oooofo....','......offo..','.......offo.','........oo..','............'],{});
icon(B+'exp_orb',['...kkk...','.kkGGGkk.','.kGgggGk.','kGgfyggGk','kGgyyggGk','kGgggggGk','.kGgggGk.','.kkGGGkk.','...kkk...']);
const arrow=['ww..','.ww.','..ww','..ww','.ww.','ww..'];
for(const [n,r] of [['arrow_right',arrow],['arrow_left',flip(arrow)],['stepper_increment',arrow],['stepper_decrement',flip(arrow)]])icon(B+n,r);
const on=['kkkkkk','kgffgk','kgffgk'.replace(/f/g,'g'),'kGggGk','kGGGGk','kkkkkk'],off=['kkkkkk','kmbbmk','kbmmbk','kbmmbk','kmbbmk','kkkkkk'];
for(const n of [B+'toggle_','widget/button/toggle_']){icon(n+'on',on);icon(n+'off',off)}
// Augments, 12x12
const A={
 empty:['............','............','....wwww....','..ww....ww..','..w......w..','............','............','..w......w..','..ss....ss..','....ssss....','............','............'],
 farmhand:['............','.....w..w...','..w..ww.w...','..ww.ww.ww..','..ww.www.w..','...www.www..','....w.ww....','....wss.....','.....s......','.....s......','...sssss....','............'],
 funnelling:['............','.....ww.....','.....ww.....','...w.ww.w...','...wwwwww...','....wwww....','.....ss.....','.ww......ww.','.ws......sw.','.wssssssssw.','.ssssssssss.','............'],
 giant:['.....yy.....','....yYYy....','...yYYYYy...','....wwww....','...wwwwww...','..wwwwwwww..','..wssssssw..','..wwwsswww..','..wwwsswww..','..wwwwwwss..','...ssssss...','............'],
 hopper_bridge:['............','.wwwwwwwwww.','.wssssssssw.','..wwwwwwww..','...wsssss...','....wwww....','.....ss.....','.....ss.....','...ssssss...','..w......w..','............','............'].map((r,i)=>i===9?'....wwww....':r),
 imbued_hide:['............','.ww.wwww.ww.','.wwwwwwwwww.','..wwwwwwww..','..wwyyyyww..','..wwyffyww..','..wwyyyyww..','..wwwyywws..','.wwwwwwwsss.','.ws.ssss.ss.','............','............'],
 immortal:['............','..ww....ww..','.wwwwwwwwww.','.wwffwwwwws.','.wwfwwwwwws.','.wwwwwwwwws.','..wwwwwwss..','...wwwwss...','....wwss....','.....ss.....','............','............'],
 lightweaver:['............','.....yy.....','....yyyy....','....yffy....','....YyyY....','.....ww.....','.....ws.....','.....ws.....','.....ws.....','.....ss.....','............','............'],
 lootbound:['............','.ff......ff.','.ss......ss.','.ww......ww.','.ww......ws.','.ww......ws.','.www....wws.','..wwwwwwws..','...wwwwss...','....ssss....','............','............'],
 quiverlink:['............','.wwww..wwww.','.....ww.www.','......wwwww.','.....ww.w.w.','....ww..w...','...ww...w...','..ww....w...','sww.....w...','sssw....w...','.ss.........','............'],
 recall:['............','.....ww.....','....wwww....','...wwwwww...','..wwwwwwww..','.wwwwwwwwww.','..wwwwwwww..','..wwwsswww..','..wwwsswws..','..wwwssws s.'.replace(' ','.').slice(0,10)+'..','............','............'],
 reforge:['............','...wwwwww...','...wwwwwws..','...ssssss...','.....ww.....','.....ws.....','.....ws.....','..y..ws..y..','...y.ss.y...','............','.ssssssssss.','............'],
 seedflow:['............','.www....www.','.wwww..wwws.','..wwwwwwws..','...wsswss...','.....ws.....','.....ws.....','.....ws.....','...yyyyyy...','..yyYYYYyy..','.YYYYYYYYYY.','............']};
for(const n in A)icon('augment/'+n,outline(A[n]));


// ---- items and the icons inside of texts
const TEXTURES='../../'; // From the sprites to the other textures
icon(TEXTURES+'item/unlock_token',['................','...KKKK.........','..KfyyyK........','.KfyKKyYK.......','.KyKttKyK.......','.KyKctKYK.......','.KyyKKyYK.......','..KyyyYyyK......','...KKKKyyyK.....','.......KyyyK....','........KyyyK...','.......KyYyyyK..','........KKKyYyK.','.........KyYKyK.','..........KKKYK.','.............K..']);
const pack=['......kkkk......','.....kmkkmk.....','....kkkkkkkk....','...kllmmmmmdk...','..kllmmmmmmmdk..','..klmmmmmmmmdk..','..kmmmmmmmmddk..','..kkkkkyykkkkk..','.kdkllmyYmmdkdk.','.kmklmmmmmmdkmk.','.kmkkkkkkkkkkmk.','.kdklmmyymmdkdk.','..kkmmmYYmmdkk..','...kmmmmmmddk...','....kkkkkkkk....','................'];
icon(TEXTURES+'item/backpack',pack);
icon('item/empty_backpack_slot',pack.map(r=>r.replace(/[^k.]/g,'.')),{k:'B'});
{const mouse=['.dddddddd.','dwwwyywwsd','dwwwyywwsd','dwwwyywwsd','ddddddddds','dwwwwwwwsd','dwwwwwwwsd','dwwwwwwssd','.dsssssssd','..ddddddd.'].map(r=>r.slice(0,9)+'.'),
 key=['.dddddddddddddddddd.','d'+'w'.repeat(18)+'d','','','','','','d'+'s'.repeat(18)+'d','d'.repeat(20),'.dddddddddddddddddd.'],
 text=['dddwdwdwdwdddwddd','dwwwdwdwdwdwwwwdw','dddwdddwdwddwwwdw','wwdwdwdwdwdwwwwdw','dddwdwdwdwdwwwwdw'],
 home=['....ww....','...wwww...','..wwwwww..','.wwwwwwww.','..wwsssw..'.replace('sss','oow'),'..wwoowws.'.slice(0,8)+'..','..wsoosw..','..........','..........','..........'];
 for(let i=0;i<5;i++)key[i+2]='d'+text[i]+'sd';icon(TEXTURES+'gui/icons',mouse.map((r,i)=>r+key[i]+home[i]))}
// ---- the dock: planks with copper corners, a copper rim around the opening and a dark inside
{const w=32,b=Buffer.alloc(w*w*4),put=(x,y,c,k=1)=>b.set([...hex(c).map(v=>Math.min(255,Math.round(v*k))),255],(y*w+x)*4),noise=(x,y)=>{const n=Math.sin(x*127.1+y*311.7)*43758.5453;return n-Math.floor(n)};
 const wood=(x0,y0,W,H,c)=>{for(let y=0;y<H;y++)for(let x=0;x<W;x++)put(x0+x,y0+y,c,(y%4===3?.68:y%4===0?1.12:1)*(.92+.16*noise(x0+(x>>1),y0+y)))};
 wood(0,0,16,16,'#6b4a2c');wood(0,16,16,16,'#6b4a2c');wood(16,0,10,10,'#2e2016');wood(16,10,10,20,'#3d2a1a');
 for(let y=19;y<29;y++)for(let x=3;x<13;x++)b.fill(0,(y*w+x)*4,(y*w+x)*4+4);
 for(const top of [0,16]){for(const [x,y,sx,sy] of [[0,0,1,1],[15,0,-1,1],[0,15,1,-1],[15,15,-1,-1]])for(const [i,j,c] of [[0,0,'#8a4330'],[1,0,'#c56b4a'],[2,0,'#c56b4a'],[3,0,'#8a4330'],[0,1,'#c56b4a'],[0,2,'#c56b4a'],[0,3,'#8a4330'],[1,1,'#f0a582']])put(x+sx*i,top+y+sy*j,c)}
 for(let i=5;i<11;i++){put(i,5,'#e08a66');put(5,i,'#d67d59');put(i,10,'#8a4330');put(10,i,'#a5563c')}put(7,7,'#c56b4a');put(8,7,'#f0a582');put(7,8,'#8a4330');put(8,8,'#c56b4a');
 for(let i=2;i<14;i++){put(i,18,'#8a4330');put(2,i+16,'#a5563c');put(i,29,'#e08a66');put(13,i+16,'#d67d59')}
 write(path.join(SPRITES,TEXTURES,'block/backpack_dock.png'),w,w,b)}

// ---- panels of the default frame: rings from the outside to the inside, [light, dark] or one colour, and beveled corners
const panel=(name,w,h,rings,fill,{cut=1,draw}={})=>{const b=Buffer.alloc(w*h*4),put=(x,y,c)=>b.set([...hex(c),255],(y*w+x)*4);
  for(let y=0;y<h;y++)for(let x=0;x<w;x++){const r=w-1-x,u=h-1-y,a=Math.min(x,r),e=Math.min(y,u);if(a+e<cut)continue;const d=Math.min(a,e,a+e-cut),c=rings[d]||fill;put(x,y,Array.isArray(c)?c[x===a&&a<=e||y===e&&e<=a?0:1]:c)}
  if(draw)draw(put);write(path.join(SPRITES,B+name+'.png'),w,h,b)};
const studs=(w,h,i,c)=>put=>{for(const x of [i,w-1-i])for(const y of [i,h-1-i])put(x,y,c)};
const INK='#2a1a0e',WHITE='#ffffff',PAPER='#ecd8bf',FAINT='#dfc9ae',TAN='#c9a67f',LEATHER='#644a33',PALE='#b89f82';
// A braided cord runs around the backpack
panel('background',128,128,['#140b05','#2c1d10',INK,INK,INK,['#a9845c','#c9a67f'],'#f6e8d4',PAPER,FAINT],PAPER,{cut:2,draw:put=>{for(let i=3;i<125;i++)for(let d=2;d<5;d++){if(i<d||i>127-d)continue;const c=['#a17c54','#7d5d3d','#573f29','#3a2817'][(i+d)%4];put(i,d,c);put(i,127-d,c);put(d,i,c);put(127-d,i,c)}}});
panel('label',15,15,[INK,['#d9b993','#a9845c']],PAPER,{cut:2,draw:studs(15,15,3,'#a07a50')});
panel('checkers',16,16,[],PAPER,{cut:0,draw:put=>{for(let y=0;y<16;y++)for(let x=0;x<16;x++)if((x+Math.abs(y%8-4))%4===0)put(x,y,FAINT)}});
// A leather strap with a seam. The seam repeats every 6 pixels, which divides the 54 pixels between the corners
panel('../augment/menu_background',64,64,[INK,'#8a6b4a','#8a6b4a',FAINT],PAPER,{cut:2,draw:put=>{for(let i=6;i<58;i++)if((i-5)%6%5)for(const [x,y] of [[i,1],[i,62],[1,i],[62,i]])put(x,y,FAINT)}});
// Buttons with studs in the corners
for(const [n,o] of [['enabled',INK],['enabled_focused',WHITE]])panel('button_'+n,20,20,[o,['#8f6e4c','#46321f']],LEATHER,{cut:2,draw:studs(20,20,3,'#c39a6b')});
panel('button_disabled',20,20,['#8d7558',['#cdb596','#a0866a']],PALE,{cut:2,draw:studs(20,20,3,'#8d7558')});
panel('dropdown/background',16,16,[INK,['#d9b993','#a9845c']],PAPER,{cut:2});
panel('dropdown/menu_item',16,16,['#6f5236',['#a98a68','#7c5f42']],'#8c6e50');
panel('dropdown/menu_item_hovered',16,16,[INK,['#8f6e4c','#46321f']],LEATHER);
// The rows and the cells of the lists: normal, under the mouse, selected, locked
const CELL=[['#dcc3a3','#a98a68'],'#c8ad8c'],DARK=[['#8f6e4c','#46321f'],LEATHER];
for(const [n,o,[ring,fill]] of [['list_item','#8a6b4a',CELL],['list_item_focused',WHITE,CELL],['list_item_selected',INK,DARK],['list_item_locked','#7d7063',[['#cbbfaf','#988b7c'],'#b5a897']]])panel(n,16,16,[o,ring],fill,{cut:2});
for(const [n,o,[ring,fill]] of [['item','#a08260',CELL],['item_hovered',WHITE,CELL],['item_selected',WHITE,DARK]])panel('list/'+n,18,18,[o,ring],fill,{cut:2});
for(const [n,o,f] of [['','#8a6b4a','#b4956f'],['_hovered',INK,'#8c6e50'],['_selected',INK,LEATHER]])panel('list/scroll_bar'+n,6,10,[o],f);
panel('list/background',64,64,[['#b4956f','#f6e8d4'],'#d2b899'],'#dcc4a6');
panel('rounded_box',16,16,[['#c3a685','#f6e8d4']],'#e3ceb2');
panel('frame',16,16,[TAN],'#e3ceb2',{cut:0,draw:put=>{for(let i=0;i<4;i++)for(const [x,y] of [[i,0],[0,i]])for(const X of [x,15-x])for(const Y of [y,15-y])put(X,Y,'#8a6b4a')}});
const grip=(a,b)=>put=>{for(const y of [5,7,9])for(let x=4;x<8;x++){put(x,y,a);put(x,y+1,b)}};
panel('scroll_bar',12,15,[INK,['#8f6e4c','#46321f']],LEATHER,{draw:grip('#c39a6b','#46321f')});
panel('scroll_bar_disabled',12,15,['#8d7558',['#cdb596','#a0866a']],PALE,{draw:grip('#a0866a','#cdb596')});
// Sunken fields
panel('editbox/background',64,16,[[INK,'#8a6b4a'],['#3a2817','#4a3625']],'#4a3625');
panel('editbox/background_focused',64,16,[WHITE,['#3a2817','#4a3625']],'#4a3625');
panel('editbox/background_disabled',64,16,[['#8d7558','#dcc3a3']],PALE);
panel('stepper_background',16,16,[['#8d7558','#dcc3a3']],PALE);
// Red and green keep their colours in every frame
const RED=['#6e0f0c',['#dc6a5c','#8e1f1a']],GREEN=['#2b4212',['#93c25a','#4b6e24']];
for(const n of ['immortal_on_cooldown','shelf_status_invalid'])panel(n,14,14,RED,'#b5443a');
for(const n of ['immortal_ready','shelf_status_valid'])panel(n,14,14,GREEN,'#6f9a3c');
panel('shelf_status_default',14,14,['#6f5236',['#a98a68','#7c5f42']],'#8c6e50');
panel('label_warning',15,15,['#5e0000',['#e2564a','#8a0f12']],'#b5302a',{cut:2,draw:studs(15,15,3,'#ffd35c')});
// The inventory of the player is grey like in the game
panel('inventory',15,15,['#1c1c1f',['#f4f4f6','#6a6a70'],['#dcdce0','#a4a4aa']],'#c4c4c8',{cut:2});
panel('inventory_slot',18,18,[['#4a4a50','#f4f4f6'],['#808086','#94949a']],'#8c8c92',{cut:0});
panel('slot',18,18,[['#6f5236','#f3e3cd'],['#a08569','#b69b7e']],'#ae9376',{cut:0});
// The progress of a challenge fills up from copper to green
panel('unlock_progress_bar',89,5,[INK],'#7d6a55',{cut:1,draw:put=>{for(let x=1;x<88;x++)['#5a4c3d','#7d6a55','#937d64'].forEach((c,y)=>put(x,y+1,x%8?c:'#443a2e'))}});
{const b=Buffer.alloc(87*3*4);for(let y=0;y<3;y++)for(let x=0;x<87;x++){const k=[1.18,1,.82][y]*(x%8===7?.9:1);b.set([214-94*x/86,120+80*x/86,40+20*x/86].map(v=>Math.min(255,Math.round(v*k))).concat(255),(y*87+x)*4)}write(path.join(SPRITES,B+'unlock_progress_bar_inner.png'),87,3,b)}
// The shelf behind the slot: a board, a rail with iron nails and stepped supports
{const w=74,h=33,b=Buffer.alloc(w*h*4),put=(x,y,c)=>b.set([...hex(c),255],(y*w+x)*4),box=(x,y,W,H,c,hi,lo)=>{for(let j=0;j<H;j++)for(let i=0;i<W;i++)put(x+i,y+j,i===0||j===0||i===W-1||j===H-1?INK:j===1?hi:j===H-2?lo:(i*7+j*13)%23<2?lo:c)};
 box(8,24,12,5,'#5a4029','#775639','#46321f');box(8,28,8,5,'#5a4029','#775639','#46321f');box(54,24,12,5,'#5a4029','#775639','#46321f');box(58,28,8,5,'#5a4029','#775639','#46321f');
 box(2,0,70,17,'#7d5d3d','#a17c54','#644a33');for(let x=3;x<71;x++){put(x,6,'#644a33');put(x,11,'#644a33')}
 for(let y=2;y<15;y++)for(let x=20;x<54;x++)if(((x-36.5)/16)**2+((y-8)/5.5)**2<1)put(x,y,'#46321f');
 box(0,16,74,9,'#6b4e34','#957350','#4f3823');for(const x of [5,36,67]){put(x,20,'#d5d5da');put(x+1,20,'#9a9aa2');put(x,21,'#9a9aa2');put(x+1,21,'#5c5c64')}
 write(path.join(SPRITES,B+'shelf.png'),w,h,b)}

// ---- frames. The brown colours of the default sprites are mapped by their brightness to the nine colours of the ramp
const STOPS=[0,.07,.2,.3,.45,.62,.82,.88,1];
const lum=c=>(c[0]*.3+c[1]*.59+c[2]*.11)/255;
const shade=(c,ramp)=>{const l=lum(c);let i=1;while(i<STOPS.length-1&&l>STOPS[i])i++;const k=(l-STOPS[i-1])/(STOPS[i]-STOPS[i-1]);return ramp[i-1].map((v,j)=>Math.round(v+(ramp[i][j]-v)*k))};
const FRAMES=16;
// Decorations. px, py: the corner of the window inside the sprite
const SLOTS={cap:[48,8],top_left:[48,36],top_right:[48,36],bottom_left:[40,28],bottom_right:[40,28],bottom:[44,12],centre:[32,14]};
const canvas=(w,h)=>{const d=Buffer.alloc(w*h*4);const D={d,
  put:(x,y,c,a=1)=>{x=Math.round(x);y=Math.round(y);if(x<0||y<0||x>=w||y>=h||a<=0)return;const i=(y*w+x)*4,A=d[i+3]/255,o=a+A*(1-a),v=hex(c);for(let k=0;k<3;k++)d[i+k]=Math.round((v[k]*a+d[i+k]*A*(1-a))/o);d[i+3]=Math.round(o*255)},
  rect:(x,y,W,H,c,a)=>{for(let j=0;j<H;j++)for(let i=0;i<W;i++)D.put(x+i,y+j,c,a)},
  art:(rows,x,y,p,mirror)=>rows.forEach((r,j)=>[...r].forEach((ch,i)=>p[ch]&&D.put(x+(mirror?r.length-1-i:i),y+j,p[ch]))),
  glow:(cx,cy,r,c,a)=>{for(let y=-r;y<=r;y++)for(let x=-r;x<=r;x++){const q=Math.hypot(x,y)/r;if(q<1)D.put(cx+x,cy+y,c,a*(1-q)*(1-q))}}};return D};
const wave=(f,shift=0,n=1)=>Math.sin((f*n/FRAMES+shift)*2*Math.PI),up=(f,shift=0,n=1)=>.5+.5*wave(f,shift,n);
// Specks that fly through the sprite once per loop: [x, y, dx, dy, shift]
const fly=(D,f,list,draw)=>list.forEach(([x,y,dx,dy,s],i)=>{const t=(f/FRAMES+s)%1;draw(x+dx*t+Math.sin((t*2+s)*Math.PI*2)*1.2,y+dy*t,Math.min(1,t*5,(1-t)*3),i)});
const TX=7,TY=30,RX=40,BX=7,BY=21,QX=32; // left and top edge, right edge; bottom sprites: left edge, bottom edge, right edge
const petal=(D)=>(x,y,a)=>{D.put(x,y,'#f6b3c4',a);D.put(x+1,y,'#ffd6df',a);D.put(x+1,y+1,'#d98099',a)};
const flower={rows:['..kk.kk..','.kPpkPpk.','.kppPppk.','kPpyYypPk','k.kpYypk.','.kppkppk.','..kk.kk..'],p:{k:'#a8506a',P:'#ffe6ec',p:'#f6b3c4',y:'#e08a5a',Y:'#ffe08a'}},bud=['.kk.','kPpk','kppk','.kk.'];
const patch=(D,cx,cy,r,s,f,box)=>{for(let y=-r;y<=r;y++)for(let x=-r;x<=r;x++){const X=cx+x,Y=cy+y;if(X<box[0]||Y<box[1]||X>box[2]||Y>box[3])continue;const a=Math.atan2(y,x),q=r*(.68+.2*Math.sin(a*3+s)+.14*Math.sin(a*7+s*2)),l=Math.hypot(x,y);
  if(l<q){const n=Math.abs(Math.sin((x+40)*12.9+(y+40)*78.2)*43758)%1;D.put(X,Y,l>q-1.2?'#04090d':n>.8?'#0f5a66':n>.4?'#0a2831':'#0c323c');if(n>.92){const p=up(f,n*9);D.put(X,Y,'#2fd6d8',.35+.65*p);D.glow(X,Y,3,'#2fd6d8',.45*p)}}}};
const gearArt=(D,cx,cy,r,n,c,hi,dk,yMax,turn)=>{for(let y=-r-3;y<=r+3;y++)for(let x=-r-3;x<=r+3;x++){if(cy+y>yMax)continue;const l=Math.hypot(x,y),a=Math.atan2(y,x)+turn,ro=Math.cos(a*n)>.1?r+2:r;if(!(l<=ro&&l>r*.32)){if((l<=ro+1&&l>ro-.2)||(l<=r*.32&&l>r*.32-1))D.put(cx+x,cy+y,'#1f100a');continue}D.put(cx+x,cy+y,l<r*.5?dk:l>r*.72?(x+y<0?hi:c):(Math.cos(a*4)>.55?c:'#3a2114'))}};
const rivet=(D,x,y,shine)=>{D.rect(x-1,y-1,4,4,'#23120b');D.rect(x,y,2,2,'#c98a62');D.put(x,y,shine?'#ffffff':'#f2c3a0')};

const THEMES={
default:{deco:{
  // Brass corners, a gleam runs over them
  ...Object.fromEntries([['top_left',TX-1,TY,1,1],['top_right',RX+1,TY,-1,1],['bottom_left',BX-1,BY,1,-1],['bottom_right',QX+1,BY,-1,-1]].map(([n,x,y,sx,sy],i)=>[n,(D,f)=>{
    const cells=[];for(let k=9;k>0;k--)cells.push([0,k],[1,k]);cells.push([0,0],[1,0],[1,1]);for(let k=2;k<10;k++)cells.push([k,0],[k,1]);
    for(const [a,b] of cells){const edge=a===0||b===0,end=a>8||b>8;if(a+b===0)continue;const t=(a-b+9)/18,d=Math.abs(t-((f+i*4)%FRAMES)/FRAMES*1.8+.2);D.put(x+sx*a,y+sy*b,end?'#6e4a1a':edge?'#e0ad45':'#b98025');if(d<.1)D.put(x+sx*a,y+sy*b,'#fff4c4',.85)}
    D.put(x+sx*2,y+sy*2,'#6e4a1a')}])),
  centre:(D,f)=>{D.art(['.kkkkkkkk.','kYyyyyyyYk','kykkkkkkyk','kyk.yy.kyk'.replace(/\./g,'k'),'kykkyykkyk','kykkkkkkyk','kYYYYYYYYk','.kkkkkkkk.'],11,4,{k:'#2c1f0f',y:'#e0ad45',Y:'#b98025'});const x=f*1.5-3;for(let j=0;j<6;j++)for(const a of [0,1])if(x+a-j>0&&x+a-j<9)D.put(11+x+a-j,5+j,'#fff4c4',.6)}}},

new_year:{ramp:['#05080a','#101c17','#223a2d','#35563f','#80786a','#a59c90','#e2d6c4','#f3eadb','#ffffff'],title:'#35563f',deco:{
  cap:D=>{for(let i=0;i<48;i++){const e=Math.min(i,47-i),h=Math.min(1+(e>0)+(e>2),3)+(Math.sin(i*.45+1)+Math.sin(i*.17+2)>.7?1:0),d=(Math.sin(i*.6+1)>.55)+(Math.sin(i*.27+1)>.8);D.rect(i,4-h+1,1,h,'#f7fbff');D.rect(i,5,1,1+d,'#dbe7f1');D.put(i,6+d,'#a9bdcf',.8)}},
  top_left:(D,f)=>{fly(D,f,[[4,2,6,26,0],[14,0,-5,27,.45],[22,4,4,20,.7]],(x,y,a)=>D.put(x,y,'#ffffff',a));
    D.art(['...ll....','..lGGl.ll','.lGgGllGl','lGgGl.lGl','.lGGrrGgl','..llRrlll','...rRRr..','....rr...'],TX+1,TY-7,{l:'#12281b',G:'#3f8a4c',g:'#6fb768',r:'#7c1d1d',R:'#e0483f'});D.put(TX+6,TY-1,'#ffd9d2',up(f))},
  top_right:(D,f)=>{fly(D,f,[[30,0,6,26,.2],[40,2,-6,25,.6],[46,5,-3,22,.9]],(x,y,a)=>D.put(x,y,'#ffffff',a));
    D.art(['..yy.yy...','.kykykyk..','kRRRyrrrk.','kyyyyyyyk.','kRRRyrrrk.','kRrryrrdk.','kkkkkkkkk.'],RX-12,TY-6,{k:'#2a0d0d',R:'#ea6a58',r:'#c9382f',d:'#8c1f1f',y:'#ffd35c'});D.put(RX-8,TY-6,'#ffffff',up(f,.5))},
  bottom:(D,f)=>{const cs=[['#ffd35c','#c98a1e'],['#e8574a','#9c2822'],['#6fc7e8','#2f7ea3'],['#8fd06a','#4c8a35']];const at=i=>3+Math.round(2.4*Math.sin((i%22)/22*Math.PI));for(let i=0;i<44;i++)D.put(i,at(i),'#0d1511');
    [0,11,22,33].forEach((i,k)=>{const [a,b]=cs[k],p=.25+.75*up(f,k/4),y=at(i),x=i+3;D.glow(x,y+3,5,a,.75*p);D.put(x,at(x)+1,'#0d1511');D.rect(x-1,y+2,2,2,a);D.put(x+1,y+2,b);D.put(x+1,y+3,b);D.put(x,y+4,b);D.put(x-1,y+2,'#ffffff',p)})}}},

halloween:{ramp:['#050308','#150f1b','#2e2236','#443350','#80695a','#a4917f','#e4c9a4','#f2dcb8','#ffffff'],title:'#443350',deco:{
  top_left:(D,f)=>{const p=.55+.25*wave(f)+.2*wave(f,.3,3);D.glow(TX+13,TY-3,14,'#ffb040',.35*p);
    D.art(['......kk........','.....kgk........','....kkGkkkk.....','..kkoOkoOkookk..','.koOoOkoOoOkook.','.koOookoOookodk.','kooOkooOoookoodk','koOkykoOokykoodk','kooyyyooooyyyodk','kooOoooyyooOoodk','kodykyyyyyykyddk','.kodyyykkyyyodk.','.kkddooddoodddk.','...kkkkkkkkkkk..'],TX+5,TY-12,{k:'#1b0f0a',g:'#6b8a3a',G:'#4b6627',o:'#dd7a24',O:'#f59a3c',d:'#a9501a',y:p>.6?'#ffe48a':p>.4?'#ffc24a':'#f09a2c'})},
  top_right:(D,f)=>{const p=.7+.3*wave(f,.1,2),s=Math.round(wave(f,0,3)*.7),x=RX-15,y=TY-11;D.glow(x+3,y+2,12,'#ffc65a',.6*p);D.art(['...y...','..yYy..'],x+s,y,{y:'#ff9d2e',Y:'#fff1a8'});D.art(['..yYy..','...k...','.kwwwk.','.kwsswk','.kwwsk.','kkwwskk','kbwwsbk','.kkkkk.'],x,y+2,{y:'#ff9d2e',Y:'#fff1a8',k:'#1b0f0a',w:'#efe4cc',s:'#c4b392',b:'#8a6a3a'});
    // A bat
    const bx=8+f*1.6,by=10+wave(f)*3,wing=f%4<2;D.art(wing?['k...k...k','kk.kkk.kk','.kkrkrkk.','...kkk...']:['..k...k..','...kkk...','.kkrkrkk.','kk.kkk.kk'],bx,by,{k:'#1a1220',r:'#ff5a3c'})},
  bottom_right:(D,f)=>{const x=QX-1,y=BY-1,c='#a99aa6';for(let i=0;i<14;i++){D.put(x-i,y,c,.6);D.put(x,y-i,c,.6);if(i<10)D.put(x-i,y-i,c,.6)}for(const r of [4,8,12])for(let a=0;a<=20;a++){const q=a/20*Math.PI/2,s=r*(1-.13*Math.sin(q*4)**2);D.put(x-Math.cos(q)*s,y-Math.sin(q)*s,c,.55)}
    const k=Math.round(2*up(f));D.art(['k.kk.k','.kkkk.','krkkrk','.kkkk.','k.k..k'],x-11,y-6-k,{k:'#120c14',r:'#ff5a3c'})}}},

chinese_new_year:{ramp:['#0a0303','#250b0a','#551714','#7c241d','#93735a','#b09a80','#ecd2a0','#f8e6bf','#ffffff'],title:'#7c241d',deco:(()=>{
  const g='#d9a441',gl='#f6d582';
  const lantern=(D,x,f,shift)=>{const s=wave(f,shift),p=.6+.4*up(f,shift+.2);D.glow(x+5,TY-8,14,'#ff9a4a',.5*p);const rows=['.....k.....','.....g.....','...kgygk...','..kggyggk..','.krRrRrrdk.','krRRrRrrrdk','krRRrRrrrdk','krRyyyyyrdk','krRrRrrrrdk','krRRrRrrrdk','.krRrRrrdk.','..kggyggk..','...kgggk...','....rgr....','....r.r....','....r.r....'];
    rows.forEach((r,j)=>D.art([r],x+Math.round(s*(j<3?0:j<12?.6:1.4)),TY-16+j,{k:'#2a0a08',g,y:gl,r:'#c9342a',R:'#ec6a4c',d:'#8a1c18'}))};
  const fret=(D,x,y,sx,sy,f)=>{const line=(a,b,w,h)=>{for(let j=0;j<h;j++)for(let i=0;i<w;i++)D.put(x+sx*(a+i),y+sy*(b+j),(a+i+b+j+FRAMES-f)%FRAMES<2?'#fff6d0':g)};line(2,2,14,1);line(2,2,1,12);line(4,5,1,5);line(4,5,2,1)};
  return{top_left:(D,f)=>{fret(D,TX-1,TY,1,1,f);lantern(D,TX+5,f,0)},top_right:(D,f)=>{fret(D,RX+1,TY,-1,1,f);lantern(D,RX-16,f,.35)},bottom_left:(D,f)=>fret(D,BX-1,BY,1,-1,f),bottom_right:(D,f)=>fret(D,QX+1,BY,-1,-1,f),
   bottom:D=>{for(let i=0;i<44;i++)D.put(i,7,i%11===5?gl:g)},
   centre:(D,f)=>{D.art(['......yy....yyy....yy......','....yyggyy.yyggy.yyggyy....','...yg...gyyg.yygyyg...gy...','yyyg.yy.ggggyRRyggg.yy.gyyy','ggggyygggggggyyggggggyygggg'],3,5,{y:gl,g,R:'#fff3c8'});D.glow(16,8,5,'#fff3c8',.7*up(f))}}})()},

sakura:{ramp:['#0a0506','#23130f','#4a2a24','#6b4034','#94766d','#b69a92','#eccbc6','#f9e2dc','#ffffff'],title:'#6b4034',deco:(()=>{
  const branch=(D,pts,w)=>{for(let n=1;n<pts.length;n++){const [a,b]=pts[n-1],[c,d]=pts[n],s=Math.max(Math.abs(c-a),Math.abs(d-b));for(let i=0;i<=s;i++){const x=Math.round(a+(c-a)*i/s),y=Math.round(b+(d-b)*i/s);D.rect(x,y,1,w,'#4a2a20');D.put(x,y,'#7d4e3c');D.put(x,y+w,'#1f0f0b')}}};
  return{top_right:(D,f)=>{const s=wave(f)*.8,m=RX,t=TY;branch(D,[[m-1,t+4],[m-4,t-1],[m-10,t-8+s*.4],[m-19,t-14+s],[m-31,t-18+s]],2);branch(D,[[m-8,t-6],[m-2,t-13]],1);
    for(const [x,y,k] of [[-36,-22,1],[-24,-20,1],[-14,-15,.5],[-5,-19,.4],[-8,-6,0]])D.art(flower.rows,m+x,t+y+Math.round(s*k),flower.p);for(const [x,y] of [[-28,-14],[-4,-10],[-17,-9]])D.art(bud,m+x,t+y,flower.p);
    fly(D,f,[[30,8,-16,27,0],[42,14,-14,21,.33],[20,10,-14,24,.66]],petal(D))},
   top_left:(D,f)=>fly(D,f,[[40,0,-26,30,.15],[24,2,-16,27,.6]],petal(D)),
   bottom_left:(D,f)=>{branch(D,[[BX+1,BY-8],[BX+8,BY-3],[BX+22,BY-2]],1);D.art(flower.rows,BX-3,BY-10+Math.round(wave(f)*.6),flower.p);D.art(flower.rows,BX+8,BY-6,flower.p);D.art(bud,BX+20,BY-4,flower.p)},
   bottom:(D,f)=>{const p=petal(D);p(6,5,1);p(20,7,1);p(33,4+(f%8<4?0:1),1)}}})()},

end:{ramp:['#060309','#170d1f','#33203f','#4d335c','#77687a','#9c997f','#dcd9ab','#eeecc6','#ffffff'],title:'#4d335c',deco:(()=>{
  const spark=D=>(x,y,a)=>{D.put(x,y,'#c56cf0',a);D.put(x+1,y,'#7a2fb0',a*.8)};
  return{top_left:(D,f)=>{fly(D,f,[[4,28,4,-24,0],[30,28,-6,-22,.4],[20,30,3,-28,.7]],spark(D));D.art(['....kk.......','...kPpk......','..kPwppk.....','..kpppdk..kk.','...kddk..kPpk','...kpk...kpdk','...kpk...kpk.','...kpkkkkkpk.','...kpppppppk.','...kpkkkkkk..','...kpk.......','..kppdk......'],TX+6,TY-11,{k:'#1f0f29',P:'#d9a6e8',w:up(f)>.5?'#ffffff':'#e6bff5',p:'#a36bb5',d:'#6f4380'})},
   top_right:(D,f)=>{const p=.55+.45*up(f);fly(D,f,[[RX-24,28,6,-22,.2],[RX-2,30,4,-28,.6]],spark(D));D.glow(RX-12,TY-8,14,'#e9b8ff',.65*p);D.art(['..k..','.kwk.','.kwk.','.kwk.','.kwk.','.kwk.','.kwk.','.kwk.','.kwk.','kdddk','kdDdk'],RX-15,TY-11,{k:'#3a2b45',w:'#fff4ff',d:'#6d5a78',D:'#94809e'})},
   centre:(D,f)=>{const s=Math.round(wave(f)*1.4),blink=f===11;D.glow(16,8,11,'#5fd6a0',.25+.3*up(f));D.art(['...kkkkkk...','.kkgGGGgggk.','kgGGggggggdk','kgGggggggddk','kggGggggdddk','.kggggggddk.','..kkgddddk..','....kkkk....'],10,3,{k:'#0c2620',g:'#3c9477',G:'#7fd9ae',d:'#256553'});if(blink)D.rect(13,7,6,1,'#0b1a18');else D.art(['.cc.','cCcc','cCcc','.cc.'],14+s,5,{c:'#0b1a18',C:'#143c34'})}}})()},

deep_dark:{ramp:['#020507','#0a1419','#182a32','#264049','#5b7a7c','#8b9a99','#c0cdc8','#d9e2dc','#ffffff'],title:'#264049',deco:{
  top_left:(D,f)=>{const s=Math.round(wave(f,0,2)*.9),p=up(f,0,2);D.glow(TX+13,TY-9,12,'#38dfe0',.15+.35*p);const c={c:'#1c9aa5',C:'#7ff2ee'};D.art(['.c...','cCc..','.cCc.','..cc.'],TX+6-s,TY-10,c);D.art(['...c.','..cCc','.cCc.','.cc..'],TX+14+s,TY-10,c);D.art(['...kkkkkkk...','..kbBbbbbdk..','..kBkkkkkdk..','..kbbbbbddk..','..kkkkkkkkk..'],TX+6,TY-5,{k:'#05121a',b:'#12404c',B:'#1f6472',d:'#0b2a34'});D.rect(TX+11,TY-3,3,1,'#38dfe0',p)},
  top_right:(D,f)=>{const p=.6+.4*up(f,.3);patch(D,RX-3,TY+3,12,2.5,f,[0,TY,RX+1,TY+6]);D.glow(RX-20,TY-7,14,'#58e0e6',.6*p);D.art(['...kk...','..k..k..','.kkkkkk.','.ksssdk.','kkkkkkkk',f%4<2?'kdwccwdk':'kdccwcdk',f%4<2?'kdcwwcdk':'kdwwccdk','kdwccwdk','kkkkkkkk'],RX-24,TY-9,{k:'#0d1418',s:'#5a6a70',d:'#38464c',w:'#d8ffff',c:'#4fd3dc'})},
  bottom_left:(D,f)=>patch(D,BX+7,BY-3,14,1,f,[BX-1,6,40,BY]),bottom_right:(D,f)=>patch(D,QX-6,BY-2,10,4,f,[0,8,QX+1,BY])}},

ocean:{ramp:['#03090b','#0c2226','#1b444a','#2b6365','#6f8f7a','#98a296','#d6dcc0','#ebeed6','#ffffff'],title:'#2b6365',deco:(()=>{
  const bubble=(D,x,y,r,a=1)=>{for(let j=-r;j<=r;j++)for(let i=-r;i<=r;i++){const d=Math.hypot(i,j);if(d<=r+.2)D.put(x+i,y+j,d>r-.8?'#c5f1f5':'#6fb9c4',(d>r-.8?.9:.35)*a)}D.put(x-1,y-1,'#ffffff',a)};
  const weed=['..k....','.kGk.k.','.kgkkGk','kGk.kgk','kgk.kGk','.kgkkgk','.kGgkgk','..kgGk.','..kggk.','..kgk..','..kgk..','..kgk..'];
  const sway=(D,x,y,f,shift,mirror)=>weed.forEach((r,j)=>D.art([r],x+Math.round(wave(f,shift+j*.06)*(12-j)*.12),y+j,{k:'#143524',G:'#7fc27a',g:'#478a55'},mirror));
  return{top_left:(D,f)=>fly(D,f,[[TX+10,TY-4,0,-24,0],[TX+18,TY-4,2,-22,.4],[TX+3,TY-4,2,-20,.7]],(x,y,a,i)=>bubble(D,x,y,3-i%2-(i>1),a)),
   top_right:(D,f)=>{fly(D,f,[[RX-4,TY-4,0,-20,.2],[RX-14,TY-4,2,-22,.6]],(x,y,a,i)=>bubble(D,x,y,3-i,a));const x=RX-26+wave(f)*8,back=Math.cos(f/FRAMES*2*Math.PI)>0;const tail=f%4<2;D.art(['....kkkk...',tail?'k.kkoOOokk.':'..kkoOOokk.','okoOOooooek',tail?'ookwowowook':'.okwowowook','okoowowodk.',tail?'k.kkddddk..':'..kkddddk..','....kkkk...'],x,TY-16+wave(f,.25)*1.5,{k:'#5a240c',o:'#ee8432',O:'#ffb565',w:'#fff1dc',e:'#1c1410',d:'#c05c1c'},!back)},
   bottom_left:D=>{D.art(['..kk....kk...','.kPpk..kPpk..','.kppk..kppkk.','..kppkkppkPpk','...kpppppkppk','kk..kppddkpk.','Ppk..kppdpk..','kppkkppddk...','.kkpppddk....','...kppdk.....'],BX-3,BY-9,{k:'#5a1c33',P:'#ffb3c4',p:'#e5708e',d:'#b2476a'});D.art(['..kk.kk...','.kYykYyk..','.kyykyykkk','..kyyyykYk','kk.kyydyyk','Yykkyyddk.','kyyyyddk..','.kkkyydk..'],BX+11,BY-7,{k:'#5c3312',Y:'#ffe08f',y:'#eeb045',d:'#bd7a26'})},
   bottom_right:(D,f)=>{sway(D,QX-7,BY-11,f,0);sway(D,QX-14,BY-8,f,.3,true)}}})()},

nether:{ramp:['#060203','#1a0a0c','#37171a','#522327','#86655a','#a38b80','#e2bf98','#f2d8b4','#ffffff'],title:'#522327',deco:(()=>{
  const ember=D=>(x,y,a)=>{D.glow(x,y,3,'#ff8a2a',.5*a);D.put(x,y,'#ffd27a',a)};
  return{bottom:(D,f)=>{for(let i=0;i<44;i++){const w=2*Math.PI/44,y=7+Math.round(Math.sin(i*w*2)*1.1+Math.sin(i*w*5)*.9),br=Math.sin(i*w*3-f/FRAMES*2*Math.PI)+.5*Math.sin(i*w*2);if(br<-1.1)continue;D.glow(i,y,3,'#ff6a1c',.10);D.put(i,y,br>.5?'#ffe08a':'#ff9a33');D.put(i,y+1,'#d8481a');if(br>1)D.put(i,y-1,'#ff7a22')}},
   top_left:(D,f)=>{D.art(['...kkkkkk....','.kkrRRrrrkk..','krRYRrrRrrdk.','krRrrrrYrrddk','kdrrYrrrrdddk','.kkkkkkkkkkk.','....kwwsk....','....kwwsk....','...kkwsskk...'],TX+6,TY-8,{k:'#22090b',r:'#a5262b',R:'#d8463f',Y:up(f)>.5?'#ffe08a':'#ffb04a',d:'#6e1719',w:'#e4cfa8',s:'#b49a72'});fly(D,f,[[TX+3,TY-2,4,-24,0],[TX+22,TY-2,-3,-22,.5]],ember(D))},
   top_right:(D,f)=>{const p=.3+.7*up(f,.2);D.art(['.kkkkkkkkk.','kSSSSSsssdk','kSsssssssdk','kskkksskkdk','kskekskekdk','kssskkkssdk','.ksssssddk.','.kskskskdk.','..kkkkkkk..'],RX-19,TY-9,{k:'#0e0c10',S:'#8b8a94',s:'#62616c',d:'#403f49',e:'#5a2a10'});for(const x of [RX-16,RX-12]){D.glow(x+0,TY-5,4,'#ff9a3c',.6*p);D.put(x,TY-5,'#ffb04a',p)}fly(D,f,[[RX-3,TY-2,3,-26,.3],[RX-26,TY-2,4,-20,.75]],ember(D))}}})()},

copper:{ramp:['#070403','#23120b','#54301e','#834a30','#80806c','#99a397','#c6d8c6','#dfeadb','#ffffff'],title:'#834a30',deco:{
  // A turn by one tooth looks endless
  top_left:(D,f)=>{gearArt(D,TX+15,TY+2,9,8,'#c27a4e','#e8a67a','#8a4e30',TY-1,f/FRAMES*2*Math.PI/4);rivet(D,TX+2,TY+3,f===2)},
  top_right:(D,f)=>{gearArt(D,RX-12,TY+2,8,8,'#c9a04a','#efd083','#8f6a24',TY-1,-f/FRAMES*2*Math.PI/4);rivet(D,RX-3,TY+3,f===6)},
  bottom_left:(D,f)=>rivet(D,BX+2,BY-5,f===10),bottom_right:(D,f)=>rivet(D,QX-3,BY-5,f===14),
  bottom:D=>{for(let i=0;i<44;i++){const w=2*Math.PI/44,s=Math.sin(i*w*2)+Math.sin(i*w*5+1);if(s>.9){D.put(i,5,'#5d9a84',.8);if(s>1.4)D.rect(i,5,1,3,'#6fb39a',.75)}}rivet(D,21,6)}}},
};

const files=dir=>fs.readdirSync(path.join(SPRITES,dir),{withFileTypes:true}).flatMap(e=>e.isDirectory()?files(dir+'/'+e.name):[dir+'/'+e.name]);
fs.rmSync(path.join(SPRITES,'theme'),{recursive:true,force:true});
for(const [name,t] of Object.entries(THEMES)){
  const root=path.join(SPRITES,'theme',name);
  if(t.ramp){const ramp=t.ramp.map(hex);
    for(const f of [...files('backpack'),'augment/menu_background.png','augment/menu_background.png.mcmeta']){const to=path.join(root,f);fs.mkdirSync(path.dirname(to),{recursive:true});
      if(!f.endsWith('.png')){fs.copyFileSync(path.join(SPRITES,f),to);continue}
      const p=read(path.join(SPRITES,f));for(let i=0;i<p.data.length;i+=4){const c=[...p.data.subarray(i,i+3)],span=Math.max(...c)-Math.min(...c);if(p.data[i+3]&&c[0]>=c[1]&&c[1]>=c[2]-1&&span>5&&span<90)p.data.set(shade(c,ramp),i)}
      write(to,p.w,p.h,p.data)}
    console.log(name,'title',t.title,'divider','#'+shade(hex('#e0cdb7'),ramp).map(v=>v.toString(16).padStart(2,'0')).join(''))}
  fs.mkdirSync(path.join(root,'deco'),{recursive:true});
  for(const [slot,[w,h]] of Object.entries(SLOTS)){
    let frames=t.deco[slot]?Array.from({length:FRAMES},(_,f)=>{const D=canvas(w,h);t.deco[slot](D,f);return D.d}):[Buffer.alloc(w*h*4)];
    if(frames.every(f=>f.equals(frames[0])))frames=[frames[0]];
    write(path.join(root,'deco',slot+'.png'),w,h*frames.length,Buffer.concat(frames));
    const meta={};if(slot==='cap')meta.gui={scaling:{type:'nine_slice',width:w,height:h,border:{left:4,right:4,top:0,bottom:0}}};if(slot==='bottom')meta.gui={scaling:{type:'tile',width:w,height:h}};
    if(frames.length>1)meta.animation={frametime:3,width:w,height:h};
    if(Object.keys(meta).length)fs.writeFileSync(path.join(root,'deco',slot+'.png.mcmeta'),JSON.stringify(meta,null,2)+'\n')}
}
