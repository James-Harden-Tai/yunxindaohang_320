<template>
  <div class="content-detail-page">
    <header class="page-header">
      <div class="header-content">
        <span class="back-btn" @click="router.back()">
          <van-icon name="arrow-left" />
        </span>
        <div class="header-brand" @click="router.push('/')">
          <img :src="logoImage" class="header-logo" alt="孕心导航" />
          <span class="header-title">孕心导航</span>
        </div>
        <div class="more-wrapper">
          <van-icon name="ellipsis" class="more-btn" @click="showContentMenu = !showContentMenu" />
          <div class="dropdown-menu" v-if="showContentMenu" @click.stop>
            <div class="dropdown-item" @click="reportContent">举报</div>
          </div>
        </div>
      </div>
    </header>
    
    <div class="detail-container" v-if="content">
      <div class="detail-card">
        <div class="media-section">
          <div class="media-container">
            <div class="image-carousel" v-if="content.contentType === 1 && imageList.length > 0">
              <img 
                :src="imageList[currentImageIndex]" 
                class="main-image"
                @click="previewImage(currentImageIndex)"
              />
              <div class="image-nav" v-if="imageList.length > 1">
                <span class="nav-btn prev" @click="prevImage" v-if="currentImageIndex > 0">
                  <van-icon name="arrow-left" />
                </span>
                <span class="image-indicator">{{ currentImageIndex + 1 }} / {{ imageList.length }}</span>
                <span class="nav-btn next" @click="nextImage" v-if="currentImageIndex < imageList.length - 1">
                  <van-icon name="arrow-right" />
                </span>
              </div>
            </div>
            <div class="video-container" v-else-if="content.contentType === 2 && content.fileUrl">
              <video :src="content.fileUrl" controls class="main-video"></video>
            </div>
            <div class="art-cover" v-else :style="getArtStyle(content)">
              <span class="art-text">{{ getArtText(content.title) }}</span>
            </div>
          </div>
        </div>
        
        <div class="info-section">
          <div class="author-card">
            <img :src="content.avatar || defaultAvatar" class="author-avatar" @click="goToUser(content.userId)" @error="handleAvatarError" />
            <div class="author-info" @click="goToUser(content.userId)">
              <div class="author-name">{{ content.nickname }}</div>
              <div class="author-stats">{{ content.fansCount || 0 }} 粉丝</div>
            </div>
            <van-button 
              :type="isFollowing ? 'default' : 'danger'" 
              size="small"
              round
              @click="toggleFollow"
            >
              {{ isFollowing ? '已关注' : '关注' }}
            </van-button>
          </div>
          
          <div class="content-card">
            <h1 class="content-title">{{ content.title }}</h1>
            <div class="content-text">{{ content.content }}</div>
            <div class="content-tags" v-if="content.tags">
              <span class="tag" v-for="tag in content.tags.split(',').filter(t => t)" :key="tag" @click="searchByTag(tag)">#{{ tag }}</span>
            </div>
            <div class="content-meta">
              <span class="publish-time">{{ formatTime(content.createTime) }}</span>
            </div>
          </div>
          
          <div class="comments-section">
            <div class="section-header">
              <span class="section-title">评论 {{ comments.length }}</span>
            </div>
            
            <div class="comment-input-box">
              <img :src="userStore.userInfo?.avatar || defaultAvatar" class="input-avatar" @error="handleAvatarError" v-if="userStore.isLoggedIn" />
              <div class="input-wrapper">
                <div v-if="replyTo" class="reply-hint">
                  回复 @{{ replyTo.nickname }}
                  <van-icon name="cross" @click="cancelReply" />
                </div>
                <textarea 
                  v-model="commentText"
                  :placeholder="replyTo ? `回复 @${replyTo.nickname}...` : '说点什么...'"
                  class="comment-textarea"
                  rows="1"
                  maxlength="200"
                  @input="autoResize"
                  ref="commentTextarea"
                ></textarea>
                <div class="input-actions">
                  <span class="char-count">{{ commentText.length }}/200</span>
                  <van-button 
                    type="danger" 
                    size="small" 
                    round
                    @click="submitComment" 
                    :disabled="!commentText.trim()" 
                    :loading="submitting"
                  >
                    发送
                  </van-button>
                </div>
              </div>
            </div>
            
            <div class="comment-list" v-if="comments.length > 0">
              <div class="comment-item" v-for="(comment, index) in comments" :key="comment.interId">
                <img :src="comment.avatar || defaultAvatar" class="comment-avatar" @error="handleAvatarError" />
                <div class="comment-body">
                  <div class="comment-header">
                    <div class="comment-left">
                      <span class="comment-author">{{ comment.nickname }}</span>
                      <span class="comment-floor">#{{ index + 1 }}</span>
                    </div>
                    <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                  </div>
                  <div class="comment-text">{{ comment.commentContent }}</div>
                  <div class="comment-actions">
                    <span class="action-btn" :class="{ active: comment.isLiked }" @click="toggleCommentLike(comment)">
                      <van-icon :name="comment.isLiked ? 'like' : 'like-o'" />
                      {{ comment.likeCount || 0 }}
                    </span>
                    <span class="action-btn" @click="showReplyInput(comment)">
                      <van-icon name="chat-o" />
                      回复
                    </span>
                  </div>
                </div>
                <van-icon name="ellipsis" class="comment-more" @click="openCommentMenu(comment)" />
              </div>
            </div>
            
            <div class="empty-comments" v-else>
              <van-icon name="chat-o" size="32" color="#ddd" />
              <p>暂无评论，来说点什么吧~</p>
            </div>
          </div>
          
          <div class="action-bar">
            <div class="action-item" :class="{ active: content.isLiked }" @click="toggleLike">
              <van-icon :name="content.isLiked ? 'like' : 'like-o'" />
              <span>{{ formatCount(content.likeCount) }}</span>
            </div>
            <div class="action-item" :class="{ active: content.isCollected }" @click="toggleCollect">
              <van-icon :name="content.isCollected ? 'star' : 'star-o'" />
              <span>{{ formatCount(content.collectCount) }}</span>
            </div>
            <div class="action-item">
              <van-icon name="chat-o" />
              <span>{{ formatCount(content.commentCount) }}</span>
            </div>
            <div class="action-item" @click="shareContent">
              <van-icon name="share-o" />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <van-loading v-else class="loading-state" />
    
    <van-action-sheet v-model:show="showCommentMenu" :actions="commentActions" cancel-text="取消" close-on-click-action />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showImagePreview } from 'vant'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { showLoginRequiredToast } from '../utils/auth'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const content = ref(null)
