<template>
  <el-header class="navbar">
    <div class="navbar-container">
      <div class="navbar-left">
        <router-link to="/" class="logo">
          <span class="logo-text">🎨 动漫世界</span>
        </router-link>
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          class="navbar-menu"
          @select="handleMenuSelect"
          :ellipsis="false"
        >
          <el-menu-item index="/">{{ t('common.home') }}</el-menu-item>
          <el-menu-item index="/characters">{{ t('common.characters') }}</el-menu-item>
          <el-menu-item index="/media">{{ t('common.movies') }}</el-menu-item>
          <el-menu-item index="/games">{{ t('common.games') }}</el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/messages">📬 {{ t('common.mailbox') }}</el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin">🔧 {{ t('common.admin') }}</el-menu-item>
        </el-menu>
      </div>
      <div class="navbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索..."
          class="search-input"
          @keyup.enter="handleSearch"
          style="--el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="currentLanguage" @change="handleLanguageChange" class="language-select" style="--el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
          <el-option label="中文" value="zh-CN" />
          <el-option label="English" value="en-US" />
        </el-select>
        <template v-if="userStore.isLoggedIn">
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  {{ t('common.profile') }}
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout">
                  {{ t('common.logout') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button @click="$router.push('/login')">{{ t('common.login') }}</el-button>
          <el-button type="primary" @click="$router.push('/register')">
            {{ t('common.register') }}
          </el-button>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { Search, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { locale, t } = useI18n()

const searchKeyword = ref('')
const currentLanguage = ref(localStorage.getItem('language') || 'zh-CN')

const activeMenu = computed(() => {
  return route.path
})

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/characters',
      query: { keyword: searchKeyword.value }
    })
  }
}

const handleLanguageChange = (lang) => {
  locale.value = lang
  localStorage.setItem('language', lang)
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.navbar {
  background: rgba(10, 10, 10, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 0, 140, 0.3);
  padding: 0;
  height: 60px;
  line-height: 60px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.5);
}

.navbar-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.navbar-left {
  display: flex;
  align-items: center;
}

.logo {
  text-decoration: none;
  margin-right: 30px;
}

.logo-text {
  font-size: 22px;
  font-weight: bold;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: logoGlow 2s ease-in-out infinite alternate;
}

@keyframes logoGlow {
  from {
    text-shadow: 0 0 10px rgba(255, 0, 140, 0.7);
  }
  to {
    text-shadow: 0 0 20px rgba(0, 242, 254, 0.9);
  }
}

.navbar-menu {
  border-bottom: none;
  background: transparent;
}

.el-menu-item {
  color: #ccc !important;
  transition: all 0.3s ease;
  position: relative;
}

.el-menu-item:hover {
  color: #fff !important;
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.el-menu-item.is-active {
  color: #ff008c !important;
  font-weight: bold;
}

.el-menu-item.is-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  border-radius: 3px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.search-input {
  width: 200px;
  background-color: #1a1a1a;
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

/* 直接作用于Element Plus输入框样式，覆盖所有可能的默认样式 */
:deep(.el-input__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

:deep(.el-input__inner) {
  background-color: #1a1a1a !important;
  color: #fff !important;
  border: none !important;
}

/* 聚焦状态样式 - 使用统一的浅色背景 */
:deep(.el-input__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-input__wrapper.is-focus .el-input__inner) {
  background-color: #2a2a2a !important;
}

:deep(.el-input__prefix-inner) {
  color: #ccc;
}

.language-select {
  width: 120px;
}

/* 语言选择器样式 - 与游戏界面筛选框保持一致 */
.language-select :deep(.el-select__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

.language-select :deep(.el-select__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

.language-select :deep(.el-select__caret) {
  color: #ccc !important;
}

.language-select :deep(.el-select__placeholder),
.language-select :deep(.el-select__input) {
  color: #fff !important;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  color: #ccc;
  transition: color 0.3s ease;
}

.user-info:hover {
  color: #fff;
}
</style>

