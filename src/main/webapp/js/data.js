/* ==========================================================================
   KosKu Data Layer — Terhubung langsung ke Java Servlet Backend (/api/*)
   Semua data dikelola oleh 5 Manager OOP & disimpan ke file CSV di server.
   ========================================================================== */

const KOSKU_CTX = (typeof window !== 'undefined' && window.KOSKU_CTX) ? window.KOSKU_CTX : '';

const MONTH_NAMES = [
  'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
  'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember',
];

const MONTH_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

function periodKey(year, monthIdx) {
  return `${year}-${String(monthIdx + 1).padStart(2, '0')}`;
}

function formatPeriodLabel(year, monthIdx) {
  return `${MONTH_NAMES[monthIdx]} ${year}`;
}

function formatPeriodShort(year, monthIdx) {
  return `${MONTH_SHORT[monthIdx]} ${year}`;
}

// Cocok dengan PaymentMethod backend: TransferBank (Rp2.500), EWallet (1%, min Rp1.000), Tunai (Rp0)
const PAYMENT_METHODS = [
  {
    id: 'TRANSFER_BCA',
    nama: 'Transfer Bank (BCA)',
    shortName: 'Transfer Bank',
    detail: 'No. Rek 8820-1145-90 a.n. KosKu Management',
    calcFee: () => 2500,
    feeLabel: '+Rp 2.500',
  },
  {
    id: 'QRIS',
    nama: 'E-Wallet / QRIS Instan',
    shortName: 'E-Wallet',
    detail: 'GoPay, OVO, DANA, ShopeePay (biaya 1%, min Rp 1.000)',
    calcFee: (amount) => Math.max(1000, Math.round(Number(amount || 0) * 0.01)),
    feeLabel: '1% (min Rp 1.000)',
  },
  {
    id: 'TUNAI',
    nama: 'Tunai ke Admin Kos',
    shortName: 'Tunai',
    detail: 'Bayar langsung di meja pengelola Lt. 1 (08:00–20:00)',
    calcFee: () => 0,
    feeLabel: 'Gratis',
  },
];

const SERVICE_CATALOG = [
  { id: 'SRV-LAUNDRY', nama: 'Laundry Express (5 kg + Setrika)', harga: 35000, estimasi: 'Selesai 1 hari', icon: 'shirt' },
  { id: 'SRV-CLEAN',   nama: 'Pembersihan Kamar (Deep Clean)',   harga: 25000, estimasi: 'Durasi ~45 menit', icon: 'spark' },
  { id: 'SRV-BED',     nama: 'Ganti Sprei & Bedcover',           harga: 20000, estimasi: 'Sprei bersih wangi', icon: 'bed' },
  { id: 'SRV-WATER',   nama: 'Isi Ulang Galon Air Mineral',      harga: 10000, estimasi: 'Antar ke pintu kamar', icon: 'drop' },
];

function createEmptyState() {
  const now = new Date();
  return {
    session: null,
    periodeAktif: formatPeriodLabel(now.getFullYear(), now.getMonth()),
    activePeriodKey: periodKey(now.getFullYear(), now.getMonth()),
    activeYear: now.getFullYear(),
    activeMonth: now.getMonth(),
    adminAccount: { nama: 'Admin KosKu', username: 'admin', noHp: '080000000000', jabatan: 'Pengelola KosKu' },
    rooms: [],
    notifications: [],
    pendingApplicants: [],
    demoAccounts: [],
  };
}

