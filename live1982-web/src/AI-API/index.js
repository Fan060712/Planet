/**
 * 与 Cultural AiDesignView 的 import 路径一致；
 * 文生图/文案统一走后端 /ai/design，避免两次请求浪费：首次写入缓存，第二次读出 imageUrl。
 */
import { post } from '@/utils/api/request'

let lastDesign = null

export async function generateCultureDesign(culturalElement, style = '中国风', purpose = '海报') {
  const res = await post('/ai/design', {
    element: culturalElement || '演唱会元素',
    style: style || '中国风',
    palette: purpose || '默认',
    extraPrompt: `用途说明：${purpose}`,
  })
  if (res.code !== 200 || !res.data) {
    throw new Error(res.message || '生成失败')
  }
  lastDesign = res.data
  return {
    description: res.data.description || '',
    model: res.data.model || '',
    totalCalls: res.data.totalCalls || 0,
    remainingQuota: res.data.remainingQuota || 0,
  }
}

export async function generateJiangsuCultureImage(culturalElement, style = '中国风') {
  if (lastDesign?.imageUrl) {
    const cached = lastDesign
    lastDesign = null
    return { imageUrl: cached.imageUrl, model: cached.model || '' }
  }
  const res = await post('/ai/design', {
    element: culturalElement || '演唱会元素',
    style: style || '中国风',
    palette: '紫蓝舞台',
  })
  if (res.code !== 200 || !res.data) {
    throw new Error(res.message || '图像生成失败')
  }
  return { imageUrl: res.data.imageUrl, model: res.data.model || '' }
}
