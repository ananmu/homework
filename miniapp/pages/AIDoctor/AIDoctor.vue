<!-- src/pages/ai/AIDoctor.vue -->
<template>
  <view class="chat-page">
    <!-- 顶部标题栏 -->
    <view class="header">
      <text class="title">🐷 AI 兽医助手</text>
      <text class="subtitle">智能诊断 · 在线问诊</text>
    </view>

    <!-- 聊天消息区 -->
    <scroll-view
      class="chat-box"
      scroll-y
      :scroll-top="scrollTop"
      :scroll-with-animation="true"
    >
      <!-- 历史消息和新消息 -->
      <view v-for="(msg, i) in messages" :key="i" class="message-container">
        <!-- AI消息 - QQ样式：头像左上方，对话框右侧 -->
        <view v-if="msg.role === 'ai'" class="message-row ai">
          <image class="avatar" src="/static/images/doctor.png" mode="aspectFill"></image>
          <view class="bubble-wrapper">
            <view class="bubble ai">
              <text class="content">
                <!-- 逐字动画：只有新消息且是AI消息才生效 -->
                <template v-if="msg.isNewAI && msg.displayContent !== undefined">
                  <text 
                    v-for="(char, idx) in msg.displayContent" 
                    :key="idx"
                    :style="{animationDelay: `${idx * 30}ms`}"
                    class="char"
                  >{{ char }}</text>
                </template>
                <!-- 历史消息直接显示 -->
                <template v-else>{{ msg.content }}</template>
              </text>
              <text class="time">{{ msg.time }}</text>
            </view>
          </view>
        </view>
        
        <!-- 用户消息 - QQ样式：头像右上方，对话框左侧 -->
        <view v-if="msg.role === 'user'" class="message-row user">
          <view class="bubble-wrapper">
            <view class="bubble user">
              <text class="content">{{ msg.content }}</text>
              <text class="time">{{ msg.time }}</text>
            </view>
          </view>
          <image class="avatar" src="/static/images/user.jpg" mode="aspectFill"></image>
        </view>
      </view>

      <!-- AI 加载中效果 -->
      <view v-if="loadingAI" class="loading-ai">
        <image src="/static/images/doctor.png" class="avatar"></image>
        <view class="loading-container">
          <text class="loading-text">AI 正在思考中</text>
          <view class="loading-dots">
            <text class="dot" :style="{animationDelay: `0ms`}">.</text>
            <text class="dot" :style="{animationDelay: `200ms`}">.</text>
            <text class="dot" :style="{animationDelay: `400ms`}">.</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 输入框区域 -->
    <view class="input-area">
      <input
        v-model="inputText"
        class="input"
        placeholder="请描述猫咪症状..."
        confirm-type="send"
        @confirm="sendMessage"
        :disabled="loadingAI"
      ></input>
      <button class="send-btn" :disabled="loadingAI" @click="sendMessage">
        <template v-if="loadingAI">
          <view class="send-loading">
            <view class="loading-spinner"></view>
            <text>发送中</text>
          </view>
        </template>
        <template v-else>
          <text>发送</text>
        </template>
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick, onMounted, watch, onUnmounted } from 'vue'
import {
  conversationPage,
  conversationAdd,
  getOllama,
  listBySession
} from '@/api/articles.js'

const userId = uni.getStorageSync('userId')
const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const inputText = ref('')
const scrollTop = ref(0)
const loadingAI = ref(false)
let typingTimer = null // 逐字动画定时器

// 监听消息变化自动滚动
watch([messages, loadingAI], () => {
  scrollToBottom()
}, { immediate: true })

// 自动滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    scrollTop.value = 999999
  })
}

// 逐字显示AI新消息
const typeText = (msgIndex, fullText, speed = 30) => {
  let index = 0
  messages.value[msgIndex].displayContent = ''
  
  // 清除之前的定时器
  if (typingTimer) clearInterval(typingTimer)
  
  typingTimer = setInterval(() => {
    if (index < fullText.length) {
      messages.value[msgIndex].displayContent += fullText.charAt(index)
      index++
      scrollToBottom()
    } else {
      clearInterval(typingTimer)
      typingTimer = null
      // 完成打字后标记为非新消息
      messages.value[msgIndex].isNewAI = false
    }
  }, speed)
}

