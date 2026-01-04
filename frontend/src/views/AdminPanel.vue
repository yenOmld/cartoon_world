<template>
  <el-container class="admin-container">
    <el-header class="admin-header">
      <h1>🔧 管理员</h1>
      <div class="header-actions">
        <el-button @click="handleLogout">
          {{ t('common.logout') }}
        </el-button>
      </div>
    </el-header>
    <el-main>
      <AdminNav />
      
      <!-- 信箱页面（独立页面，不包含在标签页中） -->
      <MessageCenter v-if="showMessages" :embedded="true" />
      
      <!-- 数据库管理内容 -->
      <div v-else>
      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="4" v-for="stat in statistics" :key="stat.label">
          <el-card shadow="hover">
            <div class="stat-card">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 人物管理 -->
        <el-tab-pane :label="t('admin.characters')" name="characters">
          <div class="tab-actions">
            <el-input-number
              v-model="characterImportLimit"
              :min="1"
              :max="200"
              :step="10"
              style="width: 150px; margin-right: 10px;"
              :disabled="importingCharacters"
            />
            <el-button type="primary" @click="handleImportCharacters" :loading="importingCharacters">
              {{ importingCharacters ? t('admin.importing') : t('admin.importAniListCharacters') }}
            </el-button>
          </div>
          <EntityManager
            ref="characterManagerRef"
            entity-type="characters"
            :columns="characterColumns"
            :form-fields="characterFormFields"
            :title="t('admin.characters')"
          />
        </el-tab-pane>

        <!-- 电影管理 -->
        <el-tab-pane :label="t('admin.movies')" name="movies">
          <div class="tab-actions">
            <el-button type="primary" @click="handleImportMovies" :loading="importingMovies">
              {{ importingMovies ? t('admin.importing') : t('admin.importAniListMovies') }}
            </el-button>
          </div>
          <EntityManager
            ref="movieManagerRef"
            entity-type="movies"
            :columns="movieColumns"
            :form-fields="movieFormFields"
            :title="t('admin.movies')"
          />
        </el-tab-pane>

        <!-- 游戏管理 -->
        <el-tab-pane :label="t('admin.games')" name="games">
          <div class="tab-actions">
            <el-checkbox v-model="importRelatedOnly">{{ t('game.importRelatedOnly') }}</el-checkbox>
            <el-button type="primary" @click="handleImportGames" :loading="importingGames">
              {{ importingGames ? t('game.importing') : t('game.importFreeToPlay') }}
            </el-button>
          </div>
          <EntityManager
            ref="gameManagerRef"
            entity-type="games"
            :columns="gameColumns"
            :form-fields="gameFormFields"
            :title="t('admin.games')"
          />
        </el-tab-pane>

        <!-- 用户管理 -->
        <el-tab-pane :label="t('admin.users')" name="users">
          <EntityManager
            entity-type="users"
            :columns="userColumns"
            :form-fields="userFormFields"
            :title="t('admin.users')"
            :disable-create="true"
          />
        </el-tab-pane>

        <!-- AI对话记录 -->
        <el-tab-pane :label="t('admin.conversations')" name="conversations">
          <EntityManager
            entity-type="ai-conversations"
            :columns="conversationColumns"
            :form-fields="[]"
            :title="t('admin.conversations')"
            :disable-create="true"
            :disable-edit="true"
          />
        </el-tab-pane>

      </el-tabs>
      </div>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import EntityManager from '@/components/EntityManager.vue'
import AdminNav from '@/components/AdminNav.vue'
import MessageCenter from '@/views/MessageCenter.vue'
import api from '@/api'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const { t } = useI18n()
const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const activeTab = ref('characters')
const showMessages = computed(() => route.path.startsWith('/admin/messages'))
const gameManagerRef = ref(null)
const importingGames = ref(false)
const importRelatedOnly = ref(true)
const importingMovies = ref(false)
const movieManagerRef = ref(null)
const characterManagerRef = ref(null)
const importingCharacters = ref(false)
const characterImportLimit = ref(50)
const statistics = ref([
  { label: t('admin.totalCharacters'), value: 0 },
  { label: t('admin.totalMovies'), value: 0 },
  { label: t('admin.totalGames'), value: 0 },
  { label: t('admin.totalUsers'), value: 0 },
  { label: t('admin.totalConversations'), value: 0 }
])

