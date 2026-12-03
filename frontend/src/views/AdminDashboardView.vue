<template>
  <div v-spotlight="'.dash-card'" class="dash">
    <header class="dash-head">
      <div>
        <h1 class="dash-title">{{ greeting }}</h1>
        <p class="dash-date">{{ dateLabel }}</p>
      </div>
      <button type="button" class="dash-refresh" :disabled="adminOverview.loading" @click="loadAdminOverview(true)">
        {{ adminOverview.loading ? $t('Oppdaterer…') : $t('Oppdater') }}
      </button>
    </header>

    <div v-if="adminOverview.error && !o" class="banner error">{{ $t('Kunne ikke hente oversikten.') }}</div>
    <LoadingSkeleton v-if="!o && !adminOverview.error" />

    <template v-if="o">
      <!-- the numbers -->
      <div class="dash-kpis">
        <div v-for="k in kpis" :key="k.label" class="dash-card dash-kpi">
          <div>
            <span class="dash-kpi-label">{{ k.label }}</span>
            <strong class="dash-kpi-value">{{ k.value }}</strong>
            <small v-if="k.sub" class="dash-kpi-sub" :class="k.subTone">{{ k.sub }}</small>
          </div>
          <span class="dash-kpi-ic"><AppIcon :name="k.icon" /></span>
        </div>
      </div>

      <div class="dash-row">
        <!-- what's waiting -->
        <section class="dash-card dash-todo">
          <h2 class="dash-h2">{{ $t('Gjøremål') }}</h2>
          <p class="dash-sub">{{ openTodos ? $t('{0} ting venter på deg¦{0} ting venter på deg', [openTodos]) : $t('Alt er gjort - godt jobbet!') }}</p>
          <router-link v-for="t in todos" :key="t.key" :to="t.to" class="dash-task" :class="'is-' + t.tone">
            <span class="dash-task-ic"><AppIcon :name="t.icon" /></span>
            <span class="dash-task-text">
              <strong>{{ t.title }}</strong>
              <small>{{ t.detail }}</small>
            </span>
            <span v-if="t.count" class="dash-task-n">{{ t.count }}</span>
            <AppIcon v-else-if="t.tone === 'ok'" name="check" class="dash-task-ok" />
            <AppIcon name="chevron" class="dash-task-go" />
          </router-link>
        </section>

        <!-- today's daily quiz -->
        <section class="dash-card dash-gauge-card">
          <h2 class="dash-h2">{{ $t('Dagens quiz') }}</h2>
          <p class="dash-sub">{{ $t('Snittscore i dag') }}</p>
          <svg class="dash-gauge" viewBox="0 0 120 76" role="img" :aria-label="$t('Snittscore {0} prosent', [Math.round(o.averagePercentToday)])">
            <path d="M14 66 A46 46 0 0 1 106 66" fill="none" stroke="rgb(var(--fg-rgb) / 0.1)" stroke-width="10" stroke-linecap="round" />
            <path d="M14 66 A46 46 0 0 1 106 66" fill="none" stroke="url(#dash-gauge-grad)" stroke-width="10" stroke-linecap="round"
                  :stroke-dasharray="GAUGE_LEN" :stroke-dashoffset="GAUGE_LEN * (1 - Math.min(100, o.averagePercentToday) / 100)" />
            <defs>
              <linearGradient id="dash-gauge-grad" x1="0" x2="1" y1="0" y2="0">
                <stop offset="0" stop-color="var(--primary)" />
                <stop offset="1" stop-color="var(--gold)" />
              </linearGradient>
            </defs>
            <text x="60" y="60" text-anchor="middle" class="dash-gauge-n">{{ Math.round(o.averagePercentToday) }} %</text>
          </svg>
          <p class="dash-gauge-foot">{{ $t('{0} spiller i dag¦{0} spillere i dag', [o.playersToday]) }}</p>
        </section>
      </div>

      <!-- the last two weeks -->
      <section class="dash-card dash-chart-card">
        <div class="dash-chart-head">
          <div>
            <h2 class="dash-h2">{{ $t('Spillere på dagens quiz') }}</h2>
            <p class="dash-sub">{{ $t('Siste 14 dager') }} · {{ $t('{0} totalt', [chartTotal]) }}</p>
          </div>
        </div>
        <svg ref="chartEl" class="dash-chart" :viewBox="`0 0 ${CW} ${CH + 22}`" role="img" :aria-label="$t('Graf over spillere de siste 14 dagene')">
          <defs>
            <linearGradient id="dash-area" x1="0" x2="0" y1="0" y2="1">
              <stop offset="0" stop-color="var(--primary)" stop-opacity="0.45" />
              <stop offset="1" stop-color="var(--primary)" stop-opacity="0" />
            </linearGradient>
          </defs>
          <line v-for="g in 3" :key="g" x1="0" :x2="CW" :y1="(CH / 4) * g" :y2="(CH / 4) * g" stroke="rgb(var(--fg-rgb) / 0.06)" />
          <path :d="areaPath" fill="url(#dash-area)" />
          <path :d="linePath" fill="none" stroke="var(--gold)" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round" vector-effect="non-scaling-stroke" />
          <g v-for="(p, i) in points" :key="i">
            <circle :cx="p.x" :cy="p.y" r="3" fill="var(--gold)" vector-effect="non-scaling-stroke"><title>{{ p.label }}: {{ p.players }}</title></circle>
            <text v-if="i % 2 === 1 || i === points.length - 1" :x="p.x" :y="CH + 16" text-anchor="middle" class="dash-axis">{{ p.short }}</text>
          </g>
        </svg>
      </section>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { t as _t, locale } from '../i18n'
