// TikTok / Instagram slides (1080x1920), drawn straight onto a canvas in the browser: today's questions, yesterday's
// answers and today's advent door. The text on the slides is always Norwegian, whatever language the admin page is in.
import api from './api'

export const WIDTH = 1080
export const HEIGHT = 1920

const LEFT = 64
const INNER = 952
const TOP = 330
const BOTTOM = 1780 // TikTok's own text covers what's below this
const GAP = 40

const SERIF = "'Fraunces', Georgia, serif"
const SANS = "'Instrument Sans', system-ui, sans-serif"

const THEMES = {
  light: { ink: '#f6efe4', raised: '#fffaf0', primary: '#c9431d', onPrimary: '#ffffff', gold: '#246b4b', text: '#1a1410', dim: '#6e6050', rule: '#d9ccb8', chip: '#e8dccb', field: '#ffffff', fieldRule: '#d9ccb8', fieldText: '#9a8b79', hard: '#c9431d' },
  dark: { ink: '#14100d', raised: '#1f1814', primary: '#d9a066', onPrimary: '#1e1208', gold: '#8fb39a', text: '#f1e7da', dim: '#b3a393', rule: '#3a2e26', chip: '#332a25', field: '#100c0a', fieldRule: '#3a342f', fieldText: '#7d7064', hard: '#e0623e' },
  advent: { ink: '#7d1a1f', raised: '#932127', primary: '#f6c453', onPrimary: '#4a0f12', gold: '#f6c453', text: '#fff6e8', dim: '#f0cfc4', rule: '#b54a50', chip: '#a8353b', field: '#932127', fieldRule: '#b54a50', fieldText: '#f0cfc4', hard: '#f6c453' }
}

const ADVENT_TYPES = {
  NORMAL: { name: 'Vanlig luke', hook: 'Hva tror du?', points: '1 poeng for hvert treff.' },
  DOUBLE: { name: 'X2-luke', hook: 'Dobbel poeng!', points: '2 poeng for hvert treff.' },
  RISK_REWARD: { name: 'Risk or Reward-luke', hook: 'Tør du satse?', points: 'Spill trygt, eller sats: 2 poeng per treff, men minus 1 uten treff.' },
  WILDCARD: { name: 'Wildcard-luke', hook: 'Finn wildcard!', points: '1 poeng per treff, og 3 ekstra for wildcard.' },
  OPPOSITE: { name: 'Opp-ned-luke', hook: 'Tenk motsatt!', points: 'Ingen svar må være spillmesterens. Klarer du det: 5 poeng.' },
  ONE_OF_FOUR: { name: 'Én av fire-luke', hook: 'Bare ett riktig!', points: 'Spillmesteren har ett svar. Treffer du det: 5 poeng.' }
}

// ------------------------------------------------------------------ loading

export async function loadFonts() {
  if (!document.fonts) return
  await Promise.all([
    document.fonts.load(`600 80px 'Fraunces'`, 'Æøå'),
    document.fonts.load(`italic 600 80px 'Fraunces'`),
    document.fonts.load(`400 40px 'Instrument Sans'`, 'Æøå'),
    document.fonts.load(`600 40px 'Instrument Sans'`, 'Æøå')
  ]).catch(() => {})
}

const imageCache = new Map()

function decode(src) {
  return new Promise(resolve => {
    const img = new Image()
    img.crossOrigin = 'anonymous'
    img.onload = () => resolve(img)
    img.onerror = () => resolve(null)
    img.src = src
  })
}

async function fetchImage(url, questionId) {
  // straight from the host when it lets us draw and export the picture, otherwise by way of our own server
  const direct = await decode(url)
  if (direct) return direct
  try {
    const local = URL.createObjectURL(await api.adminQuestionPhoto(questionId))
    const img = await decode(local)
    URL.revokeObjectURL(local)
    return img
  } catch (e) {
    return null
  }
}

/** A question's picture, ready to draw, or null when it can't be fetched. */
export function loadImage(url, questionId) {
  if (!url) return Promise.resolve(null)
  const key = `${questionId} ${url}`
  if (!imageCache.has(key)) {
    imageCache.set(key, fetchImage(url, questionId).then(img => {
      if (!img) imageCache.delete(key) // try again next time
      return img
    }))
  }
  return imageCache.get(key)
}