const comments = ref([])
const isFollowing = ref(false)
const commentText = ref('')
const submitting = ref(false)
const currentImageIndex = ref(0)
const commentTextarea = ref(null)
const showContentMenu = ref(false)
const showCommentMenu = ref(false)
const currentComment = ref(null)
const replyTo = ref(null)

const contentActions = computed(() => [
  { name: '举报', color: '#ee0a24', callback: () => reportContent() }
])

const commentActions = computed(() => {
  const actions = []
  if (currentComment.value?.userId === userStore.userInfo?.userId) {
    actions.push({ name: '删除', color: '#ee0a24', callback: () => deleteComment(currentComment.value.interId) })
  } else {
    actions.push({ name: '举报', color: '#ee0a24', callback: () => reportComment() })
  }
  return actions
})

const imageList = computed(() => {
  if (!content.value || !content.value.fileUrl) return []
  if (content.value.contentType !== 1) return []
  return content.value.fileUrl.split(',').filter(url => url)
})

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

function prevImage() {
  if (currentImageIndex.value > 0) {
    currentImageIndex.value--
  }
}

function nextImage() {
  if (currentImageIndex.value < imageList.value.length - 1) {
    currentImageIndex.value++
  }
}

function previewImage(index) {
  showImagePreview({ images: imageList.value, startPosition: index })
}

function formatCount(count) {
  if (!count) return '0'
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  return count.toString()
}

function autoResize() {
  nextTick(() => {
    const textarea = commentTextarea.value
    if (textarea) {
      textarea.style.height = 'auto'
      textarea.style.height = Math.min(textarea.scrollHeight, 120) + 'px'
    }
  })
}

async function loadContent() {
  try {
    const res = await api.get(`/api/content/${route.params.id}`)
    if (res.data.code === 200) {
      content.value = res.data.data
      if (userStore.isLoggedIn && content.value.userId !== userStore.userInfo?.userId) {
        checkFollowing()
      }
    }
  } catch (e) {
    console.error(e)
  }
}

