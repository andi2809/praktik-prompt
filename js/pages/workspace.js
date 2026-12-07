const $ = (app, value) => app.e(value == null ? '' : String(value));
const url = (page, params = {}) => `?${new URLSearchParams({ page, ...params })}`;
const nameOf = (app, id) => app.db.getById('users', id)?.name || 'Pengguna';
const format = (app, amount) => app.money(Number(amount) || 0);
const today = () => new Date().toISOString();
const raw = (form, key) => String(new FormData(form).get(key) || '').trim();
const list = value => String(value || '').split(',').map(x => x.trim()).filter(Boolean);
const own = (app, role) => {
  if (app.user?.role === role) return true;
  app.auth(role);
  app.main.innerHTML = `<section class="container section empty card"><h1>${app.user ? 'Akses tidak sesuai peran' : 'Masuk untuk melanjutkan'}</h1><p>${app.user ? 'Halaman ini khusus untuk akun ' + (role === 'client' ? 'klien.' : 'penyedia jasa.') : 'Masuk atau daftar untuk membuka ruang kerja ini.'}</p><a class="btn btn-primary" href="${url(app.user ? app.user.role === 'client' ? 'client-dashboard' : 'provider-dashboard' : 'login')}">${app.user ? 'Buka dashboard' : 'Masuk'}</a></section>`;
  return false;
};
const badgeTone = {'Selesai':'success','Diterima':'success','Aktif':'success','Disetujui':'success','Menunggu Konfirmasi':'warning','Menunggu Review':'warning','Revisi Diminta':'warning','Menunggu':'warning','Ditolak':'error','Dibatalkan':'error','Ditutup':'error','Dalam Pengerjaan':'info','Dikirim':'info','Terbuka':'info','Baru':'info'};
const badgeLabel = {open:'Terbuka',closed:'Ditutup',active:'Aktif',paused:'Dijeda',archived:'Diarsipkan',pending:'Menunggu',accepted:'Disetujui',rejected:'Ditolak'};
const badge = (app, value) => { const key = String(value == null ? '' : value); const text = badgeLabel[key] || key; const tone = badgeTone[text]; return `<span class="badge${tone ? ` badge-${tone}` : ''}">${$(app,text)}</span>`; };
const tnum = value => `<span style="font-variant-numeric:tabular-nums">${value}</span>`;
const arrowRight = `<svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" style="flex:none"><path d="M3 8h9M8.5 4.5 12 8l-3.5 3.5"/></svg>`;
const heading = (title, intro = '', action = '') => `<div class="page-head"><div><p class="eyebrow">Ruang kerja</p><h1>${title}</h1>${intro ? `<p class="muted">${intro}</p>` : ''}</div>${action}</div>`;
const empty = (title, description, link, label) => `<div class="empty card"><h2>${title}</h2><p class="muted">${description}</p>${link ? `<a class="btn btn-primary" href="${link}">${label}</a>` : ''}</div>`;
const field = (label, name, value = '', type = 'text', extra = '') => { const hints = type === 'number' ? ' inputmode="numeric"' : type === 'url' ? ' autocomplete="url" inputmode="url"' : ''; return `<label class="form-field"><span>${label}</span><input name="${name}" type="${type}" value="${value}" ${extra}${hints}></label>`; };
const area = (label, name, value = '', extra = '') => `<label class="form-field"><span>${label}</span><textarea name="${name}" rows="5" ${extra}>${value}</textarea></label>`;
const choice = (label, name, options, selected = '') => `<label class="form-field"><span>${label}</span><select name="${name}">${options.map(v => { const [key, text] = Array.isArray(v) ? v : [v, v]; return `<option value="${key}" ${String(key) === String(selected) ? 'selected' : ''}>${text}</option>`; }).join('')}</select></label>`;

function bindNav(app) {
  app.main.querySelectorAll('[data-go]').forEach(el => el.addEventListener('click', () => app.go(el.dataset.go, el.dataset.id ? { id: el.dataset.id } : {})));
}

function mountDashboard(app, role) {
  if (!own(app, role)) return true;
  const user = app.user, isClient = role === 'client';
  const orders = app.db.getCollection('orders').filter(o => isClient ? o.clientId === user.id : o.providerId === user.id);
  const projects = app.db.getCollection('projects').filter(p => p.clientId === user.id);
  const services = app.db.getCollection('services').filter(s => s.providerId === user.id);
  const proposals = app.db.getCollection('proposals');
  const active = orders.filter(o => !['Selesai', 'Ditolak', 'Dibatalkan'].includes(o.status));
  const completed = orders.filter(o => o.status === 'Selesai');
  const metrics = isClient ? [
    ['Pesanan aktif', active.length], ['Menunggu konfirmasi', orders.filter(o => o.status === 'Menunggu Konfirmasi').length],
    ['Pesanan selesai', completed.length], ['Total belanja simulasi', format(app, completed.reduce((n,o) => n + Number(o.price || 0), 0))]
  ] : [
    ['Jasa aktif', services.filter(s => s.status === 'active').length], ['Pesanan masuk', orders.filter(o => o.status === 'Menunggu Konfirmasi').length],
    ['Sedang dikerjakan', orders.filter(o => ['Diterima','Dalam Pengerjaan','Revisi Diminta'].includes(o.status)).length],
    ['Pendapatan simulasi', format(app, completed.reduce((n,o) => n + Number(o.price || 0), 0))]
  ];
  const links = isClient ? [['Pesanan saya','orders'],['Proyek saya','my-projects'],['Terbitkan proyek','create-project'],['Jasa tersimpan','saved'],['Pesan','messages']] : [['Pesanan masuk','provider-orders'],['Jasa saya','my-services'],['Buat jasa','create-service'],['Proposal saya','my-proposals'],['Pendapatan','earnings'],['Portofolio','portfolio']];
  const action = isClient ? `<a class="btn btn-primary" href="${url('services')}">Cari talenta</a>` : `<a class="btn btn-primary" href="${url('create-service')}">Buat jasa</a>`;
  app.main.innerHTML = `<div class="container section dashboard">${heading(`Halo, ${$(app, user.name.split(' ')[0])}`, isClient ? 'Kelola pesanan dan temukan talenta untuk proyekmu.' : 'Pantau jasa, proposal, dan pekerjaanmu.', action)}
    <div class="metric-grid">${metrics.map(([label,value]) => `<div class="card metric"><span class="muted">${label}</span><strong style="font-variant-numeric:tabular-nums">${value}</strong></div>`).join('')}</div>
    <div class="dashboard-layout"><aside class="card sidebar"><h2>Akses cepat</h2>${links.map(([label,page]) => `<a class="side-link" href="${url(page)}" style="display:flex;align-items:center;justify-content:space-between;gap:8px">${label}${arrowRight}</a>`).join('')}</aside>
    <div class="dashboard-main"><section class="card"><div class="section-head"><h2>Pesanan terbaru</h2><a href="${url(isClient ? 'orders' : 'provider-orders')}">Lihat semua</a></div>${orders.length ? orders.slice().sort((a,b) => (b.createdAt || '').localeCompare(a.createdAt || '')).slice(0,4).map(o => orderRow(app,o)).join('') : empty('Belum ada pesanan','Mulai dari marketplace untuk membuat pesanan pertamamu.',url(isClient ? 'services' : 'projects'),isClient ? 'Jelajahi jasa' : 'Cari proyek')}</section>
    <section class="card"><div class="section-head"><h2>${isClient ? 'Proyek dan proposal' : 'Peluang baru'}</h2><a href="${url(isClient ? 'my-projects' : 'projects')}">Lihat semua</a></div>${isClient ? `<p>${tnum(projects.length)} proyek diterbitkan · ${tnum(proposals.filter(p => projects.some(x => x.id === p.projectId)).length)} proposal diterima</p>${projects.slice(0,3).map(p => `<div class="list-row"><div><strong>${$(app,p.title)}</strong><p class="muted">${badge(app,p.status)} · ${tnum(proposals.filter(q => q.projectId === p.id).length)} proposal</p></div><a href="${url('manage-project',{id:p.id})}">Kelola</a></div>`).join('')}` : app.db.getCollection('projects').filter(p => p.status === 'open').slice(0,3).map(p => `<div class="list-row"><div><strong>${$(app,p.title)}</strong><p class="muted">${tnum(format(app,p.budget || p.maximumBudget))}</p></div><a href="${url('project',{id:p.id})}">Lihat</a></div>`).join('')}</section></div></div></div>`;
  return true;
}

