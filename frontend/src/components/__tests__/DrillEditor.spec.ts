import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import PrimeVue from 'primevue/config'
import DrillEditor from '../DrillEditor.vue'
import type { Diagram } from '../../utils/diagram'

function mountEditor(modelValue: Diagram | null = null, readonly = false) {
  const wrapper = mount(DrillEditor, {
    props: {
      modelValue,
      readonly,
      'onUpdate:modelValue': (v: Diagram | null) => wrapper.setProps({ modelValue: v }),
    },
    global: { plugins: [PrimeVue] },
  })
  return wrapper
}

describe('DrillEditor', () => {
  it('platziert mit dem gewählten Werkzeug ein Element im Feld', async () => {
    const wrapper = mountEditor()
    await wrapper.find('[data-test="tool-CONE"]').trigger('click')
    await wrapper.find('[data-test="field"]').trigger('pointerdown', { clientX: 0, clientY: 0, pointerId: 1 })
    const model = wrapper.props('modelValue') as Diagram
    expect(model.elements).toHaveLength(1)
    expect(model.elements[0].type).toBe('CONE')
    expect(wrapper.findAll('[data-test="el-CONE"]')).toHaveLength(1)
  })

  it('entfernt das ausgewählte Element', async () => {
    const wrapper = mountEditor({ version: 1, elements: [{ type: 'BALL', x: 50, y: 50 }] })
    await wrapper.find('[data-test="el-BALL"]').trigger('pointerdown', { clientX: 0, clientY: 0, pointerId: 1 })
    await wrapper.find('[data-test="field"]').trigger('pointerup')
    await wrapper.find('[data-test="remove"]').trigger('click')
    expect((wrapper.props('modelValue') as Diagram).elements).toHaveLength(0)
  })

  it('zeigt im Lesemodus keine Werkzeuge und ändert nichts', async () => {
    const diagram: Diagram = { version: 1, elements: [{ type: 'PLAYER_A', x: 20, y: 20, label: '7' }] }
    const wrapper = mountEditor(diagram, true)
    expect(wrapper.find('[role="toolbar"]').exists()).toBe(false)
    await wrapper.find('[data-test="field"]').trigger('pointerdown', { clientX: 0, clientY: 0, pointerId: 1 })
    expect((wrapper.props('modelValue') as Diagram).elements).toHaveLength(1)
    expect(wrapper.text()).toContain('7')
  })
})
