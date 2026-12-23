<template>
  <div>
    <LoadingState v-if="loadingChoices" :message="$t('Laster gridvalg…')" full />

    <div v-else-if="roundChoices.length" class="tension-choice-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
        Grid {{ currentGridIndex + 1 }} / {{ totalGrids }}
      </div>
      <h2 style="margin:0 0 24px;"><strong style="color:var(--gold);">{{ pickerName }}</strong>{{ $t(', velg et grid') }}</h2>
      <div class="tension-choice-grid">
        <button v-for="g in roundChoices" :key="g.id" class="tension-choice-card" @click="chooseGrid(g)">
          <strong>{{ g.title }}</strong>
          <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">{{ sportLabel(g.sport) }} · {{ g.entryCount }} {{ $t('å finne') }}</div>
        </button>
      </div>
      <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="rerolling" @click="rerollChoices">
        {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre grids') }}
      </button>
    </div>

    <template v-else>
    <div class="grid-status-bar">
      <div class="grid-progress" style="text-align:center; width:100%;">Grid {{ currentGridIndex + 1 }} / {{ totalGrids }}: {{ gridState?.title }}</div>
      <div v-if="gridState" style="color:var(--text-dim); font-size:0.85rem; text-align:center; width:100%;">{{ gridState.theme }}</div>
      <div v-if="lastUpdatedLabel" style="color:var(--text-dim); font-size:0.75rem; text-align:center; width:100%;">{{ lastUpdatedLabel }}</div>
    </div>

    <LoadingState v-if="loading" :message="$t('Laster grid…')" full />

    <template v-else-if="gridState">
      <div class="mp-player-row">
        <div
          v-for="p in players"
          :key="p.name"
          class="mp-player-card"
          :class="{ 'active-turn': p.name === currentPlayerName && !gridComplete, eliminated: eliminatedPlayers.includes(p.name) }"
          :style="{ borderColor: p.color }"
        >
          <strong>{{ p.name }}</strong>
          <LivesHearts :max="gridState.maxStrikes" :used="livesUsed[p.name] || 0" style="margin-top:4px;" />
          <div style="font-size:0.8rem; color:var(--text-dim); margin-top:4px;">{{ $t('Totalt:') }} {{ scores[p.name] || 0 }}</div>
        </div>
      </div>

      <TurnTimer
        v-if="turnSeconds"
        :seconds="turnSeconds"
        :running="!gridComplete && !loading"
        :turn-key="turnKey"
        :label="currentPlayerName"
        @expire="onTurnTimeout"
      />
      <div v-if="!gridComplete" class="guess-box-wrap no-print">
        <p class="guess-box-turn-label">{{ $t('{0} sin tur', [currentPlayerName]) }}</p>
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

      <div v-if="gridComplete" class="modal-backdrop">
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
                <div v-if="gridState.revealMode === 'DESCRIPTION'" class="grid-tile-description">
                  {{ e.revealedDescription || '?' }}
                </div>
                <GameImage
                  v-else-if="tileImage(e)"
                  :src="tileImage(e)"
                  alt=""
                  class="grid-tile-logo"
            zoomable
                  :class="{ 'is-photo': !!e.athletePhotoUrl, 'is-fit': gridState.fitImages && !!e.athletePhotoUrl }"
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

          <button class="btn btn-primary" style="margin-top:12px; width:100%;" @click="nextGrid">
            {{ currentGridIndex + 1 < totalGrids ? $t('Neste grid') : $t('Fullfør spillet') }}
          </button>
        </div>
      </div>

      <div class="grid-tiles grid-board">
        <div
          v-for="e in gridState.entries"
          :key="e.id"
          class="grid-tile"
          :class="{ correct: e.guessedByUser, 'revealed-only': e.solved && !e.guessedByUser, 'just-solved': e.id === justSolvedId }"
        >
          <span v-if="e.guessedByUser" class="grid-tile-status correct">✓</span>
          <span v-else-if="e.solved" class="grid-tile-status wrong">✕</span>
          <div v-if="gridState.revealMode === 'DESCRIPTION'" class="grid-tile-description">
            {{ e.revealedDescription || '?' }}
          </div>
          <GameImage
            v-else-if="tileImage(e)"
            :src="tileImage(e)"
            alt=""
            class="grid-tile-logo"
            zoomable
            :class="{ 'is-photo': !!e.athletePhotoUrl, 'is-fit': gridState.fitImages && !!e.athletePhotoUrl }"
          />
          <div
            v-if="e.hintValue != null || e.hintLabel"
            class="grid-tile-hint"
            :style="{ background: e.hintColor || 'var(--gold)', color: readableTextColor(e.hintColor) }"
          >{{ e.hintValue != null ? formatHint(e.hintLabel, e.hintValue) : e.hintLabel }}</div>
          <div class="grid-tile-name">{{ e.solved ? e.athleteName : '?' }}</div>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <p>{{ $t('Kunne ikke laste dette gridet.§MultiplayerGridGameT') }}</p>
      <button class="btn btn-primary" @click="proceedToCurrentRound">{{ $t('Prøv igjen') }}</button>
    </div>
    </template>

    <div v-if="resultOverlay" class="grid-result-overlay" :class="resultOverlay.correct ? 'correct' : 'wrong'">
      <div class="grid-result-text">{{ resultOverlay.correct ? $t('Riktig§MultiplayerGridGameM') : $t('Feil§MultiplayerGridGameM') }}</div>
    </div>
  </div>
</template>

<script setup>
import ScoreSquares from './ScoreSquares.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import api from '../services/api'
import { useDebouncedSearch } from '../composables/useDebouncedSearch'
import toast from '../services/toast'
import passAndPlayState from '../services/passAndPlayState'
import { readableTextColor, formatHint, sportLabel, formatLastUpdated } from '../constants'
import { preloadImage, preloadImages } from '../services/imagePreload'
import ConfirmModal from './ConfirmModal.vue'
import LivesHearts from './LivesHearts.vue'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import TurnTimer from './TurnTimer.vue'

const props = defineProps({
  mode: { type: String, default: 'manual' }, // 'manual' | 'random'
  grids: { type: Array, default: () => [] }, // [{ id, title, ... }] - fixed list, mode === 'manual' only
  numGrids: { type: Number, default: 0 }, // total rounds - mode === 'random' only
  players: { type: Array, required: true }, // [{ name, color }]
  turnSeconds: { type: Number, default: 0 } // per-turn timer, 0 = off
})
const emit = defineEmits(['gameOver'])

const totalGrids = computed(() => props.mode === 'random' ? props.numGrids : props.grids.length)
// This round's starting player rotates by seat, same convention as Tension's
// rotatedPlayers[0] - and since they're also the one who picks in "random"
// mode, this doubles as the picker's name before a grid is even chosen.
const pickerName = computed(() => props.players[currentGridIndex.value % props.players.length]?.name)
const currentGridId = computed(() => props.mode === 'manual'
  ? props.grids[currentGridIndex.value]?.id
  : chosenGrids.value[currentGridIndex.value]?.id)

const currentGridIndex = ref(0)
const chosenGrids = ref([]) // grids actually picked so far ('random' mode only), index-aligned with currentGridIndex
const roundChoices = ref([]) // this round's 3 candidate grids, before a pick is made ('random' mode only)
const loadingChoices = ref(false)
const gridState = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(gridState.value?.updatedAt))
const loading = ref(true)
const revealedEntryIds = ref([])
const livesUsed = ref({})
const eliminatedPlayers = ref([])
const currentPlayerIdx = ref(0)
const scores = ref(Object.fromEntries(props.players.map(p => [p.name, 0])))
const scoresAtGridStart = ref(Object.fromEntries(props.players.map(p => [p.name, 0])))

