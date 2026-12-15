<template>
  <div class="modal-backdrop" @click.self="$emit('close')">
    <div class="modal">
      <h2>{{ isEdit ? $t('Rediger spørsmål') : $t('Legg til et spørsmål') }}</h2>

      <div v-if="localError" class="banner error">{{ localError }}</div>

      <div class="field">
        <label>{{ $t('Språk§QuestionFormModalT') }} <span class="picker-hint">{{ $t('velg en') }}</span></label>
        <div class="language-row">
          <button
            v-for="lang in LANGUAGES"
            :key="lang.code"
            class="language-btn"
            :class="{ active: local.language === lang.code }"
            @click="local.language = lang.code"
          >
            <span>{{ lang.flag }}</span> {{ lang.label }}
          </button>
        </div>
      </div>

      <div class="field">
        <label>{{ $t('Spørsmål§QuestionFormModalT') }}<textarea v-model="local.questionText" :placeholder="$t('Hvilket år...')"></textarea></label>
      </div>

      <div class="field">
        <label>{{ $t('Kategori') }}</label>
        <select v-model="categorySelection">
          <option value="" disabled>{{ $t('Velg en kategori…§QuestionFormModalT') }}</option>
          <option v-for="c in existingCategories" :key="c" :value="c">{{ c }}</option>
          <option value="__new__">{{ $t('+ Legg til ny kategori…') }}</option>
        </select>
        <input
          v-if="categorySelection === '__new__'"
          type="text"
          v-model="local.category"
          :placeholder="$t('f.eks. Film')"
          style="margin-top:8px;"
        />
      </div>

      <div class="field">
        <label>{{ $t('Vanskelighetsgrad§QuestionFormModalT') }} <span style="text-transform:none;font-weight:400;">{{ $t('(1 = lettest, 10 = vanskeligst)') }}</span>
          <div class="difficulty-slider-row">
            <input type="range" min="1" max="10" v-model.number="local.difficultyLevel" />
            <output>{{ local.difficultyLevel }}/10</output>
          </div>
        </label>
      </div>

      <div class="field">
        <label>{{ $t('Svar§QuestionFormModalT') }}<input type="text" v-model="local.answer" :placeholder="$t('f.eks. Paris')" /></label>
      </div>

      <div class="field">
        <label>{{ $t('Andre svar som er riktige') }} <span class="picker-hint">{{ $t('ett per linje - valgfritt') }}</span>
          <textarea v-model="alternativesText" rows="2" :disabled="!alternativesLoaded" data-testid="question-alternatives"></textarea>
        </label>
        <div style="color:var(--text-dim); font-size:0.8rem; margin-top:2px;">
          {{ $t('Godtas automatisk i daglig quiz. Store/små bokstaver, aksenter og tegnsetting spiller ingen rolle.') }}
        </div>
      </div>

      <div class="field">
        <label>{{ $t('Bilde-URL') }} <span class="picker-hint">{{ $t('valgfritt - vises for spillerne og tas med i PDF-nedlastinger') }}</span><input type="text" v-model="local.photoUrl" placeholder="https://…" /></label>
        <div class="photo-upload-row">
          <PhotoUploadButton @uploaded="url => local.photoUrl = url" />
          <span class="photo-upload-hint">{{ $t('eller lim inn en lenke over') }}</span>
        </div>
        <div v-if="local.photoUrl" style="margin-top:10px;">
          <img :src="local.photoUrl" alt="" class="club-logo-preview" />
        </div>
      </div>

      <div v-if="allLabels.length" class="field">
        <label>{{ $t('Etiketter') }} <span class="picker-hint">{{ $t('valgfritt - lar en quiz genereres med spørsmål etter tema') }}</span></label>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
          <button
            v-for="l in allLabels"
            :key="l.id"
            type="button"
            class="team-chip"
            :class="{ active: local.labelIds.includes(l.id) }"
            @click="toggleLabel(l.id)"
          >{{ l.name }}</button>
        </div>
      </div>

      <div class="field option-card">
        <input type="checkbox" id="couldChange" v-model="local.couldChange" style="width:auto; margin-top:3px;" />
        <label for="couldChange" style="margin:0; text-transform:none; font-weight:400;">
          {{ $t('Svaret kan endre seg over tid') }}
          <div style="color:var(--text-dim); font-size:0.8rem; font-weight:400; margin-top:2px;">
            {{ $t('f.eks. «nåværende toppscorer i Premier League» - merk dette slik at det er lett å finne og sjekke på nytt senere. La stå uten hake for faste fakta som «Norges hovedstad».') }}
          </div>
        </label>
      </div>

      <div class="modal-actions">
        <button class="btn btn-secondary" @click="$emit('close')">{{ $t('Avbryt') }}</button>
        <button class="btn btn-primary" :disabled="saving" @click="save">
          {{ saving ? $t('Lagrer…') : $t('Lagre') }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { t as _t } from '../i18n'
import PhotoUploadButton from './PhotoUploadButton.vue'
import { onMounted, reactive, ref, watch } from 'vue'
import api from '../services/api'
import { LANGUAGES } from '../constants'

const props = defineProps({
  question: { type: Object, default: null }
})
const emit = defineEmits(['close', 'saved'])

const isEdit = !!props.question
const saving = ref(false)
const localError = ref('')
const allLabels = ref([])

const local = reactive(props.question
  ? JSON.parse(JSON.stringify(props.question))
  : {
      questionText: '',
      category: '',
      difficultyLevel: 5,
      language: 'EN',
      answer: '',
      couldChange: false,
      photoUrl: '',
      labelIds: []
    })

// Accepted answers are edited as one per line; the server stores them normalised. Some callers (the daily quiz
// question list) open this with a question that has no `alternatives` - then they're fetched, and until they
// are, none are sent, so saving never wipes them (the server keeps them when the field is missing).
const alternativesText = ref((props.question?.alternatives || []).join('\n'))
const alternativesLoaded = ref(!isEdit || Array.isArray(props.question?.alternatives))

// Categories aren't a managed entity like Grid/Tension categories - just
// whatever strings already exist on questions - so this is a combo box, not
// a strict dropdown: pick an existing one, or "+ Add new category…" to type
// one that doesn't exist yet. /api/quiz/categories is language-scoped and
// permitAll, so it works the same for a fresh admin session as for a player.
const existingCategories = ref([])
// '' = nothing chosen yet, '__new__' = typing a new one, otherwise an
// existing category string (kept in sync with local.category below).
const categorySelection = ref('')

async function loadCategories() {
  try {
    existingCategories.value = await api.getCategories(local.language)
  } catch (e) {
    // non-critical - the dropdown just falls back to "+ Add new category…"
  }
  if (local.category && existingCategories.value.includes(local.category)) {
    categorySelection.value = local.category
  } else if (local.category) {
    categorySelection.value = '__new__'
  } else {
    categorySelection.value = ''
  }
}

// Switching language changes which categories exist for it, so re-check
// whether the current pick is still valid under the new list.
watch(() => local.language, loadCategories)

// Selecting an existing category from the dropdown writes it straight into
// local.category; picking "+ Add new category…" leaves local.category alone
// so the revealed text field starts from whatever was typed before.
watch(categorySelection, (val) => {
  if (val !== '__new__') local.category = val
})

onMounted(async () => {
  try {
    allLabels.value = await api.adminListQuestionLabels()
  } catch (e) {
    // non-critical - the label picker just stays empty
  }
  await loadCategories()
  if (!alternativesLoaded.value) {
    try {
      const full = await api.adminGetQuestion(local.id)
      alternativesText.value = (full.alternatives || []).join('\n')
      alternativesLoaded.value = true
    } catch (e) {
      // leave them as they are on the server
    }
  }
})

function toggleLabel(id) {
  const idx = local.labelIds.indexOf(id)
  if (idx === -1) local.labelIds.push(id)
  else local.labelIds.splice(idx, 1)
}

async function save() {
  localError.value = ''

  if (!local.questionText.trim() || !local.category.trim() || !local.answer.trim()) {
    localError.value = _t('Spørsmål, kategori og svar må fylles ut.')
    return
  }

  saving.value = true
  try {
    const payload = { ...local }
    if (alternativesLoaded.value) {
      payload.alternatives = alternativesText.value.split('\n').map(s => s.trim()).filter(Boolean)
    } else {
      delete payload.alternatives
    }
    const saved = isEdit
      ? await api.adminUpdateQuestion(local.id, payload)
      : await api.adminCreateQuestion(payload)
    emit('saved', saved)
  } catch (e) {
    localError.value = e.response?.data?.message || _t('Kunne ikke lagre spørsmålet.')
  } finally {
    saving.value = false
  }
}
</script>
