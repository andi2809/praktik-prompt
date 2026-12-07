import * as store from '../core/store.js';

const roleLabel = role => role === 'provider' ? 'penyedia jasa' : 'klien';
const dashboard = role => role === 'provider' ? 'provider-dashboard' : 'client-dashboard';
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const categories = ['Desain Grafis','Pemrograman & IT','Video & Animasi','Fotografi','Penulisan & Penerjemahan','Data & Analisis','Edukasi & Konsultasi','Pemasaran Digital','Bisnis & Administrasi','Audio & Musik'];
const field = (label, name, type='text', extra='') => `<label class="form-field"><span>${label}</span><input name="${name}" type="${type}" ${extra}></label>`;
const mark = (current,total) => `<div class="stepper" role="group" aria-label="Langkah ${current} dari ${total}">${Array.from({length:total},(_,i)=>`<span class="step ${i+1<=current?'is-active':''}"${i+1===current?' aria-current="step"':''} title="Langkah ${i+1}"><span class="sr-only">Langkah ${i+1}${i+1===current?' (saat ini)':''} dari ${total}</span></span>`).join('')}</div><p class="muted small">Langkah ${current} dari ${total}</p>`;

function intended(app) {
  let target;
  try { target = sessionStorage.getItem('kerjainaja_intended'); sessionStorage.removeItem('kerjainaja_intended'); } catch { /* unavailable storage */ }
  if (target) {
    try {
      const url = new URL(target, location.href);
      if (url.origin === location.origin && url.pathname.startsWith(new URL('.', location.href).pathname) && url.pathname.endsWith('.html') && !['login','register','onboarding'].includes(url.searchParams.get('page'))) {
        location.assign(url.href); return;
      }
    } catch { /* invalid URL */ }
  }
  app.go(dashboard(app.user?.role || 'client'));
}

function feedback(form, name, message) {
  const input = form.elements[name];
  if (input) input.setAttribute('aria-invalid', message ? 'true' : 'false');
  const slot = form.querySelector(`[data-error="${name}"]`);
  if (slot) slot.textContent = message || '';
}

function bindPassword(form) {
  form.querySelectorAll('[data-toggle-password]').forEach(button => button.addEventListener('click', () => {
    const input = form.elements[button.dataset.togglePassword];
    if (!input) return;
    const label = button.dataset.togglePassword === 'confirm' ? 'konfirmasi password' : 'password';
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    button.textContent = show ? 'Sembunyikan' : 'Tampilkan';
    button.setAttribute('aria-pressed', String(show));
    button.setAttribute('aria-label', `${show ? 'Sembunyikan' : 'Tampilkan'} ${label}`);
  }));
}

