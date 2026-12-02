<script setup>
import { onMounted, ref } from 'vue'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const profile = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    const res = await authApi.profile()
    profile.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="profile">
    <div v-loading="loading" class="panel">
      <div class="user-head">
        <el-avatar :size="52" class="avatar">{{ userStore.displayName.slice(0, 1) }}</el-avatar>
        <div>
          <div class="user-name">{{ userStore.displayName }}</div>
          <el-tag :type="userStore.isAdmin ? 'warning' : 'info'" size="small" effect="light">
            {{ userStore.isAdmin ? '管理员' : '学生' }}
          </el-tag>
        </div>
      </div>

      <el-descriptions v-if="profile" :column="2" border size="small">
        <el-descriptions-item label="用户名">{{ profile.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ profile.realName }}</el-descriptions-item>
        <el-descriptions-item label="学号 / 工号">{{ profile.studentNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ profile.phone || '—' }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">
          {{ profile.status === 1 ? '正常' : '已禁用' }}
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ profile.createTime }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<style scoped>
.profile {
  max-width: 760px;
}

.user-head {
  display: flex;
  gap: 14px;
  align-items: center;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid var(--lab-border);
}

.avatar {
  font-size: 18px;
  background: #185fa5;
}

.user-name {
  margin-bottom: 6px;
  font-size: 16px;
  font-weight: 500;
  color: #042c53;
}

.profile :deep(.el-descriptions__label) {
  width: 96px;
  color: #7a8698;
}
</style>
