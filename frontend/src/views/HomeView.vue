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
import { discover, fetchStats, type CommunityStats, type DiscoverFilters, type PublicExercise } from '../api/discover'
import type { Topic } from '../api/library'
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

const steps = [
  { icon: 'pi-folder-open', title: 'Sammeln', text: 'Eigene Übungen in Ordnern ablegen – mit Spielfeldskizze, Material, Varianten und Video-Links.' },
  { icon: 'pi-share-alt', title: 'Teilen', text: 'Ordner oder einzelne Übungen veröffentlichen. Andere bewerten sie und übernehmen sie in ihre Ordner.' },
  { icon: 'pi-bolt', title: 'Plan B', text: 'Nur 9 statt 12 Spieler da? Plan B findet sofort passende Übungen und Varianten.' },
]

const filters = reactive<DiscoverFilters>({ q: '', topic: null, age: null, players: null, field: null, sort: 'neu' })
const items = ref<PublicExercise[]>([])
const total = ref(0)
const page = ref(0)
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')
const stats = ref<CommunityStats | null>(null)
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

function toggleTopic(topic: Topic | null) {
  filters.topic = filters.topic === topic ? null : topic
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

onMounted(async () => {
  search(true)
  try {
    stats.value = await fetchStats()
  } catch {
    // Kennzahlen sind nur Beiwerk – ohne sie bleibt die Startseite voll nutzbar
  }
})
</script>

<template>
  <section class="hero">
    <div class="hero-text">
      <p class="kicker">Für Fußballtrainerinnen und -trainer</p>
      <h1>Übungen sammeln<span class="lime">.</span><br>Teilen<span class="lime">.</span><br>Spontan anpassen<span class="lime">.</span></h1>
      <p class="lead">Dein digitales Kabinenbuch: eigene Übungen mit Spielfeldskizze, Varianten und Videos – und Plan B, wenn am Platz alles anders kommt.</p>
      <div class="hero-actions">
        <Button v-if="!auth.isLoggedIn" as="router-link" to="/registrieren" label="Kostenlos starten" icon="pi pi-arrow-right" icon-pos="right" size="large" />
        <template v-else>
          <Button as="router-link" to="/planb" label="Plan B finden" icon="pi pi-bolt" size="large" />
          <Button as="router-link" to="/ordner" label="Meine Ordner" icon="pi pi-folder" size="large" variant="outlined" class="ghost" />
        </template>
      </div>
      <dl v-if="stats" class="stats" data-test="stats">
        <div><dt>{{ stats.publicExercises }}</dt><dd>öffentliche Übungen</dd></div>
        <div><dt>{{ stats.coaches }}</dt><dd>Trainer teilen</dd></div>
        <div><dt>0 €</dt><dd>komplett kostenlos</dd></div>
      </dl>
    </div>

    <!-- Kleine Vorschau, wie Plan B funktioniert -->
    <div class="showcase" aria-hidden="true">
      <div class="sc-head"><i class="pi pi-bolt" /> Plan B</div>
      <p class="sc-question">Heute nur <strong>9</strong> statt 12 Spieler?</p>
      <div class="sc-chips"><span>9 Spieler</span><span>Passspiel</span><span>Viertelplatz</span></div>
      <div class="sc-result">
        <svg viewBox="0 0 150 100" class="sc-pitch">
          <rect width="150" height="100" fill="#47993f" />
          <rect v-for="i in 5" :key="i" :x="(i - 1) * 30" width="15" height="100" fill="#3f8f3a" />
          <rect x="5" y="5" width="140" height="90" fill="none" stroke="rgba(255,255,255,.8)" stroke-width="0.8" />
          <g stroke="#fff" stroke-width="1.6" stroke-linecap="round">
            <line x1="40" y1="76" x2="72" y2="28" />
            <line x1="76" y1="28" x2="108" y2="76" />
          </g>
          <line x1="104" y1="80" x2="44" y2="80" stroke="#fde047" stroke-width="1.6" stroke-dasharray="4 3" />
          <g fill="#2563eb" stroke="#fff" stroke-width="1"><circle cx="38" cy="78" r="6" /><circle cx="75" cy="25" r="6" /><circle cx="110" cy="78" r="6" /></g>
        </svg>
        <div>
          <strong>Passdreieck mit Abschluss</strong>
          <span class="sc-badge">Variante passt · 6–9 Spieler</span>
        </div>
      </div>
      <div class="sc-result dim">
        <div class="sc-pitch sc-mini" />
        <div>
          <strong>Rondo 5 gegen 2 + Joker</strong>
          <span class="sc-badge">passt direkt</span>
        </div>
      </div>
    </div>
  </section>

  <section v-if="!auth.isLoggedIn" class="steps">
    <article v-for="(s, i) in steps" :key="s.title" class="step">
      <span class="step-no">0{{ i + 1 }}</span>
      <i :class="['pi', s.icon]" aria-hidden="true" />
      <h3 class="display">{{ s.title }}</h3>
      <p>{{ s.text }}</p>
    </article>
  </section>
  <section v-else class="quick">
    <RouterLink to="/planb" class="quick-tile lime-tile"><i class="pi pi-bolt" aria-hidden="true" /><span><strong>Plan B</strong>Spontan passende Übung finden</span><i class="pi pi-arrow-right go" aria-hidden="true" /></RouterLink>
    <RouterLink to="/ordner" class="quick-tile"><i class="pi pi-folder" aria-hidden="true" /><span><strong>Meine Ordner</strong>Übungen ansehen und anlegen</span><i class="pi pi-arrow-right go" aria-hidden="true" /></RouterLink>
    <a href="#entdecken" class="quick-tile"><i class="pi pi-compass" aria-hidden="true" /><span><strong>Entdecken</strong>Übungen anderer Trainer</span><i class="pi pi-arrow-down go" aria-hidden="true" /></a>
  </section>

  <section id="entdecken" class="discover">
    <div class="discover-head">
      <h2 class="display section-title">Öffentliche Übungen</h2>
      <Select v-model="filters.sort" :options="sortOptions" option-label="label" option-value="value" aria-label="Sortierung" class="sort" />
    </div>

    <div class="topics" role="group" aria-label="Thema wählen">
      <button type="button" class="chip" :class="{ active: !filters.topic }" @click="toggleTopic(null)">Alle Themen</button>
      <button
        v-for="t in topicOptions"
        :key="t.value"
        type="button"
        class="chip"
        :class="{ active: filters.topic === t.value }"
        :aria-pressed="filters.topic === t.value"
        @click="toggleTopic(t.value as Topic)"
      >
        {{ t.label }}
      </button>
    </div>

    <div class="layout">
      <aside class="filters" role="search">
        <p class="filter-title">Filter</p>
        <span class="search">
          <i class="pi pi-search" aria-hidden="true" />
          <InputText v-model="filters.q" placeholder="Übung suchen …" aria-label="Übung suchen" fluid />
        </span>
        <label class="field-label">Spieler da
          <InputNumber v-model="filters.players" :min="1" :max="40" placeholder="z. B. 9" suffix=" Spieler" aria-label="Spielerzahl" fluid />
        </label>
        <label class="field-label">Verfügbarer Platz
          <Select v-model="filters.field" :options="fieldOptions" option-label="label" option-value="value" placeholder="Egal" show-clear aria-label="Verfügbarer Platz" fluid />
        </label>
        <label class="field-label">Altersklasse
          <Select v-model="filters.age" :options="ageOptions" option-label="label" option-value="value" placeholder="Alle" show-clear aria-label="Altersklasse" fluid />
        </label>
        <Button v-if="hasFilters()" label="Filter zurücksetzen" icon="pi pi-filter-slash" variant="text" severity="secondary" size="small" @click="resetFilters" />
      </aside>

      <div class="results">
        <Message v-if="error" severity="error">{{ error }}</Message>

        <div v-if="loading" class="grid">
          <Skeleton v-for="n in 6" :key="n" height="19rem" border-radius="16px" />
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
      </div>
    </div>
  </section>
</template>

<style scoped>
/* ---------- Hero ---------- */
.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(0, 1fr);
  align-items: center;
  gap: 2.5rem;
  margin-top: 1.25rem;
  padding: clamp(1.75rem, 4.5vw, 3.5rem);
  background:
    radial-gradient(circle at 85% 15%, rgb(198 244 50 / 0.16), transparent 45%),
    var(--kb-ink);
  border-radius: 28px;
  color: #fff;
  overflow: hidden;
}
.kicker {
  margin: 0 0 0.9rem;
  color: var(--kb-lime);
  font-weight: 700;
  font-size: 0.85rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
.hero h1 {
  margin: 0 0 1rem;
  font-size: clamp(2.6rem, 6vw, 5rem);
  color: #fff;
  line-height: 0.92;
}
.lime {
  color: var(--kb-lime);
}
.lead {
  max-width: 34rem;
  margin: 0 0 1.6rem;
  color: #d4d4d8;
  font-size: 1.08rem;
  line-height: 1.55;
}
.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}
.hero-actions :deep(.ghost) {
  color: #fff !important;
  border-color: rgb(255 255 255 / 0.35) !important;
}
.stats {
  display: flex;
  flex-wrap: wrap;
  gap: 2rem;
  margin: 2rem 0 0;
  padding-top: 1.4rem;
  border-top: 1px solid rgb(255 255 255 / 0.12);
}
.stats dt {
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 2.2rem;
  line-height: 1;
  color: var(--kb-lime);
}
.stats dd {
  margin: 0.2rem 0 0;
  font-size: 0.85rem;
  color: #a1a1aa;
}

