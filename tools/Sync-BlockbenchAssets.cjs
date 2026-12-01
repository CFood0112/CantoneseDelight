// Copies authored Java models/PNG dependencies without changing geometry, UV or gameplay.
const fs=require('node:fs'),path=require('node:path'),crypto=require('node:crypto');
const repo=path.resolve(__dirname,'..'),source=path.join(repo,'models/blockbench');
const assets=path.join(repo,'common/src/main/resources/assets/cantonesedelight');
const digest=b=>crypto.createHash('sha256').update(b).digest('hex');
const readJson=p=>JSON.parse(fs.readFileSync(p,'utf8').replace(/^\uFEFF/,''));
const plans=new Map(),models=[],textures=new Set();
function queue(target,bytes){
 if(!target.startsWith(assets+path.sep))throw Error('Destination outside mod assets');
 const before=fs.existsSync(target)?fs.readFileSync(target):null;
 plans.set(target,{bytes,before,beforeHash:before?digest(before):null});
}
function crc32(b){let c=0xffffffff;for(const x of b){c^=x;for(let i=0;i<8;i++)c=(c>>>1)^((c&1)?0xedb88320:0);}return (c^0xffffffff)>>>0;}
function checkPng(b,name){
 if(b.subarray(0,8).toString('hex')!=='89504e470d0a1a0a')throw Error('Bad PNG '+name);
 let end=false;
 for(let o=8;o<b.length;){const n=b.readUInt32BE(o),t=b.toString('ascii',o+4,o+8);if(o+12+n>b.length)throw Error('Truncated PNG '+name);
  if(crc32(b.subarray(o+4,o+8+n))!==b.readUInt32BE(o+8+n))throw Error('PNG CRC '+name);
  o+=12+n;if(t==='IEND'){end=true;break;}}
 if(!end)throw Error('Missing PNG IEND '+name);
}
for(const file of fs.readdirSync(source).filter(f=>f.endsWith('.bbmodel')&&!/review|overview/.test(f)).sort()){
 if(readJson(path.join(source,file)).meta?.model_format==='modded_entity')continue;
 const name=file.slice(0,-8),exportPath=path.join(source,name+'.json');
 if(!fs.existsSync(exportPath))throw Error('Missing Java export '+name);
 const model=readJson(exportPath),target=path.join(assets,'models/block',name+'.json');
 if(!model.elements?.length)throw Error('Empty model '+name);
 for(const [key,ref]of Object.entries(model.textures||{})){
  if(typeof ref==='string'&&!ref.startsWith('#')&&!ref.includes(':'))
   model.textures[key]='cantonesedelight:'+(ref.startsWith('block/')?ref:'block/'+ref);
 }
 for(const e of model.elements){
  if(e.from.some((v,i)=>!Number.isFinite(v)||v>e.to[i]||v< -16||e.to[i]>32))throw Error('Invalid element bounds '+name);
  if(e.rotation&&![-45,-22.5,0,22.5,45].includes(e.rotation.angle))throw Error('Invalid Java rotation '+name);
  for(const face of Object.values(e.faces||{})){
   if(!face.texture?.startsWith('#')||!(face.texture.slice(1) in model.textures))throw Error('Unbound face '+name);
   if(!face.uv||face.uv.length!==4||face.uv.some(v=>!Number.isFinite(v)))throw Error('Invalid UV '+name);
  }
 }
 const existing=fs.existsSync(target)?readJson(target):{};
 if(!model.textures.particle){
  const usage=new Map();for(const e of model.elements)for(const face of Object.values(e.faces||{}))usage.set(face.texture,(usage.get(face.texture)||0)+1);
  model.textures.particle=[...usage.entries()].sort((a,b)=>b[1]-a[1])[0][0];
 }
 // Keep production display transforms (especially the complete two-block oven item).
 if(!model.display&&existing.display)model.display=existing.display;
 if(!model.parent)model.parent=existing.parent==='minecraft:block/block'?existing.parent:'minecraft:block/block';
 for(const ref of Object.values(model.textures||{})){
  if(typeof ref!=='string'||ref.startsWith('#')||!ref.startsWith('cantonesedelight:'))continue;
  const relative=ref.split(':')[1];if(!/^block\/[a-z0-9_/-]+$/.test(relative))throw Error('Invalid texture '+ref);
  const pngName=path.basename(relative)+'.png',pngPath=path.join(source,'textures',pngName);
  if(!fs.existsSync(pngPath))throw Error('Missing authored texture '+pngName+' for '+name);
  const bytes=fs.readFileSync(pngPath);checkPng(bytes,pngName);
  const dest=path.join(assets,'textures',relative+'.png');
  if(plans.has(dest)&&digest(plans.get(dest).bytes)!==digest(bytes))throw Error('Conflicting texture '+ref);
  queue(dest,bytes);textures.add(relative);
 }
 const info={name,elements:model.elements.length,sourceHash:digest(fs.readFileSync(exportPath)),geometryHash:digest(JSON.stringify(model.elements))};
 if(name==='roasting_oven'||name==='roasting_oven_lit'){
  // Authored oven exports are complete appliances; world states each render one cell.
  const lower=structuredClone(model),upper=structuredClone(model);
  lower.elements=model.elements.filter(e=>e.to[1]<=16);
  upper.elements=model.elements.filter(e=>e.from[1]>=16).map(original=>{
   const e=structuredClone(original);e.from[1]-=16;e.to[1]-=16;if(e.rotation?.origin)e.rotation.origin[1]-=16;return e;
  });
  if(lower.elements.length+upper.elements.length!==model.elements.length)throw Error('Oven cube crosses half boundary: '+name);
  for(const part of [lower,upper]){
   part.textures.particle='minecraft:block/bricks';
   if(part.elements.some(e=>e.from[1]<0||e.to[1]>16))throw Error('Oven world model outside its cell: '+name);
  }
  queue(target,Buffer.from(JSON.stringify(lower,null,2)+'\n'));
  const upperPath=path.join(assets,'models/block/roasting_oven_upper.json');
  if(name==='roasting_oven'){
   queue(upperPath,Buffer.from(JSON.stringify(upper,null,2)+'\n'));
   const item=structuredClone(model),itemPath=path.join(assets,'models/block/roasting_oven_item.json');
   if(!fs.existsSync(itemPath))throw Error('Missing oven item display configuration');
   item.display=readJson(itemPath).display;item.textures.particle='minecraft:block/bricks';
   queue(itemPath,Buffer.from(JSON.stringify(item,null,2)+'\n'));
  }else if(digest(JSON.stringify(upper.elements))!==digest(JSON.stringify(JSON.parse(plans.get(upperPath).bytes).elements)))
   throw Error('Lit/unlit oven upper geometry differs; a separate upper state is required');
  info.assembly='two_block_oven';info.lowerElements=lower.elements.length;info.upperElements=upper.elements.length;
 }else queue(target,Buffer.from(JSON.stringify(model,null,2)+'\n'));
 models.push(info);
}
// Preflight every resource and concurrency check before the first production write.
for(const [target,p]of plans){const current=fs.existsSync(target)?digest(fs.readFileSync(target)):null;if(current!==p.beforeHash)throw Error('Concurrent change '+target);}
const stamp=new Date().toISOString().replace(/[:.]/g,'-'),backup=path.join(repo,'.tools','asset-import',stamp);
fs.mkdirSync(backup,{recursive:true});
const changes=[];
for(const [target,p]of plans){
 const after=digest(p.bytes);if(after===p.beforeHash)continue;
 const relative=path.relative(assets,target);
 if(p.before){const saved=path.join(backup,relative);fs.mkdirSync(path.dirname(saved),{recursive:true});fs.writeFileSync(saved,p.before);}
 fs.mkdirSync(path.dirname(target),{recursive:true});fs.writeFileSync(target,p.bytes);
 changes.push({path:path.relative(repo,target).replaceAll('\\','/'),before:p.beforeHash,after});
}
const reportPath=path.join(repo,'docs/audit/model_integration/asset_import.json');
const previous=fs.existsSync(reportPath)?readJson(reportPath):null;
if(previous)fs.copyFileSync(reportPath,path.join(backup,'previous-import.json'));
const cumulative=new Map();
if(previous)for(const change of previous.changes)cumulative.set(change.path,{...change,backup:change.backup||previous.backup});
for(const change of changes){const prior=cumulative.get(change.path);cumulative.set(change.path,prior?{...prior,after:change.after}:{...change,backup});}
const report={timeUtc:new Date().toISOString(),models:models.length,textures:textures.size,changedFiles:cumulative.size,latestBatchChanges:changes.length,backup,previousReport:previous?path.join(backup,'previous-import.json'):null,modelManifest:models,changes:[...cumulative.values()]};
fs.writeFileSync(path.join(backup,'manifest.json'),JSON.stringify(report,null,2));
fs.mkdirSync(path.join(repo,'docs/audit/model_integration'),{recursive:true});
fs.writeFileSync(reportPath,JSON.stringify(report,null,2));
console.log(JSON.stringify({models:models.length,textures:textures.size,changedFiles:changes.length,backup},null,2));

// Keep interaction envelopes and moving-part exports in step with authored block models.
require('./Sync-ModelInteractions.cjs');
