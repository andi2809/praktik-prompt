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
let timer;
const app = {
  db, page, params:qs, user:null, main:document.getElementById('view'), e,
  money:db.formatCurrency, date:db.formatDate,
  url, go(p,params={}) { location.assign(url(p,params)); },
  toast(message,type='success') {
    const el=document.getElementById('toast-root'); el.innerHTML=`<div class="toast ${e(type)}">${e(message)} <button type="button" aria-label="Tutup pemberitahuan">×</button></div>`;
    el.querySelector('button').onclick=()=>el.replaceChildren(); clearTimeout(timer); timer=setTimeout(()=>el.replaceChildren(),4500);
  },
  confirm(message,callback) {
    const root=document.getElementById('modal-root');
    root.innerHTML=`<div class="modal-backdrop"><div class="modal card" role="dialog" aria-modal="true" aria-labelledby="confirm-title"><h2 id="confirm-title">Konfirmasi</h2><p>${e(message)}</p><div class="actions"><button class="btn btn-outline" data-cancel>Batal</button><button class="btn btn-primary" data-yes>Ya, lanjutkan</button></div></div></div>`;
    const close=()=>{root.replaceChildren();document.removeEventListener('keydown',onKey)};
    const onKey=event=>{if(event.key==='Escape')close()}; document.addEventListener('keydown',onKey);
    root.querySelector('[data-cancel]').onclick=close;
    root.querySelector('[data-yes]').onclick=()=>{close(); callback();};
    root.querySelector('.modal-backdrop').onclick=event=>{if(event.target.classList.contains('modal-backdrop'))close()};
    root.querySelector('[data-cancel]').focus();
  },
  auth(role=null) {
    if (!this.user) {
      try { sessionStorage.setItem('kerjainaja_intended',location.href); } catch { /* browser storage may be unavailable */ }
      const root=document.getElementById('modal-root');
      root.innerHTML=`<div class="modal-backdrop"><div class="modal card" role="dialog" aria-modal="true" aria-labelledby="auth-title"><h2 id="auth-title">Masuk untuk melanjutkan</h2><p>Anda perlu masuk untuk menggunakan fitur ini. Akun demo dapat digunakan untuk mencoba seluruh alur.</p><div class="actions"><a class="btn btn-primary" href="${url('login')}">Masuk</a><a class="btn btn-outline" href="${url('register')}">Daftar</a><button class="btn btn-quiet" data-close>Batal</button></div></div></div>`;
      const close=()=>{root.replaceChildren();document.removeEventListener('keydown',onKey)};
      const onKey=event=>{if(event.key==='Escape')close()};document.addEventListener('keydown',onKey);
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
  const u=a.user, nav=u?.role==='client'?[['client-dashboard','Dashboard'],['services','Cari jasa'],['projects','Proyek'],['my-projects','Proyek saya'],['orders','Pesanan']]:u?.role==='provider'?[['provider-dashboard','Dashboard'],['projects','Cari proyek'],['services','Jasa'],['my-services','Jasa saya'],['provider-orders','Pesanan']]:[['services','Cari jasa'],['projects','Cari proyek'],['categories','Kategori'],['how','Cara kerja']];
  document.getElementById('site-header').innerHTML=`<div class="header-inner container"><a class="brand" href="${url('home')}" aria-label="KerjainAja, beranda"><span class="brand-mark">K<span>✳</span></span><span>Kerjain<span class="brand-accent">Aja</span></span></a><button class="menu-toggle" aria-expanded="false" aria-controls="main-nav" aria-label="Buka menu">☰</button><nav id="main-nav" class="main-nav" aria-label="Navigasi utama">${nav.map(([p,l])=>`<a class="${a.page===p?'active':''}" href="${url(p)}">${l}</a>`).join('')}</nav><div class="header-actions">${u?`<a class="icon-link" href="${url('saved')}" title="Tersimpan" aria-label="Tersimpan">♡</a><a class="icon-link" href="${url('messages')}" title="Pesan" aria-label="Pesan">✉</a><a class="icon-link" href="${url('notifications')}" title="Notifikasi" aria-label="Notifikasi">♧${db.getCollection('notifications').filter(n=>n.userId===u.id&&!n.read).length?'<i class="alert-dot"></i>':''}</a><div class="user-menu"><button class="user-toggle" aria-expanded="false"><span class="avatar avatar-sm">${e(u.name?.charAt(0))}</span><span>${e(u.name?.split(' ')[0])}</span><span aria-hidden="true">⌄</span></button><div class="user-dropdown" hidden><a href="${url(u.role==='provider'?'provider-dashboard':'client-dashboard')}">Dashboard</a><a href="${url('settings')}">Pengaturan</a><button type="button" id="logout-btn">Keluar</button></div></div>`:`<a class="login-link" href="${url('login')}">Masuk</a><a class="btn btn-primary btn-sm" href="${url('register')}">Daftar</a>`}</div></div>`;
  const header=document.getElementById('site-header');
  header.querySelector('.menu-toggle').onclick=event=>{const open=header.classList.toggle('menu-open');event.currentTarget.setAttribute('aria-expanded',String(open))};
  const toggle=header.querySelector('.user-toggle'); if(toggle) toggle.onclick=()=>{const menu=header.querySelector('.user-dropdown');menu.hidden=!menu.hidden;toggle.setAttribute('aria-expanded',String(!menu.hidden))};
  const logout=header.querySelector('#logout-btn');if(logout)logout.onclick=()=>a.confirm('Keluar dari akun demo ini?',()=>{db.logout();a.go('home')});
}
function renderFooter(a){document.getElementById('site-footer').innerHTML=`<div class="container footer-grid"><div><a class="brand brand-light" href="${url('home')}"><span class="brand-mark">K<span>✳</span></span>KerjainAja</a><p>Ruang bagi talenta mahasiswa untuk bertemu dengan kesempatan nyata.</p><small>Platform demonstrasi. Semua profil dan transaksi adalah data fiktif.</small></div><div><h3>Jelajahi</h3><a href="${url('services')}">Cari jasa</a><a href="${url('projects')}">Cari proyek</a><a href="${url('categories')}">Kategori</a><a href="${url('how')}">Cara kerja</a></div><div><h3>KerjainAja</h3><a href="${url('about')}">Tentang kami</a><a href="${url('help')}">Pusat bantuan</a><a href="${url('privacy')}">Privasi</a><a href="${url('terms')}">Ketentuan</a></div><div><h3>Mulai sekarang</h3><p>Bangun portofolio dan temukan kolaborasi yang tepat.</p><a class="btn btn-light" href="${url('register')}">Buat akun</a></div></div><div class="container footer-bottom"><span>© ${new Date().getFullYear()} KerjainAja</span><span>Dibuat untuk demonstrasi pembelajaran.</span></div>`}

try{db.init(); app.render()}catch(error){console.error(error);document.getElementById('view').innerHTML='<section class="container section empty"><h1>Data tidak dapat dimuat</h1><p>Silakan muat ulang halaman atau atur ulang data demo melalui pengaturan.</p></section>'}
window.KerjainAja=app;
