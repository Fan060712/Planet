<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '@/utils/api'

const form = ref({ nickname: '', email: '', avatar: '' })
const loading = ref(false)

onMounted(async () => {
  const res = await authApi.getCurrentUser()
  if (res.code === 200 && res.data) {
    form.value.nickname = res.data.nickname || ''
    form.value.email = res.data.email || ''
    form.value.avatar = res.data.avatar || ''
  }
})

async function save() {
  loading.value = true
  try {
    const res = await authApi.updateCurrentUser(form.value)
    if (res.code === 200) {
      ElMessage.success('已保存')
      localStorage.setItem('nickname', res.data.nickname || '')
      if (res.data.avatar) localStorage.setItem('avatar', res.data.avatar)
    } else ElMessage.error(res.message || '保存失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="panel glass">
      <h2>个人中心</h2>
      <p class="muted">资料修改走 JWT 鉴权接口 <code>/auth/info</code>。</p>
      <el-form label-width="72px" class="form">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="头像 URL">
          <el-input v-model="form.avatar" placeholder="https://..." />
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="save">保存</el-button>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  padding: 100px 20px 80px;
  background: #0a0614;
}
.panel {
  max-width: 520px;
  margin: 0 auto;
  padding: 28px;
  border-radius: 16px;
}
.glass {
  background: rgba(20, 15, 45, 0.9);
  border: 1px solid rgba(129, 140, 248, 0.3);
}
h2 {
  margin: 0 0 8px;
  color: #fff;
}
.muted {
  color: #9ca3af;
  font-size: 14px;
  margin-bottom: 18px;
}
.form :deep(.el-form-item__label) {
  color: #d1d5db;
}
</style>
