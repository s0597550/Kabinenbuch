<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Textarea from 'primevue/textarea'
import Select from 'primevue/select'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import { useToast } from 'primevue/usetoast'
import {
  createExercise, getExercise, listFolders, updateExercise,
  type ExerciseInput, type Folder, type FieldSize, type MaterialType,
} from '../api/library'
import { errorMessage } from '../api/errors'
import { validateExercise } from '../utils/exerciseForm'
import { looksLikeMediaLink } from '../utils/media'
import { toPayload } from '../utils/diagram'
import { listDialogs, type TrainingDialog } from '../api/knowledge'
import DrillEditor from '../components/DrillEditor.vue'
import { AGE_GROUP_LABELS, FIELD_SIZE_LABELS, MATERIAL_LABELS, TOPIC_LABELS, toOptions } from '../utils/labels'

const route = useRoute()
const router = useRouter()
const toast = useToast()

const editId = computed(() => (route.params.id ? Number(route.params.id) : null))
const isEdit = computed(() => editId.value !== null)

const topicOptions = toOptions(TOPIC_LABELS)
const ageOptions = toOptions(AGE_GROUP_LABELS)
const fieldOptions = toOptions(FIELD_SIZE_LABELS)
const materialOptions = toOptions(MATERIAL_LABELS)
const variantFieldOptions = [{ label: 'wie Übung', value: null }, ...fieldOptions]

const folders = ref<Folder[]>([])
const loading = ref(true)
const saving = ref(false)
const errors = ref<string[]>([])

/** Formularzustand; neue Übungen starten mit sinnvollen Standardwerten. */
const form = reactive<ExerciseInput>({
  folderId: Number(route.query.folderId) || 0,
  title: '',
  description: '',
  topic: 'PASSSPIEL',
  ageGroup: 'ALLE',
  minPlayers: 8,
  maxPlayers: 12,
  fieldSize: 'HALB',
  durationMinutes: 15,
  materials: [],
  variants: [],
  mediaLinks: [],
  diagram: null,
  trainingDialogId: null,
})

/** DFB-Trainingsdialoge zur Auswahl – fehlen sie, bleibt das Feld einfach leer */
const dialogs = ref<TrainingDialog[]>([])
const dialogOptions = computed(() => dialogs.value.map((d) => ({ label: `Nr. ${d.number}: ${d.title}`, value: d.id })))

onMounted(async () => {
  try {
    folders.value = await listFolders()
    listDialogs().then((list) => (dialogs.value = list)).catch(() => (dialogs.value = []))
    if (editId.value !== null) {
      const ex = await getExercise(editId.value)
      Object.assign(form, {
        folderId: ex.folderId,
        title: ex.title,
        description: ex.description ?? '',
        topic: ex.topic,
        ageGroup: ex.ageGroup,
        minPlayers: ex.minPlayers,
        maxPlayers: ex.maxPlayers,
        fieldSize: ex.fieldSize,
        durationMinutes: ex.durationMinutes,
        materials: ex.materials.map((m) => ({ ...m })),
        variants: ex.variants.map((v) => ({ ...v })),
        mediaLinks: ex.mediaLinks.map((l) => l.url),
        diagram: ex.diagram,
        trainingDialogId: ex.trainingDialog?.id ?? null,
      })
    } else if (!form.folderId && folders.value.length) {
      form.folderId = folders.value[0].id
    }
  } catch (e) {
    errors.value = [errorMessage(e)]
  } finally {
    loading.value = false
  }
})

function addMaterial() {
  const used = new Set(form.materials.map((m) => m.type))
  const next = materialOptions.find((o) => !used.has(o.value))
  if (next) form.materials.push({ type: next.value as MaterialType, quantity: 1 })
}

function addVariant() {
  form.variants.push({
    minPlayers: Math.max(1, form.minPlayers - 3),
    maxPlayers: Math.max(1, form.minPlayers - 1),
    fieldSize: null as FieldSize | null,
    description: '',
  })
}

function addLink() {
  form.mediaLinks.push('')
}

