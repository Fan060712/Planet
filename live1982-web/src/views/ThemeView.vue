<script setup>
import { onMounted, ref, watch } from 'vue'
import { fetchResourcePage } from '@/utils/api/resources'

const currentPage = ref(1)
const pageSize = 12
const total = ref(0)
const records = ref([])

async function load() {
  const res = await fetchResourcePage({
    resType: 'theme',
    current: currentPage.value,
    size: pageSize,
  })
  if (res.code === 200 && res.data) {
    records.value = res.data.records || []
    total.value = res.data.total || 0
  }
}

onMounted(load)
watch(currentPage, load)
</script>

<template>
  <div class="page">
    <div class="inner">
      <h1>演唱会主题</h1>
      <p class="lead">舞台设计、视觉概念、灯光与服装风格等内容聚合（资源类型 <code>theme</code>）。</p>
      <div class="grid">
        <article v-for="r in records" :key="r.id" class="card">
          <img :src="r.coverUrl" alt="" />
          <div class="body">
            <h3>{{ r.title }}</h3>
            <p>{{ r.summary }}</p>
          </div>
        </article>
      </div>
      <div class="pager">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  padding: 96px 18px 72px;
  background: radial-gradient(circle at top, rgba(91, 33, 182, 0.25), #0a0614 55%);
}
.inner {
  max-width: 1000px;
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
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}
.card {
  border-radius: 14px;
  overflow: hidden;
  background: rgba(20, 15, 45, 0.95);
  border: 1px solid rgba(167, 139, 250, 0.35);
}
img {
  width: 100%;
  height: 140px;
  object-fit: cover;
}
.body {
  padding: 12px 14px 16px;
}
h3 {
  margin: 0 0 6px;
  color: #f3f4f6;
  font-size: 15px;
}
p {
  margin: 0;
  color: #9ca3af;
  font-size: 13px;
}
.pager {
  margin-top: 22px;
  display: flex;
  justify-content: center;
}
</style>