// 初始化加载会话
onMounted(async () => {
  await loadSessions()
})

// 加载会话列表
async function loadSessions() {
  try {
    const params = { pageNum: 1, pageSize: 10, sortField: 'createTime', sortOrder: 'desc' }
    const res = await conversationPage(params)
    sessions.value = res.data?.data || []
    
    if (sessions.value.length > 0) {
      currentSessionId.value = sessions.value[0].sessionId
      await loadHistory(currentSessionId.value)
    } else {
      await createSession()
    }
  } catch (err) {
    uni.showToast({ title: '加载会话失败', icon: 'none' })
  }
}

// 切换会话
async function switchSession(id) {
  if (loadingAI.value) return
  currentSessionId.value = id
  await loadHistory(id)
}

// 创建新会话
async function createSession() {
  try {
    const res = await conversationAdd({
      userId,
      sessionId: 0,
      userInput: '',
      aiResponse: '',
      conversationTime: '',
      modelName: '',
      responseTime: 0
    })
    if (res.code === 200 && res.data === true) {
      uni.showToast({ title: '新建会话成功', icon: 'success' })
      await loadSessions()
    }
  } catch {
    uni.showToast({ title: '创建会话失败', icon: 'none' })
  }
}

// 加载历史聊天记录
async function loadHistory(sessionId) {
  try {
    messages.value = [] // 清空现有消息
    loadingAI.value = true
    
    const res = await listBySession({ sessionId })
    const list = res.data || []
    console.log('历史消息列表：', list) // 调试用
    
    // 展平历史记录
    if (list.length > 0) {
      messages.value = list.flatMap(item => [
        // 用户消息 - 标准字段，无逐字动画
        {
          role: 'user',
          content: item.userInput || '',
          time: item.conversationTime ? item.conversationTime.slice(11,19) : new Date().toTimeString().slice(0,8),
          isNewAI: false // 标记为非新AI消息
        },
        // AI消息 - 标准字段，无逐字动画
        {
          role: 'ai',
          content: item.aiResponse || '暂无回复',
          time: item.conversationTime ? item.conversationTime.slice(11,19) : new Date().toTimeString().slice(0,8),
          isNewAI: false // 标记为非新AI消息
        }
      ])
    } else {
      // 无历史记录时的提示
      messages.value.push({
        role: 'ai',
        content: '暂无历史聊天记录，开始咨询吧！',
        time: new Date().toTimeString().slice(0,8),
        isNewAI: false
      })
    }
    
  } catch (error) {
    console.error('加载历史失败：', error)
    uni.showToast({ title: '加载历史失败', icon: 'none' })
    // 错误提示消息
    messages.value.push({
      role: 'ai',
      content: '加载历史记录失败，请重试',
      time: new Date().toTimeString().slice(0,8),
      isNewAI: false
    })
  } finally {
    loadingAI.value = false
    scrollToBottom()
  }
}

// 发送消息
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || !currentSessionId.value || loadingAI.value) return

  // 添加用户消息
  const now = new Date()
  const timeStr = now.toTimeString().slice(0, 8)
  messages.value.push({ 
    role: 'user', 
    content: text,
    time: timeStr,
    isNewAI: false
  })
  inputText.value = ''
  loadingAI.value = true

  try {
    const res = await getOllama({
      prompt: text,
      sessionId: currentSessionId.value
    })

    const aiContent = res.code === 200 && res.data 
      ? (res.data.aiResponse || 'AI暂时无法回复，请稍后再试～')
      : 'AI响应异常，请稍后重试。'
      
    const aiTime = res.data?.conversationTime 
      ? res.data.conversationTime.slice(11,19) 
      : new Date().toTimeString().slice(0,8)
    
    // 添加AI新消息（带逐字动画）
    const aiMsgIndex = messages.value.push({
      role: 'ai',
      content: aiContent, // 完整内容
      displayContent: '', // 逐字显示用
      time: aiTime,
      isNewAI: true // 标记为新AI消息，启用逐字动画
    }) - 1
    
    // 开始逐字动画
    nextTick(() => {
      typeText(aiMsgIndex, aiContent)
    })

  } catch (err) {
    uni.showToast({ title: 'AI响应失败', icon: 'none' })
    // 异常消息
    const aiMsgIndex = messages.value.push({
      role: 'ai',
      content: '网络异常，AI响应失败，请检查网络后重试。',
      displayContent: '',
      time: new Date().toTimeString().slice(0,8),
      isNewAI: true
    }) - 1
    
    nextTick(() => {
      typeText(aiMsgIndex, '网络异常，AI响应失败，请检查网络后重试。')
    })
  } finally {
    loadingAI.value = false
  }
}

