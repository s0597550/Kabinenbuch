<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import PitchMarkings from './PitchMarkings.vue'
import type { FieldSize } from '../api/library'
import {
  MAX_ELEMENTS, VIEW_HEIGHT, VIEW_WIDTH, arrowLongEnough, createElement, emptyDiagram, isArrow, moveElement,
  toPercent, toView, type Diagram, type DiagramElement, type DiagramElementType,
} from '../utils/diagram'

/**
 * Übungsersteller: Spielfeldskizze mit Spielern, Hütchen, Ball, Toren, Pfeilen und Text.
 * Bedienung mit Maus und Finger (Pointer Events). Mit `readonly` nur Anzeige.
 */
const props = withDefaults(defineProps<{
  fieldSize?: FieldSize
  readonly?: boolean
}>(), { fieldSize: 'HALB', readonly: false })

const model = defineModel<Diagram | null>({ default: null })

type Tool = 'SELECT' | DiagramElementType
interface ToolDef { id: Tool; label: string }

const tools: ToolDef[] = [
  { id: 'SELECT', label: 'Auswählen / Verschieben' },
  { id: 'PLAYER_A', label: 'Spieler Team A (blau)' },
  { id: 'PLAYER_B', label: 'Spieler Team B (rot)' },
  { id: 'CONE', label: 'Hütchen' },
  { id: 'BALL', label: 'Ball' },
  { id: 'MINIGOAL', label: 'Minitor' },
  { id: 'GOAL', label: 'Großes Tor' },
  { id: 'ARROW_PASS', label: 'Pass (ziehen)' },
  { id: 'ARROW_RUN', label: 'Laufweg (ziehen)' },
  { id: 'TEXT', label: 'Text' },
]

const tool = ref<Tool>('PLAYER_A')
const selected = ref<number | null>(null)
const textInput = ref('')
const svg = ref<SVGSVGElement | null>(null)

const elements = computed<DiagramElement[]>(() => model.value?.elements ?? [])
const full = computed(() => elements.value.length >= MAX_ELEMENTS)
const selectedEl = computed(() => (selected.value === null ? null : elements.value[selected.value] ?? null))
const canLabel = computed(() => {
  const t = selectedEl.value?.type
  return t === 'PLAYER_A' || t === 'PLAYER_B' || t === 'TEXT'
})

function update(next: DiagramElement[]) {
  model.value = { ...(model.value ?? emptyDiagram()), elements: next }
}

/** Bildschirmposition → Prozentkoordinate im Feld */
function pointFromEvent(e: PointerEvent): { x: number; y: number } {
  const el = svg.value
  if (!el) return { x: 0, y: 0 }
  const ctm = el.getScreenCTM?.()
  if (ctm && el.createSVGPoint) {
    const p = el.createSVGPoint()
    p.x = e.clientX
    p.y = e.clientY
    const v = p.matrixTransform(ctm.inverse())
    return toPercent(v.x, v.y)
  }
  const rect = el.getBoundingClientRect()
  return toPercent(((e.clientX - rect.left) / rect.width) * VIEW_WIDTH, ((e.clientY - rect.top) / rect.height) * VIEW_HEIGHT)
}

// ---------- Zeichnen und Verschieben ----------

/** Zeiger festhalten, damit Ziehen auch außerhalb des Felds weiterläuft (nicht überall möglich). */
function capture(e: PointerEvent) {
  try {
    svg.value?.setPointerCapture?.(e.pointerId)
  } catch {
    // z. B. in Testumgebungen ohne echten Zeiger – Ziehen funktioniert trotzdem
  }
}

type Drag =
  | { kind: 'move'; index: number; last: { x: number; y: number } }
  | { kind: 'end'; index: number; which: 'start' | 'end' }
  | { kind: 'arrow'; index: number }
let drag: Drag | null = null

function onBackgroundDown(e: PointerEvent) {
  if (props.readonly) return
  const p = pointFromEvent(e)
  if (tool.value === 'SELECT') {
    selected.value = null
    return
  }
  if (full.value) return
  const el = createElement(tool.value, p.x, p.y, tool.value === 'TEXT' ? textInput.value : undefined)
  const next = [...elements.value, el]
  update(next)
  selected.value = next.length - 1
  if (isArrow(el.type)) {
    drag = { kind: 'arrow', index: next.length - 1 }
    capture(e)
  }
}

