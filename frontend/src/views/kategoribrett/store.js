// The category board's working copy and the game in progress: kept in this browser (localStorage). A signed-in user
// can also save the board itself (not the game) to their account - boardId is then the saved board it came from.
import { computed, reactive, watch } from 'vue'
import api from '../../services/api'
import { t as _t } from '../../i18n'

const KEY = 'kategoribrett_v1'
const OLD_KEY = 'julebord_show_v1' // the admin-only julebord page this grew out of
export const VALUES = [100, 200, 300, 400, 500]

let nextId = 1
export const uid = () => Date.now().toString(36) + (nextId++).toString(36)

export function emptyTile(value) {
  return { value, q: '', a: '', image: '', double: false, used: false }
}

export function emptyCategory(name = '') {
  return { id: uid(), name, tiles: VALUES.map(emptyTile) }
}

export function emptyTeam(name) {
  return { id: uid(), name, players: '', score: 0 }
}

function fresh() {
  return {
    title: '',
    rules: 'classic', // classic: every team may answer | turns: the teams take turns
    minusOnWrong: false, // only for 'turns' - classic always takes the value off a wrong answer
    timerSeconds: 30,
    teams: [emptyTeam(_t('Lag {0}', [1])), emptyTeam(_t('Lag {0}', [2]))],
    categories: [1, 2, 3, 4, 5].map(n => emptyCategory(_t('Kategori {0}', [n]))),
    final: { enabled: true, category: '', q: '', a: '', image: '' },
    // the game itself
    phase: 'setup', // setup | board | final | end
    picking: null, // team id that chooses the next tile
    log: [], // { teamId, delta, label } - newest last, for undo
    // saving
    boardId: null, // the saved board this is (null: only in this browser)
    savedAs: null, // exportContent() as JSON when last saved or opened - to tell if there are unsaved changes
    savedAt: null // the saved board's version (its updatedAt) this copy is based on - to spot newer saves elsewhere
  }
}

function load() {
  try {
    const raw = localStorage.getItem(KEY) || localStorage.getItem(OLD_KEY)
    if (raw) {
      const old = JSON.parse(raw)
      // the julebord page had no rule choice: its teams took turns
      if (!old.rules) old.rules = 'turns'
      return { ...fresh(), ...old }
    }
  } catch { /* a broken save starts over */ }
  return fresh()
}

export const state = reactive(load())

watch(state, s => {
  try {
    localStorage.setItem(KEY, JSON.stringify(s))
    localStorage.removeItem(OLD_KEY)
  } catch { /* full storage: keep playing */ }
}, { deep: true })

/** Whether the board differs from what was last saved to (or opened from) the account. */
export const unsaved = computed(() => JSON.stringify(exportContent()) !== state.savedAs)
export function markSaved(id, updatedAt = null) {
  state.boardId = id
  state.savedAt = updatedAt
  state.savedAs = JSON.stringify(exportContent())
}

/**
 * The working copy lives in this browser, but the board may have been saved from another device since. Called when
 * the page opens: a copy with no changes of its own quietly becomes the newest saved version; one with unsaved
 * changes is flagged as a conflict for the user to settle (see CategoryBoardSetup). Returns what happened.
 */
export const sync = reactive({ conflict: false, result: null })
export async function syncWithAccount() {
  sync.result = await checkAccount()
  return sync.result
}
async function checkAccount() {
  if (!state.boardId) return 'none'
  let server
  try {
    server = await api.fetchPartyBoard(state.boardId)
  } catch (e) {
    if (e.response?.status === 404) { // deleted (maybe on another device): keep the copy, as a new unsaved board
      state.boardId = null
      state.savedAt = null
      state.savedAs = null
      return 'gone'
    }
    return 'offline'
  }
  if (server.updatedAt === state.savedAt) return 'same'
  if (!unsaved.value) {
    importContent(server.content, server.id, server.updatedAt)
    return 'updated'
  }
  sync.conflict = true
  return 'conflict'
}

export function replaceState(next) {
  // overwrite in place (never empty the state first: watchers may read it between two keys)
  const merged = { ...fresh(), ...next }
  Object.assign(state, merged)
  Object.keys(state).forEach(k => { if (!(k in merged)) delete state[k] })
}

export function resetAll() {
  replaceState(fresh())
  sync.conflict = false
}

/** Only the content (teams, categories, final) - for saving to a file and loading again. */
export function exportContent() {
  return {
    title: state.title,
    rules: state.rules,
    minusOnWrong: state.minusOnWrong,
    timerSeconds: state.timerSeconds,
    teams: state.teams.map(t => ({ name: t.name, players: t.players })),
    categories: state.categories.map(c => ({ name: c.name, tiles: c.tiles.map(t => ({ value: t.value, q: t.q, a: t.a, image: t.image, double: t.double })) })),
    final: { ...state.final }
  }
}

