<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchResourcePage } from '@/utils/api/resources'

const route = useRoute()
const resType = ref('all')
const keyword = ref('')
const currentPage = ref(1)
const pageSize = 9
const total = ref(0)
const records = ref([])

async function load() {
  const res = await fetchResourcePage({
    resType: resType.value,
    current: currentPage.value,
    size: pageSize,
    keyword: keyword.value || undefined,
  })
  if (res.code === 200 && res.data) {
    records.value = res.data.records || []
    total.value = res.data.total || 0
  }
}

onMounted(() => {
  const q = route.query.type
  if (typeof q === 'string' && ['tour', 'song', 'stage', 'theme', 'all'].includes(q)) {
    resType.value = q
  }
  load()
})
watch([resType, currentPage], load)

function onTypeChange() {
  currentPage.value = 1
  load()
}

function search() {
  currentPage.value = 1
  load()
}
</script>

<template>
  <div class="page">
    <div class="inner">
      <header class="head">
        <h1>演唱会资源</h1>
        <p>巡演 / 曲目 / 舞台 / 主题 分类浏览</p>
        <div class="toolbar">
          <el-radio-group v-model="resType" size="small" @change="onTypeChange">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="tour">巡演</el-radio-button>
            <el-radio-button label="song">曲目</el-radio-button>
            <el-radio-button label="stage">舞台</el-radio-button>
            <el-radio-button label="theme">主题</el-radio-button>
          </el-radio-group>
          <el-input v-model="keyword" placeholder="关键词" clearable class="kw" @keyup.enter="search" />
          <el-button type="primary" @click="search">搜索</el-button>
        </div>
      </header>
      <div class="grid">
        <article v-for="r in records" :key="r.id" class="card glass">
          <img :src="r.coverUrl" class="cover" :alt="r.title" />
          <div class="body">
            <span class="tag">{{ r.resType }}</span>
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
  background: #0a0614;
}
.inner {
  max-width: 1100px;
  margin: 0 auto;
}
.head h1 {
  margin: 0 0 8px;
  color: #fff;
}
.head p {
  color: #9ca3af;
  margin-bottom: 16px;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.kw {
  max-width: 220px;
}
.grid {
  margin-top: 22px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
}
.card {
  border-radius: 14px;
  overflow: hidden;
  border: 1px solid rgba(129, 140, 248, 0.25);
}
.cover {
  width: 100%;
  height: 150px;
  object-fit: cover;
}
.body {
  padding: 12px 14px 16px;
}
.tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(99, 102, 241, 0.25);
  color: #c7d2fe;
}
h3 {
  margin: 8px 0 6px;
  color: #f9fafb;
  font-size: 16px;
}
p {
  margin: 0;
  color: #9ca3af;
  font-size: 13px;
  line-height: 1.5;
}
.pager {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}
.glass {
  background: rgba(18, 14, 40, 0.92);
}
</style>
