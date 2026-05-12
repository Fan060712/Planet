import { get, post, put, removeToken, setToken } from './request'

export async function login(payload) {
  const res = await post('/auth/login', payload)
  if (res.code === 200 && res.data?.token) {
    setToken(res.data.token)
    const u = res.data.user || {}
    localStorage.setItem('username', u.username || '')
    localStorage.setItem('nickname', u.nickname || u.username || '')
    if (u.avatar) localStorage.setItem('avatar', u.avatar)
  }
  return res
}

export async function register(payload) {
  return post('/auth/register', payload)
}

export async function fetchProfile() {
  return get('/auth/info')
}

export async function updateProfile(payload) {
  return put('/auth/info', payload)
}

export function logoutLocal() {
  removeToken()
}
