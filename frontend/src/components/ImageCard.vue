<template>
  <el-card class="image-card" shadow="hover">
    <img :src="src" class="card-img" @click="previewVisible = true" />
    <div class="card-actions">
      <el-button-group>
        <el-button size="small" @click="download"><el-icon><Download /></el-icon></el-button>
        <el-button size="small" @click="copyLink"><el-icon><Link /></el-icon></el-button>
        <el-button size="small" @click="$emit('regenerate')"><el-icon><Refresh /></el-icon></el-button>
        <el-button size="small" @click="$emit('favorite')"><el-icon><Star /></el-icon></el-button>
        <el-button size="small" type="danger" @click="$emit('delete')"><el-icon><Delete /></el-icon></el-button>
      </el-button-group>
    </div>
    <el-dialog v-model="previewVisible" width="80%" :show-close="true">
      <img :src="src" style="width:100%" />
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({ src: String })
defineEmits(['regenerate', 'favorite', 'delete'])

const previewVisible = ref(false)

function download() {
  const a = document.createElement('a')
  a.href = props.src
  a.download = 'image.png'
  a.click()
}

async function copyLink() {
  const url = window.location.origin + props.src
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.error('复制失败')
  }
}
</script>

<style scoped>
.image-card { margin-bottom: 16px; }
.card-img { width: 100%; cursor: pointer; border-radius: 4px; max-height: 300px; object-fit: cover; }
.card-actions { margin-top: 10px; display: flex; justify-content: center; }
</style>
