<template>
  <div class="adm-shell" :class="{ 'is-rail': rail, 'is-drawer-open': drawerOpen }">
    <!-- the side menu: a fixed column on wide screens (can shrink to icons only), a drawer on phones -->
    <aside class="adm-side" :aria-label="$t('Adminmeny')">
      <div class="adm-side-head">
        <router-link to="/admin/dashboard" class="adm-brand" @click="drawerOpen = false">
          <span class="adm-brand-mark">Q</span>
          <span class="adm-brand-text">Quizzes <small>admin</small></span>
        </router-link>
        <button type="button" class="adm-icon-btn adm-rail-toggle" :aria-label="rail ? $t('Vis hele menyen') : $t('Bare ikoner')" :title="rail ? $t('Vis hele menyen') : $t('Bare ikoner')" @click="toggleRail">
          <AppIcon name="sidebar" />
        </button>
      </div>

      <nav class="adm-side-scroll">
        <section v-for="section in ADMIN_SECTIONS" :key="section.key" class="adm-sec">
          <button
            v-if="section.key !== 'overview'"
            type="button"
            class="adm-sec-head"
            :aria-expanded="!closed[section.key]"
            @click="toggleSection(section.key)"
          >
            <span>{{ section.label }}</span>
            <AppIcon name="chevron" class="adm-sec-chev" />
          </button>
          <div v-show="rail || !closed[section.key] || section.key === 'overview'" class="adm-sec-items">
            <router-link
              v-for="item in section.items"
              :key="item.to"
              :to="item.to"
              class="adm-item"
              :class="{ 'is-active': current && current.to === item.to }"
              :title="rail ? item.label : null"
              @click="drawerOpen = false"
            >
              <span class="adm-item-ic"><AppIcon :name="item.icon" /></span>
              <span class="adm-item-label">{{ item.label }}</span>
              <span v-if="item.badge && adminBadge(item.badge)" class="adm-badge" :class="'is-' + adminBadge(item.badge).tone">{{ adminBadge(item.badge).n }}</span>
            </router-link>
          </div>
        </section>
      </nav>

      <div class="adm-side-foot">
        <button type="button" class="adm-item" @click="logout">
          <span class="adm-item-ic"><AppIcon name="logout" /></span>
          <span class="adm-item-label">{{ $t('Logg ut') }}</span>
        </button>
      </div>
    </aside>
    <div v-if="drawerOpen" class="adm-scrim" aria-hidden="true" @click="drawerOpen = false"></div>

    <div class="adm-body">
      <header class="adm-top">
        <button type="button" class="adm-icon-btn adm-menu-btn" :aria-label="$t('Meny')" @click="drawerOpen = true"><AppIcon name="menu" /></button>
        <div class="adm-crumbs">
          <span>{{ $t('Admin') }}</span>
          <template v-if="current">
            <span v-if="current.section && current.to !== '/admin/dashboard'" class="adm-crumb-sep">/</span>
            <span v-if="current.section && current.to !== '/admin/dashboard'">{{ current.section }}</span>
            <span class="adm-crumb-sep">/</span>
            <strong>{{ current.label }}</strong>
          </template>
        </div>
        <button type="button" class="adm-search" @click="jumpOpen = true">
          <AppIcon name="search" />
          <span class="adm-search-text">{{ $t('Hopp til…') }}</span>
          <kbd>{{ isMac ? '⌘' : 'Ctrl' }} K</kbd>
        </button>
        <LanguageToggle />
        <span class="adm-avatar" :title="auth.state.displayName">{{ initial }}</span>
      </header>

      <main class="adm-main">
        <slot />
      </main>
    </div>

    <AdminJump v-if="jumpOpen" @close="jumpOpen = false" />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import auth from '../services/auth'
import AppIcon from './AppIcon.vue'
import LanguageToggle from './LanguageToggle.vue'
import AdminJump from './AdminJump.vue'
import { ADMIN_SECTIONS, adminItemFor } from '../services/adminMenu'
import { adminBadge, loadAdminOverview } from '../services/adminOverview'

