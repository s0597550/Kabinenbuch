import { createApp } from 'vue'
import { createPinia } from 'pinia'
import PrimeVue from 'primevue/config'
import ToastService from 'primevue/toastservice'
import ConfirmationService from 'primevue/confirmationservice'
import { definePreset } from '@primeuix/themes'
import Aura from '@primeuix/themes/aura'
import 'primeicons/primeicons.css'
// Schriften lokal ausgeliefert (keine Verbindung zu Google-Servern)
import '@fontsource-variable/inter'
import '@fontsource/barlow-condensed/700-italic.css'
import '@fontsource/barlow-condensed/800-italic.css'

import App from './App.vue'
import router from './router'
import './style.css'
import { DARK_CLASS, initTheme } from './utils/theme'

// Markenfarben aus dem Logo: Lime (#C6F432) auf Schwarz (#0A0A0A).
// Helle Stufen = leuchtendes Lime für Flächen, dunkle Stufen = Oliv für gut lesbaren Text auf Weiß.
const KabinenbuchTheme = definePreset(Aura, {
  primitive: {
    lime: {
      50: '#f8fee6',
      100: '#effcc4',
      200: '#e2f98f',
      300: '#d3f65c',
      400: '#c6f432',
      500: '#8db314',
      600: '#6e8f0a',
      700: '#557008',
      800: '#435a0b',
      900: '#39490e',
      950: '#1d2703',
    },
  },
  semantic: {
    primary: {
      50: '{lime.50}',
      100: '{lime.100}',
      200: '{lime.200}',
      300: '{lime.300}',
      400: '{lime.400}',
      500: '{lime.500}',
      600: '{lime.600}',
      700: '{lime.700}',
      800: '{lime.800}',
      900: '{lime.900}',
      950: '{lime.950}',
    },
    colorScheme: {
      light: {
        // Buttons: Lime-Fläche mit schwarzer Schrift (Kontrast > 14:1)
        primary: {
          color: '{lime.400}',
          contrastColor: '#0a0a0a',
          hoverColor: '{lime.300}',
          activeColor: '{lime.500}',
        },
        highlight: {
          background: '{lime.100}',
          focusBackground: '{lime.200}',
          color: '#0a0a0a',
          focusColor: '#0a0a0a',
        },
      },
      dark: {
        primary: {
          color: '{lime.400}',
          contrastColor: '#0a0a0a',
          hoverColor: '{lime.300}',
          activeColor: '{lime.200}',
        },
        highlight: {
          background: 'rgba(198, 244, 50, 0.16)',
          focusBackground: 'rgba(198, 244, 50, 0.24)',
          color: '#f4f4f5',
          focusColor: '#ffffff',
        },
      },
    },
  },
})

// Hell/Dunkel vor dem ersten Zeichnen setzen, damit nichts aufblitzt
initTheme()

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(PrimeVue, {
  theme: {
    preset: KabinenbuchTheme,
    options: { darkModeSelector: `.${DARK_CLASS}` },
  },
})

app.use(ToastService)
app.use(ConfirmationService)

app.mount('#app')
