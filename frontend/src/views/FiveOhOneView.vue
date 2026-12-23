<template>
  <GameAccessGate game="501">
  <div>
    <div v-if="onlineRoom && (stage === 'onlineLobby' || stage === 'onlineGame')" style="display:flex; justify-content:flex-end; margin-bottom:8px;">
      <button class="btn btn-secondary btn-sm" @click="openPlayersModal">{{ $t('Administrer spillere') }}</button>
    </div>

    <template v-if="stage === 'modeChoice'">
      <h1>501</h1>
      <p class="page-subtitle">
        {{ $t('Start på 501, trekk fra verdien av kastet ditt, første som sjekker ut mellom 0 og -10 vinner. Dartregler gjelder - alt over 180, eller ett av de ni uoppnåelige utsjekktallene, gir null.') }}
      </p>
      <TipsModal id="fiveoone" :tips="getTips('fiveoone')" />

      <div v-if="error" class="banner error">{{ error }}</div>

      <div v-if="savedRoomCode" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill i gang i rom') }} <strong>{{ savedRoomCode }}</strong>.</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" :disabled="rejoining" @click="rejoinSavedRoom">
            {{ rejoining ? $t('Går inn igjen…') : $t('Gå inn igjen') }}
          </button>
          <button class="btn btn-secondary btn-sm" @click="dismissSavedRoom">{{ $t('Lukk§FiveOhOneViewT') }}</button>
        </div>
      </div>

      <div v-if="savedPassAndPlay" class="banner" style="background:rgb(var(--gold-rgb) / 0.1); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <span>{{ $t('Du har et spill der enheten sendes rundt, i gang.') }}</span>
        <div style="display:flex; gap:8px;">
          <button class="btn btn-primary btn-sm" @click="resumePassAndPlay">{{ $t('Fortsett§FiveOhOneViewT') }}</button>
          <button class="btn btn-secondary btn-sm" @click="dismissPassAndPlay">{{ $t('Lukk§FiveOhOneViewT') }}</button>
        </div>
      </div>

      <div class="game-landing-hero">
        <FiveOhOnePreview />

        <div class="mode-choice-row">
          <button class="mode-choice-card" @click="stage = 'category'">
            <h3>{{ $t('Samme enhet') }}</h3>
            <p>{{ $t('Send telefonen rundt - ett kast hver, frem og tilbake.') }}</p>
          </button>
          <button class="mode-choice-card" @click="stage = 'onlineChoice'">
            <h3>{{ $t('Spill på nett') }}</h3>
            <p>{{ $t('Du og én venn, hver på sin egen enhet med en felles romkode.') }}</p>
          </button>
        </div>
      </div>

      <details class="advanced-disclosure" style="margin-top:24px;">
        <summary>{{ $t('Usikker på hvordan det fungerer? Se et eksempel') }}</summary>
        <div style="margin-top:16px; padding:16px 20px; border:1px solid var(--border); border-radius: var(--radius-sm); background:rgb(var(--fg-rgb) / 0.06);">
          <p style="margin-top:0;">
            {{ $t('La oss si at kategorien er «Premier League-kamper». Du står på 501, og du søker etter en spiller - si en med') }} <strong>136</strong> {{ $t('kamper. Det er under 180 og ikke ett av de uoppnåelige tallene, så det gir full poengsum: du står nå på') }} <strong>365</strong>.
          </p>
          <p>
            {{ $t('Senere i spillet står du på') }} <strong>184</strong>{{ $t('. Du kaster en spiller med') }} <strong>212</strong>
            {{ $t('kamper - for høyt til å telle i dart (maks er 180), så det gir') }} <strong>{{ $t('null') }}</strong> {{ $t('og totalen din endres ikke. Et kast på akkurat') }} <strong>172</strong> {{ $t('ville også gitt null - det er ett av de ni tallene som ikke kan treffes med tre piler, utsjekksmessig.') }}
          </p>
          <p style="margin-bottom:0;">
            {{ $t('Når du er nær, si at du står på') }} <strong>8</strong> {{ $t('og du kaster en spiller med') }} <strong>15</strong> {{ $t('kamper - det ville tatt deg til') }} <strong>-7</strong>{{ $t(', forbi null men fortsatt innenfor -10-vinduet, så du lander trygt og er «i vinduet». Hvis du i stedet hadde kastet en verdi som tok deg under -10, er kastet bust - totalen din går tilbake til det den var før.') }}
          </p>
        </div>
      </details>
    </template>

    <template v-else-if="stage === 'category'">
      <h1>501</h1>
      <p class="page-subtitle">{{ $t('501 spilles kun én mot én, der enheten sendes rundt mellom kastene.') }}</p>

      <div v-if="error" class="banner error">{{ error }}</div>
      <LoadingSkeleton v-if="loading" />
      <div v-else-if="!categories.length" class="empty-state friendly">{{ $t('Ingen kategorier ennå - be en administrator legge til en.') }}</div>

      <template v-else>
        <button class="btn btn-secondary" style="margin-bottom:12px;" @click="randomCategory()">{{ $t('🎲 Velg en tilfeldig kategori') }}</button>
        <div class="saved-quiz-list">
          <div v-for="c in categories" :key="c.id" class="saved-quiz-row">
            <div class="saved-quiz-info">
              <div class="saved-quiz-title">{{ c.title }}</div>
              <div class="saved-quiz-meta">{{ c.entryCount }} {{ $t('oppføringer') }}<span v-if="c.description"> · {{ c.description }}</span></div>
            </div>
            <button class="btn btn-primary btn-sm" @click="chooseCategory(c.id)">{{ $t('Spill§FiveOhOneViewT') }}</button>
          </div>
        </div>
      </template>

      <button class="btn btn-secondary" style="margin-top:16px;" @click="stage = 'modeChoice'">{{ $t('← Tilbake') }}</button>
    </template>

    <template v-else-if="stage === 'setup'">
      <h1>501</h1>
      <p class="page-subtitle">{{ $t('501 spilles kun én mot én.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="field" style="display:flex; align-items:center; justify-content:space-between; gap:12px; flex-wrap:wrap;">
        <span>{{ $t('Kategori:') }} <strong>{{ chosenCategory?.title }}</strong></span>
        <button class="btn btn-secondary btn-sm" @click="randomCategory(chosenCategory?.id)">{{ $t('↻ Annen kategori') }}</button>
      </div>

      <PlayerSetup :players="setupPlayers" :min="2" :max="2" :colors="PLAYER_COLORS">
        <TurnTimerPicker v-model="turnSeconds" />
        <template #actions>
          <button class="btn btn-secondary" @click="stage = 'category'">{{ $t('← Tilbake') }}</button>
          <button class="btn btn-primary" :disabled="!bothNamed" @click="startGame">{{ $t('Start spillet') }}</button>
        </template>
      </PlayerSetup>
    </template>

    <template v-else-if="stage === 'onlineChoice'">
      <h1>{{ $t('Spill på nett') }}</h1>
      <p class="page-subtitle">{{ $t('Samme spill, ulike enheter - du og én venn, med en felles romkode.') }}</p>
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
        <label>{{ $t('Navnet ditt') }} <span class="picker-hint">{{ $t('vises for den andre spilleren') }}</span><input type="text" v-model="onlineDisplayName" :placeholder="$t('Navnet ditt')" /></label>
      </div>

      <div class="field">
        <label>{{ $t('Kategori') }}</label>
        <LoadingSkeleton v-if="loading" />
        <div v-else class="saved-quiz-list">
          <div v-for="c in categories" :key="c.id" class="saved-quiz-row">
            <div class="saved-quiz-info">
              <div class="saved-quiz-title">{{ c.title }}</div>
              <div class="saved-quiz-meta">{{ c.entryCount }} {{ $t('oppføringer') }}<span v-if="c.description"> · {{ c.description }}</span></div>
            </div>
            <button
              class="btn btn-sm"
              :class="onlineCategoryId === c.id ? 'btn-primary' : 'btn-secondary'"
              @click="onlineCategoryId = c.id"
            >{{ onlineCategoryId === c.id ? $t('Valgt ✓§FiveOhOneViewM') : $t('+ Velg§FiveOhOneViewM') }}</button>
          </div>
        </div>
      </div>

      <TurnTimerPicker v-model="onlineTurnSeconds" style="margin-bottom:16px;" />
      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="stage = 'onlineChoice'">{{ $t('← Tilbake') }}</button>
        <button class="btn btn-primary" :disabled="creatingRoom || !onlineDisplayName.trim() || !onlineCategoryId" @click="createOnlineRoom">
          {{ creatingRoom ? $t('Oppretter…') : $t('Opprett rom') }}
        </button>
      </div>
    </template>

    <template v-else-if="stage === 'onlineJoin'">
      <h1>{{ $t('Bli med i et rom') }}</h1>
      <div v-if="error" class="banner error">{{ error }}</div>
      <div class="field">
        <label>{{ $t('Navnet ditt') }} <span class="picker-hint">{{ $t('vises for den andre spilleren') }}</span><input type="text" v-model="onlineDisplayName" :placeholder="$t('Navnet ditt')" /></label>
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
      <p class="page-subtitle">{{ $t('Del denne koden med vennen din. Begge spillerne må bli med før verten starter.') }}</p>
      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="saved-quiz-list" style="max-width:420px;">
        <div v-for="p in onlineRoom?.participants || []" :key="p.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">
              <span style="display:inline-block; width:10px; height:10px; border-radius:50%; margin-right:6px;" :style="{ background: p.color }"></span>
              {{ p.displayName }}
            </div>
          </div>
          <span v-if="p.connected === false && p.id !== onlineRoom?.yourParticipantId" class="tag offline">{{ $t('Frakoblet§FiveOhOneViewT') }}</span>
            <span v-else class="tag" :style="{ background: 'rgb(var(--teal-rgb) / 0.15)', color: 'var(--teal)' }">{{ $t('I rommet') }}</span>
        </div>
      </div>

      <!-- Host only: the lobby never showed the category before, and only the host
           can change it (locked once the game starts). -->
      <div v-if="isHost && lobbyCategory" style="display:flex; align-items:center; justify-content:space-between; gap:12px; flex-wrap:wrap; max-width:420px; margin-top:16px;">
        <span>{{ $t('Kategori:') }} <strong>{{ lobbyCategory.title }}</strong></span>
        <button class="btn btn-secondary btn-sm" :disabled="changingCategory" @click="changeLobbyCategory">
          {{ changingCategory ? $t('Finner en ny…') : $t('↻ Annen kategori') }}
        </button>
      </div>

      <p style="color:var(--text-dim); font-size:0.9rem; margin-top:16px;">
        {{ (onlineRoom?.participants || []).length }} {{ $t('har blitt med · nøyaktig 2 trengs for å starte') }}
      </p>

      <div style="display:flex; gap:12px;">
        <button class="btn btn-secondary" @click="leaveLobby">{{ $t('← Forlat') }}</button>
        <InviteLinkButton v-if="onlineRoom" :room-code="onlineRoom.roomCode" />
        <button
          v-if="isHost"
          class="btn btn-primary"
          :disabled="(onlineRoom?.participants || []).length !== 2 || startingRoom"
          @click="startOnlineRoom"
        >{{ startingRoom ? $t('Starter…') : $t('Start spillet') }}</button>
        <span v-else style="color:var(--text-dim); align-self:center;">{{ $t('Venter på at verten skal starte…') }}</span>
      </div>
    </template>

    <OnlineFiveOhOneGame
      v-else-if="stage === 'onlineGame'"
      :room-code="onlineRoom?.roomCode"
      :your-participant-id="onlineRoom?.yourParticipantId"
      :is-host="isHost"
      @finished="onOnlineFinished"
      @restart="onOnlineRestart"
      @leave="leaveGame"
    />

    <FiveOhOneGame
      v-else-if="stage === 'game'"
      :category="chosenCategory"
      :players="playerNames"
      :colors="playerColorMap"
      :turn-seconds="turnSeconds"
      @game-over="onGameOver"
    />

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
import { PLAYER_COLORS } from '../composables/playerColor'
import TipsModal from '../components/TipsModal.vue'
import { getTips } from '../content/tips'
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch, reactive } from 'vue'
import { useRoute } from 'vue-router'
import api from '../services/api'
import { createRoomChannel, createStaleGuard } from '../composables/useRoomChannel'
import InviteLinkButton from '../components/InviteLinkButton.vue'
import auth from '../services/auth'
import activeRoom from '../services/activeRoom'
import passAndPlayState from '../services/passAndPlayState'
import TurnTimerPicker from '../components/TurnTimerPicker.vue'
import { normalizeTurnTimer } from '../composables/useTurnTimer'
import navTrigger from '../services/navTrigger'
import FiveOhOneGame from '../components/FiveOhOneGame.vue'
import OnlineFiveOhOneGame from '../components/OnlineFiveOhOneGame.vue'
import GameAccessGate from '../components/GameAccessGate.vue'
import RoomPlayersModal from '../components/RoomPlayersModal.vue'
import FiveOhOnePreview from '../components/previews/FiveOhOnePreview.vue'

const stage = ref('modeChoice')
const error = ref('')
const loading = ref(true)
const categories = ref([])
const chosenCategory = ref(null)
const playerNames = ref(['', ''])
const playerColorMap = ref({}) // name -> the colour picked in the setup, so the history and cards can tell players apart
const turnSeconds = ref(0) // per-turn timer, 0 = off

// The two names being typed ({ name, color }); playerNames is what the game was started with.
const setupPlayers = reactive([])
const bothNamed = computed(() => setupPlayers.length === 2 && setupPlayers.every(p => p.name.trim())
  && setupPlayers[0].name.trim().toLowerCase() !== setupPlayers[1].name.trim().toLowerCase())

onMounted(loadCategories)

const savedPassAndPlay = ref(null)
onMounted(() => {
  savedPassAndPlay.value = passAndPlayState.load('501')
})

function resumePassAndPlay() {
  const saved = savedPassAndPlay.value
  chosenCategory.value = saved.category
  playerNames.value = saved.players
  playerColorMap.value = saved.colors || {}
  turnSeconds.value = normalizeTurnTimer(saved.turnSeconds)
  stage.value = 'game'
}

function dismissPassAndPlay() {
  passAndPlayState.clear('501')
  passAndPlayState.clear('501-progress')
  savedPassAndPlay.value = null
}

async function loadCategories() {
  loading.value = true
  error.value = ''
  try {
    categories.value = await api.listFiveOhOneCategories()
  } catch (e) {
    error.value = _t('Kunne ikke laste kategorier.')
  } finally {
    loading.value = false
  }
}

async function chooseCategory(id) {
  error.value = ''
  try {
    chosenCategory.value = await api.getFiveOhOneCategory(id)
    stage.value = 'setup'
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste kategorien.')
  }
}

// Random pick from the already-loaded list - skips `excludeId` (the category
// currently chosen) so "different category" really is different.
async function randomCategory(excludeId = null) {
  const pool = categories.value.filter(c => c.id !== excludeId)
  if (!pool.length) {
    error.value = _t('Det finnes ingen andre kategorier å bytte til.')
    return
  }
  // favour categories an admin has written a version of in the chosen language (see TranslationResponseAdvice)
  const preferred = pool.filter(c => c.inYourLanguage)
  const from = preferred.length ? preferred : pool
  await chooseCategory(from[Math.floor(Math.random() * from.length)].id)
}

function startGame() {
  playerNames.value = setupPlayers.map(p => p.name.trim())
  playerColorMap.value = Object.fromEntries(setupPlayers.map(p => [p.name.trim(), p.color]))
  passAndPlayState.save('501', { category: chosenCategory.value, players: playerNames.value, colors: playerColorMap.value, turnSeconds: turnSeconds.value })
  savedPassAndPlay.value = passAndPlayState.load('501')
  stage.value = 'game'
}

function onGameOver() {
  api.recordGamePlayed('FIVE_O_ONE')
  passAndPlayState.clear('501')
  passAndPlayState.clear('501-progress')
  savedPassAndPlay.value = null
  lastGameWasOnline.value = false
  resetToStart()
}

function resetToStart() {
  chosenCategory.value = null
  playerNames.value = ['', '']
  stage.value = lastGameWasOnline.value ? 'modeChoice' : 'category'
}

// --- Online multiplayer ---
const onlineDisplayName = ref(auth.state.displayName || '')
const onlineTurnSeconds = ref(0) // the room's per-turn timer, 0 = off - the server owns each turn's deadline
const lastGameWasOnline = ref(false)
const onlineCategoryId = ref(null)
const joinCode = ref('')
const onlineRoom = ref(null)
const creatingRoom = ref(false)
const joiningRoom = ref(false)
const startingRoom = ref(false)
let lobbyChannel = null

const isHost = computed(() => !!onlineRoom.value?.host)

const lobbyCategory = ref(null)
const changingCategory = ref(false)

async function loadLobbyCategory() {
  if (!onlineRoom.value || !isHost.value) return
  try {
    lobbyCategory.value = await api.getFiveOhOneRoomCategory(onlineRoom.value.roomCode)
  } catch (e) {
    // nice-to-have display - the lobby works without it
  }
}

async function changeLobbyCategory() {
  changingCategory.value = true
  error.value = ''
  try {
    lobbyCategory.value = await api.rerollFiveOhOneRoomCategory(onlineRoom.value.roomCode)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke bytte kategori.')
  } finally {
    changingCategory.value = false
  }
}

watch(stage, (s) => {
  if (s === 'onlineLobby') loadLobbyCategory()
  else lobbyCategory.value = null
})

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
    onlineRoom.value = await api.createRoom({
      gameType: 'FIVE_O_ONE',
      displayName: onlineDisplayName.value.trim(),
      color: pickUnusedColor(),
      fiveOhOneCategoryId: onlineCategoryId.value,
      turnSeconds: onlineTurnSeconds.value
    })
    activeRoom.save(onlineRoom.value.roomCode, 'FIVE_O_ONE')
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
    activeRoom.save(onlineRoom.value.roomCode, 'FIVE_O_ONE')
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
  } else if (updated.status === 'WAITING' && stage.value === 'onlineGame') {
    // The host just restarted (see onOnlineRestart) - the other player,
    // still sitting on OnlineFiveOhOneGame.vue's own "Winner" screen but now
    // listening on this lobby channel too (see onOnlineFinished), gets
    // dropped back into the lobby right along with them.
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
  onlineCategoryId.value = null
  joinCode.value = ''
}

// 501 has never had a separate "done" stage the way the other online games
// do - the winner is already shown right inside OnlineFiveOhOneGame.vue's
// own screen, "Play again"/"Leave" included, so there's nothing to route to
// here. onOnlineFinished just starts listening for a restart (or someone
// leaving) while that screen is still showing; onOnlineRestart reacts to it
// (whether it's this tab's own host click, or a broadcast from the other
// player's) by dropping everyone back into the lobby, same room code intact.
function onOnlineFinished() {
  startLobbyChannel()
}

async function onOnlineRestart() {
  if (!onlineRoom.value) return
  error.value = ''
  try {
    const dto = isHost.value
      ? await api.restartRoom(onlineRoom.value.roomCode)
      : await api.getRoom(onlineRoom.value.roomCode)
    applyLobbyUpdate(dto)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke starte spillet på nytt.')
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
  savedRoomCode.value = activeRoom.get('FIVE_O_ONE') || ''
})

// Clicking the "501" nav tab while already on this page doesn't trigger any
// navigation event on its own, so it needs its own trigger to jump back to
// the very first screen - mid-game state (pass-and-play or online) is simply
// left behind, same as if the tab had been closed and reopened.
watch(() => navTrigger.state.fiveOhOne, () => {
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
