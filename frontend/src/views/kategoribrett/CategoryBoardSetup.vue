<template>
  <div class="jbs">
    <!-- ============ the list: what the page shows when you come to it -->
    <template v-if="!state.editing">
    <p v-if="opening" class="jbs-card jbs-loading">{{ $t('Henter brettet fra kontoen din…') }}</p>
    <section v-else class="jbs-card">
      <div class="jbs-head">
        <h2>{{ $t('Mine brett') }}</h2>
        <div class="jbs-actions">
          <button type="button" class="btn btn-secondary btn-sm" @click="newBoard">{{ $t('+ Nytt brett') }}</button>
        </div>
      </div>
      <template v-if="canSave">
        <p v-if="loadingList" class="jbs-hint">{{ $t('Henter brettene dine…') }}</p>
        <p v-else-if="!boards.length" class="jbs-hint">{{ $t('Du har ingen lagrede brett ennå. Trykk «+ Nytt brett» for å lage ditt første.') }}</p>
        <ul v-else class="jbs-boards">
          <li v-for="b in boards" :key="b.id" class="jbs-board">
            <button type="button" class="jbs-board-open" @click="openBoard(b)">
              <strong>{{ b.title }}</strong>
              <small>{{ $t('{0} kategorier · {1} spørsmål · endret {2}', [b.categories, b.questions, shortDate(b.updatedAt)]) }}</small>
            </button>
            <button type="button" class="btn btn-secondary btn-sm" @click="openBoard(b)">{{ $t('Åpne') }}</button>
            <button type="button" class="jbs-x" :aria-label="$t('Slett «{0}»', [b.title])" @click="removeBoard(b)">✕</button>
          </li>
        </ul>
        <p class="jbs-hint">{{ $t('Du kan ha opptil {0} brett. Bare du ser dem.', [MAX_BOARDS]) }}</p>
      </template>
      <p v-else class="jbs-hint">
        {{ $t('Du er ikke logget inn, så brett du lager, lagres ikke - de forsvinner når du lukker siden. Last dem ned som fil hvis du vil ta vare på dem.') }}
        <router-link to="/">{{ $t('Logg inn for å lagre brettene dine på kontoen →') }}</router-link>
      </p>
      <div class="jbs-actions jbs-more">
        <label class="btn btn-secondary btn-sm jbs-file">{{ $t('Hent fra fil') }}<input type="file" accept="application/json,.json" @change="upload" /></label>
        <button type="button" class="btn btn-secondary btn-sm" @click="sample">{{ $t('Prøv med et eksempelbrett') }}</button>
      </div>
      <p v-if="error || note" class="jbs-hint" :class="{ 'jbs-warn': error }">{{ error || note }}</p>
    </section>
    </template>

    <!-- ============ editing one board -->
    <template v-else>
    <div class="jbs-back-row">
      <button type="button" class="btn btn-secondary btn-sm" @click="backToList">{{ $t('← Mine brett') }}</button>
    </div>

    <section class="jbs-card">
      <h2>{{ $t('Brettet') }}</h2>
      <div class="jbs-row">
        <label class="jbs-field jbs-grow"><span>{{ $t('Navn på brettet') }}</span><input v-model="state.title" type="text" maxlength="80" :placeholder="$t('F.eks. Julequizen')" /></label>
        <label v-if="countdownOn" class="jbs-field"><span>{{ $t('Nedtelling (sekunder)') }}</span><input v-model.number="state.timerSeconds" type="number" min="5" max="300" /></label>
      </div>
      <label class="jbs-check" style="margin-top:12px;"><input v-model="countdownOn" type="checkbox" /> {{ $t('Vis en knapp for nedtelling på spørsmålene (du starter den selv)') }}</label>
      <TurnTimerPicker v-model="state.turnTimer" style="margin:12px 0;" />
      <p class="picker-hint" style="margin:-6px 0 12px;">{{ $t('Med timer per tur starter nedtellingen av seg selv når spørsmålet vises. Er tiden ute, vises svaret - og svarer bare ett lag, teller det som feil svar.') }}</p>

      <fieldset class="jbs-rules jbs-themes">
        <legend>{{ $t('Utseende') }}</legend>
        <label v-for="th in themeOptions" :key="th.id" class="jbs-rule jbs-theme" :class="{ 'is-on': normalizeTheme(state.theme) === th.id }">
          <input v-model="state.theme" type="radio" :value="th.id" />
          <span class="jbs-swatch" :style="{ background: th.bg }" aria-hidden="true"><i v-for="c in th.tiles" :key="c" :style="th.outline ? { borderColor: c } : { background: c }"></i></span>
          <span><strong>{{ th.name }}</strong><br />{{ th.hint }}</span>
        </label>
      </fieldset>

      <fieldset class="jbs-rules">
        <legend>{{ $t('Regler') }}</legend>
        <label class="jbs-rule" :class="{ 'is-on': state.rules === 'classic' }">
          <input v-model="state.rules" type="radio" value="classic" />
          <span><strong>{{ $t('Vanlige regler') }}</strong><br />{{ $t('Alle lag kan svare - den som rekker opp hånda først, får svare. Feil svar koster verdien på ruta, og da kan et annet lag prøve. Riktig svar gir poengene og retten til å velge neste rute.') }}</span>
        </label>
        <label class="jbs-rule" :class="{ 'is-on': state.rules === 'turns' }">
          <input v-model="state.rules" type="radio" value="turns" />
          <span><strong>{{ $t('Annenhver tur') }}</strong><br />{{ $t('Lagene går på rundgang. Laget som har turen, velger rute og svarer alene - de andre får ikke prøve.') }}</span>
        </label>
      </fieldset>
      <label v-if="state.rules === 'turns'" class="jbs-check"><input v-model="state.minusOnWrong" type="checkbox" /> {{ $t('Feil svar gir minuspoeng (verdien på ruta trekkes fra)') }}</label>
    </section>

    <section class="jbs-card">
      <div class="jbs-head">
        <h2>{{ $t('Lag') }}</h2>
        <button type="button" class="btn btn-secondary btn-sm" :disabled="state.teams.length >= 8" @click="state.teams.push(emptyTeam($t('Lag {0}', [state.teams.length + 1])))">{{ $t('+ Legg til lag') }}</button>
      </div>
      <div class="jbs-teams">
        <div v-for="(t, i) in state.teams" :key="t.id" class="jbs-team">
          <label class="jbs-field"><span>{{ $t('Lagnavn') }}</span><input v-model="t.name" type="text" maxlength="60" /></label>
          <label class="jbs-field"><span>{{ $t('Spillere (skill med komma)') }}</span><input v-model="t.players" type="text" maxlength="200" :placeholder="$t('Ola, Kari, Per, Lise')" /></label>
          <button v-if="state.teams.length > 2" type="button" class="jbs-x" :aria-label="$t('Fjern {0}', [t.name])" @click="state.teams.splice(i, 1)">✕</button>
        </div>
      </div>
    </section>

    <section class="jbs-card">
      <div class="jbs-head">
        <h2>{{ $t('Kategorier og spørsmål') }}</h2>
        <div class="jbs-actions">
          <button type="button" class="btn btn-secondary btn-sm" :disabled="state.categories.length >= 6" @click="addCategory">{{ $t('+ Kategori') }}</button>
        </div>
      </div>
      <p class="jbs-hint">{{ $t('Hver kategori har fem ruter fra 100 til 500. Kryss av for «Dobbel» på én eller to ruter: laget som velger den, svarer alene og satser selv hvor mye.') }}</p>

      <div class="jbs-tabs" role="tablist">
        <button
          v-for="(c, i) in state.categories"
          :key="c.id"
          type="button"
          role="tab"
          class="jbs-tab"
          :class="{ 'is-on': open === i }"
          :aria-selected="open === i"
          @click="open = i"
        >{{ c.name || $t('Uten navn') }} <small>{{ filled(c) }}/{{ c.tiles.length }}</small></button>
      </div>

      <div v-if="cat" class="jbs-cat">
        <div class="jbs-row">
          <label class="jbs-field jbs-grow"><span>{{ $t('Kategorinavn') }}</span><input v-model="cat.name" type="text" maxlength="60" /></label>
          <div class="jbs-move">
            <button type="button" class="btn btn-secondary btn-sm" :disabled="open === 0" :aria-label="$t('Flytt til venstre')" @click="moveCat(-1)">←</button>
            <button type="button" class="btn btn-secondary btn-sm" :disabled="open === state.categories.length - 1" :aria-label="$t('Flytt til høyre')" @click="moveCat(1)">→</button>
            <button v-if="state.categories.length > 1" type="button" class="btn btn-secondary btn-sm" @click="removeCat">{{ $t('Slett kategori') }}</button>
          </div>
        </div>
        <div v-for="t in cat.tiles" :key="t.value" class="jbs-tile">
          <div class="jbs-value">{{ t.value }}</div>
          <div class="jbs-tile-fields">
            <label class="jbs-field"><span>{{ $t('Spørsmål') }}</span><textarea v-model="t.q" rows="2" maxlength="400" :placeholder="t.image ? $t('Valgfritt når ruta har bilde eller video') : ''"></textarea></label>
            <div class="jbs-row">
              <label class="jbs-field jbs-grow"><span>{{ $t('Svar') }}</span><input v-model="t.a" type="text" maxlength="200" /></label>
              <label class="jbs-check jbs-double"><input v-model="t.double" type="checkbox" /> {{ $t('Dobbel') }}</label>
            </div>
            <div class="jbs-field"><span>{{ $t('Bilde (valgfritt)') }}</span><BoardImageField v-model="t.image" :can-upload="canSave" /></div>
          </div>
        </div>
      </div>
    </section>

    <section class="jbs-card">
      <h2>{{ $t('Finale') }}</h2>
      <label class="jbs-check"><input v-model="state.final.enabled" type="checkbox" /> {{ $t('Avslutt med et finalespørsmål der alle lag satser poeng') }}</label>
      <template v-if="state.final.enabled">
        <label class="jbs-field"><span>{{ $t('Kategori (vises før lagene satser)') }}</span><input v-model="state.final.category" type="text" maxlength="60" /></label>
        <label class="jbs-field"><span>{{ $t('Spørsmål') }}</span><textarea v-model="state.final.q" rows="2" maxlength="400" :placeholder="state.final.image ? $t('Valgfritt når ruta har bilde eller video') : ''"></textarea></label>
        <label class="jbs-field"><span>{{ $t('Svar') }}</span><input v-model="state.final.a" type="text" maxlength="200" /></label>
        <div class="jbs-field"><span>{{ $t('Bilde (valgfritt)') }}</span><BoardImageField v-model="state.final.image" :can-upload="canSave" /></div>
      </template>
    </section>

    <section class="jbs-card">
      <h2>{{ $t('Fil') }}</h2>
      <p class="jbs-hint">{{ $t('Last ned brettet som en fil, som reserve eller for å dele det med noen.') }}</p>
      <div class="jbs-actions">
        <button type="button" class="btn btn-secondary btn-sm" @click="download">{{ $t('Last ned som fil') }}</button>
      </div>
    </section>

    <!-- save and start: always at hand at the bottom -->
    <div class="jbs-bar">
      <div class="jbs-bar-status" :class="{ 'is-warn': error || sync.conflict }" role="status">
        <template v-if="sync.conflict">
          <strong>{{ $t('Brettet er endret på en annen enhet siden du åpnet det.') }}</strong>
          {{ $t('Velg hvilken versjon du vil beholde - ingenting lagres automatisk før du har valgt.') }}
        </template>
        <template v-else-if="error">{{ error }}</template>
        <template v-else-if="note">{{ note }}</template>
        <template v-else-if="canSave && state.boardId">{{ saving || unsaved ? $t('Lagrer…') : $t('Alt er lagret på kontoen din.') }}</template>
        <template v-else-if="canSave && dirty">{{ $t('Ikke lagret på kontoen ennå - trykk «Lagre», så lagres endringene automatisk etter det.') }}</template>
        <template v-else-if="!canSave && dirty">{{ $t('Ikke lagret - brettet forsvinner når du lukker siden.') }}</template>
        <small v-if="missing.length && !sync.conflict" class="jbs-bar-missing">{{ $t('Mangler spørsmål eller svar: {0}. Tomme ruter vises som tomme på brettet.', [missing.join(', ')]) }}</small>
      </div>
      <div class="jbs-actions">
        <template v-if="canSave && sync.conflict">
          <button type="button" class="btn btn-secondary" @click="takeNewest">{{ $t('Hent versjonen fra kontoen') }}</button>
          <button type="button" class="btn btn-secondary" :disabled="saving" @click="keepMine">{{ $t('Behold denne') }}</button>
        </template>
        <template v-else-if="canSave">
          <button v-if="state.boardId" type="button" class="btn btn-secondary" :disabled="saving" @click="save(true)">{{ $t('Lagre som nytt') }}</button>
          <button type="button" class="btn btn-secondary" :disabled="saving || (state.boardId && !unsaved)" @click="save(false)">{{ saving ? $t('Lagrer…') : $t('Lagre') }}</button>
        </template>
        <button type="button" class="btn btn-primary" @click="$emit('start')">{{ $t('Start spillet →') }}</button>
      </div>
    </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../../services/api'
