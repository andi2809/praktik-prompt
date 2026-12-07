// Run: node tests/workflow-smoke.js
// Event-handler smoke test with a small DOM stub. Real layout and navigation still need a browser.
import assert from 'node:assert/strict';
import * as db from '../js/core/store.js';
import { mountWorkspace } from '../js/pages/workspace.js';

function storage() {
  const items = new Map();
  return { getItem:key => items.get(key) ?? null, setItem:(key,value) => items.set(key,String(value)), removeItem:key => items.delete(key) };
}
globalThis.localStorage = storage();
globalThis.sessionStorage = storage();
globalThis.FormData = class {
  constructor(form) { this.values = form.values || {}; }
  get(name) { return this.values[name] ?? null; }
  *[Symbol.iterator]() { yield* Object.entries(this.values); }
};

class Element {
  constructor(dataset={}) { this.dataset=dataset; this.handlers={}; this.values={}; this.elements={attachment:{files:[]},imageFile:{files:[]}}; this.checked=true; this.value='Transfer Bank'; this.disabled=false; }
  addEventListener(type,handler) { this.handlers[type]=handler; }
  reportValidity() { return true; }
  dispatch(type,extras={}) { this.handlers[type]?.({preventDefault(){},currentTarget:this,submitter:{value:'publish'},...extras}); }
  scrollIntoView() {}
  focus() {}
}
class Main {
  set innerHTML(value) { this.html=value; this.nodes=new Map(); this.groups=new Map(); }
  get innerHTML() { return this.html || ''; }
  querySelector(selector) { if (!this.nodes.has(selector)) this.nodes.set(selector,new Element()); return this.nodes.get(selector); }
  querySelectorAll(selector) {
    if (!this.groups.has(selector)) {
      const attribute={'[data-accept]':'accept','[data-action]':'action'}[selector];
      if (attribute) {
        const values=[...this.innerHTML.matchAll(new RegExp(`data-${attribute}="([^"]+)"`,'g'))].map(match => new Element({[attribute]:match[1]}));
        this.groups.set(selector,values);
      } else if (selector==='input[name="payment"]') this.groups.set(selector,[this.querySelector('#payment')]);
      else this.groups.set(selector,[]);
    }
    return this.groups.get(selector);
  }
}

db.init();
const main=new Main();
let destination=null;
const app={
  db,main,params:new URLSearchParams(),user:null,
  e:value=>String(value ?? '').replaceAll('<','&lt;'),money:db.formatCurrency,date:db.formatDate,
  auth:role=>Boolean(db.getCurrentUser() && (!role || db.getCurrentUser().role===role)),
  toast(){},confirm(_message,callback){callback()},render(){},
  go(page,params){destination={page,params};}
};
function route(page,params={}) { app.params=new URLSearchParams({page,...params}); app.user=db.getCurrentUser(); destination=null; assert.equal(mountWorkspace(app),true,`${page} handled`); assert.ok(main.innerHTML,`${page} rendered`); }
function login(role) { db.logout(); db.login(`${role}@kerjainaja.demo`,'Demo1234'); }

login('client');
route('create-project');
let form=main.querySelector('#project-form');
form.values={title:'Situs demonstrasi usaha lokal',category:'Pemrograman & IT',description:'Kami memerlukan situs responsif untuk menampilkan katalog produk dan kanal kontak bisnis.',scope:'Desain dan implementasi',deliverables:'Halaman beranda, katalog, dan kontak',skills:'HTML, CSS, JavaScript',budgetType:'Harga tetap',minimumBudget:'500000',maximumBudget:'1000000',deadline:'2027-02-28',experienceLevel:'Menengah',workType:'Jarak jauh',screeningQuestions:'Portofolio relevan?'};
form.dispatch('submit');
const project=db.getCollection('projects').find(record=>record.title==='Situs demonstrasi usaha lokal');
assert.ok(project?.id); assert.equal(destination?.page,'manage-project');
console.log('PASS project publishing');

login('provider');
route('submit-proposal',{id:project.id});
form=main.querySelector('#proposal-form');
form.values={amount:'900000',delivery:'8',message:'Saya berpengalaman mengerjakan website katalog dan dapat berbagi pembaruan rutin sesuai tonggak kerja.',portfolioLink:'',answer0:'Ya, saya pernah membuat katalog online.'};
form.dispatch('submit');
const proposal=db.getCollection('proposals').find(record=>record.projectId===project.id);
assert.ok(proposal?.id); assert.equal(destination?.page,'my-proposals');
console.log('PASS proposal submission');

login('client');
route('manage-project',{id:project.id});
const accept=main.querySelectorAll('[data-accept]').find(button=>button.dataset.accept===proposal.id);
assert.ok(accept); accept.dispatch('click');
const agreement=db.getCollection('orders').find(record=>record.proposalId===proposal.id);
assert.ok(agreement?.id); assert.equal(db.getById('projects',project.id).status,'closed');
assert.equal(db.getById('proposals',proposal.id).status,'accepted');
console.log('PASS proposal acceptance and agreement');

login('provider');
route('create-service');
const steps=[
  {title:'Rancang sistem reservasi UMKM',category:'Pemrograman & IT',subcategory:'Website',shortDescription:'Halaman reservasi yang mudah digunakan untuk pelanggan dan staf.',skills:'HTML, CSS, JavaScript'},
  Object.fromEntries([0,1,2].flatMap(index=>[[`price${index}`,String([250000,450000,750000][index])],[`delivery${index}`,String(index+3)],[`revisions${index}`,String(index+1)],[`features${index}`,'Desain responsif, File sumber']])),
  {description:'Saya akan membuat halaman reservasi responsif yang memudahkan pelanggan memesan jadwal dan staf mengelola daftar masuk.',scope:'Desain formulir, validasi, dan tampilan daftar',requirements:'Logo, warna merek, daftar layanan, dan jadwal',faq:'Apakah bisa revisi? Ya.'},
  {image:''},{}
];
for (const values of steps) { form=main.querySelector('#service-form'); form.values=values; form.dispatch('submit'); }
const service=db.getCollection('services').find(record=>record.title==='Rancang sistem reservasi UMKM');
assert.equal(service?.status,'active'); assert.equal(destination?.page,'service');
assert.equal(db.getCollection('drafts').filter(record=>record.userId===app.user.id && record.type==='service').length,0);
console.log('PASS five-step service publishing');

login('client');
route('checkout',{id:'SRV001',package:'1'});
main.querySelector('#checkout-next').dispatch('click');
form=main.querySelector('#requirements-form');
form.values={title:'Situs promosi layanan',requirements:'Butuh halaman situs untuk layanan baru yang bisa dibuka dengan nyaman di ponsel.',deadline:'2027-04-30',notes:'',reference:''};
form.dispatch('submit');
main.querySelector('#payment').dispatch('change');
main.querySelector('#checkout-submit').dispatch('click');
const order=db.getCollection('orders').find(record=>record.title==='Situs promosi layanan');
assert.ok(order?.id); assert.equal(order.packageName,'Standar'); assert.equal(destination?.page,'order-success');
console.log('PASS selected-package checkout and order creation');

route('checkout',{id:'SRV001',package:'1'});
assert.match(main.innerHTML,/Pesanan sebelumnya sudah dibuat/);
console.log('PASS duplicate checkout protection');

login('provider');
route('order',{id:agreement.id});
const acceptOrder=main.querySelectorAll('[data-action]').find(button=>button.dataset.action==='Diterima');
assert.ok(acceptOrder); acceptOrder.dispatch('click');
assert.equal(db.getById('orders',agreement.id).status,'Diterima');
console.log('PASS provider order acceptance');
