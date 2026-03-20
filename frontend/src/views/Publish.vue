<template>
  <div class="publish-page">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <img :src="logoImage" class="logo-img" alt="孕心导航" />
          <span class="logo-text">孕心导航</span>
        </div>
        
        <div class="header-title">发布笔记</div>
        
        <div class="header-actions">
          <van-button plain size="small" @click="router.back()">取消</van-button>
          <van-button type="primary" size="small" @click="onSubmit" :loading="loading">发布</van-button>
        </div>
      </div>
    </header>
    
    <div class="main-content">
      <div class="publish-container">
        <div class="publish-card">
          <div class="card-header">
            <h2 class="card-title">创建笔记</h2>
            <p class="card-desc">分享你的生活点滴</p>
          </div>
          
          <div class="form-section">
            <div class="form-group">
              <label class="form-label">
                <span class="label-text">标题</span>
                <span class="label-required">*</span>
              </label>
              <input 
                v-model="form.title"
                class="form-input"
                placeholder="请输入标题（1-30字）"
                maxlength="30"
              />
              <span class="word-count">{{ form.title.length }}/30</span>
            </div>
            
            <div class="form-group">
              <label class="form-label">
                <span class="label-text">正文</span>
              </label>
              <textarea 
                v-model="form.content"
                class="form-textarea"
                placeholder="分享你的想法..."
                maxlength="500"
                rows="6"
              ></textarea>
              <span class="word-count">{{ form.content.length }}/500</span>
            </div>
            
            <div class="form-group">
              <label class="form-label">
                <span class="label-text">话题标签</span>
              </label>
              <div class="tags-container">
                <div class="tags-list">
                  <span 
                    v-for="(tag, index) in tags" 
                    :key="index" 
                    class="tag-item"
                  >
                    #{{ tag }}
                    <van-icon name="cross" class="tag-close" @click="removeTag(index)" />
                  </span>
                </div>
                <input 
                  v-model="tagInput"
                  class="tag-input"
                  placeholder="添加标签（回车确认）"
                  @keyup.enter="addTag"
                  maxlength="10"
                />
              </div>
              <p class="form-hint">最多添加5个标签，每个标签最多10个字</p>
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-text">分类</span>
                <span class="label-required">*</span>
              </label>
              <div class="category-selector">
                <span
                  v-for="item in categories"
                  :key="item.id"
                  :class="['category-chip', { active: form.category === item.id }]"
                  @click="form.category = item.id"
                >
                  {{ item.name }}
                </span>
              </div>
            </div>
            
            <div class="form-group">
              <label class="form-label">
                <span class="label-text">内容类型</span>
                <span class="label-required">*</span>
              </label>
              <div class="type-selector">
                <div 
                  :class="['type-item', { active: form.contentType === 1 }]"
                  @click="form.contentType = 1"
                >
                  <van-icon name="photo-o" size="24" />
                  <span>图文</span>
                </div>
                <div 
                  :class="['type-item', { active: form.contentType === 2 }]"
                  @click="form.contentType = 2"
                >
                  <van-icon name="video-o" size="24" />
                  <span>短视频</span>
                </div>
              </div>
            </div>
            
            <div class="form-group" v-if="form.contentType === 1">
              <label class="form-label">
                <span class="label-text">上传图片</span>
              </label>
              <div class="upload-area">
                <div class="upload-list">
                  <div 
                    v-for="(file, index) in imageList" 
                    :key="index"
                    class="upload-item"
                  >
                    <img :src="file.url || file.content" class="upload-preview" />
                    <div v-if="file.status === 'uploading'" class="upload-loading">
                      <van-loading size="20" />
                    </div>
                    <div class="upload-delete" @click="removeImage(index)">
                      <van-icon name="delete" />
                    </div>
                  </div>
                  <div 
                    v-if="imageList.length < 9"
                    class="upload-add"
                    @click="triggerImageUpload"
                  >
                    <van-icon name="plus" size="32" color="#ccc" />
                    <span>添加图片</span>
                    <input 
                      ref="imageInput"
                      type="file"
                      accept="image/*"
                      multiple
                      style="display: none"
                      @change="handleImageSelect"
                    />
                  </div>
                </div>
                <p class="form-hint">最多上传9张图片，支持JPG、PNG格式</p>
              </div>
            </div>
            
            <div class="form-group" v-if="form.contentType === 2">
              <label class="form-label">
                <span class="label-text">上传视频</span>
                <span class="label-required">*</span>
              </label>
              <div class="upload-area">
                <div class="upload-list">
                  <div 
                    v-if="videoFile"
                    class="upload-item video-item"
                  >
                    <video :src="videoFile.url" class="upload-preview"></video>
                    <div v-if="videoFile.status === 'uploading'" class="upload-loading">
                      <van-loading size="20" />
                    </div>
                    <div class="upload-delete" @click="removeVideo">
                      <van-icon name="delete" />
                    </div>
                  </div>
                  <div 
                    v-if="!videoFile"
                    class="upload-add video-add"
                    @click="triggerVideoUpload"
                  >
                    <van-icon name="video-o" size="32" color="#ccc" />
                    <span>添加视频</span>
                    <input 
                      ref="videoInput"
                      type="file"
                      accept="video/*"
                      style="display: none"
                      @change="handleVideoSelect"
                    />
                  </div>
                </div>
                <p class="form-hint">支持MP4格式，时长不超过5分钟</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../utils/api'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const loading = ref(false)
