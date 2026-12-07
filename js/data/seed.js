// Fictional demonstration records. Every person and transaction below is invented.
const categories = [
  'Pemrograman & IT','Desain Grafis','Video & Animasi','Fotografi',
  'Penulisan & Penerjemahan','Data & Analisis','Edukasi & Konsultasi',
  'Pemasaran Digital','Audio & Musik','Bisnis & Administrasi'
];

const catalog = [
  ['Pembuatan Website Landing Page Responsif','Halaman promosi cepat yang nyaman dibuka lewat ponsel.','Pemrograman & IT',650000],
  ['Pengembangan Website Company Profile','Profil bisnis dengan halaman layanan, kontak, dan cerita merek.','Pemrograman & IT',1450000],
  ['Pembuatan Database MySQL','Rancangan tabel dan relasi untuk data operasional yang rapi.','Pemrograman & IT',800000],
  ['Perancangan UI/UX Aplikasi Mobile','Alur dan antarmuka aplikasi yang siap diuji kepada pengguna.','Pemrograman & IT',950000],
  ['Pembuatan Dashboard Data','Panel metrik interaktif untuk membaca kinerja usaha.','Pemrograman & IT',1200000],
  ['Audit Aksesibilitas Website','Temuan dan rekomendasi praktis untuk pengalaman web inklusif.','Pemrograman & IT',550000],
  ['Desain Logo Profesional untuk UMKM','Identitas visual sederhana yang mudah diterapkan di berbagai media.','Desain Grafis',450000],
  ['Desain Poster Event','Poster informatif yang kuat secara tipografi dan komposisi.','Desain Grafis',175000],
  ['Desain Konten Instagram','Paket konten visual konsisten untuk promosi bulanan.','Desain Grafis',350000],
  ['Desain Presentasi Profesional','Slide yang jelas untuk rapat, seminar, dan presentasi bisnis.','Desain Grafis',300000],
  ['Desain Kemasan Produk Lokal','Konsep kemasan yang mempertimbangkan informasi dan tampilan rak.','Desain Grafis',750000],
  ['Desain Buku Menu Digital','Menu dengan tata letak mudah dibaca untuk layar ponsel.','Desain Grafis',225000],
  ['Editing Video Reels dan TikTok','Video pendek dengan ritme, teks, dan musik sesuai pesan merek.','Video & Animasi',180000],
  ['Editing Video Dokumentasi Event','Rangkuman momen acara menjadi video yang runtut.','Video & Animasi',650000],
  ['Pembuatan Motion Graphic','Animasi informasi singkat untuk kampanye digital.','Video & Animasi',900000],
  ['Editing Video YouTube','Suntingan cerita panjang dengan audio dan warna yang konsisten.','Video & Animasi',500000],
  ['Subtitle dan Caption Video','Takarir akurat agar video mudah dipahami tanpa suara.','Video & Animasi',120000],
  ['Fotografi Produk','Foto katalog dengan pencahayaan bersih dan detail produk jelas.','Fotografi',650000],
  ['Dokumentasi Acara','Liputan foto momen penting untuk publikasi dan arsip.','Fotografi',1100000],
  ['Foto Profil Profesional','Potret profesional yang cocok untuk profil kerja.','Fotografi',250000],
  ['Retouch Foto Produk','Penyempurnaan warna dan latar tanpa mengubah karakter produk.','Fotografi',150000],
  ['Penulisan Artikel Website','Artikel orisinal dengan struktur mudah dibaca dan tujuan jelas.','Penulisan & Penerjemahan',250000],
  ['Proofreading Dokumen','Pemeriksaan ejaan, konsistensi istilah, dan alur kalimat.','Penulisan & Penerjemahan',125000],
  ['Penerjemahan Indonesia–Inggris','Terjemahan alami untuk materi bisnis dan komunikasi umum.','Penulisan & Penerjemahan',175000],
  ['Penulisan Naskah Video Pendek','Naskah ringkas dengan pembuka yang menarik dan ajakan yang relevan.','Penulisan & Penerjemahan',180000],
  ['Data Cleaning menggunakan Excel','Data siap analisis melalui validasi, deduplikasi, dan format seragam.','Data & Analisis',350000],
  ['Visualisasi Data','Grafik yang menjawab pertanyaan, bukan sekadar dekorasi.','Data & Analisis',450000],
  ['Analisis Data Penjualan','Ringkasan tren dan rekomendasi dari transaksi penjualan.','Data & Analisis',700000],
  ['Otomasi Laporan Spreadsheet','Template rumus yang mengurangi pekerjaan rekap berulang.','Data & Analisis',550000],
  ['Mentoring Dasar Pemrograman','Belajar konsep dan latihan bersama mentor, tanpa mengerjakan penilaian akademik.','Edukasi & Konsultasi',100000],
  ['Konsultasi Desain UI/UX','Umpan balik desain dan prioritas perbaikan untuk prototipe.','Edukasi & Konsultasi',175000],
  ['Tutor Bahasa Inggris','Sesi percakapan dan umpan balik sesuai tujuan belajar.','Edukasi & Konsultasi',90000],
  ['Mentoring Portofolio Kreatif','Tinjauan pilihan karya dan cara menjelaskan prosesnya.','Edukasi & Konsultasi',150000],
  ['Strategi Konten Media Sosial','Rencana tema, kanal, dan kalender konten yang realistis.','Pemasaran Digital',500000],
  ['Audit Instagram UMKM','Evaluasi profil, pesan, dan peluang perbaikan konten.','Pemasaran Digital',275000],
  ['Riset Kata Kunci SEO','Daftar topik pencarian dan maksud pengguna untuk konten situs.','Pemasaran Digital',400000],
  ['Penjadwalan Konten Bulanan','Kalender publikasi dan format materi yang siap dikerjakan tim.','Pemasaran Digital',350000],
  ['Pembuatan Jingle Singkat','Identitas suara sederhana untuk pembuka video atau podcast.','Audio & Musik',650000],
  ['Editing Audio Podcast','Suara lebih bersih dan level audio lebih nyaman didengar.','Audio & Musik',220000],
  ['Voice Over Bahasa Indonesia','Narasi jelas dan hangat untuk video penjelasan.','Audio & Musik',300000],
  ['Mixing Musik Demo','Penyeimbangan trek rekaman untuk presentasi karya.','Audio & Musik',500000],
  ['Penyusunan SOP Operasional','Langkah kerja tertulis agar proses tim lebih konsisten.','Bisnis & Administrasi',650000],
  ['Desain Template Proposal Bisnis','Struktur proposal yang membantu menyampaikan nilai penawaran.','Bisnis & Administrasi',375000],
  ['Riset Kompetitor UMKM','Pemetaan pesaing dan posisi produk dari sumber terbuka.','Bisnis & Administrasi',550000],
  ['Pembuatan Formulir Survei','Pertanyaan ringkas dan alur pengumpulan respons yang rapi.','Bisnis & Administrasi',200000],
  ['Administrasi Data Produk','Penataan katalog dan atribut produk untuk operasional toko.','Bisnis & Administrasi',300000],
  ['Transkripsi Wawancara','Teks wawancara dengan penanda pembicara dan waktu penting.','Penulisan & Penerjemahan',180000],
  ['Ilustrasi Ikon untuk Aplikasi','Ikon konsisten yang mendukung navigasi produk digital.','Desain Grafis',400000]
];

