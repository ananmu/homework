<template>
  <view class="chat-page">
    <view class="header">
      <view class="header-card">
        <view class="avatar-ring">
          <image src="/static/images/doctor.png" mode="aspectFill" class="header-avatar"></image>
          <view class="online-dot"></view>
        </view>
        <view class="header-text">
          <text class="title">AI 喵医生</text>
          <text class="subtitle">24小时在线 · 智能诊断</text>
        </view>
        <view class="header-icon">🏥</view>
      </view>
    </view>

    <scroll-view
      class="chat-box"
      scroll-y="true"
      enable-flex="true"
      :scroll-top="scrollTop"
      :scroll-with-animation="true"
    >
      <view class="chat-padding">
        <view class="welcome-tip">
          <text>Meow~ 我是AI喵医生，请描述主子的症状</text>
        </view>

        <view v-for="(msg, i) in messages" :key="i" class="message-container" :class="msg.role">
          <template v-if="msg.role === 'ai'">
            <view class="avatar-wrap">
              <image class="avatar" src="/static/images/doctor.png" mode="aspectFill"></image>
            </view>
            <view class="content-wrap">
              <view class="bubble ai-bubble">
                <text class="content">
                  <template v-if="msg.isNewAI && msg.displayContent !== undefined">
                    <text class="text-body">{{ cleanText(msg.displayContent) }}</text>
                    <text class="cursor">|</text>
                  </template>
                  <template v-else>
                    <text class="text-body">{{ cleanText(msg.content) }}</text>
                  </template>
                </text>
              </view>
              <text class="time">{{ msg.time }}</text>
            </view>
          </template>

          <template v-if="msg.role === 'user'">
            <view class="content-wrap user-wrap">
              <view class="bubble user-bubble">
                <text class="content">{{ msg.content }}</text>
              </view>
              <text class="time">{{ msg.time }}</text>
            </view>
            <view class="avatar-wrap">
              <image class="avatar" :src="userAvatar || '/static/images/user.jpg'" mode="aspectFill"></image>
            </view>
          </template>
        </view>

        <view v-if="loadingAI" class="message-container ai loading-state">
          <view class="avatar-wrap">
            <image src="/static/images/doctor.png" class="avatar"></image>
          </view>
          <view class="bubble ai-bubble loading-bubble">
            <view class="typing-dots">
              <view class="dot"></view>
              <view class="dot"></view>
              <view class="dot"></view>
            </view>
          </view>
        </view>
      </view>
      <view style="height: 20rpx;"></view>
    </scroll-view>

    <view class="input-area">
      <view class="input-box">
        <input
          v-model="inputText"
          class="input"
          placeholder="描述症状，例如：不吃东西..."
          placeholder-class="input-placeholder"
          confirm-type="send"
          @confirm="sendMessage"
          :disabled="loadingAI"
          cursor-spacing="20"
        />
        <view 
          class="send-btn" 
          :class="{ 'active': inputText.trim().length > 0 }"
          @click="sendMessage"
        >
          <template v-if="loadingAI">
            <view class="spinner"></view>
          </template>
          <template v-else>
            <text class="send-arrow">↑</text>
          </template>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick, onMounted, watch, onUnmounted } from 'vue'
import { conversationPage, conversationAdd, getOllama, listBySession } from '@/api/articles.js'

const userId = uni.getStorageSync('userId')
const userAvatar = uni.getStorageSync('userImgPath')

const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const inputText = ref('')
const scrollTop = ref(0)
const loadingAI = ref(false)
let typingTimer = null 

// 监听消息变化自动滚动
watch([messages, loadingAI], () => { 
  scrollToBottom() 
}, { deep: true })

// 核心修改：滚动到底部逻辑优化
const scrollToBottom = () => {
  // 使用 nextTick 确保 DOM 已经更新
  nextTick(() => {
    // 稍微延时，防止页面渲染未完成
    setTimeout(() => {
      // 技巧：先设置一个差异值，确保 scrollTop 发生变化，触发视图更新
      scrollTop.value = scrollTop.value === 9999999 ? 9999998 : 9999999
    }, 100)
  })
}

