<!-- 大屏 2：环境监控中心 -->
<template>
  <screen-layout title="环境监控中心大屏" :body-style="{ gridTemplate: '110px 1fr 220px / repeat(12, 1fr)' }">
    <!-- 顶部 4 卡 + 5 指标 -->
    <div class="stat-row" style="grid-column: span 5; grid-template-columns: repeat(4, 1fr); gap: 10px;">
      <div class="stat-card" style="padding:8px 6px"><div class="num" style="font-size:26px">{{ d.totals?.greenhouse || 0 }}</div><div class="label" style="margin-top:2px">监测大棚</div></div>
      <div class="stat-card" style="padding:8px 6px"><div class="num" style="font-size:26px">{{ d.totals?.device || 0 }}</div><div class="label" style="margin-top:2px">采集设备</div></div>
      <div class="stat-card" style="padding:8px 6px"><div class="num" style="font-size:26px">{{ d.totals?.deviceOnline || 0 }}</div><div class="label" style="margin-top:2px">在线设备</div></div>
      <div class="stat-card" style="padding:8px 6px"><div class="num" style="font-size:24px">{{ Number(d.totals?.todayPoints || 0).toLocaleString() }}</div><div class="label" style="margin-top:2px">今日采集</div></div>
    </div>
    <div class="panel" style="grid-column: span 7; padding: 8px 12px;">
      <div class="panel-title" style="margin-bottom:4px">全棚 5 指标实时均值</div>
      <div class="metrics-grid" style="flex:1;align-content:center">
        <div class="metric-tile"><div class="mname">温度</div><div class="mval">{{ d.avgMetrics?.temp ?? '-' }}<span class="munit">℃</span></div></div>
        <div class="metric-tile"><div class="mname">湿度</div><div class="mval">{{ d.avgMetrics?.humi ?? '-' }}<span class="munit">%</span></div></div>
        <div class="metric-tile"><div class="mname">光照</div><div class="mval">{{ d.avgMetrics?.light ?? '-' }}<span class="munit">lx</span></div></div>
        <div class="metric-tile"><div class="mname">CO₂</div><div class="mval">{{ d.avgMetrics?.co2 ?? '-' }}<span class="munit">ppm</span></div></div>
        <div class="metric-tile"><div class="mname">土壤</div><div class="mval">{{ d.avgMetrics?.soil ?? '-' }}<span class="munit">%</span></div></div>
      </div>
    </div>

    <div class="panel" style="grid-column: span 8;">
      <div class="panel-title">近 24 小时各大棚温度走势</div>
      <div ref="tempRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 4;">
      <div class="panel-title">实时高温 Top5</div>
      <div class="scroll-list">
        <div class="list-item" v-for="(r, i) in d.rank?.tempHigh || []" :key="r.name">
          <div class="rank" :class="i<3?`top${i+1}`:''">{{ i+1 }}</div>
          <div>{{ r.name }}</div>
          <div style="color:#ff7a7a;font-weight:700">{{ r.v }}℃</div>
        </div>
      </div>
      <div class="panel-title" style="margin-top:10px">实时低湿 Top5</div>
      <div class="scroll-list">
        <div class="list-item" v-for="(r, i) in d.rank?.humiLow || []" :key="r.name">
          <div class="rank" :class="i<3?`top${i+1}`:''">{{ i+1 }}</div>
          <div>{{ r.name }}</div>
          <div style="color:#ffc05a;font-weight:700">{{ r.v }}%</div>
        </div>
      </div>
    </div>

    <div class="panel" style="grid-column: span 12;">
      <div class="panel-title">各大棚最新环境数据（每 5 秒刷新）</div>
      <div class="scroll-list" style="display:grid;grid-template-columns:repeat(4, 1fr);gap:10px">
        <div class="metric-tile" v-for="r in d.realtime || []" :key="r.greenhouseId" style="text-align:left">
          <div style="font-size:13px;color:#4ad6ff;font-weight:600;margin-bottom:6px">{{ r.greenhouseName }}</div>
          <div style="display:grid;grid-template-columns:repeat(5,1fr);gap:6px;font-size:11px;color:#cdebff">
            <div>温 {{ r.temperature }}℃</div>
            <div>湿 {{ r.humidity }}%</div>
            <div>光 {{ r.light }}lx</div>
            <div>CO₂ {{ r.co2 }}</div>
            <div>土 {{ r.soil }}%</div>
          </div>
        </div>
      </div>
    </div>
  </screen-layout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import ScreenLayout from './ScreenLayout.vue'

const d = ref({})
const tempRef = ref()
const charts = []
const palette = ['#4ad6ff', '#5dffa7', '#ffc05a', '#ff7a7a', '#b389ff', '#36e2c0', '#ff9b6f', '#3aafff']
let timer = null

async function load() {
  const { data } = await request.get('/screen/environment')
  d.value = data
  await nextTick()
  charts.forEach(c => c.dispose()); charts.length = 0

  // 温度多线图
  const tt = d.value.tempTrend || []
  const hours = [...new Set(tt.map(r => r.hour))].sort()
  const groups = {}
  tt.forEach(r => { (groups[r.name] = groups[r.name] || {})[r.hour] = Number(r.value) })
  const c = echarts.init(tempRef.value)
  c.setOption({
    color: palette,
    tooltip: { trigger: 'axis' },
    legend: { type: 'scroll', top: 0, textStyle: { color: '#cdebff', fontSize: 10 } },
    grid: { left: 50, right: 20, top: 35, bottom: 30 },
    xAxis: { type: 'category', data: hours, axisLabel: { color: '#87b6ff' }, axisLine: { lineStyle: { color: '#2c4d7a' } } },
    yAxis: { type: 'value', name: '℃', axisLabel: { color: '#87b6ff' }, nameTextStyle: { color: '#87b6ff' }, splitLine: { lineStyle: { color: 'rgba(74,214,255,.1)' } } },
    series: Object.keys(groups).map(name => ({
      name, type: 'line', smooth: true, symbol: 'none', lineStyle: { width: 2 },
      data: hours.map(h => groups[name][h] ?? null)
    }))
  })
  charts.push(c)
}
function resizeAll() { charts.forEach(c => c.resize()) }
onMounted(() => {
  document.title = '环境监控大屏'
  load()
  timer = setInterval(load, 5000)
  window.addEventListener('resize', resizeAll)
})
onBeforeUnmount(() => {
  clearInterval(timer); window.removeEventListener('resize', resizeAll)
  charts.forEach(c => c.dispose())
})
</script>
