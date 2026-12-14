<script setup lang="ts">
import type { FieldSize } from '../api/library'

/**
 * Spielfeld-Hintergrund für den Übungsersteller (Zeichenfläche 150 × 100).
 * Je nach Platzgröße werden ganzes Feld, halbes Feld oder nur ein Feldausschnitt gezeichnet.
 */
defineProps<{ fieldSize: FieldSize }>()

const stripes = Array.from({ length: 10 }, (_, i) => i)
</script>

<template>
  <g class="pitch">
    <rect x="0" y="0" width="150" height="100" fill="#3f8f3a" />
    <rect v-for="i in stripes" :key="i" :x="i * 15" y="0" width="15" height="100" :fill="i % 2 ? '#3f8f3a' : '#47993f'" />

    <g fill="none" stroke="rgba(255,255,255,0.85)" stroke-width="0.6">
      <!-- Ganzer Platz -->
      <template v-if="fieldSize === 'GANZ'">
        <rect x="4" y="4" width="142" height="92" />
        <line x1="75" y1="4" x2="75" y2="96" />
        <circle cx="75" cy="50" r="12" />
        <circle cx="75" cy="50" r="0.6" fill="rgba(255,255,255,0.85)" />
        <rect x="4" y="24" width="22" height="52" />
        <rect x="124" y="24" width="22" height="52" />
        <rect x="4" y="38" width="7" height="24" />
        <rect x="139" y="38" width="7" height="24" />
        <rect x="1.5" y="44" width="2.5" height="12" />
        <rect x="146" y="44" width="2.5" height="12" />
      </template>

      <!-- Halber Platz: Tor rechts, Mittellinie links -->
      <template v-else-if="fieldSize === 'HALB'">
        <rect x="4" y="4" width="142" height="92" />
        <path d="M 4 30 A 20 20 0 0 1 4 70" />
        <rect x="104" y="18" width="42" height="64" />
        <rect x="132" y="36" width="14" height="28" />
        <path d="M 104 40 A 14 14 0 0 0 104 60" />
        <rect x="146" y="43" width="2.5" height="14" />
      </template>

      <!-- Viertelplatz / Feldausschnitt -->
      <template v-else>
        <rect x="4" y="4" width="142" height="92" stroke-dasharray="2 1.5" />
      </template>
    </g>
  </g>
</template>
