<script setup>
import { nextTick, onMounted, onUnmounted, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userWorkApi } from '@/utils/api'

const activeTab = ref('discover')

const works = ref([])
const allWorks = ref([])
const loading = ref(false)
const allLoading = ref(false)
const hasMore = ref(true)
const allHasMore = ref(true)
const current = ref(1)
const allCurrent = ref(1)
const pageSize = 12

const publishing = ref(false)
const uploadProgress = ref(0)
const liking = ref(false)
const title = ref('')
const contentHtml = ref('')
const contentText = ref('')
const editorRef = ref(null)
const dragOver = ref(false)
const selectedFile = ref(null)
const previewUrl = ref('')
const previewInfo = ref('')
const sentinelRef = ref(null)
const allSentinelRef = ref(null)
const showDetail = ref(false)
const selectedWork = ref(null)
let myObserver = null
let allObserver = null

const currentUser = computed(() => ({
  nickname: localStorage.getItem('nickname') || '我',
  avatar: localStorage.getItem('avatar') || 'https://api.dicebear.com/7.x/avataaars/svg?seed=user',
}))

function switchTab(tab) {
  activeTab.value = tab
}

async function loadAllWorks(reset = false) {
  if (allLoading.value || (!allHasMore.value && !reset)) return
  allLoading.value = true
  const page = reset ? 1 : allCurrent.value
  const res = await userWorkApi.getAllWorks({ current: page, size: pageSize, sort: 'desc' })
  allLoading.value = false
  if (res.code !== 200) {
    ElMessage.error(res.message || '加载失败')
    return
  }
  const records = res.data?.records || []
  const total = Number(res.data?.total || 0)
  if (reset) allWorks.value = records
  else allWorks.value.push(...records)
  allHasMore.value = allWorks.value.length < total
  allCurrent.value = page + 1
}

async function loadMyWorks(reset = false) {
  if (loading.value || (!hasMore.value && !reset)) return
  loading.value = true
  const page = reset ? 1 : current.value
  const res = await userWorkApi.getMyWorks({ current: page, size: pageSize, sort: 'desc' })
  loading.value = false
  if (res.code !== 200) {
    ElMessage.error(res.message || '加载失败')
    return
  }
  const records = res.data?.records || []
  const total = Number(res.data?.total || 0)
  if (reset) works.value = records
  else works.value.push(...records)
  hasMore.value = works.value.length < total
  current.value = page + 1
}

function handleFile(file) {
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/gif'].includes(file.type)) {
    ElMessage.warning('仅支持 JPG/PNG/GIF')
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('单个文件不能超过 10MB')
    return
  }
  selectedFile.value = file
  previewUrl.value = URL.createObjectURL(file)
  const img = new Image()
  img.onload = () => {
    previewInfo.value = `${img.width} x ${img.height} · ${(file.size / 1024 / 1024).toFixed(2)}MB`
  }
  img.src = previewUrl.value
}

function onFileChange(event) {
  handleFile(event.target.files?.[0])
}

function onDrop(event) {
  event.preventDefault()
  dragOver.value = false
  handleFile(event.dataTransfer?.files?.[0])
}

function applyFormat(cmd) {
  document.execCommand(cmd, false, null)
  syncEditor()
}

function insertEmoji(emoji) {
  document.execCommand('insertText', false, emoji)
  syncEditor()
}

function syncEditor() {
  const html = (editorRef.value?.innerHTML || '').trim()
  const text = (editorRef.value?.innerText || '').trim()
  contentHtml.value = html
  contentText.value = text
}

async function cropCenterSquare() {
  if (!selectedFile.value) return
  const img = new Image()
  img.onload = async () => {
    const side = Math.min(img.width, img.height)
    const sx = Math.floor((img.width - side) / 2)
    const sy = Math.floor((img.height - side) / 2)
    const canvas = document.createElement('canvas')
    canvas.width = Math.min(1080, side)
    canvas.height = Math.min(1080, side)
    const ctx = canvas.getContext('2d')
    ctx.drawImage(img, sx, sy, side, side, 0, 0, canvas.width, canvas.height)
    canvas.toBlob((blob) => {
      if (!blob) return
      selectedFile.value = new File([blob], `crop-${Date.now()}.jpg`, { type: 'image/jpeg' })
      previewUrl.value = URL.createObjectURL(selectedFile.value)
      previewInfo.value = `${canvas.width} x ${canvas.height} · ${(blob.size / 1024 / 1024).toFixed(2)}MB`
      ElMessage.success('已裁剪为 1:1')
    }, 'image/jpeg', 0.9)
  }
  img.src = previewUrl.value
}

