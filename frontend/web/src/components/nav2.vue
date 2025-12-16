<template>
  <div class="main-nav" ref="navBarRef">
    <div class="logo-box">
      <img src="@/assets/images/cat/logo_head.jpg" class="logo-img" alt="Meow Logo" />
      <span class="logo-text">Meow Medical</span>
    </div>

    <ul class="nav-list">
      <li
        v-for="(item, index) in navItems"
        :key="index"
        :class="{ active: activeIndex === index }"
        @click="handleNavClick(index)"
      >
        <router-link :to="navRoutes[index]">{{ item }}</router-link>
      </li>
    </ul>

    <div v-if="userStore.isLoggedIn" class="user-section">
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="el-dropdown-link">
          <span class="user-name">猫猫家长：{{ userStore.userInfo.userName || userStore.userInfo.userAccount }}</span>
          <img
              v-if="userStore.userInfo.imgPath"
              :src="userStore.userInfo.imgPath"
              class="user-avatar"
              alt="User Avatar"
          />
          <el-icon v-else class="default-avatar"><UserFilled/></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="myInfo">个人中心</el-dropdown-item>
            <el-dropdown-item command="changePassword">修改密码</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <div v-else class="auth-section">
      <el-button color="#8D6E63" plain @click="handleLogin">登录</el-button>
      <router-link to="/register" style="margin-left: 10px;">
        <el-button color="#8D6E63">注册</el-button>
      </router-link>
    </div>
  </div>
</template>

<script setup>
import {ref, watch, onMounted, onUnmounted} from 'vue'
import {useRouter, useRoute} from 'vue-router'
import {useUserStore} from '@/stores/user'
import {ElMessageBox, ElMessage} from 'element-plus'
import {UserFilled} from '@element-plus/icons-vue' // 引入默认头像图标
import {logout} from '@/api/admin/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 修改为猫咪相关的导航菜单
const navItems = ['首页', '喵闻资讯', '猫病百科', '猫咪药品', '智能喵医', '养猫文章', '搜索']
const navRoutes = ['/home', '/news', '/findIllness', '/findMedicines', '/doctor', '/article', '/serachBottom']
const activeIndex = ref(0)
const navBarRef = ref(null)

const setActiveIndexByRoute = () => {
  const currentPath = route.path
  const foundIndex = navRoutes.findIndex(r => currentPath.startsWith(r))
  if (foundIndex !== -1) activeIndex.value = foundIndex
}
watch(route, setActiveIndexByRoute)
onMounted(() => {
  setActiveIndexByRoute()
  window.addEventListener('scroll', handleScroll)
})
onUnmounted(() => window.removeEventListener('scroll', handleScroll))

const handleNavClick = (i) => (activeIndex.value = i)

const handleCommand = (cmd) => {
  if (cmd === 'myInfo') router.push('/user')
  if (cmd === 'changePassword') router.push('/user')
  if (cmd === 'logout') confirmLogout()
}

const confirmLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    logout().finally(() => {
      userStore.setUserInfo(null)
      localStorage.clear()
      ElMessage.success('已退出登录')
      router.push('/login')
    })
  })
}

const handleLogin = () => router.push('/login')

const handleScroll = () => {
  if (!navBarRef.value) return
  // 滚动时的阴影效果
  navBarRef.value.classList.toggle('with-shadow', window.scrollY > 10)
}
</script>

<style scoped>
/* 字体引入 (可选) */
@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700&display=swap');

.main-nav {
  position: fixed;
  top: 0;
  left: 0;
  height: 70px; /* 稍微调低一点高度使其更精致 */
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  /* 核心修改：改为暖米色背景 */
  background: #FFF3E0;
  /* 稍微加一点模糊和透明度，让它看起来更柔和 */
  backdrop-filter: blur(10px);
  /* 底部边框改为极淡的棕色 */
  border-bottom: 1px solid rgba(141, 110, 99, 0.1);
  transition: all 0.3s ease;
  z-index: 999;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.02);
}

.with-shadow {
  box-shadow: 0 4px 20px rgba(141, 110, 99, 0.15);
}

/* logo */
.logo-box {
  display: flex;
  align-items: center;
  padding-left: 40px; /* 增加左侧间距 */
}

.logo-img {
  width: 40px; /* 根据实际图片调整大小 */
  height: 40px;
  object-fit: contain;
  margin-right: 12px;
}

.logo-text {
  font-family: 'Nunito', sans-serif;
  font-size: 24px;
  font-weight: 800;
  /* 核心修改：Logo文字改为深棕色 */
  color: #3E2723;
  letter-spacing: 0.5px;
}

/* 导航栏 */
.nav-list {
  display: flex;
  list-style: none;
  gap: 35px; /* 增加间距 */
  margin: 0;
  padding: 0;
}

.nav-list li {
  position: relative;
  cursor: pointer;
  padding: 5px 0;
}

.nav-list li a {
  text-decoration: none;
  /* 核心修改：导航文字改为深灰色/棕色 */
  color: #5D4037;
  font-weight: 600;
  font-size: 16px;
  transition: color 0.3s ease;
}

/* hover 效果 */
.nav-list li:hover a {
  /* 悬停改为焦糖色 */
  color: #D84315;
}

/* 下划线动画 - 调整为短横线风格 */
.nav-list li::after {
  content: '';
  position: absolute;
  bottom: 0px;
  left: 50%;
  width: 0;
  height: 3px;
  /* 下划线改为焦糖色 */
  background: #D84315;
  border-radius: 2px;
  transform: translateX(-50%);
  transition: width 0.3s ease;
}

.nav-list li:hover::after {
  width: 20px; /* 悬停时显示一个小短线，不要太长 */
}

/* ✅ 激活状态高亮 */
.nav-list li.active a {
  color: #BF360C; /* 激活态颜色更深 */
  font-weight: 700;
}

.nav-list li.active::after {
  width: 25px; /* 激活态显示短线 */
}

/* 用户区 */
.user-section,
.auth-section {
  display: flex;
  align-items: center;
  padding-right: 40px;
}

.user-name {
  margin-right: 12px;
  color: #4E342E; /* 用户名颜色 */
  font-size: 14px;
  font-weight: 600;
}

::v-deep(.el-dropdown-link) {
  display: flex;
  align-items: center;
  cursor: pointer;
  outline: none;
}

.user-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 2px solid #fff; /* 加一个白色边框 */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: 0.3s;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.default-avatar {
  font-size: 32px;
  color: #A1887F; /* 默认头像改为浅棕色 */
}
</style>