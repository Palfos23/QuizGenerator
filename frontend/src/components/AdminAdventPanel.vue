<template>
  <div class="dq-page dq-page--wide adm-adv">
    <header class="dq-hero">
      <span class="dq-eyebrow">Admin</span>
      <h1 class="dq-title">{{ $t('Julekalender') }} {{ season?.year }}</h1>
      <p class="dq-sub">{{ $t('Fyll ut de 24 lukene i forkant, og gå gjennom hva spillerne skrev når en luke er over.') }}</p>
    </header>

    <div v-if="error" class="banner error">{{ error }}</div>
    <LoadingSkeleton v-if="loading" />

    <template v-else-if="season">
      <!-- the 24 doors -->
      <div class="adm-grid">
        <button
          v-for="d in season.days"
          :key="d.day"
          type="button"
          class="adm-door"
          :class="{ 'is-selected': selected === d.day, 'is-ready': d.ready, 'is-review': d.closed && d.entries > 0 && !d.approved }"
          @click="select(d.day)"
        >
          <span class="adm-door-n">{{ d.day }}</span>
          <span class="adm-door-sub">{{ doorSub(d) }}</span>
        </button>
      </div>
      <p class="adm-legend">
        <span class="adm-dot is-ready"></span> {{ $t('ferdig utfylt') }}
        <span class="adm-dot is-review"></span> {{ $t('over - svarene må gjennomgås') }}
      </p>

      <!-- the selected door -->
      <section v-if="day" class="dq-card adm-editor">
        <h2 class="adm-h">{{ $t('Luke {0}', [day.day]) }} <small>{{ dateLabel(day.date) }} · {{ dayState }}</small></h2>

        <div class="field">
          <label>{{ $t('Kategori') }}</label>
          <input type="text" v-model="form.category" maxlength="200" :placeholder="$t('F.eks. Land med bokstaven T i navnet')" />
        </div>

        <div class="field">
          <label>{{ $t('Type luke') }}</label>
          <select v-model="form.type" :disabled="day.locked" @change="typeChanged">
            <option v-for="(info, key) in TYPES" :key="key" :value="key">{{ info.name }}</option>
          </select>
          <p class="picker-hint" style="margin:6px 0 0;">{{ typeInfo(form.type).rules }}</p>
        </div>

        <div class="field">
          <label>{{ form.type === 'ONE_OF_FOUR' ? $t('Ditt ene svar (gullsvaret)') : $t('Dine 4 svar (skjult for spillerne)') }}</label>
          <div v-for="(_, i) in form.answers" :key="i" class="adm-answer">
            <input type="text" v-model="form.answers[i]" maxlength="100" :disabled="day.locked" :placeholder="$t('Svar {0}', [i + 1])" />
            <label v-if="form.type === 'WILDCARD'" class="adm-wild" :class="{ 'is-on': form.wildcardIndex === i }">
              <input type="radio" :value="i" v-model="form.wildcardIndex" :disabled="day.locked" /> <AppIcon name="star" /> {{ $t('Wildcard') }}
            </label>
          </div>
          <p v-if="day.locked" class="picker-hint" style="margin:6px 0 0;">{{ $t('{0} spillere har allerede svart - type og svar kan ikke endres lenger. Bruk gjennomgangen under for å rette hvordan svar leses.', [day.entries]) }}</p>
        </div>

        <div v-if="form.type === 'OPPOSITE'" class="field">
          <label>{{ $t('Andre svar som passer kategorien (valgfritt)') }}</label>
          <textarea v-model="form.validAnswers" rows="5" :placeholder="$t('Ett svar per linje')"></textarea>
          <p class="picker-hint" style="margin:6px 0 0;">{{ $t('Alle de 4 svarene til en spiller må passe kategorien for å få 5 poeng - ellers kunne man bare skrive tull. Dine egne svar passer alltid. Legg inn andre svar som passer her; svar som ikke står her, regnes som feil til du godkjenner dem i gjennomgangen. Listen kan utvides selv etter at spillere har svart.') }}</p>
        </div>

        <button class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? $t('Lagrer…') : $t('Lagre luka') }}</button>
        <span v-if="saved" class="adm-saved">✓ {{ $t('Lagret') }}</span>
        <p v-if="!day.locked && form.type === 'ONE_OF_FOUR'" class="picker-hint">{{ $t('Spillerne skriver fortsatt 4 svar - bare ett av dem trenger å treffe.') }}</p>
      </section>

      <!-- going through what the players wrote -->
      <section v-if="day && day.entries > 0" class="dq-card adm-review">
        <h2 class="adm-h">{{ $t('Gjennomgang') }} <small>{{ $t('{0} spillere har svart', [day.entries]) }}</small></h2>
        <LoadingSkeleton v-if="reviewLoading" />
        <template v-else-if="review">
          <p class="picker-hint" style="margin-top:0;">
            {{ $t('Svar som er skrevet likt som ditt, teller automatisk (stor/liten bokstav, aksenter og tegnsetting spiller ingen rolle). Rett opp resten her - valget gjelder alle som skrev det samme.') }}
          </p>
          <p class="adm-gm"><AppIcon name="crown" /> {{ $t('Spillmesteren har {0} poeng på denne luka akkurat nå.', [review.gamemasterPoints]) }}</p>

          <div class="adm-tabs" role="tablist">
            <button type="button" role="tab" class="adm-tab" :class="{ 'is-on': reviewTab === 'answers' }" :aria-selected="reviewTab === 'answers'" @click="reviewTab = 'answers'">
              {{ $t('Per svar') }} <span>{{ review.answers.length }}</span>
            </button>
            <button type="button" role="tab" class="adm-tab" :class="{ 'is-on': reviewTab === 'players' }" :aria-selected="reviewTab === 'players'" @click="reviewTab = 'players'">
              {{ $t('Per spiller') }} <span>{{ review.players.length }}</span>
            </button>
          </div>

          <div v-if="reviewTab === 'answers'" class="adm-table">
            <div v-for="a in sortedAnswers" :key="a.normalized" class="adm-row" :class="{ 'is-miss': review.type === 'OPPOSITE' ? !a.fits : a.matchedIndex < 0 }">
              <div class="adm-row-text">
                <strong>{{ a.text }}</strong>
                <span class="adm-count">{{ a.count }}×</span>
              </div>
              <select class="adv-input" :value="selectValue(a)" @change="decide(a, $event.target.value)">
                <option value="auto">{{ $t('Automatisk') }} ({{ a.decision !== null ? '…' : readLabel(a) }})</option>
                <option value="-1">{{ $t('Teller IKKE som treff') }}</option>
                <option v-if="review.type === 'OPPOSITE'" value="-2">{{ $t('Passer kategorien (ikke treff)') }}</option>
                <option v-for="(h, i) in review.hidden" :key="i" :value="String(i)">= {{ h }}</option>
              </select>
            </div>
          </div>

          <template v-else>
            <input v-if="review.players.length > 6" v-model="playerFilter" type="search" class="adv-input adm-filter" :placeholder="$t('Søk etter spiller')" />
            <p class="picker-hint" style="margin:0 0 6px;">
              {{ review.closed ? $t('Poengene er slik de står nå, med rettelsene dine.') : $t('Poengene er slik de ville stått hvis luka stengte nå.') }}
            </p>
            <div class="adm-players">
              <div v-for="p in filteredPlayers" :key="p.name + p.submittedAt" class="adm-player">
                <div class="adm-player-who">
                  <strong>{{ p.name }}</strong>
                  <span v-if="p.jokerUsed" class="adm-flag">{{ $t('Joker') }}</span>
                  <span v-if="p.risky" class="adm-flag adm-flag--risk">{{ $t('Risiko') }}</span>
                  <small>{{ timeLabel(p.submittedAt) }}</small>
                </div>
                <div class="adm-player-answers">
                  <span
                    v-for="(ans, i) in p.answers"
                    :key="i"
                    class="adm-chip"
                    :class="{ 'is-hit': p.matches[i] >= 0, 'is-opposite': review.type === 'OPPOSITE' }"
                    :title="p.matches[i] >= 0 ? '= ' + review.hidden[p.matches[i]] : $t('ikke treff')"
                  >{{ ans }}</span>
                </div>
                <div class="adm-player-points" :class="{ 'is-neg': p.points < 0 }">{{ $t('{0} p', [p.points]) }}</div>
              </div>
              <p v-if="!filteredPlayers.length" class="picker-hint">{{ $t('Ingen spillere med det navnet.') }}</p>
            </div>
          </template>

          <div class="adm-status" :class="'is-' + reviewStage">
            <ol class="adm-steps">
              <li :class="{ 'is-on': reviewStage === 'open' }">{{ $t('Åpen') }}</li>
              <li :class="{ 'is-on': reviewStage === 'closed' }">{{ $t('Stengt - gjennomgås') }}</li>
              <li :class="{ 'is-on': reviewStage === 'approved' }">{{ $t('Godkjent') }}</li>
            </ol>
            <p class="adm-status-text">{{ statusText }}</p>
            <button class="btn btn-sm" :class="review.approved ? 'btn-secondary' : 'btn-primary'" @click="approve(!review.approved)">
              {{ review.approved ? $t('Angre godkjenning') : $t('Godkjenn resultatet') }}
            </button>
          </div>
        </template>
      </section>
    </template>
  </div>
