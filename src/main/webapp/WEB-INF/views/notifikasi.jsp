<%@ include file="_header.jspf" %>

<c:if test="${belumDibaca > 0}">
    <form method="post" action="${pageContext.request.contextPath}/notifikasi" style="margin-bottom:14px">
        <input type="hidden" name="aksi" value="semua">
        <button class="sekunder" type="submit">Tandai semua sudah dibaca (${belumDibaca})</button>
    </form>
</c:if>

<c:forEach var="n" items="${daftar}">
    <div class="notif ${n.sudahDibaca ? '' : 'baru'}">
        <div>
            <span class="badge ${n.jenis == 'PENGINGAT_TAGIHAN' ? 'merah' : 'abu'}"><c:out value="${n.jenis.label}"/></span>
            <strong><c:out value="${n.judul}"/></strong>
        </div>
        <div style="white-space: pre-line"><c:out value="${n.pesan}"/></div>
        <div class="waktu">
            <c:out value="${n.waktu.toLocalDate()}"/> <c:out value="${n.waktu.toLocalTime().withNano(0)}"/>
            <c:if test="${not n.sudahDibaca}">
                &middot;
                <form class="inline" method="post" action="${pageContext.request.contextPath}/notifikasi">
                    <input type="hidden" name="id" value="<c:out value='${n.id}'/>">
                    <button class="kecil sekunder" type="submit">Tandai dibaca</button>
                </form>
            </c:if>
        </div>
    </div>
</c:forEach>
<c:if test="${empty daftar}"><p class="kosong">Belum ada notifikasi.</p></c:if>

<%@ include file="_footer.jspf" %>
