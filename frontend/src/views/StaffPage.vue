<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { staffApi, type Staff, type StaffUpsert } from '../api/staff'

const loading = ref(false)
const error = ref<string | null>(null)
const items = ref<Staff[]>([])

const editingId = ref<number | null>(null)
const form = reactive<StaffUpsert>({
  name: '',
  role: '护工',
  phone: '',
  onDuty: true,
})

const isEditing = computed(() => editingId.value !== null)

function resetForm() {
  editingId.value = null
  form.name = ''
  form.role = '护工'
  form.phone = ''
  form.onDuty = true
}

async function reload() {
  loading.value = true
  error.value = null
  try {
    items.value = await staffApi.list()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

function startEdit(s: Staff) {
  editingId.value = s.id
  form.name = s.name
  form.role = s.role
  form.phone = s.phone
  form.onDuty = s.onDuty
}

async function submit() {
  error.value = null
  try {
    if (editingId.value === null) {
      await staffApi.create({ ...form })
    } else {
      await staffApi.update(editingId.value, { ...form })
    }
    resetForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该员工吗？')) return
  error.value = null
  try {
    await staffApi.remove(id)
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
      <h2>员工管理</h2>
      <button class="btn ghost" @click="reload" :disabled="loading">刷新</button>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <div class="grid">
      <div class="card">
        <div class="card-title">{{ isEditing ? '编辑员工' : '新增员工' }}</div>
        <form class="form" @submit.prevent="submit">
          <label>
            <span>姓名</span>
            <input v-model="form.name" required maxlength="50" />
          </label>
          <label>
            <span>岗位</span>
            <input v-model="form.role" required maxlength="30" />
          </label>
          <label>
            <span>电话</span>
            <input v-model="form.phone" required maxlength="30" />
          </label>
          <label class="row">
            <span>在岗</span>
            <input v-model="form.onDuty" type="checkbox" />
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
              <th>姓名</th>
              <th>岗位</th>
              <th>电话</th>
              <th>在岗</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in items" :key="s.id">
              <td>{{ s.id }}</td>
              <td>{{ s.name }}</td>
              <td>{{ s.role }}</td>
              <td>{{ s.phone }}</td>
              <td>{{ s.onDuty ? '是' : '否' }}</td>
              <td class="right">
                <button class="btn tiny ghost" @click="startEdit(s)">编辑</button>
                <button class="btn tiny danger" @click="remove(s.id)">删除</button>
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
.row {
  grid-template-columns: 1fr auto;
  align-items: center;
}
input[type='checkbox'] {
  width: 18px;
  height: 18px;
}
input {
  width: 100%;
  padding: 10px 10px;
  border-radius: 12px;
  border: 1px solid rgba(231, 238, 252, 0.12);
  background: rgba(11, 18, 32, 0.35);
  color: #e7eefc;
  outline: none;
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

