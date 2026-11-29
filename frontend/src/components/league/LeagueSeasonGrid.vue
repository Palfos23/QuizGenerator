<template>
  <!-- A points season at a glance: players down the side (in table order), days across, each cell the day's score
       coloured by how well it went. Scrolls sideways for long seasons (opens at the latest day); tap a day to see
       that day ranked underneath. -->
  <div class="lsg">
    <div ref="scrollEl" class="lsg-scroll">
      <table class="lsg-table">
        <thead>
          <tr>
            <th class="lsg-name-col"></th>
            <th
              v-for="(d, i) in days"
              :key="d.date"
              class="lsg-day-head"
              :class="{ 'week-start': i > 0 && isMonday(d.date), selected: d.date === selectedDate, today: d.date === todayDate }"
              @click="selectedDate = d.date"
            >
              <span class="lsg-wd">{{ weekdayLetter(d.date) }}</span>
              <span class="lsg-dn">{{ dayNumber(d.date) }}</span>
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in players" :key="p.id" :class="{ 'is-me': p.me }">
            <th class="lsg-name-col" scope="row">
              <span class="lsg-name">{{ playerName(p) }}</span>
            </th>
            <td
              v-for="(d, i) in days"
              :key="d.date"
              :class="['lsg-cell', cellClass(d, p), { 'week-start': i > 0 && isMonday(d.date), selected: d.date === selectedDate }]"
              :title="cellTitle(d, p)"
              @click="selectedDate = d.date"
            >{{ cellText(d, p) }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="lsg-legend" aria-hidden="true">
      <span><i class="lsg-swatch s-top"></i>13+</span>
      <span><i class="lsg-swatch s-good"></i>10–12</span>
      <span><i class="lsg-swatch s-mid"></i>7–9</span>
      <span><i class="lsg-swatch s-low"></i>0–6</span>
      <span><i class="lsg-swatch s-none"></i>{{ $t('ikke spilt') }}</span>
    </div>

    <!-- The chosen day, ranked - only the players who played; the rest on one line -->
    <div v-if="selectedDay" class="lsg-day">
      <div class="lsg-day-title">
        <span class="lsg-day-name">{{ dayName(selectedDay.date) }}</span>
        <small>{{ $t('{0} av {1} spilte', [played.length, players.length]) }}</small>
      </div>
      <ol v-if="played.length" class="lsg-day-list">
        <li v-for="(s, i) in played" :key="s.player.id" :class="{ 'is-me': s.player.me }">
          <span class="lsg-rank">{{ playedRanks[i] }}</span>
          <span class="lsg-day-player">{{ playerName(s.player) }}</span>
          <b>{{ s.state === 'PENDING' ? $t('venter') : s.score }}</b>
        </li>
      </ol>
      <p v-if="notPlayed.length" class="lsg-day-missing">
        {{ selectedDay.date === todayDate ? $t('Ikke spilt ennå') : $t('Spilte ikke') }}: {{ notPlayed.map(s => shortName(s.player)).join(', ') }}
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { t as _t } from '../../i18n'
import { dayName, playerName } from '../../composables/leagueFormat'
import { sharedRanks } from '../../composables/sharedRanks'

const props = defineProps({
  days: { type: Array, required: true }, // [{ date, scores: [{ player, state, score }] }], oldest first
  table: { type: Array, required: true }, // the season table - gives the row order
  todayDate: { type: String, default: null }
})

const players = computed(() => props.table.map(r => r.player))
const byDay = computed(() => {
  const map = new Map()
  for (const d of props.days) map.set(d.date, new Map(d.scores.map(s => [s.player.id, s])))
  return map
})
function entry(d, p) {
  return byDay.value.get(d.date)?.get(p.id) || null
}

function cellText(d, p) {
  const s = entry(d, p)
  if (!s) return ''
  if (s.state === 'SCORED') return s.score
  if (s.state === 'PENDING') return '…'
  return ''
}
function cellClass(d, p) {
  const s = entry(d, p)
  if (!s || s.state === 'MISSED' || s.state === 'NOT_YET') return 's-none'
  if (s.state === 'PENDING') return 's-pending'
  if (s.score >= 13) return 's-top'
  if (s.score >= 10) return 's-good'
  if (s.score >= 7) return 's-mid'
  return 's-low'
}
function cellTitle(d, p) {
  const s = entry(d, p)
  const who = playerName(p)
  if (!s || s.state === 'MISSED') return `${who} · ${dayName(d.date)} · ${_t('ikke spilt')}`
  if (s.state === 'PENDING') return `${who} · ${dayName(d.date)} · ${_t('venter')}`
  if (s.state === 'NOT_YET') return `${who} · ${dayName(d.date)}`
  return `${who} · ${dayName(d.date)} · ${s.score}`
}

function parse(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d)
}
function isMonday(iso) { return parse(iso).getDay() === 1 }
function dayNumber(iso) { return parse(iso).getDate() }
function weekdayLetter(iso) {
  return parse(iso).toLocaleDateString(window.QUIZ_LOCALE, { weekday: 'narrow' })
}
function shortName(p) {
  return playerName(p).split(' ')[0]
}

