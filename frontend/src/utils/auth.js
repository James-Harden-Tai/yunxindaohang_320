import { showToast } from 'vant'

export function showLoginRequiredToast() {
  showToast({
    message: '您还没有登录，请先登录',
    className: 'login-required-toast',
    duration: 1800
  })
}
