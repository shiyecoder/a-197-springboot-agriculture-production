<!--
  角色差异化首页：根据 useUserStore.roles 渲染不同子组件
  - ADMIN  → DashboardAdmin（系统全量数据 + 大屏入口）
  - MANAGER → DashboardManager（生产经营视角）
  - FARMER → DashboardFarmer（种植员/操作员视角）
-->
<template>
  <component :is="comp" />
</template>

<script setup>
import { computed, defineAsyncComponent } from 'vue'
import { useUserStore } from '@/stores/user'

const us = useUserStore()
const Admin = defineAsyncComponent(() => import('./admin.vue'))
const Manager = defineAsyncComponent(() => import('./manager.vue'))
const Farmer = defineAsyncComponent(() => import('./farmer.vue'))

const comp = computed(() => {
  const codes = (us.roles || []).map(r => (r.code || r).toString().toUpperCase())
  if (codes.includes('ADMIN')) return Admin
  if (codes.includes('MANAGER')) return Manager
  return Farmer
})
</script>
