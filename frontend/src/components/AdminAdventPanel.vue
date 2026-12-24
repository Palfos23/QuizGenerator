<template>
  <div class="dq-page dq-page--wide adm-adv">
    <header class="dq-hero">
      <span class="dq-eyebrow">Admin</span>
      <h1 class="dq-title">{{ $t('Julekalender') }} {{ season?.year }}</h1>
      <p class="dq-sub">{{ $t('Fyll ut de 24 lukene i forkant, og gå gjennom hva spillerne skrev når en luke er over.') }}</p>
    </header>

    <div v-if="error" class="banner error">{{ error }}</div>
    <LoadingSkeleton v-if="loading" />

    <template v-else-if="season">
      <!-- the extra prize, drawn once the last door has closed: real name and e-mail, so the prize can be handed out -->
      <section v-if="season.draw" class="dq-card adm-draw">
        <div class="adm-draw-text">
          <strong>{{ $t('Trukket vinner av 1 Flax-lodd') }}:</strong> {{ season.draw.name }} · <a :href="'mailto:' + season.draw.email">{{ season.draw.email }}</a>
          <small>
            {{ $t('Trukket tilfeldig blant {0} deltakere.', [season.draw.participants]) }}
            <template v-if="season.draw.previous.length">{{ $t('Trukket tidligere: {0}.', [season.draw.previous.join(', ')]) }}</template>
          </small>
        </div>
        <button type="button" class="btn btn-secondary btn-sm" :disabled="redrawing" @click="redraw">
          {{ redrawing ? $t('Trekker…') : $t('Trekk på nytt') }}
        </button>
        <p v-if="redrawError" class="adm-draw-error">{{ redrawError }}</p>
      </section>
      <!-- players asking to change answers they already sent in: only today's door can still be changed -->
      <section v-if="changes.length" class="dq-card adm-changes">
        <h2 class="adm-changes-title">{{ $t('Søknader om å endre svar') }}</h2>
        <p v-if="!waitingChanges.length" class="adm-changes-sub">{{ $t('Ingen venter på svar.') }}</p>
        <p v-else class="adm-changes-sub">{{ $t('Svarer du ja, kan spilleren sende inn luka én gang til før midnatt.') }}</p>
        <article v-for="c in waitingChanges" :key="c.id" class="adm-change">
          <header class="adm-change-head">
            <strong>{{ c.player }}</strong>
            <span>{{ $t('Luke {0}', [c.day]) }} · {{ c.category }} · {{ timeLabel(c.createdAt) }}</span>
          </header>
          <p class="adm-change-reason">«{{ c.reason }}»</p>
          <p class="adm-change-answers">
            <span class="adm-change-k">{{ $t('Sendte inn:') }}</span> {{ c.answers.join(' · ') }}
            <span v-if="c.jokerUsed" class="adm-change-tag"><AppIcon name="cards" /> {{ $t('joker') }}</span>
            <span v-if="c.risky" class="adm-change-tag"><AppIcon name="dice" /> {{ $t('satset') }}</span>
          </p>
          <div class="adm-change-actions">
            <input v-model="changeNotes[c.id]" class="adm-change-note" type="text" maxlength="300" :placeholder="$t('Melding til spilleren (valgfritt)')" />
            <button class="btn btn-primary btn-sm" :disabled="decidingChange === c.id" @click="decideChange(c, true)">{{ $t('Ja, la hen endre') }}</button>
            <button class="btn btn-secondary btn-sm" :disabled="decidingChange === c.id" @click="decideChange(c, false)">{{ $t('Nei') }}</button>
          </div>
        </article>
        <details v-if="earlierChanges.length" class="adm-changes-earlier">
          <summary>{{ $t('Tidligere søknader ({0})', [earlierChanges.length]) }}</summary>
          <ul>
            <li v-for="c in earlierChanges" :key="c.id">
              <strong>{{ c.player }}</strong> · {{ $t('Luke {0}', [c.day]) }} · <span class="adm-change-state" :class="'is-' + changeState(c).tone">{{ changeState(c).label }}</span>
              <div class="adm-change-reason is-small">«{{ c.reason }}»<template v-if="c.adminNote"> - {{ $t('ditt svar:') }} «{{ c.adminNote }}»</template></div>
            </li>
          </ul>
        </details>
      </section>

      <!-- the 24 doors -->
      <div class="adm-grid">
        <button
          v-for="d in season.days"
          :key="d.day"
          type="button"
          class="adm-door"
          :class="{ 'is-selected': selected === d.day, 'is-ready': d.ready, 'is-review': d.closed && d.entries > 0 && !d.approved }"
          :title="doorTitle(d)"
          @click="select(d.day)"
        >
          <span class="adm-door-n">{{ d.day }}</span>
          <span v-if="d.type" class="adm-door-type" :class="'is-' + d.type.toLowerCase()"><AppIcon :name="typeInfo(d.type).icon" /><span class="adm-door-type-name">{{ typeInfo(d.type).short }}</span></span>
          <span v-else class="adm-door-sub">·</span>
          <span v-if="d.entries > 0" class="adm-door-sub">{{ $t('{0} svar', [d.entries]) }}</span>
          <span v-if="d.openComplaints > 0" class="adm-door-badge" :title="$t('{0} åpne klager', [d.openComplaints])">{{ d.openComplaints }}</span>
        </button>
      </div>
      <p class="adm-legend">
        <span class="adm-dot is-ready"></span> {{ $t('ferdig utfylt') }}
        <span class="adm-dot is-review"></span> {{ $t('over - svarene må gjennomgås') }}
        <span class="adm-dot adm-dot--badge">1</span> {{ $t('åpne klager fra spillere') }}
      </p>
      <p class="adm-legend adm-legend--types">
        <span v-for="(info, type) in TYPES" :key="type" class="adm-door-type" :class="'is-' + type.toLowerCase()"><AppIcon :name="info.icon" /> {{ info.name }}</span>
      </p>

      <!-- the selected door -->
      <section v-if="day" class="dq-card adm-editor">
        <h2 class="adm-h">{{ $t('Luke {0}', [day.day]) }} <small>{{ dateLabel(day.date) }} · {{ dayState }}</small></h2>

        <div class="field">
          <label>{{ $t('Kategori') }}</label>
          <input type="text" v-model="form.category" maxlength="200" :placeholder="$t('F.eks. Land med bokstaven T i navnet')" />
        </div>

        <div class="field">
          <label>{{ $t('Type luke') }}</label>
          <select v-model="form.type" :disabled="day.locked" @change="typeChanged">
            <option v-for="(info, key) in TYPES" :key="key" :value="key">{{ info.name }}</option>
          </select>
          <p class="picker-hint" style="margin:6px 0 0;">{{ typeInfo(form.type).rules }}</p>
        </div>

        <div class="field">
          <label>{{ form.type === 'ONE_OF_FOUR' ? $t('Ditt ene svar (gullsvaret)') : $t('Dine 4 svar (skjult for spillerne)') }}</label>
          <div v-for="(_, i) in form.answers" :key="i" class="adm-answer">
            <input type="text" v-model="form.answers[i]" maxlength="100" :disabled="day.locked" :placeholder="$t('Svar {0}', [i + 1])" />
            <label v-if="form.type === 'WILDCARD'" class="adm-wild" :class="{ 'is-on': form.wildcardIndex === i }">
              <input type="radio" :value="i" v-model="form.wildcardIndex" :disabled="day.locked" /> <AppIcon name="star" /> {{ $t('Wildcard') }}
            </label>
          </div>
          <p v-if="day.locked" class="picker-hint" style="margin:6px 0 0;">{{ $t('{0} spillere har allerede svart - type og svar kan ikke endres lenger. Bruk gjennomgangen under for å rette hvordan svar leses.', [day.entries]) }}</p>
        </div>

        <div v-if="form.type === 'OPPOSITE'" class="field">
          <label>{{ $t('Andre svar som passer kategorien (valgfritt)') }}</label>
          <textarea v-model="form.validAnswers" rows="5" :placeholder="$t('Ett svar per linje')"></textarea>
          <p class="picker-hint" style="margin:6px 0 0;">{{ $t('Alle de 4 svarene til en spiller må passe kategorien for å få 5 poeng - ellers kunne man bare skrive tull. Dine egne svar passer alltid. Legg inn andre svar som passer her; svar som ikke står her, regnes som feil til du godkjenner dem i gjennomgangen. Listen kan utvides selv etter at spillere har svart.') }}</p>
        </div>

        <button class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? $t('Lagrer…') : $t('Lagre luka') }}</button>
        <span v-if="saved" class="adm-saved">✓ {{ $t('Lagret') }}</span>
        <p v-if="!day.locked && form.type === 'ONE_OF_FOUR'" class="picker-hint">{{ $t('Spillerne skriver fortsatt 4 svar - bare ett av dem trenger å treffe.') }}</p>
      </section>

      <!-- going through what the players wrote -->
      <section v-if="day && day.entries > 0" class="dq-card adm-review">
        <h2 class="adm-h">{{ $t('Gjennomgang') }} <small>{{ $t('{0} spillere har svart', [day.entries]) }}</small></h2>
        <LoadingSkeleton v-if="reviewLoading" />
        <template v-else-if="review">
          <p class="picker-hint" style="margin-top:0;">
            {{ $t('Svar som er skrevet likt som ditt, teller automatisk (stor/liten bokstav, aksenter og tegnsetting spiller ingen rolle). Rett opp resten her - valget gjelder alle som skrev det samme.') }}
          </p>
          <p class="adm-gm"><AppIcon name="crown" /> {{ $t('Spillmesteren har {0} poeng på denne luka akkurat nå.', [review.gamemasterPoints]) }}</p>

          <!-- the players' complaints: "Burde dette telle?" -->
          <div v-if="review.complaints.length" class="adm-complaints">
            <h3 class="adm-h3">{{ $t('Klager') }} <small>{{ $t('{0} åpne', [openComplaints.length]) }}</small></h3>
            <div v-for="c in openComplaints" :key="c.id" class="adm-complaint">
              <div class="adm-complaint-head">
                <strong>{{ c.player }}</strong>
                <small>{{ timeLabel(c.createdAt) }}</small>
              </div>
              <p class="adm-complaint-claim">
                «{{ c.text }}» {{ $t('burde') }}
                <template v-if="c.suggestedIndex === -2">{{ $t('passe i kategorien') }}</template>
                <template v-else-if="c.suggestedIndex !== null">{{ $t('telle som') }} <strong>{{ review.hidden[c.suggestedIndex] }}</strong></template>
                <template v-else>{{ $t('telle') }}</template>
                <span v-if="sameSpelling(c) > 1" class="adm-count">{{ $t('{0} klager på samme svar', [sameSpelling(c)]) }}</span>
              </p>
              <p v-if="c.comment" class="adm-complaint-comment">«{{ c.comment }}»</p>
              <div v-if="rejecting === c.id" class="adm-complaint-actions">
                <input v-model="rejectNote" type="text" class="adv-input" maxlength="300" :placeholder="$t('Begrunnelse til spilleren (valgfritt)')" @keydown.enter.prevent="reject(c)" />
                <button class="btn btn-sm btn-primary" :disabled="busy" @click="reject(c)">{{ $t('Avvis klagen') }}</button>
                <button class="btn btn-sm btn-secondary" :disabled="busy" @click="rejecting = null">{{ $t('Avbryt') }}</button>
              </div>
              <div v-else class="adm-complaint-actions">
                <select v-if="c.suggestedIndex === null" v-model="acceptAs[c.id]" class="adv-input adm-accept-as">
                  <option :value="undefined" disabled>{{ $t('Tell som…') }}</option>
                  <option v-if="review.type === 'OPPOSITE'" :value="-2">{{ $t('Passer kategorien') }}</option>
                  <option v-for="(h, i) in review.hidden" :key="i" :value="i">= {{ h }}</option>
                </select>
                <button class="btn btn-sm btn-primary" :disabled="busy || (c.suggestedIndex === null && acceptAs[c.id] === undefined)" @click="accept(c)">{{ $t('Godta') }}</button>
                <button class="btn btn-sm btn-secondary" :disabled="busy" @click="startReject(c)">{{ $t('Avvis') }}</button>
              </div>
            </div>
            <p v-if="!openComplaints.length" class="picker-hint" style="margin:0;">{{ $t('Alle klagene er behandlet.') }}</p>
            <p class="picker-hint" style="margin:8px 0 0;">{{ $t('Godtar du en klage, teller svaret for alle som skrev det samme, og alle klager på det svaret blir godtatt. Retter du svaret i «Per svar», blir klagen godtatt automatisk.') }}</p>

            <details v-if="handledComplaints.length" class="adm-handled">
              <summary>{{ $t('Behandlede klager ({0})', [handledComplaints.length]) }}</summary>
              <div v-for="c in handledComplaints" :key="c.id" class="adm-handled-row">
                <span class="adm-cstatus" :class="'is-' + c.status.toLowerCase()">{{ c.status === 'ACCEPTED' ? $t('Godtatt') : $t('Avvist') }}</span>
                <span class="adm-handled-text"><strong>{{ c.player }}</strong>: «{{ c.text }}»<small v-if="c.adminNote"> – {{ c.adminNote }}</small></span>
                <button type="button" class="adm-link" :disabled="busy" @click="reopen(c)">{{ $t('Åpne igjen') }}</button>
              </div>
            </details>
          </div>

          <div class="adm-tabs" role="tablist">
            <button type="button" role="tab" class="adm-tab" :class="{ 'is-on': reviewTab === 'answers' }" :aria-selected="reviewTab === 'answers'" @click="reviewTab = 'answers'">
              {{ $t('Per svar') }} <span>{{ review.answers.length }}</span>
            </button>
            <button type="button" role="tab" class="adm-tab" :class="{ 'is-on': reviewTab === 'players' }" :aria-selected="reviewTab === 'players'" @click="reviewTab = 'players'">
              {{ $t('Per spiller') }} <span>{{ review.players.length }}</span>
            </button>
          </div>

          <div v-if="reviewTab === 'answers'" class="adm-table">
            <label v-if="hasGroups" class="adm-group-toggle"><input v-model="groupSimilar" type="checkbox" /> {{ $t('Samle like stavemåter') }}</label>
            <!-- Spellings that look like the same answer ("Dæhlie", "Bjørn Dæhli") sit together under the most common one,
                 with one choice for all of them; each keeps its own choice underneath. -->
            <div v-for="g in answerGroups" :key="g.key" :class="{ 'adm-group': g.members.length > 1 }">
              <div v-if="g.members.length > 1" class="adm-group-head">
                <div class="adm-row-text">
                  <strong>{{ g.members[0].text }}</strong>
                  <span class="adm-count">{{ $t('{0} svar', [g.total]) }} · {{ $t('{0} stavemåter', [g.members.length]) }}</span>
                </div>
                <select class="adv-input" :value="groupValue(g)" :disabled="busy" @change="decideGroup(g, $event.target.value)">
                  <option value="mixed" disabled>{{ $t('Ulike valg - sett alle til…') }}</option>
                  <option value="auto">{{ $t('Alle automatisk') }}</option>
                  <option value="-1">{{ $t('Ingen teller som treff') }}</option>
                  <option v-if="review.type === 'OPPOSITE'" value="-2">{{ $t('Alle passer kategorien') }}</option>
                  <option v-for="(h, i) in review.hidden" :key="i" :value="String(i)">{{ $t('Alle = {0}', [h]) }}</option>
                </select>
                <div v-if="g.suggest !== null" class="adm-suggest-row">
                  <button type="button" class="adm-suggest" :disabled="busy" @click="decideGroup(g, String(g.suggest))">
                    {{ $t('Tell alle som «{0}»', [review.hidden[g.suggest]]) }}
                  </button>
                </div>
              </div>
              <div v-for="a in g.members" :key="a.normalized" class="adm-row" :class="{ 'is-miss': isMiss(a), 'is-member': g.members.length > 1 }">
                <div class="adm-row-text">
                  <strong>{{ a.text }}</strong>
                  <span class="adm-count">{{ a.count }}×</span>
                  <span v-if="complaintsFor(a) > 0" class="adm-flag adm-flag--complaint">{{ $t('{0} klage¦{0} klager', [complaintsFor(a)]) }}</span>
                  <button v-if="g.members.length === 1 && a.looksLike !== null && a.looksLike !== undefined && a.decision === null" type="button" class="adm-suggest adm-suggest--inline" :disabled="busy" @click="decide(a, String(a.looksLike))">
                    {{ $t('Ligner på «{0}» - tell som det', [review.hidden[a.looksLike]]) }}
                  </button>
                  <span v-if="a.manualGroup && g.members.length > 1" class="adm-flag">{{ $t('samlet av deg') }}</span>
                  <button v-if="groupSimilar" type="button" class="adm-link adm-move" :disabled="busy" @click="moving = moving === a.normalized ? null : a.normalized">
                    {{ moving === a.normalized ? $t('Avbryt') : $t('Flytt til gruppe') }}
                  </button>
                  <!-- the game master's own grouping: any answer can join any group, however unlike the spellings are -->
                  <select v-if="moving === a.normalized" class="adv-input adm-move-select" :disabled="busy" @change="moveTo(a, g, $event.target.value)">
                    <option value="" selected disabled>{{ $t('Legg «{0}» sammen med…', [a.text]) }}</option>
                    <option v-for="o in moveTargets(g)" :key="o.key" :value="o.key">{{ o.label }}</option>
                    <option v-if="g.members.length > 1" value="__alone">{{ $t('Ta ut - egen gruppe') }}</option>
                    <option v-if="a.manualGroup" value="__auto">{{ $t('Automatisk gruppering igjen') }}</option>
                  </select>
                </div>
                <select class="adv-input" :value="selectValue(a)" @change="decide(a, $event.target.value)">
                  <option value="auto">{{ $t('Automatisk') }} ({{ a.decision !== null ? '…' : readLabel(a) }})</option>
                  <option value="-1">{{ $t('Teller IKKE som treff') }}</option>
                  <option v-if="review.type === 'OPPOSITE'" value="-2">{{ $t('Passer kategorien (ikke treff)') }}</option>
                  <option v-for="(h, i) in review.hidden" :key="i" :value="String(i)">= {{ h }}</option>
                </select>
              </div>
            </div>
          </div>

          <template v-else>
            <input v-if="review.players.length > 6" v-model="playerFilter" type="search" class="adv-input adm-filter" :placeholder="$t('Søk etter spiller')" />
            <p class="picker-hint" style="margin:0 0 6px;">
              {{ review.closed ? $t('Poengene er slik de står nå, med rettelsene dine.') : $t('Poengene er slik de ville stått hvis luka stengte nå.') }}
            </p>
            <div class="adm-players">
              <div v-for="p in filteredPlayers" :key="p.name + p.submittedAt" class="adm-player">
                <div class="adm-player-who">
                  <strong>{{ p.name }}</strong>
                  <span v-if="p.jokerUsed" class="adm-flag">{{ $t('Joker') }}</span>
                  <span v-if="p.risky" class="adm-flag adm-flag--risk">{{ $t('Risiko') }}</span>
                  <small>{{ timeLabel(p.submittedAt) }}</small>
                </div>
                <div class="adm-player-answers">
                  <span
                    v-for="(ans, i) in p.answers"
                    :key="i"
                    class="adm-chip"
                    :class="{ 'is-hit': p.matches[i] >= 0, 'is-opposite': review.type === 'OPPOSITE', 'is-unfit': unfit(p, i) }"
                    :title="p.matches[i] >= 0 ? '= ' + review.hidden[p.matches[i]] : unfit(p, i) ? $t('passer ikke i kategorien') : $t('ikke treff')"
                  ><span v-if="unfit(p, i)" class="adm-chip-x" aria-hidden="true">✕</span>{{ ans }}</span>
                  <small v-if="review.type === 'OPPOSITE' && whyZero(p)" class="adm-player-why">{{ whyZero(p) }}</small>
                </div>
                <div class="adm-player-points" :class="{ 'is-neg': p.points < 0 }">{{ $t('{0} p', [p.points]) }}</div>
              </div>
              <p v-if="!filteredPlayers.length" class="picker-hint">{{ $t('Ingen spillere med det navnet.') }}</p>
            </div>
          </template>

          <div class="adm-status" :class="'is-' + reviewStage">
            <ol class="adm-steps">
              <li :class="{ 'is-on': reviewStage === 'open' }">{{ $t('Åpen') }}</li>
              <li :class="{ 'is-on': reviewStage === 'closed' }">{{ $t('Stengt - gjennomgås') }}</li>
              <li :class="{ 'is-on': reviewStage === 'approved' }">{{ $t('Godkjent') }}</li>
            </ol>
            <p class="adm-status-text">
              {{ statusText }}
              <strong v-if="openComplaints.length && !review.approved" class="adm-status-warn">{{ $t('{0} klage er ikke behandlet.¦{0} klager er ikke behandlet.', [openComplaints.length]) }}</strong>
            </p>
            <button class="btn btn-sm" :class="review.approved ? 'btn-secondary' : 'btn-primary'" @click="approve(!review.approved)">
              {{ review.approved ? $t('Angre godkjenning') : $t('Godkjenn resultatet') }}
            </button>
          </div>
        </template>
      </section>
    </template>
  </div>
