import { describe, expect, it } from 'vitest'
import {
  arrowLongEnough, createElement, emptyDiagram, moveElement, toPayload, toPercent, toView,
} from '../diagram'

describe('diagram', () => {
  it('rechnet zwischen Prozent- und Zeichenkoordinaten um', () => {
    expect(toView(50, 50)).toEqual({ vx: 75, vy: 50 })
    expect(toPercent(75, 50)).toEqual({ x: 50, y: 50 })
  })

  it('begrenzt Positionen auf das Spielfeld', () => {
    expect(toPercent(-10, 500)).toEqual({ x: 0, y: 100 })
    expect(createElement('CONE', 120, -5)).toEqual({ type: 'CONE', x: 100, y: 0 })
  })

  it('legt Pfeile mit Start = Ende an und Text mit Beschriftung', () => {
    expect(createElement('ARROW_PASS', 10, 20)).toEqual({ type: 'ARROW_PASS', x: 10, y: 20, x2: 10, y2: 20 })
    expect(createElement('TEXT', 5, 5, '  Zone A ').label).toBe('Zone A')
    expect(createElement('TEXT', 5, 5).label).toBe('Text')
  })

  it('verschiebt Elemente und hält sie im Feld', () => {
    expect(moveElement({ type: 'BALL', x: 95, y: 50 }, 10, 0)).toEqual({ type: 'BALL', x: 100, y: 50 })
  })

  it('verschiebt Pfeile als Ganzes, ohne dass ein Ende herausfällt', () => {
    const arrow = { type: 'ARROW_RUN' as const, x: 80, y: 50, x2: 95, y2: 60 }
    expect(moveElement(arrow, 20, 0)).toEqual({ type: 'ARROW_RUN', x: 85, y: 50, x2: 100, y2: 60 })
  })

  it('verwirft zu kurze Pfeile (nur angetippt)', () => {
    expect(arrowLongEnough({ type: 'ARROW_PASS', x: 10, y: 10, x2: 11, y2: 10 })).toBe(false)
    expect(arrowLongEnough({ type: 'ARROW_PASS', x: 10, y: 10, x2: 20, y2: 10 })).toBe(true)
  })

  it('speichert eine leere Skizze als „keine Skizze“', () => {
    expect(toPayload(emptyDiagram())).toBeNull()
    expect(toPayload(null)).toBeNull()
  })
})
