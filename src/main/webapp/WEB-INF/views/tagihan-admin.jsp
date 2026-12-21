<%@ include file="_header.jspf" %>

<div class="kartu">
    <h2>Buat tagihan bulanan</h2>
    <p class="kosong">Tagihan dibuat untuk semua kamar yang terisi, nominal dari harga sewa kamar, jatuh tempo tanggal 10.</p>
    <form class="baris" method="post" action="${pageContext.request.contextPath}/tagihan">
        <input type="hidden" name="aksi" value="buat">
        <div class="field">
            <label for="periode">Periode</label>
            <input type="month" id="periode" name="periode" value="${periodeIni}" required>
        </div>
        <button type="submit">Buat tagihan</button>
    </form>
</div>

<div class="kartu">
    <h2>Menunggu verifikasi (${menunggu.size()})</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>No. bayar</th><th>Tanggal</th><th>Penghuni</th><th>Periode</th><th>Metode</th><th>Keterangan</th><th class="angka">Total</th><th>Aksi</th></tr>
            <c:forEach var="b" items="${menunggu}">
                <tr>
                    <td><a href="${pageContext.request.contextPath}/struk?id=${b.idPembayaran}"><c:out value="${b.idPembayaran}"/></a></td>
                    <td><c:out value="${b.tanggalBayar}"/></td>
                    <td><c:out value="${b.tagihan.namaPenghuni}"/></td>
                    <td><c:out value="${b.tagihan.periode}"/></td>
                    <td><c:out value="${b.metode}"/></td>
                    <td><c:out value="${b.detail}"/></td>
                    <td class="angka">Rp<fmt:formatNumber value="${b.totalDibayar}" type="number"/></td>
                    <td>
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/tagihan">
                            <input type="hidden" name="aksi" value="verifikasi">
                            <input type="hidden" name="id" value="${b.idPembayaran}">
                            <button class="kecil" type="submit">Verifikasi</button>
                        </form>
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/tagihan"
                              onsubmit="return confirm('Tolak pembayaran ini?')">
                            <input type="hidden" name="aksi" value="tolak">
                            <input type="hidden" name="id" value="${b.idPembayaran}">
                            <button class="kecil bahaya" type="submit">Tolak</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty menunggu}"><tr><td colspan="8" class="kosong">Tidak ada pembayaran yang menunggu.</td></tr></c:if>
        </table>
    </div>
</div>

<div class="kartu">
    <form class="baris" method="get" action="${pageContext.request.contextPath}/tagihan" style="margin-bottom:12px">
        <div class="field">
            <label for="status">Status</label>
            <select id="status" name="status" onchange="this.form.submit()">
                <option value="">Semua status</option>
                <c:forEach var="s" items="${semuaStatus}">
                    <option value="${s}" ${filterStatus == s.name() ? 'selected' : ''}><c:out value="${s.label}"/></option>
                </c:forEach>
            </select>
        </div>
    </form>
    <div class="tabel-wrap">
        <table>
            <tr><th>ID</th><th>Penghuni</th><th>Kamar</th><th>Periode</th><th>Jatuh tempo</th><th class="angka">Sewa</th><th class="angka">Denda</th><th class="angka">Total</th><th>Status</th></tr>
            <c:forEach var="t" items="${daftar}">
                <tr>
                    <td><c:out value="${t.idTagihan}"/></td>
                    <td><c:out value="${t.namaPenghuni}"/></td>
                    <td><c:out value="${t.nomorKamar}"/></td>
                    <td><c:out value="${t.periode}"/></td>
                    <td><c:out value="${t.jatuhTempo}"/></td>
                    <td class="angka"><fmt:formatNumber value="${t.nominalSewa}" type="number"/></td>
                    <td class="angka"><fmt:formatNumber value="${t.hitungDenda()}" type="number"/></td>
                    <td class="angka"><fmt:formatNumber value="${t.hitungTotal()}" type="number"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${t.status == 'LUNAS'}"><span class="badge hijau">Lunas</span></c:when>
                            <c:when test="${t.status == 'MENUNGGU_VERIFIKASI'}"><span class="badge kuning">Menunggu verifikasi</span></c:when>
                            <c:when test="${t.terlambat}"><span class="badge merah">Terlambat</span></c:when>
                            <c:otherwise><span class="badge abu">Belum bayar</span></c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty daftar}"><tr><td colspan="9" class="kosong">Belum ada tagihan.</td></tr></c:if>
        </table>
    </div>
</div>

<%@ include file="_footer.jspf" %>
