import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import RatingButtons from '../RatingButtons.vue'
import * as libraryApi from '../../api/library'

function mountButtons(myRating: 1 | -1 | null = null) {
  return mount(RatingButtons, {
    props: { exerciseId: 3, likeCount: 2, dislikeCount: 0, myRating },
    global: { plugins: [PrimeVue, ToastService] },
  })
}

describe('RatingButtons', () => {
  beforeEach(() => vi.restoreAllMocks())

  it('setzt Daumen hoch und zeigt den neuen Stand', async () => {
    const rate = vi.spyOn(libraryApi, 'rateExercise').mockResolvedValue({ likeCount: 3, dislikeCount: 0, myRating: 1 })
    const wrapper = mountButtons()
    await wrapper.find('[data-test="like"]').trigger('click')
    await flushPromises()
    expect(rate).toHaveBeenCalledWith(3, 1)
    expect(wrapper.find('[data-test="like"]').text()).toContain('3')
  })

  it('nimmt die Bewertung beim zweiten Klick zurück', async () => {
    const remove = vi.spyOn(libraryApi, 'removeRating').mockResolvedValue({ likeCount: 1, dislikeCount: 0, myRating: null })
    const wrapper = mountButtons(1)
    await wrapper.find('[data-test="like"]').trigger('click')
    await flushPromises()
    expect(remove).toHaveBeenCalledWith(3)
    expect(wrapper.find('[data-test="like"]').text()).toContain('1')
  })
})
