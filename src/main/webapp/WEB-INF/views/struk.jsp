<%@ include file="_header.jspf" %>

<pre class="dokumen"><c:out value="${struk}"/></pre>
<p class="no-print">
    <button type="button" onclick="window.print()">Cetak / simpan PDF</button>
    <a class="tombol sekunder" href="${pageContext.request.contextPath}/tagihan">Kembali ke tagihan</a>
</p>

<%@ include file="_footer.jspf" %>
