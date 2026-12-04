<template>
  <!-- "Hva mener du?": the other players' complaints on a quiz you've handed in. Your vote is a hint for the admin, who
       still decides. The tally shows once you've voted (so the first votes don't sway the next), or when you can't vote. -->
  <section v-if="items.length" class="dq-card dqv" aria-labelledby="dqv-title">
    <div class="dqv-head">
      <h2 id="dqv-title">{{ $t('Hva mener du?') }}</h2>
      <span class="dqv-count">{{ $t('{0} klage¦{0} klager', [items.length]) }}</span>
    </div>
    <p class="dqv-sub">{{ $t('Andre spillere mener svaret deres burde telle. En administrator avgjør, men stemmen din hjelper.') }}</p>

    <article v-for="c in items" :key="c.complaintId" class="dqv-item">
      <div class="dqv-q"><span class="dq-q-num">{{ c.questionNumber }}</span>{{ c.questionText }}</div>
      <div class="dqv-answers">
        <span class="dqv-label">{{ $t('Svarte') }}</span><span class="dqv-ans is-theirs">{{ c.playerAnswer }}</span>
        <span class="dqv-label">{{ $t('fasit') }}</span><span class="dqv-ans is-right">{{ c.correctAnswer }}</span>
      </div>
      <p v-if="c.comment" class="dqv-why">«{{ c.comment }}»</p>

      <p v-if="c.status === 'ACCEPTED'" class="dqv-note is-ok">✓ {{ $t('Godtatt av administrator.') }}</p>
      <p v-else-if="c.status === 'REJECTED'" class="dqv-note">{{ $t('Ikke godtatt av administrator.') }}</p>
      <p v-else-if="!c.canVote" class="dqv-note">{{ $t('Du skrev det samme svaret, så du kan ikke stemme på denne.') }}</p>
      <div v-else class="dqv-actions">
        <button type="button" class="dqv-btn is-yes" :class="{ 'is-on': c.myVote === true }" :aria-pressed="c.myVote === true" :disabled="busy === c.complaintId" @click="vote(c, true)">{{ $t('Ja, godta') }}</button>
        <button type="button" class="dqv-btn is-no" :class="{ 'is-on': c.myVote === false }" :aria-pressed="c.myVote === false" :disabled="busy === c.complaintId" @click="vote(c, false)">{{ $t('Nei') }}</button>
        <span v-if="c.myVote !== null && c.myVote !== undefined" class="dqv-hint">{{ $t('Trykk igjen for å angre.') }}</span>
      </div>

      <div v-if="c.yes !== null && c.yes !== undefined" class="dqv-tally">
        <div class="dqv-bar" role="img" :aria-label="$t('{0} % mener ja', [pct(c)])">
          <i :style="{ width: pct(c) + '%' }"></i><b :style="{ width: (total(c) ? 100 - pct(c) : 0) + '%' }"></b>
        </div>
        <div class="dqv-tally-text">
          <span v-if="total(c)"><strong>{{ pct(c) }} %</strong> {{ $t('mener ja') }}</span>
          <span v-else>{{ $t('Ingen har stemt ennå.') }}</span>
          <span>{{ $t('{0} stemme¦{0} stemmer', [total(c)]) }}</span>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import api from '../services/api'
import toast from '../services/toast'
import { t as _t } from '../i18n'

const props = defineProps({ setId: { type: [Number, String], required: true } })

const items = ref([])
const busy = ref(null)

const total = c => (c.yes || 0) + (c.no || 0)
const pct = c => (total(c) ? Math.round((c.yes / total(c)) * 100) : 0)

async function load() {
  try {
    items.value = await api.getDailyQuizComplaintVotes(props.setId)
  } catch (e) {
    items.value = [] // a nice-to-have under the result - stay quiet
  }
}

async function vote(c, approve) {
  busy.value = c.complaintId
  try {
    // pressing your current choice again takes the vote back
    items.value = await api.voteOnDailyQuizComplaint(c.complaintId, c.myVote === approve ? null : approve)
  } catch (e) {
    toast.show(e.response?.data?.message || _t('Kunne ikke lagre stemmen.'), 'error')
    load()
  } finally {
    busy.value = null
  }
}

onMounted(load)
watch(() => props.setId, load)
</script>

<style scoped>
.dqv { margin-top: var(--space-5, 24px); display: grid; gap: 12px; }
.dqv-head { display: flex; justify-content: space-between; align-items: baseline; gap: 12px; }
.dqv-head h2 { margin: 0; font-size: 1.25rem; }
.dqv-count { font-size: 0.85rem; color: var(--text-dim); white-space: nowrap; }
.dqv-sub { margin: -4px 0 0; color: var(--text-dim); font-size: 0.9rem; }
.dqv-item { display: grid; gap: 10px; padding: 14px; border: 1px solid var(--rule); border-radius: var(--radius-md, 14px); background: rgb(var(--fg-rgb) / 0.03); }
.dqv-q { display: flex; gap: 10px; align-items: baseline; font-weight: 600; overflow-wrap: anywhere; }
.dqv-q .dq-q-num { flex-shrink: 0; }
.dqv-answers { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; font-size: 0.92rem; }
.dqv-label { color: var(--text-dim); font-size: 0.85rem; }
.dqv-ans { padding: 3px 10px; border-radius: 8px; font-weight: 600; overflow-wrap: anywhere; }
.dqv-ans.is-theirs { background: rgb(var(--coral-rgb) / 0.14); color: var(--coral-ink, var(--coral)); }
.dqv-ans.is-right { background: rgb(var(--teal-rgb) / 0.14); color: var(--teal-ink, var(--teal)); }
.dqv-why { margin: 0; font-size: 0.88rem; color: var(--text-dim); font-style: italic; overflow-wrap: anywhere; }
.dqv-note { margin: 0; font-size: 0.85rem; color: var(--text-dim); }
.dqv-note.is-ok { color: var(--teal-ink, var(--teal)); font-weight: 600; }
.dqv-actions { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }
.dqv-btn { min-height: 40px; padding: 0 16px; border-radius: 999px; border: 1px solid var(--rule); background: transparent; color: var(--text); font: inherit; font-weight: 600; cursor: pointer; transition: border-color 0.15s ease, background 0.15s ease, color 0.15s ease; }
.dqv-btn:hover:not(:disabled) { border-color: rgb(var(--primary-rgb) / 0.6); }
.dqv-btn:disabled { opacity: 0.6; cursor: default; }
.dqv-btn.is-yes.is-on { background: rgb(var(--teal-rgb) / 0.16); border-color: var(--teal); color: var(--teal-ink, var(--teal)); }
.dqv-btn.is-no.is-on { background: rgb(var(--coral-rgb) / 0.14); border-color: var(--coral); color: var(--coral-ink, var(--coral)); }
.dqv-hint { font-size: 0.8rem; color: var(--text-dim); }
.dqv-tally { display: grid; gap: 6px; }
.dqv-bar { display: flex; height: 8px; border-radius: 999px; overflow: hidden; background: rgb(var(--fg-rgb) / 0.08); }
.dqv-bar i { display: block; background: var(--teal); transition: width 0.4s var(--ease-out, ease); }
.dqv-bar b { display: block; background: var(--coral); transition: width 0.4s var(--ease-out, ease); }
.dqv-tally-text { display: flex; justify-content: space-between; gap: 12px; font-size: 0.82rem; color: var(--text-dim); }
.dqv-tally-text strong { color: var(--text); }
@media (prefers-reduced-motion: reduce) { .dqv-bar i, .dqv-bar b { transition: none; } }
</style>
