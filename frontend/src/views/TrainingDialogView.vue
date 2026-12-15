<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import PublicExerciseCard from '../components/PublicExerciseCard.vue'
import TrainingDialogForm from '../components/TrainingDialogForm.vue'
import { deleteDialog, dialogDate, getDialog, type TrainingDialogDetail } from '../api/knowledge'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'
import { TOPIC_LABELS } from '../utils/labels'

/** Detailseite eines DFB-Trainingsdialogs mit den Übungen, die Trainer ihm zugeordnet haben. */
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()

const detail = ref<TrainingDialogDetail | null>(null)
const loading = ref(true)
const error = ref('')
const showForm = ref(false)
const isAdmin = computed(() => Boolean(auth.user?.admin))

async function load(id: number) {
  loading.value = true
  error.value = ''
  try {
    detail.value = await getDialog(id)
  } catch (e) {
    detail.value = null
    error.value = errorMessage(e, 'Trainingsdialog nicht gefunden.')
  } finally {
    loading.value = false
  }
}

watch(() => Number(route.params.id), (id) => load(id), { immediate: true })

function remove() {
  const d = detail.value?.dialog
  if (!d) return
  confirm.require({
    header: 'Trainingsdialog löschen?',
    message: `„${d.title}“ wird entfernt. Zugeordnete Übungen bleiben erhalten, verlieren aber die Zuordnung.`,
    acceptProps: { label: 'Löschen', severity: 'danger' },
    rejectProps: { label: 'Abbrechen', severity: 'secondary', variant: 'text' },
    accept: async () => {
      try {
        await deleteDialog(d.id)
        toast.add({ severity: 'success', summary: 'Trainingsdialog gelöscht', life: 2500 })
        router.push('/wissen')
      } catch (e) {
        toast.add({ severity: 'error', summary: errorMessage(e), life: 4000 })
      }
    },
  })
}
</script>

<template>
  <RouterLink to="/wissen" class="back"><i class="pi pi-arrow-left" aria-hidden="true" /> Alle Trainingsdialoge</RouterLink>

  <Message v-if="error" severity="error">{{ error }}</Message>
  <Skeleton v-else-if="loading" height="18rem" border-radius="24px" />

  <template v-else-if="detail">
    <header class="head" data-test="td-detail">
      <div class="no"><span>Trainingsdialog</span>{{ detail.dialog.number }}</div>
      <div class="head-text">
        <p class="date">
          <i class="pi pi-calendar" aria-hidden="true" /> {{ dialogDate(detail.dialog) }}{{ detail.dialog.audience ? ` · ${detail.dialog.audience}` : '' }}
        </p>
        <h1>{{ detail.dialog.title }}</h1>
        <span v-if="detail.dialog.topic" class="tag">{{ TOPIC_LABELS[detail.dialog.topic] }}</span>
      </div>
    </header>

    <div class="content">
      <section class="panel">
        <h2 class="display">Worum geht's?</h2>
        <p class="summary">{{ detail.dialog.summary }}</p>
        <template v-if="detail.dialog.keyPoints.length">
          <h3>Kernideen</h3>
          <ul class="points">
            <li v-for="p in detail.dialog.keyPoints" :key="p"><i class="pi pi-check" aria-hidden="true" /> {{ p }}</li>
          </ul>
        </template>
      </section>

      <aside class="side">
        <a v-if="detail.dialog.sourceUrl" :href="detail.dialog.sourceUrl" target="_blank" rel="noopener noreferrer" class="source-btn" data-test="td-source">
          <i class="pi pi-external-link" aria-hidden="true" />
          <span><strong>Offizielle Quelle öffnen</strong>Broschüre bzw. Bericht des DFB oder Landesverbands</span>
        </a>
        <p class="disclaimer">
          Eigene Zusammenfassung von Kabinenbuch – kein offizielles Angebot des DFB. Maßgeblich ist immer die verlinkte Quelle.
        </p>
        <div v-if="isAdmin" class="admin">
          <Button label="Bearbeiten" icon="pi pi-pencil" variant="outlined" size="small" data-test="td-edit" @click="showForm = true" />
          <Button label="Löschen" icon="pi pi-trash" severity="danger" variant="text" size="small" @click="remove" />
        </div>
      </aside>
    </div>

    <div class="ex-head">
      <h2 class="display">Übungen von Trainern zu diesem Dialog</h2>
      <p class="hint">
        Eigene Übung passt dazu? Im Übungsformular unter „Passt zu DFB-Trainingsdialog“ auswählen und die Übung veröffentlichen.
        <RouterLink v-if="auth.isLoggedIn" to="/ordner">Zu meinen Ordnern</RouterLink>
      </p>
    </div>
    <p v-if="detail.exercises.length === 0" class="empty" data-test="td-no-exercises">
      <i class="pi pi-inbox" aria-hidden="true" /> Noch keine öffentlichen Übungen zugeordnet – sei der Erste!
    </p>
    <div v-else class="grid">
      <PublicExerciseCard v-for="ex in detail.exercises" :key="ex.id" :exercise="ex" />
    </div>

    <TrainingDialogForm v-model:visible="showForm" :dialog="detail.dialog" @saved="load(detail.dialog.id)" />
  </template>