</template>

<script setup>
import LoadingSkeleton from './LoadingSkeleton.vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { t as _t, locale } from '../i18n'
import api from '../services/api'
import { TYPES, typeInfo } from '../services/advent'
import { loadAdminOverview } from '../services/adminOverview'
import AppIcon from './AppIcon.vue'

const season = ref(null)

// "Trekk på nytt": a new winner of the extra prize; the current one and the top three can't be drawn
const redrawing = ref(false)
const redrawError = ref('')
async function redraw() {
  if (!confirm(_t('Trekke en ny vinner? {0} kan ikke trekkes igjen, og alle ser den nye vinneren med en gang.', [season.value.draw.name]))) return
  redrawing.value = true
  redrawError.value = ''
  try {
    season.value = await api.adminRedrawAdvent()
  } catch (e) {
    redrawError.value = e.response?.data?.message || _t('Kunne ikke trekke på nytt.')
  } finally {
    redrawing.value = false
  }
}
const selected = ref(null)
const day = ref(null)
const review = ref(null)
const loading = ref(true)
const reviewLoading = ref(false)
const saving = ref(false)
const saved = ref(false)
const error = ref('')
const reviewTab = ref('answers')
const busy = ref(false)
const rejecting = ref(null)
const rejectNote = ref('')
const acceptAs = reactive({})
const playerFilter = ref('')
const form = reactive({ category: '', type: 'NORMAL', answers: ['', '', '', ''], wildcardIndex: null, validAnswers: '' })

