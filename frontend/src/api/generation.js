import request from './request'

export function textToImage(data) {
  return request.post('/generation/text-to-image', data)
}

export function imageToText(imageFile) {
  const form = new FormData()
  form.append('image', imageFile)
  return request.post('/generation/image-to-text', form)
}

export function multimodal(prompt, imageFile) {
  const form = new FormData()
  form.append('prompt', prompt)
  form.append('image', imageFile)
  return request.post('/generation/multimodal', form)
}
