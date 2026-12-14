import { api } from './client'
import type { AgeGroup, FieldSize, Topic } from './library'

export interface PublicExercise {
  id: number
  title: string
  topic: Topic
  ageGroup: AgeGroup
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize
  durationMinutes: number | null
  variantCount: number
  hasVideo: boolean
  hasDiagram: boolean
  ownerName: string
  likeCount: number
  dislikeCount: number
  copyCount: number
  createdAt: string
}

export interface DiscoverPage {
  items: PublicExercise[]
  total: number
  page: number
  size: number
}

export interface DiscoverFilters {
  q?: string
  topic?: Topic | null
  age?: AgeGroup | null
  players?: number | null
  field?: FieldSize | null
  /** 'neu' (Standard) oder 'beliebt' */
  sort?: 'neu' | 'beliebt'
}

/** Öffentliche Übungen suchen; leere Filter werden nicht mitgeschickt. */
export async function discover(filters: DiscoverFilters, page = 0, size = 20): Promise<DiscoverPage> {
  const params: Record<string, string | number> = { page, size }
  if (filters.q?.trim()) params.q = filters.q.trim()
  if (filters.topic) params.topic = filters.topic
  if (filters.age) params.age = filters.age
  if (filters.players) params.players = filters.players
  if (filters.field) params.field = filters.field
  if (filters.sort === 'beliebt') params.sort = 'beliebt'
  return (await api.get<DiscoverPage>('/discover', { params })).data
}
