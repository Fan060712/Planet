<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

/** 背景轮播：来自 public/images（image2.zip 解压后复制），约 2s 切换，与正文区深色遮罩保证可读性 */
const BG_INTERVAL_MS = 2000
const slides = [
  '/images/artist-bg-01.jpg',
  '/images/artist-bg-02.jpg',
  '/images/artist-bg-03.jpg',
  '/images/artist-bg-04.jpg',
  '/images/artist-bg-05.jpg',
  '/images/artist-bg-06.jpg',
  '/images/artist-bg-07.jpg',
]

const current = ref(0)
let timer

onMounted(() => {
  timer = window.setInterval(() => {
    current.value = (current.value + 1) % slides.length
  }, BG_INTERVAL_MS)
})

onUnmounted(() => {
  if (timer != null) window.clearInterval(timer)
})
</script>

<template>
  <div class="page">
    <div class="page-bg" aria-hidden="true">
      <transition name="bgfade">
        <img :key="current" :src="slides[current]" class="bg-img" alt="" />
      </transition>
    </div>
    <div class="page-scrim" aria-hidden="true" />
    <div class="inner">
      <h1>张杰 · 人物与舞台</h1>
      <p class="lead">本页为静态讲解内容，对应文档「张杰人物介绍页面」结构。</p>
      <section class="block">
        <h2>音乐历程</h2>
        <p>
          从选秀出道到「未·LIVE」系列巡演，张杰以扎实唱功与稳定现场著称，作品涵盖流行、影视 OST
          与实验性舞台合作。
        </p>
      </section>
      <section class="block">
        <h2>代表作品</h2>
        <ul>
          <li>《这，就是爱》《天下》《逆战》等广为传唱的金曲</li>
          <li>多首影视歌曲与晚会现场版本</li>
        </ul>
      </section>
      <section class="block">
        <h2>舞台成就</h2>
        <p>大型体育馆巡演、沉浸式舞美与乐队编制现场，形成鲜明的「未·LIVE」品牌演出体验。</p>
      </section>
    </div>
  </div>
</template>

<style scoped>
.page {
  position: relative;
  min-height: 100vh;
  padding: 96px 18px 72px;
  overflow: hidden;
  background: #0a0614;
}

.page-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.bg-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.42;
  filter: saturate(1.05);
}

/* 与全站紫蓝沉浸风一致，压暗背景保证正文对比度 */
.page-scrim {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background: linear-gradient(
      165deg,
      rgba(7, 4, 15, 0.88) 0%,
      rgba(15, 10, 40, 0.82) 45%,
      rgba(7, 4, 15, 0.9) 100%
    ),
    radial-gradient(ellipse 90% 70% at 50% 20%, rgba(76, 29, 149, 0.22), transparent 55%);
}

.inner {
  position: relative;
  z-index: 2;
  max-width: 720px;
  margin: 0 auto;
  color: #d1d5db;
  line-height: 1.75;
}

h1 {
  color: #fff;
  margin: 0 0 8px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.45);
}
.lead {
  color: #cbd5e1;
  margin-bottom: 28px;
  text-shadow: 0 1px 12px rgba(0, 0, 0, 0.4);
}
.block {
  margin-bottom: 22px;
  padding: 18px 20px;
  border-radius: 14px;
  background: rgba(24, 19, 52, 0.92);
  border: 1px solid rgba(129, 140, 248, 0.28);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}
h2 {
  margin: 0 0 10px;
  font-size: 18px;
  color: #e9d5ff;
}
ul {
  margin: 0;
  padding-left: 18px;
}

/* 轮播淡入淡出：新旧图叠化，时长略短于 2s 间隔避免拖沓 */
.bgfade-enter-active,
.bgfade-leave-active {
  transition: opacity 0.75s ease-in-out;
}
.bgfade-enter-from,
.bgfade-leave-to {
  opacity: 0;
}
.bgfade-enter-to,
.bgfade-leave-from {
  opacity: 0.42;
}
</style>
