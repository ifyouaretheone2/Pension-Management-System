<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { activityApi, type Activity, type ActivityUpsert } from '../api/activity'
import { residentApi, type Resident } from '../api/resident'
import { staffApi, type Staff } from '../api/staff'

const loading = ref(false)
const error = ref<string | null>(null)

const activities = ref<Activity[]>([])
const residents = ref<Resident[]>([])
const staff = ref<Staff[]>([])

const editingId = ref<number | null>(null)
const form = reactive<ActivityUpsert>({
  title: '',
  location: '',
  startTime: new Date().toISOString().slice(0, 16),
  endTime: new Date(Date.now() + 60 * 60 * 1000).toISOString().slice(0, 16),
  organizerStaffId: null,
  participantResidentIds: [],
})

const isEditing = computed(() => editingId.value !== null)

function resetForm() {
  editingId.value = null
  form.title = ''
  form.location = ''
  form.startTime = new Date().toISOString().slice(0, 16)
  form.endTime = new Date(Date.now() + 60 * 60 * 1000).toISOString().slice(0, 16)
  form.organizerStaffId = null
  form.participantResidentIds = []
}

async function reload() {
  loading.value = true
  error.value = null
  try {
    ;[activities.value, residents.value, staff.value] = await Promise.all([
      activityApi.list(),
      residentApi.list(),
      staffApi.list(),
    ])
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

function startEdit(a: Activity) {
  editingId.value = a.id
  form.title = a.title
  form.location = a.location
  form.startTime = a.startTime.slice(0, 16)
  form.endTime = a.endTime.slice(0, 16)
  form.organizerStaffId = a.organizerStaffId
  form.participantResidentIds = [...a.participantResidentIds]
}

function residentName(id: number) {
  return residents.value.find((r) => r.id === id)?.name ?? `#${id}`
}

function staffName(id: number | null) {
  if (id === null) return '无'
  return staff.value.find((s) => s.id === id)?.name ?? `#${id}`
}

async function submit() {
  error.value = null
  const payload: ActivityUpsert = {
    ...form,
    organizerStaffId: form.organizerStaffId ?? null,
    participantResidentIds: [...form.participantResidentIds],
    startTime: form.startTime.length === 16 ? `${form.startTime}:00` : form.startTime,
    endTime: form.endTime.length === 16 ? `${form.endTime}:00` : form.endTime,
  }
  try {
    if (editingId.value === null) {
      await activityApi.create(payload)
    } else {
      await activityApi.update(editingId.value, payload)
    }
    resetForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该活动吗？')) return
  error.value = null
  try {
    await activityApi.remove(id)
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

onMounted(reload)
</script>

<template>
  <section class="page">
    <div class="header">
      <h2>活动管理</h2>
      <button class="btn ghost" @click="reload" :disabled="loading">刷新</button>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <div class="grid">
      <div class="card">
        <div class="card-title">{{ isEditing ? '编辑活动' : '新增活动' }}</div>
        <form class="form" @submit.prevent="submit">
          <label class="full">
            <span>标题</span>
            <input v-model="form.title" required maxlength="80" placeholder="如 晨间太极" />
          </label>
          <label class="full">
            <span>地点</span>
            <input v-model="form.location" required maxlength="80" placeholder="如 一楼活动室" />
          </label>
          <label>
            <span>开始时间</span>
            <input v-model="form.startTime" type="datetime-local" required />
          </label>
          <label>
            <span>结束时间</span>
            <input v-model="form.endTime" type="datetime-local" required />
          </label>
          <label class="full">
            <span>组织者（员工）</span>
            <select v-model.number="form.organizerStaffId">
              <option :value="null">无</option>
              <option v-for="s in staff" :key="s.id" :value="s.id">{{ s.name }}（{{ s.role }}）</option>
            </select>
          </label>
          <label class="full">
            <span>参与老人</span>
            <select v-model="form.participantResidentIds" multiple size="6">
              <option v-for="r in residents" :key="r.id" :value="r.id">
                {{ r.name }}（{{ r.roomNo }}）
              </option>
            </select>
          </label>

          <div class="actions">
            <button class="btn" type="submit">{{ isEditing ? '保存' : '新增' }}</button>
            <button class="btn ghost" type="button" @click="resetForm">清空</button>
          </div>
        </form>
      </div>

      <div class="card">
        <div class="card-title">列表</div>
        <div v-if="loading" class="muted">加载中...</div>
        <table v-else class="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>标题</th>
              <th>地点</th>
              <th>时间</th>
              <th>组织者</th>
              <th>参与老人</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="a in activities" :key="a.id">
              <td>{{ a.id }}</td>
              <td>{{ a.title }}</td>
              <td>{{ a.location }}</td>
              <td>
                <div>{{ a.startTime.replace('T', ' ') }}</div>
                <div class="muted">~ {{ a.endTime.replace('T', ' ') }}</div>
              </td>
              <td>{{ staffName(a.organizerStaffId) }}</td>
              <td>
                <div class="chips">
                  <span v-for="rid in a.participantResidentIds" :key="rid" class="chip">
                    {{ residentName(rid) }}
                  </span>
                </div>
              </td>
              <td class="right">
                <button class="btn tiny ghost" @click="startEdit(a)">编辑</button>
                <button class="btn tiny danger" @click="remove(a.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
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
select {
  width: 100%;
  padding: 10px 10px;
  border-radius: 12px;
  border: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(11, 18, 32, 0.35);
  color: #e7eefc;
  outline: none;
}
select[multiple] {
  padding: 8px;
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
.muted {
  color: rgba(231, 238, 252, 0.7);
}
.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.chip {
  border: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(255, 255, 255, 0.04);
  padding: 3px 8px;
  border-radius: 999px;
  font-size: 12px;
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

