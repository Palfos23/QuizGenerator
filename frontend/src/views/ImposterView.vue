<template>
  <GameAccessGate game="imposter">
  <div>
    <div v-if="onlineRoom && (stage === 'onlineLobby' || stage === 'onlineGame')" style="display:flex; justify-content:flex-end; margin-bottom:8px;">
      <button class="btn btn-secondary btn-sm" @click="openPlayersModal">{{ $t('Administrer spillere') }}</button>
    </div>

    <template v-if="stage === 'modeChoice'">
      <h1>Imposter</h1>
      <p class="page-subtitle">
        {{ $t('De fleste rutene passer faktisk til temaet - noen få er bevisste imposters. Snu ruter sammen og prøv å unngå dem. Færrest imposter-treff vinner.') }}
      </p>
      <TipsModal id="imposter" :tips="getTips('imposter')" />

      <div v-if="error" class="banner error">{{ error }}</div>

      <div v-if="savedRoomCode" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill i gang i rom') }} <strong>{{ savedRoomCode }}</strong>.</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" :disabled="rejoining" @click="rejoinSavedRoom">
            {{ rejoining ? $t('Går inn igjen…') : $t('Gå inn igjen') }}
          </button>
          <button class="btn btn-secondary btn-sm" @click="dismissSavedRoom">{{ $t('Lukk§ImposterViewT') }}</button>
        </div>
      </div>

      <div v-if="savedPassAndPlay" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill der enheten sendes rundt, i gang.') }}</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" @click="resumePassAndPlay">{{ $t('Fortsett§ImposterViewT') }}</button>
          <button class="btn btn-secondary btn-sm" @click="dismissPassAndPlay">{{ $t('Lukk§ImposterViewT') }}</button>
        </div>
      </div>

      <div class="game-landing-hero">
        <ImposterPreview />

        <div class="mode-choice-row">
          <button class="mode-choice-card" @click="stage = 'landing'">
            <h3>{{ $t('Samme enhet') }}</h3>
            <p>{{ $t('Send telefonen rundt - alle tar turen sin på én skjerm.') }}</p>
          </button>
          <button class="mode-choice-card" @click="stage = 'onlineChoice'">
            <h3>{{ $t('Spill på nett') }}</h3>
            <p>{{ $t('Alle spiller fra sin egen enhet med en felles romkode.') }}</p>
          </button>
        </div>
      </div>
    </template>

    <template v-else-if="stage === 'landing'">
      <h1>Imposter</h1>
      <p class="page-subtitle">
        {{ $t('De fleste rutene passer faktisk til temaet - noen få er bevisste imposters. Snu ruter sammen og prøv å unngå dem. Færrest imposter-treff vinner.') }}
      </p>

      <div v-if="error" class="banner error">{{ error }}</div>
      <div v-if="savedPassAndPlay" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill i gang.') }}</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" @click="resumePassAndPlay">{{ $t('Fortsett§ImposterViewT') }}</button>
          <button class="btn btn-secondary btn-sm" @click="dismissPassAndPlay">{{ $t('Lukk§ImposterViewT') }}</button>
        </div>
      </div>

      <div class="field" style="display:flex; gap:16px; flex-wrap:wrap;">
        <div style="flex:1; min-width:160px;">
          <label>{{ $t('Spillere') }}
            <select v-model.number="numPlayers">
              <option v-for="n in [2,3,4,5]" :key="n" :value="n">{{ n }}</option>
            </select>
          </label>
        </div>
        <div style="flex:1; min-width:160px;">
          <label>{{ $t('Brett§ImposterViewT') }}
            <select v-model.number="numBoards">
              <option v-for="n in [1,2,3,4]" :key="n" :value="n">{{ n }}</option>
            </select>
          </label>
        </div>
      </div>

      <div class="field">
        <label>{{ $t('Hvordan skal brettene velges?') }}</label>
        <div class="language-row">
          <button class="language-btn" :class="{ active: boardMode === 'random' }" @click="boardMode = 'random'">{{ $t('Tilfeldig') }}</button>
          <button class="language-btn" :class="{ active: boardMode === 'manual' }" @click="boardMode = 'manual'">{{ $t('Velg selv') }}</button>
        </div>
      </div>

      <label class="imp-count-option">
        <input type="checkbox" v-model="showImposterCount" />
        <span>
          <strong>{{ $t('Vis hvor mange impostere hvert brett har') }}</strong>
          <small>{{ $t('Antallet varierer fra brett til brett. Uten avhuking må dere gjette på hvor mange som gjemmer seg.') }}</small>
        </span>
      </label>

      <button class="btn btn-secondary" @click="stage = 'modeChoice'">{{ $t('← Tilbake') }}</button>
      <button class="btn btn-primary" style="margin-left:10px;" @click="goToSetup">{{ $t('Neste →') }}</button>
    </template>

    <template v-else-if="stage === 'onlineChoice'">
      <h1>{{ $t('Spill på nett') }}</h1>
      <p class="page-subtitle">{{ $t('Samme spill, ulike enheter - del en romkode med 1-4 venner i stedet for å sende én telefon rundt.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>
      <div style="display:flex; gap:12px; flex-wrap:wrap;">
        <button class="btn btn-primary" @click="stage = 'onlineCreate'">{{ $t('+ Opprett et rom') }}</button>
        <button class="btn btn-secondary" @click="stage = 'onlineJoin'">{{ $t('Bli med med kode') }}</button>
      </div>
      <button class="btn btn-secondary" style="margin-top:16px;" @click="stage = 'modeChoice'">{{ $t('← Tilbake') }}</button>
    </template>

    <template v-else-if="stage === 'onlineCreate'">
      <h1>{{ $t('Opprett et rom') }}</h1>
      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="field">
        <label>{{ $t('Navnet ditt') }} <span class="picker-hint">{{ $t('vises for andre spillere') }}</span><input type="text" v-model="onlineDisplayName" :placeholder="$t('Navnet ditt')" /></label>
      </div>

      <div class="field">
        <label>{{ $t('Brett§ImposterViewT') }} <span class="picker-hint">2-4</span>
          <select v-model.number="onlineNumBoards">
            <option v-for="n in [2,3,4]" :key="n" :value="n">{{ n }}</option>
          </select>
        </label>
      </div>

      <div class="field">
        <label>{{ $t('Hvordan skal brettene velges?') }}</label>
        <div class="language-row">
          <button class="language-btn" :class="{ active: onlineBoardMode === 'random' }" @click="onlineBoardMode = 'random'">{{ $t('Tilfeldig') }}</button>
          <button class="language-btn" :class="{ active: onlineBoardMode === 'manual' }" @click="selectOnlineManual">{{ $t('Velg selv') }}</button>
        </div>
      </div>

      <div v-if="onlineBoardMode === 'manual'" class="field">
        <label>{{ $t('Velg nøyaktig') }} {{ onlineNumBoards }} {{ $t('brett§ImposterViewT') }} <span class="picker-hint">{{ onlineChosenBoards.length }}/{{ onlineNumBoards }} {{ $t('valgt§ImposterViewT') }}</span></label>
        <LoadingSkeleton v-if="loading" />
        <div v-else class="saved-quiz-list">
          <div v-for="g in allBoards" :key="g.id" class="saved-quiz-row">
            <div class="saved-quiz-info">
              <div class="saved-quiz-title">{{ g.title }}</div>
              <div class="saved-quiz-meta">{{ g.tileCount }} {{ $t('ruter§ImposterCount') }}<template v-if="onlineShowImposterCount">, {{ g.imposterCount }} imposter<span v-if="g.imposterCount !== 1">s</span></template></div>
            </div>
            <button
              class="btn btn-sm"
              :class="onlineChosenBoards.includes(g.id) ? 'btn-primary' : 'btn-secondary'"
              @click="toggleOnlineBoard(g.id)"
            >{{ onlineChosenBoards.includes(g.id) ? $t('Valgt ✓§ImposterViewM') : $t('+ Velg§ImposterViewM') }}</button>
          </div>
        </div>
      </div>

      <label class="imp-count-option">
        <input type="checkbox" v-model="onlineShowImposterCount" />
        <span>
          <strong>{{ $t('Vis hvor mange impostere hvert brett har') }}</strong>
          <small>{{ $t('Antallet varierer fra brett til brett. Uten avhuking må dere gjette på hvor mange som gjemmer seg.') }}</small>
        </span>
      </label>

      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="stage = 'onlineChoice'">{{ $t('← Tilbake') }}</button>
        <button class="btn btn-primary" :disabled="creatingRoom || !onlineDisplayName.trim() || (onlineBoardMode === 'manual' && onlineChosenBoards.length !== onlineNumBoards)" @click="createOnlineRoom">
          {{ creatingRoom ? $t('Oppretter…') : $t('Opprett rom') }}
        </button>
      </div>
    </template>

    <template v-else-if="stage === 'onlineJoin'">
      <h1>{{ $t('Bli med i et rom') }}</h1>
      <div v-if="error" class="banner error">{{ error }}</div>
      <div class="field">
        <label>{{ $t('Navnet ditt') }} <span class="picker-hint">{{ $t('vises for andre spillere') }}</span><input type="text" v-model="onlineDisplayName" :placeholder="$t('Navnet ditt')" /></label>
      </div>
      <div class="field">
        <label>{{ $t('Romkode') }}<input type="text" v-model="joinCode" :placeholder="$t('f.eks. ABCDE')" style="text-transform:uppercase; letter-spacing:0.1em; font-size:1.2rem; text-align:center;" maxlength="5" /></label>
      </div>
      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="stage = 'onlineChoice'">{{ $t('← Tilbake') }}</button>
        <button class="btn btn-primary" :disabled="!joinCode.trim() || !onlineDisplayName.trim() || joiningRoom" @click="joinOnlineRoom()">
          {{ joiningRoom ? $t('Blir med…') : $t('Bli med') }}
        </button>
      </div>
    </template>

    <template v-else-if="stage === 'onlineLobby'">
      <h1>{{ $t('Rom') }} {{ onlineRoom?.roomCode }}</h1>
      <p class="page-subtitle">{{ $t('Del denne koden med vennene dine. Alle må bli med før verten starter.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="saved-quiz-list" style="max-width:420px;">
        <div v-for="p in onlineRoom?.participants || []" :key="p.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">
              <span style="display:inline-block; width:10px; height:10px; border-radius:50%; margin-right:6px;" :style="{ background: p.color }"></span>
              {{ p.displayName }}
            </div>
          </div>
          <span v-if="p.connected === false && p.id !== onlineRoom?.yourParticipantId" class="tag offline">{{ $t('Frakoblet§ImposterViewT') }}</span>
            <span v-else class="tag" :style="{ background: 'rgb(var(--teal-rgb) / 0.15)', color: 'var(--teal)' }">{{ $t('I rommet') }}</span>
        </div>
      </div>

      <p style="color:var(--text-dim); font-size:0.9rem; margin-top:16px;">
        {{ (onlineRoom?.participants || []).length }} {{ $t('har blitt med · minst 2 trengs for å starte') }}
      </p>

      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="leaveLobby">{{ $t('← Forlat') }}</button>
        <InviteLinkButton v-if="onlineRoom" :room-code="onlineRoom.roomCode" />
        <button
          v-if="isHost"
          class="btn btn-primary"
          :disabled="(onlineRoom?.participants || []).length < 2 || startingRoom"
          @click="startOnlineRoom"
        >{{ startingRoom ? $t('Starter…') : $t('Start spillet') }}</button>
        <span v-else style="color:var(--text-dim); align-self:center;">{{ $t('Venter på at verten skal starte…') }}</span>
      </div>
    </template>

    <OnlineImposterGame
      v-else-if="stage === 'onlineGame'"
      :room-code="onlineRoom?.roomCode"
      :your-participant-id="onlineRoom?.yourParticipantId"
      :is-host="isHost"
      @game-over="onOnlineGameOver"
      @leave="leaveGame"
    />

    <template v-else-if="stage === 'setup'">
      <h1>{{ $t('Gi spillerne navn') }}</h1>
      <p class="page-subtitle">{{ numPlayers }} {{ $t('spillere, der enheten sendes rundt mellom turene.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>

      <div v-for="(name, i) in playerNames" :key="i" class="field">
        <label>{{ $t('Spiller') }} {{ i + 1 }}<input type="text" v-model="playerNames[i]" :placeholder="$t('Spiller {0}', [i + 1])" /></label>
      </div>

      <div style="margin-top:20px; display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="stage = 'landing'">{{ $t('← Tilbake') }}</button>
        <button class="btn btn-primary" :disabled="!allNamed" @click="goToBoardChoice">{{ $t('Neste →') }}</button>
      </div>
    </template>

    <template v-else-if="stage === 'pickBoards'">
      <h1>{{ $t('Velg') }} {{ numBoards }} {{ $t('brett§ImposterViewT') }}</h1>
      <p class="page-subtitle">{{ chosenBoards.length }} / {{ numBoards }} {{ $t('valgt§ImposterViewT') }}</p>

      <div v-if="error" class="banner error">{{ error }}</div>
      <LoadingSkeleton v-if="loading" />
      <div v-else-if="!allBoards.length" class="empty-state friendly">{{ $t('Ingen brett ennå - be en administrator legge til ett.') }}</div>

      <div v-else class="saved-quiz-list">
        <div v-for="g in allBoards" :key="g.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">{{ g.title }}</div>
            <div class="saved-quiz-meta">{{ g.tileCount }} {{ $t('ruter§ImposterCount') }}<template v-if="showImposterCount">, {{ g.imposterCount }} imposter<span v-if="g.imposterCount !== 1">s</span></template><span v-if="g.description"> · {{ g.description }}</span></div>
          </div>
          <button
            class="btn btn-sm"
            :class="isChosen(g) ? 'btn-primary' : 'btn-secondary'"
            :disabled="!isChosen(g) && chosenBoards.length >= numBoards"
            @click="toggleChosen(g)"
          >{{ isChosen(g) ? $t('Valgt ✓§ImposterViewM') : $t('+ Velg§ImposterViewM') }}</button>
        </div>
      </div>

      <div class="board-picker-actions">
        <button class="btn btn-secondary" @click="stage = 'setup'">{{ $t('← Tilbake') }}</button>
        <button
          class="btn btn-primary"
          :class="{ 'btn-ready-pulse': chosenBoards.length === numBoards }"
          :disabled="chosenBoards.length !== numBoards"
          @click="startGame"
        >{{ chosenBoards.length === numBoards ? $t('Start spillet ✓ ({0}/{1})', [chosenBoards.length, numBoards]) : $t('Start spillet ({0}/{1})', [chosenBoards.length, numBoards]) }}</button>
      </div>
    </template>

    <ImposterGame
      v-else-if="stage === 'game'"
      :mode="gameMode"
      :grid-ids="gameGridIds"
      :num-boards="gameNumBoards"
      :players="playerNames"
      :show-imposter-count="showImposterCount"
      @game-over="onGameOver"
    />

    <template v-else-if="stage === 'done'">
      <GameFinalResult :rows="finalRows" lower-is-better :unit="$t('treff')">
        <template v-if="lastGameWasOnline && onlineRoom">
          <p class="page-subtitle" style="margin:0 0 12px;">
            {{ isHost ? $t('Rom {0} er fortsatt åpent - spill igjen med samme gruppe, eller forlat det.', [onlineRoom.roomCode]) : $t('Venter på at verten skal starte en ny runde, eller forlat rommet.') }}
          </p>
          <div style="display:flex; gap:10px; justify-content:center; flex-wrap:wrap;">
            <button v-if="isHost" class="btn btn-primary" :disabled="restartingRoom" @click="restartOnlineRoom">
              {{ restartingRoom ? $t('Starter på nytt…') : $t('Spill igjen') }}
            </button>
            <button class="btn btn-secondary" @click="leaveLobby">{{ $t('← Forlat') }}</button>
          </div>
        </template>
        <button v-else class="btn btn-primary" @click="resetToStart">{{ $t('Spill igjen') }}</button>
      </GameFinalResult>
    </template>

    <RoomPlayersModal
      v-if="showPlayersModal && onlineRoom"
      :room-code="onlineRoom.roomCode"
      :participants="playersModalParticipants"
      :your-participant-id="onlineRoom.yourParticipantId"
      :is-host="isHost"
      @close="showPlayersModal = false"
      @changed="onPlayersModalChanged"
    />
  </div>
  </GameAccessGate>
</template>

<script setup>
import TipsModal from '../components/TipsModal.vue'
import { getTips } from '../content/tips'
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '../services/api'
import { createRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import InviteLinkButton from '../components/InviteLinkButton.vue'
import auth from '../services/auth'
import activeRoom from '../services/activeRoom'
import passAndPlayState from '../services/passAndPlayState'
import navTrigger from '../services/navTrigger'
import ImposterGame from '../components/ImposterGame.vue'
import OnlineImposterGame from '../components/OnlineImposterGame.vue'
import GameAccessGate from '../components/GameAccessGate.vue'
import RoomPlayersModal from '../components/RoomPlayersModal.vue'
import ImposterPreview from '../components/previews/ImposterPreview.vue'
import GameFinalResult from '../components/GameFinalResult.vue'

const stage = ref('modeChoice')
const error = ref('')
const loading = ref(true)
const allBoards = ref([])
const numPlayers = ref(2)
const numBoards = ref(1)
const boardMode = ref('random')
const playerNames = ref([])
const chosenBoards = ref([])
const gameGridIds = ref([])
const gameMode = ref('manual')
const gameNumBoards = ref(1)
const finalScores = ref([])
const showImposterCount = ref(false)
// [name, hits, colour?] best first - online games bring each player's own colour along.
const finalRows = computed(() => finalScores.value.map(([name, value, color]) => ({ key: name, name, value, color })))

const allNamed = computed(() => playerNames.value.every(n => n.trim().length > 0))

onMounted(loadBoards)

const savedPassAndPlay = ref(null)
onMounted(() => {
  savedPassAndPlay.value = passAndPlayState.load('imposter')
})

function resumePassAndPlay() {
  const saved = savedPassAndPlay.value
  gameMode.value = saved.mode || 'manual'
  if (gameMode.value === 'random') {
    gameNumBoards.value = saved.numBoards
    gameGridIds.value = []
  } else {
    gameGridIds.value = saved.gridIds
  }
  playerNames.value = saved.players
  showImposterCount.value = !!saved.showImposterCount
  stage.value = 'game'
}

function dismissPassAndPlay() {
  passAndPlayState.clear('imposter')
  savedPassAndPlay.value = null
}

async function loadBoards() {
  loading.value = true
  error.value = ''
  try {
    allBoards.value = await api.listImposterGrids()
  } catch (e) {
    error.value = _t('Kunne ikke laste brett.')
  } finally {
    loading.value = false
  }
}

function goToSetup() {
  playerNames.value = Array.from({ length: numPlayers.value }, (_, i) => playerNames.value[i] || '')
  error.value = ''
  stage.value = 'setup'
}

function goToBoardChoice() {
  playerNames.value = playerNames.value.map(n => n.trim())
  error.value = ''
  if (boardMode.value === 'random') {
    // Boards are picked one round at a time as the game is played (see
    // ImposterGame's round-choice screen), not resolved up front.
    gameMode.value = 'random'
    gameNumBoards.value = numBoards.value
    gameGridIds.value = []
    passAndPlayState.save('imposter', { mode: 'random', numBoards: numBoards.value, players: playerNames.value, showImposterCount: showImposterCount.value })
    savedPassAndPlay.value = passAndPlayState.load('imposter')
    stage.value = 'game'
  } else {
    chosenBoards.value = []
    stage.value = 'pickBoards'
  }
}

function isChosen(g) {
  return chosenBoards.value.some(c => c.id === g.id)
}

function toggleChosen(g) {
  if (isChosen(g)) {
    chosenBoards.value = chosenBoards.value.filter(c => c.id !== g.id)
  } else if (chosenBoards.value.length < numBoards.value) {
    chosenBoards.value.push(g)
  }
}

function startGame() {
  gameMode.value = 'manual'
  gameGridIds.value = chosenBoards.value.map(b => b.id)
  passAndPlayState.save('imposter', { mode: 'manual', gridIds: gameGridIds.value, players: playerNames.value, showImposterCount: showImposterCount.value })
  savedPassAndPlay.value = passAndPlayState.load('imposter')
  stage.value = 'game'
}

function onGameOver({ scores }) {
  api.recordGamePlayed('IMPOSTER')
  passAndPlayState.clear('imposter')
  savedPassAndPlay.value = null
  lastGameWasOnline.value = false
  finalScores.value = [...scores].sort((a, b) => a[1] - b[1]) // fewest imposter hits wins
  stage.value = 'done'
}

function resetToStart() {
  gameGridIds.value = []
  chosenBoards.value = []
  playerNames.value = []
  finalScores.value = []
  stage.value = lastGameWasOnline.value ? 'modeChoice' : 'landing'
}

// --- Online multiplayer ---
const onlineNumBoards = ref(2)
const onlineDisplayName = ref(auth.state.displayName || '')
const lastGameWasOnline = ref(false)
const onlineBoardMode = ref('random')
const onlineChosenBoards = ref([])
const onlineShowImposterCount = ref(false)
const joinCode = ref('')
const onlineRoom = ref(null)
const creatingRoom = ref(false)
const joiningRoom = ref(false)
const startingRoom = ref(false)
let lobbyChannel = null

const isHost = computed(() => !!onlineRoom.value?.host)

// "Manage players" (kick a stuck participant / claim host) - fetches a fresh
// room snapshot on open rather than trusting whatever onlineRoom already has,
// since that can be stale once a game's in progress (the lobby channel stops
// polling by then - see stopLobbyChannel below) and connected/isHost are
// exactly the fields that matter most here.
const showPlayersModal = ref(false)
const playersModalParticipants = ref([])
async function openPlayersModal() {
  if (!onlineRoom.value) return
  try {
    const fresh = await api.getRoom(onlineRoom.value.roomCode)
    playersModalParticipants.value = fresh.participants
    showPlayersModal.value = true
  } catch (e) {
    error.value = _t('Kunne ikke laste spillerlisten.')
  }
}
function onPlayersModalChanged(dto) {
  playersModalParticipants.value = dto.participants
  onlineRoom.value = onlineRoom.value ? { ...onlineRoom.value, ...dto } : dto
}

function selectOnlineManual() {
  onlineBoardMode.value = 'manual'
  onlineChosenBoards.value = []
}

function toggleOnlineBoard(id) {
  if (onlineChosenBoards.value.includes(id)) {
    onlineChosenBoards.value = onlineChosenBoards.value.filter(g => g !== id)
  } else if (onlineChosenBoards.value.length < onlineNumBoards.value) {
    onlineChosenBoards.value.push(id)
  }
}

// Colors are auto-assigned (no picker) - just pick one not already visible in this browser tab's memory.
// Colors are auto-assigned (no picker) - picks one not already in use by
// another participant in the room, so two players never end up looking the
// same in the player row. Falls back to a fully random pick only if every
// palette color is somehow already taken.
function pickUnusedColor(existingColors = []) {
  const palette = ['#4f46e5', '#F22C05', '#F2BB05', '#032E8A', '#05D6F2', '#f43f5e', '#5D038A', '#22c55e']
  const available = palette.filter(c => !existingColors.includes(c))
  const pool = available.length ? available : palette
  return pool[Math.floor(Math.random() * pool.length)]
}

async function createOnlineRoom() {
  error.value = ''
  creatingRoom.value = true
  try {
    const payload = {
      gameType: 'IMPOSTER',
      displayName: onlineDisplayName.value.trim(),
      color: pickUnusedColor(),
      imposterShowCount: onlineShowImposterCount.value
    }
    if (onlineBoardMode.value === 'manual') {
      payload.gridIds = onlineChosenBoards.value
    } else {
      payload.randomGridCount = onlineNumBoards.value
    }
    onlineRoom.value = await api.createRoom(payload)
    activeRoom.save(onlineRoom.value.roomCode, 'IMPOSTER')
    stage.value = 'onlineLobby'
    startLobbyChannel()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke opprette rommet.')
  } finally {
    creatingRoom.value = false
  }
}

async function joinOnlineRoom(codeOverride) {
  error.value = ''
  joiningRoom.value = true
  try {
    const code = (codeOverride || joinCode.value).trim().toUpperCase()
    let existingColors = []
    try {
      const existing = await api.getRoom(code)
      existingColors = (existing.participants || []).map(p => p.color)
    } catch (e) {
      // if this pre-check fails, joining below will surface the real error (bad code, etc.)
    }
    onlineRoom.value = await api.joinRoom(code, {
      displayName: onlineDisplayName.value.trim(),
      color: pickUnusedColor(existingColors)
    })
    activeRoom.save(onlineRoom.value.roomCode, 'IMPOSTER')
    if (onlineRoom.value.status === 'IN_PROGRESS') {
      stage.value = 'onlineGame'
    } else {
      stage.value = 'onlineLobby'
      startLobbyChannel()
    }
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke bli med i rommet - sjekk koden og prøv igjen.')
    activeRoom.clear()
    savedRoomCode.value = ''
  } finally {
    joiningRoom.value = false
  }
}

// Applies a lobby update from either a push or a poll - shared so both do
// exactly the same thing (see createRoomChannel).
// A lobby broadcast is personalized (host/yourParticipantId) from whoever
// triggered it - joining as a guest broadcasts a DTO where isHost is false,
// which would be wrong applied blindly to the host's own tab. Every OTHER
// field (participants, status) is genuinely shared, so only those two need
// preserving from what this tab already knows about itself.
const lobbyStaleGuard = createStaleGuard()

function applyLobbyUpdate(updated) {
  lobbyStaleGuard.markApplied()
  const mine = onlineRoom.value
  onlineRoom.value = mine
    ? { ...updated, host: mine.host, yourParticipantId: mine.yourParticipantId }
    : updated
  if (updated.status === 'IN_PROGRESS') {
    stopLobbyChannel()
    stage.value = 'onlineGame'
  } else if (updated.status === 'WAITING' && stage.value === 'done') {
    // The host just restarted (see restartOnlineRoom) - every other player
    // sitting on the "Game over" screen, still subscribed to this same
    // lobby channel, gets dropped back into the lobby right along with them.
    stage.value = 'onlineLobby'
  }
}

async function pollLobby() {
  if (!onlineRoom.value) return
  const stillFresh = lobbyStaleGuard.begin()
  try {
    const updated = await api.getRoom(onlineRoom.value.roomCode)
    if (stillFresh()) applyLobbyUpdate(updated)
  } catch (e) {
    // a transient poll failure isn't worth surfacing - it'll succeed next tick
  }
}

function startLobbyChannel() {
  stopLobbyChannel()
  lobbyChannel = createRoomChannel(`/topic/rooms/${onlineRoom.value.roomCode}/lobby`, { poll: pollLobby, onMessage: applyLobbyUpdate })
  lobbyChannel.start()
}

function stopLobbyChannel() {
  if (lobbyChannel) {
    lobbyChannel.stop()
    lobbyChannel = null
  }
}

async function startOnlineRoom() {
  error.value = ''
  startingRoom.value = true
  try {
    await api.startRoom(onlineRoom.value.roomCode)
    stopLobbyChannel()
    stage.value = 'onlineGame'
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke starte spillet.')
  } finally {
    startingRoom.value = false
  }
}

function leaveLobby() {
  stopLobbyChannel()
  activeRoom.clear()
  resetOnline()
  stage.value = 'modeChoice'
}

function leaveGame() {
  activeRoom.clear()
  resetOnline()
  stage.value = 'modeChoice'
}

function resetOnline() {
  onlineRoom.value = null
  onlineChosenBoards.value = []
  onlineBoardMode.value = 'random'
  joinCode.value = ''
}

function onOnlineGameOver(scores) {
  activeRoom.clear()
  lastGameWasOnline.value = true
  finalScores.value = [...scores].sort((a, b) => a[1] - b[1]) // fewest imposter hits wins
  // Deliberately NOT resetOnline() here - the room stays around so "Play
  // again" can reuse the same code/lobby/participants, and re-subscribing to
  // the lobby channel is what lets every player (not just whoever clicks it)
  // see a restart happen live - see applyLobbyUpdate.
  startLobbyChannel()
  stage.value = 'done'
}

const restartingRoom = ref(false)
async function restartOnlineRoom() {
  if (!onlineRoom.value) return
  error.value = ''
  restartingRoom.value = true
  try {
    const dto = await api.restartRoom(onlineRoom.value.roomCode)
    applyLobbyUpdate(dto)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke starte spillet på nytt.')
  } finally {
    restartingRoom.value = false
  }
}

const savedRoomCode = ref('')
const rejoining = ref(false)
const route = useRoute()

onMounted(() => {
  // Arrived via /join?code=... (JoinGuestView.vue) - go straight into that
  // room instead of making them retype the code they already entered once.
  if (route.query.code) {
    stage.value = 'onlineJoin'
    joinOnlineRoom(String(route.query.code))
    return
  }
  savedRoomCode.value = activeRoom.get('IMPOSTER') || ''
})

// Clicking the "Imposter" nav tab while already on this page doesn't trigger
// any navigation event on its own, so it needs its own trigger to jump back to
// the very first screen - mid-game state (pass-and-play or online) is simply
// left behind, same as if the tab had been closed and reopened.
watch(() => navTrigger.state.imposter, () => {
  stopLobbyChannel()
  stage.value = 'modeChoice'
})

function dismissSavedRoom() {
  activeRoom.clear()
  savedRoomCode.value = ''
}

async function rejoinSavedRoom() {
  rejoining.value = true
  const code = savedRoomCode.value
  savedRoomCode.value = ''
  await joinOnlineRoom(code)
  rejoining.value = false
}
</script>

<style scoped>
.imp-count-option {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 520px;
  margin: 4px 0 20px;
  padding: 12px 14px;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  background: var(--ink-raised);
  cursor: pointer;
}
.imp-count-option input { width: auto; margin-top: 3px; accent-color: var(--primary); }
.imp-count-option span { display: flex; flex-direction: column; gap: 2px; }
.imp-count-option small { color: var(--text-dim); font-size: 0.82rem; }
</style>
