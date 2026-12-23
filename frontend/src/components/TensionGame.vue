<template>
  <div>
    <LoadingState v-if="loadingChoices" :message="$t('Laster spørsmålsvalg…')" full />

    <div v-else-if="roundChoices.length" class="tension-choice-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:6px;">
        {{ $t('Spørsmål§TensionGameT') }} {{ currentQuestionIndex + 1 }} / {{ roundCount }}
      </div>
      <h2 style="margin:0 0 24px;"><strong style="color:var(--gold);">{{ rotatedPlayers[0] }}</strong>{{ $t(', velg et spørsmål') }}</h2>
      <div class="tension-choice-grid">
        <button v-for="q in roundChoices" :key="q.id" class="tension-choice-card" @click="chooseQuestion(q)">
          {{ q.title }}
        </button>
      </div>
      <button class="btn btn-secondary btn-sm" style="margin-top:20px;" :disabled="rerolling" @click="rerollChoices">
        {{ rerolling ? $t('Finner flere…') : $t('↻ Vis 3 andre spørsmål') }}
      </button>
    </div>

    <div v-else-if="!question" class="empty-state">
      <p>{{ $t('Kunne ikke laste spørsmålene til denne runden.') }}</p>
      <button class="btn btn-primary" @click="loadRoundChoices">{{ $t('Prøv igjen') }}</button>
    </div>

    <template v-else>
    <div class="grid-status-bar">
      <div class="grid-progress">{{ $t('Spørsmål§TensionGameT') }} {{ currentQuestionIndex + 1 }} / {{ roundCount }}</div>
      <div style="color:var(--text-dim); font-size:0.85rem;">{{ $t('Tension-svar:') }} {{ question.tensionAnswers.length }}</div>
    </div>

    <h1 class="tension-title">{{ question.title }}</h1>
    <p v-if="question.source" style="text-align:center; margin:0 0 4px; color:var(--text-dim); font-size:0.8rem;">
      {{ $t('Tilleggsinformasjon:') }} {{ question.source }}
    </p>
    <p v-if="question.tiebreaker" style="text-align:center; margin:0 0 4px; color:var(--text-dim); font-size:0.8rem;">
      {{ $t('Avgjørende spørsmål:') }} {{ question.tiebreaker }}
    </p>
    <p v-if="lastUpdatedLabel" style="text-align:center; margin:0 0 20px; color:var(--text-dim); font-size:0.75rem;">
      {{ lastUpdatedLabel }}
    </p>

    <div class="tension-layout">
      <div class="tension-player-col">
        <div
          v-for="player in playerNames"
          :key="player"
          class="tension-player-card"
          :style="{ borderColor: colorOf(player) }"
        >
          <div>
            <strong>{{ player }}</strong>
            <div class="tension-player-answer">{{ timedOutFor(player) ? $t('⏱ Tiden ute') : (answerTextFor(player) || $t('— venter —')) }}</div>
          </div>
          <div style="text-align:right;">
            <div
              v-if="showRoundScoreFor(player)"
              class="tension-round-score"
              :class="{ positive: (scoreFor(player) ?? 0) > 0, negative: (scoreFor(player) ?? 0) < 0 }"
            >{{ formatScore(scoreFor(player)) }}</div>
            <div style="font-size:0.8rem; color:var(--text-dim);">{{ $t('Totalt:') }} {{ scores[player] }}</div>
          </div>
        </div>
      </div>

      <div class="tension-answers-panel">
        <h3 class="tension-answers-title">{{ $t('Svar§TensionGameT') }}</h3>
        <div class="tension-reveal-list" :style="{ '--tension-rows': Math.ceil(allAnswersList.length / 2) }">
          <div
            v-for="(ans, idx) in allAnswersList"
            :key="ans.text"
            class="tension-reveal-row"
            :class="{ 'is-revealed': revealIndex > idx, 'is-trap': revealIndex > idx && ans.tension }"
          >
            <div class="tension-reveal-rank">{{ idx + 1 }}</div>
            <div class="tension-reveal-main">
              <div class="tension-reveal-answer">{{ revealIndex > idx ? ans.text : $t('Skjult til avsløringen') }}</div>
              <div v-if="revealIndex > idx" class="tension-reveal-tag" :class="ans.tension ? 'trap' : 'safe'">
                {{ ans.tension ? $t('Tension-svar§TensionGameM') : $t('Trygt svar') }}
              </div>
            </div>
            <div v-if="revealIndex > idx" class="tension-reveal-guessers">
              <span v-if="!guessersFor(ans).length" class="tension-reveal-nobody">{{ $t('Ingen gjettet dette') }}</span>
              <span
                v-for="g in guessersFor(ans)"
                :key="g.name"
                class="tension-reveal-chip"
                :style="{ borderColor: colorOf(g.name) }"
              >
                {{ g.name }}
                <span class="tension-round-score" :class="{ positive: g.score > 0, negative: g.score < 0 }">{{ formatScore(g.score) }}</span>
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="tension-actions" style="text-align:center;">
      <div v-if="countdown !== null && !revealed" style="font-size:1.4rem; font-weight:700;">
        {{ $t('Svar om') }} {{ countdown }}…
      </div>

      <button v-if="revealed && revealIndex < allAnswersList.length" class="btn btn-secondary" @click="skipReveal">
        {{ $t('Hopp over avsløringen') }}
      </button>

      <button v-if="readyForStandings && !isLastQuestion" class="btn btn-primary" @click="openStandingsModal">
        {{ $t('Vis stillingen') }}
      </button>
      <button v-if="readyForStandings && isLastQuestion" class="btn btn-primary" @click="nextQuestion">
        {{ $t('Avslutt') }}
      </button>
    </div>

    <div v-if="showStandingsModal" class="modal-backdrop">
      <div class="modal tension-standings-modal">
        <h2 class="tension-standings-title">{{ $t('Stilling') }}</h2>
        <p class="tension-standings-sub">{{ $t('Etter spørsmål {0} av {1}', [currentQuestionIndex + 1, roundCount]) }}</p>
        <div class="tension-standings-head" aria-hidden="true">
          <span>{{ $t('Spiller') }}</span>
          <span>{{ $t('Runden') }}</span>
          <span>{{ $t('Totalt') }}</span>
        </div>
        <TransitionGroup name="standing" tag="div" class="tension-standings-list">
          <div
            v-for="(entry, i) in displayedStandings"
            :key="entry.name"
            class="tension-standing-row"
            :class="{ leader: displayedRanks[i] === 1 }"
          >
            <span class="tension-standing-rank">{{ displayedRanks[i] }}</span>
            <span class="tension-standing-name">
              {{ entry.name }}
              <span
                v-if="entry.direction !== 'same'"
                class="tension-standing-arrow"
                :class="entry.direction"
                :aria-label="entry.direction === 'up' ? $t('opp {0}', [entry.places]) : $t('ned {0}', [entry.places])"
              >{{ entry.direction === 'up' ? '▲' : '▼' }}{{ entry.places }}</span>
            </span>
            <span class="tension-standing-round">
              <span
                v-if="entry.roundPoints != null"
                class="tension-round-chip"
                :class="entry.roundPoints > 0 ? 'plus' : entry.roundPoints < 0 ? 'minus' : 'zero'"
              >{{ entry.roundPoints > 0 ? '+' : '' }}{{ entry.roundPoints }}</span>
            </span>
            <span class="tension-standing-total" :class="{ negative: (scores[entry.name] || 0) < 0 }">{{ scores[entry.name] }}</span>
          </div>
        </TransitionGroup>

        <button class="btn btn-primary" style="width:100%; margin-top:20px;" @click="closeStandingsAndContinue">
          {{ currentQuestionIndex + 1 < roundCount ? $t('Neste spørsmål') : $t('Fullfør spillet') }}
        </button>
      </div>
    </div>

    <div v-if="showIntro" class="tension-intro-overlay">
      <div style="color:var(--gold); text-transform:uppercase; letter-spacing:0.5px; font-size:1rem; margin-bottom:10px;">
        {{ $t('Spørsmål§TensionGameT') }} {{ currentQuestionIndex + 1 }} / {{ roundCount }}
      </div>
      <h1 style="max-width:80%; margin:0 auto;">{{ question.title }}</h1>
      <p style="margin-top:20px; font-size:1.1rem;">{{ $t('Først ut:') }} <strong>{{ rotatedPlayers[0] }}</strong></p>
      <p style="margin-top:20px; color:var(--text-dim);">{{ $t('Starter om') }} {{ introCountdown }}s…</p>
    </div>

    <TurnTimer
      v-if="turnSeconds"
      :seconds="turnSeconds"
      :running="answering"
      :turn-key="`${currentQuestionIndex}-${roundAnswers.length}`"
      :label="rotatedPlayers[currentPlayerIdx]"
      @expire="onTurnTimeout"
    />

    <TensionAnswerModal
      v-if="answering"
      :current-player="rotatedPlayers[currentPlayerIdx]"
      :question-title="question.title"
      :tension-count="question.tensionAnswers.length"
      :category="question.answersCategory"
      :answers-from-subjects="question.answersFromSubjects"
      :answers-sport="question.answersSport"
      :answered-players="roundAnswers.map(a => a.player)"
      :all-players="rotatedPlayers"
      :used-answers="roundAnswers.map(a => a.answer)"
      @submit="submitAnswer"
    />
    </template>
  </div>
