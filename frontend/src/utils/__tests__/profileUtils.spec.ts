import { afterEach, describe, expect, it } from 'vitest'
import { centerSquare, checkImageFile } from '../image'
import { DARK_CLASS, applyTheme, isDark, loadThemeMode, saveThemeMode } from '../theme'

describe('Profilbild', () => {
  it('schneidet quadratisch aus der Bildmitte zu', () => {
    expect(centerSquare(400, 300)).toEqual({ sx: 50, sy: 0, size: 300 })
    expect(centerSquare(300, 500)).toEqual({ sx: 0, sy: 100, size: 300 })
  })

  it('nimmt nur Bilder an', () => {
    expect(checkImageFile(new File(['x'], 'a.png', { type: 'image/png' }))).toBeNull()
    expect(checkImageFile(new File(['x'], 'a.gif', { type: 'image/gif' }))).toContain('JPG')
    expect(checkImageFile(new File(['x'], 'a.pdf', { type: 'application/pdf' }))).toContain('JPG')
  })
})

describe('Hell-/Dunkelmodus', () => {
  afterEach(() => {
    localStorage.clear()
    document.documentElement.classList.remove(DARK_CLASS)
  })

  it('startet mit „wie Gerät“ und merkt sich die Wahl', () => {
    expect(loadThemeMode()).toBe('system')
    saveThemeMode('dunkel')
    expect(loadThemeMode()).toBe('dunkel')
    expect(document.documentElement.classList.contains(DARK_CLASS)).toBe(true)
  })

  it('ignoriert ungültige gespeicherte Werte', () => {
    localStorage.setItem('kabinenbuch-theme', 'lila')
    expect(loadThemeMode()).toBe('system')
  })

  it('hell ist nie dunkel', () => {
    expect(isDark('hell')).toBe(false)
    expect(isDark('dunkel')).toBe(true)
    applyTheme('hell')
    expect(document.documentElement.classList.contains(DARK_CLASS)).toBe(false)
  })
})
