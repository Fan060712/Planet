import { fetchMyWorks, saveWork, deleteWork, fetchAllWorks, likeWork, unlikeWork } from './works'
/**
 * API 封装（与 Cultural 项目结构对齐，接口指向 live1982-backend）
 */
import { getToken, setToken, removeToken, request, get, post, put, del } from './request'

export { getToken, setToken, removeToken, request, get, post, put, del }

export const authApi = {
  login: (data) => post('/auth/login', data),
  register: (data) => post('/auth/register', data),
  logout: () => post('/auth/logout'),
  getCurrentUser: () => get('/auth/info'),
  updateCurrentUser: (data) => put('/auth/info', data),
}

export const cityApi = {
  getList: () => get('/tour/cities'),
}

export const userWorkApi = {
  getMyWorks: (params) => fetchMyWorks(params),
  getAllWorks: (params) => fetchAllWorks(params),
  create: (payload) => saveWork(payload),
  delete: (id) => deleteWork(id),
  like: (id) => likeWork(id),
  unlike: (id) => unlikeWork(id),
}

export const aiApi = {
  generateDesign: (data) => post('/ai/design', data),
}

export default {
  get,
  post,
  put,
  delete: del,
  getToken,
  setToken,
  removeToken,
  authApi,
  cityApi,
  userWorkApi,
  aiApi,
}
