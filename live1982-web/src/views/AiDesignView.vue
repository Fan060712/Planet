<template>
  <div class="ai-design-page">
    <div class="bg-decoration">
      <div class="bg-orb bg-orb-left"></div>
      <div class="bg-orb bg-orb-right"></div>
      <div class="bg-grid"></div>
    </div>

    <aside class="sidebar glass-panel">
      <div class="sidebar-header">
        <div class="logo">
          <img src="https://api.dicebear.com/7.x/shapes/svg?seed=live1982logo" alt="logo" class="logo-img" />
          <div>
            <span class="logo-kicker">Planet Live</span>
            <span class="logo-text">AI 应援设计</span>
          </div>
        </div>
        <button class="new-chat-btn" @click="startNewChat">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          新建对话
        </button>
      </div>

      <div class="history-section">
        <h4 class="section-title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/>
            <path d="M12 6V12L16 14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          设计历史
        </h4>
        <div class="history-list">
          <div
            v-for="(item, index) in designHistory"
            :key="index"
            class="history-item"
            :class="{ active: currentHistoryIndex === index }"
            @click="loadHistory(index)"
          >
            <div class="history-icon">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <rect x="3" y="3" width="18" height="18" rx="2" stroke="currentColor" stroke-width="2"/>
                <circle cx="8.5" cy="8.5" r="1.5" fill="currentColor"/>
                <path d="M21 15L16 10L5 21" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <div class="history-info">
              <span class="history-title">{{ item.title }}</span>
              <span class="history-time">{{ item.time }}</span>
            </div>
          </div>
          <div v-if="designHistory.length === 0" class="empty-history">
            <p>暂无设计历史</p>
          </div>
        </div>
      </div>

      <div class="sidebar-footer">
        <div class="tips-section">
          <h4 class="section-title">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/>
              <path d="M12 16V12M12 8H12.01" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
            使用提示
          </h4>
          <ul class="tips-list">
            <li>描述你想要的演唱会视觉元素</li>
            <li>指定风格与用途（海报、手幅等）</li>
            <li>生成后可保存到我的作品</li>
          </ul>
        </div>
      </div>
    </aside>

    <main class="main-content">
      <section class="hero-strip glass-panel">
        <div>
          <p class="hero-eyebrow">开往1982 · AI 创意生成</p>
          <h1>让巡演视觉与应援创作更快落地</h1>
        </div>
        <div class="hero-metrics">
          <div>
            <strong>豆包 Seedream 5.0</strong>
            <span>生图模型</span>
          </div>
          <div>
            <strong>1728 × 2304</strong>
            <span>生成尺寸</span>
          </div>
          <div>
            <strong>{{ usedCount }}</strong>
            <span>已生成 / 剩余 {{ remainingQuota }}</span>
          </div>
        </div>
      </section>

      <div class="conversation-area glass-panel" ref="conversationRef">
        <div v-if="messages.length === 0" class="welcome-section">
          <div class="welcome-card">
            <div class="welcome-badge">Created by AI</div>
            <div class="welcome-icon">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
            <h2 class="welcome-title">张杰「未·LIVE」开往1982巡回演唱会AI助手</h2>
            <p class="welcome-subtitle">描述你的灵感，我将结合「开往1982」舞台气质生成图片。</p>

            <div class="quick-actions">
              <h4>快速开始</h4>
              <div class="action-grid">
                <button class="action-card" @click="quickAction('时光列车', '赛博霓虹', '海报')">
                  <div class="action-icon">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <path d="M3 9L12 2L21 9V20C21 20.5304 20.7893 21.0391 20.4142 21.4142C20.0391 21.7893 19.5304 22 19 22H5C4.46957 22 3.96086 21.7893 3.58579 21.4142C3.21071 21.0391 3 20.5304 3 20V9Z" stroke="currentColor" stroke-width="2"/>
                      <path d="M9 22V12H15V22" stroke="currentColor" stroke-width="2"/>
                    </svg>
                  </div>
                  <span class="action-title">时光列车</span>
                  <span class="action-desc">赛博霓虹海报</span>
                </button>
                <button class="action-card" @click="quickAction('星空顶', '梦幻渐变', '手幅')">
                  <div class="action-icon">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <rect x="3" y="3" width="18" height="18" rx="2" stroke="currentColor" stroke-width="2"/>
                      <path d="M3 9H21" stroke="currentColor" stroke-width="2"/>
                      <path d="M9 21V9" stroke="currentColor" stroke-width="2"/>
                    </svg>
                  </div>
                  <span class="action-title">星空顶</span>
                  <span class="action-desc">梦幻手幅</span>
                </button>
                <button class="action-card" @click="quickAction('未·LIVE LOGO', '极简扁平', '贴纸')">
                  <div class="action-icon">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <path d="M20.84 4.61C20.3292 4.099 19.7228 3.69364 19.0554 3.41708C18.3879 3.14052 17.6725 2.99817 16.95 2.99817C16.2275 2.99817 15.5121 3.14052 14.8446 3.41708C14.1772 3.69364 13.5708 4.099 13.06 4.61L12 5.67L10.94 4.61C9.9083 3.57831 8.50903 2.99871 7.05 2.99871C5.59096 2.99871 4.19169 3.57831 3.16 4.61C2.1283 5.64169 1.54871 7.04097 1.54871 8.5C1.54871 9.95903 2.1283 11.3583 3.16 12.39L4.22 13.45L12 21.23L19.78 13.45L20.84 12.39" stroke="currentColor" stroke-width="2"/>
                    </svg>
                  </div>
                  <span class="action-title">品牌 LOGO</span>
                  <span class="action-desc">极简贴纸风</span>
                </button>
                <button class="action-card" @click="quickAction('大合唱现场', '胶片颗粒', '社交图')">
                  <div class="action-icon">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <path d="M12 19L19 12L22 15L15 22L12 19Z" stroke="currentColor" stroke-width="2"/>
                      <path d="M18 13L16.5 5.5L2 2L5.5 16.5L13 18L18 13Z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                  </div>
                  <span class="action-title">现场氛围</span>
                  <span class="action-desc">胶片感社交图</span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="chat-messages" ref="chatMessagesRef">
          <div
            v-for="(message, index) in messages"
            :key="index"
            :class="['message', message.role]"
          >
            <div v-if="message.role === 'user'" class="user-message">
              <div class="message-avatar user-avatar">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2"/>
                  <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                </svg>
              </div>
              <div class="message-content">
                <div class="message-bubble user-bubble">{{ message.content }}</div>
              </div>
            </div>

            <div v-else class="ai-message">
              <div class="message-avatar ai-avatar">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2"/>
                  <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2"/>
                  <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2"/>
                </svg>
              </div>
              <div class="message-content">
                <div class="message-bubble ai-bubble">
                  <div v-if="message.isLoading" class="loading-indicator">
                    <span class="dot"></span>
                    <span class="dot"></span>
                    <span class="dot"></span>
                  </div>
                  <template v-else>{{ message.content }}</template>
                </div>
                <div v-if="message.imageUrl && !message.isLoading" class="ai-image-result">
                  <img :src="message.imageUrl" alt="设计结果" class="result-image" @load="onImageLoad" />
                  <div v-if="message.model" class="model-badge">🎨 {{ message.model }}</div>
                  <div class="image-actions">
                    <button class="img-action-btn" @click="downloadImage(message.imageUrl)">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M21 15V19C21 19.5304 20.7893 20.0391 20.4142 20.4142C20.0391 20.7893 19.5304 21 19 21H5C4.46957 21 3.96086 20.7893 3.58579 20.4142C3.21071 20.0391 3 19.5304 3 19V15" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                        <path d="M7 10L12 15L17 10" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                        <path d="M12 15V3" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                      </svg>
                      下载
                    </button>
                    <button class="img-action-btn" @click="saveToCollection(message)">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z" stroke="currentColor" stroke-width="2"/>
                      </svg>
                      收藏
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <div class="input-wrapper">
          <div class="input-container">
            <textarea
              v-model="userInput"
              class="message-input"
              placeholder="例如：设计一幅「时光列车」主题的紫蓝霓虹演唱会海报，适合微博头图…"
              @keyup.enter.exact="sendMessage"
              @keyup.enter.shift="addNewLine"
              rows="1"
              ref="textAreaRef"
              @input="adjustTextAreaHeight"
            ></textarea>
            <button
              class="send-btn"
              :disabled="!userInput.trim() || isGenerating"
              @click="sendMessage"
            >
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M22 2L11 13" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <path d="M22 2L15 22L11 13L2 9L22 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </button>
          </div>
          <div class="input-footer">
            <span class="hint">Enter 发送 · Shift+Enter 换行</span>
            <span class="char-count">{{ userInput.length }}/500</span>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { generateCultureDesign, generateJiangsuCultureImage } from '../AI-API'