const groupSimilar = ref(true)
const moving = ref(null) // the answer whose "move to group" picker is open
function isMiss(a) {
  return review.value.type === 'OPPOSITE' ? !a.fits : a.matchedIndex < 0
}
const hasGroups = computed(() => (review.value?.answers || []).some(a => a.group && a.group !== a.normalized))
// The per-answer list as groups: answers that look alike together (the most common first), the groups with something
// to decide first. With grouping off, every spelling is its own group.
const answerGroups = computed(() => {
  if (!review.value) return []
  const byKey = new Map()
  for (const a of sortedAnswers.value) {
    const key = groupSimilar.value && a.group ? a.group : a.normalized
    if (!byKey.has(key)) byKey.set(key, [])
    byKey.get(key).push(a)
  }
  const groups = [...byKey.entries()].map(([key, members]) => {
    members.sort((x, y) => (x.normalized === key ? -1 : y.normalized === key ? 1 : y.count - x.count))
    const total = members.reduce((n, m) => n + m.count, 0)
    // what the whole group most likely is: the hidden answer its leader counts as, or the one its misses look like
    let suggest = members[0].matchedIndex >= 0 ? members[0].matchedIndex : null
    if (suggest === null) {
      const likes = [...new Set(members.map(m => m.looksLike).filter(v => v !== null && v !== undefined))]
      if (likes.length === 1) suggest = likes[0]
    }
    if (suggest !== null && review.value.type !== 'OPPOSITE' && members.every(m => m.matchedIndex === suggest)) suggest = null
    if (members.length === 1 || review.value.type === 'OPPOSITE') suggest = null
    return { key, members, total, suggest, needsLook: members.some(isMiss) }
  })
  return groups.sort((x, y) => y.needsLook - x.needsLook || y.total - x.total)
})
// What the group header shows: one choice when every spelling counts the same way. "Hagrid" read automatically and
// "Gygrid" set by hand both count as Hagrid, so that's "Alle = Hagrid", not "Ulike valg".
function groupValue(g) {
  const values = new Set(g.members.map(a => (selectValue(a) === 'auto' && a.matchedIndex >= 0 && review.value.type !== 'OPPOSITE' ? String(a.matchedIndex) : selectValue(a))))
  if (values.size === 1) return [...values][0]
  return 'mixed'
}
// One choice for every spelling in the group: the same decision, saved for each of them in turn.
async function decideGroup(g, value) {
  if (value === 'mixed') return
  busy.value = true
  error.value = ''
  try {
    let last = null
    for (const a of g.members) {
      if (selectValue(a) === value) continue
      // already read as that answer automatically: nothing to store
      if (a.decision === null && value !== 'auto' && Number(value) >= 0 && a.matchedIndex === Number(value)) continue
      last = await api.adminDecideAdventAnswer(selected.value, a.text, value === 'auto' ? null : Number(value))
    }
    if (last) {
      review.value = last
      if (last.complaints.length) season.value = await api.adminGetAdventSeason()
    }
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre valget.')
    await loadReview()
  } finally {
    busy.value = false
  }
}

