import { computed, ref, watch } from 'vue'
import { t as _t } from '../i18n'
import api from '../services/api'

const NONE = '__none__'

/**
 * A filter on one field's value - its options are the distinct values found in the list (e.g. every category).
 * @param accessor  (item) => string|number
 * @param options.format  (value) => label to show for a value
 */
export function valueFilter(key, label, accessor, { format = v => String(v) } = {}) {
  return {
    key,
    label,
    options(items) {
      const values = new Map()
      let blanks = false
      for (const item of items) {
        const v = accessor(item)
        if (v == null || String(v).trim() === '') { blanks = true; continue }
        const k = String(v).trim()
        if (!values.has(k.toLowerCase())) values.set(k.toLowerCase(), k)
      }
      const opts = [...values.values()]
        .sort((a, b) => a.localeCompare(b, 'nb', { numeric: true }))
        .map(v => ({ value: v, label: format(v) }))
      if (blanks && opts.length) opts.push({ value: NONE, label: _t('(ikke satt)') })
      return opts
    },
    test(item, value) {
      const v = accessor(item)
      if (value === NONE) return v == null || String(v).trim() === ''
      return v != null && String(v).trim().toLowerCase() === value.toLowerCase()
    }
  }
}

/**
 * A filter on yes/no markings (can expire, left out of a game...) - pick one marking, or "no markings".
 * @param flags  array of { value, label, test: (item) => boolean }
 */
export function flagFilter(key, label, flags) {
  return {
    key,
    label,
    options(items) {
      const present = flags.filter(f => items.some(f.test))
      const opts = present.map(f => ({ value: f.value, label: f.label }))
      if (opts.length && items.some(item => !flags.some(f => f.test(item)))) {
        opts.push({ value: NONE, label: _t('Uten merking') })
      }
      return opts
    },
    test(item, value) {
      if (value === NONE) return !flags.some(f => f.test(item))
      const flag = flags.find(f => f.value === value)
      return flag ? flag.test(item) : true
    }
  }
}

/**
 * "Has an English version" - which boards of this content type (GRID, TENSION...) an admin has translated.
 * The ids are fetched from the server, and again whenever the list itself reloads.
 */
export function translationFilter(type) {
  const ids = ref(null)
  async function refresh() {
    try {
      ids.value = new Set(await api.adminTranslatedIds(type, 'en'))
    } catch (e) {
      ids.value = null // the filter just hides itself
    }
  }
  return {
    key: 'english',
    label: _t('Engelsk versjon'),
    refresh,
    options() {
      if (!ids.value) return []
      return [
        { value: 'yes', label: _t('Har engelsk versjon') },
        { value: 'no', label: _t('Mangler engelsk versjon') }
      ]
    },
    test(item, value) {
      if (!ids.value) return true
      return value === 'yes' ? ids.value.has(item.id) : !ids.value.has(item.id)
    }
  }
}


/**
 * Search + sort + paginate for the admin game-board list screens (Weekly grids,
 * Starting XI, Imposter, Bullseye, 501). Every one of those had the same
 * hand-rolled pagination; this folds search and sort in on top, consistently.
 *
 * @param source        ref/computed holding the full array of boards
 * @param options.searchFields  array of (item) => string|number - fields matched against the search box
 * @param options.sorts  array of { key, label, accessor, dir? } - the first entry is the default sort;
 *                        `dir` ('asc' | 'desc') is that sort's starting direction (default 'asc')
 * @param options.pageSize  rows per page (default 10)
 * @param options.filters  array of filters from valueFilter / flagFilter / translationFilter - shown as dropdowns
 *                          in BoardListToolbar; a filter with fewer than two choices for the current list is hidden
 */
export function useBoardList(source, { searchFields = [], sorts = [], pageSize = 10, filters = [] }) {
  const searchTerm = ref('')
  const filterValues = ref(Object.fromEntries(filters.map(f => [f.key, ''])))

  // What the toolbar shows: each filter with its choices for the list as it is now.
  const filterOptions = computed(() => {
    const items = source.value || []
    return filters
      .map(f => ({ key: f.key, label: f.label, options: f.options(items) }))
      .filter(f => f.options.length >= 2 || filterValues.value[f.key])
  })

  // Translation ids and the like are fetched alongside the list - and refetched when it reloads after a save.
  const refreshers = filters.filter(f => typeof f.refresh === 'function')
  if (refreshers.length) {
    refreshers.forEach(f => f.refresh())
    watch(source, () => refreshers.forEach(f => f.refresh()))
  }
  const sortKey = ref(sorts[0]?.key || '')
  const sortDir = ref(sorts[0]?.dir || 'asc')
  const page = ref(1)

  const activeSort = computed(() => sorts.find(s => s.key === sortKey.value) || sorts[0] || null)

  const filtered = computed(() => {
    let list = source.value || []

    for (const f of filters) {
      const value = filterValues.value[f.key]
      if (value) list = list.filter(item => f.test(item, value))
    }

    const term = searchTerm.value.trim().toLowerCase()
    if (term) {
      list = list.filter(item =>
        searchFields.some(f => String(f(item) ?? '').toLowerCase().includes(term))
      )
    }

    const sort = activeSort.value
    if (sort) {
      const dir = sortDir.value === 'asc' ? 1 : -1
      list = [...list].sort((a, b) => {
        let av = sort.accessor(a)
        let bv = sort.accessor(b)
        // Blanks always sink to the bottom, regardless of direction.
        if (av == null || av === '') return 1
        if (bv == null || bv === '') return -1
        if (typeof av === 'string') av = av.toLowerCase()
        if (typeof bv === 'string') bv = bv.toLowerCase()
        if (av < bv) return -1 * dir
        if (av > bv) return 1 * dir
        return 0
      })
    }

    return list
  })

  const totalPages = computed(() => Math.max(1, Math.ceil(filtered.value.length / pageSize)))
  const paged = computed(() => {
    const start = (page.value - 1) * pageSize
    return filtered.value.slice(start, start + pageSize)
  })

  // Any change to the result set jumps back to a valid page.
  watch([searchTerm, sortKey, sortDir, filterValues], () => { page.value = 1 }, { deep: true })
  watch(totalPages, (n) => { if (page.value > n) page.value = n })

  return { searchTerm, sortKey, sortDir, page, pageSize, filtered, paged, totalPages, sorts, filterValues, filterOptions }
}