/* Plan-B-Vorschau rechts im Hero */
.showcase {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  padding: 1.25rem;
  background: #161616;
  border: 1px solid rgb(255 255 255 / 0.1);
  border-radius: 22px;
  box-shadow: 0 30px 60px rgb(0 0 0 / 0.45);
  transform: rotate(1.5deg);
}
.sc-head {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  align-self: flex-start;
  padding: 0.25rem 0.7rem;
  border-radius: 999px;
  background: var(--kb-lime);
  color: var(--kb-ink);
  font-weight: 800;
  font-size: 0.8rem;
}
.sc-question {
  margin: 0;
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 700;
  font-size: 1.6rem;
  text-transform: uppercase;
  line-height: 1.05;
}
.sc-question strong {
  color: var(--kb-lime);
}
.sc-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
}
.sc-chips span {
  padding: 0.25rem 0.65rem;
  border-radius: 999px;
  border: 1px solid rgb(255 255 255 / 0.2);
  font-size: 0.8rem;
  color: #e4e4e7;
}
.sc-result {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  padding: 0.6rem;
  border-radius: 14px;
  background: #fff;
  color: var(--kb-ink);
}
.sc-result.dim {
  opacity: 0.55;
}
.sc-result strong {
  display: block;
  font-size: 0.95rem;
}
.sc-pitch {
  width: 6.5rem;
  flex-shrink: 0;
  border-radius: 8px;
}
.sc-mini {
  aspect-ratio: 3 / 2;
  background: repeating-linear-gradient(90deg, #47993f 0 14px, #3f8f3a 14px 28px);
}
.sc-badge {
  display: inline-block;
  margin-top: 0.3rem;
  padding: 0.1rem 0.5rem;
  border-radius: 999px;
  /* die Vorschau-Karte ist immer weiß – daher feste Farben statt Theme-Variablen */
  background: #f2fcd2;
  color: #557008;
  font-size: 0.75rem;
  font-weight: 700;
}

/* ---------- So funktioniert's / Schnellzugriff ---------- */
.steps,
.quick {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}
.step {
  position: relative;
  padding: 1.5rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
}
.step-no {
  position: absolute;
  right: 1.25rem;
  top: 1rem;
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 2.6rem;
  color: var(--kb-step-number);
}
.step > i {
  display: grid;
  place-items: center;
  width: 2.75rem;
  height: 2.75rem;
  border-radius: 12px;
  background: var(--kb-ink);
  color: var(--kb-lime);
  font-size: 1.15rem;
}
.step h3 {
  margin: 1rem 0 0.4rem;
  font-size: 1.6rem;
}
.step p {
  margin: 0;
  color: var(--kb-text-soft);
  line-height: 1.5;
}
.quick-tile {
  display: flex;
  align-items: center;
  gap: 0.9rem;
  padding: 1.1rem 1.25rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 18px;
  color: var(--kb-heading);
  text-decoration: none;
  transition: border-color 0.15s, transform 0.15s;
}
.quick-tile:hover {
  border-color: var(--kb-heading);
  transform: translateY(-2px);
}
.quick-tile > i:first-child {
  display: grid;
  place-items: center;
  width: 2.6rem;
  height: 2.6rem;
  border-radius: 12px;
  background: var(--kb-ink);
  color: var(--kb-lime);
}
.quick-tile span {
  display: flex;
  flex-direction: column;
  font-size: 0.85rem;
  color: var(--kb-text-soft);
}
.quick-tile strong {
  font-size: 1rem;
  color: var(--kb-heading);
}
.lime-tile strong {
  color: var(--kb-ink);
}
.quick-tile .go {
  margin-left: auto;
  color: #a1a1aa;
}
.lime-tile {
  background: var(--kb-lime);
  border-color: var(--kb-lime);
}
.lime-tile span {
  color: #3f520a;
}

/* ---------- Entdecken ---------- */
.discover-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin: 2.75rem 0 1rem;
}
.section-title {
  margin: 0;
  font-size: clamp(2rem, 4vw, 2.75rem);
}
.sort {
  min-width: 13rem;
}
.topics {
  display: flex;
  gap: 0.45rem;
  margin-bottom: 1.25rem;
  overflow-x: auto;
  padding-bottom: 0.25rem;
  scrollbar-width: thin;
}
.chip {
  flex-shrink: 0;
  padding: 0.45rem 0.95rem;
  border-radius: 999px;
  border: 1px solid var(--kb-border);
  background: var(--kb-card);
  color: var(--kb-text-soft);
  font: inherit;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.15s, border-color 0.15s;
}
.chip:hover {
  border-color: var(--kb-heading);
}
.chip.active {
  background: var(--kb-ink);
  border-color: var(--kb-ink);
  color: var(--kb-lime);
}
.layout {
  display: grid;
  grid-template-columns: 15.5rem minmax(0, 1fr);
  gap: 1.5rem;
  align-items: start;
}
.filters {
  position: sticky;
  top: 4.75rem;
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
  padding: 1.25rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
}
.filter-title {
  margin: 0;
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 1.3rem;
  text-transform: uppercase;
}
.field-label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-size: 0.82rem;
  font-weight: 600;
  color: var(--kb-text-soft);
}
.search {
  position: relative;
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
.count {
  margin: 0 0 0.75rem;
  color: var(--p-text-muted-color);
  font-size: 0.92rem;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(16rem, 1fr));
  gap: 1.1rem;
}
.empty {
  text-align: center;
  padding: 3rem 1rem;
  background: var(--kb-card);
  border: 1px dashed var(--kb-border);
  border-radius: 20px;
  color: var(--p-text-muted-color);
}
.empty i {
  font-size: 2rem;
  color: var(--kb-heading);
}
.more {
  display: flex;
  justify-content: center;
  margin-top: 1.5rem;
}

/* ---------- Tablet & Handy ---------- */
@media (max-width: 960px) {
  .hero {
    grid-template-columns: 1fr;
  }
  .showcase {
    transform: none;
    max-width: 30rem;
  }
  .layout {
    grid-template-columns: 1fr;
  }
  .filters {
    position: static;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(12rem, 1fr));
    align-items: end;
  }
  .filter-title {
    display: none;
  }
}
@media (max-width: 720px) {
  .showcase {
    display: none;
  }
  .steps,
  .quick {
    grid-template-columns: 1fr;
  }
  .stats {
    gap: 1.25rem;
  }
  .stats dt {
    font-size: 1.8rem;
  }
  .discover-head {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>

<style>
/* Dunkelmodus der Startseite (nicht „scoped“, weil die Klasse am <html>-Element hängt) */
.kb-dark .hero {
  border: 1px solid #2c2c31;
}
.kb-dark .discover .chip.active {
  border-color: var(--kb-lime);
}
.kb-dark .steps .step > i,
.kb-dark .quick .quick-tile:not(.lime-tile) > i:first-child {
  background: rgb(198 244 50 / 0.12);
}
</style>
