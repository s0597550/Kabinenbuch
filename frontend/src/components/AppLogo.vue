<script setup lang="ts">
/**
 * Logo von Kabinenbuch: das Passdreieck (drei Spieler, zwei Pässe, ein Laufweg)
 * und der Schriftzug KABINENBUCH.
 */
withDefaults(defineProps<{
  size?: number
  /** nur das Icon ohne Schriftzug */
  iconOnly?: boolean
  /** Schriftfarbe: hell auf dunklem Grund oder dunkel auf hellem Grund */
  tone?: 'light' | 'dark'
}>(), { size: 32, iconOnly: false, tone: 'dark' })
</script>

<template>
  <span class="app-logo" :class="tone">
    <svg :width="size" :height="size" viewBox="0 0 64 64" aria-hidden="true" class="icon">
      <rect width="64" height="64" rx="32" fill="#0A0A0A" />
      <g stroke="#C6F432" stroke-width="2.4" stroke-linecap="round">
        <line x1="17" y1="45" x2="32" y2="17" />
        <line x1="32" y1="17" x2="46" y2="45" />
        <line x1="41" y1="45" x2="28" y2="45" stroke-dasharray="3 3" />
      </g>
      <polygon points="22,45 28,41.5 28,48.5" fill="#C6F432" />
      <g fill="#C6F432">
        <circle cx="32" cy="17" r="5" />
        <circle cx="46" cy="45" r="5" />
        <circle cx="17" cy="45" r="5" />
      </g>
    </svg>
    <span v-if="!iconOnly" class="wordmark" :style="{ fontSize: `${Math.round(size * 0.78)}px` }">
      KABINENBUCH<span class="dot">.</span>
    </span>
  </span>
</template>

<style scoped>
.app-logo {
  display: inline-flex;
  align-items: center;
  gap: 0.55em;
  line-height: 1;
}
.icon {
  flex-shrink: 0;
}
.wordmark {
  font-family: 'Barlow Condensed', 'Arial Narrow', sans-serif;
  font-weight: 800;
  font-style: italic;
  letter-spacing: 0.02em;
  white-space: nowrap;
}
.light .wordmark {
  color: #ffffff;
}
.dark .wordmark {
  color: #0a0a0a;
}
.light .dot {
  color: #c6f432;
}
.dark .dot {
  color: #65a30d;
}
</style>
