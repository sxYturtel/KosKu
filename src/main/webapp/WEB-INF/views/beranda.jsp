<%@ include file="_header.jspf" %>

<c:choose>
    <c:when test="${sessionScope.user.role == 'ADMIN'}">
        <div class="grid">
            <div class="statistik"><div class="angka">${kamarTerisi}/${totalKamar}</div><div class="label">Kamar terisi</div></div>
            <div class="statistik"><div class="angka">${kamarKosong}</div><div class="label">Kamar tersedia</div></div>
            <div class="statistik"><div class="angka">${penghuniAktif}</div><div class="label">Penghuni aktif</div></div>
            <div class="statistik"><div class="angka">${jumlahTunggakan}</div><div class="label">Tagihan belum dibayar</div></div>
            <div class="statistik"><div class="angka">${menungguVerifikasi}</div><div class="label">Pembayaran menunggu verifikasi</div></div>
            <div class="statistik"><div class="angka">${tiketBaru}</div><div class="label">Tiket baru</div></div>
        </div>
        <div class="kartu">
            <h2>Yang perlu dikerjakan</h2>
            <ul>
                <c:if test="${menungguVerifikasi > 0}">
                    <li><a href="${pageContext.request.contextPath}/tagihan">Verifikasi ${menungguVerifikasi} pembayaran</a></li>
                </c:if>
                <c:if test="${tiketBaru > 0}">
                    <li><a href="${pageContext.request.contextPath}/tiket?status=DIAJUKAN">Proses ${tiketBaru} tiket baru</a></li>
                </c:if>
                <c:if test="${jumlahTunggakan > 0}">
                    <li><a href="${pageContext.request.contextPath}/pengumuman">Kirim pengingat untuk ${jumlahTunggakan} tagihan</a></li>
                </c:if>
                <li><a href="${pageContext.request.contextPath}/tagihan">Buat tagihan bulan ini</a></li>
            </ul>
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <div class="statistik">
                <div class="angka"><c:out value="${empty kamarSaya ? '-' : kamarSaya.nomorKamar}"/></div>
                <div class="label">Kamar saya<c:if test="${not empty kamarSaya}"> (<c:out value="${kamarSaya.tipe}"/>)</c:if></div>
            </div>
            <div class="statistik">
                <div class="angka">${jumlahBelumBayar}</div>
                <div class="label">Tagihan belum dibayar</div>
            </div>
            <div class="statistik">
                <div class="angka">Rp<fmt:formatNumber value="${totalBelumBayar}" type="number" maxFractionDigits="0"/></div>
                <div class="label">Total yang harus dibayar</div>
            </div>
            <div class="statistik"><div class="angka">${tiketAktif}</div><div class="label">Tiket sedang berjalan</div></div>
            <div class="statistik"><div class="angka">${notifBelumDibaca}</div><div class="label">Notifikasi belum dibaca</div></div>
        </div>
        <div class="kartu">
            <h2>Menu cepat</h2>
            <p>
                <a class="tombol" href="${pageContext.request.contextPath}/tagihan">Bayar tagihan</a>
                <a class="tombol sekunder" href="${pageContext.request.contextPath}/tiket">Ajukan tiket</a>
                <a class="tombol sekunder" href="${pageContext.request.contextPath}/notifikasi">Lihat notifikasi</a>
            </p>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="_footer.jspf" %>