function login(app) {
  app.main.innerHTML = `<section class="auth-layout container"><div class="auth-art"><p class="eyebrow">SELAMAT DATANG KEMBALI</p><p class="auth-art-title">Pekerjaan hebat dimulai dari koneksi yang tepat.</p><p>Masuk untuk mengelola proyek, menawarkan jasa, dan melanjutkan percakapan dengan komunitas KerjainAja.</p><div class="auth-art-note">Ruang kerja fleksibel untuk talenta mahasiswa dan para klien.</div></div><div class="card auth-card"><h1>Masuk ke akunmu</h1><p class="muted">Akses ini adalah simulasi untuk menjelajahi fitur marketplace.</p><form id="login-form" novalidate>${field('Email','email','email','autocomplete="email" inputmode="email" aria-describedby="login-email-error" required placeholder="nama@email.com"')}<small class="field-error" id="login-email-error" data-error="email"></small><label class="form-field"><span>Password</span><span class="input-action"><input id="login-password" name="password" type="password" autocomplete="current-password" aria-describedby="login-password-error" required><button type="button" data-toggle-password="password" aria-controls="login-password" aria-pressed="false" aria-label="Tampilkan password">Tampilkan</button></span></label><small class="field-error" id="login-password-error" data-error="password"></small><div class="form-between"><label class="check"><input name="remember" type="checkbox" checked> Ingat sesi demo</label><a href="?page=forgot">Lupa password?</a></div><div class="field-error" id="login-general-error" role="alert" tabindex="-1" data-error="general"></div><button class="btn btn-primary btn-block" type="submit">Masuk</button></form><p class="auth-switch">Belum punya akun? <a href="?page=register">Daftar sekarang</a></p><div class="demo-accounts"><strong>Coba akun demo</strong><p class="muted small">Password kedua akun: <code>Demo1234</code>. Data diisi dari penyimpanan lokal browser ini dan tidak dikirim ke server.</p><div class="demo-actions"><button class="btn btn-outline" type="button" data-demo="client">Isi akun klien</button><button class="btn btn-outline" type="button" data-demo="provider">Isi akun penyedia</button></div></div></div></section>`;
  const form = app.main.querySelector('#login-form'); bindPassword(form);
  app.main.querySelectorAll('[data-demo]').forEach(button => button.addEventListener('click', () => {
    form.elements.email.value = `${button.dataset.demo}@kerjainaja.demo`;
    form.elements.password.value = 'Demo1234';
    feedback(form,'email','');
    feedback(form,'password','');
    feedback(form,'general','');
    form.elements.email.focus();
  }));
  form.addEventListener('submit', event => {
    event.preventDefault();
    const email = form.elements.email.value.trim().toLowerCase();
    const password = form.elements.password.value;
    const emailError = emailPattern.test(email) ? '' : 'Masukkan alamat email yang valid.';
    const passwordError = password ? '' : 'Password wajib diisi.';
    feedback(form,'email',emailError);
    feedback(form,'password',passwordError);
    if (emailError || passwordError) { form.elements[emailError ? 'email' : 'password'].focus(); return; }
    const button = form.querySelector('[type="submit"]');
    button.disabled = true; button.textContent = 'Memeriksa akun…';
    try {
      const user = store.login(email,password,form.elements.remember.checked);
      if (!user || user.error) throw new Error(user?.error || 'Email atau password tidak cocok.');
      app.user = store.getCurrentUser();
      app.toast(`Selamat datang, ${app.user?.name || 'kembali'}.`);
      if (app.user && app.user.onboardingComplete === false) app.go('onboarding');
      else intended(app);
    } catch (error) {
      feedback(form,'general',error.message || 'Email atau password tidak cocok.');
      form.querySelector('#login-general-error').focus();
      button.disabled = false; button.textContent = 'Masuk';
    }
  });
}

