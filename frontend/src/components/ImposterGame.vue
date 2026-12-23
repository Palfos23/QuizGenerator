<template>
  <div>
    <div v-if="error" class="banner error">{{ error }}</div>

    <LoadingState v-if="loadingChoices" :message="$t('Laster brettvalg…')" full />

    <div v-else-if="roundChoices.length" class="tension-choice-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
        {{ $t('Brett§ImposterGameT') }} {{ currentGridIndex + 1 }} / {{ totalBoards }}
      </div>
      <h2 style="margin:0 0 24px;"><strong style="color:var(--gold);">{{ pickerName }}</strong>{{ $t(', velg et brett') }}</h2>
      <div class="tension-choice-grid">
        <button v-for="g in roundChoices" :key="g.id" class="tension-choice-card" @click="chooseBoard(g)">
          <strong>{{ g.title }}</strong>
          <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">
            {{ g.tileCount }} {{ $t('ruter§ImposterCount') }}<template v-if="showImposterCount">, {{ g.imposterCount }} imposter<span v-if="g.imposterCount !== 1">s</span></template><span v-if="g.description"> · {{ g.description }}</span>
          </div>
        </button>
      </div>
      <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="rerolling" @click="rerollChoices">
        {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre brett') }}
      </button>
    </div>

    <LoadingState v-else-if="loading" full :message="$t('Laster brettet…')" />

    <template v-else-if="playState">
      <ImposterHud
        :title="playState.title"
        :description="playState.description || ''"
        :updated-label="lastUpdatedLabel || ''"
        :board-index="currentGridIndex"
        :total-boards="totalBoards"
        :flipped="flippedOnBoard"
        :tile-total="playState.tiles.length"
        :imposters-found="impostersFoundOnBoard"
        :imposter-count="showImposterCount ? playState.imposterCount : 0"
        :players="hudPlayers"
        :turn-text="boardFinished ? '' : $t('Din tur, {0} - snu en rute', [currentPlayer])"
      />

      <TurnTimer
        v-if="turnSeconds"
        :seconds="turnSeconds"
        :running="canFlip"
        :turn-key="`${currentGridIndex}-${flippedOnBoard}`"
        :label="currentPlayer"
        @expire="onTurnTimeout"
      />

      <div class="grid-tiles grid-board imp-board">
        <div
          v-for="t in playState.tiles"
          :key="t.id"
          class="grid-tile"
          :class="[tileClass(t), { 'is-open': !boardFinished && !flippedTiles[t.id], 'just-solved': t.id === justFlippedId }]"
          @click="flipTile(t)"
        >
          <div v-if="isNameOnlyTile(t)" class="grid-tile-name-fill">{{ t.athleteName }}</div>
          <template v-else>
            <GameImage
              v-if="tileImage(t)"
              :src="tileImage(t)"
              alt=""
              class="grid-tile-logo"
              :class="{
                'is-photo': !!t.photoUrl && playState.displayMode !== 'NAME_AND_LOGO',
                'is-fit': playState.fitImages && !!t.photoUrl && playState.displayMode !== 'NAME_AND_LOGO'
              }"
            />
            <div v-if="playState.displayMode !== 'PHOTO_ONLY' || flippedTiles[t.id]" class="grid-tile-name">{{ t.athleteName }}</div>
          </template>
          <span v-if="flippedTiles[t.id]" class="grid-tile-status" :class="flippedTiles[t.id].imposter ? 'wrong' : 'correct'">
            {{ flippedTiles[t.id].imposter ? '✕' : '✓' }}
          </span>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <p>{{ $t('Kunne ikke laste dette brettet.§ImposterGameT') }}</p>
      <button class="btn btn-primary" @click="proceedToCurrentRound">{{ $t('Prøv igjen') }}</button>
    </div>

    <div v-if="flipOverlay" class="imposter-flip-overlay" :class="flipOverlay.imposter ? 'imposter-hit' : 'imposter-fit'">
      <div class="imposter-overlay-text">{{ flipOverlay.imposter ? 'IMPOSTER!' : $t('Riktig§ImposterGameM') }}</div>
    </div>

    <ImposterBoardEnd
      v-if="boardRevealModal"
      :title="playState?.title || ''"
      :tiles="endTiles"
      :rows="endRows"
      :reveal="boardRevealModal.reveal.map(r => ({ imposterName: r.imposterName, replacedName: r.replacedName, foundBy: r.flippedByPlayer }))"
      :imposters-found="boardRevealModal.reveal.filter(r => r.flippedByPlayer).length"
      :imposter-count="boardRevealModal.reveal.length"
    >
      <button class="btn btn-primary" style="width:100%;" @click="continueAfterReveal">
        {{ boardRevealModal.isLastBoard ? $t('Se sluttresultatet§ImposterGameM') : $t('Neste brett →') }}
      </button>
    </ImposterBoardEnd>
  </div>
