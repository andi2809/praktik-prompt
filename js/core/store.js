import {makeSeed} from '../data/seed.js';

const VERSION = '2';
const PREFIX = 'kerjainaja_';
const COLLECTIONS = ['users','services','projects','orders','proposals','reviews','conversations','messages','notifications','saved','drafts'];
const STATUS = {
  'Menunggu Konfirmasi':['Diterima','Ditolak','Dibatalkan'],
  'Diterima':['Dalam Pengerjaan'],
  'Dalam Pengerjaan':['Menunggu Review'],
  'Menunggu Review':['Selesai','Revisi Diminta'],
  'Revisi Diminta':['Dalam Pengerjaan'],
  'Selesai':[],'Ditolak':[],'Dibatalkan':[]
};
const memory = new Map();
let initialized = false;
let storageWarned = false;

function read(key) {
  if (memory.has(key)) return memory.get(key);
  try {
    const value = localStorage.getItem(key);
    return value == null ? null : value;
  } catch {
    return null;
  }
}
function write(key,value) {
  memory.set(key,value);
  try { localStorage.setItem(key,value); return true; } catch { return false; }
}
function erase(key) {
  memory.delete(key);
  try { localStorage.removeItem(key); } catch { /* storage unavailable */ }
}
function parseCollection(name) {
  const raw = read(PREFIX+name);
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : null;
  } catch { return null; }
}
function save(name,records) {
  if (!Array.isArray(records)) throw new Error('Data tidak valid.');
  if (!write(PREFIX+name,JSON.stringify(records))) {
    // In-memory fallback still allows the current session to continue.
    if (!storageWarned) console.warn('Penyimpanan browser tidak tersedia. Perubahan mungkin tidak bertahan setelah ditutup.');
    storageWarned = true;
  }
  return records;
}
function clone(value) { return value == null ? value : JSON.parse(JSON.stringify(value)); }

