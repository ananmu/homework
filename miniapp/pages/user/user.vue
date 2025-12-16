<template>
  <scroll-view scroll-y class="page-scroll" :enhanced="true">
    <view class="my-layout">
      <!-- 顶部用户信息区 -->
      <view class="user-header">
        <!-- 背景渐变层 -->
        <view class="header-bg"></view>
        <!-- 用户信息卡片 -->
        <view class="user-card">
          <!-- 头像区域 -->
          <view class="avatar-wrap">
            <image 
              class="avatar" 
              :src="userInfo.img_path || defaultAvatar" 
              mode="aspectFill"
              @error="handleAvatarError"
            ></image>
            <!-- 性别标识 -->
            <view class="gender-tag" :class="userInfo.user_sex === '男' ? 'male' : 'female'">
              {{ userInfo.user_sex || '未知' }}
            </view>
          </view>
          
          <!-- 基本信息 -->
          <view class="user-basic">
            <view class="user-name">{{ userInfo.user_name || '未设置昵称' }}</view>
            <view class="user-desc">
              <text class="age">{{ userInfo.user_age || '未知' }}岁</text>
              <text class="split">|</text>
              <text class="tel">{{ userInfo.user_tel ? formatTel(userInfo.user_tel) : '未绑定手机号' }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 详细信息区 -->
      <view class="info-section">
        <view class="section-title">个人资料</view>
        
        <!-- 信息列表 -->
        <view class="info-list">
          <view class="info-item">
            <view class="item-label">
              <uni-icons type="person" size="22" color="#666"></uni-icons>
              <text>昵称</text>
            </view>
            <view class="item-value">{{ userInfo.user_name || '未设置' }}</view>
          </view>
          
          <view class="info-item">
            <view class="item-label">
              <uni-icons type="calendar" size="22" color="#666"></uni-icons>
              <text>年龄</text>
            </view>
            <view class="item-value">{{ userInfo.user_age || '未设置' }}</view>
          </view>
          
          <view class="info-item">
            <view class="item-label">
              <uni-icons type="staff" size="22" color="#666"></uni-icons>
              <text>性别</text>
            </view>
            <view class="item-value">{{ userInfo.user_sex || '未设置' }}</view>
          </view>
          
          <view class="info-item">
            <view class="item-label">
              <uni-icons type="email" size="22" color="#666"></uni-icons>
              <text>邮箱</text>
            </view>
            <view class="item-value">{{ userInfo.user_email || '未绑定' }}</view>
          </view>
          
          <view class="info-item">
            <view class="item-label">
              <uni-icons type="phone" size="22" color="#666"></uni-icons>
              <text>手机号</text>
            </view>
            <view class="item-value">{{ userInfo.user_tel || '未绑定' }}</view>
          </view>
        </view>
      </view>

      <!-- 功能操作区 -->
      <view class="action-section">
        <view class="section-title">账户操作</view>
        
        <view class="action-list">
          <!-- <view class="action-item" @click="editProfile">
            <view class="action-label">
              <uni-icons type="compose" size="22" color="#43a047"></uni-icons>
              <text>编辑资料</text>
            </view>
            <uni-icons type="right" size="20" color="#ccc"></uni-icons>
          </view> -->
          
          <view class="action-item" @click="logout">
            <view class="action-label">
              <uni-icons type="logout" size="22" color="#e53935"></uni-icons>
              <text>退出登录</text>
            </view>
            <uni-icons type="right" size="20" color="#ccc"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 底部版权信息 -->
      <view class="footer">
        <text class="copyright">© 2025 药品信息平台 版权所有</text>
      </view>

      <!-- #ifdef H5 -->
      <TabBar />
      <!-- #endif -->
    </view>
  </scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import TabBar from '@/components/TabBar.vue'

// 默认头像
const defaultAvatar = 'https://tse4-mm.cn.bing.net/th/id/OIP-C.Xd88RmKtrH3ORAfPnL3gwAAAAA?w=168&h=180&c=7&r=0&o=5&dpr=1.3&pid=1.7'

// 模拟用户数据（实际项目中从接口/缓存获取）
const userInfo = ref({
  user_name: uni.getStorageSync('userName'),
  user_age: uni.getStorageSync('userAge'),
  user_sex: uni.getStorageSync('userSex'),
  user_email:uni.getStorageSync('userEmail'),
  user_tel: uni.getStorageSync('userTel'),
  img_path: uni.getStorageSync('userImgPath') // 实际项目中替换为用户头像地址
})

// 处理头像加载失败
const handleAvatarError = (e) => {
  userInfo.value.img_path = defaultAvatar
}

// 格式化手机号（隐藏中间四位）
const formatTel = (tel) => {
  if (!tel || tel.length !== 11) return tel
  return tel.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 编辑资料
const editProfile = () => {
  uni.showToast({
    title: '编辑资料功能待开发',
    icon: 'none'
  })
}

// 退出登录
const logout = () => {
  uni.showModal({
    title: '确认退出',
    content: '是否确定退出当前账号？',
    success: (res) => {
      if (res.confirm) {
        // 清除登录状态
        uni.removeStorageSync('token')
        uni.reLaunch({
          url: '/pages/login/login'
        })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
// 页面滚动容器
.page-scroll {
  height: 100vh;
  background-color: #f5f5f5;
}

// 主布局
.my-layout {
  min-height: 100vh;
  background-color: #f5f5f5;
}

// 顶部用户信息区
.user-header {
  position: relative;
  padding-bottom: 40rpx;

  .header-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 220rpx;
    background: linear-gradient(135deg, #66d1ff, #3182CE);
    border-bottom-left-radius: 40rpx;
    border-bottom-right-radius: 40rpx;
  }

  .user-card {
    position: relative;
    display: flex;
    align-items: center;
    padding: 40rpx 30rpx 20rpx;
    margin: 0 30rpx;
    background: #fff;
    border-radius: 20rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
    top: 80rpx;

    // 头像区域
    .avatar-wrap {
      position: relative;
      margin-right: 30rpx;

      .avatar {
        width: 120rpx;
        height: 120rpx;
        border-radius: 50%;
        border: 4rpx solid #fff;
        box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
      }

      .gender-tag {
        position: absolute;
        bottom: 10rpx;
        right: 10rpx;
        width: 40rpx;
        height: 40rpx;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 20rpx;
        font-weight: 600;

        &.male {
          background: #2196f3;
        }

        &.female {
          background: #e91e63;
        }
      }
    }

    // 基本信息
    .user-basic {
      flex: 1;

      .user-name {
        font-size: 36rpx;
        font-weight: 700;
        color: #222;
        margin-bottom: 10rpx;
      }

      .user-desc {
        font-size: 24rpx;
        color: #666;
        display: flex;
        align-items: center;

        .split {
          margin: 0 10rpx;
          color: #ccc;
        }
      }
    }
  }
}

// 详细信息区
.info-section {
  margin: 100rpx 30rpx 30rpx;

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333;
    margin-bottom: 20rpx;
    padding-left: 10rpx;
    border-left: 6rpx solid #43a047;
  }

  .info-list {
    background: #fff;
    border-radius: 16rpx;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
    overflow: hidden;

    .info-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 24rpx 30rpx;
      border-bottom: 1rpx solid #f5f5f5;

      &:last-child {
        border-bottom: none;
      }

      .item-label {
        display: flex;
        align-items: center;
        font-size: 28rpx;
        color: #333;

        text {
          margin-left: 16rpx;
        }
      }

      .item-value {
        font-size: 28rpx;
        color: #666;
      }
    }
  }
}

// 功能操作区
.action-section {
  margin: 0 30rpx 40rpx;

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333;
    margin-bottom: 20rpx;
    padding-left: 10rpx;
    border-left: 6rpx solid #43a047;
  }

  .action-list {
    background: #fff;
    border-radius: 16rpx;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
    overflow: hidden;

    .action-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 24rpx 30rpx;
      border-bottom: 1rpx solid #f5f5f5;

      &:last-child {
        border-bottom: none;
      }

      .action-label {
        display: flex;
        align-items: center;
        font-size: 28rpx;
        color: #333;

        text {
          margin-left: 16rpx;
        }
      }
    }
  }
}

// 底部版权
.footer {
  padding: 30rpx 0 60rpx;
  text-align: center;

  .copyright {
    font-size: 22rpx;
    color: #999;
  }
}

// 适配H5底部导航
:deep(.tab-bar) {
  margin-top: 20rpx;
}
</style>