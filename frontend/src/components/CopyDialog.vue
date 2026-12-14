<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import Dialog from 'primevue/dialog'
import Select from 'primevue/select'
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useToast } from 'primevue/usetoast'
import { copyExercise, listFolders, type Folder } from '../api/library'
import { errorMessage } from '../api/errors'

/** Dialog „In meinen Ordner übernehmen“: Zielordner wählen, Kopie anlegen, zur Kopie springen. */
const props = defineProps<{ exerciseId: number; title: string }>()
const visible = defineModel<boolean>('visible', { required: true })

const router = useRouter()
const toast = useToast()
const folders = ref<Folder[]>([])
const folderId = ref<number | null>(null)
const loading = ref(false)
const saving = ref(false)
const error = ref('')

watch(visible, async (open) => {
  if (!open) return
  error.value = ''
  loading.value = true
  try {
    folders.value = await listFolders()
    folderId.value = folders.value[0]?.id ?? null
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    loading.value = false
  }
})

async function submit() {
  if (!folderId.value) {
    error.value = 'Bitte einen Ordner auswählen.'
    return
  }
  saving.value = true
  try {
    const copy = await copyExercise(props.exerciseId, folderId.value)
    visible.value = false
    toast.add({ severity: 'success', summary: 'Übung übernommen', detail: 'Die Kopie ist privat und gehört dir.', life: 3500 })
    await router.push(`/uebungen/${copy.id}`)
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" modal header="In meinen Ordner übernehmen" :style="{ width: '28rem' }" :breakpoints="{ '575px': '95vw' }">
    <div class="content">
      <p>„{{ title }}“ wird als <strong>private Kopie</strong> in deinen Ordner gelegt. Du kannst sie danach frei anpassen.</p>
      <Message v-if="error" severity="error">{{ error }}</Message>
      <Message v-if="!loading && folders.length === 0" severity="warn">
        Du hast noch keinen Ordner. Lege zuerst unter „Meine Ordner“ einen an.
      </Message>
      <template v-else>
        <label for="copy-folder">Zielordner</label>
        <Select id="copy-folder" v-model="folderId" :options="folders" option-label="name" option-value="id" :loading="loading" fluid />
      </template>
      <div class="actions">
        <Button label="Abbrechen" severity="secondary" variant="text" @click="visible = false" />
        <Button label="Übernehmen" icon="pi pi-copy" :loading="saving" :disabled="!folderId" data-test="copy-confirm" @click="submit" />
      </div>
    </div>
  </Dialog>
</template>

<style scoped>
.content {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}
.content p {
  margin: 0 0 0.25rem;
}
label {
  font-weight: 600;
  font-size: 0.9rem;
}
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 0.75rem;
}
</style>