function orderRow(app, o) {
  const peer = nameOf(app, app.user?.role === 'client' ? o.providerId : o.clientId);
  return `<div class="list-row"><div style="min-width:0"><strong>${$(app,o.title || app.db.getById('services',o.serviceId)?.title || 'Pekerjaan proyek')}</strong><p class="muted">${tnum($(app,o.id))} · ${$(app,peer)} · ${tnum(format(app,o.price))}</p></div><div style="display:flex;align-items:center;gap:12px;flex:none;flex-wrap:wrap;justify-content:flex-end">${badge(app,o.status)}<a href="${url('order',{id:o.id})}">Detail</a></div></div>`;
}

function mountOrders(app, providerOnly = false) {
  const role = providerOnly ? 'provider' : 'client';
  if (!own(app,role)) return true;
  const filter = app.params.get('status') || '';
  const records = app.db.getCollection('orders').filter(o => o[providerOnly ? 'providerId' : 'clientId'] === app.user.id);
  const results = filter ? records.filter(o => o.status === filter) : records;
  app.main.innerHTML = `<div class="container section">${heading(providerOnly ? 'Pesanan masuk' : 'Pesanan saya','Semua status diperbarui dari aktivitas di akun demo.')}<div class="tabs" role="navigation" aria-label="Filter status pesanan"><a class="${!filter ? 'active' : ''}" href="${url(providerOnly ? 'provider-orders' : 'orders')}"${!filter ? ' aria-current="page"' : ''}>Semua (${records.length})</a>${['Menunggu Konfirmasi','Dalam Pengerjaan','Menunggu Review','Selesai'].map(s => `<a class="${filter === s ? 'active' : ''}" href="${url(providerOnly ? 'provider-orders' : 'orders',{status:s})}"${filter === s ? ' aria-current="page"' : ''}>${s}</a>`).join('')}</div><div class="card">${results.length ? results.slice().reverse().map(o => orderRow(app,o)).join('') : empty('Belum ada pesanan pada status ini','Pesanan akan muncul setelah ada transaksi simulasi.',url(providerOnly ? 'projects' : 'services'),'Jelajahi marketplace')}</div></div>`;
  return true;
}

function mountCheckout(app) {
  if (!own(app,'client')) return true;
  const service = app.db.getById('services',app.params.get('id'));
  if (!service || service.status !== 'active') { app.main.innerHTML = `<div class="container section">${heading('Checkout simulasi')}${empty('Jasa tidak tersedia','Pilih jasa lain yang masih aktif.',url('services'),'Jelajahi jasa')}</div>`; return true; }
  if (service.providerId === app.user.id) { app.main.innerHTML = `<div class="container section">${heading('Checkout simulasi')}<div class="empty">Tidak dapat memesan jasa sendiri.</div></div>`; return true; }
  const key = `kerjainaja_checkout_${app.user.id}_${service.id}`;
  let state = {};
  try { state = JSON.parse(sessionStorage.getItem(key) || '{}'); } catch (_) { state = {}; }
  if (app.params.get('new') === '1') { state = {}; try { sessionStorage.removeItem(key); } catch (_) {} }
  const packages = service.packages?.length ? service.packages : [{name:'Basic',price:service.price,delivery:service.delivery || 3,revisions:1,features:['Pengerjaan sesuai deskripsi']}];
  const requestedPackage = app.params.get('package');
  state.packageName = state.packageName || (requestedPackage != null && /^\d+$/.test(requestedPackage) ? packages[Number(requestedPackage)]?.name : requestedPackage) || packages[0].name;
  let chosen = packages.find(p => p.name === state.packageName) || packages[0];
  state.packageName = chosen.name;
  let step = Math.max(1, Math.min(3,Number(state.step || 1)));
  if (state.orderId) { app.main.innerHTML = `<div class="container section">${heading('Checkout simulasi')}${empty('Pesanan sebelumnya sudah dibuat','Buka pesanan yang ada atau mulai pesanan baru untuk jasa ini.',url('order',{id:state.orderId}),'Lihat pesanan')}<a class="btn btn-outline" href="${url('checkout',{id:service.id,new:'1'})}">Buat pesanan baru</a></div>`; return true; }
  const save = () => { try { sessionStorage.setItem(key,JSON.stringify(state)); } catch (_) { app.toast('Penyimpanan sementara browser tidak tersedia.','error'); } };
  function paint() {
    chosen = packages.find(p => p.name === state.packageName) || packages[0];
    app.main.innerHTML = `<div class="container section"><a href="${url('service',{id:service.id})}">← Kembali ke jasa</a>${heading('Checkout simulasi','Tidak ada pembayaran sungguhan atau data keuangan yang diminta.')}<div class="steps"><span class="${step===1?'active':''}">1. Paket</span><span class="${step===2?'active':''}">2. Kebutuhan</span><span class="${step===3?'active':''}">3. Konfirmasi</span></div>
      <div class="detail-layout"><div class="card"><h2>${step === 1 ? 'Pilih paket' : step === 2 ? 'Ceritakan kebutuhanmu' : 'Konfirmasi pesanan'}</h2>
      ${step === 1 ? `<p>Jasa: <strong>${$(app,service.title)}</strong></p><p class="muted">Penyedia: ${$(app,nameOf(app,service.providerId))}</p><div class="package-grid">${packages.map(p => `<label class="card package-choice"><input type="radio" name="package" value="${$(app,p.name)}" ${chosen.name === p.name ? 'checked' : ''}><strong>${$(app,p.name)}</strong><span>${format(app,p.price)}</span><small>${$(app,p.delivery)} hari · ${$(app,p.revisions)} revisi</small><small>${$(app,(p.features || []).join(', '))}</small></label>`).join('')}</div><button class="btn btn-primary" id="checkout-next">Lanjut ke kebutuhan</button>` : ''}
      ${step === 2 ? `<form id="requirements-form" class="form-grid">${field('Judul proyek *','title',$(app,state.title || ''),'text','required minlength="5" maxlength="120"')}${area('Deskripsi kebutuhan *','requirements',$(app,state.requirements || ''),'required minlength="20"')}${field('Tenggat yang diinginkan *','deadline',$(app,state.deadline || ''),'date','required')}${area('Catatan tambahan','notes',$(app,state.notes || ''))}${field('Tautan referensi','reference',$(app,state.reference || ''),'url','placeholder="https://..."')}${field('Lampiran opsional (hanya nama dan ukuran tersimpan sementara)','attachment','','file','accept="image/*,.pdf,.doc,.docx"')}<div class="form-actions"><button class="btn btn-outline" type="button" id="checkout-back">Kembali</button><button class="btn btn-primary" type="submit">Lanjut ke konfirmasi</button></div></form>` : ''}
      ${step === 3 ? `<p><strong>${$(app,state.title)}</strong></p><p>${$(app,state.requirements)}</p><p class="muted">Tenggat: ${$(app,state.deadline)}${state.attachment ? ` · Lampiran lokal: ${$(app,state.attachment)}` : ''}</p><fieldset class="form-field"><legend>Metode pembayaran demo</legend>${['Transfer Bank','E-Wallet','Virtual Account'].map(v => `<label><input type="radio" name="payment" value="${v}" ${state.payment === v ? 'checked' : ''}> ${v}</label>`).join('')}</fieldset><label class="check-row"><input id="checkout-consent" type="checkbox"> Saya memahami ini hanya simulasi tanpa transaksi uang.</label><div class="form-actions"><button class="btn btn-outline" id="checkout-back">Kembali</button><button class="btn btn-primary" id="checkout-submit">Buat Pesanan Simulasi</button></div>` : ''}</div><aside class="card sidebar"><h3>Ringkasan</h3><strong>${$(app,service.title)}</strong><p>Paket ${$(app,chosen.name)}</p><div class="list-row"><span>Harga jasa</span><strong>${format(app,chosen.price)}</strong></div><div class="list-row"><span>Biaya platform demo</span><strong>${format(app,0)}</strong></div><div class="list-row"><strong>Total simulasi</strong><strong>${format(app,chosen.price)}</strong></div><p class="muted">Estimasi ${$(app,chosen.delivery)} hari · ${$(app,chosen.revisions)} revisi</p></aside></div></div>`;
    app.main.querySelectorAll('input[name="package"]').forEach(x => x.addEventListener('change', () => { state.packageName = x.value; save(); paint(); }));
    app.main.querySelector('#checkout-next')?.addEventListener('click',() => { step = 2; state.step = step; save(); paint(); });
    app.main.querySelector('#checkout-back')?.addEventListener('click',() => { step -= 1; state.step = step; save(); paint(); });
    app.main.querySelector('#requirements-form')?.addEventListener('submit',event => {
      event.preventDefault(); const form = event.currentTarget;
      if (!form.reportValidity()) return;
      const deadline = raw(form,'deadline');
      if (new Date(`${deadline}T23:59:59`) < new Date()) { app.toast('Tenggat harus hari ini atau setelahnya.','error'); return; }
      const file = form.elements.attachment.files?.[0];
      if (file && (file.size > 5_000_000 || !(/^(image\/|application\/pdf$|application\/vnd.openxmlformats-officedocument.wordprocessingml.document$|application\/msword$)/.test(file.type)))) { app.toast('Lampiran maksimal 5 MB dan harus gambar, PDF, atau dokumen Word.','error'); return; }
      Object.assign(state,{title:raw(form,'title'),requirements:raw(form,'requirements'),deadline,notes:raw(form,'notes'),reference:raw(form,'reference'),attachment:file ? `${file.name} (${Math.ceil(file.size/1024)} KB)` : '',step:3}); step = 3; save(); paint();
    });
    app.main.querySelectorAll('input[name="payment"]').forEach(x => x.addEventListener('change',() => { state.payment = x.value; save(); }));
    app.main.querySelector('#checkout-submit')?.addEventListener('click',event => {
      if (!state.payment || !app.main.querySelector('#checkout-consent').checked) { app.toast('Pilih metode demo dan setujui konfirmasi.','error'); return; }
      if (state.orderId) { app.go('order-success',{id:state.orderId}); return; }
      if (!state.title || !state.requirements || !state.deadline) { step = 2; state.step=2; paint(); return; }
      event.currentTarget.disabled = true;
      try {
        const order = app.db.createRecord('orders',{clientId:app.user.id,providerId:service.providerId,serviceId:service.id,title:state.title,packageName:chosen.name,packageSnapshot:structuredClone(chosen),price:Number(chosen.price),fee:0,total:Number(chosen.price),status:'Menunggu Konfirmasi',requirements:state.requirements,notes:state.notes,deadline:state.deadline,paymentMethod:state.payment,paymentSimulationStatus:'Simulasi',createdAt:today(),history:[{status:'Menunggu Konfirmasi',at:today(),text:'Pesanan dibuat oleh klien'}],deliverables:[],revisions:[],progress:0});
        state.orderId = order.id; save(); app.db.createNotification(service.providerId,`Pesanan baru ${order.id} untuk ${service.title}`,url('order',{id:order.id})); app.go('order-success',{id:order.id});
      } catch (error) { event.currentTarget.disabled = false; app.toast(error.message || 'Gagal membuat pesanan.','error'); }
    });
  }
  paint(); return true;
}

