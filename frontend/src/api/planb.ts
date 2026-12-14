import { api } from './client'
import type { AgeGroup, FieldSize, Material, Topic, Variant } from './library'

export interface PlanBRequest {
  players: number
  topic?: Topic | null
  field?: FieldSize | null
  /** verfügbares Material; weglassen = Material nicht prüfen */
  materials?: Material[] | null
  includePublic?: boolean
}

export interface PlanBMatch {
  id: number
  title: string
  topic: Topic
  ageGroup: AgeGroup
  minPlayers: number
  maxPlayers: number
  fieldSize: FieldSize
  durationMinutes: number | null
  ownerName: string
  own: boolean
  likeCount: number
  /** DIRECT = passt wie geplant, VARIANT = passt mit Variante */
  matchType: 'DIRECT' | 'VARIANT'
  neededField: FieldSize
  variantNumber: number | null
  variant: Variant | null
}

export async function findPlanB(request: PlanBRequest): Promise<PlanBMatch[]> {
  return (await api.post<PlanBMatch[]>('/planb', request)).data
}
