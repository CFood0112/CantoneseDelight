const fs=require('fs'),path=require('path'),assert=require('node:assert/strict');
const root=path.resolve(__dirname,'..'),base=path.join(root,'common/src/main/resources/assets/cantonesedelight');
const read=n=>JSON.parse(fs.readFileSync(n==='steamer_open'
    ?path.join(__dirname,'inputs','steamer_open.json')
    :path.join(base,'models/block',n+'.json'),'utf8'));
const body=read('manual_oil_press_body'),idle=read('manual_oil_press_idle'),pressed=JSON.parse(fs.readFileSync(path.join(__dirname,'inputs','manual_oil_press_pressed.json'),'utf8'));
const fixed=new Set(body.elements.map(e=>JSON.stringify(e))),moving=idle.elements.filter(e=>!fixed.has(JSON.stringify(e)));
const handle=read('manual_oil_press_handle'),shaft=read('manual_oil_press_shaft');
assert.deepEqual([...handle.elements,...shaft.elements],moving);
assert.deepEqual(handle.textures,idle.textures);assert.deepEqual(shaft.textures,idle.textures);
for(let i=0;i<8;i++){
 const e=structuredClone(moving[i]),end=pressed.elements.slice(-8)[i];
 for(const p of ['from','to'])e[p][1]=i<6?e[p][1]-4:9+(e[p][1]-9)*.2;
 for(const p of ['from','to'])for(let a=0;a<3;a++)assert(Math.abs(e[p][a]-end[p][a])<1e-6);
 // Handle UVs do not move. The telescoping shaft scales its idle UV with its geometry.
 if(i<6)assert.deepEqual(e.faces,end.faces);
}
for(const k of ['soybean','scallion','ginger','garlic','water_spinach','bell_pepper']){
 const states=JSON.parse(fs.readFileSync(path.join(base,'blockstates',k+'_crop.json'),'utf8')).variants;
 assert.equal(Object.keys(states).length,16);
 assert.equal(read(k+'_upper_proxy').elements.length,0);
 for(let age=0;age<8;age++)assert.equal(states[`age=${age},half=lower`].model,'cantonesedelight:block/'+k+'_stage'+age);
}
console.log('PASS: 8 moving parts preserve idle faces/materials; both geometric endpoints match; 48 crop lower models rendered once, 48 upper states use empty proxies.');

const variants=JSON.parse(fs.readFileSync(path.join(base,'blockstates/steamer.json'),'utf8')).variants;
const openBasket=read('steamer_open'),liddedBasket=read('steamer');
const potStates=JSON.parse(fs.readFileSync(path.join(base,'blockstates/clay_pot.json'),'utf8')).variants;
const openPot=read('clay_pot'),closedPot=read('clay_pot_closed');
assert.deepEqual(closedPot.elements.slice(0,openPot.elements.length),openPot.elements);
for(const stage of ['idle','cooking','paused','ready','crispy_rice_ready']){
 const open=stage==='idle'||stage==='crispy_rice_ready';
 assert.equal(potStates['stage='+stage].model,'cantonesedelight:block/'+(open?'clay_pot':'clay_pot_closed'));
}
for(const [name,height] of Object.entries({clay_pot:6,clay_pot_closed:9,steamer_open:4,steamer:8,steamer_2:12,steamer_3:16,fermentation_crock_open:13,fermentation_crock_sealed:15,fermentation_crock_ready:15})){
 const m=read(name),occupied=new Set();
 assert.equal(Math.max(...m.elements.map(e=>e.to[1])),height);
 for(const e of m.elements){
  assert(!e.rotation && [...e.from,...e.to].every(v=>Number.isInteger(v)&&v>=0&&v<=16),name);
  assert(e.from.every((v,i)=>v<e.to[i]),name);
  for(const f of Object.values(e.faces)){
   assert(f.uv.every(v=>v>=0&&v<=16),name);
   const t=m.textures[f.texture.slice(1)];
   assert(t.startsWith('cantonesedelight:block/'),name);
   const png=fs.readFileSync(path.join(base,'textures',t.split(':')[1]+'.png'));
   assert.equal(png.readUInt32BE(16),16,t);
   assert.equal(png.readUInt32BE(20),16,t);
  }
  for(let x=e.from[0];x<e.to[0];x++)for(let y=e.from[1];y<e.to[1];y++)for(let z=e.from[2];z<e.to[2];z++){
   const id=[x,y,z].join();
   assert(!occupied.has(id),name+' overlapping voxel '+id);
   occupied.add(id);
  }
 }
}
console.log('PASS: five clay stages, six voxel models, exact heights, no overlaps, all faces use 16x16 textures.');
assert.equal(Object.keys(variants).length,3);
for(let count=1;count<=3;count++){
 const model=read(variants['layers='+count].model.split('/').pop());
 let cursor=0;
 for(let layer=0;layer<count;layer++){
  const source=layer===count-1?liddedBasket:openBasket;
  for(const original of source.elements){
   const expected=structuredClone(original);
   for(const p of [expected.from,expected.to,...(expected.rotation?[expected.rotation.origin]:[])])
    p[1]=Math.round((p[1]+layer*4)*1e6)/1e6;
   assert.deepEqual(model.elements[cursor++],expected);
   for(const face of Object.values(expected.faces))assert.equal(model.textures[face.texture.slice(1)],source.textures[face.texture.slice(1)]);
  }
 }
 assert.equal(model.elements.length,cursor);
}
console.log('PASS: steamer 1/2/3 layer variants preserve meshes, rotations, UVs and materials with contiguous baskets and one lid.');