const sortedAnswers = computed(() => {
  if (!review.value) return []
  // what is not counted as a hit comes first - that's the part that may need a decision
  const opposite = review.value.type === 'OPPOSITE'
  const needsLook = a => (opposite ? !a.fits : a.matchedIndex < 0)
  return [...review.value.answers].sort((a, b) => needsLook(b) - needsLook(a) || b.count - a.count)
})

const openComplaints = computed(() => (review.value?.complaints || []).filter(c => c.status === 'OPEN'))
const handledComplaints = computed(() => (review.value?.complaints || []).filter(c => c.status !== 'OPEN'))
function complaintsFor(a) {
  return openComplaints.value.filter(c => c.normalized === a.normalized).length
}
function sameSpelling(c) {
  return openComplaints.value.filter(x => x.normalized === c.normalized).length
}

// Every complaint call answers with the fresh review; the door grid's badges follow.
async function complaintCall(fn, failMsg) {
  busy.value = true
  error.value = ''
  try {
    review.value = await fn()
    season.value = await api.adminGetAdventSeason()
  } catch (e) {
    error.value = e.response?.data?.message || failMsg
  } finally {
    busy.value = false
  }
}
function accept(c) {
  const as = c.suggestedIndex === null ? acceptAs[c.id] : null
  return complaintCall(() => api.adminAcceptAdventComplaint(c.id, as), _t('Kunne ikke godta klagen.'))
}
function startReject(c) {
  rejecting.value = c.id
  rejectNote.value = ''
}
async function reject(c) {
  await complaintCall(() => api.adminRejectAdventComplaint(c.id, rejectNote.value.trim()), _t('Kunne ikke avvise klagen.'))
  rejecting.value = null
}
function reopen(c) {
  return complaintCall(() => api.adminReopenAdventComplaint(c.id), _t('Kunne ikke åpne klagen igjen.'))
}

