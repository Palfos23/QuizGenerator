<template>
  <!-- "Hvem spiller?" for every pass-and-play game: one row per player (colour, name, remove), "+ Legg til spiller",
       then the game's own settings (default slot) and its buttons (#actions). How many play is simply how many rows
       there are - there's no separate player-count menu. Edits the `players` array it's given ({ name, color }).
       On a wide screen a game with settings gets two columns: the players on the left, settings and buttons on the right. -->
  <section class="ps" :class="{ 'ps--split': $slots.default }">
    <div class="ps-players">
    <div class="ps-head">
      <h2>{{ title || $t('Hvem spiller?') }}</h2>
      <span class="ps-count">{{ $t('{0} spiller¦{0} spillere', [players.length]) }}</span>
    </div>

    <ol class="ps-list">
      <li v-for="(p, i) in players" :key="i" class="ps-row">
        <button
          type="button"
          class="ps-av"
          :style="{ background: p.color }"
          :title="$t('Bytt farge')"
          :aria-label="$t('Bytt farge for {0}', [p.name || placeholderFor(i)])"
          @click="nextColor(p)"
        >{{ initial(p, i) }}</button>
        <input
          :ref="el => { if (el) inputs[i] = el }"
          v-model="p.name"
          type="text"
          class="ps-input"
          maxlength="24"
          autocomplete="off"
          :placeholder="placeholderFor(i)"
          :aria-label="$t('Navn på spiller {0}', [i + 1])"
          :class="{ 'is-dup': dupIndexes.has(i) }"
          @keydown.enter.prevent="onEnter(i)"
        />
        <button
          v-if="players.length > min"
          type="button"
          class="ps-remove"
          :aria-label="$t('Fjern {0}', [p.name || placeholderFor(i)])"
          @click="remove(i)"
        >✕</button>
      </li>
    </ol>

    <button v-if="players.length < max" type="button" class="ps-add" @click="add(true)">
      <span aria-hidden="true">+</span> {{ $t('Legg til spiller') }}
    </button>
    <p v-if="dupIndexes.size" class="ps-error">{{ $t('To spillere kan ikke ha samme navn.') }}</p>
    <p v-if="hint" class="ps-hint">{{ hint }}</p>
    </div>

    <div class="ps-side">
      <div v-if="$slots.default" class="ps-settings">
        <h3>{{ $t('Innstillinger') }}</h3>
        <slot />
      </div>

      <div class="ps-actions"><slot name="actions" /></div>
    </div>
  </section>
</template>

<script setup>
import { computed, nextTick, onMounted, watch } from 'vue'
import { t as _t } from '../i18n'

const props = defineProps({
  /** reactive array of { name, color } - rows are added and removed in place */
  players: { type: Array, required: true },
  min: { type: Number, default: 2 },
  max: { type: Number, default: 5 },
  /** the colours players can have, as hex */
  colors: { type: Array, required: true },
  /** placeholder when there's only one player (Penalty shootout: "Du") */
  soloName: { type: String, default: '' },
  title: { type: String, default: '' },
  /** a line under the list, e.g. what the player count means for the game */
  hint: { type: String, default: '' }
})

const inputs = []

// Fill up to the minimum when the page opens (and after "Spill igjen" left too few).
function fill() {
  while (props.players.length < props.min) add(false)
  if (props.players.length > props.max) props.players.splice(props.max)
}
onMounted(fill)
watch(() => props.min, fill)

// Every other colour first (the lists put shades of one colour side by side), so new players look clearly different.
const spread = computed(() => [...props.colors.filter((_, i) => i % 2 === 0), ...props.colors.filter((_, i) => i % 2 === 1)])
function unusedColor() {
  const used = new Set(props.players.map(p => p.color))
  return spread.value.find(c => !used.has(c)) || props.colors[props.players.length % props.colors.length]
}
function add(focus) {
  if (props.players.length >= props.max) return
  props.players.push({ name: '', color: unusedColor() })
  if (focus) nextTick(() => inputs[props.players.length - 1]?.focus())
}
function remove(i) {
  props.players.splice(i, 1)
  inputs.length = props.players.length
}
function nextColor(p) {
  const used = new Set(props.players.filter(o => o !== p).map(o => o.color))
  const start = props.colors.indexOf(p.color)
  for (let step = 1; step <= props.colors.length; step++) {
    const c = props.colors[(start + step) % props.colors.length]
    if (!used.has(c)) { p.color = c; return }
  }
}
// Enter moves to the next name, or adds a row after the last one (if there's room and this one has a name).
function onEnter(i) {
  if (i < props.players.length - 1) inputs[i + 1]?.focus()
  else if (props.players[i].name.trim()) add(true)
}

