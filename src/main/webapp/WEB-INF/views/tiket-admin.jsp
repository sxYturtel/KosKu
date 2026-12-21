<%@ include file="_header.jspf" %>

<div class="kartu">
    <form class="baris" method="get" action="${pageContext.request.contextPath}/tiket" style="margin-bottom:12px">
        <div class="field">
            <label for="status">Status</label>
            <select id="status" name="status" onchange="this.form.submit()">
                <option value="">Semua status</option>
                <c:forEach var="s" items="${semuaStatus}">
                    <option value="${s}" ${filterStatus == s.name() ? 'selected' : ''}>${s}</option>
                </c:forEach>
            </select>
        </div>
    </form>
    <div class="tabel-wrap">
        <table>
            <tr><th>ID</th><th>Tanggal</th><th>Penghuni</th><th>Jenis</th><th>Detail</th><th>Deskripsi</th><th>Status</th><th>Aksi</th></tr>
            <c:forEach var="t" items="${daftar}">
                <tr>
                    <td><c:out value="${t.idTiket}"/></td>
                    <td><c:out value="${t.tanggalBuat}"/></td>
                    <td><c:out value="${t.pengaju.nama}"/></td>
                    <td><c:out value="${t.jenis}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${t.jenis == 'Komplain Kerusakan'}"><c:out value="${t.lokasi}"/>, tingkat ${t.tingkatKerusakan}</c:when>
                            <c:otherwise><c:out value="${t.jenisLayanan}"/>, <c:out value="${t.jadwal}"/>, Rp<fmt:formatNumber value="${t.biaya}" type="number" maxFractionDigits="0"/></c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${t.deskripsi}"/></td>
                    <td><%@ include file="_status-tiket.jspf" %></td>
                    <td>
                        <c:if test="${t.status == 'DIAJUKAN'}">
                            <form class="inline" method="post" action="${pageContext.request.contextPath}/tiket">
                                <input type="hidden" name="aksi" value="proses"><input type="hidden" name="id" value="${t.idTiket}">
                                <button class="kecil" type="submit">Proses</button>
                            </form>
                        </c:if>
                        <c:if test="${t.status == 'DIPROSES'}">
                            <form class="inline" method="post" action="${pageContext.request.contextPath}/tiket">
                                <input type="hidden" name="aksi" value="selesai"><input type="hidden" name="id" value="${t.idTiket}">
                                <button class="kecil" type="submit">Selesai</button>
                            </form>
                        </c:if>
                        <c:if test="${t.status == 'DIAJUKAN' || t.status == 'DIPROSES'}">
                            <form class="inline" method="post" action="${pageContext.request.contextPath}/tiket"
                                  onsubmit="return confirm('Tolak tiket ini?')">
                                <input type="hidden" name="aksi" value="tolak"><input type="hidden" name="id" value="${t.idTiket}">
                                <button class="kecil bahaya" type="submit">Tolak</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty daftar}"><tr><td colspan="8" class="kosong">Tidak ada tiket.</td></tr></c:if>
        </table>
    </div>
</div>

<%@ include file="_footer.jspf" %>
