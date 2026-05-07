<template>
  <el-header class="app-header">
    <div class="logo" @click="$router.push('/')">Ollama 多模态图文</div>
    <el-menu mode="horizontal" :default-active="activeMenu" router>
      <el-menu-item index="/">首页</el-menu-item>
      <el-menu-item index="/text-to-image">文本生图</el-menu-item>
      <el-menu-item index="/image-to-text">图像描述</el-menu-item>
      <el-menu-item index="/multimodal">图文创作</el-menu-item>
      <el-menu-item index="/history">历史记录</el-menu-item>
    </el-menu>
    <div class="user-area">
      <el-dropdown @command="handleCommand">
        <span class="user-name">
          <el-icon><User /></el-icon> {{ userStore.username }}
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => '/' + route.path.split('/')[1])

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.app-header {
  position: fixed; top: 0; left: 0; right: 0; z-index: 1000;
  display: flex; align-items: center; background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08); height: 60px;
}
.logo {
  font-size: 18px; font-weight: bold; color: #409eff; cursor: pointer;
  margin-right: 30px; white-space: nowrap;
}
.el-menu { flex: 1; border-bottom: none !important; }
.user-area { margin-left: auto; cursor: pointer; }
.user-name { display: flex; align-items: center; gap: 4px; color: #333; }
</style>
