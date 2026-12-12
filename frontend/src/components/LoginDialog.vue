<template>
  <Transition name="dialog">
    <div v-if="loginDialog.state.open" class="modal-backdrop" @click.self="!loggingIn && close()">
      <section ref="dialogEl" class="modal login-modal" tabindex="-1" role="dialog" aria-modal="true" :aria-label="$t('Logg inn')">
        <button type="button" class="login-close" :aria-label="$t('Lukk§LoginDialogT')" @click="close">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18" /></svg>
        </button>
        <div v-if="error" class="banner error">{{ error }}</div>
  
          <div v-if="loggingIn" class="login-progress">
            <span class="spinner"></span>
            <div>
              <div>{{ $t('Logger deg inn…') }}</div>
              <div v-if="slowLogin" style="color:var(--text-dim); font-size:0.85rem; margin-top:4px;">
                {{ $t('Jobber fortsatt - dette tar lengre tid enn vanlig.') }}
              </div>
            </div>
          </div>
  
          <template v-if="!loggingIn">
            <div class="landing-login-head">
              <template v-if="passwordStage === 'forgot'">
                <h2>{{ $t('Glemt passord') }}</h2>
                <p>{{ $t('Skriv e-postadressen din, så sender vi en lenke der du kan lage et nytt passord.') }}</p>
              </template>
              <template v-else>
                <h2>{{ tab === 'register' ? $t('Opprett konto') : $t('Logg inn') }}</h2>
                <p>{{ loginDialog.state.reason || (tab === 'register' ? $t('Opprett en gratis konto for å lagre poengene og quizene dine.') : $t('Logg inn for å lagre poengene og quizene dine.')) }}</p>
              </template>
            </div>

            <!-- Google: for signing in and for a new account alike - drawn as a quiet outlined button so the form's own
                 filled button is the one main action in the dialog.
                 Google's own rendered button keeps changing appearance out from under us (a
                 filled_black pill on first paint, then Chrome silently swaps it for its own
                 native, unstylable "Continue as ..." card once it spots an existing session -
                 confirmed live, and use_fedcm_for_button:false didn't stop it either). Rather
                 than keep chasing whatever Google/Chrome decides to render, this button is
                 entirely ours - real markup, real CSS, will never change again - and Google's
                 actual button is rendered into the invisible overlay layered on top of it, so
                 every click still goes through Google's real, working auth flow underneath.
                 Until the optional cookies are accepted there is no Google script and so no overlay:
                 then our own button takes the click and asks for that consent first (below),
                 instead of the dialog opening on a cookie notice. -->
            <!-- Hidden (not removed) while resetting a password - that is about the email account only, and keeping it
                 in the page keeps Google's rendered button alive for when they go back. -->
            <!-- The iPhone app: Apple's and Google's own sign-in sheets (services/nativeLogin.js). Apple first, drawn as
                 Apple's white button (Apple's design rules), Google as the same outlined button as on the web. -->
            <div v-if="nativeAppleAvailable" v-show="passwordStage !== 'forgot'" class="native-login">
              <button type="button" class="apple-login-btn" @click="nativeSignIn('apple')">
                <svg viewBox="0 0 17 20" width="16" height="19" aria-hidden="true"><path fill="currentColor" d="M14.1 10.6c0-2.6 2.1-3.8 2.2-3.9-1.2-1.8-3.1-2-3.7-2-1.6-.2-3.1.9-3.9.9-.8 0-2-.9-3.4-.9-1.7 0-3.3 1-4.2 2.6-1.8 3.1-.5 7.7 1.3 10.2.9 1.2 1.9 2.6 3.2 2.6 1.3-.1 1.8-.8 3.3-.8 1.6 0 2 .8 3.4.8 1.4 0 2.3-1.3 3.1-2.5 1-1.4 1.4-2.8 1.4-2.9 0 0-2.7-1-2.7-4.1zM11.6 3c.7-.9 1.2-2 1-3.2-1 0-2.2.7-3 1.5-.6.7-1.2 1.9-1.1 3.1 1.2.1 2.3-.6 3.1-1.4z"/></svg>
                <span>{{ $t('Fortsett med Apple') }}</span>
              </button>
              <button v-if="nativeGoogleAvailable" type="button" class="google-fake-btn native-google-btn" @click="nativeSignIn('google')">
                <span class="google-fake-btn-icon" aria-hidden="true">
                  <svg viewBox="0 0 48 48" width="18" height="18">
                    <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/>
                    <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/>
                    <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/>
                    <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/>
                  </svg>
                </span>
                <span>{{ $t('Fortsett med Google') }}</span>
              </button>
              <div class="landing-login-divider"><span>{{ $t('eller med e-post') }}</span></div>
            </div>

            <div v-if="clientIdConfigured" v-show="passwordStage !== 'forgot'">
              <div v-if="askGoogleConsent" class="login-consent">
                <p>{{ $t('Innlogging med Google laster Googles eget skript, som kan sette informasjonskapsler på Googles domene.') }}</p>
                <div class="login-consent-actions">
                  <button type="button" class="btn btn-secondary btn-sm" @click="askGoogleConsent = false">{{ $t('Avbryt') }}</button>
                  <button type="button" class="btn btn-primary btn-sm" @click="acceptGoogleCookies">{{ $t('Godta og fortsett') }}</button>
                </div>
              </div>
              <div v-else class="google-btn-slot" :class="{ 'is-nudging': googleNudge && googleLive }">
                <button type="button" class="google-fake-btn" :tabindex="googleLive ? -1 : 0" :aria-hidden="googleLive ? 'true' : undefined" :disabled="loadingScript" @click="onOwnGoogleButtonClick">
                  <span class="google-fake-btn-icon" aria-hidden="true">
                    <svg viewBox="0 0 48 48" width="18" height="18">
                      <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/>
                      <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/>
                      <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/>
                      <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/>
                    </svg>
                  </span>
                  <span>{{ loadingScript ? $t('Laster innlogging…') : $t('Fortsett med Google') }}</span>
                </button>
                <div v-show="googleLive" class="google-real-overlay" ref="buttonEl"></div>
              </div>
              <!-- Google's own button can't be pressed for the visitor, so after the consent step they press once more. -->
              <p v-if="googleNudge && googleLive && !askGoogleConsent" class="login-google-hint" role="status">{{ $t('Klart - trykk på knappen for å velge Google-konto.') }}</p>

              <div class="landing-login-divider"><span>{{ $t('eller med e-post') }}</span></div>
            </div>
            <p v-else-if="!isNativeApp" style="color:var(--text-dim); font-size:0.85rem; text-align:center;">
              {{ $t('Google-innlogging er ikke satt opp ennå - sett') }} <code>VITE_GOOGLE_CLIENT_ID</code> {{ $t('i frontendens') }}
              <code>.env</code> {{ $t('-fil.') }}
            </p>

            <!-- Email + password: a second, independent sign-in method on the same
                 account table - registering or signing in either way works even if
                 the other method was used first (see AuthService on the backend).
                 Always on show (it used to unfold on a click, which made the whole dialog jump). -->
            <div class="login-form-area">
              <template v-if="passwordStage === 'signin'">
                <!-- name/id and autocomplete="username" + "current-password" are what password managers (Chrome, Safari,
                     iCloud Keychain, 1Password ...) look for to offer saving and filling in the login - "email" alone
                     isn't paired with the password by all of them. -->
                <form id="login-form" name="login" method="post" action="#" @submit.prevent="submitPasswordLogin">
                  <div class="field">
                    <label>{{ $t('E-post') }}<input id="login-email" name="email" type="email" v-model="loginEmail" autocomplete="username" inputmode="email" autocapitalize="off" spellcheck="false" :placeholder="$t('du@eksempel.no')" /></label>
                  </div>
                  <div class="field login-pw-field">
                    <label>{{ $t('Passord') }}<input id="login-password" name="password" type="password" v-model="loginPassword" autocomplete="current-password" :placeholder="$t('Passordet ditt')" /></label>
                    <a href="#" class="login-forgot" @click.prevent="passwordStage = 'forgot'">{{ $t('Glemt passord?') }}</a>
                  </div>
                  <button type="submit" class="btn btn-primary login-submit" :disabled="passwordBusy" :aria-busy="passwordBusy">
                    {{ passwordBusy ? $t('Logger inn…') : $t('Logg inn') }}
                  </button>
                </form>
                <p v-if="needsVerification && !resendSent" class="login-form-link">
                  <a href="#" @click.prevent="submitResendVerification">{{ $t('Send bekreftelses-e-posten på nytt') }}</a>
                </p>
                <p v-else-if="resendSent" class="page-subtitle" style="text-align:center; margin-top:10px;">
                  {{ $t('Hvis den e-postadressen må bekreftes, har vi sendt en ny lenke.') }}
                </p>
                <template v-if="needsVerification">
                  <form v-if="changeEmailOpen" class="login-change-email" @submit.prevent="submitChangeEmail(loginEmail, loginPassword)">
                    <div class="field">
                      <label>{{ $t('Riktig e-postadresse') }}<input type="email" v-model="changeEmailValue" autocomplete="email" :placeholder="$t('du@eksempel.no')" /></label>
                    </div>
                    <button type="submit" class="btn btn-secondary" style="width:100%;" :disabled="passwordBusy || !changeEmailValue.trim()">
                      {{ passwordBusy ? $t('Sender…') : $t('Send lenken til denne adressen') }}
                    </button>
                  </form>
                  <p v-else-if="changedTo" class="page-subtitle" style="text-align:center; margin-top:10px;">
                    {{ $t('Vi har sendt en ny bekreftelseslenke til {0}.', [changedTo]) }}
                  </p>
                  <p v-else class="login-form-link">
                    <a href="#" @click.prevent="openChangeEmail(loginEmail)">{{ $t('Skrev du feil e-postadresse? Endre den') }}</a>
                  </p>
                </template>
              </template>

              <template v-else-if="passwordStage === 'register'">
                <template v-if="!registerSent">
                  <form id="register-form" name="register" method="post" action="#" @submit.prevent="submitRegister">
                    <div class="field">
                      <label>{{ $t('Navn') }}<input id="register-name" name="name" type="text" v-model="registerName" autocomplete="name" :placeholder="$t('Navnet ditt')" /></label>
                    </div>
                    <div class="field">
                      <label>{{ $t('E-post') }}<input id="register-email" name="email" type="email" v-model="registerEmail" autocomplete="username" inputmode="email" autocapitalize="off" spellcheck="false" :placeholder="$t('du@eksempel.no')" /></label>
                    </div>
                    <div class="field">
                      <label>{{ $t('Passord') }}<input id="register-password" name="new-password" type="password" v-model="registerPassword" autocomplete="new-password" :placeholder="$t('Minst 8 tegn')" /></label>
                    </div>
                    <button type="submit" class="btn btn-primary login-submit" :disabled="passwordBusy" :aria-busy="passwordBusy">
                      {{ passwordBusy ? $t('Oppretter konto…') : $t('Opprett konto') }}
                    </button>
                  </form>
                </template>
                <template v-else>
                  <p class="page-subtitle" style="margin-top:0;">
                    {{ $t('Nesten ferdig! Vi har sendt en bekreftelseslenke til') }}
                    <strong class="login-sent-to">{{ changedTo || registerEmail.trim() }}</strong>.
                    {{ $t('Den virker i 30 minutter - klikk på den før du logger inn.') }}
                  </p>
                  <form v-if="changeEmailOpen" class="login-change-email" @submit.prevent="submitChangeEmail(changedTo || registerEmail, registerPassword)">
                    <div class="field">
                      <label>{{ $t('Riktig e-postadresse') }}<input type="email" v-model="changeEmailValue" autocomplete="email" :placeholder="$t('du@eksempel.no')" /></label>
                    </div>
                    <button type="submit" class="btn btn-secondary" style="width:100%;" :disabled="passwordBusy || !changeEmailValue.trim()">
                      {{ passwordBusy ? $t('Sender…') : $t('Send lenken til denne adressen') }}
                    </button>
                  </form>
                  <p v-else class="login-form-link">
                    <a href="#" @click.prevent="openChangeEmail(changedTo || registerEmail)">{{ $t('Feil adresse? Endre den') }}</a>
                  </p>
                </template>
              </template>

              <template v-else-if="passwordStage === 'forgot'">
                <template v-if="!forgotSent">
                  <div class="field">
                    <label>{{ $t('E-post') }}<input type="email" v-model="forgotEmail" autocomplete="email" :placeholder="$t('du@eksempel.no')" /></label>
                  </div>
                  <button class="btn btn-primary login-submit" :disabled="passwordBusy || !forgotEmail.trim()" @click="submitForgotPassword">
                    {{ passwordBusy ? $t('Sender…') : $t('Send lenke for å nullstille') }}
                  </button>
                </template>
                <p v-else class="page-subtitle" style="margin-top:0;">
                  {{ $t('Hvis den e-postadressen har en konto med passord, har vi sendt en lenke for å nullstille det.') }}
                </p>
                <p class="login-form-link">
                  <a href="#" @click.prevent="passwordStage = 'signin'">{{ $t('← Tilbake til innlogging') }}</a>
                </p>
              </template>
            </div>

            <!-- Signing in or making an account: one line at the bottom switches between them (it used to be two tabs
                 at the top, one more choice before anything else). Joining a game with a room code lives on the front
                 page, not here. -->
            <p v-if="passwordStage === 'register'" class="login-switch">
              {{ $t('Har du allerede konto?') }}
              <a href="#" @click.prevent="passwordStage = 'signin'">{{ $t('Logg inn') }}</a>
            </p>
            <p v-else-if="passwordStage === 'signin'" class="login-switch">
              {{ $t('Ny her?') }}
              <a href="#" @click.prevent="switchToRegister">{{ $t('Lag en gratis konto') }}</a>
            </p>
          </template>
      </section>
    </div>
  </Transition>
