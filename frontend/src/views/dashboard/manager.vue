<!-- MANAGER：基地管理者视角 - 计划进度 + 产量分析 + 团队 -->
<template>
  <div class="mgr-dash">
    <div class="hero">
      <div class="hello">
        <h2>👋 你好，{{ us.user?.nickname || '管理员' }}</h2>
        <div class="sub">基地经营驾驶舱 · {{ today }}</div>
      </div>
      <div class="hero-stats">
        <div class="hs-item"><div class="v">{{ d.totals?.planRunning || 0 }}</div><div class="l">进行中计划</div></div>
        <div class="hs-item"><div class="v">{{ d.totals?.greenhouse || 0 }}</div><div class="l">在管大棚</div></div>
        <div class="hs-item"><div class="v">{{ Number(d.totals?.yieldTotal || 0).toLocaleString() }}<span class="u">kg</span></div><div class="l">累计产量</div></div>
        <div class="hs-item"><div class="v" style="color:#ffd180">{{ alertPending }}</div><div class="l">待处理报警</div></div>
      </div>
    </div>

    <div class="row">
      <div class="card chart-card">
        <div class="title">📊 近 30 日产量趋势</div>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="card chart-card">
        <div class="title">🥬 作物结构</div>
        <div ref="cropRef" class="chart"></div>
      </div>
    </div>

    <div class="row">
      <div class="card chart-card">
        <div class="title">🏆 各大棚产量 Top8</div>
        <div ref="ghRef" class="chart"></div>
      </div>
      <div class="card">
        <div class="title">🎯 计划进度 Top10</div>
        <div class="plan-list">
          <div class="plan-item" v-for="p in d.planTop || []" :key="p.name">
            <div class="row-line"><span>{{ p.name }} <em>{{ p.crop }}</em></span><span>{{ p.value }}%</span></div>
            <el-progress :percentage="Number(p.value)||0" :stroke-width="8" :show-text="false" :color="p.value>80?'#52C41A':p.value>50?'#2C7BE5':'#FAAD14'" />
          </div>
          <el-empty v-if="!(d.planTop||[]).length" description="暂无进行中计划" :image-size="50" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const us = useUserStore()
const d = ref({})
const alertPending = ref(0)
const trendRef = ref(); const cropRef = ref(); const ghRef = ref()
const charts = []
const today = computed(() => new Date().toLocaleDateString('zh-CN', { year:'numeric', month:'long', day:'numeric', weekday:'long' }))

async function load() {
  const [{ data }, ov] = await Promise.all([
    request.get('/screen/production'),
    request.get('/dashboard/overview')
  ])
  d.value = data
  alertPending.value = ov.data.alertPending || 0
  await nextTick()
  charts.forEach(c => c.dispose()); charts.length = 0

  const yt = data.yieldTrend || []
  const c1 = echarts.init(trendRef.value)
  c1.setOption({
    color: ['#1F6F4A'], tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: yt.map(r => String(r.day).slice(5)) },
    yAxis: { type: 'value', name: 'kg' },
    series: [{ type: 'line', smooth: true, data: yt.map(r => Number(r.value)),
      areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[
        { offset: 0, color: 'rgba(31,111,74,.4)' }, { offset: 1, color: 'rgba(31,111,74,0)' }]) },
      lineStyle: { width: 2 } }]
  })
  charts.push(c1)
  const c2 = echarts.init(cropRef.value)
  c2.setOption({
    color: ['#1F6F4A','#2C7BE5','#13C2C2','#FAAD14','#722ED1','#EB2F96','#52C41A','#FA8C16'],
    tooltip: { trigger: 'item' }, legend: { bottom: 0, type: 'scroll' },
    series: [{ type: 'pie', radius: ['40%','65%'], data: (data.cropPie||[]).map(r => ({ name: r.name, value: Number(r.value) })) }]
  })
  charts.push(c2)
  const yg = data.yieldByGh || []
  const c3 = echarts.init(ghRef.value)
  c3.setOption({
    color: ['#2C7BE5'], tooltip: { trigger: 'axis' },
    grid: { left: 70, right: 20, top: 30, bottom: 70, containLabel: true },
    xAxis: { type: 'category', data: yg.map(r => r.name), axisLabel: { rotate: 35, fontSize: 11, color: '#6B7785', interval: 0, hideOverlap: true } },
    yAxis: { type: 'value', name: 'kg', nameTextStyle: { padding: [0, 0, 0, 30] } },
    series: [{ type: 'bar', data: yg.map(r => Number(r.value)), barMaxWidth: 30,
      itemStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[
        { offset: 0, color: '#2C7BE5' }, { offset: 1, color: '#1f5dad' }]) } }]
  })
  charts.push(c3)
}
function resizeAll() { charts.forEach(c => c.resize()) }
onMounted(() => { load(); window.addEventListener('resize', resizeAll) })
onBeforeUnmount(() => { window.removeEventListener('resize', resizeAll); charts.forEach(c => c.dispose()) })
</script>

<style scoped>
.mgr-dash { display: grid; grid-template-rows: 130px 1fr 1fr; gap: 12px; height: calc(100vh - 88px - 16px); overflow: hidden; }
.hero { background: linear-gradient(135deg, #1F6F4A 0%, #2C7BE5 100%); border-radius: 12px; padding: 18px 24px; color: #fff;
  display: flex; align-items: center; justify-content: space-between; box-shadow: 0 4px 12px rgba(31,111,74,.2); }
.hero .hello h2 { margin: 0; font-size: 22px; }
.hero .hello .sub { font-size: 13px; opacity: .85; margin-top: 6px; }
.hero-stats { display: flex; gap: 28px; }
.hs-item { text-align: center; }
.hs-item .v { font-size: 26px; font-weight: 700; }
.hs-item .v .u { font-size: 13px; margin-left: 3px; opacity: .8; }
.hs-item .l { font-size: 12px; opacity: .85; margin-top: 3px; }
.row { display: grid; grid-template-columns: 2fr 1fr; gap: 12px; min-height: 0; }
.card { background: #fff; border-radius: 8px; padding: 14px; box-shadow: 0 1px 3px rgba(0,0,0,.04); display: flex; flex-direction: column; min-height: 0; }
.title { font-weight: 600; margin-bottom: 8px; font-size: 14px; color: #2C3A47; }
.chart-card .chart { flex: 1; min-height: 0; }
.plan-list { flex: 1; overflow: auto; }
.plan-item { padding: 6px 0; }
.plan-item .row-line { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 4px; }
.plan-item em { color: #6B7785; font-style: normal; font-size: 12px; margin-left: 4px; }
</style>
