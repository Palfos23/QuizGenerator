<template>
  <div>
    <LoadingState v-if="loading" full :message="$t('Laster brettet…')" />
    <div v-if="error" class="banner error">{{ error }}</div>

    <template v-if="state && !state.finished">
      <div v-if="state.awaitingGridChoice" class="tension-choice-overlay">
        <template v-if="isPicker">
          <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
            {{ $t('Brett§OnlineImposterGameT') }} {{ state.currentGridIndex + 1 }} / {{ state.totalGrids }}
          </div>
          <h2 style="margin:0 0 24px;">{{ $t('Velg et brett') }}</h2>
          <div class="tension-choice-grid">
            <button
              v-for="g in state.gridChoices"
              :key="g.id"
              class="tension-choice-card"
              :disabled="choosing"
              @click="chooseGrid(g)"
            >
              <strong>{{ g.title }}</strong>
              <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">
                {{ g.tileCount }} {{ $t('ruter§ImposterCount') }}<template v-if="state.showImposterCount">, {{ g.imposterCount }} imposter<span v-if="g.imposterCount !== 1">s</span></template><span v-if="g.description"> · {{ g.description }}</span>
              </div>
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
      <TurnTimer
        v-if="state.turnTimer && !state.boardComplete"
        :seconds="state.turnTimer.secondsPerTurn"
        :deadline="state.turnTimer.deadline"
        :server-now="state.turnTimer.serverNow"
        :label="isYourTurn ? $t('Din tur') : currentTurnName"
        @expire="onTurnExpire"
      />
      <ImposterHud
        :title="state.gridTitle || ''"
        :description="state.gridDescription || ''"
        :updated-label="lastUpdatedLabel || ''"
        :board-index="state.currentGridIndex"
        :total-boards="state.totalGrids"
        :flipped="state.tiles.filter(t => t.flipped).length"
        :tile-total="state.tiles.length"
        :imposters-found="state.tiles.filter(t => t.flipped && t.imposter).length"
        :imposter-count="state.showImposterCount ? (state.imposterCount || 0) : 0"
        :players="hudPlayers"
        :turn-text="state.boardComplete ? '' : (isYourTurn ? $t('Din tur - snu en rute') : $t('Venter på at {0} skal ta turen sin…', [currentTurnName]))"
        :turn-mine="isYourTurn"
      />

      <div class="grid-tiles grid-board imp-board">
        <div
          v-for="t in state.tiles"
          :key="t.id"
          class="grid-tile"
          :class="[tileClass(t), { 'is-open': !state.boardComplete && isYourTurn && !t.flipped, 'just-solved': justFlipped.includes(t.id) }]"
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
                'is-photo': !!t.photoUrl && state.displayMode !== 'NAME_AND_LOGO',
                'is-fit': state.fitImages && !!t.photoUrl && state.displayMode !== 'NAME_AND_LOGO'
              }"
            />
            <div v-if="state.displayMode !== 'PHOTO_ONLY' || t.flipped" class="grid-tile-name">{{ t.athleteName }}</div>
          </template>
          <span v-if="t.flipped" class="grid-tile-status" :class="t.imposter ? 'wrong' : 'correct'">
            {{ t.imposter ? '✕' : '✓' }}
          </span>
        </div>
      </div>

      <ImposterBoardEnd
        v-if="state.boardComplete"
        :title="state.gridTitle || ''"
        :tiles="endTiles"
        :rows="sortedPlayers.map(p => ({ key: p.participantId, name: p.name, value: p.totalScore, color: p.color }))"
        :reveal="revealList.map(r => ({ imposterName: r.imposterName, replacedName: r.replacedName, foundBy: r.flippedByName }))"
        :imposters-found="revealList.filter(r => r.flippedByName).length"
        :imposter-count="revealList.length"
      >
        <button v-if="isHost" class="btn btn-primary" style="width:100%;" :disabled="advancing" @click="nextBoard">
          {{ advancing ? $t('Laster…') : (state.currentGridIndex + 1 < state.totalGrids ? $t('Neste brett') : $t('Se sluttresultatet§OnlineImposterGameM')) }}
        </button>
        <div v-else style="text-align:center; color:var(--text-dim);">{{ $t('Venter på at verten skal fortsette…') }}</div>
      </ImposterBoardEnd>
      </template>
    </template>

    <div style="display:flex; align-items:center; gap:12px; margin-top:20px; flex-wrap:wrap;">
      <button class="btn btn-secondary btn-sm no-print" @click="leave">{{ $t('← Forlat spillet') }}</button>
      <span class="tag no-print" style="background:rgb(var(--fg-rgb) / 0.06); color:var(--text-dim);">{{ $t('Rom:') }} {{ roomCode }}</span>
    </div>

    <div v-if="flipOverlay" class="imposter-flip-overlay" :class="flipOverlay.imposter ? 'imposter-hit' : 'imposter-fit'">
      <div class="imposter-overlay-text">{{ flipOverlay.imposter ? 'IMPOSTER!' : $t('Riktig§OnlineImposterGameM') }}</div>
    </div>
  </div>
