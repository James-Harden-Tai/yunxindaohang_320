<template>
  <div class="search-page">
    <header class="header">
      <div class="header-content">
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
        <div class="sidebar-brand" @click="router.push('/')">
          <img :src="logoImage" class="sidebar-logo" alt="孕心导航" />
          <div class="sidebar-brand-text">孕心导航</div>
        </div>

        <div class="main-nav">
          <div
            v-for="tab in mainTabs"
            :key="tab.id"
            :class="['main-nav-item', { active: activeMainTab === tab.id }]"
            @click="changeMainTab(tab.id)"
          >
            {{ tab.name }}
          </div>
        </div>
      </aside>

      <main class="content-area">
        <template v-if="activeMainTab === 'discover'">
          <div class="discover-category-bar">
            <div
              v-for="cat in categories"
              :key="cat.id"
              :class="['category-chip', { active: activeCategory === cat.id }]"
              @click="changeCategory(cat.id)"
            >
              <span class="category-icon">{{ cat.icon }}</span>
              <span class="category-name">{{ cat.name }}</span>
            </div>
          </div>

          <div v-if="!hasSearched" class="search-suggest">
            <div class="suggest-section" v-if="history.length > 0">
              <div class="section-header">
                <span class="section-title">搜索历史</span>
                <van-icon name="delete-o" @click="clearHistory" class="clear-btn" />
              </div>
              <div class="history-tags">
                <span class="tag" v-for="item in history" :key="item" @click="searchByHistory(item)">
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
              <span class="result-count">找到 {{ sortedResults.length }} 条结果</span>
              <div class="result-tabs">
                <span :class="['tab-item', { active: sortType === 'relevance' }]" @click="sortType = 'relevance'">综合</span>
                <span :class="['tab-item', { active: sortType === 'latest' }]" @click="sortType = 'latest'">最新</span>
                <span :class="['tab-item', { active: sortType === 'hottest' }]" @click="sortType = 'hottest'">最热</span>
              </div>
            </div>

            <div class="waterfall-container" v-if="sortedResults.length > 0">
              <div
                class="waterfall-item"
                v-for="item in sortedResults"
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
        </template>

        <template v-else-if="activeMainTab === 'search'">
          <div class="tab-placeholder">
            <div>
              <h3>孕心查</h3>
              <p>功能建设中，敬请期待</p>
            </div>
          </div>
        </template>

        <template v-else>
          <div class="tab-placeholder">
            <div>
              <h3>孕心悦</h3>
              <p>功能建设中，敬请期待</p>
            </div>
          </div>
        </template>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showConfirmDialog } from 'vant'
import api from '../utils/api'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const route = useRoute()

const keyword = ref('')
const history = ref([])
const results = ref([])
const hasSearched = ref(false)
const sortType = ref('relevance')
const activeCategory = ref('recommend')
const activeMainTab = ref('discover')
const searchInput = ref(null)

const mainTabs = [
  { id: 'discover', name: '发现' },
  { id: 'search', name: '孕心查' },
  { id: 'care', name: '孕心悦' }
]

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

const categoryKeywordMap = {
  recommend: '',
  fashion: '穿搭',
  food: '美食',
  beauty: '彩妆',
  movie: '影视',
  work: '职场',
  emotion: '情感',
  home: '家居',
  game: '游戏',
  travel: '旅行',
  fitness: '健身'
}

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
  ['var(--theme-primary)', 'var(--theme-accent)'],
  ['#f08fb0', '#fac4d7'],
  ['#e7a5b8', '#f7d1dd'],
  ['#d98ca7', '#efbfd0'],
  ['#f3a8ba', '#ffd5e0'],
  ['#cf7f9c', '#eeb2c4'],
  ['#e18ca9', '#f7bfd0'],
  ['#f2b5c8', '#fde1ea']
]

const sortedResults = computed(() => {
  const source = [...results.value]

  if (sortType.value === 'latest') {
    return source.sort((a, b) => {
      const ta = new Date(a.createdAt || 0).getTime()
      const tb = new Date(b.createdAt || 0).getTime()
      return tb - ta
    })
  }

  if (sortType.value === 'hottest') {
    return source.sort((a, b) => (b.likeCount || 0) - (a.likeCount || 0))
  }

  return source
})

function changeMainTab(tabId) {
  if (activeMainTab.value === tabId) return
  activeMainTab.value = tabId
}

