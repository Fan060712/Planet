import { get } from './request'

export function fetchGallery() {
  return get('/gallery/list')
}
