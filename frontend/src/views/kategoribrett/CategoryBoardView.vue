<template>
  <div class="dq-page dq-page--wide">
    <!-- ============================================================ setup -->
    <template v-if="state.phase === 'setup'">
      <header class="dq-hero">
        <span class="dq-eyebrow">{{ $t('Selskapsspill') }}</span>
        <h1 class="dq-title">{{ $t('Kategorikamp') }}</h1>
        <p class="dq-sub">{{ $t('Lag ditt eget brett med kategorier og spørsmål fra 100 til 500, del inn i lag og spill på storskjerm. Du styrer alt fra én maskin mens de andre ser på.') }}</p>
      </header>
      <CategoryBoardSetup @start="start" />
    </template>

    <!-- ============================================================ the show -->
    <div v-else ref="stage" class="jb" :class="['jb--' + normalizeTheme(state.theme), { 'is-full': isFull }]">

      <header class="jb-top">
        <h1 class="jb-title">{{ state.title || $t('Kategorikamp') }}</h1>
        <div class="jb-tools">
          <button type="button" class="jb-tool" :disabled="!state.log.length" :title="lastLogLabel" @click="undo">↶ {{ $t('Angre poeng') }}</button>
          <button v-if="state.phase === 'board' && state.final.enabled" type="button" class="jb-tool" @click="startFinal">{{ $t('Til finalen') }}</button>
          <button v-if="state.phase !== 'board'" type="button" class="jb-tool" @click="state.phase = 'board'">{{ $t('Brettet') }}</button>
          <button type="button" class="jb-tool" @click="toSetup">{{ $t('Oppsett') }}</button>
          <button type="button" class="jb-tool" @click="toggleFull">{{ isFull ? $t('Avslutt fullskjerm') : $t('Fullskjerm') }}</button>
        </div>
      </header>

      <!-- the scores -->
      <div class="jb-teams" :style="{ '--n': state.teams.length }">
        <div
          v-for="t in state.teams"
          :key="t.id"
          class="jb-team"
          :class="{ 'is-picking': state.phase === 'board' && state.picking === t.id, 'is-leader': leaderIds.includes(t.id) && maxScore > 0 }"
        >
          <button type="button" class="jb-team-main" :title="state.rules === 'turns' ? $t('Gi dette laget turen') : $t('Gi dette laget valget')" @click="state.picking = t.id">
            <span class="jb-team-name">{{ t.name }}</span>
            <span v-if="t.players" class="jb-team-players">{{ t.players }}</span>
            <span class="jb-team-score" :class="{ 'is-neg': t.score < 0 }">{{ t.score }}</span>
            <span v-if="state.phase === 'board' && state.picking === t.id" class="jb-team-turn">{{ state.rules === 'turns' ? $t('sin tur') : $t('velger') }}</span>
          </button>
          <div class="jb-adjust">
            <button type="button" :aria-label="$t('Trekk 100 fra {0}', [t.name])" @click="score(t, -100, $t('justert'))">−100</button>
            <button type="button" :aria-label="$t('Gi 100 til {0}', [t.name])" @click="score(t, 100, $t('justert'))">+100</button>
          </div>
        </div>
      </div>

      <!-- the board -->
      <div v-if="state.phase === 'board'" class="jb-board" :style="{ '--cols': state.categories.length }">
        <div v-for="(c, ci) in state.categories" :key="'h' + c.id" class="jb-cat" :style="colColor(ci)">{{ c.name }}</div>
        <template v-for="row in rows" :key="'r' + row">
          <button
            v-for="(c, ci) in state.categories"
            :key="c.id + '-' + row"
            type="button"
            class="jb-cell"
            :style="colColor(ci)"
            :class="{ 'is-used': c.tiles[row]?.used, 'is-empty': c.tiles[row] && !c.tiles[row].q.trim() && !c.tiles[row].image }"
            :disabled="!c.tiles[row]"
            @click="openTile(ci, row)"
          >
            <template v-if="c.tiles[row] && !c.tiles[row].used">{{ c.tiles[row].value }}</template>
          </button>
        </template>
      </div>
      <div v-if="state.phase === 'board' && boardDone" class="jb-done">
        <p>{{ $t('Brettet er tomt!') }}</p>
        <button v-if="state.final.enabled" type="button" class="jb-big" @click="startFinal">{{ $t('Til finalen →') }}</button>
        <button v-else type="button" class="jb-big" @click="state.phase = 'end'">{{ $t('Kår vinneren →') }}</button>
      </div>

      <!-- the final -->
      <section v-if="state.phase === 'final'" class="jb-final" :style="{ '--q-scale': qScale }">
        <span class="jb-kicker">{{ $t('Finale') }}</span>
        <h2 class="jb-final-cat">{{ state.final.category || $t('Siste spørsmål') }}</h2>

        <template v-if="finalStep === 'wager'">
          <p class="jb-lead">{{ $t('Hvert lag satser så mye de tør av poengene sine. Riktig svar gir innsatsen, feil svar koster den.') }}</p>
          <div class="jb-wagers">
            <label v-for="t in state.teams" :key="t.id" class="jb-wager">
              <span>{{ t.name }} <small>{{ $t('maks {0}', [Math.max(0, t.score)]) }}</small></span>
              <input v-model.number="finalWagers[t.id]" type="number" min="0" :max="Math.max(0, t.score)" step="100" inputmode="numeric" />
            </label>
          </div>
          <button type="button" class="jb-big" @click="finalStep = 'question'">{{ $t('Vis spørsmålet →') }}</button>
        </template>

        <template v-else>
          <p v-if="state.final.q.trim() || !state.final.image" class="jb-question" :class="qSize(state.final.q)">{{ state.final.q }}</p>
          <video v-if="isVideo(state.final.image)" :src="state.final.image" controls playsinline preload="auto" class="jb-image" :class="mediaSize(state.final.q)"></video>
          <img v-else-if="state.final.image" :src="state.final.image" alt="" class="jb-image" :class="mediaSize(state.final.q)" />
          <Countdown v-if="state.timerSeconds > 0" :seconds="state.timerSeconds" />
          <p v-if="finalShown" class="jb-answer">{{ state.final.a }}</p>
          <button v-else type="button" class="jb-big" @click="finalShown = true">{{ $t('Vis svaret') }}</button>
          <div class="jb-judge">
            <div v-for="t in state.teams" :key="t.id" class="jb-judge-row">
              <span class="jb-judge-name">{{ t.name }} <small>{{ $t('satset {0}', [wagerOf(t)]) }}</small></span>
              <button type="button" class="jb-ok" :class="{ 'is-on': finalMarks[t.id] === 'ok' }" :disabled="!!finalMarks[t.id]" @click="markFinal(t, 'ok')">✓ {{ $t('Riktig') }}</button>
              <button type="button" class="jb-no" :class="{ 'is-on': finalMarks[t.id] === 'no' }" :disabled="!!finalMarks[t.id]" @click="markFinal(t, 'no')">✗ {{ $t('Feil') }}</button>
            </div>
          </div>
          <button type="button" class="jb-big" @click="state.phase = 'end'">{{ $t('Kår vinneren →') }}</button>
        </template>
      </section>

      <!-- the end -->
      <section v-if="state.phase === 'end'" class="jb-end">
        <span class="jb-kicker">{{ winners.length > 1 ? $t('Delt seier') : $t('Vinneren er') }}</span>
        <h2 class="jb-winner">{{ winners.map(t => t.name).join(' & ') }}</h2>
        <p v-if="winners.length === 1 && winners[0].players" class="jb-lead">{{ winners[0].players }}</p>
        <ol class="jb-ranking">
          <li v-for="t in ranking" :key="t.id"><span>{{ t.name }}</span><strong>{{ t.score }}</strong></li>
        </ol>
      </section>

      <!-- one tile, opened -->
      <div v-if="tile" ref="overlay" class="jb-overlay" :style="{ '--q-scale': qScale }" role="dialog" aria-modal="true" :aria-label="tileCat.name + ' ' + tile.value">
        <div class="jb-overlay-top">
          <span class="jb-kicker">{{ tileCat.name }} · {{ tile.value }}<template v-if="soloAnswer"> · {{ $t('{0} svarer', [byId(answerer)?.name]) }}</template></span>
          <button v-if="!touched" type="button" class="jb-tool" @click="closeTile(false)">{{ $t('Feil rute - lukk') }}</button>
        </div>

        <!-- a double: the team that picked it bets first -->
        <template v-if="tile.double && !doubleReady">
          <h2 class="jb-double">{{ $t('Dobbel!') }}</h2>
          <p class="jb-lead">{{ $t('{0} svarer alene og satser selv hvor mye de vil spille om. Riktig svar gir innsatsen, feil svar koster den.', [byId(answerer)?.name]) }}</p>
          <div class="jb-wagers jb-wagers--one">
            <label class="jb-wager">
              <span>{{ $t('Innsats') }} <small>{{ $t('maks {0}', [doubleMax]) }}</small></span>
              <input v-model.number="doubleWager" type="number" min="0" :max="doubleMax" step="100" inputmode="numeric" />
            </label>
          </div>
          <button type="button" class="jb-big" :disabled="!answerer" @click="doubleReady = true">{{ $t('Vis spørsmålet →') }}</button>
        </template>

        <template v-else>
          <!-- a video or picture can be the whole question: then there's no text line at all -->
          <p v-if="tile.q.trim() || !tile.image" class="jb-question" :class="qSize(tile.q)">{{ tile.q || $t('(tom rute)') }}</p>
          <video v-if="isVideo(tile.image)" :src="tile.image" controls playsinline preload="auto" class="jb-image" :class="mediaSize(tile.q)"></video>
          <img v-else-if="tile.image" :src="tile.image" alt="" class="jb-image" :class="mediaSize(tile.q)" />
          <TurnTimer
            v-if="state.turnTimer"
            inline
            :seconds="state.turnTimer"
            :running="questionLive"
            :turn-key="tileKey"
            @expire="onTurnTimeout"
          />
          <Countdown v-else-if="state.timerSeconds > 0" :key="tileKey" :seconds="state.timerSeconds" />
          <p v-if="shown" class="jb-answer">{{ tile.a }}</p>
          <button v-else type="button" class="jb-big" @click="shown = true">{{ $t('Vis svaret') }} <small>{{ $t('(mellomrom)') }}</small></button>

          <div class="jb-judge">
            <div v-for="t in judgeTeams" :key="t.id" class="jb-judge-row">
              <span class="jb-judge-name">{{ t.name }}<small v-if="tile.double"> {{ $t('satset {0}', [clampDouble]) }}</small></span>
              <button type="button" class="jb-ok" :class="{ 'is-on': marks[t.id] === 'ok' }" :disabled="!!marks[t.id] || anyOk" @click="mark(t, 'ok')">✓ {{ $t('Riktig') }} +{{ worth }}</button>
              <button type="button" class="jb-no" :class="{ 'is-on': marks[t.id] === 'no' }" :disabled="!!marks[t.id] || anyOk" @click="mark(t, 'no')">✗ {{ $t('Feil') }}{{ minusOnWrong ? ' −' + worth : '' }}</button>
            </div>
          </div>
          <p v-if="!soloAnswer && !anyOk" class="jb-lead jb-lead--small">{{ $t('Laget som rekker opp hånda først, svarer. Svarer de feil, kan et annet lag prøve.') }}</p>
          <button type="button" class="jb-big jb-big--quiet" @click="closeTile(true)">{{ $t('Tilbake til brettet') }}</button>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, defineComponent, h, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import CategoryBoardSetup from './CategoryBoardSetup.vue'