import { ElMessage } from 'element-plus'
import { getToken, userWorkApi } from '@/utils/api'
import { get } from '@/utils/api/request'

const userInput = ref('')
const messages = ref([])
const isGenerating = ref(false)
const textAreaRef = ref(null)
const conversationRef = ref(null)
const chatMessagesRef = ref(null)
const currentHistoryIndex = ref(-1)
const usedCount = ref(0)
const remainingQuota = ref(200)

const designHistory = ref([
  { title: '时光列车 · 霓虹海报', time: '今天 14:30', messages: [] },
  { title: '星空顶 · 手幅设计', time: '昨天 16:20', messages: [] },
  { title: '未·LIVE · 社交头图', time: '3天前', messages: [] },
])

function adjustTextAreaHeight() {
  if (textAreaRef.value) {
    textAreaRef.value.style.height = 'auto'
    textAreaRef.value.style.height = Math.min(textAreaRef.value.scrollHeight, 150) + 'px'
  }
}

function startNewChat() {
  messages.value = []
  userInput.value = ''
  currentHistoryIndex.value = -1
  if (textAreaRef.value) {
    textAreaRef.value.style.height = 'auto'
  }
  ElMessage.success('已开始新对话')
}

function loadHistory(index) {
  currentHistoryIndex.value = index
  ElMessage.info(`加载历史记录: ${designHistory.value[index].title}`)
}

