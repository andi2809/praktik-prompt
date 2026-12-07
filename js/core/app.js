import * as db from './store.js';
import { mountPublic } from '../pages/public.js';
import { mountAuth } from '../pages/auth.js';
import { mountWorkspace } from '../pages/workspace.js';
import { mountAccount } from '../pages/account.js';

const qs = new URLSearchParams(location.search);
const known = new Set(['home','services','service','projects','project','provider','categories','how','about','help','privacy','terms','login','register','onboarding','forgot','client-dashboard','provider-dashboard','checkout','order-success','orders','order','provider-orders','create-project','my-projects','manage-project','my-services','create-service','edit-service','submit-proposal','my-proposals','portfolio','earnings','saved','messages','notifications','settings']);
const pathPage = location.pathname.split('/').pop().replace(/\.html$/,'');
const aliases = {'service-detail':'service','project-detail':'project','provider-profile':'provider','how-it-works':'how','forgot-password':'forgot','order-detail':'order','404':'notfound'};
if(!qs.has('page') && (known.has(pathPage)||aliases[pathPage])) qs.set('page',aliases[pathPage]||pathPage);
const page = qs.get('page') || (known.has(pathPage) ? pathPage : 'home');
const e = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const url = (p, params={}) => `index.html?${new URLSearchParams({page:p,...params})}`;
const icons={heart:'<path d="M10 16.75S3.4 12.8 3.4 8.2a3.35 3.35 0 0 1 6.6-1.15 3.35 3.35 0 0 1 6.6 1.15c0 4.6-6.6 8.55-6.6 8.55Z"/>',envelope:'<rect x="2.75" y="4.75" width="14.5" height="10.5" rx="1.5"/><path d="m3.5 6.25 6.5 4.5 6.5-4.5"/>',bell:'<path d="M10 3.25a4.4 4.4 0 0 0-4.4 4.4c0 3.6-1.6 5.1-1.6 5.1h12s-1.6-1.5-1.6-5.1A4.4 4.4 0 0 0 10 3.25Z"/><path d="M8.4 15.5a1.7 1.7 0 0 0 3.2 0"/>',menu:'<path d="M3.5 6.25h13M3.5 10h13M3.5 13.75h13"/>',chevron:'<path d="m5.75 8 4.25 4.25L14.25 8"/>',logout:'<path d="M3.5 10h9.25M9.75 6.75 13 10l-3.25 3.25"/>',close:'<path d="m5.5 5.5 9 9M14.5 5.5l-9 9"/>'};
const icon=name=>`<svg class="icon" viewBox="0 0 20 20" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${icons[name]||''}</svg>`;
const focusables=dialog=>[...dialog.querySelectorAll('a[href],button:not([disabled]),input:not([disabled]),select:not([disabled]),textarea:not([disabled]),[tabindex]:not([tabindex="-1"])')].filter(el=>el.getClientRects().length>0);
function trapTab(event,dialog){
  if(event.key!=='Tab')return;
  const items=focusables(dialog); if(!items.length){event.preventDefault();return}
  const first=items[0], last=items[items.length-1], active=document.activeElement;
  if(event.shiftKey&&(active===first||!dialog.contains(active))){event.preventDefault();last.focus()}
  else if(!event.shiftKey&&(active===last||!dialog.contains(active))){event.preventDefault();first.focus()}
}
let timer, cleanHeader=()=>{};
const app = {
  db, page, params:qs, user:null, main:document.getElementById('view'), e,
  money:db.formatCurrency, date:db.formatDate,
  url, go(p,params={}) { location.assign(url(p,params)); },
  toast(message,type='success') {
    const el=document.getElementById('toast-root'); el.innerHTML=`<div class="toast ${e(type)}">${e(message)} <button type="button" aria-label="Tutup pemberitahuan">${icon('close')}</button></div>`;
    el.querySelector('button').onclick=()=>el.replaceChildren(); clearTimeout(timer); timer=setTimeout(()=>el.replaceChildren(),4500);
  },
  confirm(message,callback) {
    const root=document.getElementById('modal-root'), opener=document.activeElement;
    root.innerHTML=`<div class="modal-backdrop"><div class="modal card" role="dialog" aria-modal="true" aria-labelledby="confirm-title" aria-describedby="confirm-desc"><h2 id="confirm-title">Konfirmasi</h2><p id="confirm-desc">${e(message)}</p><div class="modal-actions"><button class="btn btn-outline" data-cancel>Batal</button><button class="btn btn-primary" data-yes>Ya, lanjutkan</button></div></div></div>`;
    const restore=()=>{
      if(opener?.isConnected){opener.focus();return}
      const target=document.querySelector('#view h1')||document.getElementById('view');
      if(target){if(!target.hasAttribute('tabindex'))target.setAttribute('tabindex','-1');target.focus()}
    };
    const close=after=>{root.replaceChildren();document.removeEventListener('keydown',onKey);if(after)after();restore()};
    const onKey=event=>{if(event.key==='Escape'){close();return}trapTab(event,root.querySelector('.modal'))}; document.addEventListener('keydown',onKey);
    root.querySelector('[data-cancel]').onclick=()=>close();
    root.querySelector('[data-yes]').onclick=()=>close(callback);
    root.querySelector('.modal-backdrop').onclick=event=>{if(event.target.classList.contains('modal-backdrop'))close()};
    root.querySelector('[data-cancel]').focus();
  },
  auth(role=null) {
    if (!this.user) {
      try { sessionStorage.setItem('kerjainaja_intended',location.href); } catch { /* browser storage may be unavailable */ }
      const root=document.getElementById('modal-root'), opener=document.activeElement;
      root.innerHTML=`<div class="modal-backdrop"><div class="modal card" role="dialog" aria-modal="true" aria-labelledby="auth-title" aria-describedby="auth-desc"><h2 id="auth-title">Masuk untuk melanjutkan</h2><p id="auth-desc">Anda perlu masuk untuk menggunakan fitur ini. Akun demo dapat digunakan untuk mencoba seluruh alur.</p><div class="modal-actions"><a class="btn btn-primary" href="${url('login')}">Masuk</a><a class="btn btn-outline" href="${url('register')}">Daftar</a><button class="btn btn-quiet" data-close>Batal</button></div></div></div>`;
      const close=()=>{root.replaceChildren();document.removeEventListener('keydown',onKey);if(opener?.isConnected)opener.focus()};
      const onKey=event=>{if(event.key==='Escape'){close();return}trapTab(event,root.querySelector('.modal'))};document.addEventListener('keydown',onKey);
      root.querySelector('[data-close]').onclick=close; root.querySelector('.modal-backdrop').onclick=event=>{if(event.target.classList.contains('modal-backdrop'))close()};
      root.querySelector('a').focus(); return false;
    }
    if(role && this.user.role!==role){this.toast(`Fitur ini hanya tersedia untuk akun ${role==='client'?'klien':'penyedia jasa'}.`,'error');return false}
    return true;
  },
  openConversation(otherId) {
    if(!this.auth()) return;
    if(this.user.id===otherId){this.toast('Anda tidak dapat menghubungi akun sendiri.','error');return}
    let conversation=db.getCollection('conversations').find(c=>c.participants?.includes(this.user.id)&&c.participants?.includes(otherId));
    if(!conversation) conversation=db.createRecord('conversations',{participants:[this.user.id,otherId],updatedAt:new Date().toISOString()});
    this.go('messages',{id:conversation.id});
  },
  render() {
    this.user=db.getCurrentUser();
    renderHeader(this); renderFooter(this);
    if(!(mountPublic(this)||mountAuth(this)||mountWorkspace(this)||mountAccount(this))){this.main.innerHTML=`<section class="container section empty"><h1>Halaman tidak ditemukan</h1><p>Alamat yang dicari tidak tersedia.</p><a class="btn btn-primary" href="${url('home')}">Kembali ke beranda</a></section>`}
    document.title=`${document.querySelector('h1')?.textContent?.trim()||'KerjainAja'} — KerjainAja`;
  }
};

