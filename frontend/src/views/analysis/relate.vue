<template>
  <div class="page-card">
    <div class="toolbar">
      <h3 style="margin:0">环境-产量关联分析</h3>
      <el-button @click="load" :loading="loading" type="primary">刷新分析</el-button>
    </div>
    <el-descriptions border :column="2" v-if="data" style="margin-bottom:14px">
      <el-descriptions-item label="样本数">{{ data.points?.length || 0 }}</el-descriptions-item>
      <el-descriptions-item label="温度-产量 相关系数">
        <el-tag :type="corrType(data.correlation)">{{ data.correlation }} ({{ corrLabel(data.correlation) }})</el-tag>
      </el-descriptions-item>
    </el-descriptions>
    <el-empty v-if="data && !(data.points && data.points.length)" description="暂无可分析样本（需要至少 1 个有产量的种植计划）" :image-size="100" />
    <div ref="chartRef" v-show="data && data.points && data.points.length" style="width:100%;height:480px"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const data = ref(null); const loading = ref(false); const chartRef = ref(); let chart = null

function corrLabel(r) { const a = Math.abs(r||0); if (a>0.7) return '强相关'; if (a>0.4) return '中等相关'; if (a>0.2) return '弱相关'; return '几乎无关' }
function corrType(r) { const a = Math.abs(r||0); if (a>0.7) return 'success'; if (a>0.4) return ''; if (a>0.2) return 'warning'; return 'info' }

async function load() {
  loading.value = true
  try {
    const resp = await request.get('/analysis/relate')
    data.value = resp.data
    const points = (resp.data.points || []).map(r => [Number(r.tempAvg), Number(r.total), r.name])
    if (!points.length) {
      chart?.clear()
      return
    }
    if (!chart) chart = echarts.init(chartRef.value)
    await nextTick()
    chart.resize()
    chart.setOption({
      tooltip: { formatter: p => `${p.value[2]}<br/>温度:${p.value[0]}℃<br/>产量:${p.value[1]}kg` },
      grid: { left: 60, right: 30, top: 30, bottom: 50 },
      xAxis: { type: 'value', name: '平均温度(℃)' },
      yAxis: { type: 'value', name: '总产量(kg)' },
      series: [{ type: 'scatter', symbolSize: 18, itemStyle: { color: '#1F6F4A' }, data: points }]
    })
  } catch (e) { /* keep empty state */ } finally { loading.value = false }
}
function resize() { chart?.resize() }
onMounted(() => { chart = echarts.init(chartRef.value); window.addEventListener('resize', resize); load() })
onBeforeUnmount(() => { window.removeEventListener('resize', resize); chart?.dispose() })
</script>
