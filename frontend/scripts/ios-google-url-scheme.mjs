// Google sign-in in the iPhone app returns to the app through a URL scheme that is the iOS client ID reversed
// ("123-abc.apps.googleusercontent.com" -> "com.googleusercontent.apps.123-abc"). Run by `npm run build:ios`, so the
// client ID only has to be written once, in .env.ios. Without an ID the scheme is taken out again.
import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

const root = fileURLToPath(new URL('..', import.meta.url))
const plist = `${root}ios/App/App/Info.plist`

function envValue(name) {
  if (process.env[name]) return process.env[name].trim()
  const line = readFileSync(`${root}.env.ios`, 'utf8').split('\n').find(l => l.startsWith(`${name}=`))
  return line ? line.slice(name.length + 1).trim() : ''
}

const clientId = envValue('VITE_GOOGLE_IOS_CLIENT_ID')
const suffix = '.apps.googleusercontent.com'
if (clientId && !clientId.endsWith(suffix)) {
  console.error(`VITE_GOOGLE_IOS_CLIENT_ID should end with ${suffix}`)
  process.exit(1)
}

try { execFileSync('plutil', ['-remove', 'CFBundleURLTypes', plist], { stdio: 'ignore' }) } catch { /* wasn't there */ }
if (clientId) {
  const scheme = `com.googleusercontent.apps.${clientId.slice(0, -suffix.length)}`
  const types = [{ CFBundleURLName: 'google-sign-in', CFBundleURLSchemes: [scheme] }]
  execFileSync('plutil', ['-insert', 'CFBundleURLTypes', '-json', JSON.stringify(types), plist])
  console.log(`Google sign-in URL scheme: ${scheme}`)
} else {
  console.log('No VITE_GOOGLE_IOS_CLIENT_ID - Google sign-in stays off in the app')
}
