<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import Button from 'primevue/button'
import Message from 'primevue/message'
import Skeleton from 'primevue/skeleton'
import UserAvatar from '../components/UserAvatar.vue'
import PublicExerciseCard from '../components/PublicExerciseCard.vue'
import { fetchCoach, type CoachProfile } from '../api/profile'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'

/** Öffentliche Profilseite eines Trainers mit seinen veröffentlichten Übungen. */
const route = useRoute()
const auth = useAuthStore()

const coach = ref<CoachProfile | null>(null)
const loading = ref(true)
const error = ref('')

const isMe = computed(() => coach.value !== null && auth.user?.id === coach.value.id)
const memberSince = computed(() =>
  coach.value?.memberSince
    ? new Date(coach.value.memberSince).toLocaleDateString('de-DE', { month: 'long', year: 'numeric' })
    : '')

async function load(id: number) {
  loading.value = true
  error.value = ''
  try {
    coach.value = await fetchCoach(id)
  } catch (e) {
    coach.value = null
    error.value = errorMessage(e, 'Trainer nicht gefunden.')
  } finally {
    loading.value = false
  }
}

watch(() => Number(route.params.id), (id) => load(id), { immediate: true })
</script>

<template>
  <div class="page">
    <Message v-if="error" severity="error" class="top">{{ error }}</Message>
    <Skeleton v-else-if="loading" height="16rem" border-radius="24px" class="top" />

    <template v-else-if="coach">
      <section class="profile" data-test="coach-profile">
        <UserAvatar :name="coach.displayName" :url="coach.avatarUrl" :size="120" class="big-avatar" />
        <div class="info">
          <p class="kicker">Trainerprofil</p>
          <h1>{{ coach.displayName }}</h1>
          <ul class="meta">
            <li v-if="coach.club"><i class="pi pi-map-marker" aria-hidden="true" /> {{ coach.club }}</li>
            <li v-if="coach.coaching"><i class="pi pi-users" aria-hidden="true" /> {{ coach.coaching }}</li>
            <li v-if="memberSince"><i class="pi pi-calendar" aria-hidden="true" /> dabei seit {{ memberSince }}</li>
          </ul>
          <p v-if="coach.bio" class="bio">{{ coach.bio }}</p>
          <p v-else-if="isMe" class="bio empty-bio">
            Noch keine Beschreibung. <RouterLink to="/einstellungen">Jetzt in den Einstellungen ergänzen</RouterLink>
          </p>
          <Button v-if="isMe" as="router-link" to="/einstellungen" label="Profil bearbeiten" icon="pi pi-pencil" variant="outlined" size="small" class="edit" />
        </div>
        <dl class="numbers">
          <div><dt>{{ coach.publicExerciseCount }}</dt><dd>öffentliche Übungen</dd></div>
          <div><dt>{{ coach.totalLikes }}</dt><dd>Daumen hoch</dd></div>
        </dl>
      </section>

      <h2 class="display section-title">Übungen von {{ coach.displayName }}</h2>
      <div v-if="coach.exercises.length === 0" class="empty">
        <i class="pi pi-inbox" aria-hidden="true" />
        <p>Noch keine öffentlichen Übungen.</p>
      </div>
      <div v-else class="grid">
        <PublicExerciseCard v-for="ex in coach.exercises" :key="ex.id" :exercise="ex" />
      </div>
    </template>
  </div>
</template>

<style scoped>
.top {
  margin-top: 1.5rem;
}
.profile {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  gap: 2rem;
  align-items: center;
  margin-top: 1.5rem;
  padding: clamp(1.5rem, 4vw, 2.75rem);
  background: radial-gradient(circle at 90% 10%, rgb(198 244 50 / 0.14), transparent 45%), var(--kb-ink);
  border-radius: 28px;
  color: #fff;
}
.big-avatar {
  outline: 4px solid var(--kb-lime);
  outline-offset: 4px;
}
.kicker {
  margin: 0 0 0.4rem;
  color: var(--kb-lime);
  font-weight: 700;
  font-size: 0.8rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
h1 {
  margin: 0;
  color: #fff;
  font-size: clamp(2.2rem, 5vw, 3.4rem);
}
.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem 1.25rem;
  margin: 0.8rem 0 0;
  padding: 0;
  list-style: none;
  color: #d4d4d8;
}
.meta i {
  color: var(--kb-lime);
  margin-right: 0.2rem;
}
.bio {
  max-width: 40rem;
  margin: 1rem 0 0;
  color: #e4e4e7;
  line-height: 1.6;
  white-space: pre-line;
}
.empty-bio {
  color: #a1a1aa;
}
.empty-bio a {
  color: var(--kb-lime);
}
.edit {
  margin-top: 1.1rem;
  color: #fff !important;
  border-color: rgb(255 255 255 / 0.35) !important;
}
.numbers {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  margin: 0;
  padding-left: 2rem;
  border-left: 1px solid rgb(255 255 255 / 0.12);
}
.numbers dt {
  font-family: var(--kb-display);
  font-style: italic;
  font-weight: 800;
  font-size: 2.4rem;
  line-height: 1;
  color: var(--kb-lime);
}
.numbers dd {
  margin: 0.2rem 0 0;
  font-size: 0.85rem;
  color: #a1a1aa;
}
.section-title {
  margin: 2.5rem 0 1rem;
  font-size: clamp(1.7rem, 3.5vw, 2.3rem);
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(16rem, 1fr));
  gap: 1.1rem;
}
.empty {
  text-align: center;
  padding: 2.5rem 1rem;
  background: var(--kb-card);
  border: 1px dashed var(--kb-border);
  border-radius: 20px;
  color: var(--kb-text-soft);
}
@media (max-width: 760px) {
  .profile {
    grid-template-columns: 1fr;
    gap: 1.25rem;
  }
  .numbers {
    flex-direction: row;
    gap: 2rem;
    padding: 1.1rem 0 0;
    border-left: 0;
    border-top: 1px solid rgb(255 255 255 / 0.12);
  }
}
</style>

<style>
.kb-dark .profile[data-test='coach-profile'] {
  border: 1px solid #2c2c31;
}
</style>
