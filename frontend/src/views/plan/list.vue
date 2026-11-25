<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 计划/编号" clearable @keyup.enter="reload" />
      <el-select v-model="q.greenhouseId" placeholder="大棚" clearable>
        <el-option v-for="g in ghs" :key="g.id" :value="g.id" :label="g.name" />
      </el-select>
      <el-select v-model="q.cropId" placeholder="作物" clearable>
        <el-option v-for="c in crops" :key="c.id" :value="c.id" :label="c.name" />
      </el-select>
      <el-select v-model="q.status" placeholder="状态" clearable>
        <el-option :value="1" label="待开始" /><el-option :value="2" label="进行中" /><el-option :value="3" label="已结束" /><el-option :value="4" label="已取消" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button v-if="us.canManage" type="primary" @click="onAdd">新增计划</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="code" label="编号" min-width="110" />
      <el-table-column prop="name" label="计划名称" min-width="160" />
      <el-table-column prop="greenhouseName" label="大棚" min-width="120" />
      <el-table-column prop="cropName" label="作物" min-width="100" />
      <el-table-column label="周期" min-width="200">
        <template #default="{row}">{{ $fmt(row.startDate,'YYYY-MM-DD') }} ~ {{ $fmt(row.endDate,'YYYY-MM-DD') }}</template>
      </el-table-column>
      <el-table-column prop="leader" label="负责人" min-width="100" />
      <el-table-column prop="expectYield" label="预期产量(kg)" min-width="120" />
      <el-table-column label="状态" min-width="100">
        <template #default="{row}"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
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

    <el-dialog v-model="dialog" :title="form.id?'编辑计划':'新增计划'" width="680px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="form.code" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="大棚" prop="greenhouseId"><el-select v-model="form.greenhouseId" style="width:100%"><el-option v-for="g in ghs" :key="g.id" :value="g.id" :label="g.name" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="作物" prop="cropId"><el-select v-model="form.cropId" style="width:100%"><el-option v-for="c in crops" :key="c.id" :value="c.id" :label="c.name" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="开始日期" prop="startDate"><el-date-picker v-model="form.startDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="结束日期" prop="endDate"><el-date-picker v-model="form.endDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="负责人"><el-input v-model="form.leader" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="预期产量"><el-input-number v-model="form.expectYield" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-select v-model="form.status" style="width:100%"><el-option :value="1" label="待开始" /><el-option :value="2" label="进行中" /><el-option :value="3" label="已结束" /><el-option :value="4" label="已取消" /></el-select></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input type="textarea" :rows="2" v-model="form.remark" /></el-form-item></el-col>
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

const q = reactive({ current: 1, size: 10, keyword: '', greenhouseId: '', cropId: '', status: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const ghs = ref([]); const crops = ref([])
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, code: '', name: '', greenhouseId: '', cropId: '', startDate: '', endDate: '', leader: '', expectYield: 0, status: 1, remark: '' })
const rules = { code: [{ required: true }], name: [{ required: true }], greenhouseId: [{ required: true }], cropId: [{ required: true }], startDate: [{ required: true }], endDate: [{ required: true }] }

function statusText(s) { return ({1:'待开始',2:'进行中',3:'已结束',4:'已取消'})[s] || '未知' }
function statusType(s) { return ({1:'info',2:'success',3:'',4:'danger'})[s] }

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/plan/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function reset() { Object.assign(q, { current:1, size:10, keyword:'', greenhouseId:'', cropId:'', status:'' }); reload() }
function onAdd() { Object.assign(form, { id: null, code: '', name: '', greenhouseId: ghs.value[0]?.id, cropId: crops.value[0]?.id, startDate: '', endDate: '', leader: '', expectYield: 0, status: 1, remark: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/plan/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/plan/' + row.id); ElMessage.success('删除成功'); reload() }

onMounted(async () => {
  const [g, c] = await Promise.all([request.get('/greenhouse/list'), request.get('/crop/list')])
  ghs.value = g.data; crops.value = c.data
  reload()
})
</script>
