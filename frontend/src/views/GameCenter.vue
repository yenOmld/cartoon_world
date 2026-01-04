<template>
  <div class="game-center">
    <NavBar />
    <el-container>
      <el-main>
        <div class="page-header">
          <h1>{{ t('game.title') }}</h1>
        </div>

        <!-- 筛选栏 -->
        <el-card class="filter-card">
          <el-form :inline="true">
            <el-form-item :label="t('common.search')">
              <el-input
                v-model="filters.keyword"
                placeholder="搜索..."
                style="width: 200px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;"
                clearable
                @keyup.enter="loadGames"
              />
            </el-form-item>
            <el-form-item :label="t('game.type')">
              <el-select v-model="filters.gameType" :placeholder="t('game.type')" clearable @change="handleFilterChange" style="width: 150px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
                <el-option
                  v-for="type in gameTypes"
                  :key="type"
                  :label="type"
                  :value="type"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadGames">{{ t('common.search') }}</el-button>
              <el-button @click="resetFilters">{{ t('common.reset') }}</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 游戏列表 -->
        <el-row :gutter="20" class="game-grid">
          <el-col :span="6" v-for="game in games" :key="game.id">
            <el-card class="game-card">
              <img 
                :src="game.coverUrl || '/placeholder.png'" 
                class="game-image"
                @error="handleImageError"
                :alt="game.name"
              />
              <div class="game-info">
                <h3>{{ game.name }}</h3>
                <p>{{ t('game.type') }}: {{ game.gameType || 'N/A' }}</p>
                <p>{{ t('game.platform') }}: {{ game.platform || 'N/A' }}</p>
                <el-button type="primary" @click="playGame(game)" :disabled="!game.gameUrl">
                  {{ t('game.play') }}
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 48]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          class="pagination"
        />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import NavBar from '@/components/NavBar.vue'
import api from '@/api'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

const games = ref([])
const gameTypes = ref([])
const filters = ref({
  keyword: '',
  gameType: ''
})
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loadGameTypes = async () => {
  try {
    // 从已有数据中提取游戏类型
    const response = await api.get('/games?page=0&size=100')
    if (response.data.code === 200) {
      const allGames = response.data.data.content || []
      const uniqueTypes = [...new Set(allGames.map(g => g.gameType).filter(Boolean))]
      gameTypes.value = uniqueTypes
    }
  } catch (error) {
    console.error('加载游戏类型失败:', error)
  }
}

const loadGames = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filters.value.keyword) params.keyword = filters.value.keyword
    if (filters.value.gameType) params.gameType = filters.value.gameType

    const response = await api.get('/games', { params })
    if (response.data.code === 200) {
      games.value = response.data.data.content || []
      total.value = response.data.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载游戏失败:', error)
  }
}

const resetFilters = () => {
  filters.value = {
    keyword: '',
    gameType: ''
  }
  currentPage.value = 1
  loadGames()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadGames()
}

const handlePageChange = () => {
  loadGames()
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadGames()
}

const playGame = (game) => {
  if (game.gameUrl) {
    window.open(game.gameUrl, '_blank')
  }
}

const handleImageError = (event) => {
  event.target.src = 'https://via.placeholder.com/300x400/CCCCCC/666666?text=No+Image'
}

onMounted(() => {
  loadGameTypes()
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword
  }
  loadGames()
})

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword) {
    filters.value.keyword = newKeyword
    loadGames()
  }
})
</script>

<style scoped>
.game-center {
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #fff;
  padding-bottom: 50px;
}

.page-header {
  margin-bottom: 30px;
  position: relative;
  padding-left: 10px;
}

.page-header::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 40px;
  background: linear-gradient(180deg, #ff008c, #00f2fe);
  border-radius: 2px;
}

.page-header h1 {
  margin: 0;
  font-size: 32px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-weight: bold;
}

.filter-card {
  margin-bottom: 30px;
  background-color: #1a1a1a;
  border: none;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.5);
}

.filter-card .el-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 15px;
}

.el-form-item {
  margin-bottom: 10px;
}

.el-form-item__label {
  color: #00f2fe !important;
  font-weight: bold;
}

/* 输入框和选择框统一样式 - 与NavBar保持一致 */
.el-input,
.el-select {
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

/* 输入框容器样式 */
:deep(.el-input__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

/* 选择框容器样式 - 与输入框统一 */
:deep(.el-select__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

/* 输入框内部样式 */
:deep(.el-input__inner) {
  background-color: #1a1a1a !important;
  color: #fff !important;
  border: none !important;
}

/* 聚焦状态样式 - 使用统一的浅色背景 */
:deep(.el-input__wrapper.is-focus),
:deep(.el-select__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-input__wrapper.is-focus .el-input__inner) {
  background-color: #2a2a2a !important;
}

/* 图标和下拉箭头样式 */
:deep(.el-input__prefix-inner),
:deep(.el-select__caret) {
  color: #ccc !important;
}

/* 确保选项文字颜色正确 */
:deep(.el-select__placeholder),
:deep(.el-select__input) {
  color: #fff !important;
}.el-input,
.el-select {
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.el-input__inner,
.el-select__wrapper {
  background-color: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  color: #fff !important;
}

.el-input__inner:focus,
.el-select__wrapper:focus-within {
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

.el-input__prefix-inner,
.el-select__caret {
  color: #ccc !important;
}

.el-button--primary {
  background: rgba(255, 0, 140, 0.8);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
  font-weight: bold;
  position: relative;
  overflow: hidden;
}

.el-button--primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.el-button--primary:hover::before {
  left: 100%;
}

.el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 0, 140, 0.4);
  background: rgba(255, 0, 140, 0.9);
}

.el-button {
  background: rgba(42, 42, 42, 0.7);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
  transition: all 0.3s ease;
}

.el-button:hover {
  background: rgba(51, 51, 51, 0.8);
  border-color: rgba(0, 242, 254, 0.5);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.game-grid {
  margin-bottom: 30px;
}

.game-card {
  margin-bottom: 20px;
  transition: all 0.3s ease;
  background-color: #1a1a1a;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.5);
  position: relative;
}

.game-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 10px 25px rgba(255, 0, 140, 0.3);
}

.game-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
}

.game-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.game-card:hover .game-image {
  transform: scale(1.05);
}

.game-info {
  padding: 15px;
  background-color: #1a1a1a;
}

.game-info h3 {
  font-size: 18px;
  margin-bottom: 10px;
  color: #fff;
  font-weight: bold;
}

.game-info p {
  color: #ccc;
  margin-bottom: 8px;
  font-size: 14px;
}

.game-info .el-button {
  margin-top: 10px;
  width: 100%;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.el-pagination {
  color: #fff;
}

.el-pagination__sizes .el-input__inner,
.el-pagination__jump .el-input__inner {
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
}

.el-pagination .btn-prev,
.el-pagination .btn-next,
.el-pagination .el-pager li {
  background-color: #1a1a1a;
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.el-pagination .btn-prev:hover,
.el-pagination .btn-next:hover,
.el-pagination .el-pager li:hover {
  background-color: #2a2a2a;
  color: #00f2fe;
  border-color: #00f2fe;
}

.el-pagination .el-pager li.active {
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  color: #fff;
  border-color: transparent;
}
</style>

