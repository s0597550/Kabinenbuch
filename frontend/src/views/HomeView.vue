<script setup lang="ts">
import Card from 'primevue/card'
import BackendStatus from '../components/BackendStatus.vue'

const features = [
  { icon: 'pi pi-folder', title: 'Sammeln', text: 'Eigene Übungen in Ordnern nach Schwerpunkten ordnen.' },
  { icon: 'pi pi-pencil', title: 'Erstellen', text: 'Übungen als Spielfeldskizze zeichnen.' },
  { icon: 'pi pi-bolt', title: 'Plan B', text: '3 Absagen? Sofort passende Übungen für die neue Lage finden.' },
  { icon: 'pi pi-globe', title: 'Teilen', text: 'Übungen veröffentlichen, bewerten und übernehmen.' },
]
</script>

<template>
  <section class="hero">
    <h1>Übungen sammeln, teilen und spontan anpassen.</h1>
    <p>Dein digitales Kabinenbuch für das Fußballtraining – auf dem Laptop und am Platz auf dem Handy.</p>
    <BackendStatus />
  </section>

  <section class="feature-grid">
    <Card v-for="f in features" :key="f.title">
      <template #title>
        <i :class="f.icon" class="feature-icon" aria-hidden="true"></i>
        {{ f.title }}
      </template>
      <template #content>
        <p class="m-0">{{ f.text }}</p>
      </template>
    </Card>
  </section>
</template>

<style scoped>
.hero {
  padding: 2rem 0 1.5rem;
}
.hero h1 {
  font-size: clamp(1.6rem, 4vw, 2.4rem);
  line-height: 1.2;
  margin: 0 0 0.75rem;
}
.hero p {
  color: var(--p-text-muted-color);
  margin: 0 0 1.25rem;
  max-width: 40rem;
}
.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(14rem, 1fr));
  gap: 1rem;
}
.feature-icon {
  color: var(--p-primary-color);
  margin-right: 0.4rem;
}
.m-0 {
  margin: 0;
}
</style>