const leaderboardForGrid = computed(() => {
  return [...props.players]
    .map(p => ({
      name: p.name,
      total: scores.value[p.name] || 0,
      roundDelta: (scores.value[p.name] || 0) - (scoresAtGridStart.value[p.name] || 0)
    }))
    .sort((a, b) => b.total - a.total)
})
// The board at the buzzer for the results modal - every entry with its real
// answer (revealRemaining() has merged the unfound ones in by this point),
// flagged by whether a player actually guessed it.
const recapTiles = computed(() => {
  if (!gridState.value) return []
  return gridState.value.entries.map(e => ({ ...e, wasSolved: !!e.guessedByUser }))
})
const recapSolvedCount = computed(() => recapTiles.value.filter(e => e.wasSolved).length)
const gridComplete = ref(false)
const searchTerm = ref('')
const { results: searchResults, search: triggerSearch } = useDebouncedSearch(
  term => api.searchGridCandidates(currentGridId.value, term),
  { delay: 200, minLength: 1, postFilter: (term, results) => term.length < 3 ? results.filter(a => a.name.toLowerCase() === term.toLowerCase()) : results }
)
const guessing = ref(false)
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

const currentPlayerName = computed(() => props.players[currentPlayerIdx.value]?.name)

function tileImage(entry) {
  if (entry.athletePhotoUrl) return entry.athletePhotoUrl
  return entry.logoUrl
}