function onElementDown(e: PointerEvent, index: number) {
  if (props.readonly) return
  // Mit Pfeilwerkzeug darf ein Pfeil auch auf einem Spieler starten
  if (tool.value !== 'SELECT' && isArrow(tool.value)) return
  e.stopPropagation()
  selected.value = index
  drag = { kind: 'move', index, last: pointFromEvent(e) }
  capture(e)
}

function onHandleDown(e: PointerEvent, index: number, which: 'start' | 'end') {
  if (props.readonly) return
  e.stopPropagation()
  drag = { kind: 'end', index, which }
  capture(e)
}

function onMove(e: PointerEvent) {
  if (!drag) return
  const p = pointFromEvent(e)
  const list = [...elements.value]
  const el = list[drag.index]
  if (!el) return
  if (drag.kind === 'move') {
    list[drag.index] = moveElement(el, p.x - drag.last.x, p.y - drag.last.y)
    drag.last = p
  } else if (drag.kind === 'arrow' || (drag.kind === 'end' && drag.which === 'end')) {
    list[drag.index] = { ...el, x2: p.x, y2: p.y }
  } else {
    list[drag.index] = { ...el, x: p.x, y: p.y }
  }
  update(list)
}

function onUp() {
  if (drag?.kind === 'arrow') {
    const el = elements.value[drag.index]
    if (el && !arrowLongEnough(el)) {
      update(elements.value.filter((_, i) => i !== drag?.index))
      selected.value = null
    }
  }
  drag = null
}

// ---------- Bearbeiten ----------

function removeSelected() {
  if (selected.value === null) return
  const index = selected.value
  update(elements.value.filter((_, i) => i !== index))
  selected.value = null
}

function clearAll() {
  update([])
  selected.value = null
}

function setLabel(value: string) {
  if (selected.value === null) return
  const list = [...elements.value]
  const el = list[selected.value]
  list[selected.value] = { ...el, label: value.slice(0, 30) || (el.type === 'TEXT' ? 'Text' : undefined) }
  update(list)
}

function onKey(e: KeyboardEvent) {
  if (props.readonly || selected.value === null) return
  const target = e.target as HTMLElement | null
  if (target && ['INPUT', 'TEXTAREA'].includes(target.tagName)) return
  if (e.key === 'Delete' || e.key === 'Backspace') {
    e.preventDefault()
    removeSelected()
  }
}

onMounted(() => window.addEventListener('keydown', onKey))
onBeforeUnmount(() => window.removeEventListener('keydown', onKey))
watch(tool, () => {
  if (tool.value !== 'SELECT') selected.value = null
})

const v = (el: DiagramElement) => toView(el.x, el.y)
const v2 = (el: DiagramElement) => toView(el.x2 ?? el.x, el.y2 ?? el.y)
</script>

