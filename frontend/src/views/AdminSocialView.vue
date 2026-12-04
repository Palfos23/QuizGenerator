<template>
  <div class="dq-page dq-page--wide so">
    <header class="dq-hero">
      <span class="dq-eyebrow">TikTok / Instagram</span>
      <h1 class="dq-title">{{ $t('Sosiale medier') }}</h1>
      <p class="dq-sub">{{ $t('Ferdige bildeslides til TikTok og Instagram, laget av det som ligger i appen. Teksten på bildene er alltid på norsk.') }}</p>
    </header>

    <section class="dq-card so-card">
      <div class="so-tabs" role="group" :aria-label="$t('Hva vil du lage?')">
        <button v-for="m in MODES" :key="m.key" type="button" class="dq-chip-btn" :class="{ 'is-on': mode === m.key }" :aria-pressed="mode === m.key" @click="setMode(m.key)">{{ m.label }}</button>
      </div>

      <div v-if="mode !== 'advent'" class="so-controls">
        <label class="so-field">
          <span>{{ $t('Quiz§AdminSocial') }}</span>
          <select v-model="setId" @change="loadQuiz">
            <option v-for="s in choices" :key="s.id" :value="s.id">{{ longDate(s.quizDate) }}</option>
          </select>
        </label>
        <label class="so-field">
          <span>{{ $t('Farge') }}</span>
          <select v-model="theme" @change="render">
            <option value="light">{{ $t('Lys') }}</option>
            <option value="dark">{{ $t('Mørk') }}</option>
          </select>
        </label>
      </div>

      <p v-if="mode === 'answers'" class="so-hint">{{ $t('Prosentene teller bare svar som er rettet, så rett ventende svar først.') }}</p>
      <p v-if="mode === 'advent'" class="so-hint">{{ $t('Dagens luke med kategori og regler. Spillmesterens svar og navn fra topplisten vises aldri.') }}</p>
    </section>

    <div v-if="error" class="banner error">{{ error }}</div>
    <div v-if="missingImages.length" class="banner error">{{ $t('Bildet til spørsmål {0} kunne ikke hentes. Sjekk bildelenken i spørsmålsredigeringen, eller last opp bildet der.', [missingImages.join(', ')]) }}</div>
    <LoadingSkeleton v-if="loading" />
    <p v-else-if="emptyText" class="so-none">{{ emptyText }}</p>

    <template v-else-if="slides.length">
      <section class="dq-card so-card">
        <div class="so-actions">
          <button type="button" class="btn btn-primary" :disabled="busy" @click="downloadAll">{{ $t('Last ned alle ({0})', [slides.length]) }}</button>
          <button v-if="canShare" type="button" class="btn btn-secondary" :disabled="busy" @click="share">{{ $t('Del§AdminSocial') }}</button>
        </div>
        <div class="so-slides">
          <button v-for="(s, i) in slides" :key="s.url" type="button" class="so-slide" :title="$t('Last ned dette bildet')" @click="save(s.blob, s.name)">
            <img :src="s.url" :alt="$t('Bilde {0} av {1}', [i + 1, slides.length])" />
          </button>
        </div>
        <p class="so-hint">{{ $t('Trykk på et bilde for å laste ned bare det.') }}</p>
      </section>

      <section class="dq-card so-card">
        <div class="so-head">
          <h2 class="dq-section-title">{{ $t('Tekst til innlegget') }}</h2>
          <button type="button" class="dq-chip-btn" @click="copyCaption">{{ $t('Kopier') }}</button>
        </div>
        <textarea v-model="caption" rows="3" class="so-input" :aria-label="$t('Tekst til innlegget')"></textarea>
      </section>

      <details v-if="mode === 'answers'" class="dq-card so-card">
        <summary class="so-summary">{{ $t('Korte ned eller rette teksten på fasit-bildene') }}</summary>
        <p class="so-hint">{{ $t('Endringene gjelder bare bildene, ikke spørsmålsbanken.') }}</p>
        <div v-for="(item, i) in items" :key="i" class="so-row">
          <span class="dq-q-num">{{ i + 1 }}</span>
          <textarea v-model="item.label" rows="2" class="so-input" :aria-label="$t('Spørsmål {0}', [i + 1])" @input="renderSoon"></textarea>
          <input v-model="item.answer" class="so-input" :aria-label="$t('Svar på spørsmål {0}', [i + 1])" @input="renderSoon" />
        </div>
      </details>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import api from '../services/api'
