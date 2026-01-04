import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAISidebarStore = defineStore('aiSidebar', () => {
  const isCollapsed = ref(false)

  const toggleCollapse = () => {
    isCollapsed.value = !isCollapsed.value
    // 保存到 localStorage
    localStorage.setItem('aiSidebarCollapsed', isCollapsed.value.toString())
  }

  // 初始化时从 localStorage 读取状态
  const init = () => {
    const saved = localStorage.getItem('aiSidebarCollapsed')
    if (saved !== null) {
      isCollapsed.value = saved === 'true'
    }
  }

  return {
    isCollapsed,
    toggleCollapse,
    init
  }
})

