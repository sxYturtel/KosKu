<%@ include file="_header.jspf" %>

<div class="kartu no-print">
    <form class="baris" method="get" action="${pageContext.request.contextPath}/laporan">
        <div class="field">
            <label for="jenis">Jenis laporan</label>
            <select id="jenis" name="jenis">
                <option value="keuangan" ${jenis == 'keuangan' ? 'selected' : ''}>Keuangan</option>
                <option value="okupansi" ${jenis == 'okupansi' ? 'selected' : ''}>Okupansi</option>
            </select>
        </div>
        <div class="field"><label for="mulai">Dari</label><input type="date" id="mulai" name="mulai" value="${mulai}" required></div>
        <div class="field"><label for="akhir">Sampai</label><input type="date" id="akhir" name="akhir" value="${akhir}" required></div>
        <button type="submit" name="lihat" value="1">Tampilkan</button>
        <button type="submit" name="unduh" value="1" class="sekunder">Unduh .txt</button>
    </form>
</div>

<c:if test="${not empty errorLaporan}"><div class="error"><c:out value="${errorLaporan}"/></div></c:if>
<c:if test="${not empty hasil}">
    <pre class="dokumen"><c:out value="${hasil}"/></pre>
</c:if>

<%@ include file="_footer.jspf" %>
