import { describe, expect, it } from 'vitest'
import { FIELD_SIZE_LABELS, playersLabel, toOptions } from '../labels'

describe('labels', () => {
  it('formatiert Spielerbereiche', () => {
    expect(playersLabel(8, 12)).toBe('8–12 Spieler')
    expect(playersLabel(10, 10)).toBe('10 Spieler')
  })

  it('erzeugt Auswahloptionen in fester Reihenfolge', () => {
    expect(toOptions(FIELD_SIZE_LABELS)).toEqual([
      { value: 'VIERTEL', label: 'Viertelplatz' },
      { value: 'HALB', label: 'Halber Platz' },
      { value: 'GANZ', label: 'Ganzer Platz' },
    ])
  })
})
