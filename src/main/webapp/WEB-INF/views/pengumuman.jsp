<%@ include file="_header.jspf" %>

<div class="dua-kolom">
    <div class="kartu">
        <h2>Pengumuman ke semua penghuni</h2>
        <form method="post" action="${pageContext.request.contextPath}/pengumuman">
            <input type="hidden" name="aksi" value="broadcast">
            <div class="field"><label for="pesanBroadcast">Isi pengumuman</label><textarea id="pesanBroadcast" name="pesan" required></textarea></div>
            <button type="submit">Kirim ke ${penghuniAktif.size()} penghuni</button>
        </form>
    </div>

    <div class="kartu">
        <h2>Pengingat tagihan</h2>
        <p>Ada <strong>${jumlahTunggakan}</strong> tagihan yang belum dibayar. Pengingat dikirim ke penghuninya
            (penghuni yang sudah diingatkan hari ini dilewati).</p>
        <form method="post" action="${pageContext.request.contextPath}/pengumuman">
            <input type="hidden" name="aksi" value="pengingat">
            <button type="submit" ${jumlahTunggakan == 0 ? 'disabled' : ''}>Kirim pengingat</button>
        </form>
    </div>
</div>

<div class="kartu">
    <h2>Pesan ke satu penghuni</h2>
    <form method="post" action="${pageContext.request.contextPath}/pengumuman">
        <input type="hidden" name="aksi" value="personal">
        <div class="field">
            <label for="idPenghuni">Penghuni</label>
            <select id="idPenghuni" name="idPenghuni" required>
                <c:forEach var="p" items="${penghuniAktif}">
                    <option value="<c:out value='${p.idUser}'/>"><c:out value="${p.nama}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field"><label for="pesanPersonal">Pesan</label><textarea id="pesanPersonal" name="pesan" required></textarea></div>
        <button type="submit">Kirim</button>
    </form>
</div>

<%@ include file="_footer.jspf" %>
