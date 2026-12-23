import { computed, getCurrentInstance, onBeforeUnmount, ref } from 'vue'

/** The choices every game's setup offers - 0 is "off" (the default). */
export const TURN_TIMER_OPTIONS = [0, 15, 30, 60]

/** A saved/loaded setting back to one of the offered values (anything else is off). */
export function normalizeTurnTimer(v) {
  const n = Number(v) || 0
  return TURN_TIMER_OPTIONS.includes(n) ? n : 0
}

/**
 * A per-turn countdown. It counts against the wall clock (a deadline), not by
 * counting ticks, so the time keeps running while the tab is hidden or the
 * phone is locked - coming back to a turn that ran out fires onExpire at once.
 *
 * start(seconds): a local turn (pass-and-play).
 * syncToServer(deadline, serverNow, seconds): an online turn - the server owns
 * the deadline; serverNow (the server's clock when it answered) gives the
 * difference between the two clocks, so a phone whose clock is off by a minute
 * still shows the right time left.
 */
export function useTurnTimer({ onExpire } = {}) {
  const deadline = ref(null) // local epoch ms, null = not running
  const total = ref(0)
  const now = ref(Date.now())
  let interval = null

  function clear() {
    clearInterval(interval)
    interval = null
  }

  function tick() {
    now.value = Date.now()
    if (deadline.value !== null && now.value >= deadline.value) {
      deadline.value = null
      clear()
      onExpire?.()
    }
  }

  function startUntil(localDeadline, totalSeconds) {
    clear()
    total.value = totalSeconds
    deadline.value = localDeadline
    now.value = Date.now()
    interval = setInterval(tick, 200)
    tick()
  }

  function start(seconds) {
    startUntil(Date.now() + seconds * 1000, seconds)
  }

  function syncToServer(serverDeadline, serverNow, seconds) {
    const offset = serverNow ? Date.now() - serverNow : 0
    startUntil(serverDeadline + offset, seconds)
  }

  function stop() {
    clear()
    deadline.value = null
  }

  const running = computed(() => deadline.value !== null)
  const remaining = computed(() => deadline.value === null ? 0 : Math.max(0, (deadline.value - now.value) / 1000))
  const fraction = computed(() => total.value > 0 ? Math.min(1, remaining.value / total.value) : 0)

  if (getCurrentInstance()) onBeforeUnmount(clear)

  return { start, syncToServer, stop, running, remaining, fraction, total }
}

/**
 * Online rooms: what a client does when its countdown reaches zero. The server resolves the turn the next
 * time anyone fetches the state, so this simply fetches it (refresh) - and tries again a few times while
 * the same deadline is still showing, in case this device's clock ran a little ahead of the server's.
 * getDeadline reads the deadline currently in the state.
 */
export function onlineTimerExpiry(getDeadline, refresh) {
  return () => {
    const expired = getDeadline()
    let tries = 0
    const attempt = () => {
      if (getDeadline() !== expired) return
      refresh()
      if (++tries < 4) setTimeout(attempt, 1500)
    }
    setTimeout(attempt, 300)
  }
}