</template>

<script setup>
import { t as _t } from '../i18n'
import { computed, ref } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import LoadingState from './LoadingState.vue'
import GameImage from './GameImage.vue'
import ImposterHud from './ImposterHud.vue'
import ImposterBoardEnd from './ImposterBoardEnd.vue'
import { useRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import { useTurnTitleAlert } from '../composables/useTurnTitleAlert'
import { formatLastUpdated } from '../constants'
import TurnTimer from './TurnTimer.vue'
import { onlineTimerExpiry } from '../composables/useTurnTimer'
import { preloadImages } from '../services/imagePreload'

const props = defineProps({
  roomCode: { type: String, required: true },
  yourParticipantId: { type: [Number, String], required: true },
  isHost: { type: Boolean, default: false }
})
const emit = defineEmits(['gameOver', 'leave'])

const state = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(state.value?.gridUpdatedAt))
const revealList = ref([])
let lastGridIndexSeen = null
const loading = ref(true)
const error = ref('')
const flipping = ref(false)
const advancing = ref(false)

const flipOverlay = ref(null)
let overlayTimeout = null
function showFlipOverlay(imposter) {
  clearTimeout(overlayTimeout)
  flipOverlay.value = null
  requestAnimationFrame(() => {
    flipOverlay.value = { imposter }
    overlayTimeout = setTimeout(() => { flipOverlay.value = null }, 1200)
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
const hudPlayers = computed(() => (state.value?.players || []).map(p => ({
  key: p.participantId,
  name: p.name,
  color: p.color,
  hits: p.totalScore,
  active: p.participantId === state.value.currentTurnParticipantId && !state.value.boardComplete,
  offline: p.connected === false && p.participantId !== props.yourParticipantId
})))
const justFlipped = ref([])
// The board in miniature for the end card - see ImposterGame.vue's endTiles.
const endTiles = computed(() => {
  if (!state.value?.tiles) return []
  const imposters = new Set(revealList.value.map(r => r.tileId))
  return state.value.tiles.map(t => ({
    id: t.id,
    name: t.athleteName,
    state: t.flipped ? (t.imposter ? 'imp' : 'ok') : (imposters.has(t.id) ? 'missed' : 'open')
  }))
})
let justFlippedTimer = null
const sortedPlayers = computed(() => {
  if (!state.value) return []
  return [...state.value.players].sort((a, b) => a.totalScore - b.totalScore) // fewest imposter hits wins
})

function tileImage(t) {
  if (state.value.displayMode === 'NAME_AND_LOGO') return t.logoUrl
  return t.photoUrl
}

// Same reasoning as ImposterGame.vue's isNameOnlyTile - NAME_UNTIL_REVEALED
// withholds the photo until this specific tile has been flipped.
function isNameOnlyTile(t) {
  const mode = state.value.displayMode
  return mode === 'NAME_ONLY' || (mode === 'NAME_UNTIL_REVEALED' && !t.flipped)
}

function tileClass(t) {
  if (!t.flipped) return {}
  return { correct: !t.imposter, 'revealed-only': t.imposter }
}

const staleGuard = createStaleGuard()

// The server owns the turn's deadline; when it runs out here, fetch the state - that's what makes the
// server flip a random face-down tile for the player on turn and tell the rest of the room.
const onTurnExpire = onlineTimerExpiry(() => state.value?.turnTimer?.deadline, () => poll())

async function poll() {
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.getImposterOnlineState(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = _t('Mistet forbindelsen til rommet - prøver igjen…')
  } finally {
    loading.value = false
  }
}

async function applyState(fresh) {
  // Claims this call's spot in the sequence *before* the async preload below,
  // then checks it's still the latest right after - otherwise, whichever of
  // two overlapping applyState calls (a WS push racing this poll's own
  // response, say) happens to finish preloading last wins and clobbers
  // state.value regardless of which one is actually newer. This is what was
  // making the turn indicator visibly jump/skip on a real network. Nothing
  // below this line runs (and nothing mutates) until we know we're still current.
  const isLatest = staleGuard.claim()
  // Same "load before reveal" treatment as the pass-and-play version -
  // covers a tile another player just flipped arriving here via poll/socket.
  // Already-cached tiles (the majority, unchanged between snapshots) resolve
  // immediately.
  await preloadImages((fresh.tiles || []).map(t => fresh.displayMode === 'NAME_AND_LOGO' ? t.logoUrl : t.photoUrl))
  if (!isLatest()) return
  error.value = ''
  if (fresh.currentGridIndex !== lastGridIndexSeen) {
    lastGridIndexSeen = fresh.currentGridIndex
    revealList.value = []
  } else if (state.value) {
    // Tiles turned since the last snapshot (by anyone) get the same flip as on the weekly grid.
    const before = new Set((state.value.tiles || []).filter(t => t.flipped).map(t => t.id))
    const turned = (fresh.tiles || []).filter(t => t.flipped && !before.has(t.id)).map(t => t.id)
    if (turned.length) {
      clearTimeout(justFlippedTimer)
      justFlipped.value = turned
      justFlippedTimer = setTimeout(() => { justFlipped.value = [] }, 800)
    }
  }
  state.value = fresh
  if (fresh.boardComplete && revealList.value.length === 0) {
    api.getImposterOnlineReveal(props.roomCode).then(list => { revealList.value = list }).catch(() => {})
  }
  if (fresh.finished) {
    stopPolling()
    const scores = fresh.players.map(p => [p.name, p.totalScore, p.color])
    emit('gameOver', scores)
  }
}

const { stop: stopPolling } = useRoomChannel(`/topic/rooms/${props.roomCode}/state`, { poll, onMessage: applyState })

// Asks the server for 3 different boards than the ones on offer (picker-only,
// and only before one's been chosen). If nothing else is left it says so and the
// current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.rerollImposterChoices(props.roomCode)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre brett - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

async function chooseGrid(g) {
  choosing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.chooseImposterOnlineGrid(props.roomCode, g.id)
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke velge dette brettet.')
  } finally {
    choosing.value = false
  }
}

async function flipTile(t) {
  if (flipping.value || t.flipped || !state.value || state.value.boardComplete || !isYourTurn.value) return
  flipping.value = true
  const stillFresh = staleGuard.begin()
  try {
    const before = state.value.tiles.find(x => x.id === t.id)
    const fresh = await api.flipImposterOnlineTile(props.roomCode, t.id)
    const after = fresh.tiles.find(x => x.id === t.id)
    if (after && after.flipped && !before.flipped) {
      showFlipOverlay(after.imposter)
    }
    if (stillFresh()) await applyState(fresh)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke snu ruten.')
  } finally {
    flipping.value = false
  }
}

async function nextBoard() {
  advancing.value = true
  const stillFresh = staleGuard.begin()
  try {
    const fresh = await api.advanceImposterOnlineBoard(props.roomCode)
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
