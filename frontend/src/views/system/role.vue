<template>
  <div class="page-card">
    <div class="search-bar">
      <el-input v-model="q.keyword" placeholder="搜索 名称/编码" clearable @keyup.enter="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="onAdd">新增角色</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="角色名称" min-width="140" />
      <el-table-column prop="code" label="角色编码" min-width="140" />
      <el-table-column prop="remark" label="说明" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{row}">
          <el-button text type="primary" @click="onAssign(row)">分配菜单</el-button>
          <el-button text type="primary" @click="onEdit(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="onDel(row)"><template #reference><el-button text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="q.current" v-model:page-size="q.size" :total="total"
        :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next, jumper" @change="reload" />
    </div>

    <el-dialog v-model="dialog" :title="form.id?'编辑角色':'新增角色'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编码" prop="code"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="说明"><el-input type="textarea" :rows="2" v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="onSubmit">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="assignDialog" title="分配菜单" width="500px">
      <el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :props="{ label: 'name', children: 'children' }" default-expand-all />
      <template #footer><el-button @click="assignDialog=false">取消</el-button><el-button type="primary" @click="doAssign">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const q = reactive({ current: 1, size: 10, keyword: '' })
const list = ref([]); const total = ref(0); const loading = ref(false)
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, name: '', code: '', remark: '' })
const rules = { name: [{ required: true }], code: [{ required: true }] }
const assignDialog = ref(false); const menuTree = ref([]); const treeRef = ref(); const curRole = ref(null)

async function reload() {
  loading.value = true
  try { const { data } = await request.get('/role/page', { params: q }); list.value = data.records; total.value = data.total }
  finally { loading.value = false }
}
function onAdd() { Object.assign(form, { id: null, name: '', code: '', remark: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/role/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/role/' + row.id); ElMessage.success('删除成功'); reload() }

async function onAssign(row) {
  curRole.value = row
  const [tree, mids] = await Promise.all([request.get('/menu/assign-tree'), request.get(`/role/${row.id}/menus`)])
  menuTree.value = tree.data
  assignDialog.value = true
  setTimeout(() => {
    // 仅勾选叶子，避免父子联动多余ID
    const leafIds = []
    function walk(arr) { arr.forEach(n => n.children?.length ? walk(n.children) : leafIds.push(n.id)) }
    walk(tree.data)
    treeRef.value.setCheckedKeys(mids.data.filter(id => leafIds.includes(id)))
  }, 0)
}
async function doAssign() {
  const checked = treeRef.value.getCheckedKeys().concat(treeRef.value.getHalfCheckedKeys())
  await request.post(`/role/${curRole.value.id}/menus`, { menuIds: checked })
  ElMessage.success('分配成功'); assignDialog.value = false
}
onMounted(reload)
</script>
