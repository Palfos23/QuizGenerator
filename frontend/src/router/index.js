import { createRouter, createWebHistory } from 'vue-router'
import QuizGeneratorView from '../views/QuizGeneratorView.vue'
import DashboardView from '../views/DashboardView.vue'
import MultiplayerGridView from '../views/MultiplayerGridView.vue'
import AdminDailyQuizAnswersView from '../views/AdminDailyQuizAnswersView.vue'
import AdminView from '../views/AdminView.vue'
import HomeView from '../views/HomeView.vue'
import AdminLoginView from '../views/AdminLoginView.vue'
import MyQuizzesView from '../views/MyQuizzesView.vue'
import WeeklyGridListView from '../views/WeeklyGridListView.vue'
import DailyQuizListView from '../views/DailyQuizListView.vue'
import DailyQuizPlayView from '../views/DailyQuizPlayView.vue'
import AdventView from '../views/AdventView.vue'
import AdventDayView from '../views/AdventDayView.vue'
import AdventWrappedView from '../views/AdventWrappedView.vue'
import AdminAdventView from '../views/AdminAdventView.vue'
import AdminDailyQuizReviewView from '../views/AdminDailyQuizReviewView.vue'
import AdminDailyQuizAttemptView from '../views/AdminDailyQuizAttemptView.vue'
import AdminDailyQuizDayView from '../views/AdminDailyQuizDayView.vue'
import WeeklyGridPlayView from '../views/WeeklyGridPlayView.vue'
import AdminAthletesView from '../views/AdminAthletesView.vue'
import AdminGridsView from '../views/AdminGridsView.vue'
import AdminLineupsView from '../views/AdminLineupsView.vue'
import StartingXiListView from '../views/StartingXiListView.vue'
import StartingXiPlayView from '../views/StartingXiPlayView.vue'
import StartingXiBattleView from '../views/StartingXiBattleView.vue'
import AdminAthletePoolsView from '../views/AdminAthletePoolsView.vue'
import AdminGridCategoriesView from '../views/AdminGridCategoriesView.vue'
import AdminQuestionLabelsView from '../views/AdminQuestionLabelsView.vue'
import AdminClubsView from '../views/AdminClubsView.vue'
import TensionView from '../views/TensionView.vue'
import FiveOhOneView from '../views/FiveOhOneView.vue'
import AdminFiveOhOneView from '../views/AdminFiveOhOneView.vue'
import ImposterView from '../views/ImposterView.vue'
import AdminImposterView from '../views/AdminImposterView.vue'
import AdminTensionQuestionsView from '../views/AdminTensionQuestionsView.vue'
import AdminTensionCategoriesView from '../views/AdminTensionCategoriesView.vue'
import SuggestQuestionView from '../views/SuggestQuestionView.vue'
import AdminSubmissionsView from '../views/AdminSubmissionsView.vue'
import AdminQuizTemplatesView from '../views/AdminQuizTemplatesView.vue'
import ReportProblemView from '../views/ReportProblemView.vue'
import AdminReportsView from '../views/AdminReportsView.vue'
import AdminStatisticsView from '../views/AdminStatisticsView.vue'
import AdminExpiringContentView from '../views/AdminExpiringContentView.vue'
import AdminTranslationsView from '../views/AdminTranslationsView.vue'
import AdminDailyQuizPreviewView from '../views/AdminDailyQuizPreviewView.vue'
import AdminWeeklyGridPlanView from '../views/AdminWeeklyGridPlanView.vue'
import AdminDuplicateSubjectsView from '../views/AdminDuplicateSubjectsView.vue'
import BullseyeView from '../views/BullseyeView.vue'
import AdminBullseyeView from '../views/AdminBullseyeView.vue'
import PenaltyShootoutView from '../views/PenaltyShootoutView.vue'
import AdminPenaltyShootoutsView from '../views/AdminPenaltyShootoutsView.vue'
import FlashbackView from '../views/FlashbackView.vue'
import AdminFlashbackView from '../views/AdminFlashbackView.vue'
import JoinGuestView from '../views/JoinGuestView.vue'
import ResetPasswordView from '../views/ResetPasswordView.vue'
import VerifyEmailView from '../views/VerifyEmailView.vue'
import PrivacyPolicyView from '../views/PrivacyPolicyView.vue'
import CookiePolicyView from '../views/CookiePolicyView.vue'
import AccountView from '../views/AccountView.vue'
import auth from '../services/auth'

