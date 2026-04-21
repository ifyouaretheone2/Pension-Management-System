import { api } from './http'

export type Staff = {
  id: number
  name: string
  role: string
  phone: string
  onDuty: boolean
}

export type StaffUpsert = Omit<Staff, 'id'>

export const staffApi = {
  list: () => api<Staff[]>('/api/staff'),
  create: (payload: StaffUpsert) =>
    api<Staff>('/api/staff', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: StaffUpsert) =>
    api<Staff>(`/api/staff/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  remove: (id: number) => api<void>(`/api/staff/${id}`, { method: 'DELETE' }),
}

