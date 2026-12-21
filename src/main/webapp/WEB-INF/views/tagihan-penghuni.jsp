<%@ include file="_header.jspf" %>

<div class="kartu">
    <h2>Tagihan</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>Periode</th><th>Kamar</th><th>Jatuh tempo</th><th class="angka">Sewa</th><th class="angka">Denda</th><th class="angka">Total</th><th>Status</th></tr>
            <c:forEach var="t" items="${daftar}">
                <tr>
                    <td><c:out value="${t.periode}"/></td>
                    <td><c:out value="${t.nomorKamar}"/></td>
                    <td><c:out value="${t.jatuhTempo}"/></td>
                    <td class="angka"><fmt:formatNumber value="${t.nominalSewa}" type="number"/></td>
                    <td class="angka"><fmt:formatNumber value="${t.hitungDenda()}" type="number"/></td>
                    <td class="angka"><strong><fmt:formatNumber value="${t.hitungTotal()}" type="number"/></strong></td>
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
            <c:if test="${empty daftar}"><tr><td colspan="7" class="kosong">Belum ada tagihan.</td></tr></c:if>
        </table>
    </div>
</div>

<c:set var="adaBelumBayar" value="false"/>
<c:forEach var="t" items="${daftar}"><c:if test="${t.status == 'BELUM_BAYAR'}"><c:set var="adaBelumBayar" value="true"/></c:if></c:forEach>

<c:if test="${adaBelumBayar}">
<div class="kartu">
    <h2>Bayar tagihan</h2>
    <p class="kosong">Biaya admin: Tunai Rp0, Transfer Bank Rp2.500, E-Wallet 1% (min. Rp1.000). Pembayaran diverifikasi admin dulu sebelum lunas.</p>
    <form method="post" action="${pageContext.request.contextPath}/tagihan">
        <input type="hidden" name="aksi" value="bayar">
        <div class="dua-kolom">
            <div class="field">
                <label for="idTagihan">Tagihan</label>
                <select id="idTagihan" name="idTagihan" required>
                    <c:forEach var="t" items="${daftar}">
                        <c:if test="${t.status == 'BELUM_BAYAR'}">
                            <option value="${t.idTagihan}"><c:out value="${t.periode}"/> - Rp<fmt:formatNumber value="${t.hitungTotal()}" type="number"/></option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
            <div class="field">
                <label for="metode">Metode</label>
                <select id="metode" name="metode" onchange="aturMetode()" required>
                    <option value="TUNAI">Tunai</option>
                    <option value="TRANSFER">Transfer Bank</option>
                    <option value="EWALLET">E-Wallet</option>
                </select>
            </div>
        </div>
        <div id="fTUNAI" class="metode">
            <div class="field"><label for="uangDiterima">Uang yang dibayarkan (Rp)</label><input type="number" id="uangDiterima" name="uangDiterima" min="0"></div>
        </div>
        <div id="fTRANSFER" class="metode dua-kolom" style="display:none">
            <div class="field"><label for="namaBank">Bank</label><input type="text" id="namaBank" name="namaBank" placeholder="BCA"></div>
            <div class="field"><label for="noRekening">No. rekening pengirim</label><input type="text" id="noRekening" name="noRekening"></div>
            <div class="field"><label for="noReferensi">No. referensi transfer</label><input type="text" id="noReferensi" name="noReferensi"></div>
        </div>
        <div id="fEWALLET" class="metode dua-kolom" style="display:none">
            <div class="field">
                <label for="provider">Provider</label>
                <select id="provider" name="provider"><option>GoPay</option><option>OVO</option><option>DANA</option><option>ShopeePay</option></select>
            </div>
            <div class="field"><label for="noAkun">No. HP akun (08...)</label><input type="text" id="noAkun" name="noAkun" placeholder="081234567890"></div>
        </div>
        <button type="submit">Bayar</button>
    </form>
</div>
<script>
    function aturMetode() {
        var m = document.getElementById('metode').value;
        document.querySelectorAll('.metode').forEach(function (el) {
            el.style.display = el.id === 'f' + m ? '' : 'none';
        });
    }
</script>
</c:if>

<div class="kartu" id="riwayat">
    <h2>Riwayat pembayaran</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>No. bayar</th><th>Tanggal</th><th>Periode</th><th>Metode</th><th class="angka">Total dibayar</th><th>Status</th><th></th></tr>
            <c:forEach var="b" items="${riwayat}">
                <tr>
                    <td><c:out value="${b.idPembayaran}"/></td>
                    <td><c:out value="${b.tanggalBayar}"/></td>
                    <td><c:out value="${b.tagihan.periode}"/></td>
                    <td><c:out value="${b.metode}"/></td>
                    <td class="angka">Rp<fmt:formatNumber value="${b.totalDibayar}" type="number"/></td>
                    <td><c:out value="${b.tagihan.status.label}"/></td>
                    <td><a href="${pageContext.request.contextPath}/struk?id=${b.idPembayaran}">Struk</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty riwayat}"><tr><td colspan="7" class="kosong">Belum ada pembayaran.</td></tr></c:if>
        </table>
    </div>
</div>

<%@ include file="_footer.jspf" %>