const cleanText = (text) => { if (!text) return ''; return text.replace(/###\s?/g, '').replace(/\*\*/g, '') }

// 打字机效果
const typeText = (msgIndex, fullText, speed = 30) => {
  let index = 0
  messages.value[msgIndex].displayContent = ''
  if (typingTimer) clearInterval(typingTimer)
  
  typingTimer = setInterval(() => {
    if (index < fullText.length) {
      messages.value[msgIndex].displayContent += fullText.charAt(index)
      index++
      // 打字过程中，每输出几个字就滚动一次，保证视角跟随
      if(index % 2 === 0) scrollToBottom() 
    } else {
      clearInterval(typingTimer)
      typingTimer = null
      messages.value[msgIndex].isNewAI = false
      scrollToBottom()
    }
  }, speed)
}

onMounted(async () => { await loadSessions() })

async function loadSessions() {
  try {
    const res = await conversationPage({ pageNum: 1, pageSize: 10, sortField: 'createTime', sortOrder: 'desc' })
    sessions.value = res.data?.data || []
    if (sessions.value.length > 0) {
      currentSessionId.value = sessions.value[0].sessionId
      await loadHistory(currentSessionId.value)
    } else { await createSession() }
  } catch (err) {}
}

async function createSession() {
  try {
    const res = await conversationAdd({ userId, sessionId: 0, userInput: '', aiResponse: '', conversationTime: '', modelName: '', responseTime: 0 })
    if (res.code === 200) await loadSessions()
  } catch {}
}

async function loadHistory(sessionId) {
  try {
    messages.value = []
    loadingAI.value = true
    const res = await listBySession({ sessionId })
    const list = res.data || []
    if (list.length > 0) {
      messages.value = list.flatMap(item => [
        { role: 'user', content: item.userInput || '', time: formatTime(item.conversationTime), isNewAI: false },
        { role: 'ai', content: item.aiResponse || '暂无回复', time: formatTime(item.conversationTime), isNewAI: false }
      ])
    }
  } catch (error) {} finally { 
    loadingAI.value = false; 
    scrollToBottom() 
  }
}

function formatTime(timeStr) { return timeStr && timeStr.length > 16 ? timeStr.slice(11, 16) : new Date().toTimeString().slice(0,5); }

// 发送消息逻辑
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || !currentSessionId.value || loadingAI.value) return
  
  // 1. 推入用户消息
  messages.value.push({ role: 'user', content: text, time: formatTime(null), isNewAI: false })
  inputText.value = ''
  loadingAI.value = true
  
  // 2. 核心修改：等待DOM渲染后，立即滚动到底部
  nextTick(() => {
    scrollToBottom()
  })

  try {
    const res = await getOllama({ prompt: text, sessionId: currentSessionId.value })
    const aiContent = res.code === 200 && res.data ? (res.data.aiResponse || 'Thinking...') : 'Network Error'
    
    // 3. 收到AI消息，开始打字
    const aiMsgIndex = messages.value.push({ role: 'ai', content: aiContent, displayContent: '', time: formatTime(null), isNewAI: true }) - 1
    
    nextTick(() => { typeText(aiMsgIndex, aiContent) })
  } catch (err) {
    messages.value.push({ role: 'ai', content: '网络错误', time: formatTime(null), isNewAI: false })
  } finally { 
    loadingAI.value = false; 
    scrollToBottom() 
  }
}

onUnmounted(() => { if (typingTimer) clearInterval(typingTimer) })
</script>

<style lang="scss" scoped>
$primary-color: #ff9a9e;
$ai-bubble-bg: #ffffff;
$user-bubble-bg: linear-gradient(135deg, #ff9a9e 0%, #fa709a 100%);
$text-main: #333;

.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f7f8fc;
  overflow: hidden; 
}