async function publish() {
  syncEditor()
  if (!selectedFile.value) return ElMessage.warning('请先上传图片')
  if (!title.value.trim()) return ElMessage.warning('请输入标题')
  if (!contentText.value) return ElMessage.warning('请输入正文')
  publishing.value = true
  uploadProgress.value = 0
  const res = await userWorkApi.create({
    file: selectedFile.value,
    title: title.value.trim(),
    contentHtml: contentHtml.value,
    contentText: contentText.value,
    onProgress: (v) => (uploadProgress.value = v),
  })
  publishing.value = false
  if (res.code !== 200) return ElMessage.error(res.message || '发布失败')
  ElMessage.success('发布成功')
  resetForm()
  await loadMyWorks(true)
  await loadAllWorks(true)
}

function resetForm() {
  title.value = ''
  contentHtml.value = ''
  contentText.value = ''
  selectedFile.value = null
  previewInfo.value = ''
  uploadProgress.value = 0
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  previewUrl.value = ''
  if (editorRef.value) editorRef.value.innerHTML = ''
}

async function remove(id) {
  await ElMessageBox.confirm('删除后不可恢复，确定删除该作品吗？', '二次确认', { type: 'warning' })
  const res = await userWorkApi.delete(id)
  if (res.code === 200) {
    ElMessage.success('已删除')
    await loadMyWorks(true)
    await loadAllWorks(true)
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 172800000) return '昨天'
  const m = `${d.getMonth() + 1}`.padStart(2, '0')
  const day = `${d.getDate()}`.padStart(2, '0')
  return `${m}-${day}`
}

function openDetail(item) {
  selectedWork.value = item
  showDetail.value = true
  document.body.style.overflow = 'hidden'
}

function closeDetail() {
  showDetail.value = false
  selectedWork.value = null
  document.body.style.overflow = ''
}

async function toggleLike(item, event) {
  if (event) event.stopPropagation()
  if (liking.value) return
  liking.value = true
  const wasLiked = item.liked
  item.liked = !wasLiked
  item.likeCount = (item.likeCount || 0) + (item.liked ? 1 : -1)
  try {
    const res = wasLiked ? await userWorkApi.unlike(item.id) : await userWorkApi.like(item.id)
    if (res.code !== 200) {
      item.liked = wasLiked
      item.likeCount = (item.likeCount || 0) + (wasLiked ? 1 : -1)
    }
  } catch {
    item.liked = wasLiked
    item.likeCount = (item.likeCount || 0) + (wasLiked ? 1 : -1)
  } finally {
    liking.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadAllWorks(true), loadMyWorks(true)])
  await nextTick()
  allObserver = new IntersectionObserver((entries) => {
    if (entries[0]?.isIntersecting && activeTab.value === 'discover') loadAllWorks()
  })
  if (allSentinelRef.value) allObserver.observe(allSentinelRef.value)
  myObserver = new IntersectionObserver((entries) => {
    if (entries[0]?.isIntersecting && activeTab.value === 'mine') loadMyWorks()
  })
  if (sentinelRef.value) myObserver.observe(sentinelRef.value)
})

onUnmounted(() => {
  if (allObserver) allObserver.disconnect()
  if (myObserver) myObserver.disconnect()
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
})
</script>

