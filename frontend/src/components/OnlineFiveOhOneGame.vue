<template>
  <div class="fiveoo-dartboard-bg">
    <div class="fiveoo-content">
    <div class="fiveoo-header">
      <h2>{{ state?.categoryTitle }}</h2>
      <p v-if="state?.categoryDescription" class="fiveoo-description">{{ state.categoryDescription }}</p>
      <p v-if="lastUpdatedLabel" class="fiveoo-description" style="font-size:0.75rem;">{{ lastUpdatedLabel }}</p>
      <p class="fiveoo-rules-reminder">{{ $t('Første som kommer ut mellom 0 og -10 vinner') }}</p>
    </div>

    <LoadingSkeleton v-if="loading" />
    <div v-if="error" class="banner error">{{ error }}</div>

    <template v-if="state && !state.finished">
      <TurnTimer
        v-if="state.turnTimer"
        :seconds="state.turnTimer.secondsPerTurn"
        :deadline="state.turnTimer.deadline"
        :server-now="state.turnTimer.serverNow"
        :label="isYourTurn ? $t('Din tur') : currentTurnName"
        @expire="onTurnExpire"
      />
      <div class="fiveoo-players">
        <FiveOhOnePlayerCard
          v-for="p in state.players"
          :key="p.participantId"
          :name="p.name"
          :color="colorOf[p.name]"
          :total="p.total"
          :active="p.participantId === state.currentTurnParticipantId"
          :turn-label="p.participantId === props.yourParticipantId ? $t('Din tur') : $t('Tur')"
          :in-window="p.participantId === state.windowReacherParticipantId"
          :offline="p.connected === false && p.participantId !== props.yourParticipantId"
          :throws="recentThrowsFor(p.name)"
        />
      </div>

      <div v-if="isYourTurn" class="guess-box-center">
        <div class="guess-box" :class="{ shake: shakeGuessBox }">
          <p class="fiveoo-turn-label">{{ $t('Din kasting') }}</p>
          <p v-if="state.bestAvailableScore !== null && state.bestAvailableScore !== undefined" style="text-align:center; margin:0 0 10px; color:var(--text-dim); font-size:0.85rem;">
            {{ $t('Beste tilgjengelige poengsum:') }} <strong style="color:var(--text);">{{ state.bestAvailableScore }}</strong>
          </p>
          <p v-if="state.checkoutCount !== null && state.checkoutCount !== undefined" style="text-align:center; margin:0 0 10px; color:var(--text-dim); font-size:0.85rem;">
            <strong style="color:var(--text);">{{ state.checkoutCount }}</strong> {{ $t('mulig utsjekk') }}<span v-if="state.checkoutCount !== 1">s</span> {{ $t('igjen') }}
          </p>
          <input
            type="text"
            v-model="searchTerm"
            :placeholder="$t('Søk etter et navn…')"
            autocomplete="off"
            autocorrect="off"
            autocapitalize="off"
            spellcheck="false"
          />
          <!-- A throw has to be a picked entry, so unlike Tension there's no typing-it-anyway fallback -
               the player needs to see why the list isn't there and be able to retry it. -->
          <div v-if="entriesStatus === 'loading'" style="color:var(--text-dim); font-size:0.85rem; margin-top:8px; text-align:center;">
            {{ $t('Laster svarlisten…') }}
          </div>
          <div v-else-if="entriesStatus === 'error'" style="color:var(--coral); font-size:0.85rem; margin-top:8px; text-align:center;">
            {{ $t('Kunne ikke laste svarlisten.') }}
            <button type="button" class="btn btn-secondary btn-sm" style="margin-left:6px;" @click="retryEntries">{{ $t('Prøv igjen') }}</button>
          </div>
          <div v-else-if="entriesStatus === 'empty'" style="color:var(--coral); font-size:0.85rem; margin-top:8px; text-align:center;">
            {{ $t('Denne kategorien har ingen svar å velge mellom - be verten starte en annen.') }}
          </div>
          <div v-if="searchResults.length" class="guess-results">
            <button
              v-for="e in searchResults"
              :key="e.id"
              class="guess-result-row"
              :disabled="throwing"
              @click="submitThrow(e)"
            >{{ e.name }}</button>
          </div>
        </div>
      </div>
      <div v-else class="banner" style="text-align:center; background:rgb(var(--fg-rgb) / 0.07);">
        {{ $t('Venter på {0} sin tur…', [currentTurnName]) }}
      </div>

    </template>

    <div v-else-if="state && state.finished" class="fiveoo-gameover">
      <div class="darts-win-label">{{ $t('Vinner') }}</div>
      <div class="darts-win-name">{{ winnerName }}</div>

      <ScoreSquares :rows="state.players.map(p => ({ key: p.participantId, name: p.name, value: p.total, color: p.color, leader: p.participantId === state.winnerParticipantId }))" :ranked="false" />

      <button v-if="isHost" class="btn btn-primary" style="margin-top:8px; min-width:220px;" @click="finish">
        {{ $t('Spill igjen') }}
      </button>
      <p v-else class="page-subtitle" style="margin-top:8px;">{{ $t('Venter på at verten skal starte en ny runde, eller forlat spillet under.') }}</p>
    </div>

    <FiveOhOneThrowList v-if="state" :throws="throws" :show-last="!state.finished" :colors="colorOf" />

    <button class="btn btn-secondary btn-sm no-print" style="margin-top:20px;" @click="leave">{{ $t('← Forlat spillet') }}</button>

    <div v-if="throwOverlay" class="fiveoo-throw-overlay" :class="throwOverlay.kind">
      <div class="fiveoo-overlay-text">{{ throwOverlay.text }}</div>
    </div>
    </div>
  </div>