import TurnTimer from '../../components/TurnTimer.vue'
import { onBeforeRouteLeave } from 'vue-router'
import { state, dirty, gameOn, sync, resetAll, normalizeTheme } from './store'
import auth from '../../services/auth'
import { t as _t } from '../../i18n'
import { isVideo } from './boardMedia'

// ---- a countdown bar the host starts when the teams may answer
const Countdown = defineComponent({
  props: { seconds: { type: Number, default: 30 } },
  setup(props) {
    const left = ref(null)
    let timer = null
    const stop = () => { clearInterval(timer); timer = null }
    function run() {
      stop()
      left.value = props.seconds
      timer = setInterval(() => {
        left.value = Math.max(0, +(left.value - 0.1).toFixed(1))
        if (left.value <= 0) { stop(); beep() }
      }, 100)
    }
    onBeforeUnmount(stop)
    return () => h('div', { class: 'jb-timer' }, [
      left.value === null
        ? h('button', { type: 'button', class: 'jb-tool', onClick: run }, _t('Start nedtelling ({0} s)', [props.seconds]))
        : h('div', { class: ['jb-timer-bar', { 'is-out': left.value <= 0 }] }, [
            h('span', { style: { width: (left.value / props.seconds) * 100 + '%' } }),
            h('b', {}, left.value <= 0 ? _t('Tiden er ute!') : Math.ceil(left.value) + ' s')
          ]),
      left.value !== null ? h('button', { type: 'button', class: 'jb-tool', onClick: run }, _t('På nytt')) : null
    ])
  }
})

