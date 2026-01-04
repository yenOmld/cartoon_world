<template>
  <div id="app" :class="{ 'non-auth-page': !isAuthPage }">
    <router-view />
    <!-- AI 侧边栏 - 在非登录/注册页面显示 -->
    <AISidebar v-if="showAISidebar" />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AISidebar from '@/components/AISidebar.vue'
import { useAISidebarStore } from '@/stores/aiSidebar'

const route = useRoute()
const aiSidebarStore = useAISidebarStore()

// 初始化侧边栏状态
onMounted(() => {
  aiSidebarStore.init()
})

// 在登录、注册、管理员登录和管理员界面不显示侧边栏
const hideSidebarPages = ['Login', 'Register', 'AdminLogin']
//const hideSidebarPages = ['Login', 'Register', 'AdminLogin', 'AdminPanel', 'CrawlerManagement']
const showAISidebar = computed(() => {
  return !hideSidebarPages.includes(route.name)
})

// 判断是否为认证页面（登录、注册、管理员登录）
const isAuthPage = computed(() => {
  return hideSidebarPages.includes(route.name)
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
  background-color: #0a0a0a;
  color: #fff;
  overflow-x: hidden;
}

#app {
  min-height: 100vh;
  background-color: #0a0a0a;
}

/* 为非认证页面添加顶部内边距，避免被固定的NavBar遮挡 */
#app.non-auth-page {
  padding-top: 55px;
}
</style>

