import pluginVue from 'eslint-plugin-vue'
import { defineConfigWithVueTs, vueTsConfigs } from '@vue/eslint-config-typescript'

// ESLint-Konfiguration (Flat Config) für Vue 3 + TypeScript
export default defineConfigWithVueTs(
  {
    name: 'kabinenbuch/files',
    files: ['**/*.{ts,mts,vue}'],
  },
  {
    name: 'kabinenbuch/ignores',
    ignores: ['dist/**', 'coverage/**', 'node_modules/**'],
  },
  pluginVue.configs['flat/recommended'],
  vueTsConfigs.recommended,
  {
    name: 'kabinenbuch/rules',
    rules: {
      // Seiten-Komponenten heißen bewusst einteilig (z. B. HomeView)
      'vue/multi-word-component-names': 'off',
      'vue/max-attributes-per-line': 'off',
      'vue/singleline-html-element-content-newline': 'off',
    },
  },
)
