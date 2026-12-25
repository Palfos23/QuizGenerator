import axios from 'axios'
import auth from './auth'
import adventAdmin from './adventAdmin'
import router from '../router'
import { lang } from '../i18n'
import { carriesSubjectNames, loadSubjectNames, localizeSubjectNames, subjectNamesActive } from './subjectNames'

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
})

// A suggestion-list request that hangs would otherwise leave an answer box on "Loading…"
// forever (axios has no timeout by default) - past this it fails, and the loader retries.
const OPTIONS_TIMEOUT_MS = 15000

client.interceptors.request.use(config => {
  // Lets the server answer in the language the page is showing (error messages, emails, PDF labels)
  config.headers['Accept-Language'] = lang === 'en' ? 'en' : 'nb'
  if (auth.state.token) {
    config.headers.Authorization = `Bearer ${auth.state.token}`
  }
  // the game master's page of the advent calendar has its own password on top of the admin login
  if (adventAdmin.state.password && String(config.url || '').startsWith('/admin/advent')) {
    config.headers['X-Advent-Password'] = adventAdmin.state.password
  }
  return config
})

client.interceptors.response.use(
  async response => {
    // Norwegian names for subjects (films, countries...) in the games - see subjectNames.js. Admin pages edit
    // the stored English names, so they get them untouched.
    if (subjectNamesActive && response.data && typeof response.data === 'object' && carriesSubjectNames(response.config?.url)) {
      await loadSubjectNames()
      response.data = localizeSubjectNames(response.data)
    }
    return response
  },
  error => {
    // a password the server turns away (403 - never 401, which would log the admin out) puts the password prompt back
    if (error.response?.status === 403 && String(error.config?.url || '').startsWith('/admin/advent')) {
      adventAdmin.clear()
    }
    if (auth.state.token && (error.response?.status === 401 || auth.isTokenExpired())) {
      auth.logout()
      router.push('/')
    }
    return Promise.reject(error)
  }
)

