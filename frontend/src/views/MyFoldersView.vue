<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import Button from 'primevue/button'
import Tag from 'primevue/tag'
import Skeleton from 'primevue/skeleton'
import Message from 'primevue/message'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import FolderDialog from '../components/FolderDialog.vue'
import { createFolder, deleteFolder, listFolders, updateFolder, type Folder, type FolderInput } from '../api/library'
import { errorMessage } from '../api/errors'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()

const folders = ref<Folder[]>([])
const loading = ref(true)
const loadError = ref('')

const dialogVisible = ref(false)
const editing = ref<Folder | null>(null)
const saving = ref(false)
const saveError = ref('')

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    folders.value = await listFolders()
  } catch (e) {
    loadError.value = errorMessage(e)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  saveError.value = ''
  dialogVisible.value = true
}

function openEdit(folder: Folder) {
  editing.value = folder
  saveError.value = ''
  dialogVisible.value = true
}

async function save(input: FolderInput) {
  saving.value = true
  saveError.value = ''
  try {
    if (editing.value) {
      await updateFolder(editing.value.id, input)
      toast.add({ severity: 'success', summary: 'Ordner gespeichert', life: 2500 })
    } else {
      await createFolder(input)
      toast.add({ severity: 'success', summary: 'Ordner angelegt', life: 2500 })
    }
    dialogVisible.value = false
    await load()
  } catch (e) {
    saveError.value = errorMessage(e)
  } finally {
    saving.value = false
  }
}

function askDelete(folder: Folder) {
  confirm.require({
    header: 'Ordner löschen?',
    message: folder.exerciseCount > 0
      ? `„${folder.name}“ und alle ${folder.exerciseCount} Übungen darin werden endgültig gelöscht.`
      : `„${folder.name}“ wird endgültig gelöscht.`,
    icon: 'pi pi-exclamation-triangle',
    rejectProps: { label: 'Abbrechen', severity: 'secondary', variant: 'text' },
    acceptProps: { label: 'Löschen', severity: 'danger' },
    accept: async () => {
      try {
        await deleteFolder(folder.id)
        toast.add({ severity: 'info', summary: 'Ordner gelöscht', life: 2500 })
        await load()
      } catch (e) {
        toast.add({ severity: 'error', summary: 'Löschen fehlgeschlagen', detail: errorMessage(e), life: 4000 })
      }
    },
  })
}

onMounted(load)
</script>

<template>
  <section class="page">
    <header class="page-header">
      <div>
        <h1>Meine Ordner</h1>
        <p class="subtitle">Hallo {{ auth.user?.displayName }} – sortiere deine Übungen nach Schwerpunkten.</p>
      </div>
      <Button label="Neuer Ordner" icon="pi pi-plus" data-test="new-folder" @click="openCreate" />
    </header>

    <Message v-if="loadError" severity="error">{{ loadError }}</Message>

    <div v-if="loading" class="grid">
      <Skeleton v-for="n in 3" :key="n" height="7.5rem" border-radius="12px" />
    </div>

    <div v-else-if="folders.length === 0 && !loadError" class="empty" data-test="empty">
      <i class="pi pi-folder-open" aria-hidden="true" />
      <p>Du hast noch keine Ordner.<br>Lege deinen ersten an, z. B. „Passspiel“ oder „Aufwärmen“.</p>
      <Button label="Ersten Ordner anlegen" icon="pi pi-plus" @click="openCreate" />
    </div>

    <div v-else class="grid">
      <article v-for="folder in folders" :key="folder.id" class="folder-card" data-test="folder">
        <RouterLink :to="`/ordner/${folder.id}`" class="folder-link">
          <div class="folder-title">
            <i class="pi pi-folder" aria-hidden="true" />
            <h2>{{ folder.name }}</h2>
          </div>
          <p v-if="folder.description" class="folder-description">{{ folder.description }}</p>
          <div class="folder-meta">
            <span>{{ folder.exerciseCount }} {{ folder.exerciseCount === 1 ? 'Übung' : 'Übungen' }}</span>
            <Tag
              :value="folder.visibility === 'PUBLIC' ? 'Öffentlich' : 'Privat'"
              :severity="folder.visibility === 'PUBLIC' ? 'success' : 'secondary'"
              :icon="folder.visibility === 'PUBLIC' ? 'pi pi-globe' : 'pi pi-lock'"
            />
          </div>
        </RouterLink>
        <div class="folder-actions">
          <Button icon="pi pi-pencil" variant="text" rounded aria-label="Ordner bearbeiten" @click="openEdit(folder)" />
          <Button icon="pi pi-trash" variant="text" rounded severity="danger" aria-label="Ordner löschen" @click="askDelete(folder)" />
        </div>
      </article>
    </div>

    <FolderDialog v-model:visible="dialogVisible" :folder="editing" :saving="saving" :error="saveError" @save="save" />
  </section>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1rem;
  flex-wrap: wrap;
  margin: 1.5rem 0 1.25rem;
}
h1 {
  font-size: clamp(2.1rem, 5vw, 2.9rem);
  margin: 0;
}
.subtitle {
  margin: 0.25rem 0 0;
  color: var(--p-text-muted-color);
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(16rem, 1fr));
  gap: 1rem;
}
.folder-card {
  position: relative;
  background: var(--p-surface-0);
  border: 1px solid var(--p-surface-200);
  border-radius: 12px;
  transition: box-shadow 0.15s, border-color 0.15s;
}
.folder-card:hover {
  border-color: var(--p-primary-300);
  box-shadow: 0 4px 14px rgb(0 0 0 / 0.06);
}
.folder-link {
  display: block;
  padding: 1rem 1rem 0.9rem;
  color: inherit;
  text-decoration: none;
}
.folder-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding-right: 4.5rem;
}
.folder-title i {
  color: var(--p-primary-600);
  font-size: 1.2rem;
}
.folder-title h2 {
  font-size: 1.1rem;
  margin: 0;
  overflow-wrap: anywhere;
}
.folder-description {
  margin: 0.4rem 0 0;
  color: var(--p-text-muted-color);
  font-size: 0.92rem;
}
.folder-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.9rem;
  font-size: 0.9rem;
  color: var(--p-text-muted-color);
}
.folder-actions {
  position: absolute;
  top: 0.4rem;
  right: 0.4rem;
  display: flex;
}
.empty {
  text-align: center;
  padding: 3rem 1rem;
  background: var(--p-surface-0);
  border: 1px dashed var(--p-surface-300);
  border-radius: 12px;
}
.empty i {
  font-size: 2.5rem;
  color: var(--p-primary-500);
}
.empty p {
  color: var(--p-text-muted-color);
}
</style>
