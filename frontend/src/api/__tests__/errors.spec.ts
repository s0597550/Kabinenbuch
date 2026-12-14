import { describe, expect, it } from 'vitest'
import { AxiosError, type AxiosResponse } from 'axios'
import { errorMessage } from '../errors'

function axiosErrorWith(status: number, data: unknown): AxiosError {
  const error = new AxiosError('Request failed')
  error.response = { status, data } as AxiosResponse
  return error
}

describe('errorMessage', () => {
  it('liest die Meldung eines fachlichen Fehlers', () => {
    const error = axiosErrorWith(409, { status: 409, message: 'Benutzername ist bereits vergeben' })
    expect(errorMessage(error)).toBe('Benutzername ist bereits vergeben')
  })

  it('fasst Validierungsfehler zusammen', () => {
    const error = axiosErrorWith(400, {
      violations: [{ message: 'Passwort fehlt' }, { message: 'Anzeigename fehlt' }],
    })
    expect(errorMessage(error)).toBe('Passwort fehlt · Anzeigename fehlt')
  })

  it('erkennt ein nicht erreichbares Backend', () => {
    expect(errorMessage(new AxiosError('Network Error'))).toBe('Server nicht erreichbar. Läuft das Backend?')
  })

  it('nutzt den Standardtext bei unbekannten Fehlern', () => {
    expect(errorMessage(new Error('x'), 'Standard')).toBe('Standard')
  })
})
