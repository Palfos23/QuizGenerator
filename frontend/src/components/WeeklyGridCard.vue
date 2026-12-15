<template>
  <!-- The dashboard's card for this week's grid: a mini board (found tiles in green), how far you've got, your lives,
       and the way in. Read-only - looking at it never starts the grid. Starting XI, the other weekly quiz, gets a
       line at the bottom now that the dashboard has no "Ukentlige quizer" section. -->
  <section class="dashboard-join-card wgc" :class="{ 'is-done': finished }" :style="{ '--card-accent': 'var(--teal)', '--card-ink': 'var(--teal-ink, var(--teal))' }">
    <!-- Done for the week: a gold frame and ribbon, so it's plain at a glance -->
    <span v-if="finished" class="wgc-ribbon">{{ allFound ? $t('Alle funnet') : $t('Fullført') }}</span>
    <div class="wgc-head">
      <h2>{{ $t('Ukens grid§DashboardViewJ') }}</h2>
      <LivesHearts v-if="state && started && !finished" :max="state.maxStrikes" :used="state.strikesUsed" />
    </div>
    <p class="wgc-title">{{ state ? state.title : (loading ? ' ' : $t('Gjett alle svarene som passer ukens tema før du går tom for liv.')) }}</p>

    <router-link v-if="state" :to="`/weekly-grid/${state.id}`" class="wgc-board" :aria-label="state.title">
      <span
        v-for="e in tiles"
        :key="e.id"
        class="wgc-tile"
        :class="{ found: e.guessedByUser, missed: e.solved && !e.guessedByUser }"
      >
        <img v-if="tileImage(e)" :src="tileImage(e)" alt="" loading="lazy" :class="{ photo: !!e.athletePhotoUrl && !state.fitImages }" />
        <span v-if="hint(e)" class="wgc-hint">{{ hint(e) }}</span>
      </span>
      <span v-if="extra > 0" class="wgc-tile wgc-more">+{{ extra }}</span>
    </router-link>
    <div v-else-if="loading" class="wgc-board wgc-board--loading" aria-hidden="true"><span v-for="n in 12" :key="n" class="wgc-tile"></span></div>

    <div v-if="state" class="wgc-progress">
      <span class="wgc-bar"><i :style="{ width: Math.round(found / Math.max(1, state.entries.length) * 100) + '%' }"></i></span>
      <span class="wgc-count">{{ found }} / {{ state.entries.length }}</span>
    </div>
    <p v-if="finished && nextGridText" class="wgc-next">{{ nextGridText }}</p>

    <div class="wgc-actions">
      <router-link :to="state ? `/weekly-grid/${state.id}` : '/weekly-grid'" class="btn btn-secondary">{{ buttonText }} <span class="btn-arrow">→</span></router-link>
      <router-link to="/starting-xi" class="wgc-xi link-grow">{{ $t('Også denne uka: Starting XI') }} <span class="btn-arrow">→</span></router-link>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { t as _t } from '../i18n'
import api from '../services/api'
import { formatHint } from '../constants'
import LivesHearts from './LivesHearts.vue'

const MAX_TILES = 12 // three rows of four - a bigger grid shows "+N" in the last spot

const state = ref(null)
const weekStart = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const [grid] = await api.getActiveGrids()
    if (grid) {
      weekStart.value = grid.weekStartDate
      state.value = await api.getGridPreview(grid.id)
    }
  } catch (e) {
    // the card still links to the weekly grid page
  } finally {
    loading.value = false
  }
})

const found = computed(() => state.value?.entries.filter(e => e.guessedByUser).length || 0)
const started = computed(() => !!state.value && (found.value > 0 || state.value.strikesUsed > 0 || state.value.completed))
const finished = computed(() => !!state.value && (state.value.completed || state.value.revealed || found.value === state.value.entries.length))
const allFound = computed(() => !!state.value && found.value === state.value.entries.length)
// A grid runs seven days from its week start - the next one comes the day after
const nextGridText = computed(() => {
  if (!weekStart.value) return ''
  const [y, m, d] = weekStart.value.split('-').map(Number)
  const next = new Date(y, m - 1, d + 7)
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const days = Math.round((next - today) / 86400000)
  if (days <= 0) return ''
  return days === 1 ? _t('Ny grid i morgen') : _t('Ny grid om {0} dager', [days])
})
const tiles = computed(() => {
  const all = state.value?.entries || []
  return all.length > MAX_TILES ? all.slice(0, MAX_TILES - 1) : all
})
const extra = computed(() => (state.value ? state.value.entries.length - tiles.value.length : 0))

