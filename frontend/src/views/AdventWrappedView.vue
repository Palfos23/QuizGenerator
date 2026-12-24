<template>
  <div class="dq-page adv-page">
    <router-link to="/julekalender" class="adv-back">← {{ $t('Julekalenderen') }}</router-link>

    <div v-if="error" class="banner error">{{ error }}</div>
    <LoadingSkeleton v-if="loading" />

    <template v-else-if="w">
      <header class="dq-hero adv-hero">
        <span class="dq-eyebrow">{{ $t('Julekalender-wrapped') }} {{ w.year }}</span>
        <h1 class="dq-title">{{ $t('Slik gikk det for deg') }}</h1>
      </header>

      <section class="dq-card adv-w-main">
        <div class="adv-w-big">{{ w.totalPoints }}</div>
        <div class="adv-w-l">{{ $t('poeng¦poeng', [w.totalPoints]) }}</div>
        <p v-if="w.rank" class="adv-w-rank">{{ $t('Du endte på {0}. plass av {1} spillere', [w.rank, w.participants]) }}</p>
      </section>

      <div class="adv-w-grid">
        <div class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="calendar" /></span>
          <strong>{{ w.daysPlayed }} / {{ w.daysTotal }}</strong>
          <span>{{ $t('luker du var med på') }}</span>
        </div>
        <div class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="flame" /></span>
          <strong>{{ w.bestStreak }}</strong>
          <span>{{ $t('dager på rad - din lengste rekke') }}</span>
        </div>
        <div v-if="w.bestDay" class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="medal" /></span>
          <strong>{{ $t('Luke {0}', [w.bestDay.day]) }}: +{{ w.bestDay.points }}</strong>
          <span>{{ $t('din beste dag') }} - {{ w.bestDay.category }}</span>
        </div>
        <div class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="target" /></span>
          <strong>{{ w.syncPercent }} %</strong>
          <span>{{ $t('av spillmesterens svar traff du - så likt tenkte dere') }}</span>
        </div>
        <div v-if="w.jokersUsed" class="dq-card adv-w-card">
          <span class="adv-w-emoji">🃏</span>
          <strong>+{{ w.jokerBonusPoints }}</strong>
          <span>{{ $t('ekstra poeng fra jokerne dine') }}</span>
        </div>
        <div v-if="w.risksTaken" class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="dice" /></span>
          <strong>{{ w.risksWon }} / {{ w.risksTaken }}</strong>
          <span>{{ $t('ganger du satset og traff') }}</span>
        </div>
        <div v-if="w.wildcardHits" class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="star" /></span>
          <strong>{{ w.wildcardHits }}</strong>
          <span>{{ $t('wildcard-treff') }}</span>
        </div>
        <div v-if="w.perfectDays" class="dq-card adv-w-card">
          <span class="adv-w-emoji"><AppIcon name="target" /></span>
          <strong>{{ w.perfectDays }}</strong>
          <span>{{ $t('luker med alle 4 riktige') }}</span>
        </div>
      </div>

      <template v-if="w.podium.length">
        <h2 class="dq-section-title">{{ $t('Pallen') }}</h2>
        <div class="dq-card adv-board">
          <div v-for="p in w.podium" :key="p.rank + p.name" class="adv-row" :class="{ 'is-you': p.you }">
            <span class="adv-row-rank">{{ medal(p.rank) }}</span>
            <span class="adv-row-name">{{ p.name }}</span>
            <span class="adv-row-points">{{ p.points }}</span>
          </div>
          <!-- the extra prize: one random participant outside the top three -->
          <div v-if="w.draw" class="adv-row adv-row--draw" :class="{ 'is-you': w.draw.you }">
            <span class="adv-row-rank"><AppIcon name="dice" /></span>
            <span class="adv-row-name">
              {{ w.draw.name || $t('En deltaker som ikke vises på topplista') }}<small v-if="w.draw.you"> ({{ $t('deg') }})</small>
              <small class="adv-row-sub">{{ $t('Trukket tilfeldig blant {0} deltakere.', [w.draw.participants]) }}</small>
            </span>
            <span class="adv-row-prize">{{ $t('{0} Flax-lodd¦{0} Flax-lodd', [1]) }}</span>
          </div>
          <div class="adv-row adv-row--gm">
            <span class="adv-row-rank"><AppIcon name="crown" /></span>
            <span class="adv-row-name">{{ $t('Spillmesteren') }}</span>
            <span class="adv-row-points">{{ w.gamemasterPoints }}</span>
          </div>
        </div>
      </template>

      <div style="margin-top:20px;">
        <button class="btn btn-primary" @click="share">{{ $t('Del wrapped-en din') }}</button>
        <span v-if="note" class="adv-saved" style="margin-left:10px;">{{ note }}</span>
      </div>
    </template>
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { onMounted, ref } from 'vue'
import { t as _t } from '../i18n'
import api from '../services/api'
import { pointsText, shareOrCopy } from '../services/advent'
import AppIcon from '../components/AppIcon.vue'

