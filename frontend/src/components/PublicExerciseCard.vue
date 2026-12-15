<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import DrillEditor from './DrillEditor.vue'
import PitchMarkings from './PitchMarkings.vue'
import type { PublicExercise } from '../api/discover'
import { AGE_GROUP_LABELS, FIELD_SIZE_LABELS, TOPIC_LABELS, playersLabel } from '../utils/labels'

/** Karte einer öffentlichen Übung: oben die Spielfeldskizze als Vorschau, darunter die Eckdaten. */
const props = defineProps<{ exercise: PublicExercise }>()

const hasPreview = computed(() => Boolean(props.exercise.diagram?.elements?.length))
const ageShort = computed(() => AGE_GROUP_LABELS[props.exercise.ageGroup].replace(/ \(.*\)$/, ''))
const initial = computed(() => props.exercise.ownerName.replace(/^Coach\s+/i, '').charAt(0).toUpperCase())
</script>

<template>
  <RouterLink :to="`/uebungen/${exercise.id}`" class="card" data-test="public-exercise">
    <div class="preview">
      <DrillEditor v-if="hasPreview" :model-value="exercise.diagram ?? null" :field-size="exercise.fieldSize" readonly />
      <svg v-else viewBox="0 0 150 100" class="placeholder" aria-hidden="true">
        <PitchMarkings :field-size="exercise.fieldSize" />
        <rect width="150" height="100" fill="rgb(10 10 10 / 0.35)" />
      </svg>
      <span class="topic">{{ TOPIC_LABELS[exercise.topic] }}</span>
      <span v-if="exercise.hasVideo" class="video" title="mit Video"><i class="pi pi-youtube" aria-label="mit Video" /></span>
    </div>

    <div class="body">
      <h3>{{ exercise.title }}</h3>
      <p v-if="exercise.teaser" class="teaser">{{ exercise.teaser }}</p>
      <div class="facts">
        <span><i class="pi pi-users" aria-hidden="true" /> {{ playersLabel(exercise.minPlayers, exercise.maxPlayers) }}</span>
        <span><i class="pi pi-th-large" aria-hidden="true" /> {{ FIELD_SIZE_LABELS[exercise.fieldSize] }}</span>
        <span v-if="exercise.durationMinutes"><i class="pi pi-clock" aria-hidden="true" /> {{ exercise.durationMinutes }} Min.</span>
        <span><i class="pi pi-calendar" aria-hidden="true" /> {{ ageShort }}</span>
      </div>
    </div>

    <div class="foot">
      <span class="owner"><span class="avatar" aria-hidden="true">{{ initial }}</span>{{ exercise.ownerName }}</span>
      <span v-if="exercise.variantCount" class="variants">
        +{{ exercise.variantCount }} {{ exercise.variantCount === 1 ? 'Variante' : 'Varianten' }}
      </span>
      <span class="likes" :title="`${exercise.likeCount} Daumen hoch`"><i class="pi pi-thumbs-up" aria-hidden="true" /> {{ exercise.likeCount }}</span>
    </div>
  </RouterLink>
</template>

<style scoped>
.card {
  display: flex;
  flex-direction: column;
  background: var(--kb-card);
  border: 1px solid var(--kb-border);
  border-radius: var(--kb-radius);
  overflow: hidden;
  color: inherit;
  text-decoration: none;
  transition: transform 0.15s, box-shadow 0.15s, border-color 0.15s;
}
.card:hover {
  transform: translateY(-3px);
  border-color: var(--kb-ink);
  box-shadow: 0 10px 24px rgb(0 0 0 / 0.08);
}
.preview {
  position: relative;
  background: var(--kb-ink);
}
.preview :deep(.field),
.placeholder {
  display: block;
  width: 100%;
  height: auto;
  aspect-ratio: 3 / 2;
  border-radius: 0;
}
.topic {
  position: absolute;
  left: 0.6rem;
  top: 0.6rem;
  padding: 0.2rem 0.6rem;
  border-radius: 999px;
  background: var(--kb-lime);
  color: var(--kb-ink);
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.02em;
}
.video {
  position: absolute;
  right: 0.6rem;
  top: 0.6rem;
  display: grid;
  place-items: center;
  width: 1.8rem;
  height: 1.8rem;
  border-radius: 999px;
  background: #fff;
  color: #e62117;
}
.body {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
  padding: 0.9rem 1rem 0.6rem;
}
h3 {
  margin: 0;
  font-size: 1.05rem;
  line-height: 1.3;
  overflow-wrap: anywhere;
}
.teaser {
  margin: 0;
  font-size: 0.88rem;
  line-height: 1.45;
  color: #52525b;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.facts {
  display: flex;
  flex-wrap: wrap;
  gap: 0.3rem 0.8rem;
  font-size: 0.82rem;
  color: var(--p-text-muted-color);
}
.facts i {
  font-size: 0.78rem;
  margin-right: 0.1rem;
}
.foot {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-top: auto;
  padding: 0.7rem 1rem;
  border-top: 1px solid var(--kb-border);
  font-size: 0.85rem;
  color: #52525b;
}
.owner {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  min-width: 0;
  font-weight: 600;
}
.avatar {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 1.6rem;
  height: 1.6rem;
  border-radius: 999px;
  background: var(--kb-ink);
  color: var(--kb-lime);
  font-size: 0.75rem;
  font-weight: 800;
}
.variants {
  color: var(--kb-accent-text);
  font-weight: 600;
}
.likes {
  margin-left: auto;
}
</style>
