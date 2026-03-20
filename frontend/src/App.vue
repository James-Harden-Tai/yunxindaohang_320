<template>
  <div class="app-container" :class="{ 'is-mobile': isMobile }">
    <router-view />
    <van-tabbar v-if="showTabbar && isMobile" route active-color="var(--theme-primary)">
      <van-tabbar-item to="/" icon="home-o">发现</van-tabbar-item>
      <van-tabbar-item to="/search" icon="search">搜索</van-tabbar-item>
      <van-tabbar-item to="/publish" icon="plus">发布</van-tabbar-item>
      <van-tabbar-item to="/message" icon="chat-o">消息</van-tabbar-item>
      <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const windowWidth = ref(window.innerWidth)

const isMobile = computed(() => windowWidth.value < 768)

const showTabbar = computed(() => {
  const hiddenRoutes = ['/login', '/register', '/content/', '/edit-profile']
  return !hiddenRoutes.some(path => route.path.startsWith(path))
})

function handleResize() {
  windowWidth.value = window.innerWidth
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style>
.app-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.app-container.is-mobile {
  padding-bottom: 50px;
}
</style>
