<template>
  <div class="media-collection">
    <NavBar />
    <el-container>
      <el-main>
        <div class="page-header">
          <h1>{{ t('common.movies') }}</h1>
        </div>

        <!-- 筛选栏 -->
        <el-card class="filter-card">
          <el-form :inline="true">
            <el-form-item label="搜索">
              <el-input
                v-model="filters.keyword"
                placeholder="搜索..."
                style="width: 200px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;"
                clearable
                @keyup.enter="loadMovies"
              />
            </el-form-item>
            <el-form-item label="分类">
              <el-select v-model="filters.category" placeholder="选择分类" clearable @change="handleFilterChange" style="width: 150px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
                <el-option
                  v-for="cat in categories"
                  :key="cat"
                  :label="cat"
                  :value="cat"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="排序">
              <el-select v-model="filters.sortBy" placeholder="选择排序" clearable @change="handleFilterChange" style="width: 150px; --el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;">
                <el-option label="按评分" value="rating" />
                <el-option label="按发布日期" value="releaseDate" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadMovies">{{ t('common.search') }}</el-button>
              <el-button @click="resetFilters">{{ t('common.reset') }}</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 动漫列表 -->
        <el-row :gutter="20" class="media-grid">
          <el-col :span="6" v-for="movie in movies" :key="movie.id">
            <el-card class="media-card" @click="goToDetail(movie.id)">
              <img 
                :src="movie.coverUrl || '/placeholder.png'" 
                class="media-image"
                @error="handleImageError"
                :alt="movie.title"
              />
              <div class="media-info">
                <h3>{{ movie.title }}</h3>
                <p>{{ movie.releaseDate }}</p>
                <p>评分: {{ movie.rating || 'N/A' }}</p>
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

const movies = ref([])
const categories = ref([])
const filters = ref({
  keyword: '',
  category: '',
  sortBy: ''
})
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loadCategories = async () => {
  try {
    // 从已有数据中提取分类
    const response = await api.get('/movies?page=0&size=100')
    if (response.data.code === 200) {
      const allMovies = response.data.data.content || []
      const uniqueCategories = [...new Set(allMovies.map(m => m.category).filter(Boolean))]
      categories.value = uniqueCategories
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadMovies = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filters.value.keyword) params.keyword = filters.value.keyword
    if (filters.value.category) params.category = filters.value.category
    if (filters.value.sortBy) params.sortBy = filters.value.sortBy

    const response = await api.get('/movies', { params })
    if (response.data.code === 200) {
      movies.value = response.data.data.content || []
      total.value = response.data.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载动漫失败:', error)
  }
}

const resetFilters = () => {
  filters.value = {
    keyword: '',
    category: '',
    sortBy: ''
  }
  currentPage.value = 1
  loadMovies()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadMovies()
}

const handlePageChange = () => {
  loadMovies()
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadMovies()
}

const goToDetail = (id) => {
  router.push(`/movies/${id}`)
}

const handleImageError = (event) => {
  event.target.src = 'https://via.placeholder.com/300x400/CCCCCC/666666?text=No+Image'
}

onMounted(() => {
  loadCategories()
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword
  }
  loadMovies()
})

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword) {
    filters.value.keyword = newKeyword
    loadMovies()
  }
})
</script>

<style scoped>
.media-collection {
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

/* 搜索框样式 - 与NavBar保持一致 */
.el-input {
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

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

/* 选择框样式 - 与游戏界面保持一致 */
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

.media-grid {
  margin-bottom: 30px;
}

.media-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #1a1a1a;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.5);
  position: relative;
}

.media-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 10px 25px rgba(255, 0, 140, 0.3);
}

.media-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
}

.media-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.media-card:hover .media-image {
  transform: scale(1.05);
}

.media-info {
  padding: 15px;
  background-color: #1a1a1a;
}

.media-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #fff;
  font-weight: bold;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.media-info p {
  color: #ccc;
  margin-bottom: 5px;
  font-size: 14px;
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

