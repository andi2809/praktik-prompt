// Account surfaces share the same persisted data as the marketplace.
const E = (app, value) => app.e(value ?? "");
const href = (page, params = {}) =>
	`?${new URLSearchParams({ page, ...params })}`;
const stamp = (app, iso) => (iso ? app.date(iso) : "Baru saja");
const person = (id, app) => app.db.getById("users", id);
const initials = (name) =>
	(name || "?")
		.trim()
		.split(/\s+/)
		.slice(0, 2)
		.map((x) => x[0]?.toUpperCase() || "")
		.join("");

function protectedPage(app) {
	if (app.user) return false;
	app.main.innerHTML = `<section class="container section"><div class="card empty"><h1>Masuk untuk melihat akunmu</h1><p>Data percakapan, simpanan, dan pengaturan hanya tersedia untuk pemilik akun.</p><a class="btn btn-primary" href="${href("login")}">Masuk</a></div></section>`;
	app.auth();
	return true;
}

function saved(app) {
	if (protectedPage(app)) return;
	const userId = app.user.id;
	const tab = app.params.get("tab") === "project" ? "project" : "service";
	const all = app.db.getCollection("saved").filter((x) => x.userId === userId);
	const count = (type) => all.filter((x) => x.type === type).length;
	app.main.innerHTML = `<div class="container section"><div class="page-head"><div><span class="eyebrow">Koleksi pribadi</span><h1>Item tersimpan</h1><p class="muted">Temukan kembali jasa dan proyek yang menarik perhatianmu.</p></div></div>
    <div class="tabs" role="tablist" aria-label="Jenis item tersimpan"><a role="tab" aria-selected="${tab === "service"}" class="${tab === "service" ? "active" : ""}" href="${href("saved", { tab: "service" })}">Jasa tersimpan (${count("service")})</a><a role="tab" aria-selected="${tab === "project"}" class="${tab === "project" ? "active" : ""}" href="${href("saved", { tab: "project" })}">Proyek tersimpan (${count("project")})</a></div>
    <div class="toolbar"><label class="form-field"><span>Cari dalam simpanan</span><input id="saved-search" type="search" placeholder="Cari judul atau kategori"></label><label class="form-field"><span>Urutkan</span><select id="saved-sort"><option value="recent">Terbaru disimpan</option><option value="title">Judul A–Z</option></select></label></div><div id="saved-results"></div></div>`;
	const results = app.main.querySelector("#saved-results");
	const search = app.main.querySelector("#saved-search");
	const sort = app.main.querySelector("#saved-sort");
	function draw() {
		let items = all
			.filter((x) => x.type === tab)
			.map((x) => ({
				saved: x,
				item: app.db.getById(
					tab === "service" ? "services" : "projects",
					x.itemId,
				),
			}));
		const query = search.value.trim().toLocaleLowerCase("id");
		if (query)
			items = items.filter((x) =>
				`${x.item?.title || ""} ${x.item?.category || ""}`
					.toLocaleLowerCase("id")
					.includes(query),
			);
		if (sort.value === "title")
			items.sort((a, b) =>
				(a.item?.title || "").localeCompare(b.item?.title || "", "id"),
			);
		else items.reverse();
		results.innerHTML = items.length
			? `<div class="grid saved-grid">${items.map(({ saved: s, item: x }) => `<article class="card saved-card"><div class="card-body"><span class="badge">${tab === "service" ? "Jasa" : "Proyek"}</span><h2>${E(app, x?.title || "Item tidak tersedia")}</h2><p class="muted">${E(app, x?.category || "Informasi tidak tersedia")}</p><p>${x ? (tab === "service" ? app.money(x.price) : `Anggaran ${app.money(x.budget)}`) : ""}</p>${!x || (tab === "service" ? x.status !== "active" : x.status !== "open") ? `<p class="badge warning">${!x ? "Item telah dihapus" : "Tidak tersedia saat ini"}</p>` : ""}<div class="card-actions">${x ? `<a class="btn btn-outline" href="${href(tab === "service" ? "service" : "project", { id: x.id })}">Lihat detail</a>` : ""}<button class="btn btn-text remove-saved" type="button" data-id="${E(app, s.id)}" aria-label="Hapus ${E(app, x?.title || "item")} dari simpanan">Hapus</button></div></div></article>`).join("")}</div>`
			: `<div class="card empty"><h2>${query ? "Tidak ada hasil pencarian" : "Belum ada item tersimpan"}</h2><p>${query ? "Coba kata kunci lain." : `Simpan ${tab === "service" ? "jasa" : "proyek"} dari marketplace untuk melihatnya di sini.`}</p><a class="btn btn-primary" href="${href(tab === "service" ? "services" : "projects")}">Jelajahi ${tab === "service" ? "jasa" : "proyek"}</a></div>`;
	}
	search.addEventListener("input", draw);
	sort.addEventListener("change", draw);
	results.addEventListener("click", (event) => {
		const button = event.target.closest(".remove-saved");
		if (!button) return;
		app.db.removeRecord("saved", button.dataset.id);
		const i = all.findIndex((x) => x.id === button.dataset.id);
		if (i >= 0) all.splice(i, 1);
		app.toast("Item dihapus dari simpanan.");
		draw();
	});
	draw();
}

