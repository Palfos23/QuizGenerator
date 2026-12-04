// The party board's whole state: kept in this browser only (localStorage), never sent anywhere.
import { reactive, watch } from 'vue'

const KEY = 'julebord_show_v1'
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
    title: 'Julequizen',
    minusOnWrong: false,
    timerSeconds: 30,
    teams: [emptyTeam('Lag 1'), emptyTeam('Lag 2')],
    categories: [emptyCategory('Kategori 1'), emptyCategory('Kategori 2'), emptyCategory('Kategori 3'), emptyCategory('Kategori 4'), emptyCategory('Kategori 5')],
    final: { enabled: true, category: '', q: '', a: '' },
    // the game itself
    phase: 'setup', // setup | board | final | end
    picking: null, // team id that chooses the next tile
    log: [] // { teamId, delta, label } - newest last, for undo
  }
}

function load() {
  try {
    const raw = localStorage.getItem(KEY)
    if (raw) return { ...fresh(), ...JSON.parse(raw) }
  } catch { /* a broken save starts over */ }
  return fresh()
}

export const state = reactive(load())

watch(state, s => {
  try { localStorage.setItem(KEY, JSON.stringify(s)) } catch { /* full storage: keep playing */ }
}, { deep: true })

export function replaceState(next) {
  const base = fresh()
  Object.keys(state).forEach(k => delete state[k])
  Object.assign(state, base, next)
}

export function resetAll() {
  replaceState(fresh())
}

/** Only the content (teams, categories, final) - for saving to a file and loading again. */
export function exportContent() {
  return {
    title: state.title,
    minusOnWrong: state.minusOnWrong,
    timerSeconds: state.timerSeconds,
    teams: state.teams.map(t => ({ name: t.name, players: t.players })),
    categories: state.categories.map(c => ({ name: c.name, tiles: c.tiles.map(t => ({ value: t.value, q: t.q, a: t.a, image: t.image, double: t.double })) })),
    final: { ...state.final }
  }
}

export function importContent(data) {
  if (!data || !Array.isArray(data.categories)) throw new Error('Fila ser ikke ut som et julebord-brett.')
  replaceState({
    title: data.title || 'Julequizen',
    minusOnWrong: !!data.minusOnWrong,
    timerSeconds: Number(data.timerSeconds) || 30,
    teams: (data.teams || []).map(t => ({ ...emptyTeam(t.name || 'Lag'), players: t.players || '' })),
    categories: data.categories.map(c => ({
      id: uid(),
      name: c.name || '',
      tiles: (c.tiles || []).map(t => ({ ...emptyTile(Number(t.value) || 100), q: t.q || '', a: t.a || '', image: t.image || '', double: !!t.double }))
    })),
    final: { enabled: true, category: '', q: '', a: '', ...(data.final || {}) }
  })
}

/** A small, filled-in board to try the game with. */
export function loadSample() {
  const cat = (name, rows) => ({ name, tiles: rows.map(([q, a], i) => ({ value: VALUES[i], q, a, image: '', double: false })) })
  const sample = {
    title: 'Julequizen',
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
      cat('Kontoret', [
        ['Hvem kommer alltid først på jobb?', '(Fyll inn selv)'],
        ['Hva er det mest brukte ordet i møtene våre?', '(Fyll inn selv)'],
        ['Hvem har lengst fartstid her?', '(Fyll inn selv)'],
        ['Hvilket år ble firmaet startet?', '(Fyll inn selv)'],
        ['Hvem sa: «…»?', '(Fyll inn selv)']
      ]),
      cat('2026', [
        ['Hvilket land arrangerte vinter-OL i 2026 (sammen med en annen by)?', 'Italia (Milano-Cortina)'],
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