const w = ref(null)
const loading = ref(true)
const error = ref('')
const note = ref('')

onMounted(async () => {
  try {
    w.value = await api.getAdventWrapped()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Julekalender-wrapped er ikke klar ennå.')
  } finally {
    loading.value = false
  }
})

function medal(rank) {
  return rank
}

async function share() {
  const x = w.value
  const lines = [
    `🎁 ${_t('Julekalender-wrapped')} ${x.year}`,
    `🏆 ${pointsText(x.totalPoints)}${x.rank ? ` - ${_t('{0}. plass av {1}', [x.rank, x.participants])}` : ''}`,
    `📅 ${_t('{0} av {1} luker', [x.daysPlayed, x.daysTotal])} · 🔥 ${x.bestStreak}`,
    `🧠 ${_t('{0} % likt som spillmesteren', [x.syncPercent])}`,
    'quizzes.no/julekalender'
  ]
  const result = await shareOrCopy(lines.join('\n'))
  note.value = result === 'copied' ? _t('Kopiert!') : ''
  if (result === 'copied') setTimeout(() => { note.value = '' }, 2500)
}
</script>

<style scoped>
.adv-page { max-width: 640px; }
.adv-back { display: inline-block; margin-bottom: 10px; color: var(--text-dim); font-size: 0.9rem; text-decoration: none; }
.adv-saved { color: var(--teal-ink, var(--teal)); font-weight: 600; font-size: 0.92rem; }
.adv-w-main { text-align: center; padding: 28px 16px; background: rgb(var(--gold-rgb) / 0.08); }
.adv-w-big { font-family: var(--font-display); font-weight: 700; font-size: 5rem; line-height: 1; color: var(--gold-ink, var(--gold)); }
.adv-w-l { text-transform: uppercase; letter-spacing: 0.1em; font-size: 0.8rem; color: var(--text-dim); }
.adv-w-rank { margin: 12px 0 0; font-size: 1.05rem; }
.adv-w-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; margin-top: 12px; }
.adv-w-card { display: flex; flex-direction: column; gap: 4px; text-align: center; padding: 16px 12px; }
.adv-w-card strong { font-family: var(--font-display); font-size: 1.5rem; }
.adv-w-card span:last-child { color: var(--text-dim); font-size: 0.88rem; }
.adv-w-emoji { display: grid; place-items: center; width: 44px; height: 44px; margin: 0 auto var(--space-1); border-radius: var(--radius-md); background: rgb(var(--primary-rgb) / 0.09); color: var(--primary); font-size: 1.4rem; }
.adv-board { padding: 6px 14px 12px; }
.adv-row { display: flex; align-items: baseline; gap: 12px; padding: 9px 0; border-top: 1px solid var(--line); }
.adv-row:first-child { border-top: none; }
.adv-row.is-you { background: rgb(var(--gold-rgb) / 0.09); margin: 0 -14px; padding: 9px 14px; }
.adv-row-rank { width: 28px; color: var(--text-dim); font-size: 0.95rem; }
.adv-row-name { flex: 1; min-width: 0; font-family: var(--font-display); font-weight: 600; overflow-wrap: anywhere; }
.adv-row-points { font-family: var(--font-display); font-weight: 700; font-size: 1.3rem; }
.adv-row--gm { border-top: 1px solid var(--rule); color: var(--text-dim); }
.adv-row--draw { border-top: 1px dashed var(--rule); }
.adv-row--draw .adv-row-rank { color: var(--gold); }
.adv-row-sub { display: block; font-family: var(--font-body); font-weight: 400; font-size: 0.78rem; color: var(--text-dim); }
.adv-row-prize { font-size: 0.85rem; color: var(--gold-ink); white-space: nowrap; }
</style>
