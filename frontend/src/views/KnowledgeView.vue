<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import TrainingDialogForm from '../components/TrainingDialogForm.vue'
import PhilosophySectionForm from '../components/PhilosophySectionForm.vue'
import {
  deleteSection, dialogDate, listDialogs, listPhilosophy, type PhilosophySection, type TrainingDialog,
} from '../api/knowledge'
import type { Topic } from '../api/library'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'
import { TOPIC_LABELS } from '../utils/labels'

/** Bereich „DFB-Wissen“: Trainingsdialoge und Spielphilosophie – für alle lesbar, von Admins pflegbar. */
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()

type Tab = 'dialoge' | 'philosophie'
const tab = computed<Tab>(() => (route.query.tab === 'philosophie' ? 'philosophie' : 'dialoge'))
function setTab(t: Tab) {
  router.replace({ query: t === 'dialoge' ? {} : { tab: t } })
}

const isAdmin = computed(() => Boolean(auth.user?.admin))

// ---------- Trainingsdialoge ----------
const allDialogs = ref<TrainingDialog[]>([])
const query = ref('')
const topic = ref<Topic | null>(null)
const loadingDialogs = ref(true)
const dialogError = ref('')
const showDialogForm = ref(false)

/** Themen-Chips nur für Themen, die tatsächlich vorkommen */
const topicChips = computed(() => {
  const used = new Set(allDialogs.value.map((d) => d.topic).filter(Boolean) as Topic[])
  return [...used].map((t) => ({ value: t, label: TOPIC_LABELS[t] }))
})
const dialogs = ref<TrainingDialog[]>([])
const nextNumber = computed(() => Math.max(0, ...allDialogs.value.map((d) => d.number)) + 1)

async function loadDialogs() {
  loadingDialogs.value = true
  dialogError.value = ''
  try {
    const [all, filtered] = await Promise.all([
      allDialogs.value.length ? Promise.resolve(allDialogs.value) : listDialogs(),
      query.value.trim() || topic.value ? listDialogs(query.value, topic.value) : null,
    ])
    allDialogs.value = all
    dialogs.value = filtered ?? all
  } catch (e) {
    dialogError.value = errorMessage(e, 'Trainingsdialoge konnten nicht geladen werden.')
  } finally {
    loadingDialogs.value = false
  }
}

let timer: ReturnType<typeof setTimeout> | undefined
watch([query, topic], () => {
  clearTimeout(timer)
  timer = setTimeout(loadDialogs, 250)
})

function onDialogSaved(d: TrainingDialog) {
  toast.add({ severity: 'success', summary: 'Trainingsdialog gespeichert', life: 2500 })
  router.push(`/wissen/dialoge/${d.id}`)
}

// ---------- Spielphilosophie ----------
const sections = ref<PhilosophySection[]>([])
const loadingSections = ref(true)
const sectionError = ref('')
const editSection = ref<PhilosophySection | null>(null)
const showSectionForm = ref(false)
const nextPosition = computed(() => Math.max(0, ...sections.value.map((s) => s.position)) + 10)

async function loadSections() {
  loadingSections.value = true
  sectionError.value = ''
  try {
    sections.value = await listPhilosophy()
  } catch (e) {
    sectionError.value = errorMessage(e, 'Spielphilosophie konnte nicht geladen werden.')
  } finally {
    loadingSections.value = false
  }
}

function openSection(s: PhilosophySection | null) {
  editSection.value = s
  showSectionForm.value = true
}

function removeSection(s: PhilosophySection) {
  confirm.require({
    header: 'Abschnitt löschen?',
    message: `„${s.title}“ wird für alle Nutzer entfernt.`,
    acceptProps: { label: 'Löschen', severity: 'danger' },
    rejectProps: { label: 'Abbrechen', severity: 'secondary', variant: 'text' },
    accept: async () => {
      try {
        await deleteSection(s.id)
        await loadSections()
      } catch (e) {
        toast.add({ severity: 'error', summary: errorMessage(e), life: 4000 })
      }
    },
  })
}

onMounted(() => {
  loadDialogs()
  loadSections()
})
</script>

