import type { ExerciseInput } from '../api/library'

/**
 * Prüft das Übungsformular im Browser, damit Nutzer sofort Feedback bekommen.
 * Das Backend prüft dieselben Regeln noch einmal (serverseitige Validierung).
 * Liefert eine Liste verständlicher Fehlermeldungen; leer = alles in Ordnung.
 */
export function validateExercise(input: Partial<ExerciseInput>): string[] {
  const errors: string[] = []

  if (!input.folderId) errors.push('Bitte einen Ordner auswählen.')
  if (!input.title?.trim()) errors.push('Bitte einen Titel eingeben.')
  if (!input.topic) errors.push('Bitte ein Thema auswählen.')
  if (!input.ageGroup) errors.push('Bitte eine Altersklasse auswählen.')
  if (!input.fieldSize) errors.push('Bitte eine Platzgröße auswählen.')

  const min = input.minPlayers ?? 0
  const max = input.maxPlayers ?? 0
  if (min < 1 || max < 1 || min > 40 || max > 40) {
    errors.push('Spielerzahl muss zwischen 1 und 40 liegen.')
  } else if (min > max) {
    errors.push('Minimale Spielerzahl darf nicht größer als die maximale sein.')
  }

  const materials = input.materials ?? []
  const types = materials.map((m) => m.type)
  if (new Set(types).size !== types.length) {
    errors.push('Jede Materialart darf nur einmal vorkommen.')
  }
  if (materials.some((m) => !m.type || m.quantity < 1)) {
    errors.push('Bei jedem Material Art und Anzahl (mindestens 1) angeben.')
  }

  ;(input.variants ?? []).forEach((v, i) => {
    const nr = i + 1
    if (!v.description?.trim()) errors.push(`Variante ${nr}: Bitte beschreiben, was sich ändert.`)
    if (v.minPlayers < 1 || v.maxPlayers < 1 || v.minPlayers > v.maxPlayers) {
      errors.push(`Variante ${nr}: Spielerzahl prüfen (von ≤ bis).`)
    }
  })

  return errors
}