function mountOrderSuccess(app) {
  if (!app.auth()) { app.main.innerHTML = `<div class="container section">${heading('Pesanan simulasi dibuat')}${empty('Masuk untuk melihat pesanan','Detail pesanan hanya tersedia untuk pihak yang terlibat.',url('login'),'Masuk')}</div>`; return true; }
  const order = app.db.getById('orders',app.params.get('id'));
  if (!order || ![order.clientId,order.providerId].includes(app.user.id)) { app.main.innerHTML = `<div class="container section">${heading('Pesanan simulasi dibuat')}${empty('Pesanan tidak ditemukan','Periksa daftar pesanan milik akun ini.',url(app.user.role === 'client' ? 'orders' : 'provider-orders'),'Lihat pesanan')}</div>`; return true; }
  app.main.innerHTML = `<div class="container section success-page"><div class="card"><span class="success-mark">✓</span><h1>Pesanan simulasi dibuat</h1><p>Nomor pesanan <strong>${$(app,order.id)}</strong></p><p>${$(app,order.title)} · ${format(app,order.price)} · ${badge(app,order.status)}</p><p class="muted">Penyedia akan melihat notifikasi pesanan ini. Tidak ada transaksi pembayaran sungguhan.</p><div class="form-actions"><a class="btn btn-primary" href="${url('order',{id:order.id})}">Lihat pesanan</a><a class="btn btn-outline" href="${url('messages',{user:order.providerId,order:order.id})}">Hubungi penyedia</a><a href="${url('services')}">Kembali ke marketplace</a></div></div></div>`;
  return true;
}

function mountOrderDetail(app) {
  if (!app.auth()) { app.main.innerHTML = `<div class="container section">${heading('Pesanan')}${empty('Masuk untuk melihat pesanan','Detail pesanan hanya tersedia untuk pihak yang terlibat.',url('login'),'Masuk')}</div>`; return true; }
  const order = app.db.getById('orders',app.params.get('id'));
  if (!order || ![order.clientId,order.providerId].includes(app.user.id)) { app.main.innerHTML = `<div class="container section">${heading('Pesanan')}${empty('Pesanan tidak ditemukan atau tidak dapat diakses','Hanya pihak yang terlibat dapat membuka detail pesanan.',url(app.user.role === 'client' ? 'orders' : 'provider-orders'),'Daftar pesanan')}</div>`; return true; }
  const client = app.user.id === order.clientId, peerId = client ? order.providerId : order.clientId;
  const actions = client ? {
    'Menunggu Konfirmasi':[['Batalkan pesanan','Dibatalkan','danger']],
    'Menunggu Review':[['Terima hasil','Selesai','primary'],['Minta revisi','Revisi Diminta','outline']],
    'Selesai': app.db.getCollection('reviews').some(r => r.orderId === order.id) ? [] : [['Berikan ulasan','review','primary']]
  } : {
    'Menunggu Konfirmasi':[['Terima pesanan','Diterima','primary'],['Tolak pesanan','Ditolak','danger']],
    'Diterima':[['Mulai pengerjaan','Dalam Pengerjaan','primary']],
    'Dalam Pengerjaan':[['Perbarui progres','progress','outline'],['Kirim hasil pekerjaan','Menunggu Review','primary']],
    'Revisi Diminta':[['Mulai revisi','Dalam Pengerjaan','primary']]
  };
  const progress = Math.max(0, Math.min(100, Number(order.progress) || 0));
  const actionWeight = {primary:0,outline:1,danger:2};
  const nextActions = (actions[order.status] || []).slice().sort((a,b) => (actionWeight[a[2]] ?? 3) - (actionWeight[b[2]] ?? 3));
  app.main.innerHTML = `<div class="container section"><a href="${url(client ? 'orders' : 'provider-orders')}">← Kembali ke pesanan</a>${heading(`Pesanan ${$(app,order.id)}`,`${$(app,order.title || 'Proyek freelance')} · dibuat ${app.date(order.createdAt)}`)}<div class="detail-layout"><div class="main-stack"><section class="card"><div class="section-head"><h2>Status pekerjaan</h2>${badge(app,order.status)}</div><div class="progress-track" role="progressbar" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${progress}" aria-label="Progres pekerjaan"><span style="width:${progress}%"></span></div><p class="muted">Progres ${tnum(`${progress}%`)}</p><div class="status-actions">${nextActions.map(([label,target,style]) => `<button class="btn btn-${style}" data-action="${target}">${label}</button>`).join('')}<a class="btn btn-outline" href="${url('messages',{user:peerId,order:order.id})}">Hubungi ${client ? 'penyedia' : 'klien'}</a></div></section>
    <section class="card"><h2>Kebutuhan proyek</h2><p>${$(app,order.requirements || 'Tidak ada catatan khusus.')}</p>${order.deadline ? `<p class="muted">Tenggat: ${app.date(order.deadline)}</p>` : ''}</section>
    <section class="card"><h2>Hasil & revisi</h2>${(order.deliverables || []).length ? order.deliverables.map(d => `<div class="list-row"><div><strong>Hasil pekerjaan</strong><p>${$(app,d.text || d.description || d.note || d.name || '')}</p><small class="muted">${app.date(d.at || d.createdAt)}</small></div></div>`).join('') : '<p class="muted">Belum ada hasil dikirim.</p>'}${(order.revisions || []).map(r => `<div class="list-row"><div><strong>Permintaan revisi</strong><p>${$(app,r.text || r.description || r.note || '')}</p></div></div>`).join('')}</section>
    <section class="card"><h2>Riwayat aktivitas</h2><ol class="timeline">${(order.history || order.activityTimeline || []).slice().reverse().map(h => `<li>${h.status ? badge(app,h.status) : `<strong>${$(app,h.text || '')}</strong>`}<p class="muted">${tnum(app.date(h.at || h.createdAt))} ${h.text && h.status ? `· ${$(app,h.text)}` : ''}</p></li>`).join('')}</ol></section></div>
    <aside class="card sidebar"><h3>Ringkasan transaksi demo</h3><p>${order.serviceId ? `Jasa: ${$(app,app.db.getById('services',order.serviceId)?.title || order.title)}` : `Proyek: ${$(app,app.db.getById('projects',order.projectId)?.title || order.title)}`}</p><p>Paket: ${$(app,order.packageName || 'Kesepakatan proyek')}</p><div class="list-row"><span>Klien</span><strong>${$(app,nameOf(app,order.clientId))}</strong></div><div class="list-row"><span>Penyedia</span><strong>${$(app,nameOf(app,order.providerId))}</strong></div><div class="list-row"><span>Total</span><strong>${tnum(format(app,order.price))}</strong></div><small class="muted">Seluruh pembayaran dan pendapatan bersifat simulasi.</small></aside></div></div>`;
  app.main.querySelectorAll('[data-action]').forEach(button => button.addEventListener('click',() => handleOrderAction(app,order,button.dataset.action,client)));
  return true;
}