</template>

<script setup>
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import passAndPlayState from '../services/passAndPlayState'
import TensionAnswerModal from './TensionAnswerModal.vue'
import LoadingState from './LoadingState.vue'
import TurnTimer from './TurnTimer.vue'
import { formatLastUpdated } from '../constants'
import { sharedRanks } from '../composables/sharedRanks'

const props = defineProps({
  category: { type: String, default: '' },
  excludeCategories: { type: Array, default: () => [] },
  roundCount: { type: Number, required: true },
  players: { type: Array, required: true }, // [{ name, color }]
  turnSeconds: { type: Number, default: 0 } // per-turn timer, 0 = off
})
const emit = defineEmits(['gameOver'])

const currentQuestionIndex = ref(0)
const chosenQuestions = ref([]) // questions actually played/chosen so far, index-aligned with currentQuestionIndex
const roundChoices = ref([]) // this round's 3 candidate questions, before a choice is made
const loadingChoices = ref(false)
const roundAnswers = ref([]) // [{ player, answer, score?, rank?, tension? }]
const currentPlayerIdx = ref(0)
const revealed = ref(false)
const scores = ref(Object.fromEntries(props.players.map(p => [p.name, 0])))
const pendingScores = ref({})
const revealIndex = ref(0)
const countdown = ref(null)
const showIntro = ref(false)
const introCountdown = ref(4)
const rankBeforeRound = ref([]) // player names, ordered by score, captured at the start of this question
const scoresBeforeRound = ref({}) // each player's total at the start of this question - the standings show what this round added

