<template>
  <div class="page-card">
    <div class="search-bar">
      <el-select v-model="planId" placeholder="选择计划" filterable style="width:280px" @change="load">
        <el-option v-for="p in plans" :key="p.id" :value="p.id" :label="p.name" />
      </el-select>
      <el-button type="primary" @click="load" :loading="loading">预测</el-button>
    </div>
    <el-alert v-if="result?.message" :title="result.message" type="info" show-icon style="margin-bottom:12px" />
    <div v-if="result?.predict !== undefined && result.predict !== null" class="result-card">
      <div class="row">
        <div class="item"><div class="label">下一周期预测产量</div><div class="value">{{ result.predict }} <span class="unit">kg</span></div></div>
        <div class="item"><div class="label">回归公式</div><div class="value formula">{{ result.formula }}</div></div>
      </div>
    </div>
    <div ref="chartRef" style="width:100%;height:420px"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const plans = ref([])
const planId = ref(null)
const result = ref(null)
const loading = ref(false)
const chartRef = ref()
let chart = null

async function load() {
  if (!planId.value) return ElMessage.warning('请选择计划')
  loading.value = true
  result.value = null
  try {
    const { data } = await request.get('/analysis/predict', { params: { planId: planId.value } })
    result.value = data || { message: '暂无预测结果' }
    if (data?.predict == null && !data?.message) {
      ElMessage.warning('该计划暂无足够采收记录用于预测')
      return
    }
    const hist = data.history || []
    const xs = hist.map((_, i) => '第' + (i+1) + '次')
    const ys = hist.map(r => r.weight)
    const series = [{ name: '历史产量', type: 'bar', data: ys, itemStyle: { color: '#1F6F4A' }, barMaxWidth: 32 }]
    if (data.predict != null) {
      xs.push('预测')
      series[0].data = [...ys, { value: data.predict, itemStyle: { color: '#2C7BE5' } }]
    }
    chart.setOption({
      tooltip: {}, grid: { left: 50, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: xs }, yAxis: { type: 'value', name: 'kg' },
      series
    })
  } catch (e) {
    ElMessage.error(e?.msg || e?.message || '预测失败，请稍后再试')
  } finally { loading.value = false }
}
function resize() { chart?.resize() }
onMounted(async () => {
  chart = echarts.init(chartRef.value); window.addEventListener('resize', resize)
  try {
    const { data } = await request.get('/plan/list')
    plans.value = (data || []).filter(p => p && p.id)
    if (plans.value.length && !planId.value) {
      planId.value = plans.value[0].id
      await load()
    }
  } catch (e) { /* ignore */ }
})
onBeforeUnmount(() => { window.removeEventListener('resize', resize); chart?.dispose() })
</script>

<style scoped>
.result-card { background: #F7FAF8; border-left: 3px solid #1F6F4A; padding: 14px; border-radius: 6px; margin-bottom: 14px; }
.result-card .row { display: flex; gap: 60px; }
.item .label { font-size: 12px; color: #6B7785; }
.item .value { font-size: 24px; font-weight: 600; color: #1F6F4A; }
.item .value.formula { font-size: 16px; color: #2C7BE5; font-family: monospace; }
.item .unit { font-size: 14px; color: #6B7785; }
</style>
