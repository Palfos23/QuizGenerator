<template>
  <div>
    <div class="grid-status-bar">
      <div class="grid-progress" style="text-align:center; width:100%;">Grid {{ (state?.currentGridIndex ?? 0) + 1 }} / {{ state?.totalGrids ?? '?' }}: {{ state?.gridTitle }}</div>
      <div v-if="state" style="color:var(--text-dim); font-size:0.85rem; text-align:center; width:100%;">{{ state.gridTheme }}</div>
      <div v-if="lastUpdatedLabel" style="color:var(--text-dim); font-size:0.75rem; text-align:center; width:100%;">{{ lastUpdatedLabel }}</div>
    </div>

    <LoadingState v-if="loading" full :message="$t('Laster gridet…')" />
    <div v-if="error" class="banner error">{{ error }}</div>

    <template v-if="state && !state.finished">
      <div v-if="state.awaitingGridChoice" class="tension-choice-overlay">
        <template v-if="isPicker">
          <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
            Grid {{ state.currentGridIndex + 1 }} / {{ state.totalGrids }}
          </div>
          <h2 style="margin:0 0 24px;">{{ $t('Velg et grid') }}</h2>
          <div class="tension-choice-grid">
            <button
              v-for="g in state.gridChoices"
              :key="g.id"
              class="tension-choice-card"
              :disabled="choosing"
              @click="chooseGrid(g)"
            >
              <strong>{{ g.title }}</strong>
              <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">{{ sportLabel(g.sport) }} · {{ g.entryCount }} {{ $t('å finne') }}</div>
            </button>
          </div>
          <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="choosing || rerolling" @click="rerollChoices">
            {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre grids') }}
          </button>
        </template>
        <div v-else class="banner" style="text-align:center; background:rgb(var(--fg-rgb) / 0.07);">
          {{ $t('Venter på') }} <strong style="color:var(--gold);">{{ pickerName }}</strong> {{ $t('å velge et grid…') }}
        </div>
      </div>

      <template v-else>
      <div class="mp-player-row">
        <div
          v-for="p in state.players"
          :key="p.participantId"
          class="mp-player-card"
          :class="{ 'active-turn': p.participantId === state.currentTurnParticipantId && !state.gridComplete, eliminated: p.eliminatedThisGrid, disconnected: p.connected === false && p.participantId !== props.yourParticipantId }"
          :style="{ borderColor: p.color }"
        >
          <strong>{{ p.name }}</strong>
          <span v-if="p.connected === false && p.participantId !== props.yourParticipantId" class="tag offline" style="display:block; margin-top:4px;">{{ $t('Frakoblet§OnlineGridBattleGameT') }}</span>
          <LivesHearts :max="state.maxStrikes" :used="p.livesUsed" style="margin-top:4px;" />
          <div style="font-size:0.8rem; color:var(--text-dim); margin-top:4px;">{{ $t('Totalt:') }} {{ p.totalScore }}</div>
        </div>
      </div>

      <TurnTimer
        v-if="state.turnTimer && !state.gridComplete"
        :seconds="state.turnTimer.secondsPerTurn"
        :deadline="state.turnTimer.deadline"
        :server-now="state.turnTimer.serverNow"
        :label="isYourTurn ? $t('Din tur') : currentTurnName"
        @expire="onTurnExpire"
      />
      <div v-if="!state.gridComplete && isYourTurn" class="guess-box-wrap no-print">
        <p class="guess-box-turn-label">{{ $t('Din tur') }}</p>
        <div class="guess-box" :class="{ shake: shakeGuessBox }">
          <div class="guess-box-row">
            <input
              type="text"
              v-model="searchTerm"
              :placeholder="$t('Søk etter et svar…')"
              :aria-label="$t('Søk etter et svar')"
              autocomplete="off"
              autocorrect="off"
              autocapitalize="off"
              spellcheck="false"
              @keydown.esc="searchTerm = ''"
            />
            <button
              type="button"
              class="btn btn-danger-solid btn-sm no-print guess-box-skip-btn"
              :disabled="guessing"
              @click="showSkipConfirm = true"
            >{{ $t('Gi videre') }}</button>
          </div>
          <div v-if="searchResults.length" class="guess-results">
            <button
              v-for="a in searchResults"
              :key="a.id"
              class="guess-result-row"
              :disabled="guessing"
              @click="submitGuess(a)"
            >
              {{ a.name }}
            </button>
          </div>
        </div>
      </div>

      <ConfirmModal
        v-if="showSkipConfirm"
        :title="$t('Gi turen videre?')"
        :message="$t('Du mister et liv, akkurat som ved en feil gjetning.')"
        :confirm-text="$t('Gi videre')"
        :cancel-text="$t('Fortsett å gjette')"
        @confirm="confirmSkipTurn"
        @cancel="showSkipConfirm = false"
      />

      <div v-if="!state.gridComplete && !isYourTurn" class="banner" style="text-align:center; background:rgb(var(--fg-rgb) / 0.07);">
        {{ $t('Venter på {0} sin tur…', [currentTurnName]) }}
      </div>

      <div v-if="state.gridComplete" class="modal-backdrop">
        <div class="completion-popup">
          <h2 style="margin-top:0;">{{ $t('Gridet er ferdig!') }}</h2>
          <ScoreSquares :rows="leaderboardForGrid.map(p => ({ key: p.name, name: p.name, value: p.total, delta: p.roundDelta, color: p.color }))" />

          <template v-if="recapTiles.length && recapSolvedCount < recapTiles.length">
            <div class="grid-recap-label">
              {{ recapSolvedCount }} / {{ recapTiles.length }} {{ $t('funnet —') }} <span style="color:var(--coral);">{{ $t('røde') }}</span> {{ $t('ruter ble ikke gjettet') }}
            </div>
            <div class="grid-tiles-recap">
              <div
                v-for="e in recapTiles"
                :key="e.id"
                class="grid-tile"
                :class="e.wasSolved ? 'correct' : 'revealed-only'"
              >
                <span v-if="e.wasSolved" class="grid-tile-status correct">✓</span>
                <span v-else class="grid-tile-status wrong">✕</span>
                <div v-if="state.revealMode === 'DESCRIPTION'" class="grid-tile-description">
                  {{ e.revealedDescription || '?' }}
                </div>
                <GameImage
                  v-else-if="tileImage(e)"
                  :src="tileImage(e)"
                  alt=""
                  class="grid-tile-logo"
            zoomable
                  :class="{ 'is-photo': !!e.athletePhotoUrl, 'is-fit': state.fitImages && !!e.athletePhotoUrl }"
                />
                <div
                  v-if="e.hintValue != null || e.hintLabel"
                  class="grid-tile-hint"
                  :style="{ background: e.hintColor || 'var(--gold)', color: readableTextColor(e.hintColor) }"
                >{{ e.hintValue != null ? formatHint(e.hintLabel, e.hintValue) : e.hintLabel }}</div>
                <div class="grid-tile-name">{{ e.athleteName || '?' }}</div>
              </div>
            </div>
          </template>

          <button v-if="isHost" class="btn btn-primary" style="margin-top:12px; width:100%;" :disabled="advancing" @click="nextGrid">
            {{ advancing ? $t('Laster…') : (state.currentGridIndex + 1 < state.totalGrids ? $t('Neste grid') : $t('Fullfør spillet')) }}
          </button>
          <div v-else style="margin-top:8px; color:var(--text-dim);">{{ $t('Venter på at verten skal fortsette…') }}</div>
        </div>
      </div>

      <div class="grid-tiles grid-board">
        <div
          v-for="e in state.entries"
          :key="e.id"
          class="grid-tile"
          :class="{ correct: e.solved, 'revealed-only': !e.solved && e.athleteName, 'just-solved': e.id === justSolvedId }"
        >
          <span v-if="e.solved" class="grid-tile-status correct">✓</span>
          <span v-else-if="e.athleteName" class="grid-tile-status wrong">✕</span>
          <div v-if="state.revealMode === 'DESCRIPTION'" class="grid-tile-description">
            {{ e.revealedDescription || '?' }}
          </div>
          <GameImage
            v-else-if="tileImage(e)"
            :src="tileImage(e)"
            alt=""
            class="grid-tile-logo"
            zoomable
            :class="{ 'is-photo': !!e.athletePhotoUrl, 'is-fit': state.fitImages && !!e.athletePhotoUrl }"
          />
          <div
            v-if="e.hintValue != null || e.hintLabel"
            class="grid-tile-hint"
            :style="{ background: e.hintColor || 'var(--gold)', color: readableTextColor(e.hintColor) }"
          >{{ e.hintValue != null ? formatHint(e.hintLabel, e.hintValue) : e.hintLabel }}</div>
          <div class="grid-tile-name">{{ e.athleteName || '?' }}</div>
        </div>
      </div>
      </template>
    </template>

    <div style="display:flex; align-items:center; gap:12px; margin-top:20px; flex-wrap:wrap;">
      <button class="btn btn-secondary btn-sm no-print" @click="leave">{{ $t('← Forlat spillet') }}</button>
      <span class="tag no-print" style="background:rgb(var(--fg-rgb) / 0.06); color:var(--text-dim);">{{ $t('Rom:') }} {{ roomCode }}</span>
    </div>

    <div v-if="resultOverlay" class="grid-result-overlay" :class="resultOverlay.correct ? 'correct' : 'wrong'">
      <div class="grid-result-text">{{ resultOverlay.correct ? $t('Riktig§OnlineGridBattleGameM') : $t('Feil§OnlineGridBattleGameM') }}</div>
    </div>
  </div>
</template>

<script setup>
import ScoreSquares from './ScoreSquares.vue'
import { t as _t } from '../i18n'
import { computed, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import { useDebouncedSearch } from '../composables/useDebouncedSearch'
import { readableTextColor, formatHint, sportLabel, formatLastUpdated } from '../constants'
import TurnTimer from './TurnTimer.vue'
import { onlineTimerExpiry } from '../composables/useTurnTimer'
import { preloadImages } from '../services/imagePreload'
import ConfirmModal from './ConfirmModal.vue'
import LivesHearts from './LivesHearts.vue'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import { useRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import { useTurnTitleAlert } from '../composables/useTurnTitleAlert'

const props = defineProps({
  roomCode: { type: String, required: true },
  yourParticipantId: { type: [Number, String], required: true },
  isHost: { type: Boolean, default: false }
})
const emit = defineEmits(['gameOver', 'leave'])

const state = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(state.value?.gridUpdatedAt))
const scoresAtGridStart = ref({})
// Full tile data (photo/description/hint/name) for every entry, fetched once the
// grid completes so the results modal can show the board recap - which answers
// were found and which went unguessed.
const revealedEntries = ref([])

const leaderboardForGrid = computed(() => {
  if (!state.value) return []
  return [...state.value.players]
    .map(p => ({
      name: p.name,
      total: p.totalScore,
      roundDelta: p.totalScore - (scoresAtGridStart.value[p.name] || 0)
    }))
    .sort((a, b) => b.total - a.total)
})
// The board as it stood at the buzzer: every entry with its real answer, flagged
// by whether a player actually guessed it. Sorted the same way the live board is
// (state.entries), so the recap reads top-to-bottom identically.
const recapTiles = computed(() => {
  if (!state.value || !revealedEntries.value.length) return []
  const solvedIds = new Set(state.value.entries.filter(e => e.solved).map(e => e.id))
  const byId = new Map(revealedEntries.value.map(e => [e.id, e]))
  return state.value.entries
    .map(e => {
      const full = byId.get(e.id)
      return full ? { ...full, wasSolved: solvedIds.has(e.id) } : null
    })
    .filter(Boolean)
})
const recapSolvedCount = computed(() => recapTiles.value.filter(e => e.wasSolved).length)
let lastGridIndexSeen = null
const loading = ref(true)
const error = ref('')
const searchTerm = ref('')
const { results: searchResults, search: triggerSearch } = useDebouncedSearch(
  term => api.searchGridCandidates(state.value.currentGridId, term),
  { delay: 250, minLength: 1, postFilter: (term, results) => term.length < 3 ? results.filter(a => a.name.toLowerCase() === term.toLowerCase()) : results }
)
const guessing = ref(false)
const advancing = ref(false)
const justSolvedId = ref(null)
const shakeGuessBox = ref(false)

const resultOverlay = ref(null) // { correct } or null when hidden
let resultOverlayTimeout = null
function showResultOverlay(correct) {
  clearTimeout(resultOverlayTimeout)
  resultOverlay.value = null
  requestAnimationFrame(() => {
    resultOverlay.value = { correct }
    resultOverlayTimeout = setTimeout(() => { resultOverlay.value = null }, 1200)
  })
}

const isYourTurn = computed(() => !!state.value && state.value.currentTurnParticipantId === props.yourParticipantId)
useTurnTitleAlert(isYourTurn)
const currentTurnName = computed(() =>
  state.value?.players.find(p => p.participantId === state.value.currentTurnParticipantId)?.name || '…'
)
const isPicker = computed(() => !!state.value && state.value.pickerParticipantId === props.yourParticipantId)
const pickerName = computed(() =>
  state.value?.players.find(p => p.participantId === state.value.pickerParticipantId)?.name || '…'
)
const choosing = ref(false)

function tileImage(e) {
  return e.athletePhotoUrl || e.logoUrl
}

const staleGuard = createStaleGuard()

// The server owns the turn's deadline; when it runs out here, fetch the state - that's what makes the
// server count the turn as a miss (a life lost, like skipping) and tell the rest of the room.
const onTurnExpire = onlineTimerExpiry(() => state.value?.turnTimer?.deadline, () => poll())

async function poll() {
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.getGridBattleState(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = _t('Mistet forbindelsen til rommet - prøver igjen…')
  } finally {
    loading.value = false
  }
}

async function applyState(fresh) {
  // Claims this call's spot before the async preload below, then checks it's
  // still the latest right after - otherwise two overlapping applyState
  // calls (a WS push racing this poll's own response, or your own guess's
  // response racing another player's broadcast) apply in whichever order
  // their preloads happen to finish, not in the order they actually
  // happened - which is what could make a guess look like it didn't register.
  // Nothing below mutates until we know we're still current.
  const isLatest = staleGuard.claim()
  // Preloads every tile image this snapshot carries before it's applied - a
  // tile solved by another player arrives here the same way one of our own
  // guesses does, so it needs the same "load before reveal" treatment.
  // Already-cached URLs (the common case - most tiles are unchanged between
  // snapshots) resolve immediately, so this adds no real delay.
  await preloadImages((fresh.entries || []).map(tileImage))
  if (!isLatest()) return
  error.value = ''
  if (fresh.currentGridIndex !== lastGridIndexSeen) {
    scoresAtGridStart.value = Object.fromEntries(fresh.players.map(p => [p.name, p.totalScore]))
    lastGridIndexSeen = fresh.currentGridIndex
    revealedEntries.value = []
  }
  state.value = fresh
  if (fresh.gridComplete && !revealedEntries.value.length) {
    api.revealAllGridEntries(fresh.currentGridId).then(async list => {
      await preloadImages(list.map(tileImage))
      revealedEntries.value = list
    }).catch(() => {})
  }
  if (fresh.finished) {
    stopPolling()
    const scores = fresh.players.map(p => [p.name, p.totalScore, p.color])
    emit('gameOver', scores)
  }
}

const { stop: stopPolling } = useRoomChannel(`/topic/rooms/${props.roomCode}/state`, { poll, onMessage: applyState })

watch(searchTerm, triggerSearch)

async function submitGuess(athlete) {
  guessing.value = true
  searchTerm.value = ''
  searchResults.value = []
  const stillFresh = staleGuard.begin()
  try {
    const before = state.value.entries.filter(e => e.solved).length
    const fresh = await api.submitGridBattleGuess(props.roomCode, athlete.id)
    const after = fresh.entries.filter(e => e.solved).length
    if (after > before) {
      const newlySolved = fresh.entries.find(e => e.solved && !state.value.entries.find(old => old.id === e.id && old.solved))
      justSolvedId.value = newlySolved?.id || null
      setTimeout(() => { justSolvedId.value = null }, 800)
      showResultOverlay(true)
    } else {
      shakeGuessBox.value = true
      setTimeout(() => { shakeGuessBox.value = false }, 400)
      showResultOverlay(false)
    }
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke sende inn gjetningen.')
  } finally {
    guessing.value = false
  }
}

// Asks the server for 3 different grids than the ones on offer (picker-only,
// and only before one's been chosen). If nothing else is left it says so and the
// current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.rerollGridBattleChoices(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre grids - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

async function chooseGrid(g) {
  choosing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.chooseGridBattleGrid(props.roomCode, g.id)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke velge dette gridet.')
  } finally {
    choosing.value = false
  }
}

const showSkipConfirm = ref(false)
function confirmSkipTurn() {
  showSkipConfirm.value = false
  skipTurn()
}

async function skipTurn() {
  guessing.value = true
  searchTerm.value = ''
  searchResults.value = []
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.skipGridBattleTurn(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke hoppe over turen din.')
  } finally {
    guessing.value = false
  }
}

async function nextGrid() {
  advancing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.advanceGridBattleGrid(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke gå videre til neste grid.')
  } finally {
    advancing.value = false
  }
}

function leave() {
  stopPolling()
  emit('leave')
}
</script>
