<template>
  <div class="search-page">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <span class="logo-text">小红书</span>
        </div>
        
        <div class="search-box active">
          <van-icon name="search" class="search-icon" />
          <input 
            v-model="keyword" 
            placeholder="搜索最新种草、拔草信息" 
            class="search-input"
            @keyup.enter="onSearch"
            ref="searchInput"
          />
          <van-icon v-if="keyword" name="clear" class="clear-icon" @click="clearKeyword" />
        </div>
        
        <div class="header-actions">
          <van-button type="primary" size="small" @click="onSearch">搜索</van-button>
        </div>
      </div>
    </header>
    
    <div class="main-content">
      <aside class="sidebar">
        <div class="category-list">
          <div 
            v-for="cat in categories" 
            :key="cat.id"
            :class="['category-item', { active: activeCategory === cat.id }]"
            @click="activeCategory = cat.id"
          >
            <span class="category-icon">{{ cat.icon }}</span>
            <span class="category-name">{{ cat.name }}</span>
          </div>
        </div>
      </aside>
      
      <main class="content-area">
        <div v-if="!hasSearched" class="search-suggest">
          <div class="suggest-section" v-if="history.length > 0">
            <div class="section-header">
              <span class="section-title">搜索历史</span>
              <van-icon name="delete-o" @click="clearHistory" class="clear-btn" />
            </div>
            <div class="history-tags">
              <span 
                class="tag" 
                v-for="item in history" 
                :key="item"
                @click="searchByHistory(item)"
              >
                {{ item }}
              </span>
            </div>
          </div>
          
          <div class="suggest-section">
            <div class="section-header">
              <span class="section-title">热门搜索</span>
            </div>
            <div class="hot-list">
              <div 
                class="hot-item" 
                v-for="(item, index) in hotSearches" 
                :key="index"
                @click="searchByHistory(item)"
              >
                <span class="hot-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                <span class="hot-text">{{ item }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="search-results">
          <div class="result-header">
            <span class="result-count">找到 {{ results.length }} 条结果</span>
            <div class="result-tabs">
              <span :class="['tab-item', { active: sortType === 'relevance' }]" @click="sortType = 'relevance'">综合</span>
              <span :class="['tab-item', { active: sortType === 'latest' }]" @click="sortType = 'latest'">最新</span>
              <span :class="['tab-item', { active: sortType === 'hottest' }]" @click="sortType = 'hottest'">最热</span>
            </div>
          </div>
          
          <div class="waterfall-container" v-if="results.length > 0">
            <div 
              class="waterfall-item" 
              v-for="item in results" 
              :key="item.contentId"
              @click="goToDetail(item.contentId)"
            >
              <div class="content-card">
                <div class="cover-wrapper">
                  <img 
                    v-if="item.coverUrl || item.fileUrl" 
                    :src="item.coverUrl || getFirstImage(item.fileUrl)" 
                    class="content-cover"
                    @error="handleImageError($event, item)"
                  />
                  <div v-else class="content-art-cover">
                    <div class="art-text" :style="getArtStyle(item)">
                      {{ getArtText(item.title) }}
                    </div>
                  </div>
                  <div v-if="item.contentType === 2" class="video-badge">
                    <van-icon name="play-circle-o" />
                  </div>
                </div>
                <div class="content-info">
                  <div class="content-title">{{ item.title }}</div>
                  <div class="content-footer">
                    <div class="content-author">
                      <img 
                        :src="item.avatar || defaultAvatar" 
                        class="author-avatar" 
                        @error.stop="handleAvatarError"
                        @click.stop="goToUser(item.userId)"
                      />
                      <span class="author-name" @click.stop="goToUser(item.userId)">{{ item.nickname }}</span>
                    </div>
                    <div class="content-stats">
                      <span class="stat-item">
                        <van-icon name="like-o" />
                        {{ item.likeCount || 0 }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <van-empty v-else description="暂无相关内容，换个关键词试试吧~" />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showConfirmDialog } from 'vant'
import api from '../utils/api'
import defaultAvatar from '../assets/default-avatar.svg'

const router = useRouter()
const route = useRoute()
const keyword = ref('')
const history = ref([])
const results = ref([])
const hasSearched = ref(false)
const sortType = ref('relevance')
const activeCategory = ref('recommend')
const searchInput = ref(null)

const categories = [
  { id: 'recommend', name: '推荐', icon: '🔥' },
  { id: 'fashion', name: '穿搭', icon: '👗' },
  { id: 'food', name: '美食', icon: '🍜' },
  { id: 'beauty', name: '彩妆', icon: '💄' },
  { id: 'movie', name: '影视', icon: '🎬' },
  { id: 'work', name: '职场', icon: '💼' },
  { id: 'emotion', name: '情感', icon: '💕' },
  { id: 'home', name: '家居', icon: '🏠' },
  { id: 'game', name: '游戏', icon: '🎮' },
  { id: 'travel', name: '旅行', icon: '✈️' },
  { id: 'fitness', name: '健身', icon: '💪' }
]

const hotSearches = [
  '春季穿搭',
  '护肤心得',
  '美食探店',
  '旅行攻略',
  '健身打卡',
  '职场干货',
  '家居好物',
  '数码测评'
]

const artColors = [
  ['#ff2442', '#ff6b81'],
  ['#ff6b35', '#ffb347'],
  ['#7c4dff', '#b388ff'],
  ['#00bcd4', '#4dd0e1'],
  ['#4caf50', '#81c784'],
  ['#ff4081', '#ff80ab'],
  ['#3f51b5', '#7986cb'],
  ['#ff9800', '#ffb74d']
]

