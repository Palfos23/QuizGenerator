<template>
  <!-- "Brettet er ferdig!" for Imposter (pass-and-play and online): the whole board in miniature with the imposters in
       red (the ones nobody turned toned down), the score squares, then who each imposter was and who found it. -->
  <div class="modal-backdrop">
    <div class="modal ibe" role="dialog" aria-modal="true">
      <h2 class="ibe-title">{{ $t('Brettet er ferdig!') }}</h2>
      <p class="ibe-sub">
        {{ title }}<template v-if="imposterCount"> · {{ $t('{0} av {1} imposters funnet', [impostersFound, imposterCount]) }}</template>
      </p>

      <div class="ibe-board" :aria-label="$t('Brettet')">
        <div v-for="t in tiles" :key="t.id" class="ibe-tile" :class="'is-' + t.state" :title="t.name">
          <span class="ibe-mark" aria-hidden="true">{{ t.state === 'ok' ? '✓' : (t.state === 'imp' || t.state === 'missed') ? '✕' : '' }}</span>
          <span class="ibe-tile-name">{{ t.name }}</span>
        </div>
      </div>
      <div class="ibe-legend">
        <span><i class="is-ok"></i>{{ $t('Passet') }}</span>
        <span><i class="is-imp"></i>{{ $t('Imposter') }}</span>
        <span v-if="tiles.some(t => t.state === 'missed')"><i class="is-missed"></i>{{ $t('Ikke snudd') }}</span>
      </div>

      <ScoreSquares :rows="rows" lower-is-better :unit="$t('treff')" />

      <div v-if="!reveal.length" class="ibe-none">{{ $t('Ingen imposters på dette brettet.') }}</div>
      <ul v-else class="ibe-list">
        <li v-for="(r, i) in reveal" :key="i">
          <span class="ibe-x" aria-hidden="true">✕</span>
          <div class="ibe-who">
            <b>{{ r.imposterName }}</b>
            <small v-if="r.replacedName">{{ $t('erstattet') }} {{ r.replacedName }}</small>
          </div>
          <span class="ibe-found" :class="{ 'is-missed': !r.foundBy }">{{ r.foundBy ? $t('Funnet av {0}', [r.foundBy]) : $t('Ikke funnet') }}</span>
        </li>
      </ul>

      <slot />
    </div>
  </div>
</template>

<script setup>
import ScoreSquares from './ScoreSquares.vue'

defineProps({
  title: { type: String, default: '' },
  /** [{ id, name, state: 'ok' | 'imp' | 'missed' | 'open' }] */
  tiles: { type: Array, default: () => [] },
  /** ScoreSquares rows, fewest hits first */
  rows: { type: Array, default: () => [] },
  /** [{ imposterName, replacedName, foundBy }] */
  reveal: { type: Array, default: () => [] },
  impostersFound: { type: Number, default: 0 },
  imposterCount: { type: Number, default: 0 }
})
</script>

<style scoped>
.ibe { max-width: 560px; }
.ibe-title { margin: 0; text-align: center; }
.ibe-sub { margin: 4px 0 14px; text-align: center; color: var(--text-dim); font-size: 0.9rem; }

.ibe-board { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 5px; }
.ibe-tile {
  position: relative;
  min-width: 0;
  min-height: 40px;
  padding: 6px 6px 6px 20px;
  display: flex;
  align-items: center;
  border-radius: 8px;
  background: var(--ink-raised);
  box-shadow: inset 0 0 0 1px var(--border);
  font-size: 0.7rem;
  line-height: 1.15;
}
.ibe-tile-name { overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.ibe-mark { position: absolute; left: 6px; top: 50%; transform: translateY(-50%); font-size: 0.65rem; font-weight: 800; }
.ibe-tile.is-ok { background: rgb(var(--teal-rgb) / 0.12); box-shadow: inset 0 0 0 1.5px rgb(61, 220, 151); }
.ibe-tile.is-ok .ibe-mark { color: var(--teal); }
.ibe-tile.is-imp { background: rgb(var(--coral-rgb) / 0.16); box-shadow: inset 0 0 0 1.5px rgb(255, 77, 109); font-weight: 700; }
.ibe-tile.is-imp .ibe-mark, .ibe-tile.is-missed .ibe-mark { color: var(--coral); }
.ibe-tile.is-missed { background: rgb(var(--coral-rgb) / 0.06); box-shadow: inset 0 0 0 1.5px rgb(255 77 109 / 0.45); color: var(--text-dim); }
.ibe-tile.is-open { color: var(--text-dim); }

.ibe-legend { display: flex; justify-content: center; gap: 14px; margin-top: 8px; font-size: 0.72rem; color: var(--text-dim); flex-wrap: wrap; }
.ibe-legend span { display: inline-flex; align-items: center; gap: 5px; }
.ibe-legend i { width: 10px; height: 10px; border-radius: 3px; }
.ibe-legend i.is-ok { background: rgb(61, 220, 151); }
.ibe-legend i.is-imp { background: rgb(255, 77, 109); }
.ibe-legend i.is-missed { border: 1.5px solid rgb(255 77 109 / 0.6); }

.ibe-none { color: var(--text-dim); text-align: center; }
.ibe-list { list-style: none; margin: 0 0 16px; padding: 0; display: flex; flex-direction: column; gap: 6px; }
.ibe-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: var(--radius-md);
  background: rgb(var(--coral-rgb) / 0.06);
  border: 1px solid rgb(var(--coral-rgb) / 0.2);
}
.ibe-x {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  background: var(--coral);
  color: var(--ink-raised);
  font-size: 0.7rem;
  font-weight: 800;
}
.ibe-who { flex: 1; min-width: 0; }
.ibe-who b { color: var(--coral); }
.ibe-who small { display: block; color: var(--text-dim); font-size: 0.8rem; }
.ibe-found {
  flex-shrink: 0;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 0.75rem;
  background: rgb(var(--fg-rgb) / 0.06);
  color: var(--text-dim);
  white-space: nowrap;
}
.ibe-found.is-missed { background: transparent; border: 1px dashed rgb(var(--coral-rgb) / 0.45); }
@media (max-width: 420px) {
  .ibe-board { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .ibe-list li { flex-wrap: wrap; }
}
</style>