function quickAction(element, style, purpose) {
  userInput.value = `设计一个${element}主题的${style}${purpose}`
  sendMessage()
}

async function sendMessage() {
  const input = userInput.value.trim()
  if (!input || isGenerating.value) return

  if (input.length > 500) {
    ElMessage.warning('输入内容不能超过500字')
    return
  }

  messages.value.push({
    role: 'user',
    content: input
  })

  userInput.value = ''
  adjustTextAreaHeight()
  scrollToBottom()

  const params = parseUserInput(input)
  if (!params.culturalElement) {
    params.culturalElement = extractCulturalElement(input) || '开往1982 舞台'
    params.style = params.style || '中国风'
    params.purpose = params.purpose || '海报'
  }

  isGenerating.value = true
  const loadingIndex = messages.value.length
  messages.value.push({
    role: 'ai',
    content: '',
    isLoading: true
  })
  scrollToBottom()

  try {
    const result = await generateDesignFromParams(params)
    
    let aiContent = result.text
    if (result.imageError) {
      aiContent += `\n\n⚠️ 图像生成失败：${result.imageError}`
    }
    
    messages.value.splice(loadingIndex, 1, {
      role: 'ai',
      content: aiContent,
      imageUrl: result.imageUrl,
      model: result.model || '',
      isLoading: false
    })

    if (result.totalCalls !== undefined) {
      usedCount.value = result.totalCalls
      remainingQuota.value = result.remainingQuota || 0
    }

    if (result.imageUrl) {
      designHistory.value.unshift({
        title: params.culturalElement + '设计',
        time: '刚刚',
        messages: [...messages.value]
      })
      scrollAfterImageLoad()
    }
  } catch (error) {
    console.error('生成设计失败:', error)
    const errorMessage = error.message || '生成设计时遇到问题，请稍后重试。'
    messages.value.splice(loadingIndex, 1, {
      role: 'ai',
      content: `抱歉，生成失败：${errorMessage}\n\n请检查：\n1. 网络连接是否正常\n2. API服务是否可用\n3. 输入描述是否清晰`,
      isLoading: false
    })
    ElMessage.error('生成失败: ' + errorMessage)
  } finally {
    isGenerating.value = false
    scrollToBottom()
  }
}

function extractCulturalElement(input) {
  const keywords = [
    '列车', '星空', 'LIVE', 'live', '巡演', '开往', '1982', '舞台', '灯光', '安可', '大合唱',
    '手幅', '海报', '应援', '张杰', '未', '主题', '视觉', '乐队', '场馆',
    '园林', '云锦', '昆曲', '苏绣', '文化', '艺术', '传统',
  ]
  
  for (const keyword of keywords) {
    if (input.includes(keyword)) {
      return input.substring(0, 50)
    }
  }
  return input.substring(0, 30)
}