// The admin dashboard's frame: the side menu, a slim top bar and the page. App.vue puts every admin page inside it.
const router = useRouter()
const current = computed(() => adminItemFor(router.currentRoute.value.path))
const initial = computed(() => (auth.state.displayName || 'A').trim().charAt(0).toUpperCase())
const isMac = typeof navigator !== 'undefined' && /Mac|iPhone|iPad/.test(navigator.platform || '')

// small conveniences remembered per browser: the menu shrunk to icons, and the sections folded away
const RAIL_KEY = 'quiz_admin_rail'
const SECTIONS_KEY = 'quiz_admin_closed_sections'
function read(key, fallback) {
  try { const v = localStorage.getItem(key); return v ? JSON.parse(v) : fallback } catch (e) { return fallback }
}
function write(key, value) {
  try { localStorage.setItem(key, JSON.stringify(value)) } catch (e) { /* private mode: this visit only */ }
}
const rail = ref(read(RAIL_KEY, false))
const closed = reactive(read(SECTIONS_KEY, {}))
function toggleRail() { rail.value = !rail.value; write(RAIL_KEY, rail.value) }
function toggleSection(key) { closed[key] = !closed[key]; write(SECTIONS_KEY, { ...closed }) }

const drawerOpen = ref(false)
const jumpOpen = ref(false)

// the section holding the page you're on always opens
watch(current, item => {
  if (!item) return
  const section = ADMIN_SECTIONS.find(s => s.items.some(i => i.to === item.to))
  if (section && closed[section.key]) { closed[section.key] = false; write(SECTIONS_KEY, { ...closed }) }
}, { immediate: true })

watch(() => router.currentRoute.value.path, () => {
  drawerOpen.value = false
  loadAdminOverview()
})

function onKey(e) {
  if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
    e.preventDefault()
    jumpOpen.value = !jumpOpen.value
  } else if (e.key === 'Escape' && drawerOpen.value) {
    drawerOpen.value = false
  }
}
onMounted(() => {
  window.addEventListener('keydown', onKey)
  loadAdminOverview(true)
})
onUnmounted(() => window.removeEventListener('keydown', onKey))

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<style scoped>
.adm-shell {
  --side-w: 248px;
  display: grid;
  grid-template-columns: var(--side-w) minmax(0, 1fr);
  flex: 1; min-width: 0; /* #app is a flex row: without this the shell shrinks to its content's width */
  min-height: 100vh;
  /* warm glows that stay put while the page scrolls, so the see-through cards always have something behind them */
  background:
    radial-gradient(1100px 700px at 62% -18%, var(--admin-bg-a, rgb(var(--primary-rgb) / 0.10)), transparent 62%),
    radial-gradient(1000px 700px at 0% 105%, var(--admin-bg-b, rgb(var(--gold-rgb) / 0.06)), transparent 62%),
    var(--ink);
  background-attachment: fixed;
}
.adm-shell.is-rail { --side-w: 76px; }

