<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="not-found">
    <div class="code">404</div>
    <p class="text">页面不存在，或者你没有访问权限</p>
    <el-button type="primary" @click="router.push('/dashboard')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: var(--lab-bg);
}

.code {
  font-size: 64px;
  font-weight: 600;
  line-height: 1;
  color: #c8d3e0;
}

.text {
  margin: 0 0 6px;
  font-size: 14px;
  color: #7a8698;
}
</style>
