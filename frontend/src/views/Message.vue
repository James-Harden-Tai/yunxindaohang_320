<template>
  <div class="message-page">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <img :src="logoImage" class="logo-img" alt="孕心导航" />
          <span class="logo-text">孕心导航</span>
        </div>
        
        <div class="header-title">消息</div>
        
        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <div class="user-info" @click="router.push('/profile')">
              <img :src="userStore.userInfo?.avatar || defaultAvatar" class="user-avatar" @error="handleAvatarError" />
              <span class="user-name">{{ userStore.userInfo?.nickname }}</span>
            </div>
          </template>
          <template v-else>
            <van-button type="primary" size="small" @click="router.push('/login')">登录</van-button>
          </template>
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
            <span v-if="cat.badge" class="category-badge">{{ cat.badge }}</span>
          </div>
        </div>
      </aside>
      
      <main class="content-area">
        <div class="message-container">
          <div class="message-header">
            <h2 class="message-title">{{ currentCategory?.name }}</h2>
            <div class="message-actions">
              <van-button plain size="small" @click="markAllRead">全部已读</van-button>
            </div>
          </div>
          
          <div class="message-list" v-if="messages.length > 0">
            <div 
              v-for="msg in messages" 
              :key="msg.id"
              :class="['message-item', { unread: !msg.isRead }]"
              @click="handleMessageClick(msg)"
            >
              <img :src="msg.avatar || defaultAvatar" class="message-avatar" @error="handleAvatarError" />
              <div class="message-content">
                <div class="message-top">
                  <span class="message-sender">{{ msg.senderName }}</span>
                  <span class="message-time">{{ formatTime(msg.createTime) }}</span>
                </div>
                <div class="message-text">{{ msg.content }}</div>
                <div class="message-preview" v-if="msg.preview">
                  <img v-if="msg.previewImage" :src="msg.previewImage" class="preview-image" />
                  <span class="preview-text">{{ msg.preview }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <van-empty v-else :description="`暂无${currentCategory?.name}`" />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const userStore = useUserStore()
const activeCategory = ref('all')

const categories = computed(() => [
  { id: 'all', name: '全部消息', icon: '💬', badge: 3 },
  { id: 'like', name: '点赞', icon: '❤️', badge: 1 },
  { id: 'collect', name: '收藏', icon: '⭐', badge: 0 },
  { id: 'comment', name: '评论', icon: '💬', badge: 2 },
  { id: 'follow', name: '关注', icon: '👤', badge: 0 },
  { id: 'system', name: '系统通知', icon: '🔔', badge: 0 }
])

const currentCategory = computed(() => categories.value.find(c => c.id === activeCategory.value))

const messages = ref([
  {
    id: 1,
    type: 'like',
    senderName: '小明',
    avatar: '',
    content: '赞了你的笔记',
    preview: '春季穿搭分享',
    previewImage: '',
    createTime: new Date(Date.now() - 3600000),
    isRead: false
  },
  {
    id: 2,
    type: 'comment',
    senderName: '小红',
    avatar: '',
    content: '评论了你的笔记：太棒了！',
    preview: '美食探店记录',
    previewImage: '',
    createTime: new Date(Date.now() - 7200000),
    isRead: false
  },
  {
    id: 3,
    type: 'follow',
    senderName: '小华',
    avatar: '',
    content: '关注了你',
    preview: '',
    previewImage: '',
    createTime: new Date(Date.now() - 86400000),
    isRead: true
  }
])

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

function handleMessageClick(msg) {
  msg.isRead = true
  if (msg.type === 'follow') {
    router.push(`/user/${msg.senderId || 1}`)
  } else {
    router.push(`/content/${msg.contentId || 1}`)
  }
}

function markAllRead() {
  messages.value.forEach(msg => msg.isRead = true)
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  
  return `${date.getMonth() + 1}-${date.getDate()}`
}
</script>

<style scoped>
.message-page {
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
  justify-content: space-between;
  padding: 0 24px;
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
  color: var(--theme-primary);
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f5f5;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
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
  position: relative;
}

.category-item:hover {
  background: #f9f9f9;
  color: #333;
}

.category-item.active {
  background: var(--theme-soft);
  color: var(--theme-primary);
  font-weight: 500;
  border-right: 3px solid var(--theme-primary);
}

.category-icon {
  font-size: 18px;
}

.category-name {
  flex: 1;
}

.category-badge {
  background: var(--theme-primary);
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
}

.content-area {
  flex: 1;
  margin-left: 200px;
  padding: 24px;
  padding-bottom: 100px;
}

.message-container {
  max-width: 900px;
  margin: 0 auto;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 4px;
}

.message-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.message-list {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.message-item {
  display: flex;
  gap: 16px;
  padding: 20px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid #f5f5f5;
}

.message-item:last-child {
  border-bottom: none;
}

.message-item:hover {
  background: #f9f9f9;
}

.message-item.unread {
  background: var(--theme-soft);
}

.message-item.unread:hover {
  background: #ffe8ed;
}

.message-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.message-sender {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.message-time {
  font-size: 12px;
  color: #999;
}

.message-text {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.message-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: #f5f5f5;
  border-radius: 8px;
}

.preview-image {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.preview-text {
  font-size: 13px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .sidebar {
    display: none;
  }
  
  .content-area {
    margin-left: 0;
  }
  
  .header-content {
    padding: 0 16px;
  }
  
  .user-name {
    display: none;
  }
}
</style>
