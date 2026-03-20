<template>
  <div class="register-page">
    <div class="stage-1440">
      <div class="cards-wrap">
        <section class="left-card" aria-hidden="true">
          <div class="left-bg-cut"></div>

          <svg class="geo-art" viewBox="0 0 449 474" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="bgA" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0%" stop-color="#ffe0d2" />
                <stop offset="100%" stop-color="#f9f2ef" />
              </linearGradient>
              <linearGradient id="dress" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#bf5f50" stop-opacity="0.95" />
                <stop offset="100%" stop-color="#fa9f91" stop-opacity="0.85" />
              </linearGradient>
              <linearGradient id="skin" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0%" stop-color="#ffd8c7" />
                <stop offset="100%" stop-color="#f6bfa8" />
              </linearGradient>
            </defs>

            <rect x="0" y="0" width="449" height="474" fill="transparent" />
            <circle cx="94" cy="92" r="72" fill="url(#bgA)" opacity="0.9" />
            <circle cx="366" cy="118" r="46" fill="#ffffff" opacity="0.45" />
            <rect x="54" y="312" width="148" height="108" rx="20" fill="#ffffff" opacity="0.42" />
            <rect x="242" y="302" width="132" height="132" rx="24" fill="#fa9f91" opacity="0.18" />

            <path
              d="M54 248C110 210 156 212 206 252C246 286 304 292 390 264"
              stroke="#bf5f50"
              stroke-opacity="0.24"
              stroke-width="3"
              fill="none"
            />
            <path
              d="M44 300C104 266 160 270 210 308C252 340 310 350 392 332"
              stroke="#bf5f50"
              stroke-opacity="0.16"
              stroke-width="2.4"
              fill="none"
            />

            <circle cx="228" cy="156" r="26" fill="url(#skin)" />

            <path
              d="M206 188C232 176 264 184 278 206
                 C286 218 286 236 282 252
                 C276 276 260 292 242 300
                 C228 306 218 316 212 334
                 C208 346 206 358 202 372
                 L176 372
                 C176 352 176 330 180 312
                 C184 292 192 278 204 266
                 C218 252 228 240 228 224
                 C228 212 222 202 206 188Z"
              fill="url(#dress)"
            />

            <path
              d="M256 210
                 C286 226 300 260 294 292
                 C290 316 270 334 246 338
                 C224 342 206 334 198 318
                 C192 304 194 288 202 276
                 C214 258 232 248 252 240
                 Z"
              fill="#f8b8a6"
              opacity="0.82"
            />

            <path
              d="M210 208
                 C198 224 194 238 194 250
                 C194 266 200 280 212 288"
              stroke="#8d4035"
              stroke-opacity="0.35"
              stroke-width="3"
              fill="none"
            />

            <path
              d="M166 370
                 C170 344 182 330 198 318
                 C214 306 232 302 252 304
                 C284 306 304 328 312 370Z"
              fill="#ffffff"
              opacity="0.35"
            />

            <circle cx="236" cy="286" r="4" fill="#bf5f50" opacity="0.4" />
            <circle cx="250" cy="286" r="4" fill="#bf5f50" opacity="0.4" />
            <circle cx="264" cy="286" r="4" fill="#bf5f50" opacity="0.4" />

            <text x="56" y="64" fill="#bf5f50" font-size="13" font-weight="700" letter-spacing="3">MOTHER</text>
            <text x="56" y="84" fill="#bf5f50" font-size="13" font-weight="700" letter-spacing="3">TO BE</text>
            <text x="58" y="430" fill="#333333" fill-opacity="0.52" font-size="16" font-weight="700" letter-spacing="2">
              LOVE GROWS HERE
            </text>
          </svg>

          <div class="geo-grid"></div>
        </section>

        <section class="right-card">
          <div class="brand-row">
            <div class="brand-mark">
              <img :src="logoImage" class="brand-logo" alt="孕心导航" />
              <span>孕心导航</span>
            </div>
          </div>

          <h1 class="title">欢迎加入</h1>
          <div class="title-accent"></div>
          <p class="subtitle">创建您的孕心导航账号</p>

          <van-form class="form" @submit="onSubmit">
            <label class="field">
              <span class="field-label">手机号</span>
              <input
                v-model.trim="phone"
                type="tel"
                maxlength="11"
                class="field-input"
                placeholder="请输入 11 位手机号"
              />
            </label>

            <label class="field">
              <span class="field-label">昵称</span>
              <input
                v-model.trim="nickname"
                type="text"
                maxlength="10"
                class="field-input"
                placeholder="请输入昵称"
              />
            </label>

            <label class="field">
              <span class="field-label">密码</span>
              <input
                v-model="password"
                type="password"
                class="field-input"
                placeholder="请输入密码"
              />
            </label>

            <div class="helper-row">
              <label class="remember">
                <input v-model="agreeTerms" type="checkbox" />
                <span>同意服务条款</span>
              </label>
              <button type="button" class="link-btn" @click="router.push('/login')">已有帐号？去登入</button>
            </div>

            <div v-if="errorMsg" class="error-message">
              <van-icon name="warning-o" />
              <span>{{ errorMsg }}</span>
            </div>

            <button type="submit" class="submit-btn" :disabled="loading">
              <span v-if="!loading">注 册</span>
              <van-loading v-else size="20" color="#333333" />
            </button>

            <div class="bottom-actions">
              <button type="button" class="text-btn" @click="router.push('/login')">已有帐号？立即登入</button>
              <span class="dot"></span>
              <button type="button" class="text-btn" @click="router.push('/')">返回首页</button>
            </div>
          </van-form>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import logoImage from '../assets/logo.jpg'

