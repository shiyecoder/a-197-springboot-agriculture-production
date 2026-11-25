<!-- 大屏 3：报警与设备运行 -->
<template>
  <screen-layout title="报警与设备运行大屏" :body-style="{ gridTemplate: '120px 1fr 1fr / repeat(12, 1fr)' }">
    <!-- 顶部 5 卡 -->
    <div class="stat-row" style="grid-column: span 12; grid-template-columns: repeat(5, 1fr);">
      <div class="stat-card"><div class="num" style="color:#4ad6ff">{{ d.totals?.alertTotal || 0 }}</div><div class="label">累计报警</div></div>
      <div class="stat-card"><div class="num" style="color:#ffc05a">{{ d.totals?.alertPending || 0 }}</div><div class="label">未处理报警</div></div>
      <div class="stat-card"><div class="num" style="color:#ff7a7a">{{ d.totals?.alertCritical || 0 }}</div><div class="label">严重报警</div></div>
      <div class="stat-card"><div class="num">{{ d.totals?.device || 0 }}</div><div class="label">设备总数</div></div>
      <div class="stat-card"><div class="num" style="color:#ff7a7a">{{ d.totals?.deviceFault || 0 }}</div><div class="label">故障设备</div></div>
    </div>

    <div class="panel" style="grid-column: span 5;">
      <div class="panel-title">近 7 日报警趋势</div>
      <div ref="trendRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 4;">
      <div class="panel-title">实时报警流</div>
      <div class="scroll-list">
        <div class="alert-row" v-for="a in d.recent || []" :key="a.id">
          <span class="lvl" :class="`l${a.level}`">{{ a.level===1?'严重':a.level===2?'警告':'提示' }}</span>
          <div>{{ a.greenhouseName }} · {{ metricCN(a.metric) }} = <b style="color:#ff7a7a">{{ a.value }}</b></div>
          <div style="color:#87b6ff;font-size:11px">阈值 {{ a.threshold }}</div>
          <div style="color:#cdebff;font-size:11px">{{ shortTime(a.ts) }}</div>
        </div>
        <el-empty v-if="!(d.recent||[]).length" description="暂无报警" :image-size="40" />
      </div>
    </div>
    <div class="panel" style="grid-column: span 3;">
      <div class="panel-title">报警等级分布</div>
      <div ref="levelRef" class="chart"></div>
    </div>

    <div class="panel" style="grid-column: span 4;">
      <div class="panel-title">报警指标分布</div>
      <div ref="metricRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 5;">
      <div class="panel-title">各大棚报警次数</div>
      <div ref="ghRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 3;">
      <div class="panel-title">设备状态 / 类型</div>
      <div ref="devRef" class="chart" style="height:50%"></div>
      <div ref="dev2Ref" class="chart" style="height:50%"></div>
    </div>
  </screen-layout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import ScreenLayout from './ScreenLayout.vue'

const d = ref({})
const trendRef = ref(); const levelRef = ref(); const metricRef = ref(); const ghRef = ref(); const devRef = ref(); const dev2Ref = ref()
const charts = []
let timer = null

const METRIC_CN = { temperature:'温度', humidity:'湿度', light:'光照', co2:'CO₂', soil:'土壤' }
function metricCN(m) { return METRIC_CN[m] || m }
function shortTime(s) { return s ? String(s).replace('T', ' ').slice(5, 16) : '' }

function pieOpt(data, colors) {
  return {
    color: colors,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#cdebff', fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['40%', '68%'],
      label: { color: '#cdebff', fontSize: 11 },
      data
    }]
  }
}

async function load() {
  const { data } = await request.get('/screen/alert')
  d.value = data
  await nextTick()
  charts.forEach(c => c.dispose()); charts.length = 0

  // 趋势
  const at = d.value.alertTrend || []
  const c1 = echarts.init(trendRef.value)
  c1.setOption({
    color: ['#ff7a7a'],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: at.map(r => String(r.day).slice(5)), axisLabel: { color: '#87b6ff' }, axisLine: { lineStyle: { color: '#2c4d7a' } } },
    yAxis: { type: 'value', axisLabel: { color: '#87b6ff' }, splitLine: { lineStyle: { color: 'rgba(74,214,255,.1)' } } },
    series: [{
      type: 'bar', data: at.map(r => Number(r.value)), barMaxWidth: 22,
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: '#ff7a7a' }, { offset: 1, color: 'rgba(217,83,79,.2)' }]) }
    }]
  })
  charts.push(c1)

  const c2 = echarts.init(levelRef.value)
  c2.setOption(pieOpt((d.value.levelPie||[]).map(r => ({ name: r.name, value: Number(r.value) })), ['#ff7a7a', '#ffc05a', '#4ad6ff']))
  charts.push(c2)

  const c3 = echarts.init(metricRef.value)
  c3.setOption(pieOpt((d.value.metricPie||[]).map(r => ({ name: r.name, value: Number(r.value) })), ['#4ad6ff', '#5dffa7', '#ffc05a', '#b389ff', '#ff9b6f']))
  charts.push(c3)

  const bg = d.value.byGh || []
  const c4 = echarts.init(ghRef.value)
  c4.setOption({
    color: ['#4ad6ff'],
    tooltip: { trigger: 'axis' },
    grid: { left: 80, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'value', axisLabel: { color: '#87b6ff' }, splitLine: { lineStyle: { color: 'rgba(74,214,255,.1)' } } },
    yAxis: { type: 'category', data: bg.map(r => r.name), axisLabel: { color: '#cdebff', fontSize: 11 }, axisLine: { lineStyle: { color: '#2c4d7a' } } },
    series: [{
      type: 'bar', data: bg.map(r => Number(r.value)), barMaxWidth: 16,
      itemStyle: { color: new echarts.graphic.LinearGradient(1, 0, 0, 0, [
        { offset: 0, color: '#4ad6ff' }, { offset: 1, color: 'rgba(44,123,229,.2)' }]) },
      label: { show: true, position: 'right', color: '#cdebff', fontSize: 10 }
    }]
  })
  charts.push(c4)

  const c5 = echarts.init(devRef.value)
  c5.setOption(pieOpt((d.value.deviceStatus||[]).map(r => ({ name: r.name, value: Number(r.value) })), ['#5dffa7', '#87b6ff', '#ff7a7a']))
  charts.push(c5)
  const c6 = echarts.init(dev2Ref.value)
  c6.setOption(pieOpt((d.value.deviceType||[]).map(r => ({ name: r.name, value: Number(r.value) })), ['#4ad6ff', '#5dffa7', '#ffc05a', '#b389ff', '#ff7a7a', '#36e2c0']))
  charts.push(c6)
}
function resizeAll() { charts.forEach(c => c.resize()) }
onMounted(() => {
  document.title = '报警与设备大屏'
  load()
  timer = setInterval(load, 10000)
  window.addEventListener('resize', resizeAll)
})
onBeforeUnmount(() => {
  clearInterval(timer); window.removeEventListener('resize', resizeAll)
  charts.forEach(c => c.dispose())
})
</script>
