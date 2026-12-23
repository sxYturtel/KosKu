/* ==========================================================================
   KosKu Full Web App — Login + Mode Penghuni + Mode Admin (Cross-Role Sync)
   Flat Matte Organic Minimalist Design System (Top Reference Layout)
   ========================================================================== */

const SESSION_KEY = 'kosku_active_session_v2';

const UI = {
  session: null,            // null (Login) | { role: 'ADMIN' | 'PENGHUNI', roomNo?, nama, username }
  loginRole: 'PENGHUNI',    // 'PENGHUNI' | 'ADMIN'
  showPassword: false,

  // Admin state
  adminTab: 'hunian',       // 'hunian' | 'keuangan'
  floorFilter: 'ALL',       // 'ALL' | '1' | '2'
  activeRoomNo: '103',
  searchOpen: false,
  searchQuery: '',
  financeFilter: 'ALL',     // 'ALL' | 'BELUM_BAYAR' | 'PERLU_VERIFIKASI' | 'LUNAS'
  financePeriodMode: 'MONTH', // 'MONTH' | 'YEAR'
  financeYear: new Date().getFullYear(),
  financeMonth: new Date().getMonth(),

  // Penghuni state
  penghuniTab: 'beranda',   // 'beranda' | 'tagihan' | 'tiket'
  penghuniTicketFilter: 'ALL', // 'ALL' | 'AKTIF' | 'SELESAI'
  selectedPayMethod: 'QRIS',
  selectedTicketPriority: 'NORMAL',

  // Shared modal/motion state
  activeSheet: null,
  wheelCooldown: 0,
  animTimers: [],
  stageResizeObserver: null,
};

const SVG = {
  logo: `<svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M3.5 10.7L12 3.5L20.5 10.7V19.5C20.5 20.3 19.8 21 19 21H14.8V15.2C14.8 14.1 13.9 13.2 12.8 13.2H11.2C10.1 13.2 9.2 14.1 9.2 15.2V21H5C4.2 21 3.5 20.3 3.5 19.5V10.7Z" fill="currentColor"/></svg>`,
  search: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="2.2"/><path d="M20 20L16.5 16.5" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/></svg>`,
  calendar: `<svg width="15" height="15" viewBox="0 0 24 24" fill="none"><rect x="3" y="5" width="18" height="16" rx="3" stroke="currentColor" stroke-width="2"/><path d="M8 3V7M16 3V7M3 10H21" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>`,
  chevUp: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M6 15L12 9L18 15" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  chevDown: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M6 9L12 15L18 9" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  chevLeft: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M15 18L9 12L15 6" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  chevRight: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M9 18L15 12L9 6" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  arrowRight: `<svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M5 12H19M19 12L13 6M19 12L13 18" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  close: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2.3" stroke-linecap="round"/></svg>`,
  checkCircle: `<svg width="26" height="26" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/><path d="M8.5 12.2L10.8 14.5L15.8 9.5" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  ticket: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M4 9C4 7.34 5.34 6 7 6H17C18.66 6 20 7.34 20 9V10.5C19.17 10.5 18.5 11.17 18.5 12C18.5 12.83 19.17 13.5 20 13.5V15C20 16.66 18.66 18 17 18H7C5.34 18 4 16.66 4 15V13.5C4.83 13.5 5.5 12.83 5.5 12C5.5 11.17 4.83 10.5 4 10.5V9Z" stroke="currentColor" stroke-width="2"/></svg>`,
  bell: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M18 15V10.5C18 7.2 15.3 4.5 12 4.5C8.7 4.5 6 7.2 6 10.5V15L4.5 17.5H19.5L18 15Z" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/><path d="M10 19.5C10.5 20.4 11.2 21 12 21C12.8 21 13.5 20.4 14 19.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>`,
  megaphone: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M4 11V13C4 14.1 4.9 15 6 15H8.5L15 19V5L8.5 9H6C4.9 9 4 9.9 4 11Z" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/><path d="M18 9.2C19.2 10.1 19.8 11 19.8 12C19.8 13 19.2 13.9 18 14.8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>`,
  user: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="8.5" r="4" stroke="currentColor" stroke-width="2"/><path d="M5 19.5C5.9 16.3 8.6 14.5 12 14.5C15.4 14.5 18.1 16.3 19 19.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>`,
  users: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><circle cx="9" cy="8.5" r="3.5" stroke="currentColor" stroke-width="2"/><path d="M3 19.5C3.8 16.6 6.1 15 9 15C11.9 15 14.2 16.6 15 19.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="16.5" cy="9.5" r="2.5" stroke="currentColor" stroke-width="1.8"/><path d="M16.5 15C18.6 15 20.3 16.2 21 18.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>`,
  lock: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none"><rect x="5" y="11" width="14" height="9" rx="2.5" stroke="currentColor" stroke-width="2"/><path d="M8.5 11V8C8.5 6.07 10.07 4.5 12 4.5C13.93 4.5 15.5 6.07 15.5 8V11" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>`,
  wallet: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><rect x="3" y="6" width="18" height="13" rx="3" stroke="currentColor" stroke-width="2"/><path d="M16 12.5H21" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="16.5" cy="12.5" r="1.2" fill="currentColor"/></svg>`,
  shirt: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M8.5 4.5L5 7L3 10.5L6.5 12V19.5H17.5V12L21 10.5L19 7L15.5 4.5C14.7 5.8 13.4 6.5 12 6.5C10.6 6.5 9.3 5.8 8.5 4.5Z" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"/></svg>`,
  spark: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M12 3L14.2 9.8L21 12L14.2 14.2L12 21L9.8 14.2L3 12L9.8 9.8L12 3Z" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"/></svg>`,
  bed: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M3 18V10C3 8.9 3.9 8 5 8H19C20.1 8 21 8.9 21 10V18M3 14H21M7 8V6.5C7 5.7 7.7 5 8.5 5H15.5C16.3 5 17 5.7 17 6.5V8" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/></svg>`,
  drop: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M12 3.5C12 3.5 6 10.2 6 14.5C6 17.8 8.7 20.5 12 20.5C15.3 20.5 18 17.8 18 14.5C18 10.2 12 3.5 12 3.5Z" stroke="currentColor" stroke-width="1.9" stroke-linejoin="round"/></svg>`,
  logout: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none"><path d="M15 4H18.5C19.3 4 20 4.7 20 5.5V18.5C20 19.3 19.3 20 18.5 20H15M10 16.5L14.5 12L10 7.5M14.5 12H4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  qrisMock: `<svg viewBox="0 0 80 80" width="100%" height="100%" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="4" y="4" width="22" height="22" rx="4" stroke="#181C19" stroke-width="4"/><rect x="11" y="11" width="8" height="8" rx="1.5" fill="#4F7256"/><rect x="54" y="4" width="22" height="22" rx="4" stroke="#181C19" stroke-width="4"/><rect x="61" y="11" width="8" height="8" rx="1.5" fill="#4F7256"/><rect x="4" y="54" width="22" height="22" rx="4" stroke="#181C19" stroke-width="4"/><rect x="11" y="61" width="8" height="8" rx="1.5" fill="#4F7256"/><rect x="34" y="6" width="6" height="6" rx="1.5" fill="#181C19"/><rect x="42" y="14" width="6" height="6" rx="1.5" fill="#181C19"/><rect x="34" y="24" width="12" height="6" rx="1.5" fill="#4F7256"/><rect x="6" y="34" width="14" height="6" rx="1.5" fill="#181C19"/><rect x="26" y="36" width="10" height="10" rx="2" fill="#4F7256"/><rect x="42" y="34" width="12" height="6" rx="1.5" fill="#181C19"/><rect x="60" y="34" width="14" height="6" rx="1.5" fill="#181C19"/><rect x="34" y="52" width="8" height="8" rx="2" fill="#181C19"/><rect x="48" y="48" width="12" height="12" rx="2" fill="#4F7256"/><rect x="66" y="48" width="8" height="14" rx="2" fill="#181C19"/><rect x="36" y="66" width="14" height="8" rx="2" fill="#181C19"/><rect x="56" y="66" width="18" height="8" rx="2" fill="#4F7256"/></svg>`,
};

function esc(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function clearAnimTimers() {
  UI.animTimers.forEach(id => clearTimeout(id));
  UI.animTimers = [];
}

function syncSessionFromServer() {
  UI.session = KosKuData.state?.session || null;
  if (KosKuData.state?.activeYear != null && UI._periodInitialized !== true) {
    UI.financeYear = KosKuData.state.activeYear;
    UI.financeMonth = KosKuData.state.activeMonth;
    UI._periodInitialized = true;
  }
}

function loginAs(sessionObj) {
  UI.session = sessionObj;
  UI.searchOpen = false;
  UI.searchQuery = '';
  closeBottomSheet();
  showToast(
    sessionObj.role === 'ADMIN'
      ? `Masuk sebagai Admin (${sessionObj.nama})`
      : `Halo ${sessionObj.nama.split(' ')[0]}! Masuk ke Kamar ${sessionObj.roomNo || '-'}`
  );
  renderApp();
}

async function logoutToLogin() {
  await KosKuData.logout();
  UI.session = null;
  UI.searchOpen = false;
  UI.searchQuery = '';
  closeBottomSheet();
  showToast('Berhasil keluar dari akun.');
  renderApp();
}

function showToast(message, variant = 'default') {
  const stack = document.getElementById('toast-stack');
  const el = document.createElement('div');
  el.className = `toast-item ${variant === 'terracotta' ? 'terracotta' : ''}`;
  el.innerHTML = `<span class="status-dot" style="background:#EAE6B8"></span><span>${esc(message)}</span>`;
  stack.appendChild(el);
  setTimeout(() => {
    el.classList.add('leaving');
    setTimeout(() => el.remove(), 220);
  }, 2800);
}

// ==========================================================================
// Shared Helpers
// ==========================================================================

function getFilteredRoomsForHunian() {
  const q = UI.searchQuery.trim().toLowerCase();
  return KosKuData.state.rooms.filter(r => {
    const matchFloor = UI.floorFilter === 'ALL' || String(r.lantai) === UI.floorFilter;
    if (!matchFloor) return false;
    if (!q) return true;
    const nama = r.penghuni ? r.penghuni.nama.toLowerCase() : 'kamar kosong tersedia';
    return r.nomor.toLowerCase().includes(q) || nama.includes(q) || r.tipe.toLowerCase().includes(q);
  });
}

function getFilteredBills() {
  const q = UI.searchQuery.trim().toLowerCase();
  return KosKuData.getBillsForSelection(UI.financeYear, UI.financeMonth, UI.financePeriodMode).filter(({ room, bill }) => {
    const matchStatus = UI.financeFilter === 'ALL' || bill.status === UI.financeFilter;
    if (!matchStatus) return false;
    if (!q) return true;
    return room.nomor.toLowerCase().includes(q)
      || room.penghuni.nama.toLowerCase().includes(q)
      || String(bill.periode || '').toLowerCase().includes(q);
  });
}

function getSelectedPeriodShortLabel() {
  return UI.financePeriodMode === 'YEAR'
    ? `Tahun ${UI.financeYear}`
    : formatPeriodShort(UI.financeYear, UI.financeMonth);
}

function getSelectedPeriodFullLabel() {
  return UI.financePeriodMode === 'YEAR'
    ? `TAHUN ${UI.financeYear}`
    : formatPeriodLabel(UI.financeYear, UI.financeMonth);
}

function stepFinancePeriod(delta) {
  if (UI.financePeriodMode === 'YEAR') {
    UI.financeYear += delta;
  } else {
    let nextMonth = UI.financeMonth + delta;
    if (nextMonth < 0) {
      nextMonth = 11;
      UI.financeYear -= 1;
    } else if (nextMonth > 11) {
      nextMonth = 0;
      UI.financeYear += 1;
    }
    UI.financeMonth = nextMonth;
  }
  syncAdminPeriodPillLabel();
  updateHeaderCountersOnly();
  renderAdminKeuangan('');
}

function syncAdminPeriodPillLabel() {
  const slot = document.getElementById('header-context-slot');
  if (slot && UI.session?.role === 'ADMIN' && UI.adminTab === 'keuangan') {
    slot.innerHTML = buildAdminHeaderContextSlot();
    bindPeriodPillButton();
  }
}

function ensureValidActiveRoom(rooms) {
  if (!rooms.length) return null;
  const exists = rooms.some(r => r.nomor === UI.activeRoomNo);
  if (!exists) UI.activeRoomNo = rooms[Math.min(2, rooms.length - 1)].nomor;
  return rooms.find(r => r.nomor === UI.activeRoomNo) || rooms[0];
}

function getBillingStatusDisplay(tagihan) {
  if (!tagihan) return { label: 'Belum Ada Tagihan', dot: 'muted', pillClass: '' };
  if (tagihan.status === 'LUNAS') return { label: `Lunas ${tagihan.periode || ''}`.trim(), dot: 'sage', pillClass: 'sage-muted' };
  if (tagihan.status === 'PERLU_VERIFIKASI') return { label: 'Menunggu Verifikasi', dot: 'charcoal', pillClass: 'cream-solid' };
  return { label: 'Belum Bayar', dot: 'terracotta', pillClass: 'terracotta-soft' };
}

function syncShellAttrs() {
  const shell = document.getElementById('app-shell');
  if (!shell) return;
  if (!UI.session) {
    shell.setAttribute('data-mode', 'login');
    shell.removeAttribute('data-tab');
  } else if (UI.session.role === 'ADMIN') {
    shell.setAttribute('data-mode', 'admin');
    shell.setAttribute('data-tab', UI.adminTab);
  } else {
    shell.setAttribute('data-mode', 'penghuni');
    shell.setAttribute('data-tab', UI.penghuniTab);
  }
}

// ==========================================================================
// 1. LOGIN SCREEN (Penghuni & Admin + 1-Tap Demo + Register / Forgot Sheets)
// ==========================================================================

function renderLoginScreen() {
  clearAnimTimers();
  if (UI.stageResizeObserver) {
    UI.stageResizeObserver.disconnect();
    UI.stageResizeObserver = null;
  }

  syncShellAttrs();
  document.getElementById('app-header').innerHTML = '';
  const main = document.getElementById('app-main');

  const isAdminRole = UI.loginRole === 'ADMIN';
  const demoAccs = KosKuData.state.demoAccounts || [];
  const kosInfo = KosKuData.getKosInfo();
  const defaultUser = isAdminRole ? (KosKuData.state.adminAccount?.username || 'admin') : (demoAccs[0]?.username || '');
  const defaultPass = isAdminRole ? 'admin123' : (demoAccs.length > 0 ? '123' : '');

  const demoListHtml = isAdminRole
    ? `
      <button type="button" class="demo-account-chip" data-demo-login="ADMIN:admin:admin123">
        <div class="demo-chip-left">
          <span class="demo-chip-circle">AD</span>
          <div>
            <span class="demo-chip-name">${esc(KosKuData.state.adminAccount?.nama || 'Admin KosKu')}</span>
            <span class="demo-chip-meta">Admin Kos • username: admin • sandi: admin123</span>
          </div>
        </div>
        <span class="demo-chip-arrow">Masuk →</span>
      </button>
    `
    : (demoAccs.length > 0 ? demoAccs.map(a => `
      <button type="button" class="demo-account-chip" data-demo-login="PENGHUNI:${esc(a.username)}:123">
        <div class="demo-chip-left">
          <span class="demo-chip-circle tabular">${esc(a.roomNo)}</span>
          <div>
            <span class="demo-chip-name">${esc(a.nama)}</span>
            <span class="demo-chip-meta">${esc(a.tipe)} • @${esc(a.username)} • sandi: 123</span>
          </div>
        </div>
        <span class="demo-chip-arrow">Masuk →</span>
      </button>
    `).join('') : `
      <p style="font-size:12px;color:var(--muted-gray);padding:4px 2px;">Masuk dengan username penghuni yang didaftarkan Admin.</p>
    `);

  main.innerHTML = `
    <div class="login-wrapper">
      <!-- Left / Top Sculptural Deep Sage Hero -->
      <section class="login-hero-pane">
        <div class="login-arc-decor-ring" aria-hidden="true"></div>
        <div class="login-arc-decor" aria-hidden="true"></div>

        <div class="login-hero-top">
          <div class="login-brand-row">
            <div class="brand-group">
              <div class="brand-mark" style="background:var(--cream);color:var(--sage-deep);">${SVG.logo}</div>
              <span class="brand-name" style="color:var(--offwhite);">${esc(kosInfo.nama_kos || 'KosKu')}</span>
            </div>
            <span class="brand-badge" style="background:var(--sage-semi);color:var(--cream);">${esc(KosKuData.state.periodeAktif || 'KosKu')}</span>
          </div>

          <span class="login-framed-eyebrow">${esc(kosInfo.tagline || 'PORTAL HUNIAN & TAGIHAN')}</span>
          <h1 class="login-headline">Kelola & Huni Kos Lebih Tenang.</h1>
          <p class="login-subcopy">
            Satu aplikasi matte minimalis untuk bayar sewa, pantau struk, ajukan komplain kerusakan, dan kelola kamar secara sinkron.
          </p>
        </div>

        <div class="login-highlights">
          <div class="login-highlight-item">
            <span class="login-highlight-num">1</span>
            <div class="login-highlight-text">
              <strong>Pembayaran & Struk Digital</strong>
              <span>Transfer BCA, QRIS instan, atau tunai terverifikasi otomatis.</span>
            </div>
          </div>
          <div class="login-highlight-item">
            <span class="login-highlight-num">2</span>
            <div class="login-highlight-text">
              <strong>Tiket Komplain & Layanan Kamar</strong>
              <span>Lapor kerusakan darurat atau pesan laundry langsung dari HP.</span>
            </div>
          </div>
          <div class="login-highlight-item">
            <span class="login-highlight-num">3</span>
            <div class="login-highlight-text">
              <strong>Sinkronisasi Real-Time Admin</strong>
              <span>Semua perubahan tiket & pembayaran langsung tersinkron dua arah.</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Right / Bottom Off-White Form Sheet -->
      <section class="login-form-pane">
        <div class="login-form-inner">
          <div>
            <h2 style="font-size:22px;font-weight:800;color:var(--charcoal);letter-spacing:-0.02em;">Masuk ke Akun</h2>
            <p style="font-size:13px;font-weight:600;color:var(--muted-gray);margin-top:3px;">
              Pilih peran untuk masuk ke dashboard KosKu kamu.
            </p>
          </div>

          <div class="login-role-switch" data-role="${UI.loginRole}" role="tablist">
            <span class="login-role-thumb" aria-hidden="true"></span>
            <button type="button" class="login-role-btn ${UI.loginRole === 'PENGHUNI' ? 'active' : ''}" data-login-role="PENGHUNI">Penghuni</button>
            <button type="button" class="login-role-btn ${UI.loginRole === 'ADMIN' ? 'active' : ''}" data-login-role="ADMIN">Admin Kos</button>
          </div>

          <div id="login-error-banner" class="login-error-banner"></div>

          <form id="login-form" class="form-stack" novalidate>
            <div class="field-group">
              <label class="field-label" for="login-username">${isAdminRole ? 'Username Admin' : 'Username atau Nomor Kamar'}</label>
              <div class="matte-input-wrap">
                ${SVG.user}
                <input
                  id="login-username"
                  class="matte-input"
                  type="text"
                  placeholder="${isAdminRole ? 'contoh: admin' : 'contoh: raissa atau 103'}"
                  value="${defaultUser}"
                  autocomplete="username"
                />
              </div>
            </div>

            <div class="field-group">
              <label class="field-label" for="login-password">Kata Sandi</label>
              <div class="matte-input-wrap">
                ${SVG.lock}
                <input
                  id="login-password"
                  class="matte-input"
                  type="${UI.showPassword ? 'text' : 'password'}"
                  placeholder="Masukkan kata sandi"
                  value="${defaultPass}"
                  autocomplete="current-password"
                />
                <button type="button" class="pw-toggle-btn" id="btn-toggle-pw">${UI.showPassword ? 'Sembunyi' : 'Lihat'}</button>
              </div>
            </div>

            <div class="login-options-row">
              <label class="check-label">
                <input type="checkbox" checked />
                <span>Ingat sesi ini</span>
              </label>
              <button type="button" class="text-link-btn" id="btn-forgot-pw">Lupa sandi?</button>
            </div>

            <button type="submit" class="btn-primary-matte">
              <span>Masuk sebagai ${isAdminRole ? 'Admin Kos' : 'Penghuni'}</span>
              ${SVG.arrowRight}
            </button>
          </form>

          <div class="demo-accounts-box">
            <span class="demo-box-title">Akses Cepat Demo (1 Klik • Sandi: ${defaultPass})</span>
            <div class="demo-chips-grid">
              ${demoListHtml}
            </div>
          </div>

          <div class="login-bottom-register">
            Calon penghuni baru?
            <button type="button" class="text-link-btn" id="btn-open-register">Ajukan Sewa Kamar</button>
          </div>
        </div>
      </section>
    </div>
  `;

  // Bind login events
  document.querySelectorAll('[data-login-role]').forEach(btn => {
    btn.addEventListener('click', () => {
      if (UI.loginRole === btn.dataset.loginRole) return;
      UI.loginRole = btn.dataset.loginRole;
      renderLoginScreen();
    });
  });

  document.getElementById('btn-toggle-pw')?.addEventListener('click', () => {
    UI.showPassword = !UI.showPassword;
    const inp = document.getElementById('login-password');
    const btn = document.getElementById('btn-toggle-pw');
    if (inp) inp.type = UI.showPassword ? 'text' : 'password';
    if (btn) btn.textContent = UI.showPassword ? 'Sembunyi' : 'Lihat';
  });

  document.getElementById('login-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const u = document.getElementById('login-username')?.value || '';
    const p = document.getElementById('login-password')?.value || '';
    const errEl = document.getElementById('login-error-banner');

    const res = await KosKuData.authenticate(UI.loginRole, u, p);
    if (!res.ok || !KosKuData.state.session) {
      if (errEl) {
        errEl.textContent = res.error || 'Username atau kata sandi salah.';
        errEl.classList.add('show');
      }
      return;
    }
    syncSessionFromServer();
    loginAs(UI.session);
  });

  document.querySelectorAll('[data-demo-login]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const [role, user, pw] = btn.dataset.demoLogin.split(':');
      const res = await KosKuData.authenticate(role, user, pw || '123');
      if (res.ok && KosKuData.state.session) {
        syncSessionFromServer();
        loginAs(UI.session);
      } else {
        showToast(res.error || 'Gagal masuk akun demo.', 'terracotta');
      }
    });
  });

  document.getElementById('btn-forgot-pw')?.addEventListener('click', () => {
    openBottomSheet({ type: 'forgot-pw' });
  });

  document.getElementById('btn-open-register')?.addEventListener('click', () => {
    openBottomSheet({ type: 'register-room' });
  });
}

