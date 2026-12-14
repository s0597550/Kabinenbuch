<script setup lang="ts">
import Card from 'primevue/card'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
</script>

<template>
  <section class="page">
    <h1>Meine Ordner</h1>
    <Card>
      <template #content>
        <p class="m-0">
          Hallo {{ auth.user?.displayName }}, du bist angemeldet. 🎉<br>
          Hier entstehen in Schritt 4 und 5 deine Ordner und Übungen.
        </p>
      </template>
    </Card>
  </section>
</template>

<style scoped>
.page h1 {
  font-size: 1.6rem;
  margin: 1.5rem 0 1rem;
}
.m-0 {
  margin: 0;
}
</style>
