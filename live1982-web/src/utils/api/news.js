import { get } from './request'

/** 与 Cultural newsApi 方法名一致，底层对接 /news/page */
export const newsApi = {
  getList(params = {}) {
    const page = params.page ?? params.current ?? 1
    const size = params.size ?? 10
    return get('/news/page', { current: page, size })
  },

  getById(id) {
    return get(`/news/${id}`)
  },
}
