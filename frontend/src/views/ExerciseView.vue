<script setup lang="ts">
import { ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import Button from 'primevue/button'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import ExerciseFacts from '../components/ExerciseFacts.vue'
import MediaLinks from '../components/MediaLinks.vue'
import DrillEditor from '../components/DrillEditor.vue'
import VisibilitySwitch from '../components/VisibilitySwitch.vue'
import RatingButtons from '../components/RatingButtons.vue'
import CopyDialog from '../components/CopyDialog.vue'
import UserAvatar from '../components/UserAvatar.vue'
import { useAuthStore } from '../stores/auth'
import { deleteExercise, getExercise, setExerciseVisibility, type Exercise, type Visibility } from '../api/library'
import { errorMessage } from '../api/errors'
import { FIELD_SIZE_LABELS, MATERIAL_LABELS, playersLabel } from '../utils/labels'

const route = useRoute()
const router = useRouter()
const confirm = useConfirm()
const toast = useToast()

const auth = useAuthStore()
const copyVisible = ref(false)

const exercise = ref<Exercise | null>(null)
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    exercise.value = await getExercise(Number(route.params.id))
  } catch (e) {
    exercise.value = null
    error.value = errorMessage(e, 'Übung konnte nicht geladen werden.')
  } finally {
    loading.value = false
  }
}

// Neu laden, wenn sich die ID in der Adresse ändert (z. B. nach dem Übernehmen)
watch(() => route.params.id, load, { immediate: true })

async function changeVisibility(next: Visibility) {
  if (!exercise.value) return
  try {
    exercise.value = await setExerciseVisibility(exercise.value.id, next)
    toast.add({
      severity: 'success',
      summary: next === 'PUBLIC' ? 'Übung ist jetzt öffentlich' : 'Übung ist jetzt privat',
      detail: next === 'PUBLIC' ? 'Sie erscheint auf der Startseite.' : undefined,
      life: 3000,
    })
  } catch (e) {
    toast.add({ severity: 'error', summary: 'Ändern fehlgeschlagen', detail: errorMessage(e), life: 4000 })
    throw e
  }
}

function askDelete() {
  const ex = exercise.value
  if (!ex) return
  confirm.require({
    header: 'Übung löschen?',
    message: `„${ex.title}“ wird endgültig gelöscht.`,
    icon: 'pi pi-exclamation-triangle',
    rejectProps: { label: 'Abbrechen', severity: 'secondary', variant: 'text' },
    acceptProps: { label: 'Löschen', severity: 'danger' },
    accept: async () => {
      try {
        await deleteExercise(ex.id)
        toast.add({ severity: 'info', summary: 'Übung gelöscht', life: 2500 })
        await router.push(`/ordner/${ex.folderId}`)
      } catch (e) {
        toast.add({ severity: 'error', summary: 'Löschen fehlgeschlagen', detail: errorMessage(e), life: 4000 })
      }
    },
  })
}
</script>