function parseUserInput(input) {
  const params = {
    culturalElement: '',
    style: '',
    purpose: '',
    description: input
  }

  const culturalElements = [
    '时光列车',
    '星空顶',
    '未·LIVE LOGO',
    '大合唱现场',
    '开往1982',
    '巡演主视觉',
    '苏州园林',
    '南京云锦',
    '昆曲',
    '苏绣',
  ]
  const styles = ['中国风', '现代简约', '复古风格', '未来科技', '卡通可爱', '水墨风格', '油画风格', '扁平化', '传统风格']
  const purposes = ['海报', '包装', '文化衫', '文创产品', '网页设计', '书籍封面', '标志设计', '插画']

  for (const element of culturalElements) {
    if (input.includes(element)) {
      params.culturalElement = element
      break
    }
  }

  for (const style of styles) {
    if (input.includes(style)) {
      params.style = style
      break
    }
  }

  for (const purpose of purposes) {
    if (input.includes(purpose)) {
      params.purpose = purpose
      break
    }
  }

  return params
}

async function generateDesignFromParams(params) {
  const result = {}

  const textResult = await generateCultureDesign(
    params.culturalElement,
    params.style || '中国风',
    params.purpose || '海报'
  )
  result.text = textResult.description || ''
  result.model = textResult.model || ''
  result.totalCalls = textResult.totalCalls
  result.remainingQuota = textResult.remainingQuota

  try {
    const imageResult = await generateJiangsuCultureImage(
      params.culturalElement,
      params.style || '中国风'
    )
    result.imageUrl = imageResult.imageUrl
    result.model = result.model || imageResult.model
  } catch (imageError) {
    console.error('图像生成失败:', imageError)
    result.imageUrl = null
    result.imageError = imageError.message
  }

  return result
}

function addNewLine() {
  userInput.value += '\n'
  nextTick(() => {
    adjustTextAreaHeight()
  })
}

function scrollToBottom() {
  nextTick(() => {
    if (chatMessagesRef.value) {
      setTimeout(() => {
        chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
      }, 100)
    }
  })
}

function scrollAfterImageLoad() {
  nextTick(() => {
    const images = document.querySelectorAll('.result-image')
    if (images.length > 0) {
      const lastImage = images[images.length - 1]
      lastImage.onload = function() {
        scrollToBottom()
      }
    }
  })
}

function onImageLoad() {
  scrollToBottom()
}

function downloadImage(url) {
  const link = document.createElement('a')
  link.href = url
  link.download = `design-${Date.now()}.png`
  link.click()
  ElMessage.success('图片下载中...')
}