</template>

<script setup>
import ScoreSquares from './ScoreSquares.vue'
import LoadingSkeleton from './LoadingSkeleton.vue'
import FiveOhOnePlayerCard from './FiveOhOnePlayerCard.vue'
import { colorsFor } from '../composables/playerColor'
import FiveOhOneThrowList from './FiveOhOneThrowList.vue'
import { t as _t } from '../i18n'
import { computed, ref } from 'vue'
import api from '../services/api'
import { useRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import { useReferenceList } from '../composables/useReferenceList'
import { useTurnTitleAlert } from '../composables/useTurnTitleAlert'
import { formatLastUpdated } from '../constants'
import TurnTimer from './TurnTimer.vue'
import { onlineTimerExpiry } from '../composables/useTurnTimer'

const props = defineProps({
  roomCode: { type: String, required: true },
  yourParticipantId: { type: [Number, String], required: true },
  isHost: { type: Boolean, default: false }
})
// 'finished' fires once, the instant a winner is decided - see applyState -
// so the parent can start listening for a restart (see FiveOhOneView.vue's
// onOnlineFinished/onOnlineRestart) while this "Winner" screen is still
// showing right here, rather than routing through a separate "done" stage
// the way every other online game does (501 has never had one).
const emit = defineEmits(['finished', 'restart', 'leave'])

const state = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(state.value?.categoryUpdatedAt))
// The category's entries, fetched from the existing category endpoint - not part of the polled
// state. Loaded by its own loader (tracked, retried, reported), deliberately NOT inside
// applyState: state updates overlap and get discarded as stale, and tying this to them once meant
// a single failed or discarded fetch left the answer list empty for the entire game.
const { items: categoryEntries, status: entriesStatus, load: loadEntries, retry: retryEntries } = useReferenceList({
  area: '501-answers',
  failureToast: _t('Kunne ikke laste svarlisten - prøver igjen.')
})
const loading = ref(true)
const error = ref('')
const throwing = ref(false)
const searchTerm = ref('')
const shakeGuessBox = ref(false)