<template>
  <section class="page">
    <Message v-if="error" severity="error" class="mt">{{ error }}</Message>

    <template v-if="loading">
      <Skeleton width="60%" height="2rem" class="mt" />
      <Skeleton height="10rem" class="mt" border-radius="12px" />
    </template>

    <template v-else-if="exercise">
      <RouterLink v-if="exercise.own" :to="`/ordner/${exercise.folderId}`" class="back">
        <i class="pi pi-arrow-left" aria-hidden="true" /> {{ exercise.folderName }}
      </RouterLink>
      <RouterLink v-else to="/" class="back">
        <i class="pi pi-arrow-left" aria-hidden="true" /> Alle öffentlichen Übungen
      </RouterLink>

      <header class="page-header">
        <div>
          <h1>{{ exercise.title }}</h1>
          <ExerciseFacts v-bind="exercise" />
          <component
            :is="exercise.ownerId ? RouterLink : 'p'"
            v-if="!exercise.own"
            :to="exercise.ownerId ? `/trainer/${exercise.ownerId}` : undefined"
            class="owner"
            data-test="owner-link"
          >
            <UserAvatar :name="exercise.ownerName" :url="exercise.ownerAvatarUrl" :size="30" />
            <span>von <strong>{{ exercise.ownerName }}</strong></span>
          </component>
          <RouterLink
            v-if="exercise.trainingDialog"
            :to="`/wissen/dialoge/${exercise.trainingDialog.id}`"
            class="td-chip"
            data-test="td-chip"
          >
            <i class="pi pi-book" aria-hidden="true" />
            DFB-Trainingsdialog {{ exercise.trainingDialog.number }}: {{ exercise.trainingDialog.title }}
          </RouterLink>
          <p v-if="exercise.basedOnId" class="based-on">
            <i class="pi pi-copy" aria-hidden="true" />
            Basiert auf
            <RouterLink :to="`/uebungen/${exercise.basedOnId}`">„{{ exercise.basedOnTitle }}“</RouterLink>
            von {{ exercise.basedOnOwnerName }}
          </p>
        </div>
        <div v-if="exercise.own" class="header-actions">
          <VisibilitySwitch :visibility="exercise.visibility" label="Übung veröffentlichen" :change="changeVisibility" />
          <Button as="router-link" :to="`/uebungen/${exercise.id}/bearbeiten`" label="Bearbeiten" icon="pi pi-pencil" severity="secondary" />
          <Button icon="pi pi-trash" severity="danger" variant="outlined" aria-label="Übung löschen" @click="askDelete" />
        </div>
      </header>

      <div v-if="!exercise.own" class="community" data-test="community">
        <template v-if="auth.isLoggedIn">
          <RatingButtons
            :key="exercise.id"
            :exercise-id="exercise.id"
            :like-count="exercise.likeCount"
            :dislike-count="exercise.dislikeCount"
            :my-rating="exercise.myRating"
          />
          <Button label="In meinen Ordner übernehmen" icon="pi pi-copy" data-test="copy" @click="copyVisible = true" />
        </template>
        <template v-else>
          <span class="stats"><i class="pi pi-thumbs-up" aria-hidden="true" /> {{ exercise.likeCount }}</span>
          <Button
            as="router-link"
            :to="{ path: '/anmelden', query: { redirect: route.fullPath } }"
            label="Anmelden zum Bewerten und Übernehmen"
            icon="pi pi-sign-in"
            variant="outlined"
          />
        </template>
        <span v-if="exercise.copyCount" class="stats">{{ exercise.copyCount }}× übernommen</span>
      </div>
      <p v-else-if="exercise.visibility === 'PUBLIC' || exercise.likeCount || exercise.copyCount" class="stats own-stats">
        <i class="pi pi-thumbs-up" aria-hidden="true" /> {{ exercise.likeCount }}
        · <i class="pi pi-thumbs-down" aria-hidden="true" /> {{ exercise.dislikeCount }}
        · {{ exercise.copyCount }}× übernommen
      </p>

      <CopyDialog v-if="!exercise.own && auth.isLoggedIn" v-model:visible="copyVisible" :exercise-id="exercise.id" :title="exercise.title" />

      <div class="content-grid">
        <div class="main">
          <article v-if="exercise.diagram" class="panel" data-test="diagram">
            <h2>Spielfeldskizze</h2>
            <DrillEditor :model-value="exercise.diagram" :field-size="exercise.fieldSize" readonly />
          </article>
          <article class="panel">
            <h2>Ablauf</h2>
            <p v-if="exercise.description" class="description">{{ exercise.description }}</p>
            <p v-else class="muted">Keine Beschreibung.</p>
          </article>
          <article v-if="exercise.mediaLinks.length" class="panel">
            <h2>Videos &amp; Links</h2>
            <MediaLinks :links="exercise.mediaLinks" />
          </article>
        </div>

        <aside class="side">
          <article class="panel">
            <h2>Material</h2>
            <ul v-if="exercise.materials.length" class="plain">
              <li v-for="m in exercise.materials" :key="m.type">
                <strong>{{ m.quantity }}×</strong> {{ MATERIAL_LABELS[m.type] }}
              </li>
            </ul>
            <p v-else class="muted">Kein Material angegeben.</p>
          </article>

          <article class="panel">
            <h2>Varianten</h2>
            <ul v-if="exercise.variants.length" class="variants">
              <li v-for="(v, i) in exercise.variants" :key="i">
                <div class="variant-head">
                  <strong>{{ playersLabel(v.minPlayers, v.maxPlayers) }}</strong>
                  <span v-if="v.fieldSize" class="muted">· {{ FIELD_SIZE_LABELS[v.fieldSize] }}</span>
                </div>
                <p>{{ v.description }}</p>
              </li>
            </ul>
            <p v-else class="muted">Keine Varianten – Plan B findet diese Übung nur für {{ playersLabel(exercise.minPlayers, exercise.maxPlayers) }}.</p>
          </article>
        </aside>
      </div>
    </template>
  </section>
</template>

<style scoped>
.mt {
  margin-top: 1rem;
}
.back {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  margin-top: 1.25rem;
  color: var(--kb-accent-text);
  text-decoration: none;
  font-weight: 500;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  flex-wrap: wrap;
  margin: 0.75rem 0 1.25rem;
}
h1 {
  font-size: clamp(2.1rem, 5vw, 2.9rem);
  margin: 0 0 0.5rem;
}
.owner {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0.6rem 0 0;
  color: var(--p-text-muted-color);
  text-decoration: none;
}
a.owner:hover strong {
  text-decoration: underline;
}
.td-chip {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  width: fit-content;
  margin: 0.6rem 0 0;
  padding: 0.35rem 0.8rem;
  border-radius: 999px;
  background: var(--kb-lime-soft);
  color: var(--kb-accent-text);
  font-size: 0.88rem;
  font-weight: 700;
  text-decoration: none;
}
.td-chip:hover {
  text-decoration: underline;
}
.based-on {
  margin: 0.35rem 0 0;
  font-size: 0.9rem;
  color: var(--p-text-muted-color);
}
.community {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
  margin: -0.25rem 0 1.25rem;
  padding: 0.75rem 1rem;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 12px;
}
.stats {
  color: var(--p-text-muted-color);
  font-size: 0.9rem;
}
.own-stats {
  margin: -0.5rem 0 1rem;
}
.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.5rem;
}
.main {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  min-width: 0;
}
.content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1rem;
}
@media (max-width: 800px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}
.side {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.panel {
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: 12px;
  padding: 1rem 1.1rem;
}
.panel h2 {
  font-size: 1rem;
  margin: 0 0 0.6rem;
}
.description {
  white-space: pre-line;
  margin: 0;
  line-height: 1.55;
}
.muted {
  color: var(--p-text-muted-color);
  margin: 0;
}
.plain,
.variants {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}
.variants li {
  border-left: 3px solid var(--p-primary-400);
  padding-left: 0.6rem;
}
.variants p {
  margin: 0.15rem 0 0;
}
</style>
