// The suggestion lists under the answer boxes in the games (.guess-box with .guess-results) - one listener for all
// of them, so no game has to wire this up itself:
// - ↑/↓ move through the suggestions (the list scrolls along), Enter picks the highlighted one. Enter without
//   a highlighted suggestion does what it did before (sends the form, or nothing), so nobody loses a guess by
//   accident.
// - On a phone, focusing the box scrolls it up towards the top of the screen, so the list below it has room above
//   the keyboard instead of disappearing behind it.
const ROW = 'button.guess-result-row:not(:disabled)'

function listFor(input) {
  const box = input.closest('.guess-box')
  return box ? box.querySelector('.guess-results') : null
}

function setActive(list, rows, index) {
  rows.forEach((row, i) => {
    row.classList.toggle('is-active', i === index)
    if (i === index) row.setAttribute('aria-selected', 'true')
    else row.removeAttribute('aria-selected')
  })
  rows[index]?.scrollIntoView({ block: 'nearest' })
}

function onKeydown(e) {
  const input = e.target
  if (!(input instanceof HTMLInputElement) || e.isComposing) return
  const list = listFor(input)
  if (!list) return
  const rows = [...list.querySelectorAll(ROW)]
  if (!rows.length) return
  const current = rows.findIndex(r => r.classList.contains('is-active'))
  if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
    e.preventDefault()
    const step = e.key === 'ArrowDown' ? 1 : -1
    const next = current === -1 ? (step === 1 ? 0 : rows.length - 1) : (current + step + rows.length) % rows.length
    setActive(list, rows, next)
  } else if (e.key === 'Enter' && current !== -1) {
    e.preventDefault()
    rows[current].click()
  }
}

// typing changes the suggestions - a highlight left on a reused row would point at the wrong one
function onInput(e) {
  const input = e.target
  if (!(input instanceof HTMLInputElement)) return
  const list = listFor(input)
  if (list) list.querySelectorAll('.guess-result-row.is-active').forEach(r => r.classList.remove('is-active'))
}

function onFocusIn(e) {
  const input = e.target
  if (!(input instanceof HTMLInputElement) || !input.closest('.guess-box')) return
  if (!window.matchMedia('(pointer: coarse)').matches) return
  // wait for the keyboard to open (the visual viewport shrinks), then move the box up only if it sits low
  setTimeout(() => {
    if (document.activeElement !== input) return
    const viewport = window.visualViewport?.height || window.innerHeight
    if (input.getBoundingClientRect().top > viewport * 0.3) {
      const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches
      input.scrollIntoView({ block: 'start', behavior: reduce ? 'auto' : 'smooth' })
    }
  }, 320)
}

let installed = false
export function installSuggestKeys() {
  if (installed) return
  installed = true
  document.addEventListener('keydown', onKeydown)
  document.addEventListener('input', onInput)
  document.addEventListener('focusin', onFocusIn)
}