import BoardImageField from './BoardImageField.vue'
import TurnTimerPicker from '../../components/TurnTimerPicker.vue'
import auth from '../../services/auth'
import { t as _t, locale } from '../../i18n'
import { state, unsaved, dirty, markSaved, sync, takeOldBrowserCopy, currentBoard, emptyTeam, emptyCategory, exportContent, importContent, loadSample, resetAll, normalizeTheme } from './store'

// the quizmaster's own countdown button: 0 seconds = no button
let lastSeconds = 30
const countdownOn = computed({
  get: () => state.timerSeconds > 0,
  set: on => {
    if (on) state.timerSeconds = lastSeconds
    else { lastSeconds = state.timerSeconds || 30; state.timerSeconds = 0 }
  }
})

// the board's looks - small swatches of each so the choice is easy to see (styled in CategoryBoardView)
const themeOptions = computed(() => [
  { id: 'arcade', name: _t('Arkade'), hint: _t('Mørkt, hver kategori får sin egen farge.'), bg: '#0e0e12', outline: true, tiles: ['#ff5c7a', '#4dd4ff', '#b6f25c'] },
  { id: 'studio', name: _t('Studio'), hint: _t('Mørkeblått TV-quiz-preg med gule tall.'), bg: '#14162b', tiles: ['#2b3070', '#ffc94d', '#2b3070'] },
  { id: 'paper', name: _t('Papir'), hint: _t('Lyst og rent - best på prosjektor i lyst rom.'), bg: '#f6f2ea', tiles: ['#1c1a17', '#e2553f', '#ffffff'] }
])

