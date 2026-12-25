import api from '../../services/api'
import auth from '../../services/auth'

// A question's media link is either a picture or (temporarily, for the accounts the server allows) a video.
export function isVideo(url) {
  return /\.(mp4|webm|mov)([?#]|$)/i.test(url || '')
}

let cached = null
let cachedFor = null
/** Whether this account may upload videos - asked once per login, not once per tile. */
export function videoUploadAllowed() {
  const token = auth.state.token || null
  if (!token) return Promise.resolve(false)
  if (cached && cachedFor === token) return cached
  cachedFor = token
  cached = api.partyBoardVideoAllowed().then(r => !!r.allowed).catch(() => false)
  return cached
}

/**
 * Sends the video straight to the store with a signed link from our server (it never passes through the backend),
 * reporting progress 0-1. Resolves with the public link to put on the board.
 */
export async function uploadVideo(file, onProgress) {
  const contentType = file.type === 'video/quicktime' || /\.mov$/i.test(file.name) ? 'video/quicktime' : file.type
  const { uploadUrl, url } = await api.signPartyBoardVideo(contentType, file.size)
  const form = new FormData()
  form.append('cacheControl', '31536000')
  form.append('', file)
  await new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest()
    xhr.open('PUT', uploadUrl)
    xhr.setRequestHeader('x-upsert', 'false')
    xhr.upload.onprogress = e => { if (e.lengthComputable && onProgress) onProgress(e.loaded / e.total) }
    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) return resolve()
      // the store explains itself in JSON ({"message": "..."}) - keep that so the reason reaches the screen
      let reason = ''
      try { reason = JSON.parse(xhr.responseText).message || '' } catch { reason = '' }
      const e = new Error('HTTP ' + xhr.status + ' ' + xhr.responseText)
      e.storageMessage = reason
      reject(e)
    }
    xhr.onerror = () => reject(new Error('network'))
    xhr.send(form)
  })
  return url
}
