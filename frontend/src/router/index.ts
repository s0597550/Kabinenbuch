import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { useAuthStore } from '../stores/auth'

declare module 'vue-router' {
  interface RouteMeta {
    /** Seite nur für angemeldete Nutzer */
    requiresAuth?: boolean
    /** Seite nur für nicht angemeldete Nutzer (Login, Registrieren) */
    guestOnly?: boolean
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    {
      path: '/anmelden',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { guestOnly: true },
    },
    {
      path: '/registrieren',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { guestOnly: true },
    },
    {
      path: '/ordner',
      name: 'folders',
      component: () => import('../views/MyFoldersView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/ordner/:id(\\d+)',
      name: 'folder',
      component: () => import('../views/FolderView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/uebungen/neu',
      name: 'exercise-new',
      component: () => import('../views/ExerciseFormView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/uebungen/:id(\\d+)',
      name: 'exercise',
      component: () => import('../views/ExerciseView.vue'),
    },
    {
      path: '/uebungen/:id(\\d+)/bearbeiten',
      name: 'exercise-edit',
      component: () => import('../views/ExerciseFormView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/planb',
      name: 'planb',
      component: () => import('../views/PlanBView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/wissen',
      name: 'knowledge',
      component: () => import('../views/KnowledgeView.vue'),
    },
    {
      path: '/wissen/dialoge/:id(\\d+)',
      name: 'training-dialog',
      component: () => import('../views/TrainingDialogView.vue'),
    },
    {
      path: '/einstellungen',
      name: 'settings',
      component: () => import('../views/SettingsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/trainer/:id(\\d+)',
      name: 'coach',
      component: () => import('../views/CoachView.vue'),
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

// Zugriffsschutz: Vor jedem Seitenwechsel den Anmeldestatus prüfen
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.init()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && auth.isLoggedIn) {
    return { name: 'folders' }
  }
  return true
})

export default router