/* ---- side menu ---- */
.adm-side {
  position: sticky; top: 0; height: 100vh;
  display: flex; flex-direction: column;
  margin: 12px 0 12px 12px; height: calc(100vh - 24px);
  background: var(--admin-side, var(--ink-raised));
  border: 1px solid rgb(var(--fg-rgb) / 0.06);
  backdrop-filter: blur(18px); -webkit-backdrop-filter: blur(18px);
  border-radius: var(--radius-xl);
  overflow: hidden;
  z-index: 30;
}
.adm-side-head { display: flex; align-items: center; justify-content: space-between; gap: 8px; padding: 16px 12px 14px 16px; border-bottom: 1px solid rgb(var(--fg-rgb) / 0.07); }
.adm-brand { display: flex; align-items: center; gap: 10px; color: var(--text); text-decoration: none; min-width: 0; }
.adm-brand-mark {
  width: 32px; height: 32px; flex-shrink: 0; border-radius: 10px; display: grid; place-items: center;
  font-family: var(--font-display); font-weight: 700; color: var(--on-primary);
  background: linear-gradient(135deg, var(--primary), var(--gold));
  box-shadow: 0 0 18px var(--admin-glow, transparent);
}
.adm-brand-text { font-weight: 600; letter-spacing: 0.02em; white-space: nowrap; }
.adm-brand-text small { color: var(--text-dim); font-weight: 500; margin-left: 2px; }
.adm-side-scroll { flex: 1; overflow-y: auto; padding: 8px 10px 12px; scrollbar-width: thin; }
.adm-sec { margin-top: 6px; }
.adm-sec-head {
  width: 100%; display: flex; align-items: center; justify-content: space-between;
  padding: 8px 8px 4px; border: none; background: none; cursor: pointer;
  font-size: 0.7rem; font-weight: 600; letter-spacing: 0.08em; text-transform: uppercase; color: var(--text-dim);
}
.adm-sec-head:hover { color: var(--text); }
.adm-sec-chev { width: 12px; height: 12px; transform: rotate(90deg); transition: transform 0.2s var(--ease-out); }
.adm-sec-head[aria-expanded="false"] .adm-sec-chev { transform: rotate(0deg); }
.adm-item {
  position: relative; display: flex; align-items: center; gap: 10px; width: 100%;
  padding: 7px 8px; margin: 1px 0; border: none; background: none; border-radius: 12px;
  color: var(--text-dim); text-decoration: none; font: inherit; font-size: 0.9rem; cursor: pointer; text-align: left;
  transition: background 0.15s ease, color 0.15s ease;
}
.adm-item:hover { background: rgb(var(--fg-rgb) / 0.05); color: var(--text); }
.adm-item-ic {
  width: 30px; height: 30px; flex-shrink: 0; border-radius: 10px; display: grid; place-items: center;
  background: var(--admin-tile, rgb(var(--fg-rgb) / 0.06)); color: var(--primary);
  transition: background 0.15s ease, color 0.15s ease, box-shadow 0.15s ease;
}
.adm-item-ic :deep(svg) { width: 16px; height: 16px; }
.adm-item-label { flex: 1; min-width: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.adm-item.is-active { background: rgb(var(--fg-rgb) / 0.07); color: var(--text); font-weight: 600; }
.adm-item.is-active .adm-item-ic { background: var(--primary); color: var(--on-primary); box-shadow: 0 0 16px var(--admin-glow, transparent); }
.adm-badge {
  min-width: 20px; height: 20px; padding: 0 6px; border-radius: 999px; display: grid; place-items: center;
  font-size: 0.7rem; font-weight: 700; background: rgb(var(--violet-rgb) / 0.2); color: var(--violet-ink, var(--violet));
}
.adm-badge.is-alert { background: var(--coral); color: #fff; }
.adm-side-foot { padding: 8px 10px 12px; border-top: 1px solid rgb(var(--fg-rgb) / 0.07); }

/* icons only */
.is-rail .adm-brand-text, .is-rail .adm-item-label, .is-rail .adm-sec-head span, .is-rail .adm-sec-chev { display: none; }
.is-rail .adm-side-head { flex-direction: column; padding: 14px 8px; }
.is-rail .adm-sec-head { justify-content: center; padding: 6px 0 2px; pointer-events: none; }
.is-rail .adm-sec-head::before { content: ''; display: block; width: 18px; height: 1px; background: rgb(var(--fg-rgb) / 0.12); }
.is-rail .adm-item { justify-content: center; padding: 6px 0; }
.is-rail .adm-badge { position: absolute; top: 0; right: 4px; min-width: 16px; height: 16px; font-size: 0.62rem; padding: 0 4px; }

/* ---- top bar and page ---- */
.adm-body { min-width: 0; display: flex; flex-direction: column; }
.adm-top {
  position: sticky; top: 0; z-index: 20;
  display: flex; align-items: center; gap: 12px;
  margin: 12px 16px 0; padding: 10px 14px;
  background: rgb(var(--paper-rgb) / 0.72);
  backdrop-filter: blur(14px); -webkit-backdrop-filter: blur(14px);
  border: 1px solid rgb(var(--fg-rgb) / 0.06);
  border-radius: var(--radius-xl);
}
.adm-crumbs { flex: 1; min-width: 0; display: flex; gap: 6px; align-items: baseline; font-size: 0.85rem; color: var(--text-dim); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.adm-crumbs strong { color: var(--text); font-weight: 600; }
.adm-crumb-sep { opacity: 0.5; }
.adm-search {
  display: flex; align-items: center; gap: 8px; padding: 6px 10px; min-width: 200px;
  border: 1px solid rgb(var(--fg-rgb) / 0.1); border-radius: 12px; background: var(--field-bg);
  color: var(--text-dim); font: inherit; font-size: 0.85rem; cursor: pointer;
}
.adm-search:hover { border-color: rgb(var(--primary-rgb) / 0.6); color: var(--text); }
.adm-search :deep(svg) { width: 15px; height: 15px; }
.adm-search-text { flex: 1; text-align: left; }
.adm-search kbd { font-family: var(--font-body); font-size: 0.7rem; padding: 1px 6px; border-radius: 6px; background: rgb(var(--fg-rgb) / 0.08); }
.adm-avatar {
  width: 32px; height: 32px; border-radius: 50%; display: grid; place-items: center; flex-shrink: 0;
  background: var(--admin-tile, rgb(var(--fg-rgb) / 0.08)); color: var(--gold); font-weight: 700;
}
.adm-icon-btn {
  width: 32px; height: 32px; flex-shrink: 0; display: grid; place-items: center; border-radius: 10px;
  border: 1px solid transparent; background: none; color: var(--text-dim); cursor: pointer;
}
.adm-icon-btn:hover { color: var(--text); background: rgb(var(--fg-rgb) / 0.06); }
.adm-icon-btn :deep(svg) { width: 18px; height: 18px; }
.adm-menu-btn { display: none; }
.adm-main { flex: 1; width: 100%; padding: 28px 32px 48px; }
/* admin pages were built for the narrow player layout and cap their own width - inside the dashboard they use all of it */
.adm-main > :deep(*) { max-width: none; }
.adm-scrim { display: none; }

/* ---- phones and narrow windows: the menu becomes a drawer ---- */
@media (max-width: 900px) {
  .adm-shell, .adm-shell.is-rail { grid-template-columns: minmax(0, 1fr); }
  .adm-side {
    position: fixed; top: 0; left: 0; bottom: 0; width: 280px; height: auto; margin: 8px;
    transform: translateX(-110%); transition: transform 0.25s var(--ease-out);
    background: var(--admin-solid, var(--admin-side, var(--ink-raised))); /* a drawer over the page needs a solid face */
  }
  .is-drawer-open .adm-side { transform: none; }
  .adm-rail-toggle { display: none; }
  .is-rail .adm-brand-text, .is-rail .adm-item-label, .is-rail .adm-sec-head span, .is-rail .adm-sec-chev { display: revert; }
  .is-rail .adm-item { justify-content: flex-start; padding: 7px 8px; }
  .is-rail .adm-sec-head { justify-content: space-between; pointer-events: auto; padding: 8px 8px 4px; }
  .is-rail .adm-sec-head::before { display: none; }
  .is-rail .adm-side-head { flex-direction: row; }
  .is-rail .adm-badge { position: static; }
  .adm-scrim { display: block; position: fixed; inset: 0; z-index: 25; background: rgb(0 0 0 / 0.5); }
  .adm-menu-btn { display: grid; }
  .adm-top { margin: 8px 8px 0; padding: 8px 10px; gap: 8px; }
  .adm-search { min-width: 0; }
  .adm-search-text, .adm-search kbd { display: none; }
  .adm-main { padding: 20px 16px 40px; }
}
@media (prefers-reduced-motion: reduce) {
  .adm-side, .adm-sec-chev { transition: none; }
}
</style>
