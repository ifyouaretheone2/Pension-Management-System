import { api } from './http'

export type ExecutionStatus = 'PENDING' | 'COMPLETED' | 'SKIPPED'

export type CareExecution = {
  id: number
  carePlanId: number
  residentId: number
  staffId: number | null
  scheduledDate: string
  executedAt: string | null
  status: ExecutionStatus
  notes: string | null
  systolic: number | null
  diastolic: number | null
  medicationDetails: string | null
  rehabDetails: string | null
}

export type CareExecutionUpsert = Omit<CareExecution, 'id'>

export const careExecutionApi = {
  list: (residentId?: number, staffId?: number, carePlanId?: number, date?: string) => {
    const params = new URLSearchParams()
    if (residentId) params.set('residentId', String(residentId))
    if (staffId) params.set('staffId', String(staffId))
    if (carePlanId) params.set('carePlanId', String(carePlanId))
    if (date) params.set('date', date)
    const query = params.toString()
    return api<CareExecution[]>(`/api/care-executions${query ? '?' + query : ''}`)
  },

  get: (id: number) => api<CareExecution>(`/api/care-executions/${id}`),

  create: (payload: CareExecutionUpsert) =>
    api<CareExecution>('/api/care-executions', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  generateDaily: (residentId?: number, date?: string) => {
    const params = new URLSearchParams()
    if (residentId) params.set('residentId', String(residentId))
    if (date) params.set('date', date)
    const query = params.toString()
    return api<CareExecution[]>(`/api/care-executions/generate-daily${query ? '?' + query : ''}`, {
      method: 'POST',
    })
  },

  execute: (
    id: number,
    staffId: number,
    notes?: string,
    systolic?: number,
    diastolic?: number,
    medicationDetails?: string,
    rehabDetails?: string
  ) => {
    const params = new URLSearchParams()
    params.set('staffId', String(staffId))
    if (notes) params.set('notes', notes)
    if (systolic) params.set('systolic', String(systolic))
    if (diastolic) params.set('diastolic', String(diastolic))
    if (medicationDetails) params.set('medicationDetails', medicationDetails)
    if (rehabDetails) params.set('rehabDetails', rehabDetails)
    const query = params.toString()
    return api<CareExecution>(`/api/care-executions/${id}/execute${query ? '?' + query : ''}`, {
      method: 'POST',
    })
  },

  skip: (id: number, staffId: number, reason?: string) => {
    const params = new URLSearchParams()
    params.set('staffId', String(staffId))
    if (reason) params.set('reason', reason)
    const query = params.toString()
    return api<CareExecution>(`/api/care-executions/${id}/skip${query ? '?' + query : ''}`, {
      method: 'POST',
    })
  },

  update: (id: number, payload: CareExecutionUpsert) =>
    api<CareExecution>(`/api/care-executions/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),

  remove: (id: number) =>
    api<void>(`/api/care-executions/${id}`, {
      method: 'DELETE',
    }),
}

export const executionStatusLabels: Record<ExecutionStatus, string> = {
  PENDING: '待执行',
  COMPLETED: '已完成',
  SKIPPED: '已跳过',
}

export const executionStatusColors: Record<ExecutionStatus, string> = {
  PENDING: '#facc15',
  COMPLETED: '#4ade80',
  SKIPPED: '#f87171',
}