// ==========================================================================
// 2. HEADER RENDERER (ADMIN 2-TAB & PENGHUNI 3-TAB)
// ==========================================================================

function renderHeader() {
  syncShellAttrs();
  if (!UI.session) return;
  if (UI.session.role === 'ADMIN') renderAdminHeader();
  else renderPenghuniHeader();
}

function renderAdminHeader() {
  const header = document.getElementById('app-header');
  const fin = KosKuData.getFinanceSummaryForPeriod(UI.financeYear, UI.financeMonth, UI.financePeriodMode);
  const totalRoomsCount = KosKuData.state.rooms.length;

  header.innerHTML = `
    <div class="header-top-row">
      <div class="brand-group">
        <div class="brand-mark" aria-hidden="true">${SVG.logo}</div>
        <div class="brand-title-wrap">
          <span class="brand-name">KosKu</span>
          <span class="brand-badge">Admin</span>
        </div>
      </div>

      <div class="header-actions">
        <button type="button" class="icon-circle-btn ${UI.searchOpen ? 'active' : ''}" id="btn-toggle-search" aria-label="Cari kamar atau penghuni" title="Cari">${SVG.search}</button>
        <button type="button" class="icon-circle-btn" id="btn-open-tenants" aria-label="Kelola penghuni" title="Kelola & Hapus Penghuni">${SVG.users}</button>
        <button type="button" class="icon-circle-btn" id="btn-open-broadcast" aria-label="Kirim pengumuman kos" title="Kirim Pengumuman">${SVG.megaphone}</button>

        <div id="header-context-slot">
          ${buildAdminHeaderContextSlot()}
        </div>

        <button type="button" class="avatar-circle-btn" id="btn-open-profile" aria-label="Profil & ganti akun" title="Profil Admin / Ganti Mode">
          ${getInitials(UI.session.nama)}
        </button>
      </div>
    </div>

    <div class="search-bar-wrap ${UI.searchOpen ? 'open' : ''}">
      <div class="header-search-bar">
        ${SVG.search}
        <input
          type="text"
          id="header-search-input"
          class="header-search-input"
          placeholder="${UI.adminTab === 'hunian' ? 'Cari nomor kamar atau nama penghuni...' : 'Cari nama penghuni atau kamar...'}"
          value="${esc(UI.searchQuery)}"
          autocomplete="off"
        />
        ${UI.searchQuery ? `<button type="button" class="search-clear-btn" id="btn-clear-search" aria-label="Hapus pencarian">×</button>` : ''}
      </div>
    </div>

    <nav class="main-tabs-bar" data-active-tab="${UI.adminTab}" role="tablist" aria-label="Navigasi utama admin">
      <span class="main-tab-thumb" aria-hidden="true"></span>
      <button type="button" role="tab" aria-selected="${UI.adminTab === 'hunian'}" class="main-tab-btn ${UI.adminTab === 'hunian' ? 'active' : ''}" data-admin-tab="hunian">
        <span>Hunian</span>
        <span class="tab-counter tabular">${totalRoomsCount}</span>
      </button>
      <button type="button" role="tab" aria-selected="${UI.adminTab === 'keuangan'}" class="main-tab-btn ${UI.adminTab === 'keuangan' ? 'active' : ''}" data-admin-tab="keuangan">
        <span>Keuangan</span>
        <span class="tab-counter tabular ${fin.pendingCount > 0 ? 'alert' : ''}">${fin.pendingCount}</span>
      </button>
    </nav>
  `;

  bindAdminHeaderEvents();
}

function buildAdminHeaderContextSlot() {
  if (UI.adminTab === 'hunian') {
    const floors = KosKuData.getAvailableFloors();
    return `
      <div class="floor-filter-group" role="group" aria-label="Filter lantai">
        ${floors.map(fl => `
          <button type="button" class="floor-pill ${UI.floorFilter === fl ? 'active' : ''}" data-floor="${esc(fl)}">Lt. ${esc(fl)}</button>
        `).join('')}
        <button type="button" class="floor-pill ${UI.floorFilter === 'ALL' ? 'active' : ''}" data-floor="ALL">Semua</button>
      </div>
    `;
  }
  return `
    <button type="button" class="period-pill-btn" id="btn-open-period-picker" title="Pilih bulan atau tahun laporan">
      ${SVG.calendar}
      <span class="tabular">${esc(getSelectedPeriodShortLabel())}</span>
      ${SVG.chevDown}
    </button>
  `;
}

function bindPeriodPillButton() {
  document.getElementById('btn-open-period-picker')?.addEventListener('click', () => {
    openBottomSheet({
      type: 'period-picker',
      draftYear: UI.financeYear,
      draftMode: UI.financePeriodMode,
    });
  });
}

function bindFloorButtons() {
  document.querySelectorAll('[data-floor]').forEach(fb => {
    fb.addEventListener('click', () => {
      if (UI.floorFilter === fb.dataset.floor) return;
      UI.floorFilter = fb.dataset.floor;
      document.querySelectorAll('[data-floor]').forEach(x => x.classList.toggle('active', x.dataset.floor === UI.floorFilter));
      renderMain(false);
    });
  });
}

function updateHeaderCountersOnly() {
  if (!UI.session) return;
  if (UI.session.role === 'ADMIN') {
    const fin = KosKuData.getFinanceSummaryForPeriod(UI.financeYear, UI.financeMonth, UI.financePeriodMode);
    const finCounter = document.querySelector('[data-admin-tab="keuangan"] .tab-counter');
    if (finCounter) {
      finCounter.textContent = String(fin.pendingCount);
      finCounter.classList.toggle('alert', fin.pendingCount > 0);
    }
  } else {
    renderPenghuniHeader();
  }
}

function bindAdminHeaderEvents() {
  document.getElementById('btn-toggle-search')?.addEventListener('click', () => {
    UI.searchOpen = !UI.searchOpen;
    document.getElementById('btn-toggle-search')?.classList.toggle('active', UI.searchOpen);
    document.querySelector('.search-bar-wrap')?.classList.toggle('open', UI.searchOpen);

    if (!UI.searchOpen && UI.searchQuery) {
      UI.searchQuery = '';
      const inp = document.getElementById('header-search-input');
      if (inp) inp.value = '';
      document.getElementById('btn-clear-search')?.remove();
      renderMain(false);
    }
    if (UI.searchOpen) setTimeout(() => document.getElementById('header-search-input')?.focus(), 100);
  });

  document.getElementById('btn-open-tenants')?.addEventListener('click', () => {
    openBottomSheet({ type: 'tenants', query: '' });
  });

  document.getElementById('btn-open-broadcast')?.addEventListener('click', () => {
    openBottomSheet({ type: 'broadcast' });
  });

  document.getElementById('btn-open-profile')?.addEventListener('click', () => {
    openBottomSheet({ type: 'profile' });
  });

  const searchInput = document.getElementById('header-search-input');
  if (searchInput) {
    searchInput.addEventListener('input', (e) => {
      UI.searchQuery = e.target.value;
      renderMain(false);
      const hasClear = document.getElementById('btn-clear-search');
      if (UI.searchQuery && !hasClear) {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'search-clear-btn';
        btn.id = 'btn-clear-search';
        btn.textContent = '×';
        btn.addEventListener('click', () => {
          UI.searchQuery = '';
          searchInput.value = '';
          btn.remove();
          renderMain(false);
        });
        searchInput.parentElement.appendChild(btn);
      } else if (!UI.searchQuery && hasClear) {
        hasClear.remove();
      }
    });
  }

  document.getElementById('btn-clear-search')?.addEventListener('click', () => {
    UI.searchQuery = '';
    const inp = document.getElementById('header-search-input');
    if (inp) inp.value = '';
    document.getElementById('btn-clear-search')?.remove();
    renderMain(false);
  });

  bindFloorButtons();
  bindPeriodPillButton();

  document.querySelectorAll('[data-admin-tab]').forEach(btn => {
    btn.addEventListener('click', () => {
      const target = btn.dataset.adminTab;
      if (target === UI.adminTab) return;
      UI.adminTab = target;
      syncShellAttrs();

      const nav = document.querySelector('.main-tabs-bar');
      if (nav) nav.setAttribute('data-active-tab', target);
      document.querySelectorAll('[data-admin-tab]').forEach(t => {
        const isAct = t.dataset.adminTab === target;
        t.classList.toggle('active', isAct);
        t.setAttribute('aria-selected', String(isAct));
      });

      const slot = document.getElementById('header-context-slot');
      if (slot) {
        slot.innerHTML = buildAdminHeaderContextSlot();
        bindFloorButtons();
        bindPeriodPillButton();
      }

      const inp = document.getElementById('header-search-input');
      if (inp) inp.placeholder = target === 'hunian' ? 'Cari nomor kamar atau nama penghuni...' : 'Cari nama penghuni atau kamar...';

      renderMain(true);
    });
  });
}

function renderPenghuniHeader() {
  const header = document.getElementById('app-header');
  const room = KosKuData.getRoomByNo(UI.session.roomNo);
  const kosName = KosKuData.getKosInfo().nama_kos || 'KosKu';

  if (!room) {
    const unreadCount = KosKuData.getUnreadNotifCount('');
    header.innerHTML = `
      <div class="header-top-row">
        <div class="brand-group">
          <div class="brand-mark" aria-hidden="true">${SVG.logo}</div>
          <div class="brand-title-wrap">
            <span class="brand-name">${esc(kosName)}</span>
            <span class="brand-badge">Belum Ada Kamar</span>
          </div>
        </div>
        <div class="header-actions">
          <button type="button" class="icon-circle-btn" id="btn-open-notifs" aria-label="Notifikasi" title="Notifikasi">
            ${SVG.bell}
            ${unreadCount > 0 ? `<span class="notif-badge-dot tabular">${unreadCount}</span>` : ''}
          </button>
          <button type="button" class="avatar-circle-btn" id="btn-open-profile" aria-label="Profil penghuni" title="Profil">
            ${getInitials(UI.session.nama)}
          </button>
        </div>
      </div>
    `;
    document.getElementById('btn-open-notifs')?.addEventListener('click', () => openBottomSheet({ type: 'notifications', roomNo: '' }));
    document.getElementById('btn-open-profile')?.addEventListener('click', () => openBottomSheet({ type: 'profile' }));
    return;
  }

  const unreadCount = KosKuData.getUnreadNotifCount(room.nomor);
  const activeTickets = KosKuData.getActiveTickets(room).length;
  const billPending = room.tagihan && room.tagihan.status !== 'LUNAS' ? 1 : 0;

  header.innerHTML = `
    <div class="header-top-row">
      <div class="brand-group">
        <div class="brand-mark" aria-hidden="true">${SVG.logo}</div>
        <div class="brand-title-wrap">
          <span class="brand-name">${esc(kosName)}</span>
          <span class="brand-badge tabular">Kamar ${room.nomor}</span>
        </div>
      </div>

      <div class="header-actions">
        <button type="button" class="icon-circle-btn" id="btn-open-notifs" aria-label="Notifikasi" title="Notifikasi">
          ${SVG.bell}
          ${unreadCount > 0 ? `<span class="notif-badge-dot tabular">${unreadCount}</span>` : ''}
        </button>

        <button type="button" class="avatar-circle-btn" id="btn-open-profile" aria-label="Profil penghuni" title="Profil & Ganti Akun">
          ${getInitials(room.penghuni.nama)}
        </button>
      </div>
    </div>

    <nav class="main-tabs-bar three-tabs" data-active-tab="${UI.penghuniTab}" role="tablist" aria-label="Navigasi penghuni">
      <span class="main-tab-thumb" aria-hidden="true"></span>
      <button type="button" role="tab" aria-selected="${UI.penghuniTab === 'beranda'}" class="main-tab-btn ${UI.penghuniTab === 'beranda' ? 'active' : ''}" data-penghuni-tab="beranda">
        <span>Beranda</span>
      </button>
      <button type="button" role="tab" aria-selected="${UI.penghuniTab === 'tagihan'}" class="main-tab-btn ${UI.penghuniTab === 'tagihan' ? 'active' : ''}" data-penghuni-tab="tagihan">
        <span>Tagihan</span>
        ${billPending > 0 ? `<span class="tab-counter tabular ${room.tagihan.status === 'BELUM_BAYAR' ? 'alert' : ''}">1</span>` : ''}
      </button>
      <button type="button" role="tab" aria-selected="${UI.penghuniTab === 'tiket'}" class="main-tab-btn ${UI.penghuniTab === 'tiket' ? 'active' : ''}" data-penghuni-tab="tiket">
        <span>Tiket</span>
        ${activeTickets > 0 ? `<span class="tab-counter tabular">${activeTickets}</span>` : ''}
      </button>
    </nav>
  `;

  document.getElementById('btn-open-notifs')?.addEventListener('click', () => {
    openBottomSheet({ type: 'notifications', roomNo: room.nomor });
  });

  document.getElementById('btn-open-profile')?.addEventListener('click', () => {
    openBottomSheet({ type: 'profile' });
  });

  document.querySelectorAll('[data-penghuni-tab]').forEach(btn => {
    btn.addEventListener('click', () => {
      switchPenghuniTab(btn.dataset.penghuniTab);
    });
  });
}

function switchPenghuniTab(target) {
  if (target === UI.penghuniTab) return;
  const order = { beranda: 0, tagihan: 1, tiket: 2 };
  const dir = order[target] > order[UI.penghuniTab] ? 'from-right' : 'from-left';
  UI.penghuniTab = target;
  syncShellAttrs();

  const nav = document.querySelector('.main-tabs-bar.three-tabs');
  if (nav) nav.setAttribute('data-active-tab', target);
  document.querySelectorAll('[data-penghuni-tab]').forEach(t => {
    const isAct = t.dataset.penghuniTab === target;
    t.classList.toggle('active', isAct);
    t.setAttribute('aria-selected', String(isAct));
  });

  renderMain(true, dir);
}

// ==========================================================================
// 3. MODE PENGHUNI VIEWS (BERANDA, TAGIHAN, TIKET)
// ==========================================================================

function renderPenghuniBeranda(dirClass = '') {
  const main = document.getElementById('app-main');
  const room = KosKuData.getRoomByNo(UI.session.roomNo);
  if (!room || !room.penghuni) {
    main.innerHTML = `
      <div class="view-panel ${dirClass}" style="padding:28px var(--shell-pad-x);">
        <div class="empty-state-box">
          <div class="empty-state-icon">${SVG.user}</div>
          <div class="empty-state-title">Halo, ${esc(UI.session.nama)}!</div>
          <div class="empty-state-desc">
            Akun penghuni kamu sudah aktif (@${esc(UI.session.username)}), namun saat ini belum ditempatkan ke kamar oleh Admin Kos.
            Silakan hubungi Admin (${esc(KosKuData.state.adminAccount?.noHp || '-')}) untuk penempatan kamar.
          </div>
        </div>
      </div>
    `;
    return;
  }

  const firstName = room.penghuni.nama.split(' ')[0];
  const activeTickets = KosKuData.getActiveTickets(room);
  const urgentActive = KosKuData.hasUrgentActiveTicket(room);
  const billInfo = getBillingStatusDisplay(room.tagihan);
  const notifs = KosKuData.getNotificationsForRoom(room.nomor).slice(0, 3);
  const services = KosKuData.getServiceCatalog();

  main.innerHTML = `
    <div class="view-panel ${dirClass}">
      <div class="penghuni-page-pad">
        <div class="penghuni-desktop-grid">
          <!-- Left Column: Sculptural Left-Arc Room Hero + Quick Status + Services -->
          <div class="penghuni-col-stack">
            <section class="resident-arc-hero" aria-label="Ringkasan Kamar Saya">
              <div class="resident-arc-bg" aria-hidden="true"></div>
              <div class="resident-room-medallion">
                <div class="resident-room-medallion-core">
                  <strong class="tabular">${room.nomor}</strong>
                  <span>${room.tipe}</span>
                </div>
              </div>

              <div class="resident-arc-info">
                <span class="resident-greeting">Halo, ${esc(firstName)} 👋</span>
                <h1 class="resident-hero-name">${esc(room.penghuni.nama)}</h1>
                <span class="resident-hero-meta tabular">Lt. ${room.lantai} • ${esc(room.penghuni.periodeMulai)} – ${esc(room.penghuni.periodeAkhir)}</span>
              </div>

              <button type="button" class="circle-arrow-fab" id="btn-home-goto-bill" aria-label="Buka tagihan bulan ini" title="Lihat Tagihan">
                ${SVG.arrowRight}
              </button>
            </section>

            <div class="room-quick-metrics">
              <div class="quick-metric-card" style="background:var(--sage-gray);" id="p-card-bill" role="button" tabindex="0">
                <span class="quick-metric-label">Tagihan ${esc(KosKuData.state.periodeAktif || '')}</span>
                <span class="quick-metric-value tabular">
                  <span class="status-dot ${billInfo.dot}"></span>
                  ${room.tagihan ? formatRupiah(room.tagihan.totalTagihan || room.tagihan.nominal) : 'Belum Terbit'}
                </span>
                <span style="font-size:11.5px;font-weight:700;color:var(--muted-gray);">${billInfo.label}</span>
              </div>

              <div class="quick-metric-card" style="background:var(--sage-gray);" id="p-card-tickets" role="button" tabindex="0">
                <span class="quick-metric-label">Tiket Saya</span>
                <span class="quick-metric-value tabular">
                  <span class="status-dot ${activeTickets.length ? (urgentActive ? 'terracotta' : 'charcoal') : 'sage'}"></span>
                  ${activeTickets.length > 0 ? `${activeTickets.length} Tiket Aktif` : 'Aman • 0 Tiket'}
                </span>
                <span style="font-size:11.5px;font-weight:700;color:var(--muted-gray);">Ketuk untuk kelola</span>
              </div>
            </div>

            <div class="section-heading-row">
              <h2 class="section-heading">Pesan Layanan Cepat</h2>
              <button type="button" class="text-link-btn" id="btn-home-complain">+ Lapor Kerusakan</button>
            </div>

            <div class="service-catalog-grid">
              ${services.map(s => `
                <button type="button" class="service-tile-btn" data-quick-service="${esc(s.id)}">
                  <span class="service-tile-icon">${SVG[s.icon] || SVG.spark}</span>
                  <span class="service-tile-name">${esc(s.nama)}</span>
                  <span class="service-tile-price tabular">${formatRupiah(s.harga)}</span>
                  <span class="service-tile-est">${esc(s.estimasi)}</span>
                </button>
              `).join('')}
            </div>
          </div>

          <!-- Right Column: Fasilitas Kamar & Pengumuman Terbaru -->
          <div class="penghuni-col-stack">
            <div class="companion-card">
              <div class="companion-header">
                <span class="companion-title">Fasilitas Kamar ${room.nomor}</span>
                <span class="matte-pill sage-solid">${room.tipe}</span>
              </div>
              <div class="facility-tags">
                ${room.fasilitas.map(f => `<span class="facility-chip">${esc(f)}</span>`).join('')}
              </div>
            </div>

            <div class="section-heading-row">
              <h2 class="section-heading">Pengumuman & Info Kos</h2>
              <button type="button" class="text-link-btn" id="btn-home-all-notifs">Lihat Semua</button>
            </div>

            ${notifs.map(n => `
              <article class="announcement-card">
                <div class="announcement-top">
                  <span class="matte-pill ${n.isRead ? '' : 'sage-muted'}">${esc(n.kategori)}</span>
                  <span style="font-size:11px;font-weight:600;color:var(--muted-gray);">${esc(n.waktu)}</span>
                </div>
                <h3 class="announcement-title">${esc(n.judul)}</h3>
                <p class="announcement-body">${esc(n.pesan)}</p>
              </article>
            `).join('')}

            <div class="sheet-footer-note">
              <span>${esc(KosKuData.getKosInfo().nama_kos || 'KosKu')} • Portal Penghuni</span>
              <span class="tabular">Admin: ${esc(KosKuData.state.adminAccount?.noHp || '-')}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  `;

  document.getElementById('btn-home-goto-bill')?.addEventListener('click', () => switchPenghuniTab('tagihan'));
  document.getElementById('p-card-bill')?.addEventListener('click', () => switchPenghuniTab('tagihan'));
  document.getElementById('p-card-tickets')?.addEventListener('click', () => switchPenghuniTab('tiket'));
  document.getElementById('btn-home-complain')?.addEventListener('click', () => {
    openBottomSheet({ type: 'create-complain', roomNo: room.nomor });
  });
  document.getElementById('btn-home-all-notifs')?.addEventListener('click', () => {
    openBottomSheet({ type: 'notifications', roomNo: room.nomor });
  });

  document.querySelectorAll('[data-quick-service]').forEach(btn => {
    btn.addEventListener('click', () => {
      openBottomSheet({ type: 'create-service', roomNo: room.nomor, serviceId: btn.dataset.quickService });
    });
  });
}