import auth from '../services/auth'
import AppIcon from '../components/AppIcon.vue'
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import spotlight from '../directives/spotlight'
import { adminOverview, loadAdminOverview } from '../services/adminOverview'

const vSpotlight = spotlight // light follows the mouse over the cards (dark palettes - see directives/spotlight.js)

// The admin dashboard's start page: what's waiting (each line goes straight to where it's done), and how the app is doing.
const o = computed(() => adminOverview.data)
onMounted(() => loadAdminOverview(true))

const greeting = computed(() => {
  const h = new Date().getHours()
  const name = (auth.state.displayName || '').split(' ')[0]
  const hello = h < 10 ? _t('God morgen') : h < 17 ? _t('God dag') : _t('God kveld')
  return name ? `${hello}, ${name}` : hello
})
const dateLabel = computed(() => {
  const s = new Date().toLocaleDateString(locale, { weekday: 'long', day: 'numeric', month: 'long' })
  return s.charAt(0).toUpperCase() + s.slice(1)
})

const kpis = computed(() => {
  const d = o.value
  const act = d.activity
  const yesterday = act.length > 1 ? act[act.length - 2].players : 0
  const diff = d.playersToday - yesterday
  return [
    { label: _t('Spillere i dag'), value: d.playersToday, icon: 'user', sub: act.length > 1 ? `${diff >= 0 ? '+' : '−'}${Math.abs(diff)} ${_t('fra i går')}` : null, subTone: diff >= 0 ? 'is-up' : 'is-down' },
    { label: _t('Aktive denne uka'), value: d.activePlayersThisWeek, icon: 'users' },
    { label: _t('Nye brukere'), value: d.newUsersLast7Days, icon: 'star', sub: _t('siste 7 dager') },
    { label: _t('Brukere totalt'), value: d.totalUsers.toLocaleString(locale), icon: 'chart' }
  ]
})

