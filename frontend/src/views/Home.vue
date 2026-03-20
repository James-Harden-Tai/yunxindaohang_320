<template>
  <div class="home-page">
    <header class="header">
      <div class="header-content">
        <div class="search-box">
          <input
            v-model="searchKeyword"
            placeholder="搜索最新种草、拔草信息"
            class="search-input"
            @keyup.enter="handleSearch"
          />
          <button class="search-btn" @click="handleSearch">
            <van-icon name="search" />
          </button>
        </div>

        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <div class="user-info" @click="router.push('/profile')">
              <img :src="userStore.userInfo?.avatar || defaultAvatar" class="user-avatar" @error="handleAvatarError" />
              <span class="user-name">{{ userStore.userInfo?.nickname }}</span>
            </div>
            <van-button type="danger" size="small" @click="handleLogout">
              <van-icon name="exit" />
              登出
            </van-button>
          </template>
          <template v-else>
            <van-button type="primary" size="small" @click="router.push('/login')">登录</van-button>
          </template>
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

      <main class="content-area" ref="contentArea" @scroll="handleScroll">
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

          <div class="content-grid" v-if="contents.length > 0">
            <div
              class="content-item"
              v-for="(item, index) in contents"
              :key="item.contentId"
              @click="openDetailModal(item)"
            >
              <div class="content-card">
                <div class="cover-wrapper" :style="getCoverStyle(item, index)">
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

          <div v-else-if="!loading" class="empty-state">
            <van-empty description="暂无内容，快去发布第一条动态吧~" />
          </div>

          <div v-if="loading" class="loading-more">
            <van-loading size="24" />
            <span>加载中...</span>
          </div>

          <div v-if="!hasNext && contents.length > 0" class="no-more">
            没有更多了
          </div>
        </template>

        <template v-else-if="activeMainTab === 'search'">
          <div class="tab-placeholder">
            <h3>孕心查</h3>
            <p>功能建设中，敬请期待</p>
          </div>
        </template>

        <template v-else>
          <div class="tab-placeholder">
            <h3>孕心悦</h3>
            <p>功能建设中，敬请期待</p>
          </div>
        </template>
      </main>
    </div>

    <div
      v-if="userStore.isLoggedIn"
      class="float-publish-btn"
      :style="{ left: floatBtn.x + 'px', top: floatBtn.y + 'px' }"
      @mousedown="startDrag"
      @touchstart="startDrag"
      @click="handleFloatClick"
    >
      <van-icon name="plus" size="24" />
    </div>

    <van-popup v-model:show="showPublishModal" position="center" :style="{ width: '500px', maxHeight: '90vh', borderRadius: '16px' }">
      <div class="publish-modal">
        <div class="modal-header">
          <span class="modal-title">发布笔记</span>
          <van-icon name="cross" size="20" @click="closePublishModal" />
        </div>
        <div class="modal-content" ref="modalContent">
          <div class="form-group" :class="{ 'has-error': publishErrors.title }">
            <label class="form-label">标题 <span class="required">*</span></label>
            <input v-model="publishForm.title" class="form-input" placeholder="请输入标题" maxlength="30" />
            <div v-if="publishErrors.title" class="error-tip">{{ publishErrors.title }}</div>
          </div>
          <div class="form-group" :class="{ 'has-error': publishErrors.content }">
            <label class="form-label">正文 <span class="required">*</span></label>
            <textarea v-model="publishForm.content" class="form-textarea" placeholder="分享你的想法..." maxlength="500" rows="4"></textarea>
            <div v-if="publishErrors.content" class="error-tip">{{ publishErrors.content }}</div>
          </div>
          <div class="form-group">
            <label class="form-label">标签</label>
            <div class="tags-input">
              <span v-for="(tag, index) in publishTags" :key="index" class="tag-item">
                #{{ tag }}
                <van-icon name="cross" @click="removePublishTag(index)" />
              </span>
              <input v-model="tagInput" class="tag-input" placeholder="添加标签" @keyup.enter="addPublishTag" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">分类</label>
            <div class="category-selector">
              <span
                v-for="cat in categories"
                :key="`publish-${cat.id}`"
                :class="['category-chip', { active: publishForm.category === cat.id }]"
                @click="publishForm.category = cat.id"
              >
                <span class="category-icon">{{ cat.icon }}</span>
                <span class="category-name">{{ cat.name }}</span>
              </span>
            </div>
          </div>
          <div class="form-group" :class="{ 'has-error': publishErrors.media }">
            <label class="form-label">上传内容</label>
            <div class="upload-type-tabs">
              <span :class="['tab-item', { active: uploadType === 'image' }]" @click="switchUploadType('image')">
                <van-icon name="photo-o" /> 图片
              </span>
              <span :class="['tab-item', { active: uploadType === 'video' }]" @click="switchUploadType('video')">
                <van-icon name="video-o" /> 视频
              </span>
            </div>
            <div class="upload-area">
              <div v-if="uploadType === 'image'" class="upload-list">
                <div v-for="(img, index) in uploadImages" :key="index" class="upload-item">
                  <img :src="img.url" />
                  <div class="upload-delete" @click="removeUploadImage(index)">
                    <van-icon name="delete" />
                  </div>
                </div>
                <div v-if="uploadImages.length < 9" class="upload-add" @click="triggerUpload">
                  <van-icon name="plus" size="24" />
                  <span>添加图片</span>
                  <input ref="fileInput" type="file" accept="image/*" multiple style="display: none" @change="handleFileSelect" />
                </div>
              </div>
              <div v-else class="upload-video-area">
                <div v-if="uploadVideo.url" class="video-preview">
                  <video :src="uploadVideo.url" controls class="preview-video"></video>
                  <div class="upload-delete" @click="removeUploadVideo">
                    <van-icon name="delete" />
                  </div>
                </div>
                <div v-else class="upload-add video-upload" @click="triggerVideoUpload">
                  <van-icon name="video-o" size="32" />
                  <span>上传视频</span>
                  <span class="upload-tip">支持MP4格式，最大50MB</span>
                  <input ref="videoInput" type="file" accept="video/*" style="display: none" @change="handleVideoSelect" />
                </div>
              </div>
            </div>
            <div v-if="publishErrors.media" class="error-tip">{{ publishErrors.media }}</div>
          </div>
        </div>
        <div class="modal-footer">
          <van-button plain @click="closePublishModal">取消</van-button>
          <van-button type="danger" :loading="publishLoading" @click="handlePublish">发布</van-button>
        </div>
      </div>
    </van-popup>

    <van-popup v-model:show="showDetailModal" position="center" :style="{ width: '900px', height: '80vh', borderRadius: '16px' }">
      <div class="detail-modal" v-if="currentContent">
        <div class="modal-header">
          <span class="modal-title">笔记详情</span>
          <div class="header-actions">
            <div class="more-wrapper">
              <van-icon name="ellipsis" size="20" class="more-btn" @click="showContentMenu = !showContentMenu" />
              <div class="dropdown-menu" v-if="showContentMenu" @click.stop>
                <div class="dropdown-item" @click="reportContent">举报</div>
              </div>
            </div>
            <van-icon name="cross" size="20" @click="closeDetailModal" />
          </div>
        </div>
        <div class="detail-body">
          <div class="detail-left">
            <div class="detail-media" v-if="currentContent.fileUrl">
              <video v-if="currentContent.contentType === 2" :src="getFirstImage(currentContent.fileUrl)" class="detail-video" controls></video>
              <img v-else :src="getFirstImage(currentContent.fileUrl)" class="detail-image" />
            </div>
            <div v-else class="detail-art-cover" :style="getArtStyle(currentContent)">
              <span class="art-text-large">{{ getArtText(currentContent.title) }}</span>
            </div>
          </div>
          <div class="detail-right">
            <div class="detail-info">
              <div class="detail-author">
                <img :src="currentContent.avatar || defaultAvatar" class="detail-avatar" @error="handleAvatarError" />
                <span class="detail-nickname">{{ currentContent.nickname }}</span>
              </div>
              <h2 class="detail-title">{{ currentContent.title }}</h2>
              <p class="detail-text">{{ currentContent.content || '暂无内容' }}</p>
              <div class="detail-tags" v-if="currentContent.tags">
                <span v-for="tag in currentContent.tags.split(',')" :key="tag" class="detail-tag">#{{ tag }}</span>
              </div>
              <div class="detail-stats">
                <span class="stat-btn" :class="{ active: currentContent.isLiked }" @click="toggleLike">
                  <van-icon :name="currentContent.isLiked ? 'like' : 'like-o'" />
                  {{ currentContent.likeCount || 0 }}
                </span>
                <span class="stat-btn" :class="{ active: currentContent.isCollected }" @click="toggleCollect">
                  <van-icon :name="currentContent.isCollected ? 'star' : 'star-o'" />
                  {{ currentContent.collectCount || 0 }}
                </span>
                <span class="stat-btn">
                  <van-icon name="chat-o" />
                  {{ comments.length }}
                </span>
              </div>
            </div>
            <div class="comments-section">
              <div class="comments-header">
                <span class="comments-title">评论 ({{ comments.length }})</span>
              </div>
              <div class="comments-list" ref="commentsListRef">
                <div v-if="commentsLoading" class="comments-loading">
                  <van-loading size="20" />
                </div>
                <div v-else-if="comments.length === 0" class="no-comments">
                  <van-icon name="chat-o" size="32" />
                  <p>暂无评论，来说点什么吧~</p>
                </div>
                <div v-else>
                  <div class="comment-item" v-for="(comment, index) in comments" :key="comment.interactionId">
                    <img :src="comment.avatar || defaultAvatar" class="comment-avatar" @error="handleAvatarError" />
                    <div class="comment-content">
                      <div class="comment-header">
                        <div class="comment-left">
                          <span class="comment-nickname">{{ comment.nickname }}</span>
                          <span class="comment-floor">#{{ index + 1 }}</span>
                        </div>
                        <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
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
              </div>
              <div class="comment-input-box">
                <div v-if="replyTo" class="reply-hint">
                  回复 @{{ replyTo.nickname }}
                  <van-icon name="cross" @click="cancelReply" />
                </div>
                <input
                  v-model="commentText"
                  class="comment-input"
                  :placeholder="replyTo ? `回复 @${replyTo.nickname}...` : '说点什么...'"
                  @keyup.enter="submitComment"
                />
                <van-button type="danger" size="small" :loading="commentLoading" @click="submitComment">发送</van-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </van-popup>

    <van-action-sheet v-model:show="showCommentMenu" :actions="commentActions" cancel-text="取消" close-on-click-action />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { showLoginRequiredToast } from '../utils/auth'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const userStore = useUserStore()