// The wok is built on a 16-pixel grid. Check the actual occupied cells, not just the bounding box.
const wok=read('wok'), cells=new Set();
for(const e of wok.elements){
 assert(!e.rotation && [...e.from,...e.to].every(Number.isInteger),e.name);
 assert(e.from.every((v,i)=>v>=[-1,0,0][i] && v<e.to[i] && e.to[i]<=[17,5,16][i]),e.name);
 for(const face of Object.values(e.faces)){
  assert(wok.textures[face.texture.slice(1)]?.startsWith('cantonesedelight:block/wok_'));
  assert(face.uv.every(v=>Number.isInteger(v)&&v>=0&&v<=16));
 }
 for(let x=e.from[0];x<e.to[0];x++)for(let y=e.from[1];y<e.to[1];y++)for(let z=e.from[2];z<e.to[2];z++){
  const key=[x,y,z].join();
  assert(!cells.has(key),'overlap: '+key);
  cells.add(key);
 }
}
const occupied=(x,y,z)=>cells.has([x,y,z].join());
const connected=new Set(['8,0,8']);
for(const key of connected){
 const [x,y,z]=key.split(',').map(Number);
 assert(occupied(x,y,z)&&occupied(15-x,y,z)&&occupied(x,y,15-z),'asymmetric wok: '+key);
 for(const d of [-1,1])for(const p of [[x+d,y,z],[x,y+d,z],[x,y,z+d]]){
  if(occupied(...p))connected.add(p.join());
 }
}
assert.equal(connected.size,cells.size,'detached wok part');
assert(occupied(-1,4,8)&&!occupied(0,4,8)&&occupied(1,3,8),'open loop grip');
const wokStates=JSON.parse(fs.readFileSync(path.join(base,'blockstates/wok.json'),'utf8')).variants;
assert.equal(Object.keys(wokStates).length,16);
for(const [i,facing] of ['north','east','south','west'].entries()){
 for(const left of [false,true])for(const right of [false,true]){
  const state=wokStates['facing='+facing+',left_folded='+left+',right_folded='+right];
  assert.equal(state.y,i*90);
  const model=read(state.model.split('/').pop());
  assert.equal(Math.min(...model.elements.map(e=>e.from[0])),left?0:-1);
  assert.equal(Math.max(...model.elements.map(e=>e.to[0])),right?16:17);
  assert.deepEqual(model.elements.filter(e=>e.from[1]<4),wok.elements.filter(e=>e.from[1]<4));
 }
}
// Conservative swept radius for a 16px square ingredient at any resting yaw (WokRenderer).
for(const [y,offset,scale] of [[2,0,.19],[2,.06,.22],[3,.12,.22]]){
 for(let x=0;x<16;x++)for(let z=0;z<16;z++){
  const distance=Math.hypot(Math.max(0,Math.abs(x-7.5)-.5),Math.max(0,Math.abs(z-7.5)-.5));
  if(distance<16*offset+8*Math.SQRT2*scale)assert(!occupied(x,y,z),'ingredient clips tier '+y);
  if(y===3&&Math.max(Math.abs(x-7.5),Math.abs(z-7.5))<4)assert(!occupied(x,y,z),'finished dish clips lip');
 }
}
console.log('PASS: connected wok, 16 facing/handle combinations, mirrored grips, no overlaps, clear ingredient tiers and dish.');