function register(app) {
  const chosen = app.params.get('role');
  const role = ['client','provider'].includes(chosen) ? chosen : '';
  const details = app.params.get('step') === 'details';
  if (!details) {
    app.main.innerHTML = `<section class="section container auth-choice"><div class="page-head center"><p class="eyebrow">BERGABUNG DENGAN KERJAINAJA</p><h1>Bagaimana kamu ingin menggunakan KerjainAja?</h1><p>Pilih peran yang paling sesuai. Pengalamanmu akan kami sesuaikan.</p></div><form id="role-form"><div class="role-grid" role="radiogroup" aria-label="Pilih peran akun"><label class="card role-card"><input type="radio" name="role" value="client" aria-labelledby="role-client-label" aria-describedby="role-client-desc" ${role==='client'?'checked':''}><span class="role-icon" aria-hidden="true"><svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m16 16 4 4"/></svg></span><strong id="role-client-label">Saya klien, ingin mencari jasa</strong><span class="muted" id="role-client-desc">Temukan talenta mahasiswa untuk mewujudkan proyek dan kebutuhan bisnismu.</span></label><label class="card role-card"><input type="radio" name="role" value="provider" aria-labelledby="role-provider-label" aria-describedby="role-provider-desc" ${role==='provider'?'checked':''}><span class="role-icon" aria-hidden="true"><svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="7" width="18" height="13" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M3 12h18"/></svg></span><strong id="role-provider-label">Saya penyedia jasa, ingin menawarkan keahlian</strong><span class="muted" id="role-provider-desc">Bangun portofolio, temukan klien, dan dapatkan pengalaman kerja nyata.</span></label></div><button class="btn btn-primary" type="submit" ${role?'':'disabled'}>Lanjutkan</button></form><p class="center muted">Sudah punya akun? <a href="?page=login">Masuk</a></p></section>`;
    const form = app.main.querySelector('#role-form');
    form.addEventListener('change',()=>{form.querySelector('[type="submit"]').disabled = !form.elements.role.value;});
    form.addEventListener('submit',event=>{event.preventDefault();if(form.elements.role.value) app.go('register',{role:form.elements.role.value,step:'details'});});
    return;
  }
  if (!role) { app.go('register'); return; }
  app.main.innerHTML = `<section class="section container auth-form-wrap"><div class="card auth-card"><a class="text-link" href="?page=register&role=${role}">Kembali pilih peran</a><p class="eyebrow">AKUN ${role==='client'?'KLIEN':'PENYEDIA JASA'}</p><h1>Buat akun KerjainAja</h1><p class="muted">Satu langkah lagi sebelum kamu mulai sebagai ${roleLabel(role)}.</p><form id="register-form" novalidate>${field('Nama lengkap','name','text','autocomplete="name" aria-describedby="register-name-error" required minlength="3" placeholder="Nama sesuai profil"')}<small class="field-error" id="register-name-error" data-error="name"></small>${field('Email','email','email','autocomplete="email" inputmode="email" aria-describedby="register-email-error" required placeholder="nama@email.com"')}<small class="field-error" id="register-email-error" data-error="email"></small><label class="form-field"><span>Password</span><span class="input-action"><input id="register-password" name="password" type="password" autocomplete="new-password" aria-describedby="register-password-error strength-label" required minlength="8"><button type="button" data-toggle-password="password" aria-controls="register-password" aria-pressed="false" aria-label="Tampilkan password">Tampilkan</button></span></label><div class="strength" aria-live="polite"><span></span><span></span><span></span><small id="strength-label">Minimal 8 karakter</small></div><small class="field-error" id="register-password-error" data-error="password"></small><label class="form-field"><span>Konfirmasi password</span><span class="input-action"><input id="register-confirm" name="confirm" type="password" autocomplete="new-password" aria-describedby="register-confirm-error" required><button type="button" data-toggle-password="confirm" aria-controls="register-confirm" aria-pressed="false" aria-label="Tampilkan konfirmasi password">Tampilkan</button></span></label><small class="field-error" id="register-confirm-error" data-error="confirm"></small><label class="check terms-check"><input name="terms" type="checkbox" aria-describedby="register-terms-error"><span>Saya menyetujui <a href="?page=terms" target="_blank" rel="noopener">Ketentuan Layanan</a> dan <a href="?page=privacy" target="_blank" rel="noopener">Kebijakan Privasi</a>.</span></label><small class="field-error" id="register-terms-error" data-error="terms"></small><div class="field-error" id="register-general-error" role="alert" tabindex="-1" data-error="general"></div><button class="btn btn-primary btn-block" type="submit">Buat akun</button><p class="muted small">Autentikasi di sini disimulasikan di browser. Jangan gunakan password penting yang dipakai di layanan lain.</p></form><p class="auth-switch">Sudah punya akun? <a href="?page=login">Masuk</a></p></div></section>`;
  const form = app.main.querySelector('#register-form'); bindPassword(form);
  form.elements.password.addEventListener('input',()=>{
    const value = form.elements.password.value;
    let score = Number(value.length>=8)+Number(/[A-Z]/.test(value)&&/[a-z]/.test(value))+Number(/\d/.test(value)&&/[^\w\s]/.test(value));
    const box = form.querySelector('.strength');
    box.dataset.strength = String(score);
    box.querySelector('#strength-label').textContent = ['Minimal 8 karakter','Cukup','Baik','Kuat'][score];
  });
  form.addEventListener('submit',event=>{
    event.preventDefault();
    const name=form.elements.name.value.trim(), email=form.elements.email.value.trim().toLowerCase(), password=form.elements.password.value;
    const errors={name:name.length<3?'Nama harus terdiri dari minimal 3 karakter.':'',email:!emailPattern.test(email)?'Masukkan alamat email yang valid.':'',password:password.length<8?'Gunakan minimal 8 karakter.':'',confirm:form.elements.confirm.value!==password?'Konfirmasi password belum sama.':'',terms:form.elements.terms.checked?'':'Setujui ketentuan untuk melanjutkan.'};
    Object.entries(errors).forEach(([key,message])=>feedback(form,key,message));
    const firstError=Object.entries(errors).find(([,message])=>message)?.[0];
    if(firstError){form.elements[firstError].focus();return;}
    const button=form.querySelector('[type="submit"]'); button.disabled=true;button.textContent='Membuat akun…';
    try {
      const user=store.register({name,email,password,role,onboardingComplete:false,onboardingStep:1,avatar:'',skills:[],interests:[]});
      if(!user || user.error) throw new Error(user?.error||'Gagal membuat akun.');
      app.user=store.getCurrentUser();
      app.toast('Akun demo berhasil dibuat. Lengkapi profilmu.');
      app.go('onboarding');
    } catch(error) {
      feedback(form,'general',/duplik|sudah|exist/i.test(error.message)?'Email ini sudah terdaftar. Coba masuk atau gunakan email lain.':error.message||'Tidak dapat membuat akun.');
      form.querySelector('#register-general-error').focus();
      button.disabled=false;button.textContent='Buat akun';
    }
  });
}