defineEmits(['start'])

const MAX_BOARDS = 5
const open = ref(0)
const note = ref('')
const error = ref('')
const cat = computed(() => state.categories[open.value])

// a picture or video can stand in for the question text
const filled = c => c.tiles.filter(t => (t.q.trim() || t.image) && t.a.trim()).length
const missing = computed(() => state.categories.filter(c => filled(c) < c.tiles.length).map(c => c.name || _t('uten navn')))

function say(text, isError = false) {
  note.value = isError ? '' : text
  error.value = isError ? text : ''
}
// a message is about the last thing done: any edit after it clears it (sync, so a message set right after loading stays)
watch(() => JSON.stringify(exportContent()), () => say(''), { flush: 'sync' })

// ---- the account's boards
const canSave = computed(() => auth.isAuthenticated.value && !auth.isGuest.value)
const boards = ref([])
const loadingList = ref(false)
const saving = ref(false)

async function loadBoards() {
  if (!canSave.value) return
  loadingList.value = true
  try {
    boards.value = await api.fetchPartyBoards()
  } catch {
    say(_t('Kunne ikke hente brettene dine.'), true)
  } finally {
    loadingList.value = false
  }
}

const shortDate = iso => new Date(iso).toLocaleDateString(locale.value === 'en' ? 'en-GB' : 'nb-NO', { day: 'numeric', month: 'short' })