<template>
  <div class="community-page">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-icon">✦</div>
        <span class="brand-text">星星社区</span>
      </div>
      <nav class="nav-tabs">
        <button
          :class="['nav-btn', { active: activeTab === 'discover' }]"
          @click="switchTab('discover')"
        >
          <span class="nav-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2"/><path d="M12 8V12L14 14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
          </span>
          <span class="nav-label">发现</span>
          <span v-if="activeTab === 'discover'" class="nav-indicator"></span>
        </button>
        <button
          :class="['nav-btn', { active: activeTab === 'publish' }]"
          @click="switchTab('publish')"
        >
          <span class="nav-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
          </span>
          <span class="nav-label">发布</span>
          <span v-if="activeTab === 'publish'" class="nav-indicator"></span>
        </button>
        <button
          :class="['nav-btn', { active: activeTab === 'mine' }]"
          @click="switchTab('mine')"
        >
          <span class="nav-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2"/><circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/></svg>
          </span>
          <span class="nav-label">我的</span>
          <span v-if="activeTab === 'mine'" class="nav-indicator"></span>
        </button>
      </nav>
      <div class="sidebar-footer">
        <div class="user-mini">
          <img :src="currentUser.avatar" alt="" class="mini-avatar" />
          <span class="mini-name">{{ currentUser.nickname }}</span>
        </div>
      </div>
    </aside>

    <main class="main-content">
      <transition name="tab-fade" mode="out-in">
        <div :key="activeTab" class="tab-pane">
          <!-- 发现 -->
          <div v-if="activeTab === 'discover'">
            <header class="tab-header">
              <h2>发现精彩</h2>
              <p>看看其他星宝们分享了什么</p>
            </header>
            <div v-if="!allWorks.length && !allLoading" class="empty-state">
              <span class="empty-icon">🌌</span>
              <p>还没有人发布内容，快来第一个分享吧</p>
            </div>
            <div v-else class="feed-grid">
              <article v-for="item in allWorks" :key="item.id" class="post-card" @click="openDetail(item)">
                <div class="card-img-wrap">
                  <img :src="item.imageUrl" :alt="item.title" loading="lazy" />
                  <div class="img-overlay">
                    <span class="like-badge">❤ {{ item.likeCount || 0 }}</span>
                  </div>
                </div>
                <div class="card-body">
                  <p class="card-title">{{ item.title }}</p>
                  <p class="card-content" v-html="item.contentHtml"></p>
                  <div class="card-footer">
                    <div class="card-author">
                      <img :src="item.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=user'" alt="" class="author-avatar" />
                      <span class="author-name">{{ item.nickname || '用户' }}</span>
                    </div>
                    <button
                      :class="['like-btn', { liked: item.liked }]"
                      @click.stop="toggleLike(item, $event)"
                      :disabled="liking"
                    >
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" class="like-icon">
                        <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                      <span>{{ item.likeCount || 0 }}</span>
                    </button>
                  </div>
                </div>
              </article>
            </div>
            <div ref="allSentinelRef" class="sentinel">{{ allLoading ? '加载中...' : allHasMore ? '' : '' }}</div>
          </div>

          <!-- 发布 -->
          <div v-if="activeTab === 'publish'">
            <header class="tab-header">
              <h2>发布新内容</h2>
              <p>分享你与杰哥演唱会的故事</p>
            </header>
            <section class="publisher">
              <div
                class="upload-zone"
                :class="{ over: dragOver }"
                @dragover.prevent="dragOver = true"
                @dragleave.prevent="dragOver = false"
                @drop="onDrop"
              >
                <input class="hidden-input" type="file" accept="image/jpeg,image/png,image/gif" @change="onFileChange" />
                <div v-if="previewUrl" class="preview-wrap">
                  <img :src="previewUrl" alt="preview" />
                  <div class="meta">{{ previewInfo }}</div>
                  <button class="crop-btn" @click="cropCenterSquare">裁剪 1:1</button>
                </div>
                <div v-else class="placeholder">
                  <span class="placeholder-icon">📸</span>
                  <strong>拖拽图片到这里</strong>
                  <span>或点击上方选择文件（最大 10MB）</span>
                </div>
              </div>
              <div class="editor-panel">
                <input v-model="title" class="title-input" maxlength="100" placeholder="添加标题，吸引更多浏览..." />
                <div class="tool-row">
                  <button @click="applyFormat('bold')"><b>B</b></button>
                  <button @click="applyFormat('italic')"><i>I</i></button>
                  <button @click="applyFormat('insertUnorderedList')">• 列表</button>
                  <button @click="insertEmoji('✨')">✨</button>
                  <button @click="insertEmoji('🎤')">🎤</button>
                  <button @click="insertEmoji('❤️')">❤️</button>
                </div>
                <div
                  ref="editorRef"
                  class="editor"
                  contenteditable="true"
                  @input="syncEditor"
                  @blur="syncEditor"
                  data-placeholder="说点什么，支持换行和简单格式..."
                ></div>
                <div class="status-line">
                  <span>{{ contentText.length }}/2000</span>
                  <span v-if="publishing">上传中 {{ uploadProgress }}%</span>
                </div>
                <div v-if="publishing" class="progress">
                  <div class="bar" :style="{ width: `${uploadProgress}%` }"></div>
                </div>
                <button class="publish-btn" :disabled="publishing" @click="publish">
                  {{ publishing ? '发布中...' : '发布作品' }}
                </button>
              </div>
            </section>
          </div>

          <!-- 我的 -->
          <div v-if="activeTab === 'mine'">
            <header class="tab-header">
              <h2>我的作品</h2>
              <p>管理你发布过的所有内容</p>
            </header>
            <div v-if="!works.length && !loading" class="empty-state">
              <span class="empty-icon">📝</span>
              <p>你还没有发布过作品，去发布一条吧</p>
              <button class="goto-publish" @click="switchTab('publish')">去发布</button>
            </div>
            <div v-else class="feed-grid my-works">
              <article v-for="item in works" :key="item.id" class="post-card" @click="openDetail(item)">
                <div class="card-img-wrap">
                  <img :src="item.imageUrl" :alt="item.title" loading="lazy" />
                  <div class="img-overlay">
                    <span class="like-badge">❤ {{ item.likeCount || 0 }}</span>
                  </div>
                </div>
                <div class="card-body">
                  <p class="card-title">{{ item.title }}</p>
                  <p class="card-content" v-html="item.contentHtml"></p>
                  <div class="card-footer">
                    <div class="card-author">
                      <img :src="currentUser.avatar" alt="" class="author-avatar" />
                      <span class="author-name">{{ currentUser.nickname }}</span>
                    </div>
                    <button
                      :class="['like-btn', { liked: item.liked }]"
                      @click.stop="toggleLike(item, $event)"
                      :disabled="liking"
                    >
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" class="like-icon">
                        <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                      <span>{{ item.likeCount || 0 }}</span>
                    </button>
                  </div>
                  <button class="delete-btn" @click.stop="remove(item.id)">删除</button>
                </div>
              </article>
            </div>
            <div ref="sentinelRef" class="sentinel">{{ loading ? '加载中...' : hasMore ? '' : '' }}</div>
          </div>
        </div>
      </transition>
    </main>

    <!-- 作品详情卡片 -->
    <transition name="detail-fade">
      <div v-if="showDetail && selectedWork" class="detail-overlay" @click.self="closeDetail">
        <transition name="detail-slide" appear>
          <div class="detail-card">
            <button class="detail-close" @click="closeDetail">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
            </button>
            <div class="detail-image-wrap">
              <img :src="selectedWork.imageUrl" :alt="selectedWork.title" />
            </div>
            <div class="detail-body">
              <h2 class="detail-title">{{ selectedWork.title }}</h2>
              <div class="detail-content" v-html="selectedWork.contentHtml"></div>
              <div class="detail-footer">
                <div class="detail-author">
                  <img :src="selectedWork.avatar || currentUser.avatar" alt="" class="detail-avatar" />
                  <span class="detail-name">{{ selectedWork.nickname || currentUser.nickname }}</span>
                </div>
                <div class="detail-meta">
                  <button
                    :class="['like-btn detail-like-btn', { liked: selectedWork.liked }]"
                    @click.stop="toggleLike(selectedWork, $event)"
                    :disabled="liking"
                  >
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" class="like-icon">
                      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    </svg>
                    <span>{{ selectedWork.likeCount || 0 }}</span>
                  </button>
                  <span class="detail-time">{{ formatTime(selectedWork.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.community-page {
  min-height: 100vh;
  display: flex;
  background: #0d0d0d;
  color: #e8e8e8;
}

.sidebar {
  width: 220px;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  background: #141414;
  border-right: 1px solid #222;
  display: flex;
  flex-direction: column;
  z-index: 100;
  padding-top: 72px;
}

.brand {
  padding: 20px 20px 24px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid #222;
}

.brand-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff4d63, #ff2742);
  display: grid;
  place-items: center;
  font-size: 18px;
  color: #fff;
  flex-shrink: 0;
}

.brand-text {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.nav-tabs {
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.nav-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: none;
  border-radius: 12px;
  background: transparent;
  color: #888;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
  text-align: left;
  width: 100%;
}

.nav-btn:hover {
  background: #1f1f1f;
  color: #ccc;
}

.nav-btn.active {
  background: linear-gradient(135deg, rgba(255, 77, 99, 0.12), rgba(255, 39, 66, 0.08));
  color: #ff4d63;
  font-weight: 600;
}

.nav-icon {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  flex-shrink: 0;
}

.nav-indicator {
  position: absolute;
  right: 10px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #ff4d63;
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid #222;
}

.user-mini {
  display: flex;
  align-items: center;
  gap: 10px;
}

.mini-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.mini-name {
  font-size: 13px;
  color: #aaa;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main-content {
  flex: 1;
  margin-left: 220px;
  padding: 88px 32px 40px;
  max-width: 1100px;
}

.tab-pane {
  animation: paneIn 0.25s ease;
}

@keyframes paneIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.tab-header {
  margin-bottom: 24px;
}

.tab-header h2 {
  margin: 0;
  font-size: 26px;
  color: #fff;
  font-weight: 700;
}

.tab-header p {
  margin: 6px 0 0;
  color: #666;
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #555;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 15px;
  margin: 0 0 16px;
}

.goto-publish {
  border: none;
  border-radius: 999px;
  padding: 10px 24px;
  background: linear-gradient(90deg, #ff4d63, #ff2742);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  font-size: 14px;
}

.goto-publish:hover {
  opacity: 0.9;
}

.feed-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
}

.post-card {
  background: #1a1a1a;
  border-radius: 14px;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  border: 1px solid #222;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
}

.card-img-wrap {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 12;
  overflow: hidden;
  background: #222;
}

.card-img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.img-overlay {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  border-radius: 999px;
  padding: 4px 10px;
}

.like-badge {
  color: #fff;
  font-size: 12px;
  font-weight: 500;
}

.card-body {
  padding: 12px;
}

.card-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-content {
  margin: 0 0 10px;
  font-size: 13px;
  color: #999;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  flex: 1;
}

.author-avatar {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.author-name {
  font-size: 12px;
  color: #aaa;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.like-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: none;
  background: transparent;
  color: #666;
  font-size: 12px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 999px;
  transition: all 0.25s ease;
  flex-shrink: 0;
}

.like-btn:hover {
  background: rgba(255, 77, 99, 0.08);
  color: #ff4d63;
}

.like-btn.liked {
  color: #ff4d63;
}

.like-btn.liked .like-icon {
  fill: #ff4d63;
  animation: likePop 0.35s ease;
}

.like-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.like-icon {
  transition: transform 0.25s ease;
  flex-shrink: 0;
}

.like-btn:hover .like-icon {
  transform: scale(1.15);
}

.like-btn.liked .like-icon {
  transform: scale(1);
}

@keyframes likePop {
  0% { transform: scale(1); }
  30% { transform: scale(1.35); }
  60% { transform: scale(0.9); }
  100% { transform: scale(1); }
}

.card-time {
  font-size: 11px;
  color: #666;
}

.delete-btn {
  margin-top: 8px;
  border: none;
  border-radius: 8px;
  padding: 6px 14px;
  background: #2a2a2a;
  color: #ff4d63;
  font-size: 12px;
  cursor: pointer;
}

.delete-btn:hover {
  background: rgba(255, 77, 99, 0.12);
}

.publisher {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 16px;
}

.upload-zone, .editor-panel {
  background: #1a1a1a;
  border-radius: 16px;
}

.upload-zone {
  padding: 14px;
  border: 1px dashed #333;
  transition: border-color 0.2s, background 0.2s;
}

.upload-zone.over {
  border-color: #ff2442;
  background: #222;
}

.hidden-input {
  width: 100%;
  margin-bottom: 10px;
  color: #888;
  font-size: 13px;
}

.preview-wrap img {
  width: 100%;
  max-height: 320px;
  object-fit: cover;
  border-radius: 12px;
}

.meta {
  margin-top: 8px;
  color: #666;
  font-size: 12px;
}

.crop-btn {
  margin-top: 10px;
  border: none;
  border-radius: 999px;
  padding: 8px 12px;
  background: #2a2a2a;
  color: #ff4d63;
  cursor: pointer;
  font-size: 13px;
}

.crop-btn:hover {
  background: #333;
}

.placeholder {
  min-height: 280px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #555;
}

.placeholder-icon {
  font-size: 36px;
}

.placeholder strong {
  font-size: 15px;
  color: #777;
}

.placeholder span {
  font-size: 12px;
}

.editor-panel {
  padding: 14px;
}

.title-input {
  width: 100%;
  border: 1px solid #333;
  border-radius: 10px;
  padding: 10px 12px;
  font-size: 15px;
  background: #222;
  color: #e8e8e8;
  margin-bottom: 10px;
  outline: none;
}

.title-input:focus {
  border-color: #ff4d63;
}

.title-input::placeholder {
  color: #555;
}

.tool-row {
  display: flex;
  gap: 6px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.tool-row button {
  border: 1px solid #333;
  background: #222;
  border-radius: 8px;
  padding: 6px 10px;
  cursor: pointer;
  color: #aaa;
  font-size: 13px;
}

.tool-row button:hover {
  background: #2a2a2a;
  color: #fff;
}

.editor {
  min-height: 140px;
  max-height: 260px;
  overflow: auto;
  border: 1px solid #333;
  border-radius: 10px;
  padding: 10px;
  line-height: 1.65;
  background: #222;
  color: #e8e8e8;
  outline: none;
}

.editor:focus {
  border-color: #ff4d63;
}

.editor:empty::before {
  content: attr(data-placeholder);
  color: #555;
}

.status-line {
  margin: 8px 0;
  display: flex;
  justify-content: space-between;
  color: #666;
  font-size: 12px;
}

.progress {
  height: 6px;
  border-radius: 999px;
  overflow: hidden;
  background: #333;
  margin-bottom: 10px;
}

.bar {
  height: 100%;
  background: linear-gradient(90deg, #ff4d63, #ff2742);
  transition: width 0.2s;
}

.publish-btn {
  width: 100%;
  border: none;
  border-radius: 999px;
  height: 42px;
  background: linear-gradient(90deg, #ff4d63, #ff2742);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  font-size: 15px;
}

.publish-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.publish-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.sentinel {
  text-align: center;
  color: #444;
  padding: 20px 0;
  font-size: 13px;
}

.tab-fade-enter-active, .tab-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.tab-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.tab-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 900px) {
  .sidebar {
    width: 68px;
  }
  .brand-text, .nav-label, .sidebar-footer .mini-name {
    display: none;
  }
  .brand {
    justify-content: center;
    padding: 16px 10px;
  }
  .nav-btn {
    justify-content: center;
    padding: 12px;
  }
  .nav-indicator {
    display: none;
  }
  .main-content {
    margin-left: 68px;
    padding: 88px 16px 32px;
  }
  .publisher {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .feed-grid {
    grid-template-columns: 1fr;
  }
  .main-content {
    padding: 80px 12px 24px;
  }
}

.detail-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  backdrop-filter: blur(4px);
}

.detail-card {
  background: #1a1a1a;
  border-radius: 20px;
  max-width: 640px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.5);
  border: 1px solid #2a2a2a;
}

.detail-card::-webkit-scrollbar {
  width: 4px;
}

.detail-card::-webkit-scrollbar-thumb {
  background: #444;
  border-radius: 999px;
}

.detail-close {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  display: grid;
  place-items: center;
  cursor: pointer;
  z-index: 10;
  transition: background 0.2s;
}

.detail-close:hover {
  background: rgba(255, 77, 99, 0.8);
}

.detail-image-wrap {
  width: 100%;
  background: #222;
}

.detail-image-wrap img {
  width: 100%;
  display: block;
  object-fit: contain;
  max-height: 480px;
}

.detail-body {
  padding: 20px 24px;
}

.detail-title {
  margin: 0 0 10px;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  line-height: 1.3;
}

.detail-content {
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.8;
  color: #ccc;
  letter-spacing: 0.02em;
  word-break: break-word;
}

.detail-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid #2a2a2a;
}

.detail-author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.detail-name {
  font-size: 13px;
  color: #aaa;
  font-weight: 500;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #666;
}

.detail-like-btn {
  font-size: 14px;
  padding: 6px 12px;
}

.detail-time {
  color: #555;
}

.detail-fade-enter-active,
.detail-fade-leave-active {
  transition: opacity 0.35s ease;
}

.detail-fade-enter-from,
.detail-fade-leave-to {
  opacity: 0;
}

.detail-slide-enter-active {
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.4s ease;
}

.detail-slide-enter-from {
  transform: translateY(30px) scale(0.96);
  opacity: 0;
}

@media (max-width: 768px) {
  .detail-card {
    max-width: 100%;
    border-radius: 16px;
    margin: 0 8px;
  }
  .detail-body {
    padding: 16px;
  }
  .detail-title {
    font-size: 18px;
  }
  .detail-content {
    font-size: 14px;
    line-height: 1.7;
  }
  .detail-overlay {
    padding: 12px;
  }
}
</style>
