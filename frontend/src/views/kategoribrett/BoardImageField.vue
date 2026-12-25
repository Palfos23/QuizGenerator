<template>
  <!-- A picture for a question: upload one (signed-in users) or paste a link; a thumbnail shows what's chosen. -->
  <div class="bif">
    <div class="bif-thumb" :class="{ 'is-empty': !modelValue }">
      <video v-if="modelValue && video && !broken" :src="modelValue + '#t=0.5'" muted playsinline preload="metadata" @error="broken = true" />
      <img v-else-if="modelValue && !broken" :src="modelValue" alt="" @error="broken = true" />
      <span v-else-if="modelValue" class="bif-broken" :title="$t('Fant ikke bildet på lenken')">!</span>
      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="4" width="18" height="16" rx="2" /><circle cx="9" cy="10" r="2" /><path d="M21 16l-5-5-9 9" /></svg>
    </div>
    <div class="bif-main">
      <div class="bif-actions">
        <button v-if="canUpload" type="button" class="btn btn-secondary btn-sm" :disabled="busy" @click="fileInput.click()">
          {{ busy ? $t('Laster opp…') : modelValue && !video ? $t('Bytt bilde') : $t('Last opp bilde') }}
        </button>
        <button v-if="canVideo" type="button" class="btn btn-secondary btn-sm" :disabled="busy" @click="videoInput.click()">
          {{ videoBusy ? $t('Laster opp video… {0} %', [videoPct]) : modelValue && video ? $t('Bytt video') : $t('Last opp video') }}
        </button>
        <button v-if="modelValue" type="button" class="btn btn-secondary btn-sm" :disabled="busy" @click="set('')">{{ video ? $t('Fjern video') : $t('Fjern bilde') }}</button>
        <button v-if="!showLink && !modelValue" type="button" class="bif-link-btn" @click="showLink = true">{{ $t('eller lim inn en lenke') }}</button>
        <input ref="fileInput" type="file" accept="image/*" hidden @change="onChosen" />
        <input v-if="canVideo" ref="videoInput" type="file" accept="video/mp4,video/webm,video/quicktime,.mp4,.webm,.mov" hidden @change="onVideoChosen" />
      </div>
      <input
        v-if="showLink || (modelValue && !isUpload)"
        :value="modelValue"
        type="url"
        maxlength="500"
        placeholder="https://…"
        :aria-label="$t('Bildelenke')"
        @input="set($event.target.value.trim())"
      />
      <p v-if="error" class="bif-error">{{ error }}</p>
      <p v-else-if="!canUpload && !modelValue" class="bif-hint">{{ $t('Logg inn for å laste opp egne bilder.') }}</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import api from '../../services/api'
import { isVideo, uploadVideo, videoUploadAllowed } from './boardMedia'
import { t as _t } from '../../i18n'

const props = defineProps({
  modelValue: { type: String, default: '' },
  canUpload: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const fileInput = ref(null)
const busy = ref(false)
const error = ref('')
const broken = ref(false)
const showLink = ref(!props.canUpload)
const video = computed(() => isVideo(props.modelValue))
// temporary: only the accounts the server allows get the video button
const canVideo = ref(false)
const videoInput = ref(null)
const videoBusy = ref(false)
const videoPct = ref(0)
onMounted(async () => { if (props.canUpload) canVideo.value = await videoUploadAllowed() })
watch(videoBusy, v => { busy.value = v })
// our own uploads don't need their long link shown - a pasted link does, so it can be corrected
const isUpload = computed(() => /\/storage\/v1\/object\/public\/[^/]+\/party-boards\//.test(props.modelValue || ''))

watch(() => props.modelValue, () => { broken.value = false })

function set(v) {
  error.value = ''
  emit('update:modelValue', v)
}

// phone photos are often several MB: shrink before sending (the server shrinks again and strips metadata either way)
async function shrink(file) {
  if (file.size < 1.5 * 1024 * 1024 || !window.createImageBitmap) return file
  try {
    const bmp = await createImageBitmap(file)
    const scale = Math.min(1, 1600 / Math.max(bmp.width, bmp.height))
    const canvas = document.createElement('canvas')
    canvas.width = Math.round(bmp.width * scale)
    canvas.height = Math.round(bmp.height * scale)
    canvas.getContext('2d').drawImage(bmp, 0, 0, canvas.width, canvas.height)
    const blob = await new Promise(r => canvas.toBlob(r, 'image/jpeg', 0.88))
    return blob ? new File([blob], 'bilde.jpg', { type: 'image/jpeg' }) : file
  } catch {
    return file
  }
}

async function onVideoChosen(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  if (file.size > 50 * 1024 * 1024) { error.value = _t('Videoen er for stor - grensen er 50 MB.'); return }
  videoBusy.value = true
  videoPct.value = 0
  error.value = ''
  try {
    set(await uploadVideo(file, p => { videoPct.value = Math.round(p * 100) }))
    showLink.value = false
  } catch (err) {
    error.value = err.response?.data?.message
      || (err.storageMessage ? _t('Kunne ikke laste opp videoen.') + ' (' + err.storageMessage + ')' : _t('Kunne ikke laste opp videoen.'))
  } finally {
    videoBusy.value = false
  }
}

async function onChosen(e) {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) { error.value = _t('Velg en bildefil.'); return }
  busy.value = true
  error.value = ''
  try {
    const { url } = await api.uploadPartyBoardImage(await shrink(file))
    set(url)
    showLink.value = false
  } catch (err) {
    error.value = err.response?.data?.message || _t('Kunne ikke laste opp bildet.')
  } finally {
    busy.value = false
  }
}
</script>

<style scoped>
.bif { display: flex; gap: 12px; align-items: flex-start; }
.bif-thumb { width: 72px; height: 72px; flex-shrink: 0; border-radius: var(--radius-md); border: 1px solid var(--border); background: rgb(var(--fg-rgb) / 0.04); display: grid; place-items: center; overflow: hidden; color: var(--text-dim); }
.bif-thumb img, .bif-thumb video { width: 100%; height: 100%; object-fit: cover; }
.bif-thumb svg { width: 26px; height: 26px; }
.bif-broken { font-weight: 800; color: var(--coral); font-size: 1.3rem; }
.bif-main { flex: 1; min-width: 0; display: grid; gap: 6px; }
.bif-actions { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
.bif-main input[type="url"] { width: 100%; margin: 0; font: inherit; }
.bif-link-btn { border: none; background: none; padding: 0; color: var(--text-dim); font: inherit; font-size: 0.85rem; text-decoration: underline; cursor: pointer; }
.bif-link-btn:hover { color: var(--text); }
.bif-error { margin: 0; font-size: 0.85rem; color: var(--coral); }
.bif-hint { margin: 0; font-size: 0.8rem; color: var(--text-dim); }
</style>