const playerNames = props.players.map(p => p.name)
const question = computed(() => chosenQuestions.value[currentQuestionIndex.value])
const lastUpdatedLabel = computed(() => formatLastUpdated(question.value?.updatedAt))

function colorOf(name) {
  return props.players.find(p => p.name === name)?.color || 'var(--border)'
}

const rotatedPlayers = computed(() => {
  const shift = currentQuestionIndex.value % playerNames.length
  return [...playerNames.slice(shift), ...playerNames.slice(0, shift)]
})

// Combined reveal order: all safe answers (rank ascending) first, then all tension
// answers (rank ascending) - matches the original's reveal sequencing.
const allAnswersList = computed(() => [
  ...question.value.safeAnswers.map(a => ({ text: a.text, rank: a.rank, tension: false })),
  ...question.value.tensionAnswers.map(a => ({ text: a.text, rank: a.rank, tension: true }))
])

const allAnswered = computed(() => roundAnswers.value.length === rotatedPlayers.value.length)

const standings = computed(() => {
  const ordered = [...playerNames].sort((a, b) => scores.value[b] - scores.value[a])
  return ordered.map((name) => {
    const before = rankBeforeRound.value.indexOf(name)
    const now = ordered.indexOf(name)
    let direction = 'same'
    if (before !== -1 && now < before) direction = 'up'
    else if (before !== -1 && now > before) direction = 'down'
    const start = scoresBeforeRound.value[name]
    return {
      name,
      direction,
      places: before === -1 ? 0 : Math.abs(before - now),
      // null when there's no snapshot (e.g. a game resumed mid-question) - then the round column stays empty
      roundPoints: start === undefined ? null : (scores.value[name] || 0) - start
    }
  })
})