const dayState = computed(() => {
  if (!day.value) return ''
  if (day.value.closed) return _t('over')
  return day.value.date === season.value.today ? _t('åpen i dag') : _t('åpner senere')
})

const filteredPlayers = computed(() => {
  const q = playerFilter.value.trim().toLowerCase()
  const list = review.value?.players || []
  return q ? list.filter(p => p.name.toLowerCase().includes(q)) : list
})

// Where the door is: open today, closed and waiting for you, or approved - and what the players see because of it.
const reviewStage = computed(() => (!review.value ? 'open' : review.value.approved && review.value.closed ? 'approved' : review.value.closed ? 'closed' : 'open'))
const statusText = computed(() => {
  if (!review.value || !day.value) return ''
  const shows = dateLabel(nextDay(day.value.date))
  if (!review.value.closed) {
    return review.value.approved
      ? _t('Luka er åpen. Spillerne ser resultatet fra {0}, som endelig - du har allerede godkjent det.', [shows])
      : _t('Luka er åpen. Spillerne ser resultatet fra {0}, merket «foreløpig» til du godkjenner det.', [shows])
  }
  return review.value.approved
    ? _t('Spillerne ser resultatet som endelig. Retter du noe nå, endres poengene likevel.')
    : _t('Luka er stengt. Spillerne ser resultatet nå, merket «foreløpig» til du godkjenner det.')
})

function nextDay(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  const n = new Date(y, m - 1, d + 1)
  return `${n.getFullYear()}-${String(n.getMonth() + 1).padStart(2, '0')}-${String(n.getDate()).padStart(2, '0')}`
}

function timeLabel(iso) {
  if (!iso) return ''
  const t = new Date(iso)
  return t.toLocaleString(locale, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })
}

// ---- requests to change sent-in answers
const changes = ref([])
const changeNotes = reactive({})
const decidingChange = ref(null)
const waitingChanges = computed(() => changes.value.filter(c => c.status === 'OPEN' && c.doorOpen))
const earlierChanges = computed(() => changes.value.filter(c => !(c.status === 'OPEN' && c.doorOpen)))
function changeState(c) {
  if (c.status === 'ACCEPTED') return { tone: 'ok', label: c.used ? _t('fikk ja - har endret') : _t('fikk ja - har ikke endret ennå') }
  if (c.status === 'REJECTED') return { tone: 'no', label: _t('fikk nei') }
  return { tone: 'late', label: _t('luka stengte før du svarte') }
}
async function loadChanges() {
  try {
    changes.value = await api.adminGetAdventChangeRequests()
  } catch (e) {
    // the doors still work without this list
  }
}
async function decideChange(c, accept) {
  decidingChange.value = c.id
  error.value = ''
  try {
    changes.value = await api.adminDecideAdventChange(c.id, accept, (changeNotes[c.id] || '').trim())
    loadAdminOverview(true)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre svaret.')
    loadChanges()
  } finally {
    decidingChange.value = null
  }
}

onMounted(async () => {
  loadChanges()
  try {
    season.value = await api.adminGetAdventSeason()
    const today = season.value.days.find(d => d.date === season.value.today)
    await select(today ? today.day : 1)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste julekalenderen.')
  } finally {
    loading.value = false
  }
})

function dateLabel(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString(locale, { day: 'numeric', month: 'long' })
}

// the tooltip: the kind of door and how far along it is (the tag on the door shows the kind)
function doorTitle(d) {
  const parts = [_t('Luke {0}', [d.day])]
  if (d.type) parts.push(typeInfo(d.type).name)
  parts.push(d.ready ? _t('ferdig utfylt') : _t('ikke ferdig'))
  if (d.entries > 0) parts.push(_t('{0} svar', [d.entries]))
  return parts.join(' · ')
}

function fillForm(d) {
  form.category = d.category || ''
  form.type = d.type
  form.wildcardIndex = d.wildcardIndex
  form.validAnswers = (d.validAnswers || []).join('\n')
  form.answers = resize(d.answers, TYPES[d.type] && d.type === 'ONE_OF_FOUR' ? 1 : 4)
}

function resize(list, n) {
  const out = list.slice(0, n)
  while (out.length < n) out.push('')
  return out
}