function leaveCurrent() {
  return !dirty.value || confirm(_t('Brettet du har åpent har endringer som ikke er lagret. Fortsette likevel?'))
}

// quiet: opened by the page itself (no "is open" message)
async function openBoard(b) {
  if (!leaveCurrent()) return
  try {
    const full = await api.fetchPartyBoard(b.id)
    importContent(full.content, full.id, full.updatedAt)
    state.editing = true
    open.value = 0
    window.scrollTo({ top: 0 })
  } catch (e) {
    say(e.response?.data?.message || _t('Kunne ikke åpne brettet.'), true)
  }
}

// Back to the list: a saved board saves its last changes first; anything that can't be saved is only dropped if you say so.
async function backToList() {
  if (canSave.value && state.boardId && unsaved.value && !sync.conflict) await save(false, { auto: true })
  if (dirty.value && !confirm(_t('Brettet har endringer som ikke er lagret. Gå tilbake og forkaste dem?'))) return
  resetAll()
  say('')
  window.scrollTo({ top: 0 })
  loadBoards()
}

async function removeBoard(b) {
  if (!confirm(_t('Slette «{0}» for godt? Dette kan ikke angres.', [b.title]))) return
  try {
    await api.deletePartyBoard(b.id)
    boards.value = boards.value.filter(x => x.id !== b.id)
    if (state.boardId === b.id) { state.boardId = null; state.savedAs = null }
    say(_t('«{0}» er slettet.', [b.title]))
  } catch (e) {
    say(e.response?.data?.message || _t('Kunne ikke slette brettet.'), true)
  }
}

