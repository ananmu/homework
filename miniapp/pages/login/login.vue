<template>
  <view class="login-container">
    <view class="bg-circle circle-1"></view>
    <view class="bg-circle circle-2"></view>

    <view class="content-wrapper">
      <view class="logo-box">
        <view class="logo-border">
          <image class="logo" src="/static/cat-logo.jpg" mode="aspectFill"></image>
        </view>
        <text class="app-name">猫咪健康百科问答系统</text>
        <text class="app-slogan">科学养宠 · 贴心守护</text>
      </view>

      <view class="form-box">
        <view class="welcome-text">
          <text>Meow~ 欢迎回家</text>
          <text class="emoji">🐾</text>
        </view>
        
        <view class="input-group" :class="{ 'input-focus': focusIndex === 1 }">
          <view class="input-icon">🐱</view> 
          <input 
            class="input" 
            type="text" 
            v-model="userAccount" 
            placeholder="请输入铲屎官账号" 
            placeholder-class="placeholder-style"
            @focus="focusIndex = 1"
            @blur="focusIndex = 0"
          />
        </view>

        <view class="input-group" :class="{ 'input-focus': focusIndex === 2 }">
          <view class="input-icon">🔑</view>
          <input 
            class="input" 
            type="password" 
            v-model="password" 
            placeholder="请输入密码" 
            password 
            placeholder-class="placeholder-style"
            @focus="focusIndex = 2"
            @blur="focusIndex = 0"
          />
        </view>

        <button 
          class="login-btn" 
          hover-class="login-btn-hover" 
          @click="handleLogin"
          :loading="isLoading"
        >
          开始探索
        </button>

        <view class="tips">
          <text>还没有账号？请联系管理员领养</text>
        </view>
      </view>
    </view>
    
    <view class="footer">
      <text>© Cat Health Encyclopedia</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { login } from '../../api/user.js'

const userAccount = ref('admin')
const password    = ref('123456')
const isLoading   = ref(false)
const focusIndex  = ref(0) 

async function handleLogin() {
  if (!userAccount.value.trim()) {
    return uni.showToast({ title: '请输入铲屎官账号', icon: 'none' })
  }
  if (!password.value.trim()) {
    return uni.showToast({ title: '请输入密码', icon: 'none' })
  }

  try {
    isLoading.value = true
    const res = await login(userAccount.value, password.value)
    if (res?.data) {
      uni.setStorageSync('token', res.data.tokenValue)
      uni.setStorageSync('userId', res.data.loginId)
      // 这里的提示语也改得更有趣一点
      uni.showToast({ title: '登录成功 Meow!', icon: 'success' })
      setTimeout(() => {
        uni.reLaunch({ url: '/pages/index/index' })
      }, 1500)
    }
  } catch (e) {
    uni.showToast({ title: '账号或密码错误', icon: 'none' })
  } finally {
    isLoading.value = false
  }
}
</script>

<style lang="scss">
/* 主色调定义：暖橙色 */
$primary-color: #ff9a9e;
$primary-gradient-start: #ff9a9e;
$primary-gradient-end: #fecfef;
$text-main: #444;

.login-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  /* 背景改为暖色渐变，像清晨的阳光 */
  background: linear-gradient(135deg, #fff1eb 0%, #ace0f9 100%);
  display: flex;
  flex-direction: column;
}

/* 背景装饰圆 */
.bg-circle {
  position: absolute;
  border-radius: 50%;
  z-index: 1;
  filter: blur(60rpx);
}
.circle-1 {
  width: 400rpx;
  height: 400rpx;
  background-color: rgba(255, 154, 158, 0.3); /* 暖粉色 */
  top: -80rpx;
  left: -80rpx;
}
.circle-2 {
  width: 300rpx;
  height: 300rpx;
  background-color: rgba(161, 196, 253, 0.3); /* 软蓝色 */
  bottom: 80rpx;
  right: -50rpx;
}

.content-wrapper {
  position: relative;
  z-index: 10;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 60rpx;
  animation: fadeUp 0.8s ease-out;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(40rpx); }
  to { opacity: 1; transform: translateY(0); }
}

/* Logo 区域 */
.logo-box {
  margin-top: 120rpx;
  margin-bottom: 50rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo-border {
  padding: 12rpx;
  background: #fff;
  border-radius: 50%; /* 圆形头像更适合宠物 */
  box-shadow: 0 10rpx 30rpx rgba(255, 154, 158, 0.3);
  margin-bottom: 24rpx;
}

.logo {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%; /* 圆形图片 */
  display: block;
}

.app-name {
  font-size: 40rpx;
  font-weight: 700;
  color: $text-main;
  letter-spacing: 2rpx;
  margin-bottom: 8rpx;
}

.app-slogan {
  font-size: 26rpx;
  color: #888;
  letter-spacing: 4rpx;
}

/* 表单卡片 */
.form-box {
  width: 100%;
  background-color: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 40rpx;
  padding: 50rpx 40rpx;
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255,255,255,0.6);
}

.welcome-text {
  font-size: 36rpx;
  font-weight: 600;
  color: $text-main;
  margin-bottom: 40rpx;
  text-align: left;
  display: flex;
  align-items: center;
}
.emoji {
  margin-left: 10rpx;
  font-size: 32rpx;
}

/* 输入框组 */
.input-group {
  display: flex;
  align-items: center;
  background-color: #f8f8f8;
  border-radius: 50rpx; /* 更圆润的输入框 */
  padding: 0 36rpx;
  margin-bottom: 30rpx;
  height: 100rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.input-focus {
  background-color: #fff;
  border-color: #ff9a9e; /* 聚焦变成粉橙色 */
  box-shadow: 0 0 15rpx rgba(255, 154, 158, 0.2);
}

.input-icon {
  font-size: 34rpx;
  margin-right: 20rpx;
  width: 50rpx;
  text-align: center;
}

.input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: $text-main;
}

.placeholder-style {
  color: #bbb;
}

/* 登录按钮 - 渐变橙粉色 */
.login-btn {
  margin-top: 60rpx;
  width: 100%;
  height: 96rpx;
  line-height: 96rpx;
  /* 暖色渐变 */
  background: linear-gradient(90deg, #ff9a9e, #fecfef);
  color: #fff;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: 600;
  box-shadow: 0 10rpx 25rpx rgba(255, 154, 158, 0.4);
  border: none;
}

.login-btn::after {
  border: none;
}

.login-btn-hover {
  transform: scale(0.98);
  opacity: 0.9;
}

.tips {
  margin-top: 40rpx;
  text-align: center;
}

.tips text {
  font-size: 24rpx;
  color: #909399;
}

.footer {
  padding-bottom: 40rpx;
  text-align: center;
  z-index: 10;
}
.footer text {
  font-size: 20rpx;
  color: #ccc;
}
</style>