async function loadGrid(gridId) {
  loading.value = true
  revealedEntryIds.value = []
  eliminatedPlayers.value = []
  gridComplete.value = false
  scoresAtGridStart.value = { ...scores.value }
  currentPlayerIdx.value = currentGridIndex.value % props.players.length // rotate who starts, like Tension
  try {
    gridState.value = await api.getMultiplayerGridStart(gridId)
    livesUsed.value = Object.fromEntries(props.players.map(p => [p.name, 0]))
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste dette gridet - prøv igjen.'), 'error')
  } finally {
    loading.value = false
  }
}

async function loadRoundChoices() {
  loadingChoices.value = true
  try {
    roundChoices.value = await api.fetchGridBattleRoundChoices(3, chosenGrids.value.map(g => g.id))
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste neste runde - prøv igjen.'), 'error')
  } finally {
    loadingChoices.value = false
  }
}

// Swaps the 3 offered grids for 3 others - the ones on screen are excluded so
// they can't come straight back. If nothing else is left, the current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  try {
    const exclude = [...chosenGrids.value.map(g => g.id), ...roundChoices.value.map(g => g.id)]
    const fresh = await api.fetchGridBattleRoundChoices(3, exclude)
    if (fresh.length) {
      roundChoices.value = fresh
    } else {
      toast.show(_t('Ingen andre grids igjen å vise.'), 'error')
    }
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre grids - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

function chooseGrid(g) {
  chosenGrids.value = [...chosenGrids.value, g]
  roundChoices.value = []
  loadGrid(g.id)
}

// Manual mode already knows every grid up front. Random mode picks one round
// at a time - resume straight into an already-chosen round (e.g. after a
// refresh) rather than re-offering a choice, since a choice already made is a
// commitment, not something to redo; otherwise offer this round's 3 choices.
function proceedToCurrentRound() {
  if (props.mode === 'manual') {
    return loadGrid(props.grids[currentGridIndex.value].id)
  } else if (chosenGrids.value.length > currentGridIndex.value) {
    return loadGrid(chosenGrids.value[currentGridIndex.value].id)
  } else {
    return loadRoundChoices()
  }
}

watch(searchTerm, triggerSearch)

async function submitGuess(athlete) {
  guessing.value = true
  searchTerm.value = ''
  searchResults.value = []
  const player = currentPlayerName.value
  try {
    const result = await api.submitMultiplayerGridGuess(
      currentGridId.value, athlete.id, revealedEntryIds.value
    )
    if (result.correct) {
      revealedEntryIds.value.push(result.entry.id)
      scores.value[player] = (scores.value[player] || 0) + 1
      showResultOverlay(true)
      // Loads the tile's photo/logo before it ever appears in the DOM, so the
      // reveal itself never shows a blank/loading image mid-round.
      await preloadImage(tileImage(result.entry))
      const idx = gridState.value.entries.findIndex(e => e.id === result.entry.id)
      if (idx !== -1) gridState.value.entries[idx] = result.entry
      justSolvedId.value = result.entry.id
      setTimeout(() => { justSolvedId.value = null }, 800)
      if (result.allSolved) {
        gridComplete.value = true
        return
      }
    } else {
      livesUsed.value[player] = (livesUsed.value[player] || 0) + 1
      shakeGuessBox.value = true
      setTimeout(() => { shakeGuessBox.value = false }, 400)
      showResultOverlay(false)
      if (livesUsed.value[player] >= gridState.value.maxStrikes) {
        eliminatedPlayers.value.push(player)
      }
      if (eliminatedPlayers.value.length >= props.players.length) {
        gridComplete.value = true
        await revealRemaining()
        return
      }
    }
    advanceTurn()
  } finally {
    guessing.value = false
  }
}

// a new key after every guess or skip (right, wrong or timed out), so each turn gets its own countdown
const turnKey = computed(() => `${currentGridIndex.value}-${revealedEntryIds.value.length}-${Object.values(livesUsed.value).reduce((a, b) => a + b, 0)}-${currentPlayerIdx.value}`)

// Time's up = a miss: exactly like "skip turn" - the player loses a life and the turn moves on.
// A guess already on its way is left to land instead.
function onTurnTimeout() {
  if (gridComplete.value || guessing.value || !gridState.value) return
  showSkipConfirm.value = false
  skipTurn()
}

const showSkipConfirm = ref(false)
function confirmSkipTurn() {
  showSkipConfirm.value = false
  skipTurn()
}