const router = useRouter()
const userStore = useUserStore()

const phone = ref('')
const nickname = ref('')
const password = ref('')
const agreeTerms = ref(true)
const loading = ref(false)
const errorMsg = ref('')

async function onSubmit() {
  errorMsg.value = ''

  if (!phone.value) {
    errorMsg.value = '请输入手机号'
    return
  }

  if (!/^1[3-9]\\d{9}$/.test(phone.value)) {
    errorMsg.value = '请输入正确的 11 位手机号'
    return
  }

  if (!nickname.value) {
    errorMsg.value = '请输入昵称'
    return
  }

  if (!password.value) {
    errorMsg.value = '请输入密码'
    return
  }

  if (!agreeTerms.value) {
    showToast('请先同意服务条款')
    return
  }

  loading.value = true
  try {
    const result = await userStore.register({
      phone: phone.value,
      nickname: nickname.value,
      password: password.value
    })

    if (result?.code === 200) {
      router.push('/profile')
      return
    }

    errorMsg.value = result?.message || '注册失败，请稍后重试'
  } catch (err) {
    errorMsg.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  --ink: #333333;
  --muted: #9e8b95;
  --panel: #ffffff;
  --soft: #fff4f8;
  --soft-2: #fff1f5;
  --stroke: #f3cedc;
  --accent: #f7a8c1;
  --danger: #d64545;

  min-height: 100vh;
  display: grid;
  place-items: center;
  background: #ffffff;
  color: var(--ink);
  padding: 24px;
  overflow: hidden;
}

.stage-1440 {
  width: min(1440px, 100%);
  min-height: min(1024px, 100vh - 48px);
  display: grid;
  place-items: center;
  position: relative;
}

/* 关键修复：固定高度 -> 自适应高度 */
.cards-wrap {
  width: 898px;
  min-height: 474px;
  height: auto;
  position: relative;
  display: flex;
  align-items: stretch;
  animation: stageIn 0.55s ease-out;
}

/* 关键修复：固定高度 -> 自适应高度 */
.left-card {
  width: 449px;
  min-height: 474px;
  height: auto;
  border-radius: 20px;
  position: relative;
  overflow: hidden;
  background: transparent;
  filter: drop-shadow(0 26px 40px rgba(255, 216, 199, 0.65));
  z-index: 1;
}

.left-bg-cut {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(180px 130px at 15% 18%, rgba(250, 159, 145, 0.24), transparent 70%),
    radial-gradient(220px 180px at 84% 84%, rgba(191, 95, 80, 0.14), transparent 72%),
    var(--soft);
  clip-path: polygon(0 0, 100% 0, 90.8% 100%, 0 100%);
}

.geo-art {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  animation: fadeUp 0.7s ease-out 0.1s both;
  pointer-events: none;
}

.geo-grid {
  position: absolute;
  inset: 0;
  z-index: 3;
  pointer-events: none;
  opacity: 0.24;
  mix-blend-mode: multiply;
  background-image:
    linear-gradient(to right, rgba(191, 95, 80, 0.08) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(191, 95, 80, 0.08) 1px, transparent 1px);
  background-size: 22px 22px, 22px 22px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.75), transparent 80%);
}

