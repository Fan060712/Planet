<script setup>
/**
 * 首页 — 严格对齐《页面讲解文档(2)》《技术实现文档(2)》《项目展示大纲(2)》《作品介绍文档(2)》
 * 模块：轮播（图/视频）→ 演出概览（四维度数据）→ 演出精粹 → 巡演地图 → 演出动态（深度推荐 + 列表 + 分页加载）
 */
import { ref, computed, onMounted, onUnmounted, shallowRef, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { newsApi } from '@/utils/api/news'
import { fetchResourcePage } from '@/utils/api/resources'
import { fetchTourCities } from '@/utils/api/tour'
import { initMap, createLabelMarker, addMarkersToMap, destroyMap } from '@/utils/amap'

const router = useRouter()

/* ---------- 轮播：张杰演唱会视觉，含视频 + 图片，标题与描述 ---------- */
const carouselRef = ref(null)
const currentSlide = ref(0)
/** 文档 1.5：轮播支持视频 + 图片；首屏为演示视频（可改为自有演唱会宣传片 mp4） */
const carouselItems = [
  {
    type: 'imagevideo',
    src: '/images/首页图片1.jpg',
    title: '张杰勇敢飞 星星永相随',
  },
  {
    type: 'video',
    src: '/videos/首页视频1.mp4',
    title: '张杰 未·LIVE「开往1982」世界巡回演唱会',
    description: '2025年北京鸟巢12场连开，创造鸟巢个人演唱会连开记录！',
  },
  {
    type: 'video',
    src: '/videos/首页视频2.mp4',
    title: '2026 六度归巢 16场连开',
    description: '北京鸟巢 斗转星移 万平舞台',
  }, 
]

function handleCarouselChange(i) {
  currentSlide.value = i
}
function goToSlide(i) {
  currentSlide.value = i
  carouselRef.value?.setActiveItem?.(i)
}

/* ---------- 演出概览：巡演城市、演出场次、经典曲目、粉丝互动 ---------- */
const cityCount = ref(0)
const tourShowTotal = ref(0)
const songTotal = ref(0)
const newsTotal = ref(0)

const overviewStats = computed(() => [
  {
    key: 'cities',
    value: cityCount.value || '—',
    label: '巡演城市',
    desc: '世界巡演站点分布',
    icon: 'map',
  },
  {
    key: 'shows',
    value: '237',
    label: '演出场次',
    desc: '巡演总场次统计',
    icon: 'mic',
  },
  {
    key: 'songs',
    value: '200+',
    label: '经典曲目',
    desc: '现场演绎曲目库',
    icon: 'note',
  },
  {
    key: 'fans',
    value: '11.85亿',
    label: '粉丝互动',
    desc: '全平台粉丝互动总量',
    icon: 'heart',
  },
])

async function loadOverviewCounts() {
  const [citiesRes, tourRes, songRes, newsRes] = await Promise.all([
    fetchTourCities(),
    fetchResourcePage({ resType: 'tour', current: 1, size: 1 }),
    fetchResourcePage({ resType: 'song', current: 1, size: 1 }),
    newsApi.getList({ page: 1, size: 1 }),
  ])
  if (citiesRes.code === 200 && Array.isArray(citiesRes.data)) {
    cityCount.value = citiesRes.data.length
  }
  if (tourRes.code === 200 && tourRes.data?.total != null) tourShowTotal.value = tourRes.data.total
  if (songRes.code === 200 && songRes.data?.total != null) songTotal.value = songRes.data.total
  if (newsRes.code === 200 && newsRes.data?.total != null) newsTotal.value = newsRes.data.total
  if (citiesRes.code !== 200) {
    ElMessage.warning({
      message: citiesRes.message || '演出概览数据加载失败，请确认后端已启动',
      duration: 6000,
      showClose: true,
    })
  }
}

/* ---------- 演出精粹推荐：资源 API ---------- */
const highlightLoading = ref(false)
const highlightList = ref([])

async function loadHighlights() {
  highlightLoading.value = true
  try {
    const res = await fetchResourcePage({ resType: 'all', current: 1, size: 4 })
    if (res.code === 200 && res.data?.records?.length) {
      highlightList.value = res.data.records
    }
  } finally {
    highlightLoading.value = false
  }
}

/* ---------- 巡演地图 ---------- */
const mapBox = ref(null)
const mapInstance = shallowRef(null)
const mapLoading = ref(true)
const tourCities = ref([])
const selectedCity = ref(null)

async function bootMap() {
  mapLoading.value = true
  selectedCity.value = null
  try {
    if (!mapBox.value) return
    const { map, AMap } = await initMap(mapBox.value, {
      zoom: tourCities.value.length ? 4.2 : 4,
      center: [105, 32],
    })
    mapInstance.value = map
    const markers = tourCities.value.map((c) =>
      createLabelMarker(AMap, {
        position: [c.lng, c.lat],
        name: c.cityName,
        onClick: () => {
          selectedCity.value = c
        },
      }),
    )
    addMarkersToMap(map, markers)
  } catch (e) {
    console.warn(e)
    ElMessage.warning('地图加载失败，请检查网络或配置 VITE_AMAP_KEY')
  } finally {
    mapLoading.value = false
  }
}

/* ---------- 演出动态：深度推荐 + 列表 + 查看更多（分页） ---------- */
const newsLoading = ref(false)
const newsPage = ref(1)
const newsPageSize = 6
const newsList = ref([])
const newsTotalAll = ref(0)
const newsFinished = ref(false)
const detailVisible = ref(false)
const activeNews = ref(null)

async function fetchNewsPage(reset = false) {
  if (reset) {
    newsPage.value = 1
    newsList.value = []
    newsFinished.value = false
  }
  if (newsFinished.value && !reset) return
  newsLoading.value = true
  try {
    const res = await newsApi.getList({ page: newsPage.value, size: newsPageSize })
    if (res.code !== 200 || !res.data) return
    const records = res.data.records || []
    const total = res.data.total ?? 0
    newsTotalAll.value = total
    if (reset) newsList.value = records
    else newsList.value = [...newsList.value, ...records]

    const loadedAll = newsList.value.length >= total || records.length < newsPageSize
    if (loadedAll) {
      newsFinished.value = true
    } else {
      newsPage.value += 1
    }
  } finally {
    newsLoading.value = false
  }
}

function loadMoreNews() {
  if (!newsFinished.value && !newsLoading.value) fetchNewsPage(false)
}

const featuredNews = computed(() => newsList.value[0] || null)
const listNews = computed(() => newsList.value.slice(1))

function openNewsDetail(row) {
  activeNews.value = row
  detailVisible.value = true
}

function goResources() {
  router.push('/resources')
}

onMounted(async () => {
  const cr = await fetchTourCities()
  if (cr.code === 200 && Array.isArray(cr.data)) tourCities.value = cr.data
  await loadOverviewCounts()
  await loadHighlights()
  await fetchNewsPage(true)
  await nextTick()
  await bootMap()
})

onUnmounted(() => {
  destroyMap(mapInstance.value)
  mapInstance.value = null
})
</script>

<template>
  <div class="home-live1982">
    <!-- 装饰：灯光 / 音符 / 星空（文档 1.4 视觉元素） -->
    <div class="ambient ambient-stars" aria-hidden="true" />
    <div class="ambient ambient-beam" aria-hidden="true" />
    <div class="ambient ambient-notes" aria-hidden="true">
      <span>&#9834;</span><span>&#9835;</span><span>&#9834;</span>
    </div>

    <!-- 1. 轮播：Element Plus Carousel，视频 + 图片，悬停暂停（文档 1.2 / 1.3 / 1.5） -->
    <section class="block-hero">
      <el-carousel
        ref="carouselRef"
        height="100vh"
        :interval="5200"
        arrow="always"
        indicator-position="none"
        :pause-on-hover="true"
        @change="handleCarouselChange"
      >
        <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
          <div class="slide-bg">
            <div v-if="item.type === 'video'" class="slide-media slide-video">
              <video autoplay muted loop playsinline preload="metadata">
                <source :src="item.src" type="video/mp4" />
              </video>
            </div>
            <div v-else class="slide-media slide-image">
              <img :src="item.src" :alt="item.title" />
            </div>
            <div class="slide-scrim" />
            <div class="slide-caption">
              <p class="slide-kicker">张杰未·LIVE「开往1982」</p>
              <h1 class="slide-title">{{ item.title }}</h1>
              <p class="slide-desc">{{ item.description }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <div class="hero-indicators" role="tablist">
        <button
          v-for="(item, index) in carouselItems"
          :key="'ind-' + index"
          type="button"
          class="hero-dot"
          :class="{ active: currentSlide === index }"
          :aria-label="'第' + (index + 1) + '屏'"
          :aria-current="currentSlide === index"
          @click="goToSlide(index)"
        />
      </div>
    </section>

    <!-- 2. 演出概览：四维度数据（文档 1.2） -->
    <section class="block section-overview">
      <div class="shell">
        <header class="sec-head">
          <span class="sec-badge">演出概览</span>
          <h2 class="sec-title">张杰演唱会数据一览</h2>
          <p class="sec-lead">
            巡演城市、演出场次、经典曲目与粉丝互动维度展示
          </p>
        </header>
        <div class="stat-grid">
          <article
            v-for="s in overviewStats"
            :key="s.key"
            class="stat-tile"
            role="button"
            tabindex="0"
            @click="goResources"
            @keyup.enter="goResources"
          >
            <div :class="['stat-ico', 'ico-' + s.key]" aria-hidden="true">
              <template v-if="s.icon === 'map'">
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M21 10c0 7-9 13-9 13S3 17 3 10a9 9 0 1118 0z" stroke="currentColor" stroke-width="2"/><circle cx="12" cy="10" r="3" stroke="currentColor" stroke-width="2"/></svg>
              </template>
              <template v-else-if="s.icon === 'mic'">
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M12 14a3 3 0 003-3V5a3 3 0 10-6 0v6a3 3 0 003 3z" stroke="currentColor" stroke-width="2"/><path d="M19 10v1a7 7 0 01-14 0v-1M12 18v4M8 22h8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
              </template>
              <template v-else-if="s.icon === 'note'">
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M9 18V5l12-2v13" stroke="currentColor" stroke-width="2"/><circle cx="6" cy="18" r="3" stroke="currentColor" stroke-width="2"/><circle cx="18" cy="16" r="3" stroke="currentColor" stroke-width="2"/></svg>
              </template>
              <template v-else>
                <svg width="26" height="26" viewBox="0 0 24 24" fill="none"><path d="M20.84 4.61a5.5 5.5 0 00-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 00-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 000-7.78z" stroke="currentColor" stroke-width="2"/></svg>
              </template>
            </div>
            <div class="stat-body">
              <span class="stat-num">{{ s.value }}</span>
              <span class="stat-label">{{ s.label }}</span>
              <span class="stat-desc">{{ s.desc }}</span>
            </div>
          </article>
        </div>
      </div>
    </section>

    <!-- 3. 演出精粹推荐（文档 1.2 演出概览中的推荐；大纲/作品介绍「多维度内容」） -->
    <section class="block section-highlights">
      <div class="shell">
        <header class="sec-head">
          <span class="sec-badge">演出精粹</span>
          <h2 class="sec-title">推荐：巡演 · 曲目 · 舞台 · 主题</h2>
          <p class="sec-lead">从演唱会资源库拉取精选卡片，点击进入资源页浏览详情。</p>
        </header>
        <el-skeleton :loading="highlightLoading" animated :count="2" class="hl-skel">
          <template #template>
            <el-skeleton-item variant="image" style="width:100%;height:180px" />
          </template>
          <template #default>
            <div class="hl-grid">
              <router-link
                v-for="h in highlightList"
                :key="h.id"
                :to="{ path: '/resources', query: { type: h.resType } }"
                class="hl-card"
              >
                <div class="hl-cover-wrap">
                  <img :src="h.coverUrl" class="hl-cover" :alt="h.title" />
                  <span class="hl-tag">{{ h.resType }}</span>
                </div>
                <div class="hl-body">
                  <h3>{{ h.title }}</h3>
                  <p>{{ h.summary }}</p>
                </div>
              </router-link>
            </div>
          </template>
        </el-skeleton>
      </div>
    </section>

    <!-- 4. 巡演地图：点击标记 → 时间 / 场馆 / 特色（文档 1.2 / 1.3 / 大纲 3.2） -->
    <section class="block section-map">
      <div class="shell">
        <header class="sec-head">
          <span class="sec-badge">巡演地图</span>
          <h2 class="sec-title">交互式巡演地图</h2>
          <p class="sec-lead">基于地图 API 展示各站点；点击城市标记查看演出时间、场馆与舞台亮点。</p>
        </header>
        <div class="map-grid">
          <div class="map-frame">
            <div ref="mapBox" class="map-canvas" />
            <div v-if="mapLoading" class="map-loading">地图加载中…</div>
          </div>
          <aside class="map-side" v-if="selectedCity">
            <h3>{{ selectedCity.cityName }}</h3>
            <dl class="map-dl">
              <dt>演出时间</dt>
              <dd>{{ selectedCity.showTime }}</dd>
              <dt>演出场馆</dt>
              <dd>{{ selectedCity.venue }}</dd>
              <dt>特色舞台</dt>
              <dd>{{ selectedCity.highlight }}</dd>
            </dl>
            <el-button type="primary" plain @click="router.push('/resources')">查看巡演资源</el-button>
          </aside>
          <aside v-else class="map-side map-side--empty">
            <p>在地图上点击紫色标记，查看该城市演出详情。</p>
          </aside>
        </div>
      </div>
    </section>

    <!-- 5. 演出动态：深度推荐 + 列表 + 查看更多（文档 1.2 / 1.3） -->
    <section class="block section-news">
      <div class="shell">
        <header class="sec-head">
          <span class="sec-badge">演出动态</span>
          <h2 class="sec-title">最新演出资讯</h2>
          <p class="sec-lead">首条为深度推荐位；点击标题查看正文；「查看更多资讯」分页追加（对接 /news/page）。</p>
        </header>

        <div v-if="featuredNews" class="news-featured" @click="openNewsDetail(featuredNews)">
          <img :src="featuredNews.coverUrl || featuredNews.coverImage" class="nf-img" :alt="featuredNews.title" />
          <div class="nf-overlay" />
          <div class="nf-copy">
            <span class="nf-label">深度推荐</span>
            <h3>{{ featuredNews.title }}</h3>
            <p>{{ featuredNews.summary }}</p>
          </div>
        </div>

        <transition-group name="fade-list" tag="ul" class="news-list">
          <li v-for="n in listNews" :key="n.id" class="news-row" @click="openNewsDetail(n)">
            <span class="news-dot" aria-hidden="true" />
            <div class="news-main">
              <h4>{{ n.title }}</h4>
              <p>{{ n.summary }}</p>
            </div>
            <span class="news-more-ico">→</span>
          </li>
        </transition-group>

        <div class="news-actions">
          <el-button
            type="primary"
            :loading="newsLoading"
            :disabled="newsFinished"
            round
            @click="loadMoreNews"
          >
            {{ newsFinished ? '已加载全部资讯' : '查看更多资讯' }}
          </el-button>
        </div>
      </div>
    </section>

    <!-- 资讯详情 -->
    <el-dialog v-model="detailVisible" :title="activeNews?.title" width="min(640px, 92vw)" class="news-dialog" destroy-on-close>
      <div v-if="activeNews" class="news-detail">
        <img v-if="activeNews.coverUrl || activeNews.coverImage" :src="activeNews.coverUrl || activeNews.coverImage" class="nd-img" alt="" />
        <p class="nd-summary">{{ activeNews.summary }}</p>
        <div class="nd-html" v-html="activeNews.content || '<p>暂无正文</p>'" />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
/* 文档 1.4：紫 / 蓝 / 黑沉浸氛围 */
.home-live1982 {
  --ink: #07040f;
  --violet: #6d28d9;
  --violet2: #4c1d95;
  --blue: #2563eb;
  --blue2: #1d4ed8;
  --text: #e2e8f0;
  --muted: #94a3b8;
  background: var(--ink);
  color: var(--text);
  position: relative;
  overflow-x: hidden;
}

.ambient {
  pointer-events: none;
  position: fixed;
  z-index: 0;
}
.ambient-stars {
  inset: 0;
  background-image: radial-gradient(1.5px 1.5px at 10% 20%, rgba(255, 255, 255, 0.35), transparent),
    radial-gradient(1px 1px at 30% 70%, rgba(255, 255, 255, 0.2), transparent),
    radial-gradient(1.5px 1.5px at 80% 40%, rgba(167, 139, 250, 0.4), transparent);
  opacity: 0.45;
}
.ambient-beam {
  top: -20%;
  left: 20%;
  width: 40%;
  height: 80%;
  background: linear-gradient(115deg, rgba(109, 40, 217, 0.15), transparent 60%);
  filter: blur(40px);
}
.ambient-notes {
  right: 6%;
  bottom: 18%;
  font-size: 2.5rem;
  color: rgba(167, 139, 250, 0.12);
  display: flex;
  gap: 1.5rem;
  font-family: Georgia, serif;
}

.block-hero {
  position: relative;
  z-index: 1;
}
.slide-bg {
  position: relative;
  height: 100vh;
  overflow: hidden;
}
.slide-media {
  position: absolute;
  inset: 0;
}
.slide-video video,
.slide-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(1.05) brightness(0.55);
}
.slide-scrim {
  position: absolute;
  inset: 0;
  background: linear-gradient(105deg, rgba(7, 4, 15, 0.88) 0%, rgba(76, 29, 149, 0.35) 42%, rgba(37, 99, 235, 0.12) 100%);
}
.slide-caption {
  position: absolute;
  left: 6%;
  bottom: 14%;
  max-width: min(560px, 90vw);
  z-index: 2;
}
.slide-kicker {
  margin: 0 0 0.5rem;
  font-size: 0.75rem;
  letter-spacing: 0.25em;
  text-transform: uppercase;
  color: #c4b5fd;
}
.slide-title {
  margin: 0 0 0.75rem;
  font-size: clamp(1.75rem, 4.5vw, 3rem);
  font-weight: 800;
  line-height: 1.15;
  text-shadow: 0 4px 24px rgba(0, 0, 0, 0.5);
}
.slide-desc {
  margin: 0;
  font-size: clamp(0.95rem, 2vw, 1.1rem);
  line-height: 1.65;
  color: rgba(226, 232, 240, 0.92);
}

.hero-indicators {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.75rem;
  z-index: 3;
  padding: 0.75rem 1.5rem;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 25px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}
.hero-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.3);
  background: transparent;
  padding: 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  position: relative;
  overflow: hidden;
}
.hero-dot::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  transition: left 0.5s ease;
}
.hero-dot:hover::before {
  left: 100%;
}
.hero-dot:hover {
  transform: scale(1.2);
  border-color: rgba(255, 255, 255, 0.8);
  box-shadow: 0 0 12px rgba(106, 137, 204, 0.4);
}
.hero-dot.active {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  border-color: rgba(255, 255, 255, 0.9);
  transform: scale(1.3);
  box-shadow: 0 0 16px rgba(59, 130, 246, 0.6);
}
.hero-dot.active::before {
  left: 100%;
  transition: left 0.5s ease;
}