function typeChanged() {
  form.answers = resize(form.answers, form.type === 'ONE_OF_FOUR' ? 1 : 4)
  if (form.type !== 'WILDCARD') form.wildcardIndex = null
}

async function select(n) {
  selected.value = n
  saved.value = false
  error.value = ''
  review.value = null
  playerFilter.value = ''
  rejecting.value = null
  try {
    day.value = await api.adminGetAdventDay(n)
    fillForm(day.value)
    if (day.value.entries > 0) loadReview()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste luka.')
  }
}

async function loadReview() {
  reviewLoading.value = true
  try {
    review.value = await api.adminGetAdventReview(selected.value)
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste gjennomgangen.')
  } finally {
    reviewLoading.value = false
  }
}

async function save() {
  saving.value = true
  saved.value = false
  error.value = ''
  try {
    day.value = await api.adminSaveAdventDay(selected.value, {
      category: form.category,
      type: form.type,
      answers: form.answers,
      wildcardIndex: form.type === 'WILDCARD' ? form.wildcardIndex : null,
      validAnswers: form.type === 'OPPOSITE' ? form.validAnswers.split('\n') : []
    })
    fillForm(day.value)
    season.value = await api.adminGetAdventSeason()
    saved.value = true
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre luka.')
  } finally {
    saving.value = false
  }
}

function selectValue(a) {
  return a.decision === null || a.decision === undefined ? 'auto' : String(a.decision)
}

// Upside-down doors: an answer that is not one of the game master's and doesn't fit the category costs the player the door.
function unfit(p, i) {
  return review.value.type === 'OPPOSITE' && p.matches[i] < 0 && p.fits?.[i] === false
}

// Why a player got nothing on an upside-down door - hitting the game master, writing something outside the category, or both.
function whyZero(p) {
  if (p.points !== 0) return ''
  const hits = p.answers.filter((_, i) => p.matches[i] >= 0)
  const outside = p.answers.filter((_, i) => unfit(p, i))
  const parts = []
  if (hits.length) parts.push(_t('Traff spillmesteren: {0}', [hits.join(', ')]))
  if (outside.length) parts.push(_t('Passer ikke i kategorien: {0}', [outside.join(', ')]))
  return parts.join(' · ')
}

function readLabel(a) {
  if (a.matchedIndex >= 0) return `= ${review.value.hidden[a.matchedIndex]}`
  if (review.value.type === 'OPPOSITE') return a.fits ? _t('passer, ikke treff') : _t('passer ikke')
  return _t('ikke treff')
}

async function decide(a, value) {
  error.value = ''
  try {
    review.value = await api.adminDecideAdventAnswer(selected.value, a.text, value === 'auto' ? null : Number(value))
    if (review.value.complaints.length) season.value = await api.adminGetAdventSeason()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre valget.')
  }
}

// The other groups an answer can join, the hits first (they're the usual place for a misspelling to go).
function moveTargets(current) {
  return answerGroups.value
    .filter(g => g.key !== current.key)
    .map(g => {
      const lead = g.members[0]
      const reading = lead.matchedIndex >= 0 ? ` (= ${review.value.hidden[lead.matchedIndex]})` : ''
      return { key: lead.normalized, label: lead.text + reading, hit: lead.matchedIndex >= 0 }
    })
    .sort((x, y) => y.hit - x.hit || x.label.localeCompare(y.label, locale))
}

// Moves an answer into another group (or out on its own). Joining a group that counts as a hidden answer counts it the
// same way, so "Gygrid" into Hagrid's group is one step; the group's choice can still be changed afterwards.
async function moveTo(a, from, target) {
  if (!target) return
  busy.value = true
  error.value = ''
  try {
    const groupWith = target === '__alone' ? a.text : target === '__auto' ? null : target
    let r = await api.adminGroupAdventAnswer(selected.value, a.text, groupWith)
    const lead = target.startsWith('__') ? null : r.answers.find(x => x.normalized === target)
    const me = r.answers.find(x => x.normalized === a.normalized)
    if (lead && me && lead.matchedIndex >= 0 && me.matchedIndex !== lead.matchedIndex) {
      r = await api.adminDecideAdventAnswer(selected.value, a.text, lead.matchedIndex)
    }
    review.value = r
    moving.value = null
    if (r.complaints.length) season.value = await api.adminGetAdventSeason()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke flytte svaret.')
  } finally {
    busy.value = false
  }
}

async function approve(approved) {
  error.value = ''
  try {
    review.value = await api.adminApproveAdventDay(selected.value, approved)
    season.value = await api.adminGetAdventSeason()
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke lagre.')
  }
}
</script>

