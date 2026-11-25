<!-- FARMER：种植员视角 - 待办、我的大棚环境、施肥/采收记录 -->
<template>
  <div class="farmer-dash">
    <div class="hero">
      <img class="avatar" :src="us.user?.avatar || defaultAvatar" />
      <div class="hello">
        <h2>欢迎回来，{{ us.user?.nickname }} 🌱</h2>
        <div class="sub">{{ today }} · 让我们一起照料好今天的作物</div>
      </div>
      <div class="quick">
        <router-link to="/env/realtime" class="qbtn"><span>🌡️</span>实时环境</router-link>
        <router-link to="/env/alert" class="qbtn"><span>🚨</span>报警查看</router-link>
        <router-link to="/prod/fertilize" class="qbtn"><span>💧</span>施肥登记</router-link>
        <router-link to="/prod/yield" class="qbtn"><span>🌾</span>采收登记</router-link>
      </div>
    </div>

    <div class="stat-row">
      <div class="stat" style="--c:#1F6F4A">
        <div class="num">{{ stats.greenhouse }}</div><div class="l">在管大棚</div>
      </div>
      <div class="stat" style="--c:#2C7BE5">
        <div class="num">{{ stats.planRunning }}</div><div class="l">进行中计划</div>
      </div>
      <div class="stat" style="--c:#13C2C2">
        <div class="num">{{ stats.todayPoints }}</div><div class="l">今日采集</div>
      </div>
      <div class="stat" style="--c:#D9534F">
        <div class="num">{{ stats.alertPending }}</div><div class="l">待处理报警</div>
      </div>
    </div>

    <div class="row">
      <div class="card">
        <div class="title">🌡️ 我的大棚实时环境</div>
        <div class="env-grid">
          <div class="env-card" v-for="r in realtime" :key="r.greenhouseId">
            <div class="ec-name">{{ r.greenhouseName }}</div>
            <div class="ec-metrics">
              <div><span>温</span>{{ r.temperature }}<i>℃</i></div>
              <div><span>湿</span>{{ r.humidity }}<i>%</i></div>
              <div><span>光</span>{{ Math.round(r.light/1000) }}<i>kLx</i></div>
              <div><span>CO₂</span>{{ r.co2 }}</div>
              <div><span>土</span>{{ r.soil }}<i>%</i></div>
            </div>
          </div>
          <el-empty v-if="!realtime.length" description="暂无环境数据" :image-size="50" />
        </div>
      </div>

      <div class="card">
        <div class="title">📋 我的待办</div>
        <ul class="todo">
          <li v-for="t in todos" :key="t.title">
            <el-icon :color="t.color"><component :is="t.icon" /></el-icon>
            <span>{{ t.title }}</span>
            <em>{{ t.count }}</em>
          </li>
        </ul>
      </div>
    </div>

    <div class="row">
      <div class="card">
        <div class="title">💧 最近施肥记录</div>
        <el-table :data="recentFert" size="small" :show-header="true" max-height="220">
          <el-table-column prop="fertTime" label="时间" width="150" :formatter="(r)=> r.fertTime ? String(r.fertTime).replace('T',' ').slice(0,16) : ''" />
          <el-table-column prop="fertName" label="肥料" />
          <el-table-column prop="fertType" label="类型" width="80" />
          <el-table-column prop="dosage" label="用量(kg)" width="90" />
        </el-table>
      </div>
      <div class="card">
        <div class="title">🌾 最近采收记录</div>
        <el-table :data="recentYield" size="small" max-height="220">
          <el-table-column prop="harvest_date" label="日期" width="120" />
          <el-table-column prop="crop" label="作物" />
          <el-table-column prop="qty" label="重量(kg)" width="90" />
          <el-table-column prop="quality" label="品质" width="70" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { Calendar, Warning, DataLine, Operation } from '@element-plus/icons-vue'
import request from '@/utils/request'

const us = useUserStore()
const stats = ref({ greenhouse: 0, planRunning: 0, todayPoints: 0, alertPending: 0 })
const realtime = ref([])
const recentFert = ref([])
const recentYield = ref([])
const todos = ref([])
const today = computed(() => new Date().toLocaleDateString('zh-CN', { month:'long', day:'numeric', weekday:'long' }))
const defaultAvatar = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64"><rect width="64" height="64" rx="32" fill="%231F6F4A"/><text x="32" y="42" font-size="28" text-anchor="middle" fill="white" font-family="sans-serif">🌱</text></svg>'