</template>

<script setup>
import { t as _t } from '../i18n'
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../services/api'
import auth from '../services/auth'
import cookieConsent from '../services/cookieConsent'
import { loadScript } from '../services/loadScript'
import { safeRedirectTarget } from '../router'
import loginDialog from '../services/loginDialog'
import { peekInvite, takeInviteRoute } from '../services/pendingInvite'
import { useEscapeKey } from '../composables/useEscapeKey'
import { isNativeApp } from '../services/native'
import { isCancelled, nativeAppleAvailable, nativeGoogleAvailable, signInWithApple, signInWithGoogleNative } from '../services/nativeLogin'

const GIS_SCRIPT_URL = 'https://accounts.google.com/gsi/client'

const route = useRoute()
const router = useRouter()
const buttonEl = ref(null)
const dialogEl = ref(null)

const error = ref('')
const loadingScript = ref(false)
const loggingIn = ref(false)
const slowLogin = ref(false)
const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID
// Google blocks its sign-in inside an app's embedded web view, so the iOS app offers e-mail sign-in only.
const clientIdConfigured = !!clientId && !isNativeApp

// The <script> tag in index.html loads Google's Identity Services library
// asynchronously - it may not have finished (or even started) by the time this
// component mounts, especially on a slow connection or a fresh incognito session
// with nothing cached. Poll briefly instead of assuming it's already there.
function waitForGoogleIdentity(timeoutMs = 10000) {
  return new Promise((resolve, reject) => {
    const start = Date.now()
    const check = () => {
      if (window.google?.accounts?.id) {
        resolve()
      } else if (Date.now() - start > timeoutMs) {
        reject(new Error('Google Identity Services script did not load in time'))
      } else {
        setTimeout(check, 100)
      }
    }
    check()
  })
}

