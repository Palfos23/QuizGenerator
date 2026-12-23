<template>
  <div>
    <div class="grid-status-bar">
      <div class="grid-progress" style="text-align:center; width:100%;">
        {{ $t('Brett§OnlineStartingXiBattleGameT') }} {{ (state?.currentLineupIndex ?? 0) + 1 }} / {{ state?.totalLineups ?? '?' }}: {{ state?.lineupTitle }}
      </div>
      <div v-if="lastUpdatedLabel" style="color:var(--text-dim); font-size:0.75rem; text-align:center; width:100%;">{{ lastUpdatedLabel }}</div>
    </div>

    <div v-if="state && (state.teamName || state.opponentName)" class="pitch-scoreline">
      <div class="pitch-scoreline-team">
        <GameImage v-if="state.teamCrestUrl" :src="state.teamCrestUrl" alt="" class="pitch-scoreline-crest" />
        <span>{{ state.teamName }}</span>
      </div>
      <!-- no opponent (e.g. a season's most-used XI): just the team -->
      <template v-if="state.opponentName">
        <div v-if="state.scoreFor != null && state.scoreAgainst != null" class="pitch-scoreline-score">
          <span>{{ state.scoreFor }}</span><span class="dash">-</span><span>{{ state.scoreAgainst }}</span>
        </div>
        <div v-else class="pitch-scoreline-vs">{{ $t('mot') }}</div>
        <div class="pitch-scoreline-team away">
          <GameImage v-if="state.opponentCrestUrl" :src="state.opponentCrestUrl" alt="" class="pitch-scoreline-crest" />
          <span>{{ state.opponentName }}</span>
        </div>
      </template>
    </div>

    <LoadingState v-if="loading" full :message="$t('Laster laguttaket…')" />
    <div v-if="error" class="banner error">{{ error }}</div>

    <template v-if="state && !state.finished">
      <div v-if="state.awaitingLineupChoice" class="tension-choice-overlay">
        <template v-if="isPicker">
          <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
            {{ $t('Brett§OnlineStartingXiBattleGameT') }} {{ state.currentLineupIndex + 1 }} / {{ state.totalLineups }}
          </div>
          <h2 style="margin:0 0 24px;">{{ $t('Velg et brett') }}</h2>
          <div class="tension-choice-grid">
            <button
              v-for="l in state.lineupChoices"
              :key="l.id"
              class="tension-choice-card"
              :disabled="choosing"
              @click="chooseLineup(l)"
            >
              <strong>{{ l.title }}</strong>
              <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">{{ l.teamName }}<template v-if="l.opponentName"> {{ $t('mot') }} {{ l.opponentName }}</template> · {{ l.formation }}</div>
            </button>
          </div>
          <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="choosing || rerolling" @click="rerollChoices">
            {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre brett') }}
          </button>
        </template>
        <div v-else class="banner" style="text-align:center; background:rgb(var(--fg-rgb) / 0.07);">
          {{ $t('Venter på') }} <strong style="color:var(--gold);">{{ pickerName }}</strong> {{ $t('å velge et brett…') }}
        </div>
      </div>

      <template v-else>
      <div class="mp-player-row">
        <div
          v-for="p in state.players"
          :key="p.participantId"
          class="mp-player-card"
          :class="{ 'active-turn': p.participantId === state.currentTurnParticipantId && !state.lineupComplete, eliminated: p.eliminatedThisLineup, disconnected: p.connected === false && p.participantId !== props.yourParticipantId }"
          :style="{ borderColor: p.color }"
        >
          <strong>{{ p.name }}</strong>
          <span v-if="p.connected === false && p.participantId !== props.yourParticipantId" class="tag offline" style="display:block; margin-top:4px;">{{ $t('Frakoblet§OnlineStartingXiBattleGameT') }}</span>
          <LivesHearts :max="state.maxStrikes" :used="p.livesUsed" style="margin-top:4px;" />
          <div style="font-size:0.8rem; color:var(--text-dim); margin-top:4px;">{{ $t('Totalt:') }} {{ p.totalScore }}</div>
        </div>
      </div>

      <TurnTimer
        v-if="state.turnTimer && !state.lineupComplete"
        :seconds="state.turnTimer.secondsPerTurn"
        :deadline="state.turnTimer.deadline"
        :server-now="state.turnTimer.serverNow"
        :label="isYourTurn ? $t('Din tur') : currentTurnName"
        @expire="onTurnExpire"
      />
      <div v-if="!state.lineupComplete && isYourTurn" class="guess-box-wrap no-print">
        <p class="guess-box-turn-label">{{ $t('Din tur') }}</p>
        <div class="guess-box" :class="{ shake: shakeGuessBox }">
          <div class="guess-box-row">
            <input
              type="text"
              v-model="searchTerm"
              :placeholder="$t('Søk etter en spiller…')"
              :aria-label="$t('Søk etter en spiller')"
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
            <button v-for="a in searchResults" :key="a.id" class="guess-result-row" :disabled="guessing" @click="submitGuess(a)">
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

      <div v-if="!state.lineupComplete && !isYourTurn" class="banner" style="text-align:center; background:rgb(var(--fg-rgb) / 0.07);">
        {{ $t('Venter på {0} sin tur…', [currentTurnName]) }}
      </div>

      <div v-if="state.lineupComplete" class="modal-backdrop">
        <div class="completion-popup">
          <h2 style="margin-top:0;">{{ $t('Brettet er ferdig!') }}</h2>
          <ScoreSquares :rows="leaderboardForLineup.map(p => ({ key: p.name, name: p.name, value: p.total, delta: p.roundDelta, color: p.color }))" />

          <template v-if="recapSlots.length && recapFoundCount < recapSlots.length">
            <div class="grid-recap-label">
              {{ recapFoundCount }} / {{ recapSlots.length }} {{ $t('funnet —') }} <span style="color:var(--coral);">{{ $t('røde') }}</span> {{ $t('drakter ble ikke gjettet') }}
            </div>
            <PitchRecap
              :rows="recapRows"
              :kit-color="state.kitColor || DEFAULT_KIT_COLOR"
              :goalkeeper-kit-color="state.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR"
            />
          </template>

          <button v-if="isHost" class="btn btn-primary" style="margin-top:12px; width:100%;" :disabled="advancing" @click="nextLineup">
            {{ advancing ? $t('Laster…') : (state.currentLineupIndex + 1 < state.totalLineups ? $t('Neste brett') : $t('Fullfør spillet')) }}
          </button>
          <div v-else style="margin-top:8px; color:var(--text-dim);">{{ $t('Venter på at verten skal fortsette…') }}</div>
        </div>
      </div>

      <div class="pitch">
        <PitchMarkings />
        <div v-for="(row, ri) in rows" :key="ri" class="pitch-row" :class="`pitch-row--${row.kind}`">
          <div v-for="slot in row.items" :key="slot.id ?? slot.slotIndex" class="pitch-slot">
            <div class="pitch-shirt" :class="{ solved: slot.solved, goalkeeper: slot.slotIndex === 0 }" :style="shirtStyle(slot)">
              <template v-if="!slot.solved">
                <span class="pitch-shirt-sleeve left"></span>
                <span class="pitch-shirt-sleeve right"></span>
                <span class="pitch-shirt-collar"></span>
              </template>
              <GameImage v-if="slot.solved && slot.athletePhotoUrl" :src="slot.athletePhotoUrl" alt="" class="pitch-slot-photo" />
              <template v-else>{{ slot.shirtNumber }}</template>
              <span v-if="slot.captain" class="pitch-shirt-captain">C</span>
            </div>
            <div class="pitch-slot-name">
              {{ slot.solved ? slot.athleteName : '?' }}
              <template v-if="slot.solved && slot.solvedByName"> <span style="color:var(--text-dim);">({{ slot.solvedByName }})</span></template>
            </div>
          </div>
        </div>
      </div>
      </template>
    </template>

    <div style="display:flex; align-items:center; gap:12px; margin-top:20px; flex-wrap:wrap;">
      <button class="btn btn-secondary btn-sm no-print" @click="leave">{{ $t('← Forlat spillet') }}</button>
      <span class="tag no-print" style="background:rgb(var(--fg-rgb) / 0.06); color:var(--text-dim);">{{ $t('Rom:') }} {{ roomCode }}</span>
    </div>

    <div v-if="resultOverlay" class="grid-result-overlay" :class="resultOverlay.correct ? 'correct' : 'wrong'">
      <div class="grid-result-text">{{ resultOverlay.correct ? $t('Riktig§OnlineStartingXiBattleGameM') : $t('Feil§OnlineStartingXiBattleGameM') }}</div>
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
import { displayRowsFor } from '../services/formations'
import { readableTextColor, formatLastUpdated } from '../constants'
import TurnTimer from './TurnTimer.vue'
import { onlineTimerExpiry } from '../composables/useTurnTimer'
import { preloadImages } from '../services/imagePreload'
import PitchMarkings from './PitchMarkings.vue'
import PitchRecap from './PitchRecap.vue'
import ConfirmModal from './ConfirmModal.vue'
import LivesHearts from './LivesHearts.vue'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import { useRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import { useTurnTitleAlert } from '../composables/useTurnTitleAlert'

const DEFAULT_KIT_COLOR = '#d92332'
const DEFAULT_GK_KIT_COLOR = '#f2c230'

const props = defineProps({
  roomCode: { type: String, required: true },
  yourParticipantId: { type: [Number, String], required: true },
  isHost: { type: Boolean, default: false }
})
const emit = defineEmits(['gameOver', 'leave'])

const state = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(state.value?.lineupUpdatedAt))
const scoresAtLineupStart = ref({})
let lastLineupIndexSeen = null
const loading = ref(true)
const error = ref('')
const searchTerm = ref('')
const { results: searchResults, search: triggerSearch } = useDebouncedSearch(
  term => api.searchLineupCandidates(state.value.currentLineupId, term),
  { delay: 250, minLength: 1, postFilter: (term, results) => term.length < 3 ? results.filter(a => a.name.toLowerCase() === term.toLowerCase()) : results }
)
const guessing = ref(false)
const advancing = ref(false)
const shakeGuessBox = ref(false)

const resultOverlay = ref(null)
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
const rows = computed(() => state.value ? displayRowsFor(state.value.formation, state.value.slots) : [])
function shirtStyle(slot) {
  const color = slot.slotIndex === 0
    ? (state.value?.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR)
    : (state.value?.kitColor || DEFAULT_KIT_COLOR)
  return { '--kit-color': color, '--kit-text': readableTextColor(color) }
}
const leaderboardForLineup = computed(() => {
  if (!state.value) return []
  return [...state.value.players]
    .map(p => ({ name: p.name, total: p.totalScore, roundDelta: p.totalScore - (scoresAtLineupStart.value[p.name] || 0) }))
    .sort((a, b) => b.total - a.total)
})
// Full slot data (name + photo) for every slot, fetched once the board completes
// so the results modal can show the pitch recap - which shirts were found and
// which went unguessed.
const revealedSlots = ref({}) // slot id -> fully-revealed LineupSlotDto

// The pitch as it stood at the buzzer: every slot revealed, flagged by whether a
// player guessed it (state.slots[].solved is only ever set by a correct guess).
const recapRows = computed(() => {
  if (!state.value || !Object.keys(revealedSlots.value).length) return []
  const merged = state.value.slots.map(s => ({
    ...s,
    ...(revealedSlots.value[s.id] || {}),
    wasFound: s.solved
  }))
  return displayRowsFor(state.value.formation, merged)
})
const recapSlots = computed(() => recapRows.value.flatMap(r => r.items))
const recapFoundCount = computed(() => recapSlots.value.filter(s => s.wasFound).length)

const staleGuard = createStaleGuard()

// The server owns the turn's deadline; when it runs out here, fetch the state - that's what makes the
// server count the turn as a miss (a life lost, like skipping) and tell the rest of the room.
const onTurnExpire = onlineTimerExpiry(() => state.value?.turnTimer?.deadline, () => poll())

async function poll() {
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.getLineupBattleState(props.roomCode)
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
  // happened. Nothing below mutates until we know we're still current.
  const isLatest = staleGuard.claim()
  // Preloads every solved slot's photo plus both crests before applying -
  // covers a slot another player just solved arriving via poll/socket, the
  // same "load before reveal" treatment the pass-and-play version gets.
  // Already-cached URLs (crests, unchanged slots) resolve immediately.
  await preloadImages([
    fresh.teamCrestUrl, fresh.opponentCrestUrl,
    ...(fresh.slots || []).filter(s => s.solved).map(s => s.athletePhotoUrl)
  ])
  if (!isLatest()) return
  error.value = ''
  if (fresh.currentLineupIndex !== lastLineupIndexSeen) {
    scoresAtLineupStart.value = Object.fromEntries((fresh.players || []).map(p => [p.name, p.totalScore]))
    lastLineupIndexSeen = fresh.currentLineupIndex
    revealedSlots.value = {}
  }
  state.value = fresh
  if (fresh.lineupComplete && !Object.keys(revealedSlots.value).length) {
    api.revealAllLineupSlots(fresh.currentLineupId)
      .then(async all => {
        await preloadImages(all.map(s => s.athletePhotoUrl))
        revealedSlots.value = Object.fromEntries(all.map(s => [s.id, s]))
      })
      .catch(() => {})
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
    const before = state.value.slots.filter(s => s.solved).length
    const fresh = await api.submitLineupBattleGuess(props.roomCode, athlete.id)
    const after = fresh.slots.filter(s => s.solved).length
    if (after > before) {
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

// Asks the server for 3 different boards than the ones on offer (picker-only,
// and only before one's been chosen). If nothing else is left it says so and the
// current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.rerollLineupBattleChoices(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre brett - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

async function chooseLineup(l) {
  choosing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.chooseLineupBattleLineup(props.roomCode, l.id)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke velge dette brettet.')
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
    const fresh = await api.skipLineupBattleTurn(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke hoppe over turen din.')
  } finally {
    guessing.value = false
  }
}

async function nextLineup() {
  advancing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.advanceLineupBattleLineup(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke gå videre til neste brett.')
  } finally {
    advancing.value = false
  }
}

function leave() {
  stopPolling()
  emit('leave')
}
</script>
