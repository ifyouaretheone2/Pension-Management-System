import { api } from './http'

export type Activity = {
  id: number
  title: string
  location: string
  startTime: string
  endTime: string
  organizerStaffId: number | null
  participantResidentIds: number[]
}

export type ActivityUpsert = Omit<Activity, 'id'>

export const activityApi = {
  list: () => api<Activity[]>('/api/activities'),
  create: (payload: ActivityUpsert) =>
    api<Activity>('/api/activities', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: ActivityUpsert) =>
    api<Activity>(`/api/activities/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  remove: (id: number) => api<void>(`/api/activities/${id}`, { method: 'DELETE' }),
}