async function submit() {
  form.mediaLinks = form.mediaLinks.map((l) => l.trim()).filter((l) => l.length > 0)
  errors.value = validateExercise(form)
  form.mediaLinks.forEach((l) => {
    if (!looksLikeMediaLink(l)) errors.value.push(`Kein gültiger YouTube- oder Instagram-Link: ${l}`)
  })
  if (errors.value.length) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
    return
  }
  saving.value = true
  try {
    const payload: ExerciseInput = {
      ...form,
      title: form.title.trim(),
      description: form.description?.trim() || null,
      diagram: toPayload(form.diagram),
    }
    const saved = isEdit.value && editId.value !== null
      ? await updateExercise(editId.value, payload)
      : await createExercise(payload)
    toast.add({ severity: 'success', summary: 'Übung gespeichert', life: 2500 })
    await router.push(`/uebungen/${saved.id}`)
  } catch (e) {
    errors.value = [errorMessage(e)]
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <section class="page">
    <h1>{{ isEdit ? 'Übung bearbeiten' : 'Neue Übung' }}</h1>

    <Message v-if="errors.length" severity="error" class="errors" data-test="errors">
      <ul>
        <li v-for="msg in errors" :key="msg">{{ msg }}</li>
      </ul>
    </Message>

    <Skeleton v-if="loading" height="20rem" border-radius="12px" />

    <Message v-else-if="folders.length === 0" severity="warn">
      Lege zuerst unter „Meine Ordner“ einen Ordner an.
    </Message>

    <form v-else class="form" novalidate @submit.prevent="submit">
      <fieldset class="panel">
        <legend>Grunddaten</legend>
        <div class="field full">
          <label for="title">Titel</label>
          <InputText id="title" v-model="form.title" maxlength="100" placeholder="z. B. Passdreieck mit Abschluss" fluid />
        </div>
        <div class="field">
          <label for="folder">Ordner</label>
          <Select id="folder" v-model="form.folderId" :options="folders" option-label="name" option-value="id" fluid />
        </div>
        <div class="field">
          <label for="topic">Thema</label>
          <Select id="topic" v-model="form.topic" :options="topicOptions" option-label="label" option-value="value" fluid />
        </div>
        <div class="field">
          <label for="age">Altersklasse</label>
          <Select id="age" v-model="form.ageGroup" :options="ageOptions" option-label="label" option-value="value" fluid />
        </div>
        <div class="field">
          <label for="duration">Dauer (Minuten)</label>
          <InputNumber id="duration" v-model="form.durationMinutes" :min="1" :max="240" show-buttons fluid />
        </div>
        <div class="field full">
          <label for="dialog">Passt zu DFB-Trainingsdialog <span class="optional">(optional)</span></label>
          <Select
            id="dialog"
            v-model="form.trainingDialogId"
            :options="dialogOptions"
            option-label="label"
            option-value="value"
            placeholder="Keiner"
            show-clear
            filter
            filter-placeholder="Suchen …"
            data-test="dialog-select"
            fluid
          />
        </div>
        <div class="field full">
          <label for="description">Ablauf / Beschreibung</label>
          <Textarea
            id="description"
            v-model="form.description as string"
            rows="5"
            maxlength="4000"
            auto-resize
            placeholder="Aufbau, Ablauf, Coachingpunkte …"
            fluid
          />
        </div>
      </fieldset>

      <fieldset class="panel">
        <legend>Rahmenbedingungen</legend>
        <div class="field">
          <label for="min">Spieler von</label>
          <InputNumber id="min" v-model="form.minPlayers" :min="1" :max="40" show-buttons fluid />
        </div>
        <div class="field">
          <label for="max">Spieler bis</label>
          <InputNumber id="max" v-model="form.maxPlayers" :min="1" :max="40" show-buttons fluid />
        </div>
        <div class="field">
          <label for="field">Platzgröße</label>
          <Select id="field" v-model="form.fieldSize" :options="fieldOptions" option-label="label" option-value="value" fluid />
        </div>
      </fieldset>

      <fieldset class="panel">
        <legend>Spielfeldskizze</legend>
        <div class="editor-wrap">
          <DrillEditor v-model="form.diagram" :field-size="form.fieldSize" />
        </div>
      </fieldset>

      <fieldset class="panel">
        <legend>Material</legend>
        <p v-if="!form.materials.length" class="hint">Noch kein Material – z. B. Hütchen, Bälle, Minitore.</p>
        <div v-for="(m, i) in form.materials" :key="i" class="row">
          <InputNumber v-model="m.quantity" :min="1" :max="99" class="qty" :aria-label="`Anzahl Material ${i + 1}`" fluid />
          <Select v-model="m.type" :options="materialOptions" option-label="label" option-value="value" class="grow" :aria-label="`Art Material ${i + 1}`" />
          <Button icon="pi pi-times" variant="text" severity="secondary" rounded :aria-label="`Material ${i + 1} entfernen`" @click="form.materials.splice(i, 1)" />
        </div>
        <Button
          type="button"
          label="Material hinzufügen"
          icon="pi pi-plus"
          variant="outlined"
          size="small"
          :disabled="form.materials.length >= materialOptions.length"
          @click="addMaterial"
        />
      </fieldset>

      <fieldset class="panel">
        <legend>Varianten für andere Spielerzahlen</legend>
        <p class="hint">
          Was änderst du, wenn weniger (oder mehr) Spieler da sind? Varianten nutzt später der <strong>Plan-B-Knopf</strong>.
        </p>
        <div v-for="(v, i) in form.variants" :key="i" class="variant">
          <div class="variant-row">
            <span class="variant-label">Variante {{ i + 1 }}</span>
            <span class="range">
              <InputNumber v-model="v.minPlayers" :min="1" :max="40" class="qty" :aria-label="`Variante ${i + 1} Spieler von`" fluid />
              <span>bis</span>
              <InputNumber v-model="v.maxPlayers" :min="1" :max="40" class="qty" :aria-label="`Variante ${i + 1} Spieler bis`" fluid />
              <span>Spieler</span>
            </span>
            <span class="range grow">
              <Select v-model="v.fieldSize" :options="variantFieldOptions" option-label="label" option-value="value" class="grow" :aria-label="`Variante ${i + 1} Platz`" />
              <Button icon="pi pi-times" variant="text" severity="secondary" rounded :aria-label="`Variante ${i + 1} entfernen`" @click="form.variants.splice(i, 1)" />
            </span>
          </div>
          <Textarea v-model="v.description" rows="2" maxlength="500" auto-resize placeholder="z. B. Nur zwei Dreiecke, ein Dauer-Anspieler" fluid />
        </div>
        <Button
          type="button"
          label="Variante hinzufügen"
          icon="pi pi-plus"
          variant="outlined"
          size="small"
          :disabled="form.variants.length >= 10"
          @click="addVariant"
        />
      </fieldset>

      <fieldset class="panel">
        <legend>Videos &amp; Links</legend>
        <p class="hint">
          YouTube-Videos werden direkt in der Übung abgespielt, Instagram-Reels als Link geöffnet.
          Es wird nur die Adresse gespeichert.
        </p>
        <div v-for="(_, i) in form.mediaLinks" :key="i" class="row">
          <i class="pi pi-link link-icon" aria-hidden="true" />
          <InputText
            v-model="form.mediaLinks[i]"
            class="grow"
            placeholder="https://youtu.be/… oder https://www.instagram.com/reel/…"
            inputmode="url"
            autocapitalize="off"
            :aria-label="`Link ${i + 1}`"
          />
          <Button icon="pi pi-times" variant="text" severity="secondary" rounded :aria-label="`Link ${i + 1} entfernen`" @click="form.mediaLinks.splice(i, 1)" />
        </div>
        <Button
          type="button"
          label="Link hinzufügen"
          icon="pi pi-plus"
          variant="outlined"
          size="small"
          :disabled="form.mediaLinks.length >= 5"
          @click="addLink"
        />
      </fieldset>

      <div class="actions">
        <Button type="button" label="Abbrechen" severity="secondary" variant="text" @click="router.back()" />
        <Button type="submit" label="Speichern" icon="pi pi-check" :loading="saving" data-test="save" />
      </div>
    </form>
  </section>
</template>

<style scoped>
.optional {
  font-weight: 400;
  color: var(--kb-text-faint);
}
h1 {
  font-size: clamp(2.1rem, 5vw, 2.9rem);
  margin: 1.5rem 0 1rem;
}
.errors ul {
  margin: 0;
  padding-left: 1.1rem;
}
.errors {
  margin-bottom: 1rem;
}
.form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.panel {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(13rem, 1fr));
  gap: 0.75rem 1rem;
  margin: 0;
  padding: 1rem 1.1rem 1.2rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 12px;
}
legend {
  font-weight: 700;
  padding: 0 0.4rem;
}
.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}
.field.full,
.hint,
.row,
.variant,
.panel > button {
  grid-column: 1 / -1;
}
.panel > button {
  justify-self: start;
}
label {
  font-weight: 600;
  font-size: 0.9rem;
}
.hint {
  margin: 0;
  color: var(--p-text-muted-color);
  font-size: 0.92rem;
}
.row,
.variant-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}
.qty {
  width: 4.75rem;
  flex: none;
}
.range {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  white-space: nowrap;
}
.grow {
  flex: 1;
  min-width: 9rem;
}
.variant {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 0.75rem;
  border-left: 3px solid var(--p-primary-400);
  background: var(--kb-surface);
  border-radius: 0 8px 8px 0;
}
.variant-label {
  font-weight: 600;
  min-width: 5.5rem;
}
@media (max-width: 600px) {
  .variant-label {
    width: 100%;
  }
}
.editor-wrap {
  grid-column: 1 / -1;
  min-width: 0;
}
.link-icon {
  color: var(--p-text-muted-color);
}
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}
</style>