function skipTurn() {
  const player = currentPlayerName.value
  searchTerm.value = ''
  searchResults.value = []
  // Same cost as a wrong guess - passing isn't a free way to stall for time
  // to think without the same strike a bad guess would cost.
  livesUsed.value[player] = (livesUsed.value[player] || 0) + 1
  shakeGuessBox.value = true
  setTimeout(() => { shakeGuessBox.value = false }, 400)
  if (livesUsed.value[player] >= gridState.value.maxStrikes) {
    eliminatedPlayers.value.push(player)
  }
  if (eliminatedPlayers.value.length >= props.players.length) {
    gridComplete.value = true
    revealRemaining()
    return
  }
  advanceTurn()
}

function advanceTurn() {
  const n = props.players.length
  for (let step = 1; step <= n; step++) {
    const candidateIdx = (currentPlayerIdx.value + step) % n
    if (!eliminatedPlayers.value.includes(props.players[candidateIdx].name)) {
      currentPlayerIdx.value = candidateIdx
      return
    }
  }
}

async function revealRemaining() {
  try {
    const revealed = await api.revealAllGridEntries(currentGridId.value)
    await preloadImages(revealed.map(tileImage))
    gridState.value.entries = gridState.value.entries.map(e => {
      if (e.solved) return e // already correctly guessed - keep as-is
      const match = revealed.find(r => r.id === e.id)
      return match || e
    })
  } catch (e) {
    // if this fails, tiles just stay hidden - not worth blocking the game-over flow over
  }
}

function nextGrid() {
  if (currentGridIndex.value + 1 < totalGrids.value) {
    currentGridIndex.value += 1
  } else {
    emit('gameOver', props.players.map(p => [p.name, scores.value[p.name] || 0]))
  }
}

function progressIdentity() {
  return {
    mode: props.mode,
    gridIds: props.mode === 'manual' ? props.grids.map(g => g.id) : null,
    numGrids: props.mode === 'random' ? props.numGrids : null,
    playerNames: props.players.map(p => p.name)
  }
}

function identityMatches(saved) {
  const current = progressIdentity()
  return saved.mode === current.mode
      && JSON.stringify(saved.gridIds) === JSON.stringify(current.gridIds)
      && saved.numGrids === current.numGrids
      && JSON.stringify(saved.playerNames) === JSON.stringify(current.playerNames)
}

function saveProgress() {
  passAndPlayState.save('grid-battle-progress', {
    ...progressIdentity(),
    currentGridIndex: currentGridIndex.value,
    revealedEntryIds: revealedEntryIds.value,
    livesUsed: livesUsed.value,
    eliminatedPlayers: eliminatedPlayers.value,
    currentPlayerIdx: currentPlayerIdx.value,
    scores: scores.value,
    gridComplete: gridComplete.value,
    // The entries array already safely mixes solved (full name/photo, from the
    // server's guess response) and unsolved (hint only, name withheld) tiles -
    // exactly what this browser legitimately saw. Saving it directly means
    // restoring a solved tile never needs to reconstruct its revealed data
    // from scratch, which isn't otherwise derivable from just its ID.
    entries: gridState.value?.entries,
    // 'random' mode only - the grids actually picked so far, so a resume
    // doesn't have to re-offer (and potentially re-roll) a choice already made.
    chosenGrids: chosenGrids.value
  })
}

async function initGame() {
  const saved = passAndPlayState.load('grid-battle-progress')
  if (saved && identityMatches(saved)) {
    currentGridIndex.value = saved.currentGridIndex
    chosenGrids.value = saved.chosenGrids || []
    await proceedToCurrentRound()
    revealedEntryIds.value = saved.revealedEntryIds
    livesUsed.value = saved.livesUsed
    eliminatedPlayers.value = saved.eliminatedPlayers
    currentPlayerIdx.value = saved.currentPlayerIdx
    scores.value = saved.scores
    gridComplete.value = saved.gridComplete
    // proceedToCurrentRound() just fetched this same grid fresh (all-unsolved),
    // if it was already chosen - replace its entries with the saved mix of
    // solved/unsolved tiles instead. Preloaded first so resuming mid-grid
    // doesn't flash every already-solved tile's photo at once.
    if (gridState.value && saved.entries) {
      await preloadImages(saved.entries.map(tileImage))
      gridState.value.entries = saved.entries
    }
  } else {
    await proceedToCurrentRound()
  }
}

watch([revealedEntryIds, livesUsed, eliminatedPlayers, currentPlayerIdx, scores, gridComplete, currentGridIndex, chosenGrids], saveProgress, { deep: true })
// Make sure the buzzer board is fully revealed for the results modal - covers
// the restore-into-a-finished-grid path, where revealRemaining() never ran.
watch(gridComplete, (val) => {
  if (val && gridState.value?.entries.some(e => !e.solved)) {
    revealRemaining()
  }
})

onMounted(initGame)
watch(currentGridIndex, proceedToCurrentRound)
</script>
