<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover" />
  <title>KosKu — Aplikasi Web Manajemen Kos (Admin &amp; Penghuni)</title>
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
  <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/organic.css" />
</head>
<body>
  <div class="app-stage">
    <div id="app-shell" class="app-shell">
      <header class="app-header" id="app-header"></header>
      <main class="app-main" id="app-main" aria-live="polite"></main>
    </div>
  </div>

  <div id="sheet-backdrop" class="sheet-backdrop" aria-hidden="true">
    <section
      id="bottom-sheet"
      class="bottom-sheet"
      role="dialog"
      aria-modal="true"
      aria-labelledby="sheet-title"
    >
      <div class="sheet-handle-zone" id="sheet-drag-zone" title="Geser ke bawah untuk menutup">
        <span class="sheet-handle" aria-hidden="true"></span>
      </div>
      <div id="sheet-content" class="sheet-content"></div>
    </section>
  </div>

  <div id="toast-stack" class="toast-stack" aria-live="polite"></div>

  <script>window.KOSKU_CTX = '${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/data.js"></script>
  <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