const todos = computed(() => {
  const d = o.value
  const c = d.counts
  const list = []
  const daily = c.dailyAnswersPending + c.dailyComplaintsOpen
  list.push({
    key: 'daily', to: '/admin/daily-quiz-answers', icon: 'check', count: daily,
    tone: c.dailyComplaintsOpen > 0 ? 'alert' : daily > 0 ? 'todo' : 'ok',
    title: daily > 0 ? _t('Rett svar i dagens quiz') : _t('Alle svar er rettet'),
    detail: [c.dailyAnswersPending ? _t('{0} svar venter¦{0} svar venter', [c.dailyAnswersPending]) : null,
      c.dailyComplaintsOpen ? _t('{0} klage¦{0} klager', [c.dailyComplaintsOpen]) : null].filter(Boolean).join(' · ') || _t('Ingenting venter')
  })
  list.push({
    key: 'tomorrow', to: '/admin/daily-quiz-preview', icon: 'calendar', count: 0,
    tone: d.tomorrowQuizCreated ? 'ok' : 'todo',
    title: _t('Morgendagens quiz'),
    detail: d.tomorrowQuizCreated ? _t('Laget - du kan se over og bytte spørsmål') : _t('Ikke laget ennå - åpne for å lage og se over den')
  })
  const a = d.advent
  if (a.active) {
    const changes = c.adventChangeRequestsOpen || 0
    const adventCount = c.adventComplaintsOpen + c.adventDoorsToReview + changes
    const missingTomorrow = a.tomorrowDoor && !a.tomorrowReady
    const missingToday = a.todayDoor && !a.todayReady
    const parts = []
    if (changes) parts.push(_t('{0} vil endre svar¦{0} vil endre svar', [changes]))
    if (c.adventComplaintsOpen) parts.push(_t('{0} klage¦{0} klager', [c.adventComplaintsOpen]))
    if (c.adventDoorsToReview) parts.push(_t('{0} luke å godkjenne¦{0} luker å godkjenne', [c.adventDoorsToReview]))
    if (missingToday) parts.push(_t('luke {0} (i dag) er ikke fylt ut', [a.todayDoor]))
    if (missingTomorrow) parts.push(_t('luke {0} (i morgen) er ikke fylt ut', [a.tomorrowDoor]))
    list.push({
      key: 'advent', to: '/admin/advent', icon: 'gift', count: adventCount,
      tone: c.adventComplaintsOpen > 0 || changes > 0 || missingToday ? 'alert' : adventCount > 0 || missingTomorrow ? 'todo' : 'ok',
      title: _t('Julekalender'),
      detail: parts.join(' · ') || (a.tomorrowDoor ? _t('Luke {0} er klar for i morgen', [a.tomorrowDoor]) : _t('Alt er i orden'))
    })
  }
  if (c.submissionsPending) {
    list.push({ key: 'subs', to: '/admin/question-submissions', icon: 'inbox', count: c.submissionsPending, tone: 'todo',
      title: _t('Innsendte spørsmål§AppJ'), detail: _t('Venter på godkjenning') })
  }
  if (c.reportsOpen) {
    list.push({ key: 'reports', to: '/admin/reports', icon: 'flag', count: c.reportsOpen, tone: 'alert',
      title: _t('Rapporter'), detail: _t('Spillere har meldt fra om feil') })
  }
  const rank = { alert: 0, todo: 1, ok: 2 }
  return list.sort((x, y) => rank[x.tone] - rank[y.tone])
})
const openTodos = computed(() => todos.value.filter(t => t.tone !== 'ok').length)

// the chart: a smooth line over the last 14 days, drawn in a fixed box and stretched to the card's width
// the chart is drawn at its real width (CW follows the box), so it keeps the same height on a wide screen instead of
// scaling up like a picture
const chartEl = ref(null)
const CW = ref(600)
let chartObserver = null
watch(chartEl, el => {
  chartObserver?.disconnect()
  if (!el || typeof ResizeObserver === 'undefined') return
  chartObserver = new ResizeObserver(([entry]) => { const w = Math.round(entry.contentRect.width); if (w > 0) CW.value = w })
  chartObserver.observe(el)
})
onBeforeUnmount(() => chartObserver?.disconnect())
const CH = 150
const GAUGE_LEN = Math.PI * 46
const points = computed(() => {
  const act = o.value?.activity || []
  const max = Math.max(4, ...act.map(d => d.players))
  const step = act.length > 1 ? CW.value / (act.length - 1) : CW.value
  return act.map((d, i) => {
    const [y, m, day] = d.date.split('-').map(Number)
    const date = new Date(y, m - 1, day)
    return {
      x: i * step,
      y: CH - (d.players / max) * (CH - 14) - 4,
      players: d.players,
      label: date.toLocaleDateString(locale, { weekday: 'short', day: 'numeric', month: 'short' }),
      short: date.toLocaleDateString(locale, { day: 'numeric', month: 'numeric' })
    }
  })
})
function smooth(pts) {
  if (!pts.length) return ''
  let d = `M${pts[0].x},${pts[0].y}`
  for (let i = 1; i < pts.length; i++) {
    const p = pts[i - 1], q = pts[i], cx = (p.x + q.x) / 2
    d += ` C${cx},${p.y} ${cx},${q.y} ${q.x},${q.y}`
  }
  return d
}
const linePath = computed(() => smooth(points.value))
const areaPath = computed(() => points.value.length ? `${linePath.value} L${CW.value},${CH} L0,${CH} Z` : '')
const chartTotal = computed(() => (o.value?.activity || []).reduce((n, d) => n + d.players, 0))
</script>

<style scoped>
.dash-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; margin-bottom: 22px; }
.dash-title { margin: 0; font-size: clamp(1.6rem, 3vw, 2.1rem); }
.dash-date { margin: 4px 0 0; color: var(--text-dim); }
.dash-refresh { padding: 7px 14px; border-radius: 12px; border: 1px solid rgb(var(--fg-rgb) / 0.12); background: rgb(var(--fg-rgb) / 0.04); color: var(--text); font: inherit; font-size: 0.85rem; cursor: pointer; }
.dash-refresh:hover:not(:disabled) { border-color: var(--primary); }