function beep() {
  try {
    const ctx = new (window.AudioContext || window.webkitAudioContext)()
    const o = ctx.createOscillator()
    const g = ctx.createGain()
    o.type = 'square'
    o.frequency.value = 440
    g.gain.setValueAtTime(0.12, ctx.currentTime)
    g.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.9)
    o.connect(g).connect(ctx.destination)
    o.start()
    o.stop(ctx.currentTime + 0.9)
    setTimeout(() => ctx.close(), 1200)
  } catch { /* no sound - fine */ }
}

// a board picked in Mine quizer (?brett=<id>) is opened in the setup, so go there
// Coming to the page: the list of boards, never a board left open from earlier - unless a game is under way, or
// something unsaved (that can only be because leaving was cancelled). A board picked in Mine quizer (?brett=<id>)
// is opened by the setup.
const route = useRoute()
if (route.query.brett) state.phase = 'setup'
if (state.phase === 'setup' && !dirty.value) resetAll()

// ---- starting and leaving
function start() {
  state.teams.forEach(t => { t.score = 0 })
  state.categories.forEach(c => c.tiles.forEach(t => { t.used = false }))
  state.log = []
  state.picking = state.teams[0]?.id ?? null
  state.phase = 'board'
}
function toSetup() {
  if (!confirm(_t('Gå til oppsettet? Poengene står, men «Start spillet» der begynner på nytt fra null.'))) return
  closeTile(false)
  state.phase = 'setup'
}

// ---- fullscreen, for the big screen
const stage = ref(null)
const isFull = ref(false)
function toggleFull() {
  if (document.fullscreenElement) document.exitFullscreen()
  else stage.value?.requestFullscreen?.()
}
const onFullChange = () => { isFull.value = !!document.fullscreenElement }

