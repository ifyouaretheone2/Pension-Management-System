<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  carePlanApi,
  type CarePlan,
  type CarePlanUpsert,
  type CareTaskType,
  type DayOfWeek,
  dayOfWeekLabels,
  frequencyTypeLabels,
  taskTypeLabels,
} from '../api/carePlan'
import { residentApi, type Resident } from '../api/resident'

const loading = ref(false)
const error = ref<string | null>(null)
const items = ref<CarePlan[]>([])
const residents = ref<Resident[]>([])

const editingId = ref<number | null>(null)
const form = reactive<CarePlanUpsert>({
  residentId: 0,
  taskType: 'BLOOD_PRESSURE',
  taskName: '',
  description: '',
  frequency: 'DAILY',
  scheduledDays: [],
  scheduledTime: '08:00',
  active: true,
})

const isEditing = computed(() => editingId.value !== null)

function resetForm() {
  editingId.value = null
  form.residentId = residents.value.length > 0 ? residents.value[0].id : 0
  form.taskType = 'BLOOD_PRESSURE'
  form.taskName = ''
  form.description = ''
  form.frequency = 'DAILY'
  form.scheduledDays = []
  form.scheduledTime = '08:00'
  form.active = true
}

async function loadResidents() {
  try {
    residents.value = await residentApi.list()
    if (residents.value.length > 0) {
      form.residentId = residents.value[0].id
    }
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function reload() {
  loading.value = true
  error.value = null
  try {
    items.value = await carePlanApi.list()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

function startEdit(p: CarePlan) {
  editingId.value = p.id
  form.residentId = p.residentId
  form.taskType = p.taskType
  form.taskName = p.taskName
  form.description = p.description ?? ''
  form.frequency = p.frequency
  form.scheduledDays = p.scheduledDays ?? []
  form.scheduledTime = p.scheduledTime
  form.active = p.active
}

async function submit() {
  error.value = null
  const payload: CarePlanUpsert = {
    ...form,
    description: form.description?.trim() ? form.description : null,
    scheduledDays: form.frequency === 'WEEKLY' && form.scheduledDays?.length ? form.scheduledDays : null,
  }
  try {
    if (editingId.value === null) {
      await carePlanApi.create(payload)
    } else {
      await carePlanApi.update(editingId.value, payload)
    }
    resetForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该护理计划吗？')) return
  error.value = null
  try {
    await carePlanApi.remove(id)
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

function toggleDay(day: DayOfWeek) {
  if (!form.scheduledDays) {
    form.scheduledDays = []
  }
  const idx = form.scheduledDays.indexOf(day)
  if (idx > -1) {
    form.scheduledDays.splice(idx, 1)
  } else {
    form.scheduledDays.push(day)
  }
}

function getResidentName(residentId: number): string {
  const r = residents.value.find((x) => x.id === residentId)
  return r?.name ?? `老人#${residentId}`
}

function getTaskTypeColor(type: CareTaskType): string {
  const map: Record<CareTaskType, string> = {
    BLOOD_PRESSURE: '#f97316',
    MEDICATION: '#22c55e',
    REHABILITATION: '#3b82f6',
  }
  return map[type]
}

onMounted(() => {
  loadResidents().then(reload)
})
</script>

<template>
  <section class="page">
    <div class="header">
      <h2>护理计划管理</h2>
      <button class="btn ghost" @click="reload" :disabled="loading">刷新</button>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <div class="grid">
      <div class="card">
        <div class="card-title">{{ isEditing ? '编辑计划' : '新增计划' }}</div>
        <form class="form" @submit.prevent="submit">
          <label>
            <span>老人</span>
            <select v-model="form.residentId" required>
              <option v-for="r in residents" :key="r.id" :value="r.id">
                {{ r.name }} ({{ r.roomNo }})
              </option>
            </select>
          </label>

          <label>
            <span>任务类型</span>
            <select v-model="form.taskType" required>
              <option value="BLOOD_PRESSURE">测血压</option>
              <option value="MEDICATION">服药</option>
              <option value="REHABILITATION">康复</option>
            </select>
          </label>

          <label class="full">
            <span>任务名称</span>
            <input v-model="form.taskName" required maxlength="100" placeholder="如：每日测血压" />
          </label>

          <label class="full">
            <span>描述</span>
            <textarea v-model="form.description" maxlength="200" rows="2" placeholder="任务详细描述" />
          </label>

          <label>
            <span>频率</span>
            <select v-model="form.frequency" required>
              <option value="DAILY">每日</option>
              <option value="WEEKLY">每周</option>
            </select>
          </label>

          <label v-if="form.frequency === 'WEEKLY'" class="full">
            <span>执行日</span>
            <div class="day-checks">
              <label
                v-for="day in [
                  'MONDAY',
                  'TUESDAY',
                  'WEDNESDAY',
                  'THURSDAY',
                  'FRIDAY',
                  'SATURDAY',
                  'SUNDAY',
                ] as DayOfWeek[]"
                :key="day"
                class="day-check"
              >
                <input type="checkbox" :checked="form.scheduledDays?.includes(day)" @change="toggleDay(day)" />
                <span>{{ dayOfWeekLabels[day] }}</span>
              </label>
            </div>
          </label>

          <label>
            <span>计划时间</span>
            <input v-model="form.scheduledTime" type="time" required />
          </label>

          <label>
            <span>状态</span>
            <select v-model="form.active">
              <option :value="true">启用</option>
              <option :value="false">停用</option>
            </select>
          </label>

          <div class="actions">
            <button class="btn" type="submit">{{ isEditing ? '保存' : '新增' }}</button>
            <button class="btn ghost" type="button" @click="resetForm">清空</button>
          </div>
        </form>
      </div>

      <div class="card">
        <div class="card-title">计划列表</div>
        <div v-if="loading" class="muted">加载中...</div>
        <table v-else class="table">
          <thead>
            <tr>
              <th>老人</th>
              <th>类型</th>
              <th>任务名</th>
              <th>频率</th>
              <th>时间</th>
              <th>状态</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="p in items" :key="p.id">
              <td>{{ getResidentName(p.residentId) }}</td>
              <td>
                <span class="badge" :style="{ background: getTaskTypeColor(p.taskType) }">
                  {{ taskTypeLabels[p.taskType] }}
                </span>
              </td>
              <td>{{ p.taskName }}</td>
              <td>
                {{ frequencyTypeLabels[p.frequency] }}
                <span v-if="p.frequency === 'WEEKLY' && p.scheduledDays?.length" class="muted small">
                  ({{ p.scheduledDays.map((d) => dayOfWeekLabels[d]).join(',') }})
                </span>
              </td>
              <td>{{ p.scheduledTime }}</td>
              <td>
                <span class="badge" :style="{ background: p.active ? '#4ade80' : '#94a3b8' }">
                  {{ p.active ? '启用' : '停用' }}
                </span>
              </td>
              <td class="right">
                <button class="btn tiny ghost" @click="startEdit(p)">编辑</button>
                <button class="btn tiny danger" @click="remove(p.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="muted" style="margin-top: 10px">说明：数据存内存，后端重启会清空。</div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.page h2 {
  margin: 0;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.grid {
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 14px;
}
.card {
  border: 1px solid rgba(231, 238, 252, 0.12);
  border-radius: 14px;
  padding: 14px;
  background: rgba(255, 255, 255, 0.03);
}
.card-title {
  font-weight: 700;
  margin-bottom: 10px;
}
.alert {
  border: 1px solid rgba(248, 113, 113, 0.5);
  background: rgba(248, 113, 113, 0.12);
  color: #ffe3e3;
  padding: 10px 12px;
  border-radius: 12px;
  margin-bottom: 12px;
}
.form {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
label {
  display: grid;
  gap: 6px;
}
label span {
  font-size: 12px;
  color: rgba(231, 238, 252, 0.8);
}
input,
select,
textarea {
  width: 100%;
  padding: 10px 10px;
  border-radius: 12px;
  border: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(11, 18, 32, 0.35);
  color: #e7eefc;
  outline: none;
}
.full {
  grid-column: 1 / -1;
}
.day-checks {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.day-check {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 8px;
  background: rgba(11, 18, 32, 0.35);
  border-radius: 8px;
  cursor: pointer;
}
.day-check span {
  font-size: 12px;
  color: #e7eefc;
}
.actions {
  grid-column: 1 / -1;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 4px;
}
.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}
th,
td {
  border-bottom: 1px solid rgba(231, 238, 252, 0.12);
  padding: 10px 8px;
  text-align: left;
  vertical-align: top;
}
th {
  color: rgba(231, 238, 252, 0.8);
  font-weight: 600;
}
.right {
  text-align: right;
  white-space: nowrap;
}
.muted {
  color: rgba(231, 238, 252, 0.7);
}
.muted.small {
  font-size: 11px;
}
.badge {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  color: #0b1220;
}
.btn {
  border: 1px solid rgba(96, 165, 250, 0.45);
  background: rgba(96, 165, 250, 0.22);
  color: #fff;
  padding: 10px 12px;
  border-radius: 12px;
  cursor: pointer;
}
.btn.ghost {
  background: transparent;
}
.btn.danger {
  border-color: rgba(248, 113, 113, 0.55);
  background: rgba(248, 113, 113, 0.18);
}
.btn.tiny {
  padding: 6px 9px;
  border-radius: 10px;
  font-size: 12px;
}
@media (max-width: 980px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
