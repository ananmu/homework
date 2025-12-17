<template>
  <scroll-view scroll-y class="page-scroll" :enhanced="true" :bounce="true">
    <view class="profile-page">
      
      <view class="header-bg">
        <view class="bg-circle c1"></view>
        <view class="bg-circle c2"></view>
      </view>

      <view class="user-card">
        <view class="user-content-center">
          <view class="avatar-box">
            <image 
              class="avatar" 
              :src="userInfo.img_path || defaultAvatar" 
              mode="aspectFill"
              @error="handleAvatarError"
            ></image>
          </view>
          
          <view class="name-box">
            <view class="name-row">
              <text class="name">{{ userInfo.user_name || '铲屎官' }}</text>
              <view class="gender-icon" v-if="userInfo.user_sex" :class="userInfo.user_sex === '女' ? 'female' : 'male'">
                <uni-icons :type="userInfo.user_sex === '女' ? 'staff-filled' : 'person-filled'" size="12" color="#fff"></uni-icons>
              </view>
            </view>
            <view class="role-tag">
              <text>认证用户</text>
            </view>
          </view>
        </view>
      </view>

      <view class="menu-group">
        <view class="group-title">我的档案</view>
        
        <view class="menu-item">
          <view class="icon-box green"><uni-icons type="phone" size="20" color="#84fab0"></uni-icons></view>
          <text class="label">手机号</text>
          <text class="value">{{ userInfo.user_tel ? formatTel(userInfo.user_tel) : '未绑定' }}</text>
        </view>

        <view class="menu-item">
          <view class="icon-box pink"><uni-icons type="person" size="20" color="#ff9a9e"></uni-icons></view>
          <text class="label">昵称</text>
          <text class="value">{{ userInfo.user_name || '未设置' }}</text>
        </view>
        
        <view class="menu-item">
          <view class="icon-box blue"><uni-icons type="calendar" size="20" color="#a18cd1"></uni-icons></view>
          <text class="label">年龄</text>
          <text class="value">{{ userInfo.user_age ? userInfo.user_age + '岁' : '保密' }}</text>
        </view>
        
        <view class="menu-item">
          <view class="icon-box orange"><uni-icons type="email" size="20" color="#fbc2eb"></uni-icons></view>
          <text class="label">邮箱</text>
          <text class="value">{{ userInfo.user_email || '未绑定' }}</text>
        </view>
      </view>

      <view class="menu-group">
        <view class="menu-item click-effect" @click="logout">
          <view class="icon-box red"><uni-icons type="closeempty" size="20" color="#ff6b6b"></uni-icons></view>
          <text class="label">退出登录</text>
          <uni-icons type="right" size="14" color="#ccc"></uni-icons>
        </view>
      </view>

      <view class="footer">
        <text class="copyright">Meow~ 每一天都要开心哦</text>
      </view>
      
      <view class="safe-area-bottom"></view>

      <TabBar />
      </view>
  </scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import TabBar from '@/components/TabBar.vue'

// 默认头像
const defaultAvatar = 'https://img.freepik.com/free-vector/cute-cat-illustration-gradient_23-2150247656.jpg' 

// 用户数据
const userInfo = ref({
  user_name: '',
  user_age: '',
  user_sex: '',
  user_email: '',
  user_tel: '',
  img_path: ''
})

onLoad(() => {
  userInfo.value = {
    user_name: uni.getStorageSync('userName'),
    user_age: uni.getStorageSync('userAge'),
    user_sex: uni.getStorageSync('userSex'),
    user_email: uni.getStorageSync('userEmail'),
    user_tel: uni.getStorageSync('userTel'),
    img_path: uni.getStorageSync('userImgPath')
  }
})

// 头像加载失败兜底
const handleAvatarError = () => {
  userInfo.value.img_path = defaultAvatar
}

