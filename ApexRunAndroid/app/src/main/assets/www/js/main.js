import * as THREE from 'three';
import { GLTFLoader } from '../vendor/GLTFLoader.js';

const $ = (id) => document.getElementById(id);
const cars = [
  {id:'streetline',name:'Streetline S',price:0,color:0xd5ff3f,speed:178,accel:58,handling:76,brake:72,mass:1420},
  {id:'vortex',name:'Vortex GT',price:900,color:0x42c8ff,speed:228,accel:74,handling:82,brake:78,mass:1510},
  {id:'monarch',name:'Monarch R',price:1800,color:0xff4c69,speed:278,accel:88,handling:86,brake:85,mass:1390},
  {id:'eclipse',name:'Eclipse X',price:3200,color:0xc491ff,speed:328,accel:96,handling:92,brake:91,mass:1280},
  {id:'apex',name:'Apex One',price:5000,color:0xffffff,speed:368,accel:100,handling:98,brake:98,mass:1190}
];
const tracks = [
  {id:'night',name:'Ночной проспект',desc:'Неоновые огни и мокрый асфальт',theme:0x152139,ground:0x101822,road:0x242a34},
  {id:'mountain',name:'Горный серпантин',desc:'Высота, скорость и слепые повороты',theme:0x263e39,ground:0x172b24,road:0x30363b},
  {id:'desert',name:'Пустынный каньон',desc:'Пыльный маршрут через жару',theme:0x795834,ground:0x563e29,road:0x34302b},
  {id:'forest',name:'Лесная петля',desc:'Тенистые виражи среди деревьев',theme:0x173b2b,ground:0x10251d,road:0x2d3431},
  {id:'grand',name:'Grand Circuit',desc:'Большая трасса для больших побед',theme:0x33394c,ground:0x252a35,road:0x30343a}
];
const save = readSave();
let selectedCar = save.car || 'streetline', selectedTrack = save.track || 'night';
let galleryCar = selectedCar, galleryTrack = selectedTrack;
let renderer, scene, camera, clock, roadCurve, player, carGroup, carTemplate, velocity = 0, steer = 0, race = false, paused = false;
let elapsed = 0, lap = 0, previousProgress = 0, raceId = 0, aiCars = [], keys = new Set(), touch = {gas:false,brake:false,left:false,right:false}, toastTimer;
const totalLaps = 3, trackSamples = 700, players = 4;

function readSave() {
  try {
    const s = JSON.parse(localStorage.getItem('apex-run-save') || '{}');
    return {coins:Number.isFinite(s.coins)?s.coins:0,owned:Array.isArray(s.owned)?s.owned:['streetline'],car:s.car||'streetline',track:s.track||'night',races:s.races||0,best:s.best||null,difficulty:s.difficulty||'normal',quality:s.quality||'high'};
  } catch { return {coins:0,owned:['streetline'],car:'streetline',track:'night',races:0,best:null,difficulty:'normal',quality:'high'}; }
}
function persist(){localStorage.setItem('apex-run-save',JSON.stringify(save));renderWallet()}
function renderWallet(){ $('coins').textContent=save.coins.toLocaleString('en-US'); $('race-count').textContent=save.races; $('best-time').textContent=save.best?formatTime(save.best):'--:--.---'; }
function formatTime(seconds){const m=Math.floor(seconds/60),s=(seconds%60).toFixed(3).padStart(6,'0');return `${String(m).padStart(2,'0')}:${s}`}

