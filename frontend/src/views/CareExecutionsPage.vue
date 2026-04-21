<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  careExecutionApi,
  type CareExecution,
  executionStatusLabels,
  executionStatusColors,
} from '../api/careExecution'
import { carePlanApi, type CarePlan, type CareTaskType, taskTypeLabels } from '../api/carePlan'
import { residentApi, type Resident } from '../api/resident'
import { staffApi, type Staff } from '../api/staff'

const loading = ref(false)
const error = ref<string | null>(null)
const items = ref<CareExecution[]>([])
const residents = ref<Resident[]>([])
const staffList = ref<Staff[]>([])
const carePlans = ref<CarePlan[]>([])

const filterResidentId = ref<number | null>(null)
const filterDate = ref(new Date().toISOString().slice(0, 10))
const executingItem = ref<CareExecution | null>(null)
const skipItem = ref<CareExecution | null>(null)
const currentStaffId = ref<number | null>(null)

const executeForm = reactive({
  notes: '',
  systolic: null as number | null,
  diastolic: null as number | null,
  medicationDetails: '',
  rehabDetails: '',
})

const skipForm = reactive({
  reason: '',
})

const isExecuting = computed(() => executingItem.value !== null)
const isSkipping = computed(() => skipItem.value !== null)

function resetExecuteForm() {
  executingItem.value = null
  executeForm.notes = ''
  executeForm.systolic = null
  executeForm.diastolic = null
  executeForm.medicationDetails = ''
  executeForm.rehabDetails = ''
}

function resetSkipForm() {
  skipItem.value = null
  skipForm.reason = ''
}

