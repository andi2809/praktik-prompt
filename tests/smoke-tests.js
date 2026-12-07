import * as db from '../js/core/store.js';
const results=document.querySelector('#results');
function assert(condition,message){if(!condition)throw new Error(message)}
function test(name,fn){const li=document.createElement('li');try{fn();li.textContent=`LULUS — ${name}`;li.dataset.result='pass'}catch(error){li.textContent=`GAGAL — ${name}: ${error.message}`;li.dataset.result='fail'}results.append(li)}
document.querySelector('#run').addEventListener('click',()=>{
  results.replaceChildren();db.resetDemoData();db.init();
  try{
    test('Data awal lengkap dan relasi layanan valid',()=>{assert(db.getCollection('services').length>=48,'Kurang dari 48 jasa');assert(db.getCollection('projects').length>=15,'Kurang dari 15 proyek');assert(db.getCollection('reviews').length>=25,'Kurang dari 25 ulasan');assert(db.getCollection('services').every(s=>db.getById('users',s.providerId)),'Penyedia jasa hilang')});
    test('Harga ditampilkan dalam Rupiah',()=>assert(db.formatCurrency(150000).includes('150.000'),'Format nominal salah'));
    test('Login, peran, dan larangan memesan jasa sendiri',()=>{const provider=db.login('provider@kerjainaja.demo','Demo1234');assert(provider.role==='provider','Peran salah');assert(!db.canPerformAction('order',{providerId:provider.id}),'Boleh memesan jasa sendiri');assert(db.canPerformAction('create-service'),'Tidak boleh membuat jasa')});
    test('Pendaftaran, email ganda, dan masuk ulang',()=>{const record={name:'Penguji Baru',email:'uji@kerjainaja.demo',password:'Rahasia123!',role:'client'};db.register(record);db.logout();assert(db.login(record.email,record.password).email===record.email,'Masuk ulang gagal');let duplicate=false;try{db.register(record)}catch{duplicate=true}assert(duplicate,'Email ganda diterima')});
    test('Simpanan bertahan setelah baca ulang',()=>{const user=db.getCurrentUser();const item=db.createRecord('saved',{userId:user.id,type:'service',itemId:'SRV001'});assert(db.getCollection('saved').some(x=>x.id===item.id),'Simpanan hilang')});
    test('Status pesanan dan batas otoritas',()=>{const o=db.getById('orders','ORD001');let blocked=false;try{db.transitionOrderStatus(o.id,'Selesai',o.clientId)}catch{blocked=true}assert(blocked,'Transisi ilegal diterima');const next=db.transitionOrderStatus(o.id,'Diterima',o.providerId);assert(next.status==='Diterima','Status tidak berubah');assert(db.getCollection('notifications').some(n=>n.userId===o.clientId&&n.text.includes(o.id)),'Notifikasi tidak tercipta')});
    test('Perhitungan penilaian',()=>{const s=db.getById('services','SRV001');const r=db.calculateRating(s.id,s.providerId);assert(r.count>=0 && r.average>=0 && r.average<=5,'Penilaian di luar batas')});
  }finally{db.resetDemoData()}
});