function onboarding(app) {
  if(!app.auth()) return;
  const user=app.user;
  const provider=user.role==='provider';
  const total=provider?5:3;
  const step=Math.max(1,Math.min(total,Number(user.onboardingStep)||1));
  const escape=app.e;
  let content='';
  if(!provider) {
    if(step===1) content=`<h1>Ceritakan sedikit tentang dirimu</h1><p class="muted">Informasi ini membantu penyedia jasa memahami kebutuhanmu.</p>${field('Nama tampilan','name','text',`required value="${escape(user.name||'')}"`)}${field('Lokasi','location','text',`placeholder="Contoh: Jakarta" value="${escape(user.location||'')}"`)}${field('Organisasi (opsional)','organization','text',`placeholder="Nama bisnis atau komunitas" value="${escape(user.organization||'')}"`)}`;
    if(step===2) content=`<h1>Apa yang ingin kamu temukan?</h1><p class="muted">Pilih satu atau beberapa kategori untuk memulai.</p><div class="interests-grid">${categories.map(c=>`<label class="interest-chip"><input type="checkbox" name="interests" value="${c}" ${(user.interests||[]).includes(c)?'checked':''}><span>${c}</span></label>`).join('')}</div>`;
    if(step===3) content=`<div class="completion-icon" aria-hidden="true"><svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m5 12 4.5 4.5L19 7"/></svg></div><h1>Profil klienmu siap</h1><p class="muted">Temukan jasa yang sesuai, simpan pilihan, dan mulai proyek pertamamu.</p><a href="?page=services" class="text-link">Lihat katalog jasa</a>`;
  } else {
    if(step===1) content=`<h1>Mulai dari identitas profesionalmu</h1><p class="muted">Nama dan lokasi membantu klien mengenalmu.</p>${field('Nama lengkap','name','text',`required value="${escape(user.name||'')}"`)}${field('Lokasi','location','text',`placeholder="Contoh: Bandung" value="${escape(user.location||'')}"`)}`;
    if(step===2) content=`<h1>Tempat belajar dan keahlian utama</h1><p class="muted">Tampilkan latar yang relevan dengan jasamu.</p>${field('Universitas','university','text',`required placeholder="Nama universitas" value="${escape(user.university||'')}"`)}${field('Program studi','studyProgram','text',`required placeholder="Nama program studi" value="${escape(user.studyProgram||'')}"`)}${field('Gelar profesional','professionalTitle','text',`required placeholder="Contoh: Desainer Grafis & Brand Identity" value="${escape(user.professionalTitle||'')}"`)}`;
    if(step===3) content=`<h1>Ceritakan keahlian dan pendekatanmu</h1><p class="muted">Pilih kata kunci agar mudah ditemukan.</p>${field('Keahlian (pisahkan dengan koma)','skills','text',`required placeholder="Contoh: Desain Logo, Figma, Illustrator" value="${escape((user.skills||[]).join(', '))}"`)}<label class="form-field"><span>Biografi singkat</span><textarea name="bio" required rows="5" minlength="30" placeholder="Ceritakan pengalaman dan cara kamu membantu klien">${escape(user.bio||'')}</textarea></label>`;
    if(step===4) content=`<h1>Siapkan karya pertamamu</h1><p class="muted">Portofolio bisa ditambah kapan saja di halaman profil. Langkah ini boleh dilewati.</p>${field('Judul proyek portofolio (opsional)','portfolioTitle','text',`placeholder="Contoh: Identitas visual Kopi Senja" value="${escape(user.portfolio?.[0]?.title||'')}"`)}<label class="form-field"><span>Deskripsi karya (opsional)</span><textarea name="portfolioDescription" rows="3" placeholder="Peran, proses, dan hasilmu">${escape(user.portfolio?.[0]?.description||'')}</textarea></label>`;
    if(step===5) content=`<div class="completion-icon" aria-hidden="true"><svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m5 12 4.5 4.5L19 7"/></svg></div><h1>Profil penyedia jasamu siap</h1><p class="muted">Sekarang kamu dapat membuat jasa pertama dan membangun portofolio.</p><a href="?page=create-service" class="text-link">Buat jasa pertama</a>`;
  }
  app.main.innerHTML=`<section class="section container onboarding-layout"><div class="onboarding-aside"><p class="eyebrow">MEMULAI SEBAGAI ${provider?'PENYEDIA':'KLIEN'}</p><p class="auth-art-title">Bangun ruang kerjamu.</p><p>Lengkapi informasi penting. Progres tersimpan otomatis di browser ini.</p>${mark(step,total)}<div class="onboarding-tip">${provider?'Profil yang jelas membantu klien memilih keahlianmu.':'Preferensi membantu kamu menjelajahi pilihan jasa.'}</div></div><div class="card onboarding-card"><form id="onboarding-form" novalidate>${content}<p class="field-error" id="onboarding-error" role="alert" tabindex="-1" data-error="general"></p><div class="form-actions">${step>1?'<button type="button" class="btn btn-outline" data-back>Kembali</button>':''}${provider&&step===4?'<button type="button" class="btn btn-quiet" data-skip>Lewati</button>':''}<button type="submit" class="btn btn-primary">${step===total?'Selesai dan buka dashboard':'Simpan dan lanjutkan'}</button></div></form></div></section>`;
  const form=app.main.querySelector('#onboarding-form');
  const advance=(patch={})=>{
    store.updateRecord('users',user.id,{...patch,onboardingStep:step+1,onboardingComplete:step===total});
    app.user=store.getCurrentUser();
    if(step===total){app.toast('Onboarding selesai. Selamat datang di KerjainAja.');intended(app);} else app.render();
  };
  form.querySelector('[data-back]')?.addEventListener('click',()=>{store.updateRecord('users',user.id,{onboardingStep:step-1});app.user=store.getCurrentUser();app.render();});
  form.querySelector('[data-skip]')?.addEventListener('click',()=>advance());
  form.addEventListener('submit',event=>{
    event.preventDefault();
    const error=form.querySelector('[data-error="general"]'); error.textContent='';
    const fail=message=>{error.textContent=message;error.focus();};
    if(step===total){advance();return;}
    let patch={};
    const value=name=>String(form.elements[name]?.value||'').trim();
    if(step===1){if(value('name').length<3){fail('Nama harus terdiri dari minimal 3 karakter.');return;}patch={name:value('name'),location:value('location'),...(provider?{}:{organization:value('organization')})};}
    else if(!provider&&step===2){const interests=[...form.querySelectorAll('input[name="interests"]:checked')].map(x=>x.value);if(!interests.length){fail('Pilih setidaknya satu kategori.');return;}patch={interests};}
    else if(provider&&step===2){if(['university','studyProgram','professionalTitle'].some(name=>!value(name))){fail('Lengkapi semua informasi pendidikan dan profesi.');return;}patch={university:value('university'),studyProgram:value('studyProgram'),professionalTitle:value('professionalTitle')};}
    else if(provider&&step===3){const skills=value('skills').split(',').map(s=>s.trim()).filter(Boolean);if(!skills.length||value('bio').length<30){fail('Isi setidaknya satu keahlian dan biografi minimal 30 karakter.');return;}patch={skills,bio:value('bio')};}
    else if(provider&&step===4){const title=value('portfolioTitle'),description=value('portfolioDescription');if((title&&!description)||(!title&&description)){fail('Isi judul dan deskripsi portofolio bersama-sama, atau lewati langkah ini.');return;}patch={portfolio:title?[{id:store.uid('PFL'),title,description}]:[]};}
    advance(patch);
  });
}