const throwOverlay = ref(null)
let overlayTimeout = null
function showThrowOverlay(text, kind) {
  clearTimeout(overlayTimeout)
  throwOverlay.value = null
  requestAnimationFrame(() => {
    throwOverlay.value = { text, kind }
    overlayTimeout = setTimeout(() => { throwOverlay.value = null }, 1400)
  })
}

const isYourTurn = computed(() => !!state.value && state.value.currentTurnParticipantId === props.yourParticipantId)
useTurnTitleAlert(isYourTurn)
const currentTurnName = computed(() =>
  state.value?.players.find(p => p.participantId === state.value.currentTurnParticipantId)?.name || '…'
)
const winnerName = computed(() =>
  state.value?.players.find(p => p.participantId === state.value.winnerParticipantId)?.name || ''
)

// The server's throw history in the shape the shared 501 pieces take (same as pass-and-play's).
const throws = computed(() => (state.value?.throwHistory || []).map(t => ({
  player: t.playerName, name: t.entryName || _t('⏱ Tiden ute'), rawValue: t.rawValue, score: t.score, bust: t.bust, resultingTotal: t.resultingTotal
})))

// name -> the player's own colour (the same one the score squares use)
const colorOf = computed(() => {
  const players = state.value?.players || []
  const fallback = colorsFor(players.map(p => p.name))
  return Object.fromEntries(players.map(p => [p.name, p.color || fallback[p.name]]))
})

function recentThrowsFor(playerName) {
  return throws.value.filter(t => t.player === playerName).slice(-4)
}

const searchResults = computed(() => {
  const term = searchTerm.value.trim().toLowerCase()
  if (term.length < 3 || !state.value) return []
  const used = new Set(state.value.usedEntryIds)
  return categoryEntries.value
    .filter(e => !used.has(e.id) && e.name.toLowerCase().includes(term))
    .slice(0, 30)
})

const staleGuard = createStaleGuard()

// The server owns the turn's deadline; when it runs out here, fetch the state - that's what makes the
// server count the turn as a throw worth 0 and tell the rest of the room.
const onTurnExpire = onlineTimerExpiry(() => state.value?.turnTimer?.deadline, () => poll())

async function poll() {
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.getFiveOhOneOnlineState(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = _t('Mistet forbindelsen til rommet - prøver igjen…')
  } finally {
    loading.value = false
  }
}

async function applyState(fresh) {
  // Claims this call's spot so an older poll still in flight can't land after it and overwrite
  // fresher state (a WS push racing this poll's own response, or your own throw's response racing
  // another player's broadcast).
  staleGuard.claim()
  // Idempotent - called on every update, only actually fetches when the category changes.
  if (fresh.categoryId) {
    loadEntries(`category:${fresh.categoryId}`, () => api.getFiveOhOneCategory(fresh.categoryId).then(c => c.entries))
  }
  error.value = ''
  const justFinished = fresh.finished && !state.value?.finished
  state.value = fresh
  if (fresh.finished) {
    stopPolling()
    if (justFinished) emit('finished')
  }
}

const { stop: stopPolling } = useRoomChannel(`/topic/rooms/${props.roomCode}/state`, { poll, onMessage: applyState })

async function submitThrow(entry) {
  throwing.value = true
  searchTerm.value = ''
  const stillFresh = staleGuard.begin()
  try {
    const before = state.value.throwHistory.length
    const fresh = await api.throwFiveOhOneOnline(props.roomCode, entry.id)
    const newest = fresh.throwHistory[fresh.throwHistory.length - 1]
    if (fresh.throwHistory.length > before && newest) {
      if (newest.bust) {
        showThrowOverlay('BUST!', 'bust')
        shakeGuessBox.value = true
        setTimeout(() => { shakeGuessBox.value = false }, 400)
      } else if (newest.score === 0) {
        showThrowOverlay('✕', 'zero')
      } else {
        showThrowOverlay(String(newest.score), 'hit')
      }
    }
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke sende inn kastet.')
  } finally {
    throwing.value = false
  }
}

function finish() {
  emit('restart')
}

function leave() {
  stopPolling()
  emit('leave')
}
</script>
