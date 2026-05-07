<template>
  <div class="page">
    <h2>图像描述生成</h2>
    <p class="subtitle">上传图片，AI 自动生成详细描述</p>

    <el-card class="form-card">
      <UploadWidget ref="uploadRef" @file-change="onFileChange" />
      <div style="text-align:center; margin-top: 16px">
        <el-button type="primary" :loading="generating" :disabled="!file" @click="generate">
          生成描述
        </el-button>
      </div>
    </el-card>

    <div v-if="generating" class="loading-area">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>AI 正在分析图片...</p>
    </div>

    <el-card v-if="result" class="result-card">
      <h3>描述结果</h3>
      <div class="result-content">{{ result }}</div>
      <div class="actions">
        <el-button @click="copyText">复制</el-button>
        <el-button @click="exportText">导出</el-button>
        <el-button type="primary" @click="handleFavorite" :disabled="!lastRecordId">收藏</el-button>
      </div>
    </el-card>

    <el-card v-if="history.length" class="history-card">
      <h3>生成历史</h3>
      <el-timeline>
        <el-timeline-item v-for="(h, i) in history" :key="i" :timestamp="h.time" placement="top">
          {{ h.text?.substring(0, 100) }}{{ h.text?.length > 100 ? '...' : '' }}
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { imageToText } from '../api/generation'
import { addFavorite } from '../api/favorite'
import UploadWidget from '../components/UploadWidget.vue'
import { ElMessage } from 'element-plus'

const file = ref(null)
const generating = ref(false)
const result = ref('')
const lastRecordId = ref(null)
const history = ref([])

function onFileChange(f) { file.value = f }

async function generate() {
  if (!file.value) return
  generating.value = true
  try {
    const res = await imageToText(file.value)
    result.value = res.data.description
    lastRecordId.value = res.data.recordId
    history.value.unshift({ text: res.data.description, time: new Date().toLocaleString() })
  } finally { generating.value = false }
}

function copyText() {
  navigator.clipboard.writeText(result.value).then(() => ElMessage.success('已复制'))
}

function exportText() {
  const blob = new Blob([result.value], { type: 'text/plain' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'description.txt'
  a.click()
}

async function handleFavorite() {
  if (lastRecordId.value) {
    await addFavorite(lastRecordId.value)
    ElMessage.success('已收藏')
  }
}
</script>

<style scoped>
.page { max-width: 900px; margin: 0 auto; }
.subtitle { color: #909399; margin-bottom: 20px; }
.form-card { margin-bottom: 20px; }
.loading-area { text-align: center; padding: 40px 0; color: #409eff; }
.loading-area p { margin-top: 12px; }
.result-card { margin-bottom: 20px; }
.result-content { white-space: pre-wrap; line-height: 1.8; padding: 16px; background: #f5f7fa; border-radius: 8px; min-height: 80px; }
.actions { margin-top: 12px; display: flex; gap: 8px; justify-content: flex-end; }
</style>