function orderInput(app,title,fields,submit) {
  const root=document.getElementById('modal-root');
  const opener=document.activeElement;
  let closed=false;
  const detach=()=>document.removeEventListener('keydown',onKey);
  function close() {
    if (closed) return;
    closed=true; detach(); root.replaceChildren();
    if (opener && opener.isConnected && typeof opener.focus==='function') opener.focus();
  }
  const onKey=event=>{
    if (event.key==='Escape') { event.preventDefault(); close(); return; }
    if (event.key!=='Tab') return;
    const modal=root.querySelector('.modal');
    if (!modal) return;
    const items=[...modal.querySelectorAll('a[href],button,input,select,textarea')].filter(el=>!el.disabled && el.getClientRects().length);
    if (!items.length) return;
    const first=items[0], last=items[items.length-1], active=document.activeElement;
    if (event.shiftKey && (active===first || !modal.contains(active))) { event.preventDefault(); last.focus(); }
    else if (!event.shiftKey && (active===last || !modal.contains(active))) { event.preventDefault(); first.focus(); }
  };
  root.innerHTML=`<div class="modal-backdrop"><div class="modal card" role="dialog" aria-modal="true" aria-labelledby="order-input-title"><h2 id="order-input-title">${$(app,title)}</h2><form id="order-input-form" class="form-grid">${fields.map(f => f.multiline ? area(f.label,f.name,$(app,f.value || ''),f.extra || 'required minlength="10"') : field(f.label,f.name,$(app,f.value || ''),f.type || 'text',f.extra || 'required')).join('')}<div class="form-actions"><button class="btn btn-outline" type="button" data-cancel>Batal</button><button class="btn btn-primary" type="submit">Simpan</button></div></form></div></div>`;
  document.addEventListener('keydown',onKey);
  root.querySelector('[data-cancel]').onclick=close;
  root.querySelector('.modal-backdrop').onclick=event=>{if(event.target.classList.contains('modal-backdrop'))close()};
  root.querySelector('form').onsubmit=event=>{event.preventDefault();const form=event.currentTarget;if(!form.reportValidity())return;const values=Object.fromEntries(new FormData(form));const result=submit(values);if(result===false)return;if(root.querySelector('#order-input-form')===form)close();else detach()};
  root.querySelector('input,textarea')?.focus();
}

function handleOrderAction(app,order,target,client) {
  if (target === 'review') {
    orderInput(app,'Beri ulasan pekerjaan',[{name:'rating',label:'Rating 1–5 *',type:'number',extra:'required min="1" max="5" step="1"'},{name:'comment',label:'Ulasan *',multiline:true}],values=>{
      const rating=Number(values.rating);
      if (!Number.isInteger(rating) || rating<1 || rating>5 || values.comment.trim().length<10) { app.toast('Isi rating 1–5 dan ulasan minimal 10 karakter.','error'); return false; }
      if (app.db.getCollection('reviews').some(r => r.orderId === order.id)) { app.toast('Pesanan ini sudah diulas.','error'); return false; }
      app.db.createRecord('reviews',{orderId:order.id,serviceId:order.serviceId || null,clientId:order.clientId,providerId:order.providerId,rating,comment:values.comment.trim(),createdAt:today()});
      app.db.createNotification(order.providerId,`Ulasan baru untuk pesanan ${order.id}`,url('order',{id:order.id})); app.toast('Ulasan berhasil dikirim.'); app.render();
    }); return;
  }
  if (target === 'progress') {
    orderInput(app,'Perbarui progres',[{name:'progress',label:'Progres pekerjaan (0–100) *',type:'number',value:String(order.progress || 0),extra:'required min="0" max="100" step="1"'}],values=>{
      const value=Number(values.progress);
      if (value<Number(order.progress || 0)) { app.toast('Progres tidak boleh lebih rendah dari nilai saat ini.','error'); return false; }
      app.db.updateRecord('orders',order.id,{progress:value,history:[...(order.history || []),{at:today(),status:order.status,text:`Progres diperbarui menjadi ${value}%`}]}); app.db.createNotification(order.clientId,`Progres pesanan ${order.id}: ${value}%`,url('order',{id:order.id})); app.toast('Progres diperbarui.'); app.render();
    }); return;
  }
  const extras = {};
  const labels = {'Dibatalkan':'Batalkan pesanan ini?','Ditolak':'Tolak pesanan ini?','Selesai':'Terima hasil dan selesaikan pesanan?','Revisi Diminta':'Ajukan revisi pekerjaan?'};
  const run = () => {
    try { app.db.transitionOrderStatus(order.id,target,app.user.id,extras); app.toast('Status pesanan diperbarui.'); app.render(); }
    catch (error) { app.toast(error.message || 'Perubahan status tidak diizinkan.','error'); }
  };
  if (target === 'Revisi Diminta' || target === 'Ditolak') {
    orderInput(app,target === 'Ditolak' ? 'Alasan penolakan' : 'Permintaan revisi',[{name:'reason',label:'Penjelasan *',multiline:true}],values=>{
      if (target === 'Revisi Diminta') extras.revisions = [...(order.revisions || []),{at:today(),text:values.reason.trim()}];
      else extras.rejectionReason = values.reason.trim();
      confirmTransition();
    }); return;
  }
  if (target === 'Menunggu Review') {
    orderInput(app,'Kirim hasil pekerjaan',[{name:'description',label:'Penjelasan hasil *',multiline:true}],values=>{
      extras.deliverables = [...(order.deliverables || []),{at:today(),text:values.description.trim()}]; extras.progress = 100;
      confirmTransition();
    }); return;
  }
  function confirmTransition() { if (labels[target]) app.confirm(labels[target],run); else run(); }
  confirmTransition();
}

