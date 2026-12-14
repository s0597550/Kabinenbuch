<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import PublicExerciseCard from '../components/PublicExerciseCard.vue'
import { discover, type DiscoverFilters, type PublicExercise } from '../api/discover'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'
import { AGE_GROUP_LABELS, FIELD_SIZE_LABELS, TOPIC_LABELS, toOptions } from '../utils/labels'

const auth = useAuthStore()

const topicOptions = toOptions(TOPIC_LABELS)
const ageOptions = toOptions(AGE_GROUP_LABELS)
const fieldOptions = toOptions(FIELD_SIZE_LABELS)
const sortOptions = [
  { label: 'Neueste zuerst', value: 'neu' },
  { label: 'Beliebteste zuerst', value: 'beliebt' },
]

const filters = reactive<DiscoverFilters>({ q: '', topic: null, age: null, players: null, field: null, sort: 'neu' })
const items = ref<PublicExercise[]>([])
const total = ref(0)
const page = ref(0)
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')
const PAGE_SIZE = 12

async function search(reset = true) {
  if (reset) {
    page.value = 0
    loading.value = true
  } else {
    loadingMore.value = true
  }
  error.value = ''
  try {
    const result = await discover(filters, page.value, PAGE_SIZE)
    items.value = reset ? result.items : [...items.value, ...result.items]
    total.value = result.total
  } catch (e) {
    error.value = errorMessage(e, 'Übungen konnten nicht geladen werden.')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function loadMore() {
  page.value += 1
  search(false)
}

function resetFilters() {
  Object.assign(filters, { q: '', topic: null, age: null, players: null, field: null, sort: 'neu' })
}

const hasFilters = () => Boolean(filters.q || filters.topic || filters.age || filters.players || filters.field)

// Bei jeder Filteränderung neu suchen – beim Tippen mit kurzer Verzögerung
let timer: ReturnType<typeof setTimeout> | undefined
watch(filters, () => {
  clearTimeout(timer)
  timer = setTimeout(() => search(true), 300)
})

onMounted(() => search(true))
</script>

<template>
  <section class="hero">
    <h1>Übungen sammeln, teilen und spontan anpassen.</h1>
    <p>Entdecke Übungen anderer Trainerinnen und Trainer – oder sammle deine eigenen im Kabinenbuch.</p>
    <div class="hero-actions">
      <Button v-if="!auth.isLoggedIn" as="router-link" to="/registrieren" label="Kostenlos registrieren" icon="pi pi-user-plus" />
      <template v-else>
        <Button as="router-link" to="/planb" label="Plan B finden" icon="pi pi-bolt" class="planb-cta" />
        <Button as="router-link" to="/ordner" label="Meine Ordner" icon="pi pi-folder" variant="outlined" />
      </template>
    </div>
  </section>

  <section class="discover">
    <h2>Öffentliche Übungen</h2>

    <div class="filters" role="search">
      <span class="search">
        <i class="pi pi-search" aria-hidden="true" />
        <InputText v-model="filters.q" placeholder="Übung suchen …" aria-label="Übung suchen" fluid />
      </span>
      <Select v-model="filters.topic" :options="topicOptions" option-label="label" option-value="value" placeholder="Thema" show-clear aria-label="Thema" />
      <InputNumber v-model="filters.players" :min="1" :max="40" placeholder="Spieler" suffix=" Spieler" aria-label="Spielerzahl" />
      <Select v-model="filters.field" :options="fieldOptions" option-label="label" option-value="value" placeholder="Platz" show-clear aria-label="Verfügbarer Platz" />
      <Select v-model="filters.age" :options="ageOptions" option-label="label" option-value="value" placeholder="Altersklasse" show-clear aria-label="Altersklasse" />
      <Select v-model="filters.sort" :options="sortOptions" option-label="label" option-value="value" aria-label="Sortierung" />
      <Button v-if="hasFilters()" label="Zurücksetzen" icon="pi pi-filter-slash" variant="text" severity="secondary" @click="resetFilters" />
    </div>

    <Message v-if="error" severity="error">{{ error }}</Message>

    <div v-if="loading" class="grid">
      <Skeleton v-for="n in 6" :key="n" height="8rem" border-radius="12px" />
    </div>

    <template v-else-if="!error">
      <p class="count" data-test="count">
        {{ total }} {{ total === 1 ? 'Übung' : 'Übungen' }}
        <span v-if="filters.players"> für {{ filters.players }} Spieler (direkt oder per Variante)</span>
      </p>

      <div v-if="items.length === 0" class="empty" data-test="empty">
        <i class="pi pi-inbox" aria-hidden="true" />
        <p v-if="hasFilters()">Keine passenden Übungen. Versuch es mit weniger Filtern.</p>
        <p v-else>
          Noch keine öffentlichen Übungen.
          <RouterLink v-if="auth.isLoggedIn" to="/ordner">Veröffentliche deine erste!</RouterLink>
        </p>
      </div>

      <div v-else class="grid">
        <PublicExerciseCard v-for="ex in items" :key="ex.id" :exercise="ex" />
      </div>

      <div v-if="items.length < total" class="more">
        <Button label="Mehr laden" icon="pi pi-angle-down" variant="outlined" :loading="loadingMore" @click="loadMore" />
      </div>
    </template>
  </section>
</template>

<style scoped>
.hero {
  padding: 2rem 0 1rem;
}
.hero h1 {
  font-size: clamp(1.6rem, 4vw, 2.3rem);
  line-height: 1.2;
  margin: 0 0 0.6rem;
}
.hero p {
  color: var(--p-text-muted-color);
  margin: 0 0 1rem;
  max-width: 42rem;
}
.hero-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 1rem;
}
.planb-cta {
  background: #f59e0b;
  border-color: #f59e0b;
  color: #1c1917;
}
.discover h2 {
  font-size: 1.3rem;
  margin: 1.5rem 0 0.75rem;
}
.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
  margin-bottom: 1rem;
}
.filters > * {
  flex: 1 1 10rem;
}
.filters .search {
  position: relative;
  flex: 2 1 16rem;
}
.search i {
  position: absolute;
  left: 0.8rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--p-text-muted-color);
  z-index: 1;
}
.search :deep(input) {
  padding-left: 2.2rem;
}
.filters :deep(.p-inputnumber input) {
  width: 100%;
}
.count {
  margin: 0 0 0.75rem;
  color: var(--p-text-muted-color);
  font-size: 0.92rem;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(17rem, 1fr));
  gap: 1rem;
}
.empty {
  text-align: center;
  padding: 2.5rem 1rem;
  background: var(--p-surface-0);
  border: 1px dashed var(--p-surface-300);
  border-radius: 12px;
  color: var(--p-text-muted-color);
}
.empty i {
  font-size: 2rem;
  color: var(--p-primary-500);
}
.more {
  display: flex;
  justify-content: center;
  margin-top: 1.25rem;
}
</style>
