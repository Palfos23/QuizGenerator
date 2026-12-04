<template>
  <div class="dq-page adv-page">
    <router-link to="/julekalender" class="adv-back">← {{ $t('Julekalenderen') }}</router-link>

    <div v-if="error" class="banner error">{{ error }}</div>
    <LoadingSkeleton v-if="loading" />

    <template v-else-if="detail">
      <header class="dq-hero adv-hero">
        <span class="dq-eyebrow">{{ $t('Luke {0}', [detail.day]) }} · {{ dateLabel }}</span>
        <h1 class="dq-title adv-category">{{ detail.category }}</h1>
        <div class="adv-pills">
          <span class="dq-pill"><AppIcon :name="info.icon" /> {{ info.name }}</span>
          <span v-if="detail.finale" class="dq-pill dq-pill--gold"><AppIcon name="tree" /> {{ $t('Finale - tredoble poeng') }}</span>
        </div>
        <p v-if="!notice" class="adv-rule">{{ info.rules }}</p>
      </header>

      <!-- Special doors: what is different, in a box of its own - the upside-down door with a warning -->
      <section v-if="notice" class="adv-notice" :class="'is-' + notice.tone">
        <span class="adv-notice-icon" aria-hidden="true"><AppIcon :name="info.icon" /></span>
        <div>
          <h2 class="adv-notice-title">{{ notice.title }}</h2>
          <p v-for="(line, i) in notice.lines" :key="i">{{ line }}</p>
          <p v-if="notice.warning" class="adv-notice-warn"><span aria-hidden="true">⚠</span> {{ notice.warning }}</p>
        </div>
      </section>
      <section v-if="detail.finale" class="adv-notice is-finale">
        <span class="adv-notice-icon" aria-hidden="true"><AppIcon name="tree" /></span>
        <div>
          <h2 class="adv-notice-title">{{ $t('Finale: alle poeng tredobles') }}</h2>
          <p>{{ $t('Det er fortsatt mulig å ta igjen mye. Jokeren kan ikke brukes på finalen.') }}</p>
        </div>
      </section>

      <!-- ============================================================ open, already sent in: final -->
      <section v-if="detail.status === 'OPEN' && detail.entry && !editing" class="dq-card adv-form">
        <h2 class="adv-sent-title">✓ {{ $t('Svarene dine er sendt inn') }}</h2>
        <ol class="adv-sent-list">
          <li v-for="(a, i) in detail.entry.answers" :key="i">{{ a }}</li>
        </ol>
        <p v-if="detail.entry.risky" class="adv-hint" style="margin:0 0 6px;"><AppIcon name="dice" /> {{ $t('Du satset') }}</p>
        <p v-if="detail.entry.jokerUsed" class="adv-hint" style="margin:0 0 6px;"><AppIcon name="cards" /> {{ $t('Du brukte en joker på denne luka') }}</p>
        <p v-if="!detail.canEdit" class="adv-hint" style="margin:10px 0 0;">{{ $t('Svarene kan ikke endres. Luka stenger ved midnatt - i morgen får du se spillmesterens svar og poengene dine.') }}</p>

        <!-- Regret: ask the game master for one more go -->
        <div class="adv-change">
          <template v-if="cr">
            <div v-if="cr.status === 'OPEN'" class="adv-change-status">
              <strong>{{ $t('Søknaden er sendt') }}</strong>
              <p>{{ $t('Spillmesteren ser på den. Svarer spillmesteren ikke før midnatt, står svarene over.') }}</p>
            </div>
            <div v-else-if="cr.status === 'ACCEPTED' && !cr.used" class="adv-change-status is-ok">
              <strong>{{ $t('Spillmesteren sa ja!') }}</strong>
              <p>{{ $t('Du kan endre svarene én gang før midnatt. Når du sender inn igjen, er det endelig.') }}</p>
              <p v-if="cr.adminNote" class="adv-change-note">«{{ cr.adminNote }}»</p>
              <button class="btn btn-primary" @click="startEditing">{{ $t('Endre svarene') }}</button>
            </div>
            <div v-else-if="cr.status === 'ACCEPTED'" class="adv-change-status">
              <strong>{{ $t('Du har brukt sjansen din') }}</strong>
              <p>{{ $t('Svarene over er de nye - nå er de endelige.') }}</p>
            </div>
            <div v-else class="adv-change-status is-no">
              <strong>{{ $t('Spillmesteren sa nei') }}</strong>
              <p v-if="cr.adminNote" class="adv-change-note">«{{ cr.adminNote }}»</p>
              <p>{{ $t('Svarene står som de er.') }}</p>
            </div>
          </template>
          <button v-else-if="!changeOpen" type="button" class="adv-change-link" @click="changeOpen = true">{{ $t('Angrer du? Søk om å endre svarene') }}</button>
          <form v-else class="adv-change-form" @submit.prevent="sendChange">
            <h3 class="adv-change-title">{{ $t('Søk om å endre svarene') }}</h3>
            <p class="adv-hint">{{ $t('Svarene er endelige når de er sendt inn - det sto i reglene. Spillmesteren kan gi deg én ny sjanse mens luka er åpen, men bare med en god grunn. Du kan søke én gang per luke.') }}</p>
            <label for="adv-change-reason" class="adv-change-label">{{ $t('Hvorfor vil du endre svarene?') }}</label>
            <textarea id="adv-change-reason" v-model="changeReason" class="adv-input" rows="3" maxlength="500" :placeholder="$t('For eksempel: Jeg trykket send før jeg var ferdig med det siste svaret.')"></textarea>
            <label for="adv-change-phrase" class="adv-change-label">{{ $t('Skriv denne setningen nøyaktig for å sende søknaden:') }}</label>
            <p class="adv-phrase" aria-hidden="true">{{ CHANGE_PHRASE }}</p>
            <input id="adv-change-phrase" v-model="changePhrase" class="adv-input" type="text" autocomplete="off" autocapitalize="off" spellcheck="false" :aria-label="$t('Skriv: {0}', [CHANGE_PHRASE])" @paste.prevent="pasteNote = true" />
            <p v-if="pasteNote && !phraseOk" class="adv-change-paste">{{ $t('Nei nei - den må du skrive selv.') }}</p>
            <p class="adv-change-check" :class="{ 'is-ok': phraseOk }">{{ phraseOk ? '✓ ' + $t('Riktig skrevet') : $t('Setningen må være helt lik - store og små bokstaver og komma også.') }}</p>
            <div class="adv-submit">
              <button class="btn btn-primary" type="submit" :disabled="!changeReady || sendingChange" :aria-busy="sendingChange">{{ sendingChange ? $t('Sender…') : $t('Send søknaden') }}</button>
              <button class="btn btn-secondary" type="button" :disabled="sendingChange" @click="changeOpen = false">{{ $t('Avbryt') }}</button>
            </div>
          </form>
        </div>
      </section>

      <!-- ============================================================ open: look them over, then send -->
      <section v-else-if="detail.status === 'OPEN' && reviewing" class="dq-card adv-form">
        <h2 class="adv-sent-title">{{ $t('Se over svarene dine') }}</h2>
        <ol class="adv-sent-list">
          <li v-for="(a, i) in cleanAnswers" :key="i">{{ a }}</li>
        </ol>
        <p v-if="detail.type === 'RISK_REWARD'" class="adv-hint" style="margin:0 0 6px;"><template v-if="risky"><AppIcon name="dice" /> {{ $t('Du satser') }}</template><template v-else>{{ $t('Du spiller trygt') }}</template></p>
        <p v-if="detail.jokerAllowed" class="adv-hint" style="margin:0 0 6px;"><template v-if="useJoker"><AppIcon name="cards" /> {{ $t('Du bruker en joker på denne luka') }}</template><template v-else>{{ $t('Du bruker ikke joker') }}</template></p>
        <p class="adv-final">{{ $t('Når du sender inn, kan ingenting endres - verken svarene, jokeren eller valget om å satse.') }}</p>
        <div v-if="detail.type === 'OPPOSITE'" class="adv-understood">
          <p class="adv-notice-warn"><span aria-hidden="true">⚠</span> {{ $t('Sjekk at alle 4 er gyldige svar i kategorien «{0}». Ett ugyldig svar gir 0 poeng for hele luka.', [detail.category]) }}</p>
          <label class="adv-understood-label">
            <input v-model="understood" type="checkbox" />
            <span>{{ $t('Jeg har forstått: alle svarene mine er ekte svar som passer kategorien.') }}</span>
          </label>
        </div>
        <div class="adv-submit">
          <button class="btn btn-primary" :disabled="saving || (detail.type === 'OPPOSITE' && !understood)" :aria-busy="saving" @click="save">{{ saving ? $t('Sender…') : $t('Send inn for godt') }}</button>
          <button class="btn btn-secondary" :disabled="saving" @click="reviewing = false">{{ $t('Tilbake og endre') }}</button>
        </div>
      </section>

      <!-- ============================================================ open: the form -->
      <section v-else-if="detail.status === 'OPEN'" class="dq-card adv-form">
        <p v-if="detail.type === 'ONE_OF_FOUR'" class="adv-hint">{{ $t('Spillmesteren har bare ett svar - skriv 4 forskjellige svar, så øker du sjansen.') }}</p>
        <p v-else-if="detail.type === 'OPPOSITE'" class="adv-hint">{{ $t('Skriv 4 forskjellige svar som passer kategorien, men som du tror spillmesteren IKKE har valgt. Svar som ikke passer kategorien, gir 0 poeng.') }}</p>
        <p v-else class="adv-hint">{{ $t('Skriv 4 forskjellige svar du tror spillmesteren også har valgt.') }}</p>

        <div v-for="(_, i) in answers" :key="i" class="adv-answer">
          <label :for="'ans' + i">{{ i + 1 }}</label>
          <input :id="'ans' + i" class="adv-input adv-input--lg" type="text" v-model="answers[i]" maxlength="100" autocomplete="off" :placeholder="$t('Svar {0}', [i + 1])" />
        </div>

        <!-- Risk or reward: pick before sending -->
        <fieldset v-if="detail.type === 'RISK_REWARD'" class="adv-choice">
          <legend>{{ $t('Hva gjør du?') }}</legend>
          <label class="adv-option" :class="{ 'is-on': !risky }">
            <input type="radio" :value="false" v-model="risky" />
            <span><strong>{{ $t('Spill trygt') }}</strong><br />{{ $t('Vanlige poeng: 1 per treff.') }}</span>
          </label>
          <label class="adv-option" :class="{ 'is-on': risky }">
            <input type="radio" :value="true" v-model="risky" />
            <span><strong>{{ $t('Sats!') }}</strong><br />{{ $t('2 poeng per treff - men -1 poeng hvis du ikke treffer noen.') }}</span>
          </label>
        </fieldset>

        <!-- The joker, explained where it is used -->
        <div v-if="detail.jokerAllowed" class="adv-joker" :class="{ 'is-on': useJoker }">
          <label class="adv-joker-label">
            <input type="checkbox" v-model="useJoker" :disabled="!useJoker && detail.jokersLeft === 0" />
            <span>
              <strong><AppIcon name="cards" /> {{ $t('Bruk en joker på denne luka') }}</strong><br />
              <template v-if="detail.jokersLeft > 0 || useJoker">{{ $t('Poengene dine på luka dobles. Du har {0} av 3 jokere igjen. Når du har sendt inn, kan den ikke tas tilbake.', [detail.jokersLeft]) }}<br /><small class="adv-joker-note">{{ $t('Jokeren kan ikke brukes på julaften - så ikke spar dem til finalen.') }}</small></template>
              <template v-else>{{ $t('Du har brukt alle 3 jokerne dine.') }}</template>
            </span>
          </label>
        </div>
        <p v-else-if="detail.finale" class="adv-hint"><AppIcon name="cards" /> {{ $t('Jokeren kan ikke brukes på finalen.') }}</p>

        <div class="adv-submit">
          <button class="btn btn-primary" @click="lookOver">{{ $t('Se over svarene') }}</button>
          <button v-if="editing" class="btn btn-secondary" @click="stopEditing">{{ $t('Avbryt - behold de gamle') }}</button>
        </div>
        <p class="adv-hint" style="margin-bottom:0;">{{ $t('Du får se over svarene før de sendes. Når de er sendt inn, kan de ikke endres. Dagen etter får du se spillmesterens svar og poengene dine.') }}</p>
      </section>

      <!-- ============================================================ closed: the result -->
      <template v-else-if="detail.status === 'CLOSED'">
        <section v-if="detail.provisional" class="adv-prelim">{{ $t('Foreløpig resultat - spillmesteren gjennomgår fortsatt svarene, så poengene kan endre seg.') }}</section>

        <section v-if="detail.result" class="dq-card adv-result">
          <div class="adv-points" :class="{ 'is-neg': detail.result.points < 0 }">{{ detail.result.points > 0 ? '+' : detail.result.points < 0 ? '−' : '' }}{{ Math.abs(detail.result.points) }}</div>
          <div class="adv-points-l">{{ $t('poeng¦poeng', [Math.abs(detail.result.points)]) }}</div>
          <ul class="adv-breakdown">
            <li>{{ $t('{0} av 4 treff', [detail.result.matches]) }}<template v-if="detail.type === 'ONE_OF_FOUR'"> ({{ detail.result.matches ? $t('du traff gullsvaret!') : $t('ingen treff på gullsvaret') }})</template></li>
            <li v-if="unfitAnswers.length" class="adv-breakdown-bad">{{ unfitAnswers.length === 1
              ? $t('«{0}» passer ikke i kategorien «{1}» - derfor ingen poeng.', [unfitAnswers[0], detail.category])
              : $t('{0} passer ikke i kategorien «{1}» - derfor ingen poeng.', [unfitAnswers.map(a => '«' + a + '»').join(', '), detail.category]) }}</li>
            <li v-if="detail.result.wildcardHit"><AppIcon name="star" /> {{ $t('Du traff wildcard: +3 poeng') }}</li>
            <li v-if="detail.entry?.risky"><AppIcon name="dice" /> {{ $t('Du satset') }}</li>
            <li v-if="detail.result.jokerBonus > 0"><AppIcon name="cards" /> {{ $t('Jokeren ga deg +{0} poeng', [detail.result.jokerBonus]) }}</li>
            <li v-if="detail.finale"><AppIcon name="tree" /> {{ $t('Finalen: alle poeng tredoblet') }}</li>
          </ul>
          <button class="btn btn-secondary btn-sm" @click="share">{{ $t('Del resultatet') }}</button>
          <span v-if="shareNote" class="adv-saved" style="margin-left:10px;">{{ shareNote }}</span>
        </section>
        <section v-else class="dq-card dq-empty">
          <strong>{{ $t('Du var ikke med denne dagen') }}</strong>
          {{ $t('Men du kan se hva spillmesteren svarte og hva de andre skrev.') }}
        </section>

        <!-- what you wrote -->
        <template v-if="detail.entry">
          <h2 class="dq-section-title">{{ $t('Svarene dine') }}</h2>
          <div class="dq-card adv-list">
            <div v-for="(a, i) in detail.entry.answers" :key="i" class="adv-line">
              <span class="adv-mark" :class="mark(i).cls">{{ mark(i).sym }}</span>
              <span class="adv-line-main">{{ a }}<small v-if="matchOf(i) >= 0 && differs(a, detail.hidden[matchOf(i)].text)">= {{ detail.hidden[matchOf(i)].text }}</small><small v-if="mark(i).note">{{ mark(i).note }}</small></span>
              <span v-if="detail.complaint && detail.complaint.answerIndex === i" class="adv-cstatus" :class="'is-' + detail.complaint.status.toLowerCase()">{{ complaintLabel }}</span>
              <button v-else-if="detail.canComplain && complainable(i) && complainAt !== i" type="button" class="adv-complain-btn" @click="startComplaint(i)">{{ $t('Burde telle?') }}</button>
            </div>

            <!-- "Burde dette telle?": one complaint per door, about an answer that didn't count -->
            <div v-if="complainAt !== null" class="adv-complain">
              <p class="adv-complain-q">
                <template v-if="detail.type === 'OPPOSITE'">{{ $t('Mener du at «{0}» passer i kategorien?', [detail.entry.answers[complainAt]]) }}</template>
                <template v-else>{{ $t('Hva burde «{0}» telle som?', [detail.entry.answers[complainAt]]) }}</template>
              </p>
              <div v-if="detail.type !== 'OPPOSITE'" class="adv-complain-pills" role="radiogroup">
                <button
                  v-for="(h, hi) in detail.hidden"
                  :key="hi"
                  type="button"
                  role="radio"
                  class="adv-pill"
                  :class="{ 'is-on': suggest === hi }"
                  :aria-checked="suggest === hi"
                  @click="suggest = hi"
                >= {{ h.text }}</button>
                <button type="button" role="radio" class="adv-pill" :class="{ 'is-on': suggest === null }" :aria-checked="suggest === null" @click="suggest = null">{{ $t('Annet') }}</button>
              </div>
              <textarea
                v-model="complaintComment"
                class="adv-input"
                rows="2"
                maxlength="300"
                :placeholder="suggest === null && detail.type !== 'OPPOSITE' ? $t('Forklar kort hvorfor svaret burde telle') : $t('Kommentar (valgfritt)')"
              ></textarea>
              <div class="adv-complain-actions">
                <button class="btn btn-primary btn-sm" :disabled="complaining || !complaintReady" @click="sendComplaint">{{ complaining ? $t('Sender…') : $t('Send klage') }}</button>
                <button class="btn btn-secondary btn-sm" :disabled="complaining" @click="complainAt = null">{{ $t('Avbryt') }}</button>
              </div>
              <p class="adv-hint" style="margin:8px 0 0;">{{ $t('Du kan klage på ett svar per luke. Godtar spillmesteren det, teller svaret for alle som skrev det samme.') }}</p>
            </div>

            <p v-if="detail.complaint" class="adv-complain-note" :class="'is-' + detail.complaint.status.toLowerCase()">
              {{ complaintText }}
              <template v-if="detail.complaint.adminNote"><br /><em>«{{ detail.complaint.adminNote }}»</em></template>
            </p>
          </div>
        </template>

        <!-- the game master's answers -->
        <h2 class="dq-section-title">{{ $t('Spillmesterens svar') }}</h2>
        <div class="dq-card adv-list">
          <div v-for="(h, i) in detail.hidden" :key="i" class="adv-line">
            <span class="adv-mark"><AppIcon v-if="h.wildcard" name="star" /><AppIcon v-else-if="detail.type === 'ONE_OF_FOUR'" name="target" /><template v-else>•</template></span>
            <span class="adv-line-main">{{ h.text }}<small v-if="h.wildcard"> {{ $t('(wildcard)') }}</small></span>
            <span class="adv-line-side">{{ $t('{0} % traff', [h.matchedPercent]) }}</span>
          </div>
          <p class="adv-hint" style="margin:8px 0 0;">
            <template v-if="detail.gamemasterPoints > 0"><AppIcon name="crown" /> {{ $t('Spillmesteren fikk {0} poeng på denne luka.', [detail.gamemasterPoints]) }}</template>
            <template v-else><AppIcon name="crown" /> {{ $t('Spillmesteren fikk ingen poeng på denne luka.') }}</template>
          </p>
        </div>

        <!-- what everybody wrote -->
        <template v-if="detail.crowd && detail.crowd.length">
          <h2 class="dq-section-title">{{ $t('Hva skrev folk?') }} <small>{{ $t('{0} spillere', [detail.entrants]) }}</small></h2>
          <div class="dq-card adv-list">
            <div v-for="c in detail.crowd" :key="c.text" class="adv-crowd">
              <div class="adv-crowd-top">
                <span class="adv-line-main">{{ c.text }}<small v-if="c.matchedIndex !== null" class="adv-crowd-ok"> ✓ {{ $t('teller') }}</small></span>
                <span class="adv-line-side">{{ c.percent }} %</span>
              </div>
              <!-- the different ways players wrote an answer that counted - all of them were accepted -->
              <div v-if="c.spellings && c.spellings.length" class="adv-spellings" :aria-label="$t('Skrevet som')">
                <span v-for="sp in c.spellings" :key="sp.text" class="adv-spelling">{{ sp.text }} <small>×{{ sp.count }}</small></span>
              </div>
              <div class="adv-bar"><span :class="{ 'is-hit': c.matchedIndex !== null }" :style="{ width: c.percent + '%' }"></span></div>
            </div>
          </div>
        </template>
      </template>
    </template>
  </div>
