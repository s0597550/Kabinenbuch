<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Toast from 'primevue/toast'
import ConfirmDialog from 'primevue/confirmdialog'
import BackendStatus from './components/BackendStatus.vue'
import AppLogo from './components/AppLogo.vue'
import UserAvatar from './components/UserAvatar.vue'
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
    <RouterLink to="/" class="brand" aria-label="Kabinenbuch – Startseite">
      <AppLogo :size="34" tone="light" class="logo-full" />
      <AppLogo :size="34" icon-only class="logo-icon" />
    </RouterLink>

    <nav class="nav">
      <RouterLink v-if="auth.initialized" to="/wissen" class="nav-link" data-test="nav-wissen">
        <i class="pi pi-book" aria-hidden="true" />
        <span class="label">DFB-Wissen</span>
      </RouterLink>
      <template v-if="auth.isLoggedIn">
        <RouterLink to="/planb" class="nav-link nav-planb" data-test="nav-planb">
          <i class="pi pi-bolt" aria-hidden="true" />
          <span class="label">Plan B</span>
        </RouterLink>
        <RouterLink to="/ordner" class="nav-link">
          <i class="pi pi-folder" aria-hidden="true" />
          <span class="label">Meine Ordner</span>
        </RouterLink>
        <RouterLink to="/einstellungen" class="nav-link user" data-test="user-name" title="Profil und Einstellungen">
          <UserAvatar :name="auth.user?.displayName ?? ''" :url="auth.user?.avatarUrl" :size="26" />
          <span class="label">{{ auth.user?.displayName }}</span>
          <i class="pi pi-cog settings-icon" aria-hidden="true" />
        </RouterLink>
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
    <span class="footer-brand"><AppLogo :size="20" icon-only /> Kabinenbuch · KBE-Projekt Gruppe 13 · HTW Berlin</span>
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
  gap: 0.75rem;
  padding: 0.65rem 1.25rem;
  background: var(--kb-ink);
  color: #fff;
}
.brand {
  display: flex;
  align-items: center;
  text-decoration: none;
}
.logo-icon {
  display: none;
}
.nav {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}
.nav-link,
.user {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.45rem 0.75rem;
  border-radius: 999px;
  color: #e4e4e7;
  text-decoration: none;
  font-weight: 600;
  font-size: 0.95rem;
}
.nav-link:hover {
  background: rgb(255 255 255 / 0.08);
  color: #fff;
}
.nav-link.router-link-active {
  background: rgb(255 255 255 / 0.12);
  color: #fff;
}
.user {
  padding: 0.3rem 0.75rem 0.3rem 0.35rem;
  color: #d4d4d8;
  font-weight: 500;
}
.user :deep(.initial) {
  background: #27272a;
}
.settings-icon {
  font-size: 0.85rem;
  color: #71717a;
}
.user:hover .settings-icon,
.user.router-link-active .settings-icon {
  color: var(--kb-lime);
}
.nav-planb {
  color: var(--kb-lime);
}
.nav-planb.router-link-active {
  background: var(--kb-lime);
  color: var(--kb-ink);
}
.nav-cta {
  background: var(--kb-lime);
  color: var(--kb-ink);
}
.nav-cta:hover {
  background: #d3f65c;
  color: var(--kb-ink);
}
.nav-button {
  color: #e4e4e7 !important;
}
.footer {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  max-width: 80rem;
  margin: 0 auto;
  padding: 1.5rem 1rem 2rem;
  border-top: 1px solid var(--kb-border);
  font-size: 0.82rem;
  color: var(--kb-text-faint);
}
.footer-brand {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}
.footer :deep(.p-tag) {
  font-size: 0.75rem;
}
/* Auf dem Handy: nur das Logo-Icon und Symbole statt Text, damit alles in eine Zeile passt */
@media (max-width: 640px) {
  .topbar {
    padding: 0.55rem 0.75rem;
  }
  .logo-full {
    display: none;
  }
  .logo-icon {
    display: inline-flex;
  }
  .label,
  .settings-icon {
    display: none;
  }
  .user {
    padding: 0.3rem;
  }
  .nav-button :deep(.p-button-label) {
    display: none;
  }
}
</style>