async function loadHistory() {
  try {
    const res = await api.get('/api/search/history')
    if (res.data.code === 200) {
      history.value = res.data.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

async function onSearch(customKeyword = '') {
  const finalKeyword = (customKeyword || keyword.value).trim()
  if (!finalKeyword) return

  keyword.value = finalKeyword

  try {
    const res = await api.get('/api/search', { params: { keyword: finalKeyword } })
    if (res.data.code === 200) {
      results.value = res.data.data || []
      hasSearched.value = true
      await loadHistory()
    }
  } catch (e) {
    console.error(e)
  }
}

function changeCategory(categoryId) {
  if (activeCategory.value === categoryId) return
  activeCategory.value = categoryId

  const mappedKeyword = categoryKeywordMap[categoryId] || ''
  if (!mappedKeyword) {
    clearKeyword()
    return
  }

  onSearch(mappedKeyword)
}

function searchByHistory(item) {
  keyword.value = item
  onSearch()
}

function clearKeyword() {
  keyword.value = ''
  hasSearched.value = false
  results.value = []
  sortType.value = 'relevance'
  activeCategory.value = 'recommend'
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
  left: 180px;
  right: 0;
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 20px;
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
  min-height: 100vh;
}

.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: 180px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 16px 0;
  overflow-y: auto;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 12px 12px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid var(--theme-border);
  cursor: pointer;
}

.sidebar-logo {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  object-fit: cover;
}

.sidebar-brand-text {
  font-size: 16px;
  font-weight: 700;
  color: var(--theme-primary);
}

.main-nav {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 0 12px;
}

.main-nav-item {
  height: 42px;
  display: flex;
  align-items: center;
  padding: 0 14px;
  border-radius: 10px;
  cursor: pointer;
  color: #666;
  font-size: 15px;
  transition: all 0.2s;
}

.main-nav-item:hover {
  background: #f8f8f8;
  color: #333;
}

.main-nav-item.active {
  background: var(--theme-soft);
  color: var(--theme-primary);
  font-weight: 600;
}

.content-area {
  flex: 1;
  margin-left: 180px;
  margin-top: 64px;
  padding: 16px;
  padding-bottom: 100px;
  box-sizing: border-box;
}

.discover-category-bar {
  display: flex;
  flex-wrap: nowrap;
  overflow-x: auto;
  gap: 10px;
  padding: 0 2px 14px;
  margin-bottom: 6px;
  scrollbar-width: none;
}

.discover-category-bar::-webkit-scrollbar {
  display: none;
}

.category-chip {
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 14px;
  border-radius: 999px;
  background: #f7f7f7;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.category-chip:hover {
  color: #333;
  background: #f2f2f2;
}

.category-chip.active {
  color: var(--theme-primary);
  background: var(--theme-soft);
  border-color: var(--theme-border);
}

.category-icon {
  font-size: 15px;
}

.category-name {
  font-size: 13px;
  white-space: nowrap;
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
  background: var(--theme-soft);
  color: var(--theme-primary);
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
  background: var(--theme-primary);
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
  color: var(--theme-primary);
  font-weight: 500;
  border-bottom-color: var(--theme-primary);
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
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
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
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
  letter-spacing: 4px;
  padding: 20px;
  border-radius: 16px;
}

.video-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.6);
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
  color: var(--theme-primary);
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

.tab-placeholder {
  min-height: calc(100vh - 220px);
  display: grid;
  place-items: center;
  color: #8d9094;
  text-align: center;
}

.tab-placeholder h3 {
  margin: 0 0 8px;
  color: #333;
  font-size: 24px;
}

.tab-placeholder p {
  margin: 0;
  font-size: 14px;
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
    width: 150px;
  }

  .content-area {
    margin-left: 150px;
  }
}

@media (max-width: 768px) {
  .header {
    left: 0;
  }

  .sidebar-brand {
    display: none;
  }

  .main-content {
    padding-top: 64px;
  }

  .sidebar {
    width: 100%;
    height: 52px;
    top: 64px;
    bottom: auto;
    border-right: none;
    border-bottom: 1px solid #f0f0f0;
    padding: 6px 10px;
    overflow-x: auto;
    overflow-y: hidden;
  }

  .main-nav {
    flex-direction: row;
    gap: 8px;
    padding: 0;
  }

  .main-nav-item {
    flex: 0 0 auto;
    height: 36px;
    border-radius: 999px;
    padding: 0 14px;
    font-size: 14px;
  }

  .content-area {
    margin-left: 0;
    margin-top: 52px;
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

  .discover-category-bar {
    padding-bottom: 10px;
    margin-bottom: 4px;
  }
}
</style>