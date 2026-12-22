<template>
  <div>
    <template v-if="view === 'list'">
      <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:12px; margin-bottom:24px;">
        <div>
          <h1>{{ $t('Tension-spørsmål') }}</h1>
          <p class="page-subtitle">
            {{ $t('Hvert spørsmål trenger opptil 10 rangerte trygge svar, pluss et hvilket som helst antall tension-svar (feller).') }}
            <router-link to="/admin/tension-categories">{{ $t('Administrer svarkategorier →') }}</router-link>
          </p>
        </div>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
          <button class="btn btn-secondary" :aria-expanded="namesOpen" @click="toggleNames">{{ $t('Kategorinavn') }}</button>
          <button class="btn btn-primary" @click="openCreate">{{ $t('+ Lag spørsmål') }}</button>
        </div>
      </div>

      <div v-if="namesOpen" class="card cat-names">
        <h2 class="cat-names-title">{{ $t('Kategorinavn') }}</h2>
        <p class="page-subtitle" style="margin-top:4px;">{{ $t('Navnet spillerne ser på hver hovedkategori, på norsk og engelsk. Selve kategorien på spørsmålene endres ikke. Tomt felt bruker standardnavnet.') }}</p>
        <LoadingSkeleton v-if="namesLoading" />
        <div v-else-if="!categoryNames.length" class="empty-state" style="padding:16px;">{{ $t('Ingen kategorier i bruk ennå.') }}</div>
        <template v-else>
          <div class="cat-names-grid">
            <span class="cat-names-head">{{ $t('Kategori') }}</span>
            <span class="cat-names-head">{{ $t('Norsk') }}</span>
            <span class="cat-names-head">{{ $t('Engelsk') }}</span>
            <template v-for="row in categoryNames" :key="row.value">
              <span class="cat-names-value">{{ row.value }}</span>
              <input type="text" v-model="row.nameNo" :aria-label="$t('Norsk navn på') + ' ' + row.value" />
              <input type="text" v-model="row.nameEn" :aria-label="$t('Engelsk navn på') + ' ' + row.value" />
            </template>
          </div>
          <div style="display:flex; gap:8px; margin-top:14px;">
            <button class="btn btn-primary" :disabled="namesSaving" @click="saveNames">{{ namesSaving ? $t('Lagrer…') : $t('Lagre navn') }}</button>
            <button class="btn btn-secondary" @click="namesOpen = false">{{ $t('Lukk') }}</button>
          </div>
        </template>
      </div>

      <div v-if="error" class="banner error">{{ error }}</div>
      <LoadingSkeleton v-if="loading" />

      <div v-else-if="!questions.length" class="empty-state friendly">
        {{ $t('Ingen Tension-spørsmål ennå. Lag ditt første for å kunne starte et spill.') }}
      </div>

      <div v-else>
        <BoardListToolbar
          v-model:search="questionSearchTerm"
          v-model:sort-key="sortKey"
          v-model:sort-dir="sortDir"
          v-model:filter-values="filterValues"
          :filters="filterOptions"
          :sorts="questionSorts"
          :total-count="questions.length"
          :filtered-count="filteredQuestions.length"
          :placeholder="$t('Søk etter tittel eller kategori…')"
        />

        <div v-if="!filteredQuestions.length" class="empty-state" style="padding:20px;">
          {{ $t('Ingen spørsmål samsvarer med søket ditt.') }}
        </div>

        <div v-if="filteredQuestions.length" class="bulk-bar">
          <label class="bulk-all">
            <input type="checkbox" :checked="allFilteredSelected" :indeterminate.prop="someFilteredSelected && !allFilteredSelected" @change="toggleAllFiltered" />
            {{ allFilteredSelected ? $t('Fjern valg') : $t('Velg alle {0} i lista', [filteredQuestions.length]) }}
          </label>
          <template v-if="selectedIds.size">
            <span class="bulk-count">{{ $t('{0} valgt', [selectedIds.size]) }}</span>
            <button class="btn btn-secondary btn-sm" :disabled="bulkBusy" @click="bulkSameInNorwegian(true)">🇳🇴 {{ $t('Merk som «Like på norsk»') }}</button>
            <button class="btn btn-secondary btn-sm" :disabled="bulkBusy" @click="bulkSameInNorwegian(false)">{{ $t('Fjern «Like på norsk»') }}</button>
          </template>
        </div>

        <div v-if="filteredQuestions.length" class="saved-quiz-list">
          <div v-for="q in pagedQuestions" :key="q.id" class="saved-quiz-row" :class="{ 'is-selected': selectedIds.has(q.id) }">
            <input type="checkbox" class="row-select" :checked="selectedIds.has(q.id)" :aria-label="$t('Velg «{0}»', [q.title])" @change="toggleSelected(q.id)" />
            <div class="saved-quiz-info">
              <div class="saved-quiz-title">{{ q.title }}</div>
              <div class="saved-quiz-meta">
                {{ q.mainCategory || $t('Uten kategori') }} · {{ q.safeCount }} {{ $t('trygge ·') }} {{ q.tensionCount }} tension
                <span v-if="q.canExpire" class="tag" style="color:var(--gold); border-color:var(--gold);">{{ $t('Kan utløpe') }}</span>
                <span v-if="q.hasNorwegianAnswers" class="tag" :title="$t('Har egen norsk svarliste')">🇳🇴 {{ $t('Norsk svarliste') }}</span>
                <span v-else-if="q.sameInNorwegian" class="tag" :title="$t('Svarene er like på norsk - trenger ingen egen liste')">🇳🇴 {{ $t('Like på norsk') }}</span>
                <span v-else class="tag" style="color:var(--coral); border-color:var(--coral);" :title="$t('Trekkes ikke når det spilles på norsk')">{{ $t('Mangler norsk') }}</span>
              </div>
            </div>
            <div style="display:flex; gap:8px;">
              <button class="btn btn-secondary btn-sm" @click="openEdit(q.id)">{{ $t('Rediger') }}</button>
              <button class="btn btn-danger btn-sm" @click="requestDelete(q)">{{ $t('Slett') }}</button>
            </div>
          </div>
        </div>

        <Pagination v-model:page="questionPage" :page-size="QUESTION_PAGE_SIZE" :total-items="filteredQuestions.length" />
      </div>
    </template>

    <template v-else>
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px;">
        <h1 style="margin:0;">{{ editingId ? $t('Rediger spørsmål') : $t('Lag spørsmål') }}</h1>
        <button class="btn btn-secondary btn-sm" @click="view = 'list'">{{ $t('← Tilbake til listen') }}</button>
      </div>

      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="field">
        <label>{{ $t('Tittel / oppgave') }}<input type="text" v-model="form.title" :placeholder="$t('f.eks. Nevn et land i Europa')" /></label>
      </div>

      <div class="field" style="display:flex; gap:16px; flex-wrap:wrap;">
        <div style="flex:1; min-width:200px;">
          <label>{{ $t('Hovedkategori') }} <span class="picker-hint">{{ $t('brukes til å filtrere hvilke spørsmål et spill trekker fra - skriv hva som helst, eller velg et forslag') }}</span><input type="text" v-model="form.mainCategory" :placeholder="$t('f.eks. Geografi')" list="main-category-suggestions" /></label>
          <datalist id="main-category-suggestions">
            <option v-for="c in mainCategorySuggestions" :key="c" :value="c" />
          </datalist>
        </div>
        <div style="flex:1; min-width:240px;">
          <label>{{ $t('Svarkilde') }} <span class="picker-hint">{{ $t('driver autofullføringen i svarfeltet') }}</span></label>
          <div style="display:flex; gap:16px; margin-bottom:8px;">
            <label style="display:flex; align-items:center; gap:6px; text-transform:none; font-weight:400;">
              <input type="radio" :value="false" v-model="form.answersFromSubjects" style="width:auto;" />
              {{ $t('Tension-kategori') }}
            </label>
            <label style="display:flex; align-items:center; gap:6px; text-transform:none; font-weight:400;">
              <input type="radio" :value="true" v-model="form.answersFromSubjects" style="width:auto;" />
              {{ $t('Emner') }}
            </label>
          </div>
          <template v-if="!form.answersFromSubjects">
            <SearchableSelect
              v-model="form.answersCategory"
              :options="tensionCategories.map(c => c.name)"
              :placeholder="$t('Søk etter kategorier…')"
            />
            <p v-if="!tensionCategories.length" style="color:var(--coral); font-size:0.85rem; margin-top:6px;">
              {{ $t('Ingen kategorier finnes ennå - legg først til en på siden for Tension-kategorier.') }}
            </p>
          </template>
          <template v-else>
            <select v-model="form.answersSport">
              <option value="">{{ $t('Velg en kategori…§AdminTensionQuestionsViewT') }}</option>
              <option v-for="s in gridCategories.categories.value" :key="s" :value="s">{{ s }}</option>
            </select>
            <p style="color:var(--text-dim); font-size:0.85rem; margin-top:6px;">
              {{ $t('Svarene hentes fra emner i denne kategorien, f.eks. "Football"-spillere etter navn.') }}
            </p>
          </template>
        </div>
      </div>

      <div class="field">
        <label>{{ $t('Tilleggsinformasjon') }} <span class="picker-hint">{{ $t('valgfritt - vises for spillerne under spørsmålet (f.eks. hvor dataene kommer fra)') }}</span><input type="text" v-model="form.source" :placeholder="$t('f.eks. Lionpopulation.com')" /></label>
      </div>

      <div class="field">
        <label>{{ $t('Avgjørende spørsmål') }} <span class="picker-hint">{{ $t('valgfritt - vises for spillerne, beskriver hvordan likt avgjøres') }}</span><input type="text" v-model="form.tiebreaker" :placeholder="$t('f.eks. Ved likt vinner landet som ble grunnlagt først')" /></label>
      </div>

      <div class="field option-card">
        <input type="checkbox" id="canExpire" v-model="form.canExpire" style="width:auto; margin-top:3px;" />
        <label for="canExpire" style="margin:0; text-transform:none; font-weight:400;">
          {{ $t('Kan utløpe') }}
          <div style="color:var(--text-dim); font-size:0.8rem; font-weight:400; margin-top:2px;">
            {{ $t('f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta.§AdminTensionQuestionsViewT') }}
          </div>
        </label>
      </div>

      <div class="field">
        <label>{{ $t('Trygge svar') }} <span class="picker-hint">{{ $t('rangert 1-10 - høyere plassering gir flere poeng') }}</span></label>
        <p v-if="!(form.answersFromSubjects ? form.answersSport : form.answersCategory).trim()" style="color:var(--text-dim); font-size:0.85rem; margin-top:-4px;">
          {{ $t('Velg en svarkilde over for å velge fra alternativlisten.') }}
        </p>
        <p v-else-if="!categoryOptions.length" style="color:var(--coral); font-size:0.85rem; margin-top:-4px;">
          <template v-if="form.answersFromSubjects">{{ $t('Ingen emner funnet i "') }}{{ form.answersSport }}{{ $t('" - legg først til noen på siden Emner.') }}</template>
          <template v-else>{{ $t('Ingen alternativer funnet for "') }}{{ form.answersCategory }}{{ $t('" - legg først til noen på siden Tension-kategorier.') }}</template>
        </p>
        <div v-for="(a, idx) in form.safeAnswers" :key="idx" class="candidate-row">
          <input type="number" min="1" max="10" v-model.number="a.rank" style="width:70px;" :placeholder="$t('Plassering')" />
          <div style="flex:1;">
            <SearchableSelect v-model="a.text" :options="categoryOptions" :placeholder="$t('Søk etter svar…')" />
          </div>
          <button class="btn btn-danger btn-sm" @click="form.safeAnswers.splice(idx, 1)">✕</button>
        </div>
        <button class="btn btn-secondary btn-sm" style="margin-top:8px;" @click="addSafeAnswer">{{ $t('+ Legg til trygt svar') }}</button>
      </div>

      <div class="field">
        <label>{{ $t('Tension-svar§AdminTensionQuestionsViewT') }} <span class="picker-hint">{{ $t('rangert separat - hvert av disse koster -5 hvis det gjettes') }}</span></label>
        <div v-for="(a, idx) in form.tensionAnswers" :key="idx" class="candidate-row">
          <input type="number" min="1" v-model.number="a.rank" style="width:70px;" :placeholder="$t('Plassering')" />
          <div style="flex:1;">
            <SearchableSelect v-model="a.text" :options="categoryOptions" :placeholder="$t('Søk etter svar…')" />
          </div>
          <button class="btn btn-danger btn-sm" @click="form.tensionAnswers.splice(idx, 1)">✕</button>
        </div>
        <button class="btn btn-secondary btn-sm" style="margin-top:8px;" @click="addTensionAnswer">{{ $t('+ Legg til Tension-svar') }}</button>
      </div>

      <div class="field option-card">
        <input type="checkbox" id="sameInNorwegian" v-model="form.sameInNorwegian" style="width:auto; margin-top:3px;" @change="form.sameInNorwegian && (useNorwegian = false)" />
        <label for="sameInNorwegian" style="margin:0; text-transform:none; font-weight:400;">
          {{ $t('Like på norsk - trenger ingen egen norsk liste') }}
          <div style="color:var(--text-dim); font-size:0.8rem; font-weight:400; margin-top:2px;">
            {{ $t('Kryss av når svarene og rekkefølgen er de samme på norsk (navnene byttes inn automatisk), f.eks. rangering etter folketall. På norsk trekkes bare spørsmål som er krysset av her eller har en egen norsk liste.') }}
          </div>
        </label>
      </div>

      <div class="field option-card" style="flex-direction:column; align-items:stretch;">
        <div style="display:flex; gap:8px; align-items:flex-start;">
          <input type="checkbox" id="useNorwegian" v-model="useNorwegian" style="width:auto; margin-top:3px;" @change="useNorwegian && (form.sameInNorwegian = false)" />
          <label for="useNorwegian" style="margin:0; text-transform:none; font-weight:400;">
            {{ $t('Egen norsk svarliste') }}
            <div style="color:var(--text-dim); font-size:0.8rem; font-weight:400; margin-top:2px;">
              {{ $t('For spørsmål der svarene endres med de norske navnene, f.eks. alfabetisk rekkefølge eller «land som starter på A». Spilles det på norsk, brukes denne lista i stedet - i online-rom avgjør vertens språk.') }}
            </div>
          </label>
        </div>

        <template v-if="useNorwegian">
          <div style="margin-top:14px;">
            <button class="btn btn-secondary btn-sm" type="button" @click="copyMainToNorwegian">{{ $t('Kopier hovedlista med norske navn') }}</button>
          </div>

          <label style="margin-top:14px;">{{ $t('Trygge svar (norsk)') }} <span class="picker-hint">{{ $t('rangert 1-10 - høyere plassering gir flere poeng') }}</span></label>
          <div v-for="(a, idx) in form.safeAnswersNo" :key="'sn' + idx" class="candidate-row">
            <input type="number" min="1" max="10" v-model.number="a.rank" style="width:70px;" :placeholder="$t('Plassering')" />
            <div style="flex:1;">
              <SearchableSelect v-model="a.text" :options="norwegianOptions" :placeholder="$t('Søk etter svar…')" />
            </div>
            <button class="btn btn-danger btn-sm" @click="form.safeAnswersNo.splice(idx, 1)">✕</button>
          </div>
          <button class="btn btn-secondary btn-sm" style="margin-top:8px;" @click="addAnswer(form.safeAnswersNo, 10)">{{ $t('+ Legg til trygt svar') }}</button>

          <label style="margin-top:14px;">{{ $t('Tension-svar (norsk)') }}</label>
          <div v-for="(a, idx) in form.tensionAnswersNo" :key="'tn' + idx" class="candidate-row">
            <input type="number" min="1" v-model.number="a.rank" style="width:70px;" :placeholder="$t('Plassering')" />
            <div style="flex:1;">
              <SearchableSelect v-model="a.text" :options="norwegianOptions" :placeholder="$t('Søk etter svar…')" />
            </div>
            <button class="btn btn-danger btn-sm" @click="form.tensionAnswersNo.splice(idx, 1)">✕</button>
          </div>
          <button class="btn btn-secondary btn-sm" style="margin-top:8px;" @click="addAnswer(form.tensionAnswersNo)">{{ $t('+ Legg til Tension-svar') }}</button>
        </template>
      </div>

      <TranslationEditor ref="translationEditor" type="TENSION" :entity-id="editingId" />

      <button class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? $t('Lagrer…') : $t('Lagre spørsmål') }}</button>
    </template>

    <ConfirmModal
      v-if="pendingDelete"
      :title="$t('Slette dette spørsmålet?')"
      :message="$t('«{0}» fjernes for godt.', [pendingDelete.title])"
      @confirm="doDelete"
      @cancel="pendingDelete = null"
    />
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import TranslationEditor from '../components/TranslationEditor.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import ConfirmModal from '../components/ConfirmModal.vue'
import Pagination from '../components/Pagination.vue'
import SearchableSelect from '../components/SearchableSelect.vue'
import gridCategories from '../services/gridCategories'
import { loadSubjectNames, subjectName } from '../services/subjectNames'
import BoardListToolbar from '../components/BoardListToolbar.vue'
import { useBoardList, valueFilter, flagFilter, translationFilter } from '../composables/useBoardList'

