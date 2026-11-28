
<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink to="/" class="brand">
        PRODUCT<span>ORA.</span>
      </RouterLink>

      <nav class="navigation">
        <RouterLink to="/">Overview</RouterLink>
        <RouterLink to="/products">Collection</RouterLink>
        <RouterLink to="/products/new">Add Product</RouterLink>
      </nav>

      <div class="topbar-right">
        <span class="system-status">
          <span class="status-dot"></span>
          EXPERIMENT 03
        </span>
        <span class="profile">A</span>
      </div>
    </header>

    <main class="main-content">
      <RouterView />
    </main>

    <footer class="footer">
      <span>PRODUCTORA © 2026</span>
      <span>PRODUCT MANAGEMENT SYSTEM / EXPERIMENT 03</span>
    </footer>
  </div>
</template>

<style>
.app-shell {
  min-height: 100vh;
  padding: 0 5%;
}

.topbar {
  height: 85px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border);
}

.brand {
  font-family: 'Manrope', sans-serif;
  font-size: 25px;
  font-weight: 800;
  letter-spacing: -1.5px;
}

.brand span {
  color: var(--orange);
}

.navigation {
  display: flex;
  gap: 35px;
}

.navigation a {
  color: var(--muted);
  font-size: 13px;
  font-weight: 600;
  transition: color .2s;
}

.navigation a:hover,
.navigation a.router-link-active {
  color: var(--orange-dark);
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.system-status {
  font-size: 10px;
  letter-spacing: 1px;
  color: var(--muted);
}

.status-dot {
  display: inline-block;
  width: 7px;
  height: 7px;
  margin-right: 5px;
  background: #64805b;
  border-radius: 50%;
}

.profile {
  width: 35px;
  height: 35px;
  display: grid;
  place-items: center;
  background: var(--brown);
  color: white;
  border-radius: 50%;
}

.main-content {
  min-height: calc(100vh - 145px);
  padding: 45px 0;
}

.footer {
  display: flex;
  justify-content: space-between;
  padding: 25px 0;
  border-top: 1px solid var(--border);
  color: var(--muted);
  font-size: 10px;
  letter-spacing: 1px;
}

@media (max-width: 700px) {
  .app-shell { padding: 0 4%; }
  .navigation { gap: 12px; }
  .navigation a { font-size: 11px; }
  .system-status { display: none; }
  .footer { gap: 10px; font-size: 8px; }
}
</style>
