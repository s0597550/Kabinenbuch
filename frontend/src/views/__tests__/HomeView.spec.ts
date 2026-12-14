import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import HomeView from '../HomeView.vue'
import * as discoverApi from '../../api/discover'
import * as infoApi from '../../api/info'

function mountView() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/:p(.*)*', component: { template: '<div />' } }],
  })
  return mount(HomeView, { global: { plugins: [createPinia(), router, PrimeVue] } })
}

describe('HomeView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.restoreAllMocks()
    vi.spyOn(infoApi, 'fetchInfo').mockResolvedValue({ name: 'Kabinenbuch', version: '0.1.0', status: 'ok' })
  })

  it('zeigt öffentliche Übungen als Karten', async () => {
    vi.spyOn(discoverApi, 'discover').mockResolvedValue({
      items: [{
        id: 7, title: 'Rondo 4 gegen 2', topic: 'PASSSPIEL', ageGroup: 'ALLE', minPlayers: 6, maxPlayers: 6,
        fieldSize: 'VIERTEL', durationMinutes: 10, variantCount: 1, hasVideo: true, hasDiagram: false, ownerName: 'Coach Batu', likeCount: 2, dislikeCount: 0, copyCount: 1, createdAt: '',
      }],
      total: 1, page: 0, size: 12,
    })
    const wrapper = mountView()
    await flushPromises()
    const cards = wrapper.findAll('[data-test="public-exercise"]')
    expect(cards).toHaveLength(1)
    expect(cards[0].text()).toContain('Rondo 4 gegen 2')
    expect(cards[0].text()).toContain('Coach Batu')
    expect(wrapper.find('[data-test="count"]').text()).toContain('1 Übung')
  })

  it('zeigt einen Hinweis, wenn nichts veröffentlicht ist', async () => {
    vi.spyOn(discoverApi, 'discover').mockResolvedValue({ items: [], total: 0, page: 0, size: 12 })
    const wrapper = mountView()
    await flushPromises()
    expect(wrapper.find('[data-test="empty"]').exists()).toBe(true)
  })
})