function mountProjectEditor(app) {
  if (!own(app,'client')) return true;
  const editing = app.params.get('id');
  const project = editing ? app.db.getById('projects',editing) : null;
  if (editing && (!project || project.clientId !== app.user.id || project.status !== 'open')) { app.main.innerHTML = `<div class="container section">${heading(editing ? 'Edit proyek' : 'Terbitkan proyek')}${empty('Proyek tidak dapat diedit','Hanya proyek terbuka milikmu yang bisa diperbarui.',url('my-projects'),'Proyek saya')}</div>`; return true; }
  const draft = !editing && app.db.getCollection('drafts').find(d => d.userId === app.user.id && d.type === 'project');
  const data = project || draft?.data || {};
  const categories = ['Pemrograman & IT','Desain Grafis','Video & Animasi','Fotografi','Penulisan & Penerjemahan','Data & Analisis','Edukasi & Konsultasi','Pemasaran Digital','Audio & Musik','Bisnis & Administrasi'];
  app.main.innerHTML = `<div class="container section editor">${heading(editing ? 'Edit proyek' : 'Terbitkan proyek','Jelaskan ruang lingkup pekerjaan agar penyedia dapat mengirim proposal yang relevan.')}
    <form class="card form-grid" id="project-form">${field('Judul proyek *','title',$(app,data.title || ''),'text','required minlength="8" maxlength="120"')}${choice('Kategori *','category',categories,data.category)}${area('Deskripsi pekerjaan *','description',$(app,data.description || ''),'required minlength="30"')}${area('Ruang lingkup','scope',$(app,data.scope || ''))}${area('Hasil yang diharapkan *','deliverables',$(app,data.deliverables || ''),'required minlength="10"')}${field('Keahlian (pisahkan koma)','skills',$(app,(data.skills || []).join(', ')))}<div class="form-grid two">${choice('Jenis anggaran','budgetType',['Harga tetap','Per jam'],data.budgetType || 'Harga tetap')}${field('Anggaran minimal (Rp) *','minimumBudget',$(app,data.minimumBudget || data.budget || ''),'number','required min="50000" step="1000"')}${field('Anggaran maksimal (Rp) *','maximumBudget',$(app,data.maximumBudget || data.budget || ''),'number','required min="50000" step="1000"')}${field('Tenggat *','deadline',$(app,data.deadline?.slice(0,10) || ''),'date','required')}${choice('Tingkat pengalaman','experienceLevel',['Pemula','Menengah','Mahir'],data.experienceLevel || 'Menengah')}${choice('Jenis pekerjaan','workType',['Jarak jauh','Tatap muka','Fleksibel'],data.workType || 'Jarak jauh')}</div>${area('Pertanyaan seleksi (opsional, satu per baris)','screeningQuestions',$(app,(data.screeningQuestions || []).join('\n')))}
    <div class="form-actions"><button class="btn btn-outline" name="action" value="draft" type="submit">Simpan draf</button><button class="btn btn-outline" name="action" value="preview" type="submit">Pratinjau</button><button class="btn btn-primary" name="action" value="publish" type="submit">${editing ? 'Simpan perubahan' : 'Terbitkan proyek'}</button></div></form><div id="project-preview"></div></div>`;
  app.main.querySelector('#project-form').addEventListener('submit',event => {
    event.preventDefault(); const form = event.currentTarget, action = event.submitter?.value || 'publish';
    if (action !== 'draft' && !form.reportValidity()) return;
    const values = {title:raw(form,'title'),category:raw(form,'category'),description:raw(form,'description'),scope:raw(form,'scope'),deliverables:raw(form,'deliverables'),skills:list(raw(form,'skills')),budgetType:raw(form,'budgetType'),minimumBudget:Number(raw(form,'minimumBudget')),maximumBudget:Number(raw(form,'maximumBudget')),deadline:raw(form,'deadline'),experienceLevel:raw(form,'experienceLevel'),workType:raw(form,'workType'),screeningQuestions:raw(form,'screeningQuestions').split('\n').map(x => x.trim()).filter(Boolean)};
    if (action !== 'draft' && (values.maximumBudget < values.minimumBudget || values.minimumBudget < 50000)) { app.toast('Anggaran maksimal harus lebih besar atau sama dengan anggaran minimal.','error'); return; }
    if (action !== 'draft' && new Date(`${values.deadline}T23:59:59`) < new Date()) { app.toast('Tenggat tidak boleh berada di masa lalu.','error'); return; }
    if (action === 'preview') { app.main.querySelector('#project-preview').innerHTML = `<div class="card"><h2>${$(app,values.title)}</h2><p class="muted">${$(app,values.category)} · ${format(app,values.minimumBudget)}–${format(app,values.maximumBudget)}</p><p>${$(app,values.description)}</p><h3>Hasil kerja</h3><p>${$(app,values.deliverables)}</p></div>`; app.main.querySelector('#project-preview').scrollIntoView({behavior:'smooth'}); return; }
    if (action === 'draft') {
      const payload = {userId:app.user.id,type:'project',data:values,updatedAt:today()};
      if (draft) app.db.updateRecord('drafts',draft.id,payload); else app.db.createRecord('drafts',payload);
      app.toast('Draf proyek tersimpan.'); app.go('my-projects'); return;
    }
    try {
      const saved = editing ? app.db.updateRecord('projects',editing,{...values,budget:values.maximumBudget,updatedAt:today()}) : app.db.createRecord('projects',{...values,budget:values.maximumBudget,clientId:app.user.id,status:'open',createdAt:today(),updatedAt:today()});
      if (draft) app.db.removeRecord('drafts',draft.id);
      app.toast(editing ? 'Proyek diperbarui.' : 'Proyek diterbitkan.'); app.go('manage-project',{id:saved.id});
    } catch (error) { app.toast(error.message || 'Gagal menyimpan proyek.','error'); }
  });
  return true;
}

function mountMyProjects(app) {
  if (!own(app,'client')) return true;
  const projects = app.db.getCollection('projects').filter(p => p.clientId === app.user.id);
  const drafts = app.db.getCollection('drafts').filter(d => d.userId === app.user.id && d.type === 'project');
  const proposals = app.db.getCollection('proposals');
  app.main.innerHTML = `<div class="container section">${heading('Proyek saya','Kelola proyek dan pilih proposal yang paling sesuai.',`<a class="btn btn-primary" href="${url('create-project')}">+ Terbitkan proyek</a>`)}<div class="card">${drafts.map(d => `<div class="list-row"><div><strong>Draf: ${$(app,d.data?.title || 'Proyek baru')}</strong><p class="muted">Belum diterbitkan</p></div><a href="${url('create-project')}">Lanjutkan</a></div>`).join('')}${projects.length ? projects.slice().reverse().map(p => `<div class="list-row"><div><strong>${$(app,p.title)}</strong><p class="muted">${badge(app,p.status)} · ${proposals.filter(q => q.projectId === p.id).length} proposal · ${format(app,p.budget || p.maximumBudget)}</p></div><a href="${url('manage-project',{id:p.id})}">Kelola</a></div>`).join('') : !drafts.length ? empty('Belum ada proyek','Terbitkan kebutuhanmu agar mahasiswa dapat mengirim proposal.',url('create-project'),'Buat proyek') : ''}</div></div>`;
  return true;
}