function answerTextFor(player) {
  return roundAnswers.value.find(a => a.player === player)?.answer
}
function scoreFor(player) {
  return roundAnswers.value.find(a => a.player === player)?.score
}
function showRoundScoreFor(player) {
  const pa = roundAnswers.value.find(a => a.player === player)
  if (!revealed.value || !pa) return false
  const answerInList = pa.rank !== undefined
  if (!answerInList) return revealIndex.value >= allAnswersList.value.length
  return allAnswersList.value.slice(0, revealIndex.value).some(a => a.text.toLowerCase() === pa.answer.toLowerCase())
}
function formatScore(score) {
  if (score === undefined) return ''
  return score > 0 ? `+${score}` : String(score)
}
// One chip per player who landed on this exact answer, each with their own
// round score - a trap answer can still be guessed by more than one player.
function guessersFor(ans) {
  return roundAnswers.value
    .filter(a => a.answer.toLowerCase() === ans.text.toLowerCase())
    .map(a => ({ name: a.player, score: a.score }))
}

const answering = computed(() => !!question.value && !revealed.value && !allAnswered.value && !showIntro.value)

function timedOutFor(player) {
  return !!roundAnswers.value.find(a => a.player === player)?.timedOut
}

// Time's up = an empty answer: it can't match anything on the list, so it scores -3 at the
// reveal, exactly like a guess that isn't on the list at all.
function onTurnTimeout() {
  if (answering.value) submitAnswer('', true)
}

function submitAnswer(answerText, timedOut = false) {
  roundAnswers.value.push({ player: rotatedPlayers.value[currentPlayerIdx.value], answer: answerText, ...(timedOut ? { timedOut: true } : {}) })
  currentPlayerIdx.value = currentPlayerIdx.value + 1 < rotatedPlayers.value.length ? currentPlayerIdx.value + 1 : 0
}

let countdownTimer = null
watch([roundAnswers, revealed], () => {
  if (roundAnswers.value.length === rotatedPlayers.value.length && !revealed.value) {
    countdown.value = 3
    clearInterval(countdownTimer)
    countdownTimer = setInterval(() => {
      if (countdown.value > 1) {
        countdown.value -= 1
      } else {
        clearInterval(countdownTimer)
        countdown.value = null
        reveal()
      }
    }, 1000)
  }
}, { deep: true })

function reveal() {
  const scored = roundAnswers.value.map(a => {
    const found = allAnswersList.value.find(ans => ans.text.toLowerCase() === a.answer.toLowerCase())
    let score = -3
    let rank
    if (found) {
      rank = found.rank
      score = found.tension ? -5 : rank
    }
    return { ...a, score, rank }
  })
  const totals = { ...scores.value }
  scored.forEach(a => { totals[a.player] += a.score })
  pendingScores.value = totals
  roundAnswers.value = scored
  revealed.value = true
  revealIndex.value = 0
  scheduleReveal()
}

const REVEAL_STEP_MS = 1100
// Extra beat between the last safe answer and the first tension answer - the
// tension answers are the whole twist of the round, so they get a breath of
// their own instead of arriving on the same steady drip as ranks 1-10.
const TENSION_REVEAL_PAUSE_MS = 1500

let revealTimer = null
function scheduleReveal() {
  clearTimeout(revealTimer)
  if (revealIndex.value < allAnswersList.value.length) {
    const isTensionTransition = revealIndex.value === question.value.safeAnswers.length
    const delay = REVEAL_STEP_MS + (isTensionTransition ? TENSION_REVEAL_PAUSE_MS : 0)
    revealTimer = setTimeout(() => {
      revealIndex.value += 1
      if (revealIndex.value >= allAnswersList.value.length) {
        finishReveal()
      } else {
        scheduleReveal()
      }
    }, delay)
  } else {
    finishReveal()
  }
}

function skipReveal() {
  clearTimeout(revealTimer)
  revealIndex.value = allAnswersList.value.length
  finishReveal()
}

const showStandingsModal = ref(false)
const displayedStandings = ref([])
// Equal totals share a place (13, 12, 12, 11 -> 1, 2, 2, 4), same as everywhere else.
const displayedRanks = computed(() => sharedRanks(displayedStandings.value, e => scores.value[e.name] || 0))
const readyForStandings = ref(false)
const isLastQuestion = computed(() => currentQuestionIndex.value + 1 >= props.roundCount)