const showContentMenu = ref(false)
const showCommentMenu = ref(false)
const currentComment = ref(null)
const replyTo = ref(null)

const contentActions = computed(() => [
  { name: '举报', color: '#ee0a24' }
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

const contents = ref([])
const searchKeyword = ref('')
const activeCategory = ref('recommend')
const activeMainTab = ref('discover')
const loading = ref(false)
const page = ref(0)
const pageSize = 50
const hasNext = ref(true)
const contentArea = ref(null)

const showPublishModal = ref(false)
const showDetailModal = ref(false)
const currentContent = ref(null)
const publishLoading = ref(false)
const comments = ref([])
const commentsLoading = ref(false)
const commentText = ref('')
const commentLoading = ref(false)
const commentsListRef = ref(null)
const uploadImages = ref([])
const fileInput = ref(null)
const tagInput = ref('')
const publishTags = ref([])
const uploadType = ref('image')
const uploadVideo = reactive({ url: '', status: '' })
const videoInput = ref(null)
const modalContent = ref(null)
const publishErrors = reactive({
  title: '',
  content: '',
  media: ''
})

const floatBtn = reactive({
  x: window.innerWidth - 80,
  y: window.innerHeight - 120
})
const isDragging = ref(false)
const dragStart = reactive({ x: 0, y: 0 })

const publishForm = reactive({
  title: '',
  content: '',
  category: 'recommend'
})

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

function changeMainTab(tabId) {
  if (activeMainTab.value === tabId) return
  activeMainTab.value = tabId

  if (tabId === 'discover' && contents.value.length === 0) {
    page.value = 0
    hasNext.value = true
    loadContents(true)
  }
}

async function loadContents(isRefresh = false) {
  if (activeMainTab.value !== 'discover') return
  if (loading.value) return
  if (!isRefresh && !hasNext.value) return

  loading.value = true

  try {
    const params = {
      page: isRefresh ? 0 : page.value,
      size: pageSize
    }

    let res
    if (activeCategory.value === 'recommend') {
      res = await api.get('/api/content/paged', { params })
    } else {
      res = await api.get(`/api/content/category/${activeCategory.value}`, { params })
    }

    if (res.data.code === 200) {
      const data = res.data.data
      if (isRefresh) {
        contents.value = data.contents
        page.value = 0
      } else {
        contents.value = [...contents.value, ...data.contents]
      }
      hasNext.value = data.hasNext
      page.value = data.currentPage + 1
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function changeCategory(categoryId) {
  if (activeCategory.value === categoryId) return
  activeCategory.value = categoryId
  contents.value = []
  page.value = 0
  hasNext.value = true
  loadContents(true)
}

function handleScroll() {
  if (activeMainTab.value !== 'discover') return
  if (!contentArea.value) return

  const { scrollTop, scrollHeight, clientHeight } = contentArea.value
  const distanceToBottom = scrollHeight - scrollTop - clientHeight

  if (distanceToBottom < 200 && !loading.value && hasNext.value) {
    loadContents()
  }
}

function openDetailModal(item) {
  currentContent.value = item
  showDetailModal.value = true
  loadComments()
}

function closeDetailModal() {
  showDetailModal.value = false
  comments.value = []
  commentText.value = ''
}

async function loadComments() {
  if (!currentContent.value) return
  commentsLoading.value = true
  try {
    const res = await api.get(`/api/interaction/comments/${currentContent.value.contentId}`)
    if (res.data.code === 200) {
      comments.value = res.data.data || []
    }
  } catch (e) {
    console.error(e)
  } finally {
    commentsLoading.value = false
  }
}

async function submitComment() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    return
  }
  if (!commentText.value.trim()) {
    showToast('请输入评论内容')
    return
  }

  commentLoading.value = true
  try {
    let res
    if (replyTo.value) {
      res = await api.post('/api/interaction/comment/reply', {
        contentId: currentContent.value.contentId,
        commentContent: commentText.value.trim(),
        parentId: replyTo.value.interId
      })
    } else {
      res = await api.post('/api/interaction/comment', {
        contentId: currentContent.value.contentId,
        commentContent: commentText.value.trim()
      })
    }
    if (res.data.code === 200) {
      commentText.value = ''
      replyTo.value = null
      await loadComments()
      if (commentsListRef.value) {
        commentsListRef.value.scrollTop = 0
      }
    } else {
      showToast(res.data.message || '评论失败')
    }
  } catch (e) {
    showToast('评论失败')
  } finally {
    commentLoading.value = false
  }
}

async function deleteComment(commentId) {
  try {
    const res = await api.delete(`/api/interaction/comment/${commentId}`)
    if (res.data.code === 200) {
      comments.value = comments.value.filter(c => c.interactionId !== commentId)
      showToast('删除成功')
    } else {
      showToast(res.data.message || '删除失败')
    }
  } catch (e) {
    showToast('删除失败')
  }
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return `${date.getMonth() + 1}-${date.getDate()}`
}

function goToUser(id) {
  showDetailModal.value = false
  router.push(`/user/${id}`)
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push(`/search?keyword=${encodeURIComponent(searchKeyword.value)}`)
  }
}

function handleLogout() {
  userStore.logout()
  showToast('已退出登录')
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
      targetId: currentContent.value.contentId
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
}

function cancelReply() {
  replyTo.value = null
}

function startDrag(e) {
  e.preventDefault()
  isDragging.value = false

  const clientX = e.type === 'touchstart' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchstart' ? e.touches[0].clientY : e.clientY

  dragStart.x = clientX - floatBtn.x
  dragStart.y = clientY - floatBtn.y

  const moveHandler = (moveEvent) => {
    const moveX = moveEvent.type === 'touchmove' ? moveEvent.touches[0].clientX : moveEvent.clientX
    const moveY = moveEvent.type === 'touchmove' ? moveEvent.touches[0].clientY : moveEvent.clientY

    const newX = moveX - dragStart.x
    const newY = moveY - dragStart.y

    if (Math.abs(newX - floatBtn.x) > 5 || Math.abs(newY - floatBtn.y) > 5) {
      isDragging.value = true
    }

    floatBtn.x = Math.max(0, Math.min(window.innerWidth - 56, newX))
    floatBtn.y = Math.max(64, Math.min(window.innerHeight - 56, newY))
  }

  const endHandler = () => {
    document.removeEventListener('mousemove', moveHandler)
    document.removeEventListener('mouseup', endHandler)
    document.removeEventListener('touchmove', moveHandler)
    document.removeEventListener('touchend', endHandler)
  }

  document.addEventListener('mousemove', moveHandler)
  document.addEventListener('mouseup', endHandler)
  document.addEventListener('touchmove', moveHandler)
  document.addEventListener('touchend', endHandler)
}

function handleFloatClick() {
  if (!isDragging.value) {
    publishForm.category = activeCategory.value || 'recommend'
    showPublishModal.value = true
  }
}

function triggerUpload() {
  fileInput.value?.click()
}

async function handleFileSelect(e) {
  const files = Array.from(e.target.files || [])
  for (const file of files) {
    if (uploadImages.value.length >= 9) break
    await uploadFile(file)
  }
  e.target.value = ''
}

async function uploadFile(file) {
  const item = { url: URL.createObjectURL(file), file, status: 'uploading' }
  uploadImages.value.push(item)

  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await api.post('/api/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.code === 200) {
      item.status = 'done'
      item.url = res.data.data.url
    } else {
      item.status = 'failed'
      showToast('上传失败')
    }
  } catch (e) {
    item.status = 'failed'
    showToast('上传失败')
  }
}

function removeUploadImage(index) {
  uploadImages.value.splice(index, 1)
}

function switchUploadType(type) {
  uploadType.value = type
}

function triggerVideoUpload() {
  videoInput.value?.click()
}

async function handleVideoSelect(e) {
  const file = e.target.files?.[0]
  if (!file) return

  uploadVideo.status = 'uploading'
  uploadVideo.url = URL.createObjectURL(file)

  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await api.post('/api/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.code === 200) {
      uploadVideo.status = 'done'
      uploadVideo.url = res.data.data.url
    } else {
      uploadVideo.status = 'failed'
      showToast(res.data.message || '上传失败')
    }
  } catch (e) {
    uploadVideo.status = 'failed'
    showToast('上传失败')
  }

  e.target.value = ''
}

