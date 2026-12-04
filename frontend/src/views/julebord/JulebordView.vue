<template>
  <div class="dq-page dq-page--wide">
    <!-- ============================================================ setup -->
    <template v-if="state.phase === 'setup'">
      <header class="dq-hero">
        <span class="dq-eyebrow">Julebord · bare for admin</span>
        <h1 class="dq-title">Kategoribrettet</h1>
        <p class="dq-sub">Legg inn lag og spørsmål, og trykk «Start spillet». Under spillet styrer du alt fra denne maskinen mens storskjermen viser det samme. Siden finnes ikke i menyen og lagrer ingenting på serveren.</p>
      </header>
      <JulebordSetup @start="start" />
    </template>

    <!-- ============================================================ the show -->
    <div v-else ref="stage" class="jb" :class="{ 'is-full': isFull }">
      <div class="jb-snow" aria-hidden="true"><i v-for="n in 24" :key="n" :style="flake(n)"></i></div>

      <header class="jb-top">
        <h1 class="jb-title">{{ state.title }}</h1>
        <div class="jb-tools">
          <button type="button" class="jb-tool" :disabled="!state.log.length" :title="lastLogLabel" @click="undo">↶ Angre poeng</button>
          <button v-if="state.phase === 'board' && state.final.enabled" type="button" class="jb-tool" @click="startFinal">Til finalen</button>
          <button v-if="state.phase !== 'board'" type="button" class="jb-tool" @click="state.phase = 'board'">Brettet</button>
          <button type="button" class="jb-tool" @click="toSetup">Oppsett</button>
          <button type="button" class="jb-tool" @click="toggleFull">{{ isFull ? 'Avslutt fullskjerm' : 'Fullskjerm' }}</button>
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
          <button type="button" class="jb-team-main" title="Gi dette laget valget" @click="state.picking = t.id">
            <span class="jb-team-name">{{ t.name }}</span>
            <span v-if="t.players" class="jb-team-players">{{ t.players }}</span>
            <span class="jb-team-score" :class="{ 'is-neg': t.score < 0 }">{{ t.score }}</span>
            <span v-if="state.phase === 'board' && state.picking === t.id" class="jb-team-turn">velger</span>
          </button>
          <div class="jb-adjust">
            <button type="button" :aria-label="'Trekk 100 fra ' + t.name" @click="score(t, -100, 'justert')">−100</button>
            <button type="button" :aria-label="'Gi 100 til ' + t.name" @click="score(t, 100, 'justert')">+100</button>
          </div>
        </div>
      </div>

      <!-- the board -->
      <div v-if="state.phase === 'board'" class="jb-board" :style="{ '--cols': state.categories.length }">
        <div v-for="c in state.categories" :key="'h' + c.id" class="jb-cat">{{ c.name }}</div>
        <template v-for="row in rows" :key="'r' + row">
          <button
            v-for="(c, ci) in state.categories"
            :key="c.id + '-' + row"
            type="button"
            class="jb-cell"
            :class="{ 'is-used': c.tiles[row]?.used, 'is-empty': c.tiles[row] && !c.tiles[row].q.trim() }"
            :disabled="!c.tiles[row]"
            @click="openTile(ci, row)"
          >
            <template v-if="c.tiles[row] && !c.tiles[row].used">{{ c.tiles[row].value }}</template>
          </button>
        </template>
      </div>
      <div v-if="state.phase === 'board' && boardDone" class="jb-done">
        <p>Brettet er tomt!</p>
        <button v-if="state.final.enabled" type="button" class="jb-big" @click="startFinal">Til finalen →</button>
        <button v-else type="button" class="jb-big" @click="state.phase = 'end'">Kår vinneren →</button>
      </div>

      <!-- the final -->
      <section v-if="state.phase === 'final'" class="jb-final">
        <span class="jb-kicker">Finale</span>
        <h2 class="jb-final-cat">{{ state.final.category || 'Siste spørsmål' }}</h2>

        <template v-if="finalStep === 'wager'">
          <p class="jb-lead">Hvert lag satser så mye de tør av poengene sine. Riktig svar gir innsatsen, feil svar koster den.</p>
          <div class="jb-wagers">
            <label v-for="t in state.teams" :key="t.id" class="jb-wager">
              <span>{{ t.name }} <small>maks {{ Math.max(0, t.score) }}</small></span>
              <input v-model.number="finalWagers[t.id]" type="number" min="0" :max="Math.max(0, t.score)" step="100" inputmode="numeric" />
            </label>
          </div>
          <button type="button" class="jb-big" @click="finalStep = 'question'">Vis spørsmålet →</button>
        </template>

        <template v-else>
          <p class="jb-question">{{ state.final.q }}</p>
          <Countdown :seconds="state.timerSeconds" />
          <p v-if="finalShown" class="jb-answer">{{ state.final.a }}</p>
          <button v-else type="button" class="jb-big" @click="finalShown = true">Vis svaret</button>
          <div class="jb-judge">
            <div v-for="t in state.teams" :key="t.id" class="jb-judge-row">
              <span class="jb-judge-name">{{ t.name }} <small>satset {{ wagerOf(t) }}</small></span>
              <button type="button" class="jb-ok" :class="{ 'is-on': finalMarks[t.id] === 'ok' }" :disabled="!!finalMarks[t.id]" @click="markFinal(t, 'ok')">✓ Riktig</button>
              <button type="button" class="jb-no" :class="{ 'is-on': finalMarks[t.id] === 'no' }" :disabled="!!finalMarks[t.id]" @click="markFinal(t, 'no')">✗ Feil</button>
            </div>
          </div>
          <button type="button" class="jb-big" @click="state.phase = 'end'">Kår vinneren →</button>
        </template>
      </section>

      <!-- the end -->
      <section v-if="state.phase === 'end'" class="jb-end">
        <span class="jb-kicker">Vinneren er</span>
        <h2 class="jb-winner">{{ winners.map(t => t.name).join(' og ') }}</h2>
        <p v-if="winners.length === 1 && winners[0].players" class="jb-lead">{{ winners[0].players }}</p>
        <ol class="jb-ranking">
          <li v-for="t in ranking" :key="t.id"><span>{{ t.name }}</span><strong>{{ t.score }}</strong></li>
        </ol>
      </section>

      <!-- one tile, opened -->
      <div v-if="tile" class="jb-overlay" role="dialog" aria-modal="true" :aria-label="tileCat.name + ' ' + tile.value">
        <div class="jb-overlay-top">
          <span class="jb-kicker">{{ tileCat.name }} · {{ tile.value }}</span>
          <button v-if="!touched" type="button" class="jb-tool" @click="closeTile(false)">Feil rute - lukk</button>
        </div>

        <!-- a double: the team that picked it bets first -->
        <template v-if="tile.double && !doubleReady">
          <h2 class="jb-double">Dobbel!</h2>
          <p class="jb-lead">Laget som valgte ruta, svarer alene og satser selv.</p>
          <div class="jb-wagers jb-wagers--one">
            <label class="jb-wager">
              <span>Lag</span>
              <select v-model="doubleTeam">
                <option v-for="t in state.teams" :key="t.id" :value="t.id">{{ t.name }}</option>
              </select>
            </label>
            <label class="jb-wager">
              <span>Innsats <small>maks {{ doubleMax }}</small></span>
              <input v-model.number="doubleWager" type="number" min="0" :max="doubleMax" step="100" inputmode="numeric" />
            </label>
          </div>
          <button type="button" class="jb-big" :disabled="!doubleTeam" @click="doubleReady = true">Vis spørsmålet →</button>
        </template>

        <template v-else>
          <p class="jb-question">{{ tile.q || '(tom rute)' }}</p>
          <img v-if="tile.image" :src="tile.image" alt="" class="jb-image" />
          <Countdown :key="tileKey" :seconds="state.timerSeconds" />
          <p v-if="shown" class="jb-answer">{{ tile.a }}</p>
          <button v-else type="button" class="jb-big" @click="shown = true">Vis svaret <small>(mellomrom)</small></button>

          <div class="jb-judge">
            <div v-for="t in judgeTeams" :key="t.id" class="jb-judge-row">
              <span class="jb-judge-name">{{ t.name }}<small v-if="tile.double"> satset {{ clampDouble }}</small></span>
              <button type="button" class="jb-ok" :class="{ 'is-on': marks[t.id] === 'ok' }" :disabled="!!marks[t.id] || anyOk" @click="mark(t, 'ok')">✓ Riktig{{ ' +' + worth }}</button>
              <button type="button" class="jb-no" :class="{ 'is-on': marks[t.id] === 'no' }" :disabled="!!marks[t.id] || anyOk" @click="mark(t, 'no')">✗ Feil{{ minusOnWrong ? ' −' + worth : '' }}</button>
            </div>
          </div>
          <button type="button" class="jb-big jb-big--quiet" @click="closeTile(true)">Tilbake til brettet</button>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, defineComponent, h, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import JulebordSetup from './JulebordSetup.vue'
