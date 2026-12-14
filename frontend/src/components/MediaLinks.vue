<script setup lang="ts">
import type { MediaLink } from '../api/library'
import { youtubeEmbedUrl } from '../utils/media'

/** Zeigt YouTube-Videos eingebettet und Instagram-Beiträge als Link-Karte. */
defineProps<{ links: MediaLink[] }>()
</script>

<template>
  <div class="media">
    <template v-for="link in links" :key="link.url">
      <figure v-if="link.platform === 'YOUTUBE' && link.videoId" class="video">
        <div class="ratio">
          <iframe
            :src="youtubeEmbedUrl(link.videoId)"
            title="YouTube-Video zur Übung"
            loading="lazy"
            allow="accelerometer; encrypted-media; gyroscope; picture-in-picture; fullscreen"
            referrerpolicy="strict-origin-when-cross-origin"
            allowfullscreen
          />
        </div>
        <figcaption>
          <a :href="link.url" target="_blank" rel="noopener noreferrer">
            <i class="pi pi-youtube" aria-hidden="true" /> Auf YouTube öffnen
          </a>
        </figcaption>
      </figure>

      <a v-else :href="link.url" target="_blank" rel="noopener noreferrer" class="link-card">
        <i class="pi pi-instagram" aria-hidden="true" />
        <span>
          <strong>Instagram-Beitrag</strong>
          <small>Öffnet Instagram in einem neuen Tab</small>
        </span>
        <i class="pi pi-external-link" aria-hidden="true" />
      </a>
    </template>
  </div>
</template>

<style scoped>
.media {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.video {
  margin: 0;
}
.ratio {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  background: #000;
  border-radius: 10px;
  overflow: hidden;
}
.ratio iframe {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  border: 0;
}
figcaption {
  margin-top: 0.4rem;
  font-size: 0.88rem;
}
figcaption a {
  color: var(--p-text-muted-color);
}
.link-card {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1rem;
  border: 1px solid var(--p-surface-200);
  border-radius: 10px;
  color: inherit;
  text-decoration: none;
}
.link-card:hover {
  border-color: var(--p-primary-300);
}
.link-card .pi-instagram {
  font-size: 1.5rem;
  color: #c13584;
}
.link-card span {
  display: flex;
  flex-direction: column;
  flex: 1;
}
.link-card small {
  color: var(--p-text-muted-color);
}
</style>