function mountManageProject(app) {
  if (!own(app,'client')) return true;
  const project = app.db.getById('projects',app.params.get('id'));
  if (!project || project.clientId !== app.user.id) { app.main.innerHTML = `<div class="container section">${heading('Kelola proyek')}${empty('Proyek tidak ditemukan','Hanya proyek milikmu yang dapat dikelola.',url('my-projects'),'Proyek saya')}</div>`; return true; }
  const proposals = app.db.getCollection('proposals').filter(p => p.projectId === project.id);
  const accepted = proposals.find(p => p.status === 'accepted');
  app.main.innerHTML = `<div class="container section"><a href="${url('my-projects')}">← Proyek saya</a>${heading($(app,project.title),`${$(app,project.category)} · ${badge(app,project.status)}`,project.status === 'open' ? `<a class="btn btn-outline" href="${url('create-project',{id:project.id})}">Edit proyek</a> <button class="btn btn-outline" id="close-project">Tutup proyek</button>` : '')}
    <div class="detail-layout"><div class="main-stack"><section class="card"><h2>Gambaran proyek</h2><p>${$(app,project.description)}</p><p class="muted">Anggaran ${format(app,project.minimumBudget || project.budget)}–${format(app,project.maximumBudget || project.budget)} · Tenggat ${app.date(project.deadline)}</p><p>Keahlian: ${(project.skills || []).map(s => `<span class="chip">${$(app,s)}</span>`).join(' ')}</p></section>
    <section class="card"><h2>Proposal masuk (${proposals.length})</h2>${proposals.length ? proposals.map(p => `<article class="proposal-card list-row"><div><strong>${$(app,nameOf(app,p.providerId))}</strong> ${badge(app,p.status || 'pending')}<p>${$(app,p.message || p.coverLetter)}</p><p class="muted">Penawaran ${format(app,p.amount || p.proposedPrice)} · Estimasi ${$(app,p.delivery || p.estimatedDuration || '-')} hari</p><a href="${url('provider',{id:p.providerId})}">Lihat profil</a></div>${project.status === 'open' && p.status === 'pending' ? `<div class="status-actions"><button class="btn btn-primary" data-accept="${$(app,p.id)}">Terima</button><button class="btn btn-outline" data-reject="${$(app,p.id)}">Tolak</button></div>` : ''}</article>`).join('') : `<p class="muted">Belum ada proposal. Bagikan tautan proyek agar calon penyedia dapat menemukannya.</p>`}</section></div><aside class="card sidebar"><h3>Status penerimaan</h3>${accepted ? `<p>Proposal ${$(app,accepted.id)} diterima dari ${$(app,nameOf(app,accepted.providerId))}.</p><a href="${url('order',{id:app.db.getCollection('orders').find(o => o.projectId === project.id)?.id || ''})}">Lihat kesepakatan</a>` : '<p class="muted">Belum ada penyedia yang dipilih.</p>'}</aside></div></div>`;
  app.main.querySelector('#close-project')?.addEventListener('click',() => app.confirm('Tutup proyek ini? Penyedia tidak dapat lagi mengajukan proposal.',() => { app.db.updateRecord('projects',project.id,{status:'closed',updatedAt:today()}); app.toast('Proyek ditutup.'); app.render(); }));
  app.main.querySelectorAll('[data-reject]').forEach(button => button.addEventListener('click',() => app.confirm('Tolak proposal ini?',() => { const p = app.db.getById('proposals',button.dataset.reject); if (!p || p.status !== 'pending') return; app.db.updateRecord('proposals',p.id,{status:'rejected',updatedAt:today()}); app.db.createNotification(p.providerId,`Proposal untuk ${project.title} ditolak`,url('my-proposals')); app.toast('Proposal ditolak.'); app.render(); })));
  app.main.querySelectorAll('[data-accept]').forEach(button => button.addEventListener('click',() => app.confirm('Terima proposal ini dan buat kesepakatan kerja simulasi?',() => {
    const current = app.db.getById('projects',project.id), p = app.db.getById('proposals',button.dataset.accept);
    if (!current || current.status !== 'open' || !p || p.status !== 'pending' || app.db.getCollection('proposals').some(x => x.projectId === project.id && x.status === 'accepted')) { app.toast('Proyek sudah ditutup atau proposal tidak tersedia.','error'); return; }
    const others = app.db.getCollection('proposals').filter(x => x.projectId === project.id);
    const order = app.db.createRecord('orders',{clientId:app.user.id,providerId:p.providerId,projectId:project.id,proposalId:p.id,title:project.title,packageName:'Kesepakatan proyek',packageSnapshot:{name:'Kesepakatan proyek',price:Number(p.amount || p.proposedPrice)},price:Number(p.amount || p.proposedPrice),fee:0,total:Number(p.amount || p.proposedPrice),requirements:project.description,deadline:project.deadline,status:'Menunggu Konfirmasi',progress:0,history:[{at:today(),status:'Menunggu Konfirmasi',text:'Proposal diterima; kesepakatan kerja dibuat'}],deliverables:[],revisions:[],createdAt:today()});
    app.db.updateRecord('projects',project.id,{status:'closed',updatedAt:today()});
    others.forEach(x => { app.db.updateRecord('proposals',x.id,{status:x.id === p.id ? 'accepted' : 'rejected',updatedAt:today()}); if (x.id !== p.id) app.db.createNotification(x.providerId,`Proyek ${project.title} telah memilih penyedia lain`,url('my-proposals')); });
    app.db.createNotification(p.providerId,`Proposal kamu diterima: ${project.title}`,url('order',{id:order.id})); app.toast('Proposal diterima dan kesepakatan dibuat.'); app.go('order',{id:order.id});
  })));
  return true;
}

function mountSubmitProposal(app) {
  if (!own(app,'provider')) return true;
  const project = app.db.getById('projects',app.params.get('id'));
  if (!project || project.status !== 'open' || project.clientId === app.user.id) { app.main.innerHTML = `<div class="container section">${heading('Kirim proposal')}${empty('Proyek tidak tersedia','Lihat proyek yang masih menerima proposal.',url('projects'),'Cari proyek')}</div>`; return true; }
  if (app.db.getCollection('proposals').some(p => p.projectId === project.id && p.providerId === app.user.id)) { app.main.innerHTML = `<div class="container section">${heading('Kirim proposal')}${empty('Proposal sudah dikirim','Kamu hanya dapat mengirim satu proposal untuk setiap proyek.',url('my-proposals'),'Lihat proposal saya')}</div>`; return true; }
  app.main.innerHTML = `<div class="container section">${heading('Kirim proposal',$(app,project.title))}<div class="detail-layout"><form class="card form-grid" id="proposal-form">${field('Penawaran harga (Rp) *','amount',$(app,project.budget || project.maximumBudget || ''),'number','required min="50000" step="1000"')}${field('Estimasi pengerjaan (hari) *','delivery','','number','required min="1" max="365"')}${area('Surat pengantar *','message','','required minlength="40" maxlength="2000"')}${field('Tautan portofolio (opsional)','portfolioLink','','url','placeholder="https://..."')}${(project.screeningQuestions || []).map((q,i) => area(`Pertanyaan: ${$(app,q)}`,`answer${i}`,'','required')).join('')}<div class="form-actions"><a class="btn btn-outline" href="${url('project',{id:project.id})}">Kembali</a><button class="btn btn-primary" type="submit">Kirim proposal</button></div></form><aside class="card sidebar"><h2>Ringkasan proyek</h2><p>${$(app,project.description)}</p><p>Anggaran: ${format(app,project.minimumBudget || project.budget)}–${format(app,project.maximumBudget || project.budget)}</p><p class="muted">Klien akan melihat profil dan penawaranmu.</p></aside></div></div>`;
  app.main.querySelector('#proposal-form').addEventListener('submit',event => {
    event.preventDefault(); const form = event.currentTarget; if (!form.reportValidity()) return;
    const current = app.db.getById('projects',project.id);
    if (!current || current.status !== 'open' || app.db.getCollection('proposals').some(p => p.projectId === project.id && p.providerId === app.user.id)) { app.toast('Proyek telah ditutup atau proposal sudah pernah dikirim.','error'); return; }
    const proposal = app.db.createRecord('proposals',{projectId:project.id,providerId:app.user.id,amount:Number(raw(form,'amount')),proposedPrice:Number(raw(form,'amount')),message:raw(form,'message'),coverLetter:raw(form,'message'),delivery:Number(raw(form,'delivery')),estimatedDuration:Number(raw(form,'delivery')),portfolioLink:raw(form,'portfolioLink'),screeningAnswers:(project.screeningQuestions || []).map((_,i) => raw(form,`answer${i}`)),status:'pending',createdAt:today()});
    app.db.createNotification(project.clientId,`Proposal baru dari ${app.user.name} untuk ${project.title}`,url('manage-project',{id:project.id})); app.toast('Proposal berhasil dikirim.'); app.go('my-proposals',{id:proposal.id});
  });
  return true;
}

function mountMyProposals(app) {
  if (!own(app,'provider')) return true;
  const proposals = app.db.getCollection('proposals').filter(p => p.providerId === app.user.id);
  app.main.innerHTML = `<div class="container section">${heading('Proposal saya','Pantau keputusan klien dan lanjutkan pekerjaan yang diterima.',`<a class="btn btn-primary" href="${url('projects')}">Cari proyek</a>`)}<div class="card">${proposals.length ? proposals.slice().reverse().map(p => `<div class="list-row"><div><strong>${$(app,app.db.getById('projects',p.projectId)?.title || 'Proyek')}</strong><p class="muted">${badge(app,p.status)} · ${format(app,p.amount || p.proposedPrice)} · ${app.date(p.createdAt)}</p><p>${$(app,p.message || p.coverLetter)}</p></div><div><a href="${url('project',{id:p.projectId})}">Lihat proyek</a>${p.status === 'accepted' ? ` · <a href="${url('order',{id:app.db.getCollection('orders').find(o => o.proposalId === p.id)?.id || ''})}">Buka pesanan</a>` : ''}</div></div>`).join('') : empty('Belum mengirim proposal','Jelajahi proyek yang sesuai dengan keahlianmu.',url('projects'),'Cari proyek')}</div></div>`;
  return true;
}