import { state } from './store'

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
        ? h('button', { type: 'button', class: 'jb-tool', onClick: run }, `Start nedtelling (${props.seconds} s)`)
        : h('div', { class: ['jb-timer-bar', { 'is-out': left.value <= 0 }] }, [
            h('span', { style: { width: (left.value / props.seconds) * 100 + '%' } }),
            h('b', {}, left.value <= 0 ? 'Tiden er ute!' : Math.ceil(left.value) + ' s')
          ]),
      left.value !== null ? h('button', { type: 'button', class: 'jb-tool', onClick: run }, 'På nytt') : null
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

// ---- starting and leaving
function start() {
  state.teams.forEach(t => { t.score = 0 })
  state.categories.forEach(c => c.tiles.forEach(t => { t.used = false }))
  state.log = []
  state.picking = state.teams[0]?.id ?? null
  state.phase = 'board'
}
function toSetup() {
  if (!confirm('Gå til oppsettet? Poengene står, men «Start spillet» der begynner på nytt fra null.')) return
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
  return `Angre ${last.delta > 0 ? '+' : ''}${last.delta} til ${byId(last.teamId)?.name || '?'} (${last.label})`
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
const doubleTeam = ref(null)
const doubleWager = ref(0)

const minusOnWrong = computed(() => state.minusOnWrong || !!tile.value?.double)
const doubleMax = computed(() => Math.max(byId(doubleTeam.value)?.score || 0, 500))
const clampDouble = computed(() => Math.min(Math.max(0, Math.round(doubleWager.value || 0)), doubleMax.value))
const worth = computed(() => (tile.value?.double ? clampDouble.value : tile.value?.value || 0))
const judgeTeams = computed(() => (tile.value?.double ? state.teams.filter(t => t.id === doubleTeam.value) : state.teams))
const anyOk = computed(() => Object.values(marks).includes('ok'))
const touched = computed(() => shown.value || Object.keys(marks).length > 0 || doubleReady.value)

function openTile(ci, row) {
  const t = state.categories[ci].tiles[row]
  if (!t) return
  if (t.used) {
    if (!confirm(`Åpne «${state.categories[ci].name} ${t.value}» igjen?`)) return
    t.used = false
  }
  open.value = { ci, row }
  tileKey.value++
  shown.value = false
  Object.keys(marks).forEach(k => delete marks[k])
  doubleReady.value = false
  doubleTeam.value = state.picking ?? state.teams[0]?.id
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
function closeTile(used) {
  if (!tile.value) return
  if (used) {
    tile.value.used = true
    const winner = Object.keys(marks).find(id => marks[id] === 'ok')
    if (winner) state.picking = winner
  }
  open.value = null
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
  score(team, verdict === 'ok' ? w : -w, 'finale')
}

// ---- keys: space shows the answer, escape leaves an untouched tile
function onKey(e) {
  if (!tile.value || e.target.closest?.('input, select, textarea')) return
  if (e.key === ' ' && (!tile.value.double || doubleReady.value)) { e.preventDefault(); shown.value = true }
  if (e.key === 'Escape' && !touched.value) closeTile(false)
}

// a few snowflakes behind the board
const flake = n => ({
  left: ((n * 37) % 100) + '%',
  animationDelay: -((n * 1.7) % 14) + 's',
  animationDuration: 10 + ((n * 3) % 9) + 's',
  opacity: 0.15 + ((n * 7) % 10) / 40,
  transform: `scale(${0.5 + ((n * 5) % 10) / 12})`
})

onMounted(() => {
  document.addEventListener('fullscreenchange', onFullChange)
  window.addEventListener('keydown', onKey)
})
onBeforeUnmount(() => {
  document.removeEventListener('fullscreenchange', onFullChange)
  window.removeEventListener('keydown', onKey)
})

// a team that was removed in the setup can't hold the choice
watch(() => state.teams.map(t => t.id).join(), () => {
  if (state.picking && !byId(state.picking)) state.picking = state.teams[0]?.id ?? null
})
</script>

<style scoped>
.jb {
  --jb-bg: #0c241d;
  --jb-bg2: #133a2e;
  --jb-tile: #174536;
  --jb-tile-hi: #1e5843;
  --jb-gold: #f0c35a;
  --jb-red: #d8434d;
  --jb-green: #4cc27a;
  --jb-text: #f6f1e3;
  --jb-dim: rgb(246 241 227 / 0.62);
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: clamp(12px, 1.6vw, 22px);
  padding: clamp(14px, 2vw, 32px);
  min-height: calc(100vh - 140px);
  border-radius: 10px;
  background: radial-gradient(ellipse at 50% -10%, #1f5a45 0%, var(--jb-bg) 55%) , var(--jb-bg);
  color: var(--jb-text);
  font-family: var(--font-body);
}
.jb.is-full { border-radius: 0; min-height: 100vh; height: 100vh; }
.jb:fullscreen { border-radius: 0; }

/* snow */
.jb-snow { position: absolute; inset: 0; z-index: -1; pointer-events: none; }
.jb-snow i { position: absolute; top: -12px; width: 8px; height: 8px; border-radius: 50%; background: #fff; animation: jb-fall linear infinite; }
@keyframes jb-fall { to { top: 105%; translate: 30px 0; } }
@media (prefers-reduced-motion: reduce) { .jb-snow { display: none; } }

.jb-top { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.jb-title { margin: 0; font-family: var(--font-display); font-weight: 700; font-size: clamp(1.4rem, 2.6vw, 2.6rem); color: var(--jb-gold); letter-spacing: 0.01em; }
.jb-tools { display: flex; gap: 6px; flex-wrap: wrap; }
.jb-tool, .jb :deep(.jb-timer .jb-tool) { border: 1px solid rgb(246 241 227 / 0.25); background: rgb(0 0 0 / 0.2); color: var(--jb-text); padding: 6px 12px; border-radius: 999px; font: inherit; font-size: 0.85rem; cursor: pointer; }
.jb-tool:hover:not(:disabled), .jb :deep(.jb-timer .jb-tool:hover) { border-color: var(--jb-gold); color: var(--jb-gold); }
.jb-tool:disabled { opacity: 0.4; cursor: default; }

/* scores */
.jb-teams { display: grid; grid-template-columns: repeat(var(--n), minmax(0, 1fr)); gap: clamp(8px, 1.2vw, 16px); }
.jb-team { position: relative; border-radius: 12px; background: rgb(0 0 0 / 0.25); border: 2px solid transparent; transition: border-color 0.2s, box-shadow 0.2s; }
.jb-team.is-picking { border-color: var(--jb-gold); box-shadow: 0 0 0 4px rgb(240 195 90 / 0.18); }
.jb-team-main { width: 100%; display: grid; justify-items: center; gap: 2px; padding: clamp(8px, 1.2vw, 16px) 10px; background: none; border: none; color: inherit; font: inherit; cursor: pointer; }
.jb-team-name { font-weight: 700; font-size: clamp(1rem, 1.7vw, 1.6rem); }
.jb-team-players { font-size: clamp(0.72rem, 0.95vw, 0.95rem); color: var(--jb-dim); text-align: center; }
.jb-team-score { font-family: var(--font-display); font-weight: 800; font-size: clamp(1.8rem, 4vw, 4rem); line-height: 1.05; color: var(--jb-gold); font-variant-numeric: tabular-nums; }
.jb-team-score.is-neg { color: var(--jb-red); }
.jb-team.is-leader .jb-team-name::before { content: '★ '; color: var(--jb-gold); }
.jb-team-turn { position: absolute; top: -10px; left: 50%; translate: -50% 0; background: var(--jb-gold); color: #2a1d00; font-size: 0.72rem; font-weight: 800; text-transform: uppercase; letter-spacing: 0.08em; padding: 2px 10px; border-radius: 999px; }
.jb-adjust { position: absolute; top: 6px; right: 6px; display: flex; gap: 4px; opacity: 0; transition: opacity 0.15s; }
.jb-team:hover .jb-adjust, .jb-team:focus-within .jb-adjust { opacity: 1; }
.jb-adjust button { border: none; background: rgb(0 0 0 / 0.4); color: var(--jb-text); font-size: 0.72rem; padding: 3px 6px; border-radius: 6px; cursor: pointer; }

/* board */
.jb-board { flex: 1; display: grid; grid-template-columns: repeat(var(--cols), minmax(0, 1fr)); grid-auto-rows: minmax(0, 1fr); grid-template-rows: auto; gap: clamp(6px, 0.8vw, 12px); min-height: 0; }
.jb-cat { display: grid; place-items: center; text-align: center; padding: clamp(8px, 1vw, 14px) 6px; border-radius: 10px; background: var(--jb-red); color: #fff; font-weight: 800; text-transform: uppercase; letter-spacing: 0.04em; font-size: clamp(0.8rem, 1.35vw, 1.4rem); line-height: 1.15; overflow-wrap: anywhere; box-shadow: inset 0 -4px 0 rgb(0 0 0 / 0.18); }
.jb-cell { min-height: clamp(54px, 9vh, 140px); border-radius: 10px; border: 1px solid rgb(240 195 90 / 0.18); background: linear-gradient(180deg, var(--jb-tile-hi), var(--jb-tile)); color: var(--jb-gold); font-family: var(--font-display); font-weight: 800; font-size: clamp(1.4rem, 3.4vw, 3.6rem); cursor: pointer; transition: transform 0.12s, background 0.2s; text-shadow: 0 2px 0 rgb(0 0 0 / 0.3); }
.jb-cell:hover:not(.is-used) { transform: translateY(-2px); background: linear-gradient(180deg, #24684f, var(--jb-tile-hi)); }
.jb-cell.is-used { background: rgb(0 0 0 / 0.18); border-color: rgb(246 241 227 / 0.06); cursor: pointer; }
.jb-cell.is-empty:not(.is-used) { color: rgb(240 195 90 / 0.45); border-style: dashed; }

.jb-done { text-align: center; display: grid; justify-items: center; gap: 8px; }
.jb-done p { margin: 0; font-size: 1.2rem; color: var(--jb-dim); }

/* opened tile + final + end */
.jb-overlay { position: absolute; inset: 0; z-index: 5; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: clamp(12px, 2vh, 26px); padding: clamp(20px, 4vw, 64px); background: radial-gradient(ellipse at 50% 0%, #1f5a45 0%, var(--jb-bg) 70%); text-align: center; animation: jb-in 0.25s ease-out; overflow-y: auto; }
@keyframes jb-in { from { opacity: 0; transform: scale(0.97); } }
.jb-overlay-top { position: absolute; top: clamp(14px, 2vw, 28px); left: clamp(14px, 2vw, 28px); right: clamp(14px, 2vw, 28px); display: flex; justify-content: space-between; align-items: center; gap: 10px; }
.jb-kicker { color: var(--jb-gold); font-weight: 800; text-transform: uppercase; letter-spacing: 0.12em; font-size: clamp(0.85rem, 1.3vw, 1.3rem); }
.jb-question { margin: 0; max-width: 28ch; font-family: var(--font-display); font-weight: 600; font-size: clamp(1.6rem, 4vw, 4.4rem); line-height: 1.15; white-space: pre-line; }
.jb-image { max-width: min(70vw, 900px); max-height: 38vh; object-fit: contain; border-radius: 10px; box-shadow: 0 10px 40px rgb(0 0 0 / 0.4); }
.jb-answer { margin: 0; padding: 10px 26px; border-radius: 12px; background: var(--jb-gold); color: #2a1d00; font-weight: 800; font-size: clamp(1.3rem, 3vw, 3rem); animation: jb-in 0.3s ease-out; }
.jb-double { margin: 0; font-family: var(--font-display); font-size: clamp(3rem, 9vw, 9rem); color: var(--jb-gold); animation: jb-pulse 1.2s ease-in-out infinite alternate; }
@keyframes jb-pulse { to { transform: scale(1.06); text-shadow: 0 0 40px rgb(240 195 90 / 0.5); } }
.jb-lead { margin: 0; color: var(--jb-dim); font-size: clamp(0.95rem, 1.4vw, 1.3rem); max-width: 50ch; }

.jb-big { border: none; background: var(--jb-gold); color: #2a1d00; font: inherit; font-weight: 800; font-size: clamp(1rem, 1.5vw, 1.4rem); padding: 12px 28px; border-radius: 999px; cursor: pointer; box-shadow: 0 4px 0 #b8892a; }
.jb-big small { font-weight: 600; opacity: 0.65; font-size: 0.75em; }
.jb-big:active { translate: 0 2px; box-shadow: 0 2px 0 #b8892a; }
.jb-big:disabled { opacity: 0.5; cursor: default; }
.jb-big--quiet { background: rgb(246 241 227 / 0.12); color: var(--jb-text); box-shadow: none; }

:deep(.jb-timer) { display: flex; align-items: center; gap: 10px; width: min(560px, 80%); justify-content: center; }
:deep(.jb-timer-bar) { position: relative; flex: 1; height: 28px; border-radius: 999px; background: rgb(0 0 0 / 0.35); overflow: hidden; }
:deep(.jb-timer-bar span) { position: absolute; inset: 0 auto 0 0; background: linear-gradient(90deg, var(--jb-green), var(--jb-gold)); transition: width 0.1s linear; }
:deep(.jb-timer-bar b) { position: relative; display: block; text-align: center; line-height: 28px; font-size: 0.95rem; text-shadow: 0 1px 2px rgb(0 0 0 / 0.6); }
:deep(.jb-timer-bar.is-out) { background: var(--jb-red); animation: jb-flash 0.5s 3; }
@keyframes jb-flash { 50% { opacity: 0.5; } }

.jb-judge { display: grid; gap: 8px; width: min(640px, 100%); }
.jb-judge-row { display: grid; grid-template-columns: 1fr auto auto; gap: 8px; align-items: center; background: rgb(0 0 0 / 0.22); padding: 8px 10px 8px 16px; border-radius: 12px; text-align: left; }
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
.jb-wagers--one { grid-template-columns: repeat(2, minmax(0, 220px)); justify-content: center; }
.jb-wager { display: grid; gap: 6px; background: rgb(0 0 0 / 0.25); padding: 12px; border-radius: 12px; text-align: left; font-weight: 700; }
.jb-wager small { color: var(--jb-dim); font-weight: 500; margin-left: 4px; }
.jb-wager input, .jb-wager select { margin: 0; width: 100%; font: inherit; font-size: 1.3rem; padding: 8px 10px; border-radius: 8px; border: 1px solid rgb(246 241 227 / 0.3); background: rgb(0 0 0 / 0.3); color: var(--jb-text); }
.jb-winner { margin: 0; font-family: var(--font-display); font-size: clamp(2.6rem, 8vw, 8rem); color: var(--jb-gold); line-height: 1; animation: jb-pulse 1.4s ease-in-out infinite alternate; }
.jb-ranking { list-style: none; margin: 0; padding: 0; display: grid; gap: 6px; width: min(480px, 100%); counter-reset: r; }
.jb-ranking li { counter-increment: r; display: flex; justify-content: space-between; gap: 12px; background: rgb(0 0 0 / 0.25); padding: 10px 16px; border-radius: 10px; font-size: clamp(1rem, 1.6vw, 1.5rem); }
.jb-ranking li span::before { content: counter(r) '. '; color: var(--jb-dim); }
.jb-ranking li strong { color: var(--jb-gold); font-variant-numeric: tabular-nums; }

@media (max-width: 640px) {
  .jb-teams { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .jb-judge-row { grid-template-columns: 1fr; }
}
</style>
