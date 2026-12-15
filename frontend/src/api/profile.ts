import { api } from './client'
import type { PublicExercise } from './discover'

/** Eigenes Profil (Einstellungen). */
export interface Profile {
  id: number
  username: string
  displayName: string
  club: string | null
  coaching: string | null
  bio: string | null
  avatarUrl: string | null
}

export interface ProfileData {
  displayName: string
  club: string | null
  coaching: string | null
  bio: string | null
}

/** Öffentliche Trainerseite. */
export interface CoachProfile {
  id: number
  displayName: string
  club: string | null
  coaching: string | null
  bio: string | null
  avatarUrl: string | null
  memberSince: string
  publicExerciseCount: number
  totalLikes: number
  exercises: PublicExercise[]
}

export async function fetchProfile(): Promise<Profile> {
  return (await api.get<Profile>('/profile')).data
}

export async function updateProfile(data: ProfileData): Promise<Profile> {
  return (await api.put<Profile>('/profile', data)).data
}

/** Lädt ein (bereits verkleinertes) Bild als Profilbild hoch. */
export async function uploadAvatar(image: Blob): Promise<Profile> {
  return (await api.put<Profile>('/profile/avatar', image, { headers: { 'Content-Type': image.type } })).data
}

export async function deleteAvatar(): Promise<Profile> {
  return (await api.delete<Profile>('/profile/avatar')).data
}

export async function fetchCoach(id: number): Promise<CoachProfile> {
  return (await api.get<CoachProfile>(`/coaches/${id}`)).data
}