// ---- scores
const byId = id => state.teams.find(t => t.id === id)
function score(team, delta, label) {
  if (!delta) return
  team.score += delta
  state.log.push({ teamId: team.id, delta, label })
}
function undo() {
  const last = state.log.pop()
  if (!last) return
  const t = byId(last.teamId)
  if (t) t.score -= last.delta
}
const lastLogLabel = computed(() => {
  const last = state.log[state.log.length - 1]
  if (!last) return ''
  return _t('Angre {0} til {1} ({2})', [(last.delta > 0 ? '+' : '') + last.delta, byId(last.teamId)?.name || '?', last.label])
})
const maxScore = computed(() => Math.max(...state.teams.map(t => t.score)))
const leaderIds = computed(() => state.teams.filter(t => t.score === maxScore.value).map(t => t.id))
const ranking = computed(() => [...state.teams].sort((a, b) => b.score - a.score))
const winners = computed(() => state.teams.filter(t => t.score === maxScore.value))

// ---- the board
const rows = computed(() => [...Array(Math.max(0, ...state.categories.map(c => c.tiles.length))).keys()])
const boardDone = computed(() => state.categories.every(c => c.tiles.every(t => t.used)))

const open = ref(null) // { ci, row }
const tileCat = computed(() => open.value && state.categories[open.value.ci])
const tile = computed(() => tileCat.value?.tiles[open.value.row] || null)
const tileKey = ref(0)
const shown = ref(false)
const marks = reactive({})
const doubleReady = ref(false)
const answerer = ref(null) // the team that picked the open tile (whose turn it was)
const doubleWager = ref(0)

// Classic rules: every team may answer (the host marks whoever was first), a wrong answer costs the value and another
// team may try, a right one ends the tile and gives the choice of the next. Taking turns: only the team whose turn it
// is answers, and the turn moves on whatever happens. A double is always the picking team's alone.
const classic = computed(() => state.rules !== 'turns')
const soloAnswer = computed(() => !classic.value || !!tile.value?.double)
const minusOnWrong = computed(() => classic.value || state.minusOnWrong || !!tile.value?.double)
const topValue = computed(() => Math.max(0, ...state.categories.flatMap(c => c.tiles.map(t => t.value))))
// on a double you may bet all you have, or up to the board's top value if that's more
const doubleMax = computed(() => Math.max(byId(answerer.value)?.score || 0, topValue.value))
const clampDouble = computed(() => Math.min(Math.max(0, Math.round(doubleWager.value || 0)), doubleMax.value))
const worth = computed(() => (tile.value?.double ? clampDouble.value : tile.value?.value || 0))
const judgeTeams = computed(() => (soloAnswer.value ? state.teams.filter(t => t.id === answerer.value) : state.teams))
const anyOk = computed(() => Object.values(marks).includes('ok'))
const touched = computed(() => shown.value || Object.keys(marks).length > 0 || doubleReady.value)

function openTile(ci, row) {
  const t = state.categories[ci].tiles[row]
  if (!t) return
  if (t.used) {
    if (!confirm(_t('Åpne «{0} {1}» igjen?', [state.categories[ci].name, t.value]))) return
    t.used = false
  }
  open.value = { ci, row }
  tileKey.value++
  shown.value = false
  Object.keys(marks).forEach(k => delete marks[k])
  doubleReady.value = false
  answerer.value = state.picking ?? state.teams[0]?.id
  doubleWager.value = Math.min(1000, doubleMax.value)
}
function mark(team, verdict) {
  marks[team.id] = verdict
  const label = `${tileCat.value.name} ${tile.value.value}`
  if (verdict === 'ok') {
    score(team, worth.value, label)
    shown.value = true
  } else if (minusOnWrong.value) {
    score(team, -worth.value, label)
  }
}
// the automatic timer runs while the question is up and nobody has it right or the answer shown yet
const questionLive = computed(() => !!tile.value && (!tile.value.double || doubleReady.value) && !shown.value && !anyOk.value)

// Time's up: the answer is shown. When only one team answers (turns rules, or a double) and the
// quizmaster hasn't judged them yet, it counts as their wrong answer - with the minus that brings, if
// the rules take points for a wrong one. With classic rules nobody had answered, so nobody loses anything.
function onTurnTimeout() {
  if (!questionLive.value) return
  if (soloAnswer.value) {
    const team = byId(answerer.value)
    if (team && !marks[team.id]) mark(team, 'no')
  }
  shown.value = true
}

function closeTile(used) {
  if (!tile.value) return
  if (used) {
    tile.value.used = true
    if (classic.value) {
      // a right answer takes the choice; nobody right - the same team picks again
      const winner = Object.keys(marks).find(id => marks[id] === 'ok')
      if (winner) state.picking = winner
    } else {
      // the teams take turns, right or wrong
      const i = state.teams.findIndex(t => t.id === answerer.value)
      state.picking = state.teams[(i + 1) % state.teams.length]?.id ?? null
    }
  }
  open.value = null
}

// A long question gets smaller type and longer lines, so up to the 400-character limit it still fits one screen
// without scrolling (with its picture, which shrinks too).
// how much room a question's picture / video gets: all of it with no text, less next to a long text
function mediaSize(q) {
  const len = (q || '').trim().length
  return { 'is-alone': len === 0, 'is-small': len > 160 }
}

function qSize(q) {
  const n = (q || '').length
  return n > 260 ? 'is-xl' : n > 160 ? 'is-l' : n > 80 ? 'is-m' : ''
}

