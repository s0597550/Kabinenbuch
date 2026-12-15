import { api } from './client'
import type { Diagram } from '../utils/diagram'

export type Visibility = 'PRIVATE' | 'PUBLIC'
export type Topic =
  | 'AUFWAERMEN' | 'PASSSPIEL' | 'BALLKONTROLLE' | 'DRIBBLING' | 'TORABSCHLUSS' | 'ZWEIKAMPF'
  | 'UMSCHALTSPIEL' | 'PRESSING' | 'SPIELAUFBAU' | 'SPIELFORM' | 'KOORDINATION' | 'KONDITION' | 'TORWART'
export type AgeGroup = 'U7' | 'U9' | 'U11' | 'U13' | 'U15' | 'U17' | 'U19' | 'SENIOREN' | 'ALLE'
export type FieldSize = 'VIERTEL' | 'HALB' | 'GANZ'
export type MaterialType =
  | 'HUETCHEN' | 'BALL' | 'MINITOR' | 'TOR' | 'LEIBCHEN' | 'STANGE' | 'KOORDINATIONSLEITER' | 'RINGE'

export interface Folder {
  id: number
  name: string
  description: string | null
  visibility: Visibility
  exerciseCount: number
  createdAt: string
  updatedAt: string
}

export interface FolderInput {
  name: string
  description?: string | null
}

export interface Material {
  type: MaterialType
  quantity: number
}

export interface Variant {
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize | null
  description: string
}

export type Platform = 'YOUTUBE' | 'INSTAGRAM'

export interface MediaLink {
  url: string
  platform: Platform
  videoId: string | null
}

export interface ExerciseInput {
  folderId: number
  title: string
  description: string | null
  topic: Topic
  ageGroup: AgeGroup
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize
  durationMinutes: number | null
  materials: Material[]
  variants: Variant[]
  /** Eingegebene Adressen (YouTube/Instagram); das Backend prüft und normalisiert sie. */
  mediaLinks: string[]
  /** Spielfeldskizze aus dem Übungsersteller; null = keine Skizze */
  diagram: Diagram | null
  /** Optional: passender DFB-Trainingsdialog */
  trainingDialogId?: number | null
}

/** Kurzinfo zum zugeordneten DFB-Trainingsdialog */
export interface DialogRef {
  id: number
  number: number
  title: string
}

export interface Exercise extends Omit<ExerciseInput, 'mediaLinks'> {
  id: number
  mediaLinks: MediaLink[]
  folderName: string
  visibility: Visibility
  trainingDialog?: DialogRef | null
  ownerId?: number
  ownerName: string
  ownerAvatarUrl?: string | null
  own: boolean
  likeCount: number
  dislikeCount: number
  copyCount: number
  /** eigene Bewertung: 1, -1 oder null */
  myRating: 1 | -1 | null
  basedOnId: number | null
  basedOnTitle: string | null
  basedOnOwnerName: string | null
  createdAt: string
  updatedAt: string
}

export interface ExerciseSummary {
  id: number
  folderId: number
  title: string
  topic: Topic
  ageGroup: AgeGroup
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize
  durationMinutes: number | null
  visibility: Visibility
  variantCount: number
}

// ---------- Ordner ----------

export async function listFolders(): Promise<Folder[]> {
  return (await api.get<Folder[]>('/folders')).data
}

export async function getFolder(id: number): Promise<Folder> {
  return (await api.get<Folder>(`/folders/${id}`)).data
}

export async function createFolder(input: FolderInput): Promise<Folder> {
  return (await api.post<Folder>('/folders', input)).data
}

export async function updateFolder(id: number, input: FolderInput): Promise<Folder> {
  return (await api.put<Folder>(`/folders/${id}`, input)).data
}

export async function setFolderVisibility(id: number, visibility: Visibility): Promise<Folder> {
  return (await api.patch<Folder>(`/folders/${id}/visibility`, { visibility })).data
}

export async function deleteFolder(id: number): Promise<void> {
  await api.delete(`/folders/${id}`)
}

// ---------- Übungen ----------

export async function listExercises(folderId: number): Promise<ExerciseSummary[]> {
  return (await api.get<ExerciseSummary[]>('/exercises', { params: { folderId } })).data
}

export async function getExercise(id: number): Promise<Exercise> {
  return (await api.get<Exercise>(`/exercises/${id}`)).data
}

export async function createExercise(input: ExerciseInput): Promise<Exercise> {
  return (await api.post<Exercise>('/exercises', input)).data
}

export async function updateExercise(id: number, input: ExerciseInput): Promise<Exercise> {
  return (await api.put<Exercise>(`/exercises/${id}`, input)).data
}

export async function setExerciseVisibility(id: number, visibility: Visibility): Promise<Exercise> {
  return (await api.patch<Exercise>(`/exercises/${id}/visibility`, { visibility })).data
}

export async function deleteExercise(id: number): Promise<void> {
  await api.delete(`/exercises/${id}`)
}

// ---------- Community ----------

export interface RatingSummary {
  likeCount: number
  dislikeCount: number
  myRating: 1 | -1 | null
}

export async function rateExercise(id: number, value: 1 | -1): Promise<RatingSummary> {
  return (await api.put<RatingSummary>(`/exercises/${id}/rating`, { value })).data
}

export async function removeRating(id: number): Promise<RatingSummary> {
  return (await api.delete<RatingSummary>(`/exercises/${id}/rating`)).data
}

/** Übernimmt eine öffentliche Übung als private Kopie in einen eigenen Ordner. */
export async function copyExercise(id: number, folderId: number): Promise<Exercise> {
  return (await api.post<Exercise>(`/exercises/${id}/copy`, { folderId })).data
}
