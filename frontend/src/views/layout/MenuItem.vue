<!-- 递归渲染菜单项 -->
<template>
  <el-sub-menu v-if="item.children && item.children.length" :index="item.path || String(item.id)">
    <template #title>
      <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
      <span>{{ item.name }}</span>
    </template>
    <menu-item v-for="c in item.children" :key="c.id" :item="c" />
  </el-sub-menu>
  <el-menu-item v-else :index="item.path">
    <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
    <template #title>{{ item.name }}</template>
  </el-menu-item>
</template>

<script setup>
defineProps({ item: { type: Object, required: true } })
</script>