const view = ref('list')
const questions = ref([])

const QUESTION_PAGE_SIZE = 25

// Picking several questions in the list, to mark them all "the same in Norwegian" in one go.
const selectedIds = ref(new Set())
const bulkBusy = ref(false)

function toggleSelected(id) {
  const next = new Set(selectedIds.value)
  if (next.has(id)) next.delete(id)
  else next.add(id)
  selectedIds.value = next
}
const allFilteredSelected = computed(() =>
  filteredQuestions.value.length > 0 && filteredQuestions.value.every(q => selectedIds.value.has(q.id))
)
const someFilteredSelected = computed(() => filteredQuestions.value.some(q => selectedIds.value.has(q.id)))
function toggleAllFiltered() {
  selectedIds.value = allFilteredSelected.value ? new Set() : new Set(filteredQuestions.value.map(q => q.id))
}

async function bulkSameInNorwegian(value) {
  bulkBusy.value = true
  try {
    const result = await api.adminSetTensionSameInNorwegian([...selectedIds.value], value)
    toast.show(value
      ? _t('{0} spørsmål er merket «Like på norsk».', [result.updated])
      : _t('«Like på norsk» er fjernet fra {0} spørsmål.', [result.updated]))
    selectedIds.value = new Set()
    await loadQuestions()
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke oppdatere spørsmålene.'), 'error')
  } finally {
    bulkBusy.value = false
  }
}
const {
  searchTerm: questionSearchTerm, sortKey, sortDir, page: questionPage,
  filtered: filteredQuestions, paged: pagedQuestions, sorts: questionSorts,
  filterValues, filterOptions
} = useBoardList(questions, {
  pageSize: QUESTION_PAGE_SIZE,
  searchFields: [q => q.title, q => q.mainCategory, q => q.answersCategory, q => q.source],
  sorts: [
    { key: 'updated', label: _t('Sist endret'), accessor: q => q.updatedAt || '', dir: 'desc' },
    { key: 'title', label: _t('Tittel'), accessor: q => q.title },
    { key: 'category', label: _t('Kategori'), accessor: q => q.mainCategory }
  ],
  filters: [
    valueFilter('category', _t('Kategori'), q => q.mainCategory),
    valueFilter('answers', _t('Svarkilde'), q => q.answersCategory),
    flagFilter('norwegian', _t('Norsk'), [
      { value: 'list', label: _t('Har norsk svarliste'), test: q => !!q.hasNorwegianAnswers },
      { value: 'same', label: _t('Like på norsk'), test: q => !q.hasNorwegianAnswers && !!q.sameInNorwegian },
      { value: 'missing', label: _t('Mangler norsk (vises ikke på norsk)'), test: q => !q.hasNorwegianAnswers && !q.sameInNorwegian }
    ]),
    flagFilter('marks', _t('Merking'), [
      { value: 'expire', label: _t('Kan utløpe'), test: q => !!q.canExpire }
    ]),
    translationFilter('TENSION')
  ]
})
const loading = ref(true)
const error = ref('')
const saving = ref(false)
const editingId = ref(null)
const translationEditor = ref(null)
const pendingDelete = ref(null)

