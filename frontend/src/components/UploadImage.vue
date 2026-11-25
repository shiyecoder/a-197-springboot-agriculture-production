<!--
  图片上传组件（用户要求：仅本地上传、不允许填写URL）
  v-model 绑定的是后端返回的 url 字符串
-->
<template>
  <div class="upload-image">
    <el-upload
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="doUpload"
      accept="image/*"
      :disabled="loading"
    >
      <div v-if="modelValue" class="preview">
        <img :src="resolveSrc(modelValue)" />
        <div class="mask">
          <el-icon size="22"><Edit /></el-icon>
          <span>更换</span>
        </div>
      </div>
      <div v-else class="placeholder">
        <el-icon size="22"><Plus /></el-icon>
        <span>点击上传</span>
      </div>
    </el-upload>
    <el-button v-if="modelValue" type="text" size="small" @click="$emit('update:modelValue','')">移除</el-button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({
  modelValue: { type: String, default: '' },
  biz: { type: String, default: 'common' },
  maxSize: { type: Number, default: 5 } // MB
})
const emit = defineEmits(['update:modelValue'])
const loading = ref(false)

function resolveSrc(u) {
  if (!u) return ''
  if (/^https?:\/\//.test(u)) return u
  return u   // /api/file/... 由 vite 代理
}

function beforeUpload(file) {
  if (!file.type.startsWith('image/')) { ElMessage.error('只能上传图片'); return false }
  if (file.size / 1024 / 1024 > props.maxSize) { ElMessage.error(`图片不超过 ${props.maxSize}MB`); return false }
  return true
}

async function doUpload(opt) {
  loading.value = true
  try {
    const fd = new FormData()
    fd.append('file', opt.file)
    fd.append('biz', props.biz)
    const { data } = await request.post('/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    emit('update:modelValue', data.url)
    ElMessage.success('上传成功')
  } finally { loading.value = false }
}
</script>

<style scoped>
.upload-image { display: inline-flex; align-items: flex-start; gap: 8px; }
.placeholder, .preview { width: 110px; height: 110px; border: 1px dashed #D5DBE3; border-radius: 8px; display: flex; align-items: center; justify-content: center; cursor: pointer; color: #6B7785; flex-direction: column; gap: 4px; background: #FAFBFC; position: relative; overflow: hidden; }
.preview img { width: 100%; height: 100%; object-fit: cover; }
.preview .mask { position: absolute; inset: 0; background: rgba(0,0,0,.45); color: #fff; display: none; flex-direction: column; align-items: center; justify-content: center; gap: 4px; }
.preview:hover .mask { display: flex; }
.placeholder:hover { border-color: #1F6F4A; color: #1F6F4A; }
</style>
