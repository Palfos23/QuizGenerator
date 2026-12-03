<template>
  <div class="fiveoo-player" :class="{ active, 'in-window': inWindow, offline }">
    <span v-if="active" class="fiveoo-player-turn">{{ turnLabel }}</span>
    <svg class="fiveoo-ring" viewBox="0 0 60 60" role="img" :aria-label="$t('{0} igjen', [total])">
      <circle class="fiveoo-ring-track" cx="30" cy="30" :r="RADIUS" />
      <circle
        class="fiveoo-ring-fill"
        cx="30"
        cy="30"
        :r="RADIUS"
        :stroke-dasharray="`${filled} ${CIRCUMFERENCE}`"
        :style="{ opacity: filled > 0 ? 1 : 0 }"
        transform="rotate(-90 30 30)"
      />
      <text x="30" y="35" text-anchor="middle" class="fiveoo-ring-number">{{ total }}</text>
    </svg>
    <div class="fiveoo-player-name"><span v-if="color" class="fiveoo-player-dot" :style="{ background: color }" aria-hidden="true"></span>{{ name }}</div>
    <div v-if="offline" class="tag offline fiveoo-player-tag">{{ $t('Frakoblet§OnlineFiveOhOneGameT') }}</div>
    <div v-else-if="inWindow" class="fiveoo-player-window">{{ $t('I vinduet!') }}</div>
    <div v-if="throws.length" class="fiveoo-recent-throws">
      <span
        v-for="(t, i) in throws"
        :key="i"
        class="fiveoo-throw-chip"
        :class="{ bust: t.bust, zero: !t.bust && t.score === 0 }"
        :title="t.name"
      >{{ t.bust ? 'bust' : t.score }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// One player's seat in 501 (pass-and-play and online): what's left as a number inside a ring that starts full at 501
// and empties on the way down to 0 - like a fuel gauge for the points left - plus their last few throws.
const props = defineProps({
  name: { type: String, required: true },
  color: { type: String, default: '' },
  total: { type: Number, required: true },
  active: { type: Boolean, default: false },
  turnLabel: { type: String, default: '' },
  inWindow: { type: Boolean, default: false },
  offline: { type: Boolean, default: false },
  throws: { type: Array, default: () => [] } // [{ score, bust, name }], oldest first
})

const START = 501
const RADIUS = 25
const CIRCUMFERENCE = 2 * Math.PI * RADIUS
// the share of 501 still left; in the winning window (0 to -10) the ring is empty, and hidden then so the round
// line end doesn't leave a dot behind
const filled = computed(() => {
  const left = Math.min(1, Math.max(0, props.total / START))
  return Number((left * CIRCUMFERENCE).toFixed(1))
})
</script>