const form = reactive({
  title: '', mainCategory: '', answersCategory: '', answersFromSubjects: false, answersSport: '',
  source: '', tiebreaker: '', canExpire: false, safeAnswers: [], tensionAnswers: [],
  safeAnswersNo: [], tensionAnswersNo: [], sameInNorwegian: false
})

// The optional Norwegian answer lists. The main lists hold the subjects' English names; these hold the names as
// Norwegian players see them, so the pickers offer the Norwegian name of every option (and the English one too,
// for anything typed the same in both).
const useNorwegian = ref(false)
const subjectNamesReady = ref(false)
loadSubjectNames().finally(() => { subjectNamesReady.value = true })

const norwegianOptions = computed(() => {
  subjectNamesReady.value // re-run once the Norwegian names have arrived
  return [...new Set(categoryOptions.value.flatMap(o => [subjectName(o), o]))]
})

function addAnswer(list, maxRank) {
  const nextRank = list.length ? Math.max(...list.map(a => a.rank)) + 1 : 1
  list.push({ rank: maxRank ? Math.min(nextRank, maxRank) : nextRank, text: '' })
}

// A starting point: the main lists with Norwegian names, to reorder and swap from there.
function copyMainToNorwegian() {
  form.safeAnswersNo = form.safeAnswers.map(a => ({ rank: a.rank, text: subjectName(a.text) }))
  form.tensionAnswersNo = form.tensionAnswers.map(a => ({ rank: a.rank, text: subjectName(a.text) }))
}

