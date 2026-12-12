import { reactive, watch } from 'vue'
import api from './api'
import auth from './auth'
import { lang, t } from '../i18n'
import { isNativeApp } from './native'

// Push notifications in the iOS app: "today's quiz is ready" each morning and "your quiz has been marked".
// The server decides when to send (see backend service/push); this file gets the phone's token to it, keeps the
// two switches in step, and opens the right page when a notification is tapped. iOS asks the player's permission
// only when they turn notifications on themselves (the account page, or the card after handing in a daily quiz),
// never unprompted at start-up. Does nothing in the browser.

const TOKEN_KEY = 'quiz_push_token'
const PROMPT_DISMISSED_KEY = 'quiz_push_prompt_dismissed'

export const push = reactive({
  supported: isNativeApp,
  permission: 'unknown', // 'prompt' | 'granted' | 'denied' once known
  settings: null, // { dailyReminder, quizGraded } once this phone is registered for the signed-in player
  busy: false,
  error: '',
})

// Returns the module, never the plugin itself: a Capacitor plugin is a proxy that answers to every property -
// "then" included - so resolving an async function with it makes the await call a native "then" that never answers.
let pluginModule = null
async function pushModule() {
  if (!pluginModule) pluginModule = await import('@capacitor/push-notifications')
  return pluginModule
}

function storedToken() {
  try { return localStorage.getItem(TOKEN_KEY) } catch (e) { return null }
}

const signedInPlayer = () => auth.isAuthenticated.value && !auth.isGuest.value && !auth.isAdmin.value

async function sendToken(token, settings) {
  if (!signedInPlayer()) return
  try {
    push.settings = await api.registerPushDevice({ token, lang, ...settings })
    push.error = ''
  } catch (e) {
    push.error = e.response?.data?.message || t('Kunne ikke lagre varslingsinnstillingene.')
  }
}

async function refreshPermission() {
  const P = (await pushModule()).PushNotifications
  const { receive } = await P.checkPermissions()
  // 'prompt-with-rationale' is Android's; on iOS it never comes, but treat it as not asked yet either way
  push.permission = receive === 'granted' ? 'granted' : receive === 'denied' ? 'denied' : 'prompt'
  return push.permission
}

/** Called once from main.js with the router, so a tapped notification can open its page. */
export async function initPush(router) {
  if (!isNativeApp) return
  const P = (await pushModule()).PushNotifications

  await P.addListener('registration', ({ value }) => {
    try { localStorage.setItem(TOKEN_KEY, value) } catch (e) { /* private mode can't happen in the app */ }
    sendToken(value)
  })
  await P.addListener('registrationError', err => {
    push.error = err?.error || t('Kunne ikke slå på varsler.')
    push.busy = false
  })
  await P.addListener('pushNotificationActionPerformed', ({ notification }) => {
    const path = notification?.data?.path
    if (typeof path === 'string' && path.startsWith('/')) router.isReady().then(() => router.push(path))
  })

  // Sign-out: tell the server this phone is no longer theirs while the old sign-in still works (auth.js fires
  // this before it forgets the token). Signing in again re-registers below.
  window.addEventListener('quiz:logout', e => {
    const token = storedToken()
    push.settings = null
    if (token && e.detail?.token) api.unregisterPushDevice(token, e.detail.token).catch(() => {})
  })

  // Already allowed: re-register on every start (Apple can hand out a new token) and on every sign-in.
  const registerIfAllowed = async () => {
    if (signedInPlayer() && (await refreshPermission()) === 'granted') P.register()
  }
  watch(() => auth.isAuthenticated.value, registerIfAllowed)
  registerIfAllowed()
}

/** The player turned notifications on: asks iOS (the first time) and registers. Returns whether they're on now. */
export async function enablePush() {
  if (!isNativeApp) return false
  push.busy = true
  push.error = ''
  try {
    const P = (await pushModule()).PushNotifications
    let permission = await refreshPermission()
    if (permission === 'prompt') {
      const { receive } = await P.requestPermissions()
      permission = push.permission = receive === 'granted' ? 'granted' : 'denied'
    }
    if (permission !== 'granted') return false
    await P.register() // the 'registration' listener sends the token
    return true
  } catch (e) {
    console.warn('Could not turn on push notifications:', e)
    push.error = t('Kunne ikke slå på varsler.')
    return false
  } finally {
    push.busy = false
  }
}

/** One of the two switches on the account page. */
export async function updatePushSettings(changes) {
  const token = storedToken()
  if (!token) return
  await sendToken(token, changes)
}

/** The card after handing in a daily quiz: shown until the player has answered iOS or closed it once. */
export function pushPromptWanted() {
  if (!isNativeApp || push.permission !== 'prompt') return false
  try { return !localStorage.getItem(PROMPT_DISMISSED_KEY) } catch (e) { return false }
}

export function dismissPushPrompt() {
  try { localStorage.setItem(PROMPT_DISMISSED_KEY, '1') } catch (e) { /* nothing to remember it in */ }
}
