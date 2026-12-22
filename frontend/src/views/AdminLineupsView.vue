<template>
  <div>
    <!-- List view -->
    <template v-if="view === 'list'">
      <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:12px; margin-bottom:24px;">
        <div>
          <h1>Starting XI <span v-if="!loading && lineups.length" class="header-count">{{ lineups.length }}</span></h1>
          <p class="page-subtitle">
            {{ $t('Lag og administrer «gjett laget»-brett for en bestemt fotballkamp.') }}
          </p>
        </div>
        <button class="btn btn-primary" @click="openCreate">{{ $t('+ Lag brett') }}</button>
      </div>

      <div v-if="error" class="banner error">{{ error }}</div>
      <LoadingSkeleton v-if="loading" />
      <div v-else-if="!lineups.length" class="empty-state friendly">
        {{ $t('Ingen Starting XI-brett ennå. Legg til noen fotballemner på siden Emner, og lag ditt første brett her.') }}
      </div>

      <template v-else>
      <BoardListToolbar
        v-model:search="searchTerm"
        v-model:sort-key="sortKey"
        v-model:sort-dir="sortDir"
        v-model:filter-values="filterValues"
        :filters="filterOptions"
        :sorts="lineupSorts"
        :total-count="lineups.length"
        :filtered-count="filteredLineups.length"
        :placeholder="$t('Søk etter brett på tittel, lag eller formasjon…')"
      />

      <div v-if="!filteredLineups.length" class="empty-state">{{ $t('Ingen brett samsvarer med søket ditt.') }}</div>

      <div v-else class="saved-quiz-list">
        <div v-for="l in pagedLineups" :key="l.id" class="saved-quiz-row">
          <div class="saved-quiz-info">
            <div class="saved-quiz-title">
              {{ l.title }}
              <span v-if="l.excludedFromBattle" class="tag" style="background:rgb(var(--coral-rgb) / 0.15); color:var(--coral); margin-left:6px;">{{ $t('Ikke i XI Battle') }}</span>
              <span v-if="l.entireCategoryPool" class="tag" style="background:rgb(var(--teal-rgb) / 0.15); color:var(--teal); margin-left:6px;">{{ $t('Automatisk utvalg') }}</span>
              <span v-if="l.canExpire" class="tag" style="background:rgb(var(--amber-rgb) / 0.15); color:var(--amber-ink); margin-left:6px;">{{ $t('Kan utløpe') }}</span>
            </div>
            <div class="saved-quiz-meta">
              {{ l.teamName }}<template v-if="l.opponentName"> {{ $t('mot') }} {{ l.opponentName }}</template>
              <template v-if="l.opponentName && l.scoreFor != null && l.scoreAgainst != null"> ({{ l.scoreFor }}-{{ l.scoreAgainst }})</template>
              · {{ l.formation }} · {{ $t('{0} liv¦{0} liv', [l.maxStrikes]) }} {{ $t('· uke') }} {{ l.weekStartDate }}
            </div>
          </div>
          <div style="display:flex; gap:8px;">
            <button class="btn btn-secondary btn-sm" @click="openEdit(l.id)">{{ $t('Rediger') }}</button>
            <button class="btn btn-secondary btn-sm" @click="duplicateLineup(l.id)">{{ $t('⧉ Dupliser') }}</button>
            <button class="btn btn-danger btn-sm" @click="requestDelete(l)">{{ $t('Slett') }}</button>
          </div>
        </div>
      </div>

      <Pagination v-model:page="lineupPage" :page-size="10" :total-items="filteredLineups.length" />
      </template>
    </template>

    <!-- Builder view -->
    <template v-else>
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; flex-wrap:wrap; gap:10px;">
        <h1 style="margin:0;">{{ editingLineupId ? $t('Rediger Starting XI-brett') : $t('Lag Starting XI-brett') }}</h1>
        <button class="btn btn-secondary btn-sm" @click="view = 'list'">{{ $t('← Tilbake til listen') }}</button>
      </div>

      <div v-if="error" class="banner error">{{ error }}</div>

      <div class="field">
        <label>{{ $t('Tittel') }}<input type="text" v-model="form.title" :placeholder="$t('f.eks. Community Shield 2014')" /></label>
      </div>

      <div class="field">
        <label>{{ $t('Turnering / sammenheng') }} <span class="picker-hint">{{ $t('valgfritt') }}</span><textarea v-model="form.competition" :placeholder="$t('f.eks. Arsenals åpningsdags-XI sesongen etter at de vant FA-cupen.')"></textarea></label>
      </div>

      <div class="field" style="display:flex; gap:16px; flex-wrap:wrap;">
        <div style="flex:1; min-width:160px;">
          <label>{{ $t('Kampdato') }} <span class="picker-hint">{{ $t('valgfritt') }}</span><input type="date" v-model="form.matchDate" /></label>
        </div>
        <div style="flex:1; min-width:160px;">
          <label>{{ $t('Startdato for uken') }}<input type="date" v-model="form.weekStartDate" /></label>
          <p v-if="weekConflict" style="margin:6px 0 0; color:var(--coral); font-size:0.82rem;">
            ⚠ '{{ weekConflict.title }}{{ $t('\' bruker allerede denne uken.') }}
          </p>
        </div>
        <div style="flex:1; min-width:140px;">
          <label>{{ $t('Maks liv') }}<input type="number" min="1" max="20" v-model.number="form.maxStrikes" /></label>
        </div>
      </div>

      <div class="field" style="display:flex; gap:16px; flex-wrap:wrap;">
        <div style="flex:1; min-width:220px;">
          <ClubCrestField v-model:name="form.teamName" v-model:crest-url="form.teamCrestUrl" :label="$t('Lag (laget som gjettes)')" :placeholder="$t('f.eks. Arsenal')" />
        </div>
        <div style="flex:1; min-width:220px;">
          <ClubCrestField v-if="!noOpponent" v-model:name="form.opponentName" v-model:crest-url="form.opponentCrestUrl" :label="$t('Motstander')" :hint="$t('bare som sammenheng, kan aldri gjettes')" :placeholder="$t('f.eks. Man City')" />
          <label class="xi-no-opponent" :class="{ 'is-alone': noOpponent }">
            <input type="checkbox" v-model="noOpponent" />
            <span>{{ $t('Ingen motstander') }} <span class="picker-hint">{{ $t('f.eks. mest brukte XI gjennom en sesong - da vises bare laget, uten resultat') }}</span></span>
          </label>
        </div>
      </div>

      <div v-if="!noOpponent" class="field" style="display:flex; gap:16px; flex-wrap:wrap;">
        <div style="flex:1; min-width:140px;">
          <label>{{ form.teamName || $t('Lag') }} {{ $t('mål') }}<input type="number" min="0" v-model.number="form.scoreFor" /></label>
        </div>
        <div style="flex:1; min-width:140px;">
          <label>{{ form.opponentName || $t('Motstander') }} {{ $t('mål') }}<input type="number" min="0" v-model.number="form.scoreAgainst" /></label>
        </div>
      </div>

      <div class="field">
        <label>{{ $t('Formasjon') }} <span class="picker-hint">{{ $t('bestemmer de 11 plassene på banen under') }}</span></label>
        <div class="language-row">
          <button
            v-for="f in FORMATION_NAMES"
            :key="f"
            type="button"
            class="language-btn"
            :class="{ active: form.formation === f }"
            @click="changeFormation(f)"
          >{{ f }}</button>
        </div>
      </div>

      <div class="field">
        <label style="display:flex; align-items:center; gap:8px; text-transform:none; font-weight:600;">
          <input type="checkbox" v-model="form.excludedFromBattle" style="width:auto;" />
          {{ $t('Utelat fra XI Battle') }}
        </label>
        <p class="page-subtitle" style="margin-top:4px;">
          {{ $t('Bruk dette når et bretts tropp må rettes - det kan fortsatt spilles alene, men slutter å tilbys i XI Battles tilfeldige eller manuelle valg.') }}
        </p>
      </div>

      <div class="field option-card">
        <input type="checkbox" id="canExpire" v-model="form.canExpire" style="width:auto; margin-top:3px;" />
        <label for="canExpire" style="margin:0; text-transform:none; font-weight:400;">
          {{ $t('Kan utløpe') }}
          <div style="color:var(--text-dim); font-size:0.8rem; font-weight:400; margin-top:2px;">
            {{ $t('f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta.§AdminLineupsViewT') }}
          </div>
        </label>
      </div>

      <div class="field">
        <label>{{ $t('Draktfarger') }} <span class="picker-hint">{{ $t('keeperen vises alltid med en annen drakt enn utespillerne') }}</span></label>
        <div style="display:flex; gap:20px; flex-wrap:wrap; align-items:center;">
          <label style="display:flex; align-items:center; gap:8px; text-transform:none; font-weight:400; margin:0;">
            <input type="color" v-model="form.kitColor" style="width:44px; height:32px; padding:2px; cursor:pointer;" />
            {{ $t('Utespillerdrakt') }}
          </label>
          <label style="display:flex; align-items:center; gap:8px; text-transform:none; font-weight:400; margin:0;">
            <input type="color" v-model="form.goalkeeperKitColor" style="width:44px; height:32px; padding:2px; cursor:pointer;" />
            {{ $t('Keeperdrakt') }}
          </label>
        </div>
      </div>

      <div class="field">
        <label style="display:flex; align-items:center; gap:8px; text-transform:none; font-weight:600;">
          <input type="checkbox" v-model="form.entireCategoryPool" style="width:auto;" @change="onEntireCategoryToggle" />
          {{ $t('Bruk alle emner i "Football" som utvalg') }}
        </label>
        <p class="page-subtitle" style="margin-top:4px;">
          {{ $t('Alle emner i denne kategorien kan gjettes automatisk, inkludert de som legges til senere - ingenting å importere på nytt. Du velger fortsatt hvilke som er de riktige startspillerne under.') }}
        </p>
      </div>

      <div class="field">
        <label>{{ $t('Kandidatutvalg') }} <span class="picker-hint">{{ form.entireCategoryPool ? $t('velg de riktige startspillerne - alle fotballemner kan gjettes') : $t('alle som kan gjettes på dette brettet - riktige og avledere') }}</span></label>

        <input type="text" v-model="athleteSearchTerm" :placeholder="$t('Søk etter fotballemner på navn…')" style="width:100%; margin-bottom:10px;" />

        <template v-if="!form.entireCategoryPool">
        <div v-if="poolsForFootball.length" style="margin-bottom:10px;">
          <label style="font-size:0.85rem; color:var(--text-dim); text-transform:none; font-weight:400;">
            {{ $t('...eller importer fra et lagret utvalg') }}
          </label>
          <div style="display:flex; gap:8px; margin-top:6px; flex-wrap:wrap;">
            <select v-model="selectedPoolId" style="flex:1; min-width:200px;">
              <option :value="null">{{ $t('Velg et utvalg…') }}</option>
              <option v-for="p in poolsForFootball" :key="p.id" :value="p.id">{{ p.name }} ({{ p.memberCount }})</option>
            </select>
            <button class="btn btn-secondary btn-sm" :disabled="!selectedPoolId" @click="importFromPool">
              {{ $t('+ Importer utvalg') }}
            </button>
          </div>
        </div>

        <div style="margin-bottom:10px;">
          <button class="btn btn-secondary btn-sm" :disabled="importingAll" @click="importAllInCategory">
            {{ importingAll ? $t('Importerer…') : $t('+ Importer alle emner i "Football"') }}
          </button>
        </div>
        </template>

        <div v-if="athleteSearchResults.length" class="guess-results" style="margin-bottom:10px;">
          <button v-for="a in athleteSearchResults" :key="a.id" class="guess-result-row" @click="addCandidate(a, form.entireCategoryPool)">
            {{ a.name }} <span style="color:var(--text-dim); font-size:0.85rem;">{{ a.team }}</span>
          </button>
        </div>

        <div v-if="!candidates.length" class="empty-state" style="padding:20px;">
          {{ form.entireCategoryPool ? $t('Ingen startspillere valgt ennå - søk over for å markere hvem som er riktig.') : $t('Ingen emner lagt til ennå - søk over, eller importer et lagret utvalg.') }}
        </div>

        <div v-else>
          <input
            type="text"
            v-model="candidateFilterTerm"
            :placeholder="$t('Finn noen som allerede er lagt til…')"
            class="search-input"
            style="margin-bottom:12px;"
          />

          <div v-if="!filteredCandidates.length" class="empty-state" style="padding:20px;">
            {{ $t('Ingen som er lagt til samsvarer med "') }}{{ candidateFilterTerm }}".
          </div>

          <template v-else>
          <div v-for="c in pagedCandidates" :key="c.athleteId" class="candidate-row">
            <label v-if="!form.entireCategoryPool" style="display:flex; align-items:center; gap:8px; text-transform:none; font-weight:600; margin:0;">
              <input type="checkbox" v-model="c.correct" style="width:auto;" @change="onCorrectToggle(c)" />
              {{ c.name }} <span style="color:var(--text-dim); font-weight:400; font-size:0.85rem;">{{ c.team }}</span>
            </label>
            <div v-else style="display:flex; align-items:center; gap:8px; font-weight:600;">
              {{ c.name }} <span style="color:var(--text-dim); font-weight:400; font-size:0.85rem;">{{ c.team }}</span>
            </div>
            <div v-if="c.correct" style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
              <input type="number" v-model.number="c.shirtNumber" :placeholder="$t('Nr.')" style="width:70px;" min="1" max="99" />
              <select v-model.number="c.slotIndex" style="width:130px;">
                <option :value="null">{{ $t('Plass…') }}</option>
                <option v-for="(label, idx) in slotLabels(form.formation)" :key="idx" :value="idx" :disabled="slotTaken(idx, c)">
                  {{ label }}
                </option>
              </select>
              <label style="display:flex; align-items:center; gap:6px; text-transform:none; font-weight:400; font-size:0.82rem; color:var(--text-dim); margin:0;">
                <input type="checkbox" v-model="c.captain" style="width:auto;" />
                {{ $t('Kaptein') }}
              </label>
            </div>
            <button class="btn btn-secondary btn-sm" @click="openEditAthlete(c)">{{ $t('Rediger') }}</button>
            <button class="btn btn-danger btn-sm" @click="removeCandidate(c)">✕</button>
          </div>

          <Pagination v-model:page="candidatePage" :page-size="CANDIDATE_PAGE_SIZE" :total-items="filteredCandidates.length" />
          </template>
        </div>
      </div>

      <TranslationEditor ref="translationEditor" type="LINEUP" :entity-id="editingLineupId" />

      <div style="display:flex; gap:10px; flex-wrap:wrap;">
        <button class="btn btn-secondary" :disabled="filledSlotCount === 0" @click="showPreview = true">
          {{ $t('Forhåndsvisning (') }}{{ filledSlotCount }}/{{ requiredSlotCount }} {{ $t('plasser)') }}
        </button>
        <button v-if="editingLineupId" class="btn btn-secondary" @click="duplicateAsNewVersion">
          {{ $t('⧉ Dupliser som ny versjon') }}
        </button>
        <button class="btn btn-primary" :disabled="saving" @click="saveLineup">
          {{ saving ? $t('Lagrer…') : $t('Lagre brett') }}
        </button>
      </div>
    </template>

    <div v-if="showPreview" class="modal-backdrop" @click.self="showPreview = false">
      <div class="modal" style="max-width:640px;">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:4px;">
          <h2 style="margin:0;">{{ form.title || $t('Brett uten tittel') }}</h2>
          <button class="btn btn-secondary btn-sm" @click="showPreview = false">{{ $t('Lukk§AdminLineupsViewT') }}</button>
        </div>
        <p class="page-subtitle" style="margin-top:0;">{{ $t('Alt vist avslørt, for en rask sjekk av at drakter og plasser ser riktige ut.') }}</p>

        <div class="pitch-scoreline" v-if="form.teamName || form.opponentName">
          <div class="pitch-scoreline-team">
            <img v-if="form.teamCrestUrl" :src="form.teamCrestUrl" alt="" class="pitch-scoreline-crest" />
            <span>{{ form.teamName || $t('Lag') }}</span>
          </div>
          <!-- no opponent (e.g. a season's most-used XI): just the team -->
          <template v-if="!noOpponent">
            <div v-if="form.scoreFor != null && form.scoreAgainst != null" class="pitch-scoreline-score">
              <span>{{ form.scoreFor }}</span><span class="dash">-</span><span>{{ form.scoreAgainst }}</span>
            </div>
            <div v-else class="pitch-scoreline-vs">{{ $t('mot') }}</div>
            <div class="pitch-scoreline-team away">
              <img v-if="form.opponentCrestUrl" :src="form.opponentCrestUrl" alt="" class="pitch-scoreline-crest" />
              <span>{{ form.opponentName || $t('Motstander') }}</span>
            </div>
          </template>
        </div>

        <div class="pitch">
          <PitchMarkings />
          <div v-for="(row, ri) in previewRows" :key="ri" class="pitch-row" :class="`pitch-row--${row.kind}`">
            <div v-for="slot in row.items" :key="slot.slotIndex" class="pitch-slot">
              <div class="pitch-shirt" :class="{ goalkeeper: slot.slotIndex === 0 }" :style="shirtStyle(slot.slotIndex)">
                <span class="pitch-shirt-sleeve left"></span>
                <span class="pitch-shirt-sleeve right"></span>
                <span class="pitch-shirt-collar"></span>
                {{ slot.shirtNumber ?? '?' }}
                <span v-if="slot.captain" class="pitch-shirt-captain">C</span>
              </div>
              <div class="pitch-slot-name">{{ slot.name || $t('(tom)') }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <AthleteFormModal
      v-if="editingAthleteForModal"
      :athlete="editingAthleteForModal"
      @close="editingAthleteForModal = null"
      @saved="onAthleteEdited"
    />

    <ConfirmModal
      v-if="pendingDelete"
      :title="$t('Slette dette Starting XI-brettet?')"
      :message="$t('«{0}» og alles fremgang på det fjernes for godt.', [pendingDelete.title])"
      @confirm="doDelete"
      @cancel="pendingDelete = null"
    />
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import TranslationEditor from '../components/TranslationEditor.vue'
import { t as _t } from '../i18n'
import ClubCrestField from '../components/ClubCrestField.vue'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import ConfirmModal from '../components/ConfirmModal.vue'
import AthleteFormModal from '../components/AthleteFormModal.vue'
import Pagination from '../components/Pagination.vue'
import BoardListToolbar from '../components/BoardListToolbar.vue'
import { useBoardList, valueFilter, flagFilter, translationFilter } from '../composables/useBoardList'
import PitchMarkings from '../components/PitchMarkings.vue'
import { readableTextColor } from '../constants'
import { FORMATION_NAMES, slotLabels, slotCount, displayRowsFor } from '../services/formations'

const FOOTBALL_CATEGORY = 'Football'
const DEFAULT_KIT_COLOR = '#d92332'
const DEFAULT_GK_KIT_COLOR = '#f2c230'

const view = ref('list')
const lineups = ref([])
const loading = ref(true)

// Search / sort / paginate the board list.
const {
  searchTerm, sortKey, sortDir, page: lineupPage,
  filtered: filteredLineups, paged: pagedLineups, sorts: lineupSorts,
  filterValues, filterOptions
} = useBoardList(lineups, {
  filters: [
    valueFilter('competition', _t('Turnering'), l => l.competition),
    valueFilter('team', _t('Lag'), l => l.teamName),
    valueFilter('formation', _t('Formasjon'), l => l.formation),
    flagFilter('marks', _t('Merking'), [
      { value: 'expire', label: _t('Kan utløpe'), test: l => !!l.canExpire },
      { value: 'excluded', label: _t('Ikke i XI Battle'), test: l => !!l.excludedFromBattle },
      { value: 'auto', label: _t('Automatisk utvalg'), test: l => !!l.entireCategoryPool }
    ]),
    translationFilter('LINEUP')
  ],
  pageSize: 10,
  searchFields: [l => l.title, l => l.teamName, l => l.opponentName, l => l.formation],
  sorts: [
    { key: 'week', label: _t('Uke'), accessor: l => l.weekStartDate, dir: 'desc' },
    { key: 'title', label: _t('Tittel'), accessor: l => l.title },
    { key: 'team', label: _t('Lag'), accessor: l => l.teamName },
    { key: 'formation', label: _t('Formasjon'), accessor: l => l.formation }
  ]
})
const error = ref('')
const saving = ref(false)
const pendingDelete = ref(null)
const editingAthleteForModal = ref(null)
const editingLineupId = ref(null)
const translationEditor = ref(null)

// Same reasoning as AdminGridsView's weekConflict - the native date picker
// can't show which weeks are already spoken for, so this flags a collision
// as soon as one is picked instead of only after "Save board" round-trips to
// the server and back with an error. Only one Starting XI board is allowed
// per week now (see LineupAdminService.validateDateNotTaken). Excludes
// whichever board is currently being edited, so editing one doesn't flag its
// own existing date as a conflict with itself.
const weekConflict = computed(() =>
  lineups.value.find(l => l.id !== editingLineupId.value && l.weekStartDate === form.weekStartDate) || null
)

const showPreview = ref(false)

const form = reactive({
  title: '', competition: '', matchDate: '', weekStartDate: '', formation: '4-3-3',
  teamName: '', teamCrestUrl: '', opponentName: '', opponentCrestUrl: '',
  scoreFor: null, scoreAgainst: null, maxStrikes: 5, excludedFromBattle: false, canExpire: false,
  kitColor: DEFAULT_KIT_COLOR, goalkeeperKitColor: DEFAULT_GK_KIT_COLOR, entireCategoryPool: false
})
// a board with no single match behind it (e.g. a season's most-used XI) - only the team is shown
const noOpponent = ref(false)
const candidates = ref([])
const athleteSearchTerm = ref('')
const athleteSearchResults = ref([])

const athletePools = ref([])
const selectedPoolId = ref(null)
const linkedPoolIds = ref([]) // pools imported from during this session - sent on save
const poolsForFootball = computed(() => athletePools.value.filter(p => p.sport === FOOTBALL_CATEGORY))

const CANDIDATE_PAGE_SIZE = 25
const candidatePage = ref(1)
const candidateFilterTerm = ref('')
const filteredCandidates = computed(() => {
  const term = candidateFilterTerm.value.trim().toLowerCase()
  if (!term) return candidateDisplayOrder.value
  return candidateDisplayOrder.value.filter(c => c.name.toLowerCase().includes(term))
})
watch(candidateFilterTerm, () => { candidatePage.value = 1 })
const pagedCandidates = computed(() => {
  const start = (candidatePage.value - 1) * CANDIDATE_PAGE_SIZE
  return filteredCandidates.value.slice(start, start + CANDIDATE_PAGE_SIZE)
})

// For the editable candidate list specifically: correct answers (the actual
// starting XI) first, then everyone else - makes it easy to find and adjust
// the answers that matter most instead of hunting for them among decoys.
//
// This is a frozen snapshot, not a live computed - rebuilt explicitly when
// candidates are loaded/added/removed, deliberately NOT reactive to checking
// a candidate's own "correct" box. Otherwise a row would jump to a different
// spot in the list the moment you checked the very box you just clicked.
const candidateDisplayOrder = ref([])

function rebuildCandidateDisplayOrder() {
  const correct = candidates.value.filter(c => c.correct)
  const notCorrect = candidates.value.filter(c => !c.correct)
  candidateDisplayOrder.value = [...correct, ...notCorrect]
}

// Slot 0 is always the goalkeeper (see formations.js) - this is what lets the
// pitch render the keeper in a different kit without needing a dedicated
// "isGoalkeeper" field anywhere in the data model.
function shirtStyle(slotIndex) {
  const color = slotIndex === 0 ? (form.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR) : (form.kitColor || DEFAULT_KIT_COLOR)
  return { '--kit-color': color, '--kit-text': readableTextColor(color) }
}

const requiredSlotCount = computed(() => slotCount(form.formation))
const filledSlotCount = computed(() => candidates.value.filter(c => c.correct && c.slotIndex != null).length)

const previewRows = computed(() => {
  const filled = candidates.value
    .filter(c => c.correct && c.slotIndex != null)
    .map(c => ({ slotIndex: c.slotIndex, shirtNumber: c.shirtNumber, captain: c.captain, name: c.name }))
  return displayRowsFor(form.formation, filled)
})

onMounted(() => {
  loadLineups()
  loadAthletePools()
})

async function loadLineups() {
  loading.value = true
  error.value = ''
  try {
    lineups.value = await api.adminListLineups()
  } catch (e) {
    error.value = _t('Kunne ikke laste Starting XI-brett.')
  } finally {
    loading.value = false
  }
}

async function loadAthletePools() {
  try {
    athletePools.value = await api.adminListAthletePools()
  } catch (e) {
    // non-critical - the pool dropdown just stays empty
  }
}

let searchDebounce = null
watch(athleteSearchTerm, (val) => {
  clearTimeout(searchDebounce)
  if (!val || val.trim().length < 2) {
    athleteSearchResults.value = []
    return
  }
  searchDebounce = setTimeout(async () => {
    try {
      athleteSearchResults.value = await api.adminSearchAthletes({ sport: FOOTBALL_CATEGORY, name: val })
    } catch (e) {
      // non-critical - the search box just stays empty
    }
  }, 250)
})

function addCandidate(athlete, correct = false) {
  if (candidates.value.some(c => c.athleteId === athlete.id)) return
  candidates.value.push({
    athleteId: athlete.id, name: athlete.name, team: athlete.team, photoUrl: athlete.photoUrl,
    additionalPhotos: athlete.additionalPhotos || [],
    additionalDescriptions: athlete.additionalDescriptions || [],
    correct, shirtNumber: null, slotIndex: null, captain: false
  })
  athleteSearchTerm.value = ''
  athleteSearchResults.value = []
  rebuildCandidateDisplayOrder()
}

// When switching into "entire category" mode, decoy-only rows carry no
// data of their own (no assigned slot/shirt) and would otherwise sit in
// local state pointlessly, matching AdminGridsView's same toggle handler.
function onEntireCategoryToggle() {
  if (form.entireCategoryPool) {
    candidates.value = candidates.value.filter(c => c.correct)
    rebuildCandidateDisplayOrder()
  }
}

// For adding many at once (pool import, whole-category import) - same
// reasoning as AdminGridsView's addCandidatesBulk.
function addCandidatesBulk(athleteList) {
  const existingIds = new Set(candidates.value.map(c => c.athleteId))
  let added = 0
  for (const athlete of athleteList) {
    if (existingIds.has(athlete.id)) continue
    existingIds.add(athlete.id)
    candidates.value.push({
      athleteId: athlete.id, name: athlete.name, team: athlete.team, photoUrl: athlete.photoUrl,
      additionalPhotos: athlete.additionalPhotos || [],
      additionalDescriptions: athlete.additionalDescriptions || [],
      correct: false, shirtNumber: null, slotIndex: null, captain: false
    })
    added++
  }
  rebuildCandidateDisplayOrder()
  return added
}

function openEditAthlete(c) {
  editingAthleteForModal.value = {
    id: c.athleteId, name: c.name, sport: FOOTBALL_CATEGORY, team: c.team,
    photoUrl: c.photoUrl, additionalPhotos: c.additionalPhotos || [],
    additionalDescriptions: c.additionalDescriptions || []
  }
}

function onAthleteEdited(saved) {
  editingAthleteForModal.value = null
  const c = candidates.value.find(c => c.athleteId === saved.id)
  if (c) {
    c.name = saved.name
    c.team = saved.team
    c.photoUrl = saved.photoUrl
    c.additionalPhotos = saved.additionalPhotos || []
    c.additionalDescriptions = saved.additionalDescriptions || []
  }
  toast.show(_t('Emnet er oppdatert.'))
}

async function importFromPool() {
  if (!selectedPoolId.value) return
  error.value = ''
  try {
    const pool = await api.adminGetAthletePool(selectedPoolId.value)
    const added = addCandidatesBulk(pool.members)
    if (!linkedPoolIds.value.includes(pool.id)) linkedPoolIds.value.push(pool.id)
    toast.show(_t('Importerte {0} emne(r) fra "{1}". Dette brettet får nå automatisk nye medlemmer som legges til i det utvalget senere.', [added, pool.name]))
    selectedPoolId.value = null
  } catch (e) {
    error.value = _t('Kunne ikke importere utvalget.')
  }
}

const importingAll = ref(false)
async function importAllInCategory() {
  error.value = ''
  importingAll.value = true
  try {
    const all = await api.adminSearchAthletes({ sport: FOOTBALL_CATEGORY })
    const added = addCandidatesBulk(all)
    toast.show(_t('Importerte {0} emne(r) fra "Football" ({1} var allerede lagt til).', [added, all.length - added]))
  } catch (e) {
    error.value = _t('Kunne ikke importere emner for den kategorien.')
  } finally {
    importingAll.value = false
  }
}

function removeCandidate(c) {
  candidates.value = candidates.value.filter(x => x !== c)
  const maxPage = Math.max(1, Math.ceil(candidates.value.length / CANDIDATE_PAGE_SIZE))
  if (candidatePage.value > maxPage) candidatePage.value = maxPage
  rebuildCandidateDisplayOrder()
}

// Unchecking "correct" drops this candidate back to decoy-only - clear the
// slot assignment so it doesn't silently linger and get resurrected if the
// admin re-checks it later expecting a blank slate.
function onCorrectToggle(c) {
  if (!c.correct) {
    c.shirtNumber = null
    c.slotIndex = null
    c.captain = false
  }
}

function slotTaken(idx, forCandidate) {
  return candidates.value.some(c => c !== forCandidate && c.correct && c.slotIndex === idx)
}

// Changing formation can leave previously-assigned slots out of range (e.g.
// switching from 4-3-3's 11 slots down to nothing smaller - all formations
// here are 11 slots, but a slot's *meaning* changes) - clearing every
// assignment avoids two starters silently ending up in mismatched positions.
function changeFormation(f) {
  if (f === form.formation) return
  form.formation = f
  candidates.value.forEach(c => { c.slotIndex = null })
}

function resetForm() {
  form.title = ''
  form.competition = ''
  form.matchDate = ''
  form.weekStartDate = ''
  form.formation = '4-3-3'
  form.teamName = ''
  form.teamCrestUrl = ''
  form.opponentName = ''
  form.opponentCrestUrl = ''
  form.scoreFor = null
  form.scoreAgainst = null
  noOpponent.value = false
  form.maxStrikes = 5
  form.excludedFromBattle = false
  form.canExpire = false
  form.kitColor = DEFAULT_KIT_COLOR
  form.goalkeeperKitColor = DEFAULT_GK_KIT_COLOR
  form.entireCategoryPool = false
  candidates.value = []
  candidatePage.value = 1
  candidateFilterTerm.value = ''
  athleteSearchTerm.value = ''
  athleteSearchResults.value = []
  selectedPoolId.value = null
  linkedPoolIds.value = []
  loadAthletePools()
  rebuildCandidateDisplayOrder()
}

function openCreate() {
  resetForm()
  editingLineupId.value = null
  view.value = 'builder'
}

async function openEdit(id) {
  error.value = ''
  linkedPoolIds.value = []
  try {
    const detail = await api.adminGetLineup(id)
    form.title = detail.title
    form.competition = detail.competition || ''
    form.matchDate = detail.matchDate || ''
    form.weekStartDate = detail.weekStartDate
    form.formation = detail.formation
    form.teamName = detail.teamName
    form.teamCrestUrl = detail.teamCrestUrl || ''
    form.opponentName = detail.opponentName || ''
    noOpponent.value = !form.opponentName
    form.opponentCrestUrl = detail.opponentCrestUrl || ''
    form.scoreFor = detail.scoreFor
    form.scoreAgainst = detail.scoreAgainst
    form.maxStrikes = detail.maxStrikes
    form.excludedFromBattle = detail.excludedFromBattle
    form.canExpire = detail.canExpire || false
    form.kitColor = detail.kitColor || DEFAULT_KIT_COLOR
    form.goalkeeperKitColor = detail.goalkeeperKitColor || DEFAULT_GK_KIT_COLOR
    form.entireCategoryPool = detail.entireCategoryPool || false

    const entryByAthleteId = new Map(detail.entries.map(e => [e.athlete.id, e]))
    const sourceList = form.entireCategoryPool ? detail.entries.map(e => e.athlete) : detail.candidates
    candidates.value = sourceList.map(a => {
      const entry = entryByAthleteId.get(a.id)
      return {
        athleteId: a.id, name: a.name, team: a.team, photoUrl: a.photoUrl,
        additionalPhotos: a.additionalPhotos || [],
        additionalDescriptions: a.additionalDescriptions || [],
        correct: !!entry,
        shirtNumber: entry?.shirtNumber ?? null,
        slotIndex: entry?.slotIndex ?? null,
        captain: entry?.captain ?? false
      }
    })
    candidatePage.value = 1
    candidateFilterTerm.value = ''

    editingLineupId.value = id
    view.value = 'builder'
    loadAthletePools()
    rebuildCandidateDisplayOrder()
  } catch (e) {
    error.value = _t('Kunne ikke laste brettet.')
  }
}

// One-click duplicate straight from the list - loads the board into the
// builder exactly like Edit would, then immediately detaches it into a new
// unsaved copy via duplicateAsNewVersion, so there's no need to open Edit
// first just to reach the button at the bottom of the builder.
async function duplicateLineup(id) {
  await openEdit(id)
  if (editingLineupId.value === id) duplicateAsNewVersion()
}

// Keeps every current form field and candidate/entry exactly as-is - only
// clearing the editing id, so the next save creates a brand new board via
// POST instead of overwriting the original via PUT. The original stays
// completely untouched until this copy is saved.
function duplicateAsNewVersion() {
  editingLineupId.value = null
  form.title = form.title + _t(' (oppdatert)')
  form.excludedFromBattle = false
  toast.show(_t('Du redigerer nå en ny duplikat - det opprinnelige brettet er urørt. Husk å lagre denne kopien.'))
}

async function saveLineup() {
  error.value = ''
  if (!form.title.trim() || !form.weekStartDate) {
    error.value = _t('Tittel og startdato for uken må fylles ut.')
    return
  }
  if (!form.teamName.trim()) {
    error.value = _t('Laget må fylles ut.')
    return
  }
  if (!noOpponent.value && !form.opponentName.trim()) {
    error.value = _t('Fyll ut motstanderen, eller kryss av for «Ingen motstander».')
    return
  }
  const entries = candidates.value.filter(c => c.correct)
  if (entries.length !== requiredSlotCount.value) {
    error.value = _t('{0} trenger nøyaktig {1} riktige startspillere - for øyeblikket {2}.', [form.formation, requiredSlotCount.value, entries.length])
    return
  }
  if (entries.some(c => !c.shirtNumber || c.slotIndex == null)) {
    error.value = _t('Hver startspiller trenger både draktnummer og en plass i formasjonen.')
    return
  }

  const payload = {
    title: form.title,
    competition: form.competition,
    matchDate: form.matchDate || null,
    weekStartDate: form.weekStartDate,
    formation: form.formation,
    teamName: form.teamName,
    teamCrestUrl: form.teamCrestUrl || null,
    // no opponent: the server stores an empty name and drops the crest and score
    opponentName: noOpponent.value ? '' : form.opponentName,
    opponentCrestUrl: noOpponent.value ? null : (form.opponentCrestUrl || null),
    scoreFor: noOpponent.value ? null : form.scoreFor,
    scoreAgainst: noOpponent.value ? null : form.scoreAgainst,
    maxStrikes: form.maxStrikes,
    excludedFromBattle: form.excludedFromBattle,
    canExpire: form.canExpire,
    kitColor: form.kitColor,
    goalkeeperKitColor: form.goalkeeperKitColor,
    entireCategoryPool: form.entireCategoryPool,
    candidateAthleteIds: form.entireCategoryPool ? [] : candidates.value.map(c => c.athleteId),
    entries: entries.map(c => ({
      athleteId: c.athleteId, shirtNumber: c.shirtNumber, slotIndex: c.slotIndex, captain: c.captain
    })),
    linkedPoolIds: linkedPoolIds.value
  }

  saving.value = true
  try {
    let savedId = editingLineupId.value
    if (editingLineupId.value) {
      await api.adminUpdateLineup(editingLineupId.value, payload)
    } else {
      savedId = (await api.adminCreateLineup(payload)).id
    }
    await translationEditor.value?.flush(savedId)
    toast.show(_t('Starting XI-brettet er lagret.'))
    view.value = 'list'
    loadLineups()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre dette brettet.')
  } finally {
    saving.value = false
  }
}

function requestDelete(l) {
  pendingDelete.value = l
}

async function doDelete() {
  const l = pendingDelete.value
  pendingDelete.value = null
  error.value = ''
  try {
    await api.adminDeleteLineup(l.id)
    toast.show(_t('Brettet er slettet.'))
    loadLineups()
  } catch (e) {
    error.value = _t('Kunne ikke slette brettet.')
  }
}
</script>

<style scoped>
.xi-no-opponent { display: flex; align-items: flex-start; gap: 8px; margin-top: 8px; text-transform: none; letter-spacing: normal; font-weight: 600; cursor: pointer; }
.xi-no-opponent.is-alone { margin-top: 28px; }
.xi-no-opponent input { width: auto; margin-top: 3px; }
.xi-no-opponent .picker-hint { display: block; font-weight: 400; }
</style>