function init(){
  renderer=new THREE.WebGLRenderer({canvas:$('game-canvas'),antialias:true,alpha:false});
  renderer.setPixelRatio(Math.min(devicePixelRatio,2)); renderer.setSize(innerWidth,innerHeight);
  renderer.shadowMap.enabled=true; renderer.shadowMap.type=THREE.PCFSoftShadowMap;
  renderer.toneMapping=THREE.ACESFilmicToneMapping; renderer.toneMappingExposure=1.15;
  scene=new THREE.Scene(); camera=new THREE.PerspectiveCamera(54,innerWidth/innerHeight,.1,1000); clock=new THREE.Clock();
  scene.background=new THREE.Color(0x080c15); scene.fog=new THREE.Fog(0x111722,95,260);
  scene.add(new THREE.HemisphereLight(0xc7d8ff,0x263024,2.1));
  const sun=new THREE.DirectionalLight(0xffe6be,3.2); sun.position.set(-35,70,25); sun.castShadow=true; sun.shadow.mapSize.set(2048,2048); sun.shadow.camera.left=-100; sun.shadow.camera.right=100; sun.shadow.camera.top=100; sun.shadow.camera.bottom=-100; scene.add(sun);
  buildTrack(); buildEnvironment(); makePlayer(); makeAI();
  bindUI(); setupSelects(); renderWallet(); updateLandingLabels();
  addEventListener('resize',resize); addEventListener('keydown',onKeyDown); addEventListener('keyup',onKeyUp);
  clock.start(); requestAnimationFrame(frame);
  new GLTFLoader().load('./models/cars/car-concept.glb',gltf=>{
    carTemplate=gltf.scene;replaceCars();$('loading').classList.add('done');
  },undefined,error=>{
    console.error('Could not load the licensed concept car model:',error);
    $('loading').classList.add('done');showToast('МОДЕЛЬ НЕ ЗАГРУЗИЛАСЬ — ВКЛЮЧЕНА РЕЗЕРВНАЯ МАШИНА');
  });
}
function buildTrack(){
  const track=tracks.find(t=>t.id===selectedTrack)||tracks[0]; scene.background.set(track.theme); scene.fog.color.set(track.theme);
  // Rounded circuit varies subtly by route while keeping a readable racing line.
  const pts=[new THREE.Vector3(-62,0,-34),new THREE.Vector3(-30,0,-55),new THREE.Vector3(28,0,-50),new THREE.Vector3(60,0,-25),new THREE.Vector3(53,0,20),new THREE.Vector3(26,0,52),new THREE.Vector3(-20,0,53),new THREE.Vector3(-57,0,30)];
  if(track.id==='mountain') pts.forEach((p,i)=>{p.x*=.9;p.z*=.86;p.y=Math.sin(i*1.4)*2.1});
  if(track.id==='desert') pts.forEach(p=>{p.x*=1.1;p.z*=.9});
  if(track.id==='forest') pts.forEach((p,i)=>{p.x+=Math.sin(i*3)*6;p.z+=Math.cos(i*2)*4});
  if(track.id==='grand') pts.forEach((p,i)=>{p.x*=1.25;p.z*=1.2;if(i===2||i===6)p.x*=.75});
  roadCurve=new THREE.CatmullRomCurve3(pts,true,'catmullrom',.45);
  const verts=[],uv=[],indices=[],center=[];
  for(let i=0;i<=trackSamples;i++){
    const t=i/trackSamples,p=roadCurve.getPointAt(t),tan=roadCurve.getTangentAt(t);
    const side=new THREE.Vector3(-tan.z,0,tan.x).normalize();
    center.push(p);
    for(const offset of [-8,8]){const v=p.clone().addScaledVector(side,offset);v.y+=.08;verts.push(v.x,v.y,v.z);uv.push(0,t*12)}
    if(i<trackSamples){const n=i*2;indices.push(n,n+1,n+2,n+1,n+3,n+2)}
  }
  const geo=new THREE.BufferGeometry();geo.setAttribute('position',new THREE.Float32BufferAttribute(verts,3));geo.setAttribute('uv',new THREE.Float32BufferAttribute(uv,2));geo.setIndex(indices);geo.computeVertexNormals();
  const road=new THREE.Mesh(geo,new THREE.MeshStandardMaterial({color:track.road,roughness:.72,metalness:.16,side:THREE.DoubleSide}));road.receiveShadow=true;scene.add(road);
  const ground=new THREE.Mesh(new THREE.PlaneGeometry(800,800),new THREE.MeshStandardMaterial({color:track.ground,roughness:1}));ground.rotation.x=-Math.PI/2;ground.position.y=-.12;ground.receiveShadow=true;scene.add(ground);
  const edgeMat=new THREE.MeshStandardMaterial({color:0xe6e8df,roughness:.8});
  for(let i=0;i<trackSamples;i+=7){
    const a=center[i],b=center[i+2];const m=new THREE.Mesh(new THREE.BoxGeometry(1,.12,2.2),edgeMat);m.position.set(a.x,.18,a.z);m.rotation.y=Math.atan2(b.x-a.x,b.z-a.z);m.receiveShadow=true;scene.add(m);
  }
  const startP=roadCurve.getPointAt(.005),tan=roadCurve.getTangentAt(.005);
  const line=new THREE.Mesh(new THREE.BoxGeometry(16,.1,.7),new THREE.MeshStandardMaterial({color:0xf2f2eb,emissive:0x323232}));line.position.set(startP.x,.2,startP.z);line.rotation.y=Math.atan2(tan.x,tan.z);scene.add(line);
  roadCurve.userData={center};
}
function buildEnvironment(){
  const track=tracks.find(t=>t.id===selectedTrack)||tracks[0];
  const rand=seeded(track.id.length*243+track.id.charCodeAt(0));
  const trunkMat=new THREE.MeshStandardMaterial({color:track.id==='desert'?0x65503a:0x3c453c,roughness:1});
  const leafMat=new THREE.MeshStandardMaterial({color:track.id==='desert'?0x9a7744:track.id==='night'?0x1b2b32:0x244531,roughness:1});
  for(let i=0;i<130;i++){
    const angle=rand()*Math.PI*2,r=82+rand()*95,x=Math.cos(angle)*r,z=Math.sin(angle)*r;
    if(track.id==='desert'&&i%3===0){const rock=new THREE.Mesh(new THREE.DodecahedronGeometry(1+rand()*3,0),new THREE.MeshStandardMaterial({color:0x887052,roughness:1}));rock.position.set(x,1,z);rock.scale.y=.5+rand();rock.castShadow=true;scene.add(rock);continue}
    if(track.id==='night'&&i%4===0){
      const pole=new THREE.Group(),stem=new THREE.Mesh(new THREE.CylinderGeometry(.13,.18,7,6),new THREE.MeshStandardMaterial({color:0x323947,metalness:.5,roughness:.5}));stem.position.y=3.5;pole.add(stem);
      const bulb=new THREE.Mesh(new THREE.SphereGeometry(.28,8,8),new THREE.MeshBasicMaterial({color:0xa8caff}));bulb.position.y=7;pole.add(bulb);pole.position.set(x,0,z);scene.add(pole);continue;
    }
    const h=track.id==='forest'?5+rand()*6:3+rand()*5;
    const trunk=new THREE.Mesh(new THREE.CylinderGeometry(.2,.35,h*.48,6),trunkMat);trunk.position.set(x,h*.24,z);trunk.castShadow=true;scene.add(trunk);
    const crown=new THREE.Mesh(track.id==='desert'?new THREE.DodecahedronGeometry(h*.42,0):new THREE.ConeGeometry(h*.42,h*.68,7),leafMat);crown.position.set(x,h*.72,z);crown.castShadow=true;scene.add(crown);
  }
}
function createCar(color){
  if(carTemplate){
    const group=new THREE.Group(),model=carTemplate.clone(true),bounds=new THREE.Box3().setFromObject(model),size=bounds.getSize(new THREE.Vector3()),center=bounds.getCenter(new THREE.Vector3());
    const scale=4.4/Math.max(size.x,size.z);model.scale.setScalar(scale);model.position.set(-center.x*scale,-bounds.min.y*scale,-center.z*scale);
    model.traverse(obj=>{if(obj.isMesh){obj.castShadow=true;obj.receiveShadow=true;const recolor=material=>{const mat=material.clone();if(mat.name.toLowerCase().includes('paint'))mat.color.setHex(color);return mat};obj.material=Array.isArray(obj.material)?obj.material.map(recolor):recolor(obj.material)}});
    group.add(model);return group;
  }
  const group=new THREE.Group(), paint=new THREE.MeshStandardMaterial({color,metalness:.76,roughness:.25}), glass=new THREE.MeshStandardMaterial({color:0x172635,metalness:.5,roughness:.16}), rubber=new THREE.MeshStandardMaterial({color:0x111318,roughness:.9}), light=new THREE.MeshStandardMaterial({color:0xd9eeff,emissive:0x849fbb,emissiveIntensity:1.4});
  const body=new THREE.Mesh(new THREE.BoxGeometry(2.05,.62,4.2),paint);body.position.y=.72;body.castShadow=true;group.add(body);
  const hood=new THREE.Mesh(new THREE.BoxGeometry(1.86,.24,1.15),paint);hood.position.set(0,1.08,-1.3);hood.castShadow=true;group.add(hood);
  const cabin=new THREE.Mesh(new THREE.BoxGeometry(1.55,.65,1.75),glass);cabin.position.set(0,1.25,.25);cabin.castShadow=true;group.add(cabin);
  const roof=new THREE.Mesh(new THREE.BoxGeometry(1.45,.12,1.25),paint);roof.position.set(0,1.62,.22);group.add(roof);
  for(const x of [-1,1]) for(const z of [-1.35,1.35]){const wheel=new THREE.Mesh(new THREE.CylinderGeometry(.42,.42,.3,16),rubber);wheel.rotation.z=Math.PI/2;wheel.position.set(x,.45,z);wheel.castShadow=true;group.add(wheel)}
  for(const x of [-.68,.68]){const lamp=new THREE.Mesh(new THREE.BoxGeometry(.4,.13,.06),light);lamp.position.set(x,.84,-2.12);group.add(lamp)}
  const rearMat=new THREE.MeshBasicMaterial({color:0xff3030});for(const x of [-.7,.7]){const lamp=new THREE.Mesh(new THREE.BoxGeometry(.42,.15,.06),rearMat);lamp.position.set(x,.84,2.12);group.add(lamp)}
  const shadow=new THREE.Mesh(new THREE.CircleGeometry(1.4,24),new THREE.MeshBasicMaterial({color:0x000000,transparent:true,opacity:.35}));shadow.rotation.x=-Math.PI/2;shadow.scale.set(1,1.7,1);shadow.position.y=.02;group.add(shadow);
  return group;
}
function makePlayer(){const p=roadCurve.getPointAt(.003),t=roadCurve.getTangentAt(.003);carGroup=createCar(cars.find(c=>c.id===selectedCar).color);carGroup.position.set(p.x,.15,p.z);carGroup.rotation.y=Math.atan2(t.x,-t.z);scene.add(carGroup);player={group:carGroup,progress:.003,previous:.003}}
function makeAI(){aiCars.forEach(c=>scene.remove(c.group));aiCars=[];for(let i=0;i<3;i++){const c=cars[(i+1)%cars.length],group=createCar(c.color);scene.add(group);aiCars.push({group,progress:.995-i*.008,speed:.085+(i*.006),laps:-1})}}
function replaceCars(){if(carGroup)scene.remove(carGroup);aiCars.forEach(c=>scene.remove(c.group));makePlayer();makeAI()}

