// The board being edited and the game being played: held in memory on this page only - nothing is kept in the
// browser. A signed-in user's boards live on their account (boardId: the saved board this is); the page warns before
// anything unsaved is lost by leaving or reloading (see CategoryBoardView).
import { computed, reactive } from 'vue'
import { t as _t } from '../../i18n'
import { normalizeTurnTimer } from '../../composables/useTurnTimer'

// where earlier versions kept a copy in the browser - read once, to rescue a board that was never saved (see below)
const OLD_KEYS = ['kategoribrett_v1', 'julebord_show_v1']
export const VALUES = [100, 200, 300, 400, 500]

let nextId = 1
export const uid = () => Date.now().toString(36) + (nextId++).toString(36)

export function emptyTile(value) {
  return { value, q: '', a: '', image: '', double: false, used: false }
}

export function emptyCategory(name = '') {
  return { id: uid(), name, tiles: VALUES.map(emptyTile) }
}

/** The board's looks (CategoryBoardView styles each); anything else, or none, is the first. */
export const THEMES = ['arcade', 'studio', 'paper']
export function normalizeTheme(t) {
  return THEMES.includes(t) ? t : 'arcade'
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
    theme: 'arcade', // the board's look: arcade | studio | paper - see THEMES
    turnTimer: 0, // automatic timer per question: 0 (off), 15, 30 or 60 s - see CategoryBoardView's onTurnTimeout
    teams: [emptyTeam(_t('Lag {0}', [1])), emptyTeam(_t('Lag {0}', [2]))],
    categories: [1, 2, 3, 4, 5].map(n => emptyCategory(_t('Kategori {0}', [n]))),
    final: { enabled: true, category: '', q: '', a: '', image: '' },
    editing: false, // a board is open in the editor (otherwise the page shows the list of boards)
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

export const state = reactive(fresh())

/**
 * A board that only ever lived in this browser (from before boards stopped being kept there), taken once and the old
 * copies removed: the page offers it as an unsaved board, so nobody loses one they never saved. Null if there is none
 * worth keeping - a copy of a board that is on the account is simply dropped, the account has it.
 */
export function takeOldBrowserCopy() {
  let found = null
  try {
    for (const key of OLD_KEYS) {
      const raw = localStorage.getItem(key)
      localStorage.removeItem(key)
      if (!raw || found) continue
      const old = JSON.parse(raw)
      const content = { ...old, rules: old.rules || 'turns' } // the julebord page's teams took turns
      const filled = (old.categories || []).some(c => (c.tiles || []).some(t => (t.q || '').trim()))
      const changedSinceSaved = !old.boardId || old.savedAs !== JSON.stringify(contentOf(content))
      if (filled && changedSinceSaved) found = content
    }
  } catch { /* unreadable: nothing to rescue */ }
  return found
}

/** Whether the board differs from what was last saved to (or opened from) the account. */
export const unsaved = computed(() => JSON.stringify(exportContent()) !== state.savedAs)
export function markSaved(id, updatedAt = null) {
  state.boardId = id
  state.savedAt = updatedAt
  state.savedAs = JSON.stringify(exportContent())
}

/** A save was refused because the board was saved from somewhere else in the meantime (see CategoryBoardSetup). */
export const sync = reactive({ conflict: false })

// Bumped whenever a different board is put in place - a save that was on its way for the previous one must not
// mark the new one as saved (see CategoryBoardSetup's save).
let generation = 0
export const currentBoard = () => generation

export function replaceState(next) {
  generation++
  // overwrite in place (never empty the state first: watchers may read it between two keys)
  const merged = { ...fresh(), ...next }
  Object.assign(state, merged)
  Object.keys(state).forEach(k => { if (!(k in merged)) delete state[k] })
}

/** A new, empty board - nothing to save until something is written in it. */
export function resetAll() {
  replaceState(fresh())
  state.savedAs = JSON.stringify(exportContent())
  sync.conflict = false
}
resetAll()

/** Changes that would be lost if the page closed now (a new board counts once something is written in it). */
export const dirty = computed(() => unsaved.value)

/** A game under way (points given or tiles played) - only this page knows its score. */
export const gameOn = computed(() => state.phase !== 'setup' && (state.log.length > 0 || state.categories.some(c => c.tiles.some(t => t.used))))

/** Only the content (teams, categories, final) - for saving to the account or a file, and loading again. */
export function exportContent() {
  return contentOf(state)
}
function contentOf(state) {
  return {
    title: state.title,
    rules: state.rules,
    minusOnWrong: state.minusOnWrong,
    timerSeconds: state.timerSeconds,
    turnTimer: state.turnTimer || 0,
    theme: normalizeTheme(state.theme),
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
    timerSeconds: data.timerSeconds === 0 ? 0 : Number(data.timerSeconds) || 30, // 0: no countdown button
    turnTimer: normalizeTurnTimer(data.turnTimer),
    theme: normalizeTheme(data.theme),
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
