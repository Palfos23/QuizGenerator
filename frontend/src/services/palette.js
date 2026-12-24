import { ref } from 'vue'
import { revealFrom } from './viewTransition'

// The colour palette. The choice lives in localStorage and is applied as [data-palette] on <html>; a tiny inline
// script in index.html applies it before first paint so a returning visitor never sees a flash of the default.
// The palettes themselves are token overrides in styles/palettes.css ("umber" is the default; "cobalt" is the base palette in :root).
const STORAGE_KEY = 'quiz_palette'
const DEFAULT_ID = 'umber'
const BASE_ID = 'cobalt' // the light palette that lives in :root, so it is the one with no data-palette attribute

// swatch = [page, primary, accent, secondary], drawn on the switcher so each dot previews its own palette
export const PALETTES = [
  { id: 'umber', name: 'Brass & Umber', swatch: ['#14100d', '#d9a066', '#8fb39a', '#e0623e'], themeColor: '#14100d' },
  { id: 'espresso', name: 'Espresso', swatch: ['#1a1411', '#e08a4f', '#e7b3a8', '#8fb39a'], themeColor: '#1a1411' },
  { id: 'lava', name: 'Lava', swatch: ['#160f0b', '#ff6a1f', '#2ee6d6', '#ffd23f'], themeColor: '#160f0b' },
  { id: 'cherry', name: 'Kirsebær', swatch: ['#1a0f12', '#ff3d6e', '#ffc94d', '#b48cff'], themeColor: '#1a0f12' },
  { id: BASE_ID, name: 'Cream & Cobalt', swatch: ['#eeefe9', '#1d4aff', '#f54e00', '#f9bd2b'], themeColor: '#eeefe9' },
]

function readStored() {
  try {
    const v = localStorage.getItem(STORAGE_KEY)
    return PALETTES.some(p => p.id === v) ? v : DEFAULT_ID
  } catch (e) { return DEFAULT_ID }
}

export const palette = ref(readStored())

function apply(id) {
  const root = document.documentElement
  if (id === BASE_ID) delete root.dataset.palette
  else root.dataset.palette = id
  // keeps the browser's own chrome (mobile address bar) in step with the page
  const meta = document.querySelector('meta[name="theme-color"]')
  const found = PALETTES.find(p => p.id === id)
  if (meta && found) meta.setAttribute('content', found.themeColor)
}

// origin = {x, y} of the control that was pressed: the new palette is revealed as a circle growing out of it
export function setPalette(id, origin) {
  palette.value = PALETTES.some(p => p.id === id) ? id : DEFAULT_ID
  try { localStorage.setItem(STORAGE_KEY, palette.value) } catch (e) { /* private mode - works for this visit only */ }
  if (origin) revealFrom(origin.x, origin.y, () => apply(palette.value))
  else apply(palette.value)
}

// Inside the admin dashboard everything is "Røykglass", whatever the admin picked as a player; leaving it puts their own
// palette back. Not stored - it follows the page.
const ADMIN_PALETTE = { id: 'rokglass', themeColor: '#14100d' }
export function setAdminPalette(on) {
  if (!on) { apply(palette.value); return }
  document.documentElement.dataset.palette = ADMIN_PALETTE.id
  const meta = document.querySelector('meta[name="theme-color"]')
  if (meta) meta.setAttribute('content', ADMIN_PALETTE.themeColor)
}

export function initPalette() {
  apply(palette.value)
}