function renderHeader(a) {
  cleanHeader();
  const u=a.user, nav=u?.role==='client'?[['client-dashboard','Dashboard'],['services','Cari jasa'],['projects','Proyek'],['my-projects','Proyek saya'],['orders','Pesanan']]:u?.role==='provider'?[['provider-dashboard','Dashboard'],['projects','Cari proyek'],['services','Jasa'],['my-services','Jasa saya'],['provider-orders','Pesanan']]:[['services','Cari jasa'],['projects','Cari proyek'],['categories','Kategori'],['how','Cara kerja']];
  const unread=u?db.getCollection('notifications').filter(n=>n.userId===u.id&&!n.read).length:0;
  const notifLabel=unread?`Notifikasi, ${unread} belum dibaca`:'Notifikasi';
  const header=document.getElementById('site-header');
  header.innerHTML=`<div class="header-inner container"><a class="brand" href="${url('home')}" aria-label="KerjainAja, beranda"><span class="brand-mark" aria-hidden="true">K</span><span>Kerjain<span class="brand-accent">Aja</span></span></a><button class="menu-toggle" type="button" aria-expanded="false" aria-controls="main-nav" aria-label="Buka menu">${icon('menu')}</button><nav id="main-nav" class="main-nav" aria-label="Navigasi utama">${nav.map(([p,l])=>`<a class="${a.page===p?'active':''}" href="${url(p)}"${a.page===p?' aria-current="page"':''}>${l}</a>`).join('')}</nav><div class="header-actions">${u?`<a class="icon-link" href="${url('saved')}" title="Tersimpan" aria-label="Tersimpan">${icon('heart')}</a><a class="icon-link" href="${url('messages')}" title="Pesan" aria-label="Pesan">${icon('envelope')}</a><a class="icon-link" href="${url('notifications')}" title="Notifikasi" aria-label="${notifLabel}">${icon('bell')}${unread?'<i class="alert-dot" aria-hidden="true"></i>':''}</a><div class="user-menu"><button class="user-toggle" type="button" aria-expanded="false" aria-haspopup="true" aria-controls="user-dropdown" aria-label="Menu akun ${e(u.name?.split(' ')[0])}"><span class="avatar avatar-sm">${e(u.name?.charAt(0))}</span><span>${e(u.name?.split(' ')[0])}</span>${icon('chevron')}</button><div class="user-dropdown" id="user-dropdown" hidden><a href="${url(u.role==='provider'?'provider-dashboard':'client-dashboard')}">Dashboard</a><a href="${url('settings')}">Pengaturan</a><button type="button" id="logout-btn">${icon('logout')} Keluar</button></div></div>`:`<a class="login-link" href="${url('login')}">Masuk</a><a class="btn btn-primary btn-sm" href="${url('register')}">Daftar</a>`}</div></div>`;
  const menuToggle=header.querySelector('.menu-toggle');
  const setMenu=open=>{header.classList.toggle('menu-open',open);menuToggle.setAttribute('aria-expanded',String(open));menuToggle.setAttribute('aria-label',open?'Tutup menu':'Buka menu')};
  menuToggle.onclick=()=>setMenu(!header.classList.contains('menu-open'));
  header.querySelector('#main-nav').onclick=event=>{if(event.target.closest('a'))setMenu(false)};
  const onMenuKey=event=>{if(event.key==='Escape'&&header.classList.contains('menu-open')){setMenu(false);menuToggle.focus()}};
  document.addEventListener('keydown',onMenuKey);
  let removeUser=()=>{};
  const toggle=header.querySelector('.user-toggle');
  if(toggle){
    const menu=header.querySelector('.user-dropdown');
    const closeMenu=focus=>{if(menu.hidden)return;menu.hidden=true;toggle.setAttribute('aria-expanded','false');if(focus)toggle.focus()};
    toggle.onclick=()=>{const open=menu.hidden;menu.hidden=!open;toggle.setAttribute('aria-expanded',String(open))};
    const onDocClick=event=>{if(!menu.hidden&&!menu.contains(event.target)&&!toggle.contains(event.target))closeMenu()};
    const onKey=event=>{if(event.key==='Escape'&&(menu.contains(document.activeElement)||document.activeElement===toggle))closeMenu(true)};
    document.addEventListener('click',onDocClick); document.addEventListener('keydown',onKey);
    removeUser=()=>{document.removeEventListener('click',onDocClick);document.removeEventListener('keydown',onKey)};
  }
  cleanHeader=()=>{document.removeEventListener('keydown',onMenuKey);removeUser()};
  const logout=header.querySelector('#logout-btn');if(logout)logout.onclick=()=>a.confirm('Keluar dari akun demo ini?',()=>{db.logout();a.go('home')});
}
function renderFooter(a){
  const year=new Date().getFullYear();
  document.getElementById('site-footer').innerHTML=`<div class="container footer-grid"><div><a class="brand brand-light" href="${url('home')}"><span class="brand-mark" aria-hidden="true">K</span>KerjainAja</a><span class="badge">Demonstrasi</span><p>Ruang bagi talenta mahasiswa untuk bertemu dengan kesempatan nyata.</p><small>Platform demonstrasi. Semua profil dan transaksi adalah data fiktif.</small></div><nav aria-label="Jelajahi"><h2 class="footer-heading">Jelajahi</h2><ul class="footer-links"><li><a href="${url('services')}">Cari jasa</a></li><li><a href="${url('projects')}">Cari proyek</a></li><li><a href="${url('categories')}">Kategori</a></li><li><a href="${url('how')}">Cara kerja</a></li></ul></nav><nav aria-label="Informasi KerjainAja"><h2 class="footer-heading">KerjainAja</h2><ul class="footer-links"><li><a href="${url('about')}">Tentang kami</a></li><li><a href="${url('help')}">Pusat bantuan</a></li><li><a href="${url('privacy')}">Privasi</a></li><li><a href="${url('terms')}">Ketentuan</a></li></ul></nav><div><h2 class="footer-heading">Mulai sekarang</h2><p>Bangun portofolio dan temukan kolaborasi yang tepat.</p><a class="btn btn-light" href="${url('register')}">Buat akun</a></div></div><div class="container footer-bottom"><span>© <time datetime="${year}">${year}</time> KerjainAja</span><span>Dibuat untuk demonstrasi pembelajaran.</span></div>`;
}
try{db.init(); app.render()}catch(error){console.error(error);document.getElementById('view').innerHTML='<section class="container section empty"><h1>Data tidak dapat dimuat</h1><p>Silakan muat ulang halaman atau atur ulang data demo melalui pengaturan.</p></section>'}
window.KerjainAja=app;
