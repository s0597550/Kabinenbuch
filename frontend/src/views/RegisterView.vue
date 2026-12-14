<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import Card from 'primevue/card'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useAuthStore } from '../stores/auth'
import { errorMessage } from '../api/errors'

const auth = useAuthStore()
const router = useRouter()

const displayName = ref('')
const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

/** Schnelle Prüfung im Browser – das Backend prüft zusätzlich alles noch einmal. */
function validate(): string {
  if (!displayName.value.trim()) {
    return 'Bitte einen Anzeigenamen eingeben.'
  }
  if (!/^[a-zA-Z0-9._-]{3,30}$/.test(username.value.trim())) {
    return 'Benutzername: 3 bis 30 Zeichen, nur Buchstaben, Zahlen, Punkt, Unterstrich und Bindestrich.'
  }
  if (password.value.length < 8) {
    return 'Das Passwort muss mindestens 8 Zeichen lang sein.'
  }
  return ''
}

async function submit() {
  error.value = validate()
  if (error.value) {
    return
  }
  loading.value = true
  try {
    await auth.register({
      displayName: displayName.value.trim(),
      username: username.value.trim(),
      password: password.value,
    })
    await router.push('/ordner')
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <Card class="auth-card">
      <template #title>Konto erstellen</template>
      <template #content>
        <form class="auth-form" novalidate @submit.prevent="submit">
          <Message v-if="error" severity="error" data-test="error">{{ error }}</Message>

          <label for="displayName">Anzeigename</label>
          <InputText id="displayName" v-model="displayName" placeholder="z. B. Coach Batu" autocomplete="name" fluid />

          <label for="username">Benutzername</label>
          <InputText id="username" v-model="username" placeholder="z. B. batu.coach" autocomplete="username" autocapitalize="off" fluid />

          <label for="password">Passwort</label>
          <Password
            v-model="password"
            input-id="password"
            toggle-mask
            prompt-label="Mindestens 8 Zeichen"
            weak-label="Schwach"
            medium-label="Mittel"
            strong-label="Stark"
            autocomplete="new-password"
            fluid
          />

          <Button type="submit" label="Registrieren" icon="pi pi-user-plus" :loading="loading" fluid />
        </form>
        <p class="switch">
          Schon ein Konto? <RouterLink to="/anmelden">Anmelden</RouterLink>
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