async function loadHistory() {
  try {
    const res = await api.get('/api/search/history')
    if (res.data.code === 200) {
      history.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

async function onSearch() {
  if (!keyword.value.trim()) return
  
  try {
    const res = await api.get('/api/search', { params: { keyword: keyword.value } })
    if (res.data.code === 200) {
      results.value = res.data.data
      hasSearched.value = true
      loadHistory()
    }
  } catch (e) {
    console.error(e)
  }
}

function searchByHistory(item) {
  keyword.value = item
  onSearch()
}

function clearKeyword() {
  keyword.value = ''
  hasSearched.value = false
  results.value = []
}

async function clearHistory() {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定清空搜索历史吗？'
    })
    await api.delete('/api/search/history/clear')
    history.value = []
  } catch (e) {
    console.error(e)
  }
}

function goToDetail(id) {
  router.push(`/content/${id}`)
}

function goToUser(id) {
  router.push(`/user/${id}`)
}

function getFirstImage(urls) {
  if (!urls) return ''
  return urls.split(',')[0] || ''
}

function handleImageError(e, item) {
  if (item) {
    item.coverUrl = null
    item.fileUrl = null
  }
}

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

function getArtText(title) {
  if (!title) return '笔记'
  const text = title.replace(/[^\u4e00-\u9fa5a-zA-Z]/g, '')
  return text.slice(0, 4) || '笔记'
}

function getArtStyle(item) {
  const index = (item.contentId || 0) % artColors.length
  const colors = artColors[index]
  return {
    background: `linear-gradient(135deg, ${colors[0]}, ${colors[1]})`
  }
}

onMounted(() => {
  loadHistory()
  if (route.query.keyword) {
    keyword.value = route.query.keyword
    onSearch()
  }
  searchInput.value?.focus()
})
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.logo-text {
  font-size: 24px;
  font-weight: 700;
  color: #ff2442;
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
}

.search-box {
  flex: 1;
  max-width: 600px;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 24px;
  padding: 10px 20px;
  transition: all 0.2s;
}

.search-box.active {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(255, 36, 66, 0.2);
}

.search-icon {
  color: #999;
  margin-right: 10px;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 15px;
  color: #333;
}

.search-input::placeholder {
  color: #999;
}

.clear-icon {
  color: #999;
  cursor: pointer;
  margin-left: 8px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.main-content {
  display: flex;
  padding-top: 64px;
  min-height: 100vh;
}

.sidebar {
  position: fixed;
  left: 0;
  top: 64px;
  bottom: 0;
  width: 200px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 20px 0;
  overflow-y: auto;
}

.category-list {
  display: flex;
  flex-direction: column;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 24px;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
  font-size: 15px;
}

.category-item:hover {
  background: #f9f9f9;
  color: #333;
}

.category-item.active {
  background: #fff0f3;
  color: #ff2442;
  font-weight: 500;
  border-right: 3px solid #ff2442;
}

.category-icon {
  font-size: 18px;
}

.content-area {
  flex: 1;
  margin-left: 200px;
  padding: 24px;
  padding-bottom: 100px;
}

.search-suggest {
  max-width: 800px;
  margin: 0 auto;
}

.suggest-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.clear-btn {
  color: #999;
  cursor: pointer;
  font-size: 18px;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.tag {
  display: inline-block;
  padding: 8px 16px;
  background: #f5f5f5;
  color: #666;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.tag:hover {
  background: #fff0f3;
  color: #ff2442;
}

.hot-list {
  display: flex;
  flex-direction: column;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid #f5f5f5;
}

.hot-item:last-child {
  border-bottom: none;
}

.hot-item:hover {
  background: #f9f9f9;
}

.hot-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #999;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.hot-rank.top {
  background: #ff2442;
  color: #fff;
}

.hot-text {
  font-size: 15px;
  color: #333;
}

.search-results {
  max-width: 1400px;
  margin: 0 auto;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.result-count {
  font-size: 14px;
  color: #999;
}

.result-tabs {
  display: flex;
  gap: 24px;
}

.tab-item {
  font-size: 15px;
  color: #666;
  cursor: pointer;
  padding-bottom: 4px;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tab-item:hover {
  color: #333;
}

.tab-item.active {
  color: #ff2442;
  font-weight: 500;
  border-bottom-color: #ff2442;
}

.waterfall-container {
  column-count: 4;
  column-gap: 20px;
}

.waterfall-item {
  break-inside: avoid;
  margin-bottom: 20px;
}

.content-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.content-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.cover-wrapper {
  position: relative;
  width: 100%;
}

.content-cover {
  width: 100%;
  display: block;
  aspect-ratio: 1;
  object-fit: cover;
}

.content-art-cover {
  width: 100%;
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f5f5, #e0e0e0);
}

.art-text {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
  letter-spacing: 4px;
  padding: 20px;
  border-radius: 16px;
}

.video-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.content-info {
  padding: 14px;
}

.content-title {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 10px;
  font-weight: 500;
}

.content-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.content-author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.2s;
}

.author-avatar:hover {
  transform: scale(1.1);
}

.author-name {
  font-size: 13px;
  color: #666;
  cursor: pointer;
}

.author-name:hover {
  color: #ff2442;
}

.content-stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

@media (max-width: 1200px) {
  .waterfall-container {
    column-count: 3;
  }
}

@media (max-width: 900px) {
  .waterfall-container {
    column-count: 2;
  }
  
  .sidebar {
    width: 160px;
  }
  
  .content-area {
    margin-left: 160px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    display: none;
  }
  
  .content-area {
    margin-left: 0;
  }
  
  .waterfall-container {
    column-count: 2;
  }
  
  .header-content {
    padding: 0 16px;
    gap: 16px;
  }
  
  .search-box {
    max-width: none;
  }
}
</style>