let googleReady = false

// The Google Identity Services script itself only ever loads once cookie
// consent has been accepted (see CookieConsentBanner.vue) - it can set
// cookies on Google's own domain the moment it runs. Not loaded at all in
// index.html; loadScript() injects it here, on demand, the first time the dialog is open.
// The dialog's DOM is rebuilt every time it opens, so Google's button is rendered again each time.
async function setupGoogleButton() {
  if (!clientIdConfigured || !loginDialog.state.open || cookieConsent.state.status !== 'accepted') return
  loadingScript.value = true
  try {
    if (!googleReady) {
      await loadScript(GIS_SCRIPT_URL)
      await waitForGoogleIdentity()
      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: handleCredentialResponse
      })
      googleReady = true
    }
    await nextTick()
    // Rendered into .google-real-overlay, which sits invisibly on top of our own
    // .google-fake-btn (see template) - whatever Google/Chrome decides this looks
    // like (plain button, personalized FedCM card, or anything they change it to
    // next) no longer matters, since the user never sees it.
    if (buttonEl.value) {
      window.google.accounts.id.renderButton(buttonEl.value, {
        theme: 'filled_black',
        shape: 'pill',
        size: 'large',
        text: 'continue_with',
        logo_alignment: 'left',
        width: 320
      })
    }
  } catch (e) {
    error.value = _t('Kunne ikke laste Google-innlogging - sjekk tilkoblingen og prøv å laste siden på nytt.')
  } finally {
    loadingScript.value = false
  }
}

