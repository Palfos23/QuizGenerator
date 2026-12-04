<template>
  <div class="jbs">
    <section class="jbs-card">
      <h2>Kvelden</h2>
      <div class="jbs-row">
        <label class="jbs-field jbs-grow"><span>Navn på quizen</span><input v-model="state.title" type="text" /></label>
        <label class="jbs-field"><span>Nedtelling (sekunder)</span><input v-model.number="state.timerSeconds" type="number" min="5" max="300" /></label>
      </div>
      <label class="jbs-check"><input v-model="state.minusOnWrong" type="checkbox" /> Feil svar gir minuspoeng (verdien på ruta trekkes fra)</label>
    </section>

    <section class="jbs-card">
      <div class="jbs-head">
        <h2>Lag</h2>
        <button type="button" class="btn btn-secondary btn-sm" @click="state.teams.push(emptyTeam('Lag ' + (state.teams.length + 1)))">+ Legg til lag</button>
      </div>
      <div class="jbs-teams">
        <div v-for="(t, i) in state.teams" :key="t.id" class="jbs-team">
          <label class="jbs-field"><span>Lagnavn</span><input v-model="t.name" type="text" /></label>
          <label class="jbs-field"><span>Spillere (skill med komma)</span><input v-model="t.players" type="text" placeholder="Ola, Kari, Per, Lise" /></label>
          <button v-if="state.teams.length > 2" type="button" class="jbs-x" :aria-label="'Fjern ' + t.name" @click="state.teams.splice(i, 1)">✕</button>
        </div>
      </div>
    </section>

    <section class="jbs-card">
      <div class="jbs-head">
        <h2>Kategorier og spørsmål</h2>
        <div class="jbs-actions">
          <button type="button" class="btn btn-secondary btn-sm" :disabled="state.categories.length >= 6" @click="addCategory">+ Kategori</button>
        </div>
      </div>
      <p class="jbs-hint">Hver kategori har fem ruter fra 100 til 500. Lagene svarer annenhver gang. Kryss av for «Dobbel» på én eller to ruter: laget som har turen, satser selv hvor mye.</p>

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
        >{{ c.name || 'Uten navn' }} <small>{{ filled(c) }}/5</small></button>
      </div>

      <div v-if="cat" class="jbs-cat">
        <div class="jbs-row">
          <label class="jbs-field jbs-grow"><span>Kategorinavn</span><input v-model="cat.name" type="text" /></label>
          <div class="jbs-move">
            <button type="button" class="btn btn-secondary btn-sm" :disabled="open === 0" @click="moveCat(-1)">←</button>
            <button type="button" class="btn btn-secondary btn-sm" :disabled="open === state.categories.length - 1" @click="moveCat(1)">→</button>
            <button v-if="state.categories.length > 1" type="button" class="btn btn-secondary btn-sm" @click="removeCat">Slett kategori</button>
          </div>
        </div>
        <div v-for="t in cat.tiles" :key="t.value" class="jbs-tile">
          <div class="jbs-value">{{ t.value }}</div>
          <div class="jbs-tile-fields">
            <label class="jbs-field"><span>Spørsmål</span><textarea v-model="t.q" rows="2"></textarea></label>
            <div class="jbs-row">
              <label class="jbs-field jbs-grow"><span>Svar</span><input v-model="t.a" type="text" /></label>
              <label class="jbs-field jbs-grow"><span>Bilde-lenke (valgfritt)</span><input v-model.trim="t.image" type="url" placeholder="https://…" /></label>
              <label class="jbs-check jbs-double"><input v-model="t.double" type="checkbox" /> Dobbel</label>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="jbs-card">
      <h2>Finale</h2>
      <label class="jbs-check"><input v-model="state.final.enabled" type="checkbox" /> Avslutt med et finalespørsmål der alle lag satser poeng</label>
      <template v-if="state.final.enabled">
        <label class="jbs-field"><span>Kategori (vises før lagene satser)</span><input v-model="state.final.category" type="text" /></label>
        <label class="jbs-field"><span>Spørsmål</span><textarea v-model="state.final.q" rows="2"></textarea></label>
        <label class="jbs-field"><span>Svar</span><input v-model="state.final.a" type="text" /></label>
      </template>
    </section>

    <section class="jbs-card">
      <h2>Lagre og hente</h2>
      <p class="jbs-hint">Alt lagres automatisk i denne nettleseren. Last ned en kopi som reserve, så kan du hente den inn igjen på en annen maskin.</p>
      <div class="jbs-actions">
        <button type="button" class="btn btn-secondary btn-sm" @click="download">Last ned kopi</button>
        <label class="btn btn-secondary btn-sm jbs-file">Hent fra fil<input type="file" accept="application/json,.json" @change="upload" /></label>
        <button type="button" class="btn btn-secondary btn-sm" @click="sample">Fyll med eksempelbrett</button>
        <button type="button" class="btn btn-secondary btn-sm jbs-danger" @click="wipe">Tøm alt</button>
      </div>
      <p v-if="note" class="jbs-note">{{ note }}</p>
    </section>

    <div class="jbs-start">
      <p v-if="missing.length" class="jbs-hint">Mangler spørsmål eller svar: {{ missing.join(', ') }}. Du kan starte likevel - tomme ruter vises som «tom» på brettet.</p>
      <button type="button" class="btn btn-primary" @click="$emit('start')">Start spillet →</button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { state, emptyTeam, emptyCategory, exportContent, importContent, loadSample, resetAll } from './store'