async function loadResidents() {
  try {
    residents.value = await residentApi.list()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function loadStaff() {
  try {
    staffList.value = await staffApi.list()
    if (staffList.value.length > 0) {
      currentStaffId.value = staffList.value[0].id
    }
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function loadCarePlans() {
  try {
    carePlans.value = await carePlanApi.list()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function reload() {
  loading.value = true
  error.value = null
  try {
    items.value = await careExecutionApi.list(
      filterResidentId.value ?? undefined,
      undefined,
      undefined,
      filterDate.value
    )
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

async function generateDailyTasks() {
  loading.value = true
  error.value = null
  try {
    await careExecutionApi.generateDaily(filterResidentId.value ?? undefined, filterDate.value)
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

function startExecute(item: CareExecution) {
  executingItem.value = item
  resetExecuteForm()
}

function startSkip(item: CareExecution) {
  skipItem.value = item
  resetSkipForm()
}

async function submitExecute() {
  if (!executingItem.value || !currentStaffId.value) return

  error.value = null
  try {
    await careExecutionApi.execute(
      executingItem.value.id,
      currentStaffId.value,
      executeForm.notes.trim() || undefined,
      executeForm.systolic ?? undefined,
      executeForm.diastolic ?? undefined,
      executeForm.medicationDetails.trim() || undefined,
      executeForm.rehabDetails.trim() || undefined
    )
    resetExecuteForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function submitSkip() {
  if (!skipItem.value || !currentStaffId.value) return

  error.value = null
  try {
    await careExecutionApi.skip(skipItem.value.id, currentStaffId.value, skipForm.reason.trim() || undefined)
    resetSkipForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

function getResidentName(residentId: number): string {
  const r = residents.value.find((x) => x.id === residentId)
  return r?.name ?? `老人#${residentId}`
}

function getStaffName(staffId: number | null): string {
  if (!staffId) return '-'
  const s = staffList.value.find((x) => x.id === staffId)
  return s?.name ?? `员工#${staffId}`
}

function getCarePlan(carePlanId: number): CarePlan | undefined {
  return carePlans.value.find((p) => p.id === carePlanId)
}

function getTaskType(carePlanId: number): CareTaskType | null {
  const plan = getCarePlan(carePlanId)
  return plan?.taskType ?? null
}

function getTaskName(carePlanId: number): string {
  const plan = getCarePlan(carePlanId)
  return plan?.taskName ?? `任务#${carePlanId}`
}

function getTaskTypeColor(type: CareTaskType | null): string {
  if (!type) return '#94a3b8'
  const map: Record<CareTaskType, string> = {
    BLOOD_PRESSURE: '#f97316',
    MEDICATION: '#22c55e',
    REHABILITATION: '#3b82f6',
  }
  return map[type]
}

onMounted(() => {
  Promise.all([loadResidents(), loadStaff(), loadCarePlans()]).then(reload)
})
</script>

<template>
  <section class="page">
    <div class="header">
      <h2>护理执行记录</h2>
      <div class="header-actions">
        <select v-model="currentStaffId" class="staff-select">
          <option v-for="s in staffList" :key="s.id" :value="s.id">
            当前员工: {{ s.name }}
          </option>
        </select>
        <button class="btn ghost" @click="reload" :disabled="loading">刷新</button>
      </div>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <div class="filters card">
      <div class="filter-row">
        <label>
          <span>老人</span>
          <select v-model="filterResidentId">
            <option :value="null">全部</option>
            <option v-for="r in residents" :key="r.id" :value="r.id">
              {{ r.name }}
            </option>
          </select>
        </label>

        <label>
          <span>日期</span>
          <input v-model="filterDate" type="date" />
        </label>

        <button class="btn" @click="generateDailyTasks" :disabled="loading">生成今日任务</button>
      </div>
    </div>

    <!-- 执行表单弹窗 -->
    <div v-if="isExecuting" class="modal-overlay">
      <div class="modal card">
        <div class="modal-header">
          <h3>执行打卡</h3>
          <button class="btn tiny ghost" @click="resetExecuteForm">×</button>
        </div>
        <div class="modal-body">
          <div class="task-info">
            <p><strong>老人:</strong> {{ getResidentName(executingItem!.residentId) }}</p>
            <p><strong>任务:</strong> {{ getTaskName(executingItem!.carePlanId) }}</p>
            <p><strong>日期:</strong> {{ executingItem!.scheduledDate }}</p>
          </div>

          <form class="form" @submit.prevent="submitExecute">
            <!-- 测血压专用字段 -->
            <template v-if="getTaskType(executingItem!.carePlanId) === 'BLOOD_PRESSURE'">
              <label>
                <span>收缩压 (mmHg)</span>
                <input v-model.number="executeForm.systolic" type="number" min="60" max="250" placeholder="如 120" />
              </label>
              <label>
                <span>舒张压 (mmHg)</span>
                <input v-model.number="executeForm.diastolic" type="number" min="40" max="150" placeholder="如 80" />
              </label>
            </template>

            <!-- 服药专用字段 -->
            <template v-if="getTaskType(executingItem!.carePlanId) === 'MEDICATION'">
              <label class="full">
                <span>服药详情</span>
                <textarea v-model="executeForm.medicationDetails" maxlength="200" rows="2" placeholder="记录服药情况" />
              </label>
            </template>

            <!-- 康复专用字段 -->
            <template v-if="getTaskType(executingItem!.carePlanId) === 'REHABILITATION'">
              <label class="full">
                <span>康复详情</span>
                <textarea v-model="executeForm.rehabDetails" maxlength="200" rows="2" placeholder="记录康复训练情况" />
              </label>
            </template>

            <label class="full">
              <span>备注</span>
              <textarea v-model="executeForm.notes" maxlength="200" rows="2" placeholder="其他备注信息" />
            </label>

            <div class="actions">
              <button class="btn" type="submit">确认执行</button>
              <button class="btn ghost" type="button" @click="resetExecuteForm">取消</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 跳过表单弹窗 -->
    <div v-if="isSkipping" class="modal-overlay">
      <div class="modal card">
        <div class="modal-header">
          <h3>跳过任务</h3>
          <button class="btn tiny ghost" @click="resetSkipForm">×</button>
        </div>
        <div class="modal-body">
          <div class="task-info">
            <p><strong>老人:</strong> {{ getResidentName(skipItem!.residentId) }}</p>
            <p><strong>任务:</strong> {{ getTaskName(skipItem!.carePlanId) }}</p>
            <p><strong>日期:</strong> {{ skipItem!.scheduledDate }}</p>
          </div>

          <form class="form" @submit.prevent="submitSkip">
            <label class="full">
              <span>跳过原因</span>
              <textarea v-model="skipForm.reason" maxlength="200" rows="3" placeholder="请说明跳过原因" />
            </label>

            <div class="actions">
              <button class="btn danger" type="submit">确认跳过</button>
              <button class="btn ghost" type="button" @click="resetSkipForm">取消</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-title">任务列表</div>
      <div v-if="loading" class="muted">加载中...</div>
      <div v-else-if="items.length === 0" class="muted">
        暂无任务记录，请点击"生成今日任务"按钮创建任务。
      </div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>老人</th>
            <th>任务类型</th>
            <th>任务名称</th>
            <th>状态</th>
            <th>执行员工</th>
            <th>执行时间</th>
            <th>详情</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ getResidentName(item.residentId) }}</td>
            <td>
              <span class="badge" :style="{ background: getTaskTypeColor(getTaskType(item.carePlanId)) }">
                {{ getTaskType(item.carePlanId) ? taskTypeLabels[getTaskType(item.carePlanId)!] : '-' }}
              </span>
            </td>
            <td>{{ getTaskName(item.carePlanId) }}</td>
            <td>
              <span class="badge" :style="{ background: executionStatusColors[item.status] }">
                {{ executionStatusLabels[item.status] }}
              </span>
            </td>
            <td>{{ getStaffName(item.staffId) }}</td>
            <td>{{ item.executedAt ? item.executedAt.slice(0, 16) : '-' }}</td>
            <td class="details-cell">
              <template v-if="item.systolic && item.diastolic">
                血压: {{ item.systolic }}/{{ item.diastolic }}
              </template>
              <template v-else-if="item.medicationDetails">
                <span :title="item.medicationDetails">{{ item.medicationDetails.slice(0, 15) }}{{ item.medicationDetails.length > 15 ? '...' : '' }}</span>
              </template>
              <template v-else-if="item.rehabDetails">
                <span :title="item.rehabDetails">{{ item.rehabDetails.slice(0, 15) }}{{ item.rehabDetails.length > 15 ? '...' : '' }}</span>
              </template>
              <template v-else-if="item.notes">
                <span :title="item.notes">{{ item.notes.slice(0, 15) }}{{ item.notes.length > 15 ? '...' : '' }}</span>
              </template>
              <template v-else>-</template>
            </td>
            <td class="right">
              <button
                v-if="item.status === 'PENDING'"
                class="btn tiny"
                @click="startExecute(item)"
                :disabled="!currentStaffId"
              >
                执行
              </button>
              <button
                v-if="item.status === 'PENDING'"
                class="btn tiny danger"
                @click="startSkip(item)"
                :disabled="!currentStaffId"
              >
                跳过
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <div class="muted" style="margin-top: 10px">说明：数据存内存，后端重启会清空。</div>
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
.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
.staff-select {
  padding: 8px 12px;
  border-radius: 10px;
  border: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(11, 18, 32, 0.35);
  color: #e7eefc;
  outline: none;
}
.filters {
  margin-bottom: 12px;
}
.filter-row {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  flex-wrap: wrap;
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
  box-sizing: border-box;
}
.full {
  grid-column: 1 / -1;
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
.details-cell {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.muted {
  color: rgba(231, 238, 252, 0.7);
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
.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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
/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal {
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.modal-header h3 {
  margin: 0;
}
.task-info {
  padding: 10px;
  background: rgba(11, 18, 32, 0.35);
  border-radius: 10px;
  margin-bottom: 12px;
}
.task-info p {
  margin: 4px 0;
  font-size: 14px;
}
@media (max-width: 980px) {
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
