import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import ConfirmationService from 'primevue/confirmationservice'
import KnowledgeView from '../KnowledgeView.vue'
import TrainingDialogView from '../TrainingDialogView.vue'
import * as knowledgeApi from '../../api/knowledge'
import { useAuthStore } from '../../stores/auth'

globalThis.ResizeObserver ??= class {
  observe() {}
  unobserve() {}
  disconnect() {}
} as unknown as typeof ResizeObserver

const td9: knowledgeApi.TrainingDialog = {
  id: 9, number: 9, title: 'Spielbeschleuniger', heldOn: '2026-05-04', period: null,
  summary: 'Trainingsformen, die das Spiel schneller machen.', keyPoints: ['Passen und Dribbeln', 'Ballkontrolle'],
  topic: null, audience: 'Kinder- und Jugendtrainer', sourceUrl: 'https://www.dfb.de/', exerciseCount: 2,
}
const td7: knowledgeApi.TrainingDialog = {
  ...td9, id: 7, number: 7, title: 'Linien überspielen & Linien verteidigen', heldOn: null, period: 'Frühjahr 2025',
  topic: 'SPIELAUFBAU', exerciseCount: 0,
}

async function mountAt(path: string, admin = false) {
  const pinia = createPinia()
  setActivePinia(pinia)
  const auth = useAuthStore()
  auth.user = { id: 1, username: 'batu', displayName: 'Coach Batu', admin }
  auth.initialized = true
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/wissen', component: KnowledgeView },
      { path: '/wissen/dialoge/:id', component: TrainingDialogView },
      { path: '/:p(.*)*', component: { template: '<div />' } },
    ],
  })
  await router.push(path)
  const component = path.startsWith('/wissen/dialoge') ? TrainingDialogView : KnowledgeView
  return mount(component, { global: { plugins: [pinia, router, PrimeVue, ToastService, ConfirmationService] } })
}

describe('DFB-Wissen', () => {
  beforeEach(() => {
    vi.restoreAllMocks()
    vi.spyOn(knowledgeApi, 'listPhilosophy').mockResolvedValue([
      { id: 1, position: 10, title: 'Was ist die Trainingsphilosophie Deutschland?', body: 'Kleine Spielformen …', sourceUrl: 'https://www.dfb.de/' },
    ])
  })

  it('zeigt die Trainingsdialoge mit Nummer, Datum und Anzahl Übungen', async () => {
    vi.spyOn(knowledgeApi, 'listDialogs').mockResolvedValue([td9, td7])
    const wrapper = await mountAt('/wissen')
    await flushPromises()
    const cards = wrapper.findAll('[data-test="td-card"]')
    expect(cards).toHaveLength(2)
    expect(cards[0].text()).toContain('Spielbeschleuniger')
    expect(cards[0].text()).toContain('4. Mai 2026')
    expect(cards[0].text()).toContain('2 Übungen')
    expect(cards[1].text()).toContain('Frühjahr 2025')
    // normale Nutzer sehen keinen Bearbeiten-Knopf
    expect(wrapper.find('[data-test="td-new"]').exists()).toBe(false)
  })

  it('sucht serverseitig nach Stichwort', async () => {
    const spy = vi.spyOn(knowledgeApi, 'listDialogs').mockResolvedValue([td9, td7])
    vi.useFakeTimers()
    const wrapper = await mountAt('/wissen')
    await flushPromises()
    await wrapper.find('[data-test="td-search"]').setValue('linien')
    vi.advanceTimersByTime(300)
    await flushPromises()
    vi.useRealTimers()
    expect(spy).toHaveBeenCalledWith('linien', null)
  })

  it('zeigt Admins den Knopf für neue Trainingsdialoge', async () => {
    vi.spyOn(knowledgeApi, 'listDialogs').mockResolvedValue([td9])
    const wrapper = await mountAt('/wissen', true)
    await flushPromises()
    expect(wrapper.find('[data-test="td-new"]').exists()).toBe(true)
  })

  it('zeigt die Spielphilosophie im zweiten Reiter', async () => {
    vi.spyOn(knowledgeApi, 'listDialogs').mockResolvedValue([])
    const wrapper = await mountAt('/wissen?tab=philosophie')
    await flushPromises()
    expect(wrapper.findAll('[data-test="philosophy-section"]')).toHaveLength(1)
    expect(wrapper.text()).toContain('Was ist die Trainingsphilosophie Deutschland?')
  })

  it('Detailseite zeigt Kernideen, Quelle und zugeordnete Übungen', async () => {
    vi.spyOn(knowledgeApi, 'getDialog').mockResolvedValue({
      dialog: td9,
      exercises: [{
        id: 3, title: 'Tempo-Rondo', topic: 'PASSSPIEL', ageGroup: 'U13', minPlayers: 6, maxPlayers: 8, fieldSize: 'VIERTEL',
        durationMinutes: 12, variantCount: 0, hasVideo: false, hasDiagram: false, ownerId: 2, ownerName: 'Coach Mia',
        likeCount: 1, dislikeCount: 0, copyCount: 0, createdAt: '',
      }],
    })
    const wrapper = await mountAt('/wissen/dialoge/9')
    await flushPromises()
    const head = wrapper.find('[data-test="td-detail"]').text()
    expect(head).toContain('Spielbeschleuniger')
    expect(wrapper.text()).toContain('Ballkontrolle')
    expect(wrapper.find('[data-test="td-source"]').attributes('href')).toBe('https://www.dfb.de/')
    expect(wrapper.find('[data-test="td-source"]').attributes('rel')).toContain('noopener')
    expect(wrapper.findAll('[data-test="public-exercise"]')).toHaveLength(1)
    expect(wrapper.find('[data-test="td-edit"]').exists()).toBe(false)
  })
})

describe('dialogDate', () => {
  it('formatiert Datum oder Zeitraum', () => {
    expect(knowledgeApi.dialogDate({ heldOn: '2022-05-09', period: null })).toBe('9. Mai 2022')
    expect(knowledgeApi.dialogDate({ heldOn: null, period: 'Herbst 2025' })).toBe('Herbst 2025')
  })
})
