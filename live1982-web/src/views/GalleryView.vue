<script setup>
import { onMounted, ref } from 'vue'
import { fetchGallery } from '@/utils/api/gallery'

const items = ref([])

onMounted(async () => {
  const res = await fetchGallery()
  if (res.code === 200 && Array.isArray(res.data)) items.value = res.data
})
</script>

<template>
  <div class="page">
    <div class="inner">
      <h1>图库</h1>
      <p class="lead">舞台、主题与现场视觉素材墙。</p>
      <div class="grid">
        <figure v-for="(it, i) in items" :key="i" class="tile">
          <img :src="it.url" :alt="it.title" />
          <figcaption>{{ it.title }} · {{ it.category }}</figcaption>
        </figure>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  padding: 96px 18px 72px;
  background: #0a0614;
}
.inner {
  max-width: 1100px;
  margin: 0 auto;
}
h1 {
  color: #fff;
  margin: 0 0 8px;
}
.lead {
  color: #9ca3af;
  margin-bottom: 22px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}
.tile {
  margin: 0;
  border-radius: 14px;
  overflow: hidden;
  background: rgba(20, 15, 45, 0.95);
  border: 1px solid rgba(129, 140, 248, 0.25);
}
img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  display: block;
}
figcaption {
  padding: 10px 12px;
  font-size: 13px;
  color: #d1d5db;
}
</style>
