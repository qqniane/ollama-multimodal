<template>
  <div class="home">
    <div class="welcome">
      <h1>欢迎使用 Ollama 多模态图文系统</h1>
      <p>基于 AI 的文本生图、图像描述和图文创作平台</p>
    </div>
    <el-row :gutter="20" class="nav-cards">
      <el-col :xs="24" :sm="12" :md="6" v-for="item in features" :key="item.path">
        <el-card shadow="hover" class="feature-card" @click="$router.push(item.path)">
          <el-icon :size="36"><component :is="item.icon" /></el-icon>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </el-card>
      </el-col>
    </el-row>
    <div class="guide">
      <h3>使用指南</h3>
      <el-steps :active="3" align-center>
        <el-step title="选择功能" description="从首页进入对应工具页面" />
        <el-step title="输入内容" description="输入提示词或上传图片" />
        <el-step title="生成结果" description="等待 AI 生成，查看并导出结果" />
        <el-step title="历史管理" description="在历史记录中回看和管理生成内容" />
      </el-steps>
    </div>
  </div>
</template>

<script setup>
const features = [
  { path: '/text-to-image', icon: 'Picture', title: '文本生图', desc: '输入提示词，AI 生成图片' },
  { path: '/image-to-text', icon: 'Reading', title: '图像描述', desc: '上传图片，AI 自动描述' },
  { path: '/multimodal', icon: 'Connection', title: '图文创作', desc: '图文结合，混合创作' },
  { path: '/history', icon: 'Timer', title: '历史记录', desc: '查看和管理生成历史' }
]
</script>

<style scoped>
.welcome { text-align: center; padding: 40px 0 20px; }
.welcome h1 { font-size: 28px; color: #303133; }
.welcome p { color: #909399; margin-top: 10px; }
.nav-cards { padding: 20px 0; }
.feature-card { text-align: center; cursor: pointer; padding: 30px 20px; transition: transform 0.2s; }
.feature-card:hover { transform: translateY(-4px); }
.feature-card h3 { margin: 12px 0 8px; color: #303133; }
.feature-card p { color: #909399; font-size: 13px; }
.guide { margin: 40px auto; max-width: 800px; }
.guide h3 { text-align: center; margin-bottom: 20px; color: #303133; }
</style>