async function saveToCollection(message) {
  if (!getToken()) {
    ElMessage.warning('请先登录，再到「我的作品」查看保存结果')
    return
  }
  if (!message?.imageUrl) {
    ElMessage.warning('暂无可保存的图片')
    return
  }
  try {
    const imageResp = await fetch(message.imageUrl)
    const imageBlob = await imageResp.blob()
    const imageFile = new File([imageBlob], `ai-${Date.now()}.jpg`, { type: imageBlob.type || 'image/jpeg' })
    const res = await userWorkApi.create({
      file: imageFile,
      title: `AI 设计 · ${new Date().toLocaleString()}`,
      contentHtml: (message.content || '').slice(0, 900).replace(/\n/g, '<br/>'),
      contentText: (message.content || '').slice(0, 900),
    })
    if (res.code === 200) ElMessage.success('已保存到我的作品')
    else ElMessage.error(res.message || '保存失败')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

function handleKeydown(event) {
  if (event.ctrlKey && event.key === 'n') {
    event.preventDefault()
    startNewChat()
  }
}

async function fetchQuota() {
  try {
    const res = await get('/ai/quota')
    if (res.code === 200 && res.data) {
      usedCount.value = res.data.totalCalls || 0
      remainingQuota.value = res.data.remainingQuota || 0
    }
  } catch {
    // 忽略配额查询失败
  }
}

onMounted(() => {
  fetchQuota()
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style scoped>
:global(body) {
  margin: 0;
  background: linear-gradient(135deg, #e8f4fd 0%, #d6ecf9 40%, #c5e4f5 100%);
  color: #1f2937;
}

:root {
  --accent-color: #8b1538;
  --gold: #c9a962;
  --bg: #dcecf7;
  --panel: rgba(255, 255, 255, 0.82);
  --text: #111827;
  --muted: #5b7a8f;
  --border: rgba(59, 130, 200, 0.10);
  --shadow: 0 18px 48px rgba(15, 23, 42, 0.06);
}

.ai-design-page {
  min-height: 100vh;
  display: flex;
  position: relative;
  overflow: hidden;
  background: radial-gradient(ellipse at 20% 20%, rgba(147, 197, 253, 0.12), transparent 50%),
              radial-gradient(ellipse at 80% 80%, rgba(191, 219, 254, 0.15), transparent 50%),
              linear-gradient(135deg, #eef6fc 0%, #e0eef9 50%, #d2e6f6 100%);
  font-family: 'Source Han Serif SC', 'Noto Serif SC', 'PingFang SC', 'Microsoft YaHei', serif;
}

.bg-decoration, .bg-grid, .bg-orb { position: fixed; inset: 0; pointer-events: none; z-index: 0; }
.bg-grid { background-image: linear-gradient(rgba(59, 130, 200, 0.04) 1px, transparent 1px), linear-gradient(90deg, rgba(59, 130, 200, 0.04) 1px, transparent 1px); background-size: 52px 52px; mask-image: radial-gradient(circle at center, black 45%, transparent 100%); opacity: 0.30; }
.bg-orb-left { width: 380px; height: 380px; left: -120px; top: 120px; background: radial-gradient(circle, rgba(147, 197, 253, 0.20) 0%, rgba(147, 197, 253, 0.02) 70%, transparent 100%); }
.bg-orb-right { width: 460px; height: 460px; right: -160px; top: -80px; background: radial-gradient(circle, rgba(191, 219, 254, 0.15) 0%, rgba(191, 219, 254, 0.02) 70%, transparent 100%); }
.glass-panel { background: var(--panel); border: 1px solid var(--border); box-shadow: var(--shadow); backdrop-filter: blur(16px); }

.sidebar { width: 280px; display:flex; flex-direction:column; z-index:2; border-right: 1px solid var(--border); background: rgba(255,255,255,0.72); }
.sidebar-header, .sidebar-footer { padding: 20px; }
.sidebar-header { border-bottom: 1px solid var(--border); }
.sidebar-footer { border-top: 1px solid var(--border); }
.logo { display:flex; align-items:center; gap:12px; margin-bottom:16px; }
.logo-img { width:38px; height:38px; border-radius: 12px; object-fit:cover; }
.logo-kicker { display:block; font-size:11px; color: var(--muted); letter-spacing:1.5px; text-transform: uppercase; }
.logo-text { display:block; font-size:18px; font-weight:700; color: var(--text); }
.new-chat-btn { width:100%; display:flex; align-items:center; justify-content:center; gap:8px; padding:12px 14px; border:none; border-radius:999px; cursor:pointer; color:#fff; background: linear-gradient(135deg, #8b1538, #a91f45); box-shadow: 0 12px 28px rgba(139,21,56,0.18); }
.new-chat-btn:hover { transform: translateY(-2px); }
.history-section { flex:1; overflow:auto; padding:18px 20px; }
.section-title { display:flex; align-items:center; gap:8px; font-size:12px; color: var(--muted); letter-spacing:1px; margin:0 0 12px; }
.history-list { display:flex; flex-direction:column; gap:10px; }
.history-item { display:flex; gap:12px; align-items:center; padding:12px; border-radius:16px; background: var(--panel-strong, #fffdf8); border:1px solid var(--border); cursor:pointer; transition: all .24s ease; }
.history-item:hover { transform: translateX(4px); box-shadow: 0 10px 26px rgba(15,23,42,0.06); }
.history-item.active { background: linear-gradient(135deg, #fff8e9, #fffdf8); border-color: rgba(201,169,98,0.24); }
.history-icon { width:32px; height:32px; border-radius: 12px; display:flex; align-items:center; justify-content:center; background: linear-gradient(135deg, #fff7ea, #f7ebd5); color: var(--accent-color); flex-shrink:0; }
.history-title { display:block; font-size:13px; font-weight:600; color: var(--text); white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.history-time { display:block; margin-top:3px; font-size:11px; color: var(--muted); }
.empty-history { text-align:center; padding:22px; color: var(--muted); font-size:13px; }
.tips-list { list-style:none; padding:0; margin:0; }
.tips-list li { position:relative; padding:6px 0 6px 16px; color: var(--muted); font-size:12px; line-height:1.5; }
.tips-list li::before { content:''; position:absolute; left:0; top:13px; width:6px; height:6px; border-radius:50%; background: var(--gold); }

.main-content { flex:1; min-width:0; z-index:1; display:flex; flex-direction:column; padding:20px; gap:16px; }
.hero-strip { border-radius:28px; padding:24px 28px; display:flex; justify-content:space-between; gap:24px; align-items:flex-end; background: rgba(255,255,255,0.82); border: 1px solid rgba(139,21,56,0.08); box-shadow: var(--shadow); }
.hero-eyebrow { margin:0 0 10px; color: var(--accent-color); font-size:12px; letter-spacing:2px; text-transform:uppercase; }
.hero-strip h1 { margin:0; font-size:clamp(26px, 4vw, 40px); line-height:1.1; }
.hero-strip p { margin:12px 0 0; max-width:720px; color: var(--muted); line-height:1.7; }
.hero-metrics { display:grid; grid-template-columns:repeat(3, minmax(0, 1fr)); gap:12px; min-width:360px; }
.hero-metrics > div { padding:14px 16px; border-radius:18px; border:1px solid var(--border); background: rgba(255,255,255,0.04); }
.hero-metrics strong { display:block; font-size:16px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.hero-metrics span { display:block; margin-top:4px; font-size:12px; color: var(--muted); }
.conversation-area { flex:1; display:flex; flex-direction:column; min-height:0; border-radius:28px; overflow:hidden; }
.welcome-section { flex:1; display:grid; place-items:center; padding:32px; }
.welcome-card { width:min(760px, 100%); padding:48px; text-align:center; position:relative; }
.welcome-badge { display:inline-flex; align-items:center; padding:8px 12px; margin-bottom:18px; border-radius:999px; border:1px solid rgba(214,174,103,0.25); background: rgba(214,174,103,0.1); color:#8b1538; font-size:12px; letter-spacing:0.08em; }
.welcome-icon { width:96px; height:96px; margin:0 auto 22px; border-radius:28px; background: linear-gradient(135deg, rgba(96, 165, 250, 0.85), rgba(147, 197, 253, 0.9)); display:grid; place-items:center; box-shadow: 0 18px 50px rgba(96, 165, 250, 0.20); }
.welcome-title { margin:0; font-size:clamp(28px, 4vw, 42px); color: var(--text); }
.welcome-subtitle { margin:14px auto 0; max-width:620px; color: var(--muted); line-height:1.7; }
.quick-actions { margin-top:34px; }
.quick-actions h4 { margin:0 0 16px; color:#374151; font-size:14px; font-weight:600; }
.action-grid { display:grid; grid-template-columns:repeat(2, minmax(0, 1fr)); gap:14px; }
.action-card { padding:20px; border-radius:20px; border:1px solid var(--border); background: rgba(255,255,255,0.03); color:inherit; cursor:pointer; display:grid; justify-items:center; gap:8px; transition: transform 0.22s ease, border-color 0.22s ease, background 0.22s ease; }
.action-card:hover { transform: translateY(-3px); border-color: rgba(214,174,103,0.5); background: rgba(255,255,255,0.06); }
.action-icon { width:52px; height:52px; border-radius:16px; background: rgba(214,174,103,0.12); color: var(--accent); display:grid; place-items:center; }
.action-title { font-size:15px; font-weight:600; }
.action-desc { color: var(--muted); font-size:12px; }
.chat-messages { flex:1; overflow-y:auto; padding:24px 28px 8px; }
.message { margin-bottom:18px; animation: fadeIn 0.35s ease both; }
@keyframes fadeIn { from { opacity:0; transform:translateY(8px); } to { opacity:1; transform:translateY(0); } }
.user-message, .ai-message { display:flex; gap:12px; align-items:flex-end; max-width:82%; }
.user-message { margin-left:auto; flex-direction:row-reverse; }
.ai-message { margin-right:auto; }
.message-avatar { width:40px; height:40px; border-radius:14px; display:grid; place-items:center; flex-shrink:0; }
.user-avatar { background: linear-gradient(135deg, #8b1538, #a91f45); color:#fff; }
.ai-avatar { background: rgba(255,255,255,0.05); border:1px solid var(--border); color:#8b1538; }
.message-content { display:flex; flex-direction:column; align-items:flex-end; }
.ai-message .message-content { align-items:flex-start; }
.message-bubble { padding:16px 18px; border-radius:18px; line-height:1.7; font-size:14px; box-shadow: 0 10px 24px rgba(15,23,42,0.04); border:1px solid var(--border); }
.user-bubble { background: linear-gradient(135deg, #8b1538, #a91f45); color:#fff; border-bottom-right-radius:6px; }
.ai-bubble { background: rgba(255,255,255,0.92); color: var(--text); border-bottom-left-radius:6px; }
.loading-indicator { display:flex; gap:8px; padding:4px 0; }
.loading-indicator .dot { width:8px; height:8px; border-radius:50%; background: var(--accent); animation: bounce 1.2s infinite ease-in-out both; }
.loading-indicator .dot:nth-child(2) { animation-delay:.16s; }
.loading-indicator .dot:nth-child(3) { animation-delay:.32s; }
@keyframes bounce { 0%, 80%, 100% { transform: scale(0.6); opacity:.5; } 40% { transform: scale(1); opacity:1; } }
.ai-image-result { margin-top:12px; }
.result-image { width:100%; max-width:100%; height:auto; display:block; border-radius:20px; border:1px solid var(--border); box-shadow: var(--shadow); }
.image-actions { display:flex; gap:10px; margin-top:12px; flex-wrap:wrap; }
.img-action-btn { height:38px; padding:0 14px; border-radius:12px; border:1px solid var(--border); background: rgba(255,255,255,0.92); color: var(--text); display:inline-flex; align-items:center; gap:8px; cursor:pointer; }
.img-action-btn:hover { border-color: rgba(214,174,103,0.45); color:#8b1538; }
.model-badge { margin-top:8px; display:inline-flex; align-items:center; gap:6px; padding:6px 12px; border-radius:999px; border:1px solid rgba(139,21,56,0.12); background: rgba(139,21,56,0.06); color:#8b1538; font-size:12px; }
.input-area { padding:0 28px 28px; }
.input-wrapper { max-width:920px; margin:0 auto; }
.input-container { position:relative; border-radius:26px; border:1px solid rgba(139,21,56,0.08); background: rgba(255,255,255,0.94); box-shadow: var(--shadow); overflow:hidden; }
.input-container:focus-within { border-color: rgba(139,21,56,0.24); box-shadow: 0 0 0 4px rgba(139,21,56,0.06), var(--shadow); }
.message-input { width:100%; min-height:68px; max-height:180px; padding:20px 74px 20px 22px; border:0; outline:0; background:transparent; resize:none; color: var(--text); font:inherit; font-size:15px; }
.message-input::placeholder { color:#9ca3af; }
.send-btn { position:absolute; right:14px; bottom:14px; width:44px; height:44px; border:0; border-radius:16px; background: linear-gradient(135deg, #8b1538, #c9a962); color:#fff; display:grid; place-items:center; cursor:pointer; }
.send-btn:hover:not(:disabled) { transform: translateY(-1px); }
.send-btn:disabled { opacity:0.45; cursor:not-allowed; }
.input-footer { display:flex; justify-content:space-between; gap:12px; padding:10px 4px 0; color: var(--muted); font-size:12px; }
@media (max-width: 1080px) { .sidebar { width:260px; } .hero-strip { flex-direction:column; align-items:start; } .hero-metrics { min-width:100%; width:100%; } }
@media (max-width: 768px) { .ai-design-page { flex-direction:column; } .sidebar { width:100%; } .history-section, .sidebar-footer { display:none; } .main-content { padding:14px; } .welcome-card { padding:34px 22px; } .action-grid { grid-template-columns:1fr; } .chat-messages { padding:18px 16px 0; } .input-area { padding:0 16px 16px; } .user-message, .ai-message { max-width:92%; } }
@media (max-width: 480px) { .hero-strip { padding:20px; } .hero-metrics { grid-template-columns:1fr; } .welcome-icon { width:84px; height:84px; } .message-bubble { padding:14px 16px; } .message-input { padding-right:64px; } }
</style>
