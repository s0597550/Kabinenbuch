<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Tag from 'primevue/tag'
import { fetchInfo, type AppInfo } from '../api/info'

const info = ref<AppInfo | null>(null)
const error = ref(false)
const loading = ref(true)

onMounted(async () => {
  try {
    info.value = await fetchInfo()
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="backend-status">
    <span v-if="loading" data-test="loading">Verbinde mit dem Backend …</span>
    <Tag
      v-else-if="info"
      data-test="ok"
      severity="success"
      icon="pi pi-check"
      :value="`Backend verbunden · ${info.name} ${info.version}`"
    />
    <Tag
      v-else-if="error"
      data-test="error"
      severity="danger"
      icon="pi pi-times"
      value="Backend nicht erreichbar"
    />
  </div>
</template>
