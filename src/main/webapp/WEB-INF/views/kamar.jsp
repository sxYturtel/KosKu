<%@ include file="_header.jspf" %>

<div class="kartu">
    <form class="baris" method="get" action="${pageContext.request.contextPath}/kamar">
        <div class="field">
            <label for="tipe">Tipe</label>
            <select id="tipe" name="tipe">
                <option value="">Semua tipe</option>
                <option value="REGULER" ${filterTipe == 'REGULER' ? 'selected' : ''}>Reguler</option>
                <option value="VIP" ${filterTipe == 'VIP' ? 'selected' : ''}>VIP</option>
            </select>
        </div>
        <div class="field">
            <label for="status">Status</label>
            <select id="status" name="status">
                <option value="">Semua status</option>
                <c:forEach var="s" items="${semuaStatus}">
                    <option value="${s}" ${filterStatus == s.name() ? 'selected' : ''}>${s}</option>
                </c:forEach>
            </select>
        </div>
        <button type="submit">Filter</button>
    </form>
</div>

<div class="kartu">
    <h2>Daftar kamar (${daftar.size()})</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>No.</th><th>Tipe</th><th>Lantai</th><th class="angka">Harga sewa</th><th>Fasilitas</th><th>Status</th><th>Penghuni</th><th>Aksi</th></tr>
            <c:forEach var="k" items="${daftar}">
                <tr>
                    <td><c:out value="${k.nomorKamar}"/></td>
                    <td><c:out value="${k.tipe}"/></td>
                    <td>${k.lantai}</td>
                    <td class="angka">Rp<fmt:formatNumber value="${k.hitungHargaSewa()}" type="number" maxFractionDigits="0"/></td>
                    <td><c:out value="${k.fasilitas}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${k.status == 'TERSEDIA'}"><span class="badge hijau">Tersedia</span></c:when>
                            <c:when test="${k.status == 'TERISI'}"><span class="badge kuning">Terisi</span></c:when>
                            <c:otherwise><span class="badge merah">Perbaikan</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${empty k.penghuni ? '-' : k.penghuni.nama}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty k.penghuni}">
                                <form class="inline" method="post" action="${pageContext.request.contextPath}/kamar"
                                      onsubmit="return confirm('Check-out penghuni dari kamar ini?')">
                                    <input type="hidden" name="aksi" value="checkout">
                                    <input type="hidden" name="nomor" value="<c:out value='${k.nomorKamar}'/>">
                                    <button class="kecil sekunder" type="submit">Check-out</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <form class="inline" method="post" action="${pageContext.request.contextPath}/kamar">
                                    <input type="hidden" name="aksi" value="status">
                                    <input type="hidden" name="nomor" value="<c:out value='${k.nomorKamar}'/>">
                                    <c:choose>
                                        <c:when test="${k.status == 'PERBAIKAN'}">
                                            <input type="hidden" name="status" value="TERSEDIA">
                                            <button class="kecil sekunder" type="submit">Selesai perbaikan</button>
                                        </c:when>
                                        <c:otherwise>
                                            <input type="hidden" name="status" value="PERBAIKAN">
                                            <button class="kecil sekunder" type="submit">Perbaikan</button>
                                        </c:otherwise>
                                    </c:choose>
                                </form>
                                <form class="inline" method="post" action="${pageContext.request.contextPath}/kamar"
                                      onsubmit="return confirm('Hapus kamar ini?')">
                                    <input type="hidden" name="aksi" value="hapus">
                                    <input type="hidden" name="nomor" value="<c:out value='${k.nomorKamar}'/>">
                                    <button class="kecil bahaya" type="submit">Hapus</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty daftar}"><tr><td colspan="8" class="kosong">Tidak ada kamar.</td></tr></c:if>
        </table>
    </div>
</div>

<div class="dua-kolom">
    <div class="kartu">
        <h2>Penempatan penghuni</h2>
        <c:choose>
            <c:when test="${empty kamarKosong}"><p class="kosong">Tidak ada kamar tersedia.</p></c:when>
            <c:when test="${empty tanpaKamar}"><p class="kosong">Semua penghuni aktif sudah punya kamar.</p></c:when>
            <c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/kamar">
                    <input type="hidden" name="aksi" value="assign">
                    <div class="field">
                        <label for="assignKamar">Kamar tersedia</label>
                        <select id="assignKamar" name="nomor" required>
                            <c:forEach var="k" items="${kamarKosong}">
                                <option value="<c:out value='${k.nomorKamar}'/>"><c:out value="${k.nomorKamar}"/> (<c:out value="${k.tipe}"/>, Rp<fmt:formatNumber value="${k.hitungHargaSewa()}" type="number" maxFractionDigits="0"/>)</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="assignPenghuni">Penghuni</label>
                        <select id="assignPenghuni" name="idPenghuni" required>
                            <c:forEach var="p" items="${tanpaKamar}">
                                <option value="<c:out value='${p.idUser}'/>"><c:out value="${p.nama}"/> (<c:out value="${p.idUser}"/>)</option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit">Tempatkan</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="kartu">
        <h2>Tambah kamar</h2>
        <form method="post" action="${pageContext.request.contextPath}/kamar">
            <input type="hidden" name="aksi" value="tambah">
            <div class="dua-kolom">
                <div class="field">
                    <label for="tipeBaru">Tipe</label>
                    <select id="tipeBaru" name="tipe" onchange="aturTipe()">
                        <option value="REGULER">Reguler</option>
                        <option value="VIP">VIP</option>
                    </select>
                </div>
                <div class="field"><label for="nomor">Nomor kamar</label><input type="text" id="nomor" name="nomor" required></div>
                <div class="field"><label for="lantai">Lantai</label><input type="number" id="lantai" name="lantai" min="1" value="1" required></div>
                <div class="field"><label for="harga">Harga dasar (Rp)</label><input type="number" id="harga" name="harga" min="1" required></div>
            </div>
            <div id="opsiReguler" class="cek">
                <label><input type="checkbox" name="kipas"> Kipas angin</label>
            </div>
            <div id="opsiVip" style="display:none">
                <div class="cek">
                    <label><input type="checkbox" name="ac" checked> AC</label>
                    <label><input type="checkbox" name="kmDalam" checked> Kamar mandi dalam</label>
                </div>
                <div class="field"><label for="biayaFasilitas">Biaya fasilitas (Rp)</label><input type="number" id="biayaFasilitas" name="biayaFasilitas" min="0" value="0"></div>
            </div>
            <button type="submit">Tambah</button>
        </form>
    </div>
</div>

<script>
    function aturTipe() {
        var vip = document.getElementById('tipeBaru').value === 'VIP';
        document.getElementById('opsiVip').style.display = vip ? '' : 'none';
        document.getElementById('opsiReguler').style.display = vip ? 'none' : '';
    }
</script>

<%@ include file="_footer.jspf" %>
