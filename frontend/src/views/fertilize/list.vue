<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 肥料/操作员" clearable @keyup.enter="reload" />
      <el-select v-model="q.planId" placeholder="所属计划" clearable filterable>
        <el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" />
      </el-select>
      <el-select v-model="q.type" placeholder="肥料类型" clearable>
        <el-option v-for="t in types" :key="t" :value="t" :label="t" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="onAdd">新增施肥</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="planName" label="所属计划" min-width="160" />
      <el-table-column prop="fertName" label="肥料" min-width="120" />
      <el-table-column prop="fertType" label="类型" min-width="100" />
      <el-table-column prop="dosage" label="用量(kg)" min-width="100" />
      <el-table-column prop="method" label="方式" min-width="100" />
      <el-table-column prop="operator" label="操作员" min-width="100" />
      <el-table-column label="施肥时间" min-width="160"><template #default="{row}">{{ $fmt(row.fertTime) }}</template></el-table-column>
      <el-table-column prop="effect" label="效果" min-width="160" show-overflow-tooltip />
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

    <el-dialog v-model="dialog" :title="form.id?'编辑施肥':'新增施肥'" width="640px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="24"><el-form-item label="所属计划" prop="planId">
            <el-select v-model="form.planId" filterable style="width:100%"><el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" /></el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="肥料" prop="fertName"><el-input v-model="form.fertName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="fertType"><el-select v-model="form.fertType" style="width:100%"><el-option v-for="t in types" :key="t" :value="t" :label="t" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="用量(kg)"><el-input-number v-model="form.dosage" :min="0" :step="0.1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="方式"><el-select v-model="form.method" style="width:100%"><el-option v-for="m in ['滴灌','喷施','撒施','穴施','冲施']" :key="m" :value="m" :label="m" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="操作员"><el-input v-model="form.operator" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="施肥时间" prop="fertTime"><el-date-picker v-model="form.fertTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="效果记录"><el-input type="textarea" :rows="2" v-model="form.effect" /></el-form-item></el-col>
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
import { ElMessage } from 'element-plus'

const types = ['基肥','追肥','叶面肥','有机肥']
const q = reactive({ current: 1, size: 10, keyword: '', planId: '', type: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const plans = ref([])
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, planId: '', fertName: '', fertType: '', dosage: 0, method: '', operator: '', fertTime: '', effect: '' })
const rules = { planId: [{ required: true }], fertName: [{ required: true }], fertType: [{ required: true }], fertTime: [{ required: true }] }

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/fertilize/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function reset() { Object.assign(q, { current:1, size:10, keyword:'', planId:'', type:'' }); reload() }
function onAdd() { Object.assign(form, { id: null, planId: plans.value[0]?.id, fertName: '', fertType: types[0], dosage: 0, method: '滴灌', operator: '', fertTime: '', effect: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/fertilize/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/fertilize/' + row.id); ElMessage.success('删除成功'); reload() }

onMounted(async () => {
  const { data } = await request.get('/plan/list'); plans.value = data
  reload()
})
</script>
