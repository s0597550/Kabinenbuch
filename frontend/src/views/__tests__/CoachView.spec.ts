import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import CoachView from '../CoachView.vue'
import * as profileApi from '../../api/profile'

async function mountView() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/trainer/:id', component: CoachView },
      { path: '/:p(.*)*', component: { template: '<div />' } },
    ],
  })
  await router.push('/trainer/9')
  return mount(CoachView, { global: { plugins: [createPinia(), router, PrimeVue] } })
}

describe('CoachView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.restoreAllMocks()
  })

  it('zeigt Profil und öffentliche Übungen eines Trainers', async () => {
    const spy = vi.spyOn(profileApi, 'fetchCoach').mockResolvedValue({
      id: 9, displayName: 'Coach Mia', club: 'SV Musterstadt', coaching: 'U11', bio: 'Kinderfußball mit Spaß',
      avatarUrl: null, memberSince: '2026-11-01T10:00:00Z', publicExerciseCount: 1, totalLikes: 3,
      exercises: [{
        id: 1, title: 'Rondo 4 gegen 2', topic: 'PASSSPIEL', ageGroup: 'ALLE', minPlayers: 6, maxPlayers: 6,
        fieldSize: 'VIERTEL', durationMinutes: 10, variantCount: 0, hasVideo: false, hasDiagram: false,
        ownerId: 9, ownerName: 'Coach Mia', likeCount: 3, dislikeCount: 0, copyCount: 0, createdAt: '',
      }],
    })
    const wrapper = await mountView()
    await flushPromises()
    expect(spy).toHaveBeenCalledWith(9)
    const text = wrapper.find('[data-test="coach-profile"]').text()
    expect(text).toContain('Coach Mia')
    expect(text).toContain('SV Musterstadt')
    expect(text).toContain('Kinderfußball mit Spaß')
    expect(wrapper.findAll('[data-test="public-exercise"]')).toHaveLength(1)
  })

  it('meldet unbekannte Trainer', async () => {
    vi.spyOn(profileApi, 'fetchCoach').mockRejectedValue(new Error('404'))
    const wrapper = await mountView()
    await flushPromises()
    expect(wrapper.text()).toContain('nicht gefunden')
  })
})