function renderPenghuniTagihan(dirClass = '') {
  const main = document.getElementById('app-main');
  const room = KosKuData.getRoomByNo(UI.session.roomNo);
  if (!room) return;
  if (!room.tagihan) {
    main.innerHTML = `
      <div class="view-panel ${dirClass}" style="padding:28px var(--shell-pad-x);">
        <div class="empty-state-box">
          <div class="empty-state-icon">${SVG.checkCircle}</div>
          <div class="empty-state-title">Belum Ada Tagihan Bulan Ini</div>
          <div class="empty-state-desc">Tagihan untuk periode ${esc(KosKuData.state.periodeAktif)} belum diterbitkan oleh Admin Kos.</div>
        </div>
      </div>
    `;
    return;
  }

  const bill = room.tagihan;
  const isUnpaid = bill.status === 'BELUM_BAYAR';
  const isVerify = bill.status === 'PERLU_VERIFIKASI';
  const isPaid = bill.status === 'LUNAS';
  const amountDue = bill.totalTagihan || bill.nominal;

  const statusText = isPaid ? 'Lunas Terverifikasi' : isVerify ? 'Menunggu Verifikasi Admin' : (bill.terlambat ? 'Terlambat • Belum Bayar' : 'Belum Dibayar');
  const ctaLabel = isPaid ? 'Lihat Struk Lunas' : isVerify ? 'Cek Detail Konfirmasi' : 'Bayar Sekarang →';

  const historyList = [
    ...(isPaid ? [bill] : []),
    ...(room.riwayatTagihan || []),
  ];

  main.innerHTML = `
    <div class="view-panel ${dirClass}">
      <section class="finance-top-stage" aria-label="Tagihan Bulan Ini">
        <div class="finance-framed-title">TAGIHAN • ${esc(bill.periode)}</div>

        <div class="finance-deck-band">
          <div class="finance-deck-curve-bg" aria-hidden="true"></div>

          <div class="penghuni-bill-hero-card ${isUnpaid ? 'is-unpaid' : ''}">
            <span class="matte-pill ${isUnpaid ? 'terracotta-soft' : isVerify ? 'cream-solid' : 'sage-muted'}">${statusText}</span>
            <strong class="penghuni-bill-amount tabular">${formatRupiah(amountDue)}</strong>
            <span style="font-size:12.5px;font-weight:600;opacity:0.9;" class="tabular">
              Kamar ${room.nomor} (${room.tipe}) • Jatuh tempo ${esc(bill.jatuhTempo)}${bill.denda > 0 ? ` • Termasuk denda ${formatRupiah(bill.denda)}` : ''}
            </span>
            <button type="button" class="penghuni-bill-cta" id="btn-p-bill-cta">
              ${SVG.wallet}
              <span>${ctaLabel}</span>
            </button>
          </div>
        </div>
      </section>

      <section class="finance-sheet" aria-label="Riwayat Pembayaran">
        <div class="section-heading-row">
          <h2 class="section-heading">Riwayat Pembayaran & Struk</h2>
          <span class="companion-sub tabular">${historyList.length} Transaksi Lunas</span>
        </div>

        <div class="billing-list">
          ${historyList.map((h, i) => `
            <article class="billing-row">
              <div class="billing-row-left">
                <div class="billing-room-circle lunas tabular">${h.periode.slice(0, 3)}</div>
                <div class="billing-info">
                  <div class="billing-name">${esc(h.periode)}</div>
                  <div class="billing-due tabular">${esc(h.metode || '-')} • ${esc(h.tanggalBayar || '-')}</div>
                  <div class="billing-bottom-line">
                    <span class="billing-amount tabular">${formatRupiah(h.totalDibayar || h.nominal)}</span>
                    <span class="billing-status-pill lunas">Lunas</span>
                  </div>
                </div>
              </div>
              <button type="button" class="billing-action-btn receipt" data-history-idx="${i}">Struk</button>
            </article>
          `).join('')}
        </div>

        <div class="sheet-footer-note">
          <span>Pembayaran yang dikonfirmasi langsung masuk ke Keuangan Admin (tersimpan di server)</span>
        </div>
      </section>
    </div>
  `;

  document.getElementById('btn-p-bill-cta')?.addEventListener('click', () => {
    if (isUnpaid) openBottomSheet({ type: 'pay-bill', roomNo: room.nomor });
    else if (isVerify) openBottomSheet({ type: 'verify-status-user', roomNo: room.nomor });
    else openBottomSheet({ type: 'receipt', roomNo: room.nomor });
  });

  document.querySelectorAll('[data-history-idx]').forEach(btn => {
    btn.addEventListener('click', () => {
      const h = historyList[Number(btn.dataset.historyIdx)];
      if (h) openBottomSheet({ type: 'history-receipt', roomNo: room.nomor, historyItem: h });
    });
  });
}

function renderPenghuniTiket(dirClass = '') {
  const main = document.getElementById('app-main');
  const room = KosKuData.getRoomByNo(UI.session.roomNo);
  if (!room) return;

  const allTickets = room.tickets || [];
  const activeCount = allTickets.filter(t => t.status === 'DIAJUKAN' || t.status === 'DIPROSES').length;
  const doneCount = allTickets.filter(t => t.status === 'SELESAI' || t.status === 'DITOLAK').length;

  const visibleTickets = allTickets.filter(t => {
    if (UI.penghuniTicketFilter === 'AKTIF') return t.status === 'DIAJUKAN' || t.status === 'DIPROSES';
    if (UI.penghuniTicketFilter === 'SELESAI') return t.status === 'SELESAI' || t.status === 'DITOLAK';
    return true;
  });

  const filters = [
    { id: 'ALL', label: 'Semua', count: allTickets.length },
    { id: 'AKTIF', label: 'Aktif', count: activeCount },
    { id: 'SELESAI', label: 'Selesai', count: doneCount },
  ];

  main.innerHTML = `
    <div class="view-panel ${dirClass}">
      <div class="penghuni-page-pad">
        <div class="ticket-create-grid">
          <button type="button" class="create-ticket-cta complain" id="btn-create-complain">
            <strong>+ Komplain Kerusakan</strong>
            <span>AC, lampu, air, pintu, dll.</span>
          </button>

          <button type="button" class="create-ticket-cta service" id="btn-create-service">
            <strong>+ Permintaan Layanan</strong>
            <span>Laundry, deep clean, galon.</span>
          </button>
        </div>

        <div class="finance-filter-bar" style="grid-template-columns:repeat(3,1fr);">
          ${filters.map(f => `
            <button type="button" class="finance-filter-tab ${UI.penghuniTicketFilter === f.id ? 'active' : ''}" data-pticket-filter="${f.id}">
              <span class="filter-count-dot tabular">${f.count}</span>
              <span class="filter-tab-label">${f.label}</span>
            </button>
          `).join('')}
        </div>

        ${visibleTickets.length === 0 ? `
          <div class="empty-state-box">
            <div class="empty-state-icon">${SVG.checkCircle}</div>
            <div class="empty-state-title">Belum ada tiket di kategori ini</div>
            <div class="empty-state-desc">Gunakan tombol di atas jika ada kerusakan fasilitas atau ingin memesan layanan kamar.</div>
          </div>
        ` : `
          <div class="ticket-list">
            ${visibleTickets.map((t, i) => `
              <article class="ticket-card">
                <div class="ticket-card-top">
                  <div class="ticket-card-id-group">
                    <span class="ticket-num-circle tabular">${i + 1}</span>
                    <span class="ticket-category">${esc(t.kategori)}</span>
                  </div>
                  <div class="ticket-badges-row">
                    ${t.prioritas === 'DARURAT' ? `<span class="matte-pill terracotta-solid" style="font-size:10.5px;padding:3px 9px;">Darurat</span>` : ''}
                    ${ticketStatusPillHtml(t.status)}
                  </div>
                </div>
                <h3 class="ticket-title">${esc(t.judul)}</h3>
                <p class="ticket-desc">${esc(t.deskripsi)}</p>
                <div class="ticket-meta-row tabular">
                  <span>${esc(t.waktu)}</span>
                  <span>${t.biaya > 0 ? `Biaya ${formatRupiah(t.biaya)}` : 'Ditanggung Kos'}</span>
                </div>
                ${t.status === 'DIAJUKAN' ? `
                  <div class="ticket-actions-row">
                    <button type="button" class="ticket-action-btn danger" data-cancel-ticket="${t.id}">Batalkan Tiket</button>
                  </div>
                ` : ''}
              </article>
            `).join('')}
          </div>
        `}
      </div>
    </div>
  `;

  document.getElementById('btn-create-complain')?.addEventListener('click', () => {
    openBottomSheet({ type: 'create-complain', roomNo: room.nomor });
  });

  document.getElementById('btn-create-service')?.addEventListener('click', () => {
    const services = KosKuData.getServiceCatalog();
    openBottomSheet({ type: 'create-service', roomNo: room.nomor, serviceId: services[0]?.id || '' });
  });

  document.querySelectorAll('[data-pticket-filter]').forEach(btn => {
    btn.addEventListener('click', () => {
      UI.penghuniTicketFilter = btn.dataset.pticketFilter;
      renderPenghuniTiket('');
    });
  });

  document.querySelectorAll('[data-cancel-ticket]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const id = btn.dataset.cancelTicket;
      const res = await KosKuData.cancelTicket(id);
      if (!res.ok) return showToast(res.error || 'Gagal membatalkan tiket.', 'terracotta');
      showToast('Tiket dibatalkan.');
      renderPenghuniHeader();
      renderPenghuniTiket('');
    });
  });
}

// ==========================================================================
// 4. MODE ADMIN VIEWS — TAB 1 HUNIAN (LEFT-EDGE VERTICAL ARC DIAL) & TAB 2 KEUANGAN
// ==========================================================================

function computeVerticalArcGeometry(stage) {
  const styles = getComputedStyle(stage);
  const arcCx = parseFloat(styles.getPropertyValue('--arc-cx')) || -18;
  const outerD = parseFloat(styles.getPropertyValue('--arc-outer-d')) || 320;
  const orbitR = outerD / 2; // Exact outer rim of the concentric left semicircle!
  const angleStep = 0.72;    // ~41 deg symmetric spacing above & below center
  const sampleCircle = stage.querySelector('.dial-circle');
  const circleD = sampleCircle ? sampleCircle.offsetWidth : 80;
  const dragStepPx = Math.max(82, orbitR * Math.sin(angleStep));
  return { arcCx, orbitR, angleStep, circleD, dragStepPx };
}

function positionVerticalDialNodes(dragShift = 0, animateLock = false) {
  const stage = document.getElementById('vertical-dial-stage');
  if (!stage) return;
  const rooms = getFilteredRoomsForHunian();
  if (!rooms.length) return;

  const activeIdx = Math.max(0, rooms.findIndex(r => r.nomor === UI.activeRoomNo));
  const { arcCx, orbitR, angleStep, circleD } = computeVerticalArcGeometry(stage);
  const halfCircle = circleD / 2;

  stage.querySelectorAll('.dial-room-item').forEach(item => {
    const idx = Number(item.dataset.wheelIdx);
    const offset = idx - activeIdx + dragShift;
    const absOff = Math.abs(offset);

    // True concentric circular orbit: every circle's CENTER glides right on the semicircle rim!
    const angle = offset * angleStep;
    const x = arcCx + Math.cos(angle) * orbitR - halfCircle;
    const y = Math.sin(angle) * orbitR;

    const scale = absOff < 0.08 ? 1.06 : Math.max(0.76, 1.02 - absOff * 0.14);
    let opacity = 1;
    if (absOff > 1.75) opacity = 0;
    else if (absOff > 1.2) opacity = Math.max(0, (1.75 - absOff) / 0.55);

    const isCenter = dragShift === 0 && idx === activeIdx;
    const zIndex = isCenter ? 12 : Math.max(2, 9 - Math.round(absOff * 3));

    item.style.transform = `translate3d(${x.toFixed(1)}px, calc(-50% + ${y.toFixed(1)}px), 0) scale(${scale.toFixed(3)})`;
    item.style.opacity = opacity.toFixed(2);
    item.style.zIndex = String(zIndex);
    item.style.pointerEvents = opacity > 0.2 ? 'auto' : 'none';

    item.classList.toggle('is-active', isCenter);
    item.setAttribute('aria-pressed', String(isCenter));

    if (animateLock && isCenter) {
      item.classList.remove('just-locked');
      void item.offsetWidth;
      item.classList.add('just-locked');
    }
  });

  const prevBtn = document.getElementById('btn-dial-prev');
  const nextBtn = document.getElementById('btn-dial-next');
  if (prevBtn) prevBtn.disabled = activeIdx <= 0;
  if (nextBtn) nextBtn.disabled = activeIdx >= rooms.length - 1;
}

function selectRoomAnimated(targetRoomNo, options = {}) {
  const { skipRetractDelay = false } = options;
  const rooms = getFilteredRoomsForHunian();
  if (!rooms.some(r => r.nomor === targetRoomNo)) return;
  if (targetRoomNo === UI.activeRoomNo && !skipRetractDelay) return;

  clearAnimTimers();

  const arcBg = document.getElementById('left-arc-backdrop');
  const arcInner = document.getElementById('left-arc-inner-ring');
  const infoCard = document.getElementById('hunian-info-card');

  if (arcBg) arcBg.classList.add('is-spinning');
  if (arcInner) arcInner.classList.add('is-spinning');
  if (infoCard) {
    infoCard.classList.remove('stagger-enter');
    infoCard.classList.add('is-switching');
  }

  const tRotate = setTimeout(() => {
    UI.activeRoomNo = targetRoomNo;
    positionVerticalDialNodes(0, false);
    syncCompanionActiveState();
  }, skipRetractDelay ? 0 : 95);

  const tPop = setTimeout(() => {
    if (arcBg) arcBg.classList.remove('is-spinning');
    if (arcInner) arcInner.classList.remove('is-spinning');
    positionVerticalDialNodes(0, true);
    updateHunianInfoCard(true);
    updateFloatingChip();
  }, skipRetractDelay ? 190 : 300);

  UI.animTimers.push(tRotate, tPop);
}

function updateFloatingChip() {
  const chip = document.getElementById('dial-floating-chip');
  if (!chip) return;
  const rooms = getFilteredRoomsForHunian();
  const activeRoom = ensureValidActiveRoom(rooms);
  if (!activeRoom) return;
  const activeTickets = KosKuData.getActiveTickets(activeRoom).length;

  chip.innerHTML = `
    <span class="dial-floating-dot tabular ${activeTickets > 0 ? '' : 'clean'}">${activeTickets > 0 ? activeTickets : '✓'}</span>
    <span class="dial-mini-dots" aria-hidden="true"><span></span><span></span><span></span></span>
  `;
}

function buildHunianInfoCardHtml(activeRoom) {
  const activeTickets = KosKuData.getActiveTickets(activeRoom);
  const urgentActive = KosKuData.hasUrgentActiveTicket(activeRoom);
  const billInfo = getBillingStatusDisplay(activeRoom.tagihan);

  return `
    <div class="info-top-row">
      <div class="info-resident-block">
        <div class="room-meta-pills">
          <span class="matte-pill sage-solid tabular">Kamar ${activeRoom.nomor}</span>
          <span class="matte-pill">Lt. ${activeRoom.lantai} • ${activeRoom.tipe}</span>
          ${activeRoom.penghuni
            ? `<span class="matte-pill ${billInfo.pillClass}">${billInfo.label}</span>`
            : `<span class="matte-pill sage-muted">Siap Huni</span>`
          }
        </div>
        <h1 class="resident-name ${activeRoom.penghuni ? '' : 'vacant'}">
          ${activeRoom.penghuni ? esc(activeRoom.penghuni.nama) : 'Kamar Kosong / Tersedia'}
        </h1>
        <div class="lease-period-row tabular">
          ${SVG.calendar}
          <span>
            ${activeRoom.penghuni
              ? `${esc(activeRoom.penghuni.periodeMulai)} – ${esc(activeRoom.penghuni.periodeAkhir)}`
              : `Sewa ${formatRupiah(activeRoom.hargaSewa)} / bulan`
            }
          </span>
        </div>
      </div>

      <button type="button" class="circle-arrow-fab" id="btn-fab-detail" aria-label="Buka detail tiket kamar ${activeRoom.nomor}">
        ${SVG.arrowRight}
      </button>
    </div>

    <div class="room-quick-metrics">
      <div class="quick-metric-card" id="card-open-tickets" role="button" tabindex="0">
        <span class="quick-metric-label">Tiket Aktif</span>
        <span class="quick-metric-value tabular">
          <span class="status-dot ${activeTickets.length ? (urgentActive ? 'terracotta' : 'charcoal') : 'sage'}"></span>
          ${activeTickets.length > 0 ? `${activeTickets.length} Tiket Diajukan` : 'Tidak Ada Tiket'}
        </span>
      </div>

      <div class="quick-metric-card" id="card-open-billing" role="button" tabindex="0">
        <span class="quick-metric-label">Tagihan ${esc(KosKuData.state.periodeAktif || '')}</span>
        <span class="quick-metric-value tabular">
          <span class="status-dot ${billInfo.dot}"></span>
          ${activeRoom.tagihan ? formatRupiah(activeRoom.tagihan.totalTagihan || activeRoom.tagihan.nominal) : (activeRoom.penghuni ? 'Belum Terbit' : (activeRoom.statusKamar === 'PERBAIKAN' ? 'Dalam Perbaikan' : 'Kamar Kosong'))}
        </span>
      </div>
    </div>

    <div class="facility-tags">
      ${activeRoom.fasilitas.map(f => `<span class="facility-chip">${esc(f)}</span>`).join('')}
    </div>

    ${activeRoom.penghuni ? `
      <button type="button" class="btn-primary-matte" id="btn-open-detail">
        ${SVG.ticket}
        <span>Detail</span>
        ${activeTickets.length > 0 ? `<span class="btn-count-chip tabular">${activeTickets.length} Tiket</span>` : ''}
      </button>
    ` : `
      <div style="display:flex;flex-direction:column;gap:8px;">
        ${activeRoom.statusKamar !== 'PERBAIKAN' ? `
          <button type="button" class="btn-primary-matte" id="btn-assign-tenant">
            ${SVG.user}
            <span>+ Assign Penghuni</span>
            ${(KosKuData.state.pendingApplicants || []).length > 0 ? `<span class="btn-count-chip tabular">${KosKuData.state.pendingApplicants.length} Calon</span>` : ''}
          </button>
        ` : ''}
        <div style="display:flex;gap:8px;">
          <button type="button" class="ticket-action-btn secondary" style="flex:1;" id="btn-toggle-repair">
            ${activeRoom.statusKamar === 'PERBAIKAN' ? 'Tandai Tersedia' : 'Tandai Perbaikan'}
          </button>
          <button type="button" class="ticket-action-btn danger" style="flex:1;" id="btn-delete-room">
            Hapus Kamar
          </button>
        </div>
      </div>
    `}
  `;
}

