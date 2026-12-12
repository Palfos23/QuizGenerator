# iOS-appen (Capacitor)

Appen er den samme Vue-appen pakket inn med [Capacitor](https://capacitorjs.com). Xcode-prosjektet ligger i `ios/`.

## Bygge og kjøre

Uten `sudo xcode-select -s /Applications/Xcode.app` må xcodebuild-kommandoer i terminalen starte med `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer`. Xcode-appen selv trenger det ikke.

```bash
npm run build:ios   # vite build --mode ios (bruker .env.ios -> produksjons-API-et) + cap sync ios
npm run open:ios    # åpner ios/App/App.xcodeproj i Xcode
```

Kjør `npm run build:ios` etter hver endring i frontenden før du bygger i Xcode. Den vanlige `npm run build` er fortsatt den som brukes for quizzes.no.

## Hva som er spesielt for appen

- **API**: `.env.ios` peker til `https://quiz-backend-mqeu.onrender.com/api`. Sidene i appen serveres fra `capacitor://localhost`, så backenden må tillate det som CORS-opprinnelse (lagt til i `application-prod.properties`).
- **Bundle ID** `no.quizzes.app` og navnet «Quizzes» står i `capacitor.config.json` og i Xcode-prosjektet. Bytter du ID, må du bytte begge steder.
- **`src/services/native.js`**: `isNativeApp`, eksterne lenker åpnes i et Safari-ark i appen, statuslinjens tekstfarge følger paletten, og zoom er slått av (ellers zoomer iOS inn når man trykker i et skrivefelt).
- **Cookie-banneret og footer-knappen «Cookie-innstillinger» er skjult i appen.** Googles skript for innlogging på nettet var den eneste valgfrie informasjonskapselen, og appen bruker det ikke (se «Innlogging med Apple og Google» nedenfor).
- **Safe area**: `viewport-fit=cover` i `index.html` og `src/styles/safe-area.css`.
- **Ikon og oppstartsbilde**: `ios/App/App/Assets.xcassets` (AppIcon 1024×1024 uten gjennomsiktighet, Splash 2732×2732). Oppstartsbildet står til første side er tegnet (`@capacitor/splash-screen`, `hideSplash()` i `main.js`, med 8 sekunders reserve).
- Bare iPhone og bare stående visning (`TARGETED_DEVICE_FAMILY = 1`). Da trengs ingen iPad-skjermbilder.
- `ITSAppUsesNonExemptEncryption = false` i Info.plist (bare HTTPS). Da slipper du spørsmålet om eksportkontroll ved hver opplasting.

## Ny versjon

Øk **Version** (f.eks. 1.0.1) og/eller **Build** i Xcode (target App → General). Velg så Product → Archive → Distribute App → App Store Connect.

## Push-varsler

To varsler, sendt rett fra backenden via Apple Push Notification service (APNs), uten Firebase:
- **«Dagens quiz er klar»**: hver morgen kl. 09:00 norsk tid (`quiz.push.daily-reminder-cron`), bare til dem som ikke har levert ennå.
- **«Quizen din er rettet»**: når admin har avgjort det siste ventende svaret i et forsøk. Varselet sendes bare første gang forsøket blir rettet.

Hvordan det henger sammen:
- **Appen** (`src/services/push.js`): spør om tillatelse først når spilleren selv slår på varsler, enten på Konto-siden eller i kortet etter at dagens quiz er levert. Tokenet registreres på nytt ved hver oppstart og innlogging, og meldes av ved utlogging. Et trykk på varselet åpner siden i `path`.
- **Backend** (`service/push/`): tabellen `push_devices` (én rad per telefon, med en bryter per varseltype), endepunktene `PUT /api/push/devices` og `POST /api/push/devices/unregister`, og `ApnsPushSender`. Tokens som Apple melder døde, slettes. Raden slettes også når kontoen slettes.
- **iOS**: `App/App.entitlements` (aps-environment) og `AppDelegate.swift`, som gir device-tokenet videre til Capacitor.

For å slå det på i produksjon:
1. Apple Developer → Certificates, Identifiers & Profiles → Identifiers → `no.quizzes.app`: kryss av for **Push Notifications**.
2. Keys → «+» → kryss av for **Apple Push Notifications service (APNs)** → last ned `.p8`-filen. Den kan bare lastes ned én gang.
3. Legg inn på Render: `APNS_KEY_ID` (Key ID), `APNS_TEAM_ID` (Team ID) og `APNS_PRIVATE_KEY` (hele innholdet i `.p8`-filen).
4. I Xcode: Signing & Capabilities → sjekk at «Push Notifications» står der. Xcode leser `App.entitlements`.

TestFlight- og App Store-bygg bruker produksjons-APNs (standard). Et bygg kjørt rett fra Xcode til egen telefon får sandbox-tokens. Vil du teste det, sett `APNS_PRODUCTION=false` midlertidig.

Teste i simulatoren uten Apple-konto: `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer xcrun simctl push booted no.quizzes.app varsel.json`, med `{"aps":{"alert":{"title":"…","body":"…"}},"path":"/daily-quiz/today"}`.

## Innlogging med Apple og Google

Googles nettknapp virker ikke inne i appen, fordi Google blokkerer innlogging i innebygde nettvisninger. Appen bruker derfor Apples og Googles egne innloggingsark via `@capgo/capacitor-social-login`. Koden ligger i `src/services/nativeLogin.js`, og knappene vises øverst i innloggingsvinduet, bare i appen.
- **Apple** (`POST /api/auth/apple`): backenden sjekker identitetstokenet mot Apples offentlige nøkler (utsteder, mottaker = `no.quizzes.app` og utløp). Kontoen finnes via Apples faste ID. Første gang brukes e-postadressen Apple bekrefter, slik at en som allerede spiller på nettet med samme adresse beholder kontoen sin. Velger noen «Skjul e-postadressen min», blir det en ny konto.
- **Google** sender ID-tokenet til samme `/api/auth/google` som nettet. Backenden godtar nå både web-klienten og iOS-klienten.
- **Sletting av konto** trekker også tilbake appens tilgang hos Apple, som Apple krever. Backenden bytter engangskoden fra hver Apple-innlogging mot et refresh-token og lagrer det på kontoen (`apple_refresh_token`).
- Facebook og Twitter er slått av i `capacitor.config.json`, slik at SDK-ene deres ikke kommer med i appen.

Oppsett:
1. **Apple Developer → Identifiers → `no.quizzes.app`:** kryss av for **Sign in with Apple** (i tillegg til Push Notifications). `App.entitlements` har allerede rettigheten.
2. **Keys:** kryss av for både **Apple Push Notifications service** og **Sign in with Apple** på samme nøkkel. Da dekker `APNS_KEY_ID`, `APNS_TEAM_ID` og `APNS_PRIVATE_KEY` begge deler. Vil du heller ha egne nøkler, overstyr `quiz.apple.signin.key-id` og `quiz.apple.signin.private-key`.
3. **Google Cloud → APIs & Services → Credentials → Create OAuth client ID → iOS**, med bundle ID `no.quizzes.app`. Legg klient-ID-en inn to steder:
   - `VITE_GOOGLE_IOS_CLIENT_ID` i `.env.ios`. `npm run build:ios` skriver da URL-skjemaet Google trenger inn i `Info.plist`, via `scripts/ios-google-url-scheme.mjs`.
   - `GOOGLE_IOS_CLIENT_ID` på Render.

   Uten klient-ID vises bare Apple-knappen i appen.
4. **OAuth-samtykkeskjermen** i Google Cloud må stå på «In production», ellers får bare testbrukere logge inn.
