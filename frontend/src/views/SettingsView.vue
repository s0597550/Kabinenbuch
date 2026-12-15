<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import { useToast } from 'primevue/usetoast'
import UserAvatar from '../components/UserAvatar.vue'
import { deleteAvatar, fetchProfile, updateProfile, uploadAvatar, type Profile } from '../api/profile'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'
import { checkImageFile, resizeToAvatar } from '../utils/image'
import { loadThemeMode, saveThemeMode, type ThemeMode } from '../utils/theme'

const auth = useAuthStore()
const toast = useToast()

const profile = ref<Profile | null>(null)
const form = reactive({ displayName: '', club: '', coaching: '', bio: '' })
const loading = ref(true)
const loadError = ref('')
const saving = ref(false)
const saveError = ref('')
const avatarBusy = ref(false)
const avatarError = ref('')
const fileInput = ref<HTMLInputElement | null>(null)

const BIO_MAX = 500
const theme = ref<ThemeMode>(loadThemeMode())
const themes: { value: ThemeMode; label: string; icon: string }[] = [
  { value: 'hell', label: 'Hell', icon: 'pi-sun' },
  { value: 'dunkel', label: 'Dunkel', icon: 'pi-moon' },
  { value: 'system', label: 'Wie Gerät', icon: 'pi-desktop' },
]

const nameError = computed(() => (form.displayName.trim() ? '' : 'Bitte einen Namen eingeben.'))
const dirty = computed(() => {
  const p = profile.value
  if (!p) return false
  return form.displayName !== p.displayName || form.club !== (p.club ?? '')
    || form.coaching !== (p.coaching ?? '') || form.bio !== (p.bio ?? '')
})

function fill(p: Profile) {
  profile.value = p
  Object.assign(form, { displayName: p.displayName, club: p.club ?? '', coaching: p.coaching ?? '', bio: p.bio ?? '' })
}

function setTheme(mode: ThemeMode) {
  theme.value = mode
  saveThemeMode(mode)
}

async function save() {
  if (nameError.value) return
  saving.value = true
  saveError.value = ''
  try {
    fill(await updateProfile({
      displayName: form.displayName.trim(),
      club: form.club.trim() || null,
      coaching: form.coaching.trim() || null,
      bio: form.bio.trim() || null,
    }))
    await auth.refresh()
    toast.add({ severity: 'success', summary: 'Profil gespeichert', life: 2500 })
  } catch (e) {
    saveError.value = errorMessage(e, 'Profil konnte nicht gespeichert werden.')
  } finally {
    saving.value = false
  }
}

async function onFile(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  avatarError.value = checkImageFile(file) ?? ''
  if (avatarError.value) return
  avatarBusy.value = true
  try {
    const small = await resizeToAvatar(file)
    const updated = await uploadAvatar(small)
    if (profile.value) profile.value.avatarUrl = updated.avatarUrl
    await auth.refresh()
    toast.add({ severity: 'success', summary: 'Profilbild gespeichert', life: 2500 })
  } catch (e) {
    avatarError.value = errorMessage(e, 'Bild konnte nicht hochgeladen werden.')
  } finally {
    avatarBusy.value = false
  }
}

async function removeAvatar() {
  avatarBusy.value = true
  avatarError.value = ''
  try {
    const updated = await deleteAvatar()
    if (profile.value) profile.value.avatarUrl = updated.avatarUrl
    await auth.refresh()
  } catch (e) {
    avatarError.value = errorMessage(e, 'Bild konnte nicht entfernt werden.')
  } finally {
    avatarBusy.value = false
  }
}

