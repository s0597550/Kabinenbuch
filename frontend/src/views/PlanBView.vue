<script setup lang="ts">
import { reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import Button from 'primevue/button'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import ToggleSwitch from 'primevue/toggleswitch'
import Message from 'primevue/message'
import Tag from 'primevue/tag'
import Skeleton from 'primevue/skeleton'
import { findPlanB, type PlanBMatch } from '../api/planb'
import type { FieldSize, Material, MaterialType, Topic } from '../api/library'
import { errorMessage } from '../api/errors'
import { FIELD_SIZE_LABELS, MATERIAL_LABELS, TOPIC_LABELS, playersLabel, toOptions } from '../utils/labels'

const topicOptions = toOptions(TOPIC_LABELS)
const fieldOptions = toOptions(FIELD_SIZE_LABELS)
const materialOptions = toOptions(MATERIAL_LABELS)

/** Die Lage am Platz – so wenig Eingaben wie möglich, damit es schnell geht. */
const lage = reactive({
  players: 9 as number | null,
  topic: null as Topic | null,
  field: null as FieldSize | null,
  includePublic: true,
  checkMaterial: false,
  materials: [] as Material[],
})

const results = ref<PlanBMatch[] | null>(null)
const loading = ref(false)
const error = ref('')

function changePlayers(delta: number) {
  lage.players = Math.min(40, Math.max(1, (lage.players ?? 1) + delta))
}

function addMaterial() {
  const used = new Set(lage.materials.map((m) => m.type))
  const next = materialOptions.find((o) => !used.has(o.value))
  if (next) lage.materials.push({ type: next.value as MaterialType, quantity: 1 })
}

async function search() {
  if (!lage.players || lage.players < 1) {
    error.value = 'Bitte die Spielerzahl angeben.'
    return
  }
  error.value = ''
  loading.value = true
  try {
    results.value = await findPlanB({
      players: lage.players,
      topic: lage.topic,
      field: lage.field,
      includePublic: lage.includePublic,
      materials: lage.checkMaterial ? lage.materials : null,
    })
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="page">
    <header class="intro">
      <h1><i class="pi pi-bolt" aria-hidden="true" /> Plan B</h1>
      <p>Spieler abgesagt, nur ein Teil vom Platz frei? Gib die aktuelle Lage ein – Kabinenbuch zeigt dir passende Übungen und welche Variante du nehmen musst.</p>
    </header>

    <form class="lage" novalidate @submit.prevent="search">
      <div class="players">
        <span class="label">Spieler da</span>
        <div class="stepper">
          <Button icon="pi pi-minus" rounded variant="outlined" aria-label="Ein Spieler weniger" @click="changePlayers(-1)" />
          <InputNumber v-model="lage.players" :min="1" :max="40" input-class="players-input" aria-label="Anzahl Spieler" />
          <Button icon="pi pi-plus" rounded variant="outlined" aria-label="Ein Spieler mehr" @click="changePlayers(1)" />
        </div>
      </div>

      <div class="row">
        <div class="field">
          <label for="pb-topic">Thema</label>
          <Select id="pb-topic" v-model="lage.topic" :options="topicOptions" option-label="label" option-value="value" placeholder="Egal" show-clear fluid />
        </div>
        <div class="field">
          <label for="pb-field">Verfügbarer Platz</label>
          <Select id="pb-field" v-model="lage.field" :options="fieldOptions" option-label="label" option-value="value" placeholder="Egal" show-clear fluid />
        </div>
      </div>

      <label class="switch">
        <ToggleSwitch v-model="lage.checkMaterial" />
        <span>Material berücksichtigen</span>
      </label>
      <div v-if="lage.checkMaterial" class="materials">
        <p class="hint">Was hast du heute dabei? Nicht aufgeführtes Material zählt als „nicht vorhanden“.</p>
        <div v-for="(m, i) in lage.materials" :key="i" class="material-row">
          <InputNumber v-model="m.quantity" :min="0" :max="99" class="qty" :aria-label="`Anzahl ${i + 1}`" fluid />
          <Select v-model="m.type" :options="materialOptions" option-label="label" option-value="value" class="grow" :aria-label="`Material ${i + 1}`" />
          <Button icon="pi pi-times" variant="text" severity="secondary" rounded :aria-label="`Material ${i + 1} entfernen`" @click="lage.materials.splice(i, 1)" />
        </div>
        <Button type="button" label="Material hinzufügen" icon="pi pi-plus" size="small" variant="outlined" @click="addMaterial" />
      </div>

      <label class="switch">
        <ToggleSwitch v-model="lage.includePublic" />
        <span>Auch öffentliche Übungen anderer Trainer</span>
      </label>

      <Message v-if="error" severity="error">{{ error }}</Message>

      <Button type="submit" label="Plan B finden" icon="pi pi-bolt" size="large" :loading="loading" class="go" data-test="go" />
    </form>

    <div v-if="loading" class="results">
      <Skeleton v-for="n in 3" :key="n" height="7rem" border-radius="12px" />
    </div>

    <div v-else-if="results" class="results" data-test="results">
      <h2>{{ results.length }} {{ results.length === 1 ? 'Übung passt' : 'Übungen passen' }} für {{ lage.players }} Spieler</h2>

      <div v-if="results.length === 0" class="empty">
        <i class="pi pi-search" aria-hidden="true" />
        <p>Keine passende Übung gefunden.<br>Tipp: Lege bei deinen Übungen <strong>Varianten</strong> für weniger Spieler an – dann findet Plan B sie beim nächsten Mal.</p>
      </div>

      <RouterLink v-for="m in results" :key="m.id" :to="`/uebungen/${m.id}`" class="match" :class="m.matchType.toLowerCase()" data-test="match">
        <div class="match-head">
          <h3>{{ m.title }}</h3>
          <Tag
            :value="m.matchType === 'DIRECT' ? 'Passt direkt' : `Mit Variante ${m.variantNumber}`"
            :severity="m.matchType === 'DIRECT' ? 'success' : 'warn'"
            :icon="m.matchType === 'DIRECT' ? 'pi pi-check' : 'pi pi-sync'"
          />
        </div>

        <div v-if="m.variant" class="variant-box">
          <strong>So umbauen ({{ playersLabel(m.variant.minPlayers, m.variant.maxPlayers) }}<span v-if="m.variant.fieldSize">, {{ FIELD_SIZE_LABELS[m.variant.fieldSize] }}</span>):</strong>
          {{ m.variant.description }}
        </div>

        <div class="match-meta">
          <span>{{ TOPIC_LABELS[m.topic] }}</span>
          <span><i class="pi pi-users" aria-hidden="true" /> geplant {{ playersLabel(m.minPlayers, m.maxPlayers) }}</span>
          <span><i class="pi pi-th-large" aria-hidden="true" /> {{ FIELD_SIZE_LABELS[m.neededField] }}</span>
          <span v-if="m.durationMinutes"><i class="pi pi-clock" aria-hidden="true" /> {{ m.durationMinutes }} Min.</span>
          <span v-if="m.own" class="own"><i class="pi pi-folder" aria-hidden="true" /> Eigene Übung</span>
          <span v-else><i class="pi pi-globe" aria-hidden="true" /> {{ m.ownerName }} · <i class="pi pi-thumbs-up" aria-hidden="true" /> {{ m.likeCount }}</span>
        </div>
      </RouterLink>
    </div>
  </section>
</template>

<style scoped>
.intro h1 {
  font-size: clamp(2.1rem, 5vw, 2.9rem);
  margin: 1.5rem 0 0.4rem;
}
.intro h1 i {
  color: var(--kb-accent-text);
  font-size: 0.8em;
}
.intro p {
  margin: 0 0 1rem;
  color: var(--p-text-muted-color);
  max-width: 42rem;
}
.lage {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding: 1.25rem;
  background: var(--p-surface-0);
  border: 1px solid var(--p-surface-200);
  border-radius: 14px;
  max-width: 40rem;
}
.players {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 0.75rem;
}
.label,
.field label {
  font-weight: 600;
}
.stepper {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}
.stepper :deep(.players-input) {
  width: 4.5rem;
  text-align: center;
  font-size: 1.5rem;
  font-weight: 700;
}
.row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.75rem;
}
@media (max-width: 520px) {
  .row {
    grid-template-columns: 1fr;
  }
}
.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}
.switch {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  cursor: pointer;
}
.materials {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding-left: 0.75rem;
  border-left: 3px solid var(--p-surface-200);
}
.materials > button {
  align-self: flex-start;
}
.hint {
  margin: 0;
  font-size: 0.88rem;
  color: var(--p-text-muted-color);
}
.material-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.qty {
  width: 4.75rem;
  flex: none;
}
.grow {
  flex: 1;
  min-width: 0;
}
.go {
  margin-top: 0.25rem;
}
.results {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  margin-top: 1.5rem;
  max-width: 48rem;
}
.results h2 {
  font-size: 1.2rem;
  margin: 0 0 0.25rem;
}
.match {
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  padding: 1rem;
  background: var(--p-surface-0);
  border: 1px solid var(--p-surface-200);
  border-left: 4px solid var(--p-primary-500);
  border-radius: 12px;
  color: inherit;
  text-decoration: none;
}
.match.variant {
  border-left-color: #f59e0b;
}
.match:hover {
  box-shadow: 0 4px 14px rgb(0 0 0 / 0.06);
}
.match-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 0.5rem;
}
.match-head :deep(.p-tag) {
  flex-shrink: 0;
  white-space: nowrap;
}
.match-head h3 {
  margin: 0;
  font-size: 1.08rem;
}
.variant-box {
  padding: 0.55rem 0.75rem;
  background: #fffbeb;
  border-radius: 8px;
  font-size: 0.95rem;
}
.match-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.3rem 0.9rem;
  font-size: 0.88rem;
  color: var(--p-text-muted-color);
}
.own {
  color: var(--p-primary-700);
}
.empty {
  text-align: center;
  padding: 2rem 1rem;
  background: var(--p-surface-0);
  border: 1px dashed var(--p-surface-300);
  border-radius: 12px;
  color: var(--p-text-muted-color);
}
.empty i {
  font-size: 1.8rem;
  color: var(--p-primary-500);
}
</style>