/** Uses a picture picked from the admin's own machine for a question, until the page is reloaded. */
export async function useImageFile(url, questionId, file) {
  const local = URL.createObjectURL(file)
  const img = await decode(local)
  URL.revokeObjectURL(local)
  if (!img) return false
  imageCache.set(`${questionId} ${url}`, Promise.resolve(img))
  return true
}

// ------------------------------------------------------------------ drawing helpers

function setFont(ctx, size, { serif = false, weight = 600, italic = false } = {}) {
  ctx.font = `${italic ? 'italic ' : ''}${weight} ${size}px ${serif ? SERIF : SANS}`
  if ('letterSpacing' in ctx) ctx.letterSpacing = serif ? `${(-0.02 * size).toFixed(2)}px` : '0px'
}

/** Breaks text into lines no wider than width. Splits on ordinary spaces only, and inside a word that can't fit. */
function wrap(ctx, text, width) {
  const lines = []
  for (const paragraph of String(text ?? '').split('\n')) {
    let line = ''
    for (const word of paragraph.split(/[ \t]+/).filter(Boolean)) {
      const next = line ? `${line} ${word}` : word
      if (ctx.measureText(next).width <= width) { line = next; continue }
      if (line) lines.push(line)
      line = word
      while (line.length > 1 && ctx.measureText(line).width > width) {
        let cut = line.length - 1
        while (cut > 1 && ctx.measureText(line.slice(0, cut)).width > width) cut--
        lines.push(line.slice(0, cut))
        line = line.slice(cut)
      }
    }
    if (line) lines.push(line)
  }
  return lines
}

/** Draws wrapped text from its top edge and returns the height used. accent: [word, colour] picks out one word. */
function text(ctx, value, x, y, width, size, color, { lineHeight = 1.25, align = 'left', accent, ...font } = {}) {
  setFont(ctx, size, font)
  const lines = wrap(ctx, value, width)
  ctx.textBaseline = 'middle'
  ctx.textAlign = align
  const at = align === 'center' ? x + width / 2 : x
  lines.forEach((l, i) => {
    const baseline = y + (i + 0.5) * size * lineHeight
    ctx.fillStyle = color
    ctx.fillText(l, at, baseline)
    const from = accent && align === 'left' ? l.indexOf(accent[0]) : -1
    if (from === -1) return
    ctx.fillStyle = accent[1]
    ctx.fillText(accent[0], at + ctx.measureText(l.slice(0, from)).width, baseline)
  })
  ctx.textAlign = 'left'
  return lines.length * size * lineHeight
}

function measure(ctx, value, width, size, { lineHeight = 1.25, ...font } = {}) {
  setFont(ctx, size, font)
  return wrap(ctx, value, width).length * size * lineHeight
}

function box(ctx, x, y, w, h, r, fill, stroke, lineWidth = 2) {
  ctx.beginPath()
  ctx.roundRect(x, y, w, h, r)
  if (fill) { ctx.fillStyle = fill; ctx.fill() }
  if (stroke) { ctx.strokeStyle = stroke; ctx.lineWidth = lineWidth; ctx.stroke() }
}

function circle(ctx, x, y, r, fill) {
  ctx.beginPath()
  ctx.arc(x, y, r, 0, Math.PI * 2)
  ctx.fillStyle = fill
  ctx.fill()
}

function number(ctx, n, x, y, fill, color) {
  circle(ctx, x + 40, y + 40, 40, fill)
  setFont(ctx, 44, { serif: true })
  ctx.fillStyle = color
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillText(String(n), x + 40, y + 43)
  ctx.textAlign = 'left'
}

function header(ctx, t, kicker) {
  if (kicker !== null) {
    box(ctx, LEFT, 190, 120, 10, 2, t.gold)
    text(ctx, kicker, LEFT, 232, INNER, 40, t.primary)
  }
}

function button(ctx, t, label, y) {
  box(ctx, LEFT, y, 760, 156, 2, t.primary)
  text(ctx, label, LEFT, y + 41, 760, 58, t.onPrimary, { align: 'center' })
}

function signature(ctx, t, y) {
  text(ctx, 'quizzes.no', LEFT, y, INNER, 128, t.text, { serif: true, lineHeight: 1.1 })
  setFont(ctx, 76, { serif: true, italic: true })
  ctx.fillStyle = t.dim
  ctx.textBaseline = 'middle'
  ctx.fillText('Quizzes', LEFT, y + 220)
  const w = ctx.measureText('Quizzes').width
  ctx.fillStyle = t.gold
  ctx.fillText('.', LEFT + w, y + 220)
}

