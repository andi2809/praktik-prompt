// Run: node tests/data-smoke.js
import assert from 'node:assert/strict';
import * as db from '../js/core/store.js';

const values = new Map();
globalThis.localStorage = {
  getItem:key=>values.get(key) ?? null,
  setItem:(key,val)=>values.set(key,String(val)),
  removeItem:key=>values.delete(key)
};
globalThis.sessionStorage = {
  getItem:key=>values.get('session:'+key) ?? null,
  setItem:(key,val)=>values.set('session:'+key,String(val)),
  removeItem:key=>values.delete('session:'+key)
};

db.resetDemoData();
assert.equal(db.getCollection('services').length,48);
assert.equal(db.getCollection('projects').length,15);
assert.equal(db.getCollection('reviews').length,25);
assert.equal(db.getCollection('messages').length,30);
assert.equal(db.formatCurrency(150000),'Rp150.000');
assert.deepEqual(db.calculateRating('SRV001'),{average:4,count:1});

const client=db.login('client@kerjainaja.demo','Demo1234',false);
assert.equal(client.role,'client');
assert.equal(db.getCurrentUser().id,client.id);
assert.equal(db.canPerformAction('create-service'),false);
assert.equal(db.canPerformAction('order',db.getById('services','SRV001')),true);
assert.equal(db.transitionOrderStatus('ORD001','Dibatalkan',client.id).status,'Dibatalkan');
assert.throws(()=>db.transitionOrderStatus('ORD001','Diterima',client.id));
db.logout();
assert.equal(db.getCurrentUser(),null);

const provider=db.login('provider@kerjainaja.demo','Demo1234');
assert.equal(db.canPerformAction('order',db.getById('services','SRV001')),false);
assert.throws(()=>db.transitionOrderStatus('ORD002','Dalam Pengerjaan',provider.id));
db.logout();
const secondProvider=db.login('talenta2@kerjainaja.demo','Demo1234');
assert.equal(db.transitionOrderStatus('ORD002','Dalam Pengerjaan',secondProvider.id).status,'Dalam Pengerjaan');
assert.throws(()=>db.transitionOrderStatus('ORD002','Selesai',secondProvider.id));
db.logout();

const newUser=db.register({name:'Pengguna Baru',email:'baru@contoh.test',role:'provider',password:'DemoBaru123'});
assert.equal(newUser.onboardingComplete,false);
assert.equal(db.getCurrentUser().id,newUser.id);
assert.equal(db.getById('users',newUser.id).password,undefined);
db.logout();
assert.equal(db.login('baru@contoh.test','DemoBaru123').id,newUser.id);
assert.throws(()=>db.register({name:'Duplikat',email:'baru@contoh.test',role:'client',password:'DemoBaru123'}));
db.resetDemoData();
assert.equal(db.getCollection('users').length,18);
console.log('PASS: data seed, auth, permissions, currency, rating, transitions, persistence, reset');
