import request from './request'

export function addFavorite(recordId) {
  return request.post(`/favorites/${recordId}`)
}

export function removeFavorite(recordId) {
  return request.delete(`/favorites/${recordId}`)
}

export function getFavorites(params) {
  return request.get('/favorites', { params })
}