function updateHunianInfoCard(withStagger = false) {
  const card = document.getElementById('hunian-info-card');
  if (!card) return;
  const rooms = getFilteredRoomsForHunian();
  const activeRoom = ensureValidActiveRoom(rooms);
  if (!activeRoom) return;

  card.classList.remove('is-switching', 'stagger-enter');
  card.innerHTML = buildHunianInfoCardHtml(activeRoom);
  if (withStagger) {
    void card.offsetWidth;
    card.classList.add('stagger-enter');
  }
  bindHunianInfoEvents(activeRoom);
}

function bindHunianInfoEvents(activeRoom) {
  const openTickets = () => openBottomSheet({ type: 'tickets', roomNo: activeRoom.nomor });
  const openAssign = () => openBottomSheet({ type: 'assign-tenant', roomNo: activeRoom.nomor });

  document.getElementById('btn-open-detail')?.addEventListener('click', openTickets);
  document.getElementById('btn-assign-tenant')?.addEventListener('click', openAssign);
  document.getElementById('btn-toggle-repair')?.addEventListener('click', async () => {
    const next = activeRoom.statusKamar === 'PERBAIKAN' ? 'TERSEDIA' : 'PERBAIKAN';
    const res = await KosKuData.setRoomStatus(activeRoom.nomor, next);
    if (!res.ok) return showToast(res.error || 'Gagal mengubah status kamar.', 'terracotta');
    showToast(res.message);
    renderHeader();
    renderAdminHunian('');
  });
  document.getElementById('btn-delete-room')?.addEventListener('click', async () => {
    if (!confirm(`Hapus kamar ${activeRoom.nomor}?`)) return;
    const res = await KosKuData.deleteRoom(activeRoom.nomor);
    if (!res.ok) return showToast(res.error || 'Gagal menghapus kamar.', 'terracotta');
    showToast(res.message);
    renderHeader();
    renderAdminHunian('');
  });
  document.getElementById('btn-fab-detail')?.addEventListener('click', activeRoom.penghuni ? openTickets : openAssign);
  document.getElementById('card-open-tickets')?.addEventListener('click', openTickets);

  document.getElementById('card-open-billing')?.addEventListener('click', () => {
    if (!activeRoom.tagihan) {
      openAssign();
      return;
    }
    const st = activeRoom.tagihan.status;
    if (st === 'PERLU_VERIFIKASI') openBottomSheet({ type: 'verify', roomNo: activeRoom.nomor });
    else if (st === 'LUNAS') openBottomSheet({ type: 'receipt', roomNo: activeRoom.nomor });
    else openBottomSheet({ type: 'remind', roomNo: activeRoom.nomor });
  });
}

function syncWheelTicketBadges() {
  getFilteredRoomsForHunian().forEach(room => {
    const circle = document.querySelector(`.dial-room-item[data-room-no="${room.nomor}"] .dial-circle`);
    if (!circle) return;
    const activeCount = KosKuData.getActiveTickets(room).length;
    const isUrgent = KosKuData.hasUrgentActiveTicket(room);
    const existing = circle.querySelector('.ticket-count-badge');

    if (activeCount > 0) {
      if (existing) {
        existing.textContent = String(activeCount);
        existing.classList.toggle('is-urgent', isUrgent);
      } else {
        const badge = document.createElement('span');
        badge.className = `ticket-count-badge tabular ${isUrgent ? 'is-urgent' : ''}`;
        badge.textContent = String(activeCount);
        circle.appendChild(badge);
      }
    } else if (existing) {
      existing.remove();
    }
  });
  updateFloatingChip();
}

function syncCompanionActiveState() {
  const rooms = getFilteredRoomsForHunian();
  const listEl = document.getElementById('room-directory-list');
  if (!listEl) return;

  listEl.innerHTML = rooms.map(room => {
    const tCount = KosKuData.getActiveTickets(room).length;
    const isUrg = KosKuData.hasUrgentActiveTicket(room);
    const isSel = room.nomor === UI.activeRoomNo;
    return `
      <button type="button" class="room-mini-row ${isSel ? 'active' : ''}" data-jump-room="${room.nomor}">
        <div class="room-mini-left">
          <span class="room-mini-circle tabular">${room.nomor}</span>
          <div class="room-mini-info">
            <span class="room-mini-name">${room.penghuni ? esc(room.penghuni.nama) : 'Kamar Kosong / Tersedia'}</span>
            <span class="room-mini-meta">Lt. ${room.lantai} • ${room.tipe} • ${formatRupiah(room.hargaSewa)}</span>
          </div>
        </div>
        ${tCount > 0 ? `<span class="mini-ticket-pill tabular ${isUrg ? 'urgent' : ''}">${tCount} tiket</span>` : ''}
      </button>
    `;
  }).join('');

  listEl.querySelectorAll('[data-jump-room]').forEach(btn => {
    btn.addEventListener('click', () => selectRoomAnimated(btn.dataset.jumpRoom));
  });
}

function renderAdminHunian(directionClass = '') {
  clearAnimTimers();
  if (UI.stageResizeObserver) {
    UI.stageResizeObserver.disconnect();
    UI.stageResizeObserver = null;
  }

  const main = document.getElementById('app-main');
  const rooms = getFilteredRoomsForHunian();

  if (!rooms.length) {
    main.innerHTML = `
      <div class="view-panel ${directionClass}">
        <div style="padding: 28px var(--shell-pad-x);">
          <div class="empty-state-box">
            <div class="empty-state-icon">${SVG.search}</div>
            <div class="empty-state-title">Kamar tidak ditemukan</div>
            <div class="empty-state-desc">Tidak ada kamar atau penghuni yang cocok dengan pencarian "${esc(UI.searchQuery)}".</div>
            <button type="button" class="btn-primary-matte" style="max-width:220px;margin-top:8px;" id="btn-reset-search">Tampilkan Semua</button>
          </div>
        </div>
      </div>
    `;
    document.getElementById('btn-reset-search')?.addEventListener('click', () => {
      UI.searchQuery = '';
      UI.floorFilter = 'ALL';
      renderHeader();
      renderMain(false);
    });
    return;
  }

  const activeRoom = ensureValidActiveRoom(rooms);

  const dialNodesHtml = rooms.map((room, idx) => {
    const isVacant = !room.penghuni;
    const activeTicketCount = KosKuData.getActiveTickets(room).length;
    const isUrgent = KosKuData.hasUrgentActiveTicket(room);

    return `
      <button type="button" class="dial-room-item ${isVacant ? 'is-vacant' : ''}" data-room-no="${room.nomor}" data-wheel-idx="${idx}">
        <div class="dial-circle">
          <div class="dial-circle-core">
            <span class="dial-room-num tabular">${room.nomor}</span>
            <span class="dial-room-subtag">${isVacant ? 'Kosong' : room.tipe}</span>
          </div>
          ${activeTicketCount > 0 ? `<span class="ticket-count-badge tabular ${isUrgent ? 'is-urgent' : ''}">${activeTicketCount}</span>` : ''}
        </div>
        <div class="dial-item-label">
          <span class="dial-label-title">${room.penghuni ? esc(room.penghuni.nama) : 'Kamar Kosong'}</span>
          <span class="dial-label-sub tabular">${room.penghuni ? `${room.tipe} • ${getBillingStatusDisplay(room.tagihan).label}` : `Tersedia • ${formatRupiah(room.hargaSewa)}`}</span>
        </div>
      </button>
    `;
  }).join('');

  main.innerHTML = `
    <div class="view-panel ${directionClass}">
      <div class="hunian-shell-grid">
        <div class="hunian-dial-column">
          <div class="dial-hint-bar">
            <span class="dial-hint-text">Geser naik/turun atau ketuk lingkaran kamar</span>
            <div class="dial-step-btns">
              <button type="button" class="ticket-action-btn primary" style="padding:6px 12px;font-size:12px;" id="btn-open-add-room">+ Kamar</button>
              <button type="button" class="dial-step-btn" id="btn-dial-prev" aria-label="Kamar sebelumnya">${SVG.chevUp}</button>
              <button type="button" class="dial-step-btn" id="btn-dial-next" aria-label="Kamar berikutnya">${SVG.chevDown}</button>
            </div>
          </div>

          <section class="vertical-dial-stage" id="vertical-dial-stage" aria-label="Roda Kamar Vertikal">
            <div class="left-arc-dashed" aria-hidden="true"></div>
            <div class="left-arc-backdrop" id="left-arc-backdrop" aria-hidden="true"></div>
            <div class="left-arc-inner-ring" id="left-arc-inner-ring" aria-hidden="true"></div>
            <button type="button" class="dial-floating-chip" id="dial-floating-chip" aria-label="Buka tiket kamar aktif"></button>
            <div class="dial-nodes-layer">${dialNodesHtml}</div>
          </section>

          <section class="hunian-info-card-wrap">
            <div class="hunian-info-card stagger-enter" id="hunian-info-card">
              ${buildHunianInfoCardHtml(activeRoom)}
            </div>
          </section>
        </div>

        <aside class="hunian-side-col">
          <div class="companion-card">
            <div class="companion-header">
              <span class="companion-title">Daftar Kamar ${UI.floorFilter === 'ALL' ? 'Semua Lantai' : 'Lantai ' + UI.floorFilter}</span>
              <span class="companion-sub tabular">${rooms.filter(r => r.penghuni).length}/${rooms.length} Terisi</span>
            </div>
            <div class="room-directory-list" id="room-directory-list"></div>
            <div class="sheet-footer-note">
              <span>KosKu Admin • Flat Matte Organic</span>
              <button type="button" class="reset-link-btn" id="btn-reset-demo">Reset demo</button>
            </div>
          </div>
        </aside>
      </div>
    </div>
  `;

  positionVerticalDialNodes(0, false);
  updateFloatingChip();
  syncCompanionActiveState();
  bindHunianInfoEvents(activeRoom);
  bindVerticalDialGestures();

  const stage = document.getElementById('vertical-dial-stage');
  if (stage && typeof ResizeObserver !== 'undefined') {
    UI.stageResizeObserver = new ResizeObserver(() => positionVerticalDialNodes(0, false));
    UI.stageResizeObserver.observe(stage);
  }
}

function bindVerticalDialGestures() {
  const stepRoom = (delta) => {
    const rooms = getFilteredRoomsForHunian();
    const curIdx = rooms.findIndex(r => r.nomor === UI.activeRoomNo);
    const nextIdx = Math.max(0, Math.min(rooms.length - 1, curIdx + delta));
    if (nextIdx !== curIdx && rooms[nextIdx]) selectRoomAnimated(rooms[nextIdx].nomor);
  };

  document.getElementById('btn-open-add-room')?.addEventListener('click', () => openBottomSheet({ type: 'add-room' }));
  document.getElementById('btn-dial-prev')?.addEventListener('click', () => stepRoom(-1));
  document.getElementById('btn-dial-next')?.addEventListener('click', () => stepRoom(1));
  document.getElementById('dial-floating-chip')?.addEventListener('click', () => openBottomSheet({ type: 'tickets', roomNo: UI.activeRoomNo }));

  document.getElementById('btn-reset-demo')?.addEventListener('click', async () => {
    const res = await KosKuData.reset();
    if (!res.ok) return showToast(res.error || 'Gagal reset data demo.', 'terracotta');
    syncSessionFromServer();
    UI.activeRoomNo = '103';
    showToast('Data demo KosKu dikembalikan ke awal.');
    renderHeader();
    renderMain(false);
  });

  document.querySelectorAll('.dial-room-item').forEach(item => {
    item.addEventListener('click', () => {
      if (item.dataset.justDragged === 'true') return;
      const roomNo = item.dataset.roomNo;
      if (roomNo === UI.activeRoomNo) {
        const rm = KosKuData.getRoomByNo(roomNo);
        openBottomSheet({ type: rm?.penghuni ? 'tickets' : 'assign-tenant', roomNo });
      } else {
        selectRoomAnimated(roomNo);
      }
    });
  });

  const stage = document.getElementById('vertical-dial-stage');
  const arcBg = document.getElementById('left-arc-backdrop');
  const arcInner = document.getElementById('left-arc-inner-ring');
  if (!stage) return;

  let isDragging = false, startY = 0, deltaY = 0, lastY = 0, lastTime = 0, velocity = 0, moved = false;

  stage.addEventListener('pointerdown', (e) => {
    if (e.target.closest('#dial-floating-chip')) return;
    clearAnimTimers();
    isDragging = true; moved = false;
    startY = lastY = e.clientY;
    lastTime = performance.now();
    deltaY = velocity = 0;
    stage.setPointerCapture(e.pointerId);
    stage.querySelectorAll('.dial-room-item').forEach(n => { n.classList.add('is-dragging'); n.dataset.justDragged = 'false'; });
    if (arcBg) arcBg.classList.add('is-spinning');
    if (arcInner) arcInner.classList.add('is-spinning');
  });

  stage.addEventListener('pointermove', (e) => {
    if (!isDragging) return;
    const now = performance.now();
    velocity = (e.clientY - lastY) / Math.max(8, now - lastTime);
    lastY = e.clientY; lastTime = now;
    deltaY = e.clientY - startY;
    if (Math.abs(deltaY) > 6) moved = true;
    if (!moved) return;
    const { dragStepPx } = computeVerticalArcGeometry(stage);
    positionVerticalDialNodes(deltaY / dragStepPx, false);
  });

  const endDrag = () => {
    if (!isDragging) return;
    isDragging = false;
    stage.querySelectorAll('.dial-room-item').forEach(n => { n.classList.remove('is-dragging'); if (moved) n.dataset.justDragged = 'true'; });
    if (!moved) {
      if (arcBg) arcBg.classList.remove('is-spinning');
      if (arcInner) arcInner.classList.remove('is-spinning');
      return;
    }

    const rooms = getFilteredRoomsForHunian();
    const curIdx = rooms.findIndex(r => r.nomor === UI.activeRoomNo);
    const { dragStepPx } = computeVerticalArcGeometry(stage);
    const projectedDy = deltaY + velocity * 90;
    let steps = Math.round(-projectedDy / (dragStepPx * 0.62));
    if (steps === 0 && Math.abs(deltaY) > 34) steps = deltaY < 0 ? 1 : -1;

    const nextIdx = Math.max(0, Math.min(rooms.length - 1, curIdx + steps));
    const targetNo = rooms[nextIdx]?.nomor || UI.activeRoomNo;
    if (targetNo !== UI.activeRoomNo) selectRoomAnimated(targetNo, { skipRetractDelay: true });
    else {
      if (arcBg) arcBg.classList.remove('is-spinning');
      if (arcInner) arcInner.classList.remove('is-spinning');
      positionVerticalDialNodes(0, true);
    }
  };

  stage.addEventListener('pointerup', endDrag);
  stage.addEventListener('pointercancel', endDrag);
  stage.addEventListener('wheel', (e) => {
    const d = Math.abs(e.deltaY) >= Math.abs(e.deltaX) ? e.deltaY : e.deltaX;
    if (Math.abs(d) < 12) return;
    e.preventDefault();
    const now = Date.now();
    if (now - UI.wheelCooldown < 320) return;
    UI.wheelCooldown = now;
    stepRoom(d > 0 ? 1 : -1);
  }, { passive: false });
}

function buildAdminBillingRowsHtml(list, totalForPeriod = 0) {
  if (!list.length) {
    const canGenerate = UI.financePeriodMode === 'MONTH' && totalForPeriod === 0 && !UI.searchQuery.trim() && UI.financeFilter === 'ALL';
    return `
      <div class="empty-state-box" style="grid-column: 1 / -1;">
        <div class="empty-state-icon">${SVG.calendar}</div>
        <div class="empty-state-title">${canGenerate ? `Belum ada tagihan untuk ${esc(getSelectedPeriodFullLabel())}` : 'Tidak ada tagihan di kategori ini'}</div>
        <div class="empty-state-desc">
          ${canGenerate
            ? `Terbitkan tagihan bulanan otomatis untuk seluruh kamar berpenghuni pada periode ${esc(getSelectedPeriodFullLabel())}.`
            : 'Semua catatan tagihan pada filter ini sudah bersih atau tidak cocok dengan pencarian.'
          }
        </div>
        ${canGenerate ? `
          <button type="button" class="btn-primary-matte" style="max-width:290px;margin-top:8px;" id="btn-generate-period-bills">
            + Terbitkan Tagihan ${esc(formatPeriodShort(UI.financeYear, UI.financeMonth))}
          </button>
        ` : ''}
      </div>
    `;
  }
  return list.map(({ room, bill, normalized, periodKey: pKey }) => {
    const stateClass = bill.status === 'LUNAS' ? 'lunas' : bill.status === 'PERLU_VERIFIKASI' ? 'verifikasi' : 'belum';
    const statusLabel = bill.status === 'LUNAS' ? 'Lunas' : bill.status === 'PERLU_VERIFIKASI' ? 'Perlu Verifikasi' : 'Belum Bayar';
    const actionLabel = bill.status === 'LUNAS' ? 'Struk' : bill.status === 'PERLU_VERIFIKASI' ? 'Verifikasi' : 'Ingatkan';
    const actionClass = bill.status === 'LUNAS' ? 'receipt' : bill.status === 'PERLU_VERIFIKASI' ? 'verify' : 'remind';
    const actionType = bill.status === 'LUNAS' ? 'receipt' : bill.status === 'PERLU_VERIFIKASI' ? 'verify' : 'remind';
    const dueLabel = normalized?.jatuhTempo || bill.jatuhTempo || '-';

    return `
      <article class="billing-row">
        <div class="billing-row-left">
          <div class="billing-room-circle tabular ${stateClass}">${room.nomor}</div>
          <div class="billing-info">
            <div class="billing-name">${esc(room.penghuni.nama)}</div>
            <div class="billing-due tabular">${esc(bill.periode)} • Jatuh tempo ${esc(dueLabel)}</div>
            <div class="billing-bottom-line">
              <span class="billing-amount tabular">${formatRupiah(bill.nominal)}</span>
              <span class="billing-status-pill ${stateClass}">${statusLabel}</span>
            </div>
          </div>
        </div>
        <button type="button" class="billing-action-btn ${actionClass}" data-bill-action="${actionType}" data-room-no="${room.nomor}" data-period-key="${esc(pKey)}">${actionLabel}</button>
      </article>
    `;
  }).join('');
}

