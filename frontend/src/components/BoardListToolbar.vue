<template>
  <div class="board-toolbar">
    <div class="field board-toolbar-search">
      <label>{{ $t('Søk') }}
        <input
          type="text"
          :value="search"
          :placeholder="placeholder"
          @input="$emit('update:search', $event.target.value)"
        />
      </label>
    </div>

    <div class="field board-toolbar-sort">
      <!-- The direction button sits inside the label, next to the dropdown, so it lines up with the dropdown
           (and with the filters beside it) instead of stretching down from the label text. -->
      <label>{{ $t('Sorter etter') }}
        <div class="board-toolbar-sort-row">
          <select :value="sortKey" @change="$emit('update:sortKey', $event.target.value)">
            <option v-for="s in sorts" :key="s.key" :value="s.key">{{ s.label }}</option>
          </select>
          <button
            type="button"
            class="board-toolbar-dir"
            :aria-label="sortDir === 'asc' ? $t('Sortert stigende, klikk for synkende') : $t('Sortert synkende, klikk for stigende')"
            :title="sortDir === 'asc' ? $t('Stigende') : $t('Synkende')"
            @click.prevent="$emit('update:sortDir', sortDir === 'asc' ? 'desc' : 'asc')"
          >
            <svg viewBox="0 0 16 16" width="14" height="14" aria-hidden="true">
              <path
                v-if="sortDir === 'asc'"
                d="M8 3.5v9M8 3.5 4.5 7M8 3.5 11.5 7"
                fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"
              />
              <path
                v-else
                d="M8 12.5v-9M8 12.5 4.5 9M8 12.5 11.5 9"
                fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"
              />
            </svg>
          </button>
        </div>
      </label>
    </div>

    <div v-for="f in filters" :key="f.key" class="field board-toolbar-filter">
      <label>{{ f.label }}
        <select :value="filterValues[f.key] || ''" :class="{ 'is-active': filterValues[f.key] }" @change="setFilter(f.key, $event.target.value)">
          <option value="">{{ $t('Alle') }}</option>
          <option v-for="o in f.options" :key="o.value" :value="o.value">{{ o.label }}</option>
        </select>
      </label>
    </div>

    <div v-if="search.trim() || anyFilter" class="board-toolbar-count">
      {{ filteredCount }} {{ $t('av') }} {{ totalCount }}
      <button v-if="anyFilter" type="button" class="board-toolbar-reset" @click="resetFilters">{{ $t('Nullstill filtre') }}</button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { t as _t } from '../i18n'
const props = defineProps({
  search: { type: String, default: '' },
  sortKey: { type: String, default: '' },
  sortDir: { type: String, default: 'asc' },
  sorts: { type: Array, default: () => [] },
  totalCount: { type: Number, default: 0 },
  filteredCount: { type: Number, default: 0 },
  placeholder: { type: String, default: _t('Søk…') },
  // From useBoardList: [{ key, label, options: [{ value, label }] }] and the chosen value per key ('' = all)
  filters: { type: Array, default: () => [] },
  filterValues: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['update:search', 'update:sortKey', 'update:sortDir', 'update:filterValues'])

const anyFilter = computed(() => Object.values(props.filterValues).some(Boolean))

function setFilter(key, value) {
  emit('update:filterValues', { ...props.filterValues, [key]: value })
}
function resetFilters() {
  emit('update:filterValues', Object.fromEntries(Object.keys(props.filterValues).map(k => [k, ''])))
}
</script>

<style scoped>
.board-toolbar {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  align-items: flex-end;
  margin-bottom: 20px;
  padding: 14px 16px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: rgb(var(--fg-rgb) / 0.06);
}
.board-toolbar .field { margin-bottom: 0; }
.board-toolbar-search { flex: 2; min-width: 200px; }
.board-toolbar-sort { flex: 1; min-width: 190px; }
.board-toolbar-filter { flex: 1; min-width: 160px; }
.board-toolbar-filter select.is-active { border-color: var(--gold); }
.board-toolbar-reset {
  margin-left: 8px;
  padding: 0;
  border: 0;
  background: none;
  color: var(--gold);
  font-size: 0.82rem;
  text-decoration: underline;
  cursor: pointer;
}
.board-toolbar-reset:active { transform: none; }

.board-toolbar-sort-row {
  display: flex;
  gap: 8px;
  align-items: stretch;
  margin-top: 8px;
}
.board-toolbar-sort-row select { flex: 1; min-width: 0; margin-top: 0; }

/* Same height, border and corners as the dropdown next to it - a small square, not a tall slab. */
.board-toolbar-dir {
  flex: 0 0 44px;
  width: 44px;
  min-height: 0;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgb(var(--fg-rgb) / 0.25);
  border-radius: var(--radius-md);
  background: var(--field-bg);
  color: var(--text-dim);
  box-shadow: none;
  cursor: pointer;
}
.board-toolbar-dir:hover {
  border-color: var(--gold);
  color: var(--text);
}
.board-toolbar-dir:active { transform: none; }

.board-toolbar-count {
  font-size: 0.82rem;
  color: var(--text-dim);
  white-space: nowrap;
  padding-bottom: 10px;
}
</style>