onMounted(async () => {
  try {
    fill(await fetchProfile())
  } catch (e) {
    loadError.value = errorMessage(e, 'Profil konnte nicht geladen werden.')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page">
    <h1>Einstellungen</h1>

    <Message v-if="loadError" severity="error">{{ loadError }}</Message>
    <Skeleton v-else-if="loading" height="24rem" border-radius="20px" />

    <div v-else-if="profile" class="sections">
      <!-- Profil -->
      <section class="panel" aria-labelledby="profil-titel">
        <div class="panel-head">
          <h2 id="profil-titel" class="display">Profil</h2>
          <RouterLink :to="`/trainer/${profile.id}`" class="preview-link" data-test="public-profile-link">
            <i class="pi pi-eye" aria-hidden="true" /> So sehen andere dein Profil
          </RouterLink>
        </div>
        <p class="hint">Diese Angaben sind auf deiner Profilseite für alle sichtbar – zusammen mit deinen öffentlichen Übungen.</p>

        <div class="avatar-row">
          <UserAvatar :name="form.displayName || profile.displayName" :url="profile.avatarUrl" :size="96" />
          <div class="avatar-actions">
            <input ref="fileInput" type="file" accept="image/jpeg,image/png,image/webp" class="visually-hidden" data-test="avatar-input" @change="onFile">
            <Button :label="profile.avatarUrl ? 'Bild ändern' : 'Bild hochladen'" icon="pi pi-camera" :loading="avatarBusy" @click="fileInput?.click()" />
            <Button v-if="profile.avatarUrl" label="Entfernen" icon="pi pi-trash" severity="secondary" variant="text" :disabled="avatarBusy" @click="removeAvatar" />
            <small class="hint">JPG, PNG oder WebP. Wird automatisch quadratisch zugeschnitten.</small>
          </div>
        </div>
        <Message v-if="avatarError" severity="error" class="msg">{{ avatarError }}</Message>

        <form class="form" @submit.prevent="save">
          <label class="field">
            <span>Anzeigename</span>
            <InputText v-model="form.displayName" maxlength="60" :invalid="Boolean(nameError)" data-test="displayName" fluid />
            <small v-if="nameError" class="error">{{ nameError }}</small>
          </label>
          <label class="field">
            <span>Verein / Ort</span>
            <InputText v-model="form.club" maxlength="80" placeholder="z. B. Tennis Borussia Berlin" data-test="club" fluid />
          </label>
          <label class="field">
            <span>Ich trainiere</span>
            <InputText v-model="form.coaching" maxlength="120" placeholder="z. B. U13, U15 und Einzeltraining" data-test="coaching" fluid />
          </label>
          <label class="field">
            <span>Über mich</span>
            <Textarea v-model="form.bio" :maxlength="BIO_MAX" rows="4" auto-resize placeholder="Was dir beim Training wichtig ist, Lizenz, Schwerpunkte …" data-test="bio" fluid />
            <small class="counter">{{ form.bio.length }} / {{ BIO_MAX }}</small>
          </label>

          <Message v-if="saveError" severity="error">{{ saveError }}</Message>
          <div class="form-actions">
            <Button type="submit" label="Speichern" icon="pi pi-check" :loading="saving" :disabled="!dirty || Boolean(nameError)" data-test="save" />
          </div>
        </form>
      </section>

      <!-- Darstellung -->
      <section class="panel" aria-labelledby="darstellung-titel">
        <h2 id="darstellung-titel" class="display">Darstellung</h2>
        <p class="hint">Gilt für diesen Browser bzw. dieses Gerät.</p>
        <div class="themes" role="radiogroup" aria-label="Farbschema">
          <button
            v-for="t in themes"
            :key="t.value"
            type="button"
            role="radio"
            class="theme"
            :class="[`theme-${t.value}`, { active: theme === t.value }]"
            :aria-checked="theme === t.value"
            :data-test="`theme-${t.value}`"
            @click="setTheme(t.value)"
          >
            <span class="swatch" aria-hidden="true"><span /><span /></span>
            <span class="theme-label"><i :class="['pi', t.icon]" aria-hidden="true" /> {{ t.label }}</span>
          </button>
        </div>
      </section>

      <!-- Konto -->
      <section class="panel" aria-labelledby="konto-titel">
        <h2 id="konto-titel" class="display">Konto</h2>
        <dl class="account">
          <dt>Benutzername</dt>
          <dd>{{ profile.username }}</dd>
        </dl>
        <p class="hint">Den Benutzernamen brauchst du nur zum Anmelden. Er ist für andere nicht sichtbar.</p>
      </section>
    </div>
  </div>
</template>

<style scoped>
.page {
  max-width: 46rem;
  margin: 0 auto;
}
h1 {
  font-size: clamp(2.1rem, 5vw, 2.9rem);
  margin: 1.75rem 0 1.25rem;
}
.sections {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}
.panel {
  padding: clamp(1.1rem, 3vw, 1.75rem);
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
}
.panel h2 {
  margin: 0;
  font-size: 1.7rem;
}
.panel-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}
.preview-link {
  font-weight: 600;
  font-size: 0.9rem;
  text-decoration: none;
}
.hint {
  margin: 0.35rem 0 0;
  color: var(--kb-text-soft);
  font-size: 0.88rem;
}
.avatar-row {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  margin: 1.25rem 0;
}
.avatar-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.5rem;
}
.avatar-actions .hint {
  flex-basis: 100%;
}
.visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
}
.msg {
  margin-bottom: 1rem;
}
.form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-weight: 600;
  font-size: 0.9rem;
}
.counter {
  align-self: flex-end;
  font-weight: 400;
  color: var(--kb-text-faint);
}
.error {
  font-weight: 400;
  color: var(--p-red-500);
}
.form-actions {
  display: flex;
  justify-content: flex-end;
}
.themes {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.75rem;
  margin-top: 1rem;
}
.theme {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 0.6rem;
  border: 2px solid var(--kb-border);
  border-radius: 14px;
  background: transparent;
  color: var(--kb-text);
  font: inherit;
  cursor: pointer;
}
.theme.active {
  border-color: var(--kb-lime);
  box-shadow: 0 0 0 3px rgb(198 244 50 / 0.25);
}
.swatch {
  display: flex;
  height: 3.5rem;
  border-radius: 9px;
  overflow: hidden;
  border: 1px solid var(--kb-border);
}
.swatch span {
  flex: 1;
}
.theme-hell .swatch span:first-child { background: #f4f4f1; }
.theme-hell .swatch span:last-child { background: #ffffff; }
.theme-dunkel .swatch span:first-child { background: #0f0f10; }
.theme-dunkel .swatch span:last-child { background: #18181b; }
.theme-system .swatch span:first-child { background: #f4f4f1; }
.theme-system .swatch span:last-child { background: #18181b; }
.theme-label {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  font-weight: 600;
  font-size: 0.9rem;
}
.account {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.25rem 1rem;
  margin: 1rem 0 0;
}
.account dt {
  color: var(--kb-text-soft);
}
.account dd {
  margin: 0;
  font-weight: 600;
}
@media (max-width: 520px) {
  .avatar-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
