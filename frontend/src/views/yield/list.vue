<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 记录员/计划" clearable @keyup.enter="reload" />
      <el-select v-model="q.planId" placeholder="所属计划" clearable filterable>
        <el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" />
      </el-select>
      <el-select v-model="q.quality" placeholder="品质" clearable>
        <el-option v-for="t in quals" :key="t" :value="t" :label="t" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="onAdd">新增产量</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="planName" label="所属计划" min-width="160" />
      <el-table-column label="采收日期" min-width="120"><template #default="{row}">{{ $fmt(row.harvestDate, 'YYYY-MM-DD') }}</template></el-table-column>
      <el-table-column prop="weight" label="产量(kg)" min-width="100" />
      <el-table-column prop="quality" label="品质" min-width="100">
        <template #default="{row}"><el-tag :type="qualType(row.quality)">{{ row.quality }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="recorder" label="记录员" min-width="100" />
      <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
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

    <el-dialog v-model="dialog" :title="form.id?'编辑产量':'新增产量'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属计划" prop="planId">
          <el-select v-model="form.planId" filterable style="width:100%"><el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" /></el-select>
        </el-form-item>
        <el-form-item label="采收日期" prop="harvestDate"><el-date-picker v-model="form.harvestDate" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="产量(kg)" prop="weight"><el-input-number v-model="form.weight" :min="0" :step="0.5" style="width:100%" /></el-form-item>
        <el-form-item label="品质"><el-select v-model="form.quality" style="width:100%"><el-option v-for="t in quals" :key="t" :value="t" :label="t" /></el-select></el-form-item>
        <el-form-item label="记录员"><el-input v-model="form.recorder" /></el-form-item>
        <el-form-item label="备注"><el-input type="textarea" :rows="2" v-model="form.remark" /></el-form-item>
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

const quals = ['优','良','合格','次']
const q = reactive({ current: 1, size: 10, keyword: '', planId: '', quality: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const plans = ref([])
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, planId: '', harvestDate: '', weight: 0, quality: '优', recorder: '', remark: '' })
const rules = { planId: [{ required: true }], harvestDate: [{ required: true }], weight: [{ required: true }] }

function qualType(q) { return ({ '优':'success','良':'primary','合格':'warning','次':'info' })[q] || '' }

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/yield/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function reset() { Object.assign(q, { current:1, size:10, keyword:'', planId:'', quality:'' }); reload() }
function onAdd() { Object.assign(form, { id: null, planId: plans.value[0]?.id, harvestDate: '', weight: 0, quality: '优', recorder: '', remark: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/yield/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/yield/' + row.id); ElMessage.success('删除成功'); reload() }

onMounted(async () => { const { data } = await request.get('/plan/list'); plans.value = data; reload() })
</script>
