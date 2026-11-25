import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

// 静态路由
const routes = [
  { path: '/login', component: () => import('@/views/login.vue'), meta: { public: true } },
  { path: '/register', component: () => import('@/views/register.vue'), meta: { public: true } },
  // —— 数据大屏（独立全屏，无 Layout 包裹）
  { path: '/screen/production', component: () => import('@/views/screen/production.vue'), meta: { title: '生产运营大屏' } },
  { path: '/screen/environment', component: () => import('@/views/screen/environment.vue'), meta: { title: '环境监控大屏' } },
  { path: '/screen/alert', component: () => import('@/views/screen/alert.vue'), meta: { title: '报警与设备大屏' } },
  {
    path: '/',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '工作台' } },
      { path: 'profile', component: () => import('@/views/profile/index.vue'), meta: { title: '个人中心' } },

      { path: 'greenhouse/list', component: () => import('@/views/greenhouse/list.vue'), meta: { title: '大棚列表' } },
      { path: 'greenhouse/device', component: () => import('@/views/device/list.vue'), meta: { title: '设备管理' } },

      { path: 'prod/crop', component: () => import('@/views/crop/list.vue'), meta: { title: '作物管理' } },
      { path: 'prod/plan', component: () => import('@/views/plan/list.vue'), meta: { title: '种植计划' } },
      { path: 'prod/fertilize', component: () => import('@/views/fertilize/list.vue'), meta: { title: '施肥记录' } },
      { path: 'prod/yield', component: () => import('@/views/yield/list.vue'), meta: { title: '产量记录' } },

      { path: 'env/realtime', component: () => import('@/views/env/realtime.vue'), meta: { title: '实时数据' } },
      { path: 'env/history', component: () => import('@/views/env/history.vue'), meta: { title: '历史趋势' } },
      { path: 'env/alert', component: () => import('@/views/env/alert.vue'), meta: { title: '异常报警' } },

      { path: 'analysis/predict', component: () => import('@/views/analysis/predict.vue'), meta: { title: '产量预测' } },
      { path: 'analysis/relate', component: () => import('@/views/analysis/relate.vue'), meta: { title: '环境-产量关联' } },
      { path: 'analysis/report', component: () => import('@/views/analysis/report.vue'), meta: { title: '分析报告' } },

      { path: 'notice/list', component: () => import('@/views/notice/list.vue'), meta: { title: '公告通知' } },

      { path: 'system/user', component: () => import('@/views/system/user.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', component: () => import('@/views/system/role.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', component: () => import('@/views/system/menu.vue'), meta: { title: '菜单管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach(async (to, from, next) => {
  const us = useUserStore()
  if (to.meta?.public) return next()
  if (!us.token) return next('/login')
  if (!us.menus || us.menus.length === 0) {
    try { await us.loadMe() } catch { us.clear(); return next('/login') }
  }
  next()
})

export default router
