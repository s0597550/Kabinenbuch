<script setup lang="ts">
import { ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'
import Message from 'primevue/message'
import type { Folder, FolderInput } from '../api/library'

/** Dialog zum Anlegen oder Umbenennen eines Ordners. */
const props = defineProps<{
  folder?: Folder | null
  saving?: boolean
  error?: string
}>()
const visible = defineModel<boolean>('visible', { required: true })
const emit = defineEmits<{ save: [input: FolderInput] }>()

const name = ref('')
const description = ref('')
const localError = ref('')

watch(visible, (open) => {
  if (open) {
    name.value = props.folder?.name ?? ''
    description.value = props.folder?.description ?? ''
    localError.value = ''
  }
})

function submit() {
  if (!name.value.trim()) {
    localError.value = 'Bitte einen Namen eingeben.'
    return
  }
  localError.value = ''
  emit('save', { name: name.value.trim(), description: description.value.trim() || null })
}
</script>

<template>
  <Dialog
    v-model:visible="visible"
    modal
    :header="folder ? 'Ordner bearbeiten' : 'Neuer Ordner'"
    :style="{ width: '28rem' }"
    :breakpoints="{ '575px': '95vw' }"
  >
    <form class="dialog-form" novalidate @submit.prevent="submit">
      <Message v-if="localError || error" severity="error">{{ localError || error }}</Message>
      <label for="folder-name">Name</label>
      <InputText id="folder-name" v-model="name" placeholder="z. B. Passspiel" maxlength="60" autofocus fluid />
      <label for="folder-description">Beschreibung (optional)</label>
      <Textarea id="folder-description" v-model="description" rows="3" maxlength="500" auto-resize fluid />
      <div class="actions">
        <Button type="button" label="Abbrechen" severity="secondary" variant="text" @click="visible = false" />
        <Button type="submit" label="Speichern" icon="pi pi-check" :loading="saving" />
      </div>
    </form>
  </Dialog>
</template>

<style scoped>
.dialog-form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}
label {
  font-weight: 600;
  font-size: 0.9rem;
  margin-top: 0.4rem;
}
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 1rem;
}
</style>