// Applies this round's scores immediately (so player cards update right away), but
// waits for an explicit click before moving on - going straight into an animated
// modal (or straight to game over) felt too abrupt.
function finishReveal() {
  scores.value = pendingScores.value
  readyForStandings.value = true
}

function openStandingsModal() {
  readyForStandings.value = false
  displayedStandings.value = rankBeforeRound.value.map(name => {
    const finalEntry = standings.value.find(s => s.name === name)
    return finalEntry || { name, direction: 'same' }
  })
  showStandingsModal.value = true
  setTimeout(() => {
    displayedStandings.value = standings.value
  }, 500)
}

function closeStandingsAndContinue() {
  showStandingsModal.value = false
  nextQuestion()
}

function startIntro() {
  rankBeforeRound.value = [...playerNames].sort((a, b) => scores.value[b] - scores.value[a])
  scoresBeforeRound.value = { ...scores.value }
  showIntro.value = true
  introCountdown.value = 4
  const timer = setInterval(() => {
    if (introCountdown.value > 1) {
      introCountdown.value -= 1
    } else {
      clearInterval(timer)
      showIntro.value = false
    }
  }, 1000)
}

function progressIdentity() {
  return {
    category: props.category,
    excludeCategories: props.excludeCategories,
    roundCount: props.roundCount,
    playerNames: props.players.map(p => p.name)
  }
}

function identityMatches(saved) {
  const current = progressIdentity()
  return saved.category === current.category
      && JSON.stringify(saved.excludeCategories || []) === JSON.stringify(current.excludeCategories)
      && saved.roundCount === current.roundCount
      && JSON.stringify(saved.playerNames) === JSON.stringify(current.playerNames)
}

function saveProgress() {
  passAndPlayState.save('tension-progress', {
    ...progressIdentity(),
    currentQuestionIndex: currentQuestionIndex.value,
    scores: scores.value,
    chosenQuestions: chosenQuestions.value
  })
}

async function loadRoundChoices() {
  loadingChoices.value = true
  try {
    roundChoices.value = await api.fetchTensionRoundChoices(
      3, props.category, props.excludeCategories, chosenQuestions.value.map(q => q.id)
    )
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke laste neste runde - prøv igjen.'), 'error')
  } finally {
    loadingChoices.value = false
  }
}

// Swaps the 3 offered questions for 3 others - the ones currently on screen are
// added to the exclude list so they can't come straight back. If nothing else is
// left in the pool, the current choices stay as they are.
const rerolling = ref(false)
async function rerollChoices() {
  rerolling.value = true
  try {
    const exclude = [...chosenQuestions.value.map(q => q.id), ...roundChoices.value.map(q => q.id)]
    const fresh = await api.fetchTensionRoundChoices(3, props.category, props.excludeCategories, exclude)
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
  startIntro()
}

function proceedToCurrentRound() {
  // This round's question was already chosen before a refresh - resume
  // straight into it rather than offering a fresh (and potentially different)
  // choice, since a choice already made is a commitment, not something to redo.
  if (chosenQuestions.value.length > currentQuestionIndex.value) {
    startIntro()
  } else {
    loadRoundChoices()
  }
}

function initGame() {
  // Resuming mid-round (some but not all answers submitted for the current
  // question) isn't reconstructed exactly - the current question just restarts
  // fresh instead, which is simple and safe rather than trying to replay whose
  // turn it was and who'd already answered what. Everything from every
  // question before this one - scores and the actual questions played - carries
  // over exactly.
  const saved = passAndPlayState.load('tension-progress')
  if (saved && identityMatches(saved)) {
    scores.value = saved.scores
    currentQuestionIndex.value = saved.currentQuestionIndex
    chosenQuestions.value = saved.chosenQuestions || []
  }
  proceedToCurrentRound()
}

watch([currentQuestionIndex, scores, chosenQuestions], saveProgress, { deep: true })

onMounted(initGame)
watch(currentQuestionIndex, proceedToCurrentRound)

function nextQuestion() {
  if (currentQuestionIndex.value + 1 < props.roundCount) {
    currentQuestionIndex.value += 1
    roundAnswers.value = []
    revealed.value = false
    currentPlayerIdx.value = 0
    revealIndex.value = 0
    countdown.value = null
    readyForStandings.value = false
  } else {
    emit('gameOver', playerNames.map(name => [name, scores.value[name] || 0]))
  }
}
</script>