async function loadComments() {
  try {
    const res = await api.get(`/api/interaction/comments/${route.params.id}`)
    if (res.data.code === 200) {
      comments.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

async function checkFollowing() {
  if (!userStore.isLoggedIn || !content.value) return
  try {
    const res = await api.get(`/api/interaction/following/${userStore.userInfo.userId}`)
    if (res.data.code === 200) {
      isFollowing.value = res.data.data.some(u => u.userId === content.value.userId)
    }
  } catch (e) {
    console.error(e)
  }
}

async function toggleFollow() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/interaction/follow', { followedId: content.value.userId })
    if (res.data.code === 200) {
      isFollowing.value = res.data.data.isFollowing
      showToast(isFollowing.value ? '关注成功' : '已取消关注')
    }
  } catch (e) {
    console.error(e)
  }
}

async function toggleLike() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/interaction/like', { contentId: content.value.contentId })
    if (res.data.code === 200) {
      content.value.isLiked = res.data.data.isLiked
      content.value.likeCount = res.data.data.likeCount
    }
  } catch (e) {
    console.error(e)
  }
}

async function toggleCollect() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/interaction/collect', { contentId: content.value.contentId })
    if (res.data.code === 200) {
      content.value.isCollected = res.data.data.isCollected
      content.value.collectCount = res.data.data.collectCount
    }
  } catch (e) {
    console.error(e)
  }
}

async function submitComment() {
  if (!commentText.value.trim()) return
  
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  submitting.value = true
  try {
    let res
    if (replyTo.value) {
      res = await api.post('/api/interaction/comment/reply', {
        contentId: content.value.contentId,
        commentContent: commentText.value,
        parentId: replyTo.value.interId
      })
    } else {
      res = await api.post('/api/interaction/comment', {
        contentId: content.value.contentId,
        commentContent: commentText.value
      })
    }
    
    if (res.data.code === 200) {
      showToast('评论成功')
      commentText.value = ''
      replyTo.value = null
      if (commentTextarea.value) {
        commentTextarea.value.style.height = 'auto'
      }
      loadComments()
      content.value.commentCount++
    }
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

function shareContent() {
  showToast('分享功能开发中')
}

async function reportContent() {
  showContentMenu.value = false
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/report', {
      targetType: 1,
      targetId: content.value.contentId
    })
    if (res.data.code === 200) {
      showToast('举报成功')
    } else {
      showToast(res.data.message || '举报失败')
    }
  } catch (e) {
    showToast('举报失败')
  }
}

function openCommentMenu(comment) {
  currentComment.value = comment
  showCommentMenu.value = true
}

async function reportComment() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/report', {
      targetType: 2,
      targetId: currentComment.value.interId
    })
    if (res.data.code === 200) {
      showToast('举报成功')
    } else {
      showToast(res.data.message || '举报失败')
    }
  } catch (e) {
    showToast('举报失败')
  }
}

async function deleteComment(commentId) {
  try {
    const res = await api.delete(`/api/interaction/comment/${commentId}`)
    if (res.data.code === 200) {
      showToast('删除成功')
      loadComments()
      content.value.commentCount--
    }
  } catch (e) {
    showToast('删除失败')
  }
}

async function toggleCommentLike(comment) {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    router.push('/login')
    return
  }
  
  try {
    const res = await api.post('/api/interaction/comment/like', {
      commentId: comment.interId
    })
    if (res.data.code === 200) {
      comment.isLiked = res.data.data.isLiked
      comment.likeCount = res.data.data.likeCount
    }
  } catch (e) {
    console.error(e)
  }
}

function showReplyInput(comment) {
  replyTo.value = comment
  commentTextarea.value?.focus()
}

function cancelReply() {
  replyTo.value = null
}

function goToUser(userId) {
  router.push(`/user/${userId}`)
}

function searchByTag(tag) {
  router.push(`/search?keyword=${encodeURIComponent(tag)}`)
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

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

onMounted(() => {
  loadContent()
  loadComments()
  
  document.addEventListener('click', (e) => {
    if (!e.target.closest('.more-wrapper')) {
      showContentMenu.value = false
    }
  })
})
</script>

<style scoped>
.content-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.page-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.header-logo {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  object-fit: cover;
}

.back-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 20px;
  color: #333;
  border-radius: 50%;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #f5f5f5;
  color: var(--theme-primary);
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
}

.more-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 20px;
  color: #333;
  border-radius: 50%;
  transition: all 0.2s;
}

.more-btn:hover {
  background: #f5f5f5;
  color: var(--theme-primary);
}

.more-wrapper {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  min-width: 80px;
  z-index: 1000;
  margin-top: 4px;
}

