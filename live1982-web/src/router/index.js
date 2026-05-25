import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import ResourcesView from '../views/ResourcesView.vue'
import AiDesignView from '../views/AiDesignView.vue'
import WorksView from '../views/WorksView.vue'
import LoginView from '../views/LoginView.vue'
import ProfileView from '../views/ProfileView.vue'
import ThemeView from '../views/ThemeView.vue'
import ArtistView from '../views/ArtistView.vue'
import GalleryView from '../views/GalleryView.vue'

const routes = [
  { path: '/', component: HomeView, meta: { requiresAuth: true } },
  { path: '/resources', component: ResourcesView, meta: { requiresAuth: true } },
  { path: '/themes', component: ThemeView, meta: { requiresAuth: true } },
  { path: '/artist', component: ArtistView, meta: { requiresAuth: true } },
  { path: '/design', component: AiDesignView, meta: { requiresAuth: true } },
  { path: '/gallery', component: GalleryView, meta: { requiresAuth: true } },
  { path: '/works', component: WorksView, meta: { requiresAuth: true } },
  { path: '/login', component: LoginView, meta: { requiresAuth: false } },
  { path: '/profile', component: ProfileView, meta: { requiresAuth: true } },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to, from, next) => {
  const isAuthenticated = localStorage.getItem('isLogin') === 'true'
  const requiresAuth = to.matched.some((r) => r.meta.requiresAuth !== false)
  
  if (requiresAuth && !isAuthenticated) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && isAuthenticated) {
    next({ path: '/' })
  } else {
    next()
  }
})

export default router
