<template>
  <div class="dq-page dq-page--wide wg">
    <header class="dq-hero">
      <span class="dq-eyebrow">{{ $t('Planlegging') }}</span>
      <h1 class="dq-title">{{ $t('Ukens grid') }}</h1>
      <p class="dq-sub">
        {{ $t('Hver uke trekkes et grid automatisk fra poolen - helst et som ikke er brukt før, ellers det som er brukt minst og lengst siden. Se over de to neste ukene: behold trekningen, trekk på nytt eller velg et bestemt grid. En uke låses når den starter, eller når noen har spilt gridet.') }}
      </p>
    </header>

    <div v-if="error" class="banner error">{{ error }}</div>
    <LoadingSkeleton v-if="loading" />

    <template v-else-if="plan">
      <p class="wg-pool">
        {{ $t('{0} grids i poolen · {1} ikke brukt ennå', [plan.poolSize, plan.unusedCount]) }}
        · <router-link to="/admin/grids">{{ $t('Lag eller rediger grids →') }}</router-link>
      </p>
      <div v-if="plan.poolSize && !plan.unusedCount" class="banner wg-warn">
        {{ $t('Alle grids i poolen er brukt minst én gang, så trekningen gjenbruker de som er brukt minst og lengst siden. Lag gjerne noen nye.') }}
      </div>
      <div v-if="!plan.weeks.length" class="empty-state friendly">
        {{ $t('Det finnes ingen grids med oppføringer ennå. Lag et grid først, så trekkes Ukens grid automatisk.') }}
      </div>

      <section class="wg-weeks">
        <article v-for="w in plan.weeks" :key="w.weekStart" class="dq-card wg-week" :class="{ 'wg-week--current': w.current, 'wg-week--locked': w.locked }">
          <div class="wg-week-head">
            <div>
              <div class="wg-week-title">{{ $t('Uke {0}', [weekNumber(w.weekStart)]) }}</div>
              <div class="wg-week-dates">{{ dateRange(w.weekStart, w.weekEnd) }}</div>
            </div>
            <div class="wg-pills">
              <span v-if="w.current" class="dq-pill dq-pill--gold">{{ $t('Denne uken') }}</span>
              <span v-if="w.lockReason === 'STARTED'" class="dq-pill wg-pill-lock">🔒 {{ $t('Låst - uken har startet') }}</span>
              <span v-else-if="w.lockReason === 'PLAYED'" class="dq-pill wg-pill-lock">🔒 {{ $t('Låst - noen har spilt den') }}</span>
              <span v-if="w.manual" class="dq-pill wg-pill-manual">✓ {{ $t('Valgt av admin') }}</span>
              <span v-else class="dq-pill wg-pill-random">🎲 {{ $t('Trukket tilfeldig') }}</span>
            </div>
          </div>

          <div class="wg-grid">
            <div class="wg-grid-title">{{ w.grid.title }}</div>
            <div class="wg-meta">
              <span class="pv-tag">{{ w.grid.sport }}</span>
              <span>{{ $t('{0} å finne', [w.grid.entryCount]) }}</span>
              <span>{{ usageText(w.grid) }}</span>
              <span v-if="w.players">{{ $t('{0} spiller¦{0} spillere', [w.players]) }}</span>
              <span v-if="w.grid.retired" class="dq-pill wg-pill-lock">{{ $t('Ikke i Grid Battle') }}</span>
            </div>
          </div>

          <div v-if="!w.locked" class="wg-actions">
            <button v-if="!w.manual" class="dq-chip-btn" :disabled="busy" @click="keep(w)">{{ $t('Behold') }}</button>
            <button class="dq-chip-btn" :disabled="busy" @click="reroll(w)">🎲 {{ $t('Trekk nytt') }}</button>
            <button class="dq-chip-btn" :disabled="busy" @click="openPicker(w)">{{ $t('Velg selv') }}</button>
          </div>
        </article>
      </section>

      <details v-if="plan.history.length" class="dq-card wg-history">
        <summary>{{ $t('Tidligere uker ({0})', [plan.history.length]) }}</summary>
        <div v-for="w in plan.history" :key="w.weekStart" class="wg-history-row">
          <span class="wg-history-week">{{ $t('Uke {0}', [weekNumber(w.weekStart)]) }}</span>
          <span class="wg-history-title">{{ w.grid.title }}</span>
          <span class="wg-history-players">{{ $t('{0} spiller¦{0} spillere', [w.players]) }}</span>
        </div>
      </details>
    </template>

    <!-- pick a specific grid for a week -->
    <div v-if="picking" class="modal-backdrop" @click.self="picking = null">
      <div class="modal dq-modal dq-modal--wide" role="dialog" aria-modal="true">
        <h2 class="dq-modal-title">{{ $t('Velg grid for uke {0}', [weekNumber(picking.weekStart)]) }}</h2>
        <p class="dq-modal-sub">{{ $t('Nå: «{0}». Grids som ikke er brukt, eller er brukt lengst siden, står først.', [picking.grid.title]) }}</p>
        <input v-model="term" class="dq-input" type="search" :placeholder="$t('Søk etter tittel eller kategori...')" @input="searchSoon" />
        <LoadingSkeleton v-if="searching" />
        <div v-else class="dq-qlist wg-candidates">
          <article v-for="g in candidates" :key="g.id" class="dq-qrow">
            <div class="dq-qrow-body">
              <div class="dq-qrow-text">{{ g.title }}</div>
              <div class="wg-meta">
                <span class="pv-tag">{{ g.sport }}</span>
                <span>{{ $t('{0} å finne', [g.entryCount]) }}</span>
                <span>{{ usageText(g) }}</span>
                <span v-if="g.retired" class="dq-pill wg-pill-lock">{{ $t('Ikke i Grid Battle') }}</span>
              </div>
            </div>
            <span v-if="g.id === picking.grid.id" class="wg-taken">{{ $t('Valgt nå') }}</span>
            <span v-else-if="otherPlannedWeek(g) === plan.currentWeek" class="wg-taken">{{ $t('Ukens grid denne uken') }}</span>
            <div v-else class="wg-pick">
              <button class="btn btn-primary btn-sm" :disabled="busy" @click="choose(g)">{{ $t('Velg') }}</button>
              <span v-if="otherPlannedWeek(g) && isPlannedHere(otherPlannedWeek(g))" class="wg-taken">{{ $t('Bytter plass med uke {0}', [weekNumber(otherPlannedWeek(g))]) }}</span>
              <span v-else-if="otherPlannedWeek(g)" class="wg-taken">{{ $t('Flyttes fra uke {0}', [weekNumber(otherPlannedWeek(g))]) }}</span>
            </div>
          </article>
          <p v-if="!candidates.length" class="pv-none">{{ $t('Ingen treff.') }}</p>
        </div>
        <div class="dq-modal-actions">
          <button class="btn btn-secondary" @click="picking = null">{{ $t('Lukk§AdminDailyQuizQuestionsModalT') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { onMounted, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import { useEscapeKey } from '../composables/useEscapeKey'

// Ukens grid, a few weeks ahead. Opening this draws any week that has no grid yet (the same draw players would
// trigger); every change is saved at once on the server, so there is nothing to "save" here.
const plan = ref(null)
const loading = ref(true)
const busy = ref(false)
const error = ref('')

const picking = ref(null)
const term = ref('')
const candidates = ref([])
const searching = ref(false)

useEscapeKey(() => { picking.value = null })

onMounted(async () => {
  try {
    plan.value = await api.adminWeeklyGridPlan()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke hente planen for Ukens grid.')
  } finally {
    loading.value = false
  }
})

// Runs a change and shows the plan it returns.
async function change(action, okMessage) {
  busy.value = true
  try {
    plan.value = await action()
    if (okMessage) toast.show(okMessage)
    return true
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke lagre endringen.'), 'error')
    return false
  } finally {
    busy.value = false
  }
}

const keep = w => change(() => api.adminWeeklyGridKeep(w.weekStart), _t('Gridet beholdes for uke {0}.', [weekNumber(w.weekStart)]))
const reroll = w => change(() => api.adminWeeklyGridReroll(w.weekStart), _t('Nytt grid trukket for uke {0}.', [weekNumber(w.weekStart)]))

// ---- picking a grid by hand ----
function openPicker(w) {
  picking.value = w
}
let searchTimer = null
async function loadCandidates() {
  if (!picking.value) return
  searching.value = true
  try {
    candidates.value = await api.adminWeeklyGridPool(term.value)
  } catch (e) {
    candidates.value = []
  } finally {
    searching.value = false
  }
}
function searchSoon() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(loadCandidates, 250)
}
watch(picking, w => { term.value = ''; candidates.value = []; if (w) loadCandidates() })

// Another current/upcoming week this grid is already lined up for. Choosing it moves it here: with the other week
// on this page the two weeks swap grids; a week further ahead is freed and drawn again when it comes up.
function otherPlannedWeek(g) {
  return (g.plannedWeeks || []).find(d => d !== picking.value?.weekStart) || null
}
const isPlannedHere = week => !!plan.value?.weeks.some(w => w.weekStart === week)

async function choose(g) {
  const w = picking.value
  const other = otherPlannedWeek(g)
  const message = other && isPlannedHere(other)
    ? _t('«{0}» er valgt for uke {1}, og uke {2} har fått «{3}».', [g.title, weekNumber(w.weekStart), weekNumber(other), w.grid.title])
    : _t('«{0}» er valgt for uke {1}.', [g.title, weekNumber(w.weekStart)])
  if (await change(() => api.adminWeeklyGridChoose(w.weekStart, g.id), message)) {
    picking.value = null
  }
}

// ---- formatting ----
function usageText(g) {
  if (!g.timesUsed) return _t('Ikke brukt før')
  return _t('Brukt {0} gang før, sist uke {1}¦Brukt {0} ganger før, sist uke {1}', [g.timesUsed, weekNumber(g.lastUsedWeek)])
}
function parseDay(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d)
}
// ISO 8601 week number, as on Norwegian calendars
function weekNumber(iso) {
  const d = parseDay(iso)
  d.setDate(d.getDate() + 3 - ((d.getDay() + 6) % 7)) // the Thursday of this week decides the year
  const jan4 = new Date(d.getFullYear(), 0, 4)
  return 1 + Math.round(((d - jan4) / 86400000 - 3 + ((jan4.getDay() + 6) % 7)) / 7)
}
function dateRange(from, to) {
  const opts = { day: 'numeric', month: 'short' }
  return `${parseDay(from).toLocaleDateString(window.QUIZ_LOCALE, opts)} – ${parseDay(to).toLocaleDateString(window.QUIZ_LOCALE, opts)}`
}
</script>

<style scoped>
.wg-pool { margin: 0 0 14px; color: var(--text-dim); font-size: 0.92rem; }
.wg-warn { background: rgb(var(--gold-rgb) / 0.12); color: var(--text); border-color: rgb(var(--gold-rgb) / 0.35); }
.wg-weeks { display: grid; gap: 12px; }
.wg-week { display: grid; gap: 12px; }
.wg-week--current { border-color: rgb(var(--gold-rgb) / 0.55); }
.wg-week--locked .wg-grid-title { opacity: 0.9; }
.wg-week-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; flex-wrap: wrap; }
.wg-week-title { font-weight: 800; font-size: 1.05rem; }
.wg-week-dates { color: var(--text-dim); font-size: 0.86rem; }
.wg-pills { display: flex; flex-wrap: wrap; gap: 6px; }
.wg-pill-lock { background: rgb(var(--fg-rgb) / 0.08); color: var(--text-dim); }
.wg-pill-manual { background: rgb(var(--teal-rgb) / 0.15); color: var(--teal); }
.wg-pill-random { background: rgb(var(--fg-rgb) / 0.06); color: var(--text-dim); }
.wg-grid-title { font-weight: 700; font-size: 1.1rem; }
.wg-meta { display: flex; flex-wrap: wrap; gap: 6px 12px; align-items: center; margin-top: 4px; color: var(--text-dim); font-size: 0.86rem; }
.wg-actions { display: flex; flex-wrap: wrap; gap: 6px; }
.wg-history { margin-top: 18px; }
.wg-history summary { cursor: pointer; color: var(--text-dim); font-weight: 600; }
.wg-history-row { display: flex; gap: 12px; padding: 8px 0; border-bottom: 1px solid rgb(var(--fg-rgb) / 0.08); font-size: 0.9rem; }
.wg-history-row:last-child { border-bottom: 0; }
.wg-history-week { color: var(--text-dim); min-width: 64px; }
.wg-history-title { flex: 1; min-width: 0; }
.wg-history-players { color: var(--text-dim); white-space: nowrap; }
.wg-candidates { max-height: 55vh; overflow-y: auto; margin-top: 12px; }
.wg-candidates .dq-qrow { align-items: center; }
.wg-pick { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; }
.wg-taken { color: var(--text-dim); font-size: 0.82rem; white-space: nowrap; }
.pv-tag { display: inline-block; padding: 2px 8px; border-radius: 999px; background: rgb(var(--fg-rgb) / 0.08); font-size: 0.78rem; color: var(--text); }
.pv-none { color: var(--text-dim); font-size: 0.9rem; }
</style>
