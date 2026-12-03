<template>
  <div>
    <header class="admin-head">
      <div>
        <span class="dq-eyebrow">{{ $t('Innhold') }}</span>
        <h1 class="dq-title">{{ $t('Emner') }}</h1>
        <p class="dq-sub">{{ $t('Hvem eller hva et grid handler om - personer, filmer, land, hva som helst - brukt til å bygge kandidatutvalg for ukens grid.') }}</p>
      </div>
      <div class="admin-head-actions">
        <button class="btn btn-secondary" @click="downloadCsv">{{ $t('Last ned CSV') }}</button>
        <button class="btn btn-secondary" @click="triggerFilePicker">{{ $t('Importer CSV') }}</button>
        <button class="btn btn-primary" @click="openCreate">{{ $t('+ Legg til emne') }}</button>
      </div>
      <input ref="fileInput" type="file" accept=".csv,text/csv" style="display:none;" @change="onFileSelected" />
    </header>

    <div v-if="error" class="banner error">{{ error }}</div>

    <div class="filter-bar">
      <div class="field" style="margin-bottom:0; flex:2; min-width:200px;">
        <label>{{ $t('Søk') }}<input type="text" v-model="searchText" :placeholder="$t('Søk etter navn eller gruppe…')" /></label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Kategori') }}
          <select v-model="sportFilter">
            <option value="ALL">{{ $t('Alle kategorier') }}</option>
            <option v-for="s in gridCategories.categories.value" :key="s" :value="s">{{ s }}</option>
          </select>
        </label>
      </div>
      <div class="field" style="margin-bottom:0; flex:1; min-width:160px;">
        <label>{{ $t('Norsk navn') }}
          <select v-model="nameNoFilter">
            <option value="ALL">{{ $t('Alle') }}</option>
            <option value="MISSING">{{ $t('Uten eget norsk navn') }}</option>
            <option value="SET">{{ $t('Med eget norsk navn') }}</option>
          </select>
        </label>
      </div>
    </div>

    <LoadingSkeleton v-if="loading" />

    <div v-else-if="!athletes.length" class="empty-state friendly">
      {{ $t('Ingen emner ennå. Legg til noen her før du lager et ukentlig grid.') }}
    </div>

    <div v-else-if="!filteredAthletes.length" class="empty-state">{{ $t('Ingen emner samsvarer med disse filtrene.') }}</div>

    <div v-else class="table-scroll">
      <table class="table">
        <thead>
          <tr>
            <th>{{ $t('Bilde') }}</th>
            <th>{{ $t('Navn') }}</th>
            <th>{{ $t('Kategori') }}</th>
            <th>{{ $t('Gruppe') }}</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in pagedAthletes" :key="a.id">
            <td>
              <img v-if="a.photoUrl" :src="a.photoUrl" alt="" class="club-logo-thumb" />
              <span v-else class="photo-thumb-placeholder" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><path d="M21 15l-5-5L5 21"/></svg>
              </span>
            </td>
            <td>
              {{ a.name }}
              <span v-if="a.nameNo" class="athlete-name-no" :title="$t('Norsk navn')">{{ $t('Norsk: {0}', [a.nameNo]) }}</span>
            </td>
            <td>{{ sportLabel(a.sport) }}</td>
            <td>{{ a.team }}</td>
            <td style="white-space:nowrap;">
              <button class="btn btn-secondary btn-sm" @click="openEdit(a)">{{ $t('Rediger') }}</button>
              <button class="btn btn-danger btn-sm" style="margin-left:6px;" @click="requestDelete(a)">{{ $t('Slett') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <Pagination v-model:page="page" :page-size="PAGE_SIZE" :total-items="filteredAthletes.length" />
    </div>

    <AthleteFormModal
      v-if="showModal"
      :athlete="editingAthlete"
      @close="showModal = false"
      @saved="onSaved"
    />

    <ConfirmModal
      v-if="pendingDelete"
      :title="$t('Slette dette emnet?')"
      :message="$t('«{0}» fjernes fra oversikten.', [pendingDelete.name])"
      @confirm="doDelete"
      @cancel="pendingDelete = null"
    />

    <div v-if="pendingUsage" class="modal-backdrop" @click.self="pendingUsage = null">
      <div class="modal">
        <h2 style="margin-top:0;">'{{ pendingUsage.athlete.name }}{{ $t('\' brukes i') }} {{ pendingUsage.usage.length }} {{ $t('quiz(er)') }}</h2>
        <p class="page-subtitle" style="margin-top:0;">
          {{ $t('Å slette dette emnet fjerner det først fra hver quiz som er listet under.') }}
        </p>
        <ul style="margin:0 0 16px; padding-left:20px; line-height:1.8;">
          <li v-for="(u, idx) in pendingUsage.usage" :key="u.gameType + '-' + u.id + '-' + idx">
            <span class="tag" style="background:rgb(var(--fg-rgb) / 0.08);">{{ u.gameType }}</span>
            {{ u.title }}
            <span v-if="u.isCorrectAnswer" style="color:var(--coral); font-weight:600;"> {{ $t('- et riktig svar her, ikke bare en avleder') }}</span>
          </li>
        </ul>
        <p v-if="pendingUsage.usage.some(u => u.isCorrectAnswer)" style="color:var(--coral); font-size:0.9rem;">
          {{ $t('For quizene som er markert over, endrer dette faktisk fasiten til den quizen - også for alle som allerede har spilt den. Hvis en quiz skal forbli akkurat som den er, bør du vurdere å duplisere den som en ny versjon og redigere kopien i stedet, i stedet for å slette dette emnet direkte.') }}
        </p>
        <div style="display:flex; gap:10px; justify-content:flex-end;">
          <button class="btn btn-secondary" @click="pendingUsage = null">{{ $t('Avbryt') }}</button>
          <button class="btn btn-danger" @click="confirmForceDelete">{{ $t('Fjern fra disse quizene og slett') }}</button>
        </div>
      </div>
    </div>

    <div v-if="showImportPreview" class="modal-backdrop" @click.self="closeImportPreview">
      <div class="modal" style="max-width:640px;">
        <h2 style="margin-top:0;">{{ $t('Importer fra CSV') }}</h2>
        <p class="page-subtitle">
          {{ $t('Emner som finnes fra før hoppes over - men har fila en nameNo-kolonne, får de det norske navnet derfra. Last ned CSV, fyll inn nameNo og importer den igjen for å legge inn mange norske navn på en gang.') }}
        </p>
        <p class="page-subtitle">
          {{ $t('Forventede kolonner:') }} <code>name, category, group, photoUrl, nameNo</code> {{ $t('(group, photoUrl og nameNo er valgfrie) - "group" er det som passer til kategorien: lag, regissør, nasjonalitet, studio, hva som helst. Kategorien må være en av:') }} {{ gridCategories.categories.value.join(', ') }}.
        </p>

        <div v-if="importRows.length" style="max-height:320px; overflow-y:auto; margin-bottom:16px;">
          <table class="table" style="min-width:0; table-layout:fixed;">
            <thead>
              <tr><th style="width:28%;">{{ $t('Navn') }}</th><th style="width:20%;">{{ $t('Kategori') }}</th><th style="width:28%;">{{ $t('Gruppe') }}</th><th>Status</th></tr>
            </thead>
            <tbody>
              <tr v-for="(row, i) in importRows" :key="i" :class="{ 'tension-row-trap': !row.valid }">
                <td>{{ row.name }}<span v-if="row.nameNo" class="athlete-name-no">{{ $t('Norsk: {0}', [row.nameNo]) }}</span></td>
                <td>{{ row.sport }}</td>
                <td>{{ row.team }}</td>
                <td v-if="row.update" style="font-size:0.85rem;">{{ row.nameNo ? $t('Får norsk navn') : $t('Norsk navn fjernes') }}</td>
                <td v-else style="color: var(--coral); font-size:0.85rem;">{{ row.valid ? '' : row.error }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <p style="font-size:0.9rem; color:var(--text-dim);">
          {{ validImportCount }} {{ $t('av') }} {{ importRows.length }} {{ $t('rad(er) ser gyldige ut og blir importert.') }}
          {{ importRows.length - validImportCount }} {{ $t('blir hoppet over.') }}
        </p>

        <div style="display:flex; gap:10px; justify-content:flex-end;">
          <button class="btn btn-secondary" @click="closeImportPreview">{{ $t('Avbryt') }}</button>
          <button class="btn btn-primary" :disabled="!validImportCount || importing" @click="confirmImport">
            {{ importing ? $t('Importerer… ({0}/{1})', [importProgress, validImportCount]) : $t('Importer {0} emne(r)', [validImportCount]) }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '../services/api'
import toast from '../services/toast'
import AthleteFormModal from '../components/AthleteFormModal.vue'
import ConfirmModal from '../components/ConfirmModal.vue'
import Pagination from '../components/Pagination.vue'
import { sportLabel } from '../constants'
import gridCategories from '../services/gridCategories'

const athletes = ref([])
const loading = ref(true)
const error = ref('')
const searchText = ref('')
const sportFilter = ref('ALL')
const nameNoFilter = ref('ALL')

const showModal = ref(false)
const editingAthlete = ref(null)
const pendingDelete = ref(null)
const pendingUsage = ref(null)

const fileInput = ref(null)
const showImportPreview = ref(false)
const importRows = ref([])
const importing = ref(false)
const importProgress = ref(0)

const validImportCount = computed(() => importRows.value.filter(r => r.valid).length)

function triggerFilePicker() {
  fileInput.value?.click()
}

// Excel in Norwegian (and other comma-decimal locales) saves "CSV" with semicolons; some tools use tabs.
// The header row decides which one this file uses.
function detectDelimiter(headerLine) {
  const counts = [';', ',', '\t'].map(d => [d, headerLine.split(d).length - 1])
  counts.sort((a, b) => b[1] - a[1])
  return counts[0][1] > 0 ? counts[0][0] : ','
}

function parseCsvLine(line, delimiter = ',') {
  const cells = []
  let current = ''
  let inQuotes = false
  for (let i = 0; i < line.length; i++) {
    const char = line[i]
    if (inQuotes) {
      if (char === '"' && line[i + 1] === '"') { current += '"'; i++ }
      else if (char === '"') { inQuotes = false }
      else { current += char }
    } else if (char === '"') {
      inQuotes = true
    } else if (char === delimiter) {
      cells.push(current)
      current = ''
    } else {
      current += char
    }
  }
  cells.push(current)
  return cells.map(c => c.trim())
}

function onFileSelected(event) {
  const file = event.target.files[0]
  event.target.value = '' // allow picking the same file again later
  if (!file) return

  const reader = new FileReader()
  reader.onload = () => {
    // Any line ending: \r\n (Windows), \n, or a lone \r (older Mac / some Excel exports). A UTF-8 BOM is dropped too.
    const lines = String(reader.result).replace(/^\uFEFF/, '').split(/\r\n|\r|\n/).filter(l => l.trim().length > 0)
    if (!lines.length) {
      error.value = _t('Filen ser ut til å være tom.')
      return
    }

    const delimiter = detectDelimiter(lines[0])
    const header = parseCsvLine(lines[0], delimiter).map(h => h.toLowerCase())
    const nameIdx = header.indexOf('name')
    const sportIdx = header.indexOf('category') !== -1 ? header.indexOf('category') : header.indexOf('sport')
    const teamIdx = header.indexOf('group') !== -1 ? header.indexOf('group') : header.indexOf('team')
    const photoIdx = header.indexOf('photourl')
    const nameNoIdx = header.indexOf('nameno')

    if (nameIdx === -1 || sportIdx === -1) {
      error.value = _t('CSV trenger minst kolonnene "name" og "sport".')
      return
    }

    const validSports = gridCategories.categories.value
    const existingByKey = new Map(athletes.value.map(a => [`${a.sport}::${a.name.trim().toLowerCase()}`, a]))
    const seenInFile = new Set()

    importRows.value = lines.slice(1).map(line => {
      const cells = parseCsvLine(line, delimiter)
      const name = cells[nameIdx] || ''
      const rawSport = (cells[sportIdx] || '').trim()
      // Case-insensitive match against the real category list, normalized to
      // that category's actual stored casing - so "football" in a CSV still
      // correctly matches the "Football" category rather than being rejected.
      const matchedSport = validSports.find(s => s.toLowerCase() === rawSport.toLowerCase())
      const sport = matchedSport || rawSport
      const team = teamIdx !== -1 ? (cells[teamIdx] || '') : ''
      const photoUrl = photoIdx !== -1 ? (cells[photoIdx] || '') : ''
      const nameNo = nameNoIdx !== -1 ? (cells[nameNoIdx] || '').trim() : ''
      const key = `${sport}::${name.trim().toLowerCase()}`
      const existing = existingByKey.get(key)
      // a subject that's already here only gets its Norwegian name from the file (when the file has that column)
      if (existing && nameNoIdx !== -1 && !seenInFile.has(key)) {
        const current = existing.nameNo || ''
        const next = nameNo === existing.name ? '' : nameNo
        if (next !== current) {
          seenInFile.add(key)
          return { name, sport, team: existing.team, photoUrl: '', nameNo: next, id: existing.id, update: true, valid: true, error: '' }
        }
      }

      let rowError = ''
      if (!name) rowError = _t('Mangler navn')
      else if (!matchedSport) rowError = _t('Ugyldig kategori (må være en av: {0})', [validSports.join(', ')])
      else if (existing) rowError = _t('Duplikat - finnes allerede')
      else if (seenInFile.has(key)) rowError = _t('Duplikat - gjentatt i denne filen')

      if (!rowError) seenInFile.add(key)

      return { name, sport, team, photoUrl, nameNo, valid: !rowError, error: rowError }
    })
    showImportPreview.value = true
  }
  reader.readAsText(file)
}

function csvEscape(value) {
  const str = value === null || value === undefined ? '' : String(value)
  return /[",\r\n]/.test(str) ? `"${str.replace(/"/g, '""')}"` : str
}

// Exports whatever category is currently selected in the filter above (all
// subjects if "All categories" is selected) in the same name,category,group,photoUrl
// shape the CSV importer expects, so an exported file can be edited and re-imported.
function downloadCsv() {
  const rows = sportFilter.value === 'ALL' ? athletes.value : athletes.value.filter(a => a.sport === sportFilter.value)
  if (!rows.length) {
    toast.show(_t('Ingen emner å laste ned for den kategorien.'), 'error')
    return
  }

  const lines = ['name,category,group,photoUrl,nameNo']
  for (const a of rows) {
    lines.push([csvEscape(a.name), csvEscape(a.sport), csvEscape(a.team), csvEscape(a.photoUrl), csvEscape(a.nameNo)].join(','))
  }

  const blob = new Blob([lines.join('\r\n')], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  const safeName = (sportFilter.value === 'ALL' ? 'all-categories' : sportFilter.value).toLowerCase().replace(/[^a-z0-9]+/g, '-')
  link.download = `subjects-${safeName}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

function closeImportPreview() {
  showImportPreview.value = false
  importRows.value = []
}

async function confirmImport() {
  importing.value = true
  importProgress.value = 0
  let failed = 0
  const toImport = importRows.value.filter(r => r.valid)
  const updates = toImport.filter(r => r.update)

  if (updates.length) {
    try {
      await api.adminUpdateNorwegianNames(updates.map(r => ({ id: r.id, nameNo: r.nameNo || null })))
    } catch (e) {
      failed += updates.length
    }
    importProgress.value += updates.length
  }

  for (const row of toImport.filter(r => !r.update)) {
    try {
      await api.adminCreateAthlete({
        name: row.name, sport: row.sport, team: row.team || null, photoUrl: row.photoUrl || null, nameNo: row.nameNo || null
      })
    } catch (e) {
      failed++
    }
    importProgress.value++
  }

  importing.value = false
  showImportPreview.value = false
  importRows.value = []
  loadAthletes()
  toast.show(failed
    ? _t('Importerte {0} av {1} - {2} mislyktes.', [toImport.length - failed, toImport.length, failed])
    : _t('Importerte {0} emne(r).', [toImport.length]))
}

const filteredAthletes = computed(() => {
  const term = searchText.value.trim().toLowerCase()
  return athletes.value.filter(a => {
    if (sportFilter.value !== 'ALL' && a.sport !== sportFilter.value) return false
    if (nameNoFilter.value === 'MISSING' && a.nameNo) return false
    if (nameNoFilter.value === 'SET' && !a.nameNo) return false
    if (term && !`${a.name} ${a.nameNo || ''} ${a.team || ''}`.toLowerCase().includes(term)) return false
    return true
  })
})

const PAGE_SIZE = 15
const page = ref(1)
const pagedAthletes = computed(() => {
  const start = (page.value - 1) * PAGE_SIZE
  return filteredAthletes.value.slice(start, start + PAGE_SIZE)
})
watch([searchText, sportFilter, nameNoFilter], () => { page.value = 1 })

const route = useRoute()
onMounted(() => {
  // Deep-link support for the 'Dupliserte emner' Insights page's 'Rediger'
  // links (?q=<name>) - prefills the same search box a person would use here
  // themselves, rather than needing a full jump-straight-into-edit-mode flow.
  if (route.query.q) searchText.value = String(route.query.q)
  loadAthletes()
  gridCategories.ensureLoaded()
})

async function loadAthletes() {
  loading.value = true
  error.value = ''
  try {
    athletes.value = await api.adminSearchAthletes()
  } catch (e) {
    error.value = _t('Kunne ikke laste emner.')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingAthlete.value = null
  showModal.value = true
}

function openEdit(a) {
  editingAthlete.value = a
  showModal.value = true
}

function onSaved() {
  showModal.value = false
  toast.show(_t('Emnet er lagret.'))
  loadAthletes()
}

function requestDelete(a) {
  pendingDelete.value = a
}

async function doDelete() {
  const a = pendingDelete.value
  pendingDelete.value = null
  error.value = ''
  try {
    await api.adminDeleteAthlete(a.id)
    toast.show(_t('Emnet er slettet.'))
    loadAthletes()
  } catch (e) {
    if (e.response?.status === 400) {
      try {
        const usage = await api.adminGetAthleteUsage(a.id)
        pendingUsage.value = { athlete: a, usage }
        return
      } catch (e2) {
        // fall through to the generic error below
      }
    }
    error.value = e.response?.data?.message || _t('Kunne ikke slette emnet.')
  }
}

async function confirmForceDelete() {
  const { athlete } = pendingUsage.value
  pendingUsage.value = null
  error.value = ''
  try {
    await api.adminDeleteAthlete(athlete.id, true)
    toast.show(_t('Emnet er fjernet fra disse quizene og slettet.'))
    loadAthletes()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke slette emnet.')
  }
}
</script>

<style scoped>
.athlete-name-no { display: block; font-size: 0.8rem; color: var(--text-dim); }
</style>
