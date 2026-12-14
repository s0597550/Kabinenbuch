import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import ConfirmationService from 'primevue/confirmationservice'
import MyFoldersView from '../MyFoldersView.vue'
import * as libraryApi from '../../api/library'

function mountView() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/:p(.*)*', component: { template: '<div />' } }],
  })
  return mount(MyFoldersView, {
    global: { plugins: [createPinia(), router, PrimeVue, ToastService, ConfirmationService] },
  })
}

describe('MyFoldersView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.restoreAllMocks()
  })

  it('zeigt einen Hinweis, wenn es noch keine Ordner gibt', async () => {
    vi.spyOn(libraryApi, 'listFolders').mockResolvedValue([])
    const wrapper = mountView()
    await flushPromises()
    expect(wrapper.find('[data-test="empty"]').exists()).toBe(true)
  })

  it('listet Ordner mit Anzahl der Übungen', async () => {
    vi.spyOn(libraryApi, 'listFolders').mockResolvedValue([
      { id: 1, name: 'Passspiel', description: null, visibility: 'PRIVATE', exerciseCount: 3, createdAt: '', updatedAt: '' },
      { id: 2, name: 'Aufwärmen', description: 'Start', visibility: 'PUBLIC', exerciseCount: 1, createdAt: '', updatedAt: '' },
    ])
    const wrapper = mountView()
    await flushPromises()
    const cards = wrapper.findAll('[data-test="folder"]')
    expect(cards).toHaveLength(2)
    expect(cards[0].text()).toContain('Passspiel')
    expect(cards[0].text()).toContain('3 Übungen')
    expect(cards[1].text()).toContain('1 Übung')
    expect(cards[1].text()).toContain('Öffentlich')
  })
})
