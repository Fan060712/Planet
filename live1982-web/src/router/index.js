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
  { path: '/', component: HomeView },
  { path: '/resources', component: ResourcesView },
  { path: '/themes', component: ThemeView },
  { path: '/artist', component: ArtistView },
  { path: '/design', component: AiDesignView },
  { path: '/gallery', component: GalleryView },
  { path: '/works', component: WorksView },
  { path: '/login', component: LoginView },
  { path: '/profile', component: ProfileView },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
