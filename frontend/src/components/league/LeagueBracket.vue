<template>
  <!-- The playoffs: the two semi-finals on the left, the final (in gold) on the right with the bronze final under it. Seeds before the names; before a round is known, who it will be ("1. plass", "Vinner semifinale 1"). -->
  <div class="lbr">
    <div class="lbr-col">
      <div class="lbr-col-head">{{ $t('Semifinaler') }}<small v-if="semiDate"> · {{ shortDate(semiDate) }}</small></div>
      <div v-for="(m, i) in semis" :key="'s' + i" class="lbr-match">
        <div v-for="side in ['a', 'b']" :key="side" class="lbr-side" :class="sideClass(m, side)">
          <small v-if="seed(m, side)" class="lbr-seed">{{ seed(m, side) }}</small>
          <span class="lbr-name">{{ sideName(m, side) }}</span>
          <b class="lbr-score">{{ sideScore(m, side) }}</b>
        </div>
      </div>
    </div>
    <div class="lbr-col lbr-col--final">
      <div class="lbr-col-head">{{ $t('Finale') }}<small v-if="finalDate"> · {{ shortDate(finalDate) }}</small></div>
      <div v-if="final" class="lbr-match lbr-match--final">
        <div v-for="side in ['a', 'b']" :key="side" class="lbr-side" :class="sideClass(final, side)">
          <small v-if="seed(final, side)" class="lbr-seed">{{ seed(final, side) }}</small>
          <span class="lbr-name">{{ sideName(final, side) }}</span>
          <b class="lbr-score">{{ sideScore(final, side) }}</b>
        </div>
      </div>
      <template v-if="bronze">
        <div class="lbr-col-head lbr-col-head--sub">{{ $t('Bronsefinale') }}</div>
        <div class="lbr-match">
          <div v-for="side in ['a', 'b']" :key="side" class="lbr-side" :class="sideClass(bronze, side)">
            <small v-if="seed(bronze, side)" class="lbr-seed">{{ seed(bronze, side) }}</small>
            <span class="lbr-name">{{ sideName(bronze, side) }}</span>
            <b class="lbr-score">{{ sideScore(bronze, side) }}</b>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { shortDate, sideName, sideScore, sideWon } from '../../composables/leagueFormat'

const props = defineProps({ days: { type: Array, required: true } })

const semiDay = computed(() => props.days.find(d => d.stage === 'SEMI'))
const finalDay = computed(() => props.days.find(d => d.stage === 'FINAL'))
const semis = computed(() => semiDay.value?.matches || [])
const final = computed(() => finalDay.value?.matches.find(m => m.stage !== 'BRONZE') || null)
const bronze = computed(() => finalDay.value?.matches.find(m => m.stage === 'BRONZE') || null)
const semiDate = computed(() => semiDay.value?.date)
const finalDate = computed(() => finalDay.value?.date)

// The seed before a known player's name - not before "1. plass", which already says it
function seed(m, side) {
  const player = side === 'a' ? m.a : m.b
  return player ? (side === 'a' ? m.seedA : m.seedB) : null
}
function sideClass(m, side) {
  const p = side === 'a' ? m.a : m.b
  return { won: m.status === 'FINAL' && sideWon(m, side), lost: m.status === 'FINAL' && !sideWon(m, side), me: p?.me }
}
</script>

<style scoped>
.lbr { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); align-items: start; gap: 22px; }
.lbr-col { display: flex; flex-direction: column; gap: 10px; min-width: 0; }
.lbr-col-head { font-size: 0.7rem; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; color: var(--text-dim); }
.lbr-col-head small { letter-spacing: 0; text-transform: none; font-weight: 500; }
.lbr-col-head--sub { margin-top: 6px; }
.lbr-match { border: 1px solid var(--rule); border-radius: var(--radius-md); background: var(--ink-raised); overflow: hidden; }
.lbr-match--final { border-color: var(--gold); box-shadow: 0 0 0 1px rgb(var(--gold-rgb) / 0.25); }
.lbr-side { display: flex; align-items: center; gap: 8px; padding: 7px 10px; font-size: 0.88rem; }
.lbr-side + .lbr-side { border-top: 1px solid var(--rule); }
.lbr-seed { width: 16px; color: var(--text-dim); font-size: 0.72rem; font-weight: 700; flex-shrink: 0; }
.lbr-name { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.lbr-score { font-variant-numeric: tabular-nums; min-width: 1.4em; text-align: right; }
.lbr-side.won { font-weight: 700; }
.lbr-side.won .lbr-score { color: var(--teal); }
.lbr-side.lost { color: var(--text-dim); }
.lbr-side.me .lbr-name { color: var(--teal); }
@media (max-width: 560px) {
  .lbr { grid-template-columns: 1fr; gap: 14px; }
}
</style>
