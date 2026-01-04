<template>
  <div class="character-list">
    <NavBar />
    <el-container>
      <el-main>
        <div class="page-header">
          <h1>{{ t('character.list') }}</h1>
        </div>

        <!-- 筛选栏 -->
        <el-card class="filter-card">
          <el-form :inline="true">
            <el-form-item :label="t('character.category')">
              <el-select v-model="filters.category" placeholder="选择分类" clearable style="width: 150px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
                <el-option
                  v-for="cat in categories"
                  :key="cat"
                  :label="cat"
                  :value="cat"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('character.originWork')">
              <el-select v-model="filters.originWork" placeholder="选择作品" clearable style="width: 150px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
                <el-option
                  v-for="work in originWorks"
                  :key="work"
                  :label="work"
                  :value="work"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadCharacters">搜索</el-button>
              <el-button @click="resetFilters">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 人物列表 -->
        <el-row :gutter="20" class="character-grid">
          <el-col :span="6" v-for="character in characters" :key="character.id">
            <el-card class="character-card" @click="goToDetail(character.id)">
              <img 
                :src="character.imageUrl || '/placeholder.png'" 
                class="character-image"
                @error="handleImageError"
                :alt="character.name"
              />
              <div class="character-info">
                <h3>{{ character.name }}</h3>
                <p>{{ character.originWork }}</p>
                <p class="description">{{ character.description?.substring(0, 50) }}...</p>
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

const characters = ref([])
const categories = ref([])
const originWorks = ref([])
const filters = ref({
  category: '',
  originWork: '',
  keyword: ''
})
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const goToDetail = (id) => {
  router.push(`/characters/${id}`)
}

const loadCategories = async () => {
  try {
    const response = await api.get('/characters/categories')
    if (response.data.code === 200) {
      categories.value = response.data.data
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadOriginWorks = async () => {
  try {
    const response = await api.get('/characters/origin-works')
    if (response.data.code === 200) {
      originWorks.value = response.data.data
    }
  } catch (error) {
    console.error('加载作品失败:', error)
  }
}

const loadCharacters = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filters.value.category) params.category = filters.value.category
    if (filters.value.originWork) params.originWork = filters.value.originWork
    if (filters.value.keyword) params.keyword = filters.value.keyword

    const response = await api.get('/characters', { params })
    if (response.data.code === 200) {
      characters.value = response.data.data.content
      total.value = response.data.data.totalElements
    }
  } catch (error) {
    console.error('加载人物列表失败:', error)
  }
}

const resetFilters = () => {
  filters.value = {
    category: '',
    originWork: '',
    keyword: ''
  }
  currentPage.value = 1
  loadCharacters()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadCharacters()
}

const handlePageChange = () => {
  loadCharacters()
}

const handleImageError = (event) => {
  // 图片加载失败时使用占位符
  event.target.src = 'https://via.placeholder.com/300x400/CCCCCC/666666?text=No+Image'
}

onMounted(() => {
  loadCategories()
  loadOriginWorks()
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword
  }
  loadCharacters()
})

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword) {
    filters.value.keyword = newKeyword
    loadCharacters()
  }
})
</script>

<style scoped>
.character-list {
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #fff;
  position: relative;
  overflow: hidden;
}

/* 添加渐变背景效果 */
.character-list::before {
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

/* 内容容器 */
.el-container {
  position: relative;
  z-index: 1;
}

.page-header {
  margin-bottom: 30px;
  margin-top: 20px;
  position: relative;
}

.page-header h1 {
  font-size: 2.5rem;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: glow 2s ease-in-out infinite alternate;
  display: inline-block;
}

@keyframes glow {
  from {
    text-shadow: 0 0 5px rgba(255, 0, 140, 0.5), 0 0 10px rgba(255, 0, 140, 0.3);
  }
  to {
    text-shadow: 0 0 10px rgba(0, 242, 254, 0.5), 0 0 20px rgba(0, 242, 254, 0.3);
  }
}

.filter-card {
  margin-bottom: 30px;
  background-color: rgba(10, 10, 10, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
}

.filter-card .el-form-item__label {
  color: #00f2fe !important;
  font-weight: bold;
}

/* 选择框统一样式 - 与游戏界面保持一致 */
.el-select {
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

:deep(.el-select__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

:deep(.el-select__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-select__caret) {
  color: #ccc !important;
}

:deep(.el-select__placeholder),
:deep(.el-select__input) {
  color: #fff !important;
}

.character-grid {
  margin-bottom: 40px;
}

.character-card {
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 20px;
  background-color: rgba(20, 20, 20, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  overflow: hidden;
  backdrop-filter: blur(5px);
}

.character-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 242, 254, 0.15), 0 0 15px rgba(255, 0, 140, 0.1);
  border-color: rgba(255, 0, 140, 0.3);
}

.character-image {
  width: 100%;
  height: 240px;
  object-fit: cover;
  transition: transform 0.3s ease;
  border-radius: 12px 12px 0 0;
}

.character-card:hover .character-image {
  transform: scale(1.05);
}

.character-info {
  padding: 15px;
}

.character-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #fff;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: inline-block;
}

.character-info p {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin-bottom: 8px;
}

.description {
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  margin-top: 10px;
  line-height: 1.5;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding-bottom: 30px;
}

/* 分页组件中的输入框样式 - 前往第n页 */
:deep(.el-pagination .el-pager__editor) {
  background-color: #1a1a1a !important;
  color: #fff !important;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

:deep(.el-pagination .el-input__inner) {
  background-color: #1a1a1a !important;
  color: #fff !important;
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

/* 确保分页跳转器的整体样式正确 */
:deep(.el-pagination__jump) {
  color: #e0e0e0 !important;
}

:deep(.el-pagination__jump .el-input) {
  --el-input-bg-color: #1a1a1a !important;
  --el-input-text-color: #fff !important;
  --el-input-border-color: rgba(255, 255, 255, 0.3) !important;
}

/* 按钮毛玻璃效果 */
.el-button--primary {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10px);
  color: #fff;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.el-button--primary:hover {
  background: rgba(255, 0, 140, 0.2);
  border-color: rgba(255, 0, 140, 0.5);
  box-shadow: 0 0 20px rgba(255, 0, 140, 0.3);
}

.el-button--primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: all 0.6s ease;
}

.el-button--primary:hover::before {
  left: 100%;
}

.el-button {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #fff;
  backdrop-filter: blur(5px);
  transition: all 0.3s ease;
}

.el-button:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.4);
}
</style>

