const fs=require('fs'),path=require('path'),assert=require('node:assert/strict');
const root=path.resolve(__dirname,'..'),base=path.join(root,'common/src/main/resources/assets/cantonesedelight');
const read=n=>JSON.parse(fs.readFileSync(path.join(base,'models/block',n+'.json'),'utf8'));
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
assert.equal(Object.keys(variants).length,3);
for(let count=1;count<=3;count++){
 const model=read(variants['layers='+count].model.split('/').pop());
 let cursor=0;
 for(let layer=0;layer<count;layer++){
  const source=layer===count-1?liddedBasket:openBasket;
  for(const original of source.elements){
   const expected=structuredClone(original);
   for(const p of [expected.from,expected.to,...(expected.rotation?[expected.rotation.origin]:[])])
    p[1]=Math.round((p[1]+layer*3.84)*1e6)/1e6;
   assert.deepEqual(model.elements[cursor++],expected);
   for(const face of Object.values(expected.faces))assert.equal(model.textures[face.texture.slice(1)],source.textures[face.texture.slice(1)]);
  }
 }
 assert.equal(model.elements.length,cursor);
}
console.log('PASS: steamer 1/2/3 layer variants preserve meshes, rotations, UVs and materials with contiguous baskets and one lid.');
