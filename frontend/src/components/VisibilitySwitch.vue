<script setup lang="ts">
import { ref, watch } from 'vue'
import ToggleSwitch from 'primevue/toggleswitch'
import type { Visibility } from '../api/library'

/**
 * Schalter Privat ⇄ Öffentlich. Ruft `change` auf und setzt den Schalter
 * bei einem Fehler automatisch zurück.
 */
const props = defineProps<{
  visibility: Visibility
  label: string
  change: (next: Visibility) => Promise<void>
}>()

const isPublic = ref(props.visibility === 'PUBLIC')
const busy = ref(false)

watch(() => props.visibility, (v) => {
  isPublic.value = v === 'PUBLIC'
})

async function toggle(value: boolean) {
  busy.value = true
  try {
    await props.change(value ? 'PUBLIC' : 'PRIVATE')
  } catch {
    isPublic.value = !value
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <label class="visibility" :class="{ public: isPublic }">
    <ToggleSwitch v-model="isPublic" :disabled="busy" :aria-label="label" @update:model-value="toggle" />
    <span>
      <i :class="isPublic ? 'pi pi-globe' : 'pi pi-lock'" aria-hidden="true" />
      {{ isPublic ? 'Öffentlich' : 'Privat' }}
    </span>
  </label>
</template>

<style scoped>
.visibility {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.35rem 0.75rem 0.35rem 0.4rem;
  border: 1px solid var(--p-surface-200);
  border-radius: 999px;
  background: var(--p-surface-0);
  cursor: pointer;
  font-weight: 600;
  font-size: 0.9rem;
  color: var(--p-text-muted-color);
}
.visibility.public {
  border-color: var(--p-primary-300);
  color: var(--p-primary-700);
}
</style>
