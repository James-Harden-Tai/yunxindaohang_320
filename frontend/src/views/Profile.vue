<template>
  <div class="profile-page">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <img :src="logoImage" class="logo-img" alt="孕心导航" />
          <span class="logo-text">孕心导航</span>
        </div>
        
        <div class="header-title">个人主页</div>
        
        <div class="header-actions">
          <van-button plain size="small" @click="router.push('/')">
            <van-icon name="home-o" />
            返回首页
          </van-button>
          <van-button type="danger" size="small" @click="router.push('/edit-profile')">
            <van-icon name="edit" />
            编辑资料
          </van-button>
        </div>
      </div>
    </header>
    
    <div class="main-content" v-if="user">
      <div class="profile-container">
        <div class="profile-header">
          <div class="cover-image" :style="getCoverStyle()"></div>
          <div class="profile-info-section">
            <div class="avatar-wrapper">
              <img :src="user.avatar || defaultAvatar" class="profile-avatar" @error="handleAvatarError" />
            </div>
            <div class="profile-details">
              <h1 class="profile-nickname">{{ user.nickname }}</h1>
              <p class="profile-intro">{{ user.intro || '这个人很懒，什么都没写~' }}</p>
              <div class="profile-stats">
                <div class="stat-item" @click="showFollowingList">
                  <span class="stat-num">{{ followingCount }}</span>
                  <span class="stat-label">关注</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item" @click="showFollowersList">
                  <span class="stat-num">{{ followerCount }}</span>
                  <span class="stat-label">粉丝</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-item">
                  <span class="stat-num">{{ likeCount }}</span>
                  <span class="stat-label">获赞</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="content-section">
          <div class="section-tabs">
            <div 
              :class="['tab-item', { active: activeTab === 0 }]"
              @click="activeTab = 0"
            >
              <van-icon name="photo-o" />
              我的发布
              <span class="tab-count">{{ myContents.length }}</span>
            </div>
            <div 
              :class="['tab-item', { active: activeTab === 1 }]"
              @click="activeTab = 1"
            >
              <van-icon name="star-o" />
              我的收藏
              <span class="tab-count">{{ collectedContents.length }}</span>
            </div>
            <div 
              :class="['tab-item', { active: activeTab === 2 }]"
              @click="activeTab = 2"
            >
              <van-icon name="like-o" />
              我的点赞
              <span class="tab-count">{{ likedContents.length }}</span>
            </div>
          </div>
          
          <div class="tab-content">
            <div v-show="activeTab === 0">
              <div class="content-grid" v-if="myContents.length > 0">
                <div 
                  class="content-item" 
                  v-for="item in myContents" 
                  :key="item.contentId"
                >
                  <div class="item-cover" @click="goToDetail(item.contentId)">
                    <img v-if="item.coverUrl || item.fileUrl" :src="item.coverUrl || getFirstImage(item.fileUrl)" @error="handleImageError" />
                    <div v-else class="item-art-cover" :style="getArtStyle(item)">
                      <span>{{ getArtText(item.title) }}</span>
                    </div>
                    <div class="item-overlay">
                      <div class="item-stats">
                        <span><van-icon name="like-o" /> {{ item.likeCount || 0 }}</span>
                        <span><van-icon name="star-o" /> {{ item.collectCount || 0 }}</span>
                      </div>
                    </div>
                    <div class="item-actions">
                      <van-icon name="edit" class="action-btn" @click.stop="openEditModal(item)" />
                      <van-icon name="delete-o" class="action-btn delete-btn" @click.stop="confirmDelete(item)" />
                    </div>
                  </div>
                  <div class="item-title">{{ item.title }}</div>
                </div>
              </div>
              <van-empty v-else description="还没有发布内容">
                <van-button type="primary" size="small" @click="router.push('/publish')">发布笔记</van-button>
              </van-empty>
            </div>
            
            <div v-show="activeTab === 1">
              <div class="content-grid" v-if="collectedContents.length > 0">
                <div 
                  class="content-item" 
                  v-for="item in collectedContents" 
                  :key="item.contentId"
                  @click="goToDetail(item.contentId)"
                >
                  <div class="item-cover">
                    <img v-if="item.coverUrl || item.fileUrl" :src="item.coverUrl || getFirstImage(item.fileUrl)" @error="handleImageError" />
                    <div v-else class="item-art-cover" :style="getArtStyle(item)">
                      <span>{{ getArtText(item.title) }}</span>
                    </div>
                    <div class="item-overlay">
                      <div class="item-stats">
                        <span><van-icon name="like-o" /> {{ item.likeCount || 0 }}</span>
                        <span><van-icon name="star-o" /> {{ item.collectCount || 0 }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="item-title">{{ item.title }}</div>
                </div>
              </div>
              <van-empty v-else description="还没有收藏内容" />
            </div>
            
            <div v-show="activeTab === 2">
              <div class="content-grid" v-if="likedContents.length > 0">
                <div 
                  class="content-item" 
                  v-for="item in likedContents" 
                  :key="item.contentId"
                  @click="goToDetail(item.contentId)"
                >
                  <div class="item-cover">
                    <img v-if="item.coverUrl || item.fileUrl" :src="item.coverUrl || getFirstImage(item.fileUrl)" @error="handleImageError" />
                    <div v-else class="item-art-cover" :style="getArtStyle(item)">
                      <span>{{ getArtText(item.title) }}</span>
                    </div>
                    <div class="item-overlay">
                      <div class="item-stats">
                        <span><van-icon name="like-o" /> {{ item.likeCount || 0 }}</span>
                        <span><van-icon name="star-o" /> {{ item.collectCount || 0 }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="item-title">{{ item.title }}</div>
                </div>
              </div>
              <van-empty v-else description="还没有点赞内容" />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="login-prompt">
      <div class="login-card">
        <van-icon name="user-circle-o" size="80" color="#ddd" />
        <h2>登录后查看个人主页</h2>
        <p>登录后可以查看您的发布、收藏和点赞内容</p>
        <van-button type="primary" size="large" @click="router.push('/login')">去登录</van-button>
      </div>
    </div>
    
    <van-popup v-model:show="showFollowPopup" position="right" :style="{ width: '400px', height: '100%' }">
      <div class="follow-popup">
        <div class="popup-header">
          <span class="popup-title">{{ followPopupTitle }}</span>
          <van-icon name="cross" size="20" @click="showFollowPopup = false" />
        </div>
        <div class="popup-content">
          <div v-if="followList.length > 0" class="follow-list">
            <div 
              v-for="item in followList" 
              :key="item.userId"
              class="follow-item"
              @click="goToUser(item.userId)"
            >
              <img :src="item.avatar || defaultAvatar" class="follow-avatar" @error="handleAvatarError" />
              <div class="follow-info">
                <div class="follow-name">{{ item.nickname }}</div>
                <div class="follow-intro">{{ item.intro || '这个人很懒，什么都没写~' }}</div>
              </div>
            </div>
          </div>
          <van-empty v-else :description="followPopupTitle + '为空'" />
        </div>
      </div>
    </van-popup>
    
    <van-popup v-model:show="showEditModal" position="center" :style="{ width: '500px', maxHeight: '90vh', borderRadius: '16px' }">
      <div class="edit-modal">
        <div class="modal-header">
          <span class="modal-title">编辑笔记</span>
          <van-icon name="cross" size="20" @click="showEditModal = false" />
        </div>
        <div class="modal-content" ref="editModalContent">
          <div class="form-group">
            <label class="form-label">标题</label>
            <input v-model="editForm.title" class="form-input" placeholder="请输入标题" maxlength="30" />
          </div>
          <div class="form-group">
            <label class="form-label">正文</label>
            <textarea v-model="editForm.content" class="form-textarea" placeholder="分享你的想法..." maxlength="500" rows="4"></textarea>
          </div>
          <div class="form-group">
            <label class="form-label">标签</label>
            <div class="tags-input">
              <span v-for="(tag, index) in editTags" :key="index" class="tag-item">
                #{{ tag }}
                <van-icon name="cross" @click="removeEditTag(index)" />
              </span>
              <input v-model="tagInput" class="tag-input" placeholder="添加标签" @keyup.enter="addEditTag" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">分类</label>
            <div class="edit-category-selector">
              <span
                v-for="item in categories"
                :key="`edit-${item.id}`"
                :class="['edit-category-chip', { active: editForm.category === item.id }]"
                @click="editForm.category = item.id"
              >
                {{ item.name }}
              </span>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">媒体内容</label>
            <div class="upload-type-tabs">
              <span :class="['tab-item', { active: editUploadType === 'image' }]" @click="switchEditUploadType('image')">
                <van-icon name="photo-o" /> 图片
              </span>
              <span :class="['tab-item', { active: editUploadType === 'video' }]" @click="switchEditUploadType('video')">
                <van-icon name="video-o" /> 视频
              </span>
            </div>
            <div class="upload-area">
              <div v-if="editUploadType === 'image'" class="upload-list">
                <div v-for="(img, index) in editImages" :key="index" class="upload-item">
                  <img :src="img.url" />
                  <div class="upload-delete" @click="removeEditImage(index)">
                    <van-icon name="delete" />
                  </div>
                </div>
                <div v-if="editImages.length < 9" class="upload-add" @click="triggerEditUpload">
                  <van-icon name="plus" size="24" />
                  <span>添加图片</span>
                  <input ref="editFileInput" type="file" accept="image/*" multiple style="display: none" @change="handleEditFileSelect" />
                </div>
              </div>
              <div v-else class="upload-video-area">
                <div v-if="editVideo.url" class="video-preview">
                  <video :src="editVideo.url" controls class="preview-video"></video>
                  <div class="upload-delete" @click="removeEditVideo">
                    <van-icon name="delete" />
                  </div>
                </div>
                <div v-else class="upload-add video-upload" @click="triggerEditVideoUpload">
                  <van-icon name="video-o" size="32" />
                  <span>上传视频</span>
                  <span class="upload-tip">支持MP4格式，最大50MB</span>
                  <input ref="editVideoInput" type="file" accept="video/*" style="display: none" @change="handleEditVideoSelect" />
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <van-button plain @click="showEditModal = false">取消</van-button>
          <van-button type="danger" :loading="editLoading" @click="handleUpdate">保存</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const userStore = useUserStore()
const user = ref(null)
const activeTab = ref(0)
const myContents = ref([])
const collectedContents = ref([])
const likedContents = ref([])
const followingCount = ref(0)
const followerCount = ref(0)
const likeCount = ref(0)
const showFollowPopup = ref(false)
const followList = ref([])
const followType = ref('following')

const showEditModal = ref(false)
const editLoading = ref(false)
const tagInput = ref('')
const editTags = ref([])
const editForm = reactive({
  contentId: null,
  title: '',
  content: '',
  category: 'recommend',
  fileUrl: '',
  coverUrl: '',
  contentType: 1
})

const categories = [
  { id: 'recommend', name: '推荐' },
  { id: 'fashion', name: '穿搭' },
  { id: 'food', name: '美食' },
  { id: 'beauty', name: '彩妆' },
  { id: 'movie', name: '影视' },
  { id: 'work', name: '职场' },
  { id: 'emotion', name: '情感' },
  { id: 'home', name: '家居' },
  { id: 'game', name: '游戏' },
  { id: 'travel', name: '旅行' },
  { id: 'fitness', name: '健身' }
]
const editUploadType = ref('image')
const editImages = ref([])
const editVideo = reactive({ url: '', status: '' })
const editFileInput = ref(null)
const editVideoInput = ref(null)
const editModalContent = ref(null)

const followPopupTitle = computed(() => followType.value === 'following' ? '我的关注' : '我的粉丝')

const artColors = [
  ['var(--theme-primary)', 'var(--theme-accent)'],
  ['#ff6b35', '#ffb347'],
  ['#7c4dff', '#b388ff'],
  ['#00bcd4', '#4dd0e1'],
  ['#4caf50', '#81c784'],
  ['#ff4081', '#ff80ab'],
  ['#3f51b5', '#7986cb'],
  ['#ff9800', '#ffb74d']
]

async function loadUserData() {
  if (!userStore.isLoggedIn) return
  
  user.value = userStore.userInfo
  
  try {
    const [myRes, collectedRes, likedRes, followingRes, followersRes] = await Promise.all([
      api.get('/api/content/my'),
      api.get('/api/interaction/collected'),
      api.get('/api/interaction/liked'),
      api.get(`/api/interaction/following/${user.value.userId}`),
      api.get(`/api/interaction/followers/${user.value.userId}`)
    ])
    
    if (myRes.data.code === 200) {
      myContents.value = myRes.data.data
      likeCount.value = myRes.data.data.reduce((sum, c) => sum + (c.likeCount || 0), 0)
    }
    if (collectedRes.data.code === 200) collectedContents.value = collectedRes.data.data
    if (likedRes.data.code === 200) likedContents.value = likedRes.data.data
    if (followingRes.data.code === 200) followingCount.value = followingRes.data.data.length
    if (followersRes.data.code === 200) followerCount.value = followersRes.data.data.length
  } catch (e) {
    console.error(e)
  }
}

async function showFollowingList() {
  followType.value = 'following'
  try {
    const res = await api.get(`/api/interaction/following/${user.value.userId}`)
    if (res.data.code === 200) {
      followList.value = res.data.data
      showFollowPopup.value = true
    }
  } catch (e) {
    console.error(e)
  }
}

async function showFollowersList() {
  followType.value = 'followers'
  try {
    const res = await api.get(`/api/interaction/followers/${user.value.userId}`)
    if (res.data.code === 200) {
      followList.value = res.data.data
      showFollowPopup.value = true
    }
  } catch (e) {
    console.error(e)
  }
}

function goToDetail(id) {
  router.push(`/content/${id}`)
}

function goToUser(id) {
  showFollowPopup.value = false
  router.push(`/user/${id}`)
}

function getFirstImage(urls) {
  if (!urls) return ''
  return urls.split(',')[0] || ''
}

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

function handleImageError(e) {
  e.target.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect fill="%23f5f5f5" width="100" height="100"/%3E%3C/svg%3E'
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

function getCoverStyle() {
  if (user.value?.backgroundImage) {
    return {
      backgroundImage: `url(${user.value.backgroundImage})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center center',
      backgroundRepeat: 'no-repeat'
    }
  }
  return {
    background: 'linear-gradient(135deg, var(--theme-primary), var(--theme-accent))'
  }
}

function openEditModal(item) {
  editForm.contentId = item.contentId
  editForm.title = item.title
  editForm.content = item.content || ''
  editForm.category = item.category || 'recommend'
  editForm.fileUrl = item.fileUrl || ''
  editForm.coverUrl = item.coverUrl || ''
  editForm.contentType = item.contentType || 1
  editTags.value = item.tags ? item.tags.split(',').filter(t => t) : []
  
  if (item.contentType === 2 && item.fileUrl) {
    editUploadType.value = 'video'
    editVideo.url = item.fileUrl
    editVideo.status = 'done'
    editImages.value = []
  } else if (item.fileUrl) {
    editUploadType.value = 'image'
    const urls = item.fileUrl.split(',').filter(u => u)
    editImages.value = urls.map(url => ({ url, status: 'done' }))
    editVideo.url = ''
    editVideo.status = ''
  } else {
    editUploadType.value = 'image'
    editImages.value = []
    editVideo.url = ''
    editVideo.status = ''
  }
  
  showEditModal.value = true
}

function switchEditUploadType(type) {
  editUploadType.value = type
}

function triggerEditUpload() {
  editFileInput.value?.click()
}

async function handleEditFileSelect(e) {
  const files = e.target.files
  if (!files || files.length === 0) return
  
  for (const file of files) {
    if (editImages.value.length >= 9) break
    
    const preview = URL.createObjectURL(file)
    const imgItem = { url: preview, status: 'uploading', file }
    editImages.value.push(imgItem)
    
    const formData = new FormData()
    formData.append('file', file)
    
    try {
      const res = await api.post('/api/upload/image', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      
      if (res.data.code === 200) {
        imgItem.url = res.data.data.url
        imgItem.status = 'done'
      } else {
        imgItem.status = 'failed'
        showToast(res.data.message || '上传失败')
      }
    } catch (e) {
      imgItem.status = 'failed'
      showToast('上传失败')
    }
  }
  
  e.target.value = ''
}

function removeEditImage(index) {
  editImages.value.splice(index, 1)
}

function triggerEditVideoUpload() {
  editVideoInput.value?.click()
}

async function handleEditVideoSelect(e) {
  const file = e.target.files?.[0]
  if (!file) return
  
  editVideo.status = 'uploading'
  editVideo.url = URL.createObjectURL(file)
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const res = await api.post('/api/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    
    if (res.data.code === 200) {
      editVideo.status = 'done'
      editVideo.url = res.data.data.url
    } else {
      editVideo.status = 'failed'
      showToast(res.data.message || '上传失败')
    }
  } catch (e) {
    editVideo.status = 'failed'
    showToast('上传失败')
  }
  
  e.target.value = ''
}

function removeEditVideo() {
  editVideo.url = ''
  editVideo.status = ''
}

function addEditTag() {
  if (!tagInput.value.trim()) return
  if (editTags.value.length >= 5) {
    showToast('最多5个标签')
    return
  }
  if (!editTags.value.includes(tagInput.value.trim())) {
    editTags.value.push(tagInput.value.trim())
  }
  tagInput.value = ''
}

function removeEditTag(index) {
  editTags.value.splice(index, 1)
}

async function handleUpdate() {
  console.log('handleUpdate called')
  console.log('editForm:', editForm)
  console.log('editUploadType:', editUploadType.value)
  console.log('editImages:', editImages.value)
  console.log('editVideo:', editVideo)
  
  if (!editForm.title.trim()) {
    showToast('请输入标题')
    return
  }
  
  let fileUrl = ''
  let coverUrl = ''
  let contentType = 1
  
  if (editUploadType.value === 'video') {
    if (editVideo.status === 'uploading') {
      showToast('请等待视频上传完成')
      return
    }
    fileUrl = editVideo.url
    contentType = 2
  } else {
    const uploadedUrls = editImages.value.filter(f => f.status === 'done').map(f => f.url)
    fileUrl = uploadedUrls.join(',')
    coverUrl = uploadedUrls[0] || ''
  }
  
  console.log('Sending update request:', {
    title: editForm.title,
    content: editForm.content,
    category: editForm.category,
    tags: editTags.value.join(','),
    fileUrl,
    coverUrl,
    contentType
  })
  
  editLoading.value = true
  
  try {
    const res = await api.put(`/api/content/update/${editForm.contentId}`, {
      title: editForm.title,
      content: editForm.content,
      category: editForm.category,
      tags: editTags.value.join(','),
      fileUrl: fileUrl,
      coverUrl: coverUrl,
      contentType: contentType
    })
    
    console.log('Update response:', res.data)
    
    if (res.data.code === 200) {
      showToast('修改成功')
      showEditModal.value = false
      loadUserData()
    } else {
      showToast(res.data.message)
    }
  } catch (e) {
    console.error('Update error:', e)
    showToast('修改失败')
  } finally {
    editLoading.value = false
  }
}

async function confirmDelete(item) {
  try {
    await showConfirmDialog({
      title: '删除确认',
      message: `确定要删除"${item.title}"吗？`
    })
    await deleteContent(item.contentId)
  } catch (e) {
    console.log('cancel')
  }
}

async function deleteContent(contentId) {
  try {
    const res = await api.delete(`/api/content/delete/${contentId}`)
    if (res.data.code === 200) {
      showToast('删除成功')
      loadUserData()
    } else {
      showToast(res.data.message)
    }
  } catch (e) {
    showToast('删除失败')
  }
}

watch(() => userStore.isLoggedIn, () => {
  loadUserData()
})

onMounted(() => {
  loadUserData()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.edit-category-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.edit-category-chip {
  display: inline-flex;
  align-items: center;
  height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  background: #f7f7f7;
  color: #666;
  font-size: 13px;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.edit-category-chip.active {
  color: var(--theme-primary);
  background: var(--theme-soft);
  border-color: var(--theme-border);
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
  max-width: 1200px;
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
  gap: 12px;
}

.header-actions .van-button {
  display: flex;
  align-items: center;
  gap: 4px;
}

.main-content {
  padding-top: 64px;
  min-height: 100vh;
}

.profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

.profile-header {
  background: #fff;
  margin-bottom: 16px;
}

.cover-image {
  height: 200px;
  background: linear-gradient(135deg, var(--theme-primary), var(--theme-accent));
}

.profile-info-section {
  display: flex;
  padding: 0 40px 30px;
  margin-top: -60px;
}

.avatar-wrapper {
  flex-shrink: 0;
  margin-right: 30px;
}

.profile-avatar {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  border: 6px solid #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  object-fit: cover;
}

.profile-details {
  flex: 1;
  padding-top: 80px;
}

.profile-nickname {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.profile-intro {
  font-size: 15px;
  color: #666;
  margin-bottom: 20px;
  line-height: 1.6;
}

.profile-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: background 0.2s;
}

.stat-item:hover {
  background: #f5f5f5;
}

.stat-num {
  font-size: 22px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: #e0e0e0;
}

.content-section {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.section-tabs {
  display: flex;
  border-bottom: 1px solid #f0f0f0;
  padding: 0 20px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 24px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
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

.tab-count {
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  color: #999;
}

.tab-item.active .tab-count {
  background: var(--theme-soft);
  color: var(--theme-primary);
}

.tab-content {
  padding: 20px;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.content-item {
  cursor: pointer;
  transition: transform 0.2s;
}

.content-item:hover {
  transform: translateY(-4px);
}

.item-cover {
  position: relative;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
}

.item-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-art-cover {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.item-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 10px;
  background: linear-gradient(transparent, rgba(0,0,0,0.5));
  opacity: 0;
  transition: opacity 0.2s;
}

.content-item:hover .item-overlay {
  opacity: 1;
}

.item-stats {
  display: flex;
  gap: 12px;
  color: #fff;
  font-size: 12px;
}

.item-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.2s;
}

.content-item:hover .item-actions {
  opacity: 1;
}

.action-btn {
  width: 28px;
  height: 28px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #fff;
  color: var(--theme-primary);
}

.delete-btn:hover {
  color: #ff4d4f;
}

.item-title {
  padding: 10px 0;
  font-size: 14px;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.login-prompt {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.login-card {
  background: #fff;
  border-radius: 16px;
  padding: 60px 80px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.login-card h2 {
  font-size: 22px;
  color: #333;
  margin: 20px 0 10px;
}

.login-card p {
  font-size: 14px;
  color: #999;
  margin-bottom: 30px;
}

.follow-popup {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.popup-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.popup-content {
  flex: 1;
  overflow-y: auto;
}

.follow-list {
  padding: 12px 0;
}

.follow-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  cursor: pointer;
  transition: background 0.2s;
}

.follow-item:hover {
  background: #f5f5f5;
}

.follow-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.follow-info {
  flex: 1;
  min-width: 0;
}

.follow-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.follow-intro {
  font-size: 13px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.edit-modal {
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

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
}

.upload-type-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.upload-type-tabs .tab-item {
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

.upload-type-tabs .tab-item:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

.upload-type-tabs .tab-item.active {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}

.upload-area {
  margin-top: 8px;
}

.upload-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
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
  background: rgba(0, 0, 0, 0.5);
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
  border: 1px dashed #ddd;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #999;
  transition: all 0.2s;
}

.upload-add:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

.upload-add span {
  font-size: 12px;
  margin-top: 4px;
}

.upload-video-area {
  width: 100%;
}

.video-preview {
  position: relative;
  width: 100%;
  max-width: 240px;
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
  height: 100px;
  flex-direction: column;
  gap: 8px;
}

.upload-tip {
  font-size: 11px;
  color: #bbb;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 900px) {
  .content-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .profile-info-section {
    padding: 0 20px 20px;
  }
  
  .profile-avatar {
    width: 100px;
    height: 100px;
  }
  
  .profile-details {
    padding-top: 50px;
  }
  
  .profile-nickname {
    font-size: 22px;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }
  
  .header-title {
    display: none;
  }
  
  .cover-image {
    height: 120px;
  }
  
  .profile-info-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
    margin-top: -50px;
  }
  
  .avatar-wrapper {
    margin-right: 0;
    margin-bottom: 16px;
  }
  
  .profile-details {
    padding-top: 0;
  }
  
  .profile-stats {
    justify-content: center;
  }
  
  .content-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  
  .tab-content {
    padding: 12px;
  }
  
  .login-card {
    padding: 40px 30px;
  }
}
</style>
