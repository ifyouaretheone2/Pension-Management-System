import { api } from './http'

export type CareTaskType = 'BLOOD_PRESSURE' | 'MEDICATION' | 'REHABILITATION'
export type FrequencyType = 'DAILY' | 'WEEKLY'
export type DayOfWeek = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'

export type CarePlan = {
  id: number
  residentId: number
  taskType: CareTaskType
  taskName: string
  description: string | null
  frequency: FrequencyType
  scheduledDays: DayOfWeek[] | null
  scheduledTime: string
  active: boolean
}

export type CarePlanUpsert = Omit<CarePlan, 'id'>

export const carePlanApi = {
  list: (residentId?: number, activeOnly?: boolean) => {
    const params = new URLSearchParams()
    if (residentId) params.set('residentId', String(residentId))
    if (activeOnly) params.set('activeOnly', 'true')
    const query = params.toString()
    return api<CarePlan[]>(`/api/care-plans${query ? '?' + query : ''}`)
  },

  get: (id: number) => api<CarePlan>(`/api/care-plans/${id}`),

  create: (payload: CarePlanUpsert) =>
    api<CarePlan>('/api/care-plans', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  update: (id: number, payload: CarePlanUpsert) =>
    api<CarePlan>(`/api/care-plans/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),

  remove: (id: number) =>
    api<void>(`/api/care-plans/${id}`, {
      method: 'DELETE',
    }),
}

export const taskTypeLabels: Record<CareTaskType, string> = {
  BLOOD_PRESSURE: '测血压',
  MEDICATION: '服药',
  REHABILITATION: '康复',
}

export const frequencyTypeLabels: Record<FrequencyType, string> = {
  DAILY: '每日',
  WEEKLY: '每周',
}

export const dayOfWeekLabels: Record<DayOfWeek, string> = {
  MONDAY: '周一',
  TUESDAY: '周二',
  WEDNESDAY: '周三',
  THURSDAY: '周四',
  FRIDAY: '周五',
  SATURDAY: '周六',
  SUNDAY: '周日',
}