function close() { loginDialog.close() }

// Where a successful sign-in lands: a league invite opened while signed out (see pendingInvite) - even if the
// dialog was opened from somewhere else since - else wherever the opener asked for, else ?redirect= on the
// address, else the dashboard.
function afterLoginTarget() {
  return takeInviteRoute() || loginDialog.state.redirect || safeRedirectTarget(route, '/dashboard')
}

// Google's real button only exists (as the invisible overlay) once its script is in. Before that our own
// button takes the click: without cookie consent it asks for it first.
const askGoogleConsent = ref(false)
const googleNudge = ref(false)
const googleLive = computed(() => cookieConsent.state.status === 'accepted' && !loadingScript.value)

function onOwnGoogleButtonClick() {
  if (cookieConsent.state.status !== 'accepted') askGoogleConsent.value = true
}
function acceptGoogleCookies() {
  askGoogleConsent.value = false
  googleNudge.value = true
  cookieConsent.accept() // the watcher below loads Google's script and renders its button
}
useEscapeKey(() => { if (loginDialog.state.open && !loggingIn.value) close() })

// Opening: put focus on the first thing you can press, and bring up Google's button
watch(() => loginDialog.state.open, async (open) => {
  if (!open) return
  error.value = ''
  loggingIn.value = false // a successful sign-in closes the dialog without clearing this - it must not carry over to the next opening
  slowLogin.value = false
  askGoogleConsent.value = false
  googleNudge.value = false
  changeEmailOpen.value = false
  passwordStage.value = loginDialog.state.tab === 'register' ? 'register' : 'signin'
  setupGoogleButton()
  await nextTick()
  // Focus the dialog itself, not its first field: on a phone that would throw the keyboard up over the Google button.
  dialogEl.value?.focus({ preventScroll: true })
})

