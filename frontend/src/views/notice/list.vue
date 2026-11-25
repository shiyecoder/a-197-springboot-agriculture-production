<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索标题" clearable @keyup.enter="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
      <div style="flex:1"></div>
      <el-button v-if="us.canManage" type="primary" @click="onAdd">发布通知</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column label="封面" width="80">
        <template #default="{row}"><el-image v-if="row.cover" :src="row.cover" fit="cover" style="width:50px;height:50px;border-radius:4px" :preview-src-list="[row.cover]" preview-teleported /></template>
      </el-table-column>
      <el-table-column label="标题" min-width="180">
        <template #default="{row}"><el-tag v-if="row.top===1" type="danger" size="small" style="margin-right:6px">置顶</el-tag>{{ row.title }}</template>
      </el-table-column>
      <el-table-column prop="publisher" label="发布人" min-width="100" />
      <el-table-column label="发布时间" min-width="160"><template #default="{row}">{{ $fmt(row.createTime) }}</template></el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{row}">
          <el-button text type="primary" @click="onView(row)">查看</el-button>
          <el-button v-if="us.canManage" text type="primary" @click="onEdit(row)">编辑</el-button>
          <el-popconfirm v-if="us.canManage" title="确认删除？" @confirm="onDel(row)"><template #reference><el-button text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="q.current" v-model:page-size="q.size" :total="total"
        :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" @change="reload" />
    </div>

    <el-dialog v-model="dialog" :title="form.id?'编辑通知':'发布通知'" width="720px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="置顶"><el-switch v-model="form.top" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="封面"><upload-image v-model="form.cover" biz="notice" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input type="textarea" :rows="8" v-model="form.content" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="onSubmit">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="viewDialog" :title="cur.title" width="720px">
      <el-image v-if="cur.cover" :src="cur.cover" style="width:100%;max-height:300px;object-fit:cover;border-radius:6px" />
      <div style="white-space:pre-wrap;margin-top:12px;line-height:1.8">{{ cur.content }}</div>
      <div style="text-align:right;color:#6B7785;margin-top:12px">{{ cur.publisher }} · {{ $fmt(cur.createTime) }}</div>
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

const q = reactive({ current: 1, size: 10, keyword: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, title: '', content: '', top: 0, cover: '' })
const rules = { title: [{ required: true }], content: [{ required: true }] }
const viewDialog = ref(false); const cur = ref({})

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/notice/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function onAdd() { Object.assign(form, { id: null, title: '', content: '', top: 0, cover: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
function onView(row) { cur.value = row; viewDialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/notice/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/notice/' + row.id); ElMessage.success('删除成功'); reload() }
onMounted(reload)
</script>