// asNew: a new board from this one. force: overwrite even if it was saved from another device since. auto: the
// background save of a board that is already on the account (quiet on success).
async function save(asNew, { force = false, auto = false } = {}) {
  if (!state.title.trim()) {
    if (!auto) say(_t('Gi brettet et navn før du lagrer.'), true)
    return
  }
  saving.value = true
  const board = currentBoard()
  const overwriting = !!state.boardId && !asNew
  try {
    const content = exportContent()
    const sent = JSON.stringify(content)
    const saved = overwriting
      ? await api.updatePartyBoard(state.boardId, content, force ? null : state.savedAt)
      : await api.createPartyBoard(content)
    if (board !== currentBoard()) { loadBoards(); return } // that board was closed meanwhile - it's saved, nothing to mark
    // edits made while it was on its way stay unsaved (and get the next autosave)
    markSaved(saved.id, saved.updatedAt)
    if (JSON.stringify(exportContent()) !== sent) state.savedAs = sent
    sync.conflict = false
    if (!auto) say(_t('Lagret.'))
    loadBoards()
  } catch (e) {
    // Only a save over a board can clash with a newer version. A 409 on a new board is the 3-board limit - showing
    // that as a clash would offer «Behold denne», which just tries the same new board again, forever.
    if (e.response?.status === 409 && overwriting) {
      sync.conflict = true
      say(e.response.data?.message || _t('Brettet er endret på en annen enhet siden du åpnet det.'), true)
    } else if (e.response?.status === 409) {
      // the limit: deleting happens in the list, and going there drops this board - so say how to keep it
      say(`${e.response.data?.message || ''} ${_t('Vil du beholde dette brettet: trykk «Last ned som fil», slett et gammelt brett i lista og hent filen inn igjen.')}`.trim(), true)
    } else {
      say(e.response?.data?.message || _t('Kunne ikke lagre brettet.'), true)
    }
  } finally {
    saving.value = false
  }
}

// A board already on the account saves itself a moment after each change - so what you see here is what the
// account has, on any device. (A new board needs its first «Lagre», which gives it a name.)
let autoTimer = null
watch(() => JSON.stringify(exportContent()), () => {
  clearTimeout(autoTimer)
  if (!canSave.value || !state.boardId || sync.conflict) return
  autoTimer = setTimeout(() => {
    if (unsaved.value && !saving.value && !sync.conflict) save(false, { auto: true })
  }, 1500)
})
onBeforeUnmount(() => {
  clearTimeout(autoTimer)
  if (canSave.value && state.boardId && unsaved.value && !sync.conflict && !saving.value) save(false, { auto: true })
})

// ---- the copy here and the account disagree
async function takeNewest() {
  if (!confirm(_t('Hente versjonen fra kontoen? Endringene du har gjort her, forkastes.'))) return
  try {
    const full = await api.fetchPartyBoard(state.boardId)
    importContent(full.content, full.id, full.updatedAt)
    say(_t('Den nyeste versjonen er hentet.'))
  } catch (e) {
    say(e.response?.data?.message || _t('Kunne ikke åpne brettet.'), true)
  }
}
async function keepMine() {
  if (!confirm(_t('Overskrive versjonen på kontoen med den du har her?'))) return
  await save(false, { force: true })
}


