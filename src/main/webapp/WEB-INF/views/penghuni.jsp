<%@ include file="_header.jspf" %>

<div class="kartu">
    <form class="baris" method="get" action="${pageContext.request.contextPath}/penghuni">
        <div class="field">
            <label for="q">Cari nama / username</label>
            <input type="text" id="q" name="q" value="<c:out value='${q}'/>">
        </div>
        <button type="submit">Cari</button>
        <c:if test="${not empty q}"><a class="tombol sekunder" href="${pageContext.request.contextPath}/penghuni">Reset</a></c:if>
    </form>
</div>

<div class="kartu">
    <h2>Daftar penghuni (${daftar.size()})</h2>
    <div class="tabel-wrap">
        <table>
            <tr><th>ID</th><th>Nama</th><th>Username</th><th>No. HP</th><th>Tgl masuk</th><th>Kamar</th><th>Status</th><th></th></tr>
            <c:forEach var="p" items="${daftar}">
                <tr>
                    <td><c:out value="${p.idUser}"/></td>
                    <td><c:out value="${p.nama}"/></td>
                    <td><c:out value="${p.username}"/></td>
                    <td><c:out value="${p.noHp}"/></td>
                    <td><c:out value="${p.tanggalMasuk}"/></td>
                    <td><c:out value="${empty kamarPenghuni[p.idUser] ? '-' : kamarPenghuni[p.idUser]}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${p.aktif}"><span class="badge hijau">Aktif</span></c:when>
                            <c:otherwise><span class="badge abu">Keluar <c:out value="${p.tanggalKeluar}"/></span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/penghuni"
                              onsubmit="return confirm('Hapus penghuni ini?')">
                            <input type="hidden" name="aksi" value="hapus">
                            <input type="hidden" name="id" value="<c:out value='${p.idUser}'/>">
                            <button class="kecil bahaya" type="submit">Hapus</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty daftar}"><tr><td colspan="8" class="kosong">Belum ada penghuni.</td></tr></c:if>
        </table>
    </div>
</div>

<div class="kartu">
    <h2>Daftarkan penghuni baru</h2>
    <form method="post" action="${pageContext.request.contextPath}/penghuni">
        <input type="hidden" name="aksi" value="tambah">
        <div class="dua-kolom">
            <div class="field"><label for="nama">Nama lengkap</label><input type="text" id="nama" name="nama" required></div>
            <div class="field"><label for="noHp">No. HP</label><input type="text" id="noHp" name="noHp" required></div>
            <div class="field"><label for="username">Username</label><input type="text" id="username" name="username" required></div>
            <div class="field"><label for="password">Password awal</label><input type="text" id="password" name="password" required></div>
        </div>
        <button type="submit">Daftarkan</button>
    </form>
</div>

<%@ include file="_footer.jspf" %>