// Powers the Safe/Tension answer SearchableSelects - pulled from whichever
// answer source is currently chosen: a Tension answer category's word list,
// or Subjects (athletes) in a chosen sport/category.
const categoryOptions = ref([])
let categoryOptionsDebounce = null
watch(() => [form.answersFromSubjects, form.answersCategory, form.answersSport], () => {
  clearTimeout(categoryOptionsDebounce)
  const fromSubjects = form.answersFromSubjects
  const key = (fromSubjects ? form.answersSport : form.answersCategory).trim()
  if (!key) {
    categoryOptions.value = []
    return
  }
  categoryOptionsDebounce = setTimeout(async () => {
    try {
      categoryOptions.value = fromSubjects
        ? (await api.adminSearchAthletes({ sport: key })).map(a => a.name)
        : await api.fetchTensionAnswerOptions(key)
    } catch (e) {
      categoryOptions.value = []
    }
  }, 400)
})

onMounted(loadQuestions)

// Norwegian/English display names for the main categories (the stored value never changes)
const namesOpen = ref(false)
const namesLoading = ref(false)
const namesSaving = ref(false)
const categoryNames = ref([])
async function toggleNames() {
  namesOpen.value = !namesOpen.value
  if (!namesOpen.value) return
  namesLoading.value = true
  try {
    categoryNames.value = await api.adminListTensionCategoryNames()
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke hente kategorinavnene.'), 'error')
    namesOpen.value = false
  } finally {
    namesLoading.value = false
  }
}
async function saveNames() {
  namesSaving.value = true
  try {
    categoryNames.value = await api.adminSaveTensionCategoryNames(categoryNames.value)
    toast.show(_t('Kategorinavnene er lagret.'))
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke lagre kategorinavnene.'), 'error')
  } finally {
    namesSaving.value = false
  }
}
onMounted(() => gridCategories.ensureLoaded())

