<%@ include file="_header.jspf" %>

<div class="kartu">
    <h2>Ajukan tiket</h2>
    <form method="post" action="${pageContext.request.contextPath}/tiket">
        <input type="hidden" name="aksi" value="buat">
        <div class="field">
            <label for="jenis">Jenis tiket</label>
            <select id="jenis" name="jenis" onchange="aturJenis()">
                <option value="KOMPLAIN">Komplain kerusakan</option>
                <option value="LAYANAN">Permintaan layanan</option>
            </select>
        </div>
        <div id="fKOMPLAIN" class="dua-kolom">
            <div class="field"><label for="lokasi">Lokasi kerusakan</label><input type="text" id="lokasi" name="lokasi" placeholder="Kamar mandi, jendela, ..."></div>
            <div class="field">
                <label for="tingkat">Tingkat kerusakan</label>
                <select id="tingkat" name="tingkat">
                    <option value="1">1 - Ringan</option><option value="2">2</option><option value="3" selected>3 - Sedang</option>
                    <option value="4">4</option><option value="5">5 - Parah</option>
                </select>
            </div>
        </div>
        <div id="fLAYANAN" class="dua-kolom" style="display:none">
            <div class="field">
                <label for="jenisLayanan">Layanan</label>
                <select id="jenisLayanan" name="jenisLayanan">
                    <c:forEach var="h" items="${hargaLayanan}">
                        <option value="<c:out value='${h.key}'/>"><c:out value="${h.key}"/> (Rp<fmt:formatNumber value="${h.value}" type="number"/>)</option>
                    </c:forEach>
                </select>
            </div>
            <div class="field"><label for="jadwal">Jadwal</label><input type="date" id="jadwal" name="jadwal" min="${besok}" value="${besok}"></div>
        </div>
        <div class="field"><label for="deskripsi">Deskripsi</label><textarea id="deskripsi" name="deskripsi" required></textarea></div>
        <button type="submit">Ajukan</button>
    </form>
</div>

<div class="kartu">
    <h2>Riwayat tiket</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>ID</th><th>Tanggal</th><th>Jenis</th><th>Detail</th><th>Deskripsi</th><th>Status</th></tr>
            <c:forEach var="t" items="${daftar}">
                <tr>
                    <td><c:out value="${t.idTiket}"/></td>
                    <td><c:out value="${t.tanggalBuat}"/></td>
                    <td><c:out value="${t.jenis}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${t.jenis == 'Komplain Kerusakan'}"><c:out value="${t.lokasi}"/>, tingkat ${t.tingkatKerusakan}</c:when>
                            <c:otherwise><c:out value="${t.jenisLayanan}"/>, <c:out value="${t.jadwal}"/></c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${t.deskripsi}"/></td>
                    <td><%@ include file="_status-tiket.jspf" %></td>
                </tr>
            </c:forEach>
            <c:if test="${empty daftar}"><tr><td colspan="6" class="kosong">Belum ada tiket.</td></tr></c:if>
        </table>
    </div>
</div>

<script>
    function aturJenis() {
        var layanan = document.getElementById('jenis').value === 'LAYANAN';
        document.getElementById('fLAYANAN').style.display = layanan ? '' : 'none';
        document.getElementById('fKOMPLAIN').style.display = layanan ? 'none' : '';
    }
</script>

<%@ include file="_footer.jspf" %>