// Covers accepting from the banner while the dialog is already open - loads the script immediately instead of needing a refresh.
watch(() => cookieConsent.state.status, () => setupGoogleButton())

async function handleCredentialResponse(response) {
  await finishLogin(() => api.loginWithGoogle(response.credential))
}

// The iPhone app's Apple / Google buttons. Closing the sheet without picking an account just leaves the dialog as it was.
async function nativeSignIn(provider) {
  await finishLogin(provider === 'apple' ? signInWithApple : signInWithGoogleNative, true)
}

async function finishLogin(signIn, quietCancel = false) {
  error.value = ''
  loggingIn.value = true
  slowLogin.value = false
  // Surface it if the request is taking a while, rather than leaving a bare spinner
  // with no indication of whether it's still working or has silently stalled.
  const slowTimer = setTimeout(() => { slowLogin.value = true }, 2500)

  try {
    const result = await signIn()
    auth.login({ token: result.token, displayName: result.displayName, role: result.role })
    const target = afterLoginTarget()
    loginDialog.close()
    router.push(target)
  } catch (e) {
    if (!(quietCancel && !e.response && isCancelled(e))) {
      if (!e.response) console.warn('Sign-in failed:', e)
      error.value = e.response?.data?.message || _t('Innloggingen mislyktes. Prøv igjen.')
    }
    loggingIn.value = false
  } finally {
    clearTimeout(slowTimer)
  }
}

