<template>
  <div class="auth-page">
    <!-- 左侧主题插画 -->
    <div class="auth-hero">
      <div class="auth-hero-top">
        <div class="auth-hero-brand">
          <div class="mark">🌱</div>
          <div class="name">SMART FARM · 设施农业智慧生产大数据平台</div>
        </div>
      </div>
      <div class="auth-hero-bottom">
        <h2>让<span class="accent">数据</span>赋能<br/>现代设施农业生产</h2>
        <p>覆盖大棚 / 设备 / 种植 / 环境 / 报警 / 产量 全链路监管，
          实时采集温湿度·光照·CO₂·土壤数据，AI 预测产量、定位异常、辅助决策。</p>
        <div class="auth-hero-tags">
          <span>· 物联网采集</span>
          <span>· 实时监测</span>
          <span>· 智能报警</span>
          <span>· 产量预测</span>
          <span>· 多角色协同</span>
        </div>
      </div>
    </div>

    <!-- 右侧表单 -->
    <div class="auth-form-wrap">
      <h1 class="auth-form-title">欢迎登录</h1>
      <p class="auth-form-sub">请使用账号密码登录系统（默认 admin / 123456）</p>
      <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账号" :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" placeholder="密码" type="password" :prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-button type="primary" class="auth-submit" :loading="loading" @click="onSubmit">登 录</el-button>
        <div class="auth-foot">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import '@/styles/auth.css'

const us = useUserStore()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入账号' }],
  password: [{ required: true, message: '请输入密码' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await us.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* axios 已提示 */ }
  finally { loading.value = false }
}
</script>