function imageBox(img, maxW, maxH) {
  if (!img) return { w: maxW, h: 220 }
  const scale = Math.min(maxW / img.naturalWidth, maxH / img.naturalHeight)
  return { w: Math.round(img.naturalWidth * scale), h: Math.round(img.naturalHeight * scale) }
}

function drawImage(ctx, t, img, x, y, w, h) {
  if (img) { ctx.drawImage(img, x, y, w, h); return }
  box(ctx, x, y, w, h, 4, t.chip)
  text(ctx, 'Bildet kunne ikke hentes', x, y + h / 2 - 22, w, 36, t.dim, { align: 'center' })
}

/** Groups cards onto slides: as many as fit, at most max, and a card marked alone gets a slide to itself. */
function paginate(cards, max = 3) {
  const pages = []
  let page = []
  let used = 0
  for (const card of cards) {
    const need = card.height + (page.length ? GAP : 0)
    const full = page.length >= max || used + need > BOTTOM - TOP || card.alone || page.some(c => c.alone)
    if (page.length && full) { pages.push(page); page = []; used = 0 }
    used += card.height + (page.length ? GAP : 0)
    page.push(card)
  }
  if (page.length) pages.push(page)
  return pages
}

const rangeLabel = page => (page.length > 1 ? `${page[0].n}–${page[page.length - 1].n}` : `${page[0].n}`)

function slide(themeName, draw) {
  const canvas = document.createElement('canvas')
  canvas.width = WIDTH
  canvas.height = HEIGHT
  const ctx = canvas.getContext('2d')
  const t = THEMES[themeName]
  ctx.fillStyle = t.ink
  ctx.fillRect(0, 0, WIDTH, HEIGHT)
  draw(ctx, t)
  return canvas
}

const scratch = () => document.createElement('canvas').getContext('2d')

/** Fits one card on a slide: shrinks its type step by step until it isn't taller than the space there is. */
function fitted(layout) {
  let card
  for (let scale = 1; scale >= 0.55; scale -= 0.05) {
    card = layout(scale)
    if (card.height <= BOTTOM - TOP) break
  }
  return card
}

export function formatDate(iso, weekday = false) {
  return new Date(`${iso}T12:00:00`).toLocaleDateString('nb-NO', { ...(weekday ? { weekday: 'long' } : {}), day: 'numeric', month: 'long' })
}

const isYear = q => (q.category || '').trim().toLowerCase() === 'year'

// ------------------------------------------------------------------ today's questions (never any answers)

function questionCard(ctx, q, n, img, scale) {
  const year = isYear(q)
  const textW = INNER - 36 * 2 - 80 - 28
  const size = Math.round((year ? 46 : 54) * scale)
  const hint = year ? 'Gjett året – blink er 2 poeng, ett år unna er 1 poeng.' : ''
  const pill = year ? 'Årstallsspørsmål' : q.photoUrl ? 'Bildespørsmål' : ''
  const logo = (q.category || '').trim().toLowerCase() === 'logo'
  const pic = q.photoUrl ? imageBox(img, logo ? 440 : textW, Math.round(760 * scale)) : null
  const textH = measure(ctx, q.questionText, textW, size, { lineHeight: 1.2 })
  const hintH = hint ? 22 + measure(ctx, hint, textW, 36, { lineHeight: 1.3 }) : 0
  const height = 34 + Math.max(80, (pill ? 72 : 0) + 4 + textH + (pic ? 26 + pic.h : 0) + hintH + 26 + 96) + 36

  const draw = (c, t, y) => {
    box(c, LEFT, y, INNER, height, 3, t.raised, year ? t.hard : t.rule)
    number(c, n, LEFT + 36, y + 34, year ? t.hard : t.chip, year ? t.onPrimary : t.text)
    const x = LEFT + 36 + 80 + 28
    let at = y + 34
    if (pill) {
      setFont(c, 30)
      box(c, x, at, c.measureText(pill).width + 48, 54, 27, t.chip)
      text(c, pill, x + 24, at + 8, textW, 30, year ? t.hard : t.dim)
      at += 72
    }
    at += 4
    at += text(c, q.questionText, x, at, textW, size, t.text, { lineHeight: 1.2 })
    if (pic) { at += 26; drawImage(c, t, img, x, at, pic.w, pic.h); at += pic.h }
    if (hint) { at += 22; at += text(c, hint, x, at, textW, 36, t.dim, { lineHeight: 1.3 }) }
    at += 26
    box(c, x, at, textW, 96, 2, t.field, t.fieldRule)
    text(c, year ? 'År, f.eks. 1994' : 'Ditt svar', x + 30, at + 20, textW, 44, t.fieldText, { weight: 400 })
  }
  return { n, height, draw, alone: !!q.photoUrl || year }
}

