<template>
  <div class="register-page">
    <img src="../assets/VCG211472922007.jpg" class="background-image" />
    <div class="background-overlay"></div>
    
    <div class="register-card">
      <div class="card-header">
        <div class="logo">
          <span class="logo-text">小红书</span>
        </div>
        <p class="welcome-text">加入我们</p>
      </div>
      
      <van-form @submit="onSubmit" class="register-form">
        <div class="form-group">
          <label class="form-label">手机号</label>
          <input 
            v-model="phone"
            type="tel"
            class="form-input"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </div>
        
        <div class="form-group">
          <label class="form-label">昵称</label>
          <input 
            v-model="nickname"
            type="text"
            class="form-input"
            placeholder="请输入昵称"
            maxlength="10"
          />
        </div>
        
        <div class="form-group">
          <label class="form-label">密码</label>
          <input 
            v-model="password"
            type="password"
            class="form-input"
            placeholder="请输入密码"
          />
        </div>
        
        <div v-if="errorMsg" class="error-message">
          <van-icon name="warning-o" />
          {{ errorMsg }}
        </div>
        
        <button type="submit" class="submit-btn" :disabled="loading">
          <span v-if="!loading">注册</span>
          <van-loading v-else size="20" color="#fff" />
        </button>
        
        <div class="form-footer">
          <span class="link" @click="router.push('/login')">已有账号？立即登录</span>
        </div>
      </van-form>
    </div>
    
    <div class="home-btn" @click="router.push('/')">
      <van-icon name="home-o" />
      返回首页
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const phone = ref('')
const nickname = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function onSubmit() {
  errorMsg.value = ''
  
  if (!phone.value.trim()) {
    errorMsg.value = '请输入手机号'
    return
  }
  
  if (!/^1[3-9]\d{9}$/.test(phone.value.trim())) {
    errorMsg.value = '请输入正确的11位手机号'
    return
  }
  
  if (!nickname.value.trim()) {
    errorMsg.value = '请输入昵称'
    return
  }
  
  if (!password.value) {
    errorMsg.value = '请输入密码'
    return
  }
  
  loading.value = true
  
  try {
    const result = await userStore.register({
      phone: phone.value,
      nickname: nickname.value,
      password: password.value
    })
    
    if (result.code === 200) {
      router.push('/profile')
    } else {
      errorMsg.value = result.message || '注册失败'
    }
  } catch (e) {
    errorMsg.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 40px 80px;
  position: relative;
  overflow: hidden;
}

.background-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 0;
}

.background-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(ellipse at 20% 80%, rgba(255, 255, 255, 0.3) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 20%, rgba(255, 255, 255, 0.2) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 50%, rgba(255, 200, 150, 0.2) 0%, transparent 70%);
  pointer-events: none;
}

.register-card {
  width: 400px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 10;
  margin-right: 100px;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ff2442, #ff6b81);
  border-radius: 20px;
  margin-bottom: 16px;
  box-shadow: 0 8px 20px rgba(255, 36, 66, 0.3);
}

.logo-text {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  font-family: 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
}

.welcome-text {
  font-size: 18px;
  color: #666;
  margin-top: 8px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.form-input {
  padding: 14px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 15px;
  color: #333;
  transition: all 0.3s;
  outline: none;
  background: #fafafa;
}

.form-input:focus {
  border-color: #ff2442;
  background: #fff;
  box-shadow: 0 0 0 4px rgba(255, 36, 66, 0.1);
}

.form-input::placeholder {
  color: #999;
}

.error-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fff2f0;
  border: 1px solid #ffccc7;
  border-radius: 8px;
  color: #ff4d4f;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #ff2442, #ff6b81);
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 10px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 36, 66, 0.4);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.form-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 20px;
  font-size: 14px;
}

.link {
  color: #ff2442;
  cursor: pointer;
  transition: opacity 0.2s;
}

.link:hover {
  opacity: 0.8;
}

.home-btn {
  position: fixed;
  top: 24px;
  left: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 24px;
  color: #333;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  z-index: 100;
}

.home-btn:hover {
  background: #fff;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

@media (max-width: 768px) {
  .register-page {
    justify-content: center;
    padding: 20px;
  }
  
  .register-card {
    width: 100%;
    max-width: 400px;
    margin-right: 0;
    padding: 30px;
  }
  
  .home-btn {
    top: 16px;
    left: 16px;
    padding: 10px 16px;
  }
}
</style>