// 人物列定义
const characterColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: t('admin.name'), minWidth: 120 },
  { prop: 'nameEn', label: t('admin.nameEn'), minWidth: 150 },
  { prop: 'category', label: t('admin.category'), width: 100 },
  { prop: 'originWork', label: t('admin.originWork'), minWidth: 120 },
  { prop: 'popularity', label: t('admin.popularity'), width: 100 },
  { prop: 'createTime', label: t('admin.createTime'), width: 180 }
]

// 人物表单字段
const characterFormFields = [
  { prop: 'name', label: t('admin.name'), type: 'input', required: true },
  { prop: 'nameEn', label: t('admin.nameEn'), type: 'input' },
  { prop: 'alias', label: t('admin.alias'), type: 'input' },
  { prop: 'category', label: t('admin.category'), type: 'select', options: ['日漫', '美漫', '国漫'] },
  { prop: 'originWork', label: t('admin.originWork'), type: 'input' },
  { prop: 'birthDate', label: t('admin.birthDate'), type: 'date' },
  { prop: 'description', label: t('admin.description'), type: 'textarea', rows: 8 },
  { prop: 'descriptionEn', label: t('admin.descriptionEn'), type: 'textarea', rows: 4 },
  { prop: 'imageUrl', label: t('admin.imageUrl'), type: 'image' },
  { prop: 'videoUrl', label: t('admin.videoUrl'), type: 'input' },
  { prop: 'popularity', label: t('admin.popularity'), type: 'number' }
]

// 动漫列定义
const movieColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'title', label: t('admin.title'), minWidth: 150 },
  { prop: 'titleEn', label: t('admin.titleEn'), minWidth: 150 },
  { prop: 'category', label: t('admin.category'), width: 100 },
  { prop: 'releaseDate', label: t('admin.releaseDate'), width: 120 },
  { prop: 'rating', label: t('admin.rating'), width: 100 },
  { prop: 'createTime', label: t('admin.createTime'), width: 180 }
]

// 动漫表单字段
const movieFormFields = [
  { prop: 'title', label: t('admin.movieTitle'), type: 'input', required: true },
  { prop: 'titleEn', label: t('admin.titleEn'), type: 'input' },
  { prop: 'category', label: t('admin.category'), type: 'input' },
  { prop: 'releaseDate', label: t('admin.releaseDate'), type: 'date' },
  { prop: 'duration', label: t('admin.duration'), type: 'number' },
  { prop: 'description', label: t('admin.description'), type: 'textarea', rows: 4 },
  { prop: 'descriptionEn', label: t('admin.descriptionEn'), type: 'textarea', rows: 4 },
  { prop: 'coverUrl', label: t('admin.coverUrl'), type: 'input' },
  { prop: 'videoUrl', label: t('admin.videoUrl'), type: 'input' },
  { prop: 'rating', label: t('admin.rating'), type: 'number', step: 0.1 }
]

// 游戏列定义
const gameColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: t('admin.name'), minWidth: 150 },
  { prop: 'gameType', label: t('admin.gameType'), width: 120 },
  { prop: 'platform', label: t('admin.platform'), width: 100 },
  { prop: 'rating', label: t('admin.rating'), width: 100 },
  { prop: 'createTime', label: t('admin.createTime'), width: 180 }
]

// 游戏表单字段
const gameFormFields = [
  { prop: 'name', label: t('admin.name'), type: 'input', required: true },
  { prop: 'nameEn', label: t('admin.nameEn'), type: 'input' },
  { prop: 'gameType', label: t('admin.gameType'), type: 'input' },
  { prop: 'platform', label: t('admin.platform'), type: 'input' },
  { prop: 'gameUrl', label: t('admin.gameUrl'), type: 'input' },
  { prop: 'description', label: t('admin.description'), type: 'textarea', rows: 4 },
  { prop: 'descriptionEn', label: t('admin.descriptionEn'), type: 'textarea', rows: 4 },
  { prop: 'coverUrl', label: t('admin.coverUrl'), type: 'input' },
  { prop: 'rating', label: t('admin.rating'), type: 'number', step: 0.1 }
]