// ...and if it still doesn't fit this screen (a small window, a picture, the answer shown), the text and picture
// shrink step by step until the whole card fits - so the host never has to scroll while everyone watches.
const overlay = ref(null)
const qScale = ref(1)
let fitting = 0
function overflowing() {
  if (overlay.value) return overlay.value.scrollHeight > overlay.value.clientHeight + 1
  if (state.phase === 'final' && stage.value) {
    const limit = isFull.value ? stage.value.clientHeight : window.innerHeight - Math.max(0, stage.value.getBoundingClientRect().top + window.scrollY) - 16
    return stage.value.scrollHeight > limit + 1
  }
  return false
}
async function fit() {
  const run = ++fitting
  qScale.value = 1
  await nextTick()
  while (run === fitting && qScale.value > 0.45 && overflowing()) {
    qScale.value = Math.max(0.45, +(qScale.value * 0.9).toFixed(3))
    await nextTick()
  }
}

// ---- the final
const finalStep = ref('wager')
const finalShown = ref(false)
const finalWagers = reactive({})
const finalMarks = reactive({})
function startFinal() {
  finalStep.value = 'wager'
  finalShown.value = false
  state.teams.forEach(t => { finalWagers[t.id] = 0; delete finalMarks[t.id] })
  state.phase = 'final'
}
const wagerOf = t => Math.min(Math.max(0, Math.round(finalWagers[t.id] || 0)), Math.max(0, t.score))
function markFinal(team, verdict) {
  finalMarks[team.id] = verdict
  const w = wagerOf(team)
  score(team, verdict === 'ok' ? w : -w, _t('finale'))
}

// ---- keys: space shows the answer, escape leaves an untouched tile
function onKey(e) {
  if (!tile.value || e.target.closest?.('input, select, textarea, video')) return
  if (e.key === ' ' && (!tile.value.double || doubleReady.value)) { e.preventDefault(); shown.value = true }
  if (e.key === 'Escape' && !touched.value) closeTile(false)
}

// each column's own colour - only the arcade look uses it
const COLUMN_COLORS = ['#ff5c7a', '#4dd4ff', '#b6f25c', '#ffb547', '#b98cff', '#ffe45c', '#5cf2c6', '#ff8a5c']
const colColor = i => ({ '--cc': COLUMN_COLORS[i % COLUMN_COLORS.length] })

// refit whenever what's on the card changes
watch(() => [open.value, shown.value, doubleReady.value, state.phase, finalStep.value, finalShown.value, isFull.value], () => fit(), { flush: 'post' })

onMounted(() => {
  window.addEventListener('beforeunload', onUnload)
  window.addEventListener('resize', fit)
  document.addEventListener('fullscreenchange', onFullChange)
  window.addEventListener('keydown', onKey)
})
onBeforeUnmount(() => {
  document.removeEventListener('fullscreenchange', onFullChange)
  window.removeEventListener('keydown', onKey)
  window.removeEventListener('resize', fit)
  window.removeEventListener('beforeunload', onUnload)
})

// ---- nothing is kept in the browser, so warn before anything unsaved is lost
// A board on the account saves itself (and right away when the setup closes), so only changes that can't be: a board
// not saved yet, one waiting on the "which version" choice, or anything when not signed in.
const canSave = () => auth.isAuthenticated.value && !auth.isGuest.value
const wouldLose = () => dirty.value && !(canSave() && state.boardId && !sync.conflict)
onBeforeRouteLeave(() => {
  if (!wouldLose()) return true
  if (!confirm(_t('Brettet har endringer som ikke er lagret. Forlate siden og forkaste dem?'))) return false
  resetAll() // gone, as promised - coming back starts from what the account has
  return true
})
// reloading or closing: the browser asks (it shows its own text). The game's score lives only on this page too.
function onUnload(e) {
  if (wouldLose() || gameOn.value || (dirty.value && state.boardId)) {
    e.preventDefault()
    e.returnValue = ''
  }
}

// a team that was removed in the setup can't hold the choice
watch(() => state.teams.map(t => t.id).join(), () => {
  if (state.picking && !byId(state.picking)) state.picking = state.teams[0]?.id ?? null
})
</script>

