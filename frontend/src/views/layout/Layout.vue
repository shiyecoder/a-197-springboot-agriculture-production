<!--
  主框架布局：左侧菜单 + 顶栏 + 主内容
  菜单根据 useUserStore.menus 动态渲染（已在后端过滤 hidden=1）
-->
<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside :width="collapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span v-if="!collapse">🌱 设施农业智慧平台</span>
        <span v-else>🌱</span>
      </div>
      <el-scrollbar class="menu-scroll" :wrap-style="{ height: 'calc(100vh - 56px)' }">
        <el-menu :default-active="active" :collapse="collapse" router background-color="#1F2A36" text-color="#C9D2DA" active-text-color="#fff">
          <menu-item v-for="m in us.menus" :key="m.id" :item="m" />
          <!-- 数据大屏（新窗口打开） -->
          <el-sub-menu index="screen">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>数据大屏</span>
            </template>
            <el-menu-item index="screen-prod" @click="openScreen('production')">
              <el-icon><DataLine /></el-icon><span>生产运营大屏</span>
            </el-menu-item>
            <el-menu-item index="screen-env" @click="openScreen('environment')">
              <el-icon><Sunrise /></el-icon><span>环境监控大屏</span>
            </el-menu-item>
            <el-menu-item index="screen-alert" @click="openScreen('alert')">
              <el-icon><Warning /></el-icon><span>报警与设备大屏</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="header">
        <div class="left">
          <el-icon class="collapse-btn" @click="collapse = !collapse">
            <Fold v-if="!collapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :src="avatarUrl" :size="32">{{ (us.user?.nickname || 'U')[0] }}</el-avatar>
              <span class="name">{{ us.user?.nickname }}</span>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { Fold, Expand, CaretBottom, Monitor, DataLine, Sunrise, Warning } from '@element-plus/icons-vue'
import MenuItem from './MenuItem.vue'

const us = useUserStore()
const route = useRoute()
const router = useRouter()
const collapse = ref(false)
const active = computed(() => route.path)
const avatarUrl = computed(() => us.user?.avatar || '')

function openScreen(name) {
  // 在新标签页打开大屏
  const url = `${location.origin}${location.pathname}#/screen/${name}`
  window.open(url, '_blank', 'noopener')
}

function onCommand(c) {
  if (c === 'logout') {
    ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' }).then(() => {
      us.clear(); router.push('/login')
    })
  } else if (c === 'profile') router.push('/profile')
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #1F2A36; transition: width .2s; height: 100vh; display: flex; flex-direction: column; }
.aside :deep(.menu-scroll) { flex: 1; min-height: 0; }
.aside :deep(.menu-scroll .el-scrollbar__bar.is-vertical) { width: 4px; }
.aside :deep(.menu-scroll .el-scrollbar__thumb) { background: rgba(201, 210, 218, .35); }
.aside .logo { color: #fff; height: 56px; display: flex; align-items: center; justify-content: center; font-weight: 600; font-size: 16px; background: #182230; }
.header { background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,0.04); display: flex; justify-content: space-between; align-items: center; padding: 0 16px; }
.header .left { display: flex; align-items: center; gap: 16px; }
.collapse-btn { font-size: 20px; cursor: pointer; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.user-info .name { color: #2C3A47; font-size: 14px; }
.main { background: #F4F6F9; padding: 16px; }
.el-menu { border-right: none; }
</style>