const KosKuData = {
  state: createEmptyState(),

  async api(endpoint, params = null) {
    const url = `${KOSKU_CTX}/api${endpoint}`;
    const options = {
      method: params ? 'POST' : 'GET',
      credentials: 'same-origin',
      headers: {},
    };
    if (params) {
      const body = new URLSearchParams();
      for (const [k, v] of Object.entries(params)) {
        if (v !== undefined && v !== null) body.append(k, String(v));
      }
      options.headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
      options.body = body.toString();
    }
    const resp = await fetch(url, options);
    const data = await resp.json().catch(() => ({
      ok: false,
      error: `Respon server tidak valid (HTTP ${resp.status} di ${url}). Pastikan server menggunakan Apache Tomcat 10.1 / 11.`,
    }));
    if (data && data.state) {
      this.state = data.state;
    }
    if (!resp.ok || !data.ok) {
      return { ok: false, error: data.error || `Gagal (${resp.status})` };
    }
    return data;
  },

  async load() {
    const res = await this.api('/state');
    return res.ok ? this.state : this.state;
  },

  save() {
    // Penyimpanan kini dilakukan langsung oleh class Manager di server (CSV).
  },

  async reset() {
    return this.api('/demo/reset', { confirm: '1' });
  },

  async authenticate(role, identifier, password) {
    return this.api('/login', { role, username: identifier, password });
  },

  async logout() {
    return this.api('/logout', { confirm: '1' });
  },

  async changePassword(lama, baru) {
    return this.api('/password', { lama, baru });
  },

  async addApplicant({ nama, noHp, preferredRoom }) {
    return this.api('/applicant', { nama, noHp, preferredRoom: preferredRoom || '' });
  },

  async addRoom(payload) {
    return this.api('/kamar/tambah', payload);
  },

  async deleteRoom(nomor) {
    return this.api('/kamar/hapus', { nomor });
  },

  async setRoomStatus(nomor, status) {
    return this.api('/kamar/status', { nomor, status });
  },

  async assignTenantToRoom(roomNo, payload) {
    return this.api('/kamar/assign', {
      roomNo,
      nama: payload.nama,
      username: payload.username,
      noHp: payload.noHp || '',
      statusAwal: payload.statusAwal || 'BELUM_BAYAR',
      applicantId: payload.applicantId || '',
      periode: this.state.activePeriodKey || '',
    });
  },

  async vacateRoom(roomNo) {
    return this.api('/kamar/checkout', { roomNo });
  },

  async generateBillsForPeriod(year, monthIdx) {
    return this.api('/tagihan/generate', { periode: periodKey(year, monthIdx) });
  },

  async payBill(idTagihan, metode) {
    return this.api('/tagihan/bayar', { idTagihan, metode });
  },

  async verifyPayment(idPembayaran, idTagihan) {
    return this.api('/tagihan/verifikasi', { idPembayaran: idPembayaran || '', idTagihan: idTagihan || '' });
  },

  async rejectPayment(idPembayaran, idTagihan) {
    return this.api('/tagihan/tolak', { idPembayaran: idPembayaran || '', idTagihan: idTagihan || '' });
  },

  async markCashPaid(idTagihan) {
    return this.api('/tagihan/bayar-tunai', { idTagihan });
  },

  async createComplain({ judul, deskripsi, prioritas, lokasi }) {
    return this.api('/tiket/komplain', { judul, deskripsi, prioritas, lokasi: lokasi || '' });
  },

  async createService({ jenisLayanan, biaya, deskripsi, jadwal }) {
    return this.api('/tiket/layanan', { jenisLayanan, biaya, deskripsi, jadwal: jadwal || '' });
  },

  async updateTicketStatus(idTiket, status) {
    return this.api('/tiket/status', { idTiket, status });
  },

  async cancelTicket(idTiket) {
    return this.api('/tiket/batal', { idTiket });
  },

  async broadcast({ judul, pesan }) {
    return this.api('/notifikasi/broadcast', { judul, pesan });
  },

  async sendReminder({ roomNo, pesan }) {
    return this.api('/notifikasi/pengingat', { roomNo: roomNo || '', pesan: pesan || '' });
  },

  async markAllNotifRead() {
    return this.api('/notifikasi/baca-semua', { confirm: '1' });
  },

  // ---------- Pure Read/Query Helpers ----------

  getRoomByNo(roomNo) {
    return (this.state.rooms || []).find(r => r.nomor === roomNo) || null;
  },

  getActiveTickets(room) {
    return (room?.tickets || []).filter(t => t.status === 'DIAJUKAN' || t.status === 'DIPROSES');
  },

  hasUrgentActiveTicket(room) {
    return this.getActiveTickets(room).some(t => t.prioritas === 'DARURAT');
  },

  getOccupiedRooms() {
    return (this.state.rooms || []).filter(r => Boolean(r.penghuni));
  },

  getBillableRooms() {
    return (this.state.rooms || []).filter(r => Boolean(r.penghuni && r.tagihan));
  },

  getBillsForSelection(year, monthIdx, mode = 'MONTH') {
    const targetKey = periodKey(year, monthIdx);
    const results = [];

    for (const room of (this.state.rooms || [])) {
      if (!room.penghuni) continue;

      const roomBills = [];
      if (room.tagihan) {
        roomBills.push(room.tagihan);
      }
      for (const c of (room.extraBills || [])) {
        roomBills.push(c);
      }

      const seen = new Set();
      for (const b of roomBills) {
        const key = b.periodKey || periodKey(b.year, b.monthIdx);
        if (seen.has(key)) continue;
        seen.add(key);
        const match = mode === 'YEAR' ? b.year === year : key === targetKey;
        if (match) {
          results.push({ room, bill: b, normalized: b, year: b.year, monthIdx: b.monthIdx, periodKey: key });
        }
      }
    }

    results.sort((a, b) => {
      if (b.year !== a.year) return b.year - a.year;
      if (b.monthIdx !== a.monthIdx) return b.monthIdx - a.monthIdx;
      return a.room.nomor.localeCompare(b.room.nomor);
    });
    return results;
  },

  parsePeriodLabel(label) {
    const parts = String(label || '').trim().split(/\s+/);
    if (parts.length < 2) return null;
    const mIdx = MONTH_NAMES.findIndex(m => m.toLowerCase() === parts[0].toLowerCase());
    const yr = Number(parts[1]);
    if (mIdx < 0 || !Number.isFinite(yr)) return null;
    return { year: yr, monthIdx: mIdx };
  },

  getFinanceSummaryForPeriod(year, monthIdx, mode = 'MONTH') {
    const entries = this.getBillsForSelection(year, monthIdx, mode);
    let totalPemasukan = 0;
    let totalTunggakan = 0;
    let totalVerifikasi = 0;
    let lunasCount = 0;
    let belumBayarCount = 0;
    let verifikasiCount = 0;

    for (const { bill } of entries) {
      const amount = Number(bill.totalDibayar || bill.totalTagihan || bill.nominal || 0);
      const dueAmount = Number(bill.totalTagihan || bill.nominal || 0);
      if (bill.status === 'LUNAS') {
        totalPemasukan += amount;
        lunasCount += 1;
      } else if (bill.status === 'BELUM_BAYAR') {
        totalTunggakan += dueAmount;
        belumBayarCount += 1;
      } else if (bill.status === 'PERLU_VERIFIKASI') {
        totalVerifikasi += amount;
        verifikasiCount += 1;
      }
    }

    return {
      totalPemasukan,
      totalTunggakan,
      totalVerifikasi,
      lunasCount,
      belumBayarCount,
      verifikasiCount,
      pendingCount: belumBayarCount + verifikasiCount,
      totalTagihanCount: entries.length,
    };
  },

  getYearMonthlyBreakdown(year) {
    return MONTH_SHORT.map((shortLabel, monthIdx) => {
      const s = this.getFinanceSummaryForPeriod(year, monthIdx, 'MONTH');
      return { monthIdx, shortLabel, fullLabel: MONTH_NAMES[monthIdx], ...s };
    });
  },

  getNotificationsForRoom(roomNo) {
    return (this.state.notifications || [])
      .filter(n => !n.targetRoom || n.targetRoom === 'ALL' || n.targetRoom === roomNo);
  },

  getUnreadNotifCount(roomNo) {
    return this.getNotificationsForRoom(roomNo).filter(n => !n.isRead).length;
  },
};

function formatRupiah(num) {
  return 'Rp ' + Math.round(Number(num || 0)).toLocaleString('id-ID');
}

function getInitials(name) {
  return String(name || 'KK')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map(w => w[0].toUpperCase())
    .join('');
}