export default {
  // --- Admin: Norwegian / English versions of a game board's text (see TranslationEditor) ---
  adminTranslatedIds(type, lang = 'en') {
    return client.get(`/admin/translations/${type}/translated`, { params: { lang } }).then(r => r.data)
  },
  adminGetTranslations(type, id) {
    return client.get(`/admin/translations/${type}/${id}`).then(r => r.data)
  },
  // --- Admin: tomorrow's daily quiz, before it goes live ---
  adminDailyQuizPreview() {
    return client.get('/admin/daily-quiz/preview').then(r => r.data)
  },
  adminDailyQuizReplace(questionId) {
    return client.post('/admin/daily-quiz/preview/replace', { questionId }).then(r => r.data)
  },
  adminDailyQuizChoose(questionId, newQuestionId) {
    return client.post('/admin/daily-quiz/preview/choose', { questionId, newQuestionId }).then(r => r.data)
  },
  adminDailyQuizCandidates(forQuestionId, term, filter = 'ALL') {
    return client.get('/admin/daily-quiz/preview/candidates', { params: { forQuestionId, term, filter } }).then(r => r.data)
  },
  // A new topical ("Aktuelt") question, written straight into tomorrow's quiz in place of questionId
  adminDailyQuizWrite(questionId, question) {
    return client.post('/admin/daily-quiz/preview/write', { questionId, question }).then(r => r.data)
  },
  // --- Admin: topical ("Aktuelt") questions - daily quiz only, used once, queued until their last day ---
  adminTopicalQuestions() {
    return client.get('/admin/daily-quiz/topical').then(r => r.data)
  },
  adminCreateTopicalQuestion(question) {
    return client.post('/admin/daily-quiz/topical', question).then(r => r.data)
  },
  adminUpdateTopicalQuestion(id, question) {
    return client.put(`/admin/daily-quiz/topical/${id}`, question).then(r => r.data)
  },
  adminDeleteTopicalQuestion(id) {
    return client.delete(`/admin/daily-quiz/topical/${id}`)
  },
  adminDailyQuizAddExclusion(kind, value) {
    return client.post('/admin/daily-quiz/preview/exclusions', { kind, value }).then(r => r.data)
  },
  adminDailyQuizRemoveExclusion(kind, value) {
    return client.post('/admin/daily-quiz/preview/exclusions/remove', { kind, value }).then(r => r.data)
  },
  // --- Admin: planning Ukens grid - which pooled grid each week gets (drawn at random, changeable until it locks) ---
  adminWeeklyGridPlan() {
    return client.get('/admin/weekly-grid/plan').then(r => r.data)
  },
  adminWeeklyGridReroll(week) {
    return client.post(`/admin/weekly-grid/plan/${week}/reroll`).then(r => r.data)
  },
  adminWeeklyGridChoose(week, gridId) {
    return client.post(`/admin/weekly-grid/plan/${week}/choose`, { gridId }).then(r => r.data)
  },
  adminWeeklyGridKeep(week) {
    return client.post(`/admin/weekly-grid/plan/${week}/keep`).then(r => r.data)
  },
  adminWeeklyGridPool(search) {
    return client.get('/admin/weekly-grid/pool', { params: { search } }).then(r => r.data)
  },
  // Ukens Starting XI - the same planning as Ukens grid (AdminWeeklyLineupController)
  adminWeeklyLineupPlan() {
    return client.get('/admin/weekly-lineup/plan').then(r => r.data)
  },
  adminWeeklyLineupReroll(week) {
    return client.post(`/admin/weekly-lineup/plan/${week}/reroll`).then(r => r.data)
  },
  adminWeeklyLineupChoose(week, gridId) {
    return client.post(`/admin/weekly-lineup/plan/${week}/choose`, { gridId }).then(r => r.data)
  },
  adminWeeklyLineupKeep(week) {
    return client.post(`/admin/weekly-lineup/plan/${week}/keep`).then(r => r.data)
  },
  adminWeeklyLineupPool(search) {
    return client.get('/admin/weekly-lineup/pool', { params: { search } }).then(r => r.data)
  },
  adminExportTranslations(onlyMissing) {
    return client.get('/admin/translations/export', { params: { onlyMissing } }).then(r => r.data)
  },
  adminImportTranslations(items, overwrite) {
    return client.post('/admin/translations/import', items, { params: { overwrite } }).then(r => r.data)
  },
  adminSaveTranslations(type, id, values) {
    return client.put(`/admin/translations/${type}/${id}`, values).then(r => r.data)
  },

  // --- Auth ---
  loginWithGoogle(idToken) {
    return client.post('/auth/google', { idToken }).then(r => r.data)
  },
  // The iPhone app's Sign in with Apple - see services/nativeLogin.js
  loginWithApple(credentials) {
    return client.post('/auth/apple', credentials).then(r => r.data)
  },
  loginAsAdmin(username, password) {
    return client.post('/auth/admin/login', { username, password }).then(r => r.data)
  },
  // Regular users who'd rather not use Google - a second, independent sign-in
  // method on the same AppUser table (see AuthService#registerWithPassword).
  // Doesn't log the caller in - the account starts unverified, so there's no
  // token to hand back yet (see verifyEmail below).
  register(email, password, name, leagueCode = null) {
    return client.post('/auth/register', { email, password, name, leagueCode }).then(r => r.data)
  },
  loginWithPassword(email, password) {
    return client.post('/auth/login', { email, password }).then(r => r.data)
  },
  // Always resolves (no error path to handle) - the backend responds the same
  // way whether or not the email is registered, on purpose. See
  // AuthService#requestPasswordReset.
  requestPasswordReset(email) {
    return client.post('/auth/forgot-password', { email }).then(r => r.data)
  },
  resetPassword(token, newPassword) {
    return client.post('/auth/reset-password', { token, newPassword }).then(r => r.data)
  },
  // Confirms the token from a "verify your email" link and logs the caller in.
  verifyEmail(token) {
    return client.post('/auth/verify-email', { token }).then(r => r.data)
  },
  // Same "always resolves" shape as requestPasswordReset - see its comment.
  resendVerification(email) {
    return client.post('/auth/resend-verification', { email }).then(r => r.data)
  },
  // Fixes a mistyped address on a never-confirmed account (the password proves it's theirs) - a new link goes there.
  changeUnverifiedEmail(email, password, newEmail, leagueCode) {
    return client.post('/auth/change-unverified-email', { email, password, newEmail, leagueCode }).then(r => r.data)
  },
  // No account created - just a JWT good for joining one room (see
  // AuthService#loginAsGuest and RoomController's guest-vs-host rules).
  loginAsGuest(displayName) {
    return client.post('/auth/guest', { displayName }).then(r => r.data)
  },
  // Silently swaps the current (still-valid) token for a fresh one - see
  // App.vue's checkSessionTimers, which calls this well before the token
  // would actually expire so an active tab never hits that wall.
  refreshToken() {
    return client.post('/auth/refresh').then(r => r.data)
  },

  // --- Public quiz endpoints (require a logged-in user) ---
  generateQuiz(payload) {
    return client.post('/quiz/generate', payload).then(r => r.data)
  },
  replaceQuestion(payload) {
    return client.post('/quiz/replace-question', payload).then(r => r.data)
  },
  addQuestions(payload) {
    return client.post('/quiz/add-questions', payload).then(r => r.data)
  },
  searchQuestions(language, search, category, labelIds = []) {
    const query = new URLSearchParams({ language })
    if (search) query.set('search', search)
    if (category) query.set('category', category)
    labelIds.forEach(id => query.append('labelIds', String(id)))
    return client.get(`/quiz/search-questions?${query.toString()}`).then(r => r.data)
  },
  getCategories(language) {
    return client.get(`/quiz/categories?language=${language}`).then(r => r.data)
  },
  exportPdf(quiz, includeAnswers) {
    return client.post(`/quiz/export/pdf?includeAnswers=${includeAnswers}`, quiz, {
      responseType: 'blob'
    }).then(r => r.data)
  },

  // --- My Quizzes (explicitly saved, not auto-saved on generate) ---
  saveQuiz(quiz) {
    return client.post('/quiz/saved', quiz).then(r => r.data)
  },
  listSavedQuizzes() {
    return client.get('/quiz/saved').then(r => r.data)
  },
  getSavedQuiz(id) {
    return client.get(`/quiz/saved/${id}`).then(r => r.data)
  },
  updateSavedQuiz(id, quiz) {
    return client.put(`/quiz/saved/${id}`, quiz).then(r => r.data)
  },
  deleteSavedQuiz(id) {
    return client.delete(`/quiz/saved/${id}`)
  },

  // --- Admin endpoints (require ADMIN role) ---
  adminListQuestions() {
    return client.get('/admin/questions').then(r => r.data)
  },
  adminGetQuestion(id) {
    return client.get(`/admin/questions/${id}`).then(r => r.data)
  },
  adminCreateQuestion(payload) {
    return client.post('/admin/questions', payload).then(r => r.data)
  },

  // --- Question labels ---
  fetchQuestionLabels() {
    return client.get('/quiz/labels').then(r => r.data)
  },
  adminListQuestionLabels() {
    return client.get('/admin/question-labels').then(r => r.data)
  },
  adminCreateQuestionLabel(name) {
    return client.post('/admin/question-labels', { name }).then(r => r.data)
  },
  adminUpdateQuestionLabel(id, name) {
    return client.put(`/admin/question-labels/${id}`, { name }).then(r => r.data)
  },
  adminDeleteQuestionLabel(id) {
    return client.delete(`/admin/question-labels/${id}`)
  },
  adminUpdateQuestion(id, payload) {
    return client.put(`/admin/questions/${id}`, payload).then(r => r.data)
  },
  adminDeleteQuestion(id) {
    return client.delete(`/admin/questions/${id}`)
  },
  // A question's picture fetched by our own server, for hosts that don't let the browser read it onto a canvas.
  adminQuestionPhoto(questionId) {
    return client.get(`/admin/images/question/${questionId}`, { responseType: 'blob' }).then(r => r.data)
  },
  adminUploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return client.post('/admin/images', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }).then(r => r.data)
  },
  adminImportCsv(file) {
    const formData = new FormData()
    formData.append('file', file)
    return client.post('/admin/questions/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }).then(r => r.data)
  },
  adminRenameCategory(from, to) {
    return client.post('/admin/questions/categories/rename', { from, to }).then(r => r.data)
  },
  adminGetStats() {
    return client.get('/admin/questions/stats').then(r => r.data)
  },
  adminAddStarterPack() {
    return client.post('/admin/questions/starter-pack').then(r => r.data)
  },

  // --- Weekly grids: user-facing ---
  getActiveGrids() {
    return client.get('/grids/active').then(r => r.data)
  },
  getArchiveGrids() {
    return client.get('/grids/archive').then(r => r.data)
  },
  getFutureGrids() {
    return client.get('/grids/future').then(r => r.data)
  },
  getBattleEligibleGrids() {
    return client.get('/grids/battle-eligible').then(r => r.data)
  },
  fetchGridBattleRoundChoices(count, excludeIds) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    return client.get(`/grids/battle-round-choices?${params.toString()}`).then(r => r.data)
  },
  // Read-only peek for the dashboard - doesn't start the grid
  getGridPreview(id) {
    return client.get(`/grids/${id}/preview`).then(r => r.data)
  },
  getGridPlayState(id) {
    return client.get(`/grids/${id}/play`).then(r => r.data)
  },
  searchGridCandidates(id, search) {
    return client.get(`/grids/${id}/candidates?search=${encodeURIComponent(search || '')}`).then(r => r.data)
  },
  getMultiplayerGridStart(id) {
    return client.get(`/grids/${id}/multiplayer-start`).then(r => r.data)
  },
  getMultiplayerGridReveal(id) {
    return client.get(`/grids/${id}/multiplayer-reveal`).then(r => r.data)
  },
  submitMultiplayerGridGuess(id, athleteId, revealedEntryIds) {
    return client.post(`/grids/${id}/multiplayer-guess`, { athleteId, revealedEntryIds }).then(r => r.data)
  },
  submitGridGuess(id, athleteId) {
    return client.post(`/grids/${id}/guess`, { athleteId }).then(r => r.data)
  },
  enterGridOvertime(id) {
    return client.post(`/grids/${id}/overtime`).then(r => r.data)
  },
  revealGrid(id) {
    return client.post(`/grids/${id}/reveal`).then(r => r.data)
  },
  getGridWeeklyStandings() {
    return client.get('/grids/weekly-standings').then(r => r.data)
  },
  getGridScoreboard(id) {
    return client.get(`/grids/${id}/scoreboard`).then(r => r.data)
  },
  setGridLeaderboardPreference(id, include) {
    return client.put(`/grids/${id}/leaderboard-preference?include=${include}`)
  },
  revealAllGridEntries(id) {
    return client.get(`/grids/${id}/reveal-all`).then(r => r.data)
  },

  // --- Weekly grids: admin ---
  adminListGrids() {
    return client.get('/admin/grids').then(r => r.data)
  },
  adminGetGrid(id) {
    return client.get(`/admin/grids/${id}`).then(r => r.data)
  },
  adminCreateGrid(payload) {
    return client.post('/admin/grids', payload).then(r => r.data)
  },

  // --- Starting XI: user-facing (solo/weekly - persisted server-side) ---
  getActiveLineups() {
    return client.get('/lineups/active').then(r => r.data)
  },
  getArchiveLineups() {
    return client.get('/lineups/archive').then(r => r.data)
  },
  listLineups() {
    return client.get('/lineups').then(r => r.data)
  },
  getLineupPlayState(id) {
    return client.get(`/lineups/${id}/play`).then(r => r.data)
  },
  searchLineupCandidates(id, search) {
    return client.get(`/lineups/${id}/candidates?search=${encodeURIComponent(search || '')}`).then(r => r.data)
  },
  submitLineupGuess(id, athleteId) {
    return client.post(`/lineups/${id}/guess`, { athleteId }).then(r => r.data)
  },
  revealLineup(id) {
    return client.post(`/lineups/${id}/reveal`).then(r => r.data)
  },
  getLineupWeeklyStandings() {
    return client.get('/lineups/weekly-standings').then(r => r.data)
  },
  getLineupScoreboard(id) {
    return client.get(`/lineups/${id}/scoreboard`).then(r => r.data)
  },
  setLineupLeaderboardPreference(id, include) {
    return client.put(`/lineups/${id}/leaderboard-preference?include=${include}`)
  },
  fetchLineupBattleRoundChoices(count, excludeIds) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    return client.get(`/lineups/battle-round-choices?${params.toString()}`).then(r => r.data)
  },

  // --- Starting XI: local pass-and-play (stateless - no persisted attempt) ---
  getMultiplayerLineupStart(id) {
    return client.get(`/lineups/${id}/multiplayer-start`).then(r => r.data)
  },
  getMultiplayerLineupReveal(id) {
    return client.get(`/lineups/${id}/multiplayer-reveal`).then(r => r.data)
  },
  revealAllLineupSlots(id) {
    return client.get(`/lineups/${id}/reveal-all`).then(r => r.data)
  },
  submitMultiplayerLineupGuess(id, athleteId, revealedEntryIds) {
    return client.post(`/lineups/${id}/multiplayer-guess`, { athleteId, revealedEntryIds }).then(r => r.data)
  },

  // --- Starting XI: admin ---
  adminListLineups() {
    return client.get('/admin/lineups').then(r => r.data)
  },
  adminGetLineup(id) {
    return client.get(`/admin/lineups/${id}`).then(r => r.data)
  },
  adminCreateLineup(payload) {
    return client.post('/admin/lineups', payload).then(r => r.data)
  },
  adminUpdateLineup(id, payload) {
    return client.put(`/admin/lineups/${id}`, payload).then(r => r.data)
  },
  adminDeleteLineup(id) {
    return client.delete(`/admin/lineups/${id}`)
  },

  // --- Online Starting XI Battle ---
  getLineupBattleState(code) {
    return client.get(`/rooms/${code}/lineup-battle/state`).then(r => r.data)
  },
  rerollLineupBattleChoices(code) {
    return client.post(`/rooms/${code}/lineup-battle/reroll-choices`).then(r => r.data)
  },
  chooseLineupBattleLineup(code, lineupId) {
    return client.post(`/rooms/${code}/lineup-battle/choose-lineup`, { lineupId }).then(r => r.data)
  },
  submitLineupBattleGuess(code, athleteId) {
    return client.post(`/rooms/${code}/lineup-battle/guess`, { athleteId }).then(r => r.data)
  },
  skipLineupBattleTurn(code) {
    return client.post(`/rooms/${code}/lineup-battle/skip`).then(r => r.data)
  },
  advanceLineupBattleLineup(code) {
    return client.post(`/rooms/${code}/lineup-battle/next-lineup`).then(r => r.data)
  },

  // --- Penalty Shootout: pool + local pass-and-play/solo (stateless - no persisted attempt) ---
  fetchPenaltyShootouts() {
    return client.get('/penalty-shootouts').then(r => r.data)
  },
  fetchPenaltyShootoutRoundChoices(count, excludeIds) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    return client.get(`/penalty-shootouts/round-choices?${params.toString()}`).then(r => r.data)
  },
  getPenaltyShootoutStart(id) {
    return client.get(`/penalty-shootouts/${id}/start`).then(r => r.data)
  },
  searchPenaltyShootoutCandidates(id, search) {
    const query = search ? `?search=${encodeURIComponent(search)}` : ''
    return client.get(`/penalty-shootouts/${id}/candidates${query}`).then(r => r.data)
  },
  submitPenaltyShootoutGuess(id, athleteId, revealedKickIds) {
    return client.post(`/penalty-shootouts/${id}/guess`, { athleteId, revealedKickIds }).then(r => r.data)
  },
  revealAllPenaltyShootoutKicks(id) {
    return client.get(`/penalty-shootouts/${id}/reveal-all`).then(r => r.data)
  },

  // --- Penalty Shootout: admin ---
  adminListPenaltyShootouts() {
    return client.get('/admin/penalty-shootouts').then(r => r.data)
  },
  adminGetPenaltyShootout(id) {
    return client.get(`/admin/penalty-shootouts/${id}`).then(r => r.data)
  },
  adminCreatePenaltyShootout(payload) {
    return client.post('/admin/penalty-shootouts', payload).then(r => r.data)
  },
  adminUpdatePenaltyShootout(id, payload) {
    return client.put(`/admin/penalty-shootouts/${id}`, payload).then(r => r.data)
  },
  adminDeletePenaltyShootout(id) {
    return client.delete(`/admin/penalty-shootouts/${id}`)
  },

  // --- Flashback: local pass-and-play (stateless - no persisted attempt) ---
  fetchFlashbackRoundChoices(count, excludeIds) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    return client.get(`/flashback/round-choices?${params.toString()}`).then(r => r.data)
  },

  // --- Flashback: admin ---
  adminListFlashbackYears() {
    return client.get('/admin/flashback').then(r => r.data)
  },
  adminGetFlashbackYear(id) {
    return client.get(`/admin/flashback/${id}`).then(r => r.data)
  },
  adminCreateFlashbackYear(payload) {
    return client.post('/admin/flashback', payload).then(r => r.data)
  },
  adminUpdateFlashbackYear(id, payload) {
    return client.put(`/admin/flashback/${id}`, payload).then(r => r.data)
  },
  adminDeleteFlashbackYear(id) {
    return client.delete(`/admin/flashback/${id}`)
  },

  // --- Athlete pools: admin ---
  adminListAthletePools() {
    return client.get('/admin/athlete-pools').then(r => r.data)
  },
  adminGetAthletePool(id) {
    return client.get(`/admin/athlete-pools/${id}`).then(r => r.data)
  },
  adminCreateAthletePool(payload) {
    return client.post('/admin/athlete-pools', payload).then(r => r.data)
  },
  adminUpdateAthletePool(id, payload) {
    return client.put(`/admin/athlete-pools/${id}`, payload).then(r => r.data)
  },
  adminDeleteAthletePool(id) {
    return client.delete(`/admin/athlete-pools/${id}`)
  },
  adminUpdateGrid(id, payload) {
    return client.put(`/admin/grids/${id}`, payload).then(r => r.data)
  },
  adminDeleteGrid(id) {
    return client.delete(`/admin/grids/${id}`)
  },

  // --- Athlete roster: admin ---
  adminSearchAthletes(params = {}) {
    const query = new URLSearchParams()
    if (params.sport) query.set('sport', params.sport)
    if (params.team) query.set('team', params.team)
    if (params.name) query.set('name', params.name)
    return client.get(`/admin/athletes?${query.toString()}`).then(r => r.data)
  },
  adminCreateAthlete(payload) {
    return client.post('/admin/athletes', payload).then(r => r.data)
  },
  // only the Norwegian names: [{ id, nameNo }] - see AdminAthletesView's CSV import
  adminUpdateNorwegianNames(names) {
    return client.put('/admin/athletes/norwegian-names', names).then(r => r.data)
  },
  adminCreateAthletesBulk(payloads) {
    return client.post('/admin/athletes/bulk', payloads).then(r => r.data)
  },
  adminGetAthlete(id) {
    return client.get(`/admin/athletes/${id}`).then(r => r.data)
  },
  adminUpdateAthlete(id, payload) {
    return client.put(`/admin/athletes/${id}`, payload).then(r => r.data)
  },
  adminFindDuplicateAthletes({ sport, maxDistance } = {}) {
    const query = new URLSearchParams()
    if (sport) query.set('sport', sport)
    if (maxDistance !== undefined && maxDistance !== null) query.set('maxDistance', maxDistance)
    return client.get(`/admin/athletes/duplicates?${query.toString()}`).then(r => r.data)
  },
  // Every quiz type (Grid, Starting XI, Bullseye, 501, Imposter, Penalty
  // Shootout) that references this subject - [{gameType, id, title, isCorrectAnswer}].
  adminGetAthleteUsage(id) {
    return client.get(`/admin/athletes/${id}/usage`).then(r => r.data)
  },
  adminDeleteAthlete(id, force = false) {
    return client.delete(`/admin/athletes/${id}?force=${force}`)
  },

  // --- Clubs: admin ---
  // --- Grid categories (replaces the old fixed Sport list) ---
  fetchGridCategories() {
    return client.get('/grids/categories').then(r => r.data)
  },
  adminListGridCategories() {
    return client.get('/admin/grid-categories').then(r => r.data)
  },
  adminCreateGridCategory(name, groupLabel) {
    return client.post('/admin/grid-categories', { name, groupLabel }).then(r => r.data)
  },
  adminUpdateGridCategory(id, name, groupLabel) {
    return client.put(`/admin/grid-categories/${id}`, { name, groupLabel }).then(r => r.data)
  },
  adminDeleteGridCategory(id) {
    return client.delete(`/admin/grid-categories/${id}`)
  },

  adminSearchClubs(sport, name) {
    const query = new URLSearchParams()
    if (sport) query.set('sport', sport)
    if (name) query.set('name', name)
    return client.get(`/admin/clubs?${query.toString()}`).then(r => r.data)
  },
  adminCreateClub(payload) {
    return client.post('/admin/clubs', payload).then(r => r.data)
  },
  adminUpdateClub(id, payload) {
    return client.put(`/admin/clubs/${id}`, payload).then(r => r.data)
  },
  adminDeleteClub(id) {
    return client.delete(`/admin/clubs/${id}`)
  },

  // --- Tension: gameplay ---
  fetchTensionQuestions(count, category, excludeCategories = []) {
    const query = new URLSearchParams({ count: String(count) })
    if (category) query.set('category', category)
    excludeCategories.forEach(c => query.append('excludeCategories', c))
    return client.get(`/tension/questions/random?${query.toString()}`).then(r => r.data)
  },
  fetchTensionRoundChoices(count, category, excludeCategories, excludeIds) {
    const query = new URLSearchParams({ count: String(count) })
    if (category) query.set('category', category)
    excludeCategories.forEach(c => query.append('excludeCategories', c))
    excludeIds.forEach(id => query.append('excludeIds', String(id)))
    return client.get(`/tension/questions/round-choices?${query.toString()}`).then(r => r.data)
  },
  fetchTensionAnswerOptions(categoryName) {
    if (!categoryName) return Promise.resolve([])
    return client.get(`/tension/categories/${encodeURIComponent(categoryName)}/options`, { timeout: OPTIONS_TIMEOUT_MS }).then(r => r.data)
  },
  // Answer-box autocomplete for a question whose answers come from Subjects
  // (athletes) in a sport, instead of a Tension answer category's word list.
  fetchTensionSubjectOptions(sport) {
    if (!sport) return Promise.resolve([])
    return client.get(`/tension/questions/subject-options?sport=${encodeURIComponent(sport)}`, { timeout: OPTIONS_TIMEOUT_MS }).then(r => r.data)
  },
  // Fire-and-forget report of a problem only the browser can see (e.g. a suggestion list that
  // never loaded) - lands in the server log, see ClientDiagnosticsController.
  reportClientEvent(event) {
    return client.post('/diagnostics/client-event', event)
  },
  fetchTensionMainCategories() {
    return client.get('/tension/questions/categories').then(r => r.data)
  },
  // category value -> name in the current language ("Football" -> "Fotball")
  fetchTensionCategoryLabels() {
    return client.get('/tension/questions/category-labels').then(r => r.data)
  },
  adminListTensionCategoryNames() {
    return client.get('/admin/tension/category-names').then(r => r.data)
  },
  // ---- your own category boards (saved on the account; the game itself runs in the browser)
  fetchPartyBoards() {
    return client.get('/party-boards').then(r => r.data)
  },
  fetchPartyBoard(id) {
    return client.get(`/party-boards/${id}`).then(r => r.data)
  },
  createPartyBoard(content) {
    return client.post('/party-boards', content).then(r => r.data)
  },
  // base: the version (updatedAt) this copy was loaded at - the server refuses (409) if it has been saved since
  updatePartyBoard(id, content, base) {
    return client.put(`/party-boards/${id}`, content, { params: base ? { base } : {} }).then(r => r.data)
  },
  uploadPartyBoardImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return client.post('/party-boards/images', formData, { headers: { 'Content-Type': 'multipart/form-data' } }).then(r => r.data)
  },
  // Temporary: video uploads for category boards, only for the accounts the server lists
  partyBoardVideoAllowed() {
    return client.get('/party-boards/videos/allowed').then(r => r.data)
  },
  signPartyBoardVideo(contentType, size) {
    return client.post('/party-boards/videos/sign', { contentType, size }).then(r => r.data)
  },
  deletePartyBoard(id) {
    return client.delete(`/party-boards/${id}`)
  },

  adminSaveTensionCategoryNames(names) {
    return client.put('/admin/tension/category-names', names).then(r => r.data)
  },
  // Normal-subject question bank's categories - offered as suggestions when
  // picking a Tension question's main category, so the two stay consistent
  // instead of Tension accumulating its own separate vocabulary.
  adminListQuestionCategories() {
    return client.get('/admin/questions/categories').then(r => r.data)
  },

  // --- Tension: admin questions ---
  adminListTensionQuestions() {
    return client.get('/admin/tension/questions').then(r => r.data)
  },
  adminGetTensionQuestion(id) {
    return client.get(`/admin/tension/questions/${id}`).then(r => r.data)
  },
  adminCreateTensionQuestion(payload) {
    return client.post('/admin/tension/questions', payload).then(r => r.data)
  },
  adminSetTensionSameInNorwegian(ids, value) {
    return client.post('/admin/tension/questions/same-in-norwegian', { ids, value }).then(r => r.data)
  },
  adminUpdateTensionQuestion(id, payload) {
    return client.put(`/admin/tension/questions/${id}`, payload).then(r => r.data)
  },
  adminDeleteTensionQuestion(id) {
    return client.delete(`/admin/tension/questions/${id}`)
  },

  // --- Tension: admin categories ---
  adminListTensionCategories() {
    return client.get('/admin/tension/categories').then(r => r.data)
  },
  adminGetTensionCategory(id) {
    return client.get(`/admin/tension/categories/${id}`).then(r => r.data)
  },
  adminCreateTensionCategory(payload) {
    return client.post('/admin/tension/categories', payload).then(r => r.data)
  },
  adminUpdateTensionCategory(id, payload) {
    return client.put(`/admin/tension/categories/${id}`, payload).then(r => r.data)
  },
  adminDeleteTensionCategory(id) {
    return client.delete(`/admin/tension/categories/${id}`)
  },

  // --- Question submissions: user-facing ---
  submitQuestion(payload) {
    return client.post('/questions/submissions', payload).then(r => r.data)
  },
  myQuestionSubmissions() {
    return client.get('/questions/submissions/mine').then(r => r.data)
  },

  // --- Question submissions: admin review ---
  adminListSubmissions() {
    return client.get('/admin/question-submissions').then(r => r.data)
  },
  adminApproveSubmission(id) {
    return client.post(`/admin/question-submissions/${id}/approve`).then(r => r.data)
  },
  adminRejectSubmission(id, reason) {
    return client.post(`/admin/question-submissions/${id}/reject`, { reason }).then(r => r.data)
  },

  // --- Daily quiz: user-facing ---
  // --- Leagues: private daily-quiz competitions (see LeagueController) ---
  adminGetLeagues() {
    return client.get('/admin/leagues').then(r => r.data)
  },
  adminGetLeague(id, season) {
    return client.get(`/admin/leagues/${id}`, { params: season ? { season } : {} }).then(r => r.data)
  },
  adminDeleteLeague(id) {
    return client.delete(`/admin/leagues/${id}`)
  },
  getMyLeagues() {
    return client.get('/leagues').then(r => r.data)
  },
  createLeague(body) {
    return client.post('/leagues', body).then(r => r.data)
  },
  previewLeague(code) {
    return client.get(`/leagues/code/${encodeURIComponent(code)}`).then(r => r.data)
  },
  joinLeague(code) {
    return client.post('/leagues/join', { code }).then(r => r.data)
  },
  getLeague(id, season) {
    return client.get(`/leagues/${id}`, { params: season ? { season } : {} }).then(r => r.data)
  },
  leaveLeague(id) {
    return client.post(`/leagues/${id}/leave`)
  },
  removeLeagueMember(id, userId) {
    return client.delete(`/leagues/${id}/members/${userId}`).then(r => r.data)
  },
  newLeagueSeason(id, settings) {
    return client.post(`/leagues/${id}/seasons`, settings).then(r => r.data)
  },
  deleteLeague(id) {
    return client.delete(`/leagues/${id}`)
  },

  // Today's questions without an account (see DailyQuizController#today) - nothing is saved or graded.
  getDailyQuizToday() {
    return client.get('/daily-quiz/today').then(r => r.data)
  },
  getActiveDailyQuizzes() {
    return client.get('/daily-quiz/active').then(r => r.data)
  },
  getArchiveDailyQuizzes() {
    return client.get('/daily-quiz/archive').then(r => r.data)
  },
  getDailyQuizReviewNotifications() {
    return client.get('/daily-quiz/review-notifications').then(r => r.data)
  },
  dismissDailyQuizReviewNotification(id) {
    return client.post(`/daily-quiz/${id}/review-notification/dismiss`).then(r => r.data)
  },
  getDailyQuizWeekly() {
    return client.get('/daily-quiz/weekly').then(r => r.data)
  },
  getDailyQuizPlayState(id) {
    return client.get(`/daily-quiz/${id}/play`).then(r => r.data)
  },
  submitDailyQuizAnswers(id, answers) {
    return client.post(`/daily-quiz/${id}/submit`, { answers }).then(r => r.data)
  },
  saveDailyQuizDraft(id, answers) {
    return client.put(`/daily-quiz/${id}/draft`, { answers }).then(r => r.data)
  },
  getDailyQuizScoreboard(id) {
    return client.get(`/daily-quiz/${id}/scoreboard`).then(r => r.data)
  },
  setDailyQuizLeaderboardPreference(id, include) {
    return client.put(`/daily-quiz/${id}/leaderboard-preference?include=${include}`)
  },

  // --- Advent calendar (player) ---
  getAdvent() {
    return client.get('/advent').then(r => r.data)
  },
  getAdventDay(day) {
    return client.get(`/advent/days/${day}`).then(r => r.data)
  },
  submitAdventEntry(day, entry) {
    return client.put(`/advent/days/${day}/entry`, entry).then(r => r.data)
  },
  complainAdvent(day, answerIndex, suggestedIndex, comment) {
    return client.post(`/advent/days/${day}/complaint`, { answerIndex, suggestedIndex, comment }).then(r => r.data)
  },
  requestAdventChange(day, reason, confirmation) {
    return client.post(`/advent/days/${day}/change-request`, { reason, confirmation }).then(r => r.data)
  },
  setAdventShowName(showName) {
    return client.put('/advent/profile', { showName })
  },
  getAdventLeaderboard() {
    return client.get('/advent/leaderboard').then(r => r.data)
  },
  getAdventWrapped() {
    return client.get('/advent/wrapped').then(r => r.data)
  },

  // --- Advent calendar (admin: the game master) ---
  adminGetOverview() {
    return client.get('/admin/overview').then(r => r.data)
  },
  adminGetAdventSeason() {
    return client.get('/admin/advent').then(r => r.data)
  },
  // draw the extra prize again, leaving out everyone drawn before - returns the season with the new winner
  adminRedrawAdvent() {
    return client.post('/admin/advent/draw/redraw').then(r => r.data)
  },
  adminGetAdventTest() {
    return client.get('/admin/advent/test').then(r => r.data)
  },
  adminSetAdventTestDate(date) {
    return client.put('/admin/advent/test', { date }).then(r => r.data)
  },
  adminResetAdventTest() {
    return client.post('/admin/advent/test/reset').then(r => r.data)
  },
  adminGetAdventDay(day) {
    return client.get(`/admin/advent/days/${day}`).then(r => r.data)
  },
  adminSaveAdventDay(day, payload) {
    return client.put(`/admin/advent/days/${day}`, payload).then(r => r.data)
  },
  adminGetAdventReview(day) {
    return client.get(`/admin/advent/days/${day}/review`).then(r => r.data)
  },
  adminDecideAdventAnswer(day, text, answerIndex) {
    return client.put(`/admin/advent/days/${day}/decision`, { text, answerIndex }).then(r => r.data)
  },
  adminGroupAdventAnswer(day, text, groupWith) {
    return client.put(`/admin/advent/days/${day}/group`, { text, groupWith }).then(r => r.data)
  },
  adminAcceptAdventComplaint(id, answerIndex) {
    return client.post(`/admin/advent/complaints/${id}/accept`, { answerIndex }).then(r => r.data)
  },
  adminGetAdventChangeRequests() {
    return client.get('/admin/advent/change-requests').then(r => r.data)
  },
  adminDecideAdventChange(id, accept, note) {
    return client.post(`/admin/advent/change-requests/${id}/${accept ? 'accept' : 'reject'}`, { note }).then(r => r.data)
  },
  adminRejectAdventComplaint(id, note) {
    return client.post(`/admin/advent/complaints/${id}/reject`, { note }).then(r => r.data)
  },
  adminReopenAdventComplaint(id) {
    return client.post(`/admin/advent/complaints/${id}/reopen`).then(r => r.data)
  },
  adminApproveAdventDay(day, approved) {
    return client.post(`/admin/advent/days/${day}/approve`, { approved }).then(r => r.data)
  },

  // --- Daily quiz: asking for another look at a wrong answer ---
  complainAboutDailyQuizAnswer(setId, answerId, comment) {
    return client.post(`/daily-quiz/${setId}/answers/${answerId}/complaint`, { comment }).then(r => r.data)
  },

  // --- Daily quiz: admin per-answer review and complaints ---
  adminGetDailyQuizAnswerGroups() {
    return client.get('/admin/daily-quiz/answer-groups').then(r => r.data)
  },
  adminDecideDailyQuizAnswerGroup(questionId, text, correct, remember) {
    return client.post('/admin/daily-quiz/answer-groups/decide', { questionId, text, correct, remember }).then(r => r.data)
  },
  adminDecideDailyQuizAnswerGroups(decisions) {
    return client.post('/admin/daily-quiz/answer-groups/decide-many', { decisions }).then(r => r.data)
  },
  adminAcceptDailyQuizTypos(setId) {
    return client.post('/admin/daily-quiz/answer-groups/accept-typos', { setId }).then(r => r.data)
  },
  adminListDailyQuizComplaints() {
    return client.get('/admin/daily-quiz/complaints').then(r => r.data)
  },
  adminAcceptDailyQuizComplaint(id, remember) {
    return client.post(`/admin/daily-quiz/complaints/${id}/accept`, { remember }).then(r => r.data)
  },
  adminRejectDailyQuizComplaint(id, note) {
    return client.post(`/admin/daily-quiz/complaints/${id}/reject`, { note })
  },

  // --- Daily quiz: admin review of non-exact answers ---
  adminListDailyQuizPendingAttempts() {
    return client.get('/admin/daily-quiz/pending-attempts').then(r => r.data)
  },
  adminListDailyQuizSetAttempts(setId, params = {}) {
    return client.get(`/admin/daily-quiz/sets/${setId}/attempts`, { params }).then(r => r.data)
  },
  adminListDailyQuizQuestions(setId) {
    return client.get(`/admin/daily-quiz/sets/${setId}/questions`).then(r => r.data)
  },
  adminListDailyQuizQuestionStats(setId) {
    return client.get(`/admin/daily-quiz/sets/${setId}/question-stats`).then(r => r.data)
  },
  adminGetDailyQuizAttempt(attemptId) {
    return client.get(`/admin/daily-quiz/attempts/${attemptId}`).then(r => r.data)
  },
  adminResolveDailyQuizAnswer(id, correct) {
    return client.post(`/admin/daily-quiz/answers/${id}/resolve`, { correct }).then(r => r.data)
  },
  adminSetDailyQuizYearPoints(id, points) {
    return client.post(`/admin/daily-quiz/answers/${id}/year-points`, { points }).then(r => r.data)
  },

  // --- Quiz templates: user-facing ---
  listQuizTemplates() {
    return client.get('/quiz-templates').then(r => r.data)
  },
  getQuizTemplate(id) {
    return client.get(`/quiz-templates/${id}`).then(r => r.data)
  },
  copyQuizTemplate(id) {
    return client.post(`/quiz-templates/${id}/copy`).then(r => r.data)
  },

  // --- Quiz templates: admin ---
  adminListQuizTemplates() {
    return client.get('/admin/quiz-templates').then(r => r.data)
  },
  adminGetQuizTemplate(id) {
    return client.get(`/admin/quiz-templates/${id}`).then(r => r.data)
  },
  adminCreateQuizTemplate(payload) {
    return client.post('/admin/quiz-templates', payload).then(r => r.data)
  },
  adminUpdateQuizTemplate(id, payload) {
    return client.put(`/admin/quiz-templates/${id}`, payload).then(r => r.data)
  },
  adminDeleteQuizTemplate(id) {
    return client.delete(`/admin/quiz-templates/${id}`)
  },

  // --- Reports: user-facing ---
  submitReport(payload) {
    return client.post('/reports', payload).then(r => r.data)
  },
  myReports() {
    return client.get('/reports/mine').then(r => r.data)
  },

  // --- Admin statistics dashboard ---
  adminGetStatistics() {
    return client.get('/admin/statistics').then(r => r.data)
  },

  // --- Reports: admin ---
  adminListReports() {
    return client.get('/admin/reports').then(r => r.data)
  },
  adminResolveReport(id, adminNote) {
    return client.post(`/admin/reports/${id}/resolve`, { adminNote }).then(r => r.data)
  },

  // --- Online multiplayer rooms ---
  createRoom(payload) {
    return client.post('/rooms', payload).then(r => r.data)
  },
  joinRoom(code, payload) {
    return client.post(`/rooms/${code}/join`, payload).then(r => r.data)
  },
  getRoom(code) {
    return client.get(`/rooms/${code}`).then(r => r.data)
  },
  startRoom(code) {
    return client.post(`/rooms/${code}/start`).then(r => r.data)
  },
  // "Play again" - only valid once the room's previous round has actually
  // finished (see RoomController#restart). Reuses the room code/lobby/
  // participant list instead of everyone leaving and re-sharing a new one.
  restartRoom(code) {
    return client.post(`/rooms/${code}/restart`).then(r => r.data)
  },
  // Host-only - removes a stuck/disconnected player, lobby or mid-game.
  kickParticipant(code, participantId) {
    return client.post(`/rooms/${code}/kick?participantId=${participantId}`).then(r => r.data)
  },
  // Any remaining participant, once the current host has actually gone
  // quiet (server checks this, not just "someone asked").
  claimHost(code) {
    return client.post(`/rooms/${code}/claim-host`).then(r => r.data)
  },
  // Keeps this participant's "connected" status fresh while the room's push
  // channel is doing the real work - see useRoomChannel.js.
  sendRoomHeartbeat(code) {
    return client.post(`/rooms/${code}/heartbeat`).catch(() => {
      // best-effort - a missed heartbeat just means one stale "disconnected"
      // read until the next one succeeds, not worth surfacing to the player
    })
  },

  // --- Online Grid Battle ---
  getGridBattleState(code) {
    return client.get(`/rooms/${code}/grid-battle/state`).then(r => r.data)
  },
  rerollGridBattleChoices(code) {
    return client.post(`/rooms/${code}/grid-battle/reroll-choices`).then(r => r.data)
  },
  chooseGridBattleGrid(code, gridId) {
    return client.post(`/rooms/${code}/grid-battle/choose-grid`, { gridId }).then(r => r.data)
  },
  submitGridBattleGuess(code, athleteId) {
    return client.post(`/rooms/${code}/grid-battle/guess`, { athleteId }).then(r => r.data)
  },
  skipGridBattleTurn(code) {
    return client.post(`/rooms/${code}/grid-battle/skip`).then(r => r.data)
  },
  advanceGridBattleGrid(code) {
    return client.post(`/rooms/${code}/grid-battle/next-grid`).then(r => r.data)
  },

  // --- Online Imposter ---
  getImposterOnlineState(code) {
    return client.get(`/rooms/${code}/imposter/state`).then(r => r.data)
  },
  rerollImposterChoices(code) {
    return client.post(`/rooms/${code}/imposter/reroll-choices`).then(r => r.data)
  },
  chooseImposterOnlineGrid(code, gridId) {
    return client.post(`/rooms/${code}/imposter/choose-grid`, { gridId }).then(r => r.data)
  },
  flipImposterOnlineTile(code, tileId) {
    return client.post(`/rooms/${code}/imposter/flip`, { tileId }).then(r => r.data)
  },
  getImposterOnlineReveal(code) {
    return client.get(`/rooms/${code}/imposter/reveal`).then(r => r.data)
  },
  advanceImposterOnlineBoard(code) {
    return client.post(`/rooms/${code}/imposter/next-board`).then(r => r.data)
  },

  // --- Online 501 ---
  getFiveOhOneOnlineState(code) {
    return client.get(`/rooms/${code}/501/state`).then(r => r.data)
  },
  throwFiveOhOneOnline(code, entryId) {
    return client.post(`/rooms/${code}/501/throw`, { entryId }).then(r => r.data)
  },

  // --- Online Tension ---
  getTensionOnlineState(code) {
    return client.get(`/rooms/${code}/tension/state`).then(r => r.data)
  },
  submitTensionOnlineAnswer(code, answerText) {
    return client.post(`/rooms/${code}/tension/answer`, { answerText }).then(r => r.data)
  },
  rerollTensionOnlineQuestion(code) {
    return client.post(`/rooms/${code}/tension/reroll-question`).then(r => r.data)
  },
  advanceTensionOnlineQuestion(code) {
    return client.post(`/rooms/${code}/tension/next-question`).then(r => r.data)
  },

  // --- Online Bullseye ---
  getBullseyeOnlineState(code) {
    return client.get(`/rooms/${code}/bullseye/state`).then(r => r.data)
  },
  submitBullseyeOnlineAnswer(code, guessedName) {
    return client.post(`/rooms/${code}/bullseye/answer`, { guessedName }).then(r => r.data)
  },
  rerollBullseyeOnlineQuestion(code) {
    return client.post(`/rooms/${code}/bullseye/reroll-question`).then(r => r.data)
  },
  advanceBullseyeOnlineRound(code) {
    return client.post(`/rooms/${code}/bullseye/next-round`).then(r => r.data)
  },

  // --- Online Flashback ---
  getFlashbackOnlineState(code) {
    return client.get(`/rooms/${code}/flashback/state`).then(r => r.data)
  },
  submitFlashbackOnlineGuess(code, year) {
    return client.post(`/rooms/${code}/flashback/guess`, { year }).then(r => r.data)
  },
  rerollFlashbackOnlineYear(code) {
    return client.post(`/rooms/${code}/flashback/reroll-year`).then(r => r.data)
  },
  advanceFlashbackOnlineRound(code) {
    return client.post(`/rooms/${code}/flashback/next-round`).then(r => r.data)
  },

  // --- 501: user-facing ---
  listFiveOhOneCategories() {
    return client.get('/501/categories').then(r => r.data)
  },
  getFiveOhOneRoomCategory(code) {
    return client.get(`/rooms/${code}/501/category`).then(r => r.data)
  },
  rerollFiveOhOneRoomCategory(code) {
    return client.post(`/rooms/${code}/501/reroll-category`).then(r => r.data)
  },
  getFiveOhOneCategory(id) {
    return client.get(`/501/categories/${id}`).then(r => r.data)
  },

  // --- 501: admin ---
  adminListFiveOhOneCategories() {
    return client.get('/admin/501/categories').then(r => r.data)
  },
  adminGetFiveOhOneCategory(id) {
    return client.get(`/admin/501/categories/${id}`).then(r => r.data)
  },
  adminCreateFiveOhOneCategory(payload) {
    return client.post('/admin/501/categories', payload).then(r => r.data)
  },
  adminUpdateFiveOhOneCategory(id, payload) {
    return client.put(`/admin/501/categories/${id}`, payload).then(r => r.data)
  },
  adminDeleteFiveOhOneCategory(id) {
    return client.delete(`/admin/501/categories/${id}`)
  },

  // --- Imposter: user-facing ---
  listImposterGrids(sport) {
    const query = sport ? `?sport=${encodeURIComponent(sport)}` : ''
    return client.get(`/imposter-grids${query}`).then(r => r.data)
  },
  fetchImposterBattleRoundChoices(count, excludeIds) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    return client.get(`/imposter-grids/battle-round-choices?${params.toString()}`).then(r => r.data)
  },
  getImposterPlayState(id) {
    return client.get(`/imposter-grids/${id}/play`).then(r => r.data)
  },
  flipImposterTile(gridId, tileId) {
    return client.post(`/imposter-grids/${gridId}/tiles/${tileId}/flip`).then(r => r.data)
  },
  getImposterReveal(gridId) {
    return client.get(`/imposter-grids/${gridId}/reveal`).then(r => r.data)
  },

  // --- Imposter: admin ---
  adminListImposterGrids() {
    return client.get('/admin/imposter-grids').then(r => r.data)
  },
  adminGetImposterGrid(id) {
    return client.get(`/admin/imposter-grids/${id}`).then(r => r.data)
  },
  adminCreateImposterGrid(payload) {
    return client.post('/admin/imposter-grids', payload).then(r => r.data)
  },
  adminUpdateImposterGrid(id, payload) {
    return client.put(`/admin/imposter-grids/${id}`, payload).then(r => r.data)
  },
  adminDeleteImposterGrid(id) {
    return client.delete(`/admin/imposter-grids/${id}`)
  },

  // --- Bullseye: user-facing (local pass-and-play - stateless, no persisted attempt) ---
  getBattleEligibleBullseyeQuestions(excludeCategories) {
    const params = new URLSearchParams()
    ;(excludeCategories || []).forEach(c => params.append('excludeCategories', c))
    return client.get(`/bullseye/battle-eligible?${params.toString()}`).then(r => r.data)
  },
  fetchBullseyeBattleRoundChoices(count, excludeIds, excludeCategories) {
    const params = new URLSearchParams({ count: String(count) })
    ;(excludeIds || []).forEach(id => params.append('excludeIds', String(id)))
    ;(excludeCategories || []).forEach(c => params.append('excludeCategories', c))
    return client.get(`/bullseye/battle-round-choices?${params.toString()}`).then(r => r.data)
  },
  fetchBullseyeCategories() {
    return client.get('/bullseye/categories').then(r => r.data)
  },
  getMultiplayerBullseyeStart(id) {
    return client.get(`/bullseye/${id}/multiplayer-start`).then(r => r.data)
  },

  // --- Bullseye: admin ---
  adminListBullseyeQuestions() {
    return client.get('/admin/bullseye').then(r => r.data)
  },
  adminGetBullseyeQuestion(id) {
    return client.get(`/admin/bullseye/${id}`).then(r => r.data)
  },
  adminCreateBullseyeQuestion(payload) {
    return client.post('/admin/bullseye', payload).then(r => r.data)
  },
  adminUpdateBullseyeQuestion(id, payload) {
    return client.put(`/admin/bullseye/${id}`, payload).then(r => r.data)
  },
  adminDeleteBullseyeQuestion(id) {
    return client.delete(`/admin/bullseye/${id}`)
  },

  // --- Per-game play access ---
  checkGameAccess(game) {
    return client.get(`/play-access/${game}`)
  },

  // --- Battle game play-count stats (admin Statistics page) ---
  // Only for pass-and-play games self-reporting they finished - online
  // battle games are recorded server-side instead (see GamePlayEventController).
  // gameType is one of BattleGameType's names: GRID_BATTLE, STARTING_XI_BATTLE,
  // IMPOSTER, FIVE_O_ONE, BULLSEYE.
  recordGamePlayed(gameType) {
    return client.post(`/stats/game-played?gameType=${gameType}`).catch(() => {
      // Best-effort - a failed stats ping should never interrupt the
      // "game over" screen the player is already looking at.
    })
  },

  // --- Self-service account export/deletion ---
  updateMyDisplayName(name) {
    return client.put('/account/display-name', { name }).then(r => r.data)
  },
  getMyPasswordStatus() {
    return client.get('/account/password-status').then(r => r.data)
  },
  // Answers with a fresh sign-in: a new password withdraws the old ones, this device's included.
  changeMyPassword(currentPassword, newPassword) {
    return client.put('/account/password', { currentPassword, newPassword }).then(r => r.data)
  },
  exportMyData() {
    return client.get('/account/export').then(r => r.data)
  },
  deleteMyAccount(password) {
    return client.post('/account/delete', { password })
  },
  // --- Push notifications in the iOS app (see services/push.js) ---
  registerPushDevice(device) {
    return client.put('/push/devices', device).then(r => r.data)
  },
  // Sent while signing out, with the sign-in being given up (the client's own one is already gone by then).
  unregisterPushDevice(token, authToken) {
    return client.post('/push/devices/unregister', { token }, { headers: { Authorization: `Bearer ${authToken}` } })
  }
}