</template>

<style scoped>
.back {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  margin: 1.25rem 0 0.9rem;
  text-decoration: none;
  font-weight: 600;
}
.head {
  display: flex;
  align-items: center;
  gap: 1.75rem;
  padding: clamp(1.5rem, 4vw, 2.5rem);
  background: radial-gradient(circle at 88% 0%, rgb(198 244 50 / 0.16), transparent 45%), var(--kb-ink);
  border-radius: 28px;
  color: #fff;
}
.no {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 8rem;
  height: 8rem;
  border-radius: 24px;
  background: var(--kb-lime);
  color: var(--kb-ink);
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 4.2rem;
  line-height: 0.85;
}
.no span {
  margin-bottom: 0.35rem;
  font-size: 0.72rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
}
.date {
  margin: 0 0 0.5rem;
  color: #a1a1aa;
  font-size: 0.9rem;
}
h1 {
  margin: 0 0 0.75rem;
  color: #fff;
  font-size: clamp(2rem, 4.5vw, 3.2rem);
}
.tag {
  display: inline-block;
  padding: 0.2rem 0.7rem;
  border-radius: 999px;
  background: rgb(198 244 50 / 0.15);
  color: var(--kb-lime);
  font-weight: 700;
  font-size: 0.82rem;
}
.content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 20rem;
  gap: 1.25rem;
  margin-top: 1.25rem;
  align-items: start;
}
.panel {
  padding: clamp(1.25rem, 3vw, 1.75rem);
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 20px;
}
.panel h2 {
  margin: 0 0 0.6rem;
  font-size: 1.6rem;
}
.summary {
  margin: 0;
  line-height: 1.65;
  font-size: 1.02rem;
}
h3 {
  margin: 1.4rem 0 0.6rem;
  font-size: 1rem;
}
.points {
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  margin: 0;
  padding: 0;
  list-style: none;
}
.points li {
  display: flex;
  gap: 0.6rem;
  line-height: 1.5;
}
.points i {
  flex-shrink: 0;
  display: grid;
  place-items: center;
  width: 1.4rem;
  height: 1.4rem;
  margin-top: 0.05rem;
  border-radius: 999px;
  background: var(--kb-lime);
  color: var(--kb-ink);
  font-size: 0.7rem;
}
.side {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}
.source-btn {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  padding: 1rem 1.1rem;
  border-radius: 18px;
  background: var(--kb-lime);
  color: var(--kb-ink);
  text-decoration: none;
  font-size: 0.82rem;
  transition: transform 0.15s;
}
.source-btn:hover {
  transform: translateY(-2px);
}
.source-btn i {
  font-size: 1.2rem;
}
.source-btn span {
  display: flex;
  flex-direction: column;
}
.source-btn strong {
  font-size: 1rem;
}
.disclaimer {
  margin: 0;
  padding: 0 0.25rem;
  font-size: 0.82rem;
  line-height: 1.5;
  color: var(--kb-text-faint);
}
.admin {
  display: flex;
  gap: 0.5rem;
}
.ex-head {
  margin: 2.5rem 0 1rem;
}
.ex-head h2 {
  margin: 0;
  font-size: clamp(1.6rem, 3.5vw, 2.2rem);
}
.hint {
  margin: 0.4rem 0 0;
  color: var(--kb-text-soft);
  font-size: 0.9rem;
}
.empty {
  padding: 2rem 1rem;
  text-align: center;
  background: var(--kb-card);
  border: 1px dashed var(--kb-border);
  border-radius: 20px;
  color: var(--kb-text-soft);
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(16rem, 1fr));
  gap: 1.1rem;
}
@media (max-width: 860px) {
  .content {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 560px) {
  .head {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  .no {
    width: 5.5rem;
    height: 5.5rem;
    font-size: 3rem;
  }
}
</style>