function renderAdminKeuangan(directionClass = '') {
  clearAnimTimers();
  if (UI.stageResizeObserver) { UI.stageResizeObserver.disconnect(); UI.stageResizeObserver = null; }

  const main = document.getElementById('app-main');
  const fin = KosKuData.getFinanceSummaryForPeriod(UI.financeYear, UI.financeMonth, UI.financePeriodMode);
  const allPeriodEntries = KosKuData.getBillsForSelection(UI.financeYear, UI.financeMonth, UI.financePeriodMode);
  const filteredBills = getFilteredBills();
  const ratioPct = fin.totalTagihanCount ? Math.round((fin.lunasCount / fin.totalTagihanCount) * 100) : 0;

  let barsHtml = '';
  if (UI.financePeriodMode === 'YEAR') {
    const monthly = KosKuData.getYearMonthlyBreakdown(UI.financeYear);
    const maxMonthRev = Math.max(...monthly.map(m => m.totalPemasukan + m.totalTunggakan + m.totalVerifikasi), 1);
    barsHtml = monthly.map(m => {
      const totalM = m.totalPemasukan + m.totalTunggakan + m.totalVerifikasi;
      const hPct = totalM === 0 ? 10 : Math.max(22, Math.round((totalM / maxMonthRev) * 100));
      const cls = totalM === 0 ? 'verifikasi' : m.belumBayarCount > 0 ? 'belum' : m.verifikasiCount > 0 ? 'verifikasi' : '';
      return `
        <div class="chart-bar-col clickable" data-drill-month="${m.monthIdx}" title="${m.fullLabel} ${UI.financeYear}: Pemasukan ${formatRupiah(m.totalPemasukan)} (${m.lunasCount}/${m.totalTagihanCount} Lunas)">
          <div class="chart-bar-fill ${cls}" style="height: ${hPct}%; opacity: ${totalM === 0 ? 0.35 : 1};"></div>
          <span class="chart-bar-label">${m.shortLabel.slice(0, 1)}</span>
        </div>
      `;
    }).join('');
  } else if (allPeriodEntries.length > 0) {
    const maxNominal = Math.max(...allPeriodEntries.map(e => e.bill.nominal), 1);
    barsHtml = allPeriodEntries.map(({ room, bill }) => {
      const st = bill.status;
      const cls = st === 'LUNAS' ? '' : st === 'PERLU_VERIFIKASI' ? 'verifikasi' : 'belum';
      const basePct = Math.round((bill.nominal / maxNominal) * 100);
      const hPct = st === 'LUNAS' ? basePct : st === 'PERLU_VERIFIKASI' ? Math.max(46, Math.round(basePct * 0.68)) : 30;
      return `
        <div class="chart-bar-col" title="Kamar ${room.nomor}: ${formatRupiah(bill.nominal)}">
          <div class="chart-bar-fill ${cls}" style="height: ${hPct}%"></div>
          <span class="chart-bar-label tabular">${room.nomor}</span>
        </div>
      `;
    }).join('');
  } else {
    barsHtml = `<span style="font-size:11.5px;font-weight:600;color:var(--muted-sage);align-self:center;">Belum ada tagihan di periode ini</span>`;
  }

  const filters = [
    { id: 'ALL', label: 'Semua', count: fin.totalTagihanCount, accent: '' },
    { id: 'BELUM_BAYAR', label: 'Belum Bayar', count: fin.belumBayarCount, accent: 'terracotta' },
    { id: 'PERLU_VERIFIKASI', label: 'Verifikasi', count: fin.verifikasiCount, accent: '' },
    { id: 'LUNAS', label: 'Lunas', count: fin.lunasCount, accent: '' },
  ];

  const isYearMode = UI.financePeriodMode === 'YEAR';

  main.innerHTML = `
    <div class="view-panel ${directionClass}">
      <section class="finance-top-stage">
        <div class="finance-period-nav">
          <button type="button" class="period-step-arrow" id="btn-period-prev" aria-label="Periode sebelumnya" title="Periode sebelumnya">${SVG.chevLeft}</button>
          <button type="button" class="finance-framed-title interactive" id="btn-framed-period-picker" title="Pilih bulan atau tahun laporan">
            <span>${isYearMode ? 'RINGKASAN TAHUNAN' : 'RINGKASAN'} • ${esc(getSelectedPeriodFullLabel())}</span>
            ${SVG.chevDown}
          </button>
          <button type="button" class="period-step-arrow" id="btn-period-next" aria-label="Periode berikutnya" title="Periode berikutnya">${SVG.chevRight}</button>
        </div>

        <div class="finance-deck-band">
          <div class="finance-deck-curve-bg" aria-hidden="true"></div>
          <div class="finance-cards-deck">
            <button type="button" class="hero-stat-card is-terracotta" data-quick-card-filter="BELUM_BAYAR">
              <span class="hero-card-eyebrow">Tunggakan</span>
              <strong class="hero-card-amount tabular">${formatRupiah(fin.totalTunggakan)}</strong>
              <span class="hero-card-pill tabular">${fin.belumBayarCount} Tagihan</span>
            </button>

            <button type="button" class="hero-stat-card is-featured" data-quick-card-filter="ALL">
              ${fin.pendingCount > 0 ? `<span class="hero-card-corner-badge tabular">${fin.pendingCount}</span>` : ''}
              <div>
                <div class="hero-card-eyebrow">${isYearMode ? `Pemasukan Tahun ${UI.financeYear}` : `Pemasukan ${formatPeriodShort(UI.financeYear, UI.financeMonth)}`}</div>
                <strong class="hero-card-amount tabular">${formatRupiah(fin.totalPemasukan)}</strong>
              </div>
              <div class="mini-bar-chart">${barsHtml}</div>
              <span class="hero-card-pill tabular">${fin.lunasCount}/${fin.totalTagihanCount} Lunas (${ratioPct}%)</span>
              <div class="hero-card-dots" aria-hidden="true">
                <span class="${UI.financeFilter === 'BELUM_BAYAR' ? 'active' : ''}"></span>
                <span class="${UI.financeFilter === 'ALL' || UI.financeFilter === 'LUNAS' ? 'active' : ''}"></span>
                <span class="${UI.financeFilter === 'PERLU_VERIFIKASI' ? 'active' : ''}"></span>
              </div>
            </button>

            <button type="button" class="hero-stat-card" data-quick-card-filter="PERLU_VERIFIKASI">
              <span class="hero-card-eyebrow">Verifikasi</span>
              <strong class="hero-card-amount tabular">${formatRupiah(fin.totalVerifikasi)}</strong>
              <span class="hero-card-pill tabular">${fin.verifikasiCount} Bukti</span>
            </button>
          </div>
        </div>
      </section>

      <section class="finance-sheet">
        <div class="finance-caption-center">
          ${isYearMode
            ? `Ketuk batang bulan di grafik untuk masuk ke rincian bulan, atau pilih periode di atas`
            : `Ketuk periode di atas untuk ganti bulan/tahun, atau kelola tagihan di bawah`
          }
        </div>
        <div class="finance-inline-search">
          <input type="text" id="finance-inline-search-input" placeholder="Cari penghuni, kamar, atau bulan..." value="${esc(UI.searchQuery)}" autocomplete="off" />
          ${SVG.search}
        </div>

        <div class="finance-filter-bar" role="tablist">
          ${filters.map(f => `
            <button type="button" role="tab" aria-selected="${UI.financeFilter === f.id}" class="finance-filter-tab ${UI.financeFilter === f.id ? 'active' : ''}" data-finance-filter="${f.id}">
              <span class="filter-count-dot tabular ${f.accent}">${f.count}</span>
              <span class="filter-tab-label">${f.label}</span>
            </button>
          `).join('')}
        </div>

        <div class="billing-list">${buildAdminBillingRowsHtml(filteredBills, allPeriodEntries.length)}</div>

        <div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:14px;">
          <button type="button" class="ticket-action-btn secondary" id="btn-dl-lap-keuangan">Unduh Laporan Keuangan (.txt)</button>
          <button type="button" class="ticket-action-btn secondary" id="btn-dl-lap-okupansi">Unduh Laporan Okupansi (.txt)</button>
          <button type="button" class="ticket-action-btn secondary" id="btn-remind-all-unpaid">Ingatkan Semua Tunggakan</button>
        </div>

        <div class="sheet-footer-note">
          <span>Periode aktif: ${esc(getSelectedPeriodFullLabel())}</span>
          <button type="button" class="reset-link-btn" id="btn-reset-demo-fin">Reset data demo</button>
        </div>
      </section>
    </div>
  `;

  document.getElementById('btn-period-prev')?.addEventListener('click', () => stepFinancePeriod(-1));
  document.getElementById('btn-period-next')?.addEventListener('click', () => stepFinancePeriod(1));
  document.getElementById('btn-framed-period-picker')?.addEventListener('click', () => {
    openBottomSheet({ type: 'period-picker', draftYear: UI.financeYear, draftMode: UI.financePeriodMode });
  });

  // Clicking a month bar in Annual view drills straight into that month!
  document.querySelectorAll('[data-drill-month]').forEach(bar => {
    bar.addEventListener('click', (e) => {
      e.stopPropagation();
      UI.financePeriodMode = 'MONTH';
      UI.financeMonth = Number(bar.dataset.drillMonth);
      syncAdminPeriodPillLabel();
      updateHeaderCountersOnly();
      renderAdminKeuangan('');
    });
  });

  document.querySelectorAll('[data-finance-filter]').forEach(btn => {
    btn.addEventListener('click', () => {
      if (UI.financeFilter === btn.dataset.financeFilter) return;
      UI.financeFilter = btn.dataset.financeFilter;
      renderAdminKeuangan('');
    });
  });

  document.querySelectorAll('[data-quick-card-filter]').forEach(card => {
    card.addEventListener('click', () => {
      const t = card.dataset.quickCardFilter;
      UI.financeFilter = UI.financeFilter === t && t !== 'ALL' ? 'ALL' : t;
      renderAdminKeuangan('');
    });
  });

  document.getElementById('finance-inline-search-input')?.addEventListener('input', (e) => {
    UI.searchQuery = e.target.value;
    const hInp = document.getElementById('header-search-input');
    if (hInp) hInp.value = UI.searchQuery;
    const listEl = document.querySelector('.billing-list');
    if (listEl) {
      listEl.innerHTML = buildAdminBillingRowsHtml(getFilteredBills(), allPeriodEntries.length);
      bindBillActionButtons();
    }
  });

  bindBillActionButtons();

  const buildReportRange = () => {
    if (UI.financePeriodMode === 'YEAR') {
      return { mulai: `${UI.financeYear}-01-01`, akhir: `${UI.financeYear}-12-31` };
    }
    const mm = String(UI.financeMonth + 1).padStart(2, '0');
    const lastDay = new Date(UI.financeYear, UI.financeMonth + 1, 0).getDate();
    return {
      mulai: `${UI.financeYear}-${mm}-01`,
      akhir: `${UI.financeYear}-${mm}-${String(lastDay).padStart(2, '0')}`,
    };
  };

  document.getElementById('btn-dl-lap-keuangan')?.addEventListener('click', () => {
    const r = buildReportRange();
    window.location.href = `${KOSKU_CTX}/laporan?jenis=keuangan&mulai=${r.mulai}&akhir=${r.akhir}&unduh=1`;
  });

  document.getElementById('btn-dl-lap-okupansi')?.addEventListener('click', () => {
    const r = buildReportRange();
    window.location.href = `${KOSKU_CTX}/laporan?jenis=okupansi&mulai=${r.mulai}&akhir=${r.akhir}&unduh=1`;
  });

  document.getElementById('btn-remind-all-unpaid')?.addEventListener('click', async () => {
    const res = await KosKuData.sendReminder({});
    if (!res.ok) return showToast(res.error || 'Gagal mengirim pengingat.', 'terracotta');
    showToast(res.message);
  });

  document.getElementById('btn-reset-demo-fin')?.addEventListener('click', async () => {
    const res = await KosKuData.reset();
    if (!res.ok) return showToast(res.error || 'Gagal reset data demo.', 'terracotta');
    syncSessionFromServer();
    UI.financePeriodMode = 'MONTH';
    UI.financeYear = KosKuData.state.activeYear;
    UI.financeMonth = KosKuData.state.activeMonth;
    showToast('Data demo KosKu dikembalikan ke awal.');
    renderHeader();
    renderAdminKeuangan('');
  });
}

function bindBillActionButtons() {
  document.querySelectorAll('[data-bill-action]').forEach(btn => {
    btn.addEventListener('click', () => openBottomSheet({
      type: btn.dataset.billAction,
      roomNo: btn.dataset.roomNo,
      periodKey: btn.dataset.periodKey || KosKuData.state.activePeriodKey,
    }));
  });

  document.getElementById('btn-generate-period-bills')?.addEventListener('click', async () => {
    const res = await KosKuData.generateBillsForPeriod(UI.financeYear, UI.financeMonth);
    if (!res.ok) return showToast(res.error || 'Gagal menerbitkan tagihan.', 'terracotta');
    showToast(res.message || 'Tagihan berhasil diterbitkan!');
    updateHeaderCountersOnly();
    renderAdminKeuangan('');
  });
}

function resolveSheetBill(room, pKey) {
  if (!room) return null;
  const activeKey = KosKuData.state.activePeriodKey;
  if (!pKey || pKey === activeKey) return room.tagihan;
  const parts = String(pKey).split('-');
  const yr = Number(parts[0]);
  const mIdx = Number(parts[1]) - 1;
  const match = KosKuData.getBillsForSelection(yr, mIdx, 'MONTH').find(e => e.room.nomor === room.nomor);
  return match ? match.bill : room.tagihan;
}

// ==========================================================================
// 5. ALL SOLID MATTE BOTTOM SHEETS (Tickets, Pay, Create, Notifs, Profile, etc.)
// ==========================================================================

function openBottomSheet(payload) {
  UI.activeSheet = payload;
  renderBottomSheetContent();
  const backdrop = document.getElementById('sheet-backdrop');
  const sheet = document.getElementById('bottom-sheet');
  sheet.style.transform = '';
  backdrop.classList.add('open');
  backdrop.setAttribute('aria-hidden', 'false');
  document.body.style.overflow = 'hidden';
}

function closeBottomSheet() {
  const backdrop = document.getElementById('sheet-backdrop');
  const sheet = document.getElementById('bottom-sheet');
  backdrop.classList.remove('open');
  backdrop.setAttribute('aria-hidden', 'true');
  sheet.style.transform = '';
  document.body.style.overflow = '';
  UI.activeSheet = null;
}

function ticketStatusPillHtml(status) {
  const map = {
    DIAJUKAN: ['Diajukan', 'sage-muted'],
    DIPROSES: ['Diproses', 'cream-solid'],
    SELESAI: ['Selesai', 'sage-solid'],
    DITOLAK: ['Ditolak', 'terracotta-soft'],
  };
  const [label, cls] = map[status] || [status, ''];
  return `<span class="matte-pill ${cls}" style="font-size:11px;padding:3px 9px;">${label}</span>`;
}

