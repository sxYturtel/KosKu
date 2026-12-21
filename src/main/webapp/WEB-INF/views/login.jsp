<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login - KosKu</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="login-wrap">
    <div class="login-shell">
        <%-- Panel kiri: perkenalan aplikasi --%>
        <section class="login-hero">
            <div>
                <div class="merek">
                    <span class="brand-mark">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M3.5 10.7L12 3.5L20.5 10.7V19.5C20.5 20.3 19.8 21 19 21H14.8V15.2C14.8 14.1 13.9 13.2 12.8 13.2H11.2C10.1 13.2 9.2 14.1 9.2 15.2V21H5C4.2 21 3.5 20.3 3.5 19.5V10.7Z" fill="currentColor"/></svg>
                    </span>
                    <span class="brand-name">KosKu</span>
                </div>
                <p style="margin-top:22px"><span class="eyebrow">Portal hunian &amp; tagihan</span></p>
                <h2 class="login-headline">Kelola &amp; Huni Kos Lebih Tenang.</h2>
                <p class="login-subcopy" style="margin-top:14px">
                    Satu aplikasi untuk bayar sewa, melihat struk, mengajukan komplain kerusakan,
                    dan mengelola kamar kos.
                </p>
            </div>
            <div class="login-poin">
                <div><b>1</b><p style="margin:0"><strong>Pembayaran &amp; struk digital</strong><span>Tunai, transfer bank, atau e-wallet, diverifikasi admin.</span></p></div>
                <div><b>2</b><p style="margin:0"><strong>Tiket komplain &amp; layanan</strong><span>Lapor kerusakan atau pesan laundry dari HP.</span></p></div>
                <div><b>3</b><p style="margin:0"><strong>Laporan &amp; notifikasi</strong><span>Laporan keuangan, okupansi, dan pengingat tagihan.</span></p></div>
            </div>
        </section>

        <%-- Panel kanan: form login (role ditentukan dari akun, bukan dipilih) --%>
        <section class="login-form">
            <div class="isi">
                <h1>Masuk ke Akun</h1>
                <p class="sub">Admin dan penghuni masuk lewat form yang sama.</p>
                <c:if test="${not empty errorLogin}"><div class="error"><c:out value="${errorLogin}"/></div></c:if>
                <c:if test="${not empty error}"><div class="error"><c:out value="${error}"/></div></c:if>

                <form method="post" action="${pageContext.request.contextPath}/login">
                    <div class="field">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" placeholder="Masukkan username"
                               value="<c:out value='${param.username}'/>" required autofocus>
                    </div>
                    <div class="field">
                        <label for="password">Kata sandi</label>
                        <input type="password" id="password" name="password" placeholder="Masukkan kata sandi" required>
                    </div>
                    <button type="submit">Masuk
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M5 12H19M13 6L19 12L13 18" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                    </button>
                </form>
            </div>
        </section>
    </div>
</div>
</body>
</html>
