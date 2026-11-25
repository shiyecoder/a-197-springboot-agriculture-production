<template>
  <div class="page-card">
    <div class="search-bar">
      <el-select v-model="planId" placeholder="选择计划" filterable style="width:280px" @change="load">
        <el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" />
      </el-select>
      <el-button type="primary" @click="load" :loading="loading">生成报告</el-button>
      <el-button type="success" :disabled="!report" @click="onExport">导出 HTML / PDF</el-button>
    </div>

    <div v-if="report">
      <h3>计划信息</h3>
      <el-descriptions border :column="2">
        <el-descriptions-item label="编号">{{ report.plan.code }}</el-descriptions-item>
        <el-descriptions-item label="名称">{{ report.plan.name }}</el-descriptions-item>
        <el-descriptions-item label="大棚">{{ report.plan.gh_name }}</el-descriptions-item>
        <el-descriptions-item label="作物">{{ report.plan.crop_name }}</el-descriptions-item>
        <el-descriptions-item label="周期">{{ $fmt(report.plan.start_date,'YYYY-MM-DD') }} ~ {{ $fmt(report.plan.end_date,'YYYY-MM-DD') }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ report.plan.leader }}</el-descriptions-item>
      </el-descriptions>

      <h3>环境平均</h3>
      <el-descriptions border :column="4">
        <el-descriptions-item label="温度">{{ report.envAvg.tempAvg }} ℃</el-descriptions-item>
        <el-descriptions-item label="湿度">{{ report.envAvg.humiAvg }} %</el-descriptions-item>
        <el-descriptions-item label="光照">{{ report.envAvg.lightAvg }} lux</el-descriptions-item>
        <el-descriptions-item label="CO2">{{ report.envAvg.co2Avg }} ppm</el-descriptions-item>
      </el-descriptions>

      <h3>产量统计</h3>
      <el-descriptions border :column="2">
        <el-descriptions-item label="总产量">{{ report.yield.total }} kg</el-descriptions-item>
        <el-descriptions-item label="采收次数">{{ report.yield.batch }}</el-descriptions-item>
      </el-descriptions>

      <h3>施肥记录</h3>
      <el-table :data="report.ferts" stripe>
        <el-table-column prop="fert_name" label="肥料" min-width="120" />
        <el-table-column prop="fert_type" label="类型" min-width="100" />
        <el-table-column prop="dosage" label="用量(kg)" min-width="100" />
        <el-table-column label="施肥时间" min-width="160"><template #default="{row}">{{ $fmt(row.fert_time) }}</template></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const plans = ref([])
const planId = ref(null)
const report = ref(null)
const loading = ref(false)

async function load() {
  if (!planId.value) return ElMessage.warning('请选择计划')
  loading.value = true
  try { const { data } = await request.get('/analysis/report', { params: { planId: planId.value } }); report.value = data }
  finally { loading.value = false }
}
function onExport() {
  if (!planId.value) return ElMessage.warning('请选择计划')
  const token = localStorage.getItem('token') || ''
  // 用 fetch 带 token 下载，避免 a 标签丢 header
  fetch(`/api/analysis/report/export?planId=${planId.value}`, { headers: { Authorization: 'Bearer ' + token } })
    .then(r => r.blob())
    .then(blob => {
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `分析报告_${report.value?.plan?.name || planId.value}.html`
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('已下载，浏览器打开后可"打印 → 另存为 PDF"')
    })
    .catch(() => ElMessage.error('导出失败'))
}
onMounted(async () => { const { data } = await request.get('/plan/list'); plans.value = data })
</script>

<style scoped>
h3 { margin: 18px 0 10px; color: #1F6F4A; border-left: 3px solid #1F6F4A; padding-left: 8px; }
</style>
