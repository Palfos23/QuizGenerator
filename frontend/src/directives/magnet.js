// v-magnet: the button leans a few pixels towards the mouse when it comes close, and its label a little further -
// a hint that it's the thing to press. Only with a real mouse (no touch), never with reduced motion, and
// `v-magnet="false"` switches it off (e.g. once the action is done). Used on "Spill dagens quiz" on the dashboard and the logged-out front page.
const REACH = 36 // px around the button where it starts to pull
const PULL = 8 // px the button moves at most
const LABEL_PULL = 3 // px the label moves on top of that

function canMove() {
  return window.matchMedia('(pointer: fine)').matches && !window.matchMedia('(prefers-reduced-motion: reduce)').matches
}

export default {
  mounted(el, binding) {
    if (!canMove()) return
    let frame = 0
    const state = { enabled: binding.value !== false }
    const reset = () => {
      el.classList.remove('is-magnet-tracking')
      el.style.transform = ''
      el.style.setProperty('--magnet-x', '0px')
      el.style.setProperty('--magnet-y', '0px')
    }
    const onMove = e => {
      if (e.pointerType !== 'mouse' || !state.enabled) return
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => {
        const r = el.getBoundingClientRect()
        const inside = e.clientX > r.left - REACH && e.clientX < r.right + REACH && e.clientY > r.top - REACH && e.clientY < r.bottom + REACH
        if (!inside) {
          if (el.classList.contains('is-magnet-tracking')) reset()
          return
        }
        const dx = (e.clientX - (r.left + r.width / 2)) / (r.width / 2 + REACH)
        const dy = (e.clientY - (r.top + r.height / 2)) / (r.height / 2 + REACH)
        el.classList.add('is-magnet-tracking')
        el.style.transform = `translate(${(dx * PULL).toFixed(1)}px, ${(dy * PULL * 0.75).toFixed(1)}px)`
        el.style.setProperty('--magnet-x', `${(dx * LABEL_PULL).toFixed(1)}px`)
        el.style.setProperty('--magnet-y', `${(dy * LABEL_PULL * 0.7).toFixed(1)}px`)
      })
    }
    el.classList.add('magnet')
    document.addEventListener('pointermove', onMove, { passive: true })
    el._magnet = { state, reset, onMove, frame: () => frame }
  },
  updated(el, binding) {
    if (!el._magnet) return
    el._magnet.state.enabled = binding.value !== false
    if (!el._magnet.state.enabled) el._magnet.reset()
  },
  unmounted(el) {
    if (!el._magnet) return
    document.removeEventListener('pointermove', el._magnet.onMove)
    cancelAnimationFrame(el._magnet.frame())
  }
}