function messages(app) {
	if (protectedPage(app)) return;
	const userId = app.user.id;
	const targetId = app.params.get("user");
	const wanted = targetId && targetId !== userId ? person(targetId, app) : null;
	let activeId = app.params.get("id");
	let conversations = app.db
		.getCollection("conversations")
		.filter(
			(c) => Array.isArray(c.participants) && c.participants.includes(userId),
		);
	if (activeId && !conversations.some((c) => c.id === activeId))
		activeId = null;
	if (!activeId && wanted)
		activeId =
			conversations.find((c) => c.participants.includes(wanted.id))?.id || null;
	if (!activeId && !wanted)
		activeId =
			[...conversations].sort((a, b) =>
				(b.updatedAt || "").localeCompare(a.updatedAt || ""),
			)[0]?.id || null;
	let filter = "";
	const orderId = app.params.get("order");
	app.main.innerHTML = `<div class="container section"><div class="page-head"><div><span class="eyebrow">Ruang kerja</span><h1>Pesan</h1><p class="muted">Percakapan tersimpan di perangkat ini sebagai simulasi.</p></div></div><div class="messaging-layout"><aside class="card conversation-sidebar"><label class="form-field"><span class="sr-only">Cari percakapan</span><input id="conversation-search" type="search" placeholder="Cari percakapan"></label><div id="conversation-list"></div></aside><div class="card conversation-detail" id="conversation-detail"></div></div></div>`;
	const list = app.main.querySelector("#conversation-list");
	const panel = app.main.querySelector("#conversation-detail");
	const search = app.main.querySelector("#conversation-search");
	function other(c) {
		return person(
			c.participants.find((id) => id !== userId),
			app,
		);
	}
	function msgs(id) {
		return app.db
			.getCollection("messages")
			.filter((m) => m.conversationId === id)
			.sort((a, b) => (a.createdAt || "").localeCompare(b.createdAt || ""));
	}
	function drawList() {
		conversations = app.db
			.getCollection("conversations")
			.filter(
				(c) => Array.isArray(c.participants) && c.participants.includes(userId),
			)
			.sort((a, b) => (b.updatedAt || "").localeCompare(a.updatedAt || ""));
		const matching = conversations.filter((c) =>
			(other(c)?.name || "").toLocaleLowerCase("id").includes(filter),
		);
		list.innerHTML = matching.length
			? matching
					.map((c) => {
						const p = other(c);
						const ms = msgs(c.id);
						const last = ms.at(-1);
						const unread = ms.filter(
							(m) =>
								m.senderId !== userId && !m.read && !m.readBy?.includes(userId),
						).length;
						const peer = p?.name || "Akun tidak tersedia";
						const preview = last?.text || "Mulai percakapan";
						const label = `${peer}${unread ? `, ${unread} pesan belum dibaca` : ""}, pesan terakhir: ${preview.slice(0, 80)}`;
						return `<button class="conversation-item ${activeId === c.id ? "active" : ""}" type="button" data-conversation="${E(app, c.id)}" aria-label="${E(app, label)}"${activeId === c.id ? ' aria-current="true"' : ""}><span class="avatar" aria-hidden="true">${E(app, initials(p?.name))}</span><span class="conversation-info"><strong>${E(app, peer)}</strong><small>${E(app, preview.slice(0, 80))}</small></span><span class="conversation-meta"><small>${stamp(app, c.updatedAt)}</small>${unread ? `<b class="unread-count">${unread}</b>` : ""}</span></button>`;
					})
					.join("")
			: `<div class="empty"><p>${filter ? "Tidak ada percakapan yang cocok." : "Belum ada percakapan."}</p></div>`;
	}
	function drawPanel() {
		const c = conversations.find((x) => x.id === activeId);
		const recipient = c ? other(c) : wanted;
		if (!recipient) {
			panel.innerHTML = `<div class="empty"><h2>Belum ada percakapan terbuka</h2><p>Buka percakapan dari daftar, atau cari penyedia untuk memulai.</p><a class="btn btn-primary" href="${href("services")}">Cari penyedia</a></div>`;
			return;
		}
		const history = c ? msgs(c.id) : [];
		const unread = history.filter(
			(m) => m.senderId !== userId && !m.read && !m.readBy?.includes(userId),
		);
		unread.forEach((m) =>
			app.db.updateRecord("messages", m.id, { read: true }),
		);
		panel.innerHTML = `<div class="message-head"><div class="user-line"><span class="avatar">${E(app, initials(recipient.name))}</span><div><strong>${E(app, recipient.name)}</strong><small class="muted">${E(app, recipient.role === "provider" ? recipient.university || "Penyedia jasa" : "Klien")}</small></div></div><div class="card-actions">${recipient.role === "provider" ? `<a class="btn btn-outline btn-sm" href="${href("provider", { id: recipient.id })}">Lihat profil</a>` : ""}${orderId ? `<a class="btn btn-outline btn-sm" href="${href("order", { id: orderId })}">Lihat pesanan</a>` : ""}<button class="btn btn-text btn-sm" type="button" id="mark-read" aria-label="Tandai semua pesan di percakapan ini sudah dibaca">Tandai dibaca</button></div></div><div class="message-thread" id="message-thread" aria-live="polite">${
			history.length
				? history
						.map((m, i) => {
							const day = m.createdAt?.slice(0, 10);
							const previousDay = history[i - 1]?.createdAt?.slice(0, 10);
							return `${previousDay !== day ? `<div class="date-separator"><time datetime="${E(app, day || "")}">${stamp(app, m.createdAt)}</time></div>` : ""}<div class="bubble-row ${m.senderId === userId ? "mine" : "theirs"}"><div class="message-bubble"><p>${E(app, m.text).replace(/\n/g, "<br>")}</p>${m.attachment ? `<small>Lampiran: ${E(app, m.attachment.name)} (${E(app, m.attachment.size)} KB; hanya metadata)</small>` : ""}<time datetime="${E(app, m.createdAt || "")}">${new Date(m.createdAt).toLocaleTimeString("id-ID", { hour: "2-digit", minute: "2-digit" })}</time></div></div>`;
						})
						.join("")
				: `<div class="empty"><p>Belum ada pesan. Sampaikan kebutuhan proyekmu untuk memulai.</p></div>`
		}</div><form id="message-form" class="message-composer"><label class="sr-only" for="message-text">Tulis pesan</label><textarea id="message-text" rows="2" maxlength="3000" aria-describedby="message-hint file-label" placeholder="Tulis pesan"></textarea><p id="message-hint" class="muted small">Enter untuk mengirim, Shift+Enter untuk baris baru. Maksimal 3000 karakter.</p><div class="composer-actions"><button class="btn btn-outline btn-sm" type="button" id="message-file-button">Lampirkan file</button><input id="message-file" type="file" accept=".pdf,.png,.jpg,.jpeg,.doc,.docx" hidden><button class="btn btn-primary" type="submit">Kirim pesan</button></div><small id="file-label" class="muted" aria-live="polite">File hanya dicatat sebagai metadata demo.</small></form>`;
		panel.querySelector("#message-thread").scrollTop =
			panel.querySelector("#message-thread").scrollHeight;
		panel.querySelector("#mark-read").addEventListener("click", () => {
			(c ? msgs(c.id) : [])
				.filter(
					(m) =>
						m.senderId !== userId && !m.read && !m.readBy?.includes(userId),
				)
				.forEach((m) => app.db.updateRecord("messages", m.id, { read: true }));
			app.toast("Percakapan ditandai dibaca.");
			drawList();
		});
		const form = panel.querySelector("#message-form");
		const textarea = panel.querySelector("#message-text");
		const fileInput = panel.querySelector("#message-file");
		panel
			.querySelector("#message-file-button")
			.addEventListener("click", () => fileInput.click());
		fileInput.addEventListener("change", () => {
			const file = fileInput.files?.[0];
			panel.querySelector("#file-label").textContent = file
				? `${file.name} (${Math.ceil(file.size / 1024)} KB; hanya metadata)`
				: "File hanya dicatat sebagai metadata demo.";
		});
		textarea.addEventListener("keydown", (event) => {
			if (event.key === "Enter" && !event.shiftKey && !event.isComposing) {
				event.preventDefault();
				form.requestSubmit();
			}
		});
		form.addEventListener("submit", (event) => {
			event.preventDefault();
			const text = textarea.value.trim();
			const file = fileInput.files?.[0];
			if (!text) {
				app.toast("Tulis pesan sebelum mengirim.", "error");
				textarea.focus();
				return;
			}
			if (
				file &&
				(!/\.(pdf|png|jpe?g|docx?)$/i.test(file.name) ||
					file.size > 10 * 1024 * 1024)
			) {
				app.toast(
					"File harus PDF, gambar, atau dokumen maksimal 10 MB.",
					"error",
				);
				return;
			}
			try {
				const now = new Date().toISOString();
				let current = c;
				if (!current)
					current = app.db.createRecord("conversations", {
						participants: [userId, recipient.id],
						updatedAt: now,
						relatedOrderId: orderId || null,
					});
				app.db.createRecord("messages", {
					conversationId: current.id,
					senderId: userId,
					text,
					createdAt: now,
					read: false,
					...(file
						? {
								attachment: {
									name: file.name,
									size: Math.ceil(file.size / 1024),
									type: file.type,
								},
							}
						: {}),
				});
				app.db.updateRecord("conversations", current.id, { updatedAt: now });
				app.db.createNotification(
					recipient.id,
					`Pesan baru dari ${app.user.name}`,
					href("messages", { id: current.id }),
				);
				activeId = current.id;
				app.go("messages", { id: current.id });
			} catch {
				app.toast("Pesan belum tersimpan. Coba lagi.", "error");
			}
		});
		drawList();
	}
	list.addEventListener("click", (event) => {
		const b = event.target.closest("[data-conversation]");
		if (b) app.go("messages", { id: b.dataset.conversation });
	});
	search.addEventListener("input", () => {
		filter = search.value.trim().toLocaleLowerCase("id");
		drawList();
	});
	drawList();
	drawPanel();
}

