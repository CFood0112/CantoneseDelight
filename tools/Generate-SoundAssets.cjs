const fs=require('node:fs'),path=require('node:path'),cp=require('node:child_process'),crypto=require('node:crypto');
const root=path.resolve(__dirname,'..'),rate=44100;
const encoder=process.env.CD_FFMPEG||path.join(root,'.tools/audio-tooling/node_modules/@ffmpeg-installer/win32-x64/ffmpeg.exe');
if(!fs.existsSync(encoder))throw Error('Set CD_FFMPEG or install @ffmpeg-installer/win32-x64@4.1.0 under .tools/audio-tooling');
const out=path.join(root,'common/src/main/resources/assets/cantonesedelight/sounds');
const masters=path.join(root,'.tools/sound-authoring/masters');fs.mkdirSync(masters,{recursive:true});
function ff(args){const r=cp.spawnSync(encoder,['-hide_banner','-loglevel','error',...args],{maxBuffer:32*1024*1024});if(r.status!==0)throw Error(r.stderr.toString());return r.stdout;}
function rng(seed){return()=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed/4294967296;};}
function wave(seconds,fn){const b=new Float32Array(Math.ceil(seconds*rate));for(let i=0;i<b.length;i++)b[i]=fn(i/rate,i);return b;}
function envelope(t,d,a=.012,r=.04){return Math.max(0,Math.min(1,t/a,(d-t)/r));}
function fit(a,peak=.65){let max=0;for(const x of a)max=Math.max(max,Math.abs(x));return Float32Array.from(a,x=>x*peak/Math.max(max,1e-8));}
function fade(a){const d=a.length/rate;return Float32Array.from(a,(v,i)=>v*envelope(i/rate,d,.008,.025));}
function mix(parts){let n=Math.max(...parts.map(p=>Math.round(p.at*rate)+p.audio.length));let b=new Float32Array(n);for(const p of parts){let offset=Math.round(p.at*rate);for(let i=0;i<p.audio.length;i++)b[offset+i]+=p.audio[i]*(p.gain??1);}return b;}
function pitched(a,pitch){return Float32Array.from({length:Math.floor(a.length/pitch)},(_,i)=>{let t=i*pitch,k=Math.floor(t),f=t-k;return a[k]*(1-f)+(a[k+1]??0)*f;});}
function excerpt(a,start,duration){return a.slice(Math.round(start*rate),Math.round((start+duration)*rate));}
function noise(seconds,seed,rough=false){const random=rng(seed);let low=0,slow=0;return wave(seconds,(t)=>{let white=random()*2-1;low+=.16*(white-low);slow+=.025*(white-slow);return ((white-low)*.17+low*.65+slow*.3)*(rough?1:.7)*envelope(t,seconds,.025,.09);});}
function sizzle(seed,rough=false){const random=rng(seed),d=1.10;let low=0,crackle=0,phase=0;return wave(d,t=>{let white=random()*2-1;low+=.22*(white-low);crackle*=rough?.89:.82;if(random()<(rough?.004:.0018))crackle+=(random()>.5?1:-1)*(.2+random()*.35);phase+=2*Math.PI*(2100+150*Math.sin(t*17))/rate;return ((white-low)*.14+low*.4+crackle*Math.sin(phase))*(.8+.08*Math.sin(t*11)+.05*Math.sin(t*31))*envelope(t,d,.035,.055);});}
function contact(seed,scale=1){const random=rng(seed),d=.43;let low=0;return wave(d,t=>{let sum=0;for(const at of [0,.105,.205]){let u=t-at;if(u<0)continue;for(const [f,decay,gain]of [[980,.065,.22],[1510,.049,.17],[2440,.034,.12],[4070,.021,.04]])sum+=gain*Math.sin(2*Math.PI*f*scale*u)*Math.exp(-u/decay)*(1-Math.exp(-u/.001));}let white=random()*2-1;low+=.2*(white-low);let scrape=Math.exp(-Math.pow((t-.17)/.12,2))*(white-low)*.11;return (sum+scrape)*envelope(t,d,.003,.03);});}
function clink(seed,ready=false){const first=contact(seed,ready?1.17:1.36),a=excerpt(first,0,.20);return ready?mix([{at:0,audio:a,gain:.8},{at:.14,audio:pitched(a,.89),gain:.5}]):a;}
function stock(seed){const rustle=noise(.62,seed),tap=contact(seed+7,.53);return mix([{at:0,audio:rustle,gain:.65},{at:.08,audio:tap,gain:.16},{at:.32,audio:pitched(tap,1.08),gain:.22}]);}
function readSource(name){const bytes=ff(['-i',path.join(root,'sounds/source',name),'-af','highpass=f=120,lowpass=f=7600','-ac','1','-ar',String(rate),'-f','f32le','pipe:1']);let a=Float32Array.from({length:bytes.length/4},(_,i)=>bytes.readFloatLE(i*4));let max=0;for(const x of a)max=Math.max(max,Math.abs(x));let lo=0,hi=a.length-1;while(lo<hi&&Math.abs(a[lo])<max*.012)lo++;while(hi>lo&&Math.abs(a[hi])<max*.012)hi--;return fade(a.slice(Math.max(0,lo-440),Math.min(a.length,hi+880)));}
const female=readSource('chinese_goose_female_875144.mp3'),trumpet=readSource('goose_trumpet_740197.mp3'),honk=readSource('goose_honk_805297.mp3');
const manifest=[];
function save(name,a){
 a=fit(fade(a),name.startsWith('goose/')?.68:.58);
 const target=path.join(out,name+'.ogg'),wav=path.join(masters,name.replaceAll('/','_')+'.wav');fs.mkdirSync(path.dirname(target),{recursive:true});
 const b=Buffer.alloc(44+a.length*2);b.write('RIFF');b.writeUInt32LE(b.length-8,4);b.write('WAVEfmt ',8);b.writeUInt32LE(16,16);b.writeUInt16LE(1,20);b.writeUInt16LE(1,22);b.writeUInt32LE(rate,24);b.writeUInt32LE(rate*2,28);b.writeUInt16LE(2,32);b.writeUInt16LE(16,34);b.write('data',36);b.writeUInt32LE(a.length*2,40);for(let i=0;i<a.length;i++)b.writeInt16LE(Math.round(a[i]*32767),44+i*2);
 fs.writeFileSync(wav,b);ff(['-y','-i',wav,'-map_metadata','-1','-ac','1','-ar',String(rate),'-c:a','libvorbis','-q:a','4',target]);
 const decoded=ff(['-i',target,'-ac','1','-ar',String(rate),'-f','f32le','pipe:1']);let peak=0,sum=0;for(let i=0;i<decoded.length;i+=4){let x=decoded.readFloatLE(i);if(!Number.isFinite(x))throw Error('Nonfinite decoded sound '+name);peak=Math.max(peak,Math.abs(x));sum+=x*x;}
 if(peak>=.98||sum===0)throw Error('Clipped or silent sound '+name);
 manifest.push({name:'cantonesedelight:'+name,seconds:+(decoded.length/4/rate).toFixed(4),channels:1,sampleRate:rate,codec:'vorbis',peakDb:+(20*Math.log10(peak)).toFixed(2),rmsDb:+(10*Math.log10(sum/(decoded.length/4))).toFixed(2),sha256:crypto.createHash('sha256').update(fs.readFileSync(target)).digest('hex')});
}
for(let i=1;i<=3;i++){save('wok/sizzle_'+i,sizzle(1040+i));save('wok/stir_'+i,contact(2090+i,1+(i-2)*.07));}
save('wok/stage_ready',clink(3010));save('wok/dish_ready',clink(3011,true));
for(let i=1;i<=2;i++){save('wok/overcook_'+i,sizzle(4030+i,true));save('grocer/work_'+i,stock(5040+i));}
save('wok/burnt',mix([{at:0,audio:noise(.48,6070,true)},{at:0,audio:excerpt(sizzle(6071,true),0,.22),gain:.4}]));
save('goose/ambient_1',female);save('goose/ambient_2',honk);save('goose/ambient_3',pitched(trumpet,.96));
for(let i=1;i<=2;i++){
 save('goose/warning_'+i,mix([{at:0,audio:pitched(female,.95+i*.04),gain:.75},{at:.16,audio:noise(.52,7000+i),gain:.17}]));
 save('goose/attack_'+i,mix([{at:0,audio:pitched(trumpet,1.02+i*.025)},{at:.39,audio:pitched(female,1.04+i*.02),gain:.7}]));
 save('goose/hurt_'+i,excerpt(pitched(i===1?trumpet:honk,1.12),0,.34));
}
save('goose/death',pitched(honk,.82));
const events={};
function event(id,files,distance=12){events[id]={subtitle:'subtitles.cantonesedelight.'+id,sounds:files.map(file=>({name:'cantonesedelight:'+file,attenuation_distance:distance}))};}
const variants=(prefix,count)=>Array.from({length:count},(_,i)=>prefix+(i+1));
event('block.wok.sizzle',variants('wok/sizzle_',3),8);event('block.wok.stir',variants('wok/stir_',3));event('block.wok.stage_ready',['wok/stage_ready']);event('block.wok.dish_ready',['wok/dish_ready']);event('block.wok.overcook',variants('wok/overcook_',2),10);event('block.wok.burnt',['wok/burnt']);event('entity.grocer.work',variants('grocer/work_',2),10);
for(const [kind,count]of [['ambient',3],['warning',2],['attack',2],['hurt',2]])event('entity.goose.'+kind,variants('goose/'+kind+'_',count),16);
event('entity.goose.death',['goose/death'],16);
fs.writeFileSync(path.join(out,'../sounds.json'),JSON.stringify(events,null,2)+'\n');
const credits=fs.readFileSync(path.join(root,'sounds/source/SOURCES.md'),'utf8');fs.writeFileSync(path.join(out,'CREDITS.txt'),credits);
fs.mkdirSync(path.join(root,'docs/audit/sound_particles'),{recursive:true});fs.writeFileSync(path.join(root,'docs/audit/sound_particles/audio_manifest.json'),JSON.stringify({revision:'listening-review-1',events:Object.keys(events).length,files:manifest.length,sounds:manifest},null,2));
console.log(JSON.stringify({events:Object.keys(events).length,files:manifest.length,allMonoVorbis:true,allDecodedWithoutClipping:true}));