function mountMyServices(app) {
  if (!own(app,'provider')) return true;
  const services = app.db.getCollection('services').filter(s => s.providerId === app.user.id);
  const drafts = app.db.getCollection('drafts').filter(d => d.userId === app.user.id && d.type === 'service');
  app.main.innerHTML = `<div class="container section">${heading('Jasa saya','Kelola paket dan status agar klien melihat penawaran terbaru.',`<a class="btn btn-primary" href="${url('create-service')}">+ Buat jasa</a>`)}<div class="card">${drafts.map(d => `<div class="list-row"><div><strong>Draf: ${$(app,d.data?.title || 'Jasa baru')}</strong><p class="muted">Belum tampil di marketplace.</p></div><a href="${url('create-service')}">Lanjutkan</a></div>`).join('')}${services.length ? services.slice().reverse().map(s => `<div class="list-row"><div><strong>${$(app,s.title)}</strong><p class="muted">${badge(app,s.status)} · mulai ${format(app,s.price || s.packages?.[0]?.price)} · ${$(app,s.category)}</p></div><div class="status-actions"><a href="${url('service',{id:s.id})}">Pratinjau</a><a href="${url('edit-service',{id:s.id})}">Edit</a>${s.status !== 'archived' ? `<button class="btn btn-outline" data-status="${s.status === 'active' ? 'paused' : 'active'}" data-id="${$(app,s.id)}">${s.status === 'active' ? 'Jeda' : 'Aktifkan'}</button><button class="btn btn-outline" data-status="archived" data-id="${$(app,s.id)}">Arsipkan</button>` : ''}</div></div>`).join('') : !drafts.length ? empty('Belum ada jasa','Buat penawaran pertamamu untuk mulai menerima pesanan.',url('create-service'),'Buat jasa') : ''}</div></div>`;
  app.main.querySelectorAll('[data-status]').forEach(button => button.addEventListener('click',() => {
    const service = app.db.getById('services',button.dataset.id), status = button.dataset.status;
    if (!service || service.providerId !== app.user.id || service.status === 'archived') return;
    const run = () => { app.db.updateRecord('services',service.id,{status,updatedAt:today()}); app.toast({active:'Jasa diaktifkan.',paused:'Jasa dijeda.',archived:'Jasa diarsipkan.'}[status] || `Status jasa berubah menjadi ${status}.`); app.render(); };
    if (status === 'archived') app.confirm('Arsipkan jasa ini? Klien tidak bisa lagi memesan jasa tersebut.',run); else run();
  }));
  return true;
}

function mountServiceEditor(app) {
  if (!own(app,'provider')) return true;
  const editing = app.params.get('id');
  const existing = editing ? app.db.getById('services',editing) : null;
  if (editing && (!existing || existing.providerId !== app.user.id || existing.status === 'archived')) { app.main.innerHTML = `<div class="container section">${heading(editing ? 'Edit jasa' : 'Buat jasa baru')}${empty('Jasa tidak dapat diedit','Jasa tidak ditemukan atau telah diarsipkan.',url('my-services'),'Jasa saya')}</div>`; return true; }
  const draft = !editing && app.db.getCollection('drafts').find(d => d.userId === app.user.id && d.type === 'service');
  const data = structuredClone(existing || draft?.data || {});
  data.packages = data.packages?.length ? data.packages : [{name:'Basic',price:100000,delivery:3,revisions:1,features:['Hasil sesuai brief']},{name:'Standard',price:250000,delivery:5,revisions:2,features:['Hasil sesuai brief','Satu alternatif']},{name:'Premium',price:450000,delivery:7,revisions:3,features:['Hasil sesuai brief','Dua alternatif','File sumber']}];
  const categories = ['Pemrograman & IT','Desain Grafis','Video & Animasi','Fotografi','Penulisan & Penerjemahan','Data & Analisis','Edukasi & Konsultasi','Pemasaran Digital','Audio & Musik','Bisnis & Administrasi'];
  let step = 1, dirty = false;
  const persistDraft = () => {
    if (editing) return;
    const payload = {userId:app.user.id,type:'service',data,updatedAt:today()};
    if (draft) app.db.updateRecord('drafts',draft.id,payload); else { const added = app.db.createRecord('drafts',payload); draftRef = added; }
  };
  let draftRef = draft;
  const saveDraft = () => { if (editing) { app.db.updateRecord('services',editing,{...data,updatedAt:today()}); } else { const payload = {userId:app.user.id,type:'service',data,updatedAt:today()}; if (draftRef) app.db.updateRecord('drafts',draftRef.id,payload); else draftRef = app.db.createRecord('drafts',payload); } dirty=false; app.toast('Draf tersimpan.'); };
  const forms = [
    () => `${field('Judul jasa *','title',$(app,data.title || ''),'text','required minlength="8" maxlength="120"')}${choice('Kategori *','category',categories,data.category)}${field('Subkategori','subcategory',$(app,data.subcategory || ''))}${area('Ringkasan singkat *','shortDescription',$(app,data.shortDescription || ''),'required minlength="20" maxlength="180"')}${field('Keahlian (pisahkan koma) *','skills',$(app,(data.tags || data.skills || []).join(', ')),'text','required')}`,
    () => `<p class="muted">Tiga paket membantu klien menyesuaikan kebutuhan dan anggaran.</p>${data.packages.map((p,i) => `<fieldset class="card package-editor"><legend>${['Basic','Standard','Premium'][i]}</legend><div class="form-grid two">${field('Harga (Rp) *',`price${i}`,$(app,p.price),'number','required min="50000" step="1000"')}${field('Estimasi hari *',`delivery${i}`,$(app,p.delivery),'number','required min="1" max="365"')}${field('Jumlah revisi *',`revisions${i}`,$(app,p.revisions),'number','required min="0" max="20"')}${field('Hasil paket (pisahkan koma) *',`features${i}`,$(app,(p.features || []).join(', ')),'text','required')}</div></fieldset>`).join('')}`,
    () => `${area('Deskripsi lengkap *','description',$(app,data.description || ''),'required minlength="40"')}${area('Ruang lingkup *','scope',$(app,data.scope || ''),'required minlength="10"')}${area('Yang perlu disiapkan klien *','requirements',$(app,Array.isArray(data.requirements) ? data.requirements.join(', ') : data.requirements || ''),'required minlength="10"')}${area('Tanya jawab singkat','faq',$(app,Array.isArray(data.faq) ? data.faq.map(x => typeof x === 'string' ? x : `${x.question || ''} — ${x.answer || ''}`).join('\n') : data.faq || ''))}`,
    () => `<p class="muted">Tambahkan gambar yang kamu miliki hak penggunaannya. Lampiran file hanya disimpan sebagai metadata demo; gambar tidak diunggah.</p>${field('URL gambar sampul (opsional)','image',$(app,data.image || ''),'url','placeholder="https://..."')}${field('Pilih file sampul lokal (opsional, maksimal 5 MB)','imageFile','','file','accept="image/jpeg,image/png,image/webp"')}<div class="cover-preview">${data.image ? `<img src="${$(app,data.image)}" alt="Pratinjau sampul" onerror="this.style.display='none'">` : '<span>Pratinjau sampul jasa</span>'}</div>${data.imageMetadata ? `<p class="muted">File lokal dipilih: ${$(app,data.imageMetadata)}</p>` : ''}`,
    () => `<div class="card"><p class="eyebrow">Pratinjau jasa</p><h2>${$(app,data.title || 'Judul jasa')}</h2><p>${$(app,data.shortDescription || '')}</p><p class="muted">${$(app,data.category || '')} · ${format(app,data.packages[0].price)} mulai</p><p>${$(app,data.description || '')}</p><div class="package-grid">${data.packages.map(p => `<div class="card"><strong>${$(app,p.name)}</strong><p>${format(app,p.price)}</p><small>${$(app,p.delivery)} hari · ${$(app,p.revisions)} revisi</small><ul>${(p.features || []).map(f => `<li>${$(app,f)}</li>`).join('')}</ul></div>`).join('')}</div></div><label class="check-row"><input name="rights" type="checkbox" required> Saya memastikan deskripsi akurat dan gambar dapat digunakan.</label>`
  ];
  function capture(form) {
    if (step === 1) Object.assign(data,{title:raw(form,'title'),category:raw(form,'category'),subcategory:raw(form,'subcategory'),shortDescription:raw(form,'shortDescription'),tags:list(raw(form,'skills')),skills:list(raw(form,'skills'))});
    if (step === 2) data.packages = data.packages.map((p,i) => ({...p,name:['Basic','Standard','Premium'][i],price:Number(raw(form,`price${i}`)),delivery:Number(raw(form,`delivery${i}`)),revisions:Number(raw(form,`revisions${i}`)),features:list(raw(form,`features${i}`))}));
    if (step === 3) Object.assign(data,{description:raw(form,'description'),scope:raw(form,'scope'),requirements:raw(form,'requirements'),faq:raw(form,'faq').split('\n').filter(Boolean)});
    if (step === 4) { data.image = raw(form,'image'); const file=form.elements.imageFile.files?.[0]; if (file) { if (file.size>5_000_000 || !['image/jpeg','image/png','image/webp'].includes(file.type)) { app.toast('Gambar harus JPG, PNG, atau WebP di bawah 5 MB.','error'); return false; } data.imageMetadata = `${file.name} (${Math.ceil(file.size/1024)} KB)`; } }
    dirty = true; return true;
  }
  function paint() {
    app.main.innerHTML = `<div class="container section editor">${heading(editing ? 'Edit jasa' : 'Buat jasa baru','Lengkapi langkah berikut untuk menyiapkan penawaran profesional.')}<div class="editor-steps">${['Gambaran','Paket','Deskripsi','Galeri','Pratinjau'].map((s,i) => `<button type="button" class="${step === i+1 ? 'active' : ''}" data-step="${i+1}">${i+1}. ${s}</button>`).join('')}</div><form id="service-form" class="card form-grid"><h2>${['Gambaran jasa','Harga dan paket','Detail pengerjaan','Gambar jasa','Tinjau dan terbitkan'][step-1]}</h2>${forms[step-1]()}<div class="form-actions"><button class="btn btn-outline" id="save-service-draft" type="button">Simpan draf</button>${step > 1 ? '<button class="btn btn-outline" id="service-back" type="button">Kembali</button>' : ''}<button class="btn btn-primary" type="submit">${step === 5 ? editing ? 'Simpan perubahan' : 'Terbitkan jasa' : 'Lanjutkan'}</button></div></form></div>`;
    const form = app.main.querySelector('#service-form');
    form.addEventListener('input',() => dirty = true);
    form.addEventListener('submit',event => {
      event.preventDefault(); if (!form.reportValidity() || !capture(form)) return;
      if (step === 2 && data.packages.some((p,i) => p.price < 50000 || (i && p.price < data.packages[i-1].price))) { app.toast('Harga paket minimal Rp50.000 dan harus berurutan dari Basic ke Premium.','error'); return; }
      if (step < 5) { if (!editing) saveDraft(); step++; paint(); return; }
      if (!data.title || !data.description || !data.packages.every(p => p.price >= 50000)) { app.toast('Lengkapi semua langkah sebelum menerbitkan.','error'); step=1; paint(); return; }
      try {
        const payload = {...data,providerId:app.user.id,price:data.packages[0].price,delivery:data.packages[0].delivery,status:'active',updatedAt:today()};
        const saved = editing ? app.db.updateRecord('services',editing,payload) : app.db.createRecord('services',{...payload,createdAt:today()});
        if (draftRef) app.db.removeRecord('drafts',draftRef.id);
        dirty = false; app.toast(editing ? 'Jasa diperbarui.' : 'Jasa diterbitkan.'); app.go('service',{id:saved.id});
      } catch(error) { app.toast(error.message || 'Gagal menerbitkan jasa.','error'); }
    });
    app.main.querySelector('#save-service-draft').addEventListener('click',() => { if (!capture(form)) return; saveDraft(); });
    app.main.querySelector('#service-back')?.addEventListener('click',() => { capture(form); step--; paint(); });
    app.main.querySelectorAll('[data-step]').forEach(button => button.addEventListener('click',() => { const requested = Number(button.dataset.step); if (requested > step) return; capture(form); step=requested; paint(); }));
  }
  paint(); return true;
}