// 用户列定义
const userColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'username', label: t('admin.username'), minWidth: 120 },
  { prop: 'email', label: t('admin.email'), minWidth: 180 },
  { prop: 'nickname', label: t('admin.nickname'), width: 120 },
  { prop: 'role', label: t('admin.role'), width: 100 },
  { prop: 'status', label: t('admin.status'), width: 100 },
  { prop: 'createTime', label: t('admin.createTime'), width: 180 }
]

// 用户表单字段
const userFormFields = [
  { prop: 'username', label: t('admin.username'), type: 'input', disabled: true },
  { prop: 'email', label: t('admin.email'), type: 'input' },
  { prop: 'nickname', label: t('admin.nickname'), type: 'input' },
  { prop: 'avatarUrl', label: t('admin.avatarUrl'), type: 'input' },
  { prop: 'language', label: t('admin.language'), type: 'select', options: ['zh-CN', 'en-US'] },
  { prop: 'role', label: t('admin.role'), type: 'select', options: ['USER', 'ADMIN'] },
  { prop: 'status', label: t('admin.status'), type: 'select', options: ['ACTIVE', 'DISABLED'] }
]

// AI对话记录列定义
const conversationColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: t('admin.userId'), width: 100 },
  { prop: 'question', label: t('admin.question'), minWidth: 200 },
  { prop: 'answer', label: t('admin.answer'), minWidth: 200 },
  { prop: 'createTime', label: t('admin.createTime'), width: 180 }
]

const handleTabChange = (tabName) => {
  // 切换标签页时可以执行一些操作
}

const handleImportGames = async () => {
  importingGames.value = true
  try {
    const response = await api.post('/games/import/free-to-play', null, {
      params: { limit: 30, relatedOnly: importRelatedOnly.value }
    })
    if (response.data.code === 200) {
      const data = response.data.data || {}
      ElMessage.success(t('game.importSuccess', {
        created: data.created || 0,
        skipped: data.skipped || 0,
        filtered: data.filtered || 0
      }))
      gameManagerRef.value?.loadData?.()
    } else {
      ElMessage.error(response.data.message || t('game.importFailed'))
    }
  } catch (error) {
    console.error('导入游戏失败:', error)
    ElMessage.error(error.response?.data?.message || t('game.importFailed'))
  } finally {
    importingGames.value = false
  }
}

const handleImportMovies = async () => {
  importingMovies.value = true
  try {
    const response = await api.post('/movies/import/anilist', null, {
      params: { limit: 30 }
    })
    if (response.data.code === 200) {
      const data = response.data.data || {}
      ElMessage.success(t('admin.importSuccess', {
        created: data.created || 0,
        skipped: data.skipped || 0,
        failed: data.failed || 0
      }))
      movieManagerRef.value?.loadData?.()
    } else {
      ElMessage.error(response.data.message || t('admin.importFailed'))
    }
  } catch (error) {
    console.error('导入动漫失败:', error)
    ElMessage.error(error.response?.data?.message || t('admin.importFailed'))
  } finally {
    importingMovies.value = false
  }
}

const handleImportCharacters = async () => {
  if (!characterImportLimit.value || characterImportLimit.value <= 0) {
    ElMessage.warning('请输入有效的导入数量')
    return
  }
  
  importingCharacters.value = true
  try {
    const response = await api.post('/characters/import/anilist', null, {
      params: { limit: characterImportLimit.value }
    })
    if (response.data.code === 200) {
      const data = response.data.data || {}
      ElMessage.success(t('admin.importSuccess', {
        created: data.created || 0,
        skipped: data.skipped || 0,
        failed: data.failed || 0
      }))
      characterManagerRef.value?.loadData?.()
      loadStatistics()
    } else {
      ElMessage.error(response.data.message || t('admin.importFailed'))
    }
  } catch (error) {
    console.error('导入动漫人物失败:', error)
    ElMessage.error(error.response?.data?.message || t('admin.importFailed'))
  } finally {
    importingCharacters.value = false
  }
}