</template>

<script setup>
import LoadingSkeleton from '../components/LoadingSkeleton.vue'
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { t as _t, locale } from '../i18n'
import api from '../services/api'
import { typeInfo, shareText, shareOrCopy, CHANGE_PHRASE } from '../services/advent'
import AppIcon from '../components/AppIcon.vue'

const route = useRoute()
const day = computed(() => Number(route.params.n))
const detail = ref(null)
const year = ref(new Date().getFullYear())
const loading = ref(true)
const error = ref('')
const saving = ref(false)
const reviewing = ref(false)
const shareNote = ref('')
const answers = ref(['', '', '', ''])
const risky = ref(false)
const useJoker = ref(false)

const info = computed(() => typeInfo(detail.value?.type))
const understood = ref(false)

// The box under the category on every door that isn't an ordinary one.
const notice = computed(() => {
  const d = detail.value
  if (!d) return null
  switch (d.type) {
    case 'OPPOSITE': return {
      tone: 'danger',
      title: _t('Svar riktig, men ikke som spillmesteren'),
      lines: [
        _t('Skriv 4 svar som passer kategorien «{0}», men som du tror spillmesteren IKKE har valgt.', [d.category]),
        _t('Alle 4 passer og ingen treffer: 5 poeng. Treffer du ett av spillmesterens svar: 0 poeng.')
      ],
      warning: _t('Svarene må være gyldige. Tull, oppdiktede svar eller svar utenfor kategorien gir 0 poeng for hele luka - selv om bare ett av dem er feil.')
    }
    case 'ONE_OF_FOUR': return {
      tone: 'gold',
      title: _t('Spillmesteren har bare ett svar'),
      lines: [_t('Bruk de 4 svarene dine til å spre deg. Treffer ett av dem gullsvaret, får du 5 poeng. Ellers 0.')]
    }
    case 'WILDCARD': return {
      tone: 'violet',
      title: _t('Ett av svarene er et wildcard'),
      lines: [_t('Vanlige poeng, 1 per treff. Ett av spillmesterens 4 svar gir 3 ekstra poeng - men du får ikke vite hvilket før luka stenger.')]
    }
    case 'RISK_REWARD': return {
      tone: 'coral',
      title: _t('Trygt eller sats?'),
      lines: [_t('Velg før du sender inn. Trygt: 1 poeng per treff. Sats: 2 poeng per treff, men -1 hvis du ikke treffer noen. Valget kan ikke endres etterpå.')]
    }
    case 'DOUBLE': return {
      tone: 'teal',
      title: _t('Dobbel poeng'),
      lines: [_t('Alle poengene dine på denne luka dobles. 3 treff gir 6 poeng.')]
    }
    default: return null
  }
})
const dateLabel = computed(() => {
  if (!detail.value) return ''
  const [y, m, d] = detail.value.date.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString(locale, { day: 'numeric', month: 'long' })
})

