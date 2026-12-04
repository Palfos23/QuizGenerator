// A zip file with the files stored as they are (PNGs don't shrink anyway), so several slides download in one go.

const CRC_TABLE = Array.from({ length: 256 }, (_, n) => {
  let c = n
  for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1
  return c >>> 0
})

function crc32(bytes) {
  let c = 0xffffffff
  for (let i = 0; i < bytes.length; i++) c = CRC_TABLE[(c ^ bytes[i]) & 0xff] ^ (c >>> 8)
  return (c ^ 0xffffffff) >>> 0
}

// little-endian fields: [value, number of bytes]
function record(fields) {
  const out = new Uint8Array(fields.reduce((n, [, size]) => n + size, 0))
  let at = 0
  for (const [value, size] of fields) {
    for (let i = 0; i < size; i++) out[at++] = (value >>> (8 * i)) & 0xff
  }
  return out
}

/** files: [{ name, blob }] -> one zip Blob. */
export async function zip(files) {
  const parts = []
  const directory = []
  let offset = 0
  const DATE = 0x21 // 1 January 1980, the earliest a zip can say
  for (const file of files) {
    const data = new Uint8Array(await file.blob.arrayBuffer())
    const name = new TextEncoder().encode(file.name)
    const crc = crc32(data)
    // shared by the local header and the directory entry
    const info = [[20, 2], [0x0800, 2], [0, 2], [0, 2], [DATE, 2], [crc, 4], [data.length, 4], [data.length, 4], [name.length, 2], [0, 2]]
    const local = record([[0x04034b50, 4], ...info])
    directory.push(record([[0x02014b50, 4], [20, 2], ...info, [0, 2], [0, 2], [0, 2], [0, 4], [offset, 4]]), name)
    parts.push(local, name, data)
    offset += local.length + name.length + data.length
  }
  const size = directory.reduce((n, p) => n + p.length, 0)
  const end = record([[0x06054b50, 4], [0, 2], [0, 2], [files.length, 2], [files.length, 2], [size, 4], [offset, 4], [0, 2]])
  return new Blob([...parts, ...directory, end], { type: 'application/zip' })
}