</template>

<script setup>
import { t as _t } from '../i18n'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import passAndPlayState from '../services/passAndPlayState'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import ImposterHud from './ImposterHud.vue'
import ImposterBoardEnd from './ImposterBoardEnd.vue'
import TurnTimer from './TurnTimer.vue'
import { colorsFor } from '../composables/playerColor'
import { formatLastUpdated } from '../constants'
import { preloadImage, preloadImages } from '../services/imagePreload'

const props = defineProps({
  mode: { type: String, default: 'manual' }, // 'manual' | 'random'
  gridIds: { type: Array, default: () => [] }, // fixed list, mode === 'manual' only
  numBoards: { type: Number, default: 0 }, // total rounds, mode === 'random' only
  players: { type: Array, required: true },
  /** ticked before the game: tell the players how many imposters each board hides */
  showImposterCount: { type: Boolean, default: false },
  turnSeconds: { type: Number, default: 0 } // per-turn timer, 0 = off
})
const emit = defineEmits(['game-over'])

const totalBoards = computed(() => props.mode === 'random' ? props.numBoards : props.gridIds.length)
// This round's starting player rotates by seat, same convention as Tension's
// rotatedPlayers[0] - and since they're also the one who picks in "random"
// mode, this doubles as the picker's name before a board is even chosen.
const pickerName = computed(() => props.players[currentGridIndex.value % props.players.length])
const currentGridId = computed(() => props.mode === 'manual'
  ? props.gridIds[currentGridIndex.value]
  : chosenGridIds.value[currentGridIndex.value])

const chosenGridIds = ref([]) // board ids actually picked so far ('random' mode only), index-aligned with currentGridIndex
const roundChoices = ref([]) // this round's 3 candidate boards, before a pick is made ('random' mode only)
const loadingChoices = ref(false)
const loading = ref(true)
const error = ref('')
const playState = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(playState.value?.updatedAt))
const flippedTiles = reactive({}) // tileId -> { imposter: bool } - across the whole session, not just the current board
const currentGridIndex = ref(0)
const currentPlayerIdx = ref(0)
const scores = reactive({}) // accumulates across every board in this session
const accumulatedReveal = ref([]) // reveal entries from every completed board so far
const boardRevealModal = ref(null) // { reveal, isLastBoard } shown between boards, or null when hidden
const tileOrders = reactive({}) // gridId -> array of tile ids in the shuffled order for this session
const flipOverlay = ref(null)
const flipping = ref(false)
const boardFinished = ref(false) // true the instant the board's outcome is decided, even before the reveal modal visually appears
let overlayTimeout = null
let restoring = false // true while applying saved progress, so that initial restore doesn't itself get saved as a redundant write

function shuffledIds(ids) {
  // Fisher-Yates - unbiased, and doesn't mutate the input array
  const arr = [...ids]
  for (let i = arr.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[arr[i], arr[j]] = [arr[j], arr[i]]
  }
  return arr
}

const currentPlayer = computed(() => props.players[currentPlayerIdx.value])

const seatColors = computed(() => colorsFor(props.players))
const hudPlayers = computed(() => props.players.map(p => ({
  key: p,
  name: p,
  color: seatColors.value[p],
  hits: scores[p] || 0,
  active: p === currentPlayer.value && !boardFinished.value
})))
const flippedOnBoard = computed(() => playState.value ? playState.value.tiles.filter(t => flippedTiles[t.id]).length : 0)
const impostersFoundOnBoard = computed(() => playState.value ? playState.value.tiles.filter(t => flippedTiles[t.id]?.imposter).length : 0)
const justFlippedId = ref(null)
// The board in miniature for the end card: every imposter in red, the ones nobody turned toned down.
const endTiles = computed(() => {
  if (!playState.value || !boardRevealModal.value) return []
  const imposters = new Set(boardRevealModal.value.reveal.map(r => r.tileId))
  return playState.value.tiles.map(t => {
    const f = flippedTiles[t.id]
    const state = f ? (f.imposter ? 'imp' : 'ok') : (imposters.has(t.id) ? 'missed' : 'open')
    return { id: t.id, name: t.athleteName, state }
  })
})
const endRows = computed(() => sortedScoresForModal.value.map(([name, value]) => ({ key: name, name, value, color: seatColors.value[name] })))
let justFlippedTimer = null

