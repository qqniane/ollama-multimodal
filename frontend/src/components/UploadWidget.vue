<template>
  <el-upload
    class="upload-widget"
    drag
    :auto-upload="false"
    :show-file-list="false"
    :on-change="handleChange"
    accept="image/jpeg,image/png,image/webp"
  >
    <div v-if="!preview" class="upload-placeholder">
      <el-icon :size="48"><Upload /></el-icon>
      <p>拖拽图片到此处或点击上传</p>
      <p class="tip">支持 JPG / PNG / WebP，最大 10MB</p>
    </div>
    <img v-else :src="preview" class="preview-img" />
  </el-upload>
  <div v-if="preview" class="preview-actions">
    <el-button size="small" @click="clearPreview">重新上传</el-button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['file-change'])
const preview = ref(null)
const file = ref(null)

function handleChange(uploadFile) {
  const f = uploadFile.raw
  if (f.size > 10 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 10MB')
    return
  }
  file.value = f
  preview.value = URL.createObjectURL(f)
  emit('file-change', f)
}

function clearPreview() {
  preview.value = null
  file.value = null
  emit('file-change', null)
}

defineExpose({ file })
</script>

<style scoped>
.upload-widget { width: 100%; }
.upload-placeholder { padding: 40px 0; text-align: center; color: #999; }
.tip { font-size: 12px; color: #ccc; margin-top: 8px; }
.preview-img { max-width: 100%; max-height: 400px; object-fit: contain; }
.preview-actions { text-align: center; margin-top: 10px; }
</style>