// --- the chosen day (the latest, to begin with)
const selectedDate = ref(null)
const selectedDay = computed(() => props.days.find(d => d.date === selectedDate.value) || null)
const played = computed(() => (selectedDay.value?.scores || [])
  .filter(s => s.state === 'SCORED' || s.state === 'PENDING')
  .sort((a, b) => (b.score ?? -1) - (a.score ?? -1)))
const playedRanks = computed(() => sharedRanks(played.value, s => s.score ?? -1))
const notPlayed = computed(() => (selectedDay.value?.scores || []).filter(s => s.state === 'MISSED' || s.state === 'NOT_YET'))

const scrollEl = ref(null)
function showLatest() {
  const last = props.days[props.days.length - 1]
  if (!selectedDate.value || !props.days.some(d => d.date === selectedDate.value)) selectedDate.value = last?.date || null
  nextTick(() => { if (scrollEl.value) scrollEl.value.scrollLeft = scrollEl.value.scrollWidth })
}
onMounted(showLatest)
watch(() => props.days.length, showLatest)
</script>

<style scoped>
.lsg-scroll { overflow-x: auto; overscroll-behavior-x: contain; padding-bottom: 4px; }
.lsg-table { border-collapse: separate; border-spacing: 3px; font-variant-numeric: tabular-nums; }
.lsg-name-col {
  position: sticky;
  left: 0;
  z-index: 1;
  background: var(--ink-raised);
  text-align: left;
  font-weight: 600;
  font-size: 0.86rem;
  padding: 0 10px 0 0;
  min-width: 96px;
  max-width: 150px;
}
.lsg-name { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
tr.is-me .lsg-name-col { color: var(--teal); }
.lsg-day-head {
  min-width: 30px;
  padding: 2px 0 4px;
  text-align: center;
  font-weight: 500;
  color: var(--text-dim);
  cursor: pointer;
  border-radius: 6px;
  line-height: 1.15;
}
.lsg-day-head.today { color: var(--gold); }
.lsg-day-head.selected { background: rgb(var(--gold-rgb) / 0.14); color: var(--text); }
.lsg-wd { display: block; font-size: 0.62rem; text-transform: uppercase; }
.lsg-dn { display: block; font-size: 0.78rem; font-weight: 700; }
.week-start { box-shadow: -4px 0 0 -2px var(--rule); }
.lsg-cell {
  width: 30px;
  height: 28px;
  border-radius: 6px;
  text-align: center;
  font-size: 0.76rem;
  font-weight: 700;
  cursor: pointer;
  transition: outline-color 0.15s ease;
  outline: 2px solid transparent;
  outline-offset: -2px;
}
.lsg-cell.selected { outline-color: rgb(var(--gold-rgb) / 0.7); }
.s-top { background: #2f8a5e; color: #eafff3; }
.s-good { background: #2a5a43; color: #e2f6ea; }
.s-mid { background: #5a4a24; color: #fbf0d6; }
.s-low { background: #5a2a31; color: #fde5e9; }
.s-pending { background: rgb(var(--gold-rgb) / 0.2); color: var(--gold); }
.s-none { background: rgb(var(--fg-rgb) / 0.05); }

.lsg-legend { display: flex; flex-wrap: wrap; gap: 6px 14px; margin-top: 8px; font-size: 0.76rem; color: var(--text-dim); }
.lsg-legend span { display: inline-flex; align-items: center; gap: 5px; }
.lsg-swatch { display: inline-block; width: 11px; height: 11px; border-radius: 3px; }

.lsg-day { margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--rule); }
.lsg-day-title { display: flex; align-items: baseline; gap: 10px; font-weight: 700; margin-bottom: 6px; }
.lsg-day-name { display: inline-block; }
.lsg-day-name::first-letter { text-transform: uppercase; }
.lsg-day-title small { font-weight: 500; color: var(--text-dim); }
.lsg-day-list { list-style: none; margin: 0; padding: 0; }
.lsg-day-list li { display: flex; align-items: baseline; gap: 10px; padding: 7px 0; border-top: 1px solid var(--rule); }
.lsg-day-list li:first-child { border-top: none; }
.lsg-day-list li.is-me { color: var(--teal); }
.lsg-rank { width: 20px; color: var(--text-dim); font-size: 0.85rem; }
.lsg-day-player { flex: 1; min-width: 0; }
.lsg-day-missing { margin: 8px 0 0; font-size: 0.85rem; color: var(--text-dim); }
/* phones: a narrower name column, so more days fit */
@media (max-width: 560px) {
  .lsg-name-col { min-width: 0; max-width: 84px; font-size: 0.78rem; padding-right: 6px; }
  .lsg-cell, .lsg-day-head { min-width: 28px; width: 28px; }
}
</style>
