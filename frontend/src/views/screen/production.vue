<!-- 大屏 1：生产运营总览 -->
<template>
  <screen-layout title="生产运营总览大屏" :body-style="{ gridTemplate: '120px 1fr 1fr / repeat(12, 1fr)' }">
    <!-- 顶部 5 张统计卡 -->
    <div class="stat-row" style="grid-column: span 12; grid-template-columns: repeat(5, 1fr);">
      <div class="stat-card"><div class="num">{{ d.totals?.greenhouse || 0 }}</div><div class="label">大棚总数</div></div>
      <div class="stat-card"><div class="num">{{ d.totals?.crop || 0 }}</div><div class="label">作物种类</div></div>
      <div class="stat-card"><div class="num">{{ d.totals?.planRunning || 0 }}</div><div class="label">进行中计划</div></div>
      <div class="stat-card"><div class="num">{{ Number(d.totals?.yieldTotal || 0).toLocaleString() }} kg</div><div class="label">累计产量</div></div>
      <div class="stat-card"><div class="num">{{ Number(d.totals?.fertTotal || 0).toLocaleString() }} kg</div><div class="label">累计施肥</div></div>
    </div>

    <div class="panel" style="grid-column: span 4;">
      <div class="panel-title">作物结构分布</div>
      <div ref="cropRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 5;">
      <div class="panel-title">近 30 日产量趋势</div>
      <div ref="trendRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 3;">
      <div class="panel-title">进行中计划进度 Top10</div>
      <div class="scroll-list">
        <div class="list-item" v-for="(p, i) in d.planTop || []" :key="p.name">
          <div class="rank" :class="i<3?`top${i+1}`:''">{{ i+1 }}</div>
          <div>{{ p.name }} <span style="color:#87b6ff;font-size:12px">({{ p.crop }})</span></div>
          <div style="color:#4ad6ff;font-weight:700">{{ p.value }}%</div>
        </div>
      </div>
    </div>

    <div class="panel" style="grid-column: span 5;">
      <div class="panel-title">各大棚累计产量 Top8</div>
      <div ref="ghYieldRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 3;">
      <div class="panel-title">施肥类型构成</div>
      <div ref="fertRef" class="chart"></div>
    </div>
    <div class="panel" style="grid-column: span 4;">
      <div class="panel-title">最新采收记录</div>
      <div class="scroll-list">
        <div class="alert-row" v-for="r in d.recentYield || []" :key="r.id">
          <div style="color:#4ad6ff">{{ r.harvest_date }}</div>
          <div>{{ r.crop }} <span style="color:#87b6ff;font-size:11px">@ {{ r.greenhouse }}</span></div>
          <div style="color:#fff;font-weight:700">{{ r.qty }}kg</div>
          <div style="color:#5dffa7">{{ r.quality }}</div>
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
const cropRef = ref(); const trendRef = ref(); const ghYieldRef = ref(); const fertRef = ref()
const charts = []
const palette = ['#4ad6ff', '#5dffa7', '#ffc05a', '#ff7a7a', '#b389ff', '#36e2c0', '#ff9b6f', '#3aafff']
let timer = null

function pieOpt(data) {
  return {
    color: palette,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#cdebff', fontSize: 11 }, type: 'scroll' },
    series: [{
      type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'],
      label: { color: '#cdebff', fontSize: 11, formatter: '{b}\n{c}' },
      labelLine: { lineStyle: { color: '#4ad6ff' } },
      data
    }]
  }
}
function lineOpt(xs, ys, name) {
  return {
    color: ['#4ad6ff'],
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 25, bottom: 30 },
    xAxis: { type: 'category', data: xs, axisLabel: { color: '#87b6ff', fontSize: 10 }, axisLine: { lineStyle: { color: '#2c4d7a' } } },
    yAxis: { type: 'value', axisLabel: { color: '#87b6ff' }, splitLine: { lineStyle: { color: 'rgba(74,214,255,.1)' } } },
    series: [{
      name, type: 'line', smooth: true, data: ys,
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(74,214,255,.6)' }, { offset: 1, color: 'rgba(74,214,255,0)' }]) },
      lineStyle: { width: 2 },
      symbol: 'circle', symbolSize: 5
    }]
  }
}
function barOpt(xs, ys) {
  return {
    color: ['#5dffa7'],
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 20, bottom: 50 },
    xAxis: { type: 'category', data: xs, axisLabel: { color: '#87b6ff', rotate: 25, fontSize: 10 }, axisLine: { lineStyle: { color: '#2c4d7a' } } },
    yAxis: { type: 'value', axisLabel: { color: '#87b6ff' }, splitLine: { lineStyle: { color: 'rgba(74,214,255,.1)' } } },
    series: [{
      type: 'bar', data: ys, barMaxWidth: 22,
      itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: '#5dffa7' }, { offset: 1, color: '#1f6f4a' }]) },
      label: { show: true, position: 'top', color: '#cdebff', fontSize: 10 }
    }]
  }
}

async function load() {
  const { data } = await request.get('/screen/production')
  d.value = data
  await nextTick()
  charts.forEach(c => c.dispose()); charts.length = 0

  const c1 = echarts.init(cropRef.value); c1.setOption(pieOpt((d.value.cropPie||[]).map(r => ({ name: r.name, value: Number(r.value) })))); charts.push(c1)
  const c2 = echarts.init(trendRef.value)
  const yt = d.value.yieldTrend || []
  c2.setOption(lineOpt(yt.map(r => r.day), yt.map(r => Number(r.value)), '产量(kg)'))
  charts.push(c2)
  const c3 = echarts.init(ghYieldRef.value)
  const yg = d.value.yieldByGh || []
  c3.setOption(barOpt(yg.map(r => r.name), yg.map(r => Number(r.value))))
  charts.push(c3)
  const c4 = echarts.init(fertRef.value); c4.setOption(pieOpt((d.value.fertType||[]).map(r => ({ name: r.name, value: Number(r.value) })))); charts.push(c4)
}
function resizeAll() { charts.forEach(c => c.resize()) }
onMounted(() => {
  document.title = '生产运营大屏'
  load()
  timer = setInterval(load, 30000)
  window.addEventListener('resize', resizeAll)
})
onBeforeUnmount(() => {
  clearInterval(timer); window.removeEventListener('resize', resizeAll)
  charts.forEach(c => c.dispose())
})
</script>