/* 顶部标题栏 */
.header {
  padding: 0 30rpx 10rpx; 
  background: linear-gradient(180deg, #ffeff0 0%, #f7f8fc 100%);
  padding-top: var(--status-bar-height); 
  flex-shrink: 0;
  
  .header-card {
    margin-top: 0; 
    background: rgba(255, 255, 255, 0.96);
    border-radius: 30rpx;
    padding: 16rpx 24rpx;
    display: flex;
    align-items: center;
    box-shadow: 0 4rpx 16rpx rgba(255, 154, 158, 0.15);
    border: 2rpx solid rgba(255, 255, 255, 0.6);

    .avatar-ring {
      position: relative;
      margin-right: 20rpx;
      .header-avatar {
        width: 76rpx; height: 76rpx;
        border-radius: 50%;
        border: 4rpx solid #fff;
        background: #eee;
      }
      .online-dot {
        position: absolute; bottom: 4rpx; right: 4rpx;
        width: 18rpx; height: 18rpx;
        background: #07c160; border: 4rpx solid #fff; border-radius: 50%;
      }
    }
    .header-text {
      flex: 1; display: flex; flex-direction: column;
      .title { font-size: 30rpx; font-weight: 800; color: #333; }
      .subtitle { font-size: 20rpx; color: #ff9a9e; font-weight: 600; }
    }
    .header-icon { font-size: 36rpx; opacity: 0.8; }
  }
}

/* 聊天区域 */
.chat-box { flex: 1; height: 0; width: 100%; }
.chat-padding { padding: 10rpx 30rpx; }

.welcome-tip {
  text-align: center; margin: 10rpx 0 20rpx;
  text { background: rgba(255, 255, 255, 0.6); padding: 8rpx 24rpx; border-radius: 30rpx; font-size: 22rpx; color: #999; }
}

.message-container { display: flex; margin-bottom: 30rpx; width: 100%; }
.avatar-wrap { flex-shrink: 0; .avatar { width: 76rpx; height: 76rpx; border-radius: 50%; background: #fff; } }
.content-wrap { max-width: 72%; display: flex; flex-direction: column; }
.bubble { padding: 20rpx 26rpx; font-size: 28rpx; line-height: 1.5; box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.05); }
.text-body { white-space: pre-wrap; }
.time { font-size: 18rpx; color: #ccc; margin-top: 8rpx; }

.message-container.ai { justify-content: flex-start; .avatar-wrap { margin-right: 16rpx; } .bubble.ai-bubble { background: $ai-bubble-bg; color: $text-main; border-radius: 6rpx 24rpx 24rpx 24rpx; } .time { margin-left: 6rpx; } }
.message-container.user { justify-content: flex-end; .avatar-wrap { margin-left: 16rpx; } .content-wrap { align-items: flex-end; } .bubble.user-bubble { background: $user-bubble-bg; color: #fff; border-radius: 24rpx 6rpx 24rpx 24rpx; } .time { margin-right: 6rpx; } }

/* 底部输入框区域 */
.input-area {
  background: #fff;
  padding: 0rpx 30rpx; 
  // 仅适配底部安全区高度，不加额外padding，防止过大
  // padding-bottom: constant(safe-area-inset-bottom);
  // padding-bottom: env(safe-area-inset-bottom);
  
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.03);
  flex-shrink: 0; 
  
  .input-box {
    display: flex;
    align-items: center; 
    background: #f5f7fa;
    border-radius: 50rpx;
    padding: 8rpx 8rpx 8rpx 24rpx; 
    border: 2rpx solid transparent; 
    transition: all 0.3s;
    /* 使用 Margin 来控制视觉间距，实现上下对称 */
    margin-top: 10rpx;
    margin-bottom: 10rpx;
    
    &:focus-within { background: #fff; border-color: #ff9a9e; box-shadow: 0 0 10rpx rgba(255, 154, 158, 0.2); }
    
    .input { flex: 1; height: 64rpx; font-size: 28rpx; color: #333; }
    .send-btn {
      flex-shrink: 0; width: 64rpx; height: 64rpx; border-radius: 50%;
      background: #e0e0e0; display: flex; align-items: center; justify-content: center; margin-left: 16rpx; transition: all 0.3s;
      .send-arrow { color: #fff; font-size: 30rpx; font-weight: bold; transform: translateY(-2rpx); }
      &.active { background: $user-bubble-bg; box-shadow: 0 4rpx 10rpx rgba(255, 154, 158, 0.4); transform: scale(1.05); }
      .spinner { width: 28rpx; height: 28rpx; border: 4rpx solid rgba(255,255,255,0.3); border-top-color: #fff; border-radius: 50%; animation: spin 0.8s linear infinite; }
    }
  }
}

@keyframes spin { to { transform: rotate(360deg); } }
.typing-dots { display: flex; align-items: center; height: 30rpx; .dot { width: 10rpx; height: 10rpx; background: #ccc; border-radius: 50%; margin: 0 6rpx; animation: bounce 1.4s infinite ease-in-out both; &:nth-child(1) { animation-delay: -0.32s; } &:nth-child(2) { animation-delay: -0.16s; } } }
@keyframes bounce { 0%, 80%, 100% { transform: scale(0); } 40% { transform: scale(1); } }
.cursor { display: inline-block; width: 4rpx; height: 28rpx; background-color: #333; vertical-align: middle; animation: blink 1s infinite; margin-left: 4rpx; }
@keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0; } }
</style>