function differs(a, b) {
  return a.trim().toLowerCase() !== b.trim().toLowerCase()
}

// How one of your answers did. On the upside-down door a hit is the bad outcome, and an answer that doesn't fit the
// category counts against you too.
function mark(i) {
  const hit = matchOf(i) >= 0
  if (detail.value?.type === 'OPPOSITE') {
    if (hit) return { sym: '✕', cls: 'is-bad', note: _t('traff spillmesteren') }
    if (detail.value.result?.answerFits?.[i] === false) return { sym: '✕', cls: 'is-bad', note: _t('passer ikke i kategorien') }
    return { sym: '✓', cls: 'is-ok', note: '' }
  }
  return { sym: hit ? '✓' : '✕', cls: hit ? 'is-ok' : 'is-bad', note: '' }
}

// Upside-down doors: the answers that cost the door because they don't fit the category (named in the summary).
const unfitAnswers = computed(() => {
  const d = detail.value
  if (d?.type !== 'OPPOSITE' || !d.entry || !d.result?.answerFits) return []
  return d.entry.answers.filter((_, i) => matchOf(i) < 0 && d.result.answerFits[i] === false)
})

function matchOf(i) {
  return detail.value?.result?.answerMatches?.[i] ?? -1
}

// ---- asking to change answers already sent in (one request per door; a yes allows one new send-in)
const editing = ref(false)
const changeOpen = ref(false)
const changeReason = ref('')
const changePhrase = ref('')
const pasteNote = ref(false)
const sendingChange = ref(false)
const cr = computed(() => detail.value?.changeRequest || null)
// the server forgives spaces at the ends and doubled spaces, nothing else
const phraseOk = computed(() => changePhrase.value.replace(/\s+/g, ' ').trim() === CHANGE_PHRASE)
const changeReady = computed(() => phraseOk.value && changeReason.value.trim().length > 0)
async function sendChange() {
  if (!changeReady.value) return
  sendingChange.value = true
  error.value = ''
  try {
    apply(await api.requestAdventChange(day.value, changeReason.value.trim(), changePhrase.value))
    changeOpen.value = false
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke sende søknaden.')
  } finally {
    sendingChange.value = false
  }
}
function startEditing() {
  editing.value = true
  understood.value = false
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
function stopEditing() {
  editing.value = false
  reviewing.value = false
  apply(detail.value) // back to what was sent in
}

// ---- complaints
const complainAt = ref(null)
const suggest = ref(null)
const complaintComment = ref('')
const complaining = ref(false)

// an answer that didn't count: no hit, or on the upside-down door judged not to fit the category
function complainable(i) {
  if (matchOf(i) >= 0) return false
  return detail.value?.type !== 'OPPOSITE' || detail.value.result?.answerFits?.[i] === false
}
function startComplaint(i) {
  complainAt.value = i
  suggest.value = detail.value.type === 'OPPOSITE' || detail.value.hidden.length !== 1 ? null : 0
  complaintComment.value = ''
}
const complaintReady = computed(() => detail.value?.type === 'OPPOSITE' || suggest.value !== null || complaintComment.value.trim().length > 0)
async function sendComplaint() {
  complaining.value = true
  error.value = ''
  try {
    apply(await api.complainAdvent(day.value, complainAt.value, suggest.value, complaintComment.value.trim()))
    complainAt.value = null
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke sende klagen.')
  } finally {
    complaining.value = false
  }
}
const complaintLabel = computed(() => ({
  OPEN: _t('Klage sendt'),
  ACCEPTED: _t('Godtatt'),
  REJECTED: _t('Avvist')
})[detail.value?.complaint?.status] || '')
const complaintText = computed(() => ({
  OPEN: _t('Du har klaget på «{0}». Spillmesteren ser på det før resultatet godkjennes.', [detail.value?.complaint?.text]),
  ACCEPTED: _t('Spillmesteren godtok klagen din på «{0}» - svaret teller nå, og poengene er oppdatert.', [detail.value?.complaint?.text]),
  REJECTED: _t('Spillmesteren avviste klagen din på «{0}».', [detail.value?.complaint?.text])
})[detail.value?.complaint?.status] || '')

function apply(d) {
  detail.value = d
  year.value = Number(d.date.split('-')[0])
  if (d.entry) {
    answers.value = [...d.entry.answers]
    risky.value = d.entry.risky
    useJoker.value = d.entry.jokerUsed
  }
}

// Reloads when the number in the address changes (the browser's back/forward between two doors reuses this page)
async function load() {
  loading.value = true
  error.value = ''
  detail.value = null
  answers.value = ['', '', '', '']
  risky.value = false
  useJoker.value = false
  reviewing.value = false
  understood.value = false
  complainAt.value = null
  editing.value = false
  changeOpen.value = false
  changeReason.value = ''
  changePhrase.value = ''
  pasteNote.value = false
  try {
    apply(await api.getAdventDay(day.value))
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke laste luka.')
  } finally {
    loading.value = false
  }
}
watch(day, load, { immediate: true })

// the answers as they will be sent: trimmed, and four different ones
const cleanAnswers = computed(() => answers.value.map(a => a.replace(/\s+/g, ' ').trim()))

function lookOver() {
  error.value = ''
  const filled = cleanAnswers.value
  if (filled.some(a => !a)) {
    error.value = _t('Du må skrive inn 4 svar.')
    return
  }
  if (new Set(filled.map(a => a.toLowerCase())).size !== filled.length) {
    error.value = _t('Du har skrevet det samme svaret to ganger - de 4 svarene må være ulike.')
    return
  }
  reviewing.value = true
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function save() {
  saving.value = true
  error.value = ''
  try {
    apply(await api.submitAdventEntry(day.value, { answers: cleanAnswers.value, risky: risky.value, useJoker: useJoker.value }))
    reviewing.value = false
    editing.value = false
  } catch (e) {
    error.value = e.response?.data?.message || _t('Kunne ikke sende inn svarene.')
    reviewing.value = false
  } finally {
    saving.value = false
  }
}

async function share() {
  const result = await shareOrCopy(shareText(detail.value, year.value))
  shareNote.value = result === 'copied' ? _t('Kopiert!') : ''
  if (result === 'copied') setTimeout(() => { shareNote.value = '' }, 2500)
}
</script>

<style scoped>
.adv-page { max-width: 640px; }
.adv-back { display: inline-block; margin-bottom: 10px; color: var(--text-dim); font-size: 0.9rem; text-decoration: none; }
.adv-category { overflow-wrap: anywhere; }
.adv-pills { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 8px; }
.adv-rule { margin: 12px 0 0; color: var(--text-dim); }
.adv-hint { color: var(--text-dim); font-size: 0.92rem; margin: 0 0 14px; }

.adv-answer { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.adv-answer label { width: 22px; font-size: 1rem; color: var(--text-dim); margin: 0; text-align: right; }
.adv-answer input { flex: 1; min-width: 0; }

.adv-choice { border: none; padding: 0; margin: 16px 0 0; display: grid; gap: 8px; }
.adv-choice legend { font-weight: 600; margin-bottom: 6px; padding: 0; }
.adv-option, .adv-joker-label { display: flex; gap: 10px; align-items: flex-start; border: 1px solid var(--rule); border-radius: var(--radius-sm); padding: 10px 12px; cursor: pointer; text-transform: none; letter-spacing: normal; font-weight: 400; color: var(--text); font-size: 0.95rem; margin: 0; }
.adv-option.is-on { background: rgb(var(--gold-rgb) / 0.1); border-color: var(--gold); }
.adv-joker { margin-top: 16px; }
.adv-joker-label { border-style: dashed; }
.adv-joker.is-on .adv-joker-label { border-style: solid; border-color: var(--gold); background: rgb(var(--gold-rgb) / 0.1); }
.adv-option input, .adv-joker-label input { margin-top: 3px; width: 18px; height: 18px; flex-shrink: 0; }

.adv-submit { display: flex; align-items: center; gap: 14px; margin: 18px 0 10px; flex-wrap: wrap; }
.adv-saved { color: var(--teal-ink, var(--teal)); font-weight: 600; font-size: 0.92rem; }
.adv-sent-title { margin: 0 0 10px; font-size: 1.3rem; }
.adv-sent-list { margin: 0 0 12px; padding-left: 24px; display: grid; gap: 6px; font-size: 1.05rem; }
.adv-final { margin: 14px 0 0; padding: 10px 12px; border: 2px solid var(--gold); border-radius: var(--radius-sm); background: rgb(var(--gold-rgb) / 0.08); font-weight: 600; font-size: 0.95rem; }

.adv-result { text-align: center; }
.adv-points { font-family: var(--font-display); font-weight: 700; font-size: 4rem; line-height: 1; color: var(--teal-ink, var(--teal)); }
.adv-points.is-neg { color: var(--coral-ink, var(--coral)); }
.adv-points-l { color: var(--text-dim); text-transform: uppercase; letter-spacing: 0.08em; font-size: 0.78rem; margin-bottom: 10px; }
.adv-breakdown-bad { color: var(--coral); font-weight: 600; }
.adv-breakdown { list-style: none; margin: 0 0 14px; padding: 0; display: grid; gap: 4px; font-size: 0.95rem; }

.adv-list { padding: 8px 14px; }
.adv-line { display: flex; align-items: baseline; gap: 10px; padding: 8px 0; border-top: 1px solid var(--line); }
.adv-line:first-child { border-top: none; }
.adv-line-main { flex: 1; min-width: 0; overflow-wrap: anywhere; }
.adv-line-main small { color: var(--text-dim); margin-left: 6px; }
.adv-prelim { margin-bottom: 14px; padding: 10px 14px; border: 2px solid var(--gold); border-radius: var(--radius-sm); background: rgb(var(--gold-rgb) / 0.08); font-size: 0.92rem; }
.adv-line-side { font-size: 0.82rem; color: var(--text-dim); white-space: nowrap; }
.adv-mark { width: 22px; text-align: center; font-weight: 700; }
.adv-mark.is-ok { color: var(--teal-ink, var(--teal)); }
.adv-mark.is-bad { color: var(--coral-ink, var(--coral)); }
.adv-crowd { padding: 7px 0; border-top: 1px solid var(--line); }
.adv-crowd:first-child { border-top: none; }
.adv-crowd-top { display: flex; gap: 10px; align-items: baseline; }
.adv-crowd-ok { color: var(--teal-ink, var(--teal)); font-weight: 600; }
.adv-spellings { display: flex; flex-wrap: wrap; gap: 4px; margin-top: 4px; }
.adv-spelling { padding: 1px 8px; border-radius: 999px; font-size: 0.78rem; background: rgb(var(--teal-rgb) / 0.16); color: var(--teal-ink, var(--teal)); }
.adv-spelling small { opacity: 0.8; }
.adv-bar { height: 6px; background: var(--line); border-radius: var(--radius-sm); margin-top: 5px; overflow: hidden; }
.adv-bar span { display: block; height: 100%; background: var(--text); opacity: 0.45; border-radius: var(--radius-sm); }
.adv-bar span.is-hit { background: var(--teal); opacity: 1; }

.adv-notice { display: grid; grid-template-columns: 32px 1fr; gap: 12px; align-items: start; margin: 0 0 16px; padding: 14px 16px; border: 1px solid var(--rule); border-radius: var(--radius-md); }
.adv-notice p { margin: 4px 0 0; font-size: 0.95rem; line-height: 1.5; }
.adv-notice-icon { display: grid; place-items: center; width: 32px; height: 32px; border-radius: 50%; }
.adv-notice-icon :deep(svg) { width: 18px; height: 18px; }
.adv-notice-title { margin: 0; font-size: 1.05rem; font-family: var(--font-display); }
.adv-notice-warn { margin: 10px 0 0 !important; padding: 8px 12px; border-radius: var(--radius-sm); background: rgb(var(--coral-rgb) / 0.16); color: var(--coral-ink, var(--coral)); font-weight: 700; }
.adv-notice.is-danger { border: 2px solid var(--coral); background: rgb(var(--coral-rgb) / 0.08); }
.adv-notice.is-danger .adv-notice-icon, .adv-notice.is-coral .adv-notice-icon { background: rgb(var(--coral-rgb) / 0.18); color: var(--coral); }
.adv-notice.is-coral { border-color: rgb(var(--coral-rgb) / 0.5); background: rgb(var(--coral-rgb) / 0.06); }
.adv-notice.is-gold, .adv-notice.is-finale { border-color: rgb(var(--gold-rgb) / 0.6); background: rgb(var(--gold-rgb) / 0.08); }
.adv-notice.is-finale { border-width: 2px; }
.adv-notice.is-gold .adv-notice-icon, .adv-notice.is-finale .adv-notice-icon { background: rgb(var(--gold-rgb) / 0.2); color: var(--gold); }
.adv-notice.is-violet { border-color: rgb(139 124 255 / 0.55); background: rgb(139 124 255 / 0.08); }
.adv-notice.is-violet .adv-notice-icon { background: rgb(139 124 255 / 0.2); color: #a99dff; }
.adv-notice.is-teal { border-color: rgb(var(--teal-rgb) / 0.5); background: rgb(var(--teal-rgb) / 0.07); }
.adv-notice.is-teal .adv-notice-icon { background: rgb(var(--teal-rgb) / 0.18); color: var(--teal); }
.adv-understood { margin-top: 12px; }
.adv-change { margin-top: 18px; padding-top: 14px; border-top: 1px solid var(--rule); }
.adv-change-link { border: none; background: none; padding: 0; color: var(--text-dim); font: inherit; font-size: 0.9rem; text-decoration: underline; text-underline-offset: 3px; cursor: pointer; }
.adv-change-link:hover { color: var(--text); }
.adv-change-title { margin: 0 0 6px; font-size: 1.1rem; }
.adv-change-label { display: block; margin: 12px 0 6px; font-weight: 600; font-size: 0.92rem; text-transform: none; letter-spacing: normal; color: var(--text); }
.adv-change-form textarea, .adv-change-form input { width: 100%; box-sizing: border-box; font: inherit; }
.adv-change-form textarea { resize: vertical; }
.adv-phrase { margin: 0 0 8px; padding: 10px 12px; border-left: 3px solid var(--gold); background: rgb(var(--gold-rgb) / 0.08); font-style: italic; user-select: none; -webkit-user-select: none; }
.adv-change-check { margin: 6px 0 0; font-size: 0.85rem; color: var(--text-dim); }
.adv-change-check.is-ok { color: var(--teal-ink, var(--teal)); font-weight: 600; }
.adv-change-paste { margin: 6px 0 0; font-size: 0.85rem; color: var(--coral-ink, var(--coral)); font-weight: 600; }
.adv-change-status { padding: 12px 14px; border-radius: var(--radius-sm); background: rgb(var(--fg-rgb) / 0.05); }
.adv-change-status p { margin: 4px 0 0; font-size: 0.92rem; }
.adv-change-status .btn { margin-top: 10px; }
.adv-change-status.is-ok { background: rgb(var(--teal-rgb) / 0.12); }
.adv-change-status.is-no { background: rgb(var(--coral-rgb) / 0.1); }
.adv-change-note { font-style: italic; }
.adv-understood-label { display: flex; gap: 10px; align-items: flex-start; margin: 10px 0 0; padding: 10px 12px; border: 1px solid var(--rule); border-radius: var(--radius-sm); cursor: pointer; text-transform: none; letter-spacing: normal; font-weight: 600; font-size: 0.95rem; color: var(--text); }
.adv-understood-label input { width: 18px; height: 18px; margin-top: 2px; flex-shrink: 0; }
.adv-joker-note { color: var(--text-dim); }
.adv-complain-btn { flex-shrink: 0; padding: 2px 10px; border: 1px dashed var(--rule); border-radius: 999px; background: transparent; color: var(--text-dim); font-size: 0.8rem; font-weight: 600; cursor: pointer; }
.adv-complain-btn:hover { border-color: var(--gold); color: var(--text); }
.adv-cstatus { flex-shrink: 0; padding: 2px 10px; border-radius: 999px; font-size: 0.75rem; font-weight: 700; background: rgb(var(--gold-rgb) / 0.16); color: var(--gold); }
.adv-cstatus.is-accepted { background: rgb(var(--teal-rgb) / 0.16); color: var(--teal-ink, var(--teal)); }
.adv-cstatus.is-rejected { background: rgb(var(--coral-rgb) / 0.14); color: var(--coral-ink, var(--coral)); }
.adv-complain { margin: 6px 0 8px; padding: 12px; border: 1px solid var(--gold); border-radius: var(--radius-sm); background: rgb(var(--gold-rgb) / 0.06); display: grid; gap: 10px; }
.adv-complain-q { margin: 0; font-weight: 600; overflow-wrap: anywhere; }
.adv-complain-pills { display: flex; flex-wrap: wrap; gap: 6px; }
.adv-pill { padding: 6px 12px; border: 1px solid var(--rule); border-radius: 999px; background: transparent; color: var(--text); font-weight: 600; font-size: 0.88rem; cursor: pointer; }
.adv-pill.is-on { border-color: var(--primary); background: rgb(var(--primary-rgb) / 0.16); color: var(--primary); }
.adv-complain textarea { width: 100%; resize: vertical; }
.adv-complain-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.adv-complain-note { margin: 6px 0 8px; padding: 10px 12px; border-radius: var(--radius-sm); font-size: 0.9rem; background: rgb(var(--gold-rgb) / 0.08); border: 1px solid rgb(var(--gold-rgb) / 0.5); }
.adv-complain-note.is-accepted { background: rgb(var(--teal-rgb) / 0.08); border-color: rgb(var(--teal-rgb) / 0.5); }
.adv-complain-note.is-rejected { background: rgb(var(--coral-rgb) / 0.06); border-color: rgb(var(--coral-rgb) / 0.4); }
.adv-complain-note em { color: var(--text-dim); }
</style>
