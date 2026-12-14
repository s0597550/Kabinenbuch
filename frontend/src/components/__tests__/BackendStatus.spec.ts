import { describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import PrimeVue from 'primevue/config'
import BackendStatus from '../BackendStatus.vue'
import * as infoApi from '../../api/info'

function mountStatus() {
  return mount(BackendStatus, { global: { plugins: [PrimeVue] } })
}

describe('BackendStatus', () => {
  it('zeigt "verbunden", wenn das Backend antwortet', async () => {
    vi.spyOn(infoApi, 'fetchInfo').mockResolvedValue({
      name: 'Kabinenbuch',
      version: '0.1.0',
      status: 'ok',
    })
    const wrapper = mountStatus()
    await flushPromises()
    expect(wrapper.find('[data-test="ok"]').text()).toContain('Backend verbunden')
  })

  it('zeigt einen Fehler, wenn das Backend nicht erreichbar ist', async () => {
    vi.spyOn(infoApi, 'fetchInfo').mockRejectedValue(new Error('offline'))
    const wrapper = mountStatus()
    await flushPromises()
    expect(wrapper.find('[data-test="error"]').exists()).toBe(true)
  })
})
