<template>
  <div class="jump-backdrop" @mousedown.self="emit('close')">
    <div class="jump" role="dialog" aria-modal="true" :aria-label="$t('Hopp til en admin-side')">
      <div class="jump-field">
        <AppIcon name="search" />
        <input
          ref="input"
          v-model="query"
          type="text"
          :placeholder="$t('Skriv for å hoppe til en side - for eksempel «jul» eller «501»')"
          :aria-label="$t('Søk etter en admin-side')"
          @keydown.down.prevent="move(1)"
          @keydown.up.prevent="move(-1)"
          @keydown.enter.prevent="go(results[active])"
          @keydown.esc.prevent="emit('close')"
        />
      </div>
      <ul class="jump-list" role="listbox">
        <li
          v-for="(item, i) in results"
          :key="item.to"
          role="option"
          :aria-selected="i === active"
          class="jump-row"
          :class="{ 'is-active': i === active }"
          @mouseenter="active = i"
          @click="go(item)"
        >
          <span class="jump-ic"><AppIcon :name="item.icon" /></span>
          <span class="jump-label">{{ item.label }}</span>
          <span class="jump-sec">{{ item.section }}</span>
        </li>
        <li v-if="!results.length" class="jump-empty">{{ $t('Ingen sider passer «{0}».', [query]) }}</li>
      </ul>
      <p class="jump-hint">↑↓ {{ $t('velg') }} · Enter {{ $t('åpne') }} · Esc {{ $t('lukk') }}</p>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppIcon from './AppIcon.vue'
import { ADMIN_ITEMS } from '../services/adminMenu'

// ⌘K / Ctrl+K in the admin dashboard: type part of a page's name (or its section's) and press Enter to go there.
const emit = defineEmits(['close'])
const router = useRouter()
const query = ref('')
const active = ref(0)
const input = ref(null)

const fold = s => s.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/ø/g, 'o').replace(/æ/g, 'ae')
const results = computed(() => {
  const q = fold(query.value.trim())
  if (!q) return ADMIN_ITEMS
  // names that start with what you typed first, then names containing it, then section matches
  const scored = ADMIN_ITEMS.map(item => {
    const label = fold(item.label)
    const score = label.startsWith(q) ? 0 : label.split(/\s+/).some(w => w.startsWith(q)) ? 1 : label.includes(q) ? 2 : fold(item.section).includes(q) ? 3 : -1
    return { item, score }
  }).filter(x => x.score >= 0)
  return scored.sort((a, b) => a.score - b.score).map(x => x.item)
})
watch(query, () => { active.value = 0 })

function move(step) {
  const n = results.value.length
  if (n) active.value = (active.value + step + n) % n
}
function go(item) {
  if (!item) return
  emit('close')
  router.push(item.to)
}
onMounted(() => nextTick(() => input.value?.focus()))
</script>

<style scoped>
.jump-backdrop { position: fixed; inset: 0; z-index: 100; background: rgb(0 0 0 / 0.55); display: flex; justify-content: center; align-items: flex-start; padding: 12vh 16px 16px; }
.jump {
  width: 100%; max-width: 560px; background: var(--ink-raised); border: 1px solid rgb(var(--fg-rgb) / 0.08);
  border-radius: var(--radius-xl); box-shadow: var(--shadow-float); overflow: hidden;
}
.jump-field { display: flex; align-items: center; gap: 10px; padding: 14px 16px; border-bottom: 1px solid rgb(var(--fg-rgb) / 0.08); color: var(--text-dim); }
.jump-field :deep(svg) { width: 18px; height: 18px; flex-shrink: 0; }
.jump-field input { flex: 1; border: none; background: none; color: var(--text); font: inherit; font-size: 1rem; outline: none; padding: 0; }
.jump-list { list-style: none; margin: 0; padding: 6px; max-height: 50vh; overflow-y: auto; }
.jump-row { display: flex; align-items: center; gap: 10px; padding: 8px 10px; border-radius: 12px; cursor: pointer; color: var(--text); }
.jump-row.is-active { background: rgb(var(--primary-rgb) / 0.16); }
.jump-ic { width: 28px; height: 28px; border-radius: 9px; display: grid; place-items: center; background: var(--admin-tile, rgb(var(--fg-rgb) / 0.06)); color: var(--primary); flex-shrink: 0; }
.jump-ic :deep(svg) { width: 15px; height: 15px; }
.jump-label { flex: 1; min-width: 0; }
.jump-sec { font-size: 0.78rem; color: var(--text-dim); }
.jump-empty { padding: 14px 10px; color: var(--text-dim); }
.jump-hint { margin: 0; padding: 8px 16px; font-size: 0.75rem; color: var(--text-dim); border-top: 1px solid rgb(var(--fg-rgb) / 0.08); }
</style>