// 格式化手机号
const formatTel = (tel) => {
  if (!tel || tel.length !== 11) return tel
  return tel.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 退出登录
const logout = () => {
  uni.showModal({
    title: '温馨提示',
    content: '确定要退出当前账号吗？',
    confirmColor: '#ff9a9e',
    success: (res) => {
      if (res.confirm) {
        uni.clearStorageSync()
        uni.reLaunch({ url: '/pages/login/login' })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
/* 变量定义 */
$primary-gradient: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
$bg-color: #f7f8fc;
$text-main: #333;
$card-radius: 30rpx;

.page-scroll {
  height: 100vh;
  background-color: $bg-color;
}

.profile-page {
  min-height: 100vh;
  position: relative;
  padding-bottom: 40rpx;
}

/* 顶部背景 */
.header-bg {
  height: 320rpx; /* 稍微减小高度，因为内容变少了 */
  background: $primary-gradient;
  position: relative;
  overflow: hidden;
  border-bottom-left-radius: 60rpx;
  border-bottom-right-radius: 60rpx;
  
  .bg-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255,255,255,0.2);
  }
  .c1 { width: 300rpx; height: 300rpx; top: -50rpx; right: -50rpx; }
  .c2 { width: 200rpx; height: 200rpx; bottom: 80rpx; left: -40rpx; }
}

/* 用户信息卡片 - 极简居中版 */
.user-card {
  margin: -140rpx 40rpx 40rpx; /* 增加左右边距，卡片显得更精致 */
  background: #fff;
  border-radius: $card-radius;
  padding: 50rpx 30rpx;
  box-shadow: 0 10rpx 30rpx rgba(255, 154, 158, 0.15);
  position: relative;
  z-index: 10;
  
  .user-content-center {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }
  
  .avatar-box {
    margin-bottom: 24rpx;
    
    .avatar {
      width: 150rpx;
      height: 150rpx;
      border-radius: 50%;
      border: 6rpx solid #fff;
      box-shadow: 0 6rpx 16rpx rgba(255, 154, 158, 0.2);
      background: #eee;
    }
  }
  
  .name-box {
    text-align: center;
    
    .name-row {
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 12rpx;
      
      .name { 
        font-size: 40rpx; 
        font-weight: 800; 
        color: $text-main; 
        margin-right: 12rpx; 
      }
      
      .gender-icon {
        width: 32rpx; height: 32rpx; border-radius: 50%;
        display: flex; align-items: center; justify-content: center;
        &.male { background: #8fd3f4; }
        &.female { background: #ff9a9e; }
      }
    }
    
    .role-tag {
      display: inline-block;
      font-size: 24rpx;
      color: #999;
      background: #f5f5f5;
      padding: 6rpx 20rpx;
      border-radius: 30rpx;
      letter-spacing: 2rpx;
    }
  }
}

/* 菜单组 */
.menu-group {
  margin: 0 30rpx 30rpx;
  background: #fff;
  border-radius: $card-radius;
  padding: 10rpx 30rpx;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.02);
  
  .group-title {
    font-size: 26rpx;
    color: #bbb;
    margin: 20rpx 0 10rpx;
    padding-left: 10rpx;
  }
  
  .menu-item {
    display: flex;
    align-items: center;
    padding: 28rpx 0;
    border-bottom: 2rpx solid #f9f9f9;
    
    &:last-child { border-bottom: none; }
    &.click-effect:active { opacity: 0.7; background-color: #fcfcfc; }
    
    .icon-box {
      width: 64rpx; height: 64rpx;
      border-radius: 20rpx; /* 方圆形更现代 */
      display: flex; align-items: center; justify-content: center;
      margin-right: 24rpx;
      
      &.pink { background: #fff0f0; }
      &.blue { background: #f0f4ff; }
      &.green { background: #f0fff4; }
      &.orange { background: #fff7e6; }
      &.red { background: #fff0f0; }
    }
    
    .label { font-size: 30rpx; color: $text-main; flex: 1; }
    .value { font-size: 28rpx; color: #999; }
  }
}

/* 底部 */
.footer {
  text-align: center;
  padding: 20rpx 0;
  .copyright {
    font-size: 22rpx;
    color: #ccc;
    letter-spacing: 2rpx;
  }
}

.safe-area-bottom {
  height: constant(safe-area-inset-bottom);
  height: env(safe-area-inset-bottom);
  height: 40rpx;
}
</style>