<style scoped>
.jb {
  /* arcade (the default look): near-black, every column its own colour (--cc, set per column) */
  --jb-bg: #0e0e12;
  --jb-panel: #18181f;
  --jb-panel-2: #24242d;
  --jb-line: rgb(255 255 255 / 0.18);
  --jb-text: #f4f4f8;
  --jb-dim: rgb(244 244 248 / 0.6);
  --jb-gold: #ffffff; /* the accent: title, scores, answer, buttons */
  --jb-on-gold: #0e0e12;
  --jb-gold-deep: #8c8c99;
  --jb-title: #ffffff;
  --jb-score: #ffffff;
  --jb-red: #ff5c6c;
  --jb-green: #4cd48a;
  --jb-cat-bg: #24242d;
  --jb-cat-text: #0e0e12;
  --jb-cell-bg: transparent;
  --jb-cell-hover: #18181f;
  --jb-cell-border: #3a3a46;
  --jb-cell-text: #ffffff;
  --jb-used-bg: transparent;
  --jb-used-border: #23232b;
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: clamp(12px, 1.6vw, 22px);
  padding: clamp(14px, 2vw, 32px);
  min-height: calc(100vh - 140px);
  border-radius: 10px;
  background: var(--jb-bg);
  color: var(--jb-text);
  font-family: var(--font-body);
}
/* arcade's column colours: --cc is set on each category and tile, so it is read there, not on .jb */
.jb--arcade .jb-cat { background: var(--cc); }
.jb--arcade .jb-cell { border-color: var(--cc); color: var(--cc); }
.jb--arcade .jb-cell:hover:not(.is-used) { background: color-mix(in srgb, var(--cc) 16%, transparent); }
.jb--arcade .jb-cell.is-used { border-color: var(--jb-used-border); color: transparent; }
/* studio: deep blue TV quiz, one warm accent */
.jb--studio {
  --jb-bg: #14162b;
  --jb-panel: #1f2342;
  --jb-panel-2: #2b3070;
  --jb-line: rgb(241 242 250 / 0.2);
  --jb-text: #f1f2fa;
  --jb-dim: rgb(241 242 250 / 0.6);
  --jb-gold: #ffc94d;
  --jb-on-gold: #2a1d00;
  --jb-gold-deep: #c9962a;
  --jb-title: #ffc94d;
  --jb-score: #ffc94d;
  --jb-cat-bg: #2b3070;
  --jb-cat-text: #ffffff;
  --jb-cell-bg: #1f2342;
  --jb-cell-hover: #282d58;
  --jb-cell-border: rgb(255 201 77 / 0.16);
  --jb-cell-text: #ffc94d;
  --jb-used-bg: #181a33;
  --jb-used-border: transparent;
}
/* paper: light and clean - for a projector in a bright room */
.jb--paper {
  --jb-bg: #f6f2ea;
  --jb-panel: #ffffff;
  --jb-panel-2: #ede7db;
  --jb-line: rgb(28 26 23 / 0.2);
  --jb-text: #1c1a17;
  --jb-dim: rgb(28 26 23 / 0.6);
  --jb-gold: #e2553f;
  --jb-on-gold: #ffffff;
  --jb-gold-deep: #a93a28;
  --jb-title: #1c1a17;
  --jb-score: #1c1a17;
  --jb-red: #d33b2c;
  --jb-green: #2e9e5b;
  --jb-cat-bg: #1c1a17;
  --jb-cat-text: #f6f2ea;
  --jb-cell-bg: #ffffff;
  --jb-cell-hover: #fff6ea;
  --jb-cell-border: rgb(28 26 23 / 0.08);
  --jb-cell-text: #e2553f;
  --jb-used-bg: #ede7db;
  --jb-used-border: transparent;
}
.jb.is-full { border-radius: 0; min-height: 100vh; height: 100vh; }
.jb:fullscreen { border-radius: 0; }

