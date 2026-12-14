<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Toast from 'primevue/toast'
import ConfirmDialog from 'primevue/confirmdialog'
import BackendStatus from './components/BackendStatus.vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

async function logout() {
  await auth.logout()
  await router.push('/')
}
</script>

<template>
  <header class="topbar">
    <RouterLink to="/" class="brand">
      <img src="/favicon.svg" alt="" width="28" height="28">
      <span>Kabinenbuch</span>
    </RouterLink>

    <nav class="nav">
      <template v-if="auth.isLoggedIn">
        <RouterLink to="/planb" class="nav-link nav-planb" data-test="nav-planb">
          <i class="pi pi-bolt" aria-hidden="true" />
          <span class="label">Plan B</span>
        </RouterLink>
        <RouterLink to="/ordner" class="nav-link">
          <i class="pi pi-folder" aria-hidden="true" />
          <span class="label">Meine Ordner</span>
        </RouterLink>
        <span class="user" data-test="user-name">
          <i class="pi pi-user" aria-hidden="true" />
          <span class="label">{{ auth.user?.displayName }}</span>
        </span>
        <Button
          label="Abmelden"
          icon="pi pi-sign-out"
          size="small"
          severity="contrast"
          variant="text"
          class="nav-button"
          data-test="logout"
          @click="logout"
        />
      </template>
      <template v-else-if="auth.initialized">
        <RouterLink to="/anmelden" class="nav-link">Anmelden</RouterLink>
        <RouterLink to="/registrieren" class="nav-link nav-cta">Registrieren</RouterLink>
      </template>
    </nav>
  </header>

  <main class="container">
    <RouterView />
  </main>

  <footer class="footer">
    <span>Kabinenbuch · KBE-Projekt Gruppe 13 · HTW Berlin</span>
    <BackendStatus />
  </footer>

  <Toast position="bottom-center" />
  <ConfirmDialog :style="{ width: '26rem' }" :breakpoints="{ '575px': '92vw' }" />
</template>

<style scoped>
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding: 0.6rem 1rem;
  background: var(--p-primary-700);
  color: #fff;
}
.brand {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: inherit;
  text-decoration: none;
  font-weight: 700;
  font-size: 1.15rem;
  white-space: nowrap;
}
.nav {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}
.nav-link,
.user {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  color: #fff;
  text-decoration: none;
  font-weight: 500;
}
.nav-link.router-link-active {
  text-decoration: underline;
  text-underline-offset: 4px;
}
.nav-planb i {
  color: #fcd34d;
}
.nav-cta {
  background: #fff;
  color: var(--p-primary-700);
  padding: 0.35rem 0.8rem;
  border-radius: 999px;
}
.nav-button {
  color: #fff !important;
}
.footer {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.5rem 1rem 2rem;
  border-top: 1px solid var(--p-surface-200);
  font-size: 0.82rem;
  color: var(--p-text-muted-color);
}
.footer :deep(.p-tag) {
  font-size: 0.75rem;
}
/* Auf dem Handy nur Symbole statt Text, damit alles in eine Zeile passt */
@media (max-width: 600px) {
  .label {
    display: none;
  }
  .nav-button :deep(.p-button-label) {
    display: none;
  }
}
</style>
