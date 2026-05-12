import { post } from './request'

export function generateDesign(payload) {
  return post('/ai/design', payload)
}