const people = [
  ['Nadia Putri','Universitas Indonesia','Desainer UI/UX','Depok',['Figma','Riset Pengguna']],
  ['Raka Pratama','Universitas Gadjah Mada','Pengembang Web','Yogyakarta',['JavaScript','HTML','CSS']],
  ['Alya Maharani','Universitas Padjadjaran','Desainer Grafis','Bandung',['Branding','Adobe Illustrator']],
  ['Dimas Saputra','Institut Teknologi Bandung','Analis Data','Bandung',['Excel','SQL','Visualisasi']],
  ['Salsa Rahma','Universitas Negeri Jakarta','Editor Video','Jakarta',['Premiere Pro','CapCut']],
  ['Bima Aditya','Universitas Airlangga','Fotografer Produk','Surabaya',['Fotografi','Lightroom']],
  ['Citra Lestari','Universitas Diponegoro','Penulis Konten','Semarang',['Penulisan','SEO']],
  ['Fajar Wibowo','Universitas Brawijaya','Spesialis Pemasaran Digital','Malang',['Strategi Konten','Analitik']],
  ['Maya Amelia','Universitas Pendidikan Indonesia','Tutor Bahasa','Bandung',['Bahasa Inggris','Mentoring']],
  ['Arif Nugroho','Universitas Sebelas Maret','Produser Audio','Surakarta',['Audio Editing','Voice Over']],
  ['Intan Safira','Universitas Hasanuddin','Konsultan Bisnis Muda','Makassar',['Riset Pasar','SOP']],
  ['Yoga Ramadhan','Politeknik Elektronika Negeri Surabaya','Pengembang Front-end','Surabaya',['Web','Aksesibilitas']]
];

