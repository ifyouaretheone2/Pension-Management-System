<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { residentApi, type Resident, type ResidentUpsert } from '../api/resident'

const loading = ref(false)
const error = ref<string | null>(null)
const items = ref<Resident[]>([])

const editingId = ref<number | null>(null)
const form = reactive<ResidentUpsert>({
  name: '',
  gender: '女',
  age: 70,
  roomNo: '',
  contactName: '',
  contactPhone: '',
  healthNotes: '',
  checkInDate: new Date().toISOString().slice(0, 10),
})

const isEditing = computed(() => editingId.value !== null)

function resetForm() {
  editingId.value = null
  form.name = ''
  form.gender = '女'
  form.age = 70
  form.roomNo = ''
  form.contactName = ''
  form.contactPhone = ''
  form.healthNotes = ''
  form.checkInDate = new Date().toISOString().slice(0, 10)
}

async function reload() {
  loading.value = true
  error.value = null
  try {
    items.value = await residentApi.list()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  } finally {
    loading.value = false
  }
}

function startEdit(r: Resident) {
  editingId.value = r.id
  form.name = r.name
  form.gender = r.gender
  form.age = r.age
  form.roomNo = r.roomNo
  form.contactName = r.contactName
  form.contactPhone = r.contactPhone
  form.healthNotes = r.healthNotes ?? ''
  form.checkInDate = r.checkInDate
}

async function submit() {
  error.value = null
  const payload: ResidentUpsert = {
    ...form,
    healthNotes: form.healthNotes?.trim() ? form.healthNotes : null,
  }
  try {
    if (editingId.value === null) {
      await residentApi.create(payload)
    } else {
      await residentApi.update(editingId.value, payload)
    }
    resetForm()
    await reload()
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e)
  }
}

async function remove(id: number) {
  if (!confirm('确定删除该老人档案吗？')) return
  error.value = null
  try {
    await residentApi.remove(id)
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
      <h2>老人档案</h2>
      <button class="btn ghost" @click="reload" :disabled="loading">刷新</button>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <div class="grid">
      <div class="card">
        <div class="card-title">{{ isEditing ? '编辑档案' : '新增档案' }}</div>
        <form class="form" @submit.prevent="submit">
          <label>
            <span>姓名</span>
            <input v-model="form.name" required maxlength="50" />
          </label>
          <label>
            <span>性别</span>
            <select v-model="form.gender" required>
              <option value="女">女</option>
              <option value="男">男</option>
            </select>
          </label>
          <label>
            <span>年龄</span>
            <input v-model.number="form.age" type="number" min="0" max="150" required />
          </label>
          <label>
            <span>房间号</span>
            <input v-model="form.roomNo" required maxlength="20" placeholder="如 A-301" />
          </label>
          <label>
            <span>联系人</span>
            <input v-model="form.contactName" required maxlength="50" />
          </label>
          <label>
            <span>联系电话</span>
            <input v-model="form.contactPhone" required maxlength="30" />
          </label>
          <label class="full">
            <span>健康备注</span>
            <textarea v-model="form.healthNotes" maxlength="200" rows="3" />
          </label>
          <label>
            <span>入住日期</span>
            <input v-model="form.checkInDate" type="date" required />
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
              <th>性别</th>
              <th>年龄</th>
              <th>房间号</th>
              <th>入住</th>
              <th>联系人</th>
              <th>电话</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in items" :key="r.id">
              <td>{{ r.id }}</td>
              <td>{{ r.name }}</td>
              <td>{{ r.gender }}</td>
              <td>{{ r.age }}</td>
              <td>{{ r.roomNo }}</td>
              <td>{{ r.checkInDate }}</td>
              <td>{{ r.contactName }}</td>
              <td>{{ r.contactPhone }}</td>
              <td class="right">
                <button class="btn tiny ghost" @click="startEdit(r)">编辑</button>
                <button class="btn tiny danger" @click="remove(r.id)">删除</button>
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

