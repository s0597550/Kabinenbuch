<script setup lang="ts">
import { computed, ref, watch } from 'vue'

/** Rundes Profilbild – ohne Bild der erste Buchstabe des Namens. */
const props = withDefaults(defineProps<{ name: string; url?: string | null; size?: number }>(), { url: null, size: 32 })

const failed = ref(false)
watch(() => props.url, () => (failed.value = false))

const initial = computed(() => props.name.replace(/^Coach\s+/i, '').trim().charAt(0).toUpperCase() || '?')
const style = computed(() => ({ width: `${props.size}px`, height: `${props.size}px`, fontSize: `${Math.round(props.size * 0.44)}px` }))
</script>

<template>
  <img v-if="url && !failed" :src="url" :alt="`Profilbild von ${name}`" class="avatar" :style="style" @error="failed = true">
  <span v-else class="avatar initial" :style="style" aria-hidden="true">{{ initial }}</span>
</template>

<style scoped>
.avatar {
  display: inline-grid;
  place-items: center;
  flex-shrink: 0;
  border-radius: 999px;
  object-fit: cover;
}
.initial {
  background: var(--kb-ink);
  color: var(--kb-lime);
  font-weight: 800;
  line-height: 1;
}
</style>