/** Replaces the board with this content (from a file, the account or the sample) and starts a fresh game. */
export function importContent(data, boardId = null, updatedAt = null) {
  if (!data || !Array.isArray(data.categories)) throw new Error(_t('Fila ser ikke ut som et Kategorikamp-brett.'))
  replaceState({
    title: data.title || '',
    rules: data.rules === 'turns' ? 'turns' : 'classic',
    minusOnWrong: !!data.minusOnWrong,
    timerSeconds: Number(data.timerSeconds) || 30,
    teams: (data.teams || []).map((t, i) => ({ ...emptyTeam(t.name || _t('Lag {0}', [i + 1])), players: t.players || '' })),
    categories: data.categories.map(c => ({
      id: uid(),
      name: c.name || '',
      tiles: (c.tiles || []).map(t => ({ ...emptyTile(Number(t.value) || 100), q: t.q || '', a: t.a || '', image: t.image || '', double: !!t.double }))
    })),
    final: { enabled: true, category: '', q: '', a: '', image: '', ...(data.final || {}) }
  })
  sync.conflict = false
  if (boardId) markSaved(boardId, updatedAt)
}

/** A small, filled-in board to try the game with. */
export function loadSample() {
  const cat = (name, rows) => ({ name, tiles: rows.map(([q, a], i) => ({ value: VALUES[i], q, a, image: '', double: false })) })
  const sample = {
    title: 'Julequizen',
    rules: 'classic',
    teams: [{ name: 'Nissene', players: '' }, { name: 'Reinsdyrene', players: '' }],
    categories: [
      cat('Jul i Norge', [
        ['Hva heter grøten nissen skal ha på julaften?', 'Risengrynsgrøt (med smørklatt)'],
        ['Hva spiser flest nordmenn til middag på julaften?', 'Ribbe'],
        ['Hvilken by gir Norge juletreet på Trafalgar Square hvert år?', 'Oslo'],
        ['Hvor mange slag kaker skal man ha til jul, ifølge tradisjonen?', 'Syv (sju slag)'],
        ['Hvilket år ble «Tre nøtter til Askepott» første gang vist på NRK?', '1975']
      ]),
      cat('Julefilmer', [
        ['Hvem stjal julen i Dr. Seuss sin bok?', 'Grinchen'],
        ['I hvilken by forsvinner Kevin i «Alene hjemme 2»?', 'New York'],
        ['Hva heter reinsdyret i «Frost»?', 'Sven'],
        ['Hvem spiller Buddy i filmen «Elf»?', 'Will Ferrell'],
        ['Hvilken film fra 1946 handler om George Bailey?', '«It\'s a Wonderful Life»']
      ]),
      cat('Musikk', [
        ['Hvem sang «Last Christmas» i 1984?', 'Wham!'],
        ['Hvilket norsk band ga ut «Take On Me»?', 'a-ha'],
        ['Hvor mange strenger har en vanlig gitar?', '6'],
        ['Med hvilken sang vant Alexander Rybak Eurovision i 2009?', '«Fairytale»'],
        ['Hvem skrev melodien til «Ja, vi elsker»?', 'Rikard Nordraak']
      ]),
      cat('2026', [
        ['Hvilket land arrangerte vinter-OL i 2026?', 'Italia (Milano og Cortina)'],
        ['Hvilke tre land arrangerte fotball-VM for menn i 2026?', 'USA, Canada og Mexico'],
        ['Hvilket år arrangerte Norge sist vinter-OL - og hvor?', '1994, Lillehammer'],
        ['Hvilken dato er julaften i 2026 - og hvilken ukedag?', 'Torsdag 24. desember'],
        ['Hvor mange dager er det mellom 1. desember og julaften (begge tatt med)?', '24']
      ]),
      cat('Gjett tallet', [
        ['Hvor mange reinsdyr har julenissen (med Rudolf)?', '9'],
        ['Hvor mange gaver får man totalt i «The Twelve Days of Christmas»?', '364'],
        ['Hvor mange grader er det i en rett vinkel?', '90'],
        ['Hvor høyt er Galdhøpiggen (meter)?', '2469'],
        ['Hvor mange tangenter har et vanlig piano?', '88']
      ])
    ],
    final: { enabled: true, category: 'Juletradisjoner', q: 'I hvilket land startet tradisjonen med å pynte juletre inne?', a: 'Tyskland' }
  }
  sample.categories[2].tiles[3].double = true
  importContent(sample)
}
