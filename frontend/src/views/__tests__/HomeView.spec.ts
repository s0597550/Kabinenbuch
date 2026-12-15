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
    vi.spyOn(discoverApi, 'fetchStats').mockResolvedValue({ publicExercises: 12, coaches: 3 })
  })

  it('zeigt öffentliche Übungen als Karten', async () => {
    vi.spyOn(discoverApi, 'discover').mockResolvedValue({
      items: [{
        id: 7, title: 'Rondo 4 gegen 2', topic: 'PASSSPIEL', ageGroup: 'ALLE', minPlayers: 6, maxPlayers: 6,
        fieldSize: 'VIERTEL', durationMinutes: 10, variantCount: 1, hasVideo: true, hasDiagram: true, ownerName: 'Coach Batu', likeCount: 2, dislikeCount: 0, copyCount: 1, createdAt: '',
        teaser: 'Vier halten den Ball gegen zwei Jäger.',
        diagram: { version: 1, elements: [{ type: 'PLAYER_A', x: 50, y: 50 }] },
      }],
      total: 1, page: 0, size: 12,
    })
    const wrapper = mountView()
    await flushPromises()
    const cards = wrapper.findAll('[data-test="public-exercise"]')
    expect(cards).toHaveLength(1)
    expect(cards[0].text()).toContain('Rondo 4 gegen 2')
    expect(cards[0].text()).toContain('Coach Batu')
    expect(cards[0].text()).toContain('Vier halten den Ball')
    // Spielfeldskizze als Vorschaubild auf der Karte
    expect(cards[0].find('[data-test="el-PLAYER_A"]').exists()).toBe(true)
    expect(wrapper.find('[data-test="count"]').text()).toContain('1 Übung')
    expect(wrapper.find('[data-test="stats"]').text()).toContain('12')
  })

  it('filtert per Themen-Chip', async () => {
    const spy = vi.spyOn(discoverApi, 'discover').mockResolvedValue({ items: [], total: 0, page: 0, size: 12 })
    vi.useFakeTimers()
    const wrapper = mountView()
    await flushPromises()
    const chip = wrapper.findAll('button.chip').find((b) => b.text() === 'Torwart')
    await chip!.trigger('click')
    vi.advanceTimersByTime(400)
    await flushPromises()
    vi.useRealTimers()
    expect(spy).toHaveBeenLastCalledWith(expect.objectContaining({ topic: 'TORWART' }), 0, 12)
  })

  it('zeigt einen Hinweis, wenn nichts veröffentlicht ist', async () => {
    vi.spyOn(discoverApi, 'discover').mockResolvedValue({ items: [], total: 0, page: 0, size: 12 })
    const wrapper = mountView()
    await flushPromises()
    expect(wrapper.find('[data-test="empty"]').exists()).toBe(true)
  })
})
