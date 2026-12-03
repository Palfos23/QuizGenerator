<template>
  <!-- A team name with its crest taken from Klubber: type to search the clubs, pick one and its emblem comes along.
       Any name can still be typed (the board stores the name and a copy of the crest's link), but the crest only comes
       from a club - a team that isn't there yet is added under Klubber, not pasted in here. -->
  <div class="ccf">
    <label class="ccf-label" :for="inputId">{{ label }} <span v-if="hint" class="picker-hint">{{ hint }}</span></label>
    <div class="ccf-row">
      <span class="ccf-crest" :class="{ 'is-empty': !crestUrl }" aria-hidden="true">
        <img v-if="crestUrl" :src="crestUrl" alt="" />
        <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round"><path d="M12 3l7 3v5c0 4.5-3 8.2-7 10-4-1.8-7-5.5-7-10V6l7-3z" /></svg>
      </span>
      <div class="ccf-box">
        <input
          :id="inputId"
          type="text"
          :value="name"
          :placeholder="placeholder"
          autocomplete="off"
          spellcheck="false"
          role="combobox"
          :aria-expanded="open && matches.length > 0"
          :aria-controls="listId"
          @input="onInput($event.target.value)"
          @focus="open = true"
          @blur="onBlur"
          @keydown.down.prevent="move(1)"
          @keydown.up.prevent="move(-1)"
          @keydown.enter="onEnter"
          @keydown.esc="open = false"
        />
        <div v-if="open && matches.length" :id="listId" class="guess-results ccf-results" role="listbox">
          <button
            v-for="(c, i) in matches"
            :key="c.id"
            type="button"
            role="option"
            class="guess-result-row ccf-option"
            :class="{ 'is-active': i === active }"
            :aria-selected="i === active"
            @mousedown.prevent="pick(c)"
          >
            <img v-if="c.logoUrl" :src="c.logoUrl" alt="" class="ccf-option-logo" />
            <span v-else class="ccf-option-logo is-empty"></span>
            <span class="ccf-option-name">{{ c.name }}</span>
            <span v-if="c.sport && c.sport !== preferSport" class="ccf-option-sport">{{ c.sport }}</span>
          </button>
        </div>
      </div>
    </div>
    <p class="ccf-status" :class="{ 'is-missing': status === 'missing' }">
      <template v-if="status === 'club'">{{ $t('Emblemet hentes fra Klubber.') }}</template>
      <template v-else-if="status === 'missing'">{{ $t('Laget finnes ikke i Klubber, så det får ikke emblem.') }} <router-link to="/admin/clubs" target="_blank">{{ $t('Legg det til i Klubber →') }}</router-link></template>
      <template v-else-if="status === 'legacy'">{{ $t('Emblemet er en gammel lenke. Velg laget fra listen for å bruke emblemet fra Klubber.') }}</template>
    </p>
  </div>
</template>

<script>
import api from '../services/api'

// every club, loaded once and shared by all the fields on the page (both teams, and the next board opened)
let clubsPromise = null
function loadClubs() {
  if (!clubsPromise) clubsPromise = api.adminSearchClubs().catch(() => { clubsPromise = null; return [] })
  return clubsPromise
}
</script>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'

const props = defineProps({
  name: { type: String, default: '' },
  crestUrl: { type: String, default: '' },
  label: { type: String, required: true },
  hint: { type: String, default: '' },
  placeholder: { type: String, default: '' },
  preferSport: { type: String, default: 'Football' }
})
const emit = defineEmits(['update:name', 'update:crestUrl'])

const uid = Math.random().toString(36).slice(2, 8)
const inputId = 'ccf-' + uid
const listId = 'ccf-list-' + uid

const clubs = ref([])

const open = ref(false)
const active = ref(-1)

const norm = s => String(s || '').trim().toLowerCase()
const exactClub = computed(() => {
  const n = norm(props.name)
  if (!n) return null
  const hits = clubs.value.filter(c => norm(c.name) === n)
  return hits.find(c => c.sport === props.preferSport) || hits[0] || null
})

const matches = computed(() => {
  const n = norm(props.name)
  if (!n) return []
  return clubs.value
    .filter(c => norm(c.name).includes(n))
    .sort((a, b) =>
      (norm(b.name).startsWith(n) - norm(a.name).startsWith(n))
      || ((b.sport === props.preferSport) - (a.sport === props.preferSport))
      || a.name.localeCompare(b.name))
    .slice(0, 30)
})

const status = computed(() => {
  if (!norm(props.name) || !clubs.value.length) return ''
  if (exactClub.value) return 'club'
  return props.crestUrl ? 'legacy' : 'missing'
})

function onInput(value) {
  emit('update:name', value)
  open.value = true
  active.value = -1
  // the crest follows the name: a known club brings its emblem, anything else has none
  const n = norm(value)
  const hits = clubs.value.filter(c => norm(c.name) === n)
  const club = hits.find(c => c.sport === props.preferSport) || hits[0]
  emit('update:crestUrl', club?.logoUrl || '')
}

function pick(c) {
  emit('update:name', c.name)
  emit('update:crestUrl', c.logoUrl || '')
  open.value = false
  active.value = -1
}

function move(step) {
  if (!matches.value.length) return
  open.value = true
  active.value = (active.value + step + matches.value.length) % matches.value.length
}

function onEnter(e) {
  if (open.value && active.value >= 0 && matches.value[active.value]) {
    e.preventDefault()
    pick(matches.value[active.value])
  }
}

function onBlur() {
  open.value = false
}

onMounted(async () => { clubs.value = await loadClubs() })

// a board opened for editing whose team is a club: show (and save) that club's current emblem
watch(exactClub, club => {
  if (club?.logoUrl && club.logoUrl !== props.crestUrl) emit('update:crestUrl', club.logoUrl)
})
</script>

<style scoped>
.ccf-label { display: block; }
.ccf-row { display: flex; align-items: center; gap: 10px; margin-top: 6px; }
.ccf-crest { width: 44px; height: 44px; flex-shrink: 0; display: grid; place-items: center; border-radius: 10px; border: 1px solid var(--border); background: rgb(var(--fg-rgb) / 0.04); overflow: hidden; }
.ccf-crest img { width: 34px; height: 34px; object-fit: contain; }
.ccf-crest.is-empty { color: var(--text-dim); }
.ccf-crest svg { width: 22px; height: 22px; }
.ccf-box { position: relative; flex: 1; min-width: 0; }
.ccf-box input { width: 100%; margin: 0; }
.ccf-results { position: absolute; top: 100%; left: 0; right: 0; z-index: 20; margin-top: 4px; max-height: 288px; overflow-y: auto; }
.ccf-option { display: flex; align-items: center; gap: 10px; padding: 9px 14px; }
.ccf-option.is-active { background: rgb(var(--gold-rgb) / 0.14); }
.ccf-option-logo { width: 24px; height: 24px; object-fit: contain; flex-shrink: 0; }
.ccf-option-logo.is-empty { border-radius: 50%; background: rgb(var(--fg-rgb) / 0.08); }
.ccf-option-name { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ccf-option-sport { font-size: 0.75rem; color: var(--text-dim); }
.ccf-status { margin: 6px 0 0; font-size: 0.8rem; color: var(--text-dim); min-height: 1.2em; text-transform: none; letter-spacing: normal; font-weight: 400; }
.ccf-status.is-missing { color: var(--coral); }
</style>