<template>
  <div class="drill-editor" :class="{ readonly }">
    <div v-if="!readonly" class="toolbar" role="toolbar" aria-label="Werkzeuge">
      <button
        v-for="t in tools"
        :key="t.id"
        type="button"
        class="tool"
        :class="{ active: tool === t.id }"
        :title="t.label"
        :aria-label="t.label"
        :aria-pressed="tool === t.id"
        :data-test="`tool-${t.id}`"
        @click="tool = t.id"
      >
        <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true">
          <path v-if="t.id === 'SELECT'" d="M6 3 L6 19 L10 15 L13 21 L15.5 20 L12.5 14 L18 14 Z" fill="#334155" />
          <circle v-else-if="t.id === 'PLAYER_A'" cx="12" cy="12" r="8" fill="#2563eb" stroke="#fff" stroke-width="2" />
          <circle v-else-if="t.id === 'PLAYER_B'" cx="12" cy="12" r="8" fill="#dc2626" stroke="#fff" stroke-width="2" />
          <path v-else-if="t.id === 'CONE'" d="M12 4 L19 19 L5 19 Z" fill="#f97316" />
          <g v-else-if="t.id === 'BALL'"><circle cx="12" cy="12" r="7" fill="#fff" stroke="#111" stroke-width="1.5" /><circle cx="12" cy="12" r="2.5" fill="#111" /></g>
          <rect v-else-if="t.id === 'MINIGOAL'" x="5" y="8" width="14" height="8" fill="none" stroke="#334155" stroke-width="2" />
          <rect v-else-if="t.id === 'GOAL'" x="2" y="6" width="20" height="12" fill="none" stroke="#334155" stroke-width="2.5" />
          <g v-else-if="t.id === 'ARROW_PASS'"><line x1="3" y1="18" x2="18" y2="6" stroke="#334155" stroke-width="2" /><path d="M20 4 L13 6 L18 11 Z" fill="#334155" /></g>
          <g v-else-if="t.id === 'ARROW_RUN'"><line x1="3" y1="18" x2="18" y2="6" stroke="#334155" stroke-width="2" stroke-dasharray="3 2" /><path d="M20 4 L13 6 L18 11 Z" fill="#334155" /></g>
          <text v-else x="12" y="17" text-anchor="middle" font-size="15" font-weight="700" fill="#334155">T</text>
        </svg>
      </button>
      <InputText
        v-if="tool === 'TEXT'"
        v-model="textInput"
        size="small"
        maxlength="30"
        placeholder="Text, dann ins Feld tippen"
        class="text-input"
        aria-label="Text für das Textfeld"
      />
    </div>

    <svg
      ref="svg"
      :viewBox="`0 0 ${VIEW_WIDTH} ${VIEW_HEIGHT}`"
      class="field"
      :class="{ editing: !readonly, [`cursor-${tool.toLowerCase()}`]: !readonly }"
      role="img"
      :aria-label="readonly ? 'Spielfeldskizze der Übung' : 'Spielfeld zum Zeichnen'"
      data-test="field"
      @pointerdown="onBackgroundDown"
      @pointermove="onMove"
      @pointerup="onUp"
      @pointercancel="onUp"
    >
      <defs>
        <marker id="arrow-pass" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="4" markerHeight="4" orient="auto-start-reverse">
          <path d="M0 0 L10 5 L0 10 Z" fill="#ffffff" />
        </marker>
        <marker id="arrow-run" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="4" markerHeight="4" orient="auto-start-reverse">
          <path d="M0 0 L10 5 L0 10 Z" fill="#fde047" />
        </marker>
      </defs>

      <PitchMarkings :field-size="fieldSize" />

      <g v-for="(el, i) in elements" :key="i" class="el" :class="{ selected: selected === i }" :data-test="`el-${el.type}`" @pointerdown="onElementDown($event, i)">
        <!-- unsichtbare, größere Greiffläche – damit man Elemente am Handy gut mit dem Finger trifft -->
        <circle v-if="!readonly && !isArrow(el.type)" :cx="v(el).vx" :cy="v(el).vy" r="6" fill="transparent" />
        <template v-if="el.type === 'ARROW_PASS' || el.type === 'ARROW_RUN'">
          <!-- breite unsichtbare Linie, damit Pfeile leicht zu treffen sind -->
          <line :x1="v(el).vx" :y1="v(el).vy" :x2="v2(el).vx" :y2="v2(el).vy" stroke="transparent" stroke-width="5" />
          <line
            :x1="v(el).vx" :y1="v(el).vy" :x2="v2(el).vx" :y2="v2(el).vy"
            :stroke="el.type === 'ARROW_PASS' ? '#ffffff' : '#fde047'"
            stroke-width="0.9"
            :stroke-dasharray="el.type === 'ARROW_RUN' ? '2.2 1.6' : undefined"
            :marker-end="el.type === 'ARROW_PASS' ? 'url(#arrow-pass)' : 'url(#arrow-run)'"
            stroke-linecap="round"
          />
        </template>
        <g v-else-if="el.type === 'PLAYER_A' || el.type === 'PLAYER_B'">
          <circle :cx="v(el).vx" :cy="v(el).vy" r="3.4" :fill="el.type === 'PLAYER_A' ? '#2563eb' : '#dc2626'" stroke="#fff" stroke-width="0.7" />
          <text v-if="el.label" :x="v(el).vx" :y="v(el).vy + 1.3" text-anchor="middle" font-size="3.4" font-weight="700" fill="#fff">{{ el.label }}</text>
        </g>
        <path v-else-if="el.type === 'CONE'" :d="`M ${v(el).vx} ${v(el).vy - 2.4} L ${v(el).vx + 2.1} ${v(el).vy + 1.8} L ${v(el).vx - 2.1} ${v(el).vy + 1.8} Z`" fill="#f97316" stroke="#9a3412" stroke-width="0.3" />
        <g v-else-if="el.type === 'BALL'">
          <circle :cx="v(el).vx" :cy="v(el).vy" r="1.7" fill="#fff" stroke="#111" stroke-width="0.35" />
          <circle :cx="v(el).vx" :cy="v(el).vy" r="0.6" fill="#111" />
        </g>
        <rect v-else-if="el.type === 'MINIGOAL'" :x="v(el).vx - 1.2" :y="v(el).vy - 3.5" width="2.4" height="7" fill="rgba(255,255,255,0.25)" stroke="#fff" stroke-width="0.6" />
        <rect v-else-if="el.type === 'GOAL'" :x="v(el).vx - 1.6" :y="v(el).vy - 7" width="3.2" height="14" fill="rgba(255,255,255,0.25)" stroke="#fff" stroke-width="0.8" />
        <text
          v-else-if="el.type === 'TEXT'"
          :x="v(el).vx" :y="v(el).vy + 1.4"
          text-anchor="middle" font-size="4" font-weight="700" fill="#fff"
          stroke="rgba(0,0,0,0.55)" stroke-width="0.6" paint-order="stroke"
        >{{ el.label }}</text>
      </g>

      <!-- Griffe zum Verändern der Pfeilenden -->
      <template v-if="!readonly && selectedEl && isArrow(selectedEl.type) && selected !== null">
        <circle :cx="v(selectedEl).vx" :cy="v(selectedEl).vy" r="1.8" class="handle" @pointerdown="onHandleDown($event, selected, 'start')" />
        <circle :cx="v2(selectedEl).vx" :cy="v2(selectedEl).vy" r="1.8" class="handle" @pointerdown="onHandleDown($event, selected, 'end')" />
      </template>
    </svg>

    <div v-if="!readonly" class="actions">
      <span class="hint">
        <template v-if="full">Maximal {{ MAX_ELEMENTS }} Elemente erreicht.</template>
        <template v-else-if="tool === 'SELECT'">Element antippen und ziehen zum Verschieben.</template>
        <template v-else-if="tool === 'ARROW_PASS' || tool === 'ARROW_RUN'">Im Feld vom Start zum Ziel ziehen.</template>
        <template v-else>Ins Feld tippen, um es zu platzieren. Vorhandene Elemente lassen sich ziehen.</template>
      </span>
      <InputText
        v-if="canLabel && selectedEl"
        :model-value="selectedEl.label ?? ''"
        size="small"
        maxlength="30"
        :placeholder="selectedEl.type === 'TEXT' ? 'Text' : 'Nr. / Name'"
        class="label-input"
        aria-label="Beschriftung des ausgewählten Elements"
        @update:model-value="setLabel(String($event ?? ''))"
      />
      <Button v-if="selected !== null" type="button" icon="pi pi-trash" label="Entfernen" size="small" severity="danger" variant="outlined" data-test="remove" @click="removeSelected" />
      <Button v-if="elements.length" type="button" icon="pi pi-eraser" label="Alles löschen" size="small" severity="secondary" variant="text" @click="clearAll" />
    </div>
  </div>
