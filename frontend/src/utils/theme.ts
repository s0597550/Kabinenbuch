/**
 * Hell-/Dunkel-Modus. Die Wahl wird nur in diesem Browser gespeichert (localStorage),
 * „system“ folgt der Einstellung des Geräts.
 */
export type ThemeMode = 'hell' | 'dunkel' | 'system'

const STORAGE_KEY = 'kabinenbuch-theme'
export const DARK_CLASS = 'kb-dark'

let media: MediaQueryList | null = null

export function loadThemeMode(): ThemeMode {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    if (stored === 'hell' || stored === 'dunkel' || stored === 'system') return stored
  } catch {
    // Speicher nicht verfügbar (z. B. privater Modus) – Standard verwenden
  }
  return 'system'
}

function systemPrefersDark(): boolean {
  return typeof window !== 'undefined' && typeof window.matchMedia === 'function'
    && window.matchMedia('(prefers-color-scheme: dark)').matches
}

/** true, wenn bei diesem Modus dunkel angezeigt wird. */
export function isDark(mode: ThemeMode): boolean {
  return mode === 'dunkel' || (mode === 'system' && systemPrefersDark())
}

/** Setzt die CSS-Klasse am <html>-Element und passt die Farbe der Browserleiste an. */
export function applyTheme(mode: ThemeMode): void {
  const dark = isDark(mode)
  document.documentElement.classList.toggle(DARK_CLASS, dark)
  document.documentElement.style.colorScheme = dark ? 'dark' : 'light'
}

export function saveThemeMode(mode: ThemeMode): void {
  try {
    localStorage.setItem(STORAGE_KEY, mode)
  } catch {
    // ohne Speicher gilt die Wahl nur bis zum Neuladen
  }
  applyTheme(mode)
}

/** Beim Start: gespeicherten Modus anwenden und bei „system“ auf Änderungen des Geräts reagieren. */
export function initTheme(): void {
  applyTheme(loadThemeMode())
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function' || media) return
  media = window.matchMedia('(prefers-color-scheme: dark)')
  media.addEventListener?.('change', () => {
    if (loadThemeMode() === 'system') applyTheme('system')
  })
}