function forgot(app) {
  app.main.innerHTML=`<section class="section container auth-form-wrap"><div class="card auth-card"><a class="text-link" href="?page=login">Kembali ke masuk</a><p class="eyebrow">AKSES AKUN</p><h1>Lupa password?</h1><p class="muted">Masukkan alamat emailmu untuk melihat petunjuk demo. Tidak ada email pemulihan yang dikirim.</p><form id="forgot-form" novalidate>${field('Email akun','email','email','required autocomplete="email" inputmode="email" aria-describedby="forgot-email-error" placeholder="nama@email.com"')}<p class="field-error" id="forgot-email-error" role="alert" data-error="email"></p><button class="btn btn-primary btn-block" type="submit">Lihat petunjuk</button></form><div id="forgot-result" aria-live="polite"></div></div></section>`;
  const form=app.main.querySelector('#forgot-form');
  form.addEventListener('submit',event=>{
    event.preventDefault();const email=form.elements.email.value.trim().toLowerCase();
    const valid=emailPattern.test(email);
    form.elements.email.setAttribute('aria-invalid',String(!valid));
    form.querySelector('[data-error="email"]').textContent=valid?'':'Masukkan alamat email yang valid.';
    if(!valid){form.elements.email.focus();return;}
    const demo=['client@kerjainaja.demo','provider@kerjainaja.demo'].includes(email);
    app.main.querySelector('#forgot-result').innerHTML=`<div class="notice" role="status"><strong>Ini hanya simulasi.</strong><p>Tidak ada email pengaturan ulang yang dikirim. ${demo?'Untuk akun demo bawaan, gunakan password <code>Demo1234</code>.':'Untuk akun yang baru dibuat, gunakan password yang kamu masukkan saat mendaftar di browser ini.'} Jika kehilangan akses, mulai lagi dengan akun demo atau atur ulang data demo melalui pengaturan.</p><a href="?page=login">Kembali ke halaman masuk</a></div>`;
  });
}

export function mountAuth(app) {
  const page=app.params.get('page')||'home';
  if(page==='login') login(app);
  else if(page==='register') register(app);
  else if(page==='onboarding') onboarding(app);
  else if(page==='forgot') forgot(app);
  else return false;
  return true;
}
