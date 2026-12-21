<%@ include file="_header.jspf" %>

<div class="kartu" style="max-width: 420px">
    <form method="post" action="${pageContext.request.contextPath}/password">
        <div class="field"><label for="lama">Password lama</label><input type="password" id="lama" name="lama" required></div>
        <div class="field"><label for="baru">Password baru (min. 6 karakter)</label><input type="password" id="baru" name="baru" minlength="6" required></div>
        <div class="field"><label for="konfirmasi">Ulangi password baru</label><input type="password" id="konfirmasi" name="konfirmasi" minlength="6" required></div>
        <button type="submit">Simpan</button>
    </form>
</div>

<%@ include file="_footer.jspf" %>