function renderBottomSheetContent() {
  if (!UI.activeSheet) return;
  const container = document.getElementById('sheet-content');
  const type = UI.activeSheet.type;
  const room = UI.activeSheet.roomNo ? KosKuData.getRoomByNo(UI.activeSheet.roomNo) : null;

  // --- ADMIN: TICKETS LIST & QUICK ACTIONS ---
  if (type === 'tickets' && room) {
    const tickets = room.tickets || [];
    const activeCount = KosKuData.getActiveTickets(room).length;

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Kamar ${room.nomor} — ${room.penghuni ? esc(room.penghuni.nama) : 'Kosong'}</h2>
            <p class="sheet-subtitle">${room.penghuni ? `${activeCount} tiket aktif • Total ${tickets.length} tiket` : 'Kamar belum berpenghuni • Siap huni'}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      ${tickets.length === 0 ? `
        <div class="empty-state-box">
          <div class="empty-state-icon">${SVG.checkCircle}</div>
          <div class="empty-state-title">Tidak ada tiket yang diajukan</div>
          <div class="empty-state-desc">${room.penghuni ? `${esc(room.penghuni.nama)} belum mengajukan komplain kerusakan maupun permintaan layanan.` : `Kamar ${room.nomor} saat ini kosong dan siap menerima penghuni baru.`}</div>
          ${!room.penghuni ? `<button type="button" class="btn-primary-matte" style="max-width:240px;margin-top:8px;" id="btn-empty-assign">+ Assign Penghuni</button>` : ''}
        </div>
      ` : `
        <div class="ticket-list">
          ${tickets.map((t, i) => `
            <article class="ticket-card">
              <div class="ticket-card-top">
                <div class="ticket-card-id-group">
                  <span class="ticket-num-circle tabular">${i + 1}</span>
                  <span class="ticket-category">${esc(t.kategori)}</span>
                </div>
                <div class="ticket-badges-row">
                  ${t.prioritas === 'DARURAT' ? `<span class="matte-pill terracotta-solid" style="font-size:10.5px;padding:3px 9px;">Darurat</span>` : ''}
                  ${ticketStatusPillHtml(t.status)}
                </div>
              </div>
              <h3 class="ticket-title">${esc(t.judul)}</h3>
              <p class="ticket-desc">${esc(t.deskripsi)}</p>
              <div class="ticket-meta-row tabular">
                <span>${esc(t.waktu)}</span>
                <span>${t.biaya > 0 ? `Estimasi ${formatRupiah(t.biaya)}` : 'Ditanggung Kos'}</span>
              </div>
              <div class="ticket-actions-row">
                ${t.status === 'DIAJUKAN' ? `
                  <button type="button" class="ticket-action-btn primary" data-ticket-id="${t.id}" data-next-status="DIPROSES">Verifikasi & Proses</button>
                  <button type="button" class="ticket-action-btn danger" data-ticket-id="${t.id}" data-next-status="DITOLAK">Tolak</button>
                ` : t.status === 'DIPROSES' ? `
                  <button type="button" class="ticket-action-btn primary" data-ticket-id="${t.id}" data-next-status="SELESAI">Tandai Selesai</button>
                  <button type="button" class="ticket-action-btn danger" data-ticket-id="${t.id}" data-next-status="DITOLAK">Tolak</button>
                ` : `
                  <span style="font-size:12px;color:var(--muted-gray);font-weight:600;">Status akhir (${esc(t.status)})</span>
                `}
              </div>
            </article>
          `).join('')}
        </div>
      `}

      ${room.penghuni ? `
        <div style="display:flex;gap:8px;margin-top:4px;">
          <button type="button" class="ticket-action-btn secondary" style="flex:1;padding:12px;" id="btn-vacate-room">
            Check-out (Kosongkan Kamar)
          </button>
          <button type="button" class="ticket-action-btn danger" style="flex:1;padding:12px;" id="btn-delete-room-tenant">
            Hapus Akun Penghuni
          </button>
        </div>
      ` : ''}
    `;

    document.getElementById('btn-empty-assign')?.addEventListener('click', () => {
      openBottomSheet({ type: 'assign-tenant', roomNo: room.nomor });
    });

    document.getElementById('btn-vacate-room')?.addEventListener('click', async () => {
      if (!confirm(`Check-out ${room.penghuni?.nama} dari Kamar ${room.nomor}? Akun dinonaktifkan dan riwayat tagihan tetap tersimpan.`)) return;
      const res = await KosKuData.vacateRoom(room.nomor);
      if (!res.ok) return showToast(res.error || 'Gagal check-out penghuni.', 'terracotta');
      showToast(res.message);
      closeBottomSheet();
      renderHeader();
      renderMain(false);
    });

    document.getElementById('btn-delete-room-tenant')?.addEventListener('click', async () => {
      const nama = room.penghuni?.nama || 'penghuni';
      if (!confirm(`HAPUS PERMANEN akun ${nama} (@${room.penghuni?.username})?\n\nKamar ${room.nomor} akan otomatis dikosongkan dan seluruh data tagihan/tiket milik ${nama} ikut dihapus dari database.`)) return;
      const res = await KosKuData.deleteTenant(room.penghuni.id);
      if (!res.ok) return showToast(res.error || 'Gagal menghapus penghuni.', 'terracotta');
      showToast(res.message, 'terracotta');
      closeBottomSheet();
      renderHeader();
      renderMain(false);
    });

    container.querySelectorAll('[data-ticket-id]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const nextStatus = btn.dataset.nextStatus;
        const res = await KosKuData.updateTicketStatus(btn.dataset.ticketId, nextStatus);
        if (!res.ok) return showToast(res.error || 'Gagal mengubah status tiket.', 'terracotta');
        showToast(res.message, nextStatus === 'DITOLAK' ? 'terracotta' : 'default');
        if (UI.session?.role === 'ADMIN' && UI.adminTab === 'hunian') {
          syncWheelTicketBadges();
          updateHunianInfoCard(false);
          syncCompanionActiveState();
        }
        renderBottomSheetContent();
      });
    });
  }

  // --- ADMIN: TAMBAH KAMAR BARU ---
  else if (type === 'add-room') {
    const tipeTerpilih = UI.activeSheet.draftTipe || 'REGULER';
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.logo}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Tambah Kamar Baru</h2>
            <p class="sheet-subtitle">Kamar Reguler atau VIP (harga otomatis dihitung)</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <form id="form-add-room" class="form-stack">
        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="rm-nomor">Nomor Kamar</label>
            <div class="matte-input-wrap"><input id="rm-nomor" class="matte-input" type="text" placeholder="misal: 205" required /></div>
          </div>
          <div class="field-group">
            <label class="field-label" for="rm-lantai">Lantai</label>
            <div class="matte-input-wrap"><input id="rm-lantai" class="matte-input tabular" type="number" min="1" value="1" required /></div>
          </div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="rm-tipe">Tipe Kamar</label>
            <div class="matte-input-wrap">
              <select id="rm-tipe" class="matte-select">
                <option value="REGULER" ${tipeTerpilih === 'REGULER' ? 'selected' : ''}>Reguler</option>
                <option value="VIP" ${tipeTerpilih === 'VIP' ? 'selected' : ''}>VIP</option>
              </select>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label" for="rm-harga">Harga Dasar (Rp)</label>
            <div class="matte-input-wrap"><input id="rm-harga" class="matte-input tabular" type="number" min="100000" step="50000" value="1450000" required /></div>
          </div>
        </div>

        ${tipeTerpilih === 'VIP' ? `
          <div class="field-group">
            <label class="field-label" for="rm-biaya-fas">Biaya Fasilitas VIP (AC & KM Dalam)</label>
            <div class="matte-input-wrap"><input id="rm-biaya-fas" class="matte-input tabular" type="number" min="0" step="50000" value="400000" required /></div>
          </div>
        ` : `
          <label class="check-label">
            <input id="rm-kipas" type="checkbox" checked />
            <span>Dilengkapi Kipas Angin</span>
          </label>
        `}

        <button type="submit" class="btn-primary-matte">Simpan Kamar Baru</button>
      </form>
    `;

    document.getElementById('rm-tipe')?.addEventListener('change', (e) => {
      UI.activeSheet.draftTipe = e.target.value;
      renderBottomSheetContent();
    });

    document.getElementById('form-add-room')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const nomor = document.getElementById('rm-nomor')?.value.trim();
      const lantai = document.getElementById('rm-lantai')?.value || '1';
      const tipe = document.getElementById('rm-tipe')?.value || 'REGULER';
      const hargaDasar = document.getElementById('rm-harga')?.value || '1450000';
      const biayaFasilitas = document.getElementById('rm-biaya-fas')?.value || '400000';
      const kipasAngin = document.getElementById('rm-kipas')?.checked ? 'true' : 'false';

      const res = await KosKuData.addRoom({
        nomor, lantai, tipe, hargaDasar, biayaFasilitas, kipasAngin, adaAC: 'true', kamarMandiDalam: 'true',
      });
      if (!res.ok) return showToast(res.error || 'Gagal menambah kamar.', 'terracotta');
      UI.activeRoomNo = nomor;
      showToast(res.message);
      closeBottomSheet();
      renderHeader();
      renderMain(false);
    });
  }

  // --- ADMIN: KELOLA & HAPUS PENGHUNI ---
  else if (type === 'tenants') {
    const allTenants = KosKuData.getTenants();
    const q = String(UI.activeSheet.query || '').trim().toLowerCase();
    const filtered = allTenants.filter(t => {
      if (!q) return true;
      return t.nama.toLowerCase().includes(q)
        || t.username.toLowerCase().includes(q)
        || (t.noHp || '').toLowerCase().includes(q)
        || (t.roomNo || '').toLowerCase().includes(q);
    });
    const aktifMenghuni = allTenants.filter(t => t.aktif && t.roomNo).length;
    const aktifTanpaKamar = allTenants.filter(t => t.aktif && !t.roomNo).length;
    const nonAktif = allTenants.filter(t => !t.aktif).length;

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.users}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Kelola Akun Penghuni</h2>
            <p class="sheet-subtitle tabular">${aktifMenghuni} menghuni • ${aktifTanpaKamar} belum dapat kamar • ${nonAktif} check-out</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <button type="button" class="btn-primary-matte" id="btn-open-create-tenant">
        ${SVG.user}
        <span>+ Tambah Akun Penghuni Baru</span>
      </button>

      <div class="finance-inline-search" style="margin:2px 0;">
        <input type="text" id="tenant-search-input" placeholder="Cari nama, username, HP, atau kamar..." value="${esc(UI.activeSheet.query || '')}" autocomplete="off" />
        ${SVG.search}
      </div>

      ${filtered.length === 0 ? `
        <div class="empty-state-box">
          <div class="empty-state-icon">${SVG.users}</div>
          <div class="empty-state-title">Tidak ada data penghuni</div>
          <div class="empty-state-desc">Belum ada akun penghuni yang cocok dengan pencarian.</div>
        </div>
      ` : `
        <div class="ticket-list">
          ${filtered.map(t => {
            const statusPill = !t.aktif
              ? `<span class="matte-pill" style="font-size:11px;padding:3px 9px;">Check-out${t.tanggalKeluar ? ` (${esc(t.tanggalKeluar)})` : ''}</span>`
              : t.roomNo
                ? `<span class="matte-pill sage-solid" style="font-size:11px;padding:3px 9px;">Kamar ${esc(t.roomNo)} (${esc(t.roomTipe)})</span>`
                : `<span class="matte-pill cream-solid" style="font-size:11px;padding:3px 9px;">Aktif • Belum Ada Kamar</span>`;
            return `
              <article class="ticket-card">
                <div class="ticket-card-top">
                  <div class="ticket-card-id-group">
                    <span class="ticket-num-circle">${getInitials(t.nama)}</span>
                    <div>
                      <strong style="font-size:14px;color:var(--charcoal);display:block;">${esc(t.nama)}</strong>
                      <span style="font-size:11.5px;color:var(--muted-gray);font-weight:600;">@${esc(t.username)} • ${esc(t.noHp)}</span>
                    </div>
                  </div>
                  ${statusPill}
                </div>
                <div class="ticket-meta-row tabular">
                  <span>Kontrak ${t.durasiBulan} bln: ${esc(t.periodeMulai)} – ${esc(t.periodeAkhir)}</span>
                </div>
                <div class="ticket-actions-row">
                  ${t.aktif && !t.roomNo ? `
                    <button type="button" class="ticket-action-btn primary" data-assign-existing="${esc(t.id)}">Tempatkan ke Kamar</button>
                  ` : ''}
                  ${t.aktif && t.roomNo ? `
                    <button type="button" class="ticket-action-btn secondary" data-checkout-room="${esc(t.roomNo)}" data-checkout-name="${esc(t.nama)}">Check-out</button>
                  ` : ''}
                  <button type="button" class="ticket-action-btn danger" data-delete-tenant="${esc(t.id)}" data-delete-name="${esc(t.nama)}" data-delete-room="${esc(t.roomNo || '')}">Hapus Permanen</button>
                </div>
              </article>
            `;
          }).join('')}
        </div>
      `}
    `;

    document.getElementById('btn-open-create-tenant')?.addEventListener('click', () => {
      openBottomSheet({ type: 'create-tenant' });
    });

    const searchInp = document.getElementById('tenant-search-input');
    searchInp?.addEventListener('input', (e) => {
      UI.activeSheet.query = e.target.value;
      renderBottomSheetContent();
      const restored = document.getElementById('tenant-search-input');
      if (restored) {
        restored.focus();
        restored.setSelectionRange(restored.value.length, restored.value.length);
      }
    });

    container.querySelectorAll('[data-assign-existing]').forEach(btn => {
      btn.addEventListener('click', () => {
        const vacant = (KosKuData.state.rooms || []).filter(r => !r.penghuni && r.statusKamar !== 'PERBAIKAN');
        if (!vacant.length) {
          return showToast('Belum ada kamar kosong tersedia. Tambah kamar dulu.', 'terracotta');
        }
        openBottomSheet({ type: 'assign-tenant', roomNo: vacant[0].nomor, preselectExistingId: btn.dataset.assignExisting });
      });
    });

    container.querySelectorAll('[data-checkout-room]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const rm = btn.dataset.checkoutRoom;
        const nm = btn.dataset.checkoutName;
        if (!confirm(`Check-out ${nm} dari Kamar ${rm}? Kamar akan kembali tersedia dan riwayat tagihan tetap aman.`)) return;
        const res = await KosKuData.vacateRoom(rm);
        if (!res.ok) return showToast(res.error || 'Gagal check-out.', 'terracotta');
        showToast(res.message);
        renderHeader();
        renderMain(false);
        renderBottomSheetContent();
      });
    });

    container.querySelectorAll('[data-delete-tenant]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const id = btn.dataset.deleteTenant;
        const nm = btn.dataset.deleteName;
        const rm = btn.dataset.deleteRoom;
        const warn = rm
          ? `HAPUS PERMANEN akun ${nm}?\n\nPenghuni ini sedang menempati Kamar ${rm}. Kamar ${rm} akan otomatis dikosongkan dan seluruh riwayat tagihan/tiket/notifikasinya ikut terhapus dari MySQL.`
          : `HAPUS PERMANEN akun ${nm} dari database MySQL? Seluruh riwayat tagihan, tiket, dan notifikasinya ikut terhapus.`;
        if (!confirm(warn)) return;
        const res = await KosKuData.deleteTenant(id);
        if (!res.ok) return showToast(res.error || 'Gagal menghapus penghuni.', 'terracotta');
        showToast(res.message, 'terracotta');
        renderHeader();
        renderMain(false);
        renderBottomSheetContent();
      });
    });
  }

  // --- ADMIN: BUAT AKUN PENGHUNI BARU (+ OPSIONAL LANGSUNG ASSIGN KAMAR) ---
  else if (type === 'create-tenant') {
    const vacantRooms = (KosKuData.state.rooms || []).filter(r => !r.penghuni && r.statusKamar !== 'PERBAIKAN');
    const applicants = KosKuData.state.pendingApplicants || [];
    const todayStr = new Date().toISOString().slice(0, 10);
    const defaultPw = generateInitialPassword();

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.user}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Tambah Akun Penghuni Baru</h2>
            <p class="sheet-subtitle">Buat akun login sekaligus atur kontrak &amp; penempatan kamar</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      ${applicants.length > 0 ? `
        <div class="demo-accounts-box">
          <span class="demo-box-title">Isi Cepat dari Pengajuan Calon Penghuni (${applicants.length})</span>
          <div class="demo-chips-grid">
            ${applicants.map(a => `
              <button type="button" class="demo-account-chip" data-ct-applicant="${esc(a.id)}">
                <div class="demo-chip-left">
                  <span class="demo-chip-circle">${getInitials(a.nama)}</span>
                  <div>
                    <span class="demo-chip-name">${esc(a.nama)}</span>
                    <span class="demo-chip-meta">${esc(a.noHp)} • ${esc(a.catatan)}</span>
                  </div>
                </div>
                <span class="demo-chip-arrow">Pilih</span>
              </button>
            `).join('')}
          </div>
        </div>
      ` : ''}

      <form id="form-create-tenant" class="form-stack">
        <input type="hidden" id="ct-applicant-id" value="" />

        <div class="field-group">
          <label class="field-label" for="ct-nama">Nama Lengkap Penghuni</label>
          <div class="matte-input-wrap">${SVG.user}<input id="ct-nama" class="matte-input" type="text" placeholder="contoh: Salsa Maulida" required /></div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="ct-hp">No. WhatsApp</label>
            <div class="matte-input-wrap"><input id="ct-hp" class="matte-input tabular" type="tel" placeholder="0812-xxxx-xxxx" required /></div>
          </div>
          <div class="field-group">
            <label class="field-label" for="ct-username">Username Login</label>
            <div class="matte-input-wrap"><input id="ct-username" class="matte-input" type="text" placeholder="contoh: salsa" required /></div>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="ct-password">Kata Sandi Awal Akun (dibagikan ke penghuni)</label>
          <div class="matte-input-wrap">
            ${SVG.lock}
            <input id="ct-password" class="matte-input tabular" type="text" value="${esc(defaultPw)}" required />
            <button type="button" class="pw-toggle-btn" id="btn-ct-gen-pw">Acak</button>
          </div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="ct-tgl-masuk">Tanggal Masuk</label>
            <div class="matte-input-wrap"><input id="ct-tgl-masuk" class="matte-input tabular" type="date" value="${todayStr}" required /></div>
          </div>
          <div class="field-group">
            <label class="field-label" for="ct-durasi">Durasi Kontrak</label>
            <div class="matte-input-wrap">
              <select id="ct-durasi" class="matte-select">
                <option value="12" selected>12 Bulan</option>
                <option value="6">6 Bulan</option>
                <option value="3">3 Bulan</option>
                <option value="1">1 Bulan</option>
              </select>
            </div>
          </div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="ct-room">Tempatkan ke Kamar (Opsional)</label>
            <div class="matte-input-wrap">
              <select id="ct-room" class="matte-select">
                <option value="">-- Belum ditempatkan dulu --</option>
                ${vacantRooms.map(r => `<option value="${esc(r.nomor)}">Kamar ${esc(r.nomor)} (Lt. ${r.lantai} • ${esc(r.tipe)} • ${formatRupiah(r.hargaSewa)})</option>`).join('')}
              </select>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label" for="ct-bill-status">Tagihan Bulan Pertama</label>
            <div class="matte-input-wrap">
              <select id="ct-bill-status" class="matte-select">
                <option value="BELUM_BAYAR">Belum Bayar (Terbitkan Tagihan)</option>
                <option value="LUNAS">Lunas (Bayar saat Check-in)</option>
              </select>
            </div>
          </div>
        </div>

        <button type="submit" class="btn-primary-matte">Buat Akun Penghuni</button>
      </form>
    `;

    const namaInp = document.getElementById('ct-nama');
    const userInp = document.getElementById('ct-username');
    const hpInp = document.getElementById('ct-hp');
    const pwInp = document.getElementById('ct-password');
    const appInp = document.getElementById('ct-applicant-id');
    let editedUser = false;

    userInp?.addEventListener('input', () => { editedUser = true; });
    namaInp?.addEventListener('input', () => {
      if (editedUser || !userInp) return;
      userInp.value = namaInp.value.trim().toLowerCase().split(/\s+/)[0]?.replace(/[^a-z0-9]/g, '') || '';
    });
    document.getElementById('btn-ct-gen-pw')?.addEventListener('click', () => {
      if (pwInp) pwInp.value = generateInitialPassword();
    });
    container.querySelectorAll('[data-ct-applicant]').forEach(btn => {
      btn.addEventListener('click', () => {
        const a = applicants.find(x => x.id === btn.dataset.ctApplicant);
        if (!a) return;
        if (namaInp) namaInp.value = a.nama;
        if (userInp) userInp.value = a.username;
        if (hpInp) hpInp.value = a.noHp;
        if (appInp) appInp.value = a.id;
        editedUser = true;
      });
    });

    document.getElementById('form-create-tenant')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const res = await KosKuData.createTenant({
        nama: namaInp?.value.trim(),
        username: userInp?.value.trim(),
        password: pwInp?.value.trim(),
        noHp: hpInp?.value.trim(),
        tanggalMasuk: document.getElementById('ct-tgl-masuk')?.value || todayStr,
        durasiBulan: document.getElementById('ct-durasi')?.value || '12',
        roomNo: document.getElementById('ct-room')?.value || '',
        statusAwal: document.getElementById('ct-bill-status')?.value || 'BELUM_BAYAR',
        applicantId: appInp?.value || '',
      });
      if (!res.ok) return showToast(res.error || 'Gagal membuat akun penghuni.', 'terracotta');
      showToast(res.message);
      renderHeader();
      renderMain(false);
      if (res.createdAccount) {
        openBottomSheet({ type: 'account-created', account: res.createdAccount });
      } else {
        closeBottomSheet();
      }
    });
  }

  // --- ADMIN: KARTU KREDENSIAL AKUN BARU (SIAP BAGIKAN KE PENGHUNI) ---
  else if (type === 'account-created' && UI.activeSheet.account) {
    const acc = UI.activeSheet.account;
    const kosName = KosKuData.getKosInfo().nama_kos || 'KosKu';
    const loginUrl = window.location.origin + (KOSKU_CTX || '/');
    const waText = `Halo ${acc.nama}, akun penghuni ${kosName} kamu sudah aktif!\n`
      + (acc.roomNo ? `Kamar: ${acc.roomNo}\n` : '')
      + `Masa Sewa: ${acc.periodeMulai} – ${acc.periodeAkhir} (${acc.durasiBulan} bulan)\n`
      + `Portal Login: ${loginUrl}\n`
      + `Username: ${acc.username}\n`
      + `Kata Sandi Awal: ${acc.password}\n`
      + `Silakan login dan segera ganti kata sandi di menu Profil.`;

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge" style="background:var(--sage);color:var(--cream);">${SVG.checkCircle}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Akun Penghuni Siap Dipakai</h2>
            <p class="sheet-subtitle">Bagikan detail login ini kepada penghuni baru</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-amount-banner">
          <span>Kredensial Login Penghuni</span>
          <strong class="tabular">@${esc(acc.username)}</strong>
        </div>
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Nama Penghuni</span><strong>${esc(acc.nama)}</strong></div>
          <div class="receipt-kv"><span>Kamar</span><strong class="tabular">${acc.roomNo ? `Kamar ${esc(acc.roomNo)}` : 'Belum ditempatkan'}</strong></div>
          <div class="receipt-kv"><span>Masa Sewa</span><strong class="tabular">${esc(acc.periodeMulai)} – ${esc(acc.periodeAkhir)}</strong></div>
          <div class="receipt-kv"><span>Username</span><strong class="tabular">${esc(acc.username)}</strong></div>
          <div class="receipt-kv"><span>Kata Sandi Awal</span><strong class="tabular" style="color:var(--sage-deep);">${esc(acc.password)}</strong></div>
        </div>
      </div>

      <button type="button" class="btn-primary-matte" id="btn-copy-new-account">Salin Info Akun (Siap Kirim WhatsApp)</button>
      <button type="button" class="ticket-action-btn secondary" style="width:100%;padding:12px;" id="btn-done-new-account">Selesai</button>
    `;

    document.getElementById('btn-copy-new-account')?.addEventListener('click', () => {
      if (navigator.clipboard?.writeText) navigator.clipboard.writeText(waText).catch(() => {});
      showToast('Info login penghuni disalin! Tinggal paste ke WhatsApp.');
    });
    document.getElementById('btn-done-new-account')?.addEventListener('click', closeBottomSheet);
  }

  // --- ADMIN: ASSIGN PENGHUNI KE KAMAR KOSONG ---
  else if (type === 'assign-tenant' && room) {
    const applicants = KosKuData.state.pendingApplicants || [];
    const unassigned = KosKuData.getUnassignedActiveTenants();
    const pickedId = UI.activeSheet.pickedApplicantId || null;
    const preselectExistingId = UI.activeSheet.preselectExistingId || '';
    const todayStr = new Date().toISOString().slice(0, 10);
    const defaultPw = generateInitialPassword();

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Assign Penghuni — Kamar ${room.nomor}</h2>
            <p class="sheet-subtitle">Lantai ${room.lantai} • ${room.tipe} • ${formatRupiah(room.hargaSewa)} / bulan</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      ${unassigned.length > 0 ? `
        <div class="demo-accounts-box">
          <span class="demo-box-title">Tempatkan Akun Penghuni yang Sudah Ada (${unassigned.length})</span>
          <div class="demo-chips-grid">
            ${unassigned.map(u => `
              <button type="button" class="demo-account-chip" data-assign-user-now="${esc(u.id)}" style="${preselectExistingId === u.id ? 'border-color:var(--sage);background:#FFFFFF;' : ''}">
                <div class="demo-chip-left">
                  <span class="demo-chip-circle">${getInitials(u.nama)}</span>
                  <div>
                    <span class="demo-chip-name">${esc(u.nama)}</span>
                    <span class="demo-chip-meta">@${esc(u.username)} • ${esc(u.noHp)} • Kontrak ${u.durasiBulan} bln</span>
                  </div>
                </div>
                <span class="demo-chip-arrow">Tempatkan →</span>
              </button>
            `).join('')}
          </div>
        </div>
      ` : ''}

      ${applicants.length > 0 ? `
        <div class="demo-accounts-box">
          <span class="demo-box-title">Atau Pilih dari Calon Penghuni (${applicants.length})</span>
          <div class="demo-chips-grid">
            ${applicants.map(a => `
              <button type="button" class="demo-account-chip" data-pick-applicant="${esc(a.id)}" style="${pickedId === a.id ? 'border-color:var(--sage);background:#FFFFFF;' : ''}">
                <div class="demo-chip-left">
                  <span class="demo-chip-circle">${getInitials(a.nama)}</span>
                  <div>
                    <span class="demo-chip-name">${esc(a.nama)}</span>
                    <span class="demo-chip-meta">${esc(a.noHp)} • ${esc(a.catatan)}</span>
                  </div>
                </div>
                <span class="demo-chip-arrow">Pilih</span>
              </button>
            `).join('')}
          </div>
        </div>
      ` : ''}

      <form id="form-assign-tenant" class="form-stack">
        <input type="hidden" id="asg-applicant-id" value="${esc(pickedId || '')}" />

        <div class="field-group">
          <label class="field-label" for="asg-nama">Buat Akun Baru — Nama Lengkap Penghuni</label>
          <div class="matte-input-wrap">
            ${SVG.user}
            <input id="asg-nama" class="matte-input" type="text" placeholder="contoh: Salsa Maulida" required />
          </div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="asg-username">Username Login</label>
            <div class="matte-input-wrap">
              <input id="asg-username" class="matte-input" type="text" placeholder="contoh: salsa" required />
            </div>
          </div>

          <div class="field-group">
            <label class="field-label" for="asg-hp">No. WhatsApp</label>
            <div class="matte-input-wrap">
              <input id="asg-hp" class="matte-input tabular" type="tel" placeholder="0812-xxxx-xxxx" required />
            </div>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="asg-password">Kata Sandi Awal Akun Penghuni</label>
          <div class="matte-input-wrap">
            ${SVG.lock}
            <input id="asg-password" class="matte-input tabular" type="text" value="${esc(defaultPw)}" required />
            <button type="button" class="pw-toggle-btn" id="btn-asg-gen-pw">Acak</button>
          </div>
        </div>

        <div class="room-quick-metrics">
          <div class="field-group">
            <label class="field-label" for="asg-tgl-masuk">Tanggal Masuk</label>
            <div class="matte-input-wrap"><input id="asg-tgl-masuk" class="matte-input tabular" type="date" value="${todayStr}" required /></div>
          </div>
          <div class="field-group">
            <label class="field-label" for="asg-durasi">Durasi Kontrak</label>
            <div class="matte-input-wrap">
              <select id="asg-durasi" class="matte-select">
                <option value="12">12 Bulan</option>
                <option value="6">6 Bulan</option>
                <option value="3">3 Bulan</option>
                <option value="1">1 Bulan</option>
              </select>
            </div>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="asg-bill-status">Status Tagihan Awal</label>
          <div class="matte-input-wrap">
            <select id="asg-bill-status" class="matte-select">
              <option value="BELUM_BAYAR">Belum Bayar (Terbitkan Tagihan)</option>
              <option value="LUNAS">Lunas (Bayar saat Check-in)</option>
            </select>
          </div>
        </div>

        <button type="submit" class="btn-primary-matte">Buat Akun &amp; Tempatkan di Kamar ${room.nomor}</button>
      </form>
    `;

    const namaInp = document.getElementById('asg-nama');
    const userInp = document.getElementById('asg-username');
    const hpInp = document.getElementById('asg-hp');
    const pwInp = document.getElementById('asg-password');
    const appIdInp = document.getElementById('asg-applicant-id');

    let userManuallyEdited = false;
    userInp?.addEventListener('input', () => { userManuallyEdited = true; });
    namaInp?.addEventListener('input', () => {
      if (userManuallyEdited || !userInp) return;
      userInp.value = namaInp.value.trim().toLowerCase().split(/\s+/)[0]?.replace(/[^a-z0-9]/g, '') || '';
    });
    document.getElementById('btn-asg-gen-pw')?.addEventListener('click', () => {
      if (pwInp) pwInp.value = generateInitialPassword();
    });

    container.querySelectorAll('[data-assign-user-now]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const statusAwal = document.getElementById('asg-bill-status')?.value || 'BELUM_BAYAR';
        const res = await KosKuData.assignTenantToRoom(room.nomor, {
          existingUserId: btn.dataset.assignUserNow,
          statusAwal,
        });
        if (!res.ok) return showToast(res.error || 'Gagal menempatkan penghuni.', 'terracotta');
        showToast(res.message);
        closeBottomSheet();
        renderHeader();
        renderMain(false);
      });
    });

    container.querySelectorAll('[data-pick-applicant]').forEach(btn => {
      btn.addEventListener('click', () => {
        const app = applicants.find(x => x.id === btn.dataset.pickApplicant);
        if (!app) return;
        if (namaInp) namaInp.value = app.nama;
        if (userInp) userInp.value = app.username;
        if (hpInp) hpInp.value = app.noHp;
        if (appIdInp) appIdInp.value = app.id;
        userManuallyEdited = true;
        container.querySelectorAll('[data-pick-applicant]').forEach(b => {
          const isAct = b.dataset.pickApplicant === app.id;
          b.style.borderColor = isAct ? 'var(--sage)' : 'transparent';
          b.style.backgroundColor = isAct ? '#FFFFFF' : 'var(--offwhite)';
        });
      });
    });

    document.getElementById('form-assign-tenant')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const nama = namaInp?.value.trim();
      const username = userInp?.value.trim();
      const password = pwInp?.value.trim();
      const noHp = hpInp?.value.trim();
      const tanggalMasuk = document.getElementById('asg-tgl-masuk')?.value || todayStr;
      const durasiBulan = document.getElementById('asg-durasi')?.value || '12';
      const statusAwal = document.getElementById('asg-bill-status')?.value || 'BELUM_BAYAR';
      const applicantId = appIdInp?.value || null;

      if (!nama || !username || !password) {
        return showToast('Nama, username, dan kata sandi awal wajib diisi.', 'terracotta');
      }

      const res = await KosKuData.assignTenantToRoom(room.nomor, {
        nama, username, password, noHp, tanggalMasuk, durasiBulan, statusAwal, applicantId,
      });
      if (!res.ok) return showToast(res.error || 'Gagal menempatkan penghuni.', 'terracotta');

      showToast(res.message);
      renderHeader();
      renderMain(false);
      if (res.createdAccount) {
        openBottomSheet({ type: 'account-created', account: res.createdAccount });
      } else {
        closeBottomSheet();
      }
    });
  }

  // --- PENGHUNI: BAYAR TAGIHAN ---
  else if (type === 'pay-bill' && room && room.tagihan) {
    const bill = room.tagihan;
    const payMethods = KosKuData.getPaymentMethods();
    const method = payMethods.find(m => m.id === UI.selectedPayMethod) || payMethods[0];
    if (!method) return;
    const baseTotal = bill.totalTagihan || bill.nominal;
    const fee = method.calcFee(baseTotal);
    const totalPay = baseTotal + fee;

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Bayar Tagihan ${esc(bill.periode)}</h2>
            <p class="sheet-subtitle">Pilih metode pembayaran yang paling nyaman</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="pay-methods-stack">
        ${payMethods.map(m => {
          const mFee = m.calcFee(baseTotal);
          return `
            <button type="button" class="pay-method-option ${method.id === m.id ? 'active' : ''}" data-pay-method="${esc(m.id)}">
              <div>
                <span class="pay-method-name">${esc(m.nama)}</span>
                <span class="pay-method-detail">${esc(m.detail)}</span>
              </div>
              <span class="pay-method-fee tabular">${mFee > 0 ? `+${formatRupiah(mFee)}` : 'Gratis'}</span>
            </button>
          `;
        }).join('')}
      </div>

      ${method.id === 'QRIS' ? `
        <div class="qris-preview-box">
          <div class="qris-svg-frame">${SVG.qrisMock}</div>
          <div>
            <strong style="font-size:13.5px;display:block;color:var(--charcoal);">Scan QRIS KosKu</strong>
            <span style="font-size:12px;color:var(--muted-gray);line-height:1.45;display:block;margin-top:2px;">
              Scan melalui GoPay, OVO, DANA, atau Mobile Banking lalu tekan tombol konfirmasi di bawah.
            </span>
          </div>
        </div>
      ` : ''}

      <div class="receipt-box">
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Sewa Kamar ${room.nomor}</span><strong class="tabular">${formatRupiah(bill.nominal)}</strong></div>
          ${bill.denda > 0 ? `<div class="receipt-kv"><span>Denda Keterlambatan</span><strong class="tabular" style="color:var(--terracotta);">${formatRupiah(bill.denda)}</strong></div>` : ''}
          <div class="receipt-kv"><span>Biaya Admin (${esc(method.shortName)})</span><strong class="tabular">${formatRupiah(fee)}</strong></div>
          <div class="receipt-kv"><span>Total Dibayar</span><strong class="tabular" style="font-size:16px;color:var(--sage-deep);">${formatRupiah(totalPay)}</strong></div>
        </div>
      </div>

      <button type="button" class="btn-primary-matte" id="btn-confirm-user-pay">
        Konfirmasi Pembayaran (${formatRupiah(totalPay)})
      </button>
    `;

    container.querySelectorAll('[data-pay-method]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.selectedPayMethod = btn.dataset.payMethod;
        renderBottomSheetContent();
      });
    });

    document.getElementById('btn-confirm-user-pay')?.addEventListener('click', async () => {
      const res = await KosKuData.payBill(bill.id, method.id);
      if (!res.ok) return showToast(res.error || 'Pembayaran gagal diproses.', 'terracotta');
      showToast(res.message || 'Konfirmasi pembayaran terkirim ke Admin!');
      closeBottomSheet();
      renderHeader();
      renderMain(false);
    });
  }

  // --- PENGHUNI: STATUS MENUNGGU VERIFIKASI ---
  else if (type === 'verify-status-user' && room && room.tagihan) {
    const bill = room.tagihan;
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Menunggu Verifikasi Admin</h2>
            <p class="sheet-subtitle">${esc(bill.id)} • ${esc(bill.periode)}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-amount-banner">
          <span>Bukti Bayar Sudah Diterima</span>
          <strong class="tabular">${formatRupiah(bill.nominal)}</strong>
        </div>
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Metode</span><strong>${esc(bill.metode)}</strong></div>
          <div class="receipt-kv"><span>Waktu Kirim</span><strong class="tabular">${esc(bill.tanggalBayar)}</strong></div>
          <div class="receipt-kv"><span>Referensi</span><strong class="tabular">${esc(bill.kodeBayar)}</strong></div>
        </div>
      </div>

      <p class="ticket-desc" style="text-align:center;">
        Admin akan memverifikasi pembayaran kamu maksimal 1×24 jam. Hubungi pengelola (${esc(KosKuData.state.adminAccount?.noHp || '-')}) bila perlu konfirmasi cepat.
      </p>
      <button type="button" class="btn-primary-matte" id="btn-close-verify-status">Mengerti</button>
    `;

    document.getElementById('btn-close-verify-status')?.addEventListener('click', closeBottomSheet);
  }

  // --- PENGHUNI: BUAT KOMPLAIN KERUSAKAN ---
  else if (type === 'create-complain' && room) {
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular" style="background:var(--terracotta);color:var(--offwhite);">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Ajukan Komplain Kerusakan</h2>
            <p class="sheet-subtitle">Laporan langsung masuk ke Roda Kamar Admin</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <form id="form-complain" class="form-stack">
        <div class="field-group">
          <label class="field-label" for="cmp-title">Judul Kerusakan</label>
          <div class="matte-input-wrap">
            <input id="cmp-title" class="matte-input" type="text" placeholder="contoh: Keran wastafel bocor" required />
          </div>
        </div>

        <div class="field-group">
          <label class="field-label">Tingkat Prioritas</label>
          <div class="priority-toggle-row">
            <button type="button" class="priority-opt-btn ${UI.selectedTicketPriority === 'NORMAL' ? 'active' : ''}" data-prio="NORMAL">Normal</button>
            <button type="button" class="priority-opt-btn ${UI.selectedTicketPriority === 'DARURAT' ? 'active urgent' : ''}" data-prio="DARURAT">Darurat</button>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="cmp-desc">Detail Keluhan</label>
          <textarea id="cmp-desc" class="matte-textarea" placeholder="Jelaskan lokasi & kondisi kerusakan agar teknisi cepat menangani..." required></textarea>
        </div>

        <button type="submit" class="btn-primary-matte" style="background:var(--terracotta);">Kirim Laporan Kerusakan</button>
      </form>
    `;

    container.querySelectorAll('[data-prio]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.selectedTicketPriority = btn.dataset.prio;
        container.querySelectorAll('[data-prio]').forEach(b => {
          const isAct = b.dataset.prio === UI.selectedTicketPriority;
          b.classList.toggle('active', isAct);
          b.classList.toggle('urgent', isAct && b.dataset.prio === 'DARURAT');
        });
      });
    });

    document.getElementById('form-complain')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const judul = document.getElementById('cmp-title')?.value.trim();
      const deskripsi = document.getElementById('cmp-desc')?.value.trim();
      if (!judul || !deskripsi) return showToast('Lengkapi judul dan detail keluhan.', 'terracotta');

      const res = await KosKuData.createComplain({
        judul, deskripsi, prioritas: UI.selectedTicketPriority, lokasi: `Kamar ${room.nomor}`,
      });
      if (!res.ok) return showToast(res.error || 'Gagal mengirim komplain.', 'terracotta');
      UI.selectedTicketPriority = 'NORMAL';
      showToast(res.message || 'Komplain kerusakan terkirim ke Admin Kos!');
      closeBottomSheet();
      UI.penghuniTab = 'tiket';
      renderHeader();
      renderMain(false);
    });
  }

  // --- PENGHUNI: PESAN LAYANAN ---
  else if (type === 'create-service' && room) {
    const services = KosKuData.getServiceCatalog();
    const selectedId = UI.activeSheet.serviceId || services[0]?.id;
    const srv = services.find(s => s.id === selectedId) || services[0];
    if (!srv) return;

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Pesan Layanan Kamar</h2>
            <p class="sheet-subtitle">Pilih layanan tambahan dari katalog ${esc(KosKuData.getKosInfo().nama_kos || 'KosKu')}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <form id="form-service" class="form-stack">
        <div class="pay-methods-stack">
          ${services.map(s => `
            <button type="button" class="pay-method-option ${s.id === srv.id ? 'active' : ''}" data-pick-srv="${esc(s.id)}">
              <div>
                <span class="pay-method-name">${esc(s.nama)}</span>
                <span class="pay-method-detail">${esc(s.estimasi)}</span>
              </div>
              <span class="pay-method-fee tabular">${formatRupiah(s.harga)}</span>
            </button>
          `).join('')}
        </div>

        <div class="field-group">
          <label class="field-label" for="srv-note">Catatan / Jadwal Pengambilan</label>
          <textarea id="srv-note" class="matte-textarea" placeholder="contoh: Mohon datang jam 10:00 WIB besok pagi..."></textarea>
        </div>

        <button type="submit" class="btn-primary-matte">Pesan Layanan (${formatRupiah(srv.harga)})</button>
      </form>
    `;

    container.querySelectorAll('[data-pick-srv]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.activeSheet.serviceId = btn.dataset.pickSrv;
        renderBottomSheetContent();
      });
    });

    document.getElementById('form-service')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const note = document.getElementById('srv-note')?.value.trim() || `Permintaan layanan ${srv.nama} untuk Kamar ${room.nomor}.`;
      const res = await KosKuData.createService({
        jenisLayanan: srv.nama, biaya: srv.harga, deskripsi: note,
      });
      if (!res.ok) return showToast(res.error || 'Gagal memesan layanan.', 'terracotta');
      showToast(res.message || `Pesanan "${srv.nama}" terkirim ke Admin Kos!`);
      closeBottomSheet();
      UI.penghuniTab = 'tiket';
      renderHeader();
      renderMain(false);
    });
  }

  // --- PENGHUNI: NOTIFICATIONS SHEET ---
  else if (type === 'notifications') {
    const roomNo = room ? room.nomor : '';
    const notifs = KosKuData.getNotificationsForRoom(roomNo);
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.bell}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">${roomNo ? `Notifikasi Kamar ${roomNo}` : 'Notifikasi Saya'}</h2>
            <p class="sheet-subtitle">${notifs.filter(n => !n.isRead).length} belum dibaca</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      ${notifs.some(n => !n.isRead) ? `
        <button type="button" class="ticket-action-btn secondary" style="width:100%;" id="btn-mark-all-read">Tandai Semua Sudah Dibaca</button>
      ` : ''}

      <div class="ticket-list">
        ${notifs.map(n => `
          <article class="notif-row ${n.isRead ? '' : 'unread'}">
            <div class="announcement-top">
              <span class="matte-pill ${n.isRead ? '' : 'sage-solid'}">${esc(n.kategori)}</span>
              <span style="font-size:11px;font-weight:600;color:var(--muted-gray);">${esc(n.waktu)}</span>
            </div>
            <h3 class="announcement-title">${esc(n.judul)}</h3>
            <p class="announcement-body">${esc(n.pesan)}</p>
          </article>
        `).join('')}
      </div>
    `;

    document.getElementById('btn-mark-all-read')?.addEventListener('click', async () => {
      const res = await KosKuData.markAllNotifRead();
      if (!res.ok) return showToast(res.error || 'Gagal memperbarui notifikasi.', 'terracotta');
      showToast('Semua notifikasi ditandai sudah dibaca.');
      renderPenghuniHeader();
      renderBottomSheetContent();
    });
  }

  // --- ADMIN: BROADCAST PENGUMUMAN ---
  else if (type === 'broadcast') {
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.megaphone}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Kirim Pengumuman Kos</h2>
            <p class="sheet-subtitle">Langsung tampil di Beranda & Notifikasi semua penghuni</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <form id="form-broadcast" class="form-stack">
        <div class="field-group">
          <label class="field-label" for="bc-title">Judul Pengumuman</label>
          <div class="matte-input-wrap">
            <input id="bc-title" class="matte-input" type="text" placeholder="contoh: Jadwal Bersih-Bersih Area Parkir" required />
          </div>
        </div>
        <div class="field-group">
          <label class="field-label" for="bc-msg">Isi Pesan</label>
          <textarea id="bc-msg" class="matte-textarea" placeholder="Tulis informasi untuk seluruh penghuni KosKu..." required></textarea>
        </div>
        <button type="submit" class="btn-primary-matte">Kirim ke Semua Penghuni</button>
      </form>
    `;

    document.getElementById('form-broadcast')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const judul = document.getElementById('bc-title')?.value.trim();
      const pesan = document.getElementById('bc-msg')?.value.trim();
      if (!judul || !pesan) return;
      const res = await KosKuData.broadcast({ judul, pesan });
      if (!res.ok) return showToast(res.error || 'Gagal mengirim pengumuman.', 'terracotta');
      showToast(res.message || 'Pengumuman berhasil dikirim!');
      closeBottomSheet();
    });
  }

  // --- PROFILE, QUICK ROLE SWITCH & LOGOUT SHEET ---
  else if (type === 'profile' && UI.session) {
    const isAdmin = UI.session.role === 'ADMIN';
    const userRoom = !isAdmin ? KosKuData.getRoomByNo(UI.session.roomNo) : null;
    const demoAccs = KosKuData.state.demoAccounts || [];

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${getInitials(UI.session.nama)}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">${esc(UI.session.nama)}</h2>
            <p class="sheet-subtitle">${isAdmin ? esc(KosKuData.state.adminAccount?.jabatan || 'Admin Pengelola') : (userRoom ? `Penghuni Kamar ${userRoom.nomor} (${userRoom.tipe})` : 'Penghuni • Belum Ditempatkan')}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Username</span><strong>@${esc(UI.session.username)}</strong></div>
          <div class="receipt-kv"><span>No. WhatsApp</span><strong class="tabular">${esc(isAdmin ? KosKuData.state.adminAccount.noHp : (userRoom?.penghuni?.noHp || UI.session.noHp || '-'))}</strong></div>
          ${!isAdmin && userRoom ? `<div class="receipt-kv"><span>Masa Sewa</span><strong class="tabular">${esc(userRoom.penghuni.periodeMulai)} – ${esc(userRoom.penghuni.periodeAkhir)}</strong></div>` : ''}
        </div>
      </div>

      <div class="demo-accounts-box">
        <span class="demo-box-title">Ubah Kata Sandi</span>
        <form id="form-change-pw" class="form-stack" style="gap:8px;">
          <div class="room-quick-metrics">
            <div class="matte-input-wrap"><input id="pw-lama" class="matte-input" type="password" placeholder="Sandi lama" required /></div>
            <div class="matte-input-wrap"><input id="pw-baru" class="matte-input" type="password" placeholder="Sandi baru" required /></div>
          </div>
          <button type="submit" class="ticket-action-btn primary" style="width:100%;">Simpan Kata Sandi Baru</button>
        </form>
      </div>

      ${isAdmin && demoAccs.length > 0 ? `
        <div class="demo-accounts-box">
          <span class="demo-box-title">Pratinjau Akun Penghuni (Demo)</span>
          <div class="profile-switch-list">
            ${demoAccs.slice(0, 2).map(a => `
              <button type="button" class="demo-account-chip" data-quick-switch="PENGHUNI:${esc(a.username)}:123">
                <div class="demo-chip-left">
                  <span class="demo-chip-circle tabular">${esc(a.roomNo)}</span>
                  <div><span class="demo-chip-name">${esc(a.nama)}</span><span class="demo-chip-meta">Kamar ${esc(a.roomNo)} (${esc(a.tipe)})</span></div>
                </div>
                <span class="demo-chip-arrow">Buka →</span>
              </button>
            `).join('')}
          </div>
        </div>
      ` : ''}

      <button type="button" class="ticket-action-btn danger" style="width:100%;padding:13px;display:inline-flex;align-items:center;justify-content:center;gap:8px;" id="btn-logout-now">
        ${SVG.logout}
        <span>Keluar ke Halaman Login</span>
      </button>
    `;

    document.getElementById('form-change-pw')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const lama = document.getElementById('pw-lama')?.value || '';
      const baru = document.getElementById('pw-baru')?.value || '';
      const res = await KosKuData.changePassword(lama, baru);
      if (!res.ok) return showToast(res.error || 'Gagal mengubah kata sandi.', 'terracotta');
      showToast(res.message || 'Kata sandi berhasil diperbarui.');
      closeBottomSheet();
    });

    container.querySelectorAll('[data-quick-switch]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const [r, u, pw] = btn.dataset.quickSwitch.split(':');
        const res = await KosKuData.authenticate(r, u, pw || '123');
        if (res.ok && KosKuData.state.session) {
          syncSessionFromServer();
          loginAs(UI.session);
        } else {
          showToast(res.error || 'Gagal beralih akun.', 'terracotta');
        }
      });
    });

    document.getElementById('btn-logout-now')?.addEventListener('click', () => { logoutToLogin(); });
  }

  // --- ADMIN: DYNAMIC PERIOD PICKER (BULAN & TAHUN) ---
  else if (type === 'period-picker') {
    const draftYear = UI.activeSheet.draftYear ?? UI.financeYear;
    const draftMode = UI.activeSheet.draftMode ?? UI.financePeriodMode;
    const months = KosKuData.getYearMonthlyBreakdown(draftYear);
    const yearSummary = KosKuData.getFinanceSummaryForPeriod(draftYear, 0, 'YEAR');
    const quickYears = [draftYear - 1, draftYear, draftYear + 1];

    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.calendar}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Pilih Periode Laporan</h2>
            <p class="sheet-subtitle">Pilih bulan spesifik atau rekap satu tahun penuh</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="period-mode-switch" role="tablist">
        <button type="button" class="period-mode-btn ${draftMode === 'MONTH' ? 'active' : ''}" data-draft-mode="MONTH">Laporan Bulanan</button>
        <button type="button" class="period-mode-btn ${draftMode === 'YEAR' ? 'active' : ''}" data-draft-mode="YEAR">Rekap Tahunan</button>
      </div>

      <div class="year-stepper-row">
        <button type="button" class="dial-step-btn" id="btn-picker-year-prev" aria-label="Tahun sebelumnya">${SVG.chevLeft}</button>
        <div class="year-pills-quick">
          ${quickYears.map(y => `
            <button type="button" class="year-quick-btn tabular ${y === draftYear ? 'active' : ''}" data-pick-year="${y}">${y}</button>
          `).join('')}
        </div>
        <button type="button" class="dial-step-btn" id="btn-picker-year-next" aria-label="Tahun berikutnya">${SVG.chevRight}</button>
      </div>

      ${draftMode === 'MONTH' ? `
        <div class="month-picker-grid">
          ${months.map(m => {
            const isSel = UI.financePeriodMode === 'MONTH' && UI.financeYear === draftYear && UI.financeMonth === m.monthIdx;
            const hasBills = m.totalTagihanCount > 0;
            const dotClass = !hasBills ? '' : m.pendingCount > 0 ? 'pending' : 'lunas';
            return `
              <button type="button" class="month-cell-btn ${isSel ? 'active' : ''}" data-pick-month="${m.monthIdx}">
                ${dotClass ? `<span class="month-status-dot ${dotClass}"></span>` : ''}
                <span class="month-cell-name">${m.shortLabel}</span>
                <span class="month-cell-meta tabular">${hasBills ? `${m.lunasCount}/${m.totalTagihanCount} Lunas` : 'Kosong'}</span>
              </button>
            `;
          }).join('')}
        </div>
      ` : `
        <div class="receipt-box">
          <div class="receipt-amount-banner">
            <span>Total Pemasukan Tahun ${draftYear}</span>
            <strong class="tabular">${formatRupiah(yearSummary.totalPemasukan)}</strong>
          </div>
          <div class="receipt-kv-list">
            <div class="receipt-kv"><span>Total Tagihan Tercatat</span><strong class="tabular">${yearSummary.totalTagihanCount} Tagihan</strong></div>
            <div class="receipt-kv"><span>Sudah Lunas</span><strong class="tabular">${yearSummary.lunasCount} Tagihan</strong></div>
            <div class="receipt-kv"><span>Tunggakan / Verifikasi</span><strong class="tabular">${formatRupiah(yearSummary.totalTunggakan + yearSummary.totalVerifikasi)}</strong></div>
          </div>
        </div>
        <button type="button" class="btn-primary-matte" id="btn-apply-year-mode">Tampilkan Rekap Tahun ${draftYear}</button>
      `}

      <button type="button" class="ticket-action-btn secondary" style="width:100%;padding:11px;" id="btn-jump-current-month">
        Kembali ke Bulan Ini (Desember 2026)
      </button>
    `;

    container.querySelectorAll('[data-draft-mode]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.activeSheet.draftMode = btn.dataset.draftMode;
        renderBottomSheetContent();
      });
    });

    document.getElementById('btn-picker-year-prev')?.addEventListener('click', () => {
      UI.activeSheet.draftYear = draftYear - 1;
      renderBottomSheetContent();
    });

    document.getElementById('btn-picker-year-next')?.addEventListener('click', () => {
      UI.activeSheet.draftYear = draftYear + 1;
      renderBottomSheetContent();
    });

    container.querySelectorAll('[data-pick-year]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.activeSheet.draftYear = Number(btn.dataset.pickYear);
        renderBottomSheetContent();
      });
    });

    container.querySelectorAll('[data-pick-month]').forEach(btn => {
      btn.addEventListener('click', () => {
        UI.financePeriodMode = 'MONTH';
        UI.financeYear = draftYear;
        UI.financeMonth = Number(btn.dataset.pickMonth);
        closeBottomSheet();
        syncAdminPeriodPillLabel();
        updateHeaderCountersOnly();
        renderAdminKeuangan('');
      });
    });

    document.getElementById('btn-apply-year-mode')?.addEventListener('click', () => {
      UI.financePeriodMode = 'YEAR';
      UI.financeYear = draftYear;
      closeBottomSheet();
      syncAdminPeriodPillLabel();
      updateHeaderCountersOnly();
      renderAdminKeuangan('');
    });

    document.getElementById('btn-jump-current-month')?.addEventListener('click', () => {
      UI.financePeriodMode = 'MONTH';
      UI.financeYear = KosKuData.state.activeYear;
      UI.financeMonth = KosKuData.state.activeMonth;
      closeBottomSheet();
      syncAdminPeriodPillLabel();
      updateHeaderCountersOnly();
      renderAdminKeuangan('');
    });
  }

  // --- ADMIN: VERIFY PAYMENT ---
  else if (type === 'verify' && room) {
    const bill = resolveSheetBill(room, UI.activeSheet.periodKey);
    if (!bill) return;
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Verifikasi Pembayaran</h2>
            <p class="sheet-subtitle">${esc(room.penghuni.nama)} • ${esc(bill.id)}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-amount-banner">
          <span>Nominal Ditransfer Penghuni</span>
          <strong class="tabular">${formatRupiah(bill.nominal)}</strong>
        </div>
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Kamar & Tipe</span><strong class="tabular">Kamar ${room.nomor} (${room.tipe})</strong></div>
          <div class="receipt-kv"><span>Periode Tagihan</span><strong>${esc(bill.periode)}</strong></div>
          <div class="receipt-kv"><span>Metode Pembayaran</span><strong>${esc(bill.metode || 'Transfer Bank')}</strong></div>
          <div class="receipt-kv"><span>Waktu Konfirmasi</span><strong class="tabular">${esc(bill.tanggalBayar || 'Baru saja')}</strong></div>
          <div class="receipt-kv"><span>Kode Referensi</span><strong class="tabular">${esc(bill.kodeBayar || '-')}</strong></div>
        </div>
      </div>

      <button type="button" class="btn-primary-matte" id="btn-approve-payment">Setujui & Tandai Lunas</button>
      <button type="button" class="ticket-action-btn danger" style="width:100%;padding:12px;" id="btn-reject-payment">Tolak Bukti (Kembalikan Belum Bayar)</button>
    `;

    document.getElementById('btn-approve-payment')?.addEventListener('click', async () => {
      const res = await KosKuData.verifyPayment(bill.idPembayaran, bill.id);
      if (!res.ok) return showToast(res.error || 'Gagal memverifikasi pembayaran.', 'terracotta');
      showToast(res.message || `Pembayaran kamar ${room.nomor} diverifikasi Lunas!`);
      updateHeaderCountersOnly();
      if (UI.adminTab === 'hunian') updateHunianInfoCard(false);
      else renderAdminKeuangan('');
      closeBottomSheet();
    });

    document.getElementById('btn-reject-payment')?.addEventListener('click', async () => {
      const res = await KosKuData.rejectPayment(bill.idPembayaran, bill.id);
      if (!res.ok) return showToast(res.error || 'Gagal menolak pembayaran.', 'terracotta');
      showToast(res.message || `Bukti bayar kamar ${room.nomor} ditolak.`, 'terracotta');
      updateHeaderCountersOnly();
      if (UI.adminTab === 'hunian') updateHunianInfoCard(false);
      else renderAdminKeuangan('');
      closeBottomSheet();
    });
  }

  // --- ADMIN: REMIND BILL ---
  else if (type === 'remind' && room) {
    const bill = resolveSheetBill(room, UI.activeSheet.periodKey);
    if (!bill) return;
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular" style="background:var(--terracotta);color:var(--offwhite);">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Kirim Pengingat Tagihan</h2>
            <p class="sheet-subtitle">${esc(room.penghuni.nama)} • ${esc(room.penghuni.noHp)}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-amount-banner" style="background:var(--terracotta);color:var(--offwhite);">
          <span style="color:var(--terracotta-soft);">Tagihan Belum Dibayar • Jatuh Tempo ${esc(bill.jatuhTempo)}</span>
          <strong class="tabular">${formatRupiah(bill.nominal)}</strong>
        </div>
        <p class="ticket-desc">Notifikasi pengingat akan langsung muncul di lonceng aplikasi penghuni <strong>${esc(room.penghuni.nama)}</strong>.</p>
      </div>

      <button type="button" class="btn-primary-matte" style="background:var(--terracotta);" id="btn-send-reminder">${SVG.bell}<span>Kirim Pengingat Sekarang</span></button>
      <button type="button" class="ticket-action-btn secondary" style="width:100%;padding:12px;" id="btn-mark-cash-paid">Tandai Sudah Bayar Tunai</button>
    `;

    document.getElementById('btn-send-reminder')?.addEventListener('click', async () => {
      const pesan = `Halo ${room.penghuni.nama}, tagihan sewa kamar ${room.nomor} periode ${bill.periode} sebesar ${formatRupiah(bill.totalTagihan || bill.nominal)} menunggu pembayaran.`;
      const res = await KosKuData.sendReminder({ roomNo: room.nomor, pesan });
      if (!res.ok) return showToast(res.error || 'Gagal mengirim pengingat.', 'terracotta');
      showToast(res.message || `Pengingat terkirim ke ${room.penghuni.nama}.`);
      closeBottomSheet();
    });

    document.getElementById('btn-mark-cash-paid')?.addEventListener('click', async () => {
      const res = await KosKuData.markCashPaid(bill.id);
      if (!res.ok) return showToast(res.error || 'Gagal mencatat pembayaran tunai.', 'terracotta');
      showToast(res.message || `Pembayaran tunai kamar ${room.nomor} dicatat Lunas!`);
      updateHeaderCountersOnly();
      if (UI.adminTab === 'hunian') updateHunianInfoCard(false);
      else renderAdminKeuangan('');
      closeBottomSheet();
    });
  }

  // --- RECEIPT (CURRENT OR HISTORY) ---
  else if ((type === 'receipt' || type === 'history-receipt') && room) {
    const bill = type === 'history-receipt' ? UI.activeSheet.historyItem : resolveSheetBill(room, UI.activeSheet.periodKey);
    if (!bill) return;
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge tabular">${room.nomor}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Struk Pembayaran Lunas</h2>
            <p class="sheet-subtitle">${esc(bill.id)} • ${esc(room.penghuni.nama)}</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <div class="receipt-box">
        <div class="receipt-amount-banner">
          <span>Status Pembayaran: LUNAS</span>
          <strong class="tabular">${formatRupiah(bill.totalDibayar || bill.nominal)}</strong>
        </div>
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Nomor Kamar</span><strong class="tabular">Kamar ${room.nomor} • Lt. ${room.lantai} (${room.tipe})</strong></div>
          <div class="receipt-kv"><span>Nama Penghuni</span><strong>${esc(room.penghuni.nama)}</strong></div>
          <div class="receipt-kv"><span>Periode Sewa</span><strong>${esc(bill.periode)}</strong></div>
          <div class="receipt-kv"><span>Biaya Admin</span><strong class="tabular">${formatRupiah(bill.biayaAdmin || 0)}</strong></div>
          <div class="receipt-kv"><span>Metode Bayar</span><strong>${esc(bill.metode || '-')}</strong></div>
          <div class="receipt-kv"><span>Waktu Lunas</span><strong class="tabular">${esc(bill.tanggalBayar || '-')}</strong></div>
          <div class="receipt-kv"><span>ID Pembayaran</span><strong class="tabular">${esc(bill.kodeBayar || '-')}</strong></div>
        </div>
      </div>

      <button type="button" class="btn-primary-matte" id="btn-copy-receipt">Salin Ringkasan Struk</button>
      ${bill.idPembayaran ? `
        <a class="ticket-action-btn secondary" style="width:100%;padding:12px;text-align:center;text-decoration:none;display:block;" target="_blank" href="${KOSKU_CTX}/struk?id=${encodeURIComponent(bill.idPembayaran)}">
          Buka Halaman Cetak Struk Resmi
        </a>
      ` : ''}
    `;

    document.getElementById('btn-copy-receipt')?.addEventListener('click', () => {
      const summary = bill.struk || `Struk KosKu (${bill.id}) - Kamar ${room.nomor} (${room.penghuni.nama}) - ${bill.periode}: ${formatRupiah(bill.totalDibayar || bill.nominal)} [LUNAS]`;
      if (navigator.clipboard?.writeText) navigator.clipboard.writeText(summary).catch(() => {});
      showToast('Ringkasan struk berhasil disalin.');
    });
  }

  // --- LOGIN HELPERS: FORGOT PASSWORD & REGISTER NEW RESIDENT ---
  else if (type === 'forgot-pw') {
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.lock}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Bantuan Reset Sandi</h2>
            <p class="sheet-subtitle">Hubungi Admin KosKu untuk reset kata sandi</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>
      <div class="receipt-box">
        <p class="ticket-desc">Untuk keamanan akun penghuni, reset kata sandi dilakukan langsung oleh pengelola KosKu melalui WhatsApp terdaftar.</p>
        <div class="receipt-kv-list">
          <div class="receipt-kv"><span>Admin Pengelola</span><strong>${esc(KosKuData.state.adminAccount.nama)}</strong></div>
          <div class="receipt-kv"><span>WhatsApp Admin</span><strong class="tabular">${esc(KosKuData.state.adminAccount.noHp)}</strong></div>
          <div class="receipt-kv"><span>Sandi Akun Demo</span><strong>Admin: admin123 • Penghuni: 123</strong></div>
        </div>
      </div>
      <button type="button" class="btn-primary-matte" id="btn-close-forgot">Mengerti</button>
    `;
    document.getElementById('btn-close-forgot')?.addEventListener('click', closeBottomSheet);
  }

  else if (type === 'register-room') {
    const vacant = KosKuData.state.rooms.filter(r => !r.penghuni);
    container.innerHTML = `
      <div class="sheet-header">
        <div class="sheet-header-left">
          <div class="sheet-room-badge">${SVG.logo}</div>
          <div>
            <h2 class="sheet-title" id="sheet-title">Ajukan Sewa Kamar Baru</h2>
            <p class="sheet-subtitle">${vacant.length} kamar tersedia siap huni saat ini</p>
          </div>
        </div>
        <button type="button" class="sheet-close-btn" id="btn-sheet-close" aria-label="Tutup">${SVG.close}</button>
      </div>

      <form id="form-register-room" class="form-stack">
        <div class="field-group">
          <label class="field-label" for="reg-nama">Nama Lengkap</label>
          <div class="matte-input-wrap"><input id="reg-nama" class="matte-input" type="text" placeholder="Nama lengkap calon penghuni" required /></div>
        </div>
        <div class="field-group">
          <label class="field-label" for="reg-hp">Nomor WhatsApp</label>
          <div class="matte-input-wrap"><input id="reg-hp" class="matte-input" type="tel" placeholder="0812-xxxx-xxxx" required /></div>
        </div>
        <div class="field-group">
          <label class="field-label" for="reg-room">Pilih Kamar Tersedia</label>
          <div class="matte-input-wrap">
            <select id="reg-room" class="matte-select">
              ${vacant.length
                ? vacant.map(r => `<option value="${r.nomor}">Kamar ${r.nomor} (Lt. ${r.lantai} • ${r.tipe} • ${formatRupiah(r.hargaSewa)}/bln)</option>`).join('')
                : `<option value="">Semua kamar sedang terisi (Daftar Tunggu)</option>`
              }
            </select>
          </div>
        </div>
        <button type="submit" class="btn-primary-matte">Kirim Pengajuan Sewa</button>
      </form>
    `;

    document.getElementById('form-register-room')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const nama = document.getElementById('reg-nama')?.value.trim();
      const hp = document.getElementById('reg-hp')?.value.trim();
      const preferredRoom = document.getElementById('reg-room')?.value || '';
      if (!nama || !hp) return;
      const res = await KosKuData.addApplicant({ nama, noHp: hp, preferredRoom });
      if (!res.ok) return showToast(res.error || 'Gagal mengirim pengajuan.', 'terracotta');
      showToast(`Pengajuan ${nama} tersimpan! Admin bisa langsung assign di Kamar Kosong.`);
      closeBottomSheet();
    });
  }

  document.getElementById('btn-sheet-close')?.addEventListener('click', closeBottomSheet);
}

