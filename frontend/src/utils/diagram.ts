/**
 * Datenmodell und reine Hilfsfunktionen des Übungserstellers.
 * Koordinaten sind Prozentwerte (0–100) relativ zum Spielfeld – so sieht die Skizze
 * auf Laptop und Handy gleich aus. Das Backend prüft dieselben Grenzen.
 */

export type DiagramElementType =
  | 'PLAYER_A' | 'PLAYER_B' | 'CONE' | 'BALL' | 'GOAL' | 'MINIGOAL' | 'ARROW_PASS' | 'ARROW_RUN' | 'TEXT'

export interface DiagramElement {
  type: DiagramElementType
  x: number
  y: number
  x2?: number
  y2?: number
  label?: string
}

export interface Diagram {
  version: 1
  elements: DiagramElement[]
}

export const MAX_ELEMENTS = 80

/** Seitenverhältnis des Zeichenbereichs (Breite : Höhe = 3 : 2) */
export const VIEW_WIDTH = 150
export const VIEW_HEIGHT = 100

export function emptyDiagram(): Diagram {
  return { version: 1, elements: [] }
}

export function isArrow(type: DiagramElementType): boolean {
  return type === 'ARROW_PASS' || type === 'ARROW_RUN'
}

export function clamp(value: number, min = 0, max = 100): number {
  return Math.min(max, Math.max(min, value))
}

export function round1(value: number): number {
  return Math.round(value * 10) / 10
}

/** Prozentkoordinate → Zeichenkoordinate */
export function toView(x: number, y: number): { vx: number; vy: number } {
  return { vx: (x / 100) * VIEW_WIDTH, vy: (y / 100) * VIEW_HEIGHT }
}

/** Zeichenkoordinate → Prozentkoordinate (auf das Feld begrenzt, eine Nachkommastelle) */
export function toPercent(vx: number, vy: number): { x: number; y: number } {
  return {
    x: round1(clamp((vx / VIEW_WIDTH) * 100)),
    y: round1(clamp((vy / VIEW_HEIGHT) * 100)),
  }
}

export function createElement(type: DiagramElementType, x: number, y: number, label?: string): DiagramElement {
  const el: DiagramElement = { type, x: round1(clamp(x)), y: round1(clamp(y)) }
  if (isArrow(type)) {
    el.x2 = el.x
    el.y2 = el.y
  }
  if (type === 'TEXT') {
    el.label = (label?.trim() || 'Text').slice(0, 30)
  } else if (label?.trim()) {
    el.label = label.trim().slice(0, 30)
  }
  return el
}

/**
 * Verschiebt ein Element um (dx, dy) Prozentpunkte. Pfeile werden als Ganzes verschoben
 * und so begrenzt, dass beide Enden im Feld bleiben.
 */
export function moveElement(el: DiagramElement, dx: number, dy: number): DiagramElement {
  if (isArrow(el.type) && el.x2 !== undefined && el.y2 !== undefined) {
    const minX = Math.min(el.x, el.x2)
    const maxX = Math.max(el.x, el.x2)
    const minY = Math.min(el.y, el.y2)
    const maxY = Math.max(el.y, el.y2)
    const ddx = clamp(dx, -minX, 100 - maxX)
    const ddy = clamp(dy, -minY, 100 - maxY)
    return {
      ...el,
      x: round1(el.x + ddx), y: round1(el.y + ddy),
      x2: round1(el.x2 + ddx), y2: round1(el.y2 + ddy),
    }
  }
  return { ...el, x: round1(clamp(el.x + dx)), y: round1(clamp(el.y + dy)) }
}

/** Ein Pfeil zählt erst ab einer Mindestlänge – sonst war es nur ein Antippen. */
export function arrowLongEnough(el: DiagramElement, minLength = 3): boolean {
  if (el.x2 === undefined || el.y2 === undefined) return false
  return Math.hypot(el.x2 - el.x, el.y2 - el.y) >= minLength
}

/** Für das Speichern: leere Skizze = keine Skizze. */
export function toPayload(diagram: Diagram | null): Diagram | null {
  return diagram && diagram.elements.length > 0 ? diagram : null
}
