<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await userStore.login({ ...form })
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } catch {
    // 错误提示已由 axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="brand-side">
      <div class="brand-inner">
        <div class="brand-mark">LAB</div>
        <h1>实验室设备预约系统</h1>
        <p class="brand-desc">
          一套业务，三种技术视角：<br />
          Servlet + JSP + JDBC、Spring Boot + MyBatis、Vue 3 + Pinia
        </p>
        <ul class="brand-points">
          <li>时段冲突检测，同一设备不会重复预约</li>
          <li>乐观锁控制，并发审批不会重复处理</li>
          <li>JWT 无状态鉴权，前后端彻底分离</li>
        </ul>
      </div>
    </div>

    <div class="form-side">
      <div class="form-box">
        <h2>登录</h2>
        <p class="form-sub">请使用学号账号登录，管理员可审批预约申请</p>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @submit.prevent="handleSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" :prefix-icon="'User'" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="'Lock'"
              show-password
              @keyup.enter="handleSubmit"
            />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleSubmit">
            登 录
          </el-button>
        </el-form>

        <div class="form-foot">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>

        <div class="demo-box">
          <div class="demo-title">演示账号（点击填入）</div>
          <div class="demo-list">
            <el-button text size="small" @click="fill('admin')">admin / 123456（管理员）</el-button>
            <el-button text size="small" @click="fill('student')">student / 123456（学生）</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #fff;
}

.brand-side {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46%;
  padding: 48px;
  color: #eaf3fb;
  background: #12395f;
}

.brand-inner {
  max-width: 380px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  margin-bottom: 26px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #12395f;
  background: #cfe4f7;
  border-radius: 11px;
}

.brand-inner h1 {
  margin: 0 0 14px;
  font-size: 26px;
  font-weight: 600;
  line-height: 1.35;
}

.brand-desc {
  margin: 0 0 28px;
  font-size: 13.5px;
  line-height: 1.9;
  color: #a9c6e0;
}

.brand-points {
  padding: 0;
  margin: 0;
  list-style: none;
}

.brand-points li {
  position: relative;
  padding-left: 18px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #cfe0ef;
}

.brand-points li::before {
  position: absolute;
  top: 8px;
  left: 0;
  width: 6px;
  height: 6px;
  content: '';
  background: #6fb1e8;
  border-radius: 50%;
}

.form-side {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.form-box {
  width: 100%;
  max-width: 360px;
}

.form-box h2 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 600;
  color: #042c53;
}

.form-sub {
  margin: 0 0 26px;
  font-size: 13px;
  color: #7a8698;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  padding: 20px 0;
  font-size: 15px;
  background: #185fa5;
  border-color: #185fa5;
}

.form-foot {
  margin-top: 18px;
  font-size: 13px;
  color: #7a8698;
  text-align: center;
}

.demo-box {
  padding: 12px 14px;
  margin-top: 26px;
  background: #f7f9fc;
  border: 1px solid var(--lab-border);
  border-radius: 9px;
}

.demo-title {
  margin-bottom: 4px;
  font-size: 12px;
  color: #9aa5b4;
}

.demo-list {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

@media (max-width: 860px) {
  .brand-side {
    display: none;
  }
}
</style>