// 页面卸载清理定时器
onUnmounted(() => {
  if (typingTimer) clearInterval(typingTimer)
})
</script>

<style lang="scss" scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(180deg, #f8fbff 0%, #eef3f8 100%);
}

/* 顶部标题 */
.header {
  text-align: center;
  padding: 40rpx 0 20rpx 0;
  background: linear-gradient(135deg, #4fc3f7, #81d4fa);
  color: #fff;
  border-bottom-left-radius: 40rpx;
  border-bottom-right-radius: 40rpx;
  box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.1);
}

.header .title {
  font-size: 40rpx;
  font-weight: 700;
}

.header .subtitle {
  font-size: 26rpx;
  opacity: 0.9;
}

/* 聊天区域 - 修复内边距，防止头像被遮挡 */
.chat-box {
  flex: 1;
  padding: 30rpx 25rpx; /* 增加左右内边距，预留更多空间 */
  overflow-y: auto;
  background: #f6f8fa;
  box-sizing: border-box; /* 确保内边距不影响宽度计算 */
}

/* 消息容器 - 控制整行间距 */
.message-container {
  margin-bottom: 30rpx;
  width: 100%; /* 确保容器占满宽度 */
}

/* QQ样式消息行 - 核心修复：统一宽度控制 */
.message-row {
  display: flex;
  align-items: flex-start;
  width: 100%; /* 占满容器宽度 */
}

/* AI消息样式 - 限制最大宽度，避免过宽 */
.message-row.ai {
  justify-content: flex-start;
}

.message-row.ai .avatar {
  margin-right: 15rpx;
  margin-top: 0;
  z-index: 10; /* 确保头像在最上层 */
}

.message-row.ai .bubble-wrapper {
  margin-top: 8rpx; /* 让消息框略低于头像 */
  max-width: calc(100% - 100rpx); /* 限制最大宽度，避免过宽 */
}

/* 用户消息样式 - 彻底左移，远离头像 */
.message-row.user {
  justify-content: flex-end;
}

.message-row.user .avatar {
  margin-left: 25rpx; /* 大幅增加间距，彻底远离对话框 */
  margin-top: 0;
  z-index: 10; /* 确保头像在最上层 */
}

.message-row.user .bubble-wrapper {
  margin-top: 8rpx; /* 让消息框略低于头像 */
  max-width: calc(100% - 110rpx); /* 大幅减小最大宽度，左移对话框 */
  margin-right: 10rpx; /* 额外左移 */
}

/* 头像样式 - 确保完整显示 */
.avatar {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.15);
  flex-shrink: 0; /* 禁止头像压缩 */
  flex-grow: 0; /* 禁止头像拉伸 */
  display: block; /* 确保为块级元素 */
  position: relative;
}

/* 气泡容器 - 精确计算宽度 */
.bubble-wrapper {
  flex-shrink: 1; /* 允许气泡容器收缩 */
}

/* 气泡样式 - 统一内边距，避免过宽 */
.bubble {
  padding: 20rpx 26rpx;
  border-radius: 20rpx;
  box-shadow: 0 3rpx 8rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  position: relative;
  max-width: 100%; /* 不超过容器宽度 */
}

/* AI气泡样式 */
.bubble.ai {
  background: #fff;
  border: 1px solid #e0e0e0;
  border-bottom-left-radius: 8rpx;
}

.bubble.ai::before {
  content: '';
  position: absolute;
  left: -16rpx;
  top: 12rpx;
  width: 0;
  height: 0;
  border-width: 8rpx 16rpx 8rpx 0;
  border-style: solid;
  border-color: transparent #fff transparent transparent;
  z-index: 1;
}

