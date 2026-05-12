import { get } from './request'

export function fetchResourcePage({ resType = 'all', current = 1, size = 12, keyword } = {}) {
  return get('/resources/page', { resType, current, size, keyword })
}