// --- Email + password (independent of the Google flow above) ---
const passwordStage = ref('signin') // 'signin' | 'register' | 'forgot'
const tab = computed(() => (passwordStage.value === 'register' ? 'register' : 'signin')) // "forgot" lives under the sign-in tab
const passwordBusy = ref(false)

const loginEmail = ref('')
const loginPassword = ref('')

const registerName = ref('')
const registerEmail = ref('')
const registerPassword = ref('')
const registerSent = ref(false)

const forgotEmail = ref('')
const forgotSent = ref(false)

// Set when loginWithPassword fails specifically because the account exists,
// the password's right, but the email hasn't been clicked-to-verify yet (see
// AuthService#loginWithPassword) - offers a resend right where the person's
// already stuck, instead of making them go find "forgot password" for a
// problem that isn't actually about their password.
const needsVerification = ref(false)
const resendSent = ref(false)

// A mistyped address at sign-up: while the account is unconfirmed it can be moved to the right address
// (the password, still in this form, proves it's theirs) - see AuthService#changeUnverifiedEmail.
const changeEmailOpen = ref(false)
const changeEmailValue = ref('')
const changedTo = ref('')

function openChangeEmail(current) {
  error.value = ''
  changeEmailValue.value = (current || '').trim()
  changeEmailOpen.value = true
}

async function submitChangeEmail(currentEmail, password) {
  error.value = ''
  passwordBusy.value = true
  try {
    const newEmail = changeEmailValue.value.trim()
    await api.changeUnverifiedEmail((currentEmail || '').trim(), password, newEmail, peekInvite())
    changedTo.value = newEmail.toLowerCase()
    if (passwordStage.value === 'signin') loginEmail.value = changedTo.value
    changeEmailOpen.value = false
  } catch (e) {
    error.value = e.response?.data?.message || _t('Noe gikk galt - prøv igjen.')
  } finally {
    passwordBusy.value = false
  }
}

function switchToRegister() {
  if (!registerEmail.value) registerEmail.value = loginEmail.value
  passwordStage.value = 'register'
}

async function submitPasswordLogin() {
  error.value = ''
  needsVerification.value = false
  resendSent.value = false
  changeEmailOpen.value = false
  changedTo.value = ''
  passwordBusy.value = true
  try {
    const result = await api.loginWithPassword(loginEmail.value.trim(), loginPassword.value)
    loginPassword.value = '' // don't keep it around in memory for the next person at this device
    auth.login({ token: result.token, displayName: result.displayName, role: result.role })
    const target = afterLoginTarget()
    loginDialog.close()
    router.push(target)
  } catch (e) {
    const message = e.response?.data?.message || _t('Innloggingen mislyktes. Prøv igjen.')
    error.value = message
    needsVerification.value = /bekreft e-postadressen|verify your email/i.test(message)
  } finally {
    passwordBusy.value = false
  }
}

async function submitResendVerification() {
  error.value = ''
  passwordBusy.value = true
  try {
    await api.resendVerification(loginEmail.value.trim())
    resendSent.value = true
  } catch (e) {
    error.value = e.response?.data?.message || _t('Noe gikk galt - prøv igjen.')
  } finally {
    passwordBusy.value = false
  }
}

async function submitRegister() {
  error.value = ''
  passwordBusy.value = true
  try {
    // An invite being signed up from rides along in the confirmation link (it may be opened on another device).
    await api.register(registerEmail.value.trim(), registerPassword.value, registerName.value.trim(), peekInvite())
    registerSent.value = true
    changeEmailOpen.value = false
    changedTo.value = ''
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke opprette kontoen din. Prøv igjen.')
  } finally {
    passwordBusy.value = false
  }
}

async function submitForgotPassword() {
  error.value = ''
  passwordBusy.value = true
  try {
    await api.requestPasswordReset(forgotEmail.value.trim())
    forgotSent.value = true
  } catch (e) {
    // The backend always responds the same way regardless of whether the email
    // exists (see AuthService#requestPasswordReset) - a genuine error here
    // means something else went wrong (network, validation), worth surfacing.
    error.value = e.response?.data?.message || _t('Noe gikk galt - prøv igjen.')
  } finally {
    passwordBusy.value = false
  }
}
</script>