let timer = null
async function load() {
  // 各请求独立隔离，避免一个失败导致整页停止刷新
  const safe = (p) => p.then(r => r).catch(() => null)
  const [ov, env, prod, fert] = await Promise.all([
    safe(request.get('/dashboard/overview')),
    safe(request.get('/screen/environment')),
    safe(request.get('/screen/production')),
    safe(request.get('/fertilize/page', { params: { current: 1, size: 5 } }))
  ])
  if (ov?.data) {
    stats.value = {
      greenhouse: ov.data.greenhouseCount,
      planRunning: ov.data.planRunning,
      todayPoints: env?.data?.totals?.todayPoints || 0,
      alertPending: ov.data.alertPending
    }
  } else if (env?.data?.totals) {
    stats.value.todayPoints = env.data.totals.todayPoints || 0
  }
  if (env?.data?.realtime) realtime.value = env.data.realtime.slice(0, 6)
  if (fert?.data?.records) recentFert.value = fert.data.records
  if (prod?.data?.recentYield) recentYield.value = prod.data.recentYield.slice(0, 5)
  todos.value = [
    { title: '今日待巡查大棚', count: stats.value.greenhouse, color: '#1F6F4A', icon: Operation },
    { title: '进行中种植计划', count: stats.value.planRunning, color: '#2C7BE5', icon: Calendar },
    { title: '需要处理的报警', count: stats.value.alertPending, color: '#D9534F', icon: Warning },
    { title: '今日环境采集点', count: stats.value.todayPoints, color: '#13C2C2', icon: DataLine }
  ]
}
onMounted(() => { load(); timer = setInterval(load, 5000) })
onBeforeUnmount(() => clearInterval(timer))
</script>

<style scoped>
.farmer-dash { display: grid; grid-template-rows: 110px 90px 1fr 240px; gap: 12px; height: calc(100vh - 88px - 16px); overflow: hidden; }
.hero { background: linear-gradient(135deg, #FFF8E1 0%, #E8F5EE 100%); border-radius: 12px; padding: 16px 24px;
  display: flex; align-items: center; gap: 18px; border: 1px solid #E5E9EF; }
.avatar { width: 64px; height: 64px; border-radius: 50%; box-shadow: 0 2px 6px rgba(0,0,0,.1); }
.hello h2 { margin: 0; color: #2C3A47; font-size: 20px; }
.hello .sub { font-size: 13px; color: #6B7785; margin-top: 4px; }
.quick { margin-left: auto; display: flex; gap: 10px; }
.qbtn { display: flex; align-items: center; gap: 6px; padding: 8px 14px; background: #fff; border-radius: 20px;
  text-decoration: none; color: #2C3A47; font-size: 13px; box-shadow: 0 1px 3px rgba(0,0,0,.06); transition: all .15s; }
.qbtn:hover { transform: translateY(-1px); color: #1F6F4A; box-shadow: 0 3px 8px rgba(31,111,74,.2); }
.qbtn span { font-size: 16px; }

.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.stat { background: #fff; border-radius: 8px; padding: 14px 18px; box-shadow: 0 1px 3px rgba(0,0,0,.04);
  border-left: 4px solid var(--c); display: flex; flex-direction: column; justify-content: center; }
.stat .num { font-size: 26px; font-weight: 700; color: var(--c); }
.stat .l { font-size: 12px; color: #6B7785; margin-top: 4px; }

.row { display: grid; grid-template-columns: 2fr 1fr; gap: 12px; min-height: 0; }
.row + .row { grid-template-columns: 1fr 1fr; }
.card { background: #fff; border-radius: 8px; padding: 14px; box-shadow: 0 1px 3px rgba(0,0,0,.04); display: flex; flex-direction: column; min-height: 0; }
.title { font-weight: 600; margin-bottom: 10px; font-size: 14px; color: #2C3A47; }
.env-grid { flex: 1; overflow: auto; display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.env-card { background: linear-gradient(135deg, #F4F8F5, #fff); border: 1px solid #E5E9EF; border-radius: 8px; padding: 10px 12px; }
.env-card .ec-name { font-weight: 600; color: #1F6F4A; font-size: 13px; margin-bottom: 6px; }
.env-card .ec-metrics { display: grid; grid-template-columns: repeat(2, 1fr); gap: 4px; font-size: 12px; color: #2C3A47; }
.env-card .ec-metrics > div { display: flex; align-items: baseline; gap: 4px; }
.env-card .ec-metrics span { color: #6B7785; font-size: 11px; }
.env-card .ec-metrics i { font-style: normal; font-size: 11px; color: #6B7785; }
.todo { list-style: none; padding: 0; margin: 0; flex: 1; }
.todo li { display: flex; align-items: center; gap: 10px; padding: 10px 4px; border-bottom: 1px dashed #E5E9EF; font-size: 13px; }
.todo li em { margin-left: auto; font-style: normal; font-weight: 700; color: #1F6F4A; font-size: 18px; }
</style>
