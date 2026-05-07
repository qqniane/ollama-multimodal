<template>
  <div class="page">
    <h2>历史记录</h2>
    <el-card class="filter-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="6">
          <el-select v-model="filterType" placeholder="任务类型" clearable style="width:100%">
            <el-option value="IMAGE_GEN" label="文本生图" />
            <el-option value="TEXT_DESC" label="图像描述" />
            <el-option value="MIXED" label="图文创作" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-input v-model="keyword" placeholder="搜索输入内容..." clearable @clear="search" />
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="search">搜索</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-table :data="records" stripe v-loading="loading" class="result-table">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="typeColor(row.type)">{{ typeLabel(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="inputText" label="输入内容" min-width="200" show-overflow-tooltip />
      <el-table-column label="结果预览" min-width="150">
        <template #default="{ row }">
          <span v-if="row.outputContent">{{ row.outputContent?.substring(0, 50) }}...</span>
          <el-image v-if="getImageUrls(row).length"
            :src="getImageUrls(row)[0]" style="width:60px;height:60px" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button-group>
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="warning" @click="regenerateFrom(row)">重生成</el-button>
            <el-button size="small" type="success" @click="handleFav(row)">收藏</el-button>
            <el-button size="small" type="danger" @click="handleDel(row)">删除</el-button>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination v-if="total > pageSize" class="pagination"
      v-model:current-page="pageNum" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" @current-change="fetchRecords" />

    <el-dialog v-model="detailVisible" title="记录详情" width="700px">
      <div v-if="detail" class="detail-content">
        <p><strong>类型：</strong>{{ typeLabel(detail.type) }}</p>
        <p><strong>输入文本：</strong>{{ detail.inputText || '无' }}</p>
        <div v-if="detail.inputImageUrl">
          <strong>输入图片：</strong>
          <img :src="detail.inputImageUrl" style="max-width:300px" />
        </div>
        <p><strong>输出文本：</strong>{{ detail.outputContent || '无' }}</p>
        <div v-if="getImageUrls(detail).length">
          <strong>输出图片：</strong>
          <img v-for="u in getImageUrls(detail)" :key="u" :src="u" style="max-width:200px;margin:4px" />
        </div>
        <p><strong>风格：</strong>{{ detail.style || '无' }}</p>
        <p><strong>尺寸：</strong>{{ detail.size || '无' }}</p>
        <p><strong>时间：</strong>{{ detail.createTime }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRecords, getRecordDetail, deleteRecord } from '../api/record'
import { addFavorite } from '../api/favorite'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const records = ref([])
const loading = ref(false)
const filterType = ref('')
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)

function typeLabel(t) {
  return { IMAGE_GEN: '文本生图', TEXT_DESC: '图像描述', MIXED: '图文创作' }[t] || t
}
function typeColor(t) {
  return { IMAGE_GEN: 'primary', TEXT_DESC: 'success', MIXED: 'warning' }[t] || ''
}
function getImageUrls(row) {
  try {
    return row.outputImageUrls ? JSON.parse(row.outputImageUrls) : []
  } catch { return [] }
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await getRecords({
      page: pageNum.value, size: pageSize.value,
      type: filterType.value || undefined, keyword: keyword.value || undefined
    })
    records.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function search() { pageNum.value = 1; fetchRecords() }

async function viewDetail(row) {
  const res = await getRecordDetail(row.id)
  detail.value = res.data
  detailVisible.value = true
}

function regenerateFrom(row) {
  const map = { IMAGE_GEN: '/text-to-image', TEXT_DESC: '/image-to-text', MIXED: '/multimodal' }
  router.push(map[row.type] || '/')
}

async function handleFav(row) {
  await addFavorite(row.id)
  ElMessage.success('已收藏')
}

async function handleDel(row) {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  await deleteRecord(row.id)
  ElMessage.success('已删除')
  fetchRecords()
}

onMounted(fetchRecords)
</script>

<style scoped>
.page { max-width: 1200px; margin: 0 auto; }
.filter-card { margin-bottom: 20px; }
.result-table { width: 100%; }
.pagination { margin-top: 20px; justify-content: flex-end; }
.detail-content p { margin: 8px 0; }
</style>
