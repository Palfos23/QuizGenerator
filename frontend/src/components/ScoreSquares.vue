<template>
  <!-- The score squares every multiplayer game shows between rounds and at the end: one card per player with their
       place, colour, name and points (and what they got this round). The leader gets the medal-gold frame. -->
  <div class="ssq" :class="{ 'is-low': lowerIsBetter }">
    <div
      v-for="(r, i) in rows"
      :key="r.key ?? r.name"
      class="ssq-card"
      :class="{ 'is-leader': isLeader(r, i) }"
    >
      <span v-if="ranked" class="ssq-rank">{{ ranks[i] }}</span>
      <span class="ssq-av" :style="{ background: r.color || fallbackColors[r.name] }">{{ initial(r.name) }}</span>
      <div class="ssq-name" :title="r.name">{{ r.name }}</div>
      <div class="ssq-value" :class="{ 'is-bad': markBad && (lowerIsBetter ? r.value > 0 : r.value < 0) }">{{ r.value }}</div>
      <div v-if="unit" class="ssq-unit">{{ unit }}</div>
      <div v-if="r.delta > 0" class="ssq-delta" :class="{ 'is-bad': markBad && lowerIsBetter }">+{{ r.delta }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { colorsFor } from '../composables/playerColor'
import { sharedRanks } from '../composables/sharedRanks'

const props = defineProps({
  /** best first when ranked: [{ key?, name, value, delta?, color?, leader? }] */
  rows: { type: Array, required: true },
  /** show the place (1, 2, 2, 4) in the corner */
  ranked: { type: Boolean, default: true },
  /** Imposter: fewer is better, so a score above 0 shows red */
  lowerIsBetter: { type: Boolean, default: false },
  /** false where every score is above 0 by design (Bullseye's placement points) - no red for "bad" values */
  markBad: { type: Boolean, default: true },
  /** a word under the number, e.g. "treff" */
  unit: { type: String, default: '' }
})

const fallbackColors = computed(() => colorsFor(props.rows.map(r => r.name)))
const ranks = computed(() => sharedRanks(props.rows, r => r.value))

function isLeader(r, i) {
  if (r.leader !== undefined) return !!r.leader
  return props.ranked && ranks.value[i] === 1
}
function initial(name) {
  return (name || '?').trim().charAt(0).toUpperCase()
}
</script>

<style scoped>
.ssq {
  --medal: #e0b44c;
  --medal-rgb: 224 180 76;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(112px, 1fr));
  gap: 10px;
  margin: 16px 0;
}
.ssq-card {
  position: relative;
  min-width: 0;
  padding: 14px 10px 12px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: var(--ink-raised);
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.ssq-card.is-leader {
  border-color: var(--medal);
  background: rgb(var(--medal-rgb) / 0.09);
  box-shadow: 0 0 0 1px rgb(var(--medal-rgb) / 0.35);
}
.ssq-rank {
  position: absolute;
  top: 8px;
  left: 8px;
  min-width: 20px;
  height: 20px;
  padding: 0 5px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  font-size: 0.7rem;
  font-weight: 800;
  background: rgb(var(--fg-rgb) / 0.08);
  color: var(--text-dim);
}
.ssq-card.is-leader .ssq-rank { background: linear-gradient(135deg, #f2cf6b, #d9a93a); color: #3a2a06; }
.ssq-av {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 0.9rem;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 1px 1px rgb(0 0 0 / 0.25);
}
.ssq-name {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-dim);
}
.ssq-card.is-leader .ssq-name { color: var(--text); }
.ssq-value {
  font-size: 2rem;
  font-weight: 800;
  line-height: 1;
  color: var(--teal);
  font-variant-numeric: tabular-nums;
}
.ssq-value.is-bad { color: var(--coral); }
.ssq-unit { font-size: 0.72rem; color: var(--text-dim); margin-top: -2px; }
.ssq-delta {
  padding: 1px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 700;
  background: rgb(var(--teal-rgb) / 0.15);
  color: var(--teal);
}
.ssq-delta.is-bad { background: rgb(var(--coral-rgb) / 0.15); color: var(--coral); }
@media (max-width: 420px) {
  .ssq { grid-template-columns: repeat(auto-fit, minmax(96px, 1fr)); gap: 8px; }
  .ssq-value { font-size: 1.7rem; }
}
</style>