<style scoped>
.adm-draw { margin-bottom: 18px; display: flex; flex-wrap: wrap; gap: 10px 16px; align-items: center; justify-content: space-between; border: 1px solid rgb(var(--gold-rgb) / 0.4); }
.adm-draw-text { flex: 1; min-width: 0; }
.adm-draw small { display: block; color: var(--text-dim); margin-top: 2px; }
.adm-draw-error { flex-basis: 100%; margin: 0; color: var(--coral); font-size: 0.85rem; }
.adm-changes { margin-bottom: 18px; border: 1px solid rgb(var(--gold-rgb) / 0.4); }
.adm-changes-title { margin: 0; font-size: 1.1rem; }
.adm-changes-sub { margin: 4px 0 10px; color: var(--text-dim); font-size: 0.9rem; }
.adm-change { padding: 12px 0; border-top: 1px solid var(--rule); }
.adm-change-head { display: flex; flex-wrap: wrap; gap: 4px 10px; align-items: baseline; }
.adm-change-head span { color: var(--text-dim); font-size: 0.85rem; }
.adm-change-reason { margin: 6px 0; font-style: italic; }
.adm-change-reason.is-small { margin: 2px 0 8px; font-size: 0.88rem; color: var(--text-dim); }
.adm-change-answers { margin: 0 0 8px; font-size: 0.92rem; display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
.adm-change-k { color: var(--text-dim); }
.adm-change-tag { display: inline-flex; align-items: center; gap: 3px; font-size: 0.78rem; padding: 1px 8px; border-radius: 999px; background: rgb(var(--violet-rgb) / 0.16); color: var(--violet-ink, var(--violet)); }
.adm-change-tag :deep(svg) { width: 12px; height: 12px; }
.adm-change-actions { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.adm-change-note { flex: 1 1 220px; min-width: 0; }
.adm-changes-earlier { margin-top: 8px; font-size: 0.9rem; }
.adm-changes-earlier summary { cursor: pointer; color: var(--text-dim); }
.adm-changes-earlier ul { list-style: none; margin: 8px 0 0; padding: 0; }
.adm-change-state { font-size: 0.82rem; font-weight: 600; }
.adm-change-state.is-ok { color: var(--teal-ink, var(--teal)); }
.adm-change-state.is-no { color: var(--coral-ink, var(--coral)); }
.adm-change-state.is-late { color: var(--text-dim); }
.adm-grid { display: grid; grid-template-columns: repeat(8, 1fr); gap: 6px; }
.adm-door { position: relative; display: flex; flex-direction: column; align-items: center; padding: 8px 2px; background: var(--ink-raised); border: 1px solid var(--rule); border-radius: var(--radius-sm); color: var(--text); font-family: var(--font-body); cursor: pointer; }
.adm-door-n { font-family: var(--font-display); font-weight: 700; font-size: 1.15rem; }
.adm-door-sub { font-size: 0.72rem; color: var(--text-dim); }
/* the kind of door - the same colours as the marks on the players' calendar */
.adm-door-type {
  display: inline-flex; align-items: center; gap: 3px; max-width: 100%;
  margin: 2px 0 1px; padding: 1px 6px; border-radius: 999px;
  font-size: 0.68rem; font-weight: 700; line-height: 1.4; white-space: nowrap;
  background: #fdf6e6; color: #6a1a1d;
}
.adm-door-type :deep(svg) { width: 11px; height: 11px; flex-shrink: 0; }
.adm-door-type-name { overflow: hidden; text-overflow: ellipsis; }
.adm-door-type.is-double { background: #ffe08a; color: #6b4a00; }
.adm-door-type.is-risk_reward { background: #ffc7b5; color: #8a2a12; }
.adm-door-type.is-wildcard { background: #fff1a8; color: #7a5b00; }
.adm-door-type.is-opposite { background: #d9ccff; color: #3f2a8a; }
.adm-door-type.is-one_of_four { background: #bfeee0; color: #0f5a45; }
.adm-legend--types { margin-top: -10px; gap: 6px; }
.adm-door.is-ready { background: rgb(var(--teal-rgb) / 0.1); }
.adm-door.is-review { border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.12); }
.adm-door-badge { position: absolute; top: -6px; right: -6px; min-width: 18px; height: 18px; padding: 0 5px; border-radius: 999px; display: grid; place-items: center; background: var(--coral); color: #fff; font-size: 0.68rem; font-weight: 800; }
.adm-dot--badge { width: auto; min-width: 14px; height: 14px; padding: 0 3px; border: none; border-radius: 999px; background: var(--coral); color: #fff; font-size: 0.6rem; font-weight: 800; text-align: center; line-height: 14px; }
.adm-door.is-selected { outline: 3px solid var(--text); outline-offset: 1px; }
.adm-legend { font-size: 0.8rem; color: var(--text-dim); margin: 8px 0 18px; display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.adm-dot { display: inline-block; width: 12px; height: 12px; border-radius: var(--radius-sm); border: 1px solid var(--rule); margin-left: 8px; }
.adm-dot.is-ready { background: rgb(var(--teal-rgb) / 0.3); }
.adm-dot.is-review { border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.3); }
.adm-editor, .adm-review { margin-top: 14px; }
.adm-editor input:disabled, .adm-editor select:disabled { opacity: 0.6; cursor: not-allowed; }
.adm-wild input { width: 18px; height: 18px; }
.adm-h { margin: 0 0 14px; font-size: 1.3rem; }
.adm-h small { font-size: 0.8rem; color: var(--text-dim); font-family: var(--font-body); font-weight: 400; }
.adm-answer { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.adm-answer > input[type="text"] { flex: 1; }
.adm-wild { display: flex; gap: 6px; align-items: center; margin: 0; white-space: nowrap; text-transform: none; letter-spacing: normal; font-weight: 400; color: var(--text-dim); }
.adm-wild.is-on { color: var(--text); font-weight: 600; }
.adm-saved { margin-left: 12px; color: var(--teal-ink, var(--teal)); font-weight: 600; }
.adm-gm { margin: 0 0 12px; }
.adm-table { display: grid; gap: 0; }
.adm-row { display: flex; gap: 10px; align-items: center; justify-content: space-between; padding: 8px 0; border-top: 1px solid var(--line); flex-wrap: wrap; }
.adm-row:first-child { border-top: none; }
.adm-row.is-miss .adm-row-text strong { color: var(--coral-ink, var(--coral)); }
.adm-row-text { flex: 1; min-width: 160px; overflow-wrap: anywhere; }
.adm-count { margin-left: 8px; font-size: 0.8rem; color: var(--text-dim); }
.adm-row select { max-width: 300px; flex: 1 1 220px; }
.adm-group-toggle { display: flex; align-items: center; gap: 8px; margin: 0 0 8px; font-size: 0.85rem; color: var(--text-dim); text-transform: none; letter-spacing: normal; font-weight: 500; }
.adm-group-toggle input { width: 16px; height: 16px; }
.adm-group { margin: 8px 0; padding: 4px 12px 6px; border: 1px solid var(--rule); border-radius: var(--radius-md); background: rgb(var(--fg-rgb) / 0.03); }
.adm-group-head { display: flex; gap: 10px; align-items: center; justify-content: space-between; flex-wrap: wrap; padding: 8px 0; }
.adm-group-head select { max-width: 300px; flex: 1 1 220px; font-weight: 600; }
.adm-row .adm-move { margin-left: 8px; font-size: 0.78rem; font-weight: 500; color: var(--text-dim); text-decoration: underline; text-underline-offset: 2px; }
.adm-row .adm-move:hover { color: var(--primary); }
.adm-row select.adm-move-select { display: block; margin-top: 6px; max-width: 340px; font-size: 0.88rem; }
.adm-row.is-member { padding-left: 14px; border-top: 1px dashed var(--line); }
.adm-row.is-member .adm-row-text strong { font-weight: 500; }
.adm-suggest-row { flex-basis: 100%; }
.adm-suggest { padding: 4px 12px; border: 1px solid rgb(var(--teal-rgb) / 0.5); border-radius: 999px; background: rgb(var(--teal-rgb) / 0.1); color: var(--teal); font-weight: 600; font-size: 0.82rem; cursor: pointer; }
.adm-suggest--inline { flex-basis: auto; margin-left: 8px; padding: 2px 10px; font-size: 0.76rem; }
.adm-tabs { display: flex; gap: 6px; margin: 4px 0 12px; }
.adm-tab { padding: 7px 14px; border: 1px solid var(--rule); border-radius: 999px; background: transparent; color: var(--text-dim); font-weight: 600; cursor: pointer; }
.adm-tab span { margin-left: 4px; font-size: 0.8rem; opacity: 0.75; }
.adm-tab.is-on { border-color: var(--primary); background: rgb(var(--primary-rgb) / 0.14); color: var(--primary); }
.adm-filter { max-width: 280px; margin-bottom: 10px; }
.adm-players { display: grid; }
.adm-player { display: grid; grid-template-columns: minmax(130px, 200px) 1fr auto; gap: 6px 14px; align-items: center; padding: 10px 0; border-top: 1px solid var(--line); }
.adm-player:first-child { border-top: none; }
.adm-player-who { min-width: 0; overflow-wrap: anywhere; }
.adm-player-who small { display: block; color: var(--text-dim); font-size: 0.78rem; }
.adm-flag { margin-left: 6px; padding: 1px 7px; border-radius: 999px; font-size: 0.7rem; font-weight: 700; background: rgb(var(--gold-rgb) / 0.18); color: var(--gold); }
.adm-flag--risk { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }
.adm-player-answers { display: flex; flex-wrap: wrap; gap: 5px; }
.adm-chip { padding: 3px 10px; border-radius: 999px; font-size: 0.85rem; background: rgb(var(--fg-rgb) / 0.06); color: var(--text-dim); }
.adm-chip.is-hit { background: rgb(var(--teal-rgb) / 0.16); color: var(--teal); font-weight: 600; }
.adm-chip.is-hit.is-opposite { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }
.adm-chip.is-unfit { background: transparent; color: var(--coral); box-shadow: inset 0 0 0 1px rgb(var(--coral-rgb) / 0.6); text-decoration: line-through; text-decoration-color: rgb(var(--coral-rgb) / 0.7); }
.adm-chip-x { margin-right: 4px; font-size: 0.72rem; text-decoration: none; display: inline-block; }
.adm-player-why { flex-basis: 100%; font-size: 0.78rem; color: var(--coral); }
.adm-player-points { font-weight: 800; font-variant-numeric: tabular-nums; white-space: nowrap; }
.adm-player-points.is-neg { color: var(--coral); }
.adm-status { display: grid; grid-template-columns: 1fr auto; gap: 8px 14px; align-items: center; margin-top: 18px; padding: 14px; border-radius: var(--radius-md); border: 1px solid var(--rule); background: rgb(var(--fg-rgb) / 0.04); }
.adm-status.is-approved { border-color: rgb(var(--teal-rgb) / 0.5); background: rgb(var(--teal-rgb) / 0.07); }
.adm-status.is-closed { border-color: rgb(var(--gold-rgb) / 0.5); background: rgb(var(--gold-rgb) / 0.08); }
.adm-steps { grid-column: 1 / -1; display: flex; gap: 6px; flex-wrap: wrap; margin: 0; padding: 0; list-style: none; }
.adm-steps li { padding: 2px 10px; border-radius: 999px; border: 1px solid var(--rule); font-size: 0.75rem; color: var(--text-dim); }
.adm-steps li.is-on { border-color: var(--text); color: var(--text); font-weight: 700; }
.adm-status-text { margin: 0; font-size: 0.9rem; }
.adm-status-warn { display: block; margin-top: 4px; color: var(--coral-ink, var(--coral)); }
.adm-flag--complaint { background: rgb(var(--coral-rgb) / 0.16); color: var(--coral); }
.adm-complaints { margin: 4px 0 18px; padding: 14px; border: 1px solid rgb(var(--coral-rgb) / 0.45); border-radius: var(--radius-md); background: rgb(var(--coral-rgb) / 0.05); }
.adm-h3 { margin: 0 0 10px; font-size: 1.05rem; }
.adm-h3 small { font-size: 0.8rem; color: var(--text-dim); font-weight: 400; margin-left: 6px; }
.adm-complaint { padding: 10px 0; border-top: 1px solid var(--line); display: grid; gap: 6px; }
.adm-complaint:first-of-type { border-top: none; padding-top: 0; }
.adm-complaint-head { display: flex; gap: 8px; align-items: baseline; flex-wrap: wrap; }
.adm-complaint-head small { color: var(--text-dim); font-size: 0.78rem; }
.adm-complaint-claim { margin: 0; overflow-wrap: anywhere; }
.adm-complaint-comment { margin: 0; color: var(--text-dim); font-style: italic; overflow-wrap: anywhere; }
.adm-complaint-actions { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
.adm-complaint-actions input { flex: 1 1 220px; min-width: 0; }
.adm-accept-as { max-width: 240px; }
.adm-handled { margin-top: 12px; font-size: 0.9rem; }
.adm-handled summary { cursor: pointer; color: var(--text-dim); font-weight: 600; }
.adm-handled-row { display: flex; gap: 10px; align-items: baseline; padding: 6px 0; border-top: 1px solid var(--line); }
.adm-handled-row:first-of-type { border-top: none; }
.adm-handled-text { flex: 1; min-width: 0; overflow-wrap: anywhere; }
.adm-handled-text small { color: var(--text-dim); }
.adm-cstatus { flex-shrink: 0; padding: 1px 8px; border-radius: 999px; font-size: 0.7rem; font-weight: 700; }
.adm-cstatus.is-accepted { background: rgb(var(--teal-rgb) / 0.16); color: var(--teal); }
.adm-cstatus.is-rejected { background: rgb(var(--coral-rgb) / 0.14); color: var(--coral); }
.adm-link { border: none; background: none; padding: 0; color: var(--primary); font-weight: 600; font-size: 0.82rem; cursor: pointer; white-space: nowrap; }
@media (max-width: 560px) {
  .adm-grid { grid-template-columns: repeat(6, 1fr); }
  .adm-grid .adm-door-type-name { display: none; } /* too narrow for the name: the icon (and the tooltip) will do */
  .adm-grid .adm-door-type { padding: 2px 5px; }
  .adm-player { grid-template-columns: 1fr auto; }
  .adm-player-answers { grid-column: 1 / -1; grid-row: 2; }
  .adm-status { grid-template-columns: 1fr; }
}
</style>
