<template>
  <!--
    菜单管理：根据需求，普通用户的侧边栏不显示该菜单（hidden=1），
    但管理员通过直接访问 URL 仍可使用本页进行管理。
  -->
  <div class="page-card">
    <div class="toolbar">
      <h3 style="margin:0">菜单管理（系统隐藏菜单，仅管理员可访问）</h3>
      <el-button type="primary" @click="onAdd()">新增根菜单</el-button>
    </div>

    <el-table :data="tree" row-key="id" border default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="path" label="路径" min-width="160" />
      <el-table-column prop="icon" label="图标" min-width="100" />
      <el-table-column prop="perm" label="权限码" min-width="160" />
      <el-table-column label="类型" min-width="80">
        <template #default="{row}">{{ ({D:'目录',M:'菜单',B:'按钮'})[row.type] }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" min-width="70" />
      <el-table-column label="隐藏" min-width="70">
        <template #default="{row}"><el-tag v-if="row.hidden===1" type="info">隐藏</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{row}">
          <el-button text type="primary" @click="onAdd(row)">添加子项</el-button>
          <el-button text type="primary" @click="onEdit(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="onDel(row)"><template #reference><el-button text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id?'编辑菜单':'新增菜单'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="父菜单"><el-tree-select v-model="form.parentId" :data="parentOptions" :props="{label:'name'}" check-strictly node-key="id" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="type"><el-select v-model="form.type" style="width:100%"><el-option value="D" label="目录" /><el-option value="M" label="菜单" /><el-option value="B" label="按钮" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="路径"><el-input v-model="form.path" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="图标"><el-input v-model="form.icon" placeholder="如 House" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="权限码"><el-input v-model="form.perm" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="排序"><el-input-number v-model="form.sort" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="隐藏"><el-switch v-model="form.hidden" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="onSubmit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const tree = ref([])
const dialog = ref(false); const formRef = ref()
const form = reactive({ id: null, parentId: 0, name: '', path: '', icon: '', perm: '', type: 'M', sort: 0, hidden: 0, component: '' })
const rules = { name: [{ required: true }], type: [{ required: true }] }

const parentOptions = computed(() => [{ id: 0, name: '根目录', children: tree.value }])

async function reload() { const { data } = await request.get('/menu/list'); tree.value = data }
function onAdd(parent) { Object.assign(form, { id: null, parentId: parent ? parent.id : 0, name: '', path: '', icon: '', perm: '', type: 'M', sort: 0, hidden: 0, component: '' }); dialog.value = true }
function onEdit(row) { Object.assign(form, row); dialog.value = true }
async function onSubmit() { await formRef.value.validate(); await request.post('/menu/save', form); ElMessage.success('保存成功'); dialog.value = false; reload() }
async function onDel(row) { await request.delete('/menu/' + row.id); ElMessage.success('删除成功'); reload() }
onMounted(reload)
</script>
