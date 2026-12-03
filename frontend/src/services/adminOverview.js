import { reactive } from 'vue'
import api from './api'

// The admin dashboard's numbers (GET /api/admin/overview), shared by the side menu's counters and the "I dag" page.
// Fetched when the dashboard opens and again on navigation once it's a minute old, so the counters keep up as the
// admin works through them without asking the server on every click.
const STALE_MS = 60 * 1000

export const adminOverview = reactive({ data: null, loading: false, error: '', at: 0 })

export async function loadAdminOverview(force = false) {
  if (adminOverview.loading) return
  if (!force && adminOverview.data && Date.now() - adminOverview.at < STALE_MS) return
  adminOverview.loading = true
  try {
    adminOverview.data = await api.adminGetOverview()
    adminOverview.error = ''
    adminOverview.at = Date.now()
  } catch (e) {
    adminOverview.error = e.response?.data?.message || 'error'
  } finally {
    adminOverview.loading = false
  }
}

/** The counter on a side-menu item: { n, tone } (tone 'alert' = someone is waiting on you), or null for none. */
export function adminBadge(key) {
  const c = adminOverview.data?.counts
  if (!c) return null
  const pick = (n, tone) => (n > 0 ? { n, tone } : null)
  if (key === 'daily') return pick(c.dailyAnswersPending + c.dailyComplaintsOpen, c.dailyComplaintsOpen > 0 ? 'alert' : 'todo')
  if (key === 'advent') {
    const urgent = c.adventComplaintsOpen + (c.adventChangeRequestsOpen || 0) // change requests only count while their door is open today
    return pick(urgent + c.adventDoorsToReview, urgent > 0 ? 'alert' : 'todo')
  }
  if (key === 'submissions') return pick(c.submissionsPending, 'todo')
  if (key === 'reports') return pick(c.reportsOpen, 'alert')
  return null
}
