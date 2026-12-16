<template>
  <Teleport to="body">
    <Transition name="image-viewer">
      <div
        v-if="viewer.state.src"
        class="image-viewer"
        :class="{ 'is-zoomed': scale > 1, 'is-gesturing': gesturing }"
        role="dialog"
        aria-modal="true"
        :aria-label="$t('Bilde')"
        @pointerdown="onDown"
        @pointermove="onMove"
        @pointerup="onUp"
        @pointercancel="onUp"
        @wheel.prevent="onWheel"
      >
        <img
          :src="viewer.state.src"
          alt=""
          draggable="false"
          :style="{ transform: `translate(${tx}px, ${ty}px) scale(${scale})`, '--ratio': ratio }"
          :class="{ 'is-gesturing': gesturing, 'is-loaded': ratio !== null }"
          @load="onLoad"
        />
        <button type="button" class="image-viewer-close" :aria-label="$t('Lukk')" @pointerdown.stop @click="viewer.close()">✕</button>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
// Full-screen view of one picture. Pinch or double-tap to zoom, drag to look around once zoomed, tap to close.
// The page itself can't be pinch-zoomed in the iOS app (see services/native.js), so the zooming happens here,
// on the image alone, with pointer events.
import { ref, watch } from 'vue'
import viewer from '../services/imageViewer'
import { useEscapeKey } from '../composables/useEscapeKey'

const MAX_SCALE = 5
const DOUBLE_TAP_SCALE = 2.5

const scale = ref(1)
const tx = ref(0)
const ty = ref(0)
const gesturing = ref(false)
// The picture's own width/height, once loaded - sizes it to fill the frame (see the CSS)
const ratio = ref(null)

function onLoad(e) {
  const { naturalWidth: w, naturalHeight: h } = e.target
  ratio.value = w && h ? w / h : 1.5
}

const pointers = new Map() // pointerId -> { x, y }
let pinch = null // { dist, scale, midX, midY, tx, ty } at the start of a two-finger gesture
let pan = null // { x, y, tx, ty } at the start of a one-finger drag
let moved = false
let lastTapAt = 0
let closeTimer = null

useEscapeKey(() => viewer.close())

watch(() => viewer.state.src, () => {
  scale.value = 1; tx.value = 0; ty.value = 0
  ratio.value = null
  pointers.clear(); pinch = null; pan = null
  clearTimeout(closeTimer)
})

function distance(a, b) { return Math.hypot(a.x - b.x, a.y - b.y) }

function clampPan() {
  if (scale.value <= 1) { scale.value = 1; tx.value = 0; ty.value = 0; return }
  // Keeps the zoomed image from being dragged entirely off screen
  const limX = (window.innerWidth * (scale.value - 1)) / 2
  const limY = (window.innerHeight * (scale.value - 1)) / 2
  tx.value = Math.max(-limX, Math.min(limX, tx.value))
  ty.value = Math.max(-limY, Math.min(limY, ty.value))
}

// Zooms to newScale keeping the screen point (px, py) still under the finger
function zoomAt(newScale, px, py, fromScale = scale.value, fromTx = tx.value, fromTy = ty.value) {
  const s = Math.max(1, Math.min(MAX_SCALE, newScale))
  const cx = px - window.innerWidth / 2
  const cy = py - window.innerHeight / 2
  tx.value = cx - ((cx - fromTx) * s) / fromScale
  ty.value = cy - ((cy - fromTy) * s) / fromScale
  scale.value = s
}

function onDown(e) {
  e.currentTarget.setPointerCapture?.(e.pointerId)
  pointers.set(e.pointerId, { x: e.clientX, y: e.clientY })
  gesturing.value = true
  if (pointers.size === 1) {
    moved = false
    pan = { x: e.clientX, y: e.clientY, tx: tx.value, ty: ty.value }
  } else if (pointers.size === 2) {
    const [a, b] = [...pointers.values()]
    pinch = { dist: distance(a, b), scale: scale.value, midX: (a.x + b.x) / 2, midY: (a.y + b.y) / 2, tx: tx.value, ty: ty.value }
    pan = null
    moved = true
  }
}