const routes = [
  // Public landing page: explains the app and hosts the Google sign-in button.
  { path: '/', name: 'home', component: HomeView },
  // No requiresAuth on any of these - all are entry points for someone who
  // isn't signed in yet (a guest joining a room by code, or someone following
  // a password-reset or verify-your-email link from an email).
  { path: '/join', name: 'join-guest', component: JoinGuestView },
  { path: '/join/:code', name: 'join-guest-code', component: JoinGuestView },
  { path: '/reset-password', name: 'reset-password', component: ResetPasswordView },
  { path: '/verify-email', name: 'verify-email', component: VerifyEmailView },
  { path: '/privacy', name: 'privacy', component: PrivacyPolicyView },
  { path: '/cookies', name: 'cookies', component: CookiePolicyView },
  { path: '/account', name: 'account', component: AccountView, meta: { requiresAuth: true } },

  { path: '/generate', name: 'generate', component: QuizGeneratorView, meta: { requiresAuth: true } },
  { path: '/dashboard', name: 'dashboard', component: DashboardView, meta: { requiresAuth: true } },
  { path: '/grid-battle', name: 'grid-battle', component: MultiplayerGridView, meta: { requiresAuth: true } },
  { path: '/my-quizzes', name: 'my-quizzes', component: MyQuizzesView, meta: { requiresAuth: true } },
  { path: '/weekly-grid', name: 'weekly-grid', component: WeeklyGridListView, meta: { requiresAuth: true } },
  // Private daily-quiz leagues. The invite link (/liga/KODE) is open, so a visitor can see what they're invited to
  // and sign in from there; everything else needs an account.
  { path: '/ligaer', name: 'leagues', component: () => import('../views/LeaguesView.vue'), meta: { requiresAuth: true } },
  { path: '/ligaer/ny', name: 'league-create', component: () => import('../views/LeagueCreateView.vue'), meta: { requiresAuth: true } },
  { path: '/ligaer/:id(\\d+)', name: 'league', component: () => import('../views/LeagueView.vue'), meta: { requiresAuth: true } },
  // The admin's view of the leagues: every league, and any one of them read-only (the same page, without a "me")
  { path: '/admin/leagues', name: 'admin-leagues', component: () => import('../views/AdminLeaguesView.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/leagues/:id(\\d+)', name: 'admin-league', component: () => import('../views/LeagueView.vue'), meta: { requiresAuth: true, requiresAdmin: true, adminView: true } },
  { path: '/liga/:code', name: 'league-join', component: () => import('../views/LeagueJoinView.vue') },
  { path: '/daily-quiz', name: 'daily-quiz', component: DailyQuizListView, meta: { requiresAuth: true } },
  // Today's quiz for a visitor without an account (the landing page's main button). Answers stay in the
  // browser until they sign in to hand them in; someone already signed in is sent on to the real page.
  { path: '/daily-quiz/today', name: 'daily-quiz-today', component: DailyQuizPlayView },
  { path: '/daily-quiz/:id', name: 'daily-quiz-play', component: DailyQuizPlayView, meta: { requiresAuth: true } },
  { path: '/julekalender', name: 'advent', component: AdventView, meta: { requiresAuth: true } },
  { path: '/julekalender/luke/:n(\\d+)', name: 'advent-day', component: AdventDayView, meta: { requiresAuth: true } },
  { path: '/julekalender/wrapped', name: 'advent-wrapped', component: AdventWrappedView, meta: { requiresAuth: true } },
  { path: '/admin/advent', name: 'admin-advent', component: AdminAdventView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/weekly-grid/:id', name: 'weekly-grid-play', component: WeeklyGridPlayView, meta: { requiresAuth: true } },

  // The admin's own front door - a dedicated login landing page, separate from the
  // regular Google sign-in. Note this URL being "findable" isn't the security boundary:
  // the backend still requires a valid ADMIN-role JWT on every /api/admin/** call regardless
  // of how someone got to this page.
  { path: '/admin', name: 'admin-login', component: AdminLoginView },
  { path: '/admin/dashboard', name: 'admin-dashboard', component: () => import('../views/AdminDashboardView.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/questions', name: 'admin', component: AdminView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/athletes', name: 'admin-athletes', component: AdminAthletesView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/grids', name: 'admin-grids', component: AdminGridsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/lineups', name: 'admin-lineups', component: AdminLineupsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/starting-xi', name: 'starting-xi', component: StartingXiListView, meta: { requiresAuth: true } },
  { path: '/starting-xi/:id', name: 'starting-xi-play', component: StartingXiPlayView, meta: { requiresAuth: true } },
  { path: '/starting-xi-battle', name: 'starting-xi-battle', component: StartingXiBattleView, meta: { requiresAuth: true } },
  { path: '/admin/athlete-pools', name: 'admin-athlete-pools', component: AdminAthletePoolsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/grid-categories', name: 'admin-grid-categories', component: AdminGridCategoriesView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/question-labels', name: 'admin-question-labels', component: AdminQuestionLabelsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/clubs', name: 'admin-clubs', component: AdminClubsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/tension', name: 'tension', component: TensionView, meta: { requiresAuth: true } },
  { path: '/501', name: 'five-oh-one', component: FiveOhOneView, meta: { requiresAuth: true } },
  { path: '/admin/501', name: 'admin-501', component: AdminFiveOhOneView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/imposter', name: 'imposter', component: ImposterView, meta: { requiresAuth: true } },
  { path: '/admin/imposter', name: 'admin-imposter', component: AdminImposterView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/bullseye', name: 'bullseye', component: BullseyeView, meta: { requiresAuth: true } },
  { path: '/admin/bullseye', name: 'admin-bullseye', component: AdminBullseyeView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/penalty-shootout', name: 'penalty-shootout', component: PenaltyShootoutView, meta: { requiresAuth: true } },
  { path: '/admin/penalty-shootouts', name: 'admin-penalty-shootouts', component: AdminPenaltyShootoutsView, meta: { requiresAuth: true, requiresAdmin: true } },
  // A category board run from one screen. Open to everyone (the game runs in the browser); saving boards needs an account.
  { path: '/kategorikamp', name: 'category-board', component: () => import('../views/kategoribrett/CategoryBoardView.vue') },
  { path: '/kategoribrett', redirect: '/kategorikamp' },
  { path: '/admin/julebord', redirect: '/kategorikamp' },
  { path: '/flashback', name: 'flashback', component: FlashbackView, meta: { requiresAuth: true } },
  { path: '/admin/flashback', name: 'admin-flashback', component: AdminFlashbackView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/tension-questions', name: 'admin-tension-questions', component: AdminTensionQuestionsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/tension-categories', name: 'admin-tension-categories', component: AdminTensionCategoriesView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/suggest-question', name: 'suggest-question', component: SuggestQuestionView, meta: { requiresAuth: true } },
  { path: '/admin/question-submissions', name: 'admin-question-submissions', component: AdminSubmissionsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/daily-quiz-answers', name: 'admin-daily-quiz-answers', component: AdminDailyQuizAnswersView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/daily-quiz-preview', name: 'admin-daily-quiz-preview', component: AdminDailyQuizPreviewView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/weekly-grid-plan', name: 'admin-weekly-grid-plan', component: AdminWeeklyGridPlanView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/weekly-lineup-plan', name: 'admin-weekly-lineup-plan', component: AdminWeeklyGridPlanView, meta: { requiresAuth: true, requiresAdmin: true, kind: 'lineup' } },
  { path: '/admin/social', name: 'admin-social', component: () => import('../views/AdminSocialView.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/daily-quiz-review', name: 'admin-daily-quiz-review', component: AdminDailyQuizReviewView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/daily-quiz-day/:id', name: 'admin-daily-quiz-day', component: AdminDailyQuizDayView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/daily-quiz-review/:id', name: 'admin-daily-quiz-attempt', component: AdminDailyQuizAttemptView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/quiz-templates', name: 'admin-quiz-templates', component: AdminQuizTemplatesView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/report-problem', name: 'report-problem', component: ReportProblemView, meta: { requiresAuth: true } },
  { path: '/admin/reports', name: 'admin-reports', component: AdminReportsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/statistics', name: 'admin-statistics', component: AdminStatisticsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/translations', name: 'admin-translations', component: AdminTranslationsView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/expiring-content', name: 'admin-expiring-content', component: AdminExpiringContentView, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/duplicate-subjects', name: 'admin-duplicate-subjects', component: AdminDuplicateSubjectsView, meta: { requiresAuth: true, requiresAdmin: true } },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  // Admin bounces carry the originally-requested path along as ?redirect= -
  // see safeRedirectTarget() below, used by AdminLoginView once sign-in
  // actually succeeds, so a bookmarked admin sub-page lands where it was
  // actually pointing instead of always dumping the visitor on the question
  // bank. The regular (requiresAuth) bounce below deliberately doesn't do
  // this - it always lands on the plain sign-in page.
  if (to.meta.requiresAdmin && !auth.isAdmin.value) {
    return { name: 'admin-login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAuth && !auth.isAuthenticated.value) {
    return { name: 'home' }
  }
  return true
})

// route.query.redirect is attacker-controllable (anyone can craft/share a link
// with it set to anything), so only an in-app path is honored - exactly one
// leading slash. Without the !startsWith('//') check, a crafted `//evil.com`
// redirect param would be accepted by <RouterLink>/router.push() as a
// protocol-relative URL and send a freshly-authenticated session straight off
// the site.
export function safeRedirectTarget(route, fallback) {
  const target = route.query.redirect
  if (typeof target === 'string' && target.startsWith('/') && !target.startsWith('//')) {
    return target
  }
  return fallback
}

export default router
