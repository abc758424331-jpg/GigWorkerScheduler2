<script setup>
import ShiftCalendar from './components/ShiftCalendar.vue'
import UserList from './components/UserList.vue'
import StatsDashboard from './components/StatsDashboard.vue'
import ShiftMarket from './components/ShiftMarket.vue'
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Calendar, Shop, UserFilled, DataAnalysis } from '@element-plus/icons-vue'

const currentUser = ref(null)
const loginForm = ref({ username: '', password: '' })
const isManager = computed(() => currentUser.value?.role === 'MANAGER')
const activeMenu = ref('calendar')

const loginLoading = ref(false)

const fetchMe = async () => {
  try {
    const res = await axios.get('http://localhost:8080/auth/me', { withCredentials: true })
    currentUser.value = res.data
  } catch {}
}

const login = async () => {
  loginLoading.value = true
  try {
    const res = await axios.post('http://localhost:8080/auth/login', loginForm.value, { withCredentials: true })
    currentUser.value = res.data
    activeMenu.value = 'calendar'
    ElMessage.success('登录成功')
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '登录失败')
  } finally {
    loginLoading.value = false
  }
}

const logout = async () => {
  try {
    await axios.post('http://localhost:8080/auth/logout', null, { withCredentials: true })
  } catch {}
  currentUser.value = null
}

const visibleMenus = computed(() => {
  return isManager.value
    ? [
        { key: 'calendar', label: '排班日历', icon: 'Calendar' },
        { key: 'market', label: '换班市场', icon: 'Shop' },
        { key: 'users', label: '员工花名册', icon: 'UserFilled' },
        { key: 'stats', label: '统计分析', icon: 'DataAnalysis' }
      ]
    : [
        { key: 'calendar', label: '排班日历', icon: 'Calendar' },
        { key: 'market', label: '换班市场', icon: 'Shop' }
      ]
})

onMounted(fetchMe)
</script>

<template>
  <div class="app-container">
    <el-container class="layout-root">
      <el-header class="main-header">
        <div class="header-flex">
          <h1>🚀 灵活用工排班系统 (Gig Worker Scheduler)</h1>
          <div class="auth-box">
            <template v-if="currentUser">
              <el-tag type="success" class="auth-tag">{{ currentUser.realName || currentUser.username }} ({{ currentUser.role }})</el-tag>
              <el-button size="small" @click="logout">退出</el-button>
            </template>
          </div>
        </div>
      </el-header>

      <el-container class="layout-body" v-if="currentUser">
        <el-aside width="220px" class="sidebar">
          <el-menu :default-active="activeMenu" @select="activeMenu = $event">
            <el-menu-item v-for="m in visibleMenus" :key="m.key" :index="m.key">
              <el-icon style="margin-right:8px;">
                <component :is="m.icon === 'Calendar' ? Calendar : (m.icon === 'Shop' ? Shop : (m.icon === 'UserFilled' ? UserFilled : DataAnalysis))" />
              </el-icon>
              <span>{{ m.label }}</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <el-main class="content">
          <div v-show="activeMenu === 'calendar'">
            <el-card>
              <ShiftCalendar :is-manager="isManager" :current-user="currentUser" />
            </el-card>
          </div>
          <div v-show="activeMenu === 'market'">
            <el-card>
              <ShiftMarket />
            </el-card>
          </div>
          <div v-show="activeMenu === 'users' && isManager">
            <UserList />
          </div>
          <div v-show="activeMenu === 'stats' && isManager">
            <el-card>
              <StatsDashboard />
            </el-card>
          </div>
        </el-main>
      </el-container>

      <div v-else class="login-overlay">
        <div class="login-wrap">
          <el-card class="login-card">
            <div class="login-title">登录</div>
            <el-form label-position="top">
              <el-form-item label="用户名">
                <el-input v-model="loginForm.username" class="login-input" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="loginForm.password" type="password" class="login-input" />
              </el-form-item>
              <el-button type="primary" class="login-btn" :loading="loginLoading" @click="login">登录</el-button>
            </el-form>
          </el-card>
        </div>
      </div>
    </el-container>
  </div>
</template>

<style>
body { margin: 0; background-color: #f0f2f5; }
.main-header { background-color: #409EFF; color: white; min-height: 72px; padding: 12px 16px; padding-top: env(safe-area-inset-top); }
.app-container { min-height: 100dvh; }
.layout-root { height: 100%; }
.layout-body { height: calc(100dvh - 72px); }
.header-flex { display: flex; justify-content: space-between; align-items: center; }
.auth-box { display: flex; align-items: center; flex-wrap: wrap; gap: 8px 12px; }
.auth-input { width: 160px; }
.auth-tag { margin-right: 8px; }
.sidebar { background: #fff; border-right: 1px solid #e5e7eb; padding: 8px 0; }
.content { padding: 16px; }
.login-overlay { position: fixed; top: 72px; left: 0; right: 0; bottom: 0; display: grid; place-items: center; }
.login-wrap { width: 380px; }
.login-title { font-size: 20px; margin-bottom: 12px; text-align: center; }
.login-input { width: 100%; }
.login-btn { width: 100%; }
.content .el-card { overflow: visible; }
.login-overlay { background: linear-gradient(135deg, #f5f7ff 0%, #f0f9ff 100%); }
.login-card { border-radius: 12px; box-shadow: 0 12px 24px rgba(0,0,0,0.08); }
</style>
