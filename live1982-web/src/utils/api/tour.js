import { get } from './request'

export function fetchTourCities() {
  return get('/tour/cities')
}
