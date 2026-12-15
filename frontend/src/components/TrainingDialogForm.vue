<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Textarea from 'primevue/textarea'
import Select from 'primevue/select'
import Message from 'primevue/message'
import { createDialog, updateDialog, type TrainingDialog, type TrainingDialogInput } from '../api/knowledge'
import { errorMessage } from '../api/errors'
import { TOPIC_LABELS, toOptions } from '../utils/labels'

/** Formular (nur für Admins) zum Anlegen oder Bearbeiten eines DFB-Trainingsdialogs. */
const props = defineProps<{ dialog?: TrainingDialog | null; nextNumber?: number }>()
const visible = defineModel<boolean>('visible', { default: false })
const emit = defineEmits<{ saved: [TrainingDialog] }>()

const topicOptions = toOptions(TOPIC_LABELS)
const saving = ref(false)
const error = ref('')

const empty = (): TrainingDialogInput => ({
  number: props.nextNumber ?? 1, title: '', heldOn: null, period: null, summary: '', keyPoints: '',
  topic: null, audience: 'Kinder- und Jugendtrainer', sourceUrl: '',
})
const form = reactive<TrainingDialogInput>(empty())

watch(visible, (open) => {
  if (!open) return
  error.value = ''
  const d = props.dialog
  Object.assign(form, d
    ? { number: d.number, title: d.title, heldOn: d.heldOn, period: d.period, summary: d.summary,
        keyPoints: d.keyPoints.join('\n'), topic: d.topic, audience: d.audience, sourceUrl: d.sourceUrl ?? '' }
    : empty())
})

function validate(): string {
  if (!form.number || form.number < 1) return 'Bitte eine Nummer angeben.'
  if (!form.title.trim()) return 'Bitte einen Titel angeben.'
  if (!form.summary.trim()) return 'Bitte eine Zusammenfassung schreiben.'
  if (form.sourceUrl && !/^https:\/\/\S+$/.test(form.sourceUrl.trim())) return 'Die Quelle muss ein https-Link sein.'
  return ''
}

async function save() {
  error.value = validate()
  if (error.value) return
  saving.value = true
  const input: TrainingDialogInput = {
    ...form,
    title: form.title.trim(),
    summary: form.summary.trim(),
    heldOn: form.heldOn || null,
    period: form.period?.trim() || null,
    keyPoints: form.keyPoints?.trim() || null,
    audience: form.audience?.trim() || null,
    sourceUrl: form.sourceUrl?.trim() || null,
  }
  try {
    const saved = props.dialog ? await updateDialog(props.dialog.id, input) : await createDialog(input)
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
  <Dialog
    v-model:visible="visible"
    modal
    :header="dialog ? 'Trainingsdialog bearbeiten' : 'Neuer Trainingsdialog'"
    :style="{ width: '40rem' }"
    :breakpoints="{ '640px': '96vw' }"
  >
    <form class="form" novalidate @submit.prevent="save">
      <p class="note">
        <i class="pi pi-info-circle" aria-hidden="true" />
        Bitte in eigenen Worten zusammenfassen und die offizielle Quelle verlinken – keine Texte oder Grafiken aus den DFB-Broschüren kopieren.
      </p>
      <div class="row">
        <label class="field small">Nr.
          <InputNumber v-model="form.number" :min="1" :max="999" :use-grouping="false" data-test="td-number" fluid />
        </label>
        <label class="field">Titel / Motto
          <InputText v-model="form.title" maxlength="150" data-test="td-title" fluid />
        </label>
      </div>
      <div class="row">
        <label class="field">Datum
          <InputText v-model="form.heldOn as string" type="date" fluid />
        </label>
        <label class="field">oder Zeitraum
          <InputText v-model="form.period as string" maxlength="40" placeholder="z. B. Herbst 2026" fluid />
        </label>
        <label class="field">Thema
          <Select v-model="form.topic" :options="topicOptions" option-label="label" option-value="value" placeholder="Mehrere" show-clear fluid />
        </label>
      </div>
      <label class="field">Zusammenfassung
        <Textarea v-model="form.summary" rows="4" maxlength="2000" auto-resize data-test="td-summary" fluid />
      </label>
      <label class="field">Kernideen <span class="hint">(eine pro Zeile)</span>
        <Textarea v-model="form.keyPoints as string" rows="4" maxlength="2000" auto-resize fluid />
      </label>
      <div class="row">
        <label class="field">Zielgruppe
          <InputText v-model="form.audience as string" maxlength="80" fluid />
        </label>
        <label class="field">Offizielle Quelle (Link)
          <InputText v-model="form.sourceUrl as string" maxlength="500" placeholder="https://www.dfb.de/…" fluid />
        </label>
      </div>
      <Message v-if="error" severity="error">{{ error }}</Message>
      <div class="actions">
        <Button type="button" label="Abbrechen" severity="secondary" variant="text" @click="visible = false" />
        <Button type="submit" label="Speichern" icon="pi pi-check" :loading="saving" data-test="td-save" />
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
.note {
  display: flex;
  gap: 0.5rem;
  margin: 0;
  padding: 0.7rem 0.85rem;
  border-radius: 10px;
  background: var(--kb-lime-soft);
  color: var(--kb-text);
  font-size: 0.85rem;
  line-height: 1.45;
}
.row {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}
.row > .field {
  flex: 1 1 10rem;
}
.row > .small {
  flex: 0 0 6rem;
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
