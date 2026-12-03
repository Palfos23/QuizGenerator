// v-spotlight: on dark palettes, a soft light follows the mouse across a group of cards - a faint glow behind
// them and a brighter edge on the card nearest the pointer. Put it on the container; the value is a selector for
// its cards (default '.spot-card'). Only with a real mouse, only on a dark palette (the palette's color-scheme),
// and never with reduced motion. Each card gets an empty <span class="spot-glow"> to draw on, so the cards' own
// ::before/::after stay free. Styles: styles/motion.css.
function darkPalette() {
  return getComputedStyle(document.documentElement).colorScheme.includes('dark')
}

export default {
  mounted(el, binding) {
    if (!window.matchMedia('(pointer: fine)').matches || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    const selector = () => (typeof binding.value === 'string' && binding.value) || '.spot-card'
    let frame = 0
    let active = false

    const onEnter = e => {
      // decided per visit, so switching palette takes effect without a reload
      active = e.pointerType === 'mouse' && darkPalette()
      if (!active) return
      el.querySelectorAll(selector()).forEach(card => {
        if (!card.querySelector(':scope > .spot-glow')) {
          const glow = document.createElement('span')
          glow.className = 'spot-glow'
          glow.setAttribute('aria-hidden', 'true')
          card.appendChild(glow)
        }
      })
    }
    const onMove = e => {
      if (!active) return
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => {
        el.classList.add('is-spotlit')
        el.querySelectorAll(selector()).forEach(card => {
          const r = card.getBoundingClientRect()
          card.style.setProperty('--spot-x', `${Math.round(e.clientX - r.left)}px`)
          card.style.setProperty('--spot-y', `${Math.round(e.clientY - r.top)}px`)
        })
      })
    }
    const onLeave = () => {
      cancelAnimationFrame(frame)
      el.classList.remove('is-spotlit')
    }
    el.addEventListener('pointerenter', onEnter)
    el.addEventListener('pointermove', onMove, { passive: true })
    el.addEventListener('pointerleave', onLeave)
    el._spotlight = { onEnter, onMove, onLeave }
  },
  unmounted(el) {
    if (!el._spotlight) return
    el.removeEventListener('pointerenter', el._spotlight.onEnter)
    el.removeEventListener('pointermove', el._spotlight.onMove)
    el.removeEventListener('pointerleave', el._spotlight.onLeave)
  }
}
