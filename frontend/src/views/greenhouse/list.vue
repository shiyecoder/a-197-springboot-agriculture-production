<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 名称/编号/位置" clearable @keyup.enter="reload" />
      <el-select v-model="q.type" placeholder="类型" clearable>
        <el-option v-for="t in GH_TYPES" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="q.status" placeholder="状态" clearable>
        <el-option v-for="(v,k) in GH_STATUS" :key="k" :value="Number(k)" :label="v" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button v-if="us.canManage" type="primary" @click="onAdd">新增大棚</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="cover" label="封面" width="80">
        <template #default="{row}"><el-image :src="row.cover" fit="cover" style="width:50px;height:50px;border-radius:4px" :preview-src-list="[row.cover]" preview-teleported v-if="row.cover" /></template>
      </el-table-column>
      <el-table-column prop="code" label="编号" min-width="100" />
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column prop="type" label="类型" min-width="100" />
      <el-table-column prop="area" label="面积(㎡)" min-width="90" />
      <el-table-column prop="location" label="位置" min-width="160" show-overflow-tooltip />
      <el-table-column prop="leader" label="负责人" min-width="100" />
      <el-table-column label="状态" min-width="80">
        <template #default="{row}"><el-tag :type="GH_STATUS_TYPE[row.status]||'info'">{{ GH_STATUS[row.status]||'未知' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{row}">{{ $fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right" v-if="us.canManage">
        <template #default="{row}">
          <el-button text type="primary" @click="onEdit(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="onDel(row)"><template #reference><el-button text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="q.current" v-model:page-size="q.size" :total="total"
        :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" @change="reload" />
    </div>

    <el-dialog v-model="dialog" :title="form.id?'编辑大棚':'新增大棚'" width="640px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="form.code" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="type">
            <el-select v-model="form.type" style="width:100%">
              <el-option v-for="t in GH_TYPES" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="面积"><el-input-number v-model="form.area" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="负责人"><el-input v-model="form.leader" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option v-for="(v,k) in GH_STATUS" :key="k" :value="Number(k)" :label="v" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="位置"><el-input v-model="form.location" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="封面"><upload-image v-model="form.cover" biz="greenhouse" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="onSubmit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
const us = useUserStore()
import UploadImage from '@/components/UploadImage.vue'
import { ElMessage } from 'element-plus'

// 与 sql/init.sql 字典完全一致
const GH_TYPES = ['玻璃温室','塑料温室','连栋温室','日光温室']
const GH_STATUS = { 1: '运行中', 2: '停用', 3: '维护中' }
const GH_STATUS_TYPE = { 1: 'success', 2: 'info', 3: 'warning' }

const q = reactive({ current: 1, size: 10, keyword: '', type: '', status: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, code: '', name: '', type: '', area: 0, location: '', leader: '', status: 1, cover: '', remark: '' })
const rules = { code: [{ required: true, message: '请输入编号' }], name: [{ required: true, message: '请输入名称' }], type: [{ required: true, message: '请选择类型' }] }

async function reload() {
  loading.value = true
  try {
    const { data } = await request.get('/greenhouse/page', { params: q })
    list.value = data.records; total.value = data.total
  } finally { loading.value = false }
}
function reset() { Object.assign(q, { current: 1, size: 10, keyword: '', type: '', status: '' }); reload() }
function onAdd() { Object.assign(form, { id: null, code: '', name: '', type: '玻璃温室', area: 0, location: '', leader: '', status: 1, cover: '', remark: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() {
  await formRef.value.validate()
  await request.post('/greenhouse/save', form); ElMessage.success('保存成功'); dialog.value = false; reload()
}
async function onDel(row) { await request.delete('/greenhouse/' + row.id); ElMessage.success('删除成功'); reload() }
onMounted(reload)
</script>