function onMove(e) {
  if (!pointers.has(e.pointerId)) return
  pointers.set(e.pointerId, { x: e.clientX, y: e.clientY })
  if (pinch && pointers.size >= 2) {
    const [a, b] = [...pointers.values()]
    zoomAt((pinch.scale * distance(a, b)) / pinch.dist, pinch.midX, pinch.midY, pinch.scale, pinch.tx, pinch.ty)
  } else if (pan) {
    const dx = e.clientX - pan.x
    const dy = e.clientY - pan.y
    if (Math.abs(dx) > 6 || Math.abs(dy) > 6) moved = true
    if (scale.value > 1) {
      tx.value = pan.tx + dx
      ty.value = pan.ty + dy
    }
  }
}

function onUp(e) {
  if (!pointers.has(e.pointerId)) return
  pointers.delete(e.pointerId)
  if (pointers.size === 1) {
    // One finger lifted mid-pinch: carry on as a drag with the one still down
    const [p] = [...pointers.values()]
    pinch = null
    pan = { x: p.x, y: p.y, tx: tx.value, ty: ty.value }
    return
  }
  if (pointers.size > 0) return
  gesturing.value = false
  pinch = null
  pan = null
  clampPan()
  if (moved) return

  const now = Date.now()
  if (now - lastTapAt < 300) {
    // Double tap: zoom in on that spot, or back out
    clearTimeout(closeTimer)
    lastTapAt = 0
    if (scale.value > 1) zoomAt(1, e.clientX, e.clientY)
    else zoomAt(DOUBLE_TAP_SCALE, e.clientX, e.clientY)
    clampPan()
    return
  }
  lastTapAt = now
  // A single tap closes - after a short wait, in case it turns into a double tap
  if (scale.value === 1) closeTimer = setTimeout(() => viewer.close(), 300)
}

function onWheel(e) {
  zoomAt(scale.value * (e.deltaY < 0 ? 1.15 : 1 / 1.15), e.clientX, e.clientY)
  clampPan()
}
</script>

<style scoped>
.image-viewer {
  position: fixed;
  inset: 0;
  z-index: 200;
  background: rgba(12, 11, 10, 0.92);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  touch-action: none;
  user-select: none;
  -webkit-user-select: none;
  /* Click closes, the ✕ is there too - no zoom-out magnifier (-). Once zoomed
     in, a hand shows the picture can be dragged around. */
  cursor: default;
}
.image-viewer.is-zoomed { cursor: grab; }
.image-viewer.is-zoomed.is-gesturing { cursor: grabbing; }
.image-viewer img {
  /* Every picture opens in the same frame - about 720 x 480 on a computer, the
     screen width (less a margin) on a phone - scaled up or down to fit it, so a
     small source image opens as big as a large one. Sized from the picture's own
     ratio (--ratio, set on load) rather than with object-fit, so the rounded
     corners and shadow sit on the picture itself, not on empty letterbox space. */
  --frame-w: min(720px, 100vw - 24px);
  --frame-h: min(480px, 100dvh - env(safe-area-inset-top, 0px) - env(safe-area-inset-bottom, 0px) - 112px);
  width: min(var(--frame-w), var(--frame-h) * var(--ratio, 1.5));
  aspect-ratio: var(--ratio, 1.5);
  height: auto;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.5);
  opacity: 0;
  transform-origin: center center;
  transition: transform 0.2s ease, opacity 0.15s ease;
  will-change: transform;
  -webkit-user-drag: none;
  pointer-events: none;
}
.image-viewer img.is-loaded {
  opacity: 1;
}
.image-viewer img.is-gesturing {
  transition: none;
}
.image-viewer-close {
  position: absolute;
  top: calc(env(safe-area-inset-top, 0px) + 10px);
  right: 12px;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.14);
  color: #fff;
  font-size: 20px;
  line-height: 1;
  cursor: pointer;
}
.image-viewer-enter-active, .image-viewer-leave-active { transition: opacity 0.18s ease; }
.image-viewer-enter-from, .image-viewer-leave-to { opacity: 0; }
</style>