const projectTitles = [
  ['Desain identitas visual untuk kedai kopi baru','Desain Grafis',1200000],
  ['Landing page acara komunitas teknologi','Pemrograman & IT',1800000],
  ['Video pendek promosi produk ramah lingkungan','Video & Animasi',850000],
  ['Foto katalog 25 produk kerajinan','Fotografi',1350000],
  ['Dashboard sederhana untuk laporan penjualan','Data & Analisis',2250000],
  ['Artikel blog seputar wisata lokal','Penulisan & Penerjemahan',750000],
  ['Rencana konten Instagram selama satu bulan','Pemasaran Digital',950000],
  ['Desain ulang alur reservasi aplikasi','Pemrograman & IT',2500000],
  ['Tata letak presentasi investor UMKM','Desain Grafis',650000],
  ['Editing empat episode podcast','Audio & Musik',1000000],
  ['Pemetaan kompetitor bisnis kuliner','Bisnis & Administrasi',1500000],
  ['Takarir bahasa Indonesia untuk video edukasi','Video & Animasi',600000],
  ['Sesi pendampingan dasar Excel untuk tim','Edukasi & Konsultasi',700000],
  ['Pembuatan formulir survei kepuasan pelanggan','Bisnis & Administrasi',500000],
  ['Foto profil tim untuk situs organisasi','Fotografi',1250000]
];

const iso = (day) => new Date(Date.UTC(2026, 9, 1 + day, 9)).toISOString();
const svgAvatar = (name, n) => {
  const initials = name.split(' ').map(x => x[0]).join('').slice(0,2);
  const palette = [['#dbece0','#13544e'],['#fce8d5','#7e4f20'],['#e6e4f5','#4c3e81'],['#dceafa','#345574']];
  const [bg,fg] = palette[n%palette.length];
  return 'data:image/svg+xml,'+encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="120" height="120"><rect width="120" height="120" rx="60" fill="'+bg+'"/><text x="60" y="72" text-anchor="middle" font-family="Arial" font-weight="700" font-size="34" fill="'+fg+'">'+initials+'</text></svg>');
};
const serviceArt = (n) => {
  const colors = [['#e7f1e7','#afceb3'],['#e8eff4','#b1cadc'],['#f7eee0','#dfc6a0'],['#f0e9ed','#d5b8c9']];
  const [a,b] = colors[n%colors.length];
  return 'data:image/svg+xml,'+encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="900" height="560"><defs><linearGradient id="g"><stop stop-color="'+a+'"/><stop offset="1" stop-color="'+b+'"/></linearGradient></defs><rect width="900" height="560" fill="url(#g)"/><circle cx="690" cy="110" r="155" fill="#fff" opacity=".38"/><rect x="100" y="120" width="540" height="320" rx="22" fill="#fff" opacity=".75"/><rect x="145" y="170" width="320" height="22" rx="11" fill="#13544e" opacity=".32"/><rect x="145" y="218" width="400" height="15" rx="8" fill="#13544e" opacity=".18"/><rect x="145" y="254" width="340" height="15" rx="8" fill="#13544e" opacity=".18"/><rect x="145" y="342" width="145" height="48" rx="24" fill="#108a00" opacity=".7"/></svg>');
};