const buttonText = computed(() => {
  if (!state.value) return _t('Se ukens grid')
  if (finished.value) return _t('Se brettet')
  return started.value ? _t('Fortsett') : _t('Spill§DashboardViewJ')
})

// Same rule as the grid itself: once found (or shown), the answer's photo; before that the logo hint.
function tileImage(e) {
  if (state.value?.revealMode === 'DESCRIPTION') return null
  return e.athletePhotoUrl || e.logoUrl || null
}
function hint(e) {
  const text = e.hintValue != null ? formatHint(e.hintLabel, e.hintValue) : e.hintLabel
  return text && String(text).length <= 6 ? text : ''
}
</script>

<style scoped>
.wgc { display: flex; flex-direction: column; position: relative; }
/* medal gold (as on the league podium), not --gold, which is each palette's own accent */
.wgc { --medal: #e0b44c; --medal-rgb: 224 180 76; }
.wgc.is-done { border-color: var(--medal); background: rgb(var(--medal-rgb) / 0.07); box-shadow: 0 0 0 1px rgb(var(--medal-rgb) / 0.25); }
.wgc-ribbon {
  position: absolute;
  top: -1px;
  right: 18px;
  padding: 4px 10px 5px;
  border-radius: 0 0 8px 8px;
  background: linear-gradient(180deg, #f2cf6b, #d9a93a);
  color: #4a3205;
  font-size: 0.68rem;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
.wgc.is-done .wgc-head { padding-right: 110px; }
.wgc.is-done .wgc-bar i { background: var(--medal); }
.wgc.is-done .wgc-count { color: var(--medal); }
.wgc-next { margin: 6px 0 0; font-size: 0.82rem; color: var(--text-dim); }
.wgc-head { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.wgc-head h2 { margin: 0; }
.wgc-title { margin: 4px 0 12px; color: var(--text-dim); font-size: 0.92rem; min-height: 1.3em; }
.wgc-board { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 5px; text-decoration: none; }
.wgc-tile {
  position: relative;
  aspect-ratio: 1;
  border-radius: 7px;
  overflow: hidden;
  background: rgb(var(--fg-rgb) / 0.05);
  box-shadow: inset 0 0 0 1px var(--rule);
  display: grid;
  place-items: center;
}
.wgc-tile img { width: 62%; height: 62%; object-fit: contain; }
.wgc-tile img.photo { width: 100%; height: 100%; object-fit: cover; object-position: top center; }
.wgc-tile.found { box-shadow: inset 0 0 0 2px var(--teal); background: rgb(var(--teal-rgb) / 0.12); }
.wgc-tile.missed { box-shadow: inset 0 0 0 2px var(--coral); }
.wgc-hint {
  position: absolute;
  top: 2px;
  left: 2px;
  padding: 0 3px;
  border-radius: 3px;
  font-size: 0.56rem;
  font-weight: 700;
  line-height: 1.4;
  background: linear-gradient(180deg, #f2cf6b, #d9a93a);
  color: #4a3205;
}
.wgc-more { font-size: 0.85rem; font-weight: 700; color: var(--text-dim); }
.wgc-board--loading .wgc-tile { animation: wgc-pulse 1.2s ease-in-out infinite alternate; }
@keyframes wgc-pulse { from { opacity: 0.5; } to { opacity: 1; } }
.wgc-progress { display: flex; align-items: center; gap: 10px; margin-top: 12px; }
.wgc-bar { flex: 1; height: 6px; border-radius: 3px; background: rgb(var(--fg-rgb) / 0.08); overflow: hidden; }
.wgc-bar i { display: block; height: 100%; border-radius: inherit; background: var(--teal); transition: width 0.4s ease; }
.wgc-count { font-size: 0.85rem; font-weight: 700; font-variant-numeric: tabular-nums; }
.wgc-actions { display: flex; flex-direction: column; align-items: flex-start; gap: 10px; margin-top: auto; padding-top: 14px; }
.wgc-xi { font-size: 0.85rem; color: var(--text-dim); }
@media (prefers-reduced-motion: reduce) { .wgc-board--loading .wgc-tile { animation: none; } }
/* phones: six across (two rows), so the card stays short above everything else on the page */
@media (max-width: 760px) {
  .wgc-board { grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 4px; }
  .wgc-hint { font-size: 0.5rem; }
  .wgc-actions { flex-direction: row; align-items: center; justify-content: space-between; flex-wrap: wrap; }
}
</style>
