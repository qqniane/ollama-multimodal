import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/', name: 'Home', component: () => import('../views/Home.vue'), meta: { auth: true } },
  { path: '/text-to-image', name: 'TextToImage', component: () => import('../views/TextToImage.vue'), meta: { auth: true } },
  { path: '/image-to-text', name: 'ImageToText', component: () => import('../views/ImageToText.vue'), meta: { auth: true } },
  { path: '/multimodal', name: 'Multimodal', component: () => import('../views/Multimodal.vue'), meta: { auth: true } },
  { path: '/history', name: 'History', component: () => import('../views/History.vue'), meta: { auth: true } },
  { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
