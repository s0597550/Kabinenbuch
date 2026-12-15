import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import SettingsView from '../SettingsView.vue'
import * as profileApi from '../../api/profile'
import * as authApi from '../../api/auth'
import { DARK_CLASS } from '../../utils/theme'

// jsdom kennt keinen ResizeObserver (nutzt das mitwachsende Textfeld)
globalThis.ResizeObserver ??= class {
  observe() {}
  unobserve() {}
  disconnect() {}
} as unknown as typeof ResizeObserver

const profile: profileApi.Profile = {
  id: 4, username: 'batu', displayName: 'Coach Batu', club: null, coaching: null, bio: null, avatarUrl: null,
}

function mountView() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/:p(.*)*', component: { template: '<div />' } }],
  })
  return mount(SettingsView, { global: { plugins: [createPinia(), router, PrimeVue, ToastService] } })
}

describe('SettingsView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.restoreAllMocks()
    localStorage.clear()
    document.documentElement.classList.remove(DARK_CLASS)
    vi.spyOn(profileApi, 'fetchProfile').mockResolvedValue({ ...profile })
    vi.spyOn(authApi, 'fetchMe').mockResolvedValue({ id: 4, username: 'batu', displayName: 'Coach Batu' })
  })

  it('speichert Name, Verein, Ich trainiere und Über mich', async () => {
    const update = vi.spyOn(profileApi, 'updateProfile').mockImplementation(async (d) => ({ ...profile, ...d }))
    const wrapper = mountView()
    await flushPromises()

    expect((wrapper.find('[data-test="save"]').element as HTMLButtonElement).disabled).toBe(true)
    await wrapper.find('[data-test="club"]').setValue('Tennis Borussia Berlin')
    await wrapper.find('[data-test="coaching"]').setValue('U13 und Einzeltraining')
    await wrapper.find('[data-test="bio"]').setValue('Passspiel-Fan')
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(update).toHaveBeenCalledWith({
      displayName: 'Coach Batu', club: 'Tennis Borussia Berlin', coaching: 'U13 und Einzeltraining', bio: 'Passspiel-Fan',
    })
    expect(wrapper.find('[data-test="public-profile-link"]').attributes('href')).toBe('/trainer/4')
  })

  it('verlangt einen Anzeigenamen', async () => {
    const update = vi.spyOn(profileApi, 'updateProfile')
    const wrapper = mountView()
    await flushPromises()
    await wrapper.find('[data-test="displayName"]').setValue('   ')
    await wrapper.find('form').trigger('submit')
    expect(wrapper.text()).toContain('Bitte einen Namen eingeben')
    expect(update).not.toHaveBeenCalled()
  })

  it('schaltet zwischen hell und dunkel um und merkt sich die Wahl', async () => {
    const wrapper = mountView()
    await flushPromises()
    await wrapper.find('[data-test="theme-dunkel"]').trigger('click')
    expect(document.documentElement.classList.contains(DARK_CLASS)).toBe(true)
    expect(localStorage.getItem('kabinenbuch-theme')).toBe('dunkel')
    await wrapper.find('[data-test="theme-hell"]').trigger('click')
    expect(document.documentElement.classList.contains(DARK_CLASS)).toBe(false)
    expect(wrapper.find('[data-test="theme-hell"]').attributes('aria-checked')).toBe('true')
  })
})
