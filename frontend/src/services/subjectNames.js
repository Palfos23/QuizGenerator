import axios from 'axios'
import { lang } from '../i18n'

// Subjects (films, countries, people...) are stored with their English name; a Norwegian name is set only where it
// differs. The server always talks in the English names - this swaps in the Norwegian ones on the way into the app,
// for every API response and room broadcast, so no game screen has to know about it. Answers typed or picked in
// Norwegian are turned back into the English name by the server (SubjectNameService).
// The page reloads when the language changes, so this is loaded at most once per page and only in Norwegian.

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
const RETRY_AFTER_MS = 60 * 1000

// Values under these keys are people (players, hosts) - never a subject, even if one happens to share a name.
const SKIP_KEYS = new Set(['displayName', 'playerName', 'hostName', 'userName', 'username', 'email', 'foundBy', 'nameNo'])

let names = null // Map<English name, Norwegian name>
let loading = null
let failedAt = 0

export const subjectNamesActive = lang === 'no'

// Only the games built on subjects - quiz questions, the daily quiz and the advent calendar are written per
// language already, and their text must never be rewritten (it may be saved back).
const GAME_PATHS = /^\/(grids|lineups|rooms|tension|bullseye|501|imposter-grids|penalty-shootouts)(\/|$|\?)/

/** Whether a response from this API path (relative, e.g. "/grids/4/play") can carry subject names. */
export function carriesSubjectNames(url) {
  return GAME_PATHS.test(String(url || ''))
}

export function loadSubjectNames() {
  if (!subjectNamesActive || names) return Promise.resolve()
  if (loading) return loading
  if (failedAt && Date.now() - failedAt < RETRY_AFTER_MS) return Promise.resolve()
  loading = axios.get(`${BASE_URL}/subject-names`, { timeout: 8000 })
    .then(r => {
      names = new Map((r.data || []).map(p => [p.name, p.nameNo]))
    })
    .catch(() => {
      // never hold a game back over names - English names it is, and try again in a minute
      failedAt = Date.now()
    })
    .finally(() => { loading = null })
  return loading
}

/** The name to show for a subject's (English) name. */
export function subjectName(name) {
  if (!names || typeof name !== 'string') return name
  return names.get(name) ?? names.get(name.trim()) ?? name
}

/** Swaps Norwegian subject names into a parsed response, in place. Returns the same value (or the swapped string). */
export function localizeSubjectNames(data) {
  if (!names || !names.size) return data
  return walk(data, 0)
}

function walk(value, depth) {
  if (typeof value === 'string') return subjectName(value)
  if (!value || typeof value !== 'object' || depth > 12) return value
  if (Array.isArray(value)) {
    for (let i = 0; i < value.length; i++) value[i] = walk(value[i], depth + 1)
    return value
  }
  for (const key of Object.keys(value)) {
    if (SKIP_KEYS.has(key)) continue
    value[key] = walk(value[key], depth + 1)
  }
  return value
}