const tensionCategories = ref([])
onMounted(async () => {
  try {
    tensionCategories.value = await api.adminListTensionCategories()
  } catch (e) {
    // non-critical - the dropdown just stays empty, with its own message shown
  }
})

// Suggestions for the "main category" field, pooled from categories already
// used across existing Tension questions (so the 170-odd questions already
// authored keep working exactly as before) plus the normal question bank's
// categories (so new Tension questions can be tagged consistently with the
// rest of the app). It's still a plain text input underneath - these are
// suggestions via <datalist>, not a forced picker, so typing a brand new
// category works exactly like it always has.
const mainCategorySuggestions = ref([])
onMounted(async () => {
  try {
    const [tensionCats, subjectCats] = await Promise.all([
      api.fetchTensionMainCategories(),
      api.adminListQuestionCategories()
    ])
    const seen = new Set()
    const merged = []
    for (const c of [...tensionCats, ...subjectCats]) {
      const key = c.trim().toLowerCase()
      if (!key || seen.has(key)) continue
      seen.add(key)
      merged.push(c)
    }
    mainCategorySuggestions.value = merged.sort((a, b) => a.localeCompare(b))
  } catch (e) {
    // non-critical - the field still works as plain free text without suggestions
  }
})

async function loadQuestions() {
  loading.value = true
  error.value = ''
  try {
    questions.value = await api.adminListTensionQuestions()
  } catch (e) {
    error.value = _t('Kunne ikke laste Tension-spørsmål.')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.title = ''
  form.mainCategory = ''
  form.answersCategory = ''
  form.answersFromSubjects = false
  form.answersSport = ''
  form.source = ''
  form.tiebreaker = ''
  form.canExpire = false
  // Defaults to a full 1-10 safe ranking plus 2 tension slots already laid
  // out, since almost every question ends up using all 10 anyway - saves
  // clicking "+ Add safe answer" ten times on every single new question.
  form.safeAnswers = Array.from({ length: 10 }, (_, i) => ({ rank: i + 1, text: '' }))
  form.tensionAnswers = Array.from({ length: 2 }, (_, i) => ({ rank: i + 1, text: '' }))
  form.safeAnswersNo = []
  form.tensionAnswersNo = []
  form.sameInNorwegian = false
  useNorwegian.value = false
}

function addSafeAnswer() {
  const nextRank = form.safeAnswers.length ? Math.max(...form.safeAnswers.map(a => a.rank)) + 1 : 1
  form.safeAnswers.push({ rank: Math.min(nextRank, 10), text: '' })
}
function addTensionAnswer() {
  const nextRank = form.tensionAnswers.length ? Math.max(...form.tensionAnswers.map(a => a.rank)) + 1 : 1
  form.tensionAnswers.push({ rank: nextRank, text: '' })
}

function openCreate() {
  resetForm()
  editingId.value = null
  view.value = 'builder'
}

async function openEdit(id) {
  error.value = ''
  try {
    const detail = await api.adminGetTensionQuestion(id)
    form.title = detail.title
    form.mainCategory = detail.mainCategory || ''
    form.answersCategory = detail.answersCategory || ''
    form.answersFromSubjects = detail.answersFromSubjects || false
    form.answersSport = detail.answersSport || ''
    form.source = detail.source || ''
    form.tiebreaker = detail.tiebreaker || ''
    form.canExpire = detail.canExpire || false
    form.safeAnswers = detail.safeAnswers.map(a => ({ rank: a.rank, text: a.text }))
    form.tensionAnswers = detail.tensionAnswers.map(a => ({ rank: a.rank, text: a.text }))
    form.safeAnswersNo = (detail.safeAnswersNo || []).map(a => ({ rank: a.rank, text: a.text }))
    form.tensionAnswersNo = (detail.tensionAnswersNo || []).map(a => ({ rank: a.rank, text: a.text }))
    useNorwegian.value = form.safeAnswersNo.length > 0
    form.sameInNorwegian = !!detail.sameInNorwegian && !useNorwegian.value
    editingId.value = id
    view.value = 'builder'
  } catch (e) {
    error.value = _t('Kunne ikke laste spørsmålet.')
  }
}

async function save() {
  error.value = ''
  if (!form.title.trim()) {
    error.value = _t('En tittel må fylles ut.')
    return
  }
  if (!form.safeAnswers.length || form.safeAnswers.some(a => !a.text.trim())) {
    error.value = _t('Legg til minst ett trygt svar, og sørg for at ingen er tomme.')
    return
  }
  if (form.tensionAnswers.some(a => !a.text.trim())) {
    error.value = _t('Tension-svar kan ikke være tomme - fjern eventuelle tomme rader.')
    return
  }

  if (useNorwegian.value) {
    if (!form.safeAnswersNo.length || form.safeAnswersNo.some(a => !a.text.trim())) {
      error.value = _t('Den norske svarlista trenger minst ett trygt svar, og ingen kan være tomme.')
      return
    }
    if (form.tensionAnswersNo.some(a => !a.text.trim())) {
      error.value = _t('Norske tension-svar kan ikke være tomme - fjern eventuelle tomme rader.')
      return
    }
  }
  // Unticked = no Norwegian lists: empty lists clear any the question had.
  const payload = useNorwegian.value ? form : { ...form, safeAnswersNo: [], tensionAnswersNo: [] }

  saving.value = true
  try {
    let savedId = editingId.value
    if (editingId.value) {
      await api.adminUpdateTensionQuestion(editingId.value, payload)
    } else {
      savedId = (await api.adminCreateTensionQuestion(payload)).id
    }
    await translationEditor.value?.flush(savedId)
    toast.show(_t('Spørsmålet er lagret.'))
    view.value = 'list'
    loadQuestions()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre spørsmålet.')
  } finally {
    saving.value = false
  }
}

function requestDelete(q) {
  pendingDelete.value = q
}

async function doDelete() {
  const q = pendingDelete.value
  pendingDelete.value = null
  error.value = ''
  try {
    await api.adminDeleteTensionQuestion(q.id)
    toast.show(_t('Spørsmålet er slettet.'))
    loadQuestions()
  } catch (e) {
    error.value = _t('Kunne ikke slette spørsmålet.§AdminTensionQuestionsViewJ')
  }
}
</script>

<style scoped>
.bulk-bar { display: flex; flex-wrap: wrap; align-items: center; gap: 10px 14px; margin: 0 0 12px; }
.bulk-all { display: flex; align-items: center; gap: 8px; margin: 0; font-size: 0.88rem; color: var(--text-dim); text-transform: none; letter-spacing: 0; cursor: pointer; }
.bulk-all input, .row-select { width: auto; margin: 0; flex-shrink: 0; cursor: pointer; }
.bulk-count { font-size: 0.88rem; font-weight: 600; }
.saved-quiz-row .saved-quiz-info { flex: 1; min-width: 0; }
.saved-quiz-row.is-selected { border-color: var(--gold); }
.cat-names { margin-bottom: 20px; }
.cat-names-title { margin: 0; font-size: 1.15rem; }
.cat-names-grid { display: grid; grid-template-columns: minmax(0, 0.8fr) minmax(0, 1fr) minmax(0, 1fr); gap: 8px 12px; align-items: center; margin-top: 12px; }
.cat-names-head { font-size: 0.75rem; font-weight: 600; letter-spacing: 0.06em; text-transform: uppercase; color: var(--text-dim); }
.cat-names-value { font-weight: 600; overflow-wrap: anywhere; }
.cat-names-grid input { width: 100%; min-width: 0; }
@media (max-width: 600px) {
  .cat-names-grid { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); }
  .cat-names-head:first-child { display: none; }
  .cat-names-value { grid-column: 1 / -1; margin-top: 6px; }
}
</style>