function newBoard() {
  resetAll()
  state.editing = true
  open.value = 0
  say('')
}

// ---- editing
function addCategory() {
  state.categories.push(emptyCategory(_t('Kategori {0}', [state.categories.length + 1])))
  open.value = state.categories.length - 1
}
function moveCat(step) {
  const i = open.value
  const [c] = state.categories.splice(i, 1)
  state.categories.splice(i + step, 0, c)
  open.value = i + step
}
function removeCat() {
  if (!confirm(_t('Slette kategorien «{0}» med alle spørsmålene?', [cat.value.name]))) return
  state.categories.splice(open.value, 1)
  open.value = Math.max(0, open.value - 1)
}

// ---- file and sample
function download() {
  const blob = new Blob([JSON.stringify(exportContent(), null, 2)], { type: 'application/json' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = (state.title.trim() || 'kategorikamp').replace(/[^\p{L}\p{N} _-]/gu, '') + '.json'
  a.click()
  URL.revokeObjectURL(a.href)
}
async function upload(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file || !leaveCurrent()) return
  try {
    importContent(JSON.parse(await file.text()))
    state.editing = true
    open.value = 0
    say(_t('Brettet er hentet inn fra fila. Trykk «Lagre» for å ha det på kontoen.'))
  } catch (err) {
    say(err.message || _t('Kunne ikke lese fila.'), true)
  }
}
function sample() {
  if (!leaveCurrent()) return
  loadSample()
  state.editing = true
  open.value = 0
  say(_t('Eksempelbrettet er lagt inn.'))
}

// "Åpne" on a board in Mine quizer lands here with ?brett=<id>
const route = useRoute()
const router = useRouter()
// The page opens on the list (CategoryBoardView closes whatever was open when you come to it): a board only opens
// when you press «Åpne» - here, or in Mine quizer, which lands here with ?brett=<id>.
const opening = ref(false)
onMounted(async () => {
  const rescued = takeOldBrowserCopy()
  if (rescued && !dirty.value) {
    importContent(rescued)
    state.editing = true
    say(canSave.value
      ? _t('Fant et brett som bare lå på denne enheten og aldri ble lagret. Trykk «Lagre» for å beholde det på kontoen.')
      : _t('Fant et brett som bare lå på denne enheten. Last det ned som fil eller logg inn og lagre det, ellers forsvinner det når du lukker siden.'))
    return loadBoards()
  }
  if (!canSave.value) return
  const wanted = Number(route.query.brett)
  if (route.query.brett) router.replace({ query: {} })
  opening.value = !!wanted
  try {
    if (wanted) await openBoard({ id: wanted })
  } finally {
    opening.value = false
  }
  loadBoards()
})
</script>

<style scoped>
.jbs { display: grid; gap: 16px; }
.jbs-back-row { display: flex; }
.jbs-more { padding-top: 4px; border-top: 1px solid var(--border); padding-top: 12px; }
.jbs-warn { color: var(--coral); }
.jbs-loading { margin: 0; color: var(--text-dim); text-align: center; padding: 40px 20px; }
.jbs-card { background: var(--ink-raised); border: 1px solid var(--border); border-radius: var(--radius-lg); padding: 18px 20px; display: grid; gap: 12px; }
.jbs-card h2 { margin: 0; font-size: 1.1rem; }
.jbs-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.jbs-row { display: flex; gap: 12px; flex-wrap: wrap; align-items: flex-end; }
.jbs-grow { flex: 1 1 220px; }
.jbs-field { display: grid; gap: 4px; min-width: 0; }
.jbs-field span { font-size: 0.78rem; color: var(--text-dim); font-weight: 600; }
.jbs-field input, .jbs-field textarea { width: 100%; margin: 0; font: inherit; }
.jbs-field textarea { resize: vertical; }
.jbs-check { display: flex; align-items: center; gap: 8px; font-size: 0.92rem; }
.jbs-double { padding-bottom: 10px; white-space: nowrap; }
.jbs-hint { margin: 0; font-size: 0.85rem; color: var(--text-dim); }
.jbs-hint a { margin-left: 4px; }

.jbs-boards { list-style: none; margin: 0; padding: 0; display: grid; gap: 6px; }
.jbs-board { display: flex; align-items: center; gap: 8px; border: 1px solid var(--border); border-radius: var(--radius-md); padding: 4px 6px 4px 4px; }
.jbs-board.is-open { border-color: var(--gold); background: var(--gold-soft); }
.jbs-board-open { flex: 1; min-width: 0; display: grid; gap: 2px; text-align: left; background: none; border: none; color: var(--text); font: inherit; padding: 6px 8px; cursor: pointer; }
.jbs-board-open strong { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.jbs-board-open small { color: var(--text-dim); font-size: 0.8rem; }
.jbs-board-open:hover strong { color: var(--gold-ink); }
.jbs-tag { font-size: 0.72rem; font-weight: 700; text-transform: uppercase; letter-spacing: 0.06em; color: var(--gold-ink); }

.jbs-rules { border: none; margin: 0; padding: 0; display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 10px; }
.jbs-rules legend { font-size: 0.78rem; color: var(--text-dim); font-weight: 600; margin-bottom: 4px; padding: 0; }
.jbs-rule { display: flex; gap: 10px; align-items: flex-start; border: 1px solid var(--border); border-radius: var(--radius-md); padding: 12px; font-size: 0.88rem; color: var(--text-dim); cursor: pointer; }
.jbs-rule strong { color: var(--text); font-size: 0.95rem; }
.jbs-rule input { margin-top: 3px; }
.jbs-rule.is-on { border-color: var(--gold); background: var(--gold-soft); }
.jbs-themes { grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); margin-bottom: 12px; }
.jbs-theme { align-items: center; }
.jbs-swatch { flex-shrink: 0; display: grid; grid-template-columns: repeat(3, 12px); gap: 3px; padding: 6px; border-radius: 8px; border: 1px solid var(--border); }
.jbs-swatch i { height: 16px; border-radius: 3px; border: 2px solid transparent; }

.jbs-teams { display: grid; gap: 10px; }
.jbs-team { display: grid; grid-template-columns: minmax(140px, 1fr) 2fr auto; gap: 10px; align-items: end; }
.jbs-x { border: none; background: none; color: var(--text-dim); font-size: 1rem; padding: 10px 6px; cursor: pointer; }
.jbs-x:hover { color: var(--coral); }
.jbs-tabs { display: flex; gap: 6px; flex-wrap: wrap; }
.jbs-tab { border: 1px solid var(--border); background: transparent; color: var(--text); padding: 7px 12px; border-radius: 999px; font: inherit; font-size: 0.9rem; cursor: pointer; }
.jbs-tab small { color: var(--text-dim); margin-left: 4px; }
.jbs-tab.is-on { background: var(--gold); border-color: var(--gold); color: var(--on-accent); }
.jbs-tab.is-on small { color: inherit; opacity: 0.8; }
.jbs-cat { display: grid; gap: 12px; }
.jbs-move { display: flex; gap: 6px; }
.jbs-tile { display: grid; grid-template-columns: 64px 1fr; gap: 12px; padding-top: 12px; border-top: 1px solid var(--border); }
.jbs-value { font-family: var(--font-display); font-size: 1.4rem; font-weight: 700; color: var(--gold); padding-top: 20px; }
.jbs-tile-fields { display: grid; gap: 8px; }
.jbs-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.jbs-file { position: relative; overflow: hidden; cursor: pointer; }
.jbs-file input { position: absolute; inset: 0; opacity: 0; cursor: pointer; }

.jbs-bar { position: sticky; bottom: calc(var(--bottom-nav-height) + 10px); z-index: 5; display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; padding: 12px 16px; border-radius: var(--radius-lg); background: var(--ink-raised); border: 1px solid var(--border); box-shadow: var(--shadow-float); }
.jbs-bar-status { margin: 0; font-size: 0.85rem; color: var(--text-dim); flex: 1 1 240px; }
.jbs-bar-status.is-warn { color: var(--coral); }
.jbs-bar-missing { display: block; margin-top: 2px; color: var(--text-dim); }
@media (max-width: 640px) {
  .jbs-team { grid-template-columns: 1fr auto; }
  .jbs-team .jbs-field:nth-child(2) { grid-column: 1; }
  .jbs-tile { grid-template-columns: 1fr; }
  .jbs-value { padding-top: 0; }
}
</style>