const loadStatistics = async () => {
  try {
    const response = await api.get('/admin/statistics')
    if (response.data.code === 200) {
      const stats = response.data.data
      statistics.value = [
        { label: t('admin.totalCharacters'), value: stats.totalCharacters },
        { label: t('admin.totalMovies'), value: stats.totalMovies },
        { label: t('admin.totalGames'), value: stats.totalGames },
        { label: t('admin.totalUsers'), value: stats.totalUsers },
        { label: t('admin.totalConversations'), value: stats.totalConversations }
      ]
    }
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

onMounted(() => {
  loadStatistics()
})

const handleLogout = () => {
  userStore.logout()
  ElMessage.success(t('common.logout'))
  router.push('/login')
}
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #fff;
  padding-top: 15px; /* 为固定的header留出空间 */
  position: relative;
  overflow: hidden;
}

/* 添加渐变背景效果 - 与其他页面风格一致 */
.admin-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at top right, rgba(255, 0, 140, 0.1) 0%, rgba(0, 242, 254, 0.1) 50%, transparent 100%);
  pointer-events: none;
  z-index: 0;
}

/* 确保内容在渐变背景之上 */
.el-main {
  position: relative;
  z-index: 1;
}

.admin-header {
  background: rgba(20, 20, 20, 0.95);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 998; /* 低于NavBar但高于其他内容 */
  height: 60px;
}

.admin-header h1 {
  margin: 0;
  font-size: 20px;
  color: #fff;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: bold;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 统计卡片样式 */
.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.tab-actions {
  margin-bottom: 15px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  align-items: center;
}

/* 卡片样式 - 深色主题 */
:deep(.el-card) {
  background-color: rgba(40, 40, 40, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
}

:deep(.el-card:hover) {
  box-shadow: 0 8px 30px rgba(0, 242, 254, 0.2), 0 0 15px rgba(255, 0, 140, 0.15);
  border-color: rgba(255, 0, 140, 0.4);
}

:deep(.el-card__header) {
  background-color: rgba(30, 30, 30, 0.7);
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  color: #fff;
  font-weight: bold;
}

/* 按钮样式 - 深色主题 */
:deep(.el-button--primary) {
  background: rgba(255, 0, 140, 0.2);
  border: 1px solid rgba(255, 0, 140, 0.5);
  color: #fff;
  transition: all 0.3s ease;
}

:deep(.el-button--primary:hover) {
  background: rgba(255, 0, 140, 0.3);
  border-color: rgba(255, 0, 140, 0.8);
  box-shadow: 0 0 20px rgba(255, 0, 140, 0.3);
}

:deep(.el-button) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
  transition: all 0.3s ease;
}

:deep(.el-button:hover) {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.4);
}

/* 输入框样式 - 深色主题 */
:deep(.el-input__wrapper),
:deep(.el-select) {
  background-color: rgba(50, 50, 50, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  border-radius: 8px !important;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus),
:deep(.el-select:hover .el-input__wrapper),
:deep(.el-select:focus-within .el-input__wrapper) {
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-input__placeholder),
:deep(.el-select__placeholder),
:deep(.el-input__inner),
:deep(.el-select__input) {
  color: #fff !important;
}

/* 标签页样式 - 深色主题 */
:deep(.el-tabs__header) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
  margin-bottom: 20px;
}

:deep(.el-tabs__item) {
  color: rgba(255, 255, 255, 0.6) !important;
  transition: all 0.3s ease;
}

:deep(.el-tabs__item:hover) {
  color: rgba(255, 255, 255, 0.9) !important;
}

:deep(.el-tabs__item.is-active) {
  color: #00f2fe !important;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

:deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #ff008c, #00f2fe) !important;
}

/* 数字输入框样式 */
:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  border-color: rgba(255, 255, 255, 0.2) !important;
  background-color: rgba(30, 30, 30, 0.5) !important;
}

:deep(.el-input-number__decrease:hover),
:deep(.el-input-number__increase:hover) {
  border-color: #ff008c !important;
  background-color: rgba(30, 30, 30, 0.8) !important;
}

/* 复选框样式 */
:deep(.el-checkbox__label) {
  color: #fff;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #ff008c !important;
  border-color: #ff008c !important;
}

:deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #fff;
}
</style>

