import { defineStore } from 'pinia'
import request from '@/utils/request'

/**
 * 当前登录用户 + 权限菜单
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    roles: [],
    perms: [],
    menus: []
  }),
  getters: {
    /** 角色 code 列表（大写） */
    roleCodes(state) {
      return (state.roles || []).map(r => String(r.code || r).toUpperCase())
    },
    /** 是否管理员 */
    isAdmin() { return this.roleCodes.includes('ADMIN') },
    /** 是否管理者（管理员或基地经理） */
    canManage() { return this.roleCodes.some(c => c === 'ADMIN' || c === 'MANAGER') },
    /** 系统管理（仅管理员） */
    canSystem() { return this.roleCodes.includes('ADMIN') },
    /** 是否种植员 */
    isFarmer() { return this.roleCodes.includes('FARMER') }
  },
  actions: {
    /** 是否拥有指定角色（任意一个匹配即可） */
    hasRole(code) {
      const arr = Array.isArray(code) ? code : [code]
      const want = arr.map(c => String(c).toUpperCase())
      return this.roleCodes.some(c => want.includes(c))
    },
    setToken(t) { this.token = t; localStorage.setItem('token', t) },
    setUser(u) { this.user = u; localStorage.setItem('user', JSON.stringify(u)) },
    async login(payload) {
      const { data } = await request.post('/auth/login', payload)
      this.setToken(data.token)
      this.setUser(data.user)
      await this.loadMe()
    },
    async loadMe() {
      const { data } = await request.get('/auth/me')
      this.setUser(data.user)
      this.roles = data.roles || []
      const menusResp = await request.get('/menu/me')
      this.menus = menusResp.data || []
      const permsResp = await request.get('/menu/perms')
      this.perms = permsResp.data || []
    },
    clear() {
      this.token = ''; this.user = null; this.roles = []; this.perms = []; this.menus = []
      localStorage.removeItem('token'); localStorage.removeItem('user')
    }
  }
})
