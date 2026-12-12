// Google and Apple sign-in in the iPhone app. Google's web button can't run inside the app (Google refuses sign-in
// in embedded web views), so the app uses the native SDKs and sends the resulting ID token to the backend, the same
// way the web button does. Apple is offered alongside Google, as App Store guideline 4.8 asks of an app with Google.
import { isNativeApp } from './native'
import api from './api'

const IOS_CLIENT_ID = import.meta.env.VITE_GOOGLE_IOS_CLIENT_ID
const APP_ID = 'no.quizzes.app'

export const nativeGoogleAvailable = isNativeApp && !!IOS_CLIENT_ID
export const nativeAppleAvailable = isNativeApp

// The module, never the plugin itself: a Capacitor plugin answers to "then" too, so an async function that
// resolves with it never finishes (see services/push.js).
let pluginModule = null
let initialized = null
async function socialLogin() {
  if (!pluginModule) pluginModule = await import('@capgo/capacitor-social-login')
  if (!initialized) {
    initialized = pluginModule.SocialLogin.initialize({
      ...(IOS_CLIENT_ID ? { google: { iOSClientId: IOS_CLIENT_ID, mode: 'online' } } : {}),
      // useProperTokenExchange: hand over Apple's one-time authorization code, which the backend exchanges so it
      // can revoke the app's access when the account is deleted (as Apple requires)
      apple: { clientId: APP_ID, useProperTokenExchange: true },
    }).catch(e => { initialized = null; throw e })
  }
  await initialized
  return pluginModule
}

// The player closing the Google/Apple sheet themselves isn't an error worth showing
export function isCancelled(e) {
  const text = `${e?.code || ''} ${e?.message || e || ''}`.toLowerCase()
  return /cancel|1001|-5\b|user canceled|user cancelled/.test(text)
}

/** Resolves with the backend's AuthResponse ({ token, displayName, role }). */
export async function signInWithGoogleNative() {
  const { SocialLogin } = await socialLogin()
  const res = await SocialLogin.login({ provider: 'google', options: { scopes: ['email', 'profile'] } })
  const idToken = res?.result?.idToken
  if (!idToken) throw new Error('Google returned no ID token')
  return api.loginWithGoogle(idToken)
}

/** Resolves with the backend's AuthResponse ({ token, displayName, role }). */
export async function signInWithApple() {
  const { SocialLogin } = await socialLogin()
  const res = await SocialLogin.login({ provider: 'apple', options: { scopes: ['email', 'name'] } })
  const result = res?.result || {}
  if (!result.idToken) throw new Error('Apple returned no identity token')
  return api.loginWithApple({
    identityToken: result.idToken,
    authorizationCode: result.authorizationCode || null,
    givenName: result.profile?.givenName || null,
    familyName: result.profile?.familyName || null,
  })
}

// Logging out of Quizzes also forgets the Google account picked in the app, so the next sign-in can choose another.
if (nativeGoogleAvailable) {
  window.addEventListener('quiz:logout', () => {
    if (pluginModule) pluginModule.SocialLogin.logout({ provider: 'google' }).catch(() => {})
  })
}
