<template>
  <!-- The top of an Imposter board, in the weekly grid's style: title (with the rules behind "?"), which board and its
       theme, how many tiles are turned and how many imposters are found, then one chip per player with their hits. -->
  <div class="imp-hud">
    <div class="grid-head">
      <span aria-hidden="true"></span>
      <h1>{{ title }}</h1>
      <button
        type="button"
        class="grid-head-btn no-print"
        :class="{ 'is-on': showRules }"
        :aria-label="$t('Regler')"
        :title="$t('Regler')"
        :aria-expanded="showRules"
        @click="showRules = !showRules"
      >?</button>
    </div>
    <p class="page-subtitle grid-head-sub">
      {{ $t('Brett {0} av {1}', [boardIndex + 1, totalBoards]) }}<template v-if="description"> · {{ description }}</template>
      <small v-if="updatedLabel">{{ updatedLabel }}</small>
    </p>
    <p v-if="showRules" class="imp-rules">{{ $t('Færrest imposter-treff vinner - snu en rute når det er din tur') }}</p>

    <div class="grid-status-bar grid-status-box">
      <div class="grid-progress"><span class="grid-progress-count">{{ flipped }}</span> / {{ tileTotal }} {{ $t('snudd') }}</div>
      <div class="grid-progress-bar" aria-hidden="true"><span :style="{ width: (tileTotal ? flipped / tileTotal * 100 : 0) + '%' }"></span></div>
      <div
        v-if="imposterCount"
        class="imp-dots"
        role="img"
        :aria-label="$t('{0} av {1} imposters funnet', [impostersFound, imposterCount])"
        :title="$t('{0} av {1} imposters funnet', [impostersFound, imposterCount])"
      >
        <i v-for="n in imposterCount" :key="n" :class="{ found: n <= impostersFound }"></i>
      </div>
    </div>

    <div class="imp-players">
      <div
        v-for="p in players"
        :key="p.key"
        class="imp-chip"
        :class="{ 'is-turn': p.active, 'is-offline': p.offline }"
        :title="p.offline ? $t('Frakoblet§OnlineImposterGameT') : null"
      >
        <span class="imp-av" :style="{ background: p.color }">{{ initial(p.name) }}</span>
        <span class="imp-name">{{ p.name }}</span>
        <span class="imp-hits" :class="{ 'has-hits': p.hits > 0 }" :aria-label="$t('{0} imposter-treff¦{0} imposter-treff', [p.hits])">
          {{ p.hits > 0 ? '✕ ' + p.hits : '0' }}
        </span>
      </div>
    </div>

    <p v-if="turnText" class="imp-turn" :class="{ 'is-mine': turnMine }">{{ turnText }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineProps({
  title: { type: String, default: '' },
  description: { type: String, default: '' },
  updatedLabel: { type: String, default: '' },
  boardIndex: { type: Number, default: 0 },
  totalBoards: { type: [Number, String], default: '?' },
  flipped: { type: Number, default: 0 },
  tileTotal: { type: Number, default: 0 },
  impostersFound: { type: Number, default: 0 },
  imposterCount: { type: Number, default: 0 },
  /** [{ key, name, color, hits, active, offline }] */
  players: { type: Array, default: () => [] },
  turnText: { type: String, default: '' },
  /** gold when it's this device's turn, dim when waiting on someone else */
  turnMine: { type: Boolean, default: true }
})

const showRules = ref(false)

function initial(name) {
  return (name || '?').trim().charAt(0).toUpperCase()
}
</script>

<style scoped>
.imp-hud { max-width: 760px; margin: 0 auto; }
.grid-head-btn { font-weight: 700; font-size: 1rem; }
.grid-head-btn.is-on { background: rgb(var(--gold-rgb) / 0.12); border-color: rgb(var(--gold-rgb) / 0.5); }
.imp-rules {
  max-width: 560px;
  margin: -6px auto 12px;
  padding: 8px 12px;
  border-radius: var(--radius-md);
  background: rgb(var(--gold-rgb) / 0.08);
  text-align: center;
  font-size: 0.85rem;
  color: var(--text-dim);
}

.imp-dots { display: inline-flex; gap: 5px; flex-shrink: 0; }
.imp-dots i {
  width: 11px;
  height: 11px;
  border-radius: 50%;
  border: 2px solid rgb(255, 77, 109);
  transition: background 0.3s ease, transform 0.3s ease;
}
.imp-dots i.found { background: rgb(255, 77, 109); transform: scale(1.1); }

.imp-players {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
  margin: 10px 0 8px;
}
.imp-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  max-width: 100%;
  padding: 4px 10px 4px 4px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: var(--ink-raised);
  transition: border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}
.imp-chip.is-turn {
  border-color: var(--gold);
  background: rgb(var(--gold-rgb) / 0.14);
  box-shadow: 0 0 0 2px rgb(var(--gold-rgb) / 0.25);
}
.imp-chip.is-offline { opacity: 0.5; }
.imp-av {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  font-size: 0.8rem;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 1px 1px rgb(0 0 0 / 0.25);
}
.imp-name {
  min-width: 0;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 600;
  font-size: 0.9rem;
}
.imp-hits {
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  background: rgb(var(--teal-rgb) / 0.15);
  color: var(--teal);
}
.imp-hits.has-hits { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }

.imp-turn {
  margin: 4px 0 12px;
  text-align: center;
  font-weight: 600;
  color: var(--text-dim);
}
.imp-turn.is-mine { color: var(--gold); }

@media (max-width: 560px) {
  .imp-players { gap: 6px; }
  .imp-chip { gap: 6px; padding-right: 8px; }
  .imp-av { width: 24px; height: 24px; font-size: 0.72rem; }
  .imp-name { max-width: 84px; font-size: 0.82rem; }
}
</style>
