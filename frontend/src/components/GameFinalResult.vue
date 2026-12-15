<template>
  <!-- The end of a whole multiplayer game: the winner (or the players sharing first place) in medal gold, then
       everyone's score squares in order, then whatever buttons the game puts in the slot. -->
  <div class="gfr">
    <h1 class="gfr-title">{{ title || $t('Spillet er over!') }}</h1>

    <div v-if="winners.length" class="gfr-winner">
      <div class="gfr-avs">
        <span v-for="w in winners" :key="w.key ?? w.name" class="gfr-av" :style="{ background: w.color || fallbackColors[w.name] }">{{ initial(w.name) }}</span>
      </div>
      <div class="gfr-label">{{ winners.length > 1 ? $t('Delt seier') : $t('Vinner') }}</div>
      <div class="gfr-name">{{ winners.map(w => w.name).join(' & ') }}</div>
      <div class="gfr-score">
        <b>{{ winners[0].value }}</b> {{ unit }}
      </div>
    </div>

    <ScoreSquares :rows="rows" :lower-is-better="lowerIsBetter" :mark-bad="markBad" :unit="unit" />

    <div class="gfr-actions"><slot /></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import ScoreSquares from './ScoreSquares.vue'
import { colorsFor } from '../composables/playerColor'

const props = defineProps({
  /** best first: [{ key?, name, value, color? }] */
  rows: { type: Array, required: true },
  lowerIsBetter: { type: Boolean, default: false },
  markBad: { type: Boolean, default: true },
  unit: { type: String, default: '' },
  title: { type: String, default: '' }
})

const fallbackColors = computed(() => colorsFor(props.rows.map(r => r.name)))
const winners = computed(() => props.rows.length ? props.rows.filter(r => r.value === props.rows[0].value) : [])

function initial(name) {
  return (name || '?').trim().charAt(0).toUpperCase()
}
</script>

<style scoped>
.gfr { --medal: #e0b44c; --medal-rgb: 224 180 76; max-width: 560px; margin: 0 auto; text-align: center; }
.gfr-title { margin: 0 0 18px; }
.gfr-winner {
  position: relative;
  padding: 22px 16px 18px;
  border: 1px solid var(--medal);
  border-radius: 18px;
  background: rgb(var(--medal-rgb) / 0.1);
  box-shadow: 0 0 0 1px rgb(var(--medal-rgb) / 0.3), 0 10px 30px rgb(var(--medal-rgb) / 0.12);
  animation: gfr-in 0.5s cubic-bezier(0.3, 1.3, 0.5, 1);
}
.gfr-avs { display: flex; justify-content: center; }
.gfr-av {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 1.4rem;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 1px 2px rgb(0 0 0 / 0.3);
  box-shadow: 0 0 0 3px var(--medal);
}
.gfr-av + .gfr-av { margin-left: -10px; }
.gfr-label {
  margin-top: 10px;
  display: inline-block;
  padding: 2px 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #f2cf6b, #d9a93a);
  color: #3a2a06;
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
.gfr-name { margin-top: 6px; font-size: clamp(1.4rem, 5vw, 1.9rem); font-weight: 800; line-height: 1.15; overflow-wrap: anywhere; }
.gfr-score { margin-top: 2px; color: var(--text-dim); }
.gfr-score b { color: var(--text); font-size: 1.1rem; }
.gfr-actions { display: flex; flex-direction: column; align-items: center; gap: 10px; margin-top: 8px; }
@keyframes gfr-in {
  0% { transform: scale(0.92); opacity: 0; }
  100% { transform: scale(1); opacity: 1; }
}
@media (prefers-reduced-motion: reduce) {
  .gfr-winner { animation: none; }
}
</style>
