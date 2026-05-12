import { del, get, postForm, post } from './request'

export function fetchMyWorks(params) {
  return get('/works', params)
}

export function fetchAllWorks(params) {
  return get('/works/all', params)
}

export function saveWork({ file, title, contentHtml, contentText, onProgress }) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append(
    'data',
    new Blob([JSON.stringify({ title, contentHtml, contentText })], { type: 'application/json' }),
  )
  return postForm('/works', formData, { onProgress })
}

export function deleteWork(id) {
  return del(`/works/${id}`)
}

export function likeWork(id) {
  return post(`/works/${id}/like`, {})
}

export function unlikeWork(id) {
  return post(`/works/${id}/unlike`, {})
}

export function fetchLikeStatus(id) {
  return get(`/works/${id}/like-status`)
}