.dropdown-item {
  padding: 10px 16px;
  font-size: 14px;
  color: #ee0a24;
  cursor: pointer;
  white-space: nowrap;
}

.dropdown-item:hover {
  background: #f5f5f5;
}

.dropdown-item:first-child {
  border-radius: 8px 8px 0 0;
}

.dropdown-item:last-child {
  border-radius: 0 0 8px 8px;
}

.detail-container {
  padding-top: 72px;
  padding-bottom: 24px;
  display: flex;
  justify-content: center;
}

.detail-card {
  display: flex;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 1000px;
  width: calc(100% - 40px);
  min-height: 600px;
  max-height: calc(100vh - 100px);
}

.media-section {
  flex: 1;
  min-width: 0;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.media-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-carousel {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.main-image {
  max-width: 100%;
  max-height: calc(100vh - 150px);
  object-fit: contain;
  cursor: pointer;
}

.image-nav {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(0, 0, 0, 0.5);
  padding: 6px 14px;
  border-radius: 16px;
}

.nav-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  cursor: pointer;
  color: #fff;
  transition: all 0.2s;
}

.nav-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.image-indicator {
  color: #fff;
  font-size: 13px;
}

.video-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.main-video {
  max-width: 100%;
  max-height: calc(100vh - 150px);
}

.art-cover {
  width: 100%;
  height: 100%;
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.art-text {
  font-size: 64px;
  font-weight: 700;
  color: #fff;
  text-shadow: 4px 4px 8px rgba(0, 0, 0, 0.3);
}

.info-section {
  width: 380px;
  display: flex;
  flex-direction: column;
  border-left: 1px solid #f0f0f0;
  background: #fff;
  overflow-y: auto;
}

.author-card {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.author-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  margin-right: 12px;
  cursor: pointer;
}

.author-info {
  flex: 1;
  cursor: pointer;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.author-stats {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.content-card {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.content-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.4;
}

.content-text {
  font-size: 14px;
  color: #333;
  line-height: 1.7;
  margin-bottom: 10px;
  white-space: pre-wrap;
}

.content-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.tag {
  color: #13386c;
  font-size: 13px;
  cursor: pointer;
}

.tag:hover {
  color: var(--theme-primary);
}

.content-meta {
  font-size: 12px;
  color: #999;
}

.comments-section {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

.section-header {
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.comment-input-box {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 12px;
  margin-bottom: 16px;
}

.input-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;
}

.input-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.comment-textarea {
  width: 100%;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  line-height: 1.5;
  resize: none;
  min-height: 24px;
  max-height: 120px;
  font-family: inherit;
}

.comment-textarea::placeholder {
  color: #999;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.char-count {
  font-size: 12px;
  color: #999;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.comment-item {
  display: flex;
  gap: 10px;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.comment-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-author {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.comment-floor {
  font-size: 11px;
  color: #999;
  background: #f5f5f5;
  padding: 1px 6px;
  border-radius: 4px;
}

.comment-time {
  font-size: 11px;
  color: #999;
}

.comment-text {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
}

.comment-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

.comment-actions .action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
  cursor: pointer;
}

.comment-actions .action-btn:hover {
  color: #666;
}

.comment-actions .action-btn.active {
  color: var(--theme-primary);
}

.comment-more {
  flex-shrink: 0;
  padding: 4px;
  cursor: pointer;
  color: #999;
  font-size: 16px;
}

.comment-more:hover {
  color: #333;
}

.reply-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.reply-hint .van-icon {
  cursor: pointer;
  color: #999;
}

.reply-hint .van-icon:hover {
  color: #333;
}

.empty-comments {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px 0;
  color: #999;
}

.empty-comments p {
  margin-top: 10px;
  font-size: 13px;
}

.action-bar {
  display: flex;
  justify-content: space-around;
  padding: 14px 16px;
  border-top: 1px solid #f0f0f0;
  background: #fff;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s;
}

.action-item:hover {
  color: #333;
}

.action-item.active {
  color: var(--theme-primary);
}

.action-item .van-icon {
  font-size: 20px;
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 100px);
}

@media (max-width: 800px) {
  .detail-card {
    flex-direction: column;
    max-height: none;
  }
  
  .media-section {
    min-height: 300px;
    max-height: 50vh;
  }
  
  .info-section {
    width: 100%;
  }
  
  .art-text {
    font-size: 48px;
  }
}
</style>