// ==========================================================================
// 6. SHEET GESTURES & ROOT ORCHESTRATOR
// ==========================================================================

function initSheetGestures() {
  const backdrop = document.getElementById('sheet-backdrop');
  const sheet = document.getElementById('bottom-sheet');
  const dragZone = document.getElementById('sheet-drag-zone');

  backdrop.addEventListener('click', (e) => { if (e.target === backdrop) closeBottomSheet(); });

  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && UI.activeSheet) return closeBottomSheet();
    if (!UI.activeSheet && UI.session?.role === 'ADMIN' && UI.adminTab === 'hunian' && document.activeElement?.tagName !== 'INPUT') {
      const rooms = getFilteredRoomsForHunian();
      const idx = rooms.findIndex(r => r.nomor === UI.activeRoomNo);
      if ((e.key === 'ArrowDown' || e.key === 'ArrowRight') && idx >= 0 && idx < rooms.length - 1) {
        e.preventDefault();
        selectRoomAnimated(rooms[idx + 1].nomor);
      } else if ((e.key === 'ArrowUp' || e.key === 'ArrowLeft') && idx > 0) {
        e.preventDefault();
        selectRoomAnimated(rooms[idx - 1].nomor);
      }
    }
  });

  let startY = 0, currentY = 0, dragging = false;
  dragZone.addEventListener('pointerdown', (e) => {
    dragging = true; startY = e.clientY; currentY = 0;
    sheet.classList.add('dragging');
    dragZone.setPointerCapture(e.pointerId);
  });
  dragZone.addEventListener('pointermove', (e) => {
    if (!dragging) return;
    currentY = Math.max(0, e.clientY - startY);
    sheet.style.transform = `translateY(${currentY}px)`;
  });
  const endSwipe = () => {
    if (!dragging) return;
    dragging = false;
    sheet.classList.remove('dragging');
    if (currentY > 85) closeBottomSheet();
    else sheet.style.transform = '';
  };
  dragZone.addEventListener('pointerup', endSwipe);
  dragZone.addEventListener('pointercancel', endSwipe);
}

function renderMain(isTabSwitch = false, explicitDir = '') {
  if (!UI.session) {
    renderLoginScreen();
    return;
  }

  if (UI.session.role === 'ADMIN') {
    const dir = explicitDir || (isTabSwitch ? (UI.adminTab === 'keuangan' ? 'from-right' : 'from-left') : '');
    if (UI.adminTab === 'hunian') renderAdminHunian(dir);
    else renderAdminKeuangan(dir);
  } else {
    const dir = explicitDir || '';
    if (UI.penghuniTab === 'beranda') renderPenghuniBeranda(dir);
    else if (UI.penghuniTab === 'tagihan') renderPenghuniTagihan(dir);
    else renderPenghuniTiket(dir);
  }
}

function renderApp() {
  if (!UI.session) {
    renderLoginScreen();
  } else {
    renderHeader();
    renderMain(false);
  }
}

initSheetGestures();
(async function bootstrapKosKu() {
  await KosKuData.load();
  syncSessionFromServer();
  renderApp();
})();
