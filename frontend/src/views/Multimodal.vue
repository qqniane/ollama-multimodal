<template>
  <div class="page">
    <h2>图文组合创作</h2>
    <p class="subtitle">上传图片并输入文本，AI 融合图文进行创作</p>

    <el-card class="form-card">
      <el-form label-width="80px">
        <el-form-item label="提示词">
          <el-input v-model="prompt" type="textarea" :rows="3"
            placeholder="对图片提出您的问题或创作要求..." />
        </el-form-item>
        <el-form-item label="上传图片">
          <UploadWidget ref="uploadRef" @file-change="onFileChange" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="generating" :disabled="!file" @click="generate">
            开始创作
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-if="generating" class="loading-area">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>AI 正在创作中...</p>
    </div>

    <el-card v-if="result" class="result-card">
      <h3>创作结果</h3>
      <div class="result-row">
        <div class="result-img">
          <img :src="previewUrl" v-if="previewUrl" />
        </div>
        <div class="result-content">{{ result }}</div>
      </div>
      <div class="actions">
        <el-button @click="copyText">复制文本</el-button>
        <el-button @click="exportText">导出</el-button>
        <el-button type="primary" @click="handleFavorite">收藏</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { multimodal } from '../api/generation'
import { addFavorite } from '../api/favorite'
import UploadWidget from '../components/UploadWidget.vue'
import { ElMessage } from 'element-plus'

const prompt = ref('')
const file = ref(null)
const previewUrl = ref(null)
const generating = ref(false)
const result = ref('')
const lastRecordId = ref(null)

function onFileChange(f) {
  file.value = f
  previewUrl.value = f ? URL.createObjectURL(f) : null
}

async function generate() {
  if (!file.value) return
  generating.value = true
  try {
    const res = await multimodal(prompt.value || '请描述这张图片', file.value)
    result.value = res.data.response
    lastRecordId.value = res.data.recordId
  } finally { generating.value = false }
}

function copyText() {
  navigator.clipboard.writeText(result.value).then(() => ElMessage.success('已复制'))
}

function exportText() {
  const blob = new Blob([result.value], { type: 'text/plain' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'creation.txt'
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
.result-row { display: flex; gap: 20px; margin-top: 12px; }
.result-img { flex: 0 0 300px; }
.result-img img { width: 100%; border-radius: 8px; }
.result-content { flex: 1; white-space: pre-wrap; line-height: 1.8; padding: 16px; background: #f5f7fa; border-radius: 8px; }
.actions { margin-top: 16px; display: flex; gap: 8px; justify-content: flex-end; }
@media (max-width: 768px) { .result-row { flex-direction: column; } .result-img { flex: none; } }
</style>
