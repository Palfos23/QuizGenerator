<template>
  <!-- Writing (or editing) a topical ("Aktuelt") question: daily quiz only, used once, up to its last day. Used both
       for the queue and for writing one straight into a slot of tomorrow's quiz. -->
  <div class="modal-backdrop" @click.self="$emit('close')">
    <form class="modal dq-modal dq-modal--wide tqm" role="dialog" aria-modal="true" @submit.prevent="submit">
      <h2 class="dq-modal-title">{{ title }}</h2>
      <p v-if="subtitle" class="dq-modal-sub">{{ subtitle }}</p>

      <label class="tqm-field">
        <span>{{ $t('Spørsmål§tqm') }}</span>
        <textarea v-model="form.text" class="dq-input" rows="3" required :placeholder="$t('Forrige uke skjedde ... Hva var grunnen?')"></textarea>
      </label>
      <div class="tqm-row">
        <label class="tqm-field">
          <span>{{ $t('Svar§tqm') }}</span>
          <input v-model="form.answer" class="dq-input" required />
        </label>
        <label class="tqm-field">
          <span>{{ $t('Kategori§tqm') }}</span>
          <input v-model="form.category" class="dq-input" list="tqm-categories" required />
          <datalist id="tqm-categories"><option v-for="c in categories" :key="c" :value="c" /></datalist>
        </label>
      </div>
      <label class="tqm-field">
        <span>{{ $t('Andre svar som er riktige') }} <small>{{ $t('ett per linje - valgfritt') }}</small></span>
        <textarea v-model="form.alternatives" class="dq-input" rows="2"></textarea>
      </label>
      <div class="tqm-row tqm-row--three">
        <label class="tqm-field">
          <span>{{ $t('Gyldig til og med') }}</span>
          <input v-model="form.until" class="dq-input" type="date" :min="minDate" required />
        </label>
        <label class="tqm-field">
          <span>{{ $t('Vanskelighetsgrad') }}</span>
          <select v-model.number="form.difficulty" class="dq-input">
            <option v-for="n in 10" :key="n" :value="n">{{ n }}</option>
          </select>
        </label>
        <label class="tqm-field">
          <span>{{ $t('Bilde-URL') }} <small>{{ $t('valgfritt') }}</small></span>
          <input v-model="form.photoUrl" class="dq-input" type="url" />
        </label>
      </div>
      <p class="tqm-note">{{ $t('Aktuelle spørsmål brukes bare i dagens quiz, og bare én gang. De kommer aldri med i «Lag en quiz», maler eller nedlastinger.') }}</p>

      <div class="dq-modal-actions">
        <button type="button" class="btn btn-secondary" @click="$emit('close')">{{ $t('Avbryt') }}</button>
        <button type="submit" class="btn btn-primary" :disabled="busy">{{ submitLabel }}</button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { reactive } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  submitLabel: { type: String, required: true },
  categories: { type: Array, default: () => [] },
  /** the first day it could be used (tomorrow) - "valid until" can't be before it */
  minDate: { type: String, required: true },
  /** an existing one, when editing */
  initial: { type: Object, default: null },
  busy: { type: Boolean, default: false }
})
const emit = defineEmits(['close', 'submit'])

function plusDays(iso, n) {
  const [y, m, d] = iso.split('-').map(Number)
  const date = new Date(y, m - 1, d + n)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const form = reactive({
  text: props.initial?.text || '',
  answer: props.initial?.answer || '',
  category: props.initial?.category || '',
  alternatives: (props.initial?.alternatives || []).join('\n'),
  until: props.initial?.until || plusDays(props.minDate, 6), // a week of chances, counting tomorrow
  difficulty: props.initial?.difficulty || 5,
  photoUrl: props.initial?.photoUrl || ''
})

function submit() {
  emit('submit', {
    text: form.text,
    answer: form.answer,
    category: form.category,
    alternatives: form.alternatives.split('\n').map(s => s.trim()).filter(Boolean),
    until: form.until,
    difficulty: form.difficulty,
    photoUrl: form.photoUrl || null
  })
}
</script>

<style scoped>
.tqm { display: flex; flex-direction: column; gap: 12px; }
.tqm-field { display: flex; flex-direction: column; gap: 5px; min-width: 0; flex: 1; }
.tqm-field > span { font-size: 0.78rem; font-weight: 700; color: var(--text-dim); }
.tqm-field small { font-weight: 500; }
.tqm-field textarea { resize: vertical; }
.tqm-row { display: flex; gap: 12px; }
.tqm-note { margin: 0; font-size: 0.82rem; color: var(--text-dim); }
@media (max-width: 640px) {
  .tqm-row { flex-direction: column; }
}
</style>
