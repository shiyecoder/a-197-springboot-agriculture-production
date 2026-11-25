<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 账号/昵称/手机" clearable @keyup.enter="reload" />
      <el-select v-model="q.roleId" placeholder="角色" clearable>
        <el-option v-for="r in roles" :key="r.id" :value="r.id" :label="r.name" />
      </el-select>
      <el-select v-model="q.status" placeholder="状态" clearable>
        <el-option :value="1" label="正常" /><el-option :value="0" label="禁用" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="onAdd">新增用户</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column label="头像" width="70">
        <template #default="{row}"><el-avatar :src="row.avatar" :size="36">{{ (row.nickname||'U')[0] }}</el-avatar></template>
      </el-table-column>
      <el-table-column prop="username" label="账号" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="phone" label="手机" min-width="130" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column label="性别" min-width="70"><template #default="{row}">{{ row.gender===1?'男':row.gender===2?'女':'-' }}</template></el-table-column>
      <el-table-column label="角色" min-width="160">
        <template #default="{row}">
          <el-tag v-for="rid in (roleMap[row.id]||[])" :key="rid" size="small" style="margin-right:4px">
            {{ roleName(rid) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" min-width="80">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'info'">{{ row.status===1?'正常':'禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160"><template #default="{row}">{{ $fmt(row.createTime) }}</template></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{row}">
          <el-button text type="primary" @click="onEdit(row)">编辑</el-button>
          <el-button text type="primary" @click="onReset(row)">重置密码</el-button>
          <el-popconfirm title="确认删除？" @confirm="onDel(row)"><template #reference><el-button text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="q.current" v-model:page-size="q.size" :total="total"
        :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" @change="reload" />
    </div>

    <el-dialog v-model="dialog" :title="form.id?'编辑用户':'新增用户'" width="640px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="账号" prop="username"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="昵称" prop="nickname"><el-input v-model="form.nickname" /></el-form-item></el-col>
          <el-col v-if="!form.id" :span="12"><el-form-item label="初始密码"><el-input v-model="form.password" placeholder="默认 123456" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="性别"><el-select v-model="form.gender" style="width:100%"><el-option :value="1" label="男" /><el-option :value="2" label="女" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="角色"><el-checkbox-group v-model="form.roleIds"><el-checkbox v-for="r in roles" :key="r.id" :label="r.id">{{ r.name }}</el-checkbox></el-checkbox-group></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="简介"><el-input type="textarea" :rows="2" v-model="form.intro" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="onSubmit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const q = reactive({ current: 1, size: 10, keyword: '', roleId: '', status: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const roles = ref([]); const roleMap = ref({})
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, username: '', password: '', nickname: '', phone: '', email: '', gender: 1, status: 1, intro: '', roleIds: [] })
const rules = { username: [{ required: true }], nickname: [{ required: true }] }

function roleName(id) { return roles.value.find(r => r.id === id)?.name || id }

async function reload() {
  loading.value = true
  try {
    const { data } = await request.get('/user/page', { params: q })
    list.value = data.records; total.value = data.total; roleMap.value = data.roleMap || {}
  } finally { loading.value = false }
}
function reset() { Object.assign(q, { current:1, size:10, keyword:'', roleId:'', status:'' }); reload() }
function onAdd() { Object.assign(form, { id: null, username: '', password: '123456', nickname: '', phone: '', email: '', gender: 1, status: 1, intro: '', roleIds: [3] }); dialog.value = true }
function onEdit(row) {
  Object.assign(form, row, { roleIds: roleMap.value[row.id] || [] }); dialog.value = true
}
async function onSubmit() { await formRef.value.validate(); await request.post('/user/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/user/' + row.id); ElMessage.success('删除成功'); reload() }
async function onReset(row) {
  await ElMessageBox.confirm(`确认重置 ${row.username} 密码为 123456？`, '提示', { type: 'warning' })
  await request.post(`/user/${row.id}/reset`); ElMessage.success('已重置')
}

onMounted(async () => { const { data } = await request.get('/role/list'); roles.value = data; reload() })
</script>