</template>

<style scoped>
.drill-editor {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.35rem;
}
.tool {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 2.6rem;
  height: 2.6rem;
  border: 1px solid var(--p-surface-300);
  border-radius: 8px;
  background: var(--p-surface-0);
  cursor: pointer;
}
.tool.active {
  border-color: var(--p-primary-500);
  background: var(--p-primary-50);
  box-shadow: 0 0 0 2px var(--p-primary-200);
}
.text-input {
  flex: 1;
  min-width: 10rem;
}
.field {
  width: 100%;
  height: auto;
  aspect-ratio: 3 / 2;
  border-radius: 10px;
  user-select: none;
  display: block;
}
.field.editing {
  touch-action: none;
  cursor: crosshair;
}
.field.cursor-select {
  cursor: default;
}
.editing .el {
  cursor: grab;
}
.el.selected {
  filter: drop-shadow(0 0 1.2px #fde047) drop-shadow(0 0 1.2px #fde047);
}
.handle {
  fill: #fde047;
  stroke: #111;
  stroke-width: 0.3;
  cursor: move;
}
.actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.5rem;
}
.hint {
  flex: 1 1 14rem;
  font-size: 0.85rem;
  color: var(--p-text-muted-color);
}
.label-input {
  width: 9rem;
}
</style>
