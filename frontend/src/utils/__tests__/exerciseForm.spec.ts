import { describe, expect, it } from 'vitest'
import { validateExercise } from '../exerciseForm'
import type { ExerciseInput } from '../../api/library'

function valid(): ExerciseInput {
  return {
    folderId: 1,
    title: 'Passdreieck',
    description: null,
    topic: 'PASSSPIEL',
    ageGroup: 'U13',
    minPlayers: 10,
    maxPlayers: 14,
    fieldSize: 'HALB',
    durationMinutes: 15,
    materials: [{ type: 'HUETCHEN', quantity: 8 }],
    variants: [{ minPlayers: 8, maxPlayers: 9, fieldSize: null, description: 'Zwei Dreiecke' }],
    mediaLinks: [],
    diagram: null,
  }
}

describe('validateExercise', () => {
  it('akzeptiert eine vollständige Übung', () => {
    expect(validateExercise(valid())).toEqual([])
  })

  it('verlangt einen Titel', () => {
    expect(validateExercise({ ...valid(), title: '   ' })).toContain('Bitte einen Titel eingeben.')
  })

  it('erkennt min > max', () => {
    expect(validateExercise({ ...valid(), minPlayers: 15, maxPlayers: 10 }))
      .toContain('Minimale Spielerzahl darf nicht größer als die maximale sein.')
  })

  it('erkennt doppeltes Material', () => {
    const input = { ...valid(), materials: [{ type: 'BALL' as const, quantity: 4 }, { type: 'BALL' as const, quantity: 2 }] }
    expect(validateExercise(input)).toContain('Jede Materialart darf nur einmal vorkommen.')
  })

  it('prüft Varianten einzeln mit Nummer', () => {
    const input = { ...valid(), variants: [{ minPlayers: 9, maxPlayers: 6, fieldSize: null, description: '' }] }
    const errors = validateExercise(input)
    expect(errors).toContain('Variante 1: Bitte beschreiben, was sich ändert.')
    expect(errors).toContain('Variante 1: Spielerzahl prüfen (von ≤ bis).')
  })
})