<template>
  <section class="intro">
    <p class="kicker"><i class="pi pi-book" aria-hidden="true" /> DFB-Wissen</p>
    <h1>Trainingsdialoge &amp; Spielphilosophie</h1>
    <p class="lead">
      Die DFB-Trainingsdialoge und die Trainingsphilosophie Deutschland auf einen Blick – in eigenen Worten zusammengefasst,
      jeweils mit Link zur offiziellen Quelle. Ordne deine Übungen einem Trainingsdialog zu, damit andere Trainer sie dort finden.
    </p>
    <div class="tabs" role="tablist">
      <button type="button" role="tab" class="tab" :class="{ active: tab === 'dialoge' }" :aria-selected="tab === 'dialoge'" data-test="tab-dialoge" @click="setTab('dialoge')">
        <i class="pi pi-calendar" aria-hidden="true" /> Trainingsdialoge
      </button>
      <button type="button" role="tab" class="tab" :class="{ active: tab === 'philosophie' }" :aria-selected="tab === 'philosophie'" data-test="tab-philosophie" @click="setTab('philosophie')">
        <i class="pi pi-compass" aria-hidden="true" /> Spielphilosophie
      </button>
    </div>
  </section>

  <!-- Trainingsdialoge -->
  <section v-if="tab === 'dialoge'" class="panel-area">
    <div class="toolbar">
      <span class="search">
        <i class="pi pi-search" aria-hidden="true" />
        <InputText v-model="query" placeholder="Thema, Stichwort oder Nummer …" aria-label="Trainingsdialoge durchsuchen" data-test="td-search" fluid />
      </span>
      <Button v-if="isAdmin" label="Neuer Trainingsdialog" icon="pi pi-plus" data-test="td-new" @click="showDialogForm = true" />
    </div>
    <div v-if="topicChips.length" class="chips" role="group" aria-label="Nach Thema filtern">
      <button type="button" class="chip" :class="{ active: !topic }" @click="topic = null">Alle</button>
      <button v-for="c in topicChips" :key="c.value" type="button" class="chip" :class="{ active: topic === c.value }" @click="topic = topic === c.value ? null : c.value">
        {{ c.label }}
      </button>
    </div>

    <Message v-if="dialogError" severity="error">{{ dialogError }}</Message>
    <div v-else-if="loadingDialogs && !dialogs.length" class="dialog-grid">
      <Skeleton v-for="n in 4" :key="n" height="15rem" border-radius="20px" />
    </div>
    <p v-else-if="!dialogs.length" class="empty" data-test="td-empty">Kein Trainingsdialog passt zu deiner Suche.</p>
    <div v-else class="dialog-grid">
      <RouterLink v-for="d in dialogs" :key="d.id" :to="`/wissen/dialoge/${d.id}`" class="dialog-card" data-test="td-card">
        <div class="no"><span>TD</span>{{ d.number }}</div>
        <div class="card-body">
          <p class="date"><i class="pi pi-calendar" aria-hidden="true" /> {{ dialogDate(d) }}</p>
          <h2>{{ d.title }}</h2>
          <p class="summary">{{ d.summary }}</p>
          <div class="meta">
            <span v-if="d.topic" class="tag">{{ TOPIC_LABELS[d.topic] }}</span>
            <span class="count"><i class="pi pi-clone" aria-hidden="true" /> {{ d.exerciseCount }} {{ d.exerciseCount === 1 ? 'Übung' : 'Übungen' }} von Trainern</span>
          </div>
        </div>
      </RouterLink>
    </div>
  </section>

  <!-- Spielphilosophie -->
  <section v-else class="panel-area">
    <div class="toolbar">
      <p class="source-note">
        <i class="pi pi-info-circle" aria-hidden="true" />
        Zusammenfassung der „Trainingsphilosophie Deutschland“ des DFB. Maßgeblich sind die verlinkten Originalquellen.
      </p>
      <Button v-if="isAdmin" label="Neuer Abschnitt" icon="pi pi-plus" @click="openSection(null)" />
    </div>
    <Message v-if="sectionError" severity="error">{{ sectionError }}</Message>
    <Skeleton v-else-if="loadingSections" height="20rem" border-radius="20px" />
    <div v-else class="sections">
      <article v-for="(s, i) in sections" :key="s.id" class="section" data-test="philosophy-section">
        <span class="section-no" aria-hidden="true">{{ String(i + 1).padStart(2, '0') }}</span>
        <div>
          <h2 class="display">{{ s.title }}</h2>
          <p class="body">{{ s.body }}</p>
          <div class="section-foot">
            <a v-if="s.sourceUrl" :href="s.sourceUrl" target="_blank" rel="noopener noreferrer" class="source">
              <i class="pi pi-external-link" aria-hidden="true" /> Quelle
            </a>
            <template v-if="isAdmin">
              <Button label="Bearbeiten" icon="pi pi-pencil" size="small" variant="text" severity="secondary" @click="openSection(s)" />
              <Button label="Löschen" icon="pi pi-trash" size="small" variant="text" severity="danger" @click="removeSection(s)" />
            </template>
          </div>
        </div>
      </article>
    </div>
  </section>

  <TrainingDialogForm v-model:visible="showDialogForm" :next-number="nextNumber" @saved="onDialogSaved" />
  <PhilosophySectionForm v-model:visible="showSectionForm" :section="editSection" :next-position="nextPosition" @saved="loadSections" />
</template>