export async function questionSlides({ questions, date, theme }) {
  const images = await Promise.all(questions.map(q => loadImage(q.photoUrl, q.id)))
  const ctx = scratch()
  const cards = questions.map((q, i) => fitted(scale => questionCard(ctx, q, i + 1, images[i], scale)))

  const cover = slide(theme, (c, t) => {
    header(c, t, `Dagens quiz · ${formatDate(date, true)}`)
    text(c, String(questions.length), LEFT - 6, 330, INNER, 560, t.primary, { serif: true, lineHeight: 0.95 })
    text(c, 'spørsmål. Hvor mange klarer du?', LEFT, 900, 930, 118, t.text, { serif: true, lineHeight: 1.05, accent: ['du', t.primary] })
    text(c, 'Sveip – og svar i hodet →', LEFT, 1290, INNER, 44, t.dim, { weight: 400 })
  })
  const pages = paginate(cards).map(page => slide(theme, (c, t) => {
    header(c, t, `Dagens quiz · spørsmål ${rangeLabel(page)} av ${questions.length}`)
    let y = TOP
    for (const card of page) { card.draw(c, t, y); y += card.height + 22 }
  }))
  const end = slide(theme, (c, t) => {
    header(c, t, '')
    text(c, 'Hvor mange fikk du?', LEFT, 330, 930, 130, t.text, { serif: true, lineHeight: 1.04, accent: ['du', t.primary] })
    text(c, 'Skriv poengsummen din i kommentarfeltet – og spill dagens quiz selv.', LEFT, 690, 880, 48, t.dim, { weight: 400, lineHeight: 1.3 })
    button(c, t, 'Spill dagens quiz →', 960)
    signature(c, t, 1170)
  })
  return [cover, ...pages, end]
}

// ------------------------------------------------------------------ the answers, with how many got each right

function answerCard(ctx, item, img, scale) {
  const { n, label, answer, percent } = item
  const pic = item.photoUrl ? imageBox(img, 190, 220) : null
  const textW = INNER - 36 * 2 - 80 - 28 - (pic ? pic.w + 28 : 0)
  const labelSize = Math.round(38 * scale)
  const answerSize = Math.round((answer.length > 30 ? 54 : 80) * scale)
  const labelH = measure(ctx, label, textW, labelSize, { weight: 400 })
  const answerH = measure(ctx, answer, textW, answerSize, { serif: true, lineHeight: 1.1 })
  const body = labelH + 10 + answerH + (percent === null ? 0 : 20 + 44)
  const height = 48 + Math.max(80, body, pic ? pic.h : 0) + 48
  const hard = percent !== null && percent <= 50

  const draw = (c, t, y) => {
    box(c, LEFT, y, INNER, height, 3, t.raised, hard ? t.hard : t.rule)
    number(c, n, LEFT + 36, y + 48, t.chip, t.text)
    const x = LEFT + 36 + 80 + 28
    let at = y + (height - body) / 2
    at += text(c, label, x, at, textW, labelSize, t.dim, { weight: 400 })
    at += 10
    at += text(c, answer, x, at, textW, answerSize, t.gold, { serif: true, lineHeight: 1.1 })
    if (percent !== null) {
      at += 20
      box(c, x, at + 15, 150, 14, 7, t.chip)
      if (percent > 0) box(c, x, at + 15, 1.5 * percent, 14, 7, hard ? t.hard : t.primary)
      text(c, `${percent}% svarte riktig`, x + 170, at, textW, 34, t.dim, { weight: 400 })
    }
    if (pic) drawImage(c, t, img, LEFT + INNER - 36 - pic.w, y + (height - pic.h) / 2, pic.w, pic.h)
  }
  return { n, height, draw }
}

