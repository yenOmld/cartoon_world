<template>
  <div class="admin-nav-wrapper">
    <el-menu
      mode="horizontal"
      :default-active="activeMenu"
      class="admin-nav-menu"
      @select="handleSelect"
    >
      <el-menu-item index="/admin">
        {{ t('admin.navDatabase') }}
      </el-menu-item>
      <el-menu-item index="/admin/messages">
        {{ t('common.mailbox') }}
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const activeMenu = computed(() => {
  if (route.path.startsWith('/admin/messages')) {
    return '/admin/messages'
  }
  return '/admin'
})

const handleSelect = (index) => {
  router.push(index)
}
</script>

<style scoped>
.admin-nav-wrapper {
  background: rgba(30, 30, 30, 0.8);
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
  padding: 0 10px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.admin-nav-menu {
  border-bottom: none;
  background-color: transparent;
}

:deep(.el-menu--horizontal) {
  background-color: transparent;
}

:deep(.el-menu-item) {
  color: #e0e0e0;
  background-color: transparent;
  transition: all 0.3s;
}

:deep(.el-menu-item:hover) {
  color: #ff008c;
  background-color: transparent;
}

:deep(.el-menu-item.is-active) {
  color: #ff008c;
  background-color: transparent;
}

:deep(.el-menu--horizontal > .el-menu-item.is-active::after) {
  background-color: #ff008c;
}
</style>


