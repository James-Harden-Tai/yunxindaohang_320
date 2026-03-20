<template>
  <div class="user-page">
    <van-nav-bar left-arrow @click-left="$router.back()" fixed placeholder>
      <template #title>
        <div class="nav-brand" @click="router.push('/')">
          <img :src="logoImage" class="nav-logo" alt="孕心导航" />
          <span>孕心导航</span>
        </div>
      </template>
    </van-nav-bar>
    
    <div class="user-container" v-if="user">
      <div class="user-card">
        <img :src="user.avatar || defaultAvatar" class="user-avatar" @error="handleAvatarError" />
        <div class="user-info">
          <div class="user-nickname">{{ user.nickname }}</div>
          <div class="user-intro">{{ user.intro || '这个人很懒，什么都没写~' }}</div>
        </div>
        <van-button 
          v-if="!isCurrentUser"
          :type="isFollowing ? 'default' : 'primary'" 
          size="small"
          @click="toggleFollow"
        >
          {{ isFollowing ? '已关注' : '关注' }}
        </van-button>
      </div>
      
      <div class="stats-row">
        <div class="stat-item">
          <div class="stat-num">{{ followingCount }}</div>
          <div class="stat-label">关注</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ followerCount }}</div>
          <div class="stat-label">粉丝</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ likeCount }}</div>
          <div class="stat-label">获赞</div>
        </div>
      </div>
      
      <div class="content-section">
        <div class="section-title">TA的发布</div>
        
        <div class="content-grid" v-if="contents.length > 0">
          <div 
            class="grid-item" 
            v-for="item in contents" 
            :key="item.contentId"
            @click="goToDetail(item.contentId)"
          >
            <img :src="item.coverUrl || getFirstImage(item.fileUrl)" class="grid-cover" />
            <div class="grid-title">{{ item.title }}</div>
          </div>
        </div>
        
        <van-empty v-else description="暂无发布内容" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { showLoginRequiredToast } from '../utils/auth'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const user = ref(null)
const contents = ref([])
const isFollowing = ref(false)
const followingCount = ref(0)
const followerCount = ref(0)
const likeCount = ref(0)

const isCurrentUser = computed(() => {
  return userStore.userInfo && user.value && userStore.userInfo.userId === user.value.userId
})

async function loadUser() {
  try {
    const res = await api.get(`/api/user/info/${route.params.id}`)
    if (res.data.code === 200) {
      user.value = res.data.data.user
    }
  } catch (e) {
    console.error(e)
  }
}

async function loadUserContents() {
  try {
    const res = await api.get(`/api/content/${route.params.id}`)
    if (res.data.code === 200) {
      contents.value = [res.data.data]
    }
  } catch (e) {
    console.error(e)
  }
}

async function loadFollowData() {
  try {
    const [followingRes, followersRes] = await Promise.all([
      api.get(`/api/interaction/following/${route.params.id}`),
      api.get(`/api/interaction/followers/${route.params.id}`)
    ])
    
    if (followingRes.data.code === 200) followingCount.value = followingRes.data.data.length
    if (followersRes.data.code === 200) {
      followerCount.value = followersRes.data.data.length
      if (userStore.isLoggedIn) {
        isFollowing.value = followersRes.data.data.some(u => u.userId === userStore.userInfo?.userId)
      }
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
    const res = await api.post('/api/interaction/follow', { followedId: user.value.userId })
    if (res.data.code === 200) {
      isFollowing.value = res.data.data.isFollowing
      followerCount.value += isFollowing.value ? 1 : -1
      showToast(isFollowing.value ? '关注成功' : '已取消关注')
    }
  } catch (e) {
    console.error(e)
  }
}

function goToDetail(id) {
  router.push(`/content/${id}`)
}

function getFirstImage(urls) {
  if (!urls) return ''
  return urls.split(',')[0] || ''
}

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

watch(() => route.params.id, () => {
  loadUser()
  loadUserContents()
  loadFollowData()
})

onMounted(() => {
  loadUser()
  loadUserContents()
  loadFollowData()
})
</script>

<style scoped>
.user-page {
  min-height: 100vh;
  background: #f5f5f5;
}

:deep(.van-nav-bar__title) {
  max-width: 70%;
}

.nav-brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--theme-primary);
  font-weight: 700;
  cursor: pointer;
}

.nav-logo {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  object-fit: cover;
}

.user-container {
  padding-top: 46px;
}

.content-section {
  background: #fff;
  margin-top: 10px;
  padding: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 12px;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2px;
}

.grid-item {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
}

.grid-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.grid-title {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 4px;
  font-size: 10px;
  color: #fff;
  background: linear-gradient(transparent, rgba(0,0,0,0.5));
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
