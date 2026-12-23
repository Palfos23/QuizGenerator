<template>
  <GameAccessGate game="bullseye">
  <div>
    <div v-if="onlineRoom && (stage === 'onlineLobby' || stage === 'onlineGame')" style="display:flex; justify-content:flex-end; margin-bottom:8px;">
      <button class="btn btn-secondary btn-sm" @click="openPlayersModal">{{ $t('Administrer spillere') }}</button>
    </div>

    <template v-if="stage === 'modeChoice'">
      <h1>Bullseye</h1>
      <p class="page-subtitle">
        {{ $t('Hver runde viser et måltall, for eksempel') }} <em>{{ $t('«13 mål i Premier League 2024/25»') }}</em>{{ $t('. Bytt på å nevne en spiller du tror er nær det - den som svarer lengst unna blir slått ut. Spillet fortsetter til én spiller er igjen.') }}
      </p>
      <TipsModal id="bullseye" :tips="getTips('bullseye')" />

      <div v-if="error" class="banner error">{{ error }}</div>

      <div v-if="savedRoomCode" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill i gang i rom') }} <strong>{{ savedRoomCode }}</strong>.</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" :disabled="rejoining" @click="rejoinSavedRoom">
            {{ rejoining ? $t('Går inn igjen…') : $t('Gå inn igjen') }}
          </button>
          <button class="btn btn-secondary btn-sm" @click="dismissSavedRoom">{{ $t('Lukk§BullseyeViewT') }}</button>
        </div>
      </div>

      <div v-if="savedPassAndPlay" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill der enheten sendes rundt, i gang.') }}</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" @click="resumePassAndPlay">{{ $t('Fortsett§BullseyeViewT') }}</button>
          <button class="btn btn-secondary btn-sm" @click="dismissPassAndPlay">{{ $t('Lukk§BullseyeViewT') }}</button>
        </div>
      </div>

      <div class="game-landing-hero">
        <BullseyePreview />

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
      <h1>Bullseye</h1>
      <p class="page-subtitle">
        {{ $t('En selskapsquiz der enheten sendes rundt. Hver runde viser et måltall - bytt på å nevne noen nær det, den lengst unna blir slått ut, til én spiller er igjen.') }}
      </p>

      <div v-if="error" class="banner error">{{ error }}</div>

      <PlayerSetup :players="setupPlayers" :min="2" :max="8" :colors="colorHexes" :hint="scoringMode === 'points' ? $t('{1} spillere gir {0} runde - alle er med hele veien.¦{1} spillere gir {0} runder - alle er med hele veien.', [roundsNeeded, setupPlayers.length]) : $t('{1} spillere gir {0} runde - én utslåing per runde.¦{1} spillere gir {0} runder - én utslåing per runde.', [roundsNeeded, setupPlayers.length])">
        <ChoicePills v-model="scoringMode" :label="$t('Spillemåte')" :options="scoringOptions" />
        <p class="picker-hint" style="margin:-4px 0 12px;">{{ scoringMode === 'points' ? $t(pointsRulesText) : $t(eliminationRulesText) }}</p>
        <TurnTimerPicker v-model="turnSeconds" style="margin-bottom:12px;" />
        <div v-if="bullseyeCategories.length" class="field">
          <label style="text-transform:none; font-weight:400; color:var(--text-dim); font-size:0.85rem;">
            {{ $t('Utelat kategorier du helst ikke vil ha spørsmål fra') }}
            <span class="picker-hint" v-if="excludeCategories.length">{{ excludeCategories.length }} {{ $t('utelatt') }}</span>
          </label>
          <div style="display:flex; gap:8px; flex-wrap:wrap; margin-top:6px;">
            <button
              v-for="c in bullseyeCategories"
              :key="c"
              type="button"
              class="team-chip"
              :class="{ active: excludeCategories.includes(c) }"
              @click="toggleExcludeCategory(excludeCategories, c)"
            >{{ c }}</button>
          </div>
        </div>
        <ChoicePills v-model="bullseyeMode" :label="$t('Hvordan skal spørsmålene velges?')" :options="[{ value: 'random', label: $t('Tilfeldig') }, { value: 'manual', label: $t('Velg selv') }]" />
        <template #actions>
          <button class="btn btn-secondary" @click="stage = 'modeChoice'">{{ $t('← Tilbake') }}</button>
          <button class="btn btn-primary" :disabled="!allNamed || duplicateNames || checkingPool" @click="goToQuestionChoice">{{ bullseyeMode === 'manual' ? $t('Velg spørsmål →') : $t('Start spillet') }}</button>
        </template>
      </PlayerSetup>
      <LoadingState v-if="checkingPool" full :message="$t('Stokker spørsmålene dine…')" :subtitle="$t('Første runde starter om et øyeblikk.')" />
    </template>

    <template v-else-if="stage === 'onlineChoice'">
      <h1>{{ $t('Spill på nett') }}</h1>
      <p class="page-subtitle">{{ $t('Samme spill, ulike enheter - del en romkode med venner i stedet for å sende én telefon rundt.') }}</p>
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
      <ChoicePills v-model="scoringMode" :label="$t('Spillemåte')" :options="scoringOptions" />
      <p class="page-subtitle">
        {{ scoringMode === 'points'
          ? $t('Antall runder settes når alle har blitt med og du starter spillet - én runde per spiller, og ingen ryker ut. Hver runde gir plasseringspoeng, og færrest poeng totalt vinner.')
          : $t('Antall runder settes når alle har blitt med og du starter spillet - én utslåing per runde, så det ender alltid med nøyaktig én spiller igjen.') }}
      </p>

      <TurnTimerPicker v-model="onlineTurnSeconds" style="margin-bottom:16px;" />
      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="stage = 'onlineChoice'">{{ $t('← Tilbake') }}</button>
        <button class="btn btn-primary" :disabled="creatingRoom || !onlineDisplayName.trim()" @click="createOnlineRoom">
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
      <p v-if="onlineRoom?.turnSeconds" class="picker-hint" style="margin:-4px 0 8px;">⏱ {{ $t('Timer per tur: {0} s', [onlineRoom.turnSeconds]) }}</p>
      <p class="page-subtitle">{{ $t('Del denne koden med vennene dine. Alle må bli med før verten starter.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>
      <div v-if="onlineRoom?.bullseyePointsMode" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); max-width:420px;">
        <strong>{{ $t('Uten utslåing') }}</strong> - {{ $t(pointsRulesText) }}
      </div>

      <div class="saved-quiz-list" style="max-width:420px;">
        <div v-for="p in onlineRoom?.participants || []" :key="p.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">
              <span style="display:inline-block; width:10px; height:10px; border-radius:50%; margin-right:6px;" :style="{ background: p.color }"></span>
              {{ p.displayName }}
            </div>
          </div>
          <span v-if="p.connected === false && p.id !== onlineRoom?.yourParticipantId" class="tag offline">{{ $t('Frakoblet§BullseyeViewT') }}</span>
            <span v-else class="tag" :style="{ background: 'rgb(var(--teal-rgb) / 0.15)', color: 'var(--teal)' }">{{ $t('I rommet') }}</span>
        </div>
      </div>

      <p style="color:var(--text-dim); font-size:0.9rem; margin-top:16px;">
        {{ (onlineRoom?.participants || []).length }} {{ $t('har blitt med ·') }}
        {{ (onlineRoom?.participants || []).length >= 2 ? (onlineRoom.participants.length - (onlineRoom.bullseyePointsMode ? 0 : 1)) + $t(' runde(r) hvis du starter nå') : $t('minst 2 trengs for å starte') }}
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

    <OnlineBullseyeGame
      v-else-if="stage === 'onlineGame'"
      :room-code="onlineRoom?.roomCode"
      :your-participant-id="onlineRoom?.yourParticipantId"
      :is-host="isHost"
      @game-over="onOnlineGameOver"
      @leave="leaveGame"
    />


    <template v-else-if="stage === 'pickQuestions'">
      <h1>{{ $t('Velg') }} {{ roundsNeeded }} {{ $t('spørsmål§BullseyeViewT') }}</h1>
      <p class="page-subtitle">{{ chosenQuestions.length }} / {{ roundsNeeded }} {{ $t('valgt§BullseyeViewT') }}</p>

      <LoadingState v-if="loadingQuestions" full />
      <div v-else-if="!availableQuestions.length" class="empty-state">{{ $t('Ingen spørsmål tilgjengelige ennå.') }}</div>

      <div v-else class="saved-quiz-list">
        <div v-for="q in availableQuestions" :key="q.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">{{ q.title }}</div>
            <div class="saved-quiz-meta">
              {{ sportLabel(q.sport) }} · {{ q.entryCount }} {{ $t('svar · «') }}{{ q.groupDigits === false ? q.targetValue : formatNumber(q.targetValue) }} {{ q.statLabel }}"
            </div>
          </div>
          <button
            class="btn btn-sm"
            :class="isChosenQuestion(q) ? 'btn-primary' : 'btn-secondary'"
            :disabled="!isChosenQuestion(q) && chosenQuestions.length >= roundsNeeded"
            @click="toggleChosenQuestion(q)"
          >{{ isChosenQuestion(q) ? $t('Valgt ✓§BullseyeViewM') : $t('+ Velg§BullseyeViewM') }}</button>
        </div>
      </div>

      <div class="board-picker-actions">
        <button class="btn btn-secondary" @click="stage = 'landing'">{{ $t('← Tilbake') }}</button>
        <button
          class="btn btn-primary"
          :class="{ 'btn-ready-pulse': chosenQuestions.length === roundsNeeded }"
          :disabled="chosenQuestions.length !== roundsNeeded"
          @click="startManualGame"
        >{{ chosenQuestions.length === roundsNeeded ? $t('Start spillet ✓ ({0}/{1})', [chosenQuestions.length, roundsNeeded]) : $t('Start spillet ({0}/{1})', [chosenQuestions.length, roundsNeeded]) }}</button>
      </div>
    </template>

    <BullseyeGame
      v-else-if="stage === 'game'"
      :players="setupPlayers"
      :exclude-categories="excludeCategories"
      :mode="gameMode"
      :questions="gameQuestions"
      :scoring="gameScoring"
      :turn-seconds="turnSeconds"
      @game-over="onGameOver"
    />

    <template v-else-if="stage === 'done'">
      <GameFinalResult :rows="finalRows" :lower-is-better="finalPointsMode" :mark-bad="!finalPointsMode" :unit="finalPointsMode ? $t('poeng') : ''">
        <p v-if="finalPointsMode" class="page-subtitle" style="margin:0 0 12px;">{{ $t('Færrest poeng vinner') }}</p>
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
        <button v-else class="btn btn-primary" @click="resetGame">{{ $t('Spill igjen') }}</button>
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
import PlayerSetup from '../components/PlayerSetup.vue'
import ChoicePills from '../components/ChoicePills.vue'
import TurnTimerPicker from '../components/TurnTimerPicker.vue'
import { normalizeTurnTimer } from '../composables/useTurnTimer'
import GameFinalResult from '../components/GameFinalResult.vue'
import TipsModal from '../components/TipsModal.vue'
import { getTips } from '../content/tips'
import { t as _t } from '../i18n'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '../services/api'
import { formatNumber, sportLabel } from '../constants'
import { createRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import InviteLinkButton from '../components/InviteLinkButton.vue'
import auth from '../services/auth'
import activeRoom from '../services/activeRoom'
import passAndPlayState from '../services/passAndPlayState'
import navTrigger from '../services/navTrigger'
import BullseyeGame from '../components/BullseyeGame.vue'
import OnlineBullseyeGame from '../components/OnlineBullseyeGame.vue'
import LoadingState from '../components/LoadingState.vue'
import GameAccessGate from '../components/GameAccessGate.vue'
import RoomPlayersModal from '../components/RoomPlayersModal.vue'
import BullseyePreview from '../components/previews/BullseyePreview.vue'

const colorOptions = [
  { hex: '#4f46e5', name: 'Indigo' },
  { hex: '#7C7CFC', name: _t('Lys indigo') },
  { hex: '#F22C05', name: _t('Rød') },
  { hex: '#F2BB05', name: _t('Gul') },
  { hex: '#032E8A', name: _t('Blå') },
  { hex: '#05D6F2', name: _t('Lyseblå') },
  { hex: '#f43f5e', name: _t('Rosa') },
  { hex: '#5D038A', name: _t('Lilla') }
]
const colorHexes = colorOptions.map(c => c.hex)

const stage = ref('modeChoice')
const error = ref('')
const setupPlayers = reactive([])
const finalScores = ref([])
const checkingPool = ref(false)
const bullseyeCategories = ref([])
const excludeCategories = ref([])
const bullseyeMode = ref('random') // 'random' | 'manual'
const availableQuestions = ref([])
const loadingQuestions = ref(false)
const chosenQuestions = ref([])
const gameMode = ref('random')
const gameQuestions = ref([])
// 'elimination' (default, the classic game: farthest off is out, N-1 rounds) or 'points' (nobody's out,
// one round per player, placement points each round, fewest points wins) - see BullseyeGame's scoring prop.
const scoringMode = ref('elimination')
const gameScoring = ref('elimination')
const turnSeconds = ref(0) // per-turn timer, 0 = off
const scoringOptions = [
  { value: 'elimination', label: _t('Med utslåing') },
  { value: 'points', label: _t('Uten utslåing') }
]
const eliminationRulesText = 'Den som er lengst unna ryker ut hver runde, til én spiller er igjen.'
const pointsRulesText = 'Ingen ryker ut. Hver runde gir plasseringspoeng: 1 for nærmest, 2 for nest nærmest, og så videre. Lik avstand gir delt plassering. Færrest poeng totalt vinner.'
const roundsNeeded = computed(() => scoringMode.value === 'points' ? setupPlayers.length : setupPlayers.length - 1)

function toggleExcludeCategory(list, name) {
  const idx = list.indexOf(name)
  if (idx === -1) list.push(name)
  else list.splice(idx, 1)
}

const savedPassAndPlay = ref(null)
onMounted(() => {
  savedPassAndPlay.value = passAndPlayState.load('bullseye')
  api.fetchBullseyeCategories().then(cats => { bullseyeCategories.value = cats }).catch(() => {})
})

function resumePassAndPlay() {
  const saved = savedPassAndPlay.value
  setupPlayers.length = 0
  saved.players.forEach(p => setupPlayers.push(p))
  excludeCategories.value = saved.excludeCategories || []
  gameMode.value = saved.mode || 'random'
  gameScoring.value = saved.scoring || 'elimination'
  gameQuestions.value = saved.gameQuestions || []
  turnSeconds.value = normalizeTurnTimer(saved.turnSeconds)
  stage.value = 'game'
}

function dismissPassAndPlay() {
  passAndPlayState.clear('bullseye')
  passAndPlayState.clear('bullseye-progress')
  savedPassAndPlay.value = null
}



const allNamed = computed(() => setupPlayers.every(p => p.name.trim().length > 0))
const duplicateNames = computed(() => {
  const names = setupPlayers.map(p => p.name.trim().toLowerCase()).filter(n => n.length > 0)
  return names.some((n, i) => names.indexOf(n) !== i)
})

async function goToQuestionChoice() {
  error.value = ''
  if (bullseyeMode.value === 'random') {
    // Questions are picked one round at a time as the game is played (see
    // BullseyeGame's own round-choice screen), not resolved up front - this
    // just checks there's actually enough of a pool to draw from at all.
    let poolSize = 0
    let accessError = ''
    checkingPool.value = true
    try {
      poolSize = (await api.getBattleEligibleBullseyeQuestions(excludeCategories.value)).length
    } catch (e) {
      accessError = e.response?.data?.message || ''
    } finally {
      checkingPool.value = false
    }
    if (accessError) {
      error.value = accessError
      stage.value = 'landing'
      return
    }
    if (poolSize < roundsNeeded.value) {
      const reason = excludeCategories.value.length
        ? _t('Prøv å utelate færre kategorier, eller be en administrator legge til flere Bullseye-spørsmål.')
        : _t('Be en administrator legge til flere Bullseye-spørsmål.')
      error.value = _t('Fant bare {0} spørsmål - trenger minst {1} for {2} spillere. {3}', [poolSize, roundsNeeded.value, setupPlayers.length, reason])
      stage.value = 'landing'
      return
    }
    gameMode.value = 'random'
    gameScoring.value = scoringMode.value
    gameQuestions.value = []
    passAndPlayState.save('bullseye', { mode: 'random', scoring: scoringMode.value, turnSeconds: turnSeconds.value, players: [...setupPlayers], excludeCategories: [...excludeCategories.value] })
    savedPassAndPlay.value = passAndPlayState.load('bullseye')
    stage.value = 'game'
  } else {
    chosenQuestions.value = []
    stage.value = 'pickQuestions'
    await loadAvailableQuestions()
  }
}

async function loadAvailableQuestions() {
  loadingQuestions.value = true
  try {
    availableQuestions.value = await api.getBattleEligibleBullseyeQuestions(excludeCategories.value)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste spørsmål.')
  } finally {
    loadingQuestions.value = false
  }
}

function isChosenQuestion(q) {
  return chosenQuestions.value.some(c => c.id === q.id)
}
function toggleChosenQuestion(q) {
  if (isChosenQuestion(q)) {
    chosenQuestions.value = chosenQuestions.value.filter(c => c.id !== q.id)
  } else if (chosenQuestions.value.length < roundsNeeded.value) {
    chosenQuestions.value.push(q)
  }
}

function startManualGame() {
  gameMode.value = 'manual'
  gameScoring.value = scoringMode.value
  gameQuestions.value = chosenQuestions.value
  passAndPlayState.save('bullseye', {
    mode: 'manual', scoring: scoringMode.value, turnSeconds: turnSeconds.value, gameQuestions: gameQuestions.value,
    players: [...setupPlayers], excludeCategories: [...excludeCategories.value]
  })
  savedPassAndPlay.value = passAndPlayState.load('bullseye')
  stage.value = 'game'
}

// Points variant: fewest placement points wins, so lowest first.
const finalPointsMode = ref(false)
const sortedScores = computed(() => [...finalScores.value].sort((a, b) => finalPointsMode.value ? a[1] - b[1] : b[1] - a[1]))
// [name, score, colour?] best first - online games bring each player's own colour; pass-and-play uses the seat's.
const finalRows = computed(() => sortedScores.value.map(([name, value, color]) => ({ key: name, name, value, color: color || setupPlayers.find(p => p.name === name)?.color })))

const lastGameWasOnline = ref(false)
const restartingRoom = ref(false)

function onGameOver(scores, meta) {
  lastGameWasOnline.value = false
  finalPointsMode.value = !!meta?.pointsMode
  api.recordGamePlayed('BULLSEYE')
  passAndPlayState.clear('bullseye')
  passAndPlayState.clear('bullseye-progress')
  savedPassAndPlay.value = null
  finalScores.value = scores
  stage.value = 'done'
}

function resetGame() {
  passAndPlayState.clear('bullseye')
  passAndPlayState.clear('bullseye-progress')
  savedPassAndPlay.value = null
  finalScores.value = []
  stage.value = 'modeChoice'
}

// --- Online multiplayer ---
const onlineDisplayName = ref(auth.state.displayName || '')
const onlineTurnSeconds = ref(0) // the room's per-turn timer, 0 = off - the server owns each turn's deadline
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

// Colors are auto-assigned (no picker) - picks one not already in use by
// another participant in the room, same convention every online game's view
// already uses.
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
    onlineRoom.value = await api.createRoom({
      gameType: 'BULLSEYE',
      displayName: onlineDisplayName.value.trim(),
      color: pickUnusedColor(),
      bullseyePointsMode: scoringMode.value === 'points',
      turnSeconds: onlineTurnSeconds.value
    })
    activeRoom.save(onlineRoom.value.roomCode, 'BULLSEYE')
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
    activeRoom.save(onlineRoom.value.roomCode, 'BULLSEYE')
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
  joinCode.value = ''
}

// Server already records the completed game (see BullseyeOnlineService.nextRound),
// so unlike onGameOver above, this doesn't also call api.recordGamePlayed - that
// would double-count it.
function onOnlineGameOver(scores, meta) {
  lastGameWasOnline.value = true
  finalPointsMode.value = !!meta?.pointsMode
  activeRoom.clear()
  finalScores.value = scores
  // Deliberately NOT resetOnline() here - the room (and onlineRoom itself)
  // stays around so "Play again" below can reuse the same code/lobby/
  // participants instead of everyone having to leave and re-share a new
  // one. The game's own state channel already stopped itself on finishing;
  // re-subscribing to the LOBBY channel here is what lets every player -
  // not just whoever clicks "Play again" - see the restart happen live and
  // get dropped back into the lobby automatically (see applyLobbyUpdate).
  startLobbyChannel()
  stage.value = 'done'
}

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
  savedRoomCode.value = activeRoom.get('BULLSEYE') || ''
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

// Clicking the "Bullseye" nav tab while already on this page doesn't trigger
// any navigation event on its own, so it needs its own trigger to jump back to
// the very first screen - same as every other pass-and-play game.
watch(() => navTrigger.state.bullseye, () => {
  stopLobbyChannel()
  stage.value = 'modeChoice'
})
</script>