/* 关键修复：固定高度 -> 自适应高度 */
.right-card {
  width: 484px;
  min-height: 474px;
  height: auto;
  margin-left: -35px;
  border-radius: 20px;
  background: var(--panel);
  position: relative;
  z-index: 2;
  box-shadow: 0 26px 40px rgba(255, 216, 199, 0.65);
  padding: 52px 70px 38px;
  animation: fadeUp 0.7s ease-out 0.15s both;
}

.brand-row {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: #de6d92;
}

.brand-logo {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  object-fit: cover;
}

.brand-mark span {
  letter-spacing: 0.2em;
}

.title {
  margin: 0;
  font-size: 32px;
  line-height: 1.2;
  font-weight: 700;
  color: #000000;
}

.title-accent {
  width: 60px;
  height: 8px;
  background: var(--accent);
  opacity: 0.2;
  margin-top: 10px;
}

.subtitle {
  margin: 10px 0 22px;
  font-size: 13px;
  color: var(--muted);
}

.form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-label {
  font-size: 13px;
  color: var(--ink);
  font-weight: 600;
}

.field-input {
  width: 300px;
  height: 40px;
  border-radius: 4px;
  border: 1px solid transparent;
  background: var(--soft-2);
  padding: 0 12px;
  font-size: 14px;
  color: var(--ink);
  outline: none;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.field-input::placeholder {
  color: #b2b4b8;
}

.field-input:focus {
  background: #ffffff;
  border-color: #e8cdc4;
  box-shadow: 0 0 0 3px rgba(250, 159, 145, 0.16);
}

.helper-row {
  width: 300px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 2px;
  gap: 10px;
}

.remember {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #555b62;
  user-select: none;
  white-space: nowrap;
}

.remember input {
  appearance: none;
  width: 14px;
  height: 14px;
  border: 1px solid #c1c4ca;
  border-radius: 0;
  background: #fff;
  margin: 0;
  display: inline-block;
  position: relative;
}

.remember input:checked::after {
  content: "";
  position: absolute;
  left: 3px;
  top: 0;
  width: 5px;
  height: 9px;
  border: solid #333;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.link-btn {
  border: 0;
  background: transparent;
  font-size: 13px;
  color: #8d9094;
  cursor: pointer;
  padding: 0;
  white-space: nowrap;
}

.link-btn:hover {
  color: #bf5f50;
}

.error-message {
  width: 300px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--danger);
  background: #fff4f4;
  border: 1px solid #ffd5d5;
  border-radius: 6px;
  padding: 9px 10px;
  font-size: 12px;
}

.submit-btn {
  width: 300px;
  height: 40px;
  margin-top: 2px;
  border: 0;
  border-radius: 4px;
  background: var(--soft);
  color: #000000;
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.06em;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
}

.submit-btn:hover:not(:disabled) {
  background: #f7e8e3;
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(191, 95, 80, 0.18);
}

.submit-btn:disabled {
  opacity: 0.72;
  cursor: not-allowed;
}

.bottom-actions {
  width: 300px;
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.text-btn {
  border: 0;
  background: transparent;
  font-size: 13px;
  color: #6f7378;
  cursor: pointer;
  padding: 0;
}

.text-btn:hover {
  color: #bf5f50;
}

.dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--stroke);
}

@keyframes stageIn {
  from {
    opacity: 0;
    transform: scale(0.985);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 980px) {
  .cards-wrap {
    width: min(484px, 92vw);
    height: auto;
    display: block;
  }

  .left-card {
    width: 100%;
    height: 210px;
    border-radius: 20px 20px 0 0;
    filter: none;
  }

  .left-bg-cut {
    clip-path: none;
  }

  .geo-art {
    inset: 0;
  }

  .right-card {
    width: 100%;
    height: auto;
    margin-left: 0;
    border-radius: 0 0 20px 20px;
    padding: 28px 20px 24px;
    box-shadow: 0 16px 26px rgba(255, 216, 199, 0.52);
  }

  .field-input,
  .helper-row,
  .error-message,
  .submit-btn,
  .bottom-actions {
    width: 100%;
  }

  .title {
    font-size: 26px;
  }

  .subtitle {
    margin-bottom: 16px;
  }
}
</style>