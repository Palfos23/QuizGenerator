<template>
  <div>
    <LoadingState v-if="loadingChoices" :message="$t('Laster spørsmålsvalg…')" full />

    <div v-else-if="roundChoices.length" class="tension-choice-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
        {{ $t('Runde') }} {{ roundIndex + 1 }} / {{ totalRounds }}
      </div>
      <h2 style="margin:0 0 24px;"><strong style="color:var(--gold);">{{ rotatedActivePlayers[0]?.name }}</strong>{{ $t(', velg et spørsmål') }}</h2>
      <div class="tension-choice-grid">
        <button v-for="q in roundChoices" :key="q.id" class="tension-choice-card" @click="chooseQuestion(q)">
          <strong>{{ formatQuestionTarget(q) }} {{ q.statLabel }}</strong>
          <div style="color:var(--text-dim); font-size:0.85rem; margin-top:4px; font-weight:400;">
            {{ sportLabel(q.sport) }} · {{ q.entryCount }} {{ $t('mulige svar') }}
          </div>
        </button>
      </div>
      <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="rerolling" @click="rerollChoices">
        {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre spørsmål') }}
      </button>
    </div>

    <LoadingState v-else-if="loading" :message="$t('Laster spørsmålet…')" full />

    <div v-else-if="!roundState" class="empty-state">
      <p>{{ $t('Kunne ikke laste denne runden.') }}</p>
      <button class="btn btn-primary" @click="loadRoundChoices">{{ $t('Prøv igjen') }}</button>
    </div>

    <template v-else>
      <div class="grid-status-bar">
        <div class="grid-progress" style="text-align:center; width:100%;">{{ $t('Runde') }} {{ roundIndex + 1 }} / {{ totalRounds }}</div>
        <div style="color:var(--text-dim); font-size:0.85rem; text-align:center; width:100%;">{{ sportLabel(roundState.sport) }}</div>
      </div>

      <h1 style="text-align:center; margin:6px 0 20px;">{{ fmt(roundState.targetValue) }} {{ roundState.statLabel }}</h1>
      <p v-if="lastUpdatedLabel" style="color:var(--text-dim); font-size:0.75rem; text-align:center; margin:-14px 0 20px;">{{ lastUpdatedLabel }}</p>

      <div class="mp-player-row">
        <div
          v-for="p in activePlayers"
          :key="p.name"
          class="mp-player-card"
          :class="{ 'active-turn': p.name === currentTurnPlayerName && !allAnswered, 'bullseye-just-eliminated': justEliminatedName === p.name }"
          :style="{ borderColor: p.color }"
        >
          <strong>{{ p.name }}</strong>
          <div v-if="pointsMode" style="color:var(--text-dim); font-size:0.78rem;">{{ $t('{0} poeng¦{0} poeng', [totals[p.name] || 0]) }}</div>
          <div class="tension-player-answer">{{ timedOutFor(p.name) ? $t('⏱ Tiden ute') : (answerTextFor(p.name) || $t('— venter —')) }}</div>
        </div>
      </div>

      <div v-if="!revealed" style="text-align:center; margin:8px 0 0;">
        <p style="color:var(--gold); font-weight:600;">
          {{ $t('{0} sin tur - velg et navn', [currentTurnPlayerName]) }}
        </p>
      </div>

      <div v-if="revealed" class="tension-answers-panel" style="margin:16px auto 0;">
        <h3 style="text-align:center; margin-top:0;">{{ $t('Svar§BullseyeGameT') }}</h3>

        <BullseyeReveal
          :target="roundState.targetValue"
          :results="revealResults"
          :reveal-count="revealIndex"
          :truth="revealTruth"
          :show-truth="showTruth"
          :fmt="fmt"
        />

        <div v-if="pointsMode && readyForNextRound" class="bullseye-standings">
          <h3 style="text-align:center; margin:16px 0 0;">{{ $t('Stilling') }}</h3>
          <p style="text-align:center; color:var(--text-dim); font-size:0.85rem; margin:2px 0 0;">{{ $t('Færrest poeng vinner') }}</p>
          <ScoreSquares :rows="standingRows" lower-is-better :mark-bad="false" :unit="$t('poeng')" />
        </div>

        <div style="text-align:center; margin-top:16px;">
          <button v-if="revealIndex < rankedAnswers.length" class="btn btn-secondary" @click="skipReveal">
            {{ $t('Hopp over avsløringen') }}
          </button>
          <button v-else-if="readyForNextRound" class="btn btn-primary" @click="nextRound">
            {{ isLastRound ? $t('Fullfør spillet') : $t('Neste runde') }}
          </button>
        </div>
      </div>
    </template>

    <TurnTimer
      v-if="turnSeconds"
      :seconds="turnSeconds"
      :running="answering"
      :turn-key="`${roundIndex}-${roundAnswers.length}`"
      :label="currentTurnPlayerName"
      @expire="onTurnTimeout"
    />

    <BullseyeAnswerModal
      v-if="answering"
      :current-player="currentTurnPlayerName"
      :target-value="roundState.targetValue"
      :stat-label="roundState.statLabel"
      :group-digits="roundState.groupDigits !== false"
      :entries="roundState.entries"
      :answered-players="roundAnswers.map(a => a.player)"
      :all-players="rotatedActivePlayers.map(p => p.name)"
      :used-names="roundAnswers.map(a => a.name)"
      @submit="submitAnswer"
    />
  </div>
</template>

<script setup>
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import passAndPlayState from '../services/passAndPlayState'
import BullseyeReveal from './BullseyeReveal.vue'
import { formatNumber, sportLabel, formatLastUpdated } from '../constants'
import { sharedRanks } from '../composables/sharedRanks'
import BullseyeAnswerModal from './BullseyeAnswerModal.vue'
import LoadingState from './LoadingState.vue'
import ScoreSquares from './ScoreSquares.vue'
import TurnTimer from './TurnTimer.vue'

const props = defineProps({
  players: { type: Array, required: true }, // [{ name, color }]
  excludeCategories: { type: Array, default: () => [] },
  mode: { type: String, default: 'random' }, // 'random' | 'manual'
  questions: { type: Array, default: () => [] }, // pre-chosen, mode === 'manual' only - one per round, in order
  // 'elimination': farthest off is out each round, N-1 rounds. 'points': nobody's out, one round per
  // player, placement points each round (1 for closest; equal distances share the better place: 1, 2, 2, 4),
  // fewest points in total wins.
  scoring: { type: String, default: 'elimination' },
  turnSeconds: { type: Number, default: 0 } // per-turn timer, 0 = off
})
const emit = defineEmits(['gameOver'])

const activePlayers = ref([...props.players])
const roundIndex = ref(0)
const pointsMode = computed(() => props.scoring === 'points')
const totalRounds = computed(() => pointsMode.value ? props.players.length : props.players.length - 1)
const totals = ref({}) // points mode: name -> placement points from every finished round
const isLastRound = computed(() => pointsMode.value ? roundIndex.value + 1 >= totalRounds.value : activePlayers.value.length <= 2)
const chosenQuestions = ref([]) // [{id}] used so far this game, for excludeIds
const roundChoices = ref([])
const loadingChoices = ref(false)
const loading = ref(true)
const roundState = ref(null)
const lastUpdatedLabel = computed(() => formatLastUpdated(roundState.value?.updatedAt))
const roundAnswers = ref([]) // [{ player, name }] push order = submission order
const currentTurnIdx = ref(0)
const revealed = ref(false)
const revealIndex = ref(0)
const eliminationOrder = ref([]) // player names, in elimination order across the whole game
const justEliminatedName = ref(null)
const readyForNextRound = ref(false)
const eliminating = ref(false) // true only while the elimination flourish is playing
const justSafeName = ref(null) // the closer of the final two, once revealed
const showTruth = ref(false) // gates the "🎯 Bullseye" answer-key callout until the whole reveal sequence has played out

const rotatedActivePlayers = computed(() => {
  const shift = roundIndex.value % activePlayers.value.length
  return [...activePlayers.value.slice(shift), ...activePlayers.value.slice(0, shift)]
})

const allAnswered = computed(() => roundAnswers.value.length === rotatedActivePlayers.value.length)
const currentTurnPlayerName = computed(() => rotatedActivePlayers.value[currentTurnIdx.value]?.name || '')

function answerTextFor(name) {
  return roundAnswers.value.find(a => a.player === name)?.name
}

const answering = computed(() => !!roundState.value && !allAnswered.value && !revealed.value)

function timedOutFor(player) {
  return !!roundAnswers.value.find(a => a.player === player)?.timedOut
}

// Time's up = no name at all: it matches nothing in the answer key, so it counts as a value of 0 -
// the same as any name that isn't in the pool (usually far off, and in elimination the likely one out).
function onTurnTimeout() {
  if (answering.value) submitAnswer('', true)
}

function submitAnswer(name, timedOut = false) {
  roundAnswers.value.push({ player: currentTurnPlayerName.value, name, ...(timedOut ? { timedOut: true } : {}) })
  currentTurnIdx.value = currentTurnIdx.value + 1 < rotatedActivePlayers.value.length ? currentTurnIdx.value + 1 : 0
}

// Case-insensitive exact-name match against the round's authored answer key -
// an unmatched name (including anything typed that isn't in the pool at all,
// or a subject only present because the question is in "auto pool" mode, with
// no authored value of their own) resolves to a stat value of 0, same as the
// rest of the app's free-text guess handling. Closest-first so the reveal
// builds toward who's eliminated.
const rankedAnswers = computed(() => {
  if (!roundState.value) return []
  return roundAnswers.value.map((a, i) => {
    const matched = roundState.value.entries.find(e => e.athleteName.toLowerCase() === a.name.trim().toLowerCase())
    const statValue = matched && matched.statValue !== null ? matched.statValue : 0
    return { ...a, submissionIndex: i, statValue, distance: Math.abs(statValue - roundState.value.targetValue) }
  }).sort((x, y) => x.distance - y.distance || x.submissionIndex - y.submissionIndex)
})

// Scales each row's distance bar relative to the worst distance this round,
// so the bars read as a relative comparison ("who's closest") rather than an
// absolute, hard-to-judge number - a dead-on guess renders as an empty bar.
// The same answers in the shape the shared reveal takes (see BullseyeReveal.vue).
const revealResults = computed(() => rankedAnswers.value.map(a => ({
  key: a.player, player: a.player, guess: a.timedOut ? _t('⏱ Tiden ute') : a.name, statValue: a.statValue, distance: a.distance,
  eliminated: a.player === eliminatedThisRound.value?.player,
  placement: pointsMode.value ? roundPlacements.value[a.player] : undefined
})))

// Points mode: this round's shared place per player (= the points it scores). rankedAnswers is already
// closest first; an equal distance shares the place before it, the next one skips ahead (1, 2, 2, 4).
const roundPlacements = computed(() => {
  const out = {}
  const ranks = sharedRanks(rankedAnswers.value, a => a.distance)
  rankedAnswers.value.forEach((a, i) => { out[a.player] = ranks[i] })
  return out
})

// Standings once the round is revealed, this round's points included - fewest first.
const standingRows = computed(() => props.players
  .map(p => {
    const delta = roundPlacements.value[p.name] || 0
    return { key: p.name, name: p.name, color: p.color, value: (totals.value[p.name] || 0) + delta, delta }
  })
  .sort((a, b) => a.value - b.value))
const revealTruth = computed(() => bullseyeAnswersWithFoundState.value.map(e => ({
  key: e.athleteId ?? e.athleteName, name: e.athleteName, statValue: e.statValue, distance: e.distance, foundBy: e.foundBy
})))

// Farthest off is eliminated; ties broken by whoever answered earliest this
// round - keeps exactly one elimination per round.
const eliminatedThisRound = computed(() => {
  if (pointsMode.value || !rankedAnswers.value.length) return null
  return [...rankedAnswers.value].sort((a, b) => b.distance - a.distance || a.submissionIndex - b.submissionIndex)[0]
})

// The actual best possible answer(s) in the whole pool - not just among what
// players guessed - so the reveal shows what the "bullseye" really was, not
// only how close each player's own pick landed. Ties (e.g. two athletes both
// on exactly the target) are all shown together.
const bullseyeAnswers = computed(() => {
  if (!roundState.value) return []
  const valued = roundState.value.entries.filter(e => e.statValue !== null)
  if (!valued.length) return []
  const withDistance = valued.map(e => ({ ...e, distance: Math.abs(e.statValue - roundState.value.targetValue) }))
  const minDistance = Math.min(...withDistance.map(e => e.distance))
  return withDistance.filter(e => e.distance === minDistance)
})

// Same list, annotated with who (if anyone) actually guessed each real
// answer this round - the Bullseye equivalent of Grid/XI Battle's "unfound
// tiles" recap, since there's no fixed board here, just a target value.
const bullseyeAnswersWithFoundState = computed(() =>
  bullseyeAnswers.value.map(e => ({
    ...e,
    foundBy: roundAnswers.value.find(a => a.name.trim().toLowerCase() === e.athleteName.toLowerCase())?.player || null
  }))
)

// A year (1798) digit-grouped into "1 798" reads as wrong, not just odd - see
// BullseyeQuestion.groupDigits. roundState/each choice q carries its own flag
// (a population question and a year question can both be in the same pool),
// so every number shown for this round routes through here rather than
// calling formatNumber directly. Falls back to grouped when the flag is
// missing entirely (an older cached client, or a value genuinely absent)
// rather than un-grouping by default, matching the DB column's own default.
function fmt(n) {
  if (n === null || n === undefined) return n
  return roundState.value && roundState.value.groupDigits === false ? String(n) : formatNumber(n)
}
function formatQuestionTarget(q) {
  return q.groupDigits === false ? String(q.targetValue) : formatNumber(q.targetValue)
}

// As soon as the last player has answered, the reveal (and its number line) is up - no countdown first.
watch([roundAnswers, revealed], () => {
  if (allAnswered.value && !revealed.value) reveal()
}, { deep: true })

function reveal() {
  revealed.value = true
  revealIndex.value = 0
  eliminating.value = false
  justSafeName.value = null
  showTruth.value = false
  scheduleReveal()
}

// Reveal pacing: closest-first, one at a time, same order the user asked for
// ("reveal the one that is closest... then the next closest, and so on").
// The last two at the same pace, then the "safe" player, then the elimination
// itself, held long enough for the .bullseye-just-eliminated card animation to
// play out before moving on. (There used to be a drumroll pause before these two.)
const REVEAL_STEP_MS = 2400
const SAFE_BEAT_MS = 1800
const ELIMINATION_HOLD_MS = 2200

let revealTimer = null
function scheduleReveal() {
  clearTimeout(revealTimer)
  const total = rankedAnswers.value.length
  const remaining = total - revealIndex.value

  if (remaining <= 0) {
    finishReveal()
    return
  }

  // Nobody's out in the points variant - no safe/eliminated flourish, just one answer at a time.
  if (pointsMode.value) {
    revealTimer = setTimeout(() => {
      revealIndex.value += 1
      scheduleReveal()
    }, REVEAL_STEP_MS)
    return
  }

  if (remaining >= 3) {
    revealTimer = setTimeout(() => {
      revealIndex.value += 1
      scheduleReveal()
    }, REVEAL_STEP_MS)
    return
  }

  if (remaining === 2) {
    revealTimer = setTimeout(() => {
      revealIndex.value += 1
      justSafeName.value = rankedAnswers.value[revealIndex.value - 1]?.player || null
      revealTimer = setTimeout(() => {
        eliminating.value = true
        justEliminatedName.value = eliminatedThisRound.value?.player || null
        revealIndex.value += 1
        revealTimer = setTimeout(() => {
          eliminating.value = false
          finishReveal()
        }, ELIMINATION_HOLD_MS)
      }, SAFE_BEAT_MS)
    }, REVEAL_STEP_MS)
    return
  }

  // Defensive fallback - not reachable in practice, since every round has at
  // least 2 active players and the branch above always consumes the last two
  // together.
  revealTimer = setTimeout(() => {
    justEliminatedName.value = eliminatedThisRound.value?.player || null
    revealIndex.value += 1
    finishReveal()
  }, REVEAL_STEP_MS)
}

function skipReveal() {
  clearTimeout(revealTimer)
  revealIndex.value = rankedAnswers.value.length
  eliminating.value = false
  justSafeName.value = rankedAnswers.value.length >= 2 ? rankedAnswers.value[rankedAnswers.value.length - 2]?.player : null
  justEliminatedName.value = eliminatedThisRound.value?.player || null
  finishReveal()
}

function finishReveal() {
  showTruth.value = true
  readyForNextRound.value = true
}

function buildFinalScores() {
  const n = props.players.length
  return props.players.map(p => {
    const round = eliminationOrder.value.indexOf(p.name) + 1 // 0 = never eliminated = winner
    return [p.name, round === 0 ? n : round]
  })
}

function nextRound() {
  if (pointsMode.value) {
    const next = { ...totals.value }
    Object.entries(roundPlacements.value).forEach(([name, pts]) => { next[name] = (next[name] || 0) + pts })
    totals.value = next
    showTruth.value = false
    if (roundIndex.value + 1 >= totalRounds.value) {
      emit('gameOver', props.players.map(p => [p.name, totals.value[p.name] || 0]), { pointsMode: true })
      return
    }
    roundIndex.value += 1
    roundAnswers.value = []
    revealed.value = false
    revealIndex.value = 0
    currentTurnIdx.value = 0
    readyForNextRound.value = false
    roundState.value = null
    startRound()
    return
  }

  const eliminatedName = eliminatedThisRound.value?.player
  if (eliminatedName) {
    eliminationOrder.value = [...eliminationOrder.value, eliminatedName]
    activePlayers.value = activePlayers.value.filter(p => p.name !== eliminatedName)
  }
  justEliminatedName.value = null
  justSafeName.value = null
  showTruth.value = false

  if (activePlayers.value.length <= 1) {
    emit('gameOver', buildFinalScores())
    return
  }

  roundIndex.value += 1
  roundAnswers.value = []
  revealed.value = false
  revealIndex.value = 0
  currentTurnIdx.value = 0
  readyForNextRound.value = false
  roundState.value = null
  startRound()
}

// mode === 'manual': the whole question sequence was already chosen up front
// (see BullseyeView.vue's pickQuestions stage) - no round-choice picker at
// all, just load this round's pre-picked question directly. mode === 'random'
// keeps the existing choose-one-of-3 flow unchanged.
function startRound() {
  if (props.mode === 'manual') {
    const q = props.questions[roundIndex.value]
    if (q) loadRoundState(q.id)
  } else {
    loadRoundChoices()
  }
}

async function loadRoundChoices() {
  loadingChoices.value = true
  try {
    roundChoices.value = await api.fetchBullseyeBattleRoundChoices(3, chosenQuestions.value.map(q => q.id), props.excludeCategories)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste neste runde - prøv igjen.'), 'error')
  } finally {
    loadingChoices.value = false
  }
}

// Swaps the 3 offered questions for 3 others - the ones on screen are excluded so
// they can't come straight back. If nothing else is left, the current choices stay.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  try {
    const exclude = [...chosenQuestions.value.map(q => q.id), ...roundChoices.value.map(q => q.id)]
    const fresh = await api.fetchBullseyeBattleRoundChoices(3, exclude, props.excludeCategories)
    if (fresh.length) {
      roundChoices.value = fresh
    } else {
      toast.show(_t('Ingen andre spørsmål igjen å vise.'), 'error')
    }
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste andre spørsmål - prøv igjen.'), 'error')
  } finally {
    rerolling.value = false
  }
}