function mountEarnings(app) {
  if (!own(app,'provider')) return true;
  const orders = app.db.getCollection('orders').filter(o => o.providerId === app.user.id);
  const complete = orders.filter(o => o.status === 'Selesai');
  const pending = orders.filter(o => !['Selesai','Dibatalkan','Ditolak'].includes(o.status));
  const sum = rows => rows.reduce((n,o) => n + Number(o.price || 0),0);
  const byMonth = Object.groupBy ? Object.groupBy(complete,o => (o.createdAt || '').slice(0,7)) : complete.reduce((obj,o) => { const key=(o.createdAt || '').slice(0,7); (obj[key] ||= []).push(o); return obj; },{});
  app.main.innerHTML = `<div class="container section">${heading('Pendapatan simulasi','Angka berikut hanya menampilkan hasil transaksi demo. Tidak tersedia penarikan dana.')}<div class="metric-grid"><div class="card metric"><span>Total pesanan selesai</span><strong>${format(app,sum(complete))}</strong></div><div class="card metric"><span>Potensi dari pesanan aktif</span><strong>${format(app,sum(pending))}</strong></div><div class="card metric"><span>Saldo demo tersedia</span><strong>${format(app,sum(complete))}</strong></div></div><div class="split"><section class="card"><h2>Riwayat transaksi</h2>${complete.length ? complete.slice().reverse().map(o => orderRow(app,o)).join('') : '<p class="muted">Belum ada pesanan selesai.</p>'}</section><section class="card"><h2>Ringkasan bulanan</h2>${Object.entries(byMonth).length ? Object.entries(byMonth).sort((a,b) => b[0].localeCompare(a[0])).map(([month,rows]) => `<div class="list-row"><span>${$(app,month)}</span><strong>${format(app,sum(rows))}</strong></div>`).join('') : '<p class="muted">Belum ada data bulanan.</p>'}<p class="muted">Tidak ada pembayaran atau penarikan dana sungguhan.</p></section></div></div>`;
  return true;
}

function mountPortfolio(app) {
  if (!own(app,'provider')) return true;
  const projects = app.user.portfolio || [];
  app.main.innerHTML = `<div class="container section">${heading('Portofolio saya','Tampilkan hasil karya yang relevan dengan layananmu.')}<form id="portfolio-form" class="card form-grid"><h2>Tambahkan karya</h2>${field('Judul karya *','title','','text','required minlength="4"')}${area('Deskripsi *','description','','required minlength="10"')}${field('Tautan karya (opsional)','link','','url','placeholder="https://..."')}<button class="btn btn-primary" type="submit">Simpan karya</button></form><div class="grid">${projects.map((p,i) => `<article class="card"><h3>${$(app,p.title)}</h3><p>${$(app,p.description)}</p>${p.link ? `<a href="${$(app,p.link)}" target="_blank" rel="noopener noreferrer">Lihat karya</a>` : ''}<button class="btn btn-outline" data-remove="${i}">Hapus</button></article>`).join('')}</div></div>`;
  app.main.querySelector('#portfolio-form').addEventListener('submit',event => { event.preventDefault(); const form=event.currentTarget; if (!form.reportValidity()) return; app.db.updateRecord('users',app.user.id,{portfolio:[...projects,{title:raw(form,'title'),description:raw(form,'description'),link:raw(form,'link')}]}); app.toast('Karya ditambahkan.'); app.render(); });
  app.main.querySelectorAll('[data-remove]').forEach(button => button.addEventListener('click',() => app.confirm('Hapus karya portofolio ini?',() => { const next=projects.filter((_,i) => i !== Number(button.dataset.remove)); app.db.updateRecord('users',app.user.id,{portfolio:next}); app.toast('Karya dihapus.'); app.render(); })));
  return true;
}

export function mountWorkspace(app) {
  const page = app.params.get('page') || 'home';
  switch (page) {
    case 'client-dashboard': return mountDashboard(app,'client');
    case 'provider-dashboard': return mountDashboard(app,'provider');
    case 'checkout': return mountCheckout(app);
    case 'order-success': return mountOrderSuccess(app);
    case 'orders': return mountOrders(app);
    case 'provider-orders': return mountOrders(app,true);
    case 'order': return mountOrderDetail(app);
    case 'create-project': return mountProjectEditor(app);
    case 'my-projects': return mountMyProjects(app);
    case 'manage-project': return mountManageProject(app);
    case 'submit-proposal': return mountSubmitProposal(app);
    case 'my-proposals': return mountMyProposals(app);
    case 'my-services': return mountMyServices(app);
    case 'create-service': case 'edit-service': return mountServiceEditor(app);
    case 'earnings': return mountEarnings(app);
    case 'portfolio': return mountPortfolio(app);
    default: return false;
  }
}
