/**
 * 全局时间格式化工具
 * 统一处理后端返回的各种时间格式
 */
import dayjs from 'dayjs'

/**
 * @param {*} value 时间值（字符串/Date/数字/null）
 * @param {string} pattern 格式 默认 yyyy-MM-dd HH:mm:ss
 */
export function formatDate(value, pattern = 'YYYY-MM-DD HH:mm:ss') {
  if (value === null || value === undefined || value === '') return '-'
  // 兼容 Java 风格 yyyy-MM-dd
  pattern = pattern.replace(/y/g, 'Y').replace(/d/g, 'D')
  // 数组格式 [yyyy, MM, dd, HH, mm, ss]
  if (Array.isArray(value)) {
    const [Y, Mo, D, H = 0, m = 0, s = 0] = value
    value = new Date(Y, Mo - 1, D, H, m, s)
  }
  const d = dayjs(value)
  if (!d.isValid()) return value
  return d.format(pattern)
}

/** 仅日期 */
export function formatDay(v) { return formatDate(v, 'YYYY-MM-DD') }
/** 时间 */
export function formatTime(v) { return formatDate(v, 'HH:mm:ss') }
