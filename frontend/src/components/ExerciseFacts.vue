<script setup lang="ts">
import Tag from 'primevue/tag'
import type { AgeGroup, FieldSize, Topic } from '../api/library'
import { AGE_GROUP_LABELS, FIELD_SIZE_LABELS, TOPIC_LABELS, playersLabel } from '../utils/labels'

/** Kompakte Eckdaten einer Übung als Schlagwörter. */
defineProps<{
  topic: Topic
  ageGroup: AgeGroup
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize
  durationMinutes: number | null
}>()
</script>

<template>
  <div class="facts">
    <Tag :value="TOPIC_LABELS[topic]" />
    <span><i class="pi pi-users" aria-hidden="true" /> {{ playersLabel(minPlayers, maxPlayers) }}</span>
    <span><i class="pi pi-th-large" aria-hidden="true" /> {{ FIELD_SIZE_LABELS[fieldSize] }}</span>
    <span v-if="durationMinutes"><i class="pi pi-clock" aria-hidden="true" /> {{ durationMinutes }} Min.</span>
    <span><i class="pi pi-calendar" aria-hidden="true" /> {{ AGE_GROUP_LABELS[ageGroup] }}</span>
  </div>
</template>

<style scoped>
.facts {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.4rem 0.9rem;
  font-size: 0.9rem;
  color: var(--p-text-muted-color);
}
.facts i {
  font-size: 0.85rem;
  margin-right: 0.15rem;
}
</style>
