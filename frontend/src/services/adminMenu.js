import { t as _t } from '../i18n'

// The admin dashboard's side menu: every admin page once, grouped by how often it's used (the daily jobs first).
// badge: which counter from the overview (services/adminOverview.js) shows on the item. also: other paths that keep the
// item lit (the per-player review lives under the per-answer one).
export const ADMIN_SECTIONS = [
  {
    key: 'overview',
    label: _t('Oversikt'),
    items: [{ to: '/admin/dashboard', label: _t('I dag'), icon: 'home' }]
  },
  {
    key: 'daily',
    label: _t('Daglig drift'),
    items: [
      { to: '/admin/daily-quiz-answers', label: _t('Rett svar'), icon: 'check', badge: 'daily', also: ['/admin/daily-quiz-review', '/admin/daily-quiz-day'] },
      { to: '/admin/daily-quiz-preview', label: _t('Morgendagens quiz'), icon: 'calendar' },
      { to: '/admin/weekly-grid-plan', label: _t('Ukens grid'), icon: 'grid' },
      { to: '/admin/weekly-lineup-plan', label: _t('Ukens Starting XI'), icon: 'grid' },
      { to: '/admin/advent', label: _t('Julekalender'), icon: 'gift', badge: 'advent' },
      { to: '/admin/social', label: _t('Sosiale medier'), icon: 'arrow-out' }
    ]
  },
  {
    key: 'questions',
    label: _t('Spørsmål§AppJ'),
    items: [
      { to: '/admin/questions', label: _t('Spørsmålsbank'), icon: 'cards' },
      { to: '/admin/question-submissions', label: _t('Innsendte spørsmål§AppJ'), icon: 'inbox', badge: 'submissions' },
      { to: '/admin/question-labels', label: _t('Etiketter'), icon: 'tag' },
      { to: '/admin/quiz-templates', label: _t('Quizmaler'), icon: 'copy' }
    ]
  },
  {
    key: 'content',
    label: _t('Innhold'),
    items: [
      { to: '/admin/athletes', label: _t('Emner'), icon: 'user' },
      { to: '/admin/athlete-pools', label: _t('Emneutvalg'), icon: 'users' },
      { to: '/admin/grid-categories', label: _t('Kategorier'), icon: 'grid' },
      { to: '/admin/clubs', label: _t('Klubber'), icon: 'medal' },
      { to: '/admin/tension-categories', label: _t('Tension-kategorier'), icon: 'flame' }
    ]
  },
  {
    key: 'games',
    label: _t('Spill§AppJ'),
    items: [
      { to: '/admin/grids', label: _t('Ukentlige grids'), icon: 'grid' },
      { to: '/admin/lineups', label: 'Starting XI', icon: 'layers' },
      { to: '/admin/tension-questions', label: 'Tension', icon: 'flame' },
      { to: '/admin/501', label: '501', icon: 'dice' },
      { to: '/admin/imposter', label: 'Imposter', icon: 'flask' },
      { to: '/admin/bullseye', label: 'Bullseye', icon: 'target' },
      { to: '/admin/penalty-shootouts', label: _t('Straffekonkurranse'), icon: 'star' },
      { to: '/admin/flashback', label: 'Flashback', icon: 'clock' }
    ]
  },
  {
    key: 'insight',
    label: _t('Innsikt'),
    items: [
      { to: '/admin/statistics', label: _t('Statistikk'), icon: 'chart' },
      { to: '/admin/leagues', label: _t('Ligaer'), icon: 'crown' },
      { to: '/admin/reports', label: _t('Rapporter'), icon: 'flag', badge: 'reports' },
      { to: '/admin/expiring-content', label: _t('Kan utløpe'), icon: 'clock' },
      { to: '/admin/duplicate-subjects', label: _t('Dupliserte emner'), icon: 'copy' },
      { to: '/admin/translations', label: _t('Oversettelser'), icon: 'globe' }
    ]
  }
]

export const ADMIN_ITEMS = ADMIN_SECTIONS.flatMap(s => s.items.map(i => ({ ...i, section: s.label })))

/** The menu item a path belongs to (its own page or one of its sub-pages). */
export function adminItemFor(path) {
  const lit = p => path === p || path.startsWith(p + '/')
  return ADMIN_ITEMS.find(i => [i.to, ...(i.also || [])].some(lit)) || null
}