import toast from '../services/toast'
import { zip } from '../services/zip'
import {
  adventCaption, adventSlides, answerCaption, answerSlides, loadFonts, loadImage, questionCaption, questionSlides
} from '../services/socialSlides'

const MODES = [
  { key: 'questions', label: _t('Dagens quiz') },
  { key: 'answers', label: _t('Fasit') },
  { key: 'advent', label: _t('Julekalenderen') }
]

const mode = ref('questions')
const theme = ref('light')
const sets = ref([]) // today's quiz first, then older ones
const setId = ref(null)
const slides = ref([]) // { blob, url, name }
const caption = ref('')
const items = ref([]) // the answer slides' editable text
const loading = ref(true)
const busy = ref(false)
const error = ref('')
const emptyText = ref('')
const missingImages = ref([])

let questions = []
let advent = null
let loadRun = 0 // a slower, older load or drawing must not overwrite a newer one
let drawRun = 0
let timer = null

const todayIso = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Europe/Oslo' }).format(new Date())
// answers are only offered for days that are over, so today's can't be posted by mistake
const choices = computed(() => (mode.value === 'answers' ? sets.value.filter(s => s.quizDate < todayIso()) : sets.value))
const longDate = iso => new Date(`${iso}T12:00:00`).toLocaleDateString(window.QUIZ_LOCALE, { weekday: 'long', day: 'numeric', month: 'long' })

const canShare = computed(() => {
  try {
    return !!navigator.canShare && navigator.canShare({ files: [new File([''], 'a.png', { type: 'image/png' })] })
  } catch (e) {
    return false
  }
})

onMounted(async () => {
  try {
    const [active, archive] = await Promise.all([api.getActiveDailyQuizzes(), api.getArchiveDailyQuizzes()])
    sets.value = [...active, ...archive]
  } catch (e) {
    error.value = _t('Kunne ikke laste quizene.')
  }
  await setMode('questions')
})

onBeforeUnmount(() => {
  clearTimeout(timer)
  loadRun++
  drawRun++
  clearSlides()
})

function clearSlides() {
  slides.value.forEach(s => URL.revokeObjectURL(s.url))
  slides.value = []
}

function reset() {
  clearTimeout(timer)
  drawRun++
  clearSlides()
  error.value = ''
  emptyText.value = ''
  missingImages.value = []
  loading.value = true
}

async function setMode(next) {
  mode.value = next
  if (next === 'advent') return loadAdvent()
  setId.value = choices.value[0]?.id ?? null
  return loadQuiz()
}

async function loadQuiz() {
  const run = ++loadRun
  reset()
  if (!setId.value) {
    emptyText.value = _t('Det finnes ingen quiz å lage bilder av ennå.')
    loading.value = false
    return
  }
  const wantAnswers = mode.value === 'answers'
  try {
    const [list, stats] = await Promise.all([
      api.adminListDailyQuizQuestions(setId.value),
      wantAnswers ? api.adminListDailyQuizQuestionStats(setId.value) : Promise.resolve([])
    ])
    if (run !== loadRun) return
    questions = list
    const percent = Object.fromEntries(stats.filter(s => s.players > 0).map(s => [s.questionId, s.percentCorrect]))
    items.value = wantAnswers
      ? list.map(q => ({ questionId: q.id, label: q.questionText, answer: q.answer, percent: percent[q.id] ?? null, photoUrl: q.photoUrl }))
      : []
    const loaded = await Promise.all(list.map(q => loadImage(q.photoUrl, q.id)))
    if (run !== loadRun) return
    missingImages.value = list.map((q, i) => (q.photoUrl && !loaded[i] ? i + 1 : null)).filter(Boolean)
    caption.value = wantAnswers ? answerCaption(items.value) : questionCaption(list.length)
    await render()
  } catch (e) {
    if (run === loadRun) error.value = _t('Kunne ikke lage bildene.')
  } finally {
    if (run === loadRun) loading.value = false
  }
}