function removeUploadVideo() {
  uploadVideo.url = ''
  uploadVideo.status = ''
}

function addPublishTag() {
  if (!tagInput.value.trim()) return
  if (publishTags.value.length >= 5) {
    showToast('最多5个标签')
    return
  }
  if (!publishTags.value.includes(tagInput.value.trim())) {
    publishTags.value.push(tagInput.value.trim())
  }
  tagInput.value = ''
}

function removePublishTag(index) {
  publishTags.value.splice(index, 1)
}

function closePublishModal() {
  showPublishModal.value = false
  publishErrors.title = ''
  publishErrors.content = ''
  publishErrors.media = ''
}

function scrollToError() {
  const modal = modalContent.value
  if (!modal) return

  const errorEl = modal.querySelector('.has-error')
  if (errorEl) {
    errorEl.scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

function validatePublishForm() {
  publishErrors.title = ''
  publishErrors.content = ''
  publishErrors.media = ''

  let hasError = false

  if (!publishForm.title.trim()) {
    publishErrors.title = '请输入标题'
    hasError = true
  }

  if (!publishForm.content.trim()) {
    publishErrors.content = '请输入正文内容'
    hasError = true
  }

  if (uploadType.value === 'video') {
    if (uploadVideo.status !== 'done') {
      publishErrors.media = '请等待视频上传完成'
      hasError = true
    }
  }

  if (hasError) {
    setTimeout(() => scrollToError(), 50)
  }

  return !hasError
}

async function handlePublish() {
  if (!validatePublishForm()) {
    return
  }

  let fileUrl = ''
  let coverUrl = ''
  let contentType = 1

  if (uploadType.value === 'video') {
    fileUrl = uploadVideo.url
    contentType = 2
  } else {
    const uploadedUrls = uploadImages.value.filter(f => f.status === 'done').map(f => f.url)
    fileUrl = uploadedUrls.join(',')
    coverUrl = uploadedUrls[0] || ''
  }

  publishLoading.value = true

  try {
    const res = await api.post('/api/content/publish', {
      title: publishForm.title,
      content: publishForm.content,
      tags: publishTags.value.join(','),
      category: publishForm.category,
      contentType: contentType,
      fileUrl: fileUrl,
      coverUrl: coverUrl
    })

    if (res.data.code === 200) {
      showToast('发布成功')
      showPublishModal.value = false
      publishForm.title = ''
      publishForm.content = ''
      publishForm.category = activeCategory.value || 'recommend'
      publishTags.value = []
      uploadImages.value = []
      uploadVideo.url = ''
      uploadVideo.status = ''
      uploadType.value = 'image'
      publishErrors.title = ''
      publishErrors.content = ''
      publishErrors.media = ''
      if (activeMainTab.value === 'discover') {
        loadContents(true)
      }
    } else {
      showToast(res.data.message)
    }
  } catch (e) {
    showToast('发布失败')
  } finally {
    publishLoading.value = false
  }
}

async function toggleLike() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    return
  }

  try {
    const res = await api.post('/api/interaction/like', { contentId: currentContent.value.contentId })
    if (res.data.code === 200) {
      currentContent.value.isLiked = res.data.data.isLiked
      currentContent.value.likeCount = res.data.data.likeCount
    }
  } catch (e) {
    console.error(e)
  }
}