<style scoped>
/* The iPhone app's sign-in buttons: same size and shape as the web's Google button, stacked */
.native-login { display: flex; flex-direction: column; align-items: center; gap: 12px; }
.apple-login-btn,
.native-google-btn {
  position: static;
  width: 320px;
  max-width: 100%;
  height: 48px;
}
/* Apple's own "white" Sign in with Apple style: white, black text and logo */
.apple-login-btn {
  display: flex; align-items: center; justify-content: center; gap: 10px;
  background: #fff; color: #000; border: none; border-radius: 999px;
  font: 600 0.95rem var(--font-body); cursor: pointer;
}
.apple-login-btn:active, .native-google-btn:active { transform: scale(0.99); }
.login-sent-to { color: var(--text); word-break: break-all; }
.login-change-email { margin-top: 12px; }
.login-modal { max-width: 420px; position: relative; padding: 28px 28px 24px; }
.login-close {
  position: absolute; top: 10px; right: 10px; width: 36px; height: 36px; padding: 0;
  display: grid; place-items: center; border: none; border-radius: var(--radius-md);
  background: transparent; color: var(--text-dim); cursor: pointer;
}
.login-close:hover { background: rgb(var(--fg-rgb) / 0.06); color: var(--text); }
.login-close svg { width: 18px; height: 18px; }
.login-modal .landing-login-head { margin-bottom: 16px; padding-right: 28px; }
.login-modal .landing-login-head h2 { text-align: left; }
.login-modal:focus { outline: none; }

/* Calm labels: sentence case instead of the app's spaced-out capitals, which made the small form look busy */
.login-modal .field { margin-bottom: 14px; }
.login-modal .field label { text-transform: none; letter-spacing: normal; font-size: 0.88rem; color: var(--text); }
.login-pw-field { position: relative; }
.login-forgot { position: absolute; top: 0; right: 0; font-size: 0.82rem; color: var(--text-dim); }
.login-forgot:hover { color: var(--text); }
.login-submit { width: 100%; margin-top: 4px; }

/* Google: full width, outlined - the form's filled button is the main action */
.login-modal .google-btn-slot { width: 100%; height: 50px; }
.login-modal .google-fake-btn { background: transparent; color: var(--text); border: 1px solid rgb(var(--fg-rgb) / 0.22); border-radius: var(--radius-md); }
.login-modal .google-btn-slot:hover .google-fake-btn { background: rgb(var(--fg-rgb) / 0.06); }
.login-modal .google-btn-slot:active .google-fake-btn { background: rgb(var(--fg-rgb) / 0.1); }
.login-modal .google-fake-btn-icon { background: none; padding: 0; width: 18px; height: 18px; }
.login-modal .google-fake-btn:disabled { opacity: 0.7; cursor: progress; }
.login-modal .google-btn-slot.is-nudging .google-fake-btn { outline: 2px solid var(--gold); outline-offset: 3px; }
.login-google-hint { margin: 10px 0 0; text-align: center; font-size: 0.85rem; color: var(--gold-ink); }
.login-consent { padding: 12px 14px; border: 1px solid var(--border); border-radius: var(--radius-md); font-size: 0.86rem; color: var(--text-dim); }
.login-consent p { margin: 0 0 10px; line-height: 1.45; }
.login-consent-actions { display: flex; gap: 8px; justify-content: flex-end; }

.login-form-link { margin: 10px 0 0; text-align: center; font-size: 0.9rem; }
.login-switch { margin: 18px 0 0; padding-top: 14px; border-top: 1px solid var(--border); text-align: center; font-size: 0.9rem; color: var(--text-dim); }
.login-switch a { font-weight: 600; color: var(--text); white-space: nowrap; }

/* On a phone the dialog is a sheet anchored to the bottom, so the switch line at the bottom stays under the thumb
   whichever form is showing - the sheet grows upwards. (It used to keep a fixed height for the old tabs at the top.) */
@media (max-width: 760px) {
  .login-switch { margin-top: 12px; padding-top: 12px; }
}
</style>
