<template>
  <!-- The countdown for the current turn: a ring that empties, the seconds left in the middle, and a
       warning look (plus a screen-reader note) for the last 5 seconds. Floats at the top of the screen so it
       stays visible over the answer modals. -->
  <div
    v-if="timer.running.value || expired"
    class="turn-timer"
    :class="{ 'is-warn': warn, 'is-out': expired, 'is-inline': inline }"
    role="timer"
    :aria-label="$t('Tid igjen: {0} sekunder', [secondsLeft])"
  >
    <svg class="turn-timer-ring" viewBox="0 0 40 40" aria-hidden="true">
      <circle class="turn-timer-track" cx="20" cy="20" r="17" />
      <circle
        class="turn-timer-fill"
        cx="20" cy="20" r="17"
        :stroke-dasharray="CIRC"
        :stroke-dashoffset="CIRC * (1 - timer.fraction.value)"
      />
    </svg>
    <span class="turn-timer-num">{{ expired ? '0' : secondsLeft }}</span>
    <span v-if="label" class="turn-timer-label">{{ expired ? $t('Tiden er ute!') : label }}</span>
    <span class="sr-only" aria-live="assertive">{{ warn ? $t('{0} sekunder igjen', [secondsLeft]) : '' }}</span>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useTurnTimer } from '../composables/useTurnTimer'

const props = defineProps({
  /** seconds per turn; 0 = no timer */
  seconds: { type: Number, default: 0 },
  /** pass-and-play: the timer runs while this is true, and restarts whenever turnKey changes */
  running: { type: Boolean, default: false },
  turnKey: { type: [String, Number], default: '' },
  /** online: the server's deadline (epoch ms) and its clock when it sent it - overrides running/turnKey */
  deadline: { type: Number, default: null },
  serverNow: { type: Number, default: null },
  /** short text next to the ring, e.g. whose turn it is */
  label: { type: String, default: '' },
  /** sit in the page flow instead of floating at the top of the screen */
  inline: { type: Boolean, default: false }
})
const emit = defineEmits(['expire'])

const expired = ref(false)
let expiredTimer = null
const timer = useTurnTimer({
  onExpire: () => {
    // a short "time's up" beat on screen, then the game moves on (the parent handles that)
    expired.value = true
    clearTimeout(expiredTimer)
    expiredTimer = setTimeout(() => { expired.value = false }, 1500)
    emit('expire')
  }
})

const CIRC = 2 * Math.PI * 17
const secondsLeft = computed(() => Math.ceil(timer.remaining.value))
const warn = computed(() => timer.running.value && secondsLeft.value <= 5)
const online = computed(() => props.deadline !== null && props.deadline !== undefined)

function sync() {
  if (!props.seconds) { timer.stop(); return }
  if (online.value) {
    expired.value = false
    timer.syncToServer(props.deadline, props.serverNow, props.seconds)
  } else if (props.running) {
    expired.value = false
    timer.start(props.seconds)
  } else {
    timer.stop()
  }
}

// online games re-send the same deadline on every poll - only a new deadline restarts the ring
watch(() => [props.seconds, props.running, props.turnKey, props.deadline], sync)
onMounted(sync)
</script>

<style scoped>
.turn-timer {
  position: fixed;
  /* just under the top nav, so it never covers the menu */
  top: calc(var(--nav-height, 0px) + 8px);
  left: 50%;
  transform: translateX(-50%);
  z-index: 1200;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 999px;
  background: var(--ink-raised);
  border: 1px solid var(--border);
  box-shadow: 0 4px 18px rgb(0 0 0 / 0.25);
  color: var(--text);
  font-variant-numeric: tabular-nums;
  pointer-events: none;
}
.turn-timer.is-inline { position: relative; top: auto; left: auto; transform: none; box-shadow: none; margin: 0 auto 12px; }
.turn-timer-ring { width: 40px; height: 40px; transform: rotate(-90deg); }
.turn-timer-track { fill: none; stroke: rgb(var(--fg-rgb) / 0.12); stroke-width: 4; }
.turn-timer-fill {
  fill: none;
  stroke: var(--primary);
  stroke-width: 4;
  stroke-linecap: round;
  transition: stroke-dashoffset 0.2s linear, stroke 0.2s ease;
}
.turn-timer-num {
  position: absolute;
  left: 4px;
  width: 40px;
  text-align: center;
  font-weight: 800;
  font-size: 0.95rem;
}
.turn-timer-label { font-weight: 600; font-size: 0.85rem; white-space: nowrap; max-width: 60vw; overflow: hidden; text-overflow: ellipsis; }
.turn-timer.is-warn .turn-timer-fill,
.turn-timer.is-out .turn-timer-fill { stroke: var(--coral); }
.turn-timer.is-warn { border-color: var(--coral); animation: turn-timer-pulse 1s ease-in-out infinite; }
.turn-timer.is-out { border-color: var(--coral); color: var(--coral); }
.turn-timer.is-inline.is-warn { animation-name: turn-timer-pulse-inline; }
@keyframes turn-timer-pulse {
  0%, 100% { transform: translateX(-50%) scale(1); }
  50% { transform: translateX(-50%) scale(1.08); }
}
@keyframes turn-timer-pulse-inline {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.08); }
}
.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0); white-space: nowrap; }
@media (prefers-reduced-motion: reduce) {
  .turn-timer.is-warn { animation: none; }
  .turn-timer-fill { transition: none; }
}
</style>
