import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import PlanBView from '../PlanBView.vue'
import * as planbApi from '../../api/planb'

function mountView() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/:p(.*)*', component: { template: '<div />' } }],
  })
  return mount(PlanBView, { global: { plugins: [router, PrimeVue] } })
}

describe('PlanBView', () => {
  beforeEach(() => vi.restoreAllMocks())

  it('schickt die Lage und zeigt Treffer mit Variante hervorgehoben', async () => {
    const spy = vi.spyOn(planbApi, 'findPlanB').mockResolvedValue([
      {
        id: 1, title: 'Passdreieck', topic: 'PASSSPIEL', ageGroup: 'U13', minPlayers: 10, maxPlayers: 14,
        fieldSize: 'HALB', durationMinutes: 15, ownerName: 'Coach Batu', own: true, likeCount: 0,
        matchType: 'VARIANT', neededField: 'VIERTEL', variantNumber: 1,
        variant: { minPlayers: 8, maxPlayers: 9, fieldSize: 'VIERTEL', description: 'Zwei Dreiecke, ein Dauer-Anspieler' },
      },
      {
        id: 2, title: 'Rondo', topic: 'PASSSPIEL', ageGroup: 'ALLE', minPlayers: 6, maxPlayers: 10,
        fieldSize: 'VIERTEL', durationMinutes: 10, ownerName: 'Alex', own: false, likeCount: 4,
        matchType: 'DIRECT', neededField: 'VIERTEL', variantNumber: null, variant: null,
      },
    ])
    const wrapper = mountView()
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(spy).toHaveBeenCalledWith(expect.objectContaining({ players: 9, includePublic: true, materials: null }))
    const matches = wrapper.findAll('[data-test="match"]')
    expect(matches).toHaveLength(2)
    expect(matches[0].text()).toContain('Mit Variante 1')
    expect(matches[0].text()).toContain('Zwei Dreiecke, ein Dauer-Anspieler')
    expect(matches[1].text()).toContain('Passt direkt')
    expect(wrapper.find('[data-test="results"]').text()).toContain('2 Übungen passen für 9 Spieler')
  })

  it('zeigt einen Tipp, wenn nichts passt', async () => {
    vi.spyOn(planbApi, 'findPlanB').mockResolvedValue([])
    const wrapper = mountView()
    await wrapper.find('form').trigger('submit')
    await flushPromises()
    expect(wrapper.text()).toContain('Keine passende Übung gefunden')
  })
})
