<template>
  <div class="profile-wrap">
    <el-card class="card">
      <template #header><strong>个人信息</strong></template>
      <div class="avatar-line">
        <upload-image v-model="form.avatar" biz="avatar" @update:modelValue="onAvatar" />
        <div class="hint">点击更换头像（修改后顶栏即时同步）</div>
      </div>
      <el-form :model="form" label-width="80px" style="max-width:520px">
        <el-form-item label="账号"><el-input :model-value="us.user?.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio :label="1">男</el-radio><el-radio :label="2">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="简介"><el-input type="textarea" :rows="3" v-model="form.intro" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveProfile">保存信息</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card class="card">
      <template #header><strong>修改密码</strong></template>
      <el-form :model="pwd" :rules="pwdRules" ref="pwdRef" label-width="100px" style="max-width:520px">
        <el-form-item label="旧密码" prop="oldPassword"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
        <el-form-item label="确认新密码" prop="confirm"><el-input v-model="pwd.confirm" type="password" show-password /></el-form-item>
        <el-form-item><el-button type="primary" @click="savePwd">修改密码</el-button></el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import UploadImage from '@/components/UploadImage.vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const us = useUserStore()
const form = reactive({ avatar: '', nickname: '', gender: 1, phone: '', email: '', intro: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRef = ref()
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码' }],
  newPassword: [{ required: true, min: 6, message: '至少6位' }],
  confirm: [{ validator: (r,v,cb) => v === pwd.newPassword ? cb() : cb(new Error('两次输入不一致')) }]
}

onMounted(() => { Object.assign(form, us.user || {}) })

async function saveProfile() {
  const { data } = await request.post('/user/profile', form)
  us.setUser(data)  // 同步顶栏
  ElMessage.success('保存成功')
}
async function onAvatar(url) {
  await request.post('/user/avatar', { avatar: url })
  us.setUser({ ...us.user, avatar: url }) // 即时同步
  ElMessage.success('头像已更新')
}
async function savePwd() {
  await pwdRef.value.validate()
  await request.post('/user/password', pwd)
  ElMessage.success('密码已修改，请重新登录')
  setTimeout(() => { us.clear(); location.hash = '#/login' }, 800)
}
</script>

<style scoped>
.profile-wrap { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.card { background: #fff; }
.avatar-line { display: flex; align-items: flex-start; gap: 16px; margin-bottom: 16px; }
.hint { color: #6B7785; font-size: 12px; line-height: 110px; }
</style>
