<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="auth-hero-top">
        <div class="auth-hero-brand">
          <div class="mark">🌱</div>
          <div class="name">SMART FARM · 设施农业智慧生产大数据平台</div>
        </div>
      </div>
      <div class="auth-hero-bottom">
        <h2>加入我们，<span class="accent">共建</span>智慧农业生态</h2>
        <p>注册即可申请加入大棚生产管理工作流，扮演农户 / 管理员 / 系统管理员等不同角色，
          协同记录种植、施肥、产量与环境监测数据。</p>
        <div class="auth-hero-tags">
          <span>· 角色权限</span>
          <span>· 数据留痕</span>
          <span>· 协同管理</span>
        </div>
      </div>
    </div>

    <div class="auth-form-wrap">
      <h1 class="auth-form-title">注册账号</h1>
      <p class="auth-form-sub">填写下列信息以创建您的工作账号（默认农户角色）</p>
      <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账号（3 位以上）" :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称" :prefix-icon="UserFilled" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" placeholder="密码（6 位以上）" type="password" :prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="confirm">
          <el-input v-model="form.confirm" placeholder="确认密码" type="password" :prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-button type="primary" class="auth-submit" :loading="loading" @click="onSubmit">注 册</el-button>
        <div class="auth-foot">
          已有账号？<router-link to="/login">去登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { User, UserFilled, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import '@/styles/auth.css'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '', confirm: '' })
const rules = {
  username: [{ required: true, min: 3, message: '账号至少 3 位' }],
  nickname: [{ required: true, message: '请输入昵称' }],
  password: [{ required: true, min: 6, message: '密码至少 6 位' }],
  confirm: [{ required: true, validator: (r,v,cb)=> v===form.password ? cb() : cb(new Error('两次密码不一致')) }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await request.post('/auth/register', { username: form.username, password: form.password, nickname: form.nickname })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally { loading.value = false }
}
</script>