</template>

<script setup>
import LoadingSkeleton from './LoadingSkeleton.vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { t as _t, locale } from '../i18n'
import api from '../services/api'
import { TYPES, typeInfo } from '../services/advent'
import AppIcon from './AppIcon.vue'

const season = ref(null)
const selected = ref(null)
const day = ref(null)
const review = ref(null)
const loading = ref(true)
const reviewLoading = ref(false)
const saving = ref(false)
const saved = ref(false)
const error = ref('')
const reviewTab = ref('answers')
const playerFilter = ref('')
const form = reactive({ category: '', type: 'NORMAL', answers: ['', '', '', ''], wildcardIndex: null, validAnswers: '' })

const sortedAnswers = computed(() => {
  if (!review.value) return []
  // what is not counted as a hit comes first - that's the part that may need a decision
  const opposite = review.value.type === 'OPPOSITE'
  const needsLook = a => (opposite ? !a.fits : a.matchedIndex < 0)
  return [...review.value.answers].sort((a, b) => needsLook(b) - needsLook(a) || b.count - a.count)
})

const dayState = computed(() => {
  if (!day.value) return ''
  if (day.value.closed) return _t('over')
  return day.value.date === season.value.today ? _t('åpen i dag') : _t('åpner senere')
})

const filteredPlayers = computed(() => {
  const q = playerFilter.value.trim().toLowerCase()
  const list = review.value?.players || []
  return q ? list.filter(p => p.name.toLowerCase().includes(q)) : list
})

