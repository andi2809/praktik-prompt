// Run: node tests/routes-smoke.js. Renders routes against a minimal DOM stub.
import assert from 'node:assert/strict';
import * as db from '../js/core/store.js';
import {mountPublic} from '../js/pages/public.js';
import {mountAuth} from '../js/pages/auth.js';
import {mountWorkspace} from '../js/pages/workspace.js';
import {mountAccount} from '../js/pages/account.js';

const memory=new Map();
globalThis.localStorage={getItem:key=>memory.get(key)??null,setItem:(key,value)=>memory.set(key,String(value)),removeItem:key=>memory.delete(key)};
globalThis.sessionStorage=globalThis.localStorage;
globalThis.location={href:'http://localhost/index.html',origin:'http://localhost',pathname:'/index.html'};
const fake=()=>({innerHTML:'',value:'',checked:false,style:{},dataset:{},addEventListener(){},setAttribute(){},querySelector(){return fake()},querySelectorAll(){return []},focus(){},scrollTo(){},getAttribute(){return null}});
globalThis.document={querySelector(){return fake()}};
globalThis.window={addEventListener(){},removeEventListener(){}};
db.resetDemoData();
const routes={guest:['home','services','service','projects','project','provider','categories','how','about','help','privacy','terms','login','register','forgot'],client:['client-dashboard','checkout','order-success','orders','order','create-project','my-projects','manage-project','saved','messages','notifications','settings'],provider:['provider-dashboard','provider-orders','order','my-services','create-service','edit-service','submit-proposal','my-proposals','portfolio','earnings','saved','messages','notifications','settings']};
const ids={service:'SRV001',project:'PRJ001',provider:'USR001',checkout:'SRV001','order-success':'ORD001',order:'ORD001','manage-project':'PRJ001','edit-service':'SRV001','submit-proposal':'PRJ002'};
let count=0;
for(const [role,pages] of Object.entries(routes)){
  db.logout();if(role!=='guest')db.login(`${role}@kerjainaja.demo`,'Demo1234');
  for(const page of pages){
    const main=fake(),params=new URLSearchParams({page,...(ids[page]?{id:ids[page]}:{})});
    const app={main,params,user:db.getCurrentUser(),db,e:value=>String(value??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c])),money:db.formatCurrency,date:db.formatDate,go(){},toast(){},confirm(){},auth(){return Boolean(this.user)},render(){},openConversation(){}};
    try{assert([mountPublic,mountAuth,mountWorkspace,mountAccount].some(mount=>mount(app)),`${page} not mounted`);assert(main.innerHTML.length>0,`${page} empty`);count++}catch(error){throw new Error(`${role}/${page}: ${error.message}`,{cause:error})}
  }
}
db.resetDemoData();
console.log(`PASS: ${count} public, client, and provider route renders`);
