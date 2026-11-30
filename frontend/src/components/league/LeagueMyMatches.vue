<template>
  <!-- Your head-to-head matches only: the next few coming up, then every one played (newest first), each with the
       result as S / U / T, the day and your opponent. -->
  <div class="lmm">
    <template v-if="upcoming.length">
      <div class="lmm-label">{{ $t('Neste') }}</div>
      <div v-for="r in upcoming" :key="r.key" class="lmm-row is-upcoming" :class="{ 'is-today': r.today }">
        <span class="lmm-res lmm-res--none">{{ r.today ? '·' : '' }}</span>
        <span class="lmm-when">{{ r.today ? $t('I dag') : when(r.date) }}<small v-if="r.stageLabel"> · {{ r.stageLabel }}</small></span>
        <span class="lmm-opp">{{ r.bye ? $t('Fri runde') : r.opponent }}</span>
        <span v-if="!r.bye" class="lmm-score"><b>{{ r.mine || '–' }}</b><b>{{ r.theirs || '–' }}</b></span>
        <small v-if="r.note" class="lmm-note">{{ r.note }}</small>
      </div>
    </template>

    <template v-if="played.length">
      <div class="lmm-label">{{ $t('Spilt') }}</div>
      <div v-for="r in played" :key="r.key" class="lmm-row" :class="r.result ? 'is-' + r.result : ''">
        <span class="lmm-res" :class="r.result ? 'lmm-res--' + r.result : 'lmm-res--none'">{{ resultLetter(r.result) }}</span>
        <span class="lmm-when">{{ when(r.date) }}<small v-if="r.stageLabel"> · {{ r.stageLabel }}</small></span>
        <span class="lmm-opp">{{ r.bye ? $t('Fri runde') : r.opponent }}</span>
        <span v-if="!r.bye" class="lmm-score">
          <b :class="{ win: r.result === 'W' }">{{ r.mine || '–' }}</b><b :class="{ win: r.result === 'L' }">{{ r.theirs || '–' }}</b>
        </span>
      </div>
    </template>

    <p v-if="!upcoming.length && !played.length" class="lmm-empty">{{ $t('Du har ingen kamper i denne sesongen.') }}</p>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { t as _t } from '../../i18n'
import { sideName, sideScore, sideWon } from '../../composables/leagueFormat'

const props = defineProps({
  days: { type: Array, required: true },
  todayDate: { type: String, default: null }
})

const STAGE = { SEMI: () => _t('Semifinale'), FINAL: () => _t('Finale'), BRONZE: () => _t('Bronsefinale') }

const rows = computed(() => {
  const out = []
  for (const d of props.days) {
    for (const m of d.matches) {
      const side = m.a?.me ? 'a' : m.b?.me ? 'b' : null
      if (!side) continue
      const other = side === 'a' ? 'b' : 'a'
      let result = null
      if (m.status === 'FINAL') {
        if (sideWon(m, side)) result = 'W'
        else if (m.outcome === 'DRAW' && !m.advancing) result = 'D'
        else result = 'L'
      }
      out.push({
        key: `${d.date}-${m.stage}-${side}`,
        date: d.date,
        today: d.date === props.todayDate,
        stageLabel: STAGE[m.stage]?.() || '',
        opponent: sideName(m, other),
        mine: sideScore(m, side),
        theirs: sideScore(m, other),
        result,
        status: m.status,
        note: m.status === 'LIVE' && sideScore(m, other) && !sideScore(m, side) ? _t('{0} har spilt - din tur!', [sideName(m, other)]) : ''
      })
    }
    if ((d.byes || []).some(p => p.me)) {
      out.push({ key: `${d.date}-bye`, date: d.date, today: d.date === props.todayDate, bye: true, result: null, status: 'BYE' })
    }
  }
  return out
})

const isPlayed = r => r.result || (r.bye && r.date < (props.todayDate || '')) || r.status === 'PENDING'
// Today and the next two after it - the rest of the fixture list is in "Alle kamper"
const upcoming = computed(() => rows.value.filter(r => !isPlayed(r)).sort((a, b) => a.date.localeCompare(b.date)).slice(0, 3))
const played = computed(() => rows.value.filter(isPlayed).sort((a, b) => b.date.localeCompare(a.date)))

function resultLetter(r) {
  return { W: _t('S§LeagueForm'), D: _t('U§LeagueForm'), L: _t('T§LeagueForm') }[r] || '…'
}
function when(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString(window.QUIZ_LOCALE, { weekday: 'short', day: 'numeric', month: 'short' }).replace(/\./g, '')
}
</script>

<style scoped>
.lmm-label { margin: 14px 0 6px; font-size: 0.7rem; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; color: var(--text-dim); }
.lmm-label:first-child { margin-top: 0; }
.lmm-row {
  display: grid;
  grid-template-columns: 24px minmax(78px, auto) minmax(0, 1fr) auto;
  align-items: center;
  gap: 4px 12px;
  padding: 10px 12px;
  margin-bottom: 6px;
  border: 1px solid var(--rule);
  border-radius: var(--radius-md);
  background: var(--ink-raised);
}
.lmm-row.is-today { border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.07); }
.lmm-res { width: 24px; height: 24px; border-radius: 6px; display: grid; place-items: center; font-size: 0.78rem; font-weight: 800; }
.lmm-res--W { background: rgb(var(--teal-rgb) / 0.18); color: var(--teal); }
.lmm-res--D { background: rgb(var(--gold-rgb) / 0.18); color: var(--gold); }
.lmm-res--L { background: rgb(var(--coral-rgb) / 0.18); color: var(--coral); }
.lmm-res--none { background: rgb(var(--fg-rgb) / 0.06); color: var(--text-dim); }
.lmm-when { font-size: 0.85rem; color: var(--text-dim); white-space: nowrap; }
.lmm-when small { font-size: 0.75rem; color: var(--gold); font-weight: 700; }
.lmm-opp { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 600; }
.lmm-score { display: inline-flex; gap: 4px; font-variant-numeric: tabular-nums; }
.lmm-score b { min-width: 28px; padding: 2px 6px; border-radius: 6px; text-align: center; font-weight: 700; background: rgb(var(--fg-rgb) / 0.06); color: var(--text-dim); }
.lmm-score b.win { background: rgb(var(--teal-rgb) / 0.18); color: var(--teal); }
.lmm-note { grid-column: 2 / -1; color: var(--gold); font-weight: 600; font-size: 0.8rem; }
.lmm-empty { color: var(--text-dim); margin: 0; }
@media (max-width: 560px) {
  .lmm-row { grid-template-columns: 24px minmax(0, 1fr) auto; }
  .lmm-when { grid-column: 2; grid-row: 2; font-size: 0.76rem; }
  .lmm-opp { grid-column: 2; grid-row: 1; }
  .lmm-score { grid-column: 3; grid-row: 1 / span 2; }
  .lmm-res { grid-row: 1 / span 2; }
  .lmm-note { grid-column: 2 / -1; grid-row: 3; }
}
</style>
