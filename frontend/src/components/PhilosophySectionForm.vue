<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Textarea from 'primevue/textarea'
import Message from 'primevue/message'
import { createSection, updateSection, type PhilosophySection, type PhilosophySectionInput } from '../api/knowledge'
import { errorMessage } from '../api/errors'

/** Formular (nur für Admins) für einen Abschnitt der Spielphilosophie. */
const props = defineProps<{ section?: PhilosophySection | null; nextPosition?: number }>()
const visible = defineModel<boolean>('visible', { default: false })
const emit = defineEmits<{ saved: [PhilosophySection] }>()

const saving = ref(false)
const error = ref('')
const form = reactive<PhilosophySectionInput>({ position: 10, title: '', body: '', sourceUrl: '' })

watch(visible, (open) => {
  if (!open) return
  error.value = ''
  const s = props.section
  Object.assign(form, s
    ? { position: s.position, title: s.title, body: s.body, sourceUrl: s.sourceUrl ?? '' }
    : { position: props.nextPosition ?? 10, title: '', body: '', sourceUrl: '' })
})

async function save() {
  if (!form.title.trim() || !form.body.trim()) {
    error.value = 'Bitte Überschrift und Text ausfüllen.'
    return
  }
  if (form.sourceUrl && !/^https:\/\/\S+$/.test(form.sourceUrl.trim())) {
    error.value = 'Die Quelle muss ein https-Link sein.'
    return
  }
  saving.value = true
  error.value = ''
  const input = { ...form, title: form.title.trim(), body: form.body.trim(), sourceUrl: form.sourceUrl?.trim() || null }
  try {
    const saved = props.section ? await updateSection(props.section.id, input) : await createSection(input)
    emit('saved', saved)
    visible.value = false
  } catch (e) {
    error.value = errorMessage(e, 'Speichern fehlgeschlagen.')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" modal :header="section ? 'Abschnitt bearbeiten' : 'Neuer Abschnitt'" :style="{ width: '38rem' }" :breakpoints="{ '640px': '96vw' }">
    <form class="form" novalidate @submit.prevent="save">
      <div class="row">
        <label class="field small">Reihenfolge
          <InputNumber v-model="form.position" :min="0" :max="999" :use-grouping="false" fluid />
        </label>
        <label class="field">Überschrift
          <InputText v-model="form.title" maxlength="120" fluid />
        </label>
      </div>
      <label class="field">Text <span class="hint">(Zeilenumbrüche bleiben erhalten)</span>
        <Textarea v-model="form.body" rows="7" maxlength="4000" auto-resize fluid />
      </label>
      <label class="field">Quelle (Link)
        <InputText v-model="form.sourceUrl as string" maxlength="500" placeholder="https://www.dfb.de/…" fluid />
      </label>
      <Message v-if="error" severity="error">{{ error }}</Message>
      <div class="actions">
        <Button type="button" label="Abbrechen" severity="secondary" variant="text" @click="visible = false" />
        <Button type="submit" label="Speichern" icon="pi pi-check" :loading="saving" />
      </div>
    </form>
  </Dialog>
</template>

<style scoped>
.form {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}
.row {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}
.row > .field {
  flex: 1 1 12rem;
}
.row > .small {
  flex: 0 0 7rem;
}
.field {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  font-weight: 600;
  font-size: 0.88rem;
}
.hint {
  font-weight: 400;
  color: var(--kb-text-faint);
}
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>
