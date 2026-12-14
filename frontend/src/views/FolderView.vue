<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import Button from 'primevue/button'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import ExerciseFacts from '../components/ExerciseFacts.vue'
import { getFolder, listExercises, type ExerciseSummary, type Folder } from '../api/library'
import { errorMessage } from '../api/errors'

const route = useRoute()
const folderId = computed(() => Number(route.params.id))

const folder = ref<Folder | null>(null)
const exercises = ref<ExerciseSummary[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const [f, list] = await Promise.all([getFolder(folderId.value), listExercises(folderId.value)])
    folder.value = f
    exercises.value = list
  } catch (e) {
    error.value = errorMessage(e, 'Ordner konnte nicht geladen werden.')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <section class="page">
    <RouterLink to="/ordner" class="back"><i class="pi pi-arrow-left" aria-hidden="true" /> Meine Ordner</RouterLink>

    <Message v-if="error" severity="error">{{ error }}</Message>

    <template v-if="loading">
      <Skeleton width="14rem" height="2rem" class="mt" />
      <Skeleton v-for="n in 3" :key="n" height="5rem" class="mt" border-radius="12px" />
    </template>

    <template v-else-if="folder">
      <header class="page-header">
        <div>
          <h1><i class="pi pi-folder" aria-hidden="true" /> {{ folder.name }}</h1>
          <p v-if="folder.description" class="subtitle">{{ folder.description }}</p>
        </div>
        <Button
          as="router-link"
          :to="{ path: '/uebungen/neu', query: { folderId: folder.id } }"
          label="Neue Übung"
          icon="pi pi-plus"
          data-test="new-exercise"
        />
      </header>

      <div v-if="exercises.length === 0" class="empty">
        <i class="pi pi-file-edit" aria-hidden="true" />
        <p>In diesem Ordner sind noch keine Übungen.</p>
      </div>

      <ul v-else class="exercise-list">
        <li v-for="ex in exercises" :key="ex.id">
          <RouterLink :to="`/uebungen/${ex.id}`" class="exercise-item" data-test="exercise">
            <div class="exercise-head">
              <h2>{{ ex.title }}</h2>
              <span v-if="ex.variantCount" class="variant-badge">
                +{{ ex.variantCount }} {{ ex.variantCount === 1 ? 'Variante' : 'Varianten' }}
              </span>
            </div>
            <ExerciseFacts v-bind="ex" />
          </RouterLink>
        </li>
      </ul>
    </template>
  </section>
</template>

<style scoped>
.back {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  margin-top: 1.25rem;
  color: var(--p-primary-700);
  text-decoration: none;
  font-weight: 500;
}
.mt {
  margin-top: 1rem;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1rem;
  flex-wrap: wrap;
  margin: 0.75rem 0 1.25rem;
}
h1 {
  font-size: 1.6rem;
  margin: 0;
}
h1 i {
  color: var(--p-primary-600);
}
.subtitle {
  margin: 0.25rem 0 0;
  color: var(--p-text-muted-color);
}
.exercise-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}
.exercise-item {
  display: block;
  padding: 0.9rem 1rem;
  background: var(--p-surface-0);
  border: 1px solid var(--p-surface-200);
  border-radius: 12px;
  color: inherit;
  text-decoration: none;
}
.exercise-item:hover {
  border-color: var(--p-primary-300);
}
.exercise-head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 0.5rem;
  margin-bottom: 0.45rem;
}
.exercise-head h2 {
  font-size: 1.05rem;
  margin: 0;
}
.variant-badge {
  font-size: 0.8rem;
  color: var(--p-primary-700);
  white-space: nowrap;
}
.empty {
  text-align: center;
  padding: 3rem 1rem;
  background: var(--p-surface-0);
  border: 1px dashed var(--p-surface-300);
  border-radius: 12px;
  color: var(--p-text-muted-color);
}
.empty i {
  font-size: 2.2rem;
  color: var(--p-primary-500);
}
</style>