function frame(){
  requestAnimationFrame(frame);const dt=Math.min(clock.getDelta(),.04);
  if(race&&!paused)updateRace(dt);else if(!race)updateShowroom(dt);
  renderer.render(scene,camera);
}
function updateShowroom(dt){if(carGroup&&!race){carGroup.rotation.y+=dt*.15;const target=new THREE.Vector3(carGroup.position.x+13,8,carGroup.position.z+16);camera.position.lerp(target,.025);camera.lookAt(carGroup.position.x,1,carGroup.position.z)}}
function updateRace(dt){
  elapsed+=dt; $('timer').textContent=formatTime(elapsed);
  const gas=keys.has('ArrowUp')||keys.has('KeyW')||touch.gas,brake=keys.has('ArrowDown')||keys.has('KeyS')||touch.brake;
  const left=keys.has('ArrowLeft')||keys.has('KeyA')||touch.left,right=keys.has('ArrowRight')||keys.has('KeyD')||touch.right;
  const spec=cars.find(c=>c.id===selectedCar),max=spec.speed/3.6;
  velocity=Math.max(-4,velocity-(velocity>0?velocity:velocity)*dt*(brake?4.7:1.25));
  if(gas)velocity=Math.min(max,velocity+spec.accel/10*dt); if(brake&&velocity>0)velocity=Math.max(0,velocity-spec.brake/8*dt);
  const steerInput=(right?1:0)-(left?1:0),grip=THREE.MathUtils.clamp(Math.abs(velocity)/8,0,1);
  steer=THREE.MathUtils.damp(steer,steerInput,.08,dt);
  carGroup.rotation.y+=steer*dt*(.5+grip*1.35)*(velocity<0?-1:1)*(2.1-spec.handling/100);
  const forward=new THREE.Vector3(Math.sin(carGroup.rotation.y),0,-Math.cos(carGroup.rotation.y));
  carGroup.position.addScaledVector(forward,velocity*dt);
  const nearest=nearestProgress(carGroup.position);player.previous=player.progress;player.progress=nearest;
  const onRoad=distanceToTrack(carGroup.position,nearest)<10.3;
  if(!onRoad){velocity*=Math.max(.92,1-dt*1.5)}
  carGroup.position.y=.15;
  if(player.previous>.85&&player.progress<.15&&velocity>3){lap++;$('lap').textContent=`${Math.min(lap+1,totalLaps)} / ${totalLaps}`;if(lap>=totalLaps){finishRace();return}}
  aiCars.forEach((ai,i)=>{
    const difficulty=save.difficulty==='easy'?.88:save.difficulty==='hard'?1.08:1;
    const next=ai.progress+dt*ai.speed*difficulty;
    if(next>=1)ai.laps++;
    ai.progress=next%1;
    const p=roadCurve.getPointAt(ai.progress),t=roadCurve.getTangentAt(ai.progress),side=new THREE.Vector3(-t.z,0,t.x).normalize();
    const lane=(i-1)*3;ai.group.position.set(p.x+side.x*lane,.15,p.z+side.z*lane);ai.group.rotation.y=Math.atan2(t.x,-t.z);
  });
  const standings=[{player:true,progress:unwrappedProgress()},...aiCars.map(a=>({progress:a.laps+a.progress}))].sort((a,b)=>b.progress-a.progress);
  $('position').textContent=`${standings.findIndex(x=>x.player)+1} / ${players}`;
  const pct=Math.min(100,(lap+player.progress)*100/totalLaps);$('progress-fill').style.width=`${pct}%`;$('race-progress-text').textContent=`${Math.floor(pct)}%`;
  $('speed').textContent=String(Math.round(Math.abs(velocity)*3.6)).padStart(3,'0');
  const desired=carGroup.position.clone().addScaledVector(forward,-10).add(new THREE.Vector3(0,5.3,0));camera.position.lerp(desired,1-Math.exp(-dt*3.2));camera.lookAt(carGroup.position.clone().addScaledVector(forward,5));
}
function unwrappedProgress(){return lap+player.progress}
function nearestProgress(pos){let best=1e9,bestT=0;for(let i=0;i<trackSamples;i+=3){const t=i/trackSamples,p=roadCurve.getPointAt(t),d=p.distanceToSquared(pos);if(d<best){best=d;bestT=t}}return bestT}
function distanceToTrack(pos,t){return pos.distanceTo(roadCurve.getPointAt(t))}
function finishRace(){
  race=false;const reward=lap>=totalLaps?Math.max(100,Math.round(380+(3-Math.min(3,Number($('position').textContent[0])))*180)):100;
  save.coins+=reward;save.races++;if(!save.best||elapsed<save.best)save.best=elapsed;persist();
  $('result-title').innerHTML=$('position').textContent.startsWith('1')?'ПОБЕДА<span class="accent">.</span>':'ФИНИШ<span class="accent">.</span>';
  $('result-copy').textContent=`Ты занял ${$('position').textContent.split('/')[0].trim()} место. Хороший заезд!`;
  $('result-time').textContent=formatTime(elapsed);$('result-reward').textContent=`+${reward} CR`; $('result').classList.remove('hidden');
}
function startRace(){
  closePanels();lap=0;elapsed=0;velocity=0;paused=false;race=true;raceId++;player.progress=.003;player.previous=.003;
  const p=roadCurve.getPointAt(.003),t=roadCurve.getTangentAt(.003);carGroup.position.set(p.x,.15,p.z);carGroup.rotation.y=Math.atan2(t.x,-t.z);
  makeAI();$('lap').textContent=`1 / ${totalLaps}`;$('position').textContent='1 / 4';$('race-hud').classList.remove('hidden');$('menu').classList.add('hide');
  showToast('ГОТОВЬСЯ К СТАРТУ');setTimeout(()=>{if(race)showToast('ГАЗУЙ!')},900);
}
function returnMenu(){race=false;paused=false;$('result').classList.add('hidden');$('race-hud').classList.add('hidden');$('menu').classList.remove('hide');velocity=0;updateLandingLabels()}
function openPanel(id){closePanels();$(id).classList.remove('hidden')}
function closePanels(){['garage','tracks','settings'].forEach(id=>$(id).classList.add('hidden'))}
function showToast(text){const t=$('toast');t.textContent=text;t.classList.remove('hidden');clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.classList.add('hidden'),1800)}
function renderCars(){
  $('car-list').innerHTML=cars.map(c=>`<div class="selection-card ${galleryCar===c.id?'active':''}" data-car="${c.id}"><span class="card-price">${save.owned.includes(c.id)?'OWNED':`${c.price} CR`}</span><div class="card-car"><span class="car-swatch" style="background:#${c.color.toString(16).padStart(6,'0')}"></span></div><strong>${c.name}</strong><small>${c.speed} KM/H · ACC ${c.accel}</small></div>`).join('');
  $('car-list').querySelectorAll('[data-car]').forEach(el=>el.onclick=()=>{galleryCar=el.dataset.car;renderCars();updateCarDetail()});updateCarDetail();
}
function updateCarDetail(){const c=cars.find(x=>x.id===galleryCar);$('car-detail').textContent=`${c.name} · Скорость ${c.speed} · Управляемость ${c.handling}`;$('buy-car').textContent=save.owned.includes(c.id)?'ВЫБРАТЬ':`КУПИТЬ · ${c.price} CR`}
function renderTracks(){
  $('track-list').innerHTML=tracks.map(t=>`<div class="selection-card track-card ${galleryTrack===t.id?'active':''}" data-track="${t.id}"><div class="track-art"></div><strong>${t.name}</strong><small>${t.desc}</small></div>`).join('');
  $('track-list').querySelectorAll('[data-track]').forEach(el=>el.onclick=()=>{galleryTrack=el.dataset.track;renderTracks();updateTrackDetail()});updateTrackDetail();
}
function updateTrackDetail(){const t=tracks.find(x=>x.id===galleryTrack);$('track-detail').textContent=`${t.name} · ${t.desc}`}
function selectCar(id){selectedCar=id;save.car=id;persist();scene.remove(carGroup);makePlayer();updateLandingLabels()}
function selectTrack(id){selectedTrack=id;save.track=id;persist();scene.clear();buildLights();buildTrack();buildEnvironment();makePlayer();makeAI();updateLandingLabels()}
function buildLights(){scene.add(new THREE.HemisphereLight(0xc7d8ff,0x263024,2.1));const sun=new THREE.DirectionalLight(0xffe6be,3.2);sun.position.set(-35,70,25);sun.castShadow=true;sun.shadow.mapSize.set(2048,2048);scene.add(sun)}
function updateLandingLabels(){$('selected-car-name').textContent=cars.find(c=>c.id===selectedCar).name;$('car-swatch').style.background=`#${cars.find(c=>c.id===selectedCar).color.toString(16).padStart(6,'0')}`;$('selected-track-name').textContent=tracks.find(t=>t.id===selectedTrack).name}
function bindUI(){
  $('start-race').onclick=startRace;$('garage-open').onclick=()=>{galleryCar=selectedCar;renderCars();openPanel('garage')};$('car-open').onclick=$('garage-open').onclick;$('settings-open').onclick=()=>openPanel('settings');
  $('track-open').onclick=()=>{galleryTrack=selectedTrack;renderTracks();openPanel('tracks')};
  $('buy-car').onclick=()=>{const c=cars.find(x=>x.id===galleryCar);if(!save.owned.includes(c.id)){if(save.coins<c.price){showToast('НЕДОСТАТОЧНО МОНЕТ');return}save.coins-=c.price;save.owned.push(c.id);persist()}selectCar(c.id);renderCars();showToast(`${c.name.toUpperCase()} В ГАРАЖЕ`)};
  $('choose-track').onclick=()=>{selectTrack(galleryTrack);closePanels()};
  document.querySelectorAll('[data-close]').forEach(b=>b.onclick=closePanels);
  $('pause-race').onclick=()=>{paused=!paused;showToast(paused?'ПАУЗА':'ГОНКА ПРОДОЛЖАЕТСЯ')};
  $('return-menu').onclick=returnMenu;
  $('fullscreen').onclick=()=>document.fullscreenElement?document.exitFullscreen():document.documentElement.requestFullscreen?.();
  document.querySelectorAll('[data-control]').forEach(b=>{const key=b.dataset.control;const down=e=>{e.preventDefault();touch[key]=true},up=e=>{e.preventDefault();touch[key]=false};b.addEventListener('pointerdown',down);b.addEventListener('pointerup',up);b.addEventListener('pointerleave',up);b.addEventListener('pointercancel',up)});
}
function setupSelects(){$('quality').value=save.quality;$('difficulty').value=save.difficulty;$('difficulty').onchange=e=>{save.difficulty=e.target.value;persist()};$('quality').onchange=e=>{save.quality=e.target.value;renderer.setPixelRatio(Math.min(devicePixelRatio,e.target.value==='low'?1:2));renderer.shadowMap.enabled=e.target.value!=='low';persist()}}
function onKeyDown(e){if(['ArrowUp','ArrowDown','ArrowLeft','ArrowRight',' '].includes(e.key))e.preventDefault();keys.add(e.code);if(e.code==='Escape'){if(!$('result').classList.contains('hidden'))returnMenu();else if(race){paused=!paused;showToast(paused?'ПАУЗА':'ГОНКА ПРОДОЛЖАЕТСЯ')}else closePanels()}}
function onKeyUp(e){keys.delete(e.code)}
function resize(){camera.aspect=innerWidth/innerHeight;camera.updateProjectionMatrix();renderer.setSize(innerWidth,innerHeight);renderer.setPixelRatio(Math.min(devicePixelRatio,save.quality==='low'?1:2))}
function seeded(seed){let s=seed;return()=>{s=(s*9301+49297)%233280;return s/233280}}

init();