async function toggleCollect() {
  if (!userStore.isLoggedIn) {
    showLoginRequiredToast()
    return
  }

  try {
    const res = await api.post('/api/interaction/collect', { contentId: currentContent.value.contentId })
    if (res.data.code === 200) {
      currentContent.value.isCollected = res.data.data.isCollected
      currentContent.value.collectCount = res.data.data.collectCount
    }
  } catch (e) {
    console.error(e)
  }
}

function getFirstImage(urls) {
  if (!urls) return ''
  const arr = urls.split(',')
  return arr[0] || ''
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

function getCoverStyle(item, index) {
  const heights = [180, 220, 260, 200, 240, 280]
  const heightIndex = (item.contentId || index) % heights.length
  return {
    height: `${heights[heightIndex]}px`
  }
}

onMounted(() => {
  loadContents(true)

  document.addEventListener('click', (e) => {
    if (!e.target.closest('.more-wrapper')) {
      showContentMenu.value = false
    }
  })
})
</script>

<style scoped>
.home-page {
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
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.header-content {
  max-width: 1600px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 20px;
}

.search-box {
  flex: 1;
  max-width: 480px;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 24px;
  padding: 10px 20px;
  transition: all 0.2s;
}

.search-box:focus-within {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(255, 36, 66, 0.2);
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

.search-btn {
  background: linear-gradient(135deg, var(--theme-primary), var(--theme-accent));
  border: none;
  border-radius: 20px;
  padding: 6px 16px;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 8px;
  transition: all 0.2s;
}

.search-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(255, 36, 66, 0.4);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.header-actions .van-button {
  display: flex;
  align-items: center;
  gap: 4px;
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
  overflow-y: auto;
  height: calc(100vh - 64px);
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

.content-grid {
  display: block;
  column-count: 6;
  column-gap: 12px;
  width: 100%;
}

.content-item {
  break-inside: avoid;
  page-break-inside: avoid;
  -webkit-column-break-inside: avoid;
  margin-bottom: 12px;
}

.content-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.content-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.cover-wrapper {
  position: relative;
  width: 100%;
  overflow: hidden;
}

.content-cover {
  width: 100%;
  height: auto;
  display: block;
  object-fit: cover;
}

.content-art-cover {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.art-text {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
  letter-spacing: 2px;
  padding: 12px;
  border-radius: 12px;
}

.video-badge {
  position: absolute;
  bottom: 6px;
  right: 6px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
}

.content-info {
  padding: 10px;
}

.content-title {
  font-size: 13px;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 8px;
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
  gap: 6px;
}

.author-avatar {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.2s;
}

.author-avatar:hover {
  transform: scale(1.1);
}

.author-name {
  font-size: 11px;
  color: #666;
  cursor: pointer;
  max-width: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.author-name:hover {
  color: var(--theme-primary);
}

.content-stats {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: #999;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.no-more {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.publish-modal,
.detail-modal {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header .header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.modal-header .more-wrapper {
  position: relative;
}

.modal-header .more-btn {
  cursor: pointer;
  color: #666;
}

.modal-header .more-btn:hover {
  color: #333;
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

.modal-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.modal-content {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 16px;
}

.form-group.has-error .form-input,
.form-group.has-error .form-textarea {
  border-color: #ff4d4f;
}

.required {
  color: #ff4d4f;
}

.error-tip {
  color: #ff4d4f;
  font-size: 12px;
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.error-tip::before {
  content: '⚠';
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: var(--theme-primary);
}

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  resize: vertical;
  min-height: 100px;
  box-sizing: border-box;
}

.form-textarea:focus {
  border-color: var(--theme-primary);
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: var(--theme-soft);
  color: var(--theme-primary);
  border-radius: 12px;
  font-size: 12px;
}

.tag-input {
  flex: 1;
  min-width: 80px;
  border: none;
  outline: none;
  font-size: 14px;
}

.upload-area {
  width: 100%;
}

.upload-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.upload-item {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
}

.upload-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-delete {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  background: rgba(0,0,0,0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  font-size: 12px;
}

.upload-add {
  width: 80px;
  height: 80px;
  border: 2px dashed #e0e0e0;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  color: #999;
}

.upload-add:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

.upload-add span {
  font-size: 12px;
}

.upload-type-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.2s;
}

.tab-item:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

.tab-item.active {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}

.upload-video-area {
  width: 100%;
}

.video-preview {
  position: relative;
  width: 100%;
  max-width: 320px;
  border-radius: 8px;
  overflow: hidden;
}

.preview-video {
  width: 100%;
  display: block;
  border-radius: 8px;
}

.video-upload {
  width: 100%;
  height: 120px;
  flex-direction: column;
  gap: 8px;
}

.upload-tip {
  font-size: 11px;
  color: #bbb;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
}

.detail-modal {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.detail-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.detail-left {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  padding: 20px;
}

.detail-left .detail-media {
  width: 100%;
  max-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-left .detail-art-cover {
  width: 100%;
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.detail-image {
  max-width: 100%;
  max-height: 60vh;
  border-radius: 12px;
  object-fit: contain;
}

.detail-video {
  max-width: 100%;
  max-height: 60vh;
  border-radius: 12px;
}

.art-text-large {
  font-size: 64px;
  font-weight: 700;
  color: #fff;
  text-shadow: 3px 3px 6px rgba(0,0,0,0.3);
}

.detail-right {
  width: 50%;
  display: flex;
  flex-direction: column;
  border-left: 1px solid #f0f0f0;
}

.detail-info {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 12px 0;
}

.detail-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.detail-nickname {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.detail-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 12px 0;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.detail-tag {
  padding: 4px 12px;
  background: #f5f5f5;
  color: #666;
  border-radius: 12px;
  font-size: 12px;
}

.detail-stats {
  display: flex;
  gap: 12px;
}

.stat-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: #f5f5f5;
  border-radius: 16px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.2s;
}

.stat-btn:hover {
  background: var(--theme-soft);
  color: var(--theme-primary);
}

.stat-btn.active {
  background: var(--theme-primary);
  color: #fff;
}

.comments-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.comments-header {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.comments-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.comments-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
}

.comments-loading {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.no-comments {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: #999;
}

.no-comments p {
  margin-top: 12px;
  font-size: 14px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
  min-width: 0;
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

.comment-nickname {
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
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  word-break: break-word;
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
  padding: 6px 12px;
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

.comment-input-box {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
  background: #fff;
}

.comment-input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.comment-input:focus {
  border-color: var(--theme-primary);
}

.comment-input::placeholder {
  color: #999;
}

.float-publish-btn {
  position: fixed;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--theme-primary), var(--theme-accent));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(255, 36, 66, 0.4);
  z-index: 999;
  transition: transform 0.2s, box-shadow 0.2s;
  user-select: none;
}

.float-publish-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(255, 36, 66, 0.5);
}

.float-publish-btn:active {
  transform: scale(0.95);
}

@media (max-width: 1400px) {
  .content-grid {
    column-count: 5;
  }
}

@media (max-width: 1200px) {
  .content-grid {
    column-count: 4;
  }
}

@media (max-width: 900px) {
  .content-grid {
    column-count: 3;
  }

  .sidebar {
    width: 150px;
  }

  .content-area {
    margin-left: 150px;
  }

  .detail-body {
    flex-direction: column;
  }

  .detail-left,
  .detail-right {
    width: 100%;
  }

  .detail-left {
    max-height: 40vh;
  }

  .detail-image,
  .detail-video {
    max-height: 35vh;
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
    height: calc(100vh - 166px);
  }

  .content-grid {
    column-count: 2;
  }

  .header-content {
    padding: 0 16px;
    gap: 16px;
  }

  .search-box {
    max-width: none;
  }

  .user-name {
    display: none;
  }

  .discover-category-bar {
    padding-bottom: 10px;
    margin-bottom: 4px;
  }
}
</style>