/** items: [{ questionId, label, answer, percent (null = no figure), photoUrl }] in quiz order. */
export async function answerSlides({ items, date, theme }) {
  const images = await Promise.all(items.map(i => loadImage(i.photoUrl, i.questionId)))
  const ctx = scratch()
  const cards = items.map((item, i) => fitted(scale => answerCard(ctx, { ...item, n: i + 1 }, images[i], scale)))
  const hardest = hardestOf(items)

  const cover = slide(theme, (c, t) => {
    header(c, t, `Fasit · dagens quiz ${formatDate(date)}`)
    if (hardest) {
      text(c, `${hardest.percent}%`, LEFT - 6, 330, INNER, hardest.percent === 100 ? 420 : 520, t.primary, { serif: true, lineHeight: 0.95 })
      text(c, `klarte spørsmål ${hardest.n}. Klarte du det?`, LEFT, 880, 930, 104, t.text, { serif: true, lineHeight: 1.06, accent: ['du', t.primary] })
    } else {
      text(c, 'Her er fasiten.', LEFT, 480, 930, 150, t.text, { serif: true, lineHeight: 1.04 })
    }
    text(c, 'Sveip for hele fasiten →', LEFT, 1330, INNER, 44, t.dim, { weight: 400 })
  })
  const pages = paginate(cards).map(page => slide(theme, (c, t) => {
    header(c, t, `Fasit · spørsmål ${rangeLabel(page)} av ${items.length}`)
    let y = TOP
    for (const card of page) { card.draw(c, t, y); y += card.height + GAP }
  }))
  const end = slide(theme, (c, t) => {
    header(c, t, '')
    text(c, 'Hvor mange fikk du riktig?', LEFT, 330, 930, 130, t.text, { serif: true, lineHeight: 1.04, accent: ['du', t.primary] })
    text(c, 'Skriv poengsummen din i kommentarfeltet – og spill dagens quiz.', LEFT, 690, 880, 48, t.dim, { weight: 400, lineHeight: 1.3 })
    button(c, t, 'Spill dagens quiz →', 960)
    signature(c, t, 1170)
  })
  return [cover, ...pages, end]
}

/** The question the fewest got right, or null when there are no figures. */
export function hardestOf(items) {
  let best = null
  items.forEach((item, i) => {
    if (item.percent !== null && (!best || item.percent < best.percent)) best = { n: i + 1, percent: item.percent }
  })
  return best
}

// ------------------------------------------------------------------ today's advent door (never any answers or names)

function bulbs(ctx) {
  const colors = ['#f6c453', '#5fd39a', '#8fc7ff', '#ff9a6b']
  for (let i = 0; i < 14; i++) {
    ctx.beginPath()
    ctx.ellipse((i + 0.5) * (WIDTH / 14), 114, 13, 18, 0, 0, Math.PI * 2)
    ctx.fillStyle = colors[i % 4]
    ctx.fill()
  }
}

function tree(ctx) {
  const poly = (points, fill) => {
    ctx.beginPath()
    points.forEach(([x, y], i) => (i ? ctx.lineTo(x, y) : ctx.moveTo(x, y)))
    ctx.closePath()
    ctx.fillStyle = fill
    ctx.fill()
  }
  ctx.save()
  ctx.translate(190, 290)
  ctx.scale(700 / 600, 700 / 600)
  ctx.fillStyle = '#6b4a2f'
  ctx.fillRect(268, 680, 64, 90)
  poly([[300, 340], [90, 690], [510, 690]], '#256a4c')
  poly([[300, 215], [130, 510], [470, 510]], '#2f7d5b')
  poly([[300, 110], [175, 335], [425, 335]], '#3a8f68')
  poly([[300, 40], [316, 86], [365, 86], [326, 114], [340, 160], [300, 132], [260, 160], [274, 114], [235, 86], [284, 86]], '#f2b233')
  const orbs = [[262, 260, 18, 1], [345, 300, 15, 0], [230, 440, 20, 0], [370, 450, 20, 1], [300, 380, 16, 1], [180, 620, 22, 1], [300, 570, 18, 0], [420, 630, 22, 0], [260, 660, 16, 1]]
  orbs.forEach(([x, y, r, red]) => circle(ctx, x, y, r, red ? '#e4572e' : '#f2b233'))
  ctx.restore()
}

