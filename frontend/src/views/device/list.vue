<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 名称/编号" clearable @keyup.enter="reload" />
      <el-select v-model="q.greenhouseId" placeholder="所属大棚" clearable>
        <el-option v-for="g in ghs" :key="g.id" :value="g.id" :label="g.name" />
      </el-select>
      <el-select v-model="q.type" placeholder="设备类型" clearable>
        <el-option v-for="t in types" :key="t" :value="t" :label="t" />
      </el-select>
      <el-select v-model="q.status" placeholder="状态" clearable>
        <el-option v-for="(v,k) in DEV_STATUS" :key="k" :value="Number(k)" :label="v" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex:1"></div>
      <el-button v-if="us.canManage" type="primary" @click="onAdd">新增设备</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column label="图片" width="80">
        <template #default="{row}"><el-image v-if="row.image" :src="row.image" fit="cover" style="width:50px;height:50px;border-radius:4px" :preview-src-list="[row.image]" preview-teleported /></template>
      </el-table-column>
      <el-table-column prop="code" label="编号" min-width="120" />
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column prop="type" label="类型" min-width="120" />
      <el-table-column prop="brand" label="品牌" min-width="100" />
      <el-table-column prop="greenhouseName" label="所在大棚" min-width="120" />
      <el-table-column label="安装时间" min-width="120">
        <template #default="{row}">{{ $fmt(row.installTime, 'YYYY-MM-DD') }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="80">
        <template #default="{row}"><el-tag :type="DEV_STATUS_TYPE[row.status]||'info'">{{ DEV_STATUS[row.status]||'未知' }}</el-tag></template>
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

    <el-dialog v-model="dialog" :title="form.id?'编辑设备':'新增设备'" width="640px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="编号" prop="code"><el-input v-model="form.code" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="所在大棚" prop="greenhouseId">
            <el-select v-model="form.greenhouseId" style="width:100%"><el-option v-for="g in ghs" :key="g.id" :value="g.id" :label="g.name" /></el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="type"><el-select v-model="form.type" style="width:100%"><el-option v-for="t in types" :key="t" :value="t" :label="t" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="安装日期"><el-date-picker v-model="form.installTime" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option v-for="(v,k) in DEV_STATUS" :key="k" :value="Number(k)" :label="v" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="设备图片"><upload-image v-model="form.image" biz="device" /></el-form-item></el-col>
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
import UploadImage from '@/components/UploadImage.vue'
import { ElMessage } from 'element-plus'

const types = ['温度','湿度','光照','CO2','土壤','控制器']
const DEV_STATUS = { 1: '在线', 2: '离线', 3: '故障' }
const DEV_STATUS_TYPE = { 1: 'success', 2: 'info', 3: 'danger' }
const q = reactive({ current: 1, size: 10, keyword: '', greenhouseId: '', type: '', status: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const ghs = ref([])
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, code: '', name: '', greenhouseId: '', type: '', brand: '', image: '', installTime: '', status: 1, remark: '' })
const rules = { code: [{ required: true }], name: [{ required: true }], greenhouseId: [{ required: true }], type: [{ required: true }] }

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/device/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function reset() { Object.assign(q, { current:1, size:10, keyword:'', greenhouseId:'', type:'', status:'' }); reload() }
async function loadGhs() { const { data } = await request.get('/greenhouse/list'); ghs.value = data }
function onAdd() { Object.assign(form, { id: null, code: '', name: '', greenhouseId: ghs.value[0]?.id, type: types[0], brand: '', image: '', installTime: '', status: 1, remark: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/device/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/device/' + row.id); ElMessage.success('删除成功'); reload() }

onMounted(async () => { await loadGhs(); reload() })
</script>
