<template>
  <div>
    <header class="admin-head">
      <div>
        <span class="dq-eyebrow">{{ $t('Spørsmål§AdminViewHdr') }}</span>
        <h1 class="dq-title">{{ $t('Spørsmålsbank') }}</h1>
        <p class="dq-sub">
          {{ $t('Alle spørsmål her er tilgjengelige for quizgeneratoren.') }}
          <router-link to="/admin/question-submissions">{{ $t('Gå gjennom innsendte spørsmål →') }}</router-link> ·
          <router-link to="/admin/quiz-templates">{{ $t('Administrer quizmaler →') }}</router-link>
        </p>
      </div>
      <div class="admin-head-actions">
        <button class="btn btn-secondary" @click="triggerImport" :disabled="importing">
          {{ importing ? $t('Importerer…') : $t('Importer CSV') }}
        </button>
        <input ref="fileInput" type="file" accept=".csv,text/csv" style="display:none;" @change="onFileChosen" />
        <button class="btn btn-primary" @click="openCreate">{{ $t('+ Legg til spørsmål') }}</button>
      </div>
    </header>

    <div v-if="error" class="banner error">{{ error }}</div>

    <div v-if="importResult" class="banner" :class="importResult.errors.length ? 'error' : 'success'">
      <div>{{ $t('Importerte') }} {{ importResult.imported }} {{ $t('spørsmål§AdminViewImp') }}{{ importResult.skipped ? $t(', hoppet over {0}', [importResult.skipped]) : '' }}.</div>
      <ul v-if="importResult.errors.length" style="margin:8px 0 0; padding-left:18px;">
        <li v-for="(e, i) in importResult.errors" :key="i">{{ e }}</li>
      </ul>
      <button class="btn btn-secondary btn-sm" style="margin-top:10px;" @click="importResult = null">{{ $t('Lukk§AdminViewT') }}</button>
    </div>

    <!-- Bank overview / coverage -->
    <div class="stats-panel">
      <button class="btn btn-secondary btn-sm" @click="showStats = !showStats">
        {{ showStats ? $t('Skjul') : $t('Vis§AdminViewM') }} {{ $t('bankoversikt') }}
      </button>
      <div v-if="showStats" class="table-scroll" style="margin-top:14px;">
        <table class="table">
          <thead>
            <tr>
              <th>{{ $t('Kategori') }}</th>
              <th>{{ $t('Språk§AdminViewHdr') }}</th>
              <th>{{ $t('Spørsmål§AdminViewHdr') }}</th>
              <th>{{ $t('Vanskelighetsgrad§AdminViewHdr') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in stats" :key="s.category + s.language">
              <td>{{ s.category }}</td>
              <td>{{ flagFor(s.language) }} {{ s.language }}</td>
              <td>
                <span :class="{ 'stat-low': s.count < 3 }">{{ s.count }}</span>
                <span v-if="s.count < 3" class="tag changeable" style="margin-left:8px;">{{ $t('Lav dekning') }}</span>
              </td>
              <td>{{ s.minDifficulty }}-{{ s.maxDifficulty }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="filter-bar">
      <div class="field" style="margin-bottom:0; flex:2; min-width:200px;">
        <label>{{ $t('Søk') }}<input type="text" v-model="searchText" :placeholder="$t('Søk etter spørsmål, kategori eller svar…')" /></label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Språk§AdminViewHdr') }}
          <select v-model="languageFilter">
            <option value="ALL">{{ $t('Alle språk') }}</option>
            <option v-for="lang in LANGUAGES" :key="lang.code" :value="lang.code">{{ lang.flag }} {{ lang.label }}</option>
          </select>
        </label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Kategori') }}
          <select v-model="categoryFilter">
            <option value="ALL">{{ $t('Alle kategorier') }}</option>
            <option v-for="c in availableCategories" :key="c" :value="c">{{ c }}</option>
          </select>
        </label>
      </div>
      <div v-if="categoryFilter !== 'ALL'" class="field" style="margin-bottom:0; align-self:flex-end;">
        <button class="btn btn-secondary btn-sm" @click="openRename">{{ $t('Gi kategorien nytt navn') }}</button>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Kan endre seg?') }}
          <select v-model="couldChangeFilter">
            <option value="ALL">{{ $t('Alle') }}</option>
            <option value="YES">{{ $t('Kan endre seg') }}</option>
            <option value="NO">{{ $t('Stabil') }}</option>
          </select>
        </label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Vanskelighetsgrad§AdminViewT') }}
          <select v-model="difficultyFilter" :class="{ 'is-active-filter': difficultyFilter !== 'ALL' }">
            <option value="ALL">{{ $t('Alle') }}</option>
            <option value="EASY">{{ $t('Lett (1-3)') }}</option>
            <option value="MEDIUM">{{ $t('Middels (4-6)') }}</option>
            <option value="HARD">{{ $t('Vanskelig (7-10)') }}</option>
            <option v-for="n in 10" :key="n" :value="String(n)">{{ n }}/10</option>
          </select>
        </label>
      </div>
      <div v-if="availableLabels.length" class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Etikett') }}
          <select v-model="labelFilter" :class="{ 'is-active-filter': labelFilter !== 'ALL' }">
            <option value="ALL">{{ $t('Alle') }}</option>
            <option v-for="l in availableLabels" :key="l" :value="l">{{ l }}</option>
            <option value="NONE">{{ $t('(uten etikett)') }}</option>
          </select>
        </label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Merking') }}
          <select v-model="extraFilter" :class="{ 'is-active-filter': extraFilter !== 'ALL' }">
            <option value="ALL">{{ $t('Alle') }}</option>
            <option value="ALTERNATIVES">{{ $t('Har aksepterte svar') }}</option>
            <option value="NO_ALTERNATIVES">{{ $t('Uten aksepterte svar') }}</option>
            <option value="PHOTO">{{ $t('Har bilde') }}</option>
            <option value="TOPICAL">{{ $t('Aktuelt nå') }}</option>
            <option value="TOPICAL_EXPIRED">{{ $t('Aktualitet utløpt') }}</option>
          </select>
        </label>
      </div>
      <div v-if="anyFilterActive" class="filter-reset">
        {{ filteredQuestions.length }} {{ $t('av') }} {{ questions.length }}
        <button type="button" class="link-button" @click="resetFilters">{{ $t('Nullstill filtre') }}</button>
      </div>
    </div>

    <LoadingSkeleton v-if="loading" />

    <div v-else-if="!questions.length" class="empty-state friendly">
      <p style="margin-top:0;">{{ $t('Ingen spørsmål i banken ennå.') }}</p>
      <button class="btn btn-primary" :disabled="seedingStarterPack" @click="addStarterPack">
        {{ seedingStarterPack ? $t('Legger til…') : $t('Legg til en startpakke med eksempelspørsmål') }}
      </button>
    </div>

    <div v-else-if="!filteredQuestions.length" class="empty-state">
      {{ $t('Ingen spørsmål samsvarer med disse filtrene.') }}
    </div>

    <template v-else>
      <div class="table-scroll">
        <table class="table">
          <thead>
            <tr>
              <th class="sortable" @click="toggleSort('questionText')">{{ $t('Spørsmål§AdminViewT') }}{{ sortArrow('questionText') }}</th>
              <th class="sortable" @click="toggleSort('category')">{{ $t('Kategori') }}{{ sortArrow('category') }}</th>
              <th>{{ $t('Språk§AdminViewT') }}</th>
              <th class="sortable" @click="toggleSort('difficultyLevel')">{{ $t('Vanskelighetsgrad§AdminViewT') }}{{ sortArrow('difficultyLevel') }}</th>
              <th>{{ $t('Svar§AdminViewT') }}</th>
              <th class="sortable" @click="toggleSort('couldChange')">{{ $t('Kan endre seg?') }}{{ sortArrow('couldChange') }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="q in pagedQuestions" :key="q.id">
              <td style="max-width:280px;" v-html="highlight(q.questionText)"></td>
              <td v-html="highlight(q.category)"></td>
              <td>{{ flagFor(q.language) }}</td>
              <td><span class="tag difficulty-tag" :style="{ background: difficultyColor(q.difficultyLevel), color: difficultyTextColor(q.difficultyLevel) }">{{ q.difficultyLevel }}/10</span></td>
              <td v-html="highlight(q.answer)"></td>
              <td>
                <span v-if="q.couldChange" class="tag changeable">{{ $t('Kan endre seg') }}</span>
                <span v-else style="color:var(--text-dim); font-size:0.85rem;">{{ $t('Stabil') }}</span>
              </td>
              <td style="white-space:nowrap;">
                <button class="btn btn-secondary btn-sm" @click="openEdit(q)">{{ $t('Rediger') }}</button>
                <button class="btn btn-danger btn-sm" style="margin-left:6px;" @click="requestDelete(q)">{{ $t('Slett') }}</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination-bar" v-if="totalPages > 1">
        <button class="btn btn-secondary btn-sm" :disabled="page === 1" @click="page--">{{ $t('← Forrige') }}</button>
        <span>{{ $t('Side') }} {{ page }} {{ $t('av') }} {{ totalPages }} · {{ filteredQuestions.length }} {{ $t('spørsmål§AdminViewT') }}</span>
        <button class="btn btn-secondary btn-sm" :disabled="page === totalPages" @click="page++">{{ $t('Neste →') }}</button>
      </div>
      <p v-else style="color:var(--text-dim); font-size:0.85rem;">{{ filteredQuestions.length }} {{ $t('spørsmål§AdminViewT') }}</p>
    </template>

    <QuestionFormModal
      v-if="showModal"
      :question="editingQuestion"
      @close="showModal = false"
      @saved="onSaved"
    />

    <div v-if="renaming" class="modal-backdrop" @click.self="!renameBusy && (renaming = null)">
      <form class="modal" role="dialog" aria-modal="true" :aria-label="$t('Gi kategorien nytt navn')" @submit.prevent="doRename">
        <h2>{{ $t('Gi kategorien nytt navn') }}</h2>
        <p class="page-subtitle">
          {{ $t('Alle {0} spørsmål i «{1}» får det nye navnet, på alle språk.', [renaming.count, renaming.from]) }}
          {{ $t('Velger du et navn som finnes fra før, slås kategoriene sammen.') }}
        </p>
        <div class="field">
          <label>{{ $t('Nytt navn') }}
            <input ref="renameInput" type="text" v-model="renameTo" maxlength="255" list="rename-category-options" />
          </label>
          <datalist id="rename-category-options">
            <option v-for="c in allCategories" :key="c" :value="c" />
          </datalist>
          <p v-if="renameMerges" class="hint" style="color:var(--text-dim); font-size:0.85rem; margin:6px 0 0;">
            {{ $t('«{0}» finnes allerede - spørsmålene slås sammen med den.', [renameMerges]) }}
          </p>
        </div>
        <div class="modal-actions">
          <button type="button" class="btn btn-secondary" :disabled="renameBusy" @click="renaming = null">{{ $t('Avbryt') }}</button>
          <button type="submit" class="btn btn-primary" :disabled="renameBusy || !renameTo.trim() || renameTo.trim() === renaming.from">
            {{ renameBusy ? $t('Lagrer…') : $t('Lagre nytt navn') }}
          </button>
        </div>
      </form>
    </div>

    <ConfirmModal
      v-if="pendingDelete"
      :title="$t('Slette dette spørsmålet?')"
      :message="$t('«{0}» fjernes fra banken for godt.', [pendingDelete.questionText])"
      @confirm="doDelete"
      @cancel="pendingDelete = null"
    />
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import QuestionFormModal from '../components/QuestionFormModal.vue'
import ConfirmModal from '../components/ConfirmModal.vue'
import { LANGUAGES, difficultyColor, difficultyTextColor } from '../constants'

const PAGE_SIZE = 15

const questions = ref([])
const loading = ref(true)
const error = ref('')

const searchText = ref('')
const languageFilter = ref('ALL')
const categoryFilter = ref('ALL')
const couldChangeFilter = ref('ALL')
const difficultyFilter = ref('ALL')
const labelFilter = ref('ALL')
const extraFilter = ref('ALL')

const availableLabels = computed(() =>
  [...new Set(questions.value.flatMap(q => q.labelNames || []))].sort((a, b) => a.localeCompare(b, 'nb'))
)

const anyFilterActive = computed(() =>
  !!searchText.value.trim() || [languageFilter, categoryFilter, couldChangeFilter, difficultyFilter, labelFilter, extraFilter]
    .some(f => f.value !== 'ALL')
)

function resetFilters() {
  searchText.value = ''
  for (const f of [languageFilter, categoryFilter, couldChangeFilter, difficultyFilter, labelFilter, extraFilter]) f.value = 'ALL'
}

const todayIso = () => new Date().toISOString().slice(0, 10)

function matchesDifficulty(q, filter) {
  const d = q.difficultyLevel
  if (filter === 'EASY') return d >= 1 && d <= 3
  if (filter === 'MEDIUM') return d >= 4 && d <= 6
  if (filter === 'HARD') return d >= 7
  return d === Number(filter)
}

function matchesExtra(q, filter) {
  const hasAlternatives = (q.alternatives || []).some(a => (a || '').trim())
  if (filter === 'ALTERNATIVES') return hasAlternatives
  if (filter === 'NO_ALTERNATIVES') return !hasAlternatives
  if (filter === 'PHOTO') return !!q.photoUrl
  const expired = !!q.topicalUntil && q.topicalUntil < todayIso()
  if (filter === 'TOPICAL') return !!q.topical && !expired
  if (filter === 'TOPICAL_EXPIRED') return !!q.topical && expired
  return true
}
const page = ref(1)

const sortColumn = ref('category')
const sortDirection = ref('asc') // 'asc' | 'desc'

const showModal = ref(false)
const editingQuestion = ref(null)
const pendingDelete = ref(null)
const seedingStarterPack = ref(false)

const fileInput = ref(null)
const importing = ref(false)
const importResult = ref(null)

const showStats = ref(false)
const stats = ref([])

// Category is free text, not a managed lookup table, so the same category can
// carry different casing/whitespace across questions (e.g. "Geography" vs
// "GEOGRAPHY ") - same reasoning as QuestionService's server-side dedupe for
// the picker in QuestionFormModal. Options here are grouped the same way -
// case/whitespace-insensitively, keeping whichever exact spelling the most
// matching questions use - so the dropdown doesn't show duplicates, and only
// lists categories that actually exist for the currently-selected language.
const availableCategories = computed(() => {
  const pool = languageFilter.value === 'ALL'
    ? questions.value
    : questions.value.filter(q => q.language === languageFilter.value)

  const variantsByKey = new Map() // lowercase-trimmed -> Map(exact spelling -> count)
  for (const q of pool) {
    const raw = (q.category || '').trim()
    if (!raw) continue
    const key = raw.toLowerCase()
    const variants = variantsByKey.get(key) || new Map()
    variants.set(raw, (variants.get(raw) || 0) + 1)
    variantsByKey.set(key, variants)
  }

  const result = []
  for (const variants of variantsByKey.values()) {
    let best = null
    for (const [spelling, count] of variants) {
      if (!best || count > best.count || (count === best.count && spelling < best.spelling)) {
        best = { spelling, count }
      }
    }
    result.push(best.spelling)
  }
  return result.sort((a, b) => a.localeCompare(b))
})

// If the language filter narrows the list and the chosen category no longer
// exists under it, fall back to "All categories" instead of leaving the
// select pointed at a value with no matching <option>.
watch(availableCategories, (cats) => {
  if (categoryFilter.value !== 'ALL' && !cats.includes(categoryFilter.value)) {
    categoryFilter.value = 'ALL'
  }
})

const filteredQuestions = computed(() => {
  const term = searchText.value.trim().toLowerCase()
  const category = categoryFilter.value.trim().toLowerCase()
  return questions.value.filter(q => {
    if (languageFilter.value !== 'ALL' && q.language !== languageFilter.value) return false
    if (categoryFilter.value !== 'ALL' && (q.category || '').trim().toLowerCase() !== category) return false
    if (couldChangeFilter.value === 'YES' && !q.couldChange) return false
    if (couldChangeFilter.value === 'NO' && q.couldChange) return false
    if (difficultyFilter.value !== 'ALL' && !matchesDifficulty(q, difficultyFilter.value)) return false
    if (labelFilter.value === 'NONE' && (q.labelNames || []).length) return false
    if (labelFilter.value !== 'ALL' && labelFilter.value !== 'NONE' && !(q.labelNames || []).includes(labelFilter.value)) return false
    if (extraFilter.value !== 'ALL' && !matchesExtra(q, extraFilter.value)) return false
    if (term) {
      const haystack = `${q.questionText} ${q.category} ${q.answer} ${(q.alternatives || []).join(' ')}`.toLowerCase()
      if (!haystack.includes(term)) return false
    }
    return true
  })
})

const sortedQuestions = computed(() => {
  const col = sortColumn.value
  const dir = sortDirection.value === 'asc' ? 1 : -1
  return [...filteredQuestions.value].sort((a, b) => {
    let av = a[col]
    let bv = b[col]
    if (typeof av === 'string') av = av.toLowerCase()
    if (typeof bv === 'string') bv = bv.toLowerCase()
    if (av < bv) return -1 * dir
    if (av > bv) return 1 * dir
    return 0
  })
})

const totalPages = computed(() => Math.max(1, Math.ceil(sortedQuestions.value.length / PAGE_SIZE)))

const pagedQuestions = computed(() => {
  const start = (page.value - 1) * PAGE_SIZE
  return sortedQuestions.value.slice(start, start + PAGE_SIZE)
})

// jump back to a valid page whenever the filtered set shrinks (new filter, deletion, etc.)
watch([searchText, languageFilter, categoryFilter, couldChangeFilter, difficultyFilter, labelFilter, extraFilter], () => { page.value = 1 })
watch(totalPages, (newTotal) => { if (page.value > newTotal) page.value = newTotal })

// Renaming a category: it's free text on each question, so the server changes it on every question that uses it
// (every spelling and language). Picking a name that already exists merges the two.
const renaming = ref(null) // { from, count }
const renameTo = ref('')
const renameBusy = ref(false)
const renameInput = ref(null)

const sameCategory = (a, b) => (a || '').trim().toLowerCase() === (b || '').trim().toLowerCase()

const allCategories = computed(() => {
  const seen = new Map()
  for (const q of questions.value) {
    const raw = (q.category || '').trim()
    if (raw && !seen.has(raw.toLowerCase())) seen.set(raw.toLowerCase(), raw)
  }
  return [...seen.values()].sort((a, b) => a.localeCompare(b))
})

const renameMerges = computed(() => {
  if (!renaming.value) return null
  const target = renameTo.value.trim()
  if (!target || sameCategory(target, renaming.value.from)) return null
  return allCategories.value.find(c => sameCategory(c, target)) || null
})

function openRename() {
  const from = categoryFilter.value
  renaming.value = { from, count: questions.value.filter(q => sameCategory(q.category, from)).length }
  renameTo.value = from
  setTimeout(() => renameInput.value?.select(), 0)
}

async function doRename() {
  const from = renaming.value.from
  const to = renameTo.value.trim()
  if (!to || to === from) return
  renameBusy.value = true
  try {
    const result = await api.adminRenameCategory(from, to)
    toast.show(_t('«{0}» heter nå «{1}» ({2} spørsmål).', [from, to, result.updated]))
    renaming.value = null
    await loadQuestions()
    loadStats()
    categoryFilter.value = availableCategories.value.find(c => sameCategory(c, to)) || 'ALL'
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke gi kategorien nytt navn.'), 'error')
  } finally {
    renameBusy.value = false
  }
}

onMounted(() => {
  loadQuestions()
  loadStats()
})

async function loadQuestions() {
  loading.value = true
  error.value = ''
  try {
    questions.value = await api.adminListQuestions()
  } catch (e) {
    error.value = _t('Kunne ikke laste spørsmål fra serveren.')
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  try {
    stats.value = await api.adminGetStats()
  } catch (e) {
    // non-critical - the overview panel just stays empty
  }
}

function flagFor(code) {
  return LANGUAGES.find(l => l.code === code)?.flag || code
}

function toggleSort(col) {
  if (sortColumn.value === col) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortColumn.value = col
    sortDirection.value = 'asc'
  }
}

function sortArrow(col) {
  if (sortColumn.value !== col) return ''
  return sortDirection.value === 'asc' ? ' ▲' : ' ▼'
}

function escapeHtml(str) {
  return String(str).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]))
}

// Wraps the current search term in <mark> so matches are easy to spot at a glance.
// Escapes the surrounding text first since question/category/answer content is
// admin-authored free text, not something we want rendered as raw HTML.
function highlight(text) {
  const escaped = escapeHtml(text)
  const term = searchText.value.trim()
  if (!term) return escaped
  const escapedTerm = escapeHtml(term).replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  return escaped.replace(new RegExp(`(${escapedTerm})`, 'ig'), '<mark>$1</mark>')
}

function openCreate() {
  editingQuestion.value = null
  showModal.value = true
}

function openEdit(q) {
  editingQuestion.value = q
  showModal.value = true
}

function onSaved() {
  showModal.value = false
  toast.show(_t('Spørsmålet er lagret.'))
  loadQuestions()
  loadStats()
}

function requestDelete(q) {
  pendingDelete.value = q
}

async function doDelete() {
  const q = pendingDelete.value
  pendingDelete.value = null
  error.value = ''
  try {
    await api.adminDeleteQuestion(q.id)
    toast.show(_t('Spørsmålet er slettet.'))
    loadQuestions()
    loadStats()
  } catch (e) {
    error.value = _t('Kunne ikke slette spørsmålet.§AdminViewJ')
  }
}

async function addStarterPack() {
  seedingStarterPack.value = true
  error.value = ''
  try {
    const result = await api.adminAddStarterPack()
    toast.show(_t('La til {0} eksempelspørsmål på alle fem språk.', [result.added]))
    loadQuestions()
    loadStats()
  } catch (e) {
    error.value = _t('Kunne ikke legge til startpakken.')
  } finally {
    seedingStarterPack.value = false
  }
}

function triggerImport() {
  fileInput.value?.click()
}

async function onFileChosen(event) {
  const file = event.target.files?.[0]
  event.target.value = '' // allow re-choosing the same file later
  if (!file) return

  importing.value = true
  error.value = ''
  importResult.value = null
  try {
    importResult.value = await api.adminImportCsv(file)
    loadQuestions()
    loadStats()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke importere filen.')
  } finally {
    importing.value = false
  }
}
</script>

<style scoped>
.filter-bar select.is-active-filter { border-color: var(--gold); }
.filter-reset {
  align-self: flex-end;
  padding-bottom: 10px;
  font-size: 0.82rem;
  color: var(--text-dim);
  white-space: nowrap;
}
.link-button {
  margin-left: 8px;
  padding: 0;
  border: 0;
  background: none;
  color: var(--gold);
  font-size: 0.82rem;
  text-decoration: underline;
  cursor: pointer;
}
.link-button:active { transform: none; }
</style>