const tags = ref([])
const tagInput = ref('')
const imageList = ref([])
const videoFile = ref(null)
const imageInput = ref(null)
const videoInput = ref(null)

const form = reactive({
  title: '',
  content: '',
  tags: '',
  category: 'recommend',
  contentType: 1,
  fileUrl: '',
  coverUrl: ''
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

function addTag() {
  if (!tagInput.value.trim()) return
  if (tags.value.length >= 5) {
    showToast('最多添加5个标签')
    return
  }
  if (tags.value.includes(tagInput.value.trim())) {
    showToast('标签已存在')
    return
  }
  tags.value.push(tagInput.value.trim())
  tagInput.value = ''
}

function removeTag(index) {
  tags.value.splice(index, 1)
}

function triggerImageUpload() {
  imageInput.value?.click()
}

function triggerVideoUpload() {
  videoInput.value?.click()
}

async function handleImageSelect(e) {
  const files = Array.from(e.target.files || [])
  for (const file of files) {
    if (imageList.value.length >= 9) break
    await uploadImage(file)
  }
  e.target.value = ''
}

async function uploadImage(file) {
  const item = {
    file,
    url: URL.createObjectURL(file),
    status: 'uploading'
  }
  imageList.value.push(item)
  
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

function removeImage(index) {
  imageList.value.splice(index, 1)
}

async function handleVideoSelect(e) {
  const file = e.target.files?.[0]
  if (!file) return
  
  videoFile.value = {
    file,
    url: URL.createObjectURL(file),
    status: 'uploading'
  }
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const res = await api.post('/api/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    
    if (res.data.code === 200) {
      videoFile.value.status = 'done'
      videoFile.value.url = res.data.data.url
    } else {
      videoFile.value.status = 'failed'
      showToast('上传失败')
    }
  } catch (e) {
    videoFile.value.status = 'failed'
    showToast('上传失败')
  }
  
  e.target.value = ''
}

function removeVideo() {
  videoFile.value = null
}

async function onSubmit() {
  if (!form.title.trim()) {
    showToast('请输入标题')
    return
  }
  
  const uploadedImages = imageList.value.filter(f => f.status === 'done' && f.url)
  
  if (form.contentType === 2 && (!videoFile.value || videoFile.value.status !== 'done')) {
    showToast('请上传视频')
    return
  }
  
  loading.value = true
  
  try {
    const data = {
      title: form.title,
      content: form.content,
      tags: tags.value.join(','),
      category: form.category,
      contentType: form.contentType,
      fileUrl: form.contentType === 1 
        ? uploadedImages.map(f => f.url).join(',')
        : (videoFile.value ? videoFile.value.url : ''),
      coverUrl: form.contentType === 1 && uploadedImages.length > 0 
        ? uploadedImages[0].url 
        : ''
    }
    
    const res = await api.post('/api/content/publish', data)
    
    if (res.data.code === 200) {
      showToast('发布成功')
      router.push('/profile')
    } else {
      showToast(res.data.message)
    }
  } catch (e) {
    showToast('发布失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.publish-page {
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
  gap: 12px;
}

.main-content {
  padding-top: 64px;
  min-height: 100vh;
  display: flex;
  justify-content: center;
}

.publish-container {
  width: 100%;
  max-width: 800px;
  padding: 32px 24px;
}

.publish-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.card-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.card-desc {
  font-size: 14px;
  color: #999;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-group {
  position: relative;
}

.category-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.category-chip {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  background: #f7f7f7;
  color: #666;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.2s;
  font-size: 13px;
}

.category-chip.active {
  color: var(--theme-primary);
  background: var(--theme-soft);
  border-color: var(--theme-border);
}

.form-label {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}

.label-text {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.label-required {
  color: var(--theme-primary);
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 15px;
  color: #333;
  transition: all 0.2s;
  outline: none;
}

.form-input:focus {
  border-color: var(--theme-primary);
  box-shadow: 0 0 0 2px rgba(255, 36, 66, 0.1);
}

.form-input::placeholder {
  color: #999;
}

.form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 15px;
  color: #333;
  transition: all 0.2s;
  outline: none;
  resize: vertical;
  min-height: 120px;
  font-family: inherit;
}

.form-textarea:focus {
  border-color: var(--theme-primary);
  box-shadow: 0 0 0 2px rgba(255, 36, 66, 0.1);
}

.form-textarea::placeholder {
  color: #999;
}

.word-count {
  position: absolute;
  right: 12px;
  bottom: 12px;
  font-size: 12px;
  color: #999;
}

.form-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.tags-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: var(--theme-soft);
  color: var(--theme-primary);
  border-radius: 16px;
  font-size: 14px;
}

.tag-close {
  cursor: pointer;
  font-size: 12px;
}

.tag-input {
  padding: 10px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
}

.tag-input:focus {
  border-color: var(--theme-primary);
}

.type-selector {
  display: flex;
  gap: 16px;
}

.type-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
}

.type-item:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

.type-item.active {
  border-color: var(--theme-primary);
  background: var(--theme-soft);
  color: var(--theme-primary);
}

.type-item span {
  font-size: 14px;
  font-weight: 500;
}

.upload-area {
  width: 100%;
}

.upload-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.upload-item {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-delete {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  background: rgba(0,0,0,0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.2s;
}

.upload-item:hover .upload-delete {
  opacity: 1;
}

.upload-add {
  width: 120px;
  height: 120px;
  border: 2px dashed #e0e0e0;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-add:hover {
  border-color: var(--theme-primary);
}

.upload-add span {
  font-size: 12px;
  color: #999;
}

.video-item {
  width: 240px;
  height: 160px;
}

.video-add {
  width: 240px;
  height: 160px;
}

@media (max-width: 768px) {
  .publish-container {
    padding: 16px;
  }
  
  .publish-card {
    padding: 20px;
  }
  
  .card-title {
    font-size: 20px;
  }
  
  .type-selector {
    flex-direction: column;
  }
  
  .upload-item,
  .upload-add {
    width: calc(33.33% - 8px);
    height: 0;
    padding-bottom: calc(33.33% - 8px);
  }
  
  .upload-preview {
    position: absolute;
  }
  
  .upload-add {
    position: relative;
    height: auto;
    padding-bottom: calc(33.33% - 8px);
  }
}
</style>
