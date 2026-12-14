<script setup lang="ts">
import { ref } from 'vue'
import Button from 'primevue/button'
import { useToast } from 'primevue/usetoast'
import { rateExercise, removeRating } from '../api/library'
import { errorMessage } from '../api/errors'

/** Daumen hoch / runter. Ein zweiter Klick auf denselben Daumen nimmt die Bewertung zurück. */
const props = defineProps<{
  exerciseId: number
  likeCount: number
  dislikeCount: number
  myRating: 1 | -1 | null
}>()

const toast = useToast()
const likes = ref(props.likeCount)
const dislikes = ref(props.dislikeCount)
const mine = ref(props.myRating)
const busy = ref(false)

async function vote(value: 1 | -1) {
  busy.value = true
  try {
    const summary = mine.value === value
      ? await removeRating(props.exerciseId)
      : await rateExercise(props.exerciseId, value)
    likes.value = summary.likeCount
    dislikes.value = summary.dislikeCount
    mine.value = summary.myRating
  } catch (e) {
    toast.add({ severity: 'error', summary: 'Bewerten fehlgeschlagen', detail: errorMessage(e), life: 4000 })
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="rating" role="group" aria-label="Übung bewerten">
    <Button
      :label="String(likes)"
      icon="pi pi-thumbs-up"
      :variant="mine === 1 ? undefined : 'outlined'"
      severity="success"
      :disabled="busy"
      :aria-pressed="mine === 1"
      aria-label="Daumen hoch"
      data-test="like"
      @click="vote(1)"
    />
    <Button
      :label="String(dislikes)"
      icon="pi pi-thumbs-down"
      :variant="mine === -1 ? undefined : 'outlined'"
      severity="secondary"
      :disabled="busy"
      :aria-pressed="mine === -1"
      aria-label="Daumen runter"
      data-test="dislike"
      @click="vote(-1)"
    />
  </div>
</template>

<style scoped>
.rating {
  display: inline-flex;
  gap: 0.5rem;
}
</style>