const sortedScoresForModal = computed(() => {
  return Object.entries(scores).sort((a, b) => a[1] - b[1]) // fewest imposter hits wins
})

function identityMatches(saved) {
  if (!saved) return false
  if (props.mode === 'manual') {
    return saved.mode !== 'random'
      && JSON.stringify(saved.gridIds) === JSON.stringify(props.gridIds)
      && JSON.stringify(saved.players) === JSON.stringify(props.players)
  }
  return saved.mode === 'random'
    && saved.numBoards === props.numBoards
    && JSON.stringify(saved.players) === JSON.stringify(props.players)
}

onMounted(async () => {
  const saved = passAndPlayState.load('imposter')
  if (identityMatches(saved)) {
    restoring = true
    currentGridIndex.value = saved.currentGridIndex ?? 0
    currentPlayerIdx.value = saved.currentPlayerIdx ?? 0
    Object.assign(flippedTiles, saved.flippedTiles || {})
    for (const p of props.players) scores[p] = saved.scores?.[p] ?? 0
    accumulatedReveal.value = saved.accumulatedReveal || []
    Object.assign(tileOrders, saved.tileOrders || {})
    chosenGridIds.value = saved.chosenGridIds || []
  } else {
    for (const p of props.players) scores[p] = 0
  }
  await proceedToCurrentRound()
  restoring = false
})

