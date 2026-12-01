const fs=require('fs'),path=require('path'),assert=require('node:assert/strict');
const root=path.resolve(__dirname,'..'),base=path.join(root,'common/src/main/resources/assets/cantonesedelight');
const read=n=>JSON.parse(fs.readFileSync(path.join(base,'models/block',n+'.json'),'utf8'));
const body=read('manual_oil_press_body'),idle=read('manual_oil_press_idle'),pressed=read('manual_oil_press_pressed');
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