export function init() {
  if (initialized) return;
  const seed = makeSeed();
  const version = read(PREFIX+'schema_version');
  if (version !== VERSION) {
    for (const name of COLLECTIONS) save(name,seed[name] || []);
    write(PREFIX+'schema_version',VERSION);
    erase(PREFIX+'current_user');
  } else {
    for (const name of COLLECTIONS) {
      if (parseCollection(name) === null) save(name,seed[name] || []);
    }
  }
  initialized = true;
}
export function getCollection(name) {
  init();
  if (!COLLECTIONS.includes(name)) return [];
  return clone(parseCollection(name) || []);
}
export function getById(name,id) { return getCollection(name).find(record=>record.id===id) || null; }
export function uid(prefix='ID') {
  const id = globalThis.crypto?.randomUUID?.() || `${Date.now().toString(36)}${Math.random().toString(36).slice(2,12)}`;
  return `${prefix}${id.replace(/-/g,'').slice(0,18).toUpperCase()}`;
}
export function createRecord(name,record) {
  const all = getCollection(name);
  if (!COLLECTIONS.includes(name)) throw new Error('Koleksi tidak dikenal.');
  const prefix={users:'USR',services:'SRV',projects:'PRJ',orders:'ORD',proposals:'PRP',reviews:'REV',conversations:'CNV',messages:'MSG',notifications:'NTF',saved:'SAV',drafts:'DRF'}[name];
  const created={...clone(record),id:record.id||uid(prefix)};
  if (all.some(item=>item.id===created.id)) throw new Error('Data dengan ID ini sudah ada.');
  all.push(created);
  save(name,all);
  return clone(created);
}
export function updateRecord(name,id,patch) {
  const all = getCollection(name), index=all.findIndex(item=>item.id===id);
  if (index<0) throw new Error('Data tidak ditemukan.');
  all[index]={...all[index],...clone(patch),id};
  save(name,all);
  return clone(all[index]);
}
export function removeRecord(name,id) {
  const all=getCollection(name), next=all.filter(item=>item.id!==id);
  if (all.length===next.length) return false;
  save(name,next);
  return true;
}
export function getCurrentUser() {
  init();
  let sessionId;
  try { sessionId=sessionStorage.getItem(PREFIX+'current_user'); } catch { /* unavailable */ }
  const id=sessionId || read(PREFIX+'current_user');
  if (!id) return null;
  const user=getById('users',id);
  if (!user) erase(PREFIX+'current_user');
  return user;
}
// FNV-based verifier is intentionally only a demonstration mechanism. It is not secure authentication.
function demoVerifier(password,salt) {
  let hash=2166136261;
  for (const char of salt+':'+password) {
    hash^=char.codePointAt(0);
    hash=Math.imul(hash,16777619);
  }
  return (hash>>>0).toString(16);
}
export function login(email,password,remember=true) {
  const user=getCollection('users').find(item=>item.email.toLowerCase()===String(email||'').trim().toLowerCase());
  const valid=user && (user.demoVerifier
    ? demoVerifier(String(password||''),user.demoSalt)===user.demoVerifier
    : String(password||'')==='Demo1234');
  if (!valid) throw new Error('Email atau kata sandi tidak sesuai.');
  erase(PREFIX+'current_user');
  try { sessionStorage.removeItem(PREFIX+'current_user'); } catch { /* unavailable */ }
  if (remember) write(PREFIX+'current_user',user.id);
  else {
    try { sessionStorage.setItem(PREFIX+'current_user',user.id); } catch { write(PREFIX+'current_user',user.id); }
  }
  return user;
}
export function register(record) {
  const email=String(record?.email||'').trim().toLowerCase();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw new Error('Masukkan alamat email yang valid.');
  if (getCollection('users').some(u=>u.email.toLowerCase()===email)) throw new Error('Email sudah terdaftar.');
  const password=String(record.password||'');
  if (password.length<8) throw new Error('Kata sandi minimal 8 karakter.');
  if (!['client','provider'].includes(record.role)) throw new Error('Pilih peran akun.');
  const salt=uid('SALT');
  const {password:discarded,confirmPassword:discardedConfirmation,...publicRecord}=record;
  const user=createRecord('users',{
    ...publicRecord,
    email,
    name:String(record.name||'').trim(),
    demoSalt:salt,
    demoVerifier:demoVerifier(password,salt),
    onboardingComplete:false,
    onboardingCompleted:false,
    createdAt:new Date().toISOString(),
    avatar:'data:image/svg+xml,'+encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="120" height="120"><rect width="120" height="120" rx="60" fill="#dcefe1"/><circle cx="60" cy="46" r="19" fill="#7daa84"/><path d="M20 111c0-25 16-42 40-42s40 17 40 42" fill="#7daa84"/></svg>')
  });
  write(PREFIX+'current_user',user.id);
  return user;
}
export function logout() {
  erase(PREFIX+'current_user');
  try { sessionStorage.removeItem(PREFIX+'current_user'); } catch { /* unavailable */ }
}
export function requireRole(role) { const user=getCurrentUser(); return Boolean(user && (!role || user.role===role)); }
export function canPerformAction(action,subject={}) {
  const user=getCurrentUser();
  if (!user) return false;
  const clientActions=['order','create-project','manage-project','accept-proposal','review','request-revision','complete-order'];
  const providerActions=['create-service','manage-service','proposal','accept-order','deliver','update-progress'];
  if (clientActions.includes(action) && user.role!=='client') return false;
  if (providerActions.includes(action) && user.role!=='provider') return false;
  if (action==='order' && subject.providerId===user.id) return false;
  if (action==='proposal' && subject.clientId===user.id) return false;
  if (action==='manage-project' && subject.clientId!==user.id) return false;
  if (action==='manage-service' && subject.providerId!==user.id) return false;
  if (action==='review' && (subject.clientId!==user.id || subject.status!=='Selesai')) return false;
  if (action==='message' && subject.participants && !subject.participants.includes(user.id)) return false;
  return true;
}
export function createNotification(userId,text,link='?page=notifications') {
  return createRecord('notifications',{
    userId,recipientId:userId,text,description:text,title:'Pembaruan KerjainAja',
    link,destination:link,read:false,isRead:false,createdAt:new Date().toISOString()
  });
}
export function calculateRating(serviceId=null,providerId=null) {
  const reviews=getCollection('reviews').filter(r=>(!serviceId||r.serviceId===serviceId)&&(!providerId||r.providerId===providerId));
  const count=reviews.length;
  const average=count?Math.round(reviews.reduce((sum,r)=>sum+Number(r.rating||0),0)/count*10)/10:0;
  return {average,count};
}
export function transitionOrderStatus(orderId,next,actorId,extras={}) {
  const order=getById('orders',orderId);
  if (!order) throw new Error('Pesanan tidak ditemukan.');
  if (!STATUS[order.status]?.includes(next)) throw new Error('Perubahan status pesanan tidak diizinkan.');
  const actor=getById('users',actorId);
  if (!actor) throw new Error('Akun tidak ditemukan.');
  const providerTransitions=['Diterima','Ditolak','Dalam Pengerjaan','Menunggu Review'];
  const clientTransitions=['Dibatalkan','Revisi Diminta','Selesai'];
  const allowed=actorId===(providerTransitions.includes(next)?order.providerId:order.clientId);
  if (!allowed || (providerTransitions.includes(next)&&actor.role!=='provider') || (clientTransitions.includes(next)&&actor.role!=='client')) throw new Error('Anda tidak berwenang mengubah status ini.');
  const at=new Date().toISOString();
  const entry={status:next,at,actorId};
  const updated=updateRecord('orders',orderId,{
    ...extras,status:next,updatedAt:at,
    history:[...(order.history||[]),entry],
    activityTimeline:[...(order.activityTimeline||order.history||[]),entry],
    progress:extras.progress ?? (next==='Selesai'?100:order.progress)
  });
  const recipient=actorId===order.clientId?order.providerId:order.clientId;
  createNotification(recipient,`Pesanan ${order.id}: status berubah menjadi ${next}.`,`?page=order&id=${order.id}`);
  return updated;
}
export function formatCurrency(amount) { return new Intl.NumberFormat('id-ID',{style:'currency',currency:'IDR',minimumFractionDigits:0,maximumFractionDigits:0}).format(Number(amount)||0).replace(/\s/g,''); }
export function formatDate(iso) { const date=new Date(iso);return Number.isNaN(date.valueOf())?'—':new Intl.DateTimeFormat('id-ID',{day:'numeric',month:'long',year:'numeric'}).format(date); }
export function resetDemoData() {
  const seed=makeSeed();
  for (const name of COLLECTIONS) save(name,seed[name]||[]);
  write(PREFIX+'schema_version',VERSION);
  erase(PREFIX+'current_user');
  initialized=true;
}

export {STATUS};
