import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api'

const TOKEN_KEY = 'lab_token'
const USER_KEY = 'lab_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

/**
 * 用户状态：token 与登录信息。
 * <p>
 * 用 Pinia 的组合式写法（setup store），和组件里的 ref/computed 心智一致，
 * 也比 options 写法更容易抽取复用逻辑。
 * token 同步写 localStorage，刷新页面后登录态不丢。
 */
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(readUser())

  const isLogin = computed(() => Boolean(token.value))
  const isAdmin = computed(() => userInfo.value?.role === 1)
  const displayName = computed(() => userInfo.value?.realName || userInfo.value?.username || '未登录')

  async function login(form) {
    const res = await authApi.login(form)
    const data = res.data
    token.value = data.token
    userInfo.value = {
      id: data.id,
      username: data.username,
      realName: data.realName,
      role: data.role,
      roleName: data.roleName,
      studentNo: data.studentNo,
    }
    localStorage.setItem(TOKEN_KEY, token.value)
    localStorage.setItem(USER_KEY, JSON.stringify(userInfo.value))
    return data
  }

  async function register(form) {
    return authApi.register(form)
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, userInfo, isLogin, isAdmin, displayName, login, register, logout }
})
