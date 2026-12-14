import { isAxiosError } from 'axios'

interface Violation {
  field?: string
  message: string
}

/**
 * Wandelt Fehlerantworten des Backends in eine verständliche Meldung um.
 * - fachliche Fehler: { status, message }
 * - Validierungsfehler (Bean Validation): { violations: [{ message }] }
 */
export function errorMessage(error: unknown, fallback = 'Etwas ist schiefgelaufen. Bitte versuche es erneut.'): string {
  if (!isAxiosError(error)) {
    return fallback
  }
  if (!error.response) {
    return 'Server nicht erreichbar. Läuft das Backend?'
  }
  const data = error.response.data as { message?: string; violations?: Violation[] } | undefined
  if (data?.violations?.length) {
    return data.violations.map((v) => v.message).join(' · ')
  }
  if (data?.message) {
    return data.message
  }
  return fallback
}