// Where the door is: open today, closed and waiting for you, or approved - and what the players see because of it.
const reviewStage = computed(() => (!review.value ? 'open' : review.value.approved && review.value.closed ? 'approved' : review.value.closed ? 'closed' : 'open'))
const statusText = computed(() => {
  if (!review.value || !day.value) return ''
  const shows = dateLabel(nextDay(day.value.date))
  if (!review.value.closed) {
    return review.value.approved
      ? _t('Luka er åpen. Spillerne ser resultatet fra {0}, som endelig - du har allerede godkjent det.', [shows])
      : _t('Luka er åpen. Spillerne ser resultatet fra {0}, merket «foreløpig» til du godkjenner det.', [shows])
  }
  return review.value.approved
    ? _t('Spillerne ser resultatet som endelig. Retter du noe nå, endres poengene likevel.')
    : _t('Luka er stengt. Spillerne ser resultatet nå, merket «foreløpig» til du godkjenner det.')
})

function nextDay(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  const n = new Date(y, m - 1, d + 1)
  return `${n.getFullYear()}-${String(n.getMonth() + 1).padStart(2, '0')}-${String(n.getDate()).padStart(2, '0')}`
}

function timeLabel(iso) {
  if (!iso) return ''
  const t = new Date(iso)
  return t.toLocaleString(locale, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => {
  try {
    season.value = await api.adminGetAdventSeason()
    const today = season.value.days.find(d => d.date === season.value.today)
    await select(today ? today.day : 1)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste julekalenderen.')
  } finally {
    loading.value = false
  }
})

function dateLabel(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString(locale, { day: 'numeric', month: 'long' })
}

function doorSub(d) {
  if (d.entries > 0) return `${d.entries}`
  return d.ready ? '✓' : '·'
}

function fillForm(d) {
  form.category = d.category || ''
  form.type = d.type
  form.wildcardIndex = d.wildcardIndex
  form.validAnswers = (d.validAnswers || []).join('\n')
  form.answers = resize(d.answers, TYPES[d.type] && d.type === 'ONE_OF_FOUR' ? 1 : 4)
}

function resize(list, n) {
  const out = list.slice(0, n)
  while (out.length < n) out.push('')
  return out
}

function typeChanged() {
  form.answers = resize(form.answers, form.type === 'ONE_OF_FOUR' ? 1 : 4)
  if (form.type !== 'WILDCARD') form.wildcardIndex = null
}

async function select(n) {
  selected.value = n
  saved.value = false
  error.value = ''
  review.value = null
  playerFilter.value = ''
  try {
    day.value = await api.adminGetAdventDay(n)
    fillForm(day.value)
    if (day.value.entries > 0) loadReview()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste luka.')
  }
}

async function loadReview() {
  reviewLoading.value = true
  try {
    review.value = await api.adminGetAdventReview(selected.value)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste gjennomgangen.')
  } finally {
    reviewLoading.value = false
  }
}

async function save() {
  saving.value = true
  saved.value = false
  error.value = ''
  try {
    day.value = await api.adminSaveAdventDay(selected.value, {
      category: form.category,
      type: form.type,
      answers: form.answers,
      wildcardIndex: form.type === 'WILDCARD' ? form.wildcardIndex : null,
      validAnswers: form.type === 'OPPOSITE' ? form.validAnswers.split('\n') : []
    })
    fillForm(day.value)
    season.value = await api.adminGetAdventSeason()
    saved.value = true
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre luka.')
  } finally {
    saving.value = false
  }
}

function selectValue(a) {
  return a.decision === null || a.decision === undefined ? 'auto' : String(a.decision)
}

function readLabel(a) {
  if (a.matchedIndex >= 0) return `= ${review.value.hidden[a.matchedIndex]}`
  if (review.value.type === 'OPPOSITE') return a.fits ? _t('passer, ikke treff') : _t('passer ikke')
  return _t('ikke treff')
}

async function decide(a, value) {
  error.value = ''
  try {
    review.value = await api.adminDecideAdventAnswer(selected.value, a.text, value === 'auto' ? null : Number(value))
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre valget.')
  }
}

async function approve(approved) {
  error.value = ''
  try {
    review.value = await api.adminApproveAdventDay(selected.value, approved)
    season.value = await api.adminGetAdventSeason()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre.')
  }
}
</script>

<style scoped>
.adm-grid { display: grid; grid-template-columns: repeat(8, 1fr); gap: 6px; }
.adm-door { display: flex; flex-direction: column; align-items: center; padding: 8px 2px; background: var(--ink-raised); border: 1px solid var(--rule); border-radius: var(--radius-sm); color: var(--text); font-family: var(--font-body); cursor: pointer; }
.adm-door-n { font-family: var(--font-display); font-weight: 700; font-size: 1.15rem; }
.adm-door-sub { font-size: 0.72rem; color: var(--text-dim); }
.adm-door.is-ready { background: rgb(var(--teal-rgb) / 0.1); }
.adm-door.is-review { border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.12); }
.adm-door.is-selected { outline: 3px solid var(--text); outline-offset: 1px; }
.adm-legend { font-size: 0.8rem; color: var(--text-dim); margin: 8px 0 18px; display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.adm-dot { display: inline-block; width: 12px; height: 12px; border-radius: var(--radius-sm); border: 1px solid var(--rule); margin-left: 8px; }
.adm-dot.is-ready { background: rgb(var(--teal-rgb) / 0.3); }
.adm-dot.is-review { border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.3); }
.adm-editor, .adm-review { margin-top: 14px; }
.adm-editor input:disabled, .adm-editor select:disabled { opacity: 0.6; cursor: not-allowed; }
.adm-wild input { width: 18px; height: 18px; }
.adm-h { margin: 0 0 14px; font-size: 1.3rem; }
.adm-h small { font-size: 0.8rem; color: var(--text-dim); font-family: var(--font-body); font-weight: 400; }
.adm-answer { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.adm-answer > input[type="text"] { flex: 1; }
.adm-wild { display: flex; gap: 6px; align-items: center; margin: 0; white-space: nowrap; text-transform: none; letter-spacing: normal; font-weight: 400; color: var(--text-dim); }
.adm-wild.is-on { color: var(--text); font-weight: 600; }
.adm-saved { margin-left: 12px; color: var(--teal-ink, var(--teal)); font-weight: 600; }
.adm-gm { margin: 0 0 12px; }
.adm-table { display: grid; gap: 0; }
.adm-row { display: flex; gap: 10px; align-items: center; justify-content: space-between; padding: 8px 0; border-top: 1px solid var(--line); flex-wrap: wrap; }
.adm-row:first-child { border-top: none; }
.adm-row.is-miss .adm-row-text strong { color: var(--coral-ink, var(--coral)); }
.adm-row-text { flex: 1; min-width: 160px; overflow-wrap: anywhere; }
.adm-count { margin-left: 8px; font-size: 0.8rem; color: var(--text-dim); }
.adm-row select { max-width: 300px; flex: 1 1 220px; }
.adm-tabs { display: flex; gap: 6px; margin: 4px 0 12px; }
.adm-tab { padding: 7px 14px; border: 1px solid var(--rule); border-radius: 999px; background: transparent; color: var(--text-dim); font-weight: 600; cursor: pointer; }
.adm-tab span { margin-left: 4px; font-size: 0.8rem; opacity: 0.75; }
.adm-tab.is-on { border-color: var(--primary); background: rgb(var(--primary-rgb) / 0.14); color: var(--primary); }
.adm-filter { max-width: 280px; margin-bottom: 10px; }
.adm-players { display: grid; }
.adm-player { display: grid; grid-template-columns: minmax(130px, 200px) 1fr auto; gap: 6px 14px; align-items: center; padding: 10px 0; border-top: 1px solid var(--line); }
.adm-player:first-child { border-top: none; }
.adm-player-who { min-width: 0; overflow-wrap: anywhere; }
.adm-player-who small { display: block; color: var(--text-dim); font-size: 0.78rem; }
.adm-flag { margin-left: 6px; padding: 1px 7px; border-radius: 999px; font-size: 0.7rem; font-weight: 700; background: rgb(var(--gold-rgb) / 0.18); color: var(--gold); }
.adm-flag--risk { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }
.adm-player-answers { display: flex; flex-wrap: wrap; gap: 5px; }
.adm-chip { padding: 3px 10px; border-radius: 999px; font-size: 0.85rem; background: rgb(var(--fg-rgb) / 0.06); color: var(--text-dim); }
.adm-chip.is-hit { background: rgb(var(--teal-rgb) / 0.16); color: var(--teal); font-weight: 600; }
.adm-chip.is-hit.is-opposite { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }
.adm-player-points { font-weight: 800; font-variant-numeric: tabular-nums; white-space: nowrap; }
.adm-player-points.is-neg { color: var(--coral); }
.adm-status { display: grid; grid-template-columns: 1fr auto; gap: 8px 14px; align-items: center; margin-top: 18px; padding: 14px; border-radius: var(--radius-md); border: 1px solid var(--rule); background: rgb(var(--fg-rgb) / 0.04); }
.adm-status.is-approved { border-color: rgb(var(--teal-rgb) / 0.5); background: rgb(var(--teal-rgb) / 0.07); }
.adm-status.is-closed { border-color: rgb(var(--gold-rgb) / 0.5); background: rgb(var(--gold-rgb) / 0.08); }
.adm-steps { grid-column: 1 / -1; display: flex; gap: 6px; flex-wrap: wrap; margin: 0; padding: 0; list-style: none; }
.adm-steps li { padding: 2px 10px; border-radius: 999px; border: 1px solid var(--rule); font-size: 0.75rem; color: var(--text-dim); }
.adm-steps li.is-on { border-color: var(--text); color: var(--text); font-weight: 700; }
.adm-status-text { margin: 0; font-size: 0.9rem; }
@media (max-width: 560px) {
  .adm-grid { grid-template-columns: repeat(6, 1fr); }
  .adm-player { grid-template-columns: 1fr auto; }
  .adm-player-answers { grid-column: 1 / -1; grid-row: 2; }
  .adm-status { grid-template-columns: 1fr; }
}
</style>
