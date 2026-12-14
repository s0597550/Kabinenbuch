import { api } from './client'

export interface AppInfo {
  name: string
  version: string
  status: string
}

export async function fetchInfo(): Promise<AppInfo> {
  const response = await api.get<AppInfo>('/info')
  return response.data
}
