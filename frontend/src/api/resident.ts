import { api } from './http'

export type Resident = {
  id: number
  name: string
  gender: string
  age: number
  roomNo: string
  contactName: string
  contactPhone: string
  healthNotes: string | null
  checkInDate: string
}

export type ResidentUpsert = Omit<Resident, 'id'> & { healthNotes?: string | null }

export const residentApi = {
  list: () => api<Resident[]>('/api/residents'),
  create: (payload: ResidentUpsert) =>
    api<Resident>('/api/residents', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: ResidentUpsert) =>
    api<Resident>(`/api/residents/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  remove: (id: number) => api<void>(`/api/residents/${id}`, { method: 'DELETE' }),
}

