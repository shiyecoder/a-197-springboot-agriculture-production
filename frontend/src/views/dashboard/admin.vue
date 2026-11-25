<!-- ADMIN：系统全量工作台 + 大屏入口 -->
<template>
  <div class="admin-dash">
    <!-- 顶部 4 张统计卡 + 大屏入口 -->
    <div class="top-row">
      <div class="stat-card" v-for="s in stats" :key="s.label" :style="{ '--c': s.color }">
        <el-icon class="icon"><component :is="s.icon" /></el-icon>
        <div class="info">
          <div class="num">{{ s.value }}</div>
          <div class="label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <div class="screen-row">
      <a class="screen-entry sc1" target="_blank" href="#/screen/production">
        <div class="se-icon">📈</div>
        <div class="se-info"><div class="se-title">生产运营大屏</div><div class="se-sub">作物 / 计划 / 产量 / 施肥 多维统计</div></div>
        <div class="se-go">进入 ›</div>
      </a>
      <a class="screen-entry sc2" target="_blank" href="#/screen/environment">
        <div class="se-icon">🌡️</div>
        <div class="se-info"><div class="se-title">环境监控大屏</div><div class="se-sub">5 项指标实时趋势 + 各棚最新值</div></div>
        <div class="se-go">进入 ›</div>
      </a>
      <a class="screen-entry sc3" target="_blank" href="#/screen/alert">
        <div class="se-icon">🚨</div>
        <div class="se-info"><div class="se-title">报警与设备大屏</div><div class="se-sub">报警流 / 等级分布 / 设备运行</div></div>
        <div class="se-go">进入 ›</div>
      </a>
    </div>

    <div class="charts-row">
      <div class="chart-card"><div class="title">近 7 日各大棚平均温度</div><div ref="tempRef" class="chart"></div></div>
      <div class="chart-card"><div class="title">近 30 日各作物产量(kg)</div><div ref="yieldRef" class="chart"></div></div>
      <div class="chart-card"><div class="title">报警级别分布</div><div ref="alertRef" class="chart"></div></div>
    </div>
    <div class="charts-row">
      <div class="chart-card"><div class="title">大棚环境综合评分</div><div ref="radarRef" class="chart"></div></div>
      <div class="chart-card"><div class="title">今日数据采集完整度</div><div ref="gaugeRef" class="chart"></div></div>
      <div class="chart-card">
        <div class="title">进行中计划进度 Top5</div>
        <div class="plan-list">
          <div class="plan-item" v-for="p in planTop" :key="p.name">
            <div class="row"><span>{{ p.name }}</span><span>{{ p.value }}%</span></div>
            <el-progress :percentage="Number(p.value)||0" :stroke-width="8" :show-text="false" color="#1F6F4A" />
          </div>
          <el-empty v-if="!planTop.length" description="暂无进行中计划" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { OfficeBuilding, Cpu, Calendar, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'

const stats = ref([])
const planTop = ref([])
const tempRef = ref(); const yieldRef = ref(); const alertRef = ref(); const radarRef = ref(); const gaugeRef = ref()
const charts = []
const palette = ['#1F6F4A', '#2C7BE5', '#13C2C2', '#52C41A', '#FAAD14', '#722ED1']

async function load() {
  const { data } = await request.get('/dashboard/overview')
  stats.value = [
    { label: '大棚总数', value: data.greenhouseCount, color: '#1F6F4A', icon: OfficeBuilding },
    { label: '设备总数', value: data.deviceCount, color: '#2C7BE5', icon: Cpu },
    { label: '进行中计划', value: data.planRunning, color: '#13C2C2', icon: Calendar },
    { label: '未处理报警', value: data.alertPending, color: '#D9534F', icon: Warning }
  ]
  planTop.value = data.planTop || []
  await nextTick()
  charts.forEach(c => c.dispose()); charts.length = 0

  const tt = data.tempTrend || []
  const days = [...new Set(tt.map(r => r.day))]
  const groups = {}
  tt.forEach(r => { (groups[r.name] = groups[r.name] || {})[r.day] = r.value })
  const c1 = echarts.init(tempRef.value)
  c1.setOption({ color: palette, tooltip: { trigger: 'axis' }, legend: { type: 'scroll', top: 0 },
    grid: { left: 40, right: 10, top: 30, bottom: 24 },
    xAxis: { type: 'category', data: days }, yAxis: { type: 'value', name: '℃' },
    series: Object.keys(groups).map(name => ({ name, type: 'line', smooth: true, data: days.map(d => groups[name][d] ?? null) })) })
  charts.push(c1)
  const yc = data.yieldByCrop || []
  const c2 = echarts.init(yieldRef.value)
  c2.setOption({ color: palette, tooltip: { trigger: 'axis' }, grid: { left: 50, right: 10, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: yc.map(r => r.name), axisLabel: { rotate: 30 } }, yAxis: { type: 'value' },
    series: [{ type: 'bar', data: yc.map(r => r.value), itemStyle: { color: '#1F6F4A' }, barMaxWidth: 28 }] })
  charts.push(c2)
  const al = (data.alertLevel || []).map(r => ({ name: r.name === 1 ? '严重' : r.name === 2 ? '警告' : '提示', value: r.value }))
  const c3 = echarts.init(alertRef.value)
  c3.setOption({ color: ['#D9534F', '#E6A23C', '#2C7BE5'], tooltip: { trigger: 'item' }, legend: { bottom: 0 },
    series: [{ type: 'pie', radius: ['45%', '70%'], data: al, label: { formatter: '{b}: {c}' } }] })
  charts.push(c3)
  if (data.radar) {
    const c4 = echarts.init(radarRef.value)
    c4.setOption({ color: ['#1F6F4A'], tooltip: {}, radar: { indicator: data.radar.indicators },
      series: [{ type: 'radar', data: [{ value: data.radar.values, name: data.radar.greenhouse, areaStyle: { opacity: .35 } }] }] })
    charts.push(c4)
  }
  const c5 = echarts.init(gaugeRef.value)
  c5.setOption({ series: [{ type: 'gauge', min: 0, max: 100, progress: { show: true, width: 14 },
    axisLine: { lineStyle: { width: 14 } }, pointer: { width: 5 }, axisTick: { show: false }, splitLine: { length: 10 },
    axisLabel: { distance: 18 }, detail: { valueAnimation: true, fontSize: 24, color: '#1F6F4A', formatter: '{value}%' },
    data: [{ value: data.dataIntegrity ?? 0 }] }] })
  charts.push(c5)
}
function resizeAll() { charts.forEach(c => c.resize()) }
onMounted(() => { load(); window.addEventListener('resize', resizeAll) })
onBeforeUnmount(() => { window.removeEventListener('resize', resizeAll); charts.forEach(c => c.dispose()) })
</script>

<style scoped>
.admin-dash { display: grid; grid-template-rows: 92px 100px 1fr 1fr; gap: 12px; height: calc(100vh - 88px - 16px); overflow: hidden; }
.top-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.stat-card { background: #fff; border-radius: 8px; padding: 14px 18px; display: flex; align-items: center; gap: 14px; box-shadow: 0 1px 3px rgba(0,0,0,.04); position: relative; overflow: hidden; }
.stat-card::before { content:''; position:absolute; left:0; top:0; bottom:0; width:4px; background: var(--c); }
.stat-card .icon { font-size: 36px; color: var(--c); background: color-mix(in srgb, var(--c) 12%, transparent); padding: 12px; border-radius: 50%; }
.stat-card .num { font-size: 26px; font-weight: 700; color: #2C3A47; line-height: 1.1; }
.stat-card .label { font-size: 13px; color: #6B7785; margin-top: 4px; }

.screen-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.screen-entry { display: flex; align-items: center; gap: 14px; padding: 16px 20px; border-radius: 8px;
  text-decoration: none; color: #fff; cursor: pointer; transition: transform .15s, box-shadow .15s;
  box-shadow: 0 2px 6px rgba(0,0,0,.08); }
.screen-entry:hover { transform: translateY(-2px); box-shadow: 0 6px 16px rgba(0,0,0,.18); }
.sc1 { background: linear-gradient(135deg, #1F6F4A, #2A8859); }
.sc2 { background: linear-gradient(135deg, #2C7BE5, #3a99ff); }
.sc3 { background: linear-gradient(135deg, #D9534F, #ff7a7a); }
.se-icon { font-size: 32px; }
.se-info { flex: 1; }
.se-title { font-size: 17px; font-weight: 700; }
.se-sub { font-size: 12px; opacity: .9; margin-top: 4px; }
.se-go { font-size: 14px; opacity: .9; }

.charts-row { display: grid; grid-template-columns: 2fr 1.2fr 1fr; gap: 12px; min-height: 0; }
.charts-row + .charts-row { grid-template-columns: 1fr 1fr 1.5fr; }
.chart-card { background: #fff; border-radius: 8px; padding: 12px; display: flex; flex-direction: column; min-height: 0; box-shadow: 0 1px 3px rgba(0,0,0,.04); }
.chart-card .title { font-weight: 600; margin-bottom: 6px; font-size: 14px; color: #2C3A47; }
.chart { flex: 1; min-height: 0; }
.plan-list { flex: 1; overflow: auto; }
.plan-item { padding: 6px 0; }
.plan-item .row { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 4px; }
</style>
