const fs = require('fs');
const path = require('path');
const {randomUUID} = require('crypto');
const zlib = require('zlib');
const dir=__dirname;
const tex=Buffer.alloc(64*64*4);
const feather=['f3f0df','e4e3d5','d2d6cc','bcc7c0'];
const orange=['efac43','dd8c2d','bc6526','934a24'];
const elements=[],groups=[];
function group(name,origin,parent){const g={name,origin,rotation:[0,0,0],uuid:randomUUID(),export:true,isOpen:true,visibility:true,children:[]};(parent?parent.children:groups).push(g);return g;}
function pixel(x,y,color){if(x<0||y<0||x>=64||y>=64)throw Error('UV out of bounds');const at=(y*64+x)*4;Buffer.from(color,'hex').copy(tex,at);tex[at+3]=255;}
function facePaint(rect,kind,face){let [u,v,u2,v2]=rect;const palette=kind==='orange'?orange:feather;for(let y=v;y<v2;y++)for(let x=u;x<u2;x++){
 const lx=x-u,ly=y-v,h=v2-v;
 let shade=face==='down'?2:face==='up'?0:1;
 if(ly===h-1&&face!=='up')shade=Math.min(shade+1,3);
 if(kind==='wing'&&ly>1&&((lx+Math.floor(ly/3))%4===0)&&ly%3===2)shade=2;
 if(kind==='body'&&ly>h-3&&(lx%4===1))shade=2;
 if(kind==='orange'&&face==='up'&&ly>0&&lx%2===0)shade=1;
 pixel(x,y,palette[shade]);
}}
function cube(name,from,to,uv,g,kind='plain',mirror=false){
 const [w,h,d]=to.map((v,i)=>v-from[i]),[u,v]=uv;
 const rects={east:[u,v+d,u+d,v+d+h],north:[u+d,v+d,u+d+w,v+d+h],west:[u+d+w,v+d,u+2*d+w,v+d+h],south:[u+2*d+w,v+d,u+2*d+2*w,v+d+h],up:[u+d,v,u+d+w,v+d],down:[u+d+w,v,u+d+2*w,v+d]};
 for(const [f,r] of Object.entries(rects))facePaint(r,kind,f);
 const e={name,type:'cube',uuid:randomUUID(),from,to,origin:g.origin,rotation:[0,0,0],box_uv:true,uv_offset:uv,mirror_uv:mirror,autouv:0,color:0,export:true,visibility:true,faces:Object.fromEntries(Object.entries(rects).map(([f,uv])=>[f,{uv,texture:0}]))};
 elements.push(e);g.children.push(e.uuid);return rects;
}
const root=group('goose',[0,0,0]);
const body=group('body',[0,7,1],root);
cube('body',[-4,3,-3],[4,11,7],[0,0],body,'body');
cube('breast',[-3,5,-5],[3,12,-3],[40,0],body,'body');
cube('rump',[-3,4,7],[3,10,9],[40,10],body,'body');
const tail=group('tail',[0,9,8],body);
cube('tail',[-2,9,8],[2,11,11],[0,20],tail,'wing');
const neck=group('neck',[0,10,-3],body);
cube('lower_neck',[-1,10,-4],[1,19,-2],[16,20],neck);
const head=group('head',[0,19,-3],neck);
const headUV=cube('head',[-1.5,18,-5],[1.5,21,-2],[40,20],head);
const bill=group('beak',[0,19,-5],head);
const billUV=cube('upper_bill',[-1,18.5,-7],[1,19.5,-5],[0,32],bill,'orange');
for(const [side,x] of [['left',4],['right',-5]]){
 const wing=group(side+'_wing',[side==='left'?4:-4,10,-1],body);
 cube(side+'_wing',[x,5,-1],[x+1,11,7],[14,32],wing,'wing',side==='right');
 cube(side+'_wing_tip',[side==='left'?4:-5,5,7],[side==='left'?5:-4,8,9],[38,32],wing,'wing',side==='right');
 const leg=group(side+'_leg',[side==='left'?2:-2,3,1],root);
 const cx=side==='left'?2:-2;
 cube(side+'_leg',[cx-.5,1,.5],[cx+.5,3,1.5],[50,32],leg,'orange');
 cube(side+'_webbed_foot',[cx-1.5,0,-2],[cx+1.5,1,2],[0,48],leg,'orange');
}
// Side-facing eyes occupy the front half of each cheek; no separate eye cubes.
for(const face of ['east','west']){
 const [u,v,u2]=headUV[face];const x=face==='east'?u2-2:u+1;
 pixel(x,v+1,'25272a');pixel(x,v+2,'393a36');
}
for(const face of ['east','west']){
 const [u,v,u2]=billUV[face];pixel(face==='east'?u2-2:u+1,v,'975024');
}
function crc(buf){let c=0xffffffff;for(const b of buf){c^=b;for(let i=0;i<8;i++)c=(c>>>1)^((c&1)?0xedb88320:0);}return (c^0xffffffff)>>>0;}
function chunk(type,data){const t=Buffer.from(type),n=Buffer.alloc(4),c=Buffer.alloc(4);n.writeUInt32BE(data.length);c.writeUInt32BE(crc(Buffer.concat([t,data])));return Buffer.concat([n,t,data,c]);}
const header=Buffer.alloc(13);header.writeUInt32BE(64);header.writeUInt32BE(64,4);header[8]=8;header[9]=6;
const scan=[];for(let y=0;y<64;y++)scan.push(Buffer.from([0]),tex.subarray(y*256,(y+1)*256));
const png=Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',header),chunk('IDAT',zlib.deflateSync(Buffer.concat(scan))),chunk('IEND',Buffer.alloc(0))]);
const texturePath=path.join(dir,'textures/goose.png');fs.mkdirSync(path.dirname(texturePath),{recursive:true});fs.writeFileSync(texturePath,png);
const model={meta:{format_version:'4.10',model_format:'modded_entity',box_uv:true},name:'goose',model_identifier:'goose',modded_entity_version:'1.17',visible_box:[2,2,1],resolution:{width:64,height:64},elements,outliner:groups,textures:[{path:texturePath.replaceAll('\\','/'),name:'goose.png',folder:'entity',namespace:'cantonesedelight',id:'0',uuid:randomUUID(),width:64,height:64,uv_width:64,uv_height:64,render_mode:'default',render_sides:'auto',particle:false,visible:true,saved:true,relative_path:'textures/goose.png',source:'data:image/png;base64,'+png.toString('base64')}]};
fs.writeFileSync(path.join(dir,'goose.bbmodel'),JSON.stringify(model,null,2)+'\n');
console.log(JSON.stringify({cubes:elements.length,groups:10,texture:'64x64',bounds:{x:[-5,5],y:[0,21],z:[-7,11]},file:path.join(dir,'goose.bbmodel')}));
