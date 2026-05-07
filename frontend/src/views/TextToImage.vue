<template>
  <div class="page">
    <h2>文本生图</h2>
    <p class="subtitle">输入提示词，AI 为您生成图片</p>

    <el-card class="form-card">
      <el-form :model="form" label-width="80px">
        <el-form-item label="提示词">
          <el-input v-model="form.prompt" type="textarea" :rows="4"
            placeholder="请描述您想生成的图片，例如：一只可爱的橘猫坐在窗台上，阳光洒在它的身上..." />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="6">
            <el-form-item label="风格">
              <el-select v-model="form.style" style="width:100%">
                <el-option v-for="s in styles" :key="s" :value="s" :label="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="尺寸">
              <el-select v-model="form.size" style="width:100%">
                <el-option v-for="s in sizes" :key="s" :value="s" :label="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="数量">
              <el-input-number v-model="form.count" :min="1" :max="4" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item>
              <el-button type="primary" :loading="generating" @click="generate" style="width:100%">
                开始生成
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <div v-if="generating" class="loading-area">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>AI 正在为您生成图片，请稍候...</p>
    </div>

    <div v-if="images.length" class="result-area">
      <h3>生成结果</h3>
      <el-row :gutter="16">
        <el-col :sm="12" :md="8" v-for="(img, i) in images" :key="i">
          <ImageCard :src="img" @regenerate="generate" @favorite="handleFavorite" @delete="handleDeleteImg(i)" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { textToImage } from '../api/generation'
import { addFavorite } from '../api/favorite'
import ImageCard from '../components/ImageCard.vue'
import { ElMessage } from 'element-plus'

const styles = ['无', '写实', '动漫', '油画', '素描', '水彩', '赛博朋克', '像素风']
const sizes = ['512x512', '768x512', '768x768', '1024x768']

const form = reactive({ prompt: '', style: '无', size: '512x512', count: 1 })
const generating = ref(false)
const images = ref([])
const lastRecordId = ref(null)

async function generate() {
  if (!form.prompt.trim()) {
    ElMessage.warning('请输入提示词')
    return
  }
  generating.value = true
  try {
    const res = await textToImage(form)
    images.value = res.data.images
    lastRecordId.value = res.data.recordId
  } finally { generating.value = false }
}

async function handleFavorite() {
  if (lastRecordId.value) {
    await addFavorite(lastRecordId.value)
    ElMessage.success('已收藏')
  }
}

function handleDeleteImg(i) {
  images.value.splice(i, 1)
}
</script>

<style scoped>
.page { max-width: 1200px; margin: 0 auto; }
.subtitle { color: #909399; margin-bottom: 20px; }
.form-card { margin-bottom: 20px; }
.loading-area { text-align: center; padding: 60px 0; color: #409eff; }
.loading-area p { margin-top: 12px; }
.result-area { margin-top: 30px; }
.result-area h3 { margin-bottom: 16px; color: #303133; }
</style>
