<template>
  <div v-spotlight="'.dashboard-feature-card, .dashboard-join-card, .dashboard-report-callout'" class="dashboard">
    <AdventBanner />
    <p class="dashboard-welcome">{{ $t('Velkommen tilbake,') }} <strong>{{ auth.state.displayName }}</strong></p>
    <TipsModal id="dashboard" :tips="getTips('dashboard')" />

    <div class="dashboard-hero-row">
      <section class="dashboard-hero">
        <span class="dashboard-hero-eyebrow">{{ heroEyebrow }}</span>
        <h1>{{ $t('Dagens quiz§DashboardViewJ') }}</h1>
        <!-- Today, your answers and your week, as pages you swipe or step through. Hidden (space kept) until we know
             whether today's quiz is played - otherwise "Spill dagens quiz" flashes before switching to "Se resultatet". -->
        <div class="dashboard-hero-body">
        <!-- While we wait: the shape of what's coming (the ring, two lines, the button) instead of an empty box -->
        <div v-if="heroPending" class="dashboard-hero-skeleton" aria-hidden="true">
          <div class="dashboard-hero-skeleton-today">
            <span class="skeleton dashboard-hero-skeleton-ring"></span>
            <span class="dashboard-hero-skeleton-lines">
              <span class="skeleton skeleton-line" style="width: 85%"></span>
              <span class="skeleton skeleton-line" style="width: 60%"></span>
            </span>
          </div>
          <span class="skeleton dashboard-hero-skeleton-button"></span>
        </div>
        <DailyQuizHeroPages :quiz="todayQuiz" :lede="hero.lede" :pending="heroPending" />
        <div class="dashboard-hero-actions dashboard-hero-status" :class="{ 'is-pending': heroPending }" :aria-busy="heroPending">
          <router-link v-magnet="!hero.done && !heroPending" :to="hero.to" class="btn" :class="hero.done ? 'btn-secondary' : 'btn-primary btn-lg'">{{ hero.button }} <span class="btn-arrow">→</span></router-link>
          <router-link to="/daily-quiz" class="dashboard-hero-link link-grow">{{ $t('Tidligere quizer og ukestilling') }}</router-link>
        </div>
        </div>
      </section>

      <div class="dashboard-side">
        <!-- This week's grid, as a mini board (Lag en quiz lives in the Mine quizer menu) -->
        <WeeklyGridCard />
        <!-- One compact row - the grid card above takes the room, so the Dagens quiz box beside them doesn't grow tall -->
        <router-link to="/join" class="dashboard-join-card dashboard-join-row" :style="{ '--card-accent': 'var(--violet)', '--card-ink': 'var(--violet-ink)' }">
          <span class="dash-icon" aria-hidden="true"><AppIcon name="swap" /></span>
          <span class="dashboard-join-row-text">
            <strong>{{ $t('Bli med i et spill') }}</strong>
            <small>{{ $t('Har du en romkode?') }}</small>
          </span>
          <span class="dashboard-join-row-cta">{{ $t('Bli med') }} →</span>
        </router-link>
      </div>
    </div>

    <!-- Your leagues, with today's matchup - the "your opponent has played, you haven't" nudge shows here when you come back -->
    <section v-if="leagues" class="dashboard-leagues">
      <div class="dashboard-leagues-head">
        <h2 class="dashboard-section-title" :style="{ '--section-accent': 'var(--gold)' }">{{ $t('Ligaene dine') }}</h2>
        <router-link to="/ligaer" class="dashboard-leagues-all">{{ leagues.length ? $t('Alle ligaer →') : $t('Ligaer →') }}</router-link>
      </div>
      <div v-if="leagues.length" class="dashboard-leagues-list">
        <LeagueCardItem v-for="c in leagues.slice(0, 3)" :key="c.id" :card="c" />
      </div>
      <router-link v-else to="/ligaer/ny" class="dashboard-leagues-empty">
        <AppIcon name="crown" />
        <span><strong>{{ $t('Spill mot vennene dine') }}</strong> {{ $t('Lag en liga på dagens quiz - head-to-head eller på poeng.') }}</span>
        <span class="btn btn-secondary">{{ $t('Opprett en liga') }}</span>
      </router-link>
    </section>


    <template v-for="section in dashboardSections" :key="section.title">
      <h2 v-reveal class="dashboard-section-title" :style="{ '--section-accent': section.accent }">{{ section.title }}</h2>
      <div class="dashboard-features">
        <!-- Grouped into pairs so mobile can lay each pair out as its own
             2-tall column and scroll horizontally between columns (see
             .dashboard-feature-column's mobile rule in style.css). On desktop
             display:contents makes this wrapper invisible to layout, so cards
             flow straight into the existing wrapping grid as before. -->
        <div v-for="(column, i) in section.columns" :key="i" class="dashboard-feature-column">
          <router-link
            v-for="(card, j) in column"
            :key="card.to"
            v-reveal="(i * 2 + j) % 4 * 70"
            :to="card.to"
            class="dashboard-feature-card"
            :style="{ '--card-accent': card.accent, '--card-ink': card.ink }"
          >
            <span class="dash-icon" data-draw aria-hidden="true"><AppIcon :name="card.icon" /></span>
            <h3>{{ card.title }}</h3>
            <p>{{ card.description }}</p>
            <span class="dashboard-feature-play">{{ card.cta || $t('Spill →').replace('→', '').trim() }} <span class="dash-arrow">→</span></span>
          </router-link>
        </div>
      </div>
    </template>

    <!-- Deliberately not another small tile in the grid above - buried among
         12 game cards it was easy to miss, and it's not a "way to play" like
         the rest of this page. A full-width, always-visible strip is the
         obvious/findable version of the same link. -->
    <router-link v-reveal to="/report-problem" class="dashboard-report-callout">
      <div>
        <h3>{{ $t('Funnet en feil eller noe forvirrende?') }}</h3>
        <p>{{ $t('Si fra, så tar vi en titt.') }}</p>
      </div>
      <span class="btn btn-secondary">{{ $t('Meld fra om et problem →') }}</span>
    </router-link>

    <!-- "Your quiz has been reviewed": an admin has finished checking answers the player had waiting, so
         their score is final. Shown until they've dismissed it or opened the quiz (that's tracked on
         the server, so it follows them across devices). -->
    <div v-if="reviewNotifications.length" class="modal-backdrop" @click.self="dismissReviewNotifications">
      <div class="modal dq-modal" style="max-width:400px; text-align:center;" role="dialog" aria-modal="true" :aria-label="$t('Dagens quiz er gjennomgått')">
        <div class="dq-empty-icon" style="margin:0 auto 14px;">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5" /></svg>
        </div>
        <h2 class="dq-modal-title" style="margin-bottom:6px;"> {{ reviewNotifications.length === 1 ? $t('Quizen din er') : $t('Quizene dine er') }} {{ $t('gjennomgått') }}</h2>
        <p class="dq-modal-sub">{{ $t('En administrator er ferdig med å sjekke svarene dine - poengsummen din er endelig.') }}</p>
        <div class="dq-list" style="margin:16px 0 20px;">
          <router-link
            v-for="n in reviewNotifications"
            :key="n.setId"
            :to="`/daily-quiz/${n.setId}`"
            class="dq-row"
            @click="dismissReviewNotifications"
          >
            <div class="dq-row-main" style="text-align:left;">
              <div class="dq-row-title">{{ formatQuizDate(n.quizDate) }}</div>
              <div class="dq-row-meta">{{ $t('Se svarene dine§DashboardViewT') }}</div>
            </div>
            <div class="dq-row-end">
              <span class="dq-pill dq-pill--ok">{{ n.score }} / {{ n.maxScore }}</span>
              <svg class="dq-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6" /></svg>
            </div>
          </router-link>
        </div>
        <button class="btn btn-secondary" style="width:100%;" @click="dismissReviewNotifications">{{ $t('Lukk§DashboardViewT') }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import AdventBanner from '../components/AdventBanner.vue'
import TipsModal from '../components/TipsModal.vue'
import { getTips } from '../content/tips'
import { t as _t } from '../i18n'
import { computed, onMounted, ref } from 'vue'
import auth from '../services/auth'
import api from '../services/api'
import AppIcon from '../components/AppIcon.vue'
import DailyQuizHeroPages from '../components/DailyQuizHeroPages.vue'
import WeeklyGridCard from '../components/WeeklyGridCard.vue'
import LeagueCardItem from '../components/league/LeagueCardItem.vue'
import reveal from '../directives/reveal'
import magnet from '../directives/magnet'
import spotlight from '../directives/spotlight'

// Cards are grouped into named sections (rendered as their own labeled block,
// see dashboardSections below) instead of one flat 13-card grid - weekly
// solo quizzes, the pass-the-device/online games, and the non-game "manage
// your quizzes" actions each read as their own thing now, not just a color.
// "Report a problem" isn't in any section - see the callout below instead.

const vReveal = reveal // cards fade up as they scroll into view (see directives/reveal.js)
const vMagnet = magnet // "Spill dagens quiz" leans towards the mouse (see directives/magnet.js)
const vSpotlight = spotlight // light follows the mouse over the cards on dark palettes (see directives/spotlight.js)

// Each section has its own colour from the palette (primary, secondary, accent); [fill, readable ink for icons and text]
const GAME_ACCENT = ['var(--violet)', 'var(--violet-ink)']
const QUIZ_MANAGEMENT_ACCENT = ['var(--gold)', 'var(--gold-ink)']

const dashboardSectionDefs = [
  {
    title: _t('Spill§DashboardViewJ'),
    accent: GAME_ACCENT[0],
    cards: [
      { to: '/grid-battle', icon: 'swap', title: 'Grid Battle', description: _t('En flerspillerversjon av Ukens grid der enheten sendes rundt - bytt på, eller mist et liv i forsøket.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/starting-xi-battle', icon: 'crown', title: 'XI Battle', description: _t('Samme idé som Grid Battle, men for et Starting XI-brett - bytt på å nevne laget.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/tension', icon: 'flame', title: 'Tension', description: _t('En selskapsquiz der enheten sendes rundt - gå for en gjetning med høy verdi, eller spill det trygt.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/501', icon: 'dice', title: '501', description: _t('En dartlignende nedtelling fra 501 - én mot én, sjekk ut mellom 0 og -10 for å vinne.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/imposter', icon: 'cards', title: 'Imposter', description: _t('Én spiller får ikke svaret - finn ut hvem ved å spørre rundt bordet.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/bullseye', icon: 'target', title: 'Bullseye', description: _t('Alle svarer, den med lavest poengsum slås ut hver runde, til én spiller er igjen.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      // No standalone card for Penalty Shootout - it's reached from the XI
      // Battle card above instead, not as its own destination.
      { to: '/flashback', icon: 'medal', title: 'Flashback', description: _t('Gjett det nøyaktige året ut fra et hint - det blir lettere hver runde, men poengene venter ikke.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] },
      { to: '/kategoribrett', icon: 'grid', title: _t('Kategoribrettet'), description: _t('Lag ditt eget brett med kategorier og spørsmål, del inn i lag og spill på storskjerm - perfekt til julebord og quizkvelder.'), accent: GAME_ACCENT[0], ink: GAME_ACCENT[1] }
    ]
  },
  {
    title: _t('Administrer quizene dine'),
    accent: QUIZ_MANAGEMENT_ACCENT[0],
    cards: [
      { to: '/my-quizzes?tab=templates', icon: 'gift', title: _t('Quizmaler'), cta: _t('Åpne'), description: _t('Ferdiglagde quizer publisert av en administrator - last ned en PDF med en gang, eller kopier en for å redigere.'), accent: QUIZ_MANAGEMENT_ACCENT[0], ink: QUIZ_MANAGEMENT_ACCENT[1] },
      { to: '/my-quizzes', icon: 'check', title: _t('Mine quizer'), cta: _t('Åpne'), description: _t('Se på, rediger eller last ned på nytt alt du har lagret.'), accent: QUIZ_MANAGEMENT_ACCENT[0], ink: QUIZ_MANAGEMENT_ACCENT[1] },
      { to: '/suggest-question', icon: 'flask', title: _t('Foreslå et spørsmål'), cta: _t('Foreslå'), description: _t('Legg til i den felles spørsmålsbanken - gjennomgås av en administrator, og kan uansett brukes i dine egne quizer.'), accent: QUIZ_MANAGEMENT_ACCENT[0], ink: QUIZ_MANAGEMENT_ACCENT[1] }
    ]
  }
]

function toColumns(cards) {
  const columns = []
  for (let i = 0; i < cards.length; i += 2) {
    columns.push(cards.slice(i, i + 2))
  }
  return columns
}

const dashboardSections = computed(() =>
  dashboardSectionDefs.map(section => ({ title: section.title, accent: section.accent, columns: toColumns(section.cards) }))
)

// --- Today's quiz, as the hero shows it: not started, under way, handed in, or scored. Reuses the same
// /daily-quiz/active endpoint the Daily Quiz list page itself calls (it lazily creates today's set if it
// doesn't exist yet, and reports this user's own attempt status against it). Until that answer is in -
// and for an admin or a guest, who never ask - the hero is the plain invitation to play.
// A finished, scored quiz is remembered for this tab (per login and per day), so coming back to the dashboard
// shows the result at once while it's refreshed in the background. Other states aren't: "not started" turns
// into "played" the moment you play, and showing the old one first is exactly the flash this avoids.
const todayKey = () => `${auth.state.token}|${new Date().toDateString()}`
const cached = todayQuizCache.key === todayKey() ? todayQuizCache : null
const todayQuiz = ref(cached ? cached.quiz : null)
const askingServer = !(auth.isAdmin.value || auth.isGuest.value)
const heroPending = ref(askingServer && !cached)
const hero = computed(() => {
  const q = todayQuiz.value
  const to = q ? `/daily-quiz/${q.id}` : '/daily-quiz'
  if (q?.status === 'IN_PROGRESS') {
    return { to, lede: _t('Du er i gang med dagens quiz - svarene du har lagret venter på deg.'), button: _t('Fortsett der du slapp') }
  }
  if (q?.status === 'SUBMITTED') {
    return { to, done: true, lede: _t('Svarene dine er sendt inn. En administrator sjekker noen av dem - poengsummen kommer når alt er sjekket.'), button: _t('Se svarene dine§DashboardViewT') }
  }
  if (q?.status === 'GRADED') {
    return { to, done: true, score: `${q.score} / ${q.maxScore}`, lede: _t('Dagens quiz er levert. Et nytt sett med spørsmål kommer i morgen.'), button: _t('Se resultatet') }
  }
  return { to, lede: _t('15 tilfeldige spørsmål i pubquiz-stil - fritekst, et nytt sett hver dag.'), button: _t('Spill dagens quiz§HomeViewT') }
})

// "Levert · fredag 27. november" above the title: where you stand, then today's date.
const heroEyebrow = computed(() => {
  const date = new Date().toLocaleDateString(window.QUIZ_LOCALE, { weekday: 'long', day: 'numeric', month: 'long' })
  const s = todayQuiz.value?.status
  const state = s === 'GRADED' ? _t('Levert') : s === 'SUBMITTED' ? _t('Sendt inn') : s === 'IN_PROGRESS' ? _t('I gang') : null
  return heroPending.value || !state ? date : `${state} · ${date}`
})

// --- "Your quiz has been reviewed" - results an admin finished checking since the player last looked.
const reviewNotifications = ref([])

function formatQuizDate(iso) {
  return new Date(iso).toLocaleDateString(window.QUIZ_LOCALE, { weekday: 'long', day: 'numeric', month: 'long' })
}

async function dismissReviewNotifications() {
  const toDismiss = reviewNotifications.value
  reviewNotifications.value = []
  await Promise.allSettled(toDismiss.map(n => api.dismissDailyQuizReviewNotification(n.setId)))
}

// The leagues section: null until loaded (and for admins and guests, who have none)
const leagues = ref(null)

onMounted(async () => {
  if (!askingServer) return
  // Today's quiz first, and not behind the other requests - it decides what the hero says.
  api.getActiveDailyQuizzes()
    .then(([active]) => {
      todayQuiz.value = active || null
      const graded = todayQuiz.value?.status === 'GRADED'
      todayQuizCache.key = graded ? todayKey() : null
      todayQuizCache.quiz = graded ? todayQuiz.value : null
    })
    .catch(() => { /* a nice-to-have - the hero then just invites you to play */ })
    .finally(() => { heroPending.value = false })
  api.getMyLeagues().then(list => { leagues.value = list }).catch(() => { /* the dashboard works without it */ })
  try {
    reviewNotifications.value = await api.getDailyQuizReviewNotifications()
  } catch (e) {
    // a nice-to-have - the page works without it
  }
})
</script>

<script>
// Lives as long as the tab: what the dashboard last learned about today's quiz.
const todayQuizCache = { key: null, quiz: null }
</script>

<style scoped>
.dashboard-hero-status { transition: opacity 0.2s ease; }
.dashboard-join-card, .dashboard-report-callout { position: relative; }
/* DailyQuizHeroPages and the buttons, with the skeleton laid over them while today's status loads */
.dashboard-hero-body { position: relative; flex: 1; display: flex; flex-direction: column; }
.dashboard-hero-skeleton { position: absolute; inset: 0; display: flex; flex-direction: column; pointer-events: none; }
.dashboard-hero-skeleton-today { flex: 1; display: flex; align-items: center; gap: 22px; margin-top: 6px; }
.dashboard-hero-skeleton-ring { width: 176px; height: 176px; border-radius: 50%; flex-shrink: 0; }
.dashboard-hero-skeleton-lines { flex: 1; display: block; min-width: 0; }
.dashboard-hero-skeleton-button { width: 210px; height: 48px; border-radius: 999px; margin-top: 16px; }
@media (max-width: 760px) {
  .dashboard-hero-skeleton-today { gap: 14px; }
  .dashboard-hero-skeleton-ring { width: 128px; height: 128px; }
}
.dashboard-hero-status.is-pending { opacity: 0; pointer-events: none; }
.dashboard-leagues { margin: 8px 0 28px; }
.dashboard-leagues-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; }
.dashboard-leagues-all { font-size: 0.92rem; font-weight: 600; }
.dashboard-leagues-list { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 10px; }
.dashboard-leagues-empty { display: flex; align-items: center; flex-wrap: wrap; gap: 12px 16px; padding: 16px 18px; border: 1px dashed var(--rule); border-radius: var(--radius-lg); color: inherit; text-decoration: none; }
.dashboard-leagues-empty .app-icon { width: 26px; height: 26px; color: var(--gold-ink); }
.dashboard-leagues-empty > span:nth-child(2) { flex: 1; min-width: 200px; color: var(--text-dim); }
.dashboard-leagues-empty strong { color: var(--text); margin-right: 4px; }
</style>