<style scoped>
.intro {
  margin-top: 1.25rem;
  padding: clamp(1.5rem, 4vw, 2.75rem) clamp(1.5rem, 4vw, 2.75rem) 0;
  background: radial-gradient(circle at 88% 0%, rgb(198 244 50 / 0.16), transparent 45%), var(--kb-ink);
  border-radius: 28px;
  color: #fff;
}
.kicker {
  margin: 0 0 0.6rem;
  color: var(--kb-lime);
  font-weight: 700;
  font-size: 0.85rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
h1 {
  margin: 0;
  color: #fff;
  font-size: clamp(2.2rem, 5.5vw, 3.6rem);
}
.lead {
  max-width: 46rem;
  margin: 1rem 0 1.5rem;
  color: #d4d4d8;
  line-height: 1.55;
}
.tabs {
  display: flex;
  gap: 0.25rem;
}
.tab {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.85rem 1.2rem;
  border: 0;
  border-radius: 14px 14px 0 0;
  background: transparent;
  color: #a1a1aa;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}
.tab:hover {
  color: #fff;
}
.tab.active {
  background: var(--kb-surface);
  color: var(--kb-heading);
}
.panel-area {
  padding-top: 1.5rem;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  margin-bottom: 1rem;
}
.search {
  position: relative;
  flex: 1 1 18rem;
  max-width: 32rem;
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
.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 0.45rem;
  margin-bottom: 1.25rem;
}
.chip {
  padding: 0.4rem 0.9rem;
  border-radius: 999px;
  border: 1px solid var(--kb-border);
  background: var(--kb-card);
  color: var(--kb-text-soft);
  font: inherit;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
}
.chip.active {
  background: var(--kb-ink);
  border-color: var(--kb-ink);
  color: var(--kb-lime);
}
.dialog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(22rem, 1fr));
  gap: 1rem;
}
.dialog-card {
  display: flex;
  gap: 1.1rem;
  padding: 1.25rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
  color: inherit;
  text-decoration: none;
  transition: transform 0.15s, border-color 0.15s, box-shadow 0.15s;
}
.dialog-card:hover {
  transform: translateY(-3px);
  border-color: var(--kb-heading);
  box-shadow: 0 10px 24px rgb(0 0 0 / 0.08);
}
.no {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 4.6rem;
  height: 4.6rem;
  border-radius: 16px;
  background: var(--kb-ink);
  color: var(--kb-lime);
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 2.1rem;
  line-height: 0.9;
}
.no span {
  font-size: 0.8rem;
  letter-spacing: 0.08em;
  color: #a1a1aa;
}
.card-body {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
  min-width: 0;
}
.date {
  margin: 0;
  font-size: 0.82rem;
  color: var(--kb-text-faint);
}
.dialog-card h2 {
  margin: 0;
  font-size: 1.15rem;
  line-height: 1.3;
}
.summary {
  margin: 0;
  color: var(--kb-text-soft);
  font-size: 0.9rem;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.5rem 0.9rem;
  margin-top: auto;
  padding-top: 0.3rem;
  font-size: 0.82rem;
  color: var(--kb-text-soft);
}
.tag {
  padding: 0.15rem 0.6rem;
  border-radius: 999px;
  background: var(--kb-lime-soft);
  color: var(--kb-accent-text);
  font-weight: 700;
}
.empty {
  padding: 2.5rem 1rem;
  text-align: center;
  background: var(--kb-card);
  border: 1px dashed var(--kb-border);
  border-radius: 20px;
  color: var(--kb-text-soft);
}
.source-note {
  display: flex;
  gap: 0.5rem;
  margin: 0;
  color: var(--kb-text-soft);
  font-size: 0.9rem;
}
.sections {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(24rem, 1fr));
  gap: 1rem;
}
.section {
  display: flex;
  gap: 1rem;
  padding: 1.4rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
}
.section-no {
  flex-shrink: 0;
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 2.4rem;
  line-height: 1;
  color: var(--kb-accent-text);
}
.section h2 {
  margin: 0 0 0.5rem;
  font-size: 1.45rem;
}
.body {
  margin: 0;
  color: var(--kb-text);
  line-height: 1.6;
  white-space: pre-line;
}
.section-foot {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.25rem 0.75rem;
  margin-top: 0.8rem;
}
.source {
  font-size: 0.88rem;
  font-weight: 600;
  text-decoration: none;
}
@media (max-width: 640px) {
  .dialog-grid,
  .sections {
    grid-template-columns: 1fr;
  }
  .intro {
    padding-left: 1.1rem;
    padding-right: 1.1rem;
  }
  .tab {
    padding: 0.7rem 0.7rem;
    font-size: 0.88rem;
  }
  .tab i {
    display: none;
  }
  .dialog-card {
    gap: 0.85rem;
    padding: 1rem;
  }
  .no {
    width: 3.6rem;
    height: 3.6rem;
    font-size: 1.7rem;
  }
}
</style>

<style>
.kb-dark .chips .chip.active {
  border-color: var(--kb-lime);
}
</style>