function notifications(app) {
	if (protectedPage(app)) return;
	const userId = app.user.id;
	const tab = app.params.get("tab") === "unread" ? "unread" : "all";
	const all = app.db
		.getCollection("notifications")
		.filter((x) => x.userId === userId)
		.sort((a, b) => (b.createdAt || "").localeCompare(a.createdAt || ""));
	const items = all.filter((x) => tab === "all" || !x.read);
	const unreadCount = all.filter((x) => !x.read).length;
	app.main.innerHTML = `<div class="container section"><div class="page-head"><div><span class="eyebrow">Pembaruan akun</span><h1>Notifikasi</h1><p class="muted">${unreadCount} notifikasi belum dibaca</p></div><button class="btn btn-outline" id="read-all" type="button" ${unreadCount ? "" : "disabled"}>Tandai semua dibaca</button></div><div class="tabs" role="tablist" aria-label="Filter notifikasi"><a class="${tab === "all" ? "active" : ""}" role="tab" aria-selected="${tab === "all"}" href="${href("notifications", { tab: "all" })}">Semua (${all.length})</a><a class="${tab === "unread" ? "active" : ""}" role="tab" aria-selected="${tab === "unread"}" href="${href("notifications", { tab: "unread" })}">Belum dibaca (${unreadCount})</a></div><div class="notification-list">${
		items.length
			? items
					.map(
						(n) =>
							`<article class="card notification-row ${n.read ? "" : "unread"}"><div>${n.type && n.type !== "Info" ? `<span class="badge">${E(app, n.type)}</span>` : ""}${n.read ? "" : `<span class="badge"><svg width="8" height="8" viewBox="0 0 8 8" aria-hidden="true" focusable="false"><circle cx="4" cy="4" r="4" fill="currentColor"/></svg>Belum dibaca</span>`}<h2>${E(app, n.title || "Pembaruan aktivitas")}</h2><p>${E(app, n.description || n.text || "")}</p><small class="muted"><time datetime="${E(app, n.createdAt || "")}">${stamp(app, n.createdAt)}</time></small></div><div class="card-actions">${!n.read ? `<button class="btn btn-text" type="button" data-read="${E(app, n.id)}" aria-label="Tandai dibaca: ${E(app, n.title || "pembaruan aktivitas")}">Tandai dibaca</button>` : ""}${n.link ? `<button class="btn btn-outline" type="button" data-open="${E(app, n.id)}" aria-label="Buka: ${E(app, n.title || "pembaruan aktivitas")}">Buka</button>` : ""}</div></article>`,
					)
					.join("")
			: `<div class="card empty"><h2>${tab === "unread" ? "Semua notifikasi sudah dibaca" : "Belum ada notifikasi"}</h2><p>${tab === "unread" ? "Tidak ada notifikasi yang menunggu dibaca." : "Aktivitas pesanan, proyek, dan pesan akan muncul di sini."}</p><a class="btn btn-primary" href="${tab === "unread" ? href("notifications") : href(app.user.role === "provider" ? "provider-dashboard" : "client-dashboard")}">${tab === "unread" ? "Lihat semua notifikasi" : "Buka dashboard"}</a></div>`
	}</div></div>`;
	app.main.querySelector("#read-all").addEventListener("click", () => {
		all
			.filter((n) => !n.read)
			.forEach((n) =>
				app.db.updateRecord("notifications", n.id, { read: true }),
			);
		app.toast("Semua notifikasi ditandai dibaca.");
		app.render();
	});
	app.main
		.querySelector(".notification-list")
		.addEventListener("click", (event) => {
			const b = event.target.closest("[data-read],[data-open]");
			if (!b) return;
			const id = b.dataset.read || b.dataset.open;
			const n = all.find((x) => x.id === id);
			if (!n) return;
			if (!n.read) app.db.updateRecord("notifications", id, { read: true });
			if (b.dataset.open !== undefined && n.link) {
				try {
					const legacy =
						/^(home|services|projects|messages|orders|provider-orders|notifications)$/.test(
							n.link,
						)
							? `index.html?page=${n.link}`
							: n.link;
					const url = new URL(legacy, location.href);
					if (url.origin !== location.origin) throw new Error("external");
					location.href = url.href;
				} catch {
					app.toast("Tujuan notifikasi tidak tersedia.", "error");
					app.render();
				}
			} else app.render();
		});
}