// Only what every player can see is asked for (the player endpoints), so the hidden answers never reach this page.
async function loadAdvent() {
  const run = ++loadRun
  reset()
  try {
    const state = await api.getAdvent()
    if (run !== loadRun) return
    if (!state.todayDay) {
      emptyText.value = _t('Julekalenderen har ingen luke i dag.')
      return
    }
    const [door, board] = await Promise.all([api.getAdventDay(state.todayDay), api.getAdventLeaderboard()])
    if (run !== loadRun) return
    if (door.status !== 'OPEN' || !door.category) {
      emptyText.value = _t('Julekalenderen har ingen luke i dag.')
      return
    }
    advent = {
      day: door.day,
      date: door.date,
      category: door.category,
      type: door.type,
      finale: door.finale,
      leader: board.playedDays > 0 && board.players.length ? Math.max(...board.players.map(p => p.points)) : null
    }
    caption.value = adventCaption(advent.day, advent.category)
    await render()
  } catch (e) {
    if (run === loadRun) error.value = _t('Kunne ikke lage bildene.')
  } finally {
    if (run === loadRun) loading.value = false
  }
}

function renderSoon() {
  clearTimeout(timer)
  timer = setTimeout(() => {
    caption.value = answerCaption(items.value)
    render()
  }, 500)
}

async function render() {
  const run = ++drawRun
  const kind = mode.value
  busy.value = true
  try {
    await loadFonts()
    const date = sets.value.find(s => s.id === setId.value)?.quizDate
    let canvases
    if (kind === 'advent') canvases = adventSlides(advent)
    else if (kind === 'answers') canvases = await answerSlides({ items: items.value, date, theme: theme.value })
    else canvases = await questionSlides({ questions, date, theme: theme.value })

    const stem = kind === 'advent' ? `julekalender-luke-${advent.day}` : `${kind === 'answers' ? 'fasit' : 'dagens-quiz'}-${date}`
    const blobs = await Promise.all(canvases.map(c => new Promise((resolve, reject) =>
      c.toBlob(b => (b ? resolve(b) : reject(new Error('toBlob'))), 'image/png'))))
    if (run !== drawRun) return
    clearSlides()
    slides.value = blobs.map((blob, i) => ({ blob, url: URL.createObjectURL(blob), name: `${stem}-${String(i + 1).padStart(2, '0')}.png` }))
  } catch (e) {
    if (run === drawRun) error.value = _t('Kunne ikke lage bildene.')
  } finally {
    if (run === drawRun) busy.value = false
  }
}

function save(blob, name) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = name
  document.body.appendChild(a)
  a.click()
  a.remove()
  setTimeout(() => URL.revokeObjectURL(url), 10000)
}

async function downloadAll() {
  const name = slides.value[0].name.replace(/-\d+\.png$/, '.zip')
  save(await zip(slides.value), name)
}

async function share() {
  try {
    await navigator.share({ files: slides.value.map(s => new File([s.blob], s.name, { type: 'image/png' })) })
  } catch (e) {
    if (e?.name !== 'AbortError') toast.show(_t('Delingen gikk ikke. Last ned bildene i stedet.'))
  }
}

async function copyCaption() {
  try {
    await navigator.clipboard.writeText(caption.value)
    toast.show(_t('Teksten er kopiert.'))
  } catch (e) {
    toast.show(_t('Kunne ikke kopiere. Merk teksten og kopier den selv.'))
  }
}
</script>

<style scoped>
.so-card { margin-bottom: 16px; padding: 20px; }
.so-tabs, .so-actions, .so-controls { display: flex; flex-wrap: wrap; gap: 10px; }
.so-controls { margin-top: 16px; }
.so-tabs .is-on { background: var(--primary); border-color: var(--primary); color: var(--ink); }
.so-field { display: grid; gap: 4px; font-size: 0.85rem; }
.so-field select { min-width: 200px; }
.so-hint { margin: 12px 0 0; font-size: 0.9rem; opacity: 0.75; }
.so-none { opacity: 0.75; }
.so-slides { display: grid; grid-template-columns: repeat(auto-fill, minmax(170px, 1fr)); gap: 12px; margin-top: 16px; }
.so-slide { padding: 0; border: 1px solid rgb(var(--fg-rgb) / 0.22); border-radius: 6px; overflow: hidden; background: none; cursor: pointer; line-height: 0; }
.so-slide img { width: 100%; height: auto; }
.so-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 10px; }
.so-input { width: 100%; }
.so-summary { cursor: pointer; font-weight: 600; }
.so-row { display: grid; grid-template-columns: auto 1fr 1fr; gap: 10px; align-items: start; margin-top: 12px; }
@media (max-width: 640px) {
  .so-slides { grid-template-columns: repeat(2, 1fr); }
  .so-row { grid-template-columns: auto 1fr; }
  .so-row input { grid-column: 2; }
}
</style>
