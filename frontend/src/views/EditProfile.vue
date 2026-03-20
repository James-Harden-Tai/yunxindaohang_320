<template>
  <div class="edit-profile-page">
    <div class="edit-card">
      <div class="card-header">
        <span class="back-btn" @click="$router.back()">
          <van-icon name="arrow-left" />
        </span>
        <span class="title">
          <img :src="logoImage" class="title-logo" alt="孕心导航" />
          编辑资料
        </span>
        <span class="placeholder"></span>
      </div>
      
      <div class="card-content">
        <div class="background-section">
          <div class="background-preview" :style="getBackgroundStyle()" @click="triggerBackgroundUpload">
            <div class="background-edit-hint">
              <van-icon name="photo-o" />
              <span>{{ form.backgroundImage ? '更换背景' : '设置背景' }}</span>
            </div>
          </div>
          <input ref="backgroundInput" type="file" accept="image/*" style="display: none" @change="handleBackgroundSelect" />
        </div>
        
        <div class="avatar-section" @click="showAvatarPicker = true">
          <img :src="form.avatar || defaultAvatar" class="avatar-preview" @error="handleAvatarError" />
          <div class="avatar-edit-hint">
            <van-icon name="edit" />
            <span>更换头像</span>
          </div>
        </div>
        
        <div class="form-section">
          <div class="form-item">
            <label class="form-label">昵称</label>
            <input 
              v-model="form.nickname" 
              class="form-input" 
              placeholder="请输入昵称" 
              maxlength="10" 
            />
          </div>
          
          <div class="form-item">
            <label class="form-label">简介</label>
            <textarea 
              v-model="form.intro" 
              class="form-textarea" 
              placeholder="介绍一下自己吧" 
              rows="3"
              maxlength="100"
            ></textarea>
          </div>
        </div>
        
        <div class="btn-section">
          <van-button type="danger" block @click="onSubmit" :loading="loading">
            保存
          </van-button>
          <van-button plain block @click="onLogout" class="logout-btn">
            退出登录
          </van-button>
        </div>
      </div>
    </div>
    
    <van-popup v-model:show="showAvatarPicker" position="center" :style="{ width: '400px', borderRadius: '16px' }" round>
      <div class="avatar-picker-popup">
        <div class="popup-header">
          <span class="popup-title">选择头像</span>
          <van-icon name="cross" size="20" @click="showAvatarPicker = false" />
        </div>
        <div class="popup-content">
          <van-uploader
            :after-read="afterReadAvatar"
            :max-count="1"
            accept="image/*"
            class="uploader-btn"
          >
            <div class="upload-option">
              <van-icon name="photo-o" size="24" />
              <span>从相册选择</span>
            </div>
          </van-uploader>
        </div>
      </div>
    </van-popup>
    
    <van-popup v-model:show="showCropper" position="center" :style="{ width: '600px', height: '650px', borderRadius: '16px' }" round>
      <div class="cropper-container">
        <div class="cropper-header">
          <span @click="showCropper = false" class="cancel-btn">取消</span>
          <span class="title">裁剪头像</span>
          <span @click="confirmCrop" class="confirm-btn">确定</span>
        </div>
        <div class="cropper-content">
          <VueCropper
            ref="cropperRef"
            :img="cropImg"
            :outputSize="1"
            outputType="png"
            :info="false"
            :full="false"
            :canMove="true"
            :canMoveBox="false"
            :fixedBox="true"
            :original="false"
            :autoCrop="true"
            :autoCropWidth="480"
            :autoCropHeight="480"
            :fixed="true"
            :fixedNumber="[1, 1]"
            :centerBox="true"
            :high="true"
          />
        </div>
        <div class="cropper-tips">
          拖动图片调整位置，裁剪框固定为 480×480 像素
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog, closeToast } from 'vant'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import defaultAvatar from '../assets/default-avatar.svg'
import logoImage from '../assets/logo.jpg'
import { VueCropper } from 'vue-cropper'
import 'vue-cropper/dist/index.css'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const showAvatarPicker = ref(false)
const showCropper = ref(false)
const cropImg = ref('')
const cropperRef = ref(null)

const form = reactive({
  nickname: '',
  intro: '',
  avatar: '',
  backgroundImage: ''
})

const backgroundInput = ref(null)

onMounted(() => {
  if (userStore.userInfo) {
    form.nickname = userStore.userInfo.nickname || ''
    form.intro = userStore.userInfo.intro || ''
    form.avatar = userStore.userInfo.avatar || ''
    form.backgroundImage = userStore.userInfo.backgroundImage || ''
  }
})

function afterReadAvatar(file) {
  showAvatarPicker.value = false
  
  const reader = new FileReader()
  reader.onload = (e) => {
    cropImg.value = e.target.result
    showCropper.value = true
  }
  reader.readAsDataURL(file.file)
}

