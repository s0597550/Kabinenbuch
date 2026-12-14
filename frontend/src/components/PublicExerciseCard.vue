<script setup lang="ts">
import { RouterLink } from 'vue-router'
import ExerciseFacts from './ExerciseFacts.vue'
import type { PublicExercise } from '../api/discover'

/** Karte einer öffentlichen Übung auf der Startseite. */
defineProps<{ exercise: PublicExercise }>()
</script>

<template>
  <RouterLink :to="`/uebungen/${exercise.id}`" class="card" data-test="public-exercise">
    <div class="head">
      <h3>{{ exercise.title }}</h3>
      <span class="badges">
        <i v-if="exercise.hasDiagram" class="pi pi-map diagram" title="mit Spielfeldskizze" aria-label="mit Spielfeldskizze" />
        <i v-if="exercise.hasVideo" class="pi pi-youtube video" title="mit Video" aria-label="mit Video" />
      </span>
    </div>
    <ExerciseFacts v-bind="exercise" />
    <div class="foot">
      <span><i class="pi pi-user" aria-hidden="true" /> {{ exercise.ownerName }}</span>
      <span class="likes" :title="`${exercise.likeCount} Daumen hoch`"><i class="pi pi-thumbs-up" aria-hidden="true" /> {{ exercise.likeCount }}</span>
      <span v-if="exercise.variantCount" class="variants">
        +{{ exercise.variantCount }} {{ exercise.variantCount === 1 ? 'Variante' : 'Varianten' }}
      </span>
    </div>
  </RouterLink>
</template>

<style scoped>
.card {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 1rem;
  background: var(--p-surface-0);
  border: 1px solid var(--p-surface-200);
  border-radius: 12px;
  color: inherit;
  text-decoration: none;
  transition: border-color 0.15s, box-shadow 0.15s;
}
.card:hover {
  border-color: var(--p-primary-300);
  box-shadow: 0 4px 14px rgb(0 0 0 / 0.06);
}
.head {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
}
h3 {
  font-size: 1.05rem;
  margin: 0;
  overflow-wrap: anywhere;
}
.badges {
  display: flex;
  gap: 0.4rem;
  flex-shrink: 0;
}
.diagram {
  color: var(--p-primary-600);
  font-size: 1.05rem;
}
.video {
  color: #e62117;
  font-size: 1.15rem;
}
.foot {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  color: var(--p-text-muted-color);
  margin-top: auto;
}
.likes {
  margin-left: auto;
  margin-right: 0.75rem;
}
.variants {
  color: var(--p-primary-700);
}
</style>
