<template>
  <div>
    <LoadingState v-if="loadingChoices" :message="$t('Laster brettvalg…')" full />

    <div v-else-if="roundChoices.length" class="tension-choice-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
        {{ $t('Brett§MultiplayerLineupGameT') }} {{ currentLineupIndex + 1 }} / {{ totalLineups }}
      </div>
      <h2 style="margin:0 0 24px;"><strong style="color:var(--gold);">{{ pickerName }}</strong>{{ $t(', velg et brett') }}</h2>
      <div class="tension-choice-grid">
        <button v-for="l in roundChoices" :key="l.id" class="tension-choice-card" @click="chooseLineup(l)">
          <strong>{{ l.title }}</strong>
          <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">{{ l.teamName }}<template v-if="l.opponentName"> {{ $t('mot') }} {{ l.opponentName }}</template> · {{ l.formation }}</div>
        </button>
      </div>
      <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="rerolling" @click="rerollChoices">
        {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre brett') }}
      </button>
    </div>

    <template v-else>
    <div class="grid-status-bar">
      <div class="grid-progress" style="text-align:center; width:100%;">
        {{ $t('Brett§MultiplayerLineupGameT') }} {{ currentLineupIndex + 1 }} / {{ totalLineups }}: {{ lineupState?.title }}
      </div>
      <div v-if="lastUpdatedLabel" style="color:var(--text-dim); font-size:0.75rem; text-align:center; width:100%;">{{ lastUpdatedLabel }}</div>
    </div>

    <div v-if="lineupState && (lineupState.teamName || lineupState.opponentName)" class="pitch-scoreline">
      <div class="pitch-scoreline-team">
        <GameImage v-if="lineupState.teamCrestUrl" :src="lineupState.teamCrestUrl" alt="" class="pitch-scoreline-crest" />
        <span>{{ lineupState.teamName }}</span>
      </div>
      <!-- no opponent (e.g. a season's most-used XI): just the team -->
      <template v-if="lineupState.opponentName">
        <div v-if="lineupState.scoreFor != null && lineupState.scoreAgainst != null" class="pitch-scoreline-score">
          <span>{{ lineupState.scoreFor }}</span><span class="dash">-</span><span>{{ lineupState.scoreAgainst }}</span>
        </div>
        <div v-else class="pitch-scoreline-vs">{{ $t('mot') }}</div>
        <div class="pitch-scoreline-team away">
          <GameImage v-if="lineupState.opponentCrestUrl" :src="lineupState.opponentCrestUrl" alt="" class="pitch-scoreline-crest" />
          <span>{{ lineupState.opponentName }}</span>
        </div>
      </template>
    </div>

    <LoadingState v-if="loading" :message="$t('Laster brett…')" full />

    <template v-else-if="lineupState">
      <div class="mp-player-row">
        <div
          v-for="p in players"
          :key="p.name"
          class="mp-player-card"
          :class="{ 'active-turn': p.name === currentPlayerName && !lineupComplete, eliminated: eliminatedPlayers.includes(p.name) }"
          :style="{ borderColor: p.color }"
        >
          <strong>{{ p.name }}</strong>
          <LivesHearts :max="lineupState.maxStrikes" :used="livesUsed[p.name] || 0" style="margin-top:4px;" />
          <div style="font-size:0.8rem; color:var(--text-dim); margin-top:4px;">{{ $t('Totalt:') }} {{ scores[p.name] || 0 }}</div>
        </div>
      </div>

      <TurnTimer
        v-if="turnSeconds"
        :seconds="turnSeconds"
        :running="!lineupComplete && !loading && !!lineupState"
        :turn-key="turnKey"
        :label="currentPlayerName"
        @expire="onTurnTimeout"
      />
      <div v-if="!lineupComplete" class="guess-box-wrap no-print">
        <p class="guess-box-turn-label">{{ $t('{0} sin tur', [currentPlayerName]) }}</p>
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

      <div v-if="lineupComplete" class="modal-backdrop">
        <div class="completion-popup">
          <h2 style="margin-top:0;">{{ $t('Brettet er ferdig!') }}</h2>
          <ScoreSquares :rows="leaderboardForLineup.map(p => ({ key: p.name, name: p.name, value: p.total, delta: p.roundDelta, color: p.color }))" />

          <template v-if="recapSlots.length && recapFoundCount < recapSlots.length">
            <div class="grid-recap-label">
              {{ recapFoundCount }} / {{ recapSlots.length }} {{ $t('funnet —') }} <span style="color:var(--coral);">{{ $t('røde') }}</span> {{ $t('drakter ble ikke gjettet') }}
            </div>
            <PitchRecap
              :rows="recapRows"
              :kit-color="lineupState.kitColor || DEFAULT_KIT_COLOR"
              :goalkeeper-kit-color="lineupState.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR"
            />
          </template>

          <button class="btn btn-primary" style="margin-top:12px; width:100%;" @click="nextLineup">
            {{ currentLineupIndex + 1 < totalLineups ? $t('Neste brett') : $t('Fullfør spillet') }}
          </button>
        </div>
      </div>

      <div class="pitch">
        <PitchMarkings />
        <div v-for="(row, ri) in rows" :key="ri" class="pitch-row" :class="`pitch-row--${row.kind}`">
          <div v-for="slot in row.items" :key="slot.id ?? slot.slotIndex" class="pitch-slot">
            <div
              class="pitch-shirt"
              :class="{ solved: slot.guessedByUser, 'revealed-only': slot.solved && !slot.guessedByUser, goalkeeper: slot.slotIndex === 0 }"
              :style="shirtStyle(slot)"
            >
              <template v-if="!slot.solved">
                <span class="pitch-shirt-sleeve left"></span>
                <span class="pitch-shirt-sleeve right"></span>
                <span class="pitch-shirt-collar"></span>
              </template>
              <GameImage v-if="slot.solved && slot.athletePhotoUrl" :src="slot.athletePhotoUrl" alt="" class="pitch-slot-photo" />
              <template v-else>{{ slot.shirtNumber }}</template>
              <span v-if="slot.captain" class="pitch-shirt-captain">C</span>
            </div>
            <div class="pitch-slot-name">{{ slot.solved ? slot.athleteName : '?' }}</div>
          </div>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <p>{{ $t('Kunne ikke laste dette brettet.§MultiplayerLineupGameT') }}</p>
      <button class="btn btn-primary" @click="proceedToCurrentRound">{{ $t('Prøv igjen') }}</button>
    </div>
    </template>

    <div v-if="resultOverlay" class="grid-result-overlay" :class="resultOverlay.correct ? 'correct' : 'wrong'">
      <div class="grid-result-text">{{ resultOverlay.correct ? $t('Riktig§MultiplayerLineupGameM') : $t('Feil§MultiplayerLineupGameM') }}</div>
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
import { displayRowsFor } from '../services/formations'
import { readableTextColor, formatLastUpdated } from '../constants'
import { preloadImage, preloadImages } from '../services/imagePreload'
import PitchMarkings from './PitchMarkings.vue'
import PitchRecap from './PitchRecap.vue'
import ConfirmModal from './ConfirmModal.vue'
import LivesHearts from './LivesHearts.vue'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import TurnTimer from './TurnTimer.vue'

const DEFAULT_KIT_COLOR = '#d92332'
const DEFAULT_GK_KIT_COLOR = '#f2c230'

const props = defineProps({
  mode: { type: String, default: 'manual' }, // 'manual' | 'random'
  lineups: { type: Array, default: () => [] }, // [{ id, title, ... }] - fixed list, mode === 'manual' only
  numLineups: { type: Number, default: 0 }, // total rounds - mode === 'random' only
  players: { type: Array, required: true }, // [{ name, color }]
  turnSeconds: { type: Number, default: 0 } // per-turn timer, 0 = off
})
const emit = defineEmits(['gameOver'])

const totalLineups = computed(() => props.mode === 'random' ? props.numLineups : props.lineups.length)
// This round's starting player rotates by seat, same convention as Tension's
// rotatedPlayers[0] - and since they're also the one who picks in "random"
// mode, this doubles as the picker's name before a board is even chosen.
const pickerName = computed(() => props.players[currentLineupIndex.value % props.players.length]?.name)
const currentLineupId = computed(() => props.mode === 'manual'
  ? props.lineups[currentLineupIndex.value]?.id
  : chosenLineups.value[currentLineupIndex.value]?.id)

const currentLineupIndex = ref(0)
const chosenLineups = ref([]) // boards actually picked so far ('random' mode only), index-aligned with currentLineupIndex
const roundChoices = ref([]) // this round's 3 candidate boards, before a pick is made ('random' mode only)
const loadingChoices = ref(false)
const lineupState = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(lineupState.value?.updatedAt))
const loading = ref(true)
const guessedSlotIds = ref([])
const solvedById = ref({}) // slot id -> solved LineupSlotDto from the server
const revealedSlots = ref({}) // slot id -> fully-revealed LineupSlotDto (name + photo), once the board's given up on (everyone eliminated)
const livesUsed = ref({})
const eliminatedPlayers = ref([])
const currentPlayerIdx = ref(0)
const scores = ref(Object.fromEntries(props.players.map(p => [p.name, 0])))
const scoresAtLineupStart = ref(Object.fromEntries(props.players.map(p => [p.name, 0])))
const lineupComplete = ref(false)
const searchTerm = ref('')
const { results: searchResults, search: triggerSearch } = useDebouncedSearch(
  term => api.searchLineupCandidates(currentLineupId.value, term),
  { delay: 200, minLength: 1, postFilter: (term, results) => term.length < 3 ? results.filter(a => a.name.toLowerCase() === term.toLowerCase()) : results }
)
const guessing = ref(false)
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

const leaderboardForLineup = computed(() => {
  return [...props.players]
    .map(p => ({
      name: p.name,
      total: scores.value[p.name] || 0,
      roundDelta: (scores.value[p.name] || 0) - (scoresAtLineupStart.value[p.name] || 0)
    }))
    .sort((a, b) => b.total - a.total)
})
const rows = computed(() => {
  if (!lineupState.value) return []
  const merged = lineupState.value.slots.map(s => {
    if (solvedById.value[s.id]) return solvedById.value[s.id]
    if (revealedSlots.value[s.id]) return { ...s, ...revealedSlots.value[s.id], solved: true }
    return s
  })
  return displayRowsFor(lineupState.value.formation, merged)
})

// Board recap for the results modal: every slot revealed, flagged by whether a
// player actually guessed it. Only shown once revealRemaining() has run - i.e.
// the board ended with the XI incomplete.
const recapRows = computed(() => {
  if (!lineupState.value || !Object.keys(revealedSlots.value).length) return []
  const merged = lineupState.value.slots.map(s => ({
    ...s,
    ...(revealedSlots.value[s.id] || {}),
    wasFound: guessedSlotIds.value.includes(s.id)
  }))
  return displayRowsFor(lineupState.value.formation, merged)
})
const recapSlots = computed(() => recapRows.value.flatMap(r => r.items))
const recapFoundCount = computed(() => recapSlots.value.filter(s => s.wasFound).length)

function shirtStyle(slot) {
  const color = slot.slotIndex === 0
    ? (lineupState.value?.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR)
    : (lineupState.value?.kitColor || DEFAULT_KIT_COLOR)
  return { '--kit-color': color, '--kit-text': readableTextColor(color) }
}

async function loadLineup(lineupId) {
  loading.value = true
  guessedSlotIds.value = []
  solvedById.value = {}
  revealedSlots.value = {}
  eliminatedPlayers.value = []
  lineupComplete.value = false
  scoresAtLineupStart.value = { ...scores.value }
  currentPlayerIdx.value = currentLineupIndex.value % props.players.length // rotate who starts, like Grid Battle
  try {
    const fresh = await api.getMultiplayerLineupStart(lineupId)
    // Crests persist across boards on an already-mounted <img> (via GameImage,
    // which re-fades on a src change) - preloading here means that swap never
    // shows blank in the meantime.
    await preloadImages([fresh.teamCrestUrl, fresh.opponentCrestUrl])
    lineupState.value = fresh
    livesUsed.value = Object.fromEntries(props.players.map(p => [p.name, 0]))
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste dette brettet - prøv igjen.'), 'error')
  } finally {
    loading.value = false
  }
}

async function loadRoundChoices() {
  loadingChoices.value = true
  try {
    roundChoices.value = await api.fetchLineupBattleRoundChoices(3, chosenLineups.value.map(l => l.id))
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste neste runde - prøv igjen.'), 'error')
  } finally {
    loadingChoices.value = false
  }
}

// Swaps the 3 offered boards for 3 others - the ones on screen are excluded so
// they can't come straight back. If nothing else is left, the current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  try {
    const exclude = [...chosenLineups.value.map(l => l.id), ...roundChoices.value.map(l => l.id)]
    const fresh = await api.fetchLineupBattleRoundChoices(3, exclude)
    if (fresh.length) {
      roundChoices.value = fresh
    } else {
      toast.show(_t('Ingen andre brett igjen å vise.'), 'error')
    }
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre brett - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

function chooseLineup(l) {
  chosenLineups.value = [...chosenLineups.value, l]
  roundChoices.value = []
  loadLineup(l.id)
}

// Manual mode already knows every board up front. Random mode picks one round
// at a time - resume straight into an already-chosen round rather than
// re-offering a choice, since a choice already made is a commitment; otherwise
// offer this round's 3 choices.
function proceedToCurrentRound() {
  if (props.mode === 'manual') {
    return loadLineup(props.lineups[currentLineupIndex.value].id)
  } else if (chosenLineups.value.length > currentLineupIndex.value) {
    return loadLineup(chosenLineups.value[currentLineupIndex.value].id)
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
    const result = await api.submitMultiplayerLineupGuess(
      currentLineupId.value, athlete.id, guessedSlotIds.value
    )
    if (result.correct) {
      guessedSlotIds.value.push(result.slot.id)
      scores.value[player] = (scores.value[player] || 0) + 1
      showResultOverlay(true)
      await preloadImage(result.slot.athletePhotoUrl)
      solvedById.value[result.slot.id] = result.slot
      if (result.allSolved) {
        lineupComplete.value = true
        return
      }
    } else {
      livesUsed.value[player] = (livesUsed.value[player] || 0) + 1
      shakeGuessBox.value = true
      setTimeout(() => { shakeGuessBox.value = false }, 400)
      showResultOverlay(false)
      if (livesUsed.value[player] >= lineupState.value.maxStrikes) {
        eliminatedPlayers.value.push(player)
      }
      if (eliminatedPlayers.value.length >= props.players.length) {
        lineupComplete.value = true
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
const turnKey = computed(() => `${currentLineupIndex.value}-${guessedSlotIds.value.length}-${Object.values(livesUsed.value).reduce((a, b) => a + b, 0)}-${currentPlayerIdx.value}`)

// Time's up = a miss: exactly like "skip turn" - the player loses a life and the turn moves on.
// A guess already on its way is left to land instead.
function onTurnTimeout() {
  if (lineupComplete.value || guessing.value || !lineupState.value) return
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
  if (livesUsed.value[player] >= lineupState.value.maxStrikes) {
    eliminatedPlayers.value.push(player)
  }
  if (eliminatedPlayers.value.length >= props.players.length) {
    lineupComplete.value = true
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
    const all = await api.revealAllLineupSlots(currentLineupId.value)
    await preloadImages(all.map(s => s.athletePhotoUrl))
    revealedSlots.value = Object.fromEntries(all.map(s => [s.id, s]))
  } catch (e) {
    // if this fails, shirts just stay hidden - not worth blocking the game-over flow over
  }
}

function nextLineup() {
  if (currentLineupIndex.value + 1 < totalLineups.value) {
    currentLineupIndex.value += 1
  } else {
    emit('gameOver', props.players.map(p => [p.name, scores.value[p.name] || 0]))
  }
}

function progressIdentity() {
  return {
    mode: props.mode,
    lineupIds: props.mode === 'manual' ? props.lineups.map(l => l.id) : null,
    numLineups: props.mode === 'random' ? props.numLineups : null,
    playerNames: props.players.map(p => p.name)
  }
}

function identityMatches(saved) {
  const current = progressIdentity()
  return saved.mode === current.mode
      && JSON.stringify(saved.lineupIds) === JSON.stringify(current.lineupIds)
      && saved.numLineups === current.numLineups
      && JSON.stringify(saved.playerNames) === JSON.stringify(current.playerNames)
}

function saveProgress() {
  passAndPlayState.save('starting-xi-battle-progress', {
    ...progressIdentity(),
    currentLineupIndex: currentLineupIndex.value,
    guessedSlotIds: guessedSlotIds.value,
    solvedById: solvedById.value,
    revealedSlots: revealedSlots.value,
    livesUsed: livesUsed.value,
    eliminatedPlayers: eliminatedPlayers.value,
    currentPlayerIdx: currentPlayerIdx.value,
    scores: scores.value,
    lineupComplete: lineupComplete.value,
    // 'random' mode only - the boards actually picked so far, so a resume
    // doesn't have to re-offer (and potentially re-roll) a choice already made.
    chosenLineups: chosenLineups.value
  })
}

async function initGame() {
  const saved = passAndPlayState.load('starting-xi-battle-progress')
  if (saved && identityMatches(saved)) {
    currentLineupIndex.value = saved.currentLineupIndex
    chosenLineups.value = saved.chosenLineups || []
    await proceedToCurrentRound()
    guessedSlotIds.value = saved.guessedSlotIds
    await preloadImages([
      ...Object.values(saved.solvedById || {}),
      ...Object.values(saved.revealedSlots || {})
    ].map(s => s.athletePhotoUrl))
    solvedById.value = saved.solvedById || {}
    revealedSlots.value = saved.revealedSlots || {}
    livesUsed.value = saved.livesUsed
    eliminatedPlayers.value = saved.eliminatedPlayers
    currentPlayerIdx.value = saved.currentPlayerIdx
    scores.value = saved.scores
    lineupComplete.value = saved.lineupComplete
  } else {
    await proceedToCurrentRound()
  }
}

watch(
  [guessedSlotIds, solvedById, revealedSlots, livesUsed, eliminatedPlayers, currentPlayerIdx, scores, lineupComplete, currentLineupIndex, chosenLineups],
  saveProgress,
  { deep: true }
)

onMounted(initGame)
watch(currentLineupIndex, proceedToCurrentRound)

// Safety net for the results-modal pitch recap: if the board is finished but the
// full reveal never landed (e.g. restored into a completed round), fetch it now.
watch(lineupComplete, (done) => {
  if (done && lineupState.value?.slots.some(s => !guessedSlotIds.value.includes(s.id))
      && !Object.keys(revealedSlots.value).length) {
    revealRemaining()
  }
})
</script>
