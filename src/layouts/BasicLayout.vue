<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 菜单直接从路由表推导，新增页面只需改 router/index.js，不用再改这里
const menus = computed(() => {
  const layoutRoute = router.options.routes.find((item) => item.path === '/')
  return (layoutRoute?.children || []).filter((item) => !item.meta?.admin || userStore.isAdmin)
})

const currentTitle = computed(() => route.meta.title || '')

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消',
    })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户点了取消，不做处理
  }
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="216px" class="aside">
      <div class="logo">
        <div class="logo-mark">LAB</div>
        <div class="logo-text">实验室设备预约</div>
      </div>

      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="`/${item.path}`">
          <el-icon><component :is="item.meta.icon" /></el-icon>
          <span>{{ item.meta.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ currentTitle }}</div>
        <el-dropdown trigger="click" @command="handleLogout">
          <span class="user-chip">
            <el-avatar :size="28" class="avatar">{{ userStore.displayName.slice(0, 1) }}</el-avatar>
            <span class="user-name">{{ userStore.displayName }}</span>
            <el-tag v-if="userStore.isAdmin" size="small" type="warning" effect="light">管理员</el-tag>
            <el-tag v-else size="small" type="info" effect="light">学生</el-tag>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-right: 1px solid var(--lab-border);
}

.logo {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 18px 18px 16px;
}

.logo-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 0.5px;
  background: #185fa5;
  border-radius: 9px;
}

.logo-text {
  font-size: 14px;
  font-weight: 600;
  color: #042c53;
}

.menu {
  flex: 1;
  border-right: none;
  padding: 4px 8px;
}

.menu :deep(.el-menu-item) {
  height: 42px;
  margin-bottom: 2px;
  font-size: 14px;
  border-radius: 8px;
}

.menu :deep(.el-menu-item.is-active) {
  color: #185fa5;
  background: #e6f1fb;
}

.aside-footer {
  padding: 14px 18px;
  font-size: 11px;
  line-height: 1.6;
  color: #b4bcc8;
  border-top: 1px solid var(--lab-border);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 58px;
  background: #fff;
  border-bottom: 1px solid var(--lab-border);
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #042c53;
}

.user-chip {
  display: flex;
  gap: 8px;
  align-items: center;
  cursor: pointer;
  outline: none;
}

.avatar {
  font-size: 12px;
  background: #185fa5;
}

.user-name {
  font-size: 13px;
  color: #3a4453;
}

.main {
  padding: 24px;
  overflow-y: auto;
  background: var(--lab-bg);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.16s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .aside {
    width: 64px !important;
  }

  .logo-text,
  .aside-footer,
  .menu :deep(.el-menu-item span) {
    display: none;
  }

  .logo {
    justify-content: center;
    padding: 18px 0 16px;
  }

  .user-name {
    display: none;
  }
}
</style>