const dupIndexes = computed(() => {
  const seen = new Map()
  const dups = new Set()
  props.players.forEach((p, i) => {
    const n = p.name.trim().toLowerCase()
    if (!n) return
    if (seen.has(n)) { dups.add(i); dups.add(seen.get(n)) } else seen.set(n, i)
  })
  return dups
})

function placeholderFor(i) {
  return props.players.length === 1 && props.soloName ? props.soloName : _t('Spiller {0}', [i + 1])
}
function initial(p, i) {
  const n = p.name.trim()
  return n ? n.charAt(0).toUpperCase() : (props.players.length === 1 && props.soloName ? props.soloName.charAt(0) : i + 1)
}
</script>

<style scoped>
.ps {
  max-width: 560px;
  margin: 8px 0 0;
  padding: 18px;
  border: 1px solid var(--border);
  border-radius: 18px;
  background: var(--ink-raised);
}
.ps-head { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; margin-bottom: 12px; }
.ps-head h2 { margin: 0; font-size: 1.25rem; }
.ps-count { color: var(--text-dim); font-size: 0.85rem; white-space: nowrap; }

.ps-list { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 8px; }
.ps-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 6px 6px 6px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: rgb(var(--fg-rgb) / 0.03);
  transition: border-color 0.15s ease, background 0.15s ease;
  animation: ps-in 0.25s ease;
}
.ps-row:focus-within { border-color: rgb(var(--primary-rgb) / 0.6); background: rgb(var(--primary-rgb) / 0.05); }
.ps-av {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border: none;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-weight: 800;
  font-size: 0.95rem;
  color: #fff;
  text-shadow: 0 1px 2px rgb(0 0 0 / 0.3);
  cursor: pointer;
  transition: transform 0.15s ease;
}
.ps-av:hover { transform: scale(1.08); }
.ps-input {
  flex: 1;
  min-width: 0;
  border: none !important;
  background: transparent !important;
  box-shadow: none !important;
  padding: 8px 4px !important;
  font-size: 1rem;
  font-weight: 600;
}
.ps-input:focus { outline: none; }
.ps-input.is-dup { color: var(--coral); }
.ps-remove {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: var(--text-dim);
  cursor: pointer;
  font-size: 0.85rem;
}
.ps-remove:hover { background: rgb(var(--coral-rgb) / 0.12); color: var(--coral); }

.ps-add {
  width: 100%;
  margin-top: 8px;
  padding: 10px;
  border: 1.5px dashed var(--border);
  border-radius: 14px;
  background: transparent;
  color: var(--text-dim);
  font-weight: 600;
  cursor: pointer;
  transition: border-color 0.15s ease, color 0.15s ease, background 0.15s ease;
}
.ps-add:hover { border-color: rgb(var(--primary-rgb) / 0.6); color: var(--text); background: rgb(var(--primary-rgb) / 0.05); }
.ps-add span { font-size: 1.1rem; margin-right: 4px; }
.ps-error { margin: 8px 0 0; color: var(--coral); font-size: 0.85rem; font-weight: 600; }
.ps-hint { margin: 8px 0 0; color: var(--text-dim); font-size: 0.85rem; }

.ps-settings { margin-top: 18px; padding-top: 16px; border-top: 1px solid var(--border); display: flex; flex-direction: column; gap: 14px; }
.ps-settings h3 { margin: 0; font-size: 0.72rem; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; color: var(--text-dim); }
.ps-settings :deep(.field) { margin: 0; }
.ps-actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 18px; }
.ps-actions :deep(.btn-primary) { flex: 1; min-width: 180px; }

@keyframes ps-in { from { opacity: 0; transform: translateY(-4px); } to { opacity: 1; transform: none; } }
@media (prefers-reduced-motion: reduce) { .ps-row { animation: none; } }
@media (max-width: 560px) {
  .ps { padding: 14px; border-radius: 16px; }
}
/* PC: players and settings side by side, each in its own card, so the page's width is used and the name
   fields don't stretch across it */
@media (min-width: 900px) {
  .ps--split {
    max-width: 980px;
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    gap: 16px;
    align-items: start;
    padding: 0;
    border: none;
    background: none;
  }
  .ps--split > .ps-players,
  .ps--split > .ps-side {
    padding: 20px;
    border: 1px solid var(--border);
    border-radius: 18px;
    background: var(--ink-raised);
  }
  .ps--split .ps-settings { margin-top: 0; padding-top: 0; border-top: none; }
}
</style>