async function loadRoundChoices() {
  loadingChoices.value = true
  error.value = ''
  try {
    roundChoices.value = await api.fetchImposterBattleRoundChoices(3, chosenGridIds.value)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste neste runde.')
    loading.value = false // loadPlayState never ran to clear this - avoid a stuck spinner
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
    const exclude = [...chosenGridIds.value, ...roundChoices.value.map(g => g.id)]
    const fresh = await api.fetchImposterBattleRoundChoices(3, exclude)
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

function chooseBoard(g) {
  chosenGridIds.value = [...chosenGridIds.value, g.id]
  roundChoices.value = []
  loadPlayState(g.id)
}

// Manual mode already knows every board up front. Random mode picks one
// round at a time - resume straight into an already-chosen round rather than
// re-offering a choice, since a choice already made is a commitment;
// otherwise offer this round's 3 choices.
function proceedToCurrentRound() {
  if (props.mode === 'manual') {
    return loadPlayState(props.gridIds[currentGridIndex.value])
  } else if (chosenGridIds.value.length > currentGridIndex.value) {
    return loadPlayState(chosenGridIds.value[currentGridIndex.value])
  } else {
    return loadRoundChoices()
  }
}

async function loadPlayState(gridId) {
  loading.value = true
  error.value = ''
  boardFinished.value = false
  try {
    const state = await api.getImposterPlayState(gridId)

    let order = tileOrders[gridId]
    if (!order) {
      order = shuffledIds(state.tiles.map(t => t.id))
      tileOrders[gridId] = order
    }
    const tilesById = new Map(state.tiles.map(t => [t.id, t]))
    state.tiles = order.map(id => tilesById.get(id)).filter(Boolean)

    // Every tile's photo/logo is already known up front in most display
    // modes - load them all now, while the spinner's still up, instead of
    // letting the whole board pop in tile-by-tile as each image lands. A
    // tile already flipped (resuming a saved session) shows its reveal photo
    // instead, same fallback tileImage() uses once playState is live.
    await preloadImages(state.tiles.map(t => {
      const flipped = flippedTiles[t.id]
      if (flipped && flipped.revealPhotoUrl) return flipped.revealPhotoUrl
      return state.displayMode === 'NAME_AND_LOGO' ? t.logoUrl : t.photoUrl
    }))

    playState.value = state
  } catch (e) {
    error.value = _t('Kunne ikke laste dette brettet.§ImposterGameJ')
  } finally {
    loading.value = false
  }
}

function tileImage(t) {
  const flipped = flippedTiles[t.id]
  if (flipped && flipped.revealPhotoUrl) return flipped.revealPhotoUrl
  if (playState.value.displayMode === 'NAME_AND_LOGO') return t.logoUrl
  return t.photoUrl
}

// NAME_ONLY never shows a photo. NAME_UNTIL_REVEALED shows just the name
// too, but only until this specific tile is flipped - once flipped it falls
// through to the same photo+name markup as NAME_AND_PHOTO.
function isNameOnlyTile(t) {
  const mode = playState.value.displayMode
  return mode === 'NAME_ONLY' || (mode === 'NAME_UNTIL_REVEALED' && !flippedTiles[t.id])
}

function tileClass(t) {
  const flipped = flippedTiles[t.id]
  if (!flipped) return {}
  return { correct: !flipped.imposter, 'revealed-only': flipped.imposter }
}

function saveProgress() {
  if (restoring) return
  passAndPlayState.save('imposter', {
    mode: props.mode,
    gridIds: props.mode === 'manual' ? props.gridIds : undefined,
    numBoards: props.mode === 'random' ? props.numBoards : undefined,
    players: props.players,
    currentGridIndex: currentGridIndex.value,
    currentPlayerIdx: currentPlayerIdx.value,
    flippedTiles: { ...flippedTiles },
    scores: { ...scores },
    accumulatedReveal: accumulatedReveal.value,
    tileOrders: { ...tileOrders },
    chosenGridIds: chosenGridIds.value,
    showImposterCount: props.showImposterCount,
    turnSeconds: props.turnSeconds
  })
}
watch([currentGridIndex, currentPlayerIdx, flippedTiles, scores, accumulatedReveal, tileOrders, chosenGridIds], saveProgress, { deep: true })

const canFlip = computed(() => !!playState.value && !loading.value && !boardFinished.value && !flipping.value && !boardRevealModal.value)

// Time's up = the turn can't just be skipped (not flipping is the safe choice in this game), so a
// random tile that's still face down is flipped for the player - imposter or not, it counts as theirs.
function onTurnTimeout() {
  if (!canFlip.value) return
  const open = playState.value.tiles.filter(t => !flippedTiles[t.id])
  if (open.length) flipTile(open[Math.floor(Math.random() * open.length)])
}

async function flipTile(t) {
  if (flipping.value || flippedTiles[t.id] || boardFinished.value) return
  flipping.value = true
  try {
    const result = await api.flipImposterTile(currentGridId.value, t.id)
    await preloadImage(result.revealPhotoUrl)
    flippedTiles[t.id] = { imposter: result.imposter, revealPhotoUrl: result.revealPhotoUrl, player: currentPlayer.value }
    if (result.imposter) scores[currentPlayer.value]++
    clearTimeout(justFlippedTimer)
    justFlippedId.value = t.id
    justFlippedTimer = setTimeout(() => { justFlippedId.value = null }, 800)
    showFlipOverlay(result.imposter)

    const allFlipped = playState.value.tiles.every(tile => flippedTiles[tile.id])
    const fitsFoundSoFar = playState.value.tiles.filter(tile => flippedTiles[tile.id] && !flippedTiles[tile.id].imposter).length
    const totalFitsOnBoard = playState.value.tiles.length - playState.value.imposterCount
    const onlyImpostersRemain = fitsFoundSoFar === totalFitsOnBoard

    if (allFlipped || onlyImpostersRemain) {
      boardFinished.value = true // block further flips immediately, well before the reveal modal visually appears
      await finishBoard()
      return
    }

    currentPlayerIdx.value = (currentPlayerIdx.value + 1) % props.players.length
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke snu ruten.')
  } finally {
    flipping.value = false
  }
}

function showFlipOverlay(imposter) {
  clearTimeout(overlayTimeout)
  flipOverlay.value = null
  requestAnimationFrame(() => {
    flipOverlay.value = { imposter }
    overlayTimeout = setTimeout(() => { flipOverlay.value = null }, 1200)
  })
}

async function finishBoard() {
  let revealList = []
  try {
    revealList = await api.getImposterReveal(currentGridId.value)
    revealList = revealList.map(r => ({ ...r, flippedByPlayer: flippedTiles[r.tileId]?.player || null }))
  } catch (e) {
    // reveal failing for one board shouldn't block the rest of the session
  }
  accumulatedReveal.value = [...accumulatedReveal.value, ...revealList]

  setTimeout(() => {
    boardRevealModal.value = {
      reveal: revealList,
      isLastBoard: currentGridIndex.value + 1 >= totalBoards.value
    }
  }, 1300) // let the last flip's overlay finish playing first
}

function continueAfterReveal() {
  const wasLastBoard = boardRevealModal.value.isLastBoard
  boardRevealModal.value = null
  if (wasLastBoard) {
    passAndPlayState.clear('imposter')
    emit('game-over', { scores: Object.entries(scores), revealList: accumulatedReveal.value })
  } else {
    currentGridIndex.value += 1
    // rotate who starts the next board, like Grid Battle and Tension do
    currentPlayerIdx.value = currentGridIndex.value % props.players.length
    proceedToCurrentRound()
  }
}
</script>
