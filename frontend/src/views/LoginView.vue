<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useAuthStore } from '../stores/auth'
import { isAxiosError } from 'axios'
import { errorMessage } from '../api/errors'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (!username.value.trim() || !password.value) {
    error.value = 'Bitte Benutzername und Passwort eingeben.'
    return
  }
  loading.value = true
  try {
    await auth.login(username.value.trim(), password.value)
    const target = typeof route.query.redirect === 'string' ? route.query.redirect : '/ordner'
    await router.push(target)
  } catch (e) {
    error.value = isAxiosError(e) && e.response?.status === 401
      ? 'Benutzername oder Passwort ist falsch.'
      : errorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <Card class="auth-card">
      <template #title>Anmelden</template>
      <template #content>
        <form class="auth-form" novalidate @submit.prevent="submit">
          <Message v-if="error" severity="error" data-test="error">{{ error }}</Message>

          <label for="username">Benutzername</label>
          <InputText id="username" v-model="username" autocomplete="username" autocapitalize="off" fluid />

          <label for="password">Passwort</label>
          <Password
            v-model="password"
            input-id="password"
            :feedback="false"
            toggle-mask
            autocomplete="current-password"
            fluid
          />

          <Button type="submit" label="Anmelden" icon="pi pi-sign-in" :loading="loading" fluid />
        </form>
        <p class="switch">
          Noch kein Konto? <RouterLink to="/registrieren">Jetzt registrieren</RouterLink>
        </p>
      </template>
    </Card>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  justify-content: center;
  padding-top: 2rem;
}
.auth-card {
  width: 100%;
  max-width: 26rem;
}
.auth-form {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}
.auth-form label {
  font-weight: 600;
  font-size: 0.9rem;
  margin-top: 0.4rem;
}
.auth-form button {
  margin-top: 1rem;
}
.switch {
  margin: 1.25rem 0 0;
  text-align: center;
  font-size: 0.95rem;
}
</style>
