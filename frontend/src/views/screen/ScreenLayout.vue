<!--
  通用大屏外壳：标题 / 时间 / 返回链接 / 滑入插槽
  - 在新标签页打开（路由 meta.fullscreen=true，独立 layout）
-->
<template>
  <div class="screen">
    <div class="scr-header">
      <div class="scr-back">
        <a @click="goBack">‹ 返回工作台</a>
      </div>
      <div class="scr-title">{{ title }}</div>
      <div class="scr-time">{{ now }}</div>
    </div>
    <div class="scr-body" :style="bodyStyle">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import '@/styles/screen.css'

const props = defineProps({
  title: { type: String, default: '' },
  bodyStyle: { type: Object, default: () => ({}) }
})
const router = useRouter()
const now = ref('')
let timer = null

function fmt() {
  const d = new Date()
  const p = n => String(n).padStart(2, '0')
  now.value = `${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}
function goBack() {
  if (window.opener) window.close()
  else router.push('/dashboard')
}
onMounted(() => { fmt(); timer = setInterval(fmt, 1000) })
onBeforeUnmount(() => clearInterval(timer))
</script>