defineEmits(['start'])

const open = ref(0)
const note = ref('')
const cat = computed(() => state.categories[open.value])

const filled = c => c.tiles.filter(t => t.q.trim() && t.a.trim()).length
const missing = computed(() => state.categories.filter(c => filled(c) < c.tiles.length).map(c => c.name || 'uten navn'))

function addCategory() {
  state.categories.push(emptyCategory('Kategori ' + (state.categories.length + 1)))
  open.value = state.categories.length - 1
}
function moveCat(step) {
  const i = open.value
  const [c] = state.categories.splice(i, 1)
  state.categories.splice(i + step, 0, c)
  open.value = i + step
}
function removeCat() {
  if (!confirm(`Slette kategorien «${cat.value.name}» med alle spørsmålene?`)) return
  state.categories.splice(open.value, 1)
  open.value = Math.max(0, open.value - 1)
}

function download() {
  const blob = new Blob([JSON.stringify(exportContent(), null, 2)], { type: 'application/json' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'julebord-brett.json'
  a.click()
  URL.revokeObjectURL(a.href)
}
async function upload(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  try {
    importContent(JSON.parse(await file.text()))
    open.value = 0
    note.value = 'Brettet er hentet inn.'
  } catch (err) {
    note.value = err.message || 'Kunne ikke lese fila.'
  }
}
function sample() {
  if (!confirm('Erstatte alt med eksempelbrettet?')) return
  loadSample()
  open.value = 0
  note.value = 'Eksempelbrettet er lagt inn.'
}
function wipe() {
  if (!confirm('Tømme alle lag, kategorier og spørsmål? Last ned en kopi først hvis du vil ha dem.')) return
  resetAll()
  open.value = 0
  note.value = 'Alt er tømt.'
}
</script>

<style scoped>
.jbs { display: grid; gap: 16px; }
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
.jbs-note { margin: 0; font-size: 0.88rem; color: var(--teal-ink); }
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
.jbs-danger { color: var(--coral); }
.jbs-start { display: grid; justify-items: end; gap: 8px; }
@media (max-width: 640px) {
  .jbs-team { grid-template-columns: 1fr auto; }
  .jbs-team .jbs-field:nth-child(2) { grid-column: 1; }
  .jbs-tile { grid-template-columns: 1fr; }
  .jbs-value { padding-top: 0; }
}
</style>