.block {
  position: relative;
  z-index: 1;
  padding: 4.5rem 1.25rem;
}
.section-overview {
  background: linear-gradient(180deg, #0a0614 0%, #10061f 100%);
}
.section-highlights {
  background: radial-gradient(ellipse 80% 50% at 50% 0%, rgba(109, 40, 217, 0.18), transparent 55%), #0a0614;
}
.section-map {
  background: linear-gradient(180deg, #0c0718 0%, #080512 100%);
}
.section-news {
  background: linear-gradient(180deg, #0a0614 0%, #05030a 100%);
  padding-bottom: 5rem;
}

.shell {
  max-width: 1120px;
  margin: 0 auto;
}
.sec-head {
  margin-bottom: 2rem;
}
.sec-badge {
  display: inline-block;
  padding: 0.2rem 0.75rem;
  border-radius: 999px;
  font-size: 0.7rem;
  letter-spacing: 0.12em;
  color: #ddd6fe;
  border: 1px solid rgba(167, 139, 250, 0.45);
  margin-bottom: 0.6rem;
}
.sec-title {
  margin: 0 0 0.5rem;
  font-size: clamp(1.5rem, 3vw, 2rem);
  font-weight: 800;
  color: #f8fafc;
}
.sec-lead {
  margin: 0;
  max-width: 52rem;
  color: var(--muted);
  line-height: 1.65;
  font-size: 0.95rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}
.stat-tile {
  display: flex;
  gap: 1rem;
  padding: 1.35rem 1.25rem;
  border-radius: 1rem;
  background: linear-gradient(145deg, rgba(30, 27, 64, 0.95), rgba(15, 10, 31, 0.88));
  border: 1px solid rgba(129, 140, 248, 0.22);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}
.stat-tile:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px rgba(37, 99, 235, 0.12);
  border-color: rgba(167, 139, 250, 0.45);
}
.stat-ico {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  color: #e9d5ff;
}
.ico-cities {
  background: linear-gradient(135deg, #5b21b6, #1d4ed8);
}
.ico-shows {
  background: linear-gradient(135deg, #4c1d95, #6d28d9);
}
.ico-songs {
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
}
.ico-fans {
  background: linear-gradient(135deg, #831843, #6d28d9);
}
.stat-num {
  display: block;
  font-size: 1.85rem;
  font-weight: 800;
  color: #f1f5f9;
  line-height: 1.1;
}
.stat-label {
  display: block;
  font-weight: 600;
  margin: 0.35rem 0 0.2rem;
  color: #e2e8f0;
}
.stat-desc {
  font-size: 0.8rem;
  color: var(--muted);
  line-height: 1.45;
}

.hl-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 1.25rem;
}
.hl-card {
  text-decoration: none;
  color: inherit;
  border-radius: 1rem;
  overflow: hidden;
  background: rgba(17, 12, 36, 0.92);
  border: 1px solid rgba(99, 102, 241, 0.25);
  transition: transform 0.2s, border-color 0.2s;
}
.hl-card:hover {
  transform: translateY(-4px);
  border-color: rgba(129, 140, 248, 0.55);
}
.hl-cover-wrap {
  position: relative;
  height: 160px;
}
.hl-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hl-tag {
  position: absolute;
  left: 10px;
  top: 10px;
  font-size: 0.65rem;
  padding: 0.15rem 0.5rem;
  border-radius: 999px;
  background: rgba(15, 10, 31, 0.75);
  color: #c7d2fe;
  text-transform: uppercase;
  letter-spacing: 0.06em;
}
.hl-body {
  padding: 0.85rem 1rem 1.1rem;
}
.hl-body h3 {
  margin: 0 0 0.35rem;
  font-size: 1rem;
  color: #f1f5f9;
}
.hl-body p {
  margin: 0;
  font-size: 0.82rem;
  color: var(--muted);
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.map-grid {
  display: grid;
  grid-template-columns: 1fr minmax(240px, 300px);
  gap: 1.25rem;
  align-items: stretch;
}
@media (max-width: 900px) {
  .map-grid {
    grid-template-columns: 1fr;
  }
}
.map-frame {
  position: relative;
  border-radius: 1rem;
  overflow: hidden;
  min-height: 400px;
  border: 1px solid rgba(99, 102, 241, 0.35);
}
.map-canvas {
  width: 100%;
  height: 400px;
}
.map-loading {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(7, 4, 15, 0.65);
  color: #e2e8f0;
}
.map-side {
  padding: 1.25rem;
  border-radius: 1rem;
  background: rgba(20, 15, 45, 0.9);
  border: 1px solid rgba(129, 140, 248, 0.28);
}
.map-side--empty {
  display: flex;
  align-items: center;
  color: var(--muted);
  font-size: 0.9rem;
}
.map-side h3 {
  margin: 0 0 1rem;
  color: #ede9fe;
}
.map-dl {
  margin: 0 0 1rem;
  display: grid;
  grid-template-columns: 5.5rem 1fr;
  gap: 0.35rem 0.75rem;
  font-size: 0.88rem;
}
.map-dl dt {
  color: #a5b4fc;
  font-weight: 600;
}
.map-dl dd {
  margin: 0;
  color: #e2e8f0;
}

.news-featured {
  position: relative;
  border-radius: 1.25rem;
  overflow: hidden;
  min-height: 280px;
  margin-bottom: 1.75rem;
  cursor: pointer;
  border: 1px solid rgba(99, 102, 241, 0.3);
}
.nf-img {
  width: 100%;
  height: 100%;
  min-height: 280px;
  object-fit: cover;
  display: block;
  filter: brightness(0.55);
}
.nf-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(7, 4, 15, 0.92) 0%, rgba(76, 29, 149, 0.25) 55%, transparent);
}
.nf-copy {
  position: absolute;
  left: 0;
  bottom: 0;
  padding: 1.75rem 1.5rem;
  max-width: min(560px, 92%);
}
.nf-label {
  display: inline-block;
  padding: 0.2rem 0.65rem;
  border-radius: 999px;
  font-size: 0.7rem;
  background: rgba(37, 99, 235, 0.35);
  color: #bfdbfe;
  margin-bottom: 0.5rem;
}
.nf-copy h3 {
  margin: 0 0 0.5rem;
  font-size: clamp(1.25rem, 3vw, 1.75rem);
  color: #fff;
}
.nf-copy p {
  margin: 0;
  color: rgba(226, 232, 240, 0.9);
  line-height: 1.55;
  font-size: 0.92rem;
}

.news-list {
  list-style: none;
  margin: 0 0 1.5rem;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
}
.news-row {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 1rem 1.1rem;
  border-radius: 0.85rem;
  background: rgba(17, 12, 36, 0.75);
  border: 1px solid rgba(99, 102, 241, 0.15);
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}
.news-row:hover {
  background: rgba(30, 27, 64, 0.85);
  border-color: rgba(129, 140, 248, 0.35);
}
.news-dot {
  width: 8px;
  height: 8px;
  margin-top: 0.45rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #a78bfa, #38bdf8);
  flex-shrink: 0;
}
.news-main {
  flex: 1;
  min-width: 0;
}
.news-main h4 {
  margin: 0 0 0.25rem;
  font-size: 1rem;
  color: #f1f5f9;
}
.news-main p {
  margin: 0;
  font-size: 0.85rem;
  color: var(--muted);
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.news-more-ico {
  color: #a78bfa;
  font-size: 1.1rem;
  flex-shrink: 0;
}

.news-actions {
  display: flex;
  justify-content: center;
}

.fade-list-enter-active,
.fade-list-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.fade-list-enter-from,
.fade-list-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

.news-detail .nd-img {
  width: 100%;
  max-height: 220px;
  object-fit: cover;
  border-radius: 0.5rem;
  margin-bottom: 1rem;
}
.nd-summary {
  color: var(--muted);
  line-height: 1.6;
}
.nd-html {
  margin-top: 1rem;
  line-height: 1.7;
  color: #e2e8f0;
}
.nd-html :deep(p) {
  margin: 0.5rem 0;
}

:deep(.el-carousel__arrow) {
  background: rgba(15, 10, 31, 0.55);
  border: 1px solid rgba(167, 139, 250, 0.35);
}
:deep(.el-carousel__arrow:hover) {
  background: rgba(109, 40, 217, 0.65);
}
</style>
