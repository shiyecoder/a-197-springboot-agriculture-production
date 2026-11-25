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
  const codes = (us.roles || []).map(r => String(r.code || r).toUpperCase())
  if (codes.includes('ADMIN')) return Admin
  if (codes.includes('MANAGER')) return Manager
  return Farmer
})
</script>