/** leader: the top score so far, or null before any door has closed. */
export function adventSlides({ day, date, category, type, finale, leader }) {
  const info = ADVENT_TYPES[type] || ADVENT_TYPES.NORMAL
  const page = (kicker, draw) => slide('advent', (c, t) => {
    bulbs(c)
    header(c, t, kicker)
    draw(c, t)
  })

  const cover = page('Quizzes.', c => {
    tree(c)
    text(c, `Luke ${day} er åpen!`, LEFT, 1270, INNER, 132, '#fff6e8', { serif: true, lineHeight: 1.1, align: 'center' })
    text(c, finale ? 'Julefinalen!' : info.hook, LEFT, 1450, INNER, 120, '#f6c453', { serif: true, lineHeight: 1.15, align: 'center' })
  })

  const door = page(`Julekalender · ${formatDate(date)}`, (c, t) => {
    text(c, 'Dagens luke:', LEFT, 310, INNER, 128, t.text, { serif: true, lineHeight: 1.04 })
    const card = fitted(scale => {
      const size = Math.round(100 * scale)
      return { size, height: 220 + measure(c, category, INNER - 112, size, { serif: true, lineHeight: 1.08 }) + 64 }
    })
    box(c, LEFT, 540, INNER, card.height, 3, t.raised, t.rule)
    setFont(c, 32)
    const pill = finale ? `${info.name} · julefinale` : info.name
    box(c, LEFT + 56, 596, c.measureText(pill).width + 52, 56, 28, t.chip)
    text(c, pill, LEFT + 82, 604, INNER, 32, t.dim)
    text(c, `LUKE ${day}`, LEFT + 56, 686, INNER, 34, t.dim)
    text(c, category, LEFT + 56, 760, INNER - 112, card.size, t.text, { serif: true, lineHeight: 1.08 })
  })

  const task = page(`Julekalender · luke ${day}`, (c, t) => {
    text(c, 'Velg 4 svar.', LEFT, 310, INNER, 128, t.primary, { serif: true, lineHeight: 1.04 })
    text(c, type === 'OPPOSITE' ? 'Svar noe spillmesteren IKKE har valgt.' : 'Hva tror du spillmesteren har valgt?', LEFT, 480, 940, 52, t.dim, { weight: 400, lineHeight: 1.3 })
    for (let i = 0; i < 4; i++) {
      const y = 680 + i * 154
      box(c, LEFT, y, INNER, 130, 2, t.raised, t.rule)
      text(c, String(i + 1), LEFT + 40, y + 30, 60, 56, t.primary)
      text(c, `Svar ${i + 1}`, LEFT + 108, y + 30, 700, 56, t.dim, { weight: 400 })
    }
    const used = text(c, info.points, LEFT, 1325, INNER, 54, t.text, { lineHeight: 1.3 })
    if (!finale) {
      const y = Math.max(1500, 1325 + used + 40)
      c.setLineDash([14, 10])
      box(c, LEFT, y, INNER, 116, 4, null, t.primary, 3)
      c.setLineDash([])
      text(c, 'Med joker dobles poengene dine.', LEFT + 40, y + 32, INNER - 80, 42, t.text)
    }
  })

  const end = page('', (c, t) => {
    text(c, `Luke ${day} stenger ved midnatt.`, LEFT, 330, 940, 140, t.text, { serif: true, lineHeight: 1.04, accent: ['midnatt.', t.primary] })
    const line = leader === null ? 'Bli med fra start.' : `Lederen har ${leader} poeng. Du kan fortsatt bli med.`
    text(c, line, LEFT, 800, 880, 56, t.dim, { weight: 400, lineHeight: 1.3 })
    button(c, t, `Åpne luke ${day} →`, 1000)
    signature(c, t, 1220)
  })
  return [cover, door, task, end]
}

// ------------------------------------------------------------------ the text to post along with the slides

export function questionCaption(count) {
  return `${count} spørsmål, hvor mange klarer du? 🎯 Sveip, og spill selv på quizzes.no #quiz #dagensquiz #pubquiz #norsktiktok`
}

export function answerCaption(items) {
  const hardest = hardestOf(items)
  const lead = hardest ? `Bare ${hardest.percent}% klarte spørsmål ${hardest.n} 👀 Klarte du det?` : 'Her er fasiten 👀'
  return `${lead} Sveip for fasiten, og spill dagens quiz på quizzes.no #quiz #fasit #dagensquiz #norsktiktok`
}

export function adventCaption(day, category) {
  return `Luke ${day}: ${category} 🎄 Hva tror du spillmesteren har valgt? Ikke avslør svarene dine i kommentarfeltet 🤫 Spill på quizzes.no #julekalender #quiz #norsktiktok`
}
