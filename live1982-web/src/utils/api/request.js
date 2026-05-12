/** 开发环境走 Vite 代理；生产环境直连后端 8081 端口 */
function getBaseUrl() {
  if (import.meta.env.VITE_API_BASE_URL) {
    return import.meta.env.VITE_API_BASE_URL
  }
  if (import.meta.env.DEV) {
    return '/api'
  }
  return 'http://8.163.64.191:8081/api'
}

const BASE_URL = getBaseUrl()

const TOKEN_KEY = 'auth_token'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem('isLogin', 'true')
  }
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem('isLogin')
  localStorage.removeItem('username')
  localStorage.removeItem('nickname')
  localStorage.removeItem('avatar')
}

export async function request(url, options = {}) {
  const token = getToken()
  const defaultOptions = {
    headers: {
      'Content-Type': 'application/json',
    },
  }
  if (token) {
    defaultOptions.headers.Authorization = `Bearer ${token}`
  }
  const merged = {
    ...defaultOptions,
    ...options,
    headers: { ...defaultOptions.headers, ...options.headers },
  }
  try {
    const response = await fetch(`${BASE_URL}${url}`, merged)
    const text = await response.text()
    let data
    try {
      data = text ? JSON.parse(text) : {}
    } catch {
      return {
        code: response.status || 500,
        message:
          response.status === 502 || response.status === 503
            ? '无法连接后端，请先在 live1982-backend 目录执行 mvn spring-boot:run（默认端口 8080）'
            : '服务返回非 JSON，请检查接口与代理配置',
        data: null,
      }
    }
    if (response.status === 401) {
      removeToken()
      if (!url.startsWith('/auth/login')) {
        window.location.href = '/login'
      }
    }
    return data
  } catch (e) {
    console.error(e)
    return {
      code: 500,
      message: '网络请求失败：请确认后端已启动（http://localhost:8080/api）',
      data: null,
    }
  }
}

export function get(url, params = {}) {
  const qs = Object.keys(params)
    .filter((k) => params[k] !== undefined && params[k] !== null && params[k] !== '')
    .map((k) => `${encodeURIComponent(k)}=${encodeURIComponent(params[k])}`)
    .join('&')
  const full = qs ? `${url}?${qs}` : url
  return request(full, { method: 'GET' })
}

export function post(url, body = {}) {
  return request(url, { method: 'POST', body: JSON.stringify(body) })
}

export function postForm(url, formData, { onProgress } = {}) {
  const token = getToken()
  return new Promise((resolve) => {
    const xhr = new XMLHttpRequest()
    xhr.open('POST', `${BASE_URL}${url}`)
    if (token) xhr.setRequestHeader('Authorization', `Bearer ${token}`)
    xhr.upload.onprogress = (e) => {
      if (!onProgress || !e.lengthComputable) return
      onProgress(Math.round((e.loaded * 100) / e.total))
    }
    xhr.onload = () => {
      try {
        resolve(xhr.responseText ? JSON.parse(xhr.responseText) : {})
      } catch {
        resolve({ code: xhr.status || 500, message: '服务返回非 JSON', data: null })
      }
    }
    xhr.onerror = () => resolve({ code: 500, message: '网络请求失败', data: null })
    xhr.send(formData)
  })
}

export function put(url, body = {}) {
  return request(url, { method: 'PUT', body: JSON.stringify(body) })
}

export function del(url) {
  return request(url, { method: 'DELETE' })
}
