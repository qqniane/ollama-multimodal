<template>
  <div class="page">
    <h2>个人中心</h2>

    <el-row :gutter="20">
      <el-col :md="12">
        <el-card class="section">
          <h3>个人信息</h3>
          <el-form :model="profile" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="profile.username" disabled />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profile.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="头像">
              <el-upload :auto-upload="false" :show-file-list="false" :on-change="onAvatarChange"
                accept="image/*">
                <el-avatar :size="64" :src="profile.avatar">
                  <el-icon :size="32"><User /></el-icon>
                </el-avatar>
              </el-upload>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="section">
          <h3>修改密码</h3>
          <el-form :model="pwdForm" label-width="100px">
            <el-form-item label="旧密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changing" @click="changePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :md="12">
        <el-card class="section">
          <h3>使用统计</h3>
          <el-row :gutter="12" v-if="stats">
            <el-col :span="6" v-for="s in statItems" :key="s.key">
              <el-statistic :title="s.label" :value="stats[s.key] || 0" />
            </el-col>
          </el-row>
        </el-card>

        <el-card class="section">
          <h3>我的收藏</h3>
          <div v-if="!favs.length" class="empty">暂无收藏</div>
          <div v-for="f in favs" :key="f.id" class="fav-item">
            <el-tag size="small" :type="typeColor(f.type)">{{ typeLabel(f.type) }}</el-tag>
            <span class="fav-text">{{ f.inputText?.substring(0, 40) || f.outputContent?.substring(0, 40) || '无内容' }}</span>
            <span class="fav-time">{{ f.createTime }}</span>
            <el-button size="small" type="danger" @click="removeFav(f.id)">取消</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getProfile, updateProfile, changePassword, uploadAvatar, getStats } from '../api/auth'
import { getFavorites, removeFavorite } from '../api/favorite'
import { ElMessage } from 'element-plus'

const profile = reactive({ username: '', phone: '', avatar: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })
const saving = ref(false)
const changing = ref(false)
const stats = ref(null)
const favs = ref([])

const statItems = [
  { key: 'total', label: '总生成' },
  { key: 'imageGen', label: '文本生图' },
  { key: 'textDesc', label: '图像描述' },
  { key: 'mixed', label: '图文创作' }
]

function typeLabel(t) {
  return { IMAGE_GEN: '文本生图', TEXT_DESC: '图像描述', MIXED: '图文创作' }[t] || t
}
function typeColor(t) {
  return { IMAGE_GEN: '', TEXT_DESC: 'success', MIXED: 'warning' }[t] || ''
}

async function loadData() {
  const [prof, s, f] = await Promise.all([getProfile(), getStats(), getFavorites({ page: 1, size: 50 })])
  Object.assign(profile, prof.data)
  stats.value = s.data
  favs.value = f.data.records || []
}

async function onAvatarChange(file) {
  await uploadAvatar(file.raw)
  await loadData()
  ElMessage.success('头像已更新')
}

async function saveProfile() {
  saving.value = true
  try {
    await updateProfile({ phone: profile.phone })
    ElMessage.success('保存成功')
  } finally { saving.value = false }
}

async function changePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }
  changing.value = true
  try {
    await changePassword(pwdForm)
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } finally { changing.value = false }
}

async function removeFav(id) {
  await removeFavorite(id)
  favs.value = favs.value.filter(f => f.id !== id)
  ElMessage.success('已取消收藏')
}

onMounted(loadData)
</script>

<style scoped>
.page { max-width: 1100px; margin: 0 auto; }
.section { margin-bottom: 20px; }
.section h3 { margin-bottom: 16px; color: #303133; }
.empty { color: #c0c4cc; text-align: center; padding: 20px; }
.fav-item { display: flex; align-items: center; gap: 10px; padding: 10px 0; border-bottom: 1px solid #ebeef5; }
.fav-text { flex: 1; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.fav-time { color: #c0c4cc; font-size: 12px; }
</style>