async function confirmCrop() {
  if (!cropperRef.value) return
  
  cropperRef.value.getCropBlob(async (blob) => {
    const formData = new FormData()
    formData.append('file', blob, 'avatar.png')
    
    try {
      const res = await api.post('/api/upload/image', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      
      if (res.data.code === 200) {
        form.avatar = res.data.data.url
        showCropper.value = false
        showToast('头像已更新')
      } else {
        showToast('上传失败')
      }
    } catch (e) {
      showToast('上传失败')
    }
  })
}

async function onSubmit() {
  if (!form.nickname.trim()) {
    showToast('昵称不能为空')
    return
  }
  
  loading.value = true
  
  try {
    const res = await api.put('/api/user/edit', {
      nickname: form.nickname,
      intro: form.intro,
      avatar: form.avatar,
      backgroundImage: form.backgroundImage
    })
    
    if (res.data.code === 200) {
      userStore.setUserInfo(res.data.data)
      showToast('保存成功')
      router.back()
    } else {
      showToast(res.data.message)
    }
  } catch (e) {
    showToast('保存失败')
  } finally {
    loading.value = false
  }
}

async function onLogout() {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定要退出登录吗？'
    })
    userStore.logout()
    showToast('已退出登录')
    router.push('/')
  } catch (e) {
    console.log('cancel')
  }
}

function handleAvatarError(e) {
  e.target.src = defaultAvatar
}

function getBackgroundStyle() {
  if (form.backgroundImage) {
    return {
      backgroundImage: `url(${form.backgroundImage})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center center',
      backgroundRepeat: 'no-repeat'
    }
  }
  return {
    background: 'linear-gradient(135deg, var(--theme-primary), var(--theme-accent))'
  }
}

function triggerBackgroundUpload() {
  backgroundInput.value?.click()
}

async function handleBackgroundSelect(e) {
  const file = e.target.files?.[0]
  if (!file) return
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    showToast({ message: '上传中...', forbidClick: true, duration: 0 })
    const res = await api.post('/api/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    
    closeToast()
    
    if (res.data.code === 200) {
      form.backgroundImage = res.data.data.url
      showToast('背景图已更新')
    } else {
      showToast('上传失败')
    }
  } catch (e) {
    closeToast()
    showToast('上传失败')
  }
  
  e.target.value = ''
}
</script>

<style scoped>
.edit-profile-page {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--theme-primary) 0%, var(--theme-accent) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.edit-card {
  width: 100%;
  max-width: 500px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.back-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 18px;
  color: #333;
}

.back-btn:hover {
  color: var(--theme-primary);
}

.card-header .title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.title-logo {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  object-fit: cover;
}

.placeholder {
  width: 32px;
}

.card-content {
  padding: 30px 24px;
}

.background-section {
  margin-bottom: 20px;
}

.background-preview {
  width: 100%;
  height: 120px;
  border-radius: 12px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.background-edit-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  color: #fff;
  font-size: 14px;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
  background: rgba(0, 0, 0, 0.2);
  padding: 12px 24px;
  border-radius: 8px;
  transition: background 0.2s;
}

.background-preview:hover .background-edit-hint {
  background: rgba(0, 0, 0, 0.4);
}

.background-edit-hint .van-icon {
  font-size: 24px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
  cursor: pointer;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 4px solid #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  object-fit: cover;
}

.avatar-edit-hint {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  color: var(--theme-primary);
  font-size: 14px;
}

.form-section {
  margin-bottom: 30px;
}

.form-item {
  margin-bottom: 20px;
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
  padding: 12px 16px;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  font-size: 15px;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: var(--theme-primary);
}

.form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  font-size: 15px;
  outline: none;
  box-sizing: border-box;
  resize: none;
  min-height: 80px;
  transition: border-color 0.2s;
}

.form-textarea:focus {
  border-color: var(--theme-primary);
}

.btn-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.logout-btn {
  color: #999;
}

.avatar-picker-popup {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.popup-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.popup-content {
  padding: 20px;
}

.upload-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  padding: 30px;
  background: #f9f9f9;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
}

.upload-option:hover {
  background: var(--theme-soft);
  color: var(--theme-primary);
}

.upload-option span {
  font-size: 14px;
}

.uploader-btn {
  width: 100%;
}

.cropper-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.cropper-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fff;
  border-bottom: 1px solid #eee;
}

.cropper-header span {
  font-size: 14px;
  cursor: pointer;
}

.cropper-header .cancel-btn {
  color: #999;
}

.cropper-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.cropper-header .confirm-btn {
  color: var(--theme-primary);
  font-weight: 500;
}

.cropper-content {
  flex: 1;
  background: #1a1a1a;
}

.cropper-tips {
  padding: 12px;
  text-align: center;
  color: #666;
  font-size: 12px;
  background: #fff;
  border-top: 1px solid #eee;
}

@media (max-width: 768px) {
  .edit-profile-page {
    padding: 20px;
  }
  
  .edit-card {
    max-width: 100%;
  }
}
</style>