function chooseQuestion(q) {
  chosenQuestions.value = [...chosenQuestions.value, q]
  roundChoices.value = []
  loadRoundState(q.id)
}

async function loadRoundState(id) {
  loading.value = true
  try {
    roundState.value = await api.getMultiplayerBullseyeStart(id)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste dette spørsmålet - prøv igjen.'), 'error')
  } finally {
    loading.value = false
  }
}

function progressIdentity() {
  return { playerNames: props.players.map(p => p.name), scoring: props.scoring }
}

function identityMatches(saved) {
  return JSON.stringify(saved.playerNames) === JSON.stringify(progressIdentity().playerNames)
    && (saved.scoring || 'elimination') === props.scoring
}

function saveProgress() {
  passAndPlayState.save('bullseye-progress', {
    ...progressIdentity(),
    activePlayerNames: activePlayers.value.map(p => p.name),
    roundIndex: roundIndex.value,
    eliminationOrder: eliminationOrder.value,
    totals: totals.value,
    chosenQuestionIds: chosenQuestions.value.map(q => q.id)
  })
}

function initGame() {
  // Resuming mid-round isn't reconstructed - who's answered what so far is
  // dropped and the current round just restarts (a fresh choice-of-3 in
  // random mode, or the same pre-picked question again in manual mode -
  // see startRound), same simplification TensionGame already makes for the
  // same reason.
  // Everything from every round before this one - who's been eliminated,
  // and which questions were already used - carries over exactly.
  const saved = passAndPlayState.load('bullseye-progress')
  if (saved && identityMatches(saved)) {
    activePlayers.value = saved.activePlayerNames.map(name => props.players.find(p => p.name === name)).filter(Boolean)
    roundIndex.value = saved.roundIndex
    eliminationOrder.value = saved.eliminationOrder || []
    totals.value = saved.totals || {}
    chosenQuestions.value = (saved.chosenQuestionIds || []).map(id => ({ id }))
  }
  startRound()
}

watch([roundIndex, activePlayers, eliminationOrder, totals, chosenQuestions], saveProgress, { deep: true })

onMounted(initGame)
</script>