/* 用户气泡样式 - 三角完全内缩，不超出 */
.bubble.user {
  background: linear-gradient(135deg, #a5d6a7, #66bb6a);
  color: #fff;
  border-bottom-right-radius: 8rpx;
}

.bubble.user::before {
  content: '';
  position: absolute;
  right: -8rpx; /* 大幅内缩，完全不碰头像 */
  top: 12rpx;
  width: 0;
  height: 0;
  border-width: 8rpx 0 8rpx 8rpx; /* 减小三角尺寸 */
  border-style: solid;
  border-color: transparent transparent transparent #66bb6a;
  z-index: 1;
}

/* 时间样式 */
.bubble .time {
  font-size: 20rpx;
  color: #999;
  align-self: flex-end;
  margin-top: 8rpx;
}

/* 用户消息时间颜色 */
.message-row.user .bubble .time {
  color: rgba(255, 255, 255, 0.7);
}

/* 内容样式 - 限制行宽，避免过宽 */
.bubble .content {
  font-size: 30rpx;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word; /* 自动换行 */
  word-break: break-all; /* 强制换行 */
}

/* 逐字动画 */
.bubble .content .char {
  animation: fadeInChar 0.3s ease forwards;
  opacity: 0;
}

/* 逐字出现动画 */
@keyframes fadeInChar {
  from {
    opacity: 0;
    transform: translateY(2rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* AI加载中样式 - 同步宽度控制 */
.loading-ai {
  display: flex;
  align-items: flex-start;
  gap: 15rpx;
  padding: 0 10rpx;
  margin-bottom: 30rpx;
  width: 100%;
}

.loading-ai .avatar {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  animation: breathe 2s infinite ease-in-out;
  z-index: 10;
}

.loading-ai .loading-container {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 20rpx 30rpx;
  border-radius: 20rpx;
  box-shadow: 0 3rpx 8rpx rgba(0, 0, 0, 0.05);
  margin-top: 8rpx;
  max-width: calc(100% - 100rpx); /* 同步AI消息宽度 */
}

.loading-ai .loading-text {
  font-size: 28rpx;
  color: #777;
}

.loading-ai .loading-dots {
  display: flex;
  margin-left: 10rpx;
  height: 30rpx;
  align-items: center;
}

.loading-ai .loading-dots .dot {
  font-size: 30rpx;
  color: #4fc3f7;
  animation: dotBounce 1.5s infinite ease-in-out;
  display: inline-block;
  margin: 0 4rpx;
}

/* 呼吸动画 */
@keyframes breathe {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.9;
  }
}

/* 点点弹跳动画 */
@keyframes dotBounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8rpx);
  }
}

/* 输入框区域 */
.input-area {
  /* #ifdef H5 */
  margin-bottom: 100px;
  /* #endif */
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #fff;
  border-top: 1px solid #ddd;
  box-sizing: border-box;
}

.input-area .input {
  flex: 1;
  padding: 16rpx 26rpx;
  border: 1px solid #ccc;
  border-radius: 50rpx;
  font-size: 30rpx;
  margin-right: 16rpx;
  transition: border-color 0.3s;
}

.input-area .input:disabled {
  background-color: #f5f5f5;
  color: #999;
  border-color: #e0e0e0;
}

.input-area .input:focus {
  border-color: #4fc3f7;
  box-shadow: 0 0 0 2rpx rgba(79, 195, 247, 0.2);
}

.input-area .send-btn {
  background: linear-gradient(135deg, #43a047, #66bb6a);
  color: #fff;
  border: none;
  border-radius: 50%;
  width: 80rpx;
  height: 80rpx;
  font-size: 28rpx;
  font-weight: 600;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.input-area .send-btn:active {
  opacity: 0.8;
  transform: scale(0.95);
}

.input-area .send-btn:disabled {
  opacity: 0.6;
  background: linear-gradient(135deg, #a5d6a7, #81c784);
}

/* 发送按钮加载动画 */
.send-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.send-loading .loading-spinner {
  width: 24rpx;
  height: 24rpx;
  border: 2rpx solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  border-top-color: #fff;
  animation: spin 1s linear infinite;
}

/* 旋转动画 */
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 适配小屏幕 */
@media (max-height: 600px) {
  .chat-box {
    padding: 20rpx 20rpx;
  }
  
  .message-container {
    margin-bottom: 20rpx;
  }
  
  .loading-ai {
    margin-bottom: 20rpx;
  }
  
  .message-row.ai .bubble-wrapper {
    max-width: calc(100% - 90rpx);
  }
  
  .message-row.user .bubble-wrapper {
    max-width: calc(100% - 100rpx);
  }
}
</style>