.jb-top { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.jb-title { margin: 0; font-family: var(--font-display); font-weight: 700; font-size: clamp(1.4rem, 2.6vw, 2.6rem); color: var(--jb-title); letter-spacing: 0.01em; }
.jb-tools { display: flex; gap: 6px; flex-wrap: wrap; }
.jb-tool, .jb :deep(.jb-timer .jb-tool) { border: 1px solid var(--jb-line); background: var(--jb-panel); color: var(--jb-text); padding: 6px 12px; border-radius: 999px; font: inherit; font-size: 0.85rem; cursor: pointer; }
.jb-tool:hover:not(:disabled), .jb :deep(.jb-timer .jb-tool:hover) { border-color: var(--jb-gold); color: var(--jb-gold); }
.jb-tool:disabled { opacity: 0.4; cursor: default; }

/* scores */
.jb-teams { display: grid; grid-template-columns: repeat(var(--n), minmax(0, 1fr)); gap: clamp(8px, 1.2vw, 16px); }
.jb-team { position: relative; border-radius: 12px; background: var(--jb-panel); border: 2px solid transparent; transition: border-color 0.2s, box-shadow 0.2s; }
.jb-team.is-picking { border-color: var(--jb-gold); box-shadow: 0 0 0 4px color-mix(in srgb, var(--jb-gold) 18%, transparent); }
.jb-team-main { width: 100%; display: grid; justify-items: center; gap: 2px; padding: clamp(8px, 1.2vw, 16px) 10px; background: none; border: none; color: inherit; font: inherit; cursor: pointer; }
.jb-team-name { font-weight: 700; font-size: clamp(1rem, 1.7vw, 1.6rem); }
.jb-team-players { font-size: clamp(0.72rem, 0.95vw, 0.95rem); color: var(--jb-dim); text-align: center; }
.jb-team-score { font-family: var(--font-display); font-weight: 800; font-size: clamp(1.8rem, 4vw, 4rem); line-height: 1.05; color: var(--jb-score); font-variant-numeric: tabular-nums; }
.jb-team-score.is-neg { color: var(--jb-red); }
.jb-team.is-leader .jb-team-name::before { content: '★ '; color: var(--jb-gold); }
.jb-team-turn { position: absolute; top: -10px; left: 50%; translate: -50% 0; background: var(--jb-gold); color: var(--jb-on-gold); font-size: 0.72rem; font-weight: 800; text-transform: uppercase; letter-spacing: 0.08em; padding: 2px 10px; border-radius: 999px; }
.jb-adjust { position: absolute; top: 6px; right: 6px; display: flex; gap: 4px; opacity: 0; transition: opacity 0.15s; }
.jb-team:hover .jb-adjust, .jb-team:focus-within .jb-adjust { opacity: 1; }
.jb-adjust button { border: none; background: var(--jb-panel-2); color: var(--jb-text); font-size: 0.72rem; padding: 3px 6px; border-radius: 6px; cursor: pointer; }

/* board */
.jb-board { flex: 1; display: grid; grid-template-columns: repeat(var(--cols), minmax(0, 1fr)); grid-auto-rows: minmax(0, 1fr); grid-template-rows: auto; gap: clamp(6px, 0.8vw, 12px); min-height: 0; }
.jb-cat { display: grid; place-items: center; text-align: center; padding: clamp(8px, 1vw, 14px) 6px; border-radius: 10px; background: var(--jb-cat-bg); color: var(--jb-cat-text); font-weight: 800; text-transform: uppercase; letter-spacing: 0.04em; font-size: clamp(0.8rem, 1.35vw, 1.4rem); line-height: 1.15; overflow-wrap: anywhere; }
.jb-cell { min-height: clamp(54px, 9vh, 140px); border-radius: 10px; border: 2px solid var(--jb-cell-border); background: var(--jb-cell-bg); color: var(--jb-cell-text); font-family: var(--font-display); font-weight: 800; font-size: clamp(1.4rem, 3.4vw, 3.6rem); cursor: pointer; transition: transform 0.12s, background 0.2s; font-variant-numeric: tabular-nums; }
.jb-cell:hover:not(.is-used) { transform: translateY(-2px); background: var(--jb-cell-hover); }
.jb-cell.is-used { background: var(--jb-used-bg); border-color: var(--jb-used-border); color: transparent; cursor: pointer; }
.jb-cell.is-empty:not(.is-used) { opacity: 0.45; border-style: dashed; }

.jb-done { text-align: center; display: grid; justify-items: center; gap: 8px; }
.jb-done p { margin: 0; font-size: 1.2rem; color: var(--jb-dim); }

/* opened tile + final + end */
.jb-overlay { position: absolute; inset: 0; z-index: 5; display: flex; flex-direction: column; align-items: center; justify-content: safe center; gap: clamp(12px, 2vh, 26px); padding: clamp(56px, 6vw, 88px) clamp(20px, 4vw, 64px) clamp(20px, 4vw, 64px); background: var(--jb-bg); text-align: center; animation: jb-in 0.25s ease-out; overflow-y: auto; }
@keyframes jb-in { from { opacity: 0; transform: scale(0.97); } }
.jb-overlay-top { position: absolute; top: clamp(14px, 2vw, 28px); left: clamp(14px, 2vw, 28px); right: clamp(14px, 2vw, 28px); display: flex; justify-content: space-between; align-items: center; gap: 10px; }
.jb-kicker { color: var(--jb-gold); font-weight: 800; text-transform: uppercase; letter-spacing: 0.12em; font-size: clamp(0.85rem, 1.3vw, 1.3rem); }
.jb-question { margin: 0; max-width: 28ch; font-family: var(--font-display); font-weight: 600; font-size: calc(clamp(1.6rem, 4vw, 4.4rem) * var(--q-scale, 1)); line-height: 1.15; white-space: pre-line; }
.jb-question.is-m { font-size: calc(clamp(1.4rem, 3.2vw, 3.4rem) * var(--q-scale, 1)); max-width: 32ch; }
.jb-question.is-l { font-size: calc(clamp(1.2rem, 2.5vw, 2.6rem) * var(--q-scale, 1)); max-width: 40ch; line-height: 1.2; }
.jb-question.is-xl { font-size: calc(clamp(1.05rem, 2vw, 2.1rem) * var(--q-scale, 1)); max-width: 48ch; line-height: 1.25; }
.jb-image { max-width: min(70vw, 900px); max-height: calc(34vh * var(--q-scale, 1)); flex-shrink: 0; object-fit: contain; border-radius: 10px; box-shadow: 0 10px 40px rgb(0 0 0 / 0.25); }
.jb-image.is-small { max-height: calc(24vh * var(--q-scale, 1)); }
/* no question text: the picture / video gets the room the text would have had */
.jb-image.is-alone { max-width: min(86vw, 1200px); max-height: calc(62vh * var(--q-scale, 1)); }
.jb-answer { margin: 0; padding: 10px 26px; border-radius: 12px; background: var(--jb-gold); color: var(--jb-on-gold); font-weight: 800; font-size: clamp(1.3rem, 3vw, 3rem); animation: jb-in 0.3s ease-out; }
.jb-double { margin: 0; font-family: var(--font-display); font-size: clamp(3rem, 9vw, 9rem); color: var(--jb-gold); animation: jb-pulse 1.2s ease-in-out infinite alternate; }
@keyframes jb-pulse { to { transform: scale(1.06); text-shadow: 0 0 40px color-mix(in srgb, var(--jb-gold) 50%, transparent); } }
.jb-lead { margin: 0; color: var(--jb-dim); font-size: clamp(0.95rem, 1.4vw, 1.3rem); max-width: 50ch; }
.jb-lead--small { font-size: clamp(0.85rem, 1.1vw, 1.05rem); }

.jb-big { border: none; background: var(--jb-gold); color: var(--jb-on-gold); font: inherit; font-weight: 800; font-size: clamp(1rem, 1.5vw, 1.4rem); padding: 12px 28px; border-radius: 999px; cursor: pointer; box-shadow: 0 4px 0 var(--jb-gold-deep); }
.jb-big small { font-weight: 600; opacity: 0.65; font-size: 0.75em; }
.jb-big:active { translate: 0 2px; box-shadow: 0 2px 0 var(--jb-gold-deep); }
.jb-big:disabled { opacity: 0.5; cursor: default; }
.jb-big--quiet { background: var(--jb-panel-2); color: var(--jb-text); box-shadow: none; }

:deep(.jb-timer) { display: flex; align-items: center; gap: 10px; width: min(560px, 80%); justify-content: center; }
:deep(.jb-timer-bar) { position: relative; flex: 1; height: 28px; border-radius: 999px; background: var(--jb-panel-2); overflow: hidden; }
:deep(.jb-timer-bar span) { position: absolute; inset: 0 auto 0 0; background: linear-gradient(90deg, var(--jb-green), var(--jb-gold)); transition: width 0.1s linear; }
:deep(.jb-timer-bar b) { position: relative; display: block; text-align: center; line-height: 28px; font-size: 0.95rem; text-shadow: 0 1px 2px rgb(0 0 0 / 0.6); }
:deep(.jb-timer-bar.is-out) { background: var(--jb-red); animation: jb-flash 0.5s 3; }
@keyframes jb-flash { 50% { opacity: 0.5; } }

.jb-judge { display: grid; gap: 8px; width: min(640px, 100%); }
.jb-judge-row { display: grid; grid-template-columns: 1fr auto auto; gap: 8px; align-items: center; background: var(--jb-panel); padding: 8px 10px 8px 16px; border-radius: 12px; text-align: left; }
.jb-judge-name { font-weight: 700; font-size: clamp(0.95rem, 1.3vw, 1.2rem); }
.jb-judge-name small { font-weight: 500; color: var(--jb-dim); margin-left: 6px; }
.jb-ok, .jb-no { border: 2px solid; background: transparent; font: inherit; font-weight: 700; padding: 7px 14px; border-radius: 999px; cursor: pointer; }
.jb-ok { color: var(--jb-green); border-color: rgb(76 194 122 / 0.5); }
.jb-no { color: var(--jb-red); border-color: rgb(216 67 77 / 0.5); }
.jb-ok.is-on { background: var(--jb-green); color: #062012; border-color: var(--jb-green); }
.jb-no.is-on { background: var(--jb-red); color: #fff; border-color: var(--jb-red); }
.jb-ok:disabled:not(.is-on), .jb-no:disabled:not(.is-on) { opacity: 0.3; cursor: default; }

.jb-final, .jb-end { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: clamp(12px, 2vh, 24px); text-align: center; }
.jb-final-cat { margin: 0; font-family: var(--font-display); font-size: clamp(2rem, 5vw, 5rem); }
.jb-wagers { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 10px; width: min(820px, 100%); }
.jb-wagers--one { grid-template-columns: minmax(0, 260px); justify-content: center; }
.jb-wager { display: grid; gap: 6px; background: var(--jb-panel); padding: 12px; border-radius: 12px; text-align: left; font-weight: 700; }
.jb-wager small { color: var(--jb-dim); font-weight: 500; margin-left: 4px; }
.jb-wager input, .jb-wager select { margin: 0; width: 100%; font: inherit; font-size: 1.3rem; padding: 8px 10px; border-radius: 8px; border: 1px solid var(--jb-line); background: var(--jb-bg); color: var(--jb-text); }
.jb-winner { margin: 0; font-family: var(--font-display); font-size: clamp(2.6rem, 8vw, 8rem); color: var(--jb-gold); line-height: 1; animation: jb-pulse 1.4s ease-in-out infinite alternate; }
.jb-ranking { list-style: none; margin: 0; padding: 0; display: grid; gap: 6px; width: min(480px, 100%); counter-reset: r; }
.jb-ranking li { counter-increment: r; display: flex; justify-content: space-between; gap: 12px; background: var(--jb-panel); padding: 10px 16px; border-radius: 10px; font-size: clamp(1rem, 1.6vw, 1.5rem); }
.jb-ranking li span::before { content: counter(r) '. '; color: var(--jb-dim); }
.jb-ranking li strong { color: var(--jb-gold); font-variant-numeric: tabular-nums; }

@media (max-width: 640px) {
  .jb-teams { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .jb-judge-row { grid-template-columns: 1fr; }
}
</style>