.dash-card {
  position: relative;
  background: linear-gradient(160deg, var(--ink-raised), rgb(var(--paper-rgb) / 0.4));
  border: 1px solid rgb(var(--fg-rgb) / 0.07);
  border-radius: var(--radius-xl);
  padding: 18px 20px;
  box-shadow: var(--shadow-card);
}
.dash-h2 { margin: 0; font-size: 1.05rem; font-family: var(--font-body); font-weight: 600; }
.dash-sub { margin: 2px 0 12px; font-size: 0.85rem; color: var(--text-dim); }

.dash-kpis { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 14px; }
.dash-kpi { display: flex; align-items: center; justify-content: space-between; gap: 10px; padding: 16px 18px; }
.dash-kpi-label { display: block; font-size: 0.78rem; color: var(--text-dim); }
.dash-kpi-value { display: block; font-size: 1.5rem; line-height: 1.2; margin-top: 2px; font-variant-numeric: tabular-nums; }
.dash-kpi-sub { font-size: 0.75rem; color: var(--text-dim); }
.dash-kpi-sub.is-up { color: var(--teal-ink, var(--teal)); }
.dash-kpi-sub.is-down { color: var(--coral-ink, var(--coral)); }
.dash-kpi-ic {
  width: 42px; height: 42px; flex-shrink: 0; border-radius: 14px; display: grid; place-items: center;
  background: var(--primary); color: var(--on-primary); box-shadow: 0 0 20px var(--admin-glow, transparent);
}
.dash-kpi-ic :deep(svg) { width: 20px; height: 20px; }

.dash-row { display: grid; grid-template-columns: minmax(0, 1.7fr) minmax(0, 1fr); gap: 14px; margin-top: 14px; }

.dash-task {
  display: flex; align-items: center; gap: 12px; padding: 10px 10px; margin: 0 -10px; border-radius: 14px;
  color: var(--text); text-decoration: none; transition: background 0.15s ease;
}
.dash-task + .dash-task { border-top: 1px solid rgb(var(--fg-rgb) / 0.06); }
.dash-task:hover { background: rgb(var(--fg-rgb) / 0.05); }
.dash-task-ic { width: 36px; height: 36px; flex-shrink: 0; border-radius: 12px; display: grid; place-items: center; background: var(--admin-tile, rgb(var(--fg-rgb) / 0.06)); color: var(--primary); }
.dash-task-ic :deep(svg) { width: 18px; height: 18px; }
.dash-task.is-alert .dash-task-ic { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral-ink, var(--coral)); }
.dash-task.is-todo .dash-task-ic { background: rgb(var(--violet-rgb) / 0.16); color: var(--violet-ink, var(--violet)); }
.dash-task.is-ok .dash-task-ic { background: rgb(var(--teal-rgb) / 0.14); color: var(--teal-ink, var(--teal)); }
.dash-task-text { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.dash-task-text strong { font-weight: 600; }
.dash-task-text small { color: var(--text-dim); font-size: 0.82rem; }
.dash-task-n { min-width: 28px; height: 24px; padding: 0 8px; border-radius: 999px; display: grid; place-items: center; font-weight: 700; font-size: 0.8rem; background: rgb(var(--violet-rgb) / 0.2); color: var(--violet-ink, var(--violet)); }
.dash-task.is-alert .dash-task-n { background: var(--coral); color: #fff; }
.dash-task-ok { width: 18px; height: 18px; color: var(--teal-ink, var(--teal)); }
.dash-task-go { width: 16px; height: 16px; color: var(--text-dim); flex-shrink: 0; }

.dash-gauge-card { display: flex; flex-direction: column; }
.dash-gauge { width: 100%; max-width: 260px; margin: 4px auto 0; display: block; }
.dash-gauge-n { fill: var(--text); font-size: 18px; font-weight: 700; font-family: var(--font-body); }
.dash-gauge-foot { margin: 4px 0 0; text-align: center; color: var(--text-dim); font-size: 0.88rem; }

.dash-chart-card { margin-top: 14px; }
.dash-chart-head { display: flex; justify-content: space-between; align-items: flex-start; }
.dash-chart { width: 100%; height: 172px; display: block; overflow: visible; }
.dash-axis { fill: var(--text-dim); font-size: 11px; font-family: var(--font-body); }

@media (max-width: 1000px) {
  .dash-kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .dash-row { grid-template-columns: minmax(0, 1fr); }
}
@media (max-width: 480px) {
  .dash-kpis { gap: 10px; }
  .dash-kpi { padding: 12px 14px; }
  .dash-kpi-ic { width: 34px; height: 34px; border-radius: 11px; }
  .dash-kpi-value { font-size: 1.25rem; }
}
</style>
