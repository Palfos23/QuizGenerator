<template>
  <div class="modal-backdrop" @click.self="emit('close')">
    <div class="modal dq-modal" role="dialog" aria-modal="true" :aria-label="title">
      <h2 class="dq-modal-title">{{ title }}</h2>
      <p class="dq-modal-sub">{{ subtitle }}</p>

      <LoadingSkeleton v-if="loading" />

      <div v-else-if="!entries.length" class="dq-empty" style="padding:22px 0;">
        <strong>{{ $t('Ingen resultater ennå') }}</strong>
        {{ emptyText }}
      </div>

      <template v-else>
        <!-- Only for a viewer who is on the board - hidden for admins and anyone who hasn't played. -->
        <p v-if="yourDelta !== null" class="dq-delta" :class="{ 'is-up': yourDelta > 0, 'is-down': yourDelta < 0 }">
          {{ yourDelta === 0 ? $t('Akkurat på snittet') : (yourDelta > 0 ? $t('Du er {0} over snittet', [Math.abs(yourDelta)]) : $t('Du er {0} under snittet', [Math.abs(yourDelta)])) }}
        </p>

        <!-- A results ledger: rank, name, a dotted leader, the score. The winner's row is inverted. -->
        <div class="dq-ledger">
          <template v-for="row in rows" :key="'p' + row.index">
            <div class="dq-led" :class="{ 'is-winner': row.rank === 1, 'is-you': row.entry.isYou }">
              <span class="dq-led-rank">{{ pad(row.rank) }}</span>
              <span class="dq-led-name">{{ displayName(row.entry.userName) }}<span v-if="row.entry.isYou" class="dq-you-tag" :title="$t('Det er deg')">{{ $t('DU') }}</span></span>
              <span class="dq-led-dots"></span>
              <span class="dq-led-score">{{ row.entry.score }}<small>/{{ row.entry.maxScore }}</small></span>
            </div>
          </template>

          <template v-if="yourRank && yourRank.index >= shownPlayers.length">
            <div class="dq-led-gap">···</div>
            <div class="dq-led is-you">
              <span class="dq-led-rank">{{ pad(yourRank.rank) }}</span>
              <span class="dq-led-name">{{ displayName(yourRank.entry.userName) }}<span class="dq-you-tag" :title="$t('Det er deg')">{{ $t('DU') }}</span></span>
              <span class="dq-led-dots"></span>
              <span class="dq-led-score">{{ yourRank.entry.score }}<small>/{{ yourRank.entry.maxScore }}</small></span>
            </div>
          </template>

          <div class="dq-led-foot">
            <span>{{ $t('{0} spiller¦{0} spillere', [entries.length]) }}</span>
            <span class="dq-led-foot-avg">{{ $t('snitt {0} / {1}', [data.averageScore.toFixed(1), data.maxScore]) }}</span>
          </div>
        </div>
      </template>

      <!-- Only for a player who has a graded result of their own - hidden for admins and for anyone
           who hasn't been graded yet. -->
      <label v-if="preference !== null && preference !== undefined" class="dq-switch">
        <input type="checkbox" :checked="preference" @change="emit('update:preference', $event.target.checked)" />
        <span class="dq-switch-track" aria-hidden="true"></span>
        <span>{{ $t('Vis navnet mitt på denne topplisten') }}</span>
      </label>

      <div class="dq-modal-actions">
        <button class="btn btn-secondary" @click="emit('close')">{{ $t('Lukk§DailyQuizScoreboardModalT') }}</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { sharedRanks } from '../composables/sharedRanks'
import LoadingSkeleton from './LoadingSkeleton.vue'
import { t as _t } from '../i18n'
import { computed } from 'vue'
import { useEscapeKey } from '../composables/useEscapeKey'
import { shortNames } from '../services/displayNames'

// One scoreboard for the player's 'Toppliste' button and both admin views. `compact` is the player
// view (top ten, plus your own row if you're further down, first names only); the admin view lists
// everyone with full names.
const props = defineProps({
  title: { type: String, default: _t('Toppliste') },
  data: { type: Object, default: null },
  loading: { type: Boolean, default: false },
  compact: { type: Boolean, default: false },
  preference: { type: Boolean, default: null },
  subtitle: { type: String, default: _t('Hvordan det gikk med alle på denne quizen.') },
  emptyText: { type: String, default: _t('Ingen er ferdig rettet ennå.') }
})
const emit = defineEmits(['close', 'update:preference'])

useEscapeKey(() => emit('close'))

const entries = computed(() => props.data?.entries || [])
const COMPACT_TOP = 10
const shownPlayers = computed(() => (props.compact ? entries.value.slice(0, COMPACT_TOP) : entries.value))
// Equal scores share a place (13, 12, 12, 11 -> 1, 2, 2, 4).
const ranks = computed(() => sharedRanks(entries.value, e => e.score))

// What the list shows: the players in rank order.
const rows = computed(() => shownPlayers.value.map((entry, i) => ({ entry, rank: ranks.value[i], index: i })))
const yourRank = computed(() => {
  if (!props.compact) return null
  const idx = entries.value.findIndex(s => s.isYou)
  return idx === -1 ? null : { rank: ranks.value[idx], index: idx, entry: entries.value[idx] }
})

// How far the viewer's own score is from the average - null when they aren't on the board.
const yourDelta = computed(() => {
  const mine = entries.value.find(s => s.isYou)
  if (!mine || !props.data) return null
  return Math.round((mine.score - props.data.averageScore) * 10) / 10
})


// Compact boards show first names, with a surname initial added where two people share one.
const shortName = computed(() => shortNames(entries.value.map(e => e.userName)))

function displayName(name) {
  return props.compact ? shortName.value(name) : name
}

// 01, 02 ... - the ledger sets rank in a fixed two-digit column
function pad(n) {
  return String(n).padStart(2, '0')
}
</script>
