<template>
  <footer class="footer">
    <div class="footer-inner">
      <div class="footer-brand">好享问答</div>
      <p>&copy; {{ new Date().getFullYear() }} 好享 — 在线问答平台</p>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  border-top: 1px solid var(--color-border-light);
  margin-top: 40px;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 28px 20px;
  text-align: center;
}

.footer-brand {
  font-weight: 800;
  font-size: 16px;
  color: var(--color-primary);
  letter-spacing: 0.04em;
  margin-bottom: 6px;
}

.footer p {
  color: var(--color-text-muted);
  font-size: 13px;
}
</style>