function settings(app) {
	if (protectedPage(app)) return;
	const u = app.user;
	app.main.innerHTML = `<div class="container section"><div class="page-head"><div><span class="eyebrow">Akun ${u.role === "provider" ? "penyedia" : "klien"}</span><h1>Pengaturan akun</h1><p class="muted">Perubahan disimpan hanya di browser ini.</p></div><span id="dirty-label" class="badge sr-only" role="status" aria-live="polite"></span></div><div class="settings-layout"><nav class="card settings-nav" aria-label="Bagian pengaturan"><a href="#personal">Informasi pribadi</a>${u.role === "provider" ? `<a href="#professional">Profil profesional</a>` : ""}<a href="#preferences">Preferensi</a><a href="#demo">Data demonstrasi</a></nav><div class="settings-content"><form id="settings-form" class="card form-card"><h2 id="personal">Informasi pribadi</h2><div class="form-grid"><label class="form-field"><span>Nama lengkap *</span><input name="name" value="${E(app, u.name)}" minlength="2" maxlength="90" required></label><label class="form-field"><span>Email *</span><input name="email" type="email" value="${E(app, u.email)}" required></label><label class="form-field"><span>Lokasi</span><input name="location" value="${E(app, u.location)}" maxlength="100" placeholder="Jakarta"></label><label class="form-field"><span>Universitas</span><input name="university" value="${E(app, u.university)}" maxlength="120" placeholder="Nama kampus"></label></div><label class="form-field"><span>Tentang saya</span><textarea name="bio" rows="4" maxlength="600">${E(app, u.bio)}</textarea></label><label class="form-field"><span>URL foto profil (opsional)</span><input name="avatar" type="url" value="${E(app, u.avatar?.startsWith("http") ? u.avatar : "")}" placeholder="https://contoh.com/foto.jpg"><small>Gunakan tautan gambar publik. Tidak ada unggahan file ke server.</small></label>${u.role === "provider" ? `<h2 id="professional">Profil profesional</h2><label class="form-field"><span>Keahlian (pisahkan dengan koma)</span><input name="skills" value="${E(app, (u.skills || []).join(", "))}" placeholder="Desain grafis, Video editing"></label>` : ""}<h2 id="preferences">Preferensi</h2><label class="check-line"><input name="emailUpdates" type="checkbox" ${u.preferences?.emailUpdates ? "checked" : ""}> Ingatkan saya tentang pembaruan melalui tampilan demo (tidak mengirim email)</label><label class="check-line"><input name="notifications" type="checkbox" ${u.preferences?.notifications !== false ? "checked" : ""}> Tampilkan notifikasi aktivitas</label><div class="card-actions"><button class="btn btn-primary" type="submit">Simpan perubahan</button><button class="btn btn-outline" id="logout" type="button">Keluar</button></div></form><section class="card form-card" id="demo" aria-labelledby="demo-title"><h2 id="demo-title">Data demonstrasi</h2><p id="reset-demo-desc">Marketplace ini memakai penyimpanan lokal pada browser. Mengatur ulang data akan menghapus perubahan, akun baru, pesan, dan pesanan yang dibuat di perangkat ini. Tindakan ini tidak dapat dibatalkan setelah dikonfirmasi.</p><button class="btn btn-danger" id="reset-demo" type="button" aria-describedby="reset-demo-desc">Atur ulang data demo</button><p class="muted">Simulasi ini bukan penyimpanan aman untuk data sensitif. Transaksi pembayaran dan pengiriman email tidak dilakukan.</p></section></div></div></div>`;
	const form = app.main.querySelector("#settings-form");
	const dirty = app.main.querySelector("#dirty-label");
	let changed = false;
	const warn = (event) => {
		if (changed) {
			event.preventDefault();
			event.returnValue = "";
		}
	};
	form.addEventListener("input", () => {
		changed = true;
		dirty.textContent = "Perubahan belum disimpan";
		dirty.classList.remove("sr-only");
	});
	window.addEventListener("beforeunload", warn, { once: false });
	form.addEventListener("submit", (event) => {
		event.preventDefault();
		if (!form.reportValidity()) return;
		const f = new FormData(form),
			name = String(f.get("name") || "").trim(),
			email = String(f.get("email") || "")
				.trim()
				.toLowerCase();
		if (name.length < 2 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
			app.toast("Periksa nama dan alamat email.", "error");
			return;
		}
		if (
			app.db
				.getCollection("users")
				.some((x) => x.id !== u.id && x.email?.toLowerCase() === email)
		) {
			app.toast("Email sudah digunakan akun lain.", "error");
			return;
		}
		const avatar = String(f.get("avatar") || "").trim();
		if (avatar && !/^https:\/\//i.test(avatar)) {
			app.toast("URL foto harus menggunakan HTTPS.", "error");
			return;
		}
		try {
			const patch = {
				name,
				email,
				location: String(f.get("location") || "").trim(),
				university: String(f.get("university") || "").trim(),
				bio: String(f.get("bio") || "").trim(),
				avatar: avatar || u.avatar,
				preferences: {
					emailUpdates: f.has("emailUpdates"),
					notifications: f.has("notifications"),
				},
			};
			if (u.role === "provider")
				patch.skills = String(f.get("skills") || "")
					.split(",")
					.map((x) => x.trim())
					.filter(Boolean)
					.slice(0, 20);
			app.db.updateRecord("users", u.id, patch);
			changed = false;
			dirty.textContent = "";
			dirty.classList.add("sr-only");
			app.toast("Pengaturan berhasil disimpan.");
			app.render();
		} catch {
			app.toast("Perubahan belum tersimpan. Coba lagi.", "error");
		}
	});
	app.main.querySelector("#logout").addEventListener("click", () =>
		app.confirm("Keluar dari akun demo ini?", () => {
			changed = false;
			app.db.logout();
			app.go("home");
		}),
	);
	app.main.querySelector("#reset-demo").addEventListener("click", () =>
		app.confirm(
			"Atur ulang semua data demo di browser ini? Akun dan aktivitas tambahan akan terhapus.",
			() => {
				changed = false;
				app.db.resetDemoData();
				app.toast("Data demo berhasil diatur ulang.");
				app.go("home");
			},
		),
	);
}

export function mountAccount(app) {
	const page = app.params.get("page");
	if (page === "saved") saved(app);
	else if (page === "messages") messages(app);
	else if (page === "notifications") notifications(app);
	else if (page === "settings") settings(app);
	else return false;
	return true;
}
