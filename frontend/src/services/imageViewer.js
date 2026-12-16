import { reactive } from 'vue'

// The full-screen image viewer (components/ImageViewer.vue, mounted once in App.vue). A game board opens it when a
// player taps a small picture - grid tiles on a phone can be too small to make out, and the iOS app has page zoom off.
const state = reactive({ src: null })

export default {
  state,
  open(src) { if (src) state.src = src },
  close() { state.src = null }
}