export const CATEGORIES = categories;
export function makeSeed() {
  const users = [
    ...people.map((p,i) => ({id:'USR'+String(i+1).padStart(3,'0'),role:'provider',name:p[0],email:i===0?'provider@kerjainaja.demo':`talenta${i+1}@kerjainaja.demo`,avatar:svgAvatar(p[0],i),university:p[1],studyProgram:i%2?'Teknik Informatika':'Desain Komunikasi Visual',professionalTitle:p[2],bio:`Mahasiswa ${p[1]} yang membantu klien mewujudkan proyek ${p[2].toLowerCase()} dengan komunikasi jelas dan hasil terukur.`,biography:`Mahasiswa ${p[1]} yang membantu klien mewujudkan proyek ${p[2].toLowerCase()} dengan komunikasi jelas dan hasil terukur.`,skills:p[4],location:p[3],availability:'Tersedia',portfolio:[{title:`Proyek ${p[2]} untuk komunitas lokal`,description:'Hasil kerja kolaboratif untuk kebutuhan organisasi.',image:serviceArt(i)}],onboardingComplete:true,onboardingCompleted:true,createdAt:iso(i)})),
    ...['Andi Wijaya','Putri Laksmi','Kevin Hartono','Rani Kusuma','Farhan Aziz','Dewi Larasati'].map((name,i)=>({id:'USR'+String(i+13).padStart(3,'0'),role:'client',name,email:i===0?'client@kerjainaja.demo':`klien${i+1}@kerjainaja.demo`,avatar:svgAvatar(name,i+12),location:['Jakarta','Bandung','Surabaya'][i%3],bio:'Klien proyek kreatif dan digital.',interests:[categories[i],categories[(i+1)%10]],onboardingComplete:true,onboardingCompleted:true,createdAt:iso(i)}))
  ];
  const services = catalog.map(([title,shortDescription,category,price],i)=>{
    const providerIndex = ({'Pemrograman & IT':1,'Desain Grafis':2,'Video & Animasi':4,'Fotografi':5,'Penulisan & Penerjemahan':6,'Data & Analisis':3,'Edukasi & Konsultasi':8,'Pemasaran Digital':7,'Audio & Musik':9,'Bisnis & Administrasi':10})[category] ?? 0;
    const providerId='USR'+String((i===0 || i===3 || i===9 || i===30)?1:providerIndex+1).padStart(3,'0');
    const delivery=2+i%8;
    const image=`assets/images/category-${categories.indexOf(category)+1}.svg`;
    return {id:'SRV'+String(i+1).padStart(3,'0'),providerId,title,slug:title.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,''),category,subcategory:category,shortDescription,description:`${shortDescription} Saya akan memulai dengan memahami tujuan, menyiapkan rancangan awal, lalu menyempurnakan hasil berdasarkan umpan balik. Hasil akhir diserahkan dalam format yang disepakati sebelum pekerjaan dimulai.`,price,delivery,skills:users.find(u=>u.id===providerId)?.skills||[],tags:[category,...(users.find(u=>u.id===providerId)?.skills||[])],images:[image],image,packages:[{name:'Dasar',price,delivery,revisions:1,features:['Diskusi kebutuhan','Satu hasil akhir','Satu revisi']},{name:'Standar',price:Math.round(price*1.5/10000)*10000,delivery:delivery+2,revisions:2,features:['Diskusi dan konsep','Hasil akhir dan berkas sumber','Dua revisi']},{name:'Premium',price:Math.round(price*2.2/10000)*10000,delivery:delivery+4,revisions:3,features:['Konsultasi mendalam','Berkas sumber lengkap','Tiga revisi']}],requirements:['Ringkasan tujuan proyek','Materi atau referensi yang tersedia'],deliverables:['Berkas hasil sesuai paket'],faq:[{question:'Apakah ada revisi?',answer:'Ya, jumlah revisi mengikuti paket yang dipilih.'}],workType:'Remote',experienceLevel:'Menengah',status:'active',createdAt:iso(i%28),updatedAt:iso(i%28)};
  });
  const projects = projectTitles.map(([title,category,budget],i)=>({id:'PRJ'+String(i+1).padStart(3,'0'),clientId:'USR'+String(13+i%6).padStart(3,'0'),title,description:`Kami mencari mahasiswa berpengalaman untuk ${title.toLowerCase()}. Jelaskan pendekatan, contoh pekerjaan relevan, jadwal, dan hasil yang akan diserahkan. Komunikasi dilakukan secara daring dengan umpan balik pada setiap tahap.`,category,skills:[category],budget,budgetType:'Tetap',minimumBudget:Math.round(budget*.8/10000)*10000,maximumBudget:budget,duration:'1–2 minggu',deadline:new Date(Date.UTC(2027,0,10+i)).toISOString(),experienceLevel:'Menengah',workType:'Remote',screeningQuestions:['Ceritakan pengalaman serupa secara singkat.'],status:i===14?'closed':'open',createdAt:iso(i),updatedAt:iso(i)}));
  const statuses=['Menunggu Konfirmasi','Diterima','Dalam Pengerjaan','Menunggu Review','Revisi Diminta','Selesai','Ditolak','Dibatalkan','Dalam Pengerjaan','Menunggu Review'];
  const orders = statuses.map((status,i)=>{
    const service=services[[0,1,2,3,3,3,6,7,8,9][i]];
    return {id:'ORD'+String(i+1).padStart(3,'0'),clientId:i<6?'USR013':'USR'+String(13+i%6).padStart(3,'0'),providerId:service.providerId,serviceId:service.id,title:service.title,packageName:'Dasar',packageSnapshot:structuredClone(service.packages[0]),price:service.price,fee:0,total:service.price,status,requirements:`Kebutuhan untuk ${service.title.toLowerCase()} dan diskusi materi awal.`,deadline:new Date(Date.UTC(2027,0,10+i)).toISOString(),paymentSimulationStatus:'simulated',progress:status==='Selesai'?100:status==='Dalam Pengerjaan'?45:10,deliverables:status==='Menunggu Review'||status==='Selesai'?[{name:'Hasil pekerjaan',note:'Hasil simulasi diserahkan untuk ditinjau.',createdAt:iso(30+i)}]:[],revisions:status==='Revisi Diminta'?[{note:'Mohon perbaiki tipografi pada halaman utama.',createdAt:iso(35+i)}]:[],history:[{status:'Menunggu Konfirmasi',at:iso(25+i)}],activityTimeline:[{status:'Menunggu Konfirmasi',at:iso(25+i)}],createdAt:iso(25+i),updatedAt:iso(30+i)};
  });
  const reviews = Array.from({length:25},(_,i)=>{
    const service=services[i%services.length],id='ORD'+String(11+i).padStart(3,'0'),clientId='USR'+String(13+i%6).padStart(3,'0'),rating= i%7===0?4:5;
    orders.push({id,clientId,providerId:service.providerId,serviceId:service.id,title:service.title,packageName:'Dasar',packageSnapshot:structuredClone(service.packages[0]),price:service.price,fee:0,total:service.price,status:'Selesai',requirements:'Proyek demonstrasi yang telah diselesaikan.',deadline:iso(15+i),paymentSimulationStatus:'simulated',progress:100,deliverables:[{name:'Hasil akhir',createdAt:iso(18+i)}],revisions:[],history:[{status:'Selesai',at:iso(20+i)}],activityTimeline:[{status:'Selesai',at:iso(20+i)}],createdAt:iso(i),updatedAt:iso(20+i)});
    return {id:'REV'+String(i+1).padStart(3,'0'),orderId:id,serviceId:service.id,clientId,providerId:service.providerId,rating,communicationRating:5,qualityRating:rating,timelinessRating:rating,comment:['Komunikasi lancar dan hasil akhir sesuai kebutuhan.','Proses kerja rapi, revisi ditangani dengan baik.','Hasilnya membantu proyek kami berjalan lebih cepat.','Penjelasan jelas sejak awal sampai penyerahan.','Kualitas pekerjaan baik dan tenggat terpenuhi.'][i%5],createdAt:iso(21+i)};
  });
  const proposals=Array.from({length:12},(_,i)=>({id:'PRP'+String(i+1).padStart(3,'0'),projectId:projects[i%projects.length].id,providerId:i===0?'USR001':'USR'+String(i%12+1).padStart(3,'0'),amount:projects[i].budget,proposedPrice:projects[i].budget,delivery:'7 hari',estimatedDuration:'7 hari',message:'Saya memiliki pengalaman relevan dan dapat menyusun tahap kerja serta mengirim pembaruan rutin.',coverLetter:'Saya memiliki pengalaman relevan dan dapat menyusun tahap kerja serta mengirim pembaruan rutin.',status:'pending',createdAt:iso(i+20)}));
  const conversations=Array.from({length:6},(_,i)=>({id:'CNV'+String(i+1).padStart(3,'0'),participants:['USR'+String(13+i).padStart(3,'0'),'USR'+String(i+1).padStart(3,'0')],participantIds:['USR'+String(13+i).padStart(3,'0'),'USR'+String(i+1).padStart(3,'0')],relatedServiceId:services[i].id,updatedAt:iso(36+i),readStates:{}}));
  const messages=Array.from({length:30},(_,i)=>{const c=conversations[Math.floor(i/5)],senderId=c.participants[i%2];const text=['Halo, saya tertarik dengan layanan Anda.','Terima kasih. Bisa ceritakan kebutuhan proyeknya?','Saya ingin mulai minggu depan. Apakah tersedia?','Tersedia. Saya dapat mengirim rencana singkat lebih dahulu.','Baik, kita lanjutkan diskusinya di sini.'][i%5];return {id:'MSG'+String(i+1).padStart(3,'0'),conversationId:c.id,senderId,text,content:text,createdAt:iso(35+i),readBy:[senderId]};});
  const notifications=Array.from({length:15},(_,i)=>({id:'NTF'+String(i+1).padStart(3,'0'),userId:i%2?'USR001':'USR013',recipientId:i%2?'USR001':'USR013',text:i%2?'Ada pesan baru dari klien.':'Perkembangan terbaru pada proyek Anda.',title:i%2?'Pesan baru':'Pembaruan proyek',link:i%2?'?page=messages':'?page=orders',destination:i%2?'?page=messages':'?page=orders',read:i<5,isRead:i<5,createdAt:iso(35+i)}));
  return {users,services,projects,orders,proposals,reviews,conversations,messages,notifications,saved:[],drafts:[]};
}
