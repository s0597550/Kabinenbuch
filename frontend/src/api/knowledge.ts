import { api } from './client'
import type { Topic } from './library'
import type { PublicExercise } from './discover'

/** Ein DFB-Trainingsdialog (eigene Zusammenfassung mit Link zur offiziellen Quelle). */
export interface TrainingDialog {
  id: number
  number: number
  title: string
  /** ISO-Datum (JJJJ-MM-TT), falls bekannt */
  heldOn: string | null
  /** z. B. „Herbst 2025“, wenn kein genaues Datum bekannt ist */
  period: string | null
  summary: string
  keyPoints: string[]
  topic: Topic | null
  audience: string | null
  sourceUrl: string | null
  /** Anzahl öffentlicher Übungen, die Trainer diesem Dialog zugeordnet haben */
  exerciseCount: number
}

export interface TrainingDialogDetail {
  dialog: TrainingDialog
  exercises: PublicExercise[]
}

export interface TrainingDialogInput {
  number: number
  title: string
  heldOn: string | null
  period: string | null
  summary: string
  /** eine Kernidee pro Zeile */
  keyPoints: string | null
  topic: Topic | null
  audience: string | null
  sourceUrl: string | null
}

export interface PhilosophySection {
  id: number
  position: number
  title: string
  body: string
  sourceUrl: string | null
}

export interface PhilosophySectionInput {
  position: number
  title: string
  body: string
  sourceUrl: string | null
}

export async function listDialogs(q?: string, topic?: Topic | null): Promise<TrainingDialog[]> {
  const params: Record<string, string> = {}
  if (q?.trim()) params.q = q.trim()
  if (topic) params.topic = topic
  return (await api.get<TrainingDialog[]>('/knowledge/dialogs', { params })).data
}

export async function getDialog(id: number): Promise<TrainingDialogDetail> {
  return (await api.get<TrainingDialogDetail>(`/knowledge/dialogs/${id}`)).data
}

export async function createDialog(input: TrainingDialogInput): Promise<TrainingDialog> {
  return (await api.post<TrainingDialog>('/knowledge/dialogs', input)).data
}

export async function updateDialog(id: number, input: TrainingDialogInput): Promise<TrainingDialog> {
  return (await api.put<TrainingDialog>(`/knowledge/dialogs/${id}`, input)).data
}

export async function deleteDialog(id: number): Promise<void> {
  await api.delete(`/knowledge/dialogs/${id}`)
}

export async function listPhilosophy(): Promise<PhilosophySection[]> {
  return (await api.get<PhilosophySection[]>('/knowledge/philosophy')).data
}

export async function createSection(input: PhilosophySectionInput): Promise<PhilosophySection> {
  return (await api.post<PhilosophySection>('/knowledge/philosophy', input)).data
}

export async function updateSection(id: number, input: PhilosophySectionInput): Promise<PhilosophySection> {
  return (await api.put<PhilosophySection>(`/knowledge/philosophy/${id}`, input)).data
}

export async function deleteSection(id: number): Promise<void> {
  await api.delete(`/knowledge/philosophy/${id}`)
}

/** „4. Mai 2026“ bzw. der Zeitraum, z. B. „Herbst 2025“. */
export function dialogDate(d: Pick<TrainingDialog, 'heldOn' | 'period'>): string {
  if (d.heldOn) {
    const [y, m, day] = d.heldOn.split('-').map(Number)
    return new Date(Date.UTC(y, m - 1, day)).toLocaleDateString('de-DE', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' })
  }
  return d.period ?? ''
}
