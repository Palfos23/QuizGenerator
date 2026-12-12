import { Capacitor } from '@capacitor/core'

// True only inside the iOS app (Capacitor), never on quizzes.no in a browser.
export const isNativeApp = Capacitor.isNativePlatform()

function isExternalWebUrl(href) {
  try {
    const url = new URL(href, window.location.href)
    return (url.protocol === 'http:' || url.protocol === 'https:') && url.origin !== window.location.origin
  } catch (e) {
    return false
  }
}

async function openInBrowser(url) {
  const { Browser } = await import('@capacitor/browser')
  await Browser.open({ url })
}

// The status bar text has to stay readable on whichever colour palette is active: follow the page's own
// <meta name="theme-color">, which services/palette.js keeps in step with the palette.
async function syncStatusBar() {
  const meta = document.querySelector('meta[name="theme-color"]')
  const hex = (meta?.getAttribute('content') || '#14100d').replace('#', '')
  if (hex.length !== 6) return
  const [r, g, b] = [0, 2, 4].map(i => parseInt(hex.slice(i, i + 2), 16))
  const darkPage = (0.299 * r + 0.587 * g + 0.114 * b) < 140
  try {
    const { StatusBar, Style } = await import('@capacitor/status-bar')
    await StatusBar.setStyle({ style: darkPage ? Style.Dark : Style.Light })
  } catch (e) { /* plugin missing in an old build - the system default is fine */ }
}

// The launch screen (the Q mark) stays up until the first page is drawn instead of giving way to an empty dark
// web view while the scripts load (capacitor.config.json: launchAutoHide false). main.js calls this once the app
// is mounted; installNativeShell also sets a fallback so a failed start can never leave the splash up for good.
let splashHidden = false
export async function hideSplash() {
  if (!isNativeApp || splashHidden) return
  splashHidden = true
  try {
    const { SplashScreen } = await import('@capacitor/splash-screen')
    await SplashScreen.hide()
  } catch (e) { /* plugin missing in an old build - nothing to hide */ }
}

// Everything the web app needs to behave like an app inside the iOS shell. A no-op in the browser.
export function installNativeShell() {
  if (!isNativeApp) return
  document.documentElement.classList.add('native-app')

  // iOS zooms the page in when a text field with a font smaller than 16px gets focus, and leaves it zoomed - in an
  // app that reads as a broken layout (nav under the status bar, page cut off at the side). Pinch-zoom goes with it,
  // as in any native app; the website itself keeps both.
  const viewport = document.querySelector('meta[name="viewport"]')
  if (viewport) viewport.setAttribute('content', viewport.getAttribute('content') + ', maximum-scale=1, user-scalable=no')

  // Links to other sites open in an in-app Safari sheet instead of replacing the app's own page.
  // mailto:/tel: are left alone: the web view hands those to iOS itself.
  document.addEventListener('click', e => {
    if (e.defaultPrevented || e.button !== 0) return
    const a = e.target.closest?.('a[href]')
    if (!a || !isExternalWebUrl(a.href)) return
    e.preventDefault()
    openInBrowser(new URL(a.href, window.location.href).href)
  })
  const nativeOpen = window.open.bind(window)
  window.open = (url, target, features) => {
    if (url && isExternalWebUrl(url)) {
      openInBrowser(new URL(url, window.location.href).href)
      return null
    }
    return nativeOpen(url, target, features)
  }

  setTimeout(hideSplash, 8000)
  syncStatusBar()
  const meta = document.querySelector('meta[name="theme-color"]')
  if (meta) new MutationObserver(syncStatusBar).observe(meta, { attributes: true, attributeFilter: ['content'] })
}
