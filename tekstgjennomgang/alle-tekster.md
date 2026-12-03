# Alle tekster i Quizzes – til gjennomgang

Generert fra koden. Norsk er kildeteksten, engelsk er det som vises når språket står på EN.

Tegn i tekstene: `{0}`, `{1}` = et tall eller navn som settes inn. `A¦B` = entall¦flertall (B brukes når tallet ikke er 1). Tekst etter `§` i en nøkkel vises aldri – den skiller like norske ord som oversettes ulikt.

## Oversikt

- Tekster i appen (frontend): **2893** unike, fordelt på **152** filer
- Uten engelsk oversettelse: **0** (vises på norsk også på engelsk) – se kapittel «Mangler oversettelse»
- Mulig hardkodet tekst som ikke kan oversettes: **1** steder – se kapittel «Tekst som ikke går gjennom oversettelsen»
- Feilmeldinger fra serveren: **329**, hvorav **51** uten engelsk
- E-post, PDF og annen servertekst med norsk/engelsk: **47**
- Engelske oversettelser som ikke lenger brukes: **219** (kan ryddes bort)

---

# Sider

## AccountView  ·  `/account`
_src/views/AccountView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Konto | Account <br>_også i App_ |
| 2 | Administrer dataene dine, eller last ned eller slett kontoen din. | Manage your data, or download or delete your account. |
| 3 | Visningsnavn | Display name <br>_også i tips_ |
| 4 | Navnet som vises for deg på topplistene, ukens stilling og i spillrom. Bruk gjerne for- og etternavn - når to spillere har samme fornavn, legges første bokstav i etternavnet til (slik at «Erik H.» og «Erik S.» kan skilles). | The name shown for you on leaderboards, the weekly standings and in game rooms. Use your first and last name if you like - when two players share a first name, the first letter of the last name is added (so "Erik H." and "Erik S." can be told apart). |
| 5 | Navnet ditt | Your name <br>_også i LoginDialog, BullseyeView, FiveOhOneView, FlashbackView …_ |
| 6 | Lagrer… | Saving… <br>_også i AdminAdventPanel, AthleteFormModal, ClubFormModal, QuestionFormModal …_ |
| 7 | Lagre navn | Save name |
| 8 | Bytt passord | Change password |
| 9 | Skriv inn passordet du bruker nå, og velg et nytt på minst 8 tegn. Husker du ikke det nåværende? Logg ut og bruk «Glemt passord?» på innloggingen. | Enter the password you use now and choose a new one of at least 8 characters. Don't remember the current one? Sign out and use "Forgot password?" on the sign-in screen. |
| 10 | Nåværende passord | Current password |
| 11 | Nytt passord | New password <br>_også i ResetPasswordView_ |
| 12 | Gjenta nytt passord | Repeat new password |
| 13 | Passord | Password <br>_også i AdventAdminGate, DeleteAccountModal, LoginDialog, tips …_ |
| 14 | Du logger inn med Google, så det er ikke noe passord å bytte. Vil du også kunne logge inn med e-post og passord, kan du bruke «Glemt passord?» på innloggingen med e-postadressen din. | You sign in with Google, so there is no password to change. If you also want to sign in with email and password, use "Forgot password?" on the sign-in screen with your email address. |
| 15 | Fargetema | Colour theme <br>_også i PaletteSwitcher, tips_ |
| 16 | Last ned dataene mine | Download my data |
| 17 | En kopi av alt som er knyttet til kontoen din - profil, lagrede quizer, innsendte spørsmål, rapporter og spillhistorikk - som en JSON-fil. | A copy of everything tied to your account - profile, saved quizzes, submitted questions, reports, and game history - as a JSON file. |
| 18 | Forbereder… | Preparing… |
| 19 | ⇩ Last ned dataene mine | ⇩ Download my data |
| 20 | Slett kontoen min | Delete my account <br>_også i DeleteAccountModal_ |
| 21 | Sletter kontoen din, lagrede quizer og spillhistorikk for godt. Dette kan ikke angres. Se vår | Permanently deletes your account, saved quizzes, and game history. This can't be undone. See our |
| 22 | personvernerklæring | Privacy Policy <br>_også i CookiePolicyView_ |
| 23 | for hva som skjer med innhold du har bidratt med andre steder. | for what happens to content you've contributed elsewhere. |
| 24 | Slett kontoen min… | Delete my account… |
| 25 | Navnet er oppdatert. | Name updated. |
| 26 | Kunne ikke oppdatere navnet ditt. | Could not update your name. |
| 27 | De to nye passordene er ikke like. | The two new passwords don't match. |
| 28 | Passordet er endret. Andre enheter er logget ut. | Your password is changed. Other devices are signed out. |
| 29 | Kunne ikke bytte passordet. | Could not change the password. |
| 30 | Kunne ikke laste ned dataene dine - prøv igjen. | Could not download your data - please try again. |
| 31 | Kontoen din er slettet. | Your account has been deleted. |
| 32 | Kunne ikke slette kontoen din. | Could not delete your account. |

## AdminAthletePoolsView  ·  `/admin/athlete-pools`
_src/views/AdminAthletePoolsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Emneutvalg | Subject pools <br>_også i App, adminMenu_ |
| 2 | + Nytt utvalg | + New pool |
| 3 | Gjenbrukbare, kuraterte lister med emner - importer ett inn i et hvilket som helst grids kandidatutvalg med ett klikk, i stedet for å søke og legge til de samme om og om igjen. | Reusable, curated lists of subjects - import one into any grid's candidate pool in one click, instead of searching and adding the same ones over and over. |
| 4 | Søk etter utvalgsnavn… | Search pool names… |
| 5 | Ingen utvalg samsvarer med «{0}». | No pools match "{0}". |
| 6 | Ingen utvalg ennå - lag ditt første. | No pools yet - create your first one. |
| 7 | emne(r) | subject(s) |
| 8 | Rediger | Edit <br>_også i AdminDailyQuizQuestionsModal, AdminAthletesView, AdminBullseyeView, AdminClubsView …_ |
| 9 | Slett | Delete <br>_også i ConfirmModal, AdminAthletesView, AdminBullseyeView, AdminClubsView …_ |
| 10 | Rediger utvalg | Edit pool |
| 11 | Nytt utvalg | New pool |
| 12 | ← Tilbake til listen | ← Back to list <br>_også i AdminBullseyeView, AdminFiveOhOneView, AdminFlashbackView, AdminGridsView …_ |
| 13 | Navn | Name <br>_også i AthleteFormModal, ClubFormModal, LoginDialog, AdminAthletesView …_ |
| 14 | f.eks. Tottenhams PL-tropp, eller vinnere av Beste film | e.g. Tottenham PL squad, or Best Picture winners |
| 15 | Kategori | Category <br>_også i AdminAdventPanel, AthleteFormModal, ClubFormModal, QuestionFormModal …_ |
| 16 | Medlemmer | Members <br>_også i AdminLeaguesView_ |
| 17 | Søk etter emner på navn… | Search subjects by name… <br>_også i AdminBullseyeView, AdminFiveOhOneView, AdminGridsView, AdminImposterView_ |
| 18 | ...eller legg til hele | ...or add whole |
| 19 | valgt | selected |
| 20 | + Legg til | + Add <br>_også i QuizReviewEditor, AdminGridCategoriesView, AdminQuestionLabelsView_ |
| 21 | Ingen medlemmer ennå - søk over eller legg til en hel | No members yet - search above or add a whole |
| 22 | Lagre utvalg | Save pool |
| 23 | Slette dette utvalget? | Delete this pool? |
| 24 | «{0}» blir ikke lenger tilgjengelig for import i grids. Grids som allerede brukte det påvirkes ikke. | '{0}' will no longer be available to import into grids. Grids that already used it are unaffected. |
| 25 | Kunne ikke laste utvalg. | Could not load pools. |
| 26 | Kunne ikke laste utvalget. | Could not load that pool. |
| 27 | La til emner fra {0} gruppe(r). | Added subjects from {0} group(s). |
| 28 | Kunne ikke søke etter disse lagene. | Could not search for those teams. |
| 29 | Gi dette utvalget et navn. | Give this pool a name. |
| 30 | Legg til minst ett emne. | Add at least one subject. |
| 31 | Utvalget er oppdatert. | Pool updated. |
| 32 | Utvalget er opprettet. | Pool created. |
| 33 | Kunne ikke lagre utvalget. | Could not save that pool. |
| 34 | Utvalget er slettet. | Pool deleted. |
| 35 | Kunne ikke slette utvalget. | Could not delete that pool. |

## AdminAthletesView  ·  `/admin/athletes`
_src/views/AdminAthletesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Innhold | Content <br>_også i App, adminMenu_ |
| 2 | Emner | Subjects <br>_også i App, adminMenu, AdminTensionQuestionsView_ |
| 3 | Hvem eller hva et grid handler om - personer, filmer, land, hva som helst - brukt til å bygge kandidatutvalg for ukens grid. | Whoever or whatever a grid is about - people, movies, countries, anything - used to build weekly grid candidate pools. |
| 4 | Last ned CSV | Download CSV |
| 5 | Importer CSV | Import CSV <br>_også i AdminView_ |
| 6 | + Legg til emne | + Add subject |
| 7 | Søk | Search <br>_også i BoardListToolbar, AdminClubsView, AdminView_ |
| 8 | Søk etter navn eller gruppe… | Search name or group… |
| 9 | Alle kategorier | All categories <br>_også i AdminClubsView, AdminDuplicateSubjectsView, AdminView, TensionView_ |
| 10 | Ingen emner ennå. Legg til noen her før du lager et ukentlig grid. | No subjects yet. Add a few here before building a weekly grid. |
| 11 | Ingen emner samsvarer med disse filtrene. | No subjects match those filters. |
| 12 | Bilde | Photo <br>_også i AdminGridsView_ |
| 13 | Gruppe | Group |
| 14 | Slette dette emnet? | Delete this subject? |
| 15 | «{0}» fjernes fra oversikten. | '{0}' will be removed from the roster. |
| 16 | ' brukes i | ' is used in |
| 17 | quiz(er) | quiz(zes) |
| 18 | Å slette dette emnet fjerner det først fra hver quiz som er listet under. | Deleting this subject first removes them from every quiz listed below. |
| 19 | - et riktig svar her, ikke bare en avleder | - a correct answer here, not just a decoy |
| 20 | For quizene som er markert over, endrer dette faktisk fasiten til den quizen - også for alle som allerede har spilt den. Hvis en quiz skal forbli akkurat som den er, bør du vurdere å duplisere den som en ny versjon og redigere kopien i stedet, i stedet for å slette dette emnet direkte. | For the quiz(zes) marked above, this genuinely changes that quiz's answer key - including for anyone who's already played it. If a quiz is meant to stay exactly as-is, consider duplicating it as a new version and editing the copy instead, rather than deleting this subject outright. |
| 21 | Avbryt | Cancel <br>_også i AddSubjectsModal, AdminAdventPanel, AthleteFormModal, ClubFormModal …_ |
| 22 | Fjern fra disse quizene og slett | Remove from those quizzes and delete |
| 23 | Importer fra CSV | Import from CSV |
| 24 | Forventede kolonner: | Expected columns: |
| 25 | (group og photoUrl er valgfrie) - "group" er det som passer til kategorien: lag, regissør, nasjonalitet, studio, hva som helst. Kategorien må være en av: | (group and photoUrl optional) - "group" is whatever fits the category: team, director, nationality, studio, anything. Category must be one of: |
| 26 | av | of <br>_også i AnswerTriage, BoardListToolbar, ImportEntriesModal, Pagination …_ |
| 27 | rad(er) ser gyldige ut og blir importert. | row(s) look valid and will be imported. |
| 28 | blir hoppet over. | will be skipped. |
| 29 | Importerer… ({0}/{1}) | Importing… ({0}/{1}) |
| 30 | Importer {0} emne(r) | Import {0} subject(s) |
| 31 | Filen ser ut til å være tom. | That file appears to be empty. |
| 32 | CSV trenger minst kolonnene "name" og "sport". | CSV needs at least "name" and "sport" columns. |
| 33 | Mangler navn | Missing name |
| 34 | Ugyldig kategori (må være en av: {0}) | Invalid category (must be one of: {0}) |
| 35 | Duplikat - finnes allerede | Duplicate - already exists |
| 36 | Duplikat - gjentatt i denne filen | Duplicate - repeated in this file |
| 37 | Ingen emner å laste ned for den kategorien. | No subjects to download for that category. |
| 38 | Importerte {0} av {1} - {2} mislyktes. | Imported {0} of {1} - {2} failed. |
| 39 | Importerte {0} emne(r). | Imported {0} subject(s). |
| 40 | Kunne ikke laste emner. | Could not load subjects. |
| 41 | Emnet er lagret. | Subject saved. |
| 42 | Emnet er slettet. | Subject deleted. |
| 43 | Kunne ikke slette emnet. | Could not delete that subject. |
| 44 | Emnet er fjernet fra disse quizene og slettet. | Subject removed from those quizzes and deleted. |

## AdminBullseyeView  ·  `/admin/bullseye`
_src/views/AdminBullseyeView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lag og administrer Bullseye-spørsmål - et måltall, og hver utøvers faktiske statistikkverdi for det. | Create and manage Bullseye questions - a target number, and every athlete's real stat value for it. |
| 2 | + Lag spørsmål | + Create question <br>_også i AdminTensionQuestionsView_ |
| 3 | Ingen Bullseye-spørsmål ennå. Lag ditt første her. | No Bullseye questions yet. Create your first one here. |
| 4 | Søk etter spørsmål på tittel, kategori eller statistikk… | Search questions by title, category or stat… |
| 5 | Ingen spørsmål samsvarer med søket ditt. | No questions match your search. |
| 6 | Ikke i Bullseye | Not in Bullseye |
| 7 | Automatisk utvalg | Auto pool <br>_også i AdminFiveOhOneView, AdminGridsView, AdminLineupsView_ |
| 8 | Kan utløpe | Can expire <br>_også i App, adminMenu, AdminExpiringContentView, AdminFiveOhOneView …_ |
| 9 | svar · " | answers · " |
| 10 | ⧉ Dupliser | ⧉ Duplicate <br>_også i AdminFlashbackView, AdminGridsView, AdminImposterView, AdminLineupsView …_ |
| 11 | Rediger spørsmål | Edit question <br>_også i QuestionFormModal, AdminTensionQuestionsView_ |
| 12 | Lag spørsmål | Create question <br>_også i AdminTensionQuestionsView_ |
| 13 | Tittel | Title <br>_også i AdminFiveOhOneView, AdminFlashbackView, AdminGridsView, AdminImposterView …_ |
| 14 | intern merkelapp, vises ikke for spillere | admin-only label, not shown to players <br>_også i AdminFlashbackView_ |
| 15 | f.eks. Målscorere i Premier League 2024/25 | e.g. Premier League 2024/25 goalscorers |
| 16 | velg en | choose one <br>_også i AthleteFormModal, ClubFormModal, QuestionFormModal, AdminGridsView …_ |
| 17 | Måltall | Target value |
| 18 | Resten av oppgaven | Rest of the prompt |
| 19 | mål i Premier League 2024/25 | goals in the Premier League 2024/25 |
| 20 | Spillere ser: | Players will see: |
| 21 | Grupper sifre (1 450 000) | Group digits (1 450 000) |
| 22 | Slå dette av for et tall som ikke er en telling - for eksempel et årstall, der gruppering ("1 798") ville blitt misforstått som en verdi i tusener. | Turn this off for a number that isn't a count - a year, for example, where grouping ("1 798") would misread as a value in the thousands. |
| 23 | Bruk alle emner i " | Use every subject in " <br>_også i AdminFiveOhOneView, AdminGridsView_ |
| 24 | " som utvalg | " as the pool <br>_også i AdminFiveOhOneView, AdminGridsView_ |
| 25 | Alle emner i denne kategorien kan gjettes automatisk, inkludert de som legges til senere - ingenting å importere på nytt. Alle som ikke er oppført under som svar, gir 0 hvis de velges. Du legger fortsatt til de med en faktisk statistikkverdi under. | Every subject in this category becomes guessable automatically, including ones added to it later - nothing to re-import. Anyone not listed below as an answer just resolves to 0 if picked. You still add the ones with a real stat value below. |
| 26 | Utelat fra Bullseye | Exclude from Bullseye |
| 27 | Bruk dette når et spørsmåls statistikkverdier er utdaterte - det slutter å tilbys i Bullseyes tilfeldige eller manuelle valg uten å bli slettet. | Use this once a question's stat values are outdated - it stops being offered to Bullseye's random or manual pick without deleting it. |
| 28 | f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current all-time top goalscorer" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 29 | Svar med en kjent verdi | Answers with a known value |
| 30 | Svar | Answers |
| 31 | alle andre i kategorien kan også gjettes, og gir 0 | everyone else in the category is guessable too, resolving to 0 |
| 32 | hver utøver en spiller kan nevne, med faktisk statistikkverdi | every athlete a player could name, with their real stat value |
| 33 | Importerer… | Importing… <br>_også i AdminFiveOhOneView, AdminGridsView, AdminLineupsView, AdminView_ |
| 34 | + Importer alle emner i "{0}" | + Import every subject in "{0}" <br>_også i AdminGridsView_ |
| 35 | + Importer fra CSV | + Import from CSV <br>_også i AdminFiveOhOneView_ |
| 36 | Laster… | Loading… <br>_også i LoadingSkeleton, LoadingState, OnlineBullseyeGame, OnlineFlashbackGame …_ |
| 37 | + Importer fra 501-quiz | + Import from 501 quiz |
| 38 | ⇩ Last ned CSV | ⇩ Download CSV <br>_også i AdminFiveOhOneView_ |
| 39 | CSV-format: én rad per svar, | CSV format: one row per answer, |
| 40 | . Emner og verdier fra en 501-quiz importeres på samme måte. Navn matches mot eksisterende emner i " | . A 501 quiz's subjects and values import the same way. Names are matched against existing subjects in " |
| 41 | "; alt som ikke matches hoppes over, slik at du kan legge til emnet først og importere på nytt. Hver rad her må fortsatt ha en verdi fylt inn før lagring. | "; anything unmatched is skipped so you can add that subject first and re-import. Every row here still needs a value filled in before saving. |
| 42 | Laster 501-quizer… | Loading 501 quizzes… |
| 43 | Ingen 501-quizer finnes ennå. | No 501 quizzes exist yet. |
| 44 | Velg en 501-quiz… | Choose a 501 quiz… |
| 45 | {0} emne¦{0} emner | {0} subject¦{0} subjects |
| 46 | Importer | Import <br>_også i ImportEntriesModal_ |
| 47 | navn ble ikke funnet i " | name(s) weren't found in " <br>_også i AdminFiveOhOneView_ |
| 48 | + Legg til som emner | + Add as subjects <br>_også i AdminFiveOhOneView_ |
| 49 | Lukk | Dismiss |
| 50 | Legg disse til som emner nå, eller rett en skrivefeil i kilden og importer på nytt. | Add these as subjects now, or fix a typo in the source and re-import. |
| 51 | Ingen svar lagt til ennå - søk over for å legge til emner med en faktisk statistikkverdi. | No answers added yet - search above to add subjects with a real stat value. |
| 52 | Finn noen som allerede er i denne listen… | Find someone already in this list… <br>_også i AdminFiveOhOneView_ |
| 53 | Ingen i denne listen samsvarer med " | Nobody in this list matches " <br>_også i AdminFiveOhOneView_ |
| 54 | Statistikkverdi | Stat value |
| 55 | ⧉ Dupliser som ny versjon | ⧉ Duplicate as new version <br>_også i AdminFlashbackView, AdminGridsView, AdminImposterView, AdminLineupsView …_ |
| 56 | Lagre spørsmål | Save question <br>_også i AdminTensionQuestionsView_ |
| 57 | Slette dette spørsmålet? | Delete this question? <br>_også i AdminTensionQuestionsView, AdminView_ |
| 58 | «{0}» fjernes for godt. | '{0}' will be permanently removed. <br>_også i AdminFlashbackView, AdminImposterView, AdminPenaltyShootoutsView, AdminTensionQuestionsView_ |
| 59 | Svar | Answers |
| 60 | Kunne ikke laste Bullseye-spørsmål. | Could not load Bullseye questions. |
| 61 | Importerte {0} emne(r) fra "{1}" ({2} var allerede i denne listen). Fyll inn statistikkverdien for hver, eller fjern de du ikke trenger. | Imported {0} subject(s) from "{1}" ({2} were already in this list). Fill in each one's stat value, or remove the ones you don't need. |
| 62 | Kunne ikke importere emner for den kategorien. | Could not import subjects for that category. <br>_også i AdminGridsView, AdminLineupsView_ |
| 63 | {0}: {1} svar lagt til, {2} oppdatert. | {0}: {1} answer(s) added, {2} updated. |
| 64 | {0} navn ble ikke funnet - se listen under. | {0} name(s) weren't found - see the list below. |
| 65 | Den CSV-filen hadde ingen gyldige "name,value"-rader å importere. | That CSV had no valid "name,value" rows to import. <br>_også i AdminFiveOhOneView_ |
| 66 | Kunne ikke lese CSV-filen. | Could not read that CSV file. <br>_også i AdminFiveOhOneView_ |
| 67 | Kunne ikke laste 501-quizer. | Could not load 501 quizzes. |
| 68 | "{0}" har ingen emner å importere. | "{0}" has no subjects to import. |
| 69 | Importert fra "{0}" | Imported from "{0}" |
| 70 | Kunne ikke importere fra den 501-quizen. | Could not import from that 501 quiz. |
| 71 | Kunne ikke laste spørsmålet. | Could not load that question. <br>_også i AdminTensionQuestionsView_ |
| 72 |  (oppdatert) | (updated) <br>_også i AdminFlashbackView, AdminGridsView, AdminImposterView, AdminLineupsView …_ |
| 73 | Du redigerer nå en ny duplikat - det opprinnelige spørsmålet er urørt. Husk å lagre denne kopien. | Now editing a new duplicate - the original question is untouched. Remember to save this copy. |
| 74 | Tittel, kategori, måltall og oppgave må fylles ut. | Title, category, target number, and prompt are all required. |
| 75 | Legg til minst 2 utøvere med en statistikkverdi. | Add at least 2 athletes with a stat value. |
| 76 | «{0}» mangler en statistikkverdi - fyll inn en eller fjern den raden. | '{0}' is missing a stat value - fill one in or remove that row. |
| 77 | Spørsmålet er lagret. | Question saved. <br>_også i AdminDailyQuizPreviewView, AdminTensionQuestionsView, AdminView_ |
| 78 | Kunne ikke lagre spørsmålet. | Could not save the question. <br>_også i QuestionFormModal, AdminTensionQuestionsView_ |
| 79 | Spørsmålet er slettet. | Question deleted. <br>_også i AdminDailyQuizPreviewView, AdminTensionQuestionsView, AdminView_ |
| 80 | Kunne ikke slette spørsmålet. | Could not delete that question. |

## AdminClubsView  ·  `/admin/clubs`
_src/views/AdminClubsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Klubber | Clubs <br>_også i App, adminMenu_ |
| 2 | Emblemer brukt som logohint på rutene i ukens grid. | Crests used as logo hints on weekly grid tiles. |
| 3 | + Legg til klubb | + Add club |
| 4 | Søk etter navn… | Search name… |
| 5 | Ingen klubber ennå. Legg til en her, og velg den som logohint når du lager et ukentlig grid. | No clubs yet. Add one here, then pick it as a logo hint when building a weekly grid. |
| 6 | Ingen klubber samsvarer med disse filtrene. | No clubs match those filters. |
| 7 | Farge | Color |
| 8 | Slette denne klubben? | Delete this club? |
| 9 | «{0}» fjernes. | '{0}' will be removed. |
| 10 | Kunne ikke laste klubber. | Could not load clubs. |
| 11 | Klubben er lagret. | Club saved. |
| 12 | Klubben er slettet. | Club deleted. |
| 13 | Kunne ikke slette klubben. | Could not delete that club. |

## AdminDailyQuizAnswersView  ·  `/admin/daily-quiz-answers`
_src/views/AdminDailyQuizAnswersView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Rett svar | Grade answers <br>_også i adminMenu_ |
| 2 | Alt er lagret | Everything is saved |
| 3 | {0} endringer lagres snart…¦{0} endringer lagres snart… | {0} change will be saved shortly…¦{0} changes will be saved shortly… |
| 4 | Lagre nå | Save now |
| 5 | Kunne ikke lagre | Couldn't save |
| 6 | Prøv igjen | Try again <br>_også i BullseyeGame, FlashbackGame, ImposterGame, MultiplayerGridGame …_ |
| 7 | Svar | Answers |
| 8 | Klager | Complaints <br>_også i AdminAdventPanel_ |
| 9 | Gjennomgå per spiller | Review per player |
| 10 | svar venter | answers waiting |
| 11 | ulike å ta stilling til | different ones to decide |
| 12 | ser ut som skrivefeil | looks like a typo <br>_også i AnswerTriage_ |
| 13 | Start hurtigretting | Start quick grading |
| 14 | Godta skrivefeil ({0}) | Accept typos ({0}) |
| 15 | Hurtigretting viser ett svar om gangen - bruk tastene R (riktig) og F (feil). Eller huk av flere i listen under og rett dem samlet. | Quick grading shows one answer at a time - use the keys R (correct) and F (wrong). Or tick several in the list below and grade them together. |
| 16 | Husk valget | Remember the choice <br>_også i AnswerTriage_ |
| 17 | - samme svar rettes automatisk neste gang | - the same answer is graded automatically next time |
| 18 | Vis også avgjorte | Also show decided |
| 19 | Alt er rettet | Everything is graded |
| 20 | Ingen svar venter på gjennomgang. | No answers are waiting for review. <br>_også i AnswerTriage_ |
| 21 | Velg alle ventende | Select all waiting |
| 22 | Riktig svar: | Correct answer: <br>_også i AnswerTriage_ |
| 23 | Skrivefeil ({0}) | Typos ({0}) |
| 24 | {0} svar markert som feil | {0} answers marked wrong |
| 25 | Resten er feil ({0}) | The rest are wrong ({0}) |
| 26 | skrivefeil? | typo? |
| 27 | Husket fra før - rettes automatisk | Remembered from before - graded automatically |
| 28 | husket | remembered |
| 29 | Riktig | Correct <br>_også i AnswerTriage_ |
| 30 | Feil | Wrong <br>_også i AnswerTriage_ |
| 31 | Ingen klager | No complaints |
| 32 | Ingen spillere venter på ny vurdering. | No players are waiting for another look. |
| 33 | Spillerens svar: | Player's answer: |
| 34 | Godta svaret | Accept the answer |
| 35 | også for alle som skrev det samme, og husk det | also for everyone who wrote the same, and remember it |
| 36 | Kort begrunnelse til spilleren (valgfritt) | Short reason for the player (optional) |
| 37 | Avslå | Decline <br>_også i CookieConsentBanner_ |
| 38 | Angre | Undo <br>_også i AnswerTriage_ |
| 39 | {0} valgt | {0} selected |
| 40 | Fjern valg | Clear selection |
| 41 | venter | waiting <br>_også i LeagueSeasonGrid_ |
| 42 | riktig | correct <br>_også i AdminImposterView_ |
| 43 | feil | wrong <br>_også i GridBattlePreview, XiBattlePreview_ |
| 44 | delvis | partly |
| 45 | {0} svar markert som riktig | {0} answers marked correct |
| 46 | {0} skrivefeil godtatt | {0} typos accepted |
| 47 | Kunne ikke laste klagene. | Couldn't load the complaints. |
| 48 | Det gikk ikke - prøv igjen. | That didn't work - try again. |
| 49 | Godtatt - {0} svar rettet. | Accepted - {0} answers graded. |
| 50 | Klagen er avslått. | The complaint has been turned down. |
| 51 | rettet automatisk | graded automatically |
| 52 | husket regel | remembered rule |
| 53 | rettet av admin | graded by an admin |

## AdminDailyQuizAttemptView  ·  `/admin/daily-quiz-review/:id`
_src/views/AdminDailyQuizAttemptView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Gjennomgang av dagens quiz | Daily quiz review <br>_også i AdminDailyQuizDayView, AdminDailyQuizReviewView_ |
| 2 | Spillere denne dagen | This day's players |
| 3 | Spørsmål | Questions |
| 4 | Toppliste | Leaderboard <br>_også i DailyQuizScoreboardModal, useBoardLeaderboard, AdminDailyQuizReviewView, AdventView …_ |
| 5 | til gjennomgang | to review <br>_også i AdminDailyQuizDayView, AdminDailyQuizReviewView_ |
| 6 | Årstall | Year <br>_også i DailyQuizPlayView_ |
| 7 | Svaret deres | Their answer |
| 8 | (tomt) | (blank) <br>_også i DailyQuizPlayView_ |
| 9 | Riktig svar | Correct answer |
| 10 | Avgjørelse | Decision |
| 11 | Riktig | Correct |
| 12 | Feil | Incorrect |
| 13 | Poeng for årstallet | Points for the year |
| 14 | {0} poeng¦{0} poeng | {0} point¦{0} points <br>_også i DailyQuizWeeklyPanel, DailyQuizPlayView, LeagueView_ |
| 15 | Rettet automatisk | Graded automatically |
| 16 | +{0} poeng¦+{0} poeng | +{0} point¦+{0} points |
| 17 | Riktig | Correct |
| 18 | 0 poeng | 0 points |
| 19 | Feil | Incorrect |
| 20 | Trenger en avgjørelse | Needs a decision |
| 21 | Alle svarene til | All of |
| 22 | er avgjort - du kan fortsatt endre hvilke som helst av dem over. | 's answers have been decided - you can still change any of them above. |
| 23 | Spørsmål - {0} | Questions - {0} <br>_også i AdminDailyQuizDayView, AdminDailyQuizReviewView_ |
| 24 | Toppliste - {0} | Leaderboard - {0} <br>_også i useBoardLeaderboard, AdminDailyQuizReviewView_ |
| 25 | Kunne ikke laste svarene til denne spilleren. | Could not load this player's answers. |
| 26 | Markert som riktig. | Marked correct. |
| 27 | Markert som feil. | Marked incorrect. |
| 28 | Kunne ikke oppdatere svaret. | Could not update that answer. |
| 29 | Satt til {0} poeng.¦Satt til {0} poeng. | Set to {0} point.¦Set to {0} points. |

## AdminDailyQuizDayView  ·  `/admin/daily-quiz-day/:id`
_src/views/AdminDailyQuizDayView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmål | Questions |
| 2 | Spillere | Players <br>_også i RoomPlayersModal, AdminDailyQuizReviewView_ |
| 3 | Alle som sendte inn quizen denne dagen, inkludert spillere der alle svarene er avgjort. Åpne en for å gjennomgå eller endre en avgjørelse. | Everyone who submitted this day's quiz, including players whose answers have all been decided. Open one to review or change a decision. |
| 4 | Søk etter spiller… | Search for a player… |
| 5 | Søk etter spiller | Search for a player <br>_også i AdminAdventPanel_ |
| 6 | Vis spillere | Show players |
| 7 | Alle | All |
| 8 | Venter | Waiting |
| 9 | Ferdig | Done <br>_også i PenaltyShootoutGame_ |
| 10 | Ingen innsendinger ennå | No submissions yet |
| 11 | Ingen har sendt inn denne quizen ennå. | Nobody has submitted this quiz yet. |
| 12 | Ingen treff | No matches <br>_også i OnlineTensionGame, TensionAnswerModal_ |
| 13 | Ingen spillere passer søket eller filteret. | No players match the search or filter. |
| 14 | Alle svar er avgjort | All answers decided |
| 15 | Venter på gjennomgang | Waiting for review |
| 16 | Kunne ikke laste spillerne for denne dagen. | Could not load this day's players. |

## AdminDailyQuizPreviewView  ·  `/admin/daily-quiz-preview`
_src/views/AdminDailyQuizPreviewView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning | Preview <br>_også i BullseyePreview, FiveOhOnePreview, FlashbackPreview, GridBattlePreview …_ |
| 2 | Morgendagens quiz | Tomorrow's quiz <br>_også i App, adminMenu, AdminDashboardView_ |
| 3 | {0} - dette er quizen spillerne får i morgen. Se gjennom spørsmålene, bytt ut de som ikke passer, eller utelat en hel type for dagen. | {0} - this is the quiz players get tomorrow. Look through the questions, swap the ones that don't fit, or leave out a whole type for the day. |
| 4 | Aktuelle spørsmål | Topical questions |
| 5 | Nytt aktuelt spørsmål | New topical question |
| 6 | Spørsmål om noe som nettopp har skjedd. De venter i køen, og hver nye daglige quiz tar med opptil {0} av dem - de eldste først - til de går ut på dato. Morgendagens quiz er allerede laget, så vil du ha et med i morgen: bruk «Skriv nytt» eller «Velg selv» på et spørsmål under. | Questions about something that just happened. They wait in the queue, and each new daily quiz takes up to {0} of them - oldest first - until they expire. Tomorrow's quiz is already made, so to get one in tomorrow, use “Write new” or “Pick yourself” on a question below. |
| 7 | Svar | Answer <br>_også i AdminDailyQuizQuestionsModal_ |
| 8 | Køen er tom. | The queue is empty. |
| 9 | Brukte og utløpte ({0}) | Used and expired ({0}) |
| 10 | Utelatt i morgen | Left out tomorrow |
| 11 | Spørsmål av en utelatt type trekkes ikke - de som allerede er med byttes ut med andre. | Questions of a left-out type are not drawn - any already in the quiz are swapped for others. |
| 12 | Merkelapp | Label |
| 13 | Kategori | Category |
| 14 | Fjern | Remove <br>_også i QuestionCard, RoomPlayersModal, LeagueView_ |
| 15 | Ingenting er utelatt. | Nothing is left out. |
| 16 | Type | Type |
| 17 | Velg | Choose <br>_også i BullseyeView, ImposterView, MultiplayerGridView, StartingXiBattleView_ |
| 18 | Velg... | Choose... |
| 19 | Utelat i morgen | Leave out tomorrow |
| 20 | Kategorier de siste dagene | Categories in recent days |
| 21 | Antall spørsmål per kategori. Bruk dette til å se om en type kommer for ofte. | Number of questions per category. Use this to see whether a type comes up too often. |
| 22 | I morgen | Tomorrow <br>_også i LeagueSeasonForm, AdventView_ |
| 23 | I dag | Today <br>_også i DailyQuizHeroPages, LeagueMyMatches, LeagueSeasonForm, adminMenu …_ |
| 24 | Utelat | Leave out |
| 25 | Aktuelt | Topical |
| 26 | Logo-plassen | Logo slot |
| 27 | År-plassen | Year slot |
| 28 | Utelatt type - fant ingen erstatning | Left-out type - no replacement found |
| 29 | Brukt sist {0} | Last used {0} |
| 30 | Bytt ut | Swap |
| 31 | Velg selv | Pick my own <br>_også i BullseyeView, ImposterView, MultiplayerGridView, PenaltyShootoutView …_ |
| 32 | Skriv nytt | Write new |
| 33 | Ingen flere «{0}» | No more «{0}» |
| 34 | Velg et nytt spørsmål | Choose a new question |
| 35 | Erstatter spørsmål {0}: «{1}» | Replacing question {0}: «{1}» |
| 36 | Søk i spørsmål, svar eller kategori... | Search questions, answers or categories... |
| 37 | Vis | Show |
| 38 | Ingen treff. | No matches. |
| 39 | Lukk | Close <br>_også i AdminDailyQuizQuestionsModal_ |
| 40 | Sett inn i morgen | Put in tomorrow |
| 41 | Lagre | Save |
| 42 | Alle | All |
| 43 | Aktuelle | Topical |
| 44 | Ikke brukt på lenge | Not used lately |
| 45 | Kunne ikke hente morgendagens quiz. | Could not load tomorrow's quiz. |
| 46 | Kunne ikke lagre endringen. | Could not save the change. |
| 47 | Rediger aktuelt spørsmål | Edit topical question |
| 48 | Skriv et nytt aktuelt spørsmål | Write a new topical question |
| 49 | Spørsmålet er satt inn i morgendagens quiz. | The question is in tomorrow's quiz. |
| 50 | Lagt i køen. | Added to the queue. |
| 51 | Slette «{0}»? | Delete “{0}”? |
| 52 | Kunne ikke slette spørsmålet. | Couldn't delete the question. |
| 53 | Siste dag i morgen | Last day tomorrow |
| 54 | Går ut om 1 dag | Expires in 1 day |
| 55 | Går ut om {0} dager | Expires in {0} days |
| 56 | Gikk ut {0} uten å bli brukt | Expired {0} without being used |
| 57 | I morgendagens quiz | In tomorrow's quiz |
| 58 | Brukt {0} | Used {0} |
| 59 | Spørsmålet er byttet ut. | The question was swapped. |
| 60 | «{0}» er utelatt i morgen. | «{0}» is left out tomorrow. |
| 61 | Spørsmålet er byttet. | The question was changed. |
| 62 | Kunne ikke åpne spørsmålet. | Could not open the question. |

## AdminDailyQuizReviewView  ·  `/admin/daily-quiz-review`
_src/views/AdminDailyQuizReviewView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Svar som ikke var et nøyaktig treff trenger en avgjørelse - åpne en spiller for å gjennomgå svarene deres. | Answers that weren't an exact match need a decision - open a player to review theirs. |
| 2 | Raskere: rett svar per svar | Faster: grade answer by answer |
| 3 | Hvert ulike svar vises én gang og rettes for alle som skrev det. Her ligger også klagene fra spillerne. | Each different answer is shown once and graded for everyone who wrote it. The players' complaints are here too. |
| 4 | Venter på gjennomgang | Waiting for review |
| 5 | Alt er gjennomgått | All caught up |
| 6 | Ingenting venter på gjennomgang. | Nothing is waiting for review. |
| 7 | Dager | Days <br>_også i LeagueView_ |
| 8 | åpne en dag for å se hvem som spilte og rette en avgjørelse - quizer fjernes når de er 7 dager gamle | open a day to see who played and fix a decision - quizzes are removed once they're 7 days old |
| 9 | Ingen daglige quizer ennå. | No daily quizzes yet. |
| 10 | Spørsmål | Questions |
| 11 | Kunne ikke laste ventende svar. | Could not load pending answers. |

## AdminDashboardView  ·  `/admin/dashboard`
_src/views/AdminDashboardView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Oppdaterer… | Refreshing… |
| 2 | Oppdater | Refresh |
| 3 | Kunne ikke hente oversikten. | Couldn't load the overview. |
| 4 | Gjøremål | To do |
| 5 | {0} ting venter på deg¦{0} ting venter på deg | {0} thing is waiting for you¦{0} things are waiting for you |
| 6 | Alt er gjort - godt jobbet! | All done - nice work! |
| 7 | Dagens quiz | Today's quiz |
| 8 | Snittscore i dag | Average score today |
| 9 | Snittscore {0} prosent | Average score {0} percent |
| 10 | {0} spiller i dag¦{0} spillere i dag | {0} player today¦{0} players today |
| 11 | Spillere på dagens quiz | Players on the daily quiz |
| 12 | Siste 14 dager | Last 14 days |
| 13 | {0} totalt | {0} in total |
| 14 | Graf over spillere de siste 14 dagene | Chart of players over the last 14 days |
| 15 | God morgen | Good morning |
| 16 | God dag | Good afternoon |
| 17 | God kveld | Good evening |
| 18 | Spillere i dag | Players today |
| 19 | fra i går | from yesterday |
| 20 | Aktive denne uka | Active this week |
| 21 | Nye brukere | New users |
| 22 | siste 7 dager | last 7 days |
| 23 | Brukere totalt | Users in total |
| 24 | Rett svar i dagens quiz | Mark answers in today's quiz |
| 25 | Alle svar er rettet | All answers are marked |
| 26 | {0} svar venter¦{0} svar venter | {0} answer waiting¦{0} answers waiting |
| 27 | {0} klage¦{0} klager | {0} complaint¦{0} complaints <br>_også i AdminAdventPanel_ |
| 28 | Ingenting venter | Nothing waiting |
| 29 | Laget - du kan se over og bytte spørsmål | Made - you can look it over and swap questions |
| 30 | Ikke laget ennå - åpne for å lage og se over den | Not made yet - open it to make and look it over |
| 31 | {0} vil endre svar¦{0} vil endre svar | {0} wants to change answers¦{0} want to change answers |
| 32 | {0} luke å godkjenne¦{0} luker å godkjenne | {0} door to approve¦{0} doors to approve |
| 33 | luke {0} (i dag) er ikke fylt ut | door {0} (today) isn't filled in |
| 34 | luke {0} (i morgen) er ikke fylt ut | door {0} (tomorrow) isn't filled in |
| 35 | Julekalender | Advent calendar <br>_også i App, AdminAdventPanel, AdventAdminGate, AdventBanner …_ |
| 36 | Luke {0} er klar for i morgen | Door {0} is ready for tomorrow |
| 37 | Alt er i orden | All in order |
| 38 | Innsendte spørsmål | User submissions <br>_også i App, adminMenu_ |
| 39 | Venter på godkjenning | Waiting for approval |
| 40 | Rapporter | Reports <br>_også i App, adminMenu, AdminReportsView_ |
| 41 | Spillere har meldt fra om feil | Players have reported mistakes |

## AdminDuplicateSubjectsView  ·  `/admin/duplicate-subjects`
_src/views/AdminDuplicateSubjectsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Dupliserte emner | Duplicate subjects <br>_også i App, adminMenu_ |
| 2 | Emner som kan være samme person registrert flere ganger - samme navn når spesialtegn normaliseres, et navn som er noen få tegn unna, eller én oppføring som bare er et etternavn. Dette er bare en gjennomgangsliste - ingenting slås sammen eller slettes automatisk. | Subjects that may be the same person entered more than once - same name once special letters are normalized, a name that's a few characters off, or one entry that's just a last name. This is a review list only - nothing is merged or deleted automatically. |
| 3 | Administrer emner → | Manage subjects → |
| 4 | Samsvarstype | Match type |
| 5 | hvor like navn må være for å regnes som duplikat | how close names need to be to count as a duplicate |
| 6 | Samme navn (aksenter/spesialtegn ignoreres, pluss bare etternavn) | Same name (accents/special letters ignored, plus last-name-only) |
| 7 | 1 tegn forskjell | 1 character different |
| 8 | 2 tegn forskjell | 2 characters different |
| 9 | 3 tegn forskjell | 3 characters different |
| 10 | Skanner… | Scanning… |
| 11 | Skann | Scan |
| 12 | Velg en kategori og samsvarstype, og trykk deretter Skann. | Choose a category and match type, then hit Scan. |
| 13 | Ingen sannsynlige duplikater funnet. Fint og ryddig! | No likely duplicates found. Nice and tidy! |
| 14 | Uten kategori | Uncategorized <br>_også i AdminExpiringContentView, AdminTensionQuestionsView_ |
| 15 | Ingen lag satt | No team set |
| 16 | Kunne ikke skanne etter dupliserte emner. | Could not scan for duplicate subjects. |

## AdminExpiringContentView  ·  `/admin/expiring-content`
_src/views/AdminExpiringContentView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Hvert quizbrett på tvers av alle spillene som er merket som å inneholde et tidssensitivt faktum (f.eks. «nåværende all-time toppscorer») - bruk dette til å sjekke dem jevnlig. Merk et brett som «Kan utløpe» fra sin egen redigeringsskjerm på hvert spills administrasjonsside. | Every quiz board across all the games that's been flagged as containing a time-sensitive fact (e.g. "current all-time top scorer") - use this to periodically recheck them. Flag a board as "Can expire" from its own edit screen in each game's admin page. |
| 2 | Ingenting er merket som «Kan utløpe» ennå. | Nothing flagged as "Can expire" yet. |
| 3 | Sist oppdatert | Last updated |
| 4 | Åpne i | Open in |
| 5 | Ukentlige grids | Weekly grids <br>_også i App, adminMenu, AdminGridsView_ |
| 6 | Kunne ikke laste innhold som kan utløpe på tvers av spillene. | Could not load "can expire" content across the games. |

## AdminFiveOhOneView  ·  `/admin/501`
_src/views/AdminFiveOhOneView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | 501-kategorier | 501 categories |
| 2 | + Ny kategori | + New category |
| 3 | Hver kategori er et rangert sett med navn og tall - f.eks. "Premier League-kamper". | Each category is a ranked set of names and numbers - e.g. "Premier League appearances". |
| 4 | Ingen kategorier ennå - lag den første. | No categories yet - create the first one. |
| 5 | Søk etter kategorier på tittel eller beskrivelse… | Search categories by title or description… |
| 6 | Ingen kategorier samsvarer med søket ditt. | No categories match your search. |
| 7 | oppføringer | entries <br>_også i ImportEntriesModal, FiveOhOneView_ |
| 8 | Rediger kategori | Edit category <br>_også i AdminTensionCategoriesView_ |
| 9 | Ny kategori | New category <br>_også i AdminGridCategoriesView_ |
| 10 | f.eks. Premier League-kamper | e.g. Premier League appearances |
| 11 | Beskrivelse | Description <br>_også i AdminGridsView, AdminImposterView_ |
| 12 | valgfri smakstekst | optional flavor text |
| 13 | Vises for spillerne før de velger denne kategorien | Shown to players before they pick this category |
| 14 | Emnekategori | Subjects category |
| 15 | valgfritt - lar CSV-importerte navn sjekkes mot emnene i denne kategorien | optional - lets CSV-imported names be checked against this category's subjects |
| 16 | f.eks. "land etter nåværende folketall" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "countries by current population" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 17 | Alle emner i " | Every subject in " |
| 18 | " kan også kastes, inkludert de som legges til senere - ingenting å importere på nytt. Alle som ikke er oppført under med en faktisk utsjekkverdi, gir 0 når de kastes. Du legger fortsatt til de som er verdt en faktisk verdi under. | " becomes throwable too, including ones added to it later - nothing to re-import. Anyone not listed below with a real checkout value just throws for 0. You still add the ones worth a real value below. |
| 19 | Sjekk navn mot emner | Check names against subjects |
| 20 | CSV-format: én rad per oppføring, | CSV format: one row per entry, |
| 21 | . Legger til (eller oppdaterer) det som står under, erstatter det ikke. | . Adds to (or updates) what's below, doesn't replace it. |
| 22 | Lukk | Dismiss |
| 23 | Disse oppføringene er uansett allerede i listen under - dette tilbyr bare å legge dem til i " | These entries are already in the list below either way - this just offers to add them to " |
| 24 | " også, slik at andre spill kan finne dem som emner. | " too, so other games can find them as subjects. |
| 25 | Oppføringer | Entries <br>_også i AdminGridsView_ |
| 26 | totalt | total <br>_også i Pagination_ |
| 27 | Ingen oppføringer ennå - importer en CSV over, eller legg til én om gangen under. | No entries yet - import a CSV above, or add one at a time below. |
| 28 | Koblet til et emne | Linked to a subject |
| 29 | ✓ Emne | ✓ Subject |
| 30 | Verdi | Value <br>_også i AdminGridsView_ |
| 31 | + Legg til en manuelt | + Add one manually |
| 32 | Lagre kategori | Save category |
| 33 | Slette denne kategorien? | Delete this category? <br>_også i AdminGridCategoriesView, AdminTensionCategoriesView_ |
| 34 | «{0}» og alle {1} oppføringene fjernes. | '{0}' and all {1} entries will be removed. |
| 35 | Sletter… | Deleting… <br>_også i DeleteAccountModal_ |
| 36 | Kunne ikke laste kategorier. | Could not load categories. <br>_også i AdminGridCategoriesView, AdminTensionCategoriesView, FiveOhOneView_ |
| 37 | Kunne ikke laste kategorien. | Could not load that category. <br>_også i AdminTensionCategoriesView, FiveOhOneView_ |
| 38 | {0}: {1} oppføring(er) lagt til, {2} oppdatert. | {0}: {1} entry(ies) added, {2} updated. |
| 39 | {0} navn er ikke emner i "{1}" ennå. | {0} name(s) aren't subjects in "{1}" yet. |
| 40 | Alle oppføringer er allerede emner. | Every entry is already a subject. |
| 41 | Kunne ikke sjekke oppføringer mot emner. | Could not check entries against subjects. |
| 42 | Gi denne kategorien en tittel. | Give this category a title. |
| 43 | Legg til minst én oppføring. | Add at least one entry. |
| 44 | Kategorien er oppdatert. | Category updated. |
| 45 | Kategorien er opprettet. | Category created. |
| 46 | Kunne ikke lagre kategorien. | Could not save that category. |
| 47 | Kategorien er slettet. | Category deleted. <br>_også i AdminGridCategoriesView, AdminTensionCategoriesView_ |
| 48 | Kunne ikke slette kategorien. | Could not delete that category. <br>_også i AdminGridCategoriesView, AdminTensionCategoriesView_ |

## AdminFlashbackView  ·  `/admin/flashback`
_src/views/AdminFlashbackView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lag og administrer Flashback-år - et hemmelig år, pluss opptil 5 hint om det, ordnet fra vanskeligst til lettest. | Create and manage Flashback years - a secret year, plus up to 5 clues about it, ordered hardest to easiest. |
| 2 | + Lag år | + Create year |
| 3 | Ingen Flashback-år ennå. Lag ditt første her. | No Flashback years yet. Create your first one here. |
| 4 | Søk etter år på tittel eller årstall… | Search years by title or year… |
| 5 | Ingen år samsvarer med søket ditt. | No years match your search. |
| 6 | Ikke i Flashback | Not in Flashback |
| 7 | {0} hint¦{0} hint | {0} hint¦{0} hints |
| 8 | Rediger år | Edit year |
| 9 | Lag år | Create year |
| 10 | f.eks. Månelandingen | e.g. Moon landing |
| 11 | År | Year |
| 12 | det spillerne gjetter | what players are guessing |
| 13 | Utelat fra Flashback | Exclude from Flashback |
| 14 | Bruk dette når et års hint er utdaterte eller feil - det slutter å tilbys i Flashbacks tilfeldige valg uten å bli slettet. | Use this once a year's clues are outdated or wrong - it stops being offered to Flashback's random pick without deleting it. |
| 15 | f.eks. "nåværende rekordholder" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current record holder" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 16 | Hint | Hints |
| 17 | opptil 5, ordnet fra vanskeligst til lettest - endre rekkefølge med pilene | up to 5, ordered hardest to easiest - reorder with the arrows |
| 18 | Ingen hint lagt til ennå - legg til det første (vanskeligste) under. | No hints added yet - add the first (hardest) one below. |
| 19 | Flytt opp | Move up <br>_også i QuestionCard, AdminPenaltyShootoutsView_ |
| 20 | Flytt ned | Move down <br>_også i QuestionCard, AdminPenaltyShootoutsView_ |
| 21 | + Legg til hint | + Add hint |
| 22 | Lagre år | Save year |
| 23 | Slette dette året? | Delete this year? |
| 24 | Kunne ikke laste Flashback-år. | Could not load Flashback years. |
| 25 | Kunne ikke laste året. | Could not load that year. |
| 26 | Du redigerer nå en ny duplikat - det opprinnelige året er urørt. Husk å lagre denne kopien. | Now editing a new duplicate - the original year is untouched. Remember to save this copy. |
| 27 | Tittel og år må fylles ut. | Title and year are both required. |
| 28 | Legg til minst 1 hint. | Add at least 1 hint. |
| 29 | Et år kan ha høyst 5 hint. | A year can have at most 5 hints. |
| 30 | Året er lagret. | Year saved. |
| 31 | Kunne ikke lagre dette året. | Could not save this year. |
| 32 | Året er slettet. | Year deleted. |
| 33 | Kunne ikke slette året. | Could not delete that year. |

## AdminGridCategoriesView  ·  `/admin/grid-categories`
_src/views/AdminGridCategoriesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Grid-kategorier | Grid categories |
| 2 | Listen over kategorier som er tilgjengelige når du lager emner, klubber, grids og utvalg - ikke lenger begrenset til bare fotball og sykling. Å gi en kategori nytt navn her oppdaterer automatisk alle emner, klubber, grids og utvalg som allerede bruker den. Hver kategori har også sitt eget «grupperings»-ord - «Team» for en sport, «Continent» for land, «Label» for artister - brukt til funksjonen for å legge til en hel gruppe og vist ved siden av hvert emne. | The list of categories available when creating subjects, clubs, grids, and pools - no longer limited to just Football and Cycling. Renaming a category here automatically updates every subject, club, grid, and pool that already uses it. Each category also has its own "grouping" word - "Team" for a sport, "Continent" for countries, "Label" for artists - used for the bulk-add-a-group feature and shown next to each subject. |
| 3 | f.eks. Land etter folketall | e.g. Countries by population |
| 4 | Grupperingsord | Grouping word |
| 5 | valgfritt, standard er «Team» | optional, defaults to "Team" |
| 6 | f.eks. Kontinent | e.g. Continent |
| 7 | Ingen kategorier ennå - legg til din første over. | No categories yet - add your first one above. |
| 8 | Grupperingsord, f.eks. Lag | Grouping word, e.g. Team |
| 9 | Grupperingsord: | Grouping word: |
| 10 | Lagre | Save <br>_også i AthleteFormModal, ClubFormModal, QuestionFormModal, AdminQuestionLabelsView …_ |
| 11 | Gi nytt navn | Rename <br>_også i AdminQuestionLabelsView_ |
| 12 | «{0}» fjernes. Hvis et emne, en klubb, et grid eller et utvalg fortsatt bruker den, blokkeres dette til du har flyttet dem først. | '{0}' will be removed. If any subject, club, grid, or pool still uses it, this will be blocked until you reassign them first. |
| 13 | Kategorien er lagt til. | Category added. |
| 14 | Kunne ikke legge til kategorien. | Could not add that category. |
| 15 | Kategorien er oppdatert - endringene er brukt overalt den allerede ble brukt. | Category updated - changes applied everywhere it was already used. |
| 16 | Kunne ikke oppdatere kategorien. | Could not update that category. |

## AdminGridsView  ·  `/admin/grids`
_src/views/AdminGridsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lag og administrer de ukentlige gjette-grid-utfordringene. | Create and manage the weekly guessing-grid challenges. |
| 2 | Administrer klubber → | Manage clubs → |
| 3 | + Lag grid | + Create grid |
| 4 | Ingen grids ennå. Legg til noen emner på siden Emner, og lag ditt første grid her. | No grids yet. Add a few subjects on the Subjects page, then create your first grid here. |
| 5 | Søk etter grids på tittel eller kategori… | Search grids by title or category… |
| 6 | Ingen grids samsvarer med søket ditt. | No grids match your search. |
| 7 | Ikke i Grid Battle | Not in Grid Battle |
| 8 | oppføringer · | entries · |
| 9 | {0} liv¦{0} liv | {0} life¦{0} lives <br>_også i AdminLineupsView, AdminPenaltyShootoutsView_ |
| 10 | · uke | · week of <br>_også i AdminLineupsView_ |
| 11 | Rediger grid | Edit grid |
| 12 | Lag grid | Create grid |
| 13 | f.eks. Tottenham-spillere med 10+ mål | e.g. Tottenham 10+ goal scorers |
| 14 | Tema / instruksjoner | Theme / instructions |
| 15 | Nevn hver Tottenham-spiller med mer enn 10 mål. | Name every Tottenham player with more than 10 goals. |
| 16 | Startdato for uken | Week start date <br>_også i AdminLineupsView_ |
| 17 | ' bruker allerede denne uken. | ' already uses this week. <br>_også i AdminLineupsView_ |
| 18 | Maks liv | Max strikes <br>_også i AdminLineupsView, AdminPenaltyShootoutsView_ |
| 19 | Rekkefølge på rutene | Tile order |
| 20 | hvordan rutene sorteres, eller om de rangeres i det hele tatt | how tiles are sorted, or whether they're ranked at all |
| 21 | Høyest først | Highest first |
| 22 | (mål, kamper…) | (goals, appearances…) |
| 23 | Lavest først | Lowest first |
| 24 | (sluttplassering…) | (finishing position…) |
| 25 | Ingen rangering | No ranking |
| 26 | (bildet er hintet, om ruten ikke viser en logo) | (the image is the hint, unless the tile shows a logo) |
| 27 | Utelat fra Grid Battle | Exclude from Grid Battle |
| 28 | Bruk dette når et grids tropp er utdatert (f.eks. en spiller passerte en statistikkgrense) - det forblir helt intakt for alle som allerede har spilt det, og vises fortsatt i det vanlige arkivet for Ukens grid, men slutter å tilbys i Grid Battles tilfeldige eller manuelle valg. Dupliser det først for å lage en oppdatert versjon med samme innhold å redigere. | Use this once a grid's roster is outdated (e.g. a player crossed a stat threshold) - it stays fully intact for anyone who already played it, and still shows in the regular Weekly Grid archive, but stops being offered to Grid Battle's random or manual pick. Duplicate it first to create an updated version with the same content to edit. |
| 29 | f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current all-time top goalscorer" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 30 | Rutehint | Tile hint |
| 31 | det en spiller ser før den gjetter denne oppføringen | what a player sees before guessing this entry |
| 32 | (det vanlige, for grids uten rangering) | (the usual, for unranked grids) |
| 33 | (et sitat vist som hint - for bøker osv.) | (a quote shown as the hint - for books, etc.) |
| 34 | Tilpass hele bildet i hver rute | Fit the whole image in each tile <br>_også i AdminImposterView_ |
| 35 | For flagg og logoer i full ramme - viser hele bildet med litt luft i stedet for å beskjære det til å fylle ruten. La stå av for portrettbilder. | For flags and full-frame logos - shows the entire image with a little padding instead of cropping it to fill the square. Leave off for portrait photos. <br>_også i AdminImposterView_ |
| 36 | Alle emner i denne kategorien kan gjettes automatisk, inkludert de som legges til senere - ingenting å importere på nytt. Du velger fortsatt hvilke som er de riktige svarene under. | Every subject in this category becomes guessable automatically, including ones added to it later - nothing to re-import. You still pick which ones are the correct answers below. |
| 37 | Riktige svar | Correct answers |
| 38 | Kandidatutvalg | Candidate pool <br>_også i AdminLineupsView_ |
| 39 | søk for å markere et emne som riktig svar | search to mark a subject as a correct answer |
| 40 | alle som kan gjettes i dette gridet - riktige og avledere | everyone guessable in this grid - correct and decoy |
| 41 | Søk etter emner å markere som riktig svar… | Search subjects to mark as a correct answer… |
| 42 | ...eller importer fra et lagret utvalg | ...or import from a saved pool <br>_også i AdminLineupsView_ |
| 43 | Velg et utvalg… | Choose a pool… <br>_også i AdminLineupsView_ |
| 44 | + Importer utvalg | + Import pool <br>_også i AdminLineupsView_ |
| 45 | Ingen riktige svar markert ennå - søk over. | No correct answers marked yet - search above. |
| 46 | Ingen emner lagt til ennå - søk over, eller importer et lagret utvalg. | No subjects added yet - search above, or import a saved pool. <br>_også i AdminLineupsView_ |
| 47 | Finn noen som allerede er i dette utvalget… | Find someone already in this pool… |
| 48 | Ingen i dette utvalget samsvarer med " | Nobody in this pool matches " |
| 49 | Etikett (valgfritt, f.eks. FW) | Label (optional, e.g. FW) |
| 50 | Ingen logo | No logo <br>_også i AdminImposterView_ |
| 51 | Bruk emnets eget bilde | Use this subject's own photo |
| 52 | Standardbilde | Default photo <br>_også i AdminImposterView_ |
| 53 | Bilde uten tittel | Untitled photo <br>_også i AdminImposterView_ |
| 54 | Første beskrivelse | First description |
| 55 | Vis logo | Show logo |
| 56 | Forhåndsvisning ( | Preview ( <br>_også i AdminLineupsView_ |
| 57 | ruter) | tiles) |
| 58 | Lagre grid | Save grid |
| 59 | Grid uten tittel | Untitled grid |
| 60 | Lukk | Close |
| 61 | Alt vist avslørt, for en rask sjekk av at hint, logoer og bilder ser riktige ut. | Everything shown revealed, for a quick check that hints, logos, and photos look right. |
| 62 | Ingen ruter markert som «riktig» ennå - huk av ved en kandidat over. | No tiles marked "correct" yet - check the box next to a candidate above. |
| 63 | (ingen sitat satt for dette emnet) | (no quote set for this subject) |
| 64 | Slette dette gridet? | Delete this grid? |
| 65 | «{0}» og alles fremgang på det fjernes for godt. | '{0}' and everyone's progress on it will be permanently removed. <br>_også i AdminLineupsView_ |
| 66 | Uke | Week <br>_også i AdminLineupsView_ |
| 67 | Emnet er oppdatert. | Subject updated. <br>_også i AdminImposterView, AdminLineupsView_ |
| 68 | Kunne ikke laste grids. | Could not load grids. <br>_også i MultiplayerGridView_ |
| 69 | Importerte {0} emne(r) fra "{1}". Dette gridet får nå automatisk nye medlemmer som legges til i det utvalget senere. | Imported {0} subject(s) from "{1}". This grid will now automatically get any new members added to that pool later. |
| 70 | Kunne ikke importere utvalget. | Could not import that pool. <br>_også i AdminLineupsView_ |
| 71 | Importerte {0} emne(r) fra "{1}" ({2} var allerede i dette gridet). | Imported {0} subject(s) from "{1}" ({2} were already in this grid). |
| 72 | Kunne ikke laste gridet. | Could not load that grid. |
| 73 | Du redigerer nå en ny duplikat - det opprinnelige gridet er urørt. Husk å lagre denne kopien. | Now editing a new duplicate - the original grid is untouched. Remember to save this copy. |
| 74 | Tittel og startdato for uken må fylles ut. | Title and week start date are required. <br>_også i AdminLineupsView_ |
| 75 | Marker minst én kandidat som riktig svar. | Mark at least one candidate as a correct answer. |
| 76 | Hvert riktige svar trenger en hintverdi (etiketten er valgfri). | Every correct answer needs a hint value (the label is optional). |
| 77 | Gridet er lagret. | Grid saved. |
| 78 | Kunne ikke lagre gridet. | Could not save the grid. |
| 79 | Gridet er slettet. | Grid deleted. |
| 80 | Kunne ikke slette gridet. | Could not delete that grid. |

## AdminImposterView  ·  `/admin/imposter`
_src/views/AdminImposterView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Imposter-brett | Imposter boards |
| 2 | + Nytt brett | + New board |
| 3 | Et sett med synlige ruter der de fleste emnene passer til et tema og noen få er bevisste imposters. | A set of visible tiles where most subjects fit a theme and a few are deliberate imposters. |
| 4 | Ingen brett ennå - lag ditt første over. | No boards yet - create your first one above. |
| 5 | Søk etter brett på tittel eller kategori… | Search boards by title or category… |
| 6 | Ingen brett samsvarer med søket ditt. | No boards match your search. <br>_også i AdminLineupsView_ |
| 7 | Ruter | Tiles |
| 8 | ← Tilbake til brett | ← Back to boards |
| 9 | f.eks. Topp 10 målscorere i Premier League | e.g. Top 10 Premier League goalscorers |
| 10 | valgfritt | optional <br>_også i TopicalQuestionModal, AdminLineupsView, AdminPenaltyShootoutsView, ReportProblemView_ |
| 11 | Vises for spillerne over brettet | Shown to players above the board |
| 12 | Visningsmodus | Display mode |
| 13 | Navn + bilde | Name + photo |
| 14 | Navn + logo | Name + logo |
| 15 | Bare bilde | Photo only |
| 16 | Bare navn | Name only |
| 17 | Navn, deretter bilde ved snuing | Name, then photo on flip |
| 18 | f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current all-time top goalscorer" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 19 | Legg til emner på brettet | Add subjects to the board |
| 20 | Ingen emner lagt til ennå - søk over. | No subjects added yet - search above. |
| 21 | Dette er en imposter | This is an imposter |
| 22 | passer egentlig ikke til temaet | doesn't actually fit the theme |
| 23 | Hvilket emne erstattet dette? | Which subject did this replace? |
| 24 | vises for spillerne først når brettet er helt snudd | revealed to players only after the board is fully flipped |
| 25 | Erstatter: | Replaces: |
| 26 | Klubblogo for denne ruten | Club logo for this tile |
| 27 | Bilde for denne ruten | Photo for this tile |
| 28 | Bilde når avslørt som | Photo once revealed as |
| 29 | imposteren | the imposter |
| 30 | Som over | Same as above <br>_også i CookiePolicyView_ |
| 31 | Lagre brett | Save board <br>_også i AdminLineupsView_ |
| 32 | Slette dette brettet? | Delete this board? |
| 33 | Imposters | Imposters |
| 34 | Kunne ikke laste brett. | Could not load boards. <br>_også i ImposterView_ |
| 35 | Kunne ikke laste brettet. | Could not load that board. <br>_også i AdminLineupsView_ |
| 36 | Du redigerer nå en ny duplikat - det opprinnelige brettet er urørt. Husk å lagre denne kopien. | Now editing a new duplicate - the original board is untouched. Remember to save this copy. <br>_også i AdminLineupsView_ |
| 37 | Kunne ikke lagre dette brettet. | Could not save this board. <br>_også i AdminLineupsView_ |
| 38 | Kunne ikke slette brettet. | Could not delete that board. <br>_også i AdminLineupsView_ |

## AdminLeaguesView  ·  `/admin/leagues`
_src/views/AdminLeaguesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ligaer | Leagues <br>_også i App, adminMenu, LeagueCreateView, LeagueView …_ |
| 2 | Oppdaterer… | Refreshing… <br>_også i AdminStatisticsView_ |
| 3 | Oppdater | Refresh <br>_også i AdminStatisticsView_ |
| 4 | Alle ligaer | All leagues |
| 5 | Nyeste først. «Spilt» er hvor stor del av dagene de siste 7 dagene sesongens spillere faktisk spilte. | Newest first. "Played" is how many of the last 7 days the season's players actually played. |
| 6 | Søk etter navn, kode eller eier | Search by name, code or owner |
| 7 | Ingen har opprettet en liga ennå. | Nobody has created a league yet. |
| 8 | Ingen ligaer passer søket. | No leagues match the search. |
| 9 | Liga | League |
| 10 | Eier | Owner |
| 11 | Format | Format <br>_også i LeagueSeasonForm_ |
| 12 | Sesong | Season <br>_også i LeagueView_ |
| 13 | Spilt | Played <br>_også i LeagueMyMatches, LeagueView_ |
| 14 | Opprettet | Created |
| 15 | Slettet spiller | Deleted player <br>_også i leagueFormat_ |
| 16 | sluttspill | playoffs |
| 17 | nr. {0} | no. {0} |
| 18 | {0} pågår · {1} starter snart · {2} ferdige | {0} running · {1} starting soon · {2} finished |
| 19 | Spillere i ligaer | Players in leagues |
| 20 | {0} medlemskap · snitt {1} per liga | {0} memberships · {1} per league on average |
| 21 | Spilt siste 7 dager | Played, last 7 days |
| 22 | av dagene ligaspillerne kunne spilt | of the days league players could have played |
| 23 | Nye siste 30 dager | New in the last 30 days |
| 24 | ligaer opprettet · {0} har blitt med | leagues created · {0} joined |
| 25 | head-to-head / poeng · {0} med sluttspill | head-to-head / points · {0} with playoffs |
| 26 | Kunne ikke laste ligaene. | Couldn't load the leagues. |

## AdminLineupsView  ·  `/admin/lineups`
_src/views/AdminLineupsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lag og administrer «gjett laget»-brett for en bestemt fotballkamp. | Create and manage "guess the lineup" boards for a specific football match. |
| 2 | + Lag brett | + Create board |
| 3 | Ingen Starting XI-brett ennå. Legg til noen fotballemner på siden Emner, og lag ditt første brett her. | No Starting XI boards yet. Add some football subjects on the Subjects page, then create your first board here. |
| 4 | Søk etter brett på tittel, lag eller formasjon… | Search boards by title, team or formation… |
| 5 | Ikke i XI Battle | Not in XI Battle |
| 6 | mot | vs <br>_også i MultiplayerLineupGame, OnlineStartingXiBattleGame, PenaltyShootoutBoard, PenaltyShootoutGame …_ |
| 7 | Rediger Starting XI-brett | Edit Starting XI board |
| 8 | Lag Starting XI-brett | Create Starting XI board |
| 9 | f.eks. Community Shield 2014 | e.g. Community Shield 2014 |
| 10 | Turnering / sammenheng | Competition / context <br>_også i AdminPenaltyShootoutsView_ |
| 11 | f.eks. Arsenals åpningsdags-XI sesongen etter at de vant FA-cupen. | e.g. Arsenal's opening-day XI the season after winning the FA Cup. |
| 12 | Kampdato | Match date <br>_også i AdminPenaltyShootoutsView_ |
| 13 | Lag (laget som gjettes) | Team (the XI being guessed) |
| 14 | f.eks. Arsenal | e.g. Arsenal |
| 15 | URL til lagets emblem | Team crest URL <br>_også i AdminPenaltyShootoutsView_ |
| 16 | Last opp et emblem | Upload a crest <br>_også i AdminPenaltyShootoutsView_ |
| 17 | Motstander | Opponent <br>_også i AdminPenaltyShootoutsView_ |
| 18 | bare som sammenheng, kan aldri gjettes | context only, never guessable |
| 19 | f.eks. Man City | e.g. Man City |
| 20 | URL til motstanderens emblem | Opponent crest URL <br>_også i AdminPenaltyShootoutsView_ |
| 21 | Lag | Team <br>_også i AdminPenaltyShootoutsView_ |
| 22 | mål | score |
| 23 | Formasjon | Formation |
| 24 | bestemmer de 11 plassene på banen under | determines the 11 pitch slots below |
| 25 | Utelat fra XI Battle | Exclude from XI Battle |
| 26 | Bruk dette når et bretts tropp må rettes - det kan fortsatt spilles alene, men slutter å tilbys i XI Battles tilfeldige eller manuelle valg. | Use this once a board's roster needs correcting - it stays fully playable solo, but stops being offered to XI Battle's random or manual pick. |
| 27 | f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current all-time top goalscorer" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 28 | Draktfarger | Kit colors |
| 29 | keeperen vises alltid med en annen drakt enn utespillerne | the goalkeeper always shows a different kit than the outfield players |
| 30 | Utespillerdrakt | Outfield kit |
| 31 | Keeperdrakt | Goalkeeper kit |
| 32 | Bruk alle emner i "Football" som utvalg | Use every subject in "Football" as the pool |
| 33 | Alle emner i denne kategorien kan gjettes automatisk, inkludert de som legges til senere - ingenting å importere på nytt. Du velger fortsatt hvilke som er de riktige startspillerne under. | Every subject in this category becomes guessable automatically, including ones added to it later - nothing to re-import. You still pick which ones are the correct starters below. |
| 34 | velg de riktige startspillerne - alle fotballemner kan gjettes | pick the correct starters - every football subject is guessable |
| 35 | alle som kan gjettes på dette brettet - riktige og avledere | everyone guessable on this board - correct and decoy |
| 36 | Søk etter fotballemner på navn… | Search football subjects by name… |
| 37 | + Importer alle emner i "Football" | + Import every subject in "Football" |
| 38 | Ingen startspillere valgt ennå - søk over for å markere hvem som er riktig. | No starters picked yet - search above to mark who's correct. |
| 39 | Finn noen som allerede er lagt til… | Find someone already added… |
| 40 | Ingen som er lagt til samsvarer med " | Nobody added yet matches " |
| 41 | Nr. | No. |
| 42 | Plass… | Slot… |
| 43 | Kaptein | Captain |
| 44 | plasser) | slots) |
| 45 | Brett uten tittel | Untitled board |
| 46 | Lukk | Close |
| 47 | Alt vist avslørt, for en rask sjekk av at drakter og plasser ser riktige ut. | Everything shown revealed, for a quick check that shirts and slots look right. |
| 48 | (tom) | (empty) |
| 49 | Slette dette Starting XI-brettet? | Delete this Starting XI board? |
| 50 | Kunne ikke laste Starting XI-brett. | Could not load Starting XI boards. <br>_også i StartingXiBattleView_ |
| 51 | Importerte {0} emne(r) fra "{1}". Dette brettet får nå automatisk nye medlemmer som legges til i det utvalget senere. | Imported {0} subject(s) from "{1}". This board will now automatically get any new members added to that pool later. |
| 52 | Importerte {0} emne(r) fra "Football" ({1} var allerede lagt til). | Imported {0} subject(s) from "Football" ({1} were already added). |
| 53 | Lag og motstander må fylles ut. | Team and opponent are both required. <br>_også i AdminPenaltyShootoutsView_ |
| 54 | {0} trenger nøyaktig {1} riktige startspillere - for øyeblikket {2}. | {0} needs exactly {1} correct starters - currently {2}. |
| 55 | Hver startspiller trenger både draktnummer og en plass i formasjonen. | Every starter needs both a shirt number and a formation slot. |
| 56 | Starting XI-brettet er lagret. | Starting XI board saved. |
| 57 | Brettet er slettet. | Board deleted. |

## AdminLoginView  ·  `/admin`
_src/views/AdminLoginView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Administratorinnlogging | Admin sign-in |
| 2 | Egne innloggingsdata, atskilt fra vanlig Google-innlogging. | Separate credentials from the regular Google login. |
| 3 | Brukernavn | Username |
| 4 | Logger inn… | Signing in… <br>_også i LoginDialog_ |
| 5 | Logg inn | Sign in <br>_også i App, LoginDialog_ |
| 6 | Ikke administrator? Gå til vanlig innlogging | Not an admin? Go to regular sign-in |
| 7 | Ugyldig administratorlogin. | Invalid admin credentials. |

## AdminPenaltyShootoutsView  ·  `/admin/penalty-shootouts`
_src/views/AdminPenaltyShootoutsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Straffekonkurranser | Penalty Shootouts |
| 2 | Lag og administrer «gjett straffeskytteren»-brett for en bestemt straffekonkurranse. | Create and manage "guess the penalty taker" boards for a specific shootout. |
| 3 | + Lag straffekonkurranse | + Create shootout |
| 4 | Ingen straffekonkurranser ennå. Legg til noen fotballemner på siden Emner, og lag din første straffekonkurranse her. | No penalty shootouts yet. Add some football subjects on the Subjects page, then create your first shootout here. |
| 5 | Søk etter straffekonkurranser på tittel eller lag… | Search shootouts by title or team… |
| 6 | Ingen straffekonkurranser samsvarer med søket ditt. | No shootouts match your search. |
| 7 | straffer) | pens) |
| 8 | {0} spark¦{0} spark | {0} kick¦{0} kicks |
| 9 | Rediger straffekonkurranse | Edit penalty shootout |
| 10 | Lag straffekonkurranse | Create penalty shootout |
| 11 | f.eks. VM-finalen 2006 | e.g. 2006 World Cup Final |
| 12 | f.eks. Italia vinner 5-3 på straffer etter 1-1. | e.g. Italy win 5-3 on penalties after a 1-1 draw. |
| 13 | f.eks. Italia | e.g. Italy |
| 14 | f.eks. Frankrike | e.g. France |
| 15 | scorede straffer | pens scored |
| 16 | valgfritt, f.eks. "5" | optional, e.g. "5" |
| 17 | valgfritt, f.eks. "3" | optional, e.g. "3" |
| 18 | Spark | Kicks |
| 19 | i riktig rekkefølge - søk legger til på slutten, endre rekkefølge med pilene | in real shootout order - search adds to the end, reorder with the arrows |
| 20 | Søk etter hvem som tok et spark… | Search for who took a kick… |
| 21 | Ingen spark lagt til ennå - søk over etter den første skytteren. | No kicks added yet - search above for the first kicker. |
| 22 | Scoret | Scored <br>_også i PenaltyShootoutBoard_ |
| 23 | Forhåndsvisning ({0} spark)¦Forhåndsvisning ({0} spark) | Preview ({0} kick)¦Preview ({0} kicks) |
| 24 | Lagre straffekonkurranse | Save shootout |
| 25 | Straffekonkurranse uten tittel | Untitled shootout |
| 26 | Lukk | Close |
| 27 | Alt vist avslørt, for en rask sjekk av at spark og rekkefølge ser riktige ut. | Everything shown revealed, for a quick check that kicks and order look right. |
| 28 | Slette denne straffekonkurransen? | Delete this shootout? |
| 29 | Kunne ikke laste straffekonkurranser. | Could not load penalty shootouts. |
| 30 | Kunne ikke laste straffekonkurransen. | Could not load that shootout. |
| 31 | Du redigerer nå en ny duplikat - den opprinnelige straffekonkurransen er urørt. Husk å lagre denne kopien. | Now editing a new duplicate - the original shootout is untouched. Remember to save this copy. |
| 32 | Tittel må fylles ut. | Title is required. |
| 33 | Legg til minst ett spark. | Add at least one kick. |
| 34 | Straffekonkurransen er lagret. | Penalty shootout saved. |
| 35 | Kunne ikke lagre straffekonkurransen. | Could not save this shootout. |
| 36 | Straffekonkurransen er slettet. | Shootout deleted. |
| 37 | Kunne ikke slette straffekonkurransen. | Could not delete that shootout. |

## AdminQuestionLabelsView  ·  `/admin/question-labels`
_src/views/AdminQuestionLabelsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmålsetiketter | Question labels |
| 2 | Gjenbrukbare merkelapper som kan gå på tvers av kategorier - f.eks. «Ringenes herre» på både et litteraturspørsmål og et filmspørsmål. Når du lager en quiz, kan du filtrere på bare spørsmål merket med en eller flere av disse. | Reusable tags that can span categories - e.g. "Lord of the Rings" on both a Literature question and a Movies question. When generating a quiz, you can filter to only questions tagged with one or more of these. |
| 3 | Ny etikett | New label |
| 4 | f.eks. Ringenes herre | e.g. Lord of the Rings |
| 5 | Ingen etiketter ennå - legg til din første over. | No labels yet - add your first one above. |
| 6 | Slette denne etiketten? | Delete this label? |
| 7 | «{0}» fjernes fra alle spørsmål den er knyttet til nå. | '{0}' will be removed from any question it's currently attached to. |
| 8 | Kunne ikke laste etiketter. | Could not load labels. |
| 9 | Etiketten er lagt til. | Label added. |
| 10 | Kunne ikke legge til etiketten. | Could not add that label. |
| 11 | Etiketten har fått nytt navn. | Label renamed. |
| 12 | Kunne ikke gi etiketten nytt navn. | Could not rename that label. |
| 13 | Etiketten er slettet. | Label deleted. |
| 14 | Kunne ikke slette etiketten. | Could not delete that label. |

## AdminQuizTemplatesView  ·  `/admin/quiz-templates`
_src/views/AdminQuizTemplatesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Quizmaler | Quiz templates <br>_også i App, adminMenu, DashboardView, MyQuizzesView_ |
| 2 | Publiserte maler brukere kan kopiere inn i sine egne Mine quizer. | Published templates users can copy into their own My Quizzes. |
| 3 | + Lag mal | + Create template |
| 4 | Ingen maler ennå. Lag en under - den blir tilgjengelig for alle brukere å kopiere inn i sine egne quizer. | No templates yet. Create one below - it'll be available for any user to copy into their own quizzes. |
| 5 | spørsmål | questions |
| 6 | Lag mal | Create template |
| 7 | f.eks. Quiz til julebordet på kontoret | e.g. Office Christmas Party Quiz |
| 8 | Språk | Language |
| 9 | Begynn å bygge → | Start building → |
| 10 | Quiztittel | Quiz title <br>_også i MyQuizzesView, QuizGeneratorView_ |
| 11 | · bruk panelene under for å legge til en tilfeldig gruppe, eller søk etter bestemte spørsmål. | · use the panels below to add a random batch, or search for specific questions. |
| 12 | Lagre mal | Save template |
| 13 | Slette denne malen? | Delete this template? |
| 14 | «{0}» blir ikke lenger tilgjengelig for kopiering. Kopier brukere allerede har laget påvirkes ikke. | '{0}' will no longer be available to copy. Copies users already made are unaffected. |
| 15 | Kunne ikke laste maler. | Could not load templates. |
| 16 | Quiz uten tittel | Untitled quiz |
| 17 | Kunne ikke laste malen. | Could not load that template. |
| 18 | Legg først til minst ett spørsmål. | Add at least one question first. |
| 19 | Malen er lagret. | Template saved. |
| 20 | Kunne ikke lagre malen. | Could not save the template. |
| 21 | Malen er slettet. | Template deleted. |
| 22 | Kunne ikke slette malen. | Could not delete that template. |

## AdminReportsView  ·  `/admin/reports`
_src/views/AdminReportsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Problemer og tilbakemeldinger sendt inn av brukere. | Problems and feedback submitted by users. |
| 2 | Ingen rapporter ennå. | No reports yet. |
| 3 | Generelt | General <br>_også i ReportProblemView_ |
| 4 | · meldt av | · reported by |
| 5 | Løst: | Resolved: <br>_også i ReportProblemView_ |
| 6 | Løst | Resolved <br>_også i ReportProblemView_ |
| 7 | Åpen | Open <br>_også i AdminAdventPanel, ReportProblemView_ |
| 8 | Marker som løst | Mark resolved |
| 9 | Markere denne rapporten som løst? | Mark this report resolved? |
| 10 | Notat | Note |
| 11 | valgfritt - vises til den som meldte fra | optional - shown back to the reporter |
| 12 | f.eks. Rettet i siste oppdatering | e.g. Fixed in the latest update |
| 13 | Kunne ikke laste rapporter. | Could not load reports. |
| 14 | Markert som løst. | Marked resolved. |
| 15 | Kunne ikke oppdatere rapporten. | Could not update that report. |

## AdminStatisticsView  ·  `/admin/statistics`
_src/views/AdminStatisticsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Statistikk | Statistics <br>_også i App, adminMenu, LeagueView_ |
| 2 | Alt i orden | All clear |
| 3 | Dagens quiz - siste 14 dager | Daily quiz - last 14 days |
| 4 | Spillere som ble ferdige hver dag. Hold over en stolpe for dagens gjennomsnittspoeng. | Players who finished each day. Hover a bar for the day's average score. |
| 5 | ferdige | finished |
| 6 | snitt | average |
| 7 | {0}: {1} spillere, {2}% snitt | {0}: {1} players, {2}% average |
| 8 | {0}: ingen spilte | {0}: nobody played |
| 9 | Ukens grid | This week's Grid |
| 10 | Fullførte forsøk på hvert grid der den aktive uken dekker i dag. Poengsummen teller svar funnet innenfor en spillers liv - funn i overtid teller ikke. | Completed attempts on every Grid whose live week covers today. Score counts answers found within a player's lives - overtime finds don't count. |
| 11 | Ingen grid er aktive denne uken. | No Grid is running this week. |
| 12 | svar | answers |
| 13 | spilt | played |
| 14 | lavest | lowest |
| 15 | høyest | highest |
| 16 | av gridet | of the grid |
| 17 | Ingen fullførte forsøk ennå. | No completed attempts yet. |
| 18 | Ukens Starting XI | This week's Starting XI |
| 19 | Fullførte forsøk på brettene som er aktive denne uken. Poengsummen er hvor mange av de elleve spillerne som ble funnet. | Completed attempts on the boards live this week. Score is how many of the eleven players were found. |
| 20 | Ingen Starting XI-brett er aktive denne uken. | No Starting XI board is running this week. |
| 21 | spillere | players |
| 22 | av laget | of the XI |
| 23 | Nye registreringer per måned | New sign-ups per month |
| 24 | Siste 12 måneder. | Last 12 months. |
| 25 | Spilte Battle-spill | Battle games played |
| 26 | Fullførte spill, på nett og der enheten sendes rundt, til sammen. | Completed games, online and pass-and-play combined. |
| 27 | Brett etter spillmodus | Boards by game mode |
| 28 | Spørsmål etter språk | Questions by language |
| 29 | Ingen spørsmål ennå. | No questions yet. |
| 30 | Emner etter kategori | Subjects by category |
| 31 | Grids etter kategori | Grids by category |
| 32 | Ingen grids ennå. | No grids yet. |
| 33 | Tension-spørsmål etter kategori | Tension questions by category |
| 34 | Ingen Tension-spørsmål ennå. | No tension questions yet. |
| 35 | Gjennomganger av dagens quiz | Daily quiz reviews |
| 36 | svar venter på en avgjørelse | answers waiting for a decision |
| 37 | Innsendte spørsmål | Question submissions |
| 38 | venter på godkjenning | waiting for approval |
| 39 | Åpne rapporter | Open reports |
| 40 | problemer meldt av spillere | problems reported by players |
| 41 | Registrerte brukere | Registered users |
| 42 | +{0} de siste 7 dagene | +{0} in the last 7 days |
| 43 | Ingen nye registreringer denne uken | No new sign-ups this week |
| 44 | Aktive denne uken | Active this week |
| 45 | {0}% av alle brukere | {0}% of all users |
| 46 | Spørsmål i banken | Questions in the bank |
| 47 | Brett, alle spillmodi | Boards, all game modes |
| 48 | Emner i oversikten | Subjects in the roster |
| 49 | jan | Jan |
| 50 | feb | Feb |
| 51 | mar | Mar |
| 52 | apr | Apr |
| 53 | mai | May |
| 54 | jun | Jun |
| 55 | jul | Jul |
| 56 | aug | Aug |
| 57 | sep | Sep |
| 58 | okt | Oct |
| 59 | nov | Nov |
| 60 | des | Dec |
| 61 | Kunne ikke laste statistikk. | Could not load statistics. |

## AdminSubmissionsView  ·  `/admin/question-submissions`
_src/views/AdminSubmissionsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Innsendte spørsmål | Question submissions |
| 2 | Gå gjennom spørsmål foreslått av brukere. Godkjente blir en del av den felles spørsmålsbanken. | Review questions suggested by users. Approved ones join the shared question bank. |
| 3 | Ingen innsendinger ennå. | No submissions yet. |
| 4 | · vanskelighetsgrad | · difficulty <br>_også i SuggestQuestionView_ |
| 5 | · sendt inn av | · submitted by |
| 6 | Svar: | Answer: |
| 7 | Avvist: | Rejected: <br>_også i SuggestQuestionView_ |
| 8 | Godkjenn | Approve |
| 9 | Avvis | Reject <br>_også i AdminAdventPanel_ |
| 10 | Avvise dette spørsmålet? | Reject this question? |
| 11 | Den som sendte det inn ser denne begrunnelsen - vedkommende kan fortsatt bruke spørsmålet i sine egne quizer. | The submitter will see this reason - they can still use the question in their own quizzes. |
| 12 | Begrunnelse | Reason |
| 13 | f.eks. Svaret er utdatert / duplikat av et eksisterende spørsmål | e.g. Answer is outdated / duplicate of an existing question |
| 14 | Kunne ikke laste innsendinger. | Could not load submissions. |
| 15 | Godkjent - lagt til i den felles spørsmålsbanken. | Approved - added to the shared question bank. |
| 16 | Kunne ikke godkjenne innsendingen. | Could not approve that submission. |
| 17 | Avvist. | Rejected. |
| 18 | Kunne ikke avvise innsendingen. | Could not reject that submission. |

## AdminTensionCategoriesView  ·  `/admin/tension-categories`
_src/views/AdminTensionCategoriesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tension-svarkategorier | Tension answer categories |
| 2 | Ordlister som driver autofullføringen i svarfeltet under spilling - ikke nødvendigvis alle riktige svar, bare sannsynlige ord i samme kategori å skrive fra. | Word lists that power the answer-box autocomplete while playing - not necessarily all correct answers, just plausible same-category words to type from. |
| 3 | ← Tilbake til spørsmål | ← Back to questions |
| 4 | + Legg til kategori | + Add category |
| 5 | Ingen svarkategorier ennå. Legg til en (f.eks. "land") med en liste over forslagsord. | No answer categories yet. Add one (e.g. "countries") with a list of suggestion words. |
| 6 | Søk etter kategorinavn… | Search category names… |
| 7 | Ingen kategorier samsvarer med " | No categories match " |
| 8 | forslagsord | suggestion word(s) |
| 9 | Legg til kategori | Add category |
| 10 | f.eks. land | e.g. countries |
| 11 | Forslagsord | Suggestion words |
| 12 | ett per linje | one per line |
| 13 | Norge<br>Sverige<br>Danmark<br>… | Norway<br>Sweden<br>Denmark<br>… |
| 14 | «{0}» fjernes. Spørsmål som bruker den mister forslagene i svarfeltet. | '{0}' will be removed. Questions using it will lose their answer-box suggestions. |
| 15 | Navn må fylles ut. | Name is required. <br>_også i AthleteFormModal, ClubFormModal_ |
| 16 | Kategorien er lagret. | Category saved. |
| 17 | Kunne ikke lagre kategorien. | Could not save the category. |

## AdminTensionQuestionsView  ·  `/admin/tension-questions`
_src/views/AdminTensionQuestionsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tension-spørsmål | Tension questions |
| 2 | Hvert spørsmål trenger opptil 10 rangerte trygge svar, pluss et hvilket som helst antall tension-svar (feller). | Each question needs up to 10 ranked safe answers, plus any number of tension (trap) answers. |
| 3 | Administrer svarkategorier → | Manage answer categories → |
| 4 | Ingen Tension-spørsmål ennå. Lag ditt første for å kunne starte et spill. | No tension questions yet. Create your first one to be able to start a game. |
| 5 | Søk etter tittel eller kategori… | Search by title or category… |
| 6 | Ingen spørsmål samsvarer med " | No questions match " |
| 7 | trygge · | safe · |
| 8 | Tittel / oppgave | Title / prompt |
| 9 | f.eks. Nevn et land i Europa | e.g. Name a country in Europe |
| 10 | Hovedkategori | Main category |
| 11 | brukes til å filtrere hvilke spørsmål et spill trekker fra - skriv hva som helst, eller velg et forslag | used to filter which questions a game draws from - type anything, or pick a suggestion |
| 12 | f.eks. Geografi | e.g. Geography <br>_også i SuggestQuestionView_ |
| 13 | Svarkilde | Answers source |
| 14 | driver autofullføringen i svarfeltet | powers the answer-box autocomplete |
| 15 | Tension-kategori | Tension category |
| 16 | Søk etter kategorier… | Search categories… |
| 17 | Ingen kategorier finnes ennå - legg først til en på siden for Tension-kategorier. | No categories exist yet - add one on the Tension categories page first. |
| 18 | Velg en kategori… | Choose a category… |
| 19 | Svarene hentes fra emner i denne kategorien, f.eks. "Football"-spillere etter navn. | Answers are drawn from Subjects in this category, e.g. "Football" players by name. |
| 20 | Tilleggsinformasjon | Additional information |
| 21 | valgfritt - vises for spillerne under spørsmålet (f.eks. hvor dataene kommer fra) | optional - shown to players under the question (e.g. where the data came from) |
| 22 | f.eks. Lionpopulation.com | e.g. Lionpopulation.com |
| 23 | Avgjørende spørsmål | Tiebreaker |
| 24 | valgfritt - vises for spillerne, beskriver hvordan likt avgjøres | optional - shown to players, describes how to resolve a tie |
| 25 | f.eks. Ved likt vinner landet som ble grunnlagt først | e.g. If tied, the country founded first wins |
| 26 | f.eks. "nåværende all-time toppscorer" - merk dette slik at det vises på Innsikt-siden «Kan utløpe» for jevnlig gjennomgang. La stå uten hake for faste fakta. | e.g. "current all-time top scorer" - flag this so it shows up on the "Can expire" Insights page for periodic review. Leave unchecked for stable facts. |
| 27 | Trygge svar | Safe answers |
| 28 | rangert 1-10 - høyere plassering gir flere poeng | ranked 1-10 - higher rank scores more points |
| 29 | Velg en svarkilde over for å velge fra alternativlisten. | Set an answers source above to choose from its option list. |
| 30 | Ingen emner funnet i " | No subjects found in " |
| 31 | " - legg først til noen på siden Emner. | " - add some on the Subjects page first. |
| 32 | Ingen alternativer funnet for " | No options found for " |
| 33 | " - legg først til noen på siden Tension-kategorier. | " - add some on the Tension categories page first. |
| 34 | Plassering | Rank |
| 35 | Søk etter svar… | Search answers… |
| 36 | + Legg til trygt svar | + Add safe answer |
| 37 | Tension-svar | Tension answers |
| 38 | rangert separat - hvert av disse koster -5 hvis det gjettes | ranked separately - any of these costs -5 if guessed |
| 39 | + Legg til Tension-svar | + Add tension answer |
| 40 | Kunne ikke laste Tension-spørsmål. | Could not load tension questions. |
| 41 | En tittel må fylles ut. | A title is required. |
| 42 | Legg til minst ett trygt svar, og sørg for at ingen er tomme. | Add at least one safe answer, and make sure none are blank. |
| 43 | Tension-svar kan ikke være tomme - fjern eventuelle tomme rader. | Tension answers can't be blank - remove any empty rows. |
| 44 | Kunne ikke slette spørsmålet. | Could not delete that question. |

## AdminTranslationsView  ·  `/admin/translations`
_src/views/AdminTranslationsView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Oversettelser | Translations <br>_også i App, adminMenu_ |
| 2 | Eksporter all spilltekst (titler, temaer, hint ...) som en fil, få den oversatt til norsk og engelsk utenfor appen, og importer den tilbake. Eksisterende oversettelser beholdes. | Export all game text (titles, themes, hints ...) as a file, get it translated into Norwegian and English outside the app, and import it back. Existing translations are kept. |
| 3 | 1. Eksporter | 1. Export |
| 4 | Filen inneholder hvert brett med grunnteksten og eventuelle oversettelser som allerede finnes. | The file contains every board with its base text and any translations that already exist. |
| 5 | Bare tekster som mangler en oversettelse | Only texts that are missing a translation |
| 6 | Henter… | Fetching… |
| 7 | Last ned eksportfil | Download export file |
| 8 | 2. Importer | 2. Import |
| 9 | Last opp filen med oversettelsene. Tomme felt ignoreres. | Upload the file with the translations. Blank fields are ignored. |
| 10 | Overskriv oversettelser som allerede finnes | Overwrite translations that already exist |
| 11 | {0} tekster lagret, {1} hoppet over fordi de fantes fra før. | {0} texts saved, {1} skipped because they already existed. |
| 12 | {0} ukjente brett og {1} ukjente felt ble ignorert. | {0} unknown boards and {1} unknown fields were ignored. |
| 13 | {0} brett og {1} tekster eksportert. | {0} boards and {1} texts exported. |
| 14 | Kunne ikke eksportere. | Could not export. |
| 15 | Filen kunne ikke leses eller importeres. | The file could not be read or imported. |

## AdminView  ·  `/admin/questions`
_src/views/AdminView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmål | Questions |
| 2 | Spørsmålsbank | Question bank <br>_også i App, adminMenu_ |
| 3 | Alle spørsmål her er tilgjengelige for quizgeneratoren. | Every question here is available to the quiz generator. |
| 4 | Gå gjennom innsendte spørsmål → | Review user submissions → |
| 5 | Administrer quizmaler → | Manage quiz templates → |
| 6 | + Legg til spørsmål | + Add question |
| 7 | Importerte | Imported |
| 8 | spørsmål | question(s) |
| 9 | , hoppet over {0} | , skipped {0} |
| 10 | Lukk | Dismiss |
| 11 | Skjul | Hide <br>_også i StartingXiListView, WeeklyGridListView_ |
| 12 | Vis | Show |
| 13 | bankoversikt | bank overview |
| 14 | Språk | Language |
| 15 | Vanskelighetsgrad | Difficulty range |
| 16 | Lav dekning | Low coverage |
| 17 | Søk etter spørsmål, kategori eller svar… | Search question, category or answer… <br>_også i QuizReviewEditor_ |
| 18 | Alle språk | All languages |
| 19 | Kan endre seg? | Could change? |
| 20 | Alle | Any |
| 21 | Kan endre seg | May change |
| 22 | Stabil | Stable |
| 23 | Ingen spørsmål i banken ennå. | No questions in the bank yet. |
| 24 | Legger til… | Adding… <br>_også i AddSubjectsModal, QuizReviewEditor_ |
| 25 | Legg til en startpakke med eksempelspørsmål | Add a starter pack of sample questions |
| 26 | Ingen spørsmål samsvarer med disse filtrene. | No questions match those filters. |
| 27 | Spørsmål | Question |
| 28 | Språk | Lang |
| 29 | Vanskelighetsgrad | Difficulty |
| 30 | Svar | Answer |
| 31 | ← Forrige | ← Prev <br>_også i Pagination_ |
| 32 | Side | Page <br>_også i Pagination_ |
| 33 | spørsmål | questions |
| 34 | Neste → | Next → <br>_også i Pagination_ |
| 35 | «{0}» fjernes fra banken for godt. | '{0}' will be permanently removed from the bank. |
| 36 | Kunne ikke laste spørsmål fra serveren. | Could not load questions from the server. |
| 37 | Kunne ikke slette spørsmålet. | Could not delete the question. |
| 38 | La til {0} eksempelspørsmål på alle fem språk. | Added {0} sample questions across all five languages. |
| 39 | Kunne ikke legge til startpakken. | Could not add the starter pack. |
| 40 | Kunne ikke importere filen. | Could not import that file. |

## AdventDayView  ·  `/julekalender/luke/:n(\\d+)`
_src/views/AdventDayView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Julekalenderen | The advent calendar <br>_også i AdventWrappedView_ |
| 2 | Luke {0} | Door {0} <br>_også i AdminAdventPanel, AdventView, AdventWrappedView_ |
| 3 | Finale - tredoble poeng | Finale - triple points |
| 4 | Finale: alle poeng tredobles | Final: all points are tripled |
| 5 | Det er fortsatt mulig å ta igjen mye. Jokeren kan ikke brukes på finalen. | There is still plenty to catch up on. The joker can’t be used on the final. |
| 6 | Svarene dine er sendt inn | Your answers are in <br>_også i DailyQuizPlayView_ |
| 7 | Du satset | You took the risk |
| 8 | Du brukte en joker på denne luka | You used a joker on this door |
| 9 | Svarene kan ikke endres. Luka stenger ved midnatt - i morgen får du se spillmesterens svar og poengene dine. | The answers can't be changed. The door closes at midnight - tomorrow you'll see the game master's answers and your points. |
| 10 | Søknaden er sendt | Request sent |
| 11 | Spillmesteren ser på den. Svarer spillmesteren ikke før midnatt, står svarene over. | The game master will look at it. If there's no answer before midnight, the answers above stand. |
| 12 | Spillmesteren sa ja! | The game master said yes! |
| 13 | Du kan endre svarene én gang før midnatt. Når du sender inn igjen, er det endelig. | You can change your answers once before midnight. When you send them in again, it's final. |
| 14 | Endre svarene | Change answers |
| 15 | Du har brukt sjansen din | You've used your chance |
| 16 | Svarene over er de nye - nå er de endelige. | The answers above are the new ones - now they're final. |
| 17 | Spillmesteren sa nei | The game master said no |
| 18 | Svarene står som de er. | Your answers stay as they are. |
| 19 | Angrer du? Søk om å endre svarene | Regret it? Ask to change your answers |
| 20 | Søk om å endre svarene | Ask to change your answers |
| 21 | Svarene er endelige når de er sendt inn - det sto i reglene. Spillmesteren kan gi deg én ny sjanse mens luka er åpen, men bare med en god grunn. Du kan søke én gang per luke. | Answers are final once sent in - the rules said so. The game master can give you one more chance while the door is open, but only for a good reason. You can ask once per door. |
| 22 | Hvorfor vil du endre svarene? | Why do you want to change your answers? |
| 23 | For eksempel: Jeg trykket send før jeg var ferdig med det siste svaret. | For example: I hit send before I finished the last answer. |
| 24 | Skriv denne setningen nøyaktig for å sende søknaden: | Type this sentence exactly (it stays in Norwegian) to send the request: |
| 25 | Skriv: {0} | Type: {0} |
| 26 | Nei nei - den må du skrive selv. | Nope - you have to type it yourself. |
| 27 | Riktig skrevet | Typed correctly |
| 28 | Setningen må være helt lik - store og små bokstaver og komma også. | The sentence must match exactly - capital letters and the comma too. |
| 29 | Sender… | Sending… <br>_også i LoginDialog, DailyQuizPlayView_ |
| 30 | Send søknaden | Send request |
| 31 | Se over svarene dine | Look over your answers |
| 32 | Du satser | You're taking the risk |
| 33 | Du spiller trygt | You're playing it safe |
| 34 | Du bruker en joker på denne luka | You're using a joker on this door |
| 35 | Du bruker ikke joker | You're not using a joker |
| 36 | Når du sender inn, kan ingenting endres - verken svarene, jokeren eller valget om å satse. | Once you send, nothing can be changed - not the answers, the joker or the choice to take the risk. |
| 37 | Sjekk at alle 4 er gyldige svar i kategorien «{0}». Ett ugyldig svar gir 0 poeng for hele luka. | Check that all 4 are valid answers in the category “{0}”. One invalid answer gives 0 points for the whole door. |
| 38 | Jeg har forstått: alle svarene mine er ekte svar som passer kategorien. | I understand: all my answers are real answers that fit the category. |
| 39 | Send inn for godt | Send in for good |
| 40 | Tilbake og endre | Back and edit |
| 41 | Spillmesteren har bare ett svar - skriv 4 forskjellige svar, så øker du sjansen. | The game master has only one answer - write 4 different answers to improve your chances. |
| 42 | Skriv 4 forskjellige svar som passer kategorien, men som du tror spillmesteren IKKE har valgt. Svar som ikke passer kategorien, gir 0 poeng. | Write 4 different answers that fit the category but that you think the game master did NOT pick. Answers that don't fit the category give 0 points. |
| 43 | Skriv 4 forskjellige svar du tror spillmesteren også har valgt. | Write 4 different answers you think the game master has also picked. |
| 44 | Svar {0} | Answer {0} <br>_også i AdminAdventPanel_ |
| 45 | Hva gjør du? | What do you do? |
| 46 | Spill trygt | Play it safe |
| 47 | Vanlige poeng: 1 per treff. | Normal points: 1 per match. |
| 48 | Sats! | Go for it! |
| 49 | 2 poeng per treff - men -1 poeng hvis du ikke treffer noen. | 2 points per match - but -1 point if you match none. |
| 50 | Bruk en joker på denne luka | Use a joker on this door |
| 51 | Poengene dine på luka dobles. Du har {0} av 3 jokere igjen. Når du har sendt inn, kan den ikke tas tilbake. | Your points on this door are doubled. You have {0} of 3 jokers left. Once you've sent in, it can't be taken back. |
| 52 | Jokeren kan ikke brukes på julaften - så ikke spar dem til finalen. | The joker can’t be used on Christmas Eve - so don’t save them for the final. |
| 53 | Du har brukt alle 3 jokerne dine. | You've used all 3 of your jokers. |
| 54 | Jokeren kan ikke brukes på finalen. | The joker can't be used on the finale. |
| 55 | Se over svarene | Look over the answers |
| 56 | Avbryt - behold de gamle | Cancel - keep the old ones |
| 57 | Du får se over svarene før de sendes. Når de er sendt inn, kan de ikke endres. Dagen etter får du se spillmesterens svar og poengene dine. | You get to look over the answers before they're sent. Once sent in, they can't be changed. The next day you see the game master's answers and your points. |
| 58 | Foreløpig resultat - spillmesteren gjennomgår fortsatt svarene, så poengene kan endre seg. | Preliminary result - the game master is still going through the answers, so the points may change. |
| 59 | poeng¦poeng | point¦points <br>_også i advent, AdventWrappedView_ |
| 60 | {0} av 4 treff | {0} of 4 matches |
| 61 | du traff gullsvaret! | you hit the gold answer! |
| 62 | ingen treff på gullsvaret | no hit on the gold answer |
| 63 | Minst ett av svarene dine passet ikke i kategorien - derfor ingen poeng. | At least one of your answers didn't fit the category - so no points. |
| 64 | Du traff wildcard: +3 poeng | You hit the wildcard: +3 points |
| 65 | Jokeren ga deg +{0} poeng | The joker gave you +{0} points |
| 66 | Finalen: alle poeng tredoblet | The finale: all points tripled |
| 67 | Del resultatet | Share the result |
| 68 | Du var ikke med denne dagen | You didn't play this day |
| 69 | Men du kan se hva spillmesteren svarte og hva de andre skrev. | But you can see what the game master answered and what the others wrote. |
| 70 | Svarene dine | Your answers |
| 71 | Burde telle? | Should count? |
| 72 | Mener du at «{0}» passer i kategorien? | Do you think “{0}” fits the category? |
| 73 | Hva burde «{0}» telle som? | What should “{0}” count as? |
| 74 | Annet | Other |
| 75 | Forklar kort hvorfor svaret burde telle | Briefly explain why the answer should count |
| 76 | Kommentar (valgfritt) | Comment (optional) |
| 77 | Send klage | Send complaint <br>_også i DailyQuizPlayView_ |
| 78 | Du kan klage på ett svar per luke. Godtar spillmesteren det, teller svaret for alle som skrev det samme. | You can complain about one answer per door. If the game master accepts it, the answer counts for everyone who wrote the same. |
| 79 | Spillmesterens svar | The game master's answers |
| 80 | (wildcard) | (wildcard) |
| 81 | {0} % traff | {0}% matched |
| 82 | Spillmesteren fikk {0} poeng på denne luka. | The game master got {0} points on this door. |
| 83 | Spillmesteren fikk ingen poeng på denne luka. | The game master got no points on this door. |
| 84 | Hva skrev folk? | What did people write? |
| 85 | {0} spillere | {0} players |
| 86 | teller | counts |
| 87 | Skrevet som | Written as |
| 88 | Svar riktig, men ikke som spillmesteren | Answer correctly, but not like the game master |
| 89 | Skriv 4 svar som passer kategorien «{0}», men som du tror spillmesteren IKKE har valgt. | Write 4 answers that fit the category “{0}” but that you think the game master has NOT picked. |
| 90 | Alle 4 passer og ingen treffer: 5 poeng. Treffer du ett av spillmesterens svar: 0 poeng. | All 4 fit and none hit: 5 points. Hit one of the game master’s answers: 0 points. |
| 91 | Svarene må være gyldige. Tull, oppdiktede svar eller svar utenfor kategorien gir 0 poeng for hele luka - selv om bare ett av dem er feil. | Your answers must be valid. Nonsense, made-up answers or answers outside the category give 0 points for the whole door - even if only one of them is wrong. |
| 92 | Spillmesteren har bare ett svar | The game master has just one answer |
| 93 | Bruk de 4 svarene dine til å spre deg. Treffer ett av dem gullsvaret, får du 5 poeng. Ellers 0. | Use your 4 answers to spread out. If one of them hits the golden answer, you get 5 points. Otherwise 0. |
| 94 | Ett av svarene er et wildcard | One of the answers is a wildcard |
| 95 | Vanlige poeng, 1 per treff. Ett av spillmesterens 4 svar gir 3 ekstra poeng - men du får ikke vite hvilket før luka stenger. | Normal points, 1 per hit. One of the game master’s 4 answers gives 3 extra points - but you won’t know which until the door closes. |
| 96 | Trygt eller sats? | Play safe or risk it? |
| 97 | Velg før du sender inn. Trygt: 1 poeng per treff. Sats: 2 poeng per treff, men -1 hvis du ikke treffer noen. Valget kan ikke endres etterpå. | Choose before you send. Safe: 1 point per hit. Risk: 2 points per hit, but -1 if you hit none. The choice can’t be changed afterwards. |
| 98 | Dobbel poeng | Double points |
| 99 | Alle poengene dine på denne luka dobles. 3 treff gir 6 poeng. | All your points on this door are doubled. 3 hits give 6 points. |
| 100 | traff spillmesteren | matched the game master |
| 101 | passer ikke i kategorien | doesn't fit the category |
| 102 | Kunne ikke sende søknaden. | Couldn't send the request. |
| 103 | Kunne ikke sende klagen. | Could not send the complaint. |
| 104 | Klage sendt | Complaint sent |
| 105 | Godtatt | Accepted <br>_også i AdminAdventPanel_ |
| 106 | Avvist | Rejected <br>_også i AdminAdventPanel, SuggestQuestionView_ |
| 107 | Du har klaget på «{0}». Spillmesteren ser på det før resultatet godkjennes. | You complained about “{0}”. The game master will look at it before the result is approved. |
| 108 | Spillmesteren godtok klagen din på «{0}» - svaret teller nå, og poengene er oppdatert. | The game master accepted your complaint about “{0}” - the answer counts now, and your points are updated. |
| 109 | Spillmesteren avviste klagen din på «{0}». | The game master turned down your complaint about “{0}”. |
| 110 | Kunne ikke laste luka. | Couldn't load the door. <br>_også i AdminAdventPanel_ |
| 111 | Du må skrive inn 4 svar. | You need to write 4 answers. |
| 112 | Du har skrevet det samme svaret to ganger - de 4 svarene må være ulike. | You wrote the same answer twice - the 4 answers must all be different. |
| 113 | Kunne ikke sende inn svarene. | Could not submit those answers. |
| 114 | Kopiert! | Copied! <br>_også i InviteLinkButton, AdventWrappedView_ |

## AdventView  ·  `/julekalender`
_src/views/AdventView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tenk som spillmesteren | Think like the game master |
| 2 | En ny luke hver dag til jul - velg 4 svar og prøv å treffe spillmesterens skjulte svar. | A new door every day until Christmas - pick 4 answers and try to hit the game master's hidden ones. |
| 3 | Testmodus: kalenderen later som om det er {0}. | Test mode: the calendar is pretending it is {0}. |
| 4 | Kommer snart | Coming soon |
| 5 | Første luke åpner {0}. | The first door opens on {0}. |
| 6 | Åpner om {0} dag¦Åpner om {0} dager | Opens in {0} day¦Opens in {0} days |
| 7 | Du må være logget inn som spiller for å delta i julekalenderen. | You need to be signed in as a player to take part in the advent calendar. |
| 8 | poeng | points <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, StartingXiBattleView …_ |
| 9 | plass | place |
| 10 | dager på rad | days in a row |
| 11 | jokere igjen | jokers left |
| 12 | ikke lov på julaften | not allowed on Christmas Eve |
| 13 | Din Julekalender-wrapped er klar! | Your Advent Wrapped is ready! |
| 14 | Se hvordan det gikk - poeng, rekker og favorittøyeblikk. | See how it went - points, streaks and favourite moments. |
| 15 | Se svarene dine | See your answers |
| 16 | Åpne luka | Open the door |
| 17 | Svarene dine er sendt inn - resultatet kommer i morgen. | Your answers are sent in - the result comes tomorrow. |
| 18 | Stenger ved midnatt. | Closes at midnight. |
| 19 | Dagens luke er ikke klar ennå | Today's door isn't ready yet |
| 20 | Kom tilbake snart. | Check back soon. <br>_også i DailyQuizListView_ |
| 21 | Lukene | The doors |
| 22 | {0} besvart¦{0} besvart | {0} answered¦{0} answered |
| 23 | {0} gikk ut uten svar¦{0} gikk ut uten svar | {0} closed without an answer¦{0} closed without an answer |
| 24 | Luke {0} er sendt inn | Door {0} is sent in |
| 25 | Luke {0} er åpen i dag | Door {0} is open today |
| 26 | besvart | answered <br>_også i DailyQuizPlayView_ |
| 27 | gikk ut uten svar | closed without an answer |
| 28 | i dag | today |
| 29 | ikke åpnet ennå | not open yet |
| 30 | Premier | Prizes <br>_også i AdventRules_ |
| 31 | {0} Flax-lodd¦{0} Flax-lodd | {0} Flax ticket¦{0} Flax tickets |
| 32 | til én tilfeldig deltaker | to one random player |
| 33 | deg | you |
| 34 | Spillmesteren | The game master <br>_også i AdventWrappedView_ |
| 35 | Vis færre | Show fewer |
| 36 | Vis alle {0} | Show all {0} |
| 37 | Vis navnet mitt på topplisten | Show my name on the leaderboard |
| 38 | Topplisten dukker opp når den første luka er over. | The leaderboard appears when the first door is over. |
| 39 | Slik fungerer det | How it works |
| 40 | Skjul reglene | Hide the rules |
| 41 | Vis reglene | Show the rules |
| 42 | Kunne ikke laste julekalenderen. | Couldn't load the advent calendar. <br>_også i AdminAdventPanel_ |
| 43 | Sendt | Sent |
| 44 | Ikke svart | Not answered |
| 45 | sendt inn | sent in |
| 46 | åpen i dag | open today <br>_også i AdminAdventPanel_ |
| 47 | åpner {0} | opens {0} |
| 48 | Kunne ikke lagre valget. | Couldn't save the choice. <br>_også i AdminAdventPanel_ |

## AdventWrappedView  ·  `/julekalender/wrapped`
_src/views/AdventWrappedView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Julekalender-wrapped | Advent Wrapped |
| 2 | Slik gikk det for deg | How it went for you |
| 3 | Du endte på {0}. plass av {1} spillere | You finished in place {0} of {1} players |
| 4 | luker du var med på | doors you took part in |
| 5 | dager på rad - din lengste rekke | days in a row - your longest streak |
| 6 | din beste dag | your best day |
| 7 | av spillmesterens svar traff du - så likt tenkte dere | of the game master's answers you hit - that's how alike you think |
| 8 | ekstra poeng fra jokerne dine | extra points from your jokers |
| 9 | ganger du satset og traff | times you took the risk and scored |
| 10 | wildcard-treff | wildcard hits |
| 11 | luker med alle 4 riktige | doors with all 4 right |
| 12 | Pallen | The podium |
| 13 | Del wrapped-en din | Share your wrapped |
| 14 | Julekalender-wrapped er ikke klar ennå. | Advent Wrapped isn't ready yet. |
| 15 | {0}. plass av {1} | place {0} of {1} <br>_også i LeagueRecap_ |
| 16 | {0} av {1} luker | {0} of {1} doors |
| 17 | {0} % likt som spillmesteren | {0}% like the game master |

## BullseyeView  ·  `/bullseye`
_src/views/BullseyeView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Administrer spillere | Manage players <br>_også i RoomPlayersModal, FiveOhOneView, FlashbackView, ImposterView …_ |
| 2 | Hver runde viser et måltall, for eksempel | Each round shows a target number, like |
| 3 | «13 mål i Premier League 2024/25» | "13 goals in the Premier League 2024/25" |
| 4 | . Bytt på å nevne en spiller du tror er nær det - den som svarer lengst unna blir slått ut. Spillet fortsetter til én spiller er igjen. | . Take turns naming a player you think is close to it - whoever's answer is farthest off is eliminated. Play continues until one player remains. |
| 5 | Du har et spill i gang i rom | You have a game in progress in room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 6 | Går inn igjen… | Rejoining… <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 7 | Gå inn igjen | Rejoin <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 8 | Lukk | Dismiss |
| 9 | Du har et spill der enheten sendes rundt, i gang. | You have a pass-the-device game in progress. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 10 | Fortsett | Resume |
| 11 | Samme enhet | Same device <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 12 | Send telefonen rundt - alle tar turen sin på én skjerm. | Pass the phone around - everyone takes their turn on one screen. <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 13 | Spill på nett | Play online <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 14 | Alle spiller fra sin egen enhet med en felles romkode. | Everyone plays from their own device with a shared room code. <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 15 | En selskapsquiz der enheten sendes rundt. Hver runde viser et måltall - bytt på å nevne noen nær det, den lengst unna blir slått ut, til én spiller er igjen. | A pass-the-device party quiz. Each round shows a target number - take turns naming someone close to it, farthest off is eliminated, until one player remains. |
| 16 | {1} spillere gir {0} runde - én utslåing per runde.¦{1} spillere gir {0} runder - én utslåing per runde. | {1} players means {0} round - one elimination per round.¦{1} players means {0} rounds - one elimination per round. |
| 17 | Utelat kategorier du helst ikke vil ha spørsmål fra | Exclude any categories you'd rather not get questions from <br>_også i TensionView_ |
| 18 | utelatt | excluded <br>_også i TensionView_ |
| 19 | Hvordan skal spørsmålene velges? | How should the questions be picked? |
| 20 | Tilfeldig | Random <br>_også i ImposterView, MultiplayerGridView, PenaltyShootoutView, StartingXiBattleView_ |
| 21 | ← Tilbake | ← Back <br>_også i CookiePolicyView, FiveOhOneView, FlashbackView, ImposterView …_ |
| 22 | Velg spørsmål → | Pick questions → |
| 23 | Start spillet | Start game <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 24 | Stokker spørsmålene dine… | Shuffling your questions… <br>_også i TensionView_ |
| 25 | Første runde starter om et øyeblikk. | First round starts in just a moment. <br>_også i MultiplayerGridView, StartingXiBattleView, TensionView_ |
| 26 | Samme spill, ulike enheter - del en romkode med venner i stedet for å sende én telefon rundt. | Same game, different devices - share a room code with friends instead of passing one phone around. <br>_også i FlashbackView_ |
| 27 | + Opprett et rom | + Create a room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 28 | Bli med med kode | Join with a code <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 29 | Opprett et rom | Create a room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 30 | vises for andre spillere | shown to other players <br>_også i FlashbackView, ImposterView, JoinGuestView, MultiplayerGridView …_ |
| 31 | Antall runder settes når alle har blitt med og du starter spillet - én utslåing per runde, så det ender alltid med nøyaktig én spiller igjen. | The round count is set once everyone's joined and you start the game - one elimination per round, so it always ends with exactly one player left. |
| 32 | Oppretter… | Creating… <br>_også i FiveOhOneView, FlashbackView, ImposterView, LeagueCreateView …_ |
| 33 | Opprett rom | Create room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 34 | Bli med i et rom | Join a room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 35 | Romkode | Room code <br>_også i InviteLinkButton, FiveOhOneView, FlashbackView, ImposterView …_ |
| 36 | f.eks. ABCDE | e.g. ABCDE <br>_også i FiveOhOneView, FlashbackView, ImposterView, JoinGuestView …_ |
| 37 | Blir med… | Joining… <br>_også i FiveOhOneView, FlashbackView, ImposterView, JoinGuestView …_ |
| 38 | Bli med | Join <br>_også i DashboardView, FiveOhOneView, FlashbackView, ImposterView …_ |
| 39 | Rom | Room <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 40 | Del denne koden med vennene dine. Alle må bli med før verten starter. | Share this code with your friends. Everyone needs to join before the host starts. <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 41 | Frakoblet | Disconnected |
| 42 | I rommet | In room <br>_også i RoomPlayersModal, FiveOhOneView, FlashbackView, ImposterView …_ |
| 43 | har blitt med · | joined · |
| 44 |  runde(r) hvis du starter nå | round(s) if you start now |
| 45 | minst 2 trengs for å starte | need at least 2 to start |
| 46 | ← Forlat | ← Leave <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 47 | Starter… | Starting… <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 48 | Venter på at verten skal starte… | Waiting for the host to start… <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 49 | spørsmål | question |
| 50 | valgt | chosen |
| 51 | Ingen spørsmål tilgjengelige ennå. | No questions available yet. |
| 52 | svar · « | answers · " |
| 53 | Valgt ✓ | Selected ✓ |
| 54 | + Velg | + Select |
| 55 | Start spillet ✓ ({0}/{1}) | Start game ✓ ({0}/{1}) <br>_også i ImposterView, MultiplayerGridView, StartingXiBattleView_ |
| 56 | Start spillet ({0}/{1}) | Start game ({0}/{1}) <br>_også i ImposterView, MultiplayerGridView, StartingXiBattleView_ |
| 57 | Rom {0} er fortsatt åpent - spill igjen med samme gruppe, eller forlat det. | Room {0} is still open - play again with the same group, or leave. <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 58 | Venter på at verten skal starte en ny runde, eller forlat rommet. | Waiting for the host to start a new round, or leave the room. <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 59 | Starter på nytt… | Restarting… <br>_også i FlashbackView, ImposterView, MultiplayerGridView, StartingXiBattleView …_ |
| 60 | Spill igjen | Play again <br>_også i FiveOhOneGame, OnlineFiveOhOneGame, FlashbackView, ImposterView …_ |
| 61 | Lys indigo | Light indigo <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 62 | Rød | Red <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 63 | Gul | Yellow <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 64 | Blå | Blue <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 65 | Lyseblå | Light blue <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 66 | Rosa | Pink <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 67 | Lilla | Purple <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, TensionView_ |
| 68 | Prøv å utelate færre kategorier, eller be en administrator legge til flere Bullseye-spørsmål. | Try excluding fewer categories, or ask an admin to add more Bullseye questions. |
| 69 | Be en administrator legge til flere Bullseye-spørsmål. | Ask an admin to add more Bullseye questions. |
| 70 | Fant bare {0} spørsmål - trenger minst {1} for {2} spillere. {3} | Only found {0} question(s) - need at least {1} for {2} players. {3} |
| 71 | Kunne ikke laste spørsmål. | Could not load questions. <br>_også i TensionView_ |
| 72 | Kunne ikke laste spillerlisten. | Could not load the player list. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 73 | Kunne ikke opprette rommet. | Could not create the room. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 74 | Kunne ikke bli med i rommet - sjekk koden og prøv igjen. | Could not join that room - check the code and try again. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 75 | Kunne ikke starte spillet. | Could not start the game. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |
| 76 | Kunne ikke starte spillet på nytt. | Could not restart the game. <br>_også i FiveOhOneView, FlashbackView, ImposterView, MultiplayerGridView …_ |

## CookiePolicyView  ·  `/cookies`
_src/views/CookiePolicyView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Retningslinjer for informasjonskapsler | Cookie Policy <br>_også i App_ |
| 2 | Sist oppdatert: 24.09.2026. | Last updated: 2026-09-24. <br>_også i PrivacyPolicyView_ |
| 3 | Kortversjonen | The short version |
| 4 | Dette nettstedet setter ingen egne informasjonskapsler. Det bruker i stedet nettleserens lokale lagring (funksjonelt lignende, og behandlet på samme måte etter norsk og europeisk lovgivning om informasjonskapsler) for å holde deg innlogget og huske noen innstillinger. Det eneste her som kan sette en faktisk informasjonskapsel er Googles innloggingsknapp - og den lastes først etter at du godtar nedenfor. | This site doesn't set any cookies of its own. It uses your browser's local storage instead (functionally similar, and treated the same way under Norwegian/EU cookie law) to keep you signed in and remember a few preferences. The only thing here that can set an actual cookie is Google's sign-in button - and it only loads after you accept below. |
| 5 | Hva vi lagrer, og hvorfor | What we store, and why |
| 6 | Hva | What |
| 7 | Formål | Purpose |
| 8 | Beholdes til | Kept until |
| 9 | Innloggingsøkt | Sign-in session |
| 10 | Holder deg innlogget mellom besøk | Keeps you logged in between visits |
| 11 | Du logger ut, eller den utløper | You log out, or it expires |
| 12 | Visningsnavn og rolle | Display name & role |
| 13 | Viser navnet ditt i appen, husker gjest-/administratorstatus | Shows your name in the app, remembers guest/admin status |
| 14 | Pågående spilltilstand | In-progress game state |
| 15 | Lar deg fortsette et spill der enheten sendes rundt, eller gå tilbake til et aktivt rom | Lets you resume a pass-and-play game or rejoin an active room |
| 16 | Til spillet er ferdig | Until the game finishes |
| 17 | Quizutkast | Quiz draft |
| 18 | Lagrer automatisk et pågående «Lag en quiz»-skjema | Autosaves an in-progress "Create a quiz" form |
| 19 | Til du fullfører eller tømmer det | Until you finish or clear it |
| 20 | Cookie-valg | Cookie preference |
| 21 | Husker valget ditt nedenfor, slik at vi ikke spør ved hvert besøk | Remembers your choice below, so we don't ask every visit |
| 22 | Til du endrer det | Until you change it |
| 23 | Alt det ovenstående er «strengt nødvendig» for en funksjon du aktivt bruker - den typen lagring som både norsk lov (ekomloven  | All of the above is "strictly necessary" for a feature you're actively using - the kind of storage that both Norwegian law (ekomloven §2-7b) and GDPR's cookie rules exempt from needing separate consent, the same way a shopping cart doesn't need one. |
| 24 | Google-innlogging | Google Sign-In |
| 25 | Hvis du velger «Fortsett med Google» og godtar forespørselen, laster vi Googles eget innloggingsskript. Fra da av kan Google sette informasjonskapsler på sitt eget domene (accounts.google.com) som en del av innloggingen - dette er Googles informasjonskapsel, ikke vår, og styres av | If you choose "Continue with Google" and accept the prompt, we load Google's own sign-in script. From that point on, Google can set cookies on its own domain (accounts.google.com) as part of running that sign-in flow - this is Google's cookie, not ours, and governed by |
| 26 | Googles egen personvernerklæring | Google's own privacy policy |
| 27 | . Hvis du avslår, lastes aldri skriptet, og du kan fortsatt logge inn med e-post og passord i stedet. | . If you decline, the script never loads, and you can still sign in with email and password instead. |
| 28 | Skrifttyper | Fonts |
| 29 | Skrifttypene som brukes på dette nettstedet hostes direkte av oss og lastes ikke live fra Google Fonts - så å bare se på en side her sender aldri IP-adressen din til Google bare for å vise tekst. | The typefaces used on this site are hosted directly by us, not loaded live from Google Fonts - so simply viewing a page here never sends your IP address to Google just to render text. |
| 30 | Endre valget ditt | Changing your choice |
| 31 | Klikk på | Click |
| 32 | «Cookie-innstillinger» | "Cookie settings" |
| 33 | nederst på en hvilken som helst side for å se valget igjen og endre det. | in the footer of any page to see the choice again and change it. |
| 34 | Se også vår | See also our |

## DailyQuizListView  ·  `/daily-quiz`
_src/views/DailyQuizListView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Dagens quiz | Daily quiz |
| 2 | 15 spørsmål i pubquiz-stil - skriv svarene dine, ingen flervalg. | 15 questions, pub-quiz style - type your answers, no multiple choice. |
| 3 | Ingen quiz i dag ennå | No quiz today yet |
| 4 | Spill mot vennene dine | Play against your friends <br>_også i DashboardView_ |
| 5 | Lag en liga på dagens quiz - head-to-head eller på poeng. | Make a league on the daily quiz - head-to-head or on points. <br>_også i DashboardView_ |
| 6 | Opprett en liga | Create a league <br>_også i DashboardView, LeagueCreateView, LeaguesView_ |
| 7 | Tidligere quizer | Previous quizzes |
| 8 | Slettes etter 7 dager | Deleted after 7 days |
| 9 | Ingen tidligere quizer ennå. | No previous quizzes yet. |
| 10 | Ukepoengene dine beholdes selv om quizen slettes. | Your weekly points stay even when the quiz is deleted. |
| 11 | Kunne ikke laste dagens quiz. | Could not load today's quiz. |
| 12 | Du er i gang - svarene du har lagret venter på deg. | You're in progress - the answers you saved are waiting for you. |
| 13 | En administrator sjekker noen av svarene dine. | An admin is checking a few of your answers. |
| 14 | av {0} | of {0} <br>_også i LeagueCardItem_ |
| 15 | sjekkes | checking <br>_også i DailyQuizHeroPages_ |
| 16 | påbegynt | started |
| 17 | ikke spilt | not played <br>_også i LeagueSeasonGrid_ |
| 18 | Spill dagens quiz | Play today's quiz <br>_også i LeagueView_ |
| 19 | Fortsett | Continue |
| 20 | Se svarene dine | View your answers |
| 21 | Til gjennomgang | Under review <br>_også i DailyQuizPlayView_ |
| 22 | Pågår | In progress |
| 23 | Ikke spilt | Not played |

## DailyQuizPlayView  ·  `/daily-quiz/today, /daily-quiz/:id`
_src/views/DailyQuizPlayView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tilbake | Back |
| 2 | Alle daglige quizer | All daily quizzes |
| 3 | Dagens quiz | Daily quiz |
| 4 | Du spiller uten konto. Svarene dine lagres i denne nettleseren - logg inn når du er ferdig for å levere dem og se poengsummen. | You're playing without an account. Your answers are kept in this browser - sign in when you're done to hand them in and see your score. |
| 5 | Laster denne quizen… | Loading this quiz… |
| 6 | Spill rent | Play fair |
| 7 | Ikke google, spør noen eller bruk AI underveis. Juks er ikke gøy - verken for deg selv eller for alle som spiller ærlig. | Don't google, ask anyone or use AI while you play. Cheating isn't fun - not for you, and not for everyone who plays honestly. |
| 8 | Vi i Quizzes kan ikke se om noen jukser, så det er opp til deg. Trenger du hjelp til et svar, så kan du det faktisk ikke - og da er det bedre å innse det og heller lære noe nytt når fasiten kommer. | We at Quizzes can't tell if someone cheats, so it's up to you. If you need help with an answer, you don't actually know it - and then it's better to admit that and learn something new when the answers come out. |
| 9 | Skjønner - jeg spiller rent | Got it - I play fair |
| 10 | Alt ferdig - klar til å sendes inn | All done - ready to submit |
| 11 | Lagret | Saved <br>_også i AdminAdventPanel_ |
| 12 | Årstallsspørsmål | Year question |
| 13 | Bildespørsmål | Picture question |
| 14 | Gjett året - blink er 2 poeng, ett år unna er 1 poeng. | Guess the year - spot on is 2 points, one year off is 1 point. |
| 15 | År, f.eks. 1994 | Year, e.g. 1994 |
| 16 | Ditt svar | Your answer |
| 17 | Sender inn… | Submitting… <br>_også i OnlineTensionGame, ReportProblemView, SuggestQuestionView_ |
| 18 | Logg inn og send inn svar | Sign in and submit answers |
| 19 | Send inn svar | Submit answers |
| 20 | Fremgang lagret | Progress saved |
| 21 | Lagre til senere | Save for later |
| 22 | Svarene dine blir med når du logger inn eller oppretter en gratis konto - poengsummen får du etterpå. | Your answers come with you when you sign in or create a free account - you get your score afterwards. |
| 23 | Ikke klar til å levere? Lagre svarene dine og fortsett senere - på hvilken som helst enhet. | Not ready to hand in? Save your answers and pick this up again later - on any device. |
| 24 | Du kan ikke endre svarene dine etter at de er sendt inn. | You can't change your answers once they're submitted. |
| 25 | {0} av {1} poeng | {0} out of {1} points |
| 26 | Du fikk | You got |
| 27 | spørsmål riktig. Se hvordan du ligger an på topplisten. | questions right. Check how you stack up on the leaderboard. |
| 28 | En administrator sjekker | An admin is checking |
| 29 | ett svar | one answer |
| 30 | {0} svar | {0} answers <br>_også i AdminAdventPanel_ |
| 31 | . Poengsummen din og de riktige svarene vises når alt er sjekket - kom tilbake senere. | . Your score and the correct answers are shown once everything has been checked - come back later. |
| 32 | Mener du at et av svarene dine ble rettet feil? Du kan be om ny vurdering av {0} svar til.¦Mener du at et av svarene dine ble rettet feil? Du kan be om ny vurdering av {0} svar til. | Think one of your answers was graded wrong? You can ask for another look at {0} more answer.¦Think one of your answers was graded wrong? You can ask for another look at {0} more answers. |
| 33 | Riktig svar | Correct <br>_også i DailyQuizPreview_ |
| 34 | Du har bedt om ny vurdering - en administrator ser på det. | You've asked for another look - an administrator is looking at it. |
| 35 | Klagen din ble godtatt - svaret regnes nå som riktig. | Your complaint was accepted - the answer now counts as correct. |
| 36 | Klagen din ble ikke tatt til følge. | Your complaint wasn't upheld. |
| 37 | Uenig? Be om ny vurdering | Disagree? Ask for another look |
| 38 | Hvorfor mener du at svaret ditt burde telle? (valgfritt) | Why do you think your answer should count? (optional) |
| 39 | F.eks. «Jeg skrev det samme, bare med en annen skrivemåte» | E.g. "I wrote the same thing, just spelled differently" |
| 40 | Riktig | Correct <br>_også i DailyQuizPreview_ |
| 41 | Feil | Wrong <br>_også i DailyQuizPreview_ |
| 42 | Sende inn svarene dine? | Submit your answers? |
| 43 | Du har svart på | You've answered |
| 44 | . Du kan ikke endre dem etter at de er sendt inn. | . You can't change them once they're submitted. |
| 45 | {0} spørsmål er fortsatt ubesvart - ubesvarte spørsmål teller som feil.¦{0} spørsmål er fortsatt ubesvart - ubesvarte spørsmål teller som feil. | {0} question is still blank - blank answers count as wrong.¦{0} questions are still blank - blank answers count as wrong. |
| 46 | Fortsett å svare | Keep answering |
| 47 | Gå tilbake | Go back |
| 48 | Send inn | Submit <br>_også i BullseyeAnswerModal, OnlineTensionGame, TensionAnswerModal_ |
| 49 | Logg inn eller opprett en gratis konto for å levere svarene dine og se poengsummen. Det du har skrevet blir med. | Sign in or create a free account to hand in your answers and see your score. What you've written comes with you. |
| 50 | Du har allerede levert dagens quiz med denne kontoen. | You've already submitted today's quiz with this account. |
| 51 | Svarene du skrev før du logget inn er hentet inn. | The answers you wrote before signing in have been brought over. |
| 52 | Klagen er sendt - du får beskjed når en administrator har sett på den. | Complaint sent - you'll be told when an administrator has looked at it. |
| 53 | Kunne ikke sende klagen. Prøv igjen. | Couldn't send the complaint. Try again. |
| 54 | {0} spørsmål i pubquiz-stil - skriv svarene dine, ingen flervalg. | {0} questions, pub-quiz style - type your answers, no multiple choice. |
| 55 | Innsendt - venter på at en administrator skal bli ferdig med å sjekke. | Submitted - waiting for an admin to finish checking. |
| 56 | Slik gikk det. | Here's how you did. |
| 57 | Lagret - du kan fortsette senere. | Saved - you can pick this up again later. |
| 58 | Kunne ikke lagre svarene dine. Prøv igjen. | Could not save your answers. Try again. |
| 59 | Du har svar som ikke er lagret. Forlate siden uten å lagre? | You have answers that aren't saved. Leave without saving? |
| 60 | Kunne ikke laste denne quizen. | Could not load this quiz. |
| 61 | Kunne ikke sende inn svarene dine. | Could not submit your answers. |
| 62 | Strålende! | Brilliant! |
| 63 | Flott runde! | Great round! |
| 64 | Bra jobba | Nice work |
| 65 | Bra innsats - vi sees i morgen | Good effort - see you tomorrow |
| 66 | Kunne ikke oppdatere innstillingen for topplisten. | Could not update your leaderboard preference. <br>_også i useBoardLeaderboard, StartingXiPlayView, WeeklyGridPlayView_ |

## DashboardView  ·  `/dashboard`
_src/views/DashboardView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Velkommen tilbake, | Welcome back, |
| 2 | Dagens quiz | Daily quiz |
| 3 | Tidligere quizer og ukestilling | Earlier quizzes and weekly standings |
| 4 | Bli med i et spill | Join a game <br>_også i HomeView, JoinGuestView_ |
| 5 | Har du en romkode? | Got a room code? <br>_også i HomeView_ |
| 6 | Ligaene dine | Your leagues |
| 7 | Alle ligaer → | All leagues → |
| 8 | Ligaer → | Leagues → |
| 9 | Spill → | Play → |
| 10 | Funnet en feil eller noe forvirrende? | Found a bug or something confusing? |
| 11 | Si fra, så tar vi en titt. | Let us know and we'll take a look. |
| 12 | Meld fra om et problem → | Report a problem → |
| 13 | Dagens quiz er gjennomgått | Your daily quiz has been reviewed |
| 14 | Quizen din er | quiz has |
| 15 | Quizene dine er | quizzes have |
| 16 | gjennomgått | been reviewed |
| 17 | En administrator er ferdig med å sjekke svarene dine - poengsummen din er endelig. | An admin has finished checking your answers - your score is final. |
| 18 | Se svarene dine | See your answers |
| 19 | Lukk | Close |
| 20 | Spill | Games <br>_også i WeeklyGridCard_ |
| 21 | En flerspillerversjon av Ukens grid der enheten sendes rundt - bytt på, eller mist et liv i forsøket. | A pass-the-device multiplayer version of Weekly Grid - take turns, or lose a life trying. |
| 22 | Samme idé som Grid Battle, men for et Starting XI-brett - bytt på å nevne laget. | Same idea as Grid Battle, for a Starting XI board - take turns naming the lineup. |
| 23 | En selskapsquiz der enheten sendes rundt - gå for en gjetning med høy verdi, eller spill det trygt. | A pass-the-device party quiz - push for a high-value guess, or play it safe. |
| 24 | En dartlignende nedtelling fra 501 - én mot én, sjekk ut mellom 0 og -10 for å vinne. | A darts-style countdown from 501 - 1v1, checkout between 0 and -10 to win. |
| 25 | Én spiller får ikke svaret - finn ut hvem ved å spørre rundt bordet. | One player doesn't get the answer - find out who by asking around the table. |
| 26 | Alle svarer, den med lavest poengsum slås ut hver runde, til én spiller er igjen. | Everyone answers, lowest score is eliminated each round, until one player is left. |
| 27 | Gjett det nøyaktige året ut fra et hint - det blir lettere hver runde, men poengene venter ikke. | Guess the exact year from a clue - it gets easier each round, but the points don't wait. |
| 28 | Administrer quizene dine | Manage your quizzes |
| 29 | Åpne | Open |
| 30 | Ferdiglagde quizer publisert av en administrator - last ned en PDF med en gang, eller kopier en for å redigere. | Pre-made quizzes published by an admin - download a PDF right away, or copy one to edit. |
| 31 | Mine quizer | My quizzes <br>_også i App, MyQuizzesView, ReportProblemView_ |
| 32 | Se på, rediger eller last ned på nytt alt du har lagret. | Revisit, edit or re-download anything you've saved. |
| 33 | Foreslå et spørsmål | Suggest a question <br>_også i App, HomeView, ReportProblemView, SuggestQuestionView_ |
| 34 | Foreslå | Suggest |
| 35 | Legg til i den felles spørsmålsbanken - gjennomgås av en administrator, og kan uansett brukes i dine egne quizer. | Add to the shared question bank - admin-reviewed, and usable in your own quizzes either way. |
| 36 | Du er i gang med dagens quiz - svarene du har lagret venter på deg. | You've started today's quiz - the answers you saved are waiting for you. |
| 37 | Fortsett der du slapp | Pick up where you left off |
| 38 | Svarene dine er sendt inn. En administrator sjekker noen av dem - poengsummen kommer når alt er sjekket. | Your answers are in. An admin is checking some of them - your score arrives once everything has been checked. |
| 39 | Dagens quiz er levert. Et nytt sett med spørsmål kommer i morgen. | Today's quiz is done. A new set of questions arrives tomorrow. |
| 40 | Se resultatet | See the result |
| 41 | 15 tilfeldige spørsmål i pubquiz-stil - fritekst, et nytt sett hver dag. | 15 random questions, pub-quiz style - free text, a fresh set every day. |
| 42 | Spill dagens quiz | Play today's quiz <br>_også i HomeView_ |
| 43 | Levert | Submitted |
| 44 | Sendt inn | Sent in |
| 45 | I gang | In progress |

## FiveOhOneView  ·  `/501`
_src/views/FiveOhOneView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Start på 501, trekk fra verdien av kastet ditt, første som sjekker ut mellom 0 og -10 vinner. Dartregler gjelder - alt over 180, eller ett av de ni uoppnåelige utsjekktallene, gir null. | Start at 501, subtract your throw's value, first to checkout between 0 and -10 wins. Darts scoring applies - anything over 180, or one of the nine unreachable checkout numbers, scores zero. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | Send telefonen rundt - ett kast hver, frem og tilbake. | Pass the phone around - one throw each, back and forth. |
| 5 | Du og én venn, hver på sin egen enhet med en felles romkode. | You and one friend, each on your own device with a shared room code. |
| 6 | Usikker på hvordan det fungerer? Se et eksempel | Not sure how it works? See an example <br>_også i FlashbackView, MultiplayerGridView, PenaltyShootoutView, StartingXiBattleView …_ |
| 7 | La oss si at kategorien er «Premier League-kamper». Du står på 501, og du søker etter en spiller - si en med | Say the category is "Premier League appearances." You're on 501, and you search for a player - say one with |
| 8 | kamper. Det er under 180 og ikke ett av de uoppnåelige tallene, så det gir full poengsum: du står nå på | appearances. That's under 180 and not one of the unreachable numbers, so it scores in full: you're now on |
| 9 | Senere i spillet står du på | Later in the game you're sitting on |
| 10 | . Du kaster en spiller med | . You throw a player with |
| 11 | kamper - for høyt til å telle i dart (maks er 180), så det gir | appearances - too high to count in darts (max is 180), so it scores |
| 12 | null | zero |
| 13 | og totalen din endres ikke. Et kast på akkurat | and your total doesn't move. Another throw of exactly |
| 14 | ville også gitt null - det er ett av de ni tallene som ikke kan treffes med tre piler, utsjekksmessig. | would also score zero - it's one of the nine numbers that can't be hit with three darts, checkout-wise. |
| 15 | Når du er nær, si at du står på | Once you're close, say you're on |
| 16 | og du kaster en spiller med | and you throw a player with |
| 17 | kamper - det ville tatt deg til | appearances - that would take you to |
| 18 | , forbi null men fortsatt innenfor -10-vinduet, så du lander trygt og er «i vinduet». Hvis du i stedet hadde kastet en verdi som tok deg under -10, er kastet bust - totalen din går tilbake til det den var før. | , past zero but still within the -10 window, so you land safely and you're "in the window." If instead you'd thrown a value that took you below -10, that throw busts - your total reverts to what it was before. |
| 19 | 501 spilles kun én mot én, der enheten sendes rundt mellom kastene. | 501 is strictly 1v1, passing the device between throws. |
| 20 | Ingen kategorier ennå - be en administrator legge til en. | No categories yet - ask an admin to add one. |
| 21 | 🎲 Velg en tilfeldig kategori | 🎲 Pick a random category |
| 22 | Spill | Play |
| 23 | 501 spilles kun én mot én. | 501 is strictly 1v1. |
| 24 | Kategori: | Category: |
| 25 | ↻ Annen kategori | ↻ Different category |
| 26 | Samme spill, ulike enheter - du og én venn, med en felles romkode. | Same game, different devices - you and one friend, sharing a room code. |
| 27 | vises for den andre spilleren | shown to the other player |
| 28 | Valgt ✓ | Selected ✓ |
| 29 | + Velg | + Select |
| 30 | Del denne koden med vennen din. Begge spillerne må bli med før verten starter. | Share this code with your friend. Both players need to join before the host starts. |
| 31 | Frakoblet | Disconnected |
| 32 | Finner en ny… | Finding another… |
| 33 | har blitt med · nøyaktig 2 trengs for å starte | joined · need exactly 2 to start |
| 34 | Det finnes ingen andre kategorier å bytte til. | There are no other categories to switch to. |
| 35 | Kunne ikke bytte kategori. | Could not change the category. |

## FlashbackView  ·  `/flashback`
_src/views/FlashbackView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Gjett det nøyaktige året ut fra et hint - det er vanskelig først, og blir lettere for hver runde ingen treffer. | Guess the exact year from a clue - it's hard at first, then gets easier each round nobody nails it. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | Hver runde skjuler et ekte år bak opptil 5 hint, vist ett om gangen - vanskeligste først, letteste sist. Etter det første hintet bytter spillerne på å gjette ett år hver. Du må treffe det | Each round hides a real year behind up to 5 clues, shown one at a time - hardest first, easiest last. After the first clue, players take turns guessing a year each. You have to hit it |
| 5 | nøyaktig | exactly |
| 6 | for å få poeng - og jo tidligere du treffer, jo mer er det verdt: med 4 hint er riktig gjetning på hint 1 verdt 4 poeng, hint 2 verdt 3, og så videre ned til 1 poeng på det siste hintet. | to score - and the earlier you nail it, the more it's worth: with 4 clues, guessing right on clue 1 is worth 4 points, clue 2 is worth 3, and so on down to 1 point on the last clue. |
| 7 | Ingen riktig? Neste hint avsløres, og gjettingen fortsetter - år som allerede er prøvd forblir synlige for alle. | Nobody right? The next clue reveals, and guessing continues - already-tried years stay visible to everyone. |
| 8 | Fortsatt ingen på det siste hintet? Den som er | Still nobody by the last clue? Whoever's |
| 9 | nærmest i den siste gjetningsrunden | closest on that final round of guesses |
| 10 | får poenget for det siste hintet i stedet - ved likt får alle på delt plass full poengsum. | scores the last clue's point instead - a tie means everyone tied scores in full. |
| 11 | Høyest totalsum over alle rundene vinner spillet. | Highest total across every round wins the game. |
| 12 | En selskapsquiz der enheten sendes rundt. Gjett det nøyaktige året ut fra et hint - det er vanskelig først, og blir lettere for hver runde ingen treffer. | A pass-the-device party quiz. Guess the exact year from a clue - it's hard at first, then gets easier each round nobody nails it. |
| 13 | Antall runder | Number of rounds |
| 14 | Runder | Rounds |
| 15 | Frakoblet | Disconnected |
| 16 | har blitt med · minst 2 trengs for å starte | joined · need at least 2 to start <br>_også i ImposterView, MultiplayerGridView, StartingXiBattleView, TensionView_ |

## HomeView  ·  `/`
_src/views/HomeView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lag egne quizer og spill sammen | Make your own quizzes and play together |
| 2 | Lag en quiz | Create a quiz <br>_også i tips, MyQuizzesView, QuizGeneratorView, ReportProblemView_ |
| 3 | Velg kategorier og vanskelighetsgrad, bytt ut spørsmål og skriv ut quizen. | Pick categories and difficulty, swap out questions and print the quiz. |
| 4 | Ukens grid | Weekly grid |
| 5 | Gjett alle svarene som passer ukens tema før du går tom for forsøk. | Guess every answer that fits the week's theme before you run out of strikes. |
| 6 | Selskapsspill | Party games |
| 7 | Tension, Imposter, Bullseye og mer - på én skjerm, eller hver på sin egen telefon med en romkode. | Tension, Imposter, Bullseye and more - on one screen, or each on your own phone with a room code. |
| 8 | Legg til i den felles banken - en administrator gjennomgår det, og du kan bruke det i dine egne quizer. | Add to the shared bank - an administrator reviews it, and you can use it in your own quizzes. |
| 9 | 15 nye spørsmål hver dag | 15 new questions every day |
| 10 | Logg inn eller opprett en gratis konto for å fortsette. | Sign in or create a free account to continue. |

## ImposterView  ·  `/imposter`
_src/views/ImposterView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | De fleste rutene passer faktisk til temaet - noen få er bevisste imposters. Snu ruter sammen og prøv å unngå dem. Færrest imposter-treff vinner. | Most of these tiles genuinely fit the theme - a few are deliberate imposters. Flip tiles as a group and try to avoid them. Fewest imposter hits wins. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | Du har et spill i gang. | You have a game in progress. |
| 5 | Antall brett | Number of boards <br>_også i StartingXiBattleView_ |
| 6 | Hvordan skal brettene velges? | How should the boards be picked? <br>_også i StartingXiBattleView_ |
| 7 | Vis hvor mange impostere hvert brett har | Show how many imposters each board has |
| 8 | Antallet varierer fra brett til brett. Uten avhuking må dere gjette på hvor mange som gjemmer seg. | The number varies from board to board. Leave it unticked and you have to guess how many are hiding. |
| 9 | Velg brett → | Pick boards → <br>_også i StartingXiBattleView_ |
| 10 | Samme spill, ulike enheter - del en romkode med 1-4 venner i stedet for å sende én telefon rundt. | Same game, different devices - share a room code with 1-4 friends instead of passing one phone around. |
| 11 | Brett | Boards |
| 12 | Velg nøyaktig | Pick exactly <br>_også i MultiplayerGridView, StartingXiBattleView_ |
| 13 | brett | board |
| 14 | valgt | chosen |
| 15 | ruter | tiles <br>_også i ImposterGame, OnlineImposterGame_ |
| 16 | Valgt ✓ | Selected ✓ |
| 17 | + Velg | + Select |
| 18 | Frakoblet | Disconnected |
| 19 | Ingen brett ennå - be en administrator legge til ett. | No boards yet - ask an admin to add one. |
| 20 | treff | hits <br>_også i ImposterBoardEnd_ |

## JoinGuestView  ·  `/join, /join/:code`
_src/views/JoinGuestView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Har du fått en romkode fra noen som er vert for et spill? Skriv den inn under - du trenger ingen konto, bare et navn slik at de andre spillerne vet hvem du er. | Got a room code from someone hosting a game? Enter it below - no account needed, just a name so the other players know who you are. |
| 2 | Skriv inn romkoden du har fått av verten. | Enter the room code the host gave you. |
| 3 | Skriv inn et navn, så de andre ser hvem du er. | Enter a name so the others can see who you are. |
| 4 | Har du en konto? Logg inn i stedet | Have an account? Sign in instead |
| 5 | Denne romtypen støttes ikke her. | This room's game type isn't supported here. |
| 6 | Fant ikke rommet - sjekk koden og prøv igjen. | Could not find that room - check the code and try again. |

## LeagueCreateView  ·  `/ligaer/ny`
_src/views/LeagueCreateView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Du får en kode du kan dele, så kan vennene dine bli med. | You'll get a code to share so your friends can join. |
| 2 | Opprett ligaen | Create league |
| 3 | Navn på ligaen | League name |
| 4 | F.eks. Lunsjgjengen | E.g. The lunch crew |
| 5 | Gi ligaen et navn. | Give the league a name. |
| 6 | Kunne ikke opprette ligaen. | Couldn't create the league. |

## LeagueJoinView  ·  `/liga/:code`
_src/views/LeagueJoinView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Invitasjon til en liga | League invitation |
| 2 | Bli med i ligaen | Join the league |
| 3 | Ligaer spilles på dagens quiz. Logg inn eller lag en gratis konto for å bli med. | Leagues are played on the daily quiz. Sign in or create a free account to join. |
| 4 | Logg inn og bli med | Sign in and join |
| 5 | Ligaer krever en konto, siden poengene dine lagres over tid. Logg ut som gjest og logg inn med en konto. | Leagues need an account, since your scores are kept over time. Leave as a guest and sign in with an account. |
| 6 | Fant ikke ligaen | League not found |
| 7 | Til ligaene dine | Go to your leagues |
| 8 | {0} spiller¦{0} spillere | {0} player¦{0} players <br>_også i DailyQuizScoreboardModal, PlayerSetup_ |
| 9 | Oppgjørene for denne sesongen er allerede trukket. Du kan bli med nå og spille fra neste sesong. | This season's matchups have already been drawn. You can join now and play from next season. |
| 10 | Medlemmene ser poengene dine i ligaen. Du må svare på dagens quiz samme dag for at det skal telle. | Members can see your scores in the league. You have to answer the daily quiz on the same day for it to count. |
| 11 | Medlemmene ser poengene dine i ligaen. Dagene i sesongen du allerede har tatt dagens quiz, teller også. | Members see your points in the league. Days of the season you've already taken the daily quiz count too. |
| 12 | Åpne ligaen | Open the league |
| 13 | Logg inn eller opprett en gratis konto for å bli med i ligaen. | Sign in or create a free account to join the league. |
| 14 | Kunne ikke bli med i ligaen. | Couldn't join the league. |
| 15 | Sjekk koden og prøv igjen. | Check the code and try again. |

## LeagueView  ·  `/ligaer/:id(\\d+), /admin/leagues/:id(\\d+)`
_src/views/LeagueView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ligakode | League code <br>_også i LeaguesView_ |
| 2 | Inviter | Invite |
| 3 | Kopier lenke | Copy link |
| 4 | Del | Share |
| 5 | Admin - bare lesing | Admin - read only |
| 6 | Sesong {0} | Season {0} <br>_også i LeagueCardItem_ |
| 7 | med sluttspill | with playoffs |
| 8 | Ligaen er klar! Inviter vennene dine | Your league is ready! Invite your friends |
| 9 | Inviter venner | Invite friends <br>_også i InviteLinkButton_ |
| 10 | {0} av {1} har spilt | {0} of {1} have played |
| 11 | Du har spilt i dag. | You've played today. |
| 12 | Fri runde i dag - dagens quiz teller likevel på snittet ditt. | No matchup for you today - the daily quiz still counts towards your average. |
| 13 | Ingen spillere ennå. | No players yet. |
| 14 | DU | YOU <br>_også i DailyQuizScoreboardModal, DailyQuizWeeklyPanel_ |
| 15 | Spiller | Player <br>_også i TensionGame, TensionPreview_ |
| 16 | Kamper | Matchups |
| 17 | K | P |
| 18 | Seier | Win |
| 19 | S | W |
| 20 | Uavgjort | Draw <br>_også i leagueFormat_ |
| 21 | U | D |
| 22 | Tap | Loss |
| 23 | T | L |
| 24 | Quizpoeng | Quiz points |
| 25 | Quiz | Quiz |
| 26 | Poeng | Score <br>_også i WeeklyGridPlayView_ |
| 27 | Form | Form |
| 28 | Snitt | Average |
| 29 | Beste | Best |
| 30 | Totalt | Total <br>_også i TensionGame, TensionPreview_ |
| 31 | Siste dager | Last days |
| 32 | (har forlatt ligaen) | (has left the league) |
| 33 | De fire øverste etter serien går til sluttspill. | The top four after the regular season go to the playoffs. |
| 34 | Ved likt i et sluttspillmøte går den som endte høyest i serien videre. | If a playoff match is tied, the player who finished higher in the regular season goes through. |
| 35 | Du må svare samme dag for at quizen skal telle. Svar som venter på gjennomgang telles når de er sjekket. | You have to answer on the same day for the quiz to count. Answers waiting for review count once they're checked. |
| 36 | Alle dager i sesongen du har tatt quizen teller - også quizer tatt senere fra arkivet, så lenge sesongen ikke er over. Svar som venter på gjennomgang telles når de er sjekket. | Every day of the season you've taken the quiz counts - including quizzes taken later from the archive, as long as the season isn't over. Answers waiting for review count once they're checked. |
| 37 | Forlat ligaen | Leave league |
| 38 | Oppgjørene trekkes når sesongen starter. | The matchups are drawn when the season starts. |
| 39 | Ingen dager ennå. | No days yet. |
| 40 | Mine kamper | My matches |
| 41 | Alle kamper | All matches |
| 42 | Ved likt går den som endte høyest i serien videre. | On a tie, the player who finished higher in the regular season goes through. |
| 43 | Fri runde | No matchup <br>_også i LeagueMyMatches_ |
| 44 | Vis hele terminlisten ({0} dag til)¦Vis hele terminlisten ({0} dager til) | Show the full schedule ({0} more day)¦Show the full schedule ({0} more days) |
| 45 | Sluttspill | Playoffs <br>_også i LeagueSeasonForm_ |
| 46 | Dager på rad nå / lengste | Days in a row now / longest |
| 47 | Rekke | Streak |
| 48 | Rekke: dager på rad du har spilt nå, og den lengste i sesongen. | Streak: days in a row you've played up to now, and the longest this season. |
| 49 | Dine oppgjør, alle sesonger | Your matchups, all seasons |
| 50 | Seier – uavgjort – tap. | Win – draw – loss. |
| 51 | styrer ligaen | runs the league |
| 52 | fra neste sesong | from next season |
| 53 | Endre sesongen før den starter | Change the season before it starts |
| 54 | Start ny sesong | Start a new season |
| 55 | Den nåværende sesongen avsluttes i går, og den nye starter når du velger. | The current season ends as of yesterday, and the new one starts when you choose. |
| 56 | Lagre endringene | Save changes |
| 57 | Start sesongen | Start the season |
| 58 | Slett ligaen | Delete league |
| 59 | {0} og {1} til | {0} and {1} more |
| 60 | Best snitt | Best average <br>_også i LeagueRecap_ |
| 61 | Beste dag | Best day <br>_også i LeagueRecap_ |
| 62 | Lengste rekke | Longest streak |
| 63 | {0} dag¦{0} dager | {0} day¦{0} days |
| 64 | snitt {0} | average {0} <br>_også i LeagueRecap_ |
| 65 | Delt 1.-plass · {0} | Shared 1st place · {0} |
| 66 | Tabell | Table |
| 67 | Oppgjør | Matchups |
| 68 | Dag for dag | Day by day |
| 69 | Medlemmer ({0}) | Members ({0}) |
| 70 | Head-to-head trenger minst to spillere. Sesongen starter så snart noen blir med - del koden. | Head-to-head needs at least two players. The season starts as soon as someone joins - share the code. |
| 71 | Du ble med etter at oppgjørene ble trukket, så du er med fra neste sesong. | You joined after the matchups were drawn, so you'll play from next season. |
| 72 | Sesongen starter {0}. Oppgjørene trekkes da, blant alle som er med. | The season starts on {0}. The matchups are drawn then, among everyone who has joined. |
| 73 | Sesongen starter {0}. | The season starts on {0}. |
| 74 | S | W <br>_også i LeagueMyMatches_ |
| 75 | U | D <br>_også i LeagueMyMatches_ |
| 76 | T | L <br>_også i LeagueMyMatches_ |
| 77 | Kunne ikke laste ligaen. | Couldn't load the league. |
| 78 | Lenken er kopiert. | Link copied. |
| 79 | Kunne ikke kopiere. Koden er {0}. | Couldn't copy. The code is {0}. |
| 80 | Bli med i ligaen min på quizzes.no! | Join my league on quizzes.no! |
| 81 | Fjerne {0} fra ligaen? | Remove {0} from the league? |
| 82 | Noe gikk galt - prøv igjen. | Something went wrong - please try again. <br>_også i LoginDialog_ |
| 83 | Sesongen er lagret. | Season saved. |
| 84 | Forlate ligaen? Resultatene dine blir stående i sesongene du har spilt. | Leave the league? Your results stay in the seasons you played. |
| 85 | Slette ligaen for alle? Alle sesonger og resultater forsvinner, og det kan ikke angres. | Delete the league for everyone? All seasons and results will be gone, and this can't be undone. |

## LeaguesView  ·  `/ligaer`
_src/views/LeaguesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Konkurrer med vennene dine på dagens quiz - head-to-head eller på poeng. | Compete with your friends on the daily quiz - head-to-head or on points. |
| 2 | Skriv inn koden du har fått. | Enter the code you were given. |
| 3 | Global liga | Global league |
| 4 | Alle som spiller dagens quiz. Ukens vinner kåres hver søndag. | Everyone who plays the daily quiz. The week's winner is crowned every Sunday. |
| 5 | Du er ikke med i noen egne ligaer ennå. Opprett en og del koden med vennene dine. | You're not in any leagues of your own yet. Create one and share the code with your friends. |
| 6 | Kunne ikke laste ligaene dine. | Couldn't load your leagues. |

## MultiplayerGridView  ·  `/grid-battle`
_src/views/MultiplayerGridView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Bytt på å gjette - gjetter du riktig, avsløres ruten (og du får ett poeng), gjetter du feil, mister du et liv. Spillet fortsetter til et grid er helt løst eller alle er tomme for liv. | Take turns guessing - get it right and the tile reveals (and you score a point), get it wrong and you lose a life. Play continues until a grid is fully solved or everyone's out of lives. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | La oss si at gridets tema er | Say the grid's theme is |
| 5 | «Toppscorere for en fotballklubb forrige sesong.» | "Top scorers for a football club last season." |
| 6 | Det er et brett med skjulte ruter, der hver viser et lite hint før den er løst - som | It's a board of hidden tiles, each one showing a small hint before it's solved - like |
| 7 | «FW \| 14» | "FW \| 14" |
| 8 | for en spiss med 14 mål. | for a forward with 14 goals. |
| 9 | Når det er din tur, søker du etter spilleren du tror passer til en av de skjulte rutene, og sender inn en gjetning. | On your turn, you search for whichever player you think matches one of the hidden tiles and submit a guess. |
| 10 | Gjett riktig | Guess right <br>_også i PenaltyShootoutView, StartingXiBattleView_ |
| 11 | - ruten snus og avslører bildet og navnet, og du får ett poeng. | - that tile flips over to reveal the photo and name, and you score a point. |
| 12 | Gjett feil | Guess wrong <br>_også i PenaltyShootoutView, StartingXiBattleView_ |
| 13 | - du mister ett av livene dine (5 som standard). | - you lose one of your lives (5 by default). <br>_også i PenaltyShootoutView, StartingXiBattleView_ |
| 14 | Uansett går turen videre til neste spiller. Hver spiller har sine egne liv, så det å bli slått ut avslutter ikke spillet for alle andre - brettet fortsetter til det enten er helt løst, eller alle spillere er tomme for liv. | Either way, the turn passes to the next player. Each player has their own separate lives, so getting eliminated doesn't end the game for everyone else - the board keeps going until it's either fully solved, or every player's out of lives. |
| 15 | Et helt spill er 2-4 grids spilt etter hverandre, der alles poeng legges sammen på tvers av alle - den som har høyest sum til slutt vinner. | A full game is 2-4 grids played back to back, with everyone's points added up across all of them - whoever has the highest total at the end wins. |
| 16 | En flerspillerversjon av Ukens grid der enheten sendes rundt. Bytt på å gjette - gjetter du riktig, avsløres ruten (og du får ett poeng), gjetter du feil, mister du et liv. Spillet fortsetter til et grid er helt løst eller alle er tomme for liv. | A pass-the-device multiplayer version of Weekly Grid. Take turns guessing - get it right and the tile reveals (and you score a point), get it wrong and you lose a life. Play continues until a grid is fully solved or everyone's out of lives. |
| 17 | Antall grids | Number of grids |
| 18 | Hvordan skal gridene velges? | How should the grids be picked? |
| 19 | Velg grids → | Pick grids → |
| 20 | Stokker gridene dine… | Shuffling your grids… |
| 21 | Samme spill, ulike enheter - del en romkode med 1-3 venner i stedet for å sende én telefon rundt. | Same game, different devices - share a room code with 1-3 friends instead of passing one phone around. <br>_også i StartingXiBattleView_ |
| 22 | grid | grid(s) |
| 23 | valgt | chosen |
| 24 | å finne | to find <br>_også i MultiplayerGridGame, OnlineGridBattleGame_ |
| 25 | Valgt ✓ | Selected ✓ |
| 26 | + Velg | + Select |
| 27 | Frakoblet | Disconnected |
| 28 | Ingen grids tilgjengelige ennå. | No grids available yet. |
| 29 | Fant bare {0} grid - trenger minst {1}. Prøv å velge selv, eller be en administrator legge til flere grids. | Only found {0} grid(s) - need at least {1}. Try picking your own, or ask an admin to add more grids. |

## MyQuizzesView  ·  `/my-quizzes`
_src/views/MyQuizzesView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Publisert av en administrator - kopier en for å få din egen versjon du kan redigere. | Published by an admin - copy one to get your own editable version. |
| 2 | spørsmål | questions |
| 3 | Kopierer… | Copying… |
| 4 | Kopier til Mine quizer | Copy to My Quizzes |
| 5 | Quizer du har lagret selv. Å lage en quiz lagrer den ikke automatisk. | Quizzes you've explicitly saved. Generating one doesn't save it automatically. |
| 6 | Ingen lagrede quizer ennå. Lag en på siden | No saved quizzes yet. Generate one on the |
| 7 | , og trykk deretter «Lagre i Mine quizer» | page, then hit "Save to My Quizzes" |
| 8 | , eller kopier en | , or copy a |
| 9 | quizmal | quiz template |
| 10 | for å komme i gang | to get started |
| 11 | spørsmål · lagret | questions · saved |
| 12 | Vis og rediger | View & edit |
| 13 | Lager på nytt… | Regenerating… |
| 14 | Dupliser og lag på nytt | Duplicate & regenerate |
| 15 | Dette er en nylig laget kopi - trykk «Lagre som ny» når du er fornøyd med den. | This is a freshly regenerated copy - hit "Save as new" once you're happy with it. |
| 16 | Bruk knappene ↑ / ↓ for å endre rekkefølgen, eller forkast/bytt ut spørsmål - trykk deretter «Oppdater» for å lagre endringene. | Use the ↑ / ↓ buttons to reorder, or discard/replace questions - then hit "Update" to save your changes. |
| 17 | Ta med svar i PDF | Include answers in PDF <br>_også i QuizGeneratorView_ |
| 18 | Forbereder PDF… | Preparing PDF… <br>_også i QuizGeneratorView_ |
| 19 | Last ned som PDF | Download as PDF <br>_også i QuizGeneratorView_ |
| 20 | Lagret ✓ | Saved ✓ |
| 21 | Lagre som ny | Save as new |
| 22 | Oppdaterer… | Updating… |
| 23 | Oppdatert ✓ | Updated ✓ |
| 24 | Oppdater | Update |
| 25 | Slette denne quizen? | Delete this quiz? |
| 26 | «{0}» fjernes for godt. Dette kan ikke angres. | '{0}' will be permanently removed. This can't be undone. |
| 27 | Forkaste endringene? | Discard changes? <br>_også i QuizGeneratorView_ |
| 28 | Du har ulagrede endringer i denne quizen. Hvis du går tilbake, mister du dem med mindre du lagrer først. | You have unsaved changes to this quiz. Going back will lose them unless you save first. |
| 29 | Forkast og gå tilbake | Discard & go back |
| 30 | Forlate denne quizen? | Leave this quiz? <br>_også i QuizGeneratorView_ |
| 31 | Du har ulagrede endringer i denne quizen. Hvis du forlater siden, mister du dem med mindre du lagrer først. | You have unsaved changes to this quiz. Navigating away will lose them unless you save first. |
| 32 | Forlat likevel | Leave anyway <br>_også i QuizGeneratorView_ |
| 33 | «{0}» er lagt til i Mine quizer. | "{0}" added to My Quizzes. |
| 34 | Kunne ikke kopiere malen. | Could not copy that template. |
| 35 | Kunne ikke laste de lagrede quizene dine. | Could not load your saved quizzes. |
| 36 | Kunne ikke laste quizen. | Could not load that quiz. |
| 37 | {0} (kopi) | {0} (copy) |
| 38 | Kunne ikke lage quizen på nytt. | Could not regenerate that quiz. |
| 39 | Quizen er slettet. | Quiz deleted. |
| 40 | Kunne ikke slette quizen. | Could not delete that quiz. |
| 41 | Kunne ikke lage PDF-en. | Could not generate the PDF. <br>_også i QuizGeneratorView_ |
| 42 | Kunne ikke oppdatere quizen. | Could not update the quiz. |
| 43 | Kunne ikke lagre quizen. | Could not save the quiz. <br>_også i QuizGeneratorView_ |

## PenaltyShootoutView  ·  `/penalty-shootout`
_src/views/PenaltyShootoutView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Straffekonkurranse | Penalty Shootout <br>_også i App, adminMenu, StartingXiBattleView_ |
| 2 | Gjett hvem som tok hvert straffespark, i riktig rekkefølge - gjetter du riktig, avsløres sparket (og du får ett poeng), gjetter du feil, mister du et liv. Spill alene, eller send enheten rundt og bytt på. | Guess who took each penalty, in real order - get it right and the kick reveals (and you score a point), get it wrong and you lose a life. Play solo, or pass the device around and take turns. |
| 3 | Du har en straffekonkurranse i gang. | You have a shootout in progress. |
| 4 | Fortsett | Resume |
| 5 | Lukk | Dismiss |
| 6 | Du | You |
| 7 | Hvordan skal konkurransen velges? | How should the shootout be picked? |
| 8 | Sjekker… | Checking… <br>_også i AdventAdminGate_ |
| 9 | Velg konkurranse → | Pick a shootout → |
| 10 | Et konkurransebrett viser hvert spark i den virkelige rekkefølgen, delt på lag - et lite merke viser allerede om hvert enkelt ble | A shootout board shows every kick in the real order it happened, split by side - a small badge already shows whether each one was |
| 11 | scoret | scored |
| 12 | eller | or |
| 13 | bommet | missed |
| 14 | , men ikke hvem som tok det. | , but not who took it. |
| 15 | Søk etter en spiller du tror tok ett av de skjulte sparkene, og send inn en gjetning. | Search for a player you think took one of the hidden kicks and submit a guess. |
| 16 | - sparket avslører navnet og bildet deres, og du får ett poeng. | - that kick reveals their name and photo, and you score a point. |
| 17 | Spiller du alene, er det bare deg mot brettet. Med venner går turen videre til neste spiller etter hver gjetning - hver spiller har sine egne liv, så konkurransen fortsetter til den enten er helt løst, eller alle er tomme for liv. | Playing solo, it's just you against the board. With friends, the turn passes to the next player after every guess - each player has their own separate lives, so the shootout keeps going until it's either fully solved, or everyone's out of lives. |
| 18 | Velg en straffekonkurranse | Choose a shootout |
| 19 | Ingen straffekonkurranser tilgjengelige ennå. | No shootouts available yet. |
| 20 | spark | kick |
| 21 | Spill | Play |
| 22 | Bra jobba! | Nice work! |
| 23 | Du fant {0} spark.¦Du fant {0} spark. | You found {0} kick.¦You found {0} kicks. |
| 24 | Kunne ikke laste straffekonkurranser. | Could not load shootouts. |
| 25 | Ingen straffekonkurranser tilgjengelige ennå - prøv å velge selv, eller be en administrator legge til noen. | No shootouts available yet - try picking your own, or ask an admin to add some. |
| 26 | Ingen andre straffekonkurranser tilgjengelige. | No other shootouts available. |
| 27 | Kunne ikke laste en annen straffekonkurranse. | Could not load another shootout. |

## PrivacyPolicyView  ·  `/privacy`
_src/views/PrivacyPolicyView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Personvernerklæring | Privacy Policy <br>_også i App_ |
| 2 | Hvem vi er | Who this is |
| 3 | Quizzes (quizzes.no) drives av en privatperson, ikke et selskap. For spørsmål om personvern, eller for å utøve rettighetene nedenfor, kontakt | Quizzes (quizzes.no) is operated by an individual, not a company. For any privacy question or to exercise the rights below, contact |
| 4 | Hva vi samler inn | What we collect |
| 5 | Kontoinformasjon: | Account info: |
| 6 | e-postadressen og navnet ditt, enten fra Google-innlogging eller fra registrering med e-post og passord (da lagres en sikkert hashet - aldri i klartekst - kopi av passordet ditt). | your email address and name, either from Google sign-in or from registering with an email and password (in which case a securely hashed - never plain-text - copy of your password is stored). |
| 7 | Innhold du lager: | Content you create: |
| 8 | quizer du lager eller lagrer, spørsmål du sender inn til den felles spørsmålsbanken, og eventuelle problemrapporter eller tilbakemeldinger du sender inn, inkludert fritekst du skriver. | quizzes you build or save, questions you submit for the shared question bank, and any problem reports or feedback you send in, including free-text you write. |
| 9 | Spillhistorikk: | Gameplay history: |
| 10 | hvilke ukentlige grids/brett du har fullført og poengene dine, slik at du kan fortsette på dem og se dine egne tidligere resultater. | which weekly grids/boards you've completed and your scores, so you can resume them and see your own past results. |
| 11 | Flerspillerrom: | Multiplayer rooms: |
| 12 | hvis du er vert for eller blir med i et live-rom, visningsnavnet ditt og et tilkoblingssignal mens spillet pågår. | if you host or join a live room, your display name and a connection heartbeat while the game is active. |
| 13 | Gjester: | Guests: |
| 14 | å bli med i et rom som gjest (uten konto) lagrer bare et valgt visningsnavn for den økten - ingenting annet, og det opprettes ingen konto. | joining a room as a guest (no account) only ever stores a chosen display name for that session - nothing else, and no account is created. |
| 15 | Vi samler ikke inn betalingsinformasjon, nasjonale ID-numre eller noen særlige kategorier av personopplysninger (helse, religion osv.). | We do not collect payment information, government ID numbers, or any special category of data (health, religion, etc.). |
| 16 | Hvorfor vi behandler dem | Why we process it |
| 17 | For å drifte kontoen din og la deg bruke funksjonene du registrerer deg for (avtale). | To run your account and let you use the features you sign up for (contract). |
| 18 | For å holde nettstedet sikkert og hindre misbruk, f.eks. ved å begrense gjentatte mislykkede innloggingsforsøk (berettiget interesse). | To keep the site secure and prevent abuse, e.g. rate-limiting repeated failed sign-ins (legitimate interest). |
| 19 | Der du aktivt har sagt ja, for eksempel Googles egen cookie for innlogging (samtykke - se våre | Where you've actively opted in, such as Google Sign-In's own cookie (consent - see our |
| 20 | retningslinjer for informasjonskapsler | Cookie Policy <br>_også i CookieConsentBanner_ |
| 21 | Hvem andre som ser dem | Who else sees it |
| 22 | Vi bruker noen få eksterne tjenester for å drifte nettstedet, som alle er databehandlere på våre vegne: | We use a small number of external services to run the site, all acting as data processors on our behalf: |
| 23 | - for å verifisere innlogginger med «Fortsett med Google», og for å sende transaksjons-e-post (nullstilling av passord, e-postbekreftelse) via Gmail. Googles egen personvernerklæring gjelder for deres håndtering av disse dataene. | - to verify "Continue with Google" sign-ins, and to send transactional email (password reset, email verification) via Gmail. Google's own privacy policy applies to their handling of this data. |
| 24 | - huser selve applikasjonen, i et datasenter i EU (Frankfurt). | - hosts the application itself, in an EU (Frankfurt) data center. |
| 25 | Databaseleverandøren vår | Our database provider |
| 26 | - lagrer dataene beskrevet ovenfor, i en EU-region. | - stores the data described above, in an EU region. |
| 27 | Vi selger aldri dataene dine, bruker dem ikke til reklame og deler dem ikke med datameglere. | We never sell your data, and don't use it for advertising or share it with data brokers. |
| 28 | Hvor lenge vi beholder dem | How long we keep it |
| 29 | Kontoen din og innholdet som er knyttet til den beholdes til du sletter kontoen (se nedenfor) - vi har ingen automatisk utløpstid for aktive kontoer. | Your account and the content tied to it is kept until you delete your account (see below) - we don't have an automatic expiry for active accounts. |
| 30 | Data fra flerspillerrom (hvem som ble med, visningsnavn) slettes automatisk innen 24 timer etter at et spill er ferdig eller et rom er forlatt. | Multiplayer room data (who joined, display names) is automatically deleted within 24 hours of a game finishing or a room being abandoned. |
| 31 | Lenker for nullstilling av passord og e-postbekreftelse utløper etter 30 minutter og kan ikke brukes på nytt. | Password-reset and email-verification links expire after 30 minutes and aren't reusable. |
| 32 | Dine rettigheter | Your rights |
| 33 | Etter personvernforordningen (GDPR) og personopplysningsloven kan du: | Under GDPR and the Norwegian Personal Data Act, you can: |
| 34 | Få innsyn og eksportere | Access & export |
| 35 | dataene dine - last ned alt vi har om deg fra | your data - download everything we hold on you from your |
| 36 | kontosiden | Account |
| 37 | din. | page. |
| 38 | Slette | Erase |
| 39 | kontoen og personopplysningene dine - også fra | your account and personal data - also from your |
| 40 | din. Innhold du har bidratt med til den felles spørsmålsbanken eller meldt inn beholdes, men avidentifiseres (ikke lenger knyttet til deg) i stedet for å slettes helt, siden det allerede er delt med eller gjennomgått av andre. | page. Content you contributed to the shared question bank or reported is kept but de-identified (no longer linked to you) rather than deleted outright, since it's already been shared with or reviewed by others. |
| 41 | Rette | Correct |
| 42 | uriktige opplysninger - oppdater navnet ditt når som helst, eller kontakt oss for det du ikke kan endre selv. | inaccurate info - update your name any time, or contact us for anything you can't change yourself. |
| 43 | Protestere mot eller begrense | Object or restrict |
| 44 | behandlingen, eller stille spørsmål om noe av det ovenstående - kontakt oss på adressen øverst på denne siden. | processing, or ask questions about any of the above - contact us using the address at the top of this page. |
| 45 | Hvis du ikke er fornøyd med svaret vårt, kan du klage til Datatilsynet, | If you're not satisfied with our response, you can complain to Norway's data protection authority, |
| 46 | Barn | Children |
| 47 | Denne tjenesten er ikke rettet mot barn under 13 år, og vi samler ikke bevisst inn data fra noen under den alderen. | This service isn't directed at children under 13, and we don't knowingly collect data from anyone under that age. |
| 48 | Sikkerhet | Security |
| 49 | Passord hashes (lagres aldri i klartekst), trafikken er kryptert (HTTPS), og tilgang til administratorfunksjoner er begrenset separat. Ingen systemer er helt sikre, men vi tar rimelige, vanlige forholdsregler. | Passwords are hashed (never stored in plain text), traffic is encrypted (HTTPS), and access to admin functionality is separately restricted. No system is perfectly secure, but we take reasonable, standard precautions. |
| 50 | Endringer | Changes |
| 51 | Hvis denne erklæringen endres på en vesentlig måte, oppdaterer vi datoen over. | If this policy changes in a meaningful way, we'll update the date above. |

## QuizGeneratorView  ·  `/generate`
_src/views/QuizGeneratorView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Steg 2 av 2 - Gå gjennom og fullfør | Step 2 of 2 - Review & finalize |
| 2 | Steg 1 av 2 - Sett opp | Step 1 of 2 - Configure |
| 3 | + Foreslå et spørsmål | + Suggest a question |
| 4 | Velg språk, vanskelighetsgrad og hvor mange spørsmål du vil ha fra hver kategori. | Pick a language, a difficulty range, and how many questions you want from each category. |
| 5 | f.eks. Saras 30-årsquiz | e.g. Sarah's 30th Birthday Quiz |
| 6 | Språk | Language |
| 7 | Kategorier og hvor mange spørsmål fra hver | Categories & how many questions from each |
| 8 | Laster kategorier… | Loading categories… |
| 9 | Ingen | No |
| 10 | kategorier ennå - legg først til noen spørsmål på det språket på administrasjonssiden. | categories yet - add some questions in that language in the admin page first. |
| 11 | Færre spørsmål | Decrease question count |
| 12 | Flere spørsmål | Increase question count |
| 13 | Fjern kategori | Remove category |
| 14 | Avanserte valg | Advanced options |
| 15 | Vanskelighetsgrad | Difficulty range |
| 16 | (1 = lettest, 10 = vanskeligst) | (1 = easiest, 10 = hardest) <br>_også i QuestionFormModal_ |
| 17 | Min | Min |
| 18 | Laveste vanskelighetsgrad | Minimum difficulty |
| 19 | Maks | Max |
| 20 | Høyeste vanskelighetsgrad | Maximum difficulty |
| 21 | Ta med mine egne innsendte spørsmål | Include my own submitted questions |
| 22 | også de som fortsatt venter eller er avvist - bare du kan bruke disse | even ones still pending or rejected - only you can draw from these |
| 23 | Lager… | Generating… |
| 24 | Lag quiz | Generate quiz |
| 25 | Eller start tom og søk etter bestemte spørsmål → | Or start blank & search for specific questions → |
| 26 | spørsmål | questions |
| 27 | ← Tilbake til innstillinger | ← Back to settings |
| 28 | Bruk knappene ↑ / ↓ for å endre rekkefølgen på spørsmålene. | Use the ↑ / ↓ buttons to reorder questions. |
| 29 | Ingen spørsmål her ennå - legg til en tilfeldig gruppe, eller søk etter bestemte, under. | No questions here yet - add a random batch, or search for specific ones, below. |
| 30 | Lagret i Mine quizer ✓ | Saved to My Quizzes ✓ |
| 31 | Lagre i Mine quizer | Save to My Quizzes |
| 32 | Du har forkastet, byttet ut eller endret rekkefølgen på spørsmål i denne quizen. Hvis du går tilbake til innstillingene, mister du disse endringene med mindre du allerede har lagret quizen. | You've discarded, replaced or reordered questions in this quiz. Going back to settings will lose those changes unless you've already saved this quiz. |
| 33 | Tilbake til innstillinger | Back to settings |
| 34 | Du har forkastet, byttet ut eller endret rekkefølgen på spørsmål i denne quizen. Hvis du forlater siden, mister du disse endringene med mindre du allerede har lagret quizen. | You've discarded, replaced or reordered questions in this quiz. Navigating away will lose those changes unless you've already saved this quiz. |
| 35 | Kunne ikke laste kategorier fra serveren. | Could not load categories from the server. |
| 36 | Lett | Easy |
| 37 | Middels | Medium |
| 38 | Vanskelig | Hard |
| 39 | Min quiz | My Quiz |
| 40 | Kunne ikke lage en quiz. Prøv andre filtre. | Could not generate a quiz. Try different filters. |

## ReportProblemView  ·  `/report-problem`
_src/views/ReportProblemView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Meld fra om et problem | Report a problem |
| 2 | ← Tilbake til oversikten | ← Back to dashboard <br>_også i SuggestQuestionView_ |
| 3 | Funnet en feil, noe forvirrende, eller innhold som må rettes? Si fra til oss. | Found a bug, something confusing, or content that needs fixing? Let us know. |
| 4 | Hvilken del av appen? | Which part of the app? |
| 5 | Usikker / generelt | Not sure / general |
| 6 | Ukens grid | Weekly grid |
| 7 | Administrasjonssider | Admin pages |
| 8 | Noe annet | Something else |
| 9 | Hva skjedde? | What happened? |
| 10 | Beskriv problemet - jo flere detaljer, jo lettere er det å spore opp. | Describe the problem - the more detail, the easier it is to track down. |
| 11 | Send inn rapport | Submit report |
| 12 | Dine rapporter | Your reports |
| 13 | Du har ikke meldt fra om noe ennå. | You haven't reported anything yet. |
| 14 | Kunne ikke laste rapportene dine. | Could not load your reports. |
| 15 | Beskriv hva som skjedde. | Please describe what happened. |
| 16 | Rapporten er sendt inn. | Report submitted. |
| 17 | Kunne ikke sende inn rapporten. | Could not submit the report. |

## ResetPasswordView  ·  `/reset-password`
_src/views/ResetPasswordView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Nullstill passordet ditt | Reset your password |
| 2 | Denne lenken mangler nullstillingskode - åpne lenken fra e-posten din på nytt, eller be om en ny fra innloggingssiden. | This link is missing its reset token - open the link from your email again, or request a new one from the sign-in page. |
| 3 | Tilbake til innlogging | Back to sign in <br>_også i VerifyEmailView_ |
| 4 | Passordet er oppdatert | Password updated |
| 5 | Du er logget inn - sender deg videre… | You're signed in - taking you onwards… |
| 6 | Velg et nytt passord for kontoen din. | Choose a new password for your account. |
| 7 | Minst 8 tegn | At least 8 characters <br>_også i LoginDialog_ |
| 8 | Bekreft passord | Confirm password |
| 9 | Skriv det inn igjen | Type it again |
| 10 | Lagre nytt passord | Save new password |
| 11 | Passordet må være minst 8 tegn. | Password must be at least 8 characters. |
| 12 | Passordet kan høyst være 72 tegn. | The password can be at most 72 characters. |
| 13 | Passordene er ikke like. | Passwords don't match. |
| 14 | Passordet er oppdatert, og du er logget inn. | Your password is updated and you're signed in. |
| 15 | Kunne ikke nullstille passordet - lenken kan ha utløpt. | Could not reset your password - the link may have expired. |

## StartingXiBattleView  ·  `/starting-xi-battle`
_src/views/StartingXiBattleView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Bytt på å gjette - gjetter du riktig, avsløres drakten (og du får ett poeng), gjetter du feil, mister du et liv. Spillet fortsetter til et brett er helt løst eller alle er tomme for liv. | Take turns guessing - get it right and the shirt reveals (and you score a point), get it wrong and you lose a life. Play continues until a board is fully solved or everyone's out of lives. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | En annen måte å teste Starting XI-kunnskapen din på - gjett hvem som tok hvert spark, i riktig rekkefølge. | A different way to test your Starting XI knowledge - guess who took each kick, in real order. |
| 5 | Brettet er ett lags startellever fra en virkelig kamp, f.eks. | The board is one team's starting lineup from a real match, e.g. |
| 6 | Arsenals XI i Community Shield 2014 | Arsenal's XI in the 2014 Community Shield |
| 7 | . Når det er din tur, søk etter en spiller du tror startet den kampen og send inn en gjetning. | . On your turn, search for a player you think started that match and submit a guess. |
| 8 | - drakten snus og avslører spilleren, og du får ett poeng. | - that shirt flips over to reveal the player, and you score a point. |
| 9 | Uansett går turen videre til neste spiller. Et helt spill er 2-4 brett spilt etter hverandre, der alles poeng legges sammen på tvers av alle - den som har høyest sum til slutt vinner. | Either way, the turn passes to the next player. A full game is 2-4 boards played back to back, with everyone's points added up across all of them - whoever has the highest total at the end wins. |
| 10 | En flerspillerversjon av Starting XI der enheten sendes rundt. Bytt på å gjette - gjetter du riktig, avsløres drakten (og du får ett poeng), gjetter du feil, mister du et liv. Spillet fortsetter til et brett er helt løst eller alle er tomme for liv. | A pass-the-device multiplayer version of Starting XI. Take turns guessing - get it right and the shirt reveals (and you score a point), get it wrong and you lose a life. Play continues until a board is fully solved or everyone's out of lives. |
| 11 | Stokker laguttakene dine… | Shuffling your lineups… |
| 12 | Brett | Boards |
| 13 | brett | board |
| 14 | valgt | selected |
| 15 | Valgt ✓ | Selected ✓ |
| 16 | + Velg | + Select |
| 17 | Frakoblet | Disconnected |
| 18 | Ingen brett tilgjengelige ennå. | No boards available yet. |
| 19 | Fant bare {0} brett - trenger minst {1}. Prøv å velge selv, eller be en administrator legge til flere brett. | Only found {0} board(s) - need at least {1}. Try picking your own, or ask an admin to add more boards. |

## StartingXiListView  ·  `/starting-xi`
_src/views/StartingXiListView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Gjett alle spillerne som startet en bestemt kamp. Feil gjetninger koster deg et liv. | Guess every player who started a specific match. Wrong guesses cost you a life. |
| 2 | Ingen Starting XI-brett denne uken ennå - kom tilbake snart, eller be en administrator publisere ett. | No Starting XI board this week yet - check back soon, or ask an admin to publish one. |
| 3 | Vis | Show |
| 4 | tidligere brett | previous boards <br>_også i WeeklyGridListView_ |
| 5 | Ingen tidligere brett ennå. | No previous boards yet. <br>_også i WeeklyGridListView_ |
| 6 | Det du finner på hvert av ukens brett legges sammen fra mandag til søndag - høyest sum vinner. | What you find on each of this week's boards adds up Monday to Sunday - the highest total wins. <br>_også i WeeklyGridListView_ |
| 7 | Hvordan det gikk med alle på dette brettet. | How everyone did on this board. <br>_også i StartingXiPlayView_ |
| 8 | Ingen har fullført dette brettet ennå. | Nobody has completed this board yet. <br>_også i StartingXiPlayView_ |
| 9 | Kunne ikke laste ukens Starting XI-brett. | Could not load this week's Starting XI boards. |
| 10 | Spill | Play |
| 11 | Vis | View |
| 12 | Fortsett | Continue |
| 13 | Fullført · {0}/{1} funnet | Completed · {0}/{1} found <br>_også i WeeklyGridListView_ |
| 14 | Pågår · {0}/{1} funnet | In progress · {0}/{1} found <br>_også i WeeklyGridListView_ |
| 15 | Ikke startet | Not started <br>_også i WeeklyGridListView_ |

## StartingXiPlayView  ·  `/starting-xi/:id`
_src/views/StartingXiPlayView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | ← Alle brett | ← All boards |
| 2 | funnet | found <br>_også i WeeklyGridPlayView_ |
| 3 | Perfekt - du fant hele laget! | Perfect - you found the whole XI! |
| 4 | Brettet er over. | Board over. |
| 5 | Du fant | You found <br>_også i WeeklyGridPlayView_ |
| 6 | før du viste resten. | before revealing the rest. <br>_også i WeeklyGridPlayView_ |
| 7 | Tom for liv. | Out of lives. |
| 8 | Vis resten | Reveal the rest |
| 9 | Søk etter en spiller… | Search for a player… <br>_også i MultiplayerLineupGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 10 | Søk etter en spiller | Search for a player <br>_også i MultiplayerLineupGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 11 | Gi opp og vis gjenstående svar | Give up & reveal remaining answers <br>_også i WeeklyGridPlayView_ |
| 12 | Kunne ikke laste dette brettet. | Could not load this board. |
| 13 | Kunne ikke sende inn gjetningen. | Could not submit that guess. <br>_også i OnlineFlashbackGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, WeeklyGridPlayView_ |
| 14 | Kunne ikke vise de gjenstående svarene. | Could not reveal the remaining answers. |

## SuggestQuestionView  ·  `/suggest-question`
_src/views/SuggestQuestionView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Send inn et spørsmål til gjennomgang av en administrator. Hvis det godkjennes, blir det en del av den felles spørsmålsbanken for alle. Hvis det avvises, ser du hvorfor her - og du kan uansett bruke det i dine egne quizer. | Submit a question for admin review. If it's approved, it joins the shared question bank for everyone. If it's rejected, you'll see why here - and you can still use it in your own quizzes either way. |
| 2 | Spørsmål | Question |
| 3 | f.eks. Hva er hovedstaden i Norge? | e.g. What is the capital of Norway? |
| 4 | Vanskelighetsgrad | Difficulty |
| 5 | 1 (lett) - 10 (vanskelig) | 1 (easy) - 10 (hard) |
| 6 | Språk | Language |
| 7 | Svar | Answer |
| 8 | Dette svaret kan endre seg over tid (f.eks. en gjeldende rekord eller tittelinnehaver) | This answer could change over time (e.g. a current record or title-holder) |
| 9 | Send inn til gjennomgang | Submit for review |
| 10 | Dine innsendinger | Your submissions |
| 11 | Du har ikke sendt inn noen spørsmål ennå. | You haven't submitted any questions yet. |
| 12 | Kunne ikke laste innsendingene dine. | Could not load your submissions. |
| 13 | Spørsmål, kategori og svar må fylles ut. | Question, category and answer are all required. <br>_også i QuestionFormModal_ |
| 14 | Sendt inn til gjennomgang. | Submitted for review. |
| 15 | Kunne ikke sende inn spørsmålet. | Could not submit that question. |
| 16 | Venter på gjennomgang | Pending review |
| 17 | Godkjent | Approved <br>_også i AdminAdventPanel_ |

## TensionView  ·  `/tension`
_src/views/TensionView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Gjett så nær posisjon 10 på listen som du tør - går du for langt inn i «tension»-sonen, koster det deg. | Guess as close to position 10 on the list as you dare - go too far past it into "tension" territory and it costs you. |
| 2 | Lukk | Dismiss |
| 3 | Fortsett | Resume |
| 4 | Si at spørsmålet er | Say the question is |
| 5 | «Nevn en av de 10 mest søkte matingrediensene på Google i 2023» | "Name one of the 10 most-searched cooking ingredients on Google in 2023" |
| 6 | (et oppdiktet eksempel, bare for å illustrere). Det finnes en rangert liste med 10 riktige svar som ingen kan se ennå: | (a made-up example, just to illustrate). There's a ranked list of 10 correct answers nobody can see yet: |
| 7 | Plass 1: Salt | Rank 1: Salt |
| 8 | - det mest åpenbare gjettet. Trygt, men bare verdt | - the obvious guess. Safe, but only worth |
| 9 | 1 poeng | 1 point |
| 10 | Plass 5: Hvitløk | Rank 5: Garlic |
| 11 | - litt mindre åpenbart. Verdt | - a bit less obvious. Worth |
| 12 | 5 poeng | 5 points |
| 13 | Plass 10: Basilikum | Rank 10: Basil |
| 14 | - det mest risikable trygge svaret. Verdt | - the riskiest safe answer. Worth |
| 15 | 10 poeng | 10 points |
| 16 | - jo nærmere 10, jo mer belønnes du for å teste flaksen. | - the closer to 10, the more you're rewarded for pushing your luck. |
| 17 | Men rett etter listen ligger en felle - et «tension»-svar som | But just past the list sits a trap - a "tension" answer like |
| 18 | . Det virker like sannsynlig som Basilikum, men kom ikke med blant de 10 beste. Gjetter du det, mister du | . It seems just as plausible as Basil, but it didn't make the top 10. Guess it and you lose |
| 19 | . Gjetter du noe helt urelatert, som | . Guess something unrelated entirely, like |
| 20 | Sjokolade | Chocolate |
| 21 | , mister du | , and you lose |
| 22 | 3 poeng | 3 points |
| 23 | Spillerne bytter på å gjette ett svar hver, og ingen kan gjenta et svar noen andre allerede har brukt den runden. Når alle har svart, avsløres hele listen - hvem som gjettet hva, og hvor mye det ga. | Players take turns guessing one answer each, and nobody can repeat an answer someone else already used that round. Once everyone's answered, the whole list reveals - who guessed what, and how it scored. |
| 24 | En selskapsquiz der enheten sendes rundt. Gjett så nær posisjon 10 på listen som du tør - går du for langt inn i «tension»-sonen, koster det deg. | A pass-the-device party quiz. Guess as close to position 10 on the list as you dare - go too far past it into "tension" territory and it costs you. |
| 25 | Antall spørsmål | Number of questions |
| 26 | Samme spill, ulike enheter - alle svarer fra sin egen telefon i stedet for å sende én rundt. | Same game, different devices - everyone answers from their own phone instead of passing one around. |
| 27 | Spørsmål | Questions |
| 28 | Frakoblet | Disconnected |
| 29 | Fant bare {0} spørsmål i denne kategorien - trenger minst {1}. Prøv en annen kategori eller be en administrator legge til flere. | Only found {0} question(s) in this category - need at least {1}. Try a different category or ask an admin to add more. |

## VerifyEmailView  ·  `/verify-email`
_src/views/VerifyEmailView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Bekreft e-postadressen din | Verify your email |
| 2 | Denne lenken mangler bekreftelseskode - åpne lenken fra e-posten din på nytt. | This link is missing its verification token - open the link from your email again. |
| 3 | Bekrefter… | Verifying… |
| 4 | Et øyeblikk. | One moment. |
| 5 | Du er bekreftet! | You're verified! |
| 6 | Logger deg inn… | Signing you in… <br>_også i LoginDialog_ |
| 7 | Kunne ikke bekrefte lenken | Couldn't verify that link |
| 8 | Denne bekreftelseslenken er ugyldig eller har utløpt - be om en ny fra innloggingssiden. | This verification link is invalid or has expired - request a new one from the sign-in page. |

## WeeklyGridListView  ·  `/weekly-grid`
_src/views/WeeklyGridListView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ukens grid | Weekly grid |
| 2 | Gjett alle svarene som passer ukens tema. Feil gjetninger koster deg et liv. | Guess every answer that fits the week's theme. Wrong guesses cost you a strike. |
| 3 | Ingen aktivt grid denne uken ennå - kom tilbake snart, eller be en administrator publisere ett. | No active grid this week yet - check back soon, or ask an admin to publish one. |
| 4 | å finne · uke | to find · week of |
| 5 | Vis | Show |
| 6 | Hvordan det gikk med alle på dette gridet. | How everyone did on this grid. <br>_også i WeeklyGridPlayView_ |
| 7 | Ingen har fullført dette gridet ennå. | Nobody has completed this grid yet. <br>_også i WeeklyGridPlayView_ |
| 8 | Kunne ikke laste ukens grids. | Could not load this week's grids. |
| 9 | Spill | Play |
| 10 | Vis | View |
| 11 | Fortsett | Continue |

## WeeklyGridPlayView  ·  `/weekly-grid/:id`
_src/views/WeeklyGridPlayView.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Alle grids | All grids |
| 2 | Spillet er ferdig - du fant dem alle! | Game complete - you found them all! |
| 3 | av dem ble funnet i overtid, så dette var ikke en ren løsning - men bra jobba uansett. | of those were found during Overtime, so this wasn't a clean solve - but nice work regardless. |
| 4 | Spillet er over. | Game over. |
| 5 | Overtid - flere gjetninger koster ikke liv, og teller ikke mot en ren løsning. | Overtime - further guesses don't cost strikes, and won't count toward a clean solve. |
| 6 | Spillet er over - tom for liv. | Game over - out of strikes. |
| 7 | . Vis resten, eller fortsett i overtid bare for moro skyld. | . Reveal the rest, or keep going in Overtime just for fun. |
| 8 | Søk etter et svar… | Search for an answer… <br>_også i MultiplayerGridGame, OnlineGridBattleGame_ |
| 9 | Søk etter et svar | Search for an answer <br>_også i MultiplayerGridGame, OnlineGridBattleGame_ |
| 10 | Fortsett i overtid | Continue in Overtime |
| 11 | Vis gjenstående svar | Reveal remaining answers |
| 12 | Funnet i overtid | Found during Overtime |
| 13 | Gi opp dette gridet? | Give up on this grid? |
| 14 | Dette avslutter forsøket ditt og viser alle gjenstående svar. Du kan ikke fortsette å gjette på dette brettet etterpå. | This ends your attempt and reveals every remaining answer. You won't be able to keep guessing on this board afterward. |
| 15 | Gi opp | Give up |
| 16 | Perfekt løst! | Perfect clear! |
| 17 | Du fant alle | You found all |
| 18 | - uten behov for overtid. | - no Overtime needed. |
| 19 | Du kom i mål til slutt! | Got there in the end! |
| 20 | Du fullførte gridet, med litt hjelp fra overtid. | You completed the grid, with a little help from Overtime. |
| 21 | Ingen skam i det | No shame in that |
| 22 | - ta en titt på det du gikk glipp av under. | - take a look at what you missed below. |
| 23 | Fortsett | Continue |
| 24 | Riktig | Correct |
| 25 | Feil | Wrong |
| 26 | Kunne ikke laste dette gridet. | Could not load this grid. |
| 27 | Riktig - {0}! | Correct - {0}! |
| 28 | Feil gjetning | Wrong guess |
| 29 | Kunne ikke starte overtid. | Could not start overtime. |
| 30 | Kunne ikke vise svarene. | Could not reveal the answers. |

# Komponenter (deler av sider)

## AddSubjectsModal
_src/components/AddSubjectsModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Legg til nye emner | Add new subjects |
| 2 | Legg til | Add |
| 3 | nytt emne | new subject |
| 4 | nye emner | new subjects |
| 5 | Disse navnene ble ikke funnet i | These names weren't found in |
| 6 | . Rett eventuelle skrivefeil under, fjern avhukingen for de du ikke vil legge til, og legg til resten som nye emner med en gang - du slipper å forlate siden og importere på nytt. | . Fix any typos below, uncheck any you don't want to add, then add the rest as new subjects right away - no need to leave this page and re-import. |
| 7 | verdi: | value: |
| 8 | Legg til {0} emne¦Legg til {0} emner | Add {0} subject¦Add {0} subjects |
| 9 | La til {0} emne i "{1}".¦La til {0} emner i "{1}". | Added {0} subject to "{1}".¦Added {0} subjects to "{1}". |
| 10 | Kunne ikke legge til emnene. | Could not add those subjects. |

## AdminAdventPanel
_src/components/AdminAdventPanel.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Fyll ut de 24 lukene i forkant, og gå gjennom hva spillerne skrev når en luke er over. | Fill in the 24 doors ahead of time, and go through what the players wrote when a door is over. |
| 2 | Søknader om å endre svar | Requests to change answers |
| 3 | Ingen venter på svar. | None waiting for an answer. |
| 4 | Svarer du ja, kan spilleren sende inn luka én gang til før midnatt. | If you say yes, the player can send in the door once more before midnight. |
| 5 | Sendte inn: | Sent in: |
| 6 | joker | joker |
| 7 | satset | risked |
| 8 | Melding til spilleren (valgfritt) | Message to the player (optional) |
| 9 | Ja, la hen endre | Yes, let them change |
| 10 | Nei | No |
| 11 | Tidligere søknader ({0}) | Earlier requests ({0}) |
| 12 | ditt svar: | your reply: |
| 13 | {0} åpne klager | {0} open complaints |
| 14 | ferdig utfylt | filled in |
| 15 | over - svarene må gjennomgås | over - answers need review |
| 16 | åpne klager fra spillere | open complaints from players |
| 17 | F.eks. Land med bokstaven T i navnet | E.g. Countries with the letter T in the name |
| 18 | Type luke | Type of door |
| 19 | Ditt ene svar (gullsvaret) | Your one answer (the gold answer) |
| 20 | Dine 4 svar (skjult for spillerne) | Your 4 answers (hidden from the players) |
| 21 | Wildcard | Wildcard <br>_også i advent_ |
| 22 | {0} spillere har allerede svart - type og svar kan ikke endres lenger. Bruk gjennomgangen under for å rette hvordan svar leses. | {0} players have already answered - the type and answers can't be changed any more. Use the review below to fix how answers are read. |
| 23 | Andre svar som passer kategorien (valgfritt) | Other answers that fit the category (optional) |
| 24 | Ett svar per linje | One answer per line |
| 25 | Alle de 4 svarene til en spiller må passe kategorien for å få 5 poeng - ellers kunne man bare skrive tull. Dine egne svar passer alltid. Legg inn andre svar som passer her; svar som ikke står her, regnes som feil til du godkjenner dem i gjennomgangen. Listen kan utvides selv etter at spillere har svart. | All 4 of a player's answers must fit the category to get 5 points - otherwise they could just write nonsense. Your own answers always fit. Add other fitting answers here; answers that aren't listed count as not fitting until you approve them in the review. The list can be extended even after players have answered. |
| 26 | Lagre luka | Save the door |
| 27 | Spillerne skriver fortsatt 4 svar - bare ett av dem trenger å treffe. | Players still write 4 answers - only one of them needs to hit. |
| 28 | Gjennomgang | Review |
| 29 | {0} spillere har svart | {0} players have answered |
| 30 | Svar som er skrevet likt som ditt, teller automatisk (stor/liten bokstav, aksenter og tegnsetting spiller ingen rolle). Rett opp resten her - valget gjelder alle som skrev det samme. | Answers written the same as yours count automatically (upper/lower case, accents and punctuation don't matter). Fix the rest here - your choice applies to everyone who wrote the same thing. |
| 31 | Spillmesteren har {0} poeng på denne luka akkurat nå. | The game master has {0} points on this door right now. |
| 32 | {0} åpne | {0} open |
| 33 | burde | should |
| 34 | passe i kategorien | fit the category |
| 35 | telle som | count as |
| 36 | telle | count |
| 37 | {0} klager på samme svar | {0} complaints about the same answer |
| 38 | Begrunnelse til spilleren (valgfritt) | Reason for the player (optional) |
| 39 | Avvis klagen | Turn down |
| 40 | Tell som… | Count as… |
| 41 | Passer kategorien | Fits the category |
| 42 | Godta | Accept <br>_også i CookieConsentBanner_ |
| 43 | Alle klagene er behandlet. | All complaints have been handled. |
| 44 | Godtar du en klage, teller svaret for alle som skrev det samme, og alle klager på det svaret blir godtatt. Retter du svaret i «Per svar», blir klagen godtatt automatisk. | Accepting a complaint makes the answer count for everyone who wrote the same, and every complaint about it is accepted. Correcting the answer under “By answer” accepts the complaint automatically. |
| 45 | Behandlede klager ({0}) | Handled complaints ({0}) |
| 46 | Åpne igjen | Reopen |
| 47 | Per svar | By answer |
| 48 | Per spiller | By player |
| 49 | Samle like stavemåter | Group similar spellings |
| 50 | {0} stavemåter | {0} spellings |
| 51 | Ulike valg - sett alle til… | Mixed - set all to… |
| 52 | Alle automatisk | All automatic |
| 53 | Ingen teller som treff | None count as a hit |
| 54 | Alle passer kategorien | All fit the category |
| 55 | Alle = {0} | All = {0} |
| 56 | Tell alle som «{0}» | Count all as “{0}” |
| 57 | Ligner på «{0}» - tell som det | Looks like “{0}” - count it |
| 58 | samlet av deg | grouped by you |
| 59 | Flytt til gruppe | Move to group |
| 60 | Legg «{0}» sammen med… | Put “{0}” together with… |
| 61 | Ta ut - egen gruppe | Take out - own group |
| 62 | Automatisk gruppering igjen | Automatic grouping again |
| 63 | Automatisk | Automatic |
| 64 | Teller IKKE som treff | Does NOT count as a match |
| 65 | Passer kategorien (ikke treff) | Fits the category (not a match) |
| 66 | Poengene er slik de står nå, med rettelsene dine. | Points as they stand now, with your corrections. |
| 67 | Poengene er slik de ville stått hvis luka stengte nå. | Points as they would be if the door closed now. |
| 68 | Joker | Joker |
| 69 | Risiko | Risk |
| 70 | ikke treff | no match |
| 71 | {0} p | {0} pts |
| 72 | Ingen spillere med det navnet. | No players with that name. |
| 73 | Stengt - gjennomgås | Closed - to review |
| 74 | {0} klage er ikke behandlet.¦{0} klager er ikke behandlet. | {0} complaint has not been handled.¦{0} complaints have not been handled. |
| 75 | Angre godkjenning | Undo approval |
| 76 | Godkjenn resultatet | Approve the result |
| 77 | Kunne ikke godta klagen. | Could not accept the complaint. |
| 78 | Kunne ikke avvise klagen. | Could not turn down the complaint. |
| 79 | Kunne ikke åpne klagen igjen. | Could not reopen the complaint. |
| 80 | over | over |
| 81 | åpner senere | opens later |
| 82 | Luka er åpen. Spillerne ser resultatet fra {0}, som endelig - du har allerede godkjent det. | The door is open. Players see the result from {0}, as final - you have already approved it. |
| 83 | Luka er åpen. Spillerne ser resultatet fra {0}, merket «foreløpig» til du godkjenner det. | The door is open. Players see the result from {0}, marked “preliminary” until you approve it. |
| 84 | Spillerne ser resultatet som endelig. Retter du noe nå, endres poengene likevel. | Players see the result as final. If you correct something now, the points still change. |
| 85 | Luka er stengt. Spillerne ser resultatet nå, merket «foreløpig» til du godkjenner det. | The door is closed. Players see the result now, marked “preliminary” until you approve it. |
| 86 | fikk ja - har endret | got a yes - has changed |
| 87 | fikk ja - har ikke endret ennå | got a yes - hasn't changed yet |
| 88 | fikk nei | got a no |
| 89 | luka stengte før du svarte | the door closed before you replied |
| 90 | Kunne ikke lagre svaret. | Couldn't save your reply. |
| 91 | ikke ferdig | not finished |
| 92 | Kunne ikke laste gjennomgangen. | Couldn't load the review. |
| 93 | Kunne ikke lagre luka. | Couldn't save the door. |
| 94 | passer, ikke treff | fits, not a match |
| 95 | passer ikke | doesn't fit |
| 96 | Kunne ikke flytte svaret. | Couldn't move the answer. |
| 97 | Kunne ikke lagre. | Couldn't save. |

## AdminDailyQuizQuestionsModal
_src/components/AdminDailyQuizQuestionsModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Rett opp et feil spørsmål eller svar her - det er samme spørsmål som i spørsmålsbanken. | Fix a wrong question or answer right here - it's the same question as in the question bank. |
| 2 | Quizspørsmål | Quiz questions |
| 3 | Kunne ikke laste spørsmålene til denne quizen. | Could not load this quiz's questions. |
| 4 | Spørsmålet er oppdatert. | Question updated. |

## AdminJump
_src/components/AdminJump.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Hopp til en admin-side | Jump to an admin page |
| 2 | Skriv for å hoppe til en side - for eksempel «jul» eller «501» | Type to jump to a page - for example “advent” or “501” |
| 3 | Søk etter en admin-side | Search for an admin page |
| 4 | Ingen sider passer «{0}». | No pages match “{0}”. |
| 5 | velg | choose |
| 6 | åpne | open |
| 7 | lukk | close |

## AdminShell
_src/components/AdminShell.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Adminmeny | Admin menu |
| 2 | Vis hele menyen | Show the full menu |
| 3 | Bare ikoner | Icons only |
| 4 | Logg ut | Log out <br>_også i App_ |
| 5 | Meny | Menu |
| 6 | Admin | Admin |
| 7 | Hopp til… | Jump to… |

## AdventAdminGate
_src/components/AdventAdminGate.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Denne siden er bare for spillmesteren - skriv inn passordet. | This page is only for the game master - enter the password. |
| 2 | Gå inn | Enter |
| 3 | Feil passord. | Wrong password. |
| 4 | For mange forsøk. Prøv igjen senere. | Too many attempts. Try again later. |
| 5 | Kunne ikke sjekke passordet. | Couldn't check the password. |

## AdventBanner
_src/components/AdventBanner.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Premie til vinneren | Prize for the winner |
| 2 | {0} t {1} min | {0} h {1} min <br>_også i DailyQuizHeroPages_ |
| 3 | {0} min | {0} min <br>_også i DailyQuizHeroPages_ |
| 4 | Åpner 1. desember | Opens 1 December |
| 5 | Om {0} dag - 24 luker der du tenker som spillmesteren og samler poeng.¦Om {0} dager - 24 luker der du tenker som spillmesteren og samler poeng. | In {0} day - 24 doors where you think like the game master and collect points.¦In {0} days - 24 doors where you think like the game master and collect points. |
| 6 | Se kalenderen | See the calendar |
| 7 | Julekalender · {0}. desember | Advent calendar · {0} December |
| 8 | Du har tatt luke {0} | You've done door {0} |
| 9 | Neste luke åpner om {0}. | The next door opens in {0}. |
| 10 | Det var siste luke - resultatene kommer etter midnatt. | That was the last door - results come after midnight. |
| 11 | Dagens luke er åpen | Today's door is open |
| 12 | Tenk som spillmesteren. Luken stenger om {0}. | Think like the game master. The door closes in {0}. |
| 13 | Åpne luke {0} | Open door {0} |
| 14 | Julekalenderen er over | The advent calendar is over |
| 15 | Se hvordan det gikk - poengene dine, plassen din og de beste dagene. | See how it went - your points, your place and your best days. |
| 16 | Se oppsummeringen | See the recap |

## AdventRules
_src/components/AdventRules.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Hver dag fra 1. til 24. desember åpnes en ny luke med en kategori - for eksempel «land med T i navnet». | Every day from 1 to 24 December a new door opens with a category - for example "countries with a T in the name". |
| 2 | Du velger 4 svar du tror passer. Spillmesteren har i skjul valgt sine egne svar. | You pick 4 answers you think fit. The game master has secretly picked their own. |
| 3 | Hvert svar du har som matcher et av spillmesterens, gir poeng. Målet er å tenke likt som spillmesteren - men helst ikke like åpenbart som alle andre. | Each of your answers that matches one of the game master's earns points. The goal is to think like the game master - but preferably not as obviously as everyone else. |
| 4 | Luka er åpen hele dagen og stenger ved midnatt. Du får se over svarene før du sender dem inn - men når de er sendt, kan de ikke endres. Dagen etter får du se spillmesterens svar og poengene dine. | The door is open all day and closes at midnight. You get to look over your answers before sending them - but once sent, they can't be changed. The next day you see the game master's answers and your points. |
| 5 | Angrer du på svarene? Mens luka er åpen kan du søke spillmesteren om å få endre dem - med en begrunnelse og en innrømmelse du må skrive selv. Det er ingen garanti for ja. | Regret your answers? While the door is open you can ask the game master to let you change them - with a reason and a confession you must type yourself. A yes is not guaranteed. |
| 6 | Treffer ingen av spillerne et eneste av svarene, får spillmesteren poeng. | If none of the players hit a single answer, the game master scores points. |
| 7 | Spesielle luker | Special doors |
| 8 | Underveis dukker det opp luker med egne regler. Du ser hvilken type det er når luka åpnes. | Along the way, doors with their own rules appear. You see which kind it is when the door opens. |
| 9 | Jokeren | The joker |
| 10 | Du har 3 jokere i hele julekalenderen. Bruker du en på en luke, får du dobbelt så mange poeng på den luka. Huk av for jokeren før du sender inn svarene. | You have 3 jokers for the whole calendar. Use one on a door and you get double the points on that door. Tick the joker before you send your answers. |
| 11 | Får du minuspoeng, dobles de ikke. Jokeren velger du når du sender inn svarene - etterpå kan den ikke tas tilbake. Jokeren kan ikke brukes på finalen. | If you get minus points, they are not doubled. You choose the joker when you send your answers - afterwards it can't be taken back. The joker can't be used on the finale. |
| 12 | 1. plass: 5 Flax-lodd · 2. plass: 3 Flax-lodd · 3. plass: 1 Flax-lodd | 1st place: 5 Flax tickets · 2nd place: 3 Flax tickets · 3rd place: 1 Flax ticket |
| 13 | I tillegg trekkes én tilfeldig deltaker som vinner 1 Flax-lodd. | On top of that, one random player is drawn to win 1 Flax ticket. |
| 14 | Finalen 24. desember | The finale on 24 December |
| 15 | På julaften teller alle poeng tredoblet - så det er fortsatt mulig å ta igjen mye på siste luke. | On Christmas Eve all points count triple - so it's still possible to catch up a lot on the last door. |

## AnswerTriage
_src/components/AnswerTriage.vue_

| # | Norsk | English |
|---|---|---|
| 1 | rettet | graded |
| 2 | {0} igjen | {0} left <br>_også i FiveOhOnePlayerCard_ |
| 3 | Til listen | Back to the list |
| 4 | Spørsmål {0} | Question {0} <br>_også i DailyQuizHeroPages_ |
| 5 | Spilleren skrev | The player wrote |
| 6 | {0} spillere skrev dette¦{0} spillere skrev dette | {0} player wrote this¦{0} players wrote this |
| 7 | Andre svar på spørsmålet | Other answers to the question |
| 8 | Alt er rettet! | Everything is graded! |
| 9 | Hopp over | Skip |
| 10 | Tastatur: R eller → = riktig · F eller ← = feil · S = hopp over · Z = angre | Keyboard: R or → = correct · F or ← = wrong · S = skip · Z = undo |

## AthleteFormModal
_src/components/AthleteFormModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Rediger emne | Edit subject |
| 2 | Legg til et emne | Add a subject |
| 3 | f.eks. Harry Kane eller Gudfaren | e.g. Harry Kane, or The Godfather |
| 4 | f.eks. Tottenham Hotspur eller Warner Bros. | e.g. Tottenham Hotspur, or Warner Bros. <br>_også i ClubFormModal_ |
| 5 | Bilde-URL | Photo URL <br>_også i QuestionFormModal, TopicalQuestionModal_ |
| 6 | en lenke til et bilde på nett - vises når en spiller er gjettet | a hosted image link - shown once a player is guessed |
| 7 | eller lim inn en lenke over | or paste a link above <br>_også i ClubFormModal, QuestionFormModal_ |
| 8 | Flere bilder | Additional photos |
| 9 | valgfritt - lar ulike grids som bruker dette emnet vise et annet bilde | optional - lets different grids using this subject show a different picture |
| 10 | Last opp | Upload |
| 11 | Etikett (valgfritt), f.eks. Alternativ plakat | Label (optional), e.g. Alternate poster |
| 12 | + Legg til et bilde til | + Add another photo |
| 13 | Beskrivelser | Descriptions |
| 14 | valgfritt - et sitat et grid kan vise som hint i stedet for et bilde | optional - a quote a grid can show as the hint instead of a photo |
| 15 | f.eks. et sitat fra boken | e.g. a quote from the book |
| 16 | Etikett (valgfritt), f.eks. Åpningsreplikk | Label (optional), e.g. Opening line |
| 17 | + Legg til en beskrivelse til | + Add another description |
| 18 | Kunne ikke lagre emnet. | Could not save the subject. |

## BoardListToolbar
_src/components/BoardListToolbar.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Sorter etter | Sort by |
| 2 | Sortert stigende, klikk for synkende | Sorted ascending, click for descending |
| 3 | Sortert synkende, klikk for stigende | Sorted descending, click for ascending |
| 4 | Stigende | Ascending |
| 5 | Synkende | Descending |
| 6 | Søk… | Search… <br>_også i SearchableSelect_ |

## BullseyeAnswerModal
_src/components/BullseyeAnswerModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | {0} sin tur | {0}'s turn <br>_også i FlashbackGame, MultiplayerGridGame, MultiplayerLineupGame, PenaltyShootoutGame …_ |
| 2 | Svart så langt denne runden | Answered so far this round <br>_også i OnlineBullseyeGame, OnlineTensionGame, TensionAnswerModal_ |
| 3 | Skriv et navn… | Type any name… |
| 4 | Dette navnet er allerede brukt denne runden. | That name's already been used this round. |

## BullseyeGame
_src/components/BullseyeGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster spørsmålsvalg… | Loading question choices… <br>_også i TensionGame_ |
| 2 | Runde | Round <br>_også i FlashbackGame, OnlineBullseyeGame, OnlineFlashbackGame_ |
| 3 | , velg et spørsmål | , choose a question <br>_også i TensionGame_ |
| 4 | mulige svar | possible answers |
| 5 | Finner flere… | Finding more… <br>_også i ImposterGame, MultiplayerGridGame, MultiplayerLineupGame, OnlineGridBattleGame …_ |
| 6 | ↻ Vis 3 andre spørsmål | ↻ Show 3 different questions <br>_også i TensionGame_ |
| 7 | Laster spørsmålet… | Loading the question… |
| 8 | Kunne ikke laste denne runden. | Couldn't load this round. <br>_også i FlashbackGame_ |
| 9 | — venter — | — waiting — <br>_også i OnlineBullseyeGame, OnlineFlashbackGame, OnlineTensionGame, TensionGame_ |
| 10 | {0} sin tur - velg et navn | {0}'s turn - pick a name |
| 11 | Svar | Answers |
| 12 | Hopp over avsløringen | Skip reveal <br>_også i OnlineBullseyeGame, OnlineTensionGame, TensionGame_ |
| 13 | Fullfør spillet | Finish game <br>_også i FlashbackGame, MultiplayerGridGame, MultiplayerLineupGame, OnlineBullseyeGame …_ |
| 14 | Neste runde | Next round <br>_også i FlashbackGame, OnlineBullseyeGame, OnlineFlashbackGame_ |
| 15 | Kunne ikke laste neste runde - prøv igjen. | Could not load the next round - please try again. <br>_også i FlashbackGame, MultiplayerGridGame, MultiplayerLineupGame, TensionGame_ |
| 16 | Ingen andre spørsmål igjen å vise. | No other questions left to show. <br>_også i TensionGame_ |
| 17 | Kunne ikke laste andre spørsmål - prøv igjen. | Could not load other questions - please try again. <br>_også i TensionGame_ |
| 18 | Kunne ikke laste dette spørsmålet - prøv igjen. | Could not load this question - please try again. |

## BullseyeReveal
_src/components/BullseyeReveal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Nærmeste mulige svar | Closest possible answer |
| 2 | Riktig svar | Correct answer |
| 3 | Skjult til avsløringen | Hidden until revealed <br>_også i OnlineTensionGame, TensionGame_ |
| 4 | Blink! | Bullseye! |
| 5 | Ute · {0} | Out · {0} |
| 6 | unna | away |

## ClubFormModal
_src/components/ClubFormModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Rediger klubb | Edit club |
| 2 | Legg til en klubb | Add a club |
| 3 | Logo-URL | Logo URL |
| 4 | en lenke til et bilde på nett - eller last opp et under | a hosted image link - or upload one below |
| 5 | Last opp en logo | Upload a logo |
| 6 | Kunne ikke laste bildet - sjekk URL-en. | Couldn't load that image - double-check the URL. |
| 7 | Farge på hintmerket | Hint badge color |
| 8 | vises på grid-rutene i stedet for standard gull | shown on grid tiles instead of the default gold |
| 9 | #d8432b (la stå tom for standard gull) | #d8432b (leave blank for default gold) |
| 10 | Kunne ikke lagre klubben. | Could not save the club. |

## ConfirmModal
_src/components/ConfirmModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Er du sikker? | Are you sure? |
| 2 | Jobber… | Working… |

## CookieConsentBanner
_src/components/CookieConsentBanner.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Cookie-innstillinger | Cookie preferences |
| 2 | Dette nettstedet setter ingen egne informasjonskapsler. Innlogging med Google laster Googles eget innloggingsskript, som kan sette informasjonskapsler på Googles domene - det lastes først etter at du godtar nedenfor. Hvis du avslår, logger du i stedet inn med e-post og passord. Se våre | This site doesn't set cookies of its own. Signing in with Google loads Google's own sign-in script, which can set cookies on Google's domain - it only loads after you accept below. Declining just means signing in with email and password instead. See our |

## DailyQuizEasyMeter
_src/components/DailyQuizEasyMeter.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Basert på svarene til {0} spillere | Based on {0} players' answers |
| 2 | svarte riktig | got it right |

## DailyQuizHeroPages
_src/components/DailyQuizHeroPages.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forrige | Previous |
| 2 | spørsmål | questions |
| 3 | Bedre enn {0} % i dag | Better than {0}% today |
| 4 | #{0} av {1} | #{0} of {1} |
| 5 | Stenger om {0} | Closes in {0} |
| 6 | Se hvilke du bommet på under «Se resultatet». | See which ones you missed under "See the result". |
| 7 | Uka: {0} poeng | This week: {0} points |
| 8 | #{0} i ukestillingen | #{0} in the weekly standings |
| 9 | {0} dager på rad | {0} days in a row |
| 10 | Neste | Next <br>_også i LeagueMyMatches_ |
| 11 | Svarene | Your answers |
| 12 | Uka | Your week |
| 13 | Knallsterkt! | Brilliant! |
| 14 | Godt jobba! | Well done! |
| 15 | Ikke verst | Not bad |
| 16 | Bedre lykke i morgen | Better luck tomorrow |
| 17 | M | M |
| 18 | T | T |
| 19 | O | W |
| 20 | T | T |
| 21 | F | F |
| 22 | L | S |
| 23 | S | S |
| 24 | {0} svar venter på sjekk | {0} answers waiting to be checked |
| 25 | {0} riktige · {1} feil | {0} right · {1} wrong |
| 26 | årstallet ga {0} poeng | the year scored {0} points |

## DailyQuizScoreboardModal
_src/components/DailyQuizScoreboardModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ingen resultater ennå | No scores yet |
| 2 | Akkurat på snittet | Right at the average |
| 3 | Du er {0} over snittet | You're {0} above average |
| 4 | Du er {0} under snittet | You're {0} below average |
| 5 | Det er deg | That's you <br>_også i DailyQuizWeeklyPanel_ |
| 6 | snitt {0} / {1} | average {0} / {1} |
| 7 | Vis navnet mitt på denne topplisten | Show my name on this leaderboard |
| 8 | Lukk | Close |
| 9 | Hvordan det gikk med alle på denne quizen. | How everyone did on this quiz. |
| 10 | Ingen er ferdig rettet ennå. | Nobody's been fully graded yet. |

## DailyQuizWeeklyPanel
_src/components/DailyQuizWeeklyPanel.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ukens vinner | Weekly winner |
| 2 | Denne uken · | This week · |
| 3 | Ingen resultater denne uken ennå - vær den første. | No scores yet this week - be the first. |
| 4 | poeng | pts |
| 5 | Forrige uke | Last week |
| 6 | Delt | Tied |
| 7 | Noen av svarene den uken ble fortsatt gjennomgått | Some of that week's answers were still being reviewed |
| 8 | Foreløpig | Provisional |
| 9 | Alle vinnere | All winners |
| 10 | Vinnere | Winners |
| 11 | Lukk | Close |
| 12 | Flest seiere | Most wins |
| 13 | Alle uker | All weeks |
| 14 | Poengene fra hver dag legges sammen fra mandag til søndag - høyest sum vinner. | Every day's score adds up Monday to Sunday - the highest total wins. |
| 15 | {0} brett spilt¦{0} brett spilt | {0} board played¦{0} boards played |
| 16 | {0} dag spilt¦{0} dager spilt | {0} day played¦{0} days played |

## DeleteAccountModal
_src/components/DeleteAccountModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Slett kontoen din | Delete your account |
| 2 | Slette kontoen din? | Delete your account? |
| 3 | Dette sletter kontoen din, de lagrede quizene dine og spillhistorikken din for godt. Spørsmål eller rapporter du har sendt inn blir værende (andre kan allerede se eller vurdere dem), men er ikke lenger knyttet til deg. Dette kan ikke angres. | This permanently deletes your account, your saved quizzes, and your game history. Questions or reports you've submitted stay (other people may already be seeing or reviewing them), but are no longer linked to you. This can't be undone. |
| 4 | bare hvis du registrerte deg med e-post og passord - la stå tomt for en Google-konto | only if you signed up with an email + password - leave blank for a Google account |
| 5 | Skriv | Type |
| 6 | SLETT | DELETE |
| 7 | for å bekrefte | to confirm |

## FiveOhOneGame
_src/components/FiveOhOneGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Første som kommer ut mellom 0 og -10 vinner | First to checkout between 0 and -10 wins <br>_også i OnlineFiveOhOneGame_ |
| 2 | Tur | Turn <br>_også i OnlineFiveOhOneGame, FiveOhOnePreview_ |
| 3 | {0} sin kasting | {0}'s throw |
| 4 | Beste tilgjengelige poengsum: | Best available score: <br>_også i OnlineFiveOhOneGame_ |
| 5 | mulig utsjekk | possible checkout <br>_også i OnlineFiveOhOneGame_ |
| 6 | igjen | remaining <br>_også i OnlineFiveOhOneGame_ |
| 7 | Søk etter et navn… | Search a name… <br>_også i OnlineFiveOhOneGame_ |
| 8 | Vinner | Winner <br>_også i GameFinalResult, OnlineFiveOhOneGame_ |

## FiveOhOnePlayerCard
_src/components/FiveOhOnePlayerCard.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Frakoblet | Offline |
| 2 | I vinduet! | In the window! |

## FiveOhOneThrowList
_src/components/FiveOhOneThrowList.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Kastehistorikk | Throw history |
| 2 | bust | bust |

## FlashbackGame
_src/components/FlashbackGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster runden… | Loading the round… <br>_også i OnlineFlashbackGame_ |
| 2 | Poeng: | Score: <br>_også i OnlineFlashbackGame_ |
| 3 | Gjett et år… | Guess a year… <br>_også i OnlineFlashbackGame_ |
| 4 | Det året er allerede gjettet denne runden. | That year's already been guessed this round. |
| 5 | Gjett | Guess <br>_også i OnlineFlashbackGame_ |
| 6 | Finner et nytt… | Finding another… <br>_også i OnlineBullseyeGame, OnlineFlashbackGame, OnlineTensionGame_ |
| 7 | ↻ Hatt denne før? Velg et annet år | ↻ Already had this one? Pick a different year <br>_også i OnlineFlashbackGame_ |
| 8 | Ingen gjettet | Nobody guessed <br>_også i OnlineFlashbackGame_ |
| 9 | Runden er ferdig! | Round complete! <br>_også i OnlineFlashbackGame_ |
| 10 | og | and <br>_også i OnlineFlashbackGame_ |
| 11 | 🎯 {0} traff begge! | 🎯 {0} both nailed it! <br>_også i OnlineFlashbackGame_ |
| 12 | 🎯 {0} traff! | 🎯 {0} nailed it! <br>_også i OnlineFlashbackGame_ |
| 13 | Ingen traff helt riktig - {0} var like nær | Nobody got it exactly - {0} tied closest <br>_også i OnlineFlashbackGame_ |
| 14 | Ingen traff helt riktig - {0} var nærmest | Nobody got it exactly - {0} was closest <br>_også i OnlineFlashbackGame_ |
| 15 | Året var | The year was <br>_også i OnlineFlashbackGame, FlashbackPreview_ |
| 16 | Ikke flere år igjen å spille - be en administrator legge til flere. | No more years left to play - ask an admin to add more. |
| 17 | Ingen andre år igjen å bytte til. | No other years left to swap to. |
| 18 | Kunne ikke laste et annet år - prøv igjen. | Could not load another year - please try again. |

## GameAccessGate
_src/components/GameAccessGate.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Som gjest kan du bare bli med i et spill med en romkode fra verten - ikke opprette spill eller se andre spill. | As a guest, you can only join a game using a room code from the host - not create one or browse other games. |
| 2 | Bli med i et spill med kode → | Join a game with a code → |
| 3 | Du har ikke tilgang til dette spillet akkurat nå - kontakt en administrator. | You don't currently have access to this game - contact an administrator. |

## GameFinalResult
_src/components/GameFinalResult.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spillet er over! | Game over! |
| 2 | Delt seier | Shared win |

## ImportEntriesModal
_src/components/ImportEntriesModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Velg oppføringer å importere | Choose entries to import |
| 2 | oppføring | entry |
| 3 | - fjern avhukingen for de du ikke vil legge til i listen under. | - uncheck any you don't want added to the list below. |
| 4 | Et ✓-merke betyr at navnet allerede samsvarer med et emne. | A ✓ tag means that name already matches a subject. |
| 5 | Hvis et navn ser ut til å mangle treff bare på grunn av stavemåte eller spesialtegn (f.eks. «ø»/«ö»), søk etter det riktige emnet og koble det. | If a name looks unmatched only because of spelling or special characters (e.g. "ø"/"ö"), search for the real subject and link it. |
| 6 | Vis bare navn som ikke finnes i emnelisten ( | Only show names not found in the subjects list ( |
| 7 | Alle navnene her samsvarer allerede med et emne. | Every name here already matches a subject. |
| 8 | Endre | Change |
| 9 | Koble til emne | Link subject |
| 10 | Fjern kobling til emne | Unlink subject |
| 11 | Søk etter emner… | Search subjects… |
| 12 | Ingen emner samsvarer med "{0}". | No subjects match "{0}". |

## ImposterBoardEnd
_src/components/ImposterBoardEnd.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Brettet er ferdig! | Board complete! <br>_også i MultiplayerLineupGame, OnlineStartingXiBattleGame_ |
| 2 | {0} av {1} imposters funnet | {0} of {1} imposters found <br>_også i ImposterHud_ |
| 3 | Brettet | The board |
| 4 | Passet | Fitted |
| 5 | Imposter | Imposter |
| 6 | Ikke snudd | Not turned |
| 7 | Ingen imposters på dette brettet. | No imposters on this board. |
| 8 | erstattet | replaced |
| 9 | Funnet av {0} | Found by {0} |
| 10 | Ikke funnet | Not found |

## ImposterGame
_src/components/ImposterGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster brettvalg… | Loading board choices… <br>_også i MultiplayerLineupGame_ |
| 2 | Brett | Board |
| 3 | , velg et brett | , choose a board <br>_også i MultiplayerLineupGame_ |
| 4 | ↻ Vis 3 andre brett | ↻ Show 3 different boards <br>_også i MultiplayerLineupGame, OnlineImposterGame, OnlineStartingXiBattleGame_ |
| 5 | Laster brettet… | Loading the board… <br>_også i OnlineImposterGame_ |
| 6 | Din tur, {0} - snu en rute | Your turn, {0} - turn a tile |
| 7 | Kunne ikke laste dette brettet. | Couldn't load this board. |
| 8 | Riktig | Correct |
| 9 | Se sluttresultatet | See final results |
| 10 | Neste brett → | Next board → |
| 11 | Kunne ikke laste neste runde. | Could not load the next round. |
| 12 | Ingen andre brett igjen å vise. | No other boards left to show. <br>_også i MultiplayerLineupGame_ |
| 13 | Kunne ikke laste andre brett - prøv igjen. | Could not load other boards - please try again. <br>_også i MultiplayerLineupGame, OnlineImposterGame, OnlineStartingXiBattleGame_ |
| 14 | Kunne ikke laste dette brettet. | Could not load this board. |
| 15 | Kunne ikke snu ruten. | Could not flip that tile. <br>_også i OnlineImposterGame_ |

## ImposterHud
_src/components/ImposterHud.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Regler | Rules |
| 2 | Brett {0} av {1} | Board {0} of {1} |
| 3 | Færrest imposter-treff vinner - snu en rute når det er din tur | Fewest imposter hits wins - flip a tile on your turn |
| 4 | snudd | turned |
| 5 | Frakoblet | Offline |
| 6 | {0} imposter-treff¦{0} imposter-treff | {0} imposter hit¦{0} imposter hits |

## InviteLinkButton
_src/components/InviteLinkButton.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Vis QR-kode | Show QR code |
| 2 | QR-kode for å bli med i rommet | QR code to join the room |
| 3 | Skann for å bli med | Scan to join |
| 4 | Lager QR-kode… | Generating QR code… |
| 5 | Lukk | Close |
| 6 | Bli med i spillet mitt | Join my game |
| 7 | Bli med i spillet mitt - romkode {0} | Join my game - room code {0} |
| 8 | Kopier denne lenken for å invitere venner: | Copy this link to invite friends: |

## LivesHearts
_src/components/LivesHearts.vue_

| # | Norsk | English |
|---|---|---|
| 1 | {0} av {1} liv igjen | {0} of {1} lives remaining |

## LoadingSkeleton
_src/components/LoadingSkeleton.vue_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## LoadingState
_src/components/LoadingState.vue_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## LoginDialog
_src/components/LoginDialog.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Lukk | Close |
| 2 | Jobber fortsatt - dette tar lengre tid enn vanlig. | Still working - this is taking longer than usual. |
| 3 | Glemt passord | Forgot password |
| 4 | Skriv e-postadressen din, så sender vi en lenke der du kan lage et nytt passord. | Enter your email address and we'll send you a link to set a new password. |
| 5 | Opprett konto | Create account |
| 6 | Opprett en gratis konto for å lagre poengene og quizene dine. | Create a free account to save your scores and quizzes. |
| 7 | Logg inn for å lagre poengene og quizene dine. | Sign in to save your scores and quizzes. |
| 8 | Innlogging med Google laster Googles eget skript, som kan sette informasjonskapsler på Googles domene. | Signing in with Google loads Google's own script, which can set cookies on Google's domain. |
| 9 | Godta og fortsett | Accept and continue |
| 10 | Laster innlogging… | Loading sign-in… |
| 11 | Fortsett med Google | Continue with Google |
| 12 | Klart - trykk på knappen for å velge Google-konto. | Ready - press the button to choose your Google account. |
| 13 | eller med e-post | or with email |
| 14 | Google-innlogging er ikke satt opp ennå - sett | Google sign-in isn't configured yet - set |
| 15 | i frontendens | in the frontend's |
| 16 | -fil. | file. |
| 17 | E-post | Email |
| 18 | du@eksempel.no | you@example.com |
| 19 | Passordet ditt | Your password |
| 20 | Glemt passord? | Forgot password? |
| 21 | Send bekreftelses-e-posten på nytt | Resend verification email |
| 22 | Hvis den e-postadressen må bekreftes, har vi sendt en ny lenke. | If that email needs verifying, we've sent a fresh link. |
| 23 | Riktig e-postadresse | Correct email address |
| 24 | Send lenken til denne adressen | Send the link to this address |
| 25 | Vi har sendt en ny bekreftelseslenke til {0}. | We've sent a new verification link to {0}. |
| 26 | Skrev du feil e-postadresse? Endre den | Typed the wrong email address? Change it |
| 27 | Oppretter konto… | Creating account… |
| 28 | Nesten ferdig! Vi har sendt en bekreftelseslenke til | Almost there! We've sent a verification link to |
| 29 | Den virker i 30 minutter - klikk på den før du logger inn. | It works for 30 minutes - click it before signing in. |
| 30 | Feil adresse? Endre den | Wrong address? Change it |
| 31 | Send lenke for å nullstille | Send reset link |
| 32 | Hvis den e-postadressen har en konto med passord, har vi sendt en lenke for å nullstille det. | If that email has an account with a password, we've sent a reset link to it. |
| 33 | ← Tilbake til innlogging | ← Back to sign in |
| 34 | Har du allerede konto? | Already have an account? |
| 35 | Ny her? | New here? |
| 36 | Lag en gratis konto | Create a free account |
| 37 | Kunne ikke laste Google-innlogging - sjekk tilkoblingen og prøv å laste siden på nytt. | Could not load Google Sign-In - check your connection and try refreshing. |
| 38 | Innloggingen mislyktes. Prøv igjen. | Sign-in failed. Please try again. |
| 39 | Kunne ikke opprette kontoen din. Prøv igjen. | Could not create your account. Please try again. |

## MultiplayerGridGame
_src/components/MultiplayerGridGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster gridvalg… | Loading grid choices… |
| 2 | , velg et grid | , choose a grid |
| 3 | ↻ Vis 3 andre grids | ↻ Show 3 different grids <br>_også i OnlineGridBattleGame_ |
| 4 | Laster grid… | Loading grid… |
| 5 | Totalt: | Total: <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, OnlineTensionGame …_ |
| 6 | Gi videre | Pass turn <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 7 | Gi turen videre? | Pass your turn? <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 8 | Du mister et liv, akkurat som ved en feil gjetning. | You'll lose a life, same as a wrong guess. <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 9 | Fortsett å gjette | Keep guessing <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 10 | Gridet er ferdig! | Grid complete! <br>_også i OnlineGridBattleGame_ |
| 11 | funnet — | found — <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 12 | røde | red <br>_også i MultiplayerLineupGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, PenaltyShootoutGame_ |
| 13 | ruter ble ikke gjettet | tiles went unguessed <br>_også i OnlineGridBattleGame_ |
| 14 | Neste grid | Next grid <br>_også i OnlineGridBattleGame_ |
| 15 | Kunne ikke laste dette gridet. | Couldn't load this grid. |
| 16 | Riktig | Correct |
| 17 | Feil | Wrong |
| 18 | Kunne ikke laste dette gridet - prøv igjen. | Could not load this grid - please try again. |
| 19 | Ingen andre grids igjen å vise. | No other grids left to show. |
| 20 | Kunne ikke laste andre grids - prøv igjen. | Could not load other grids - please try again. <br>_også i OnlineGridBattleGame_ |

## MultiplayerLineupGame
_src/components/MultiplayerLineupGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Brett | Board |
| 2 | Laster brett… | Loading board… |
| 3 | drakter ble ikke gjettet | shirts went unguessed <br>_også i OnlineStartingXiBattleGame_ |
| 4 | Neste brett | Next board <br>_også i OnlineImposterGame, OnlineStartingXiBattleGame_ |
| 5 | Kunne ikke laste dette brettet. | Couldn't load this board. |
| 6 | Riktig | Correct |
| 7 | Feil | Wrong |
| 8 | Kunne ikke laste dette brettet - prøv igjen. | Could not load this board - please try again. |

## OnlineBullseyeGame
_src/components/OnlineBullseyeGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster spillet… | Loading the game… <br>_også i OnlineTensionGame_ |
| 2 | Frakoblet | Offline |
| 3 | ✓ svart | ✓ answered <br>_også i OnlineFlashbackGame, OnlineTensionGame_ |
| 4 | ute | eliminated |
| 5 | ↻ Hatt dette før? Velg et annet spørsmål | ↻ Already had this one? Pick a different question <br>_også i OnlineTensionGame_ |
| 6 | Venter på {0} sin tur… | Waiting for {0}'s turn… <br>_også i OnlineFiveOhOneGame, OnlineGridBattleGame, OnlineStartingXiBattleGame, OnlineTensionGame_ |
| 7 | Svar | Answers |
| 8 | Venter på at verten skal fortsette… | Waiting for the host to continue… <br>_også i OnlineFlashbackGame, OnlineGridBattleGame, OnlineImposterGame, OnlineStartingXiBattleGame …_ |
| 9 | ← Forlat spillet | ← Leave game <br>_også i OnlineFiveOhOneGame, OnlineFlashbackGame, OnlineGridBattleGame, OnlineImposterGame …_ |
| 10 | Rom: | Room: <br>_også i OnlineFlashbackGame, OnlineGridBattleGame, OnlineImposterGame, OnlineStartingXiBattleGame …_ |
| 11 | Mistet forbindelsen til rommet - prøver igjen… | Lost connection to the room - retrying… <br>_også i OnlineFiveOhOneGame, OnlineFlashbackGame, OnlineGridBattleGame, OnlineImposterGame …_ |
| 12 | Kunne ikke sende inn svaret. | Could not submit that answer. <br>_også i OnlineTensionGame_ |
| 13 | Kunne ikke bytte til et annet spørsmål - prøv igjen. | Could not swap to another question - please try again. <br>_også i OnlineTensionGame_ |
| 14 | Kunne ikke gå videre til neste runde. | Could not advance to the next round. <br>_også i OnlineFlashbackGame_ |

## OnlineFiveOhOneGame
_src/components/OnlineFiveOhOneGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Din tur | Your turn <br>_også i OnlineGridBattleGame, OnlineStartingXiBattleGame, OnlineTensionGame_ |
| 2 | Din kasting | Your throw |
| 3 | Laster svarlisten… | Loading the answer list… |
| 4 | Kunne ikke laste svarlisten. | Couldn't load the answer list. |
| 5 | Denne kategorien har ingen svar å velge mellom - be verten starte en annen. | This category has no answers to pick from - ask the host to start a different one. |
| 6 | Venter på at verten skal starte en ny runde, eller forlat spillet under. | Waiting for the host to start a new round, or leave below. |
| 7 | Kunne ikke laste svarlisten - prøver igjen. | Couldn't load the answer list - retrying. |
| 8 | Kunne ikke sende inn kastet. | Could not submit that throw. |

## OnlineFlashbackGame
_src/components/OnlineFlashbackGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Frakoblet | Offline |
| 2 | Det året er allerede gjettet på et tidligere hint. | That year's already been guessed on an earlier clue. |
| 3 | Venter på at alle andre skal svare… | Waiting for everyone else to answer… |
| 4 | Kunne ikke bytte til et annet år - prøv igjen. | Could not swap to another year - please try again. |

## OnlineGridBattleGame
_src/components/OnlineGridBattleGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster gridet… | Loading the grid… |
| 2 | Velg et grid | Choose a grid |
| 3 | Venter på | Waiting for <br>_også i OnlineImposterGame, OnlineStartingXiBattleGame_ |
| 4 | å velge et grid… | to choose a grid… |
| 5 | Frakoblet | Offline |
| 6 | Riktig | Correct |
| 7 | Feil | Wrong |
| 8 | Kunne ikke velge dette gridet. | Could not choose that grid. |
| 9 | Kunne ikke hoppe over turen din. | Could not skip your turn. <br>_også i OnlineStartingXiBattleGame_ |
| 10 | Kunne ikke gå videre til neste grid. | Could not advance to the next grid. |

## OnlineImposterGame
_src/components/OnlineImposterGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Brett | Board |
| 2 | Velg et brett | Choose a board <br>_også i OnlineStartingXiBattleGame_ |
| 3 | å velge et brett… | to choose a board… <br>_også i OnlineStartingXiBattleGame_ |
| 4 | Din tur - snu en rute | Your turn - turn a tile |
| 5 | Venter på at {0} skal ta turen sin… | Waiting for {0}'s turn… |
| 6 | Se sluttresultatet | See final results |
| 7 | Riktig | Correct |
| 8 | Kunne ikke velge dette brettet. | Could not choose that board. <br>_også i OnlineStartingXiBattleGame_ |
| 9 | Kunne ikke gå videre til neste brett. | Could not advance to the next board. <br>_også i OnlineStartingXiBattleGame_ |

## OnlineStartingXiBattleGame
_src/components/OnlineStartingXiBattleGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Brett | Board |
| 2 | Laster laguttaket… | Loading the lineup… |
| 3 | Frakoblet | Offline |
| 4 | Riktig | Correct |
| 5 | Feil | Wrong |

## OnlineTensionGame
_src/components/OnlineTensionGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmål | Question |
| 2 | Tension-svar: | Tension answers: <br>_også i TensionGame_ |
| 3 | Tilleggsinformasjon: | Additional information: <br>_også i TensionGame_ |
| 4 | Avgjørende spørsmål: | Tiebreaker: <br>_også i TensionGame_ |
| 5 | Frakoblet | Offline |
| 6 | Skriv svaret ditt… | Type your answer… <br>_også i TensionAnswerModal_ |
| 7 | Laster forslag… | Loading suggestions… <br>_også i TensionAnswerModal_ |
| 8 | Kunne ikke laste forslagene. | Couldn't load the suggestions. <br>_også i TensionAnswerModal_ |
| 9 | Du kan fortsatt skrive svaret ditt nøyaktig og sende det inn. | You can still type your answer exactly and submit it. <br>_også i TensionAnswerModal_ |
| 10 | Ingen forslag er tilgjengelige for dette spørsmålet - skriv svaret ditt nøyaktig og send det inn. | No suggestions are available for this question - type your answer exactly and submit it. <br>_også i TensionAnswerModal_ |
| 11 | Svar | Answers |
| 12 | Tension-svar | Tension answer |
| 13 | Trygt svar | Safe answer <br>_også i TensionGame_ |
| 14 | Ingen gjettet dette | Nobody guessed this <br>_også i TensionGame_ |
| 15 | Neste spørsmål | Next question <br>_også i TensionGame_ |
| 16 | Kunne ikke gå videre til neste spørsmål. | Could not advance to the next question. |

## Pagination
_src/components/Pagination.vue_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## PaletteSwitcher
_src/components/PaletteSwitcher.vue_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## PenaltyShootoutBoard
_src/components/PenaltyShootoutBoard.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Bommet | Missed |

## PenaltyShootoutGame
_src/components/PenaltyShootoutGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster konkurransen… | Loading the shootout… |
| 2 | Funnet: | Found: |
| 3 | Hvem tok dette sparket? | Who took this kick? |
| 4 | ↻ Hatt denne før? Velg en annen konkurranse | ↻ Already had this one? Pick a different shootout |
| 5 | Konkurransen er løst! | Shootout solved! |
| 6 | Konkurransen er over | Shootout over |
| 7 | spark ble ikke funnet | kicks went unfound |
| 8 | Se sluttresultatet | See final result |
| 9 | Riktig | Correct |
| 10 | Feil | Wrong |
| 11 | Kunne ikke laste denne konkurransen - prøv igjen. | Could not load this shootout - please try again. |
| 12 | Kunne ikke vise de gjenstående sparkene. | Could not reveal the remaining kicks. |

## PhotoUploadButton
_src/components/PhotoUploadButton.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Laster opp… | Uploading… |
| 2 | Last opp et bilde | Upload a picture |
| 3 | Kunne ikke laste opp bildet. | Could not upload that picture. |

## PlayerSetup
_src/components/PlayerSetup.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Hvem spiller? | Who's playing? |
| 2 | Bytt farge | Change colour |
| 3 | Bytt farge for {0} | Change colour for {0} |
| 4 | Navn på spiller {0} | Name of player {0} |
| 5 | Fjern {0} | Remove {0} |
| 6 | Legg til spiller | Add player |
| 7 | To spillere kan ikke ha samme navn. | Two players can't have the same name. |
| 8 | Innstillinger | Settings |
| 9 | Spiller {0} | Player {0} |

## QuestionCard
_src/components/QuestionCard.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Svar | Answer |
| 2 | Skjul svaret | Hide answer |
| 3 | Vis svaret | Show answer |
| 4 | Forkast og bytt ut | Discard & replace |

## QuestionFormModal
_src/components/QuestionFormModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Legg til et spørsmål | Add a question |
| 2 | Språk | Language |
| 3 | Spørsmål | Question |
| 4 | Hvilket år... | What year did... |
| 5 | Velg en kategori… | Select a category… |
| 6 | + Legg til ny kategori… | + Add new category… |
| 7 | f.eks. Film | e.g. Movies |
| 8 | Vanskelighetsgrad | Difficulty |
| 9 | Svar | Answer |
| 10 | f.eks. Paris | e.g. Paris |
| 11 | valgfritt - vises for spillerne og tas med i PDF-nedlastinger | optional - shown to players and included in PDF downloads |
| 12 | Etiketter | Labels <br>_også i App, adminMenu_ |
| 13 | valgfritt - lar en quiz genereres med spørsmål etter tema | optional - lets a quiz be generated to pull questions by theme |
| 14 | Svaret kan endre seg over tid | Answer could change over time |
| 15 | f.eks. «nåværende toppscorer i Premier League» - merk dette slik at det er lett å finne og sjekke på nytt senere. La stå uten hake for faste fakta som «Norges hovedstad». | e.g. "current Premier League top scorer" - flag this so it's easy to find and recheck later. Leave unchecked for stable facts like "capital of Norway". |

## QuizReviewEditor
_src/components/QuizReviewEditor.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ingen spørsmål her ennå - bruk panelene under for å legge til noen. | No questions here yet - use the panels below to add some. |
| 2 | Legg til en tilfeldig gruppe | Add a random batch |
| 3 | henter ubrukte spørsmål fra én kategori | pulls unused questions from one category |
| 4 | Velg en kategori… | Choose a category… |
| 5 | Søk og legg til bestemte spørsmål | Search and add specific questions |
| 6 | finn ett spørsmål om gangen, etter tekst eller etikett | find one question at a time, by text or label |
| 7 | Ingen flere ubrukte «{0}»-spørsmål er tilgjengelige for det språket og den vanskelighetsgraden. | No more unused "{0}" questions are available in that language/difficulty range. |
| 8 | Fant bare {0} flere «{1}»-spørsmål - la til det som var tilgjengelig. | Only found {0} more "{1}" question(s) - added what was available. |
| 9 | Kunne ikke legge til flere spørsmål. | Could not add more questions. |
| 10 | Ingen erstatningsspørsmål var tilgjengelig. | No replacement question was available. |

## RoomPlayersModal
_src/components/RoomPlayersModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Fjern en spiller som ikke kan koble til igjen, slik at spillet kan fortsette. | Remove a player who can't reconnect so the game can continue. |
| 2 | Hvis verten har mistet forbindelsen, kan du overta slik at spillet kan fortsette. | If the host has disconnected, you can take over so the game can continue. |
| 3 | Vert | Host |
| 4 | Frakoblet | Disconnected |
| 5 | Fjerner… | Removing… |
| 6 | Verten ser ut til å ha mistet forbindelsen. Hvis vedkommende ikke kommer tilbake, kan du overta som vert. | The host looks disconnected. If they don't come back, you can take over hosting. |
| 7 | Overtar… | Taking over… |
| 8 | Overta som vert | Take over as host |
| 9 | Lukk | Close |
| 10 | Kunne ikke fjerne spilleren. | Could not remove that player. |
| 11 | Kunne ikke overta som vert. | Could not take over as host. |

## SearchableSelect
_src/components/SearchableSelect.vue_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## StatBarList
_src/components/StatBarList.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Ingenting å vise ennå. | Nothing to show yet. |

## TensionAnswerModal
_src/components/TensionAnswerModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tension-svar på denne: | Tension answers on this one: |
| 2 | Det svaret er allerede brukt av en annen spiller denne runden. | That answer's already been used by another player this round. |

## TensionGame
_src/components/TensionGame.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmål | Question |
| 2 | Kunne ikke laste spørsmålene til denne runden. | Couldn't load this round's questions. |
| 3 | Svar | Answers |
| 4 | Tension-svar | Tension answer |
| 5 | Svar om | Answers in |
| 6 | Vis stillingen | Show standings |
| 7 | Avslutt | Finish |
| 8 | Stilling | Standings |
| 9 | Etter spørsmål {0} av {1} | After question {0} of {1} |
| 10 | Runden | Round <br>_også i TensionPreview_ |
| 11 | opp {0} | up {0} |
| 12 | ned {0} | down {0} |
| 13 | Først ut: | First up: |
| 14 | Starter om | Starting in |

## TipsModal
_src/components/TipsModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Tips | Tips |
| 2 | Tips og triks | Tips and tricks |
| 3 | Skjønner | Got it |

## TopicalQuestionModal
_src/components/TopicalQuestionModal.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Spørsmål | Question |
| 2 | Forrige uke skjedde ... Hva var grunnen? | Last week ... happened. What was the reason? |
| 3 | Svar | Answer |
| 4 | Kategori | Category |
| 5 | Andre svar som er riktige | Other correct answers |
| 6 | ett per linje - valgfritt | one per line - optional |
| 7 | Gyldig til og med | Valid through |
| 8 | Vanskelighetsgrad | Difficulty |
| 9 | Aktuelle spørsmål brukes bare i dagens quiz, og bare én gang. De kommer aldri med i «Lag en quiz», maler eller nedlastinger. | Topical questions are only used in the daily quiz, and only once. They never appear in “Create a quiz”, templates or downloads. |

## TranslationEditor
_src/components/TranslationEditor.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Oversettelser (norsk / engelsk) | Translations (Norwegian / English) |
| 2 | Skriv teksten på begge språk. Spillerne ser versjonen som passer språket de har valgt - et tomt felt bruker grunnteksten. | Write the text in both languages. Players see the version that matches the language they picked - a blank field uses the base text. |
| 3 | Grunntekst | Base text |
| 4 | Norsk | Norwegian |
| 5 | Engelsk | English |
| 6 | Lagre oversettelser | Save translations |
| 7 | Hint {0} | Hint {0} |
| 8 | Kunne ikke laste oversettelsene. | Could not load the translations. |
| 9 | Kunne ikke lagre oversettelsene. | Could not save the translations. |
| 10 | Oversettelsene er lagret. | Translations saved. |
| 11 | Avgjørende spørsmål | Tiebreaker |
| 12 | Beskrivelse | Description |
| 13 | Resten av oppgaven | Rest of the prompt |
| 14 | Tema / instruksjoner | Theme / instructions |
| 15 | Tilleggsinformasjon | Additional information |
| 16 | Tittel | Title |
| 17 | Turnering / sammenheng | Competition / context |

## WeeklyGridCard
_src/components/WeeklyGridCard.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Alle funnet | All found |
| 2 | Fullført | Completed |
| 3 | Ukens grid | Weekly grid |
| 4 | Gjett alle svarene som passer ukens tema før du går tom for liv. | Guess every answer that fits this week's theme before you run out of strikes. |
| 5 | Også denne uka: Starting XI | Also this week: Starting XI |
| 6 | Ny grid i morgen | New grid tomorrow |
| 7 | Ny grid om {0} dager | New grid in {0} days |
| 8 | Se ukens grid | See this week's grid |
| 9 | Se brettet | See the board |
| 10 | Fortsett | Continue |
| 11 | Ukentlige quizer | Weekly quizzes |

## LeagueBracket
_src/components/league/LeagueBracket.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Semifinaler | Semi-finals <br>_også i leagueFormat_ |
| 2 | Finale | Final <br>_også i LeagueMyMatches_ |
| 3 | Bronsefinale | Bronze final <br>_også i LeagueMyMatches_ |

## LeagueCardItem
_src/components/league/LeagueCardItem.vue_

| # | Norsk | English |
|---|---|---|
| 1 | {0}. plass | {0}. place <br>_også i leagueFormat_ |
| 2 | Sesongen er over - {0} vant. Se oppsummeringen. | The season is over - {0} won. See the recap. |
| 3 | Sesongen er over. | The season is over. |
| 4 | Starter {0} | Starts {0} |
| 5 | Du er med fra neste sesong. | You'll play from next season. |
| 6 | I dag mot {0} - du har spilt. | Today against {0} - you've played. |
| 7 | {0} har spilt dagens quiz - din tur! | {0} has played today's quiz - your turn! |
| 8 | I dag: du mot {0} | Today: you against {0} |
| 9 | Fri runde i dag. | No matchup today. |
| 10 | {0} av {1} har spilt i dag | {0} of {1} have played today |

## LeagueMyMatches
_src/components/league/LeagueMyMatches.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Du har ingen kamper i denne sesongen. | You have no matches this season. |
| 2 | Semifinale | Semi-final |
| 3 | {0} har spilt - din tur! | {0} has played - your turn! |

## LeagueRecap
_src/components/league/LeagueRecap.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Sesong {0} - oppsummering | Season {0} - recap |
| 2 | Foreløpig: noen svar venter fortsatt på gjennomgang, så resultatet kan endre seg. | Provisional: some answers are still waiting for review, so the result may change. |
| 3 | Mester | Champion |
| 4 | Din sesong | Your season |
| 5 | {0} dager spilt | {0} days played |
| 6 | Mest trofast | Most loyal |
| 7 | Flest seire | Most wins |
| 8 | Lengste seiersrekke | Longest winning streak |
| 9 | Største seier | Biggest win |
| 10 | {0} poeng, {1} | {0} points, {1} |
| 11 | {0} i snitt | {0} on average |
| 12 | {0} av {1} dager | {0} of {1} days |
| 13 | {0} seire | {0} wins |
| 14 | {0} på rad | {0} in a row |
| 15 | {0}–{1} mot {2} | {0}–{1} against {2} |

## LeagueSeasonForm
_src/components/league/LeagueSeasonForm.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Head-to-head | Head-to-head <br>_også i leagueFormat_ |
| 2 | Hver dag møter du én i ligaen. Høyest poengsum vinner oppgjøret - 3 poeng for seier, 1 for uavgjort. | Every day you face one player in the league. The higher score wins the matchup - 3 points for a win, 1 for a draw. |
| 3 | Poengliga | Points league <br>_også i leagueFormat_ |
| 4 | Som den globale ligaen: poengene fra hver dag legges sammen, og flest poeng vinner. | Like the global league: every day's points add up, and the most points wins. |
| 5 | Lengde | Length |
| 6 | Ingen slutt | No end |
| 7 | {0} uke¦{0} uker | {0} week¦{0} weeks |
| 8 | Start | Start |
| 9 | Velg dato | Pick a date |
| 10 | Startdato | Start date |
| 11 | De fire beste møtes i semifinaler dagen etter serien, og vinnerne spiller finale dagen etter det. Ved likt går den som endte høyest i serien videre. Krever minst fire spillere. | The top four meet in semi-finals the day after the regular season, and the winners play the final the day after that. On a tie, the player who finished higher in the regular season goes through. Needs at least four players. |
| 12 | Oppgjørene trekkes når sesongen starter, blant dem som er med da. Du må svare samme dag - leverer du ikke, får du 0. | The matchups are drawn when the season starts, among those who have joined by then. You have to answer on the same day - if you don't, you score 0. |
| 13 | Alle dager i sesongen du har tatt dagens quiz teller - også dagene før du ble med, og quizer du tar senere fra arkivet, så lenge sesongen ikke er over. | Every day of the season you've taken the daily quiz counts - including days before you joined, and quizzes you take later from the archive, as long as the season isn't over. |
| 14 | Velg en startdato. | Pick a start date. |
| 15 | Velg en dato fra i dag og inntil 90 dager fram. | Pick a date from today up to 90 days ahead. |

## LeagueSeasonGrid
_src/components/league/LeagueSeasonGrid.vue_

| # | Norsk | English |
|---|---|---|
| 1 | {0} av {1} spilte | {0} of {1} played |
| 2 | Ikke spilt ennå | Not played yet |
| 3 | Spilte ikke | Didn't play |

# Forhåndsvisninger av spill

## BullseyePreview
_src/components/previews/BullseyePreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av Bullseye: tre gjetninger plasseres på en tallinje rundt måltallet, og den lengst unna er ute. | Preview of Bullseye: three guesses land on a number line around the target, and the furthest one is out. |
| 2 | 1837 – året jeg ble president. Hvem er jeg? | 1837 – the year I became president. Who am I? |
| 3 | Alle nevner noen nær måltallet. | Everyone names someone close to the target. |
| 4 | Lengst unna er ute | Furthest away is out |
| 5 | siste spiller igjen vinner. | last player standing wins. |

## DailyQuizPreview
_src/components/previews/DailyQuizPreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Dagens quiz | Daily quiz |
| 2 | 15 spørsmål · skriv svarene dine | 15 questions · write your answers |
| 3 | {0} av 15 | {0} of 15 |
| 4 | +1 poeng | +1 point |
| 5 | Frankrike | France |
| 6 | Jern | Iron |
| 7 | Hva heter Norges lengste elv? | What is Norway's longest river called? |
| 8 | Hvilket land vant fotball-VM i 2022? | Which country won the 2022 football World Cup? |
| 9 | Hvilket grunnstoff har symbolet Fe? | Which element has the symbol Fe? |

## FiveOhOnePreview
_src/components/previews/FiveOhOnePreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av 501: to spillere teller ned fra 501 og prøver å lande mellom 0 og −10. | Preview of 501: two players count down from 501, trying to land between 0 and −10. |
| 2 | Premier League-mål, hele karrieren | Premier League goals, whole career |
| 3 | Nevn en spiller og trekk fra tallet. Land mellom | Name a player and subtract their number. Land between |
| 4 | 0 og −10 | 0 and −10 |
| 5 | for å vinne – over 180 gir | to win – over 180 scores |

## FlashbackPreview
_src/components/previews/FlashbackPreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av Flashback: et mysterieår avslørt gjennom hint, gjettet riktig på det andre. | Preview of Flashback: a mystery year revealed through clues, guessed correctly on the second one. |
| 2 | Hvilket år er det? | Which year is it? |
| 3 | +4 poeng | +4 pts |
| 4 | Ingen traff på hint 1, så hint 2 ble vist - gjetter du riktig på et | Nobody nailed clue 1, so clue 2 revealed - guess right on an |
| 5 | tidligere | earlier |
| 6 | hint, får du flere poeng. | clue for more points. |
| 7 | Et berømt «ett lite skritt» ble tatt dette året | A famous "one small step" was taken this year |
| 8 | Kappløpet om verdensrommet mellom USA og Sovjetunionen var i full gang | The space race between the US and USSR was in full swing |

## GridBattlePreview
_src/components/previews/GridBattlePreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av Grid Battle: to spillere bytter på å finne spillerne bak klubb og draktnummer, og en feil koster et liv. | Preview of Grid Battle: two players take turns finding the player behind each club and shirt number, and a wrong guess costs a life. |
| 2 | Draktnummer · Premier League 2024/25 | Shirt numbers · Premier League 2024/25 |
| 3 | Bytt på å nevne spillere som passer. | Take turns naming players that fit. |
| 4 | Riktig | Right |
| 5 | gir et poeng, | scores a point, |
| 6 | koster et liv. | costs a life. <br>_også i XiBattlePreview_ |

## ImposterPreview
_src/components/previews/ImposterPreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av et Imposter-brett: ruter snus én og én, de fleste hører til temaet, men to er imposters. | Preview of an Imposter board: tiles are flipped one by one, most fit the theme, but two are imposters. |
| 2 | Toppscorere i Premier League 2023/24 | Premier League top scorers 2023/24 |
| 3 | Snu ruter etter tur – de fleste hører til temaet, noen få gjør det ikke. | Take turns flipping tiles – most fit the theme, a few don't. |
| 4 | Færrest | Fewest |
| 5 | -treff vinner. | hits wins. |

## TensionPreview
_src/components/previews/TensionPreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av Tension: tre svar på en topp 10-liste avsløres, et svar utenfor listen koster poeng, og stillingen oppdateres. | Preview of Tension: three answers to a top 10 list are revealed, an answer outside the list costs points, and the standings update. |
| 2 | Topp 10 mest søkte ingredienser i oppskrifter | Top 10 most searched recipe ingredients |
| 3 | Gjett så nær | Guess as close to |
| 4 | plass 10 | rank 10 |
| 5 | som du tør – jo lenger ned, jo flere poeng. Et svar utenfor listen er | as you dare – the further down, the more points. An answer outside the list is |
| 6 | og koster deg. | and costs you. |
| 7 | plass 1 · +1 | rank 1 · +1 |
| 8 | Basilikum | Basil |
| 9 | plass 9 · +9 | place 9 · +9 |
| 10 | tension · −5 | tension · −5 |

## XiBattlePreview
_src/components/previews/XiBattlePreview.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Forhåndsvisning av XI Battle: en fotballbane med en startellever, noen drakter avslørt og noen fortsatt skjult. | Preview of XI Battle: a football pitch with a starting lineup, some shirts revealed and some still hidden. |
| 2 | Liverpool · Champions League-finalen 2005 | Liverpool · 2005 Champions League final |
| 3 | Gjett hvem som startet en ekte kamp. | Guess who started a real match. |
| 4 | Riktig | Right |
| 5 | snur drakten, | flips the shirt, |

# Tjenester og regler (brukes på flere sider)

## leagueFormat
_src/composables/leagueFormat.js_

| # | Norsk | English |
|---|---|---|
| 1 | Eksperten | The Expert |
| 2 | Starter snart | Starting soon |
| 3 | Ferdig | Finished |
| 4 | Pågår | In progress |
| 5 | fra {0}, uten slutt | from {0}, no end |
| 6 | Vinner semifinale 1 | Winner of semi-final 1 |
| 7 | Vinner semifinale 2 | Winner of semi-final 2 |
| 8 | Taper semifinale 1 | Loser of semi-final 1 |
| 9 | Taper semifinale 2 | Loser of semi-final 2 |
| 10 | Finale og bronsefinale | Final and third-place match |
| 11 | Pågår i dag | In progress today |
| 12 | Venter på gjennomgang | Waiting for review |
| 13 | Ingen leverte | Neither played |

## useAnswerOptions
_src/composables/useAnswerOptions.js_

| # | Norsk | English |
|---|---|---|
| 1 | Kunne ikke laste forslagene - prøver igjen. Du kan fortsatt skrive svaret ditt. | Couldn't load the suggestions - retrying. You can still type your answer. |

## useAnswerReview
_src/composables/useAnswerReview.js_

| # | Norsk | English |
|---|---|---|
| 1 | Kunne ikke laste svarene. | Couldn't load the answers. |
| 2 | Kunne ikke lagre - prøv igjen. | Couldn't save - try again. |

## useBoardLeaderboard
_src/composables/useBoardLeaderboard.js_

| # | Norsk | English |
|---|---|---|
| – | (alle tekstene her står allerede under en annen side) | |

## useDebouncedSearch
_src/composables/useDebouncedSearch.js_

| # | Norsk | English |
|---|---|---|
| 1 | Kunne ikke søke - sjekk tilkoblingen og prøv igjen. | Couldn't search - check your connection and try again. |

## useTurnTitleAlert
_src/composables/useTurnTitleAlert.js_

| # | Norsk | English |
|---|---|---|
| 1 | (Din tur) | (Your turn) |

## adminMenu
_src/services/adminMenu.js_

| # | Norsk | English |
|---|---|---|
| 1 | Oversikt | Overview |
| 2 | Daglig drift | Daily work |
| 3 | Spørsmål | Questions <br>_også i App_ |
| 4 | Kategorier | Categories <br>_også i App_ |
| 5 | Tension-kategorier | Tension categories <br>_også i App_ |
| 6 | Spill | Games <br>_også i App_ |
| 7 | Innsikt | Insights <br>_også i App_ |

## advent
_src/services/advent.js_

| # | Norsk | English |
|---|---|---|
| 1 | Vanlig | Normal |
| 2 | Vanlig luke | Regular door |
| 3 | Velg 4 svar. For hvert av svarene dine som matcher et av spillmesterens, får du 1 poeng (0-4 poeng). | Pick 4 answers. For each of your answers that matches one of the game master's, you get 1 point (0-4 points). |
| 4 | X2 | X2 |
| 5 | X2-luke | X2 door |
| 6 | Alle poeng dobles. Treffer du 3 av spillmesterens svar, får du 6 poeng. | All points are doubled. Match 3 of the game master's answers and you get 6 points. |
| 7 | Risk | Risk |
| 8 | Risk or Reward-luke | Risk or Reward door |
| 9 | Velg om du vil spille trygt eller satse før du sender inn. Trygt gir vanlige poeng. Satser du, får du 2 poeng per treff - men -1 poeng hvis du ikke treffer noen. | Choose whether to play it safe or take a risk before you send your answers. Safe gives normal points. Take the risk and you get 2 points per match - but -1 point if you match none. |
| 10 | Wildcard-luke | Wildcard door |
| 11 | Spillmesteren har valgt ett av sine fire svar som wildcard. Treffer du det, får du 3 ekstra poeng. | The game master has picked one of their four answers as the wildcard. Hit it and you get 3 extra points. |
| 12 | Opp-ned | Upside-down |
| 13 | Opp-ned-luke | Upside-down door |
| 14 | Her gjelder det å IKKE tenke som spillmesteren! Alle 4 svarene dine må passe kategorien, og ingen av dem må være blant spillmesterens - da får du 5 poeng. Treffer du minst ett, eller skriver noe som ikke passer, får du 0. | Here you must NOT think like the game master! All 4 of your answers must fit the category, and none of them may be among the game master's - then you get 5 points. Match at least one, or write something that doesn't fit, and you get 0. |
| 15 | Én av fire | One of four |
| 16 | Én av fire-luke | One-of-four door |
| 17 | Spillmesteren har bare valgt ETT svar. Treffer du det med ett av dine 4 svar, får du 5 poeng. | The game master has picked just ONE answer. Hit it with one of your 4 answers and you get 5 points. |
| 18 | luke | door |

# Annet

## App
_src/App.vue_

| # | Norsk | English |
|---|---|---|
| 1 | Dagens quiz | Daily Quiz |
| 2 | Min konto og navn | My account & name |
| 3 | Språk | Language <br>_også i tips_ |
| 4 | Forlat | Leave |
| 5 | Cookie-innstillinger | Cookie settings |
| 6 | Fortsatt der? | Still there? |
| 7 | Du har vært inaktiv en stund - du blir logget ut om | You've been inactive for a while - you'll be logged out in |
| 8 | Logg ut nå | Log out now |
| 9 | Forbli innlogget | Stay logged in |
| 10 | Økten din utløper snart | Your session will expire soon |
| 11 | Du blir snart logget ut og må logge inn på nytt - å være aktiv utsetter ikke dette. Det kan være lurt å runde av nå. | You'll be logged out shortly and will need to sign in again - staying active won't postpone this one. Might be a good time to wrap up. |
| 12 | Greit | Got it |
| 13 | Ukentlig | Weekly |
| 14 | + Lag en quiz | + Create a quiz |
| 15 | Rett svar per svar | Grade answer by answer |

## constants
_src/constants.js_

| # | Norsk | English |
|---|---|---|
| 1 | Engelsk | English |
| 2 | Tysk | German |
| 3 | Fransk | French |
| 4 | Spansk | Spanish |
| 5 | Norsk | Norwegian |
| 6 | Oppdatert | Updated |

## tips
_src/content/tips.js_

| # | Norsk | English |
|---|---|---|
| 1 | Spill sammen | Play together |
| 2 | Send enheten rundt, eller la alle bruke sin egen enhet med en romkode. Del koden, invitasjonslenken eller QR-koden - vennene dine trenger ikke konto, de kan bli med som gjest. | Pass the device around, or let everyone use their own device with a room code. Share the code, the invite link or the QR code - your friends don't need an account, they can join as a guest. |
| 3 | Er noen koblet fra? | Someone disconnected? |
| 4 | Som vert kan du under «Administrer spillere» fjerne en spiller som ikke kommer tilbake, så spillet kan fortsette. Har verten mistet forbindelsen, kan en annen overta. | As host you can remove a player who isn't coming back under "Manage players", so the game can continue. If the host has lost their connection, someone else can take over. |
| 5 | Mistet tråden? | Lost your place? |
| 6 | Har du et spill i gang, vises en boks øverst på denne siden der du kan fortsette der du slapp. | If you have a game in progress, a box appears at the top of this page where you can pick up where you left off. |
| 7 | Usikker på reglene? | Unsure about the rules? |
| 8 | Åpne «Se et eksempel» lenger ned på siden - det viser en runde steg for steg. | Open "See an example" further down the page - it walks through a round step by step. |
| 9 | Tilpass kontoen din | Make the account yours |
| 10 | Under Konto kan du endre visningsnavnet ditt - det er navnet som vises på topplistene og i spillrom - og velge fargetema. | Under Account you can change your display name - the name shown on leaderboards and in game rooms - and pick a colour theme. |
| 11 | Gå til Konto | Go to Account |
| 12 | Bytt språk | Switch language |
| 13 | Med NO / EN øverst til høyre bytter du språk. Titler og hint i spillene følger språket, når de er oversatt. | Use NO / EN at the top right to switch language. Titles and hints in the games follow the language, when they've been translated. |
| 14 | Uenig i en retting? | Disagree with a mark? |
| 15 | Når dagens quiz er ferdig rettet, kan du be om ny vurdering av et svar du mener var riktig. | Once the daily quiz has been fully graded, you can ask for another look at an answer you think was right. |
| 16 | Spill med venner | Play with friends |
| 17 | Alle selskapsspillene kan spilles på én enhet, eller på hver sin enhet med en romkode. Har du fått en kode, bruker du «Bli med med kode». | All the party games can be played on one device, or on separate devices with a room code. If you've been given a code, use "Join with a code". |
| 18 | Lag din egen quiz | Make your own quiz |
| 19 | Velg kategorier, lag en quiz på sekunder, og last den ned som PDF - med eller uten svar. | Pick categories, make a quiz in seconds, and download it as a PDF - with or without answers. |
| 20 | Bruk gjerne for- og etternavn. Når to spillere har samme fornavn, legges første bokstav i etternavnet til, så «Erik H.» og «Erik S.» kan skilles. | Feel free to use your first and last name. When two players share a first name, the first letter of the surname is added, so "Erik H." and "Erik S." can be told apart. |
| 21 | Velg blant flere fargetemaer - det byttes med en gang og huskes på denne enheten. | Choose from several colour themes - it changes straight away and is remembered on this device. |
| 22 | Har du registrert deg med e-post, kan du bytte passord her. Du må skrive inn det nåværende først. | If you registered with email, you can change your password here. You have to enter the current one first. |
| 23 | Bytt mellom norsk og engelsk med NO / EN i menyen øverst. | Switch between Norwegian and English with NO / EN in the menu at the top. |
| 24 | Dataene dine | Your data |
| 25 | Du kan når som helst laste ned en kopi av alt som er knyttet til kontoen din, eller slette den. | You can download a copy of everything linked to your account at any time, or delete it. |
| 26 | Hold deg nær 10 | Stay close to 10 |
| 27 | Jo nærmere posisjon 10 du gjetter, jo mer får du - men rett bak ligger en felle, et «tension»-svar som koster deg poeng. | The closer to position 10 you guess, the more you get - but right behind it lies a trap, a "tension" answer that costs you points. |
| 28 | Ingen gjentakelser | No repeats |
| 29 | Et svar som en annen allerede har brukt denne runden kan ikke brukes igjen. Når alle har svart, avsløres hele listen. | An answer someone else has already used this round can't be used again. When everyone has answered, the whole list is revealed. |
| 30 | Færrest imposters vinner | Fewest imposters wins |
| 31 | De fleste rutene passer til temaet - noen få er bevisste imposters. Snu ruter sammen, og prøv å unngå dem. | Most of the tiles fit the theme - a few are deliberate imposters. Flip tiles together, and try to avoid them. |
| 32 | Nærmest vinner | Closest wins |
| 33 | Hver runde viser et måltall. Bytt på å nevne en spiller du tror er nær det - den som svarer lengst unna slås ut. | Each round shows a target number. Take turns naming a player you think is close to it - whoever answers furthest away is knocked out. |
| 34 | Velg hva dere vil ha | Choose what you want |
| 35 | Under oppsettet kan du utelate kategorier du helst ikke vil ha spørsmål fra. | In the setup you can leave out categories you'd rather not get questions from. |
| 36 | Som dart | Like darts |
| 37 | Start på 501 og trekk fra verdien av kastet. Første som sjekker ut mellom 0 og -10 vinner. Alt over 180 gir null. | Start on 501 and subtract the value of your throw. The first to check out between 0 and -10 wins. Anything over 180 scores zero. |
| 38 | Pass på bust | Watch out for bust |
| 39 | Kommer du under -10, er kastet bust - totalen din går tilbake til det den var før kastet. | If you go below -10, the throw is a bust - your total goes back to what it was before the throw. |
| 40 | Treff året, ikke bare nær | Hit the year, not just close |
| 41 | Du må gjette det nøyaktige året. Hintene kommer ett om gangen, vanskeligste først. | You have to guess the exact year. The hints come one at a time, hardest first. |
| 42 | Tidlig treff gir mest | An early hit is worth most |
| 43 | Med 4 hint er riktig svar på hint 1 verdt 4 poeng, hint 2 verdt 3, og så videre ned til 1. | With 4 hints, a correct answer on hint 1 is worth 4 points, hint 2 is worth 3, and so on down to 1. |
| 44 | Bruk de feile årene | Use the wrong years |
| 45 | År som allerede er prøvd forblir synlige for alle - bruk dem til å snevre inn hvor året ligger. | Years that have already been tried stay visible to everyone - use them to narrow down where the year lies. |
| 46 | Riktig rekkefølge | The right order |
| 47 | Gjett hvem som tok hvert straffespark. Riktig gjetning avslører sparket og gir ett poeng - feil koster deg et liv. | Guess who took each penalty. A correct guess reveals the kick and scores a point - a wrong one costs you a life. |
| 48 | Alene eller sammen | Alone or together |
| 49 | Sett «Spillere» til 1 for å spille alene. Er dere flere, har hver spiller sine egne liv, og turen går videre etter hver gjetning. | Set "Players" to 1 to play alone. With more players, each has their own lives, and the turn moves on after every guess. |
| 50 | Bytt på å gjette | Take turns guessing |
| 51 | Riktig gjetning snur ruten og gir ett poeng. Feil koster deg et liv. Alle har sine egne liv, så én som er ute stopper ikke de andre. | A correct guess flips the tile and scores a point. A wrong one costs you a life. Everyone has their own lives, so one player being out doesn't stop the others. |
| 52 | Flere runder | Several rounds |
| 53 | Et helt spill er 2-4 grids etter hverandre. Poengene legges sammen, og høyest sum vinner. | A full game is 2-4 grids one after another. The points are added up, and the highest total wins. |
| 54 | Søk etter en spiller du tror startet kampen. Riktig snur drakten og gir ett poeng - feil koster deg et liv. | Search for a player you think started the match. A correct guess flips the shirt and scores a point - a wrong one costs you a life. |
| 55 | Flere brett | Several boards |
| 56 | Et helt spill er 2-4 brett etter hverandre. Poengene legges sammen, og høyest sum vinner. | A full game is 2-4 boards one after another. The points are added up, and the highest total wins. |
| 57 | Liv og overtid | Lives and overtime |
| 58 | Feil gjetninger koster liv. Er livene brukt opp, kan du fortsette i overtid for moro skyld - det teller ikke mot en ren løsning. | Wrong guesses cost lives. Once your lives are used up, you can carry on in overtime for fun - it doesn't count towards a clean solve. |
| 59 | Ukens stilling | The week's standings |
| 60 | Det du finner på ukens brett legges sammen fra mandag til søndag. Høyest sum vinner. | What you find on the week's boards is added up from Monday to Sunday. The highest total wins. |
| 61 | Se hvordan det gikk | See how it went |
| 62 | Når du er ferdig, kan du se hvordan det gikk med alle på brettet. | When you're done, you can see how everyone did on the board. |
| 63 | Liv | Lives |
| 64 | Feil gjetninger koster liv. Finn alle spillerne som startet kampen før livene er brukt opp. | Wrong guesses cost lives. Find all the players who started the match before your lives run out. |
| 65 | Flere spillere? | More players? |
| 66 | Vil dere spille sammen, finnes XI Battle - der bytter dere på å gjette. | If you want to play together, there's XI Battle - where you take turns guessing. |
| 67 | Velg hvor mange fra hver | Choose how many from each |
| 68 | Legg til kategorier og bruk Flere / Færre for å bestemme hvor mange spørsmål du vil ha fra hver. Under «Avanserte valg» kan du begrense vanskelighetsgraden. | Add categories and use More / Fewer to decide how many questions you want from each. Under "Advanced options" you can limit the difficulty. |
| 69 | Eller velg selv | Or pick yourself |
| 70 | Vil du ha bestemte spørsmål? Start tom, og søk deg frem til dem. | Want specific questions? Start empty, and search for them. |
| 71 | Finpuss i steg 2 | Fine-tune in step 2 |
| 72 | Bytt rekkefølge med ↑ / ↓, og forkast eller bytt ut spørsmål du ikke vil ha. | Change the order with ↑ / ↓, and discard or swap questions you don't want. |
| 73 | PDF og lagring | PDF and saving |
| 74 | Last ned som PDF - med eller uten svar, så kan du skrive ut ett ark til deltakerne og ett til deg. Å lage en quiz lagrer den ikke automatisk: trykk «Lagre i Mine quizer». | Download as a PDF - with or without answers, so you can print one sheet for the participants and one for yourself. Making a quiz doesn't save it automatically: press "Save to My Quizzes". |

---

# Feilmeldinger fra serveren

Vises i røde bokser når noe går galt. Den engelske versjonen lages ved å bytte ut kjente biter (MessageTranslations.java). «…» = her settes et navn eller tall inn.

| Norsk | English | Fil |
|---|---|---|
| Passordet kan høyst være  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AccountService.java:114 |
| Passordet må være minst  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AccountService.java:143 |
| Navnet ditt må ha minst  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AccountService.java:167 |
| Navnet ditt kan ha høyst  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AccountService.java:170 |
| Kategorien kan ikke være lengre enn 200 tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:131 |
| Svarene kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:142 |
| Du har skrevet det samme svaret to ganger. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:145 |
| Svarene kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:153 |
| Wildcard må være ett av svarene. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:157 |
| Spillere har allerede svart på denne luka - type og svar kan ikke endres.  … Bruk gjennomgangen for å rette hvordan et svar leses. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:169 |
| « … » er allerede samlet under dette svaret. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:326 |
| Søknaden er allerede besvart. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:383 |
| Luka er stengt - spilleren kan ikke endre svarene lenger. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:386 |
| Meldingen kan ikke være lengre enn 300 tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:389 |
| Ugyldig svar å knytte til. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:454 |
| Dette valget finnes bare på opp-ned-luker. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:456 |
| Begrunnelsen kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:522 |
| Velg en dato mellom 1. november og 31. januar. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:593 |
| Testdata kan bare nullstilles før julekalenderen har startet. | ⚠️ mangler engelsk | com/quizapp/service/AdventAdminService.java:612 |
| Du kan klage når luka har stengt og resultatet er klart. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:394 |
| Spillmesteren har allerede godkjent resultatet for denne luka. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:396 |
| Du var ikke med på denne luka. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:398 |
| Du har allerede klaget på denne luka. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:400 |
| Dette svaret teller allerede. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:405 |
| Kommentaren kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:415 |
| Luka er stengt - svarene kan ikke endres lenger. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:568 |
| Du har ikke sendt inn svar på denne luka ennå. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:571 |
| Du har allerede søkt om å endre svarene på denne luka. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:574 |
| Skriv hvorfor du vil endre svarene. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:577 |
| Begrunnelsen kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:579 |
| Setningen må skrives nøyaktig som vist. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:582 |
| Svarene kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/AdventService.java:600 |
| Fant ikke innhold ( … ) med id  | ⚠️ mangler engelsk | com/quizapp/service/ContentTranslationService.java:332 |
| Kommentaren kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizComplaintService.java:87 |
| Denne klagen er allerede avgjort. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizComplaintService.java:119 |
| Notatet kan ikke være lengre enn  …  tegn. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizComplaintService.java:145 |
| Den daglige quizen bruker bare norske spørsmål. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:82 |
| Det spørsmålet er allerede med i quizen. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:85 |
| Dette er en spesialplass (Logo eller År) - velg et spørsmål av samme type. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:88 |
| Det spørsmålet er av en type du har utelatt for denne dagen. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:91 |
| Det aktuelle spørsmålet har gått ut på dato. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:95 |
| Det aktuelle spørsmålet er allerede brukt i en daglig quiz. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:98 |
| Det spørsmålet er ikke med i quizen. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizPreviewService.java:209 |
| Poeng må være mellom 0 og  … . | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizReviewService.java:256 |
| Dette er ikke et årstallsspørsmål. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizReviewService.java:262 |
| Ugyldig antall avgjørelser. | ⚠️ mangler engelsk | com/quizapp/service/DailyQuizReviewService.java:426 |
| Et år kan ha høyst  …  hint. | ⚠️ mangler engelsk | com/quizapp/service/FlashbackAdminService.java:73 |
| Spørsmålet er brukt i en daglig quiz og kan ikke slettes. Bytt det ut i morgendagens quiz først hvis det er der. | ⚠️ mangler engelsk | com/quizapp/service/TopicalQuestionService.java:134 |
| Det spørsmålet er ikke et aktuelt spørsmål. | ⚠️ mangler engelsk | com/quizapp/service/TopicalQuestionService.java:144 |
| Skriv spørsmålet. | ⚠️ mangler engelsk | com/quizapp/service/TopicalQuestionService.java:152 |
| Vanskelighetsgraden må være mellom 1 og 10. | ⚠️ mangler engelsk | com/quizapp/service/TopicalQuestionService.java:156 |
| Bare verten kan starte spillet på nytt. | Only the host can restart the game. | com/quizapp/controller/RoomController.java:189 |
| Dette rommet er ikke ferdig ennå. | This room hasn't finished yet. | com/quizapp/controller/RoomController.java:192 |
| Bare verten kan fjerne en spiller. | Only the host can remove a player. | com/quizapp/controller/RoomController.java:226 |
| Verten kan ikke fjerne seg selv - forlat rommet i stedet. | The host can't remove themselves - leave the room instead. | com/quizapp/controller/RoomController.java:234 |
| Gjester kan ikke være vert for et spill - logg inn for å opprette et rom, eller be verten om en romkode for å bli med. | Guests can't host a game - sign in to create a room, or ask the host for a room code to join. | com/quizapp/controller/RoomController.java:282 |
| For mange mislykkede innloggingsforsøk. Prøv igjen om  …  minutt(er). | Too many failed login attempts. Try again in  …  minute(s). | com/quizapp/security/LoginRateLimiter.java:57 |
| Kontoen din bruker Google-innlogging og har ikke noe passord å endre. | Your account signs in with Google and has no password to change. | com/quizapp/service/AccountService.java:136 |
| Feil nåværende passord. | Your current password is incorrect. | com/quizapp/service/AccountService.java:140 |
| Det nye passordet må være forskjellig fra det gamle. | The new password must be different from the old one. | com/quizapp/service/AccountService.java:147 |
| Navnet ditt kan ikke inneholde disse tegnene. | Your name can't contain those characters. | com/quizapp/service/AccountService.java:173 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/AccountService.java:295 |
| Fant ikke luke  … . | Couldn't find door  … . | com/quizapp/service/AdventAdminService.java:62 |
| Julekalenderen åpner 1. desember. | The advent calendar opens on 1 December. | com/quizapp/service/AdventService.java:282 |
| Fant ikke luke  … . | Couldn't find door  … . | com/quizapp/service/AdventService.java:306 |
| Julekalenderen åpner 1. desember. | The advent calendar opens on 1 December. | com/quizapp/service/AdventService.java:308 |
| Denne luka er ikke åpnet ennå. | This door hasn't opened yet. | com/quizapp/service/AdventService.java:310 |
| Det er ingen luke her. | There's no door here. | com/quizapp/service/AdventService.java:311 |
| Denne luka er stengt. | This door is closed. | com/quizapp/service/AdventService.java:511 |
| Jokeren kan ikke brukes på finalen. | The joker can't be used on the finale. | com/quizapp/service/AdventService.java:525 |
| Du har brukt alle jokerne dine. | You've used all your jokers. | com/quizapp/service/AdventService.java:530 |
| Du må skrive inn 4 svar. | You need to write 4 answers. | com/quizapp/service/AdventService.java:597 |
| Du har skrevet det samme svaret to ganger - de 4 svarene må være ulike. | You wrote the same answer twice - the 4 answers must all be different. | com/quizapp/service/AdventService.java:603 |
| Julekalender-wrapped er klar etter 24. desember. | Advent Wrapped is ready after 24 December. | com/quizapp/service/AdventService.java:618 |
| Fant ikke utvalg med id  | No pool found with id  | com/quizapp/service/AthletePoolService.java:57 |
| Fant ikke utvalg med id  | No pool found with id  | com/quizapp/service/AthletePoolService.java:70 |
| Fant ikke utvalg med id  | No pool found with id  | com/quizapp/service/AthletePoolService.java:140 |
| Fant ikke emne med id(er)  | No athlete found with id(s)  | com/quizapp/service/AthletePoolService.java:155 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/AthleteService.java:422 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/AthleteService.java:486 |
| Google-innloggingen kunne ikke bekreftes. Prøv igjen. | Google sign-in could not be verified. Please try again. | com/quizapp/service/AuthService.java:71 |
| Den e-postadressen har allerede en konto som er logget inn med Google - bruk "Fortsett med Google" i stedet. | That email already has an account signed in with Google - use "Continue with Google" instead. | com/quizapp/service/AuthService.java:128 |
| Det finnes allerede en konto med den e-postadressen - prøv å logge inn i stedet. | An account with that email already exists - try signing in instead. | com/quizapp/service/AuthService.java:131 |
| Det finnes allerede en konto med den e-postadressen - prøv å logge inn i stedet. | An account with that email already exists - try signing in instead. | com/quizapp/service/AuthService.java:187 |
| Bekreft e-postadressen din først - sjekk innboksen din for lenken, eller be om en ny. | Please verify your email first - check your inbox for the link, or request a new one. | com/quizapp/service/AuthService.java:221 |
| Denne bekreftelseslenken er ugyldig eller har utløpt - be om en ny. | This verification link is invalid or has expired - request a new one. | com/quizapp/service/AuthService.java:300 |
| Denne nullstillingslenken er ugyldig eller har utløpt - be om en ny. | This reset link is invalid or has expired - request a new one. | com/quizapp/service/AuthService.java:322 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/BullseyeAdminService.java:51 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/BullseyeAdminService.java:65 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/BullseyeAdminService.java:73 |
| Legg til minst 2 utøvere med statistikkverdier. | Add at least 2 athletes with stat values. | com/quizapp/service/BullseyeAdminService.java:90 |
| Fant ikke emne med id(er)  | No athlete found with id(s)  | com/quizapp/service/BullseyeAdminService.java:109 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/BullseyeOnlineService.java:95 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/BullseyeOnlineService.java:99 |
| Ikke nok Bullseye-spørsmål tilgjengelige for  …  spillere ennå - be en administrator legge til flere. | Not enough Bullseye questions available for  …  players yet - ask an admin to add more. | com/quizapp/service/BullseyeOnlineService.java:107 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/BullseyeOnlineService.java:250 |
| Denne runden er allerede ferdig. | This round is already finished. | com/quizapp/service/BullseyeOnlineService.java:251 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/BullseyeOnlineService.java:253 |
| Noen har allerede gjettet det navnet denne runden. | Someone's already guessed that name this round. | com/quizapp/service/BullseyeOnlineService.java:260 |
| Bare verten kan gå videre til neste runde. | Only the host can move on to the next round. | com/quizapp/service/BullseyeOnlineService.java:286 |
| Ikke alle har svart ennå. | Not everyone has answered yet. | com/quizapp/service/BullseyeOnlineService.java:290 |
| Bare verten kan bytte spørsmålet. | Only the host can swap the question. | com/quizapp/service/BullseyeOnlineService.java:351 |
| Det er ingen runde i gang å bytte. | There's no round in progress to swap. | com/quizapp/service/BullseyeOnlineService.java:356 |
| Det er for sent å bytte - noen har allerede svart denne runden. | It's too late to swap - someone has already answered this round. | com/quizapp/service/BullseyeOnlineService.java:359 |
| Ingen andre spørsmål igjen å bytte til. | No other questions left to swap to. | com/quizapp/service/BullseyeOnlineService.java:365 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/BullseyePlayService.java:151 |
| Fant ikke klubb med id  | No club found with id  | com/quizapp/service/ClubService.java:48 |
| Fant ikke klubb med id  | No club found with id  | com/quizapp/service/ClubService.java:59 |
| Du kan be om ny vurdering når quizen din er ferdig rettet. | You can ask for another look once your quiz has been fully graded. | com/quizapp/service/DailyQuizComplaintService.java:71 |
| Dette svaret er allerede regnet som riktig. | This answer already counts as correct. | com/quizapp/service/DailyQuizComplaintService.java:74 |
| Dette svaret kan du ikke be om ny vurdering av. | You can't ask for another look at this answer. | com/quizapp/service/DailyQuizComplaintService.java:77 |
| Du har allerede bedt om ny vurdering av dette svaret. | You've already asked for another look at this answer. | com/quizapp/service/DailyQuizComplaintService.java:80 |
| Du har brukt opp de  …  klagene du har på denne quizen. | You've used up the  …  complaints you have on this quiz. | com/quizapp/service/DailyQuizComplaintService.java:83 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/DailyQuizPreviewService.java:320 |
| Fant ikke daglig quiz med id  | No daily quiz found with id  | com/quizapp/service/DailyQuizReviewService.java:77 |
| Fant ikke daglig quiz med id  | No daily quiz found with id  | com/quizapp/service/DailyQuizReviewService.java:88 |
| Fant ikke forsøk med id  | No attempt found with id  | com/quizapp/service/DailyQuizReviewService.java:126 |
| Fant ikke daglig quiz med id  | No daily quiz found with id  | com/quizapp/service/DailyQuizReviewService.java:168 |
| Fant ikke svar med id  | No answer found with id  | com/quizapp/service/DailyQuizReviewService.java:238 |
| Dette svaret rettes automatisk og kan ikke endres. | This answer is graded automatically and can't be changed. | com/quizapp/service/DailyQuizReviewService.java:240 |
| Fant ikke svar med id  | No answer found with id  | com/quizapp/service/DailyQuizReviewService.java:260 |
| Fant ikke daglig quiz med id  | No daily quiz found with id  | com/quizapp/service/DailyQuizService.java:376 |
| Du har allerede sendt inn denne quizen. | You've already submitted this quiz. | com/quizapp/service/DailyQuizService.java:518 |
| Du har allerede sendt inn denne quizen. | You've already submitted this quiz. | com/quizapp/service/DailyQuizService.java:597 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/DailyQuizService.java:698 |
| Fant ikke 501-kategori med id  | No 501 category found with id  | com/quizapp/service/FiveOhOneCategoryService.java:53 |
| Fant ikke 501-kategori med id  | No 501 category found with id  | com/quizapp/service/FiveOhOneCategoryService.java:63 |
| Fant ikke 501-kategori med id  | No 501 category found with id  | com/quizapp/service/FiveOhOneCategoryService.java:121 |
| Fant ikke 501-kategori med id  | No 501 category found with id  | com/quizapp/service/FiveOhOneCategoryService.java:129 |
| Velg en kategori å spille. | Choose a category to play. | com/quizapp/service/FiveOhOneOnlineService.java:55 |
| Bare verten kan endre kategorien. | Only the host can change the category. | com/quizapp/service/FiveOhOneOnlineService.java:79 |
| Spillet har allerede startet - kategorien kan ikke endres nå. | The game has already started - the category can't change now. | com/quizapp/service/FiveOhOneOnlineService.java:82 |
| Det finnes ingen annen kategori å bytte til. | There's no other category to switch to. | com/quizapp/service/FiveOhOneOnlineService.java:91 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/FiveOhOneOnlineService.java:157 |
| 501 trenger nøyaktig 2 spillere for å starte. | 501 needs exactly 2 players to start. | com/quizapp/service/FiveOhOneOnlineService.java:160 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/FiveOhOneOnlineService.java:286 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/FiveOhOneOnlineService.java:288 |
| Det navnet er allerede kastet. | That name has already been thrown. | com/quizapp/service/FiveOhOneOnlineService.java:291 |
| Fant ikke oppføring med id  | No entry found with id  | com/quizapp/service/FiveOhOneOnlineService.java:305 |
| Fant ikke Flashback-år med id  | No Flashback year found with id  | com/quizapp/service/FlashbackAdminService.java:59 |
| Fant ikke Flashback-år med id  | No Flashback year found with id  | com/quizapp/service/FlashbackAdminService.java:86 |
| Ikke nok Flashback-år tilgjengelige ennå - be en administrator legge til flere. | Not enough Flashback years available yet - ask an admin to add more. | com/quizapp/service/FlashbackOnlineService.java:73 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/FlashbackOnlineService.java:115 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/FlashbackOnlineService.java:118 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/FlashbackOnlineService.java:259 |
| Denne runden er allerede ferdig. | This round is already finished. | com/quizapp/service/FlashbackOnlineService.java:260 |
| Du har allerede svart på dette hintet - vent på de andre. | You've already answered this clue - wait for everyone else. | com/quizapp/service/FlashbackOnlineService.java:270 |
| Det året er allerede gjettet på et tidligere hint denne runden. | That year's already been guessed on an earlier clue this round. | com/quizapp/service/FlashbackOnlineService.java:281 |
| Bare verten kan gå videre til neste runde. | Only the host can move on to the next round. | com/quizapp/service/FlashbackOnlineService.java:297 |
| Denne runden er ikke ferdig ennå. | This round isn't finished yet. | com/quizapp/service/FlashbackOnlineService.java:301 |
| Bare verten kan bytte året. | Only the host can swap the year. | com/quizapp/service/FlashbackOnlineService.java:332 |
| Det er ingen runde i gang å bytte. | There's no round in progress to swap. | com/quizapp/service/FlashbackOnlineService.java:337 |
| Det er for sent å bytte - noen har allerede gjettet denne runden. | It's too late to swap - someone has already guessed this round. | com/quizapp/service/FlashbackOnlineService.java:341 |
| Ingen andre år igjen å bytte til. | No other years left to swap to. | com/quizapp/service/FlashbackOnlineService.java:347 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridAdminService.java:72 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridAdminService.java:88 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridAdminService.java:106 |
| Legg til minst én kandidat, eller slå på "alle emner i denne kategorien". | Add at least one candidate, or switch on "every subject in this category". | com/quizapp/service/GridAdminService.java:146 |
| Fant ikke emne med id(er)  | No athlete found with id(s)  | com/quizapp/service/GridAdminService.java:156 |
| Intern feil ved bygging av kandidatlisten - prøv å lagre på nytt. | Internal error building the candidate list - please try saving again. | com/quizapp/service/GridAdminService.java:180 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/GridAdminService.java:200 |
| Fant ikke klubb med id  | No club found with id  | com/quizapp/service/GridAdminService.java:222 |
| Det bildet hører ikke til ' … '. | That photo doesn't belong to ' … '. | com/quizapp/service/GridAdminService.java:234 |
| Den beskrivelsen hører ikke til ' … '. | That description doesn't belong to ' … '. | com/quizapp/service/GridAdminService.java:245 |
| Velg 2-4 grids å spille. | Choose 2-4 grids to play. | com/quizapp/service/GridBattleOnlineService.java:59 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/GridBattleOnlineService.java:107 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/GridBattleOnlineService.java:110 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/GridBattleOnlineService.java:235 |
| Dette gridet er allerede ferdig. | This grid is already finished. | com/quizapp/service/GridBattleOnlineService.java:236 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/GridBattleOnlineService.java:238 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/GridBattleOnlineService.java:283 |
| Dette gridet er allerede ferdig. | This grid is already finished. | com/quizapp/service/GridBattleOnlineService.java:284 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/GridBattleOnlineService.java:286 |
| Bare verten kan gå videre til neste grid. | Only the host can move on to the next grid. | com/quizapp/service/GridBattleOnlineService.java:312 |
| Dette gridet er ikke ferdig ennå. | This grid isn't finished yet. | com/quizapp/service/GridBattleOnlineService.java:316 |
| Dette rommet bruker ikke tilfeldig gridvalg. | This room isn't using random grid selection. | com/quizapp/service/GridBattleOnlineService.java:360 |
| Et grid er allerede valgt for denne runden. | A grid has already been chosen for this round. | com/quizapp/service/GridBattleOnlineService.java:363 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/GridBattleOnlineService.java:368 |
| Det var ikke ett av de tilbudte valgene. | That wasn't one of the offered choices. | com/quizapp/service/GridBattleOnlineService.java:371 |
| Dette rommet bruker ikke tilfeldig gridvalg. | This room isn't using random grid selection. | com/quizapp/service/GridBattleOnlineService.java:399 |
| Et grid er allerede valgt for denne runden. | A grid has already been chosen for this round. | com/quizapp/service/GridBattleOnlineService.java:402 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/GridBattleOnlineService.java:407 |
| Ingen andre grids igjen å vise. | No other grids left to show. | com/quizapp/service/GridBattleOnlineService.java:414 |
| Fant ikke kategori med id  | No category found with id  | com/quizapp/service/GridCategoryService.java:83 |
| Fant ikke kategori med id  | No category found with id  | com/quizapp/service/GridCategoryService.java:118 |
| Denne kategorien brukes fortsatt av minst ett emne, én klubb, ett grid, ett utvalg, et bullseye-, tension-, 501- eller imposter-element - flytt dem først. | This category is still used by at least one athlete, club, grid, pool, bullseye, tension, 501 or imposter item - reassign those first. | com/quizapp/service/GridCategoryService.java:129 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:65 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:84 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:233 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:246 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:263 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:300 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:326 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:339 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:367 |
| Dette gridet er allerede ferdig. Start overtid for å fortsette å gjette. | This grid is already finished. Start overtime to keep guessing. | com/quizapp/service/GridPlayService.java:371 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:417 |
| Overtid er bare tilgjengelig når gridet er ferdig. | Overtime is only available once the grid is finished. | com/quizapp/service/GridPlayService.java:420 |
| Fant ikke grid med id  | No grid found with id  | com/quizapp/service/GridPlayService.java:430 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/GridPlayService.java:442 |
| Den filen er tom. | That file is empty. | com/quizapp/service/ImageStorageService.java:62 |
| Bildet er for stort - grensen er 8 MB. | That picture is too large - the limit is 8 MB. | com/quizapp/service/ImageStorageService.java:63 |
| Det ser ikke ut som et bilde - bruk JPG, PNG, WebP eller GIF. | That doesn't look like a picture - use a JPG, PNG, WebP or GIF. | com/quizapp/service/ImageStorageService.java:70 |
| Kunne ikke behandle bildet - prøv en annen fil. | Couldn't process that picture - try a different file. | com/quizapp/service/ImageStorageService.java:97 |
| Bildeopplasting er ikke satt opp ennå - legg til lagringsinnstillingene (se README) eller lim inn en lenke i stedet. | Picture uploads aren't set up yet - add the storage settings (see the README) or paste a link instead. | com/quizapp/service/ImageStorageService.java:104 |
| Bildelageret avviste opplastingen (HTTP  … ). Sjekk lagringsinnstillingene og at bøtten finnes. | The picture store rejected the upload (HTTP  … ). Check the storage settings and that the bucket exists. | com/quizapp/service/ImageStorageService.java:124 |
| Kunne ikke nå bildelageret - prøv igjen om litt. | Couldn't reach the picture store - try again in a moment. | com/quizapp/service/ImageStorageService.java:128 |
| Fant ikke imposter-brett med id  | No imposter grid found with id  | com/quizapp/service/ImposterGridAdminService.java:51 |
| Fant ikke imposter-brett med id  | No imposter grid found with id  | com/quizapp/service/ImposterGridAdminService.java:64 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/ImposterGridAdminService.java:87 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/ImposterGridAdminService.java:96 |
| Fant ikke klubb med id  | No club found with id  | com/quizapp/service/ImposterGridAdminService.java:105 |
| Fant ikke imposter-brett med id  | No imposter grid found with id  | com/quizapp/service/ImposterGridPlayService.java:72 |
| Fant ikke rute med id  | No tile found with id  | com/quizapp/service/ImposterGridPlayService.java:99 |
| Den ruten hører ikke til dette brettet. | That tile doesn't belong to this grid. | com/quizapp/service/ImposterGridPlayService.java:101 |
| Fant ikke imposter-brett med id  | No imposter grid found with id  | com/quizapp/service/ImposterGridPlayService.java:125 |
| Velg 2-4 brett å spille. | Choose 2-4 boards to play. | com/quizapp/service/ImposterOnlineService.java:68 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/ImposterOnlineService.java:113 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/ImposterOnlineService.java:116 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/ImposterOnlineService.java:267 |
| Dette brettet er allerede ferdig. | This board is already finished. | com/quizapp/service/ImposterOnlineService.java:268 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/ImposterOnlineService.java:270 |
| Den ruten er allerede snudd. | That tile has already been flipped. | com/quizapp/service/ImposterOnlineService.java:279 |
| Fant ikke rute med id  | No tile found with id  | com/quizapp/service/ImposterOnlineService.java:283 |
| Dette brettet er ikke ferdig ennå. | This board isn't finished yet. | com/quizapp/service/ImposterOnlineService.java:312 |
| Bare verten kan gå videre til neste brett. | Only the host can move on to the next board. | com/quizapp/service/ImposterOnlineService.java:341 |
| Dette brettet er ikke ferdig ennå. | This board isn't finished yet. | com/quizapp/service/ImposterOnlineService.java:345 |
| Dette rommet bruker ikke tilfeldig brettvalg. | This room isn't using random board selection. | com/quizapp/service/ImposterOnlineService.java:383 |
| Et brett er allerede valgt for denne runden. | A board has already been chosen for this round. | com/quizapp/service/ImposterOnlineService.java:386 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/ImposterOnlineService.java:391 |
| Det var ikke ett av de tilbudte valgene. | That wasn't one of the offered choices. | com/quizapp/service/ImposterOnlineService.java:394 |
| Dette rommet bruker ikke tilfeldig brettvalg. | This room isn't using random board selection. | com/quizapp/service/ImposterOnlineService.java:417 |
| Et brett er allerede valgt for denne runden. | A board has already been chosen for this round. | com/quizapp/service/ImposterOnlineService.java:420 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/ImposterOnlineService.java:425 |
| Ingen andre brett igjen å vise. | No other boards left to show. | com/quizapp/service/ImposterOnlineService.java:432 |
| Fant ikke Starting XI-brett med id  | No Starting XI board found with id  | com/quizapp/service/LineupAdminService.java:66 |
| Fant ikke Starting XI-brett med id  | No Starting XI board found with id  | com/quizapp/service/LineupAdminService.java:82 |
| Fant ikke Starting XI-brett med id  | No Starting XI board found with id  | com/quizapp/service/LineupAdminService.java:102 |
| Formasjon  …  trenger nøyaktig  …  startspillere - fikk  … . | Formation  …  needs exactly  …  starters - got  … . | com/quizapp/service/LineupAdminService.java:113 |
| Plassindeks  …  er utenfor gyldig område for  … . | Slot index  …  is out of range for  … . | com/quizapp/service/LineupAdminService.java:120 |
| To startspillere kan ikke dele formasjonsplass  … . | Two starters can't share formation slot  … . | com/quizapp/service/LineupAdminService.java:123 |
| Legg til minst én kandidat, eller slå på "alle emner i denne kategorien". | Add at least one candidate, or switch on "every subject in this category". | com/quizapp/service/LineupAdminService.java:161 |
| Fant ikke emne med id(er)  | No athlete found with id(s)  | com/quizapp/service/LineupAdminService.java:171 |
| Fant ikke emne med id  | No subject found with id  | com/quizapp/service/LineupAdminService.java:205 |
| Velg 2-4 Starting XI-brett å spille. | Choose 2-4 Starting XI boards to play. | com/quizapp/service/LineupBattleOnlineService.java:66 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/LineupBattleOnlineService.java:109 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/LineupBattleOnlineService.java:112 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/LineupBattleOnlineService.java:236 |
| Dette brettet er allerede ferdig. | This board is already finished. | com/quizapp/service/LineupBattleOnlineService.java:237 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/LineupBattleOnlineService.java:239 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/LineupBattleOnlineService.java:284 |
| Dette brettet er allerede ferdig. | This board is already finished. | com/quizapp/service/LineupBattleOnlineService.java:285 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/LineupBattleOnlineService.java:287 |
| Bare verten kan gå videre til neste brett. | Only the host can move on to the next board. | com/quizapp/service/LineupBattleOnlineService.java:312 |
| Dette brettet er ikke ferdig ennå. | This board isn't finished yet. | com/quizapp/service/LineupBattleOnlineService.java:316 |
| Dette rommet bruker ikke tilfeldig brettvalg. | This room isn't using random board selection. | com/quizapp/service/LineupBattleOnlineService.java:356 |
| Et brett er allerede valgt for denne runden. | A board has already been chosen for this round. | com/quizapp/service/LineupBattleOnlineService.java:359 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/LineupBattleOnlineService.java:364 |
| Det var ikke ett av de tilbudte valgene. | That wasn't one of the offered choices. | com/quizapp/service/LineupBattleOnlineService.java:367 |
| Dette rommet bruker ikke tilfeldig brettvalg. | This room isn't using random board selection. | com/quizapp/service/LineupBattleOnlineService.java:390 |
| Et brett er allerede valgt for denne runden. | A board has already been chosen for this round. | com/quizapp/service/LineupBattleOnlineService.java:393 |
| Det er ikke din tur til å velge. | It's not your turn to choose. | com/quizapp/service/LineupBattleOnlineService.java:398 |
| Ingen andre brett igjen å vise. | No other boards left to show. | com/quizapp/service/LineupBattleOnlineService.java:405 |
| Dette brettet er allerede ferdig. | This board is already finished. | com/quizapp/service/LineupPlayService.java:307 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/LineupPlayService.java:357 |
| Fant ikke Starting XI-brett med id  | No Starting XI board found with id  | com/quizapp/service/LineupPlayService.java:408 |
| Fant ikke straffekonkurranse med id  | No penalty shootout found with id  | com/quizapp/service/PenaltyShootoutAdminService.java:74 |
| To spark kan ikke dele rekkefølge  … . | Two kicks can't share order  … . | com/quizapp/service/PenaltyShootoutAdminService.java:86 |
| Sparkrekkefølgen må gå fra 1.. …  uten hull - mangler spark  … . | Kick order must run 1.. …  with no gaps - missing kick  … . | com/quizapp/service/PenaltyShootoutAdminService.java:92 |
| Fant ikke emne med id(er)  | No athlete found with id(s)  | com/quizapp/service/PenaltyShootoutAdminService.java:122 |
| Fant ikke straffekonkurranse med id  | No penalty shootout found with id  | com/quizapp/service/PenaltyShootoutAdminService.java:178 |
| Fant ikke straffekonkurranse med id  | No penalty shootout found with id  | com/quizapp/service/PenaltyShootoutPlayService.java:187 |
| Kunne ikke lese den opplastede filen:  | Could not read the uploaded file:  | com/quizapp/service/QuestionImportService.java:68 |
| Kunne ikke tolke CSV-filen:  | Could not parse the CSV:  | com/quizapp/service/QuestionImportService.java:71 |
| "question" må fylles ut | "question" is required | com/quizapp/service/QuestionImportService.java:110 |
| "category" må fylles ut | "category" is required | com/quizapp/service/QuestionImportService.java:111 |
| "answer" må fylles ut | "answer" is required | com/quizapp/service/QuestionImportService.java:112 |
| "language" må fylles ut | "language" is required | com/quizapp/service/QuestionImportService.java:113 |
| "difficulty" må fylles ut | "difficulty" is required | com/quizapp/service/QuestionImportService.java:114 |
| "difficulty" må være et heltall, fikk " … " | "difficulty" must be a whole number, got " … " | com/quizapp/service/QuestionImportService.java:120 |
| "difficulty" må være mellom 1 og 10, fikk  | "difficulty" must be between 1 and 10, got  | com/quizapp/service/QuestionImportService.java:123 |
| "language" må være en av EN, DE, FR, ES, NO - fikk " … " | "language" must be one of EN, DE, FR, ES, NO - got " … " | com/quizapp/service/QuestionImportService.java:130 |
| Fant ikke etikett med id  | No label found with id  | com/quizapp/service/QuestionLabelService.java:49 |
| Fant ikke etikett med id  | No label found with id  | com/quizapp/service/QuestionLabelService.java:62 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/QuestionService.java:39 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/QuestionService.java:146 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/QuestionService.java:168 |
| Fant ikke etikett med id(er)  | No label found with id(s)  | com/quizapp/service/QuestionService.java:194 |
| Ingen spørsmål i banken samsvarer med disse kategoriene/etikettene/språket/vanskelighetsgraden ennå.  … Be en administrator legge til noen først. | No questions in the bank match those categories/labels/language/difficulty yet.  … Ask an admin to add some first. | com/quizapp/service/QuizService.java:70 |
| Ingen andre " … "-spørsmål er tilgjengelige å erstatte dette med. | No other " … " question is available to replace this one with. | com/quizapp/service/QuizService.java:119 |
| Fant ikke quizmal med id  | No quiz template found with id  | com/quizapp/service/QuizTemplateService.java:67 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/QuizTemplateService.java:81 |
| Fant ikke quizmal med id  | No quiz template found with id  | com/quizapp/service/QuizTemplateService.java:108 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/ReportService.java:31 |
| Fant ikke rapport med id  | No report found with id  | com/quizapp/service/ReportService.java:57 |
| Dette spillet har allerede startet - du kan ikke bli med midt i spillet. | This game has already started - you can't join mid-game. | com/quizapp/service/RoomService.java:82 |
| Dette rommet har allerede maksimalt  …  spillere. | This room already has the maximum of  …  players. | com/quizapp/service/RoomService.java:91 |
| Navnet " … " er allerede tatt i dette rommet - bruk et annet navn. | The name " … " is already taken in this room - please use a different name. | com/quizapp/service/RoomService.java:96 |
| Fant ikke rom med kode  | No room found with code  | com/quizapp/service/RoomService.java:132 |
| Du er allerede vert. | You're already the host. | com/quizapp/service/RoomService.java:213 |
| Verten er fortsatt tilkoblet. | The host is still connected. | com/quizapp/service/RoomService.java:220 |
| Fant ikke deltaker med id  | No participant found with id  | com/quizapp/service/RoomService.java:238 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/SavedQuizService.java:33 |
| Fant ikke lagret quiz med id  | No saved quiz found with id  | com/quizapp/service/SavedQuizService.java:50 |
| Fant ikke lagret quiz med id  | No saved quiz found with id  | com/quizapp/service/SavedQuizService.java:92 |
| Fant ikke lagret quiz med id  | No saved quiz found with id  | com/quizapp/service/SavedQuizService.java:99 |
| Fant ikke konto for  | No account found for  | com/quizapp/service/SubmittedQuestionService.java:37 |
| Fant ikke innsending med id  | No submission found with id  | com/quizapp/service/SubmittedQuestionService.java:68 |
| Fant ikke innsending med id  | No submission found with id  | com/quizapp/service/SubmittedQuestionService.java:92 |
| Fant ikke Tension-kategori med id  | No tension category found with id  | com/quizapp/service/TensionCategoryService.java:36 |
| Fant ikke Tension-kategori med id  | No tension category found with id  | com/quizapp/service/TensionCategoryService.java:74 |
| Fant ikke Tension-kategori med id  | No tension category found with id  | com/quizapp/service/TensionCategoryService.java:83 |
| Ikke nok Tension-spørsmål tilgjengelige for den kategorien ennå. | Not enough tension questions available for that category yet. | com/quizapp/service/TensionOnlineService.java:45 |
| Bare verten kan bytte spørsmålet. | Only the host can swap the question. | com/quizapp/service/TensionOnlineService.java:65 |
| Det er ingen runde i gang å bytte. | There's no round in progress to swap. | com/quizapp/service/TensionOnlineService.java:70 |
| Det er for sent å bytte - noen har allerede svart denne runden. | It's too late to swap - someone has already answered this round. | com/quizapp/service/TensionOnlineService.java:73 |
| Ingen andre spørsmål igjen å bytte til. | No other questions left to swap to. | com/quizapp/service/TensionOnlineService.java:79 |
| Bare verten kan starte spillet. | Only the host can start the game. | com/quizapp/service/TensionOnlineService.java:138 |
| Det trengs minst 2 spillere for å starte. | Need at least 2 players to start. | com/quizapp/service/TensionOnlineService.java:141 |
| Dette spillet er allerede ferdig. | This game has already finished. | com/quizapp/service/TensionOnlineService.java:270 |
| Denne runden er allerede ferdig. | This round is already finished. | com/quizapp/service/TensionOnlineService.java:271 |
| Det er ikke din tur. | It's not your turn. | com/quizapp/service/TensionOnlineService.java:273 |
| Det svaret er allerede brukt av en annen spiller denne runden. | That answer's already been used by another player this round. | com/quizapp/service/TensionOnlineService.java:280 |
| Bare verten kan gå videre til neste spørsmål. | Only the host can move on to the next question. | com/quizapp/service/TensionOnlineService.java:303 |
| Ikke alle har svart ennå. | Not everyone has answered yet. | com/quizapp/service/TensionOnlineService.java:307 |
| Fant ikke Tension-spørsmål med id  | No tension question found with id  | com/quizapp/service/TensionQuestionService.java:53 |
| Fant ikke Tension-spørsmål med id  | No tension question found with id  | com/quizapp/service/TensionQuestionService.java:166 |
| Fant ikke Tension-spørsmål med id  | No tension question found with id  | com/quizapp/service/TensionQuestionService.java:174 |
| Fant ikke spørsmål med id  | No question found with id  | com/quizapp/service/TopicalQuestionService.java:143 |

# E-post, PDF og annen tekst fra serveren

| Norsk | English | Fil |
|---|---|---|
| Nullstill passordet ditt på Quizzes | Reset your Quizzes password | com/quizapp/service/MailService.java:55 |
| Noen (forhåpentligvis deg) ba om å nullstille passordet på Quizzes-kontoen din.↵ ↵  | Someone (hopefully you) asked to reset the password on your Quizzes account.↵ ↵  | com/quizapp/service/MailService.java:56 |
| Nullstill det her - denne lenken virker i 30 minutter:↵  | Reset it here - this link works for 30 minutes:↵  | com/quizapp/service/MailService.java:57 |
| Hvis du ikke ba om dette, kan du trygt ignorere denne e-posten - passordet ditt endres ikke. | If you didn't request this, you can safely ignore this email - your password won't change. | com/quizapp/service/MailService.java:58 |
| Logg inn på Quizzes med Google | Sign in to Quizzes with Google | com/quizapp/service/MailService.java:63 |
| Noen (forhåpentligvis deg) ba om å nullstille passordet på Quizzes-kontoen din.↵ ↵  | Someone (hopefully you) asked to reset the password on your Quizzes account.↵ ↵  | com/quizapp/service/MailService.java:64 |
| Kontoen din bruker Google-innlogging og har ikke noe eget passord. Logg inn med «Fortsett med Google» her:↵  | Your account uses Google sign-in and has no password of its own. Sign in with "Continue with Google" here:↵  | com/quizapp/service/MailService.java:65 |
| Hvis du ikke ba om dette, kan du trygt ignorere denne e-posten. | If you didn't request this, you can safely ignore this email. | com/quizapp/service/MailService.java:66 |
| Bekreft e-postadressen din på Quizzes | Verify your Quizzes email | com/quizapp/service/MailService.java:71 |
| Velkommen til Quizzes! Bekreft at dette er e-postadressen din for å fullføre oppsettet av kontoen din.↵ ↵  | Welcome to Quizzes! Confirm this is your email address to finish setting up your account.↵ ↵  | com/quizapp/service/MailService.java:72 |
| Bekreft den her - denne lenken virker i 30 minutter:↵  | Verify it here - this link works for 30 minutes:↵  | com/quizapp/service/MailService.java:73 |
| Hvis du ikke opprettet denne kontoen, kan du trygt ignorere denne e-posten. | If you didn't create this account, you can safely ignore this email. | com/quizapp/service/MailService.java:74 |
| Ukentlige grids | Weekly grids | com/quizapp/service/StatisticsService.java:175 |
| Straffekonkurranse | Penalty Shootout | com/quizapp/service/StatisticsService.java:181 |
| Straffekonkurranse | Penalty Shootout | com/quizapp/service/StatisticsService.java:198 |
| Uten kategori | Uncategorized | com/quizapp/service/StatisticsService.java:212 |
| Uten kategori | Uncategorized | com/quizapp/service/StatisticsService.java:225 |
| Kunne ikke lage PDF:  | Failed to generate PDF:  | com/quizapp/service/PdfService.java:60 |
|  - Vanskelighetsgrad  |  - Difficulty  | com/quizapp/service/PdfService.java:81 |
| [Bildet kunne ikke lastes] | [Picture could not be loaded] | com/quizapp/service/PdfService.java:91 |
| Svar:  | Answer:  | com/quizapp/service/PdfService.java:96 |
| Svar:  | Answer:  | com/quizapp/service/PdfService.java:98 |
| Gi ligaen et navn på 1-40 tegn. | Give the league a name of 1-40 characters. | com/quizapp/service/LeagueService.java:84 |
| Ligaen er full (maks 50 spillere). | The league is full (50 players at most). | com/quizapp/service/LeagueService.java:120 |
| Bruk «Forlat ligaen» for å gå ut selv. | Use "Leave league" to leave it yourself. | com/quizapp/service/LeagueService.java:149 |
| Fant ikke spilleren i ligaen. | That player isn't in the league. | com/quizapp/service/LeagueService.java:153 |
| Sesongen pågår fortsatt. | The season is still running. | com/quizapp/service/LeagueService.java:181 |
| Fant ikke sesongen. | Season not found. | com/quizapp/service/LeagueService.java:244 |
| Fant ikke ligaen. | League not found. | com/quizapp/service/LeagueService.java:337 |
| Fant ikke ligaen. | League not found. | com/quizapp/service/LeagueService.java:345 |
| Velg et format for sesongen. | Choose a format for the season. | com/quizapp/service/LeagueService.java:525 |
| Velg en lengde på 1-12 uker. | Choose a length of 1-12 weeks. | com/quizapp/service/LeagueService.java:536 |
| Velg en lengde på 1-52 uker, eller ingen slutt. | Choose a length of 1-52 weeks, or no end. | com/quizapp/service/LeagueService.java:543 |
| Velg når sesongen starter. | Choose when the season starts. | com/quizapp/service/LeagueService.java:559 |
| Startdatoen kan ikke være tilbake i tid. | The start date can't be in the past. | com/quizapp/service/LeagueService.java:562 |
| Sesongen kan starte senest 90 dager fram i tid. | The season can start at most 90 days ahead. | com/quizapp/service/LeagueService.java:565 |
| Ligaer er for spillerkontoer. | Leagues are for player accounts. | com/quizapp/service/LeagueService.java:617 |
| Fant ingen liga med den koden. | No league has that code. | com/quizapp/service/LeagueService.java:623 |
| Fant ikke ligaen. | League not found. | com/quizapp/service/LeagueService.java:631 |
| Bare den som styrer ligaen kan gjøre dette. | Only the league's owner can do this. | com/quizapp/service/LeagueService.java:637 |
| Denne kontoen er allerede bekreftet - logg inn som vanlig. | This account is already confirmed - just sign in. | com/quizapp/service/AuthService.java:180 |
| Straffekonkurranse | Penalty Shootout | com/quizapp/service/PlayAccessService.java:52 |
| Samme navn når spesialtegn/aksenter normaliseres | Same name once special letters/accents are normalized | com/quizapp/service/AthleteService.java:323 |
| Én oppføring ser ut som en versjon av den andre med bare etternavn | One entry looks like a last-name-only version of the other | com/quizapp/service/AthleteService.java:334 |
| Én oppføring ser ut som en versjon av den andre med bare etternavn | One entry looks like a last-name-only version of the other | com/quizapp/service/AthleteService.java:337 |
| Straffekonkurranse | Penalty Shootout | com/quizapp/service/AthleteService.java:478 |
| Navnet er allerede i bruk av en annen spiller. Velg et annet. | That name is already used by another player. Please choose another. | com/quizapp/service/DisplayNameService.java:36 |

# Mangler oversettelse

Disse vises på norsk også når språket står på engelsk.


# Tekst som ikke går gjennom oversettelsen

Funnet automatisk – tekst skrevet rett i sidene uten `$t(...)`. Noen er ufarlige (navn, tall, eksempler), men det som er norsk her vises på norsk også på engelsk.

- `src/components/LanguageToggle.vue:2` — aria-label="Language / Språk"

# Engelske oversettelser som ikke brukes lenger

Ligger i en.js, men teksten ble ikke funnet noe sted i koden (verken direkte eller i lister). Trolig rester etter endret tekst – ufarlig, kan ryddes.

- {0} gang¦{0} ganger → {0} time¦{0} times
- Tidligere uker → Earlier weeks
- Vis {0} til → Show {0} more
- Slo eksperten → Beat the expert
- Slo eksperten oftest → Beat the expert most often
- Du må svare samme dag - leverer du ikke, får du 0 den dagen. → You have to answer on the same day - if you don't, you score 0 that day.
- Spill dagens quiz mot vennene dine - head-to-head eller på poeng. → Play the daily quiz against your friends - head-to-head or on points.
- Ny konto → New account
- Bli med uten konto → Join without an account
- poeng i dag → points today
-  er → s are
- (Din tur)  → (Your turn)
- (gjest) → (guest)
- , nå på → , now on
- - får → - scores
- - får 0 → - scores 0
- - én utslåing per runde. → - one elimination per round.
- -sonen, koster det deg. → territory and it costs you.
- 1 = alene → 1 = solo
- 15 pubquiz-spørsmål, nye hver dag. Skriv svarene dine, se hvordan det gikk, og kjemp om ukens seier. → 15 pub-quiz questions, fresh every day. Type your answers, see how you scored, and compete for the weekly win.
- Alle har svart! Avslører om → Everyone's locked in! Revealing in
- Allerede ferdig → Already finished
- Arsenal XI · Community Shield 2014 → Arsenal XI · 2014 Community Shield
- Bare to igjen… → Down to the final two…
- Bland kategorier, velg vanskelighetsgrad, og endre rekkefølge eller bytt ut spørsmål før du skriver ut. → Mix categories, set a difficulty, then reorder or swap out anything before you print it.
- Bli med med kode → → Join with a code →
- Bli med som gjest → Join as a guest
- Bytt på å nevne noen nær målet. Hver runde blir den → Take turns naming someone close to the target. Each round the
- Ikke vis tips automatisk → Don't show tips automatically
- Tipsene åpner ikke av seg selv akkurat nå. Du kan alltid åpne dem med «Tips»-knappen på hver side. → Tips aren't opening by themselves right now. You can always open them with the "Tips" button on each page.
- Tipsene åpner av seg selv første gang du besøker en side, og aldri igjen etter det. Du kan alltid åpne dem med «Tips»-knappen på siden. → Tips open by themselves the first time you visit a page, and never again after that. You can always open them with the "Tips" button on the page.
- Vis tipsene på nytt → Show the tips again
- Tipsene åpner igjen første gang du besøker hver side. → Tips will open again the first time you visit each page.
- Passordet er endret. → Your password was changed.
- ✓ Riktig → ✓ Correct
- {0} sin tur - velg en rute → {0}'s turn - pick a tile
- Dagens quiz venter på deg → Today's Daily Quiz is waiting
- Daglige og ukentlige quizer → Daily & weekly quizzes
- Denne siden er privat - skriv inn PIN-koden. → This page is private - enter the PIN.
- Det er deg ·  → That's you ·
- Det er deg · → That's you ·
- Det riktige svaret → The real answer
- Din tur - velg en rute → Your turn - pick a tile
- Du fikk → You scored
- Du slo eksperten! → You beat the expert!
- Du var like god som eksperten! → You matched the expert!
- Eksperten: {0} → The Expert: {0}
- En ny daglig quiz, hver dag → A new daily quiz, every day
- En ny hver dag → A new one every day
- Feil PIN-kode. → Wrong PIN.
- Forhåndsvisning av 501: en poengsum som teller ned fra 501 mot et utsjekkvindu. → Preview of 501: a running score counting down from 501 toward a checkout window.
- Forhåndsvisning av Bullseye: et måltall, der hver spillers gjetning rangeres etter hvor langt unna den er. → Preview of Bullseye: a target number, with each player's guess ranked by how far off it is.
- Forhåndsvisning av Grid Battle: et grid med skjulte ruter, noen løst med spillerbilde og navn, hver med et lite hint. → Preview of Grid Battle: a grid of hidden tiles, some solved with a player photo and name, each with a small hint.
- Forhåndsvisning av Tension: en skjult rangert liste med ti svar, med et fellesvar rett etter slutten. → Preview of Tension: a hidden ranked list of ten answers, with a trap answer just past the end.
- Forhåndsvisning av et Imposter-brett: et rutenett der et par ruter er avslørt som imposters. → Preview of an Imposter board: a grid of tiles where a couple are revealed as imposters.
- Fortsett med e-post → Continue with email
- Fortsett → Continue
- Funnet av → Found by
- Gi spillerne navn → Name the players
- Gjett en hel startellever, posisjon for posisjon, før ukens brett går tom for liv. → Guess a full lineup, position by position, before the week's board runs out of lives.
- Godta informasjonskapsler → Accept cookies
- Grid · «Toppscorere for Spurs, 2023/24» → Grid · “Spurs top scorers, 2023/24”
- Har du allerede en konto? Logg inn → Already have an account? Sign in
- Har du fått en romkode fra en vert? Hopp rett inn. → Got a room code from someone hosting? Jump straight in.
- Har du fått en romkode fra noen som er vert for et spill? Du trenger ingen konto. → Got a room code from someone hosting a game? No account needed.
- Ikke rangert → Not ranked
- Ikke rangert · → Not ranked ·
- Ingen er ferdige ennå… → Nobody's finished yet…
- Ingen spillere registrert ennå. → No players registered yet.
- Ingen venter på å spille - sjekk topplisten, eller → No one's waiting to play - check the leaderboard, or
- Innlogging med Google krever at den valgfrie cookie-innstillingen er slått på. → Sign in with Google needs the optional cookie setting turned on.
- Kan du få høyere poengsum enn eksperten? → Can you score higher than the expert?
- Kanskje senere → Maybe later
- Kartspørsmål → Map questions
- Kategori · «Premier League-kamper» → Category · “Premier League appearances”
- Kunne ikke endre poengsummen. → Could not change that score.
- Kunne ikke fjerne gjesten. → Could not remove that guest.
- Kunne ikke laste gjesteoversikten. → Could not load the guest list.
- Kunne ikke legge til gjesten. → Could not add that guest.
- Kunne ikke nullstille spilleren. → Could not reset that player.
- Kunne ikke starte quizen for den gjesten. → Could not start the quiz for that guest.
- Lag en egen quiz for venner, kolleger eller quizkvelden på lokalpuben. → Build a custom quiz for friends, colleagues, or your local pub night.
- Lag en quiz → → Create a quiz →
- Legg til en gjest → Add a guest
- Legg til i den felles banken selv - gjennomgås av en administrator, og kan uansett brukes i dine egne quizer. → Add to the shared bank yourself - admin-reviewed, and usable in your own quizzes either way.
- Neste gjest → Next guest
- Nesten ferdig - sjekk e-posten din for en bekreftelseslenke (den virker i 30 minutter) før du logger inn. → Almost there - check your email for a verification link (it works for 30 minutes) before signing in.
- Nullstill → Reset
- Nullstill spilleren → Reset player
- Nullstille denne spilleren? → Reset this player?
- Oppdateres automatisk når gjestene blir ferdige. → Updates automatically as guests finish.
- Oppdatert  → Updated
- Opprett en konto → Create an account
- Opprett spill → Create game
- Passordet ditt er endret - logg inn med det under. → Your password's been changed - sign in with it below.
- Poengsummen og svarene til {0} slettes, og vedkommende havner tilbake på ventelisten, slik at de kan spille igjen. → {0}'s score and answers are deleted and they go back on the waiting list, so they can play again.
- Quizer → Quizzes
- Registrer alle her før de begynner å velge navnet sitt for å spille. → Register everyone here before they start picking their name to play.
- Riktig by: → Correct city:
- Rutespørsmål → Tile questions
- Skjul tidligere vinnere → Hide earlier winners
- Snu ruter sammen — de fleste hører til temaet, noen få gjør det ikke. → Flip tiles as a group — most belong to the theme, a few don’t.
- Spill nå → Play now
- Spiller 1 → Player 1
- Spiller 2 → Player 2
- Start på 501, trekk fra tallet til hvert valg, og land mellom → Start at 501, subtract each pick’s number, and land between
- Ta den daglige quizen, lag din egen fra en felles spørsmålsbank, eller send telefonen rundt for et selskapsspill - på én skjerm eller hver på sin egen. → Take the daily quiz, build your own from a shared question bank, or pass the phone around for a party game - on one screen or each on your own.
- Tema · «Toppscorere i Premier League, 2023/24» → Theme · “Premier League top scorers, 2023/24”
- Tension, Imposter, Bullseye og mer - send enheten rundt, eller spill sammen på nett med en romkode. → Tension, Imposter, Bullseye and more - pass the device around, or play together online with a room code.
- Tension-sone → Tension zone
- Tidligere vinnere → Previous winners
- Tilbake til quizen → Back to quiz
- Valgfritt - la et felt stå tomt for å bruke teksten over. Spillerne ser versjonen som passer språket de har valgt. → Optional - leave a field blank to use the text above. Players see the version that matches the language they picked.
- Velg navnet ditt for å starte. Når du er ferdig, vises ikke navnet ditt igjen. → Pick your name to start. Once you finish, your name won't show up again.
- Velkommen → Welcome
- Venter på å spille → Waiting to play
- Vis tidligere vinnere → Show earlier winners
- Vis → Show
- administrer spillere → manage players
- avslører drakten og gir poeng; → reveals the shirt and scores;
- bom med → off by
- bustet på → busted on
- din kasting… → your throw…
- emne → subject
- er ute! → is eliminated!
- felle · −5 → trap · −5
- fikk → scored
- fjernes etter 7 dager - ukepoengene dine beholdes → removed after 7 days - your weekly score is kept
- for langt → overshoot
- for å legge til noen. → to add someone.
- for å sjekke ut → to check out
- for å vinne. Går du utenfor vinduet eller bryter dartreglene, → to win. Bust the window or break darts scoring and the throw
- fortsatt ubesvart - ubesvarte spørsmål teller som feil. → still blank - blank answers count as wrong.
- fortsett der du slapp. → pick up where you left off.
- imposter-treff → imposter hit
- kastet → threw
- km unna → km away
- koster et liv. Høyest totalsum på 2–4 brett vinner. → costs a life. Highest total across 2–4 boards wins.
- koster et liv. Høyest totalsum på 2–4 grids vinner. → costs a life. Highest total across 2–4 grids wins.
- lengst unna → farthest off
- liv → lives
- liv → lives
- liv → lives
- mål · Premier League 2024/25 → goals · Premier League 2024/25
- nærmest → closest
- plass 10 · +10 → rank 10 · +10
- poeng → points
- poeng → points
- poeng → points
- riktige ruter → tiles correct
- risikabelt · høy belønning → risky · high reward
- runde → round
- ruter, → tiles,
- sin tur → 's turn
- sin tur - velg en rute → 's turn - pick a tile
- sin tur - velg et navn → 's turn - pick a name
- sin tur… → 's turn…
- slått ut — → is knocked out —
- snur ruten og gir poeng; → flips the tile and scores;
- som du tør — jo nærmere du går, jo flere poeng. Går du for langt inn i → as you dare — the closer you push, the more points. Overshoot into
- spillere gir → players means
- spillere, der enheten sendes rundt mellom turene. → players, passing the device between turns.
- spørsmål i pubquiz-stil - → questions, pub-quiz style -
- spørsmål · → questions ·
- spørsmål → questions
- spørsmål → question
- tar bare noen minutter. → takes just a few minutes.
- teller ikke kastet → doesn’t count
- tidligere quizer → previous quizzes
- trygg → safe
- trygt · lav belønning → safe · low reward
- unna) → away)
- ute → eliminated
- {0} nærmest → {0} closest
- {0} poeng → {0} pts
- {0} · Du: {1} → {0} · You: {1}
- «Nevn en av de 10 mest søkte ingrediensene i oppskrifter» → “Name one of the 10 most-searched recipe ingredients”
- Åpne topplisten → Open leaderboard
- — funnet av → — found by
- → fikk → → scored
- ✅ Trygg! → ✅ Safe!
- ✓ passer → ✓ fits
- ❌ Ute → ❌ Eliminated
- 🎉 Toppliste 🎉 → 🎉 Leaderboard 🎉
- Merk som ikke gjennomgått → Mark as not reviewed
- Marker som gjennomgått → Mark as reviewed
- Spillerne ser resultatet som endelig. → Players see the result as final.
- Spillerne ser resultatet som «foreløpig» til du markerer det som gjennomgått. → Players see the result as "preliminary" until you mark it as reviewed.
- En ny luke hver dag 1.-24. desember - tenk som spillmesteren og samle poeng. → A new door every day 1-24 December - think like the game master and collect points.
- Åpne → → Open →
- 🎄 Julekalender → 🎄 Advent calendar
- Testmodus → Test mode
- Late som om det er en annen dato, så du kan prøve julekalenderen før 1. desember. Gjelder alle som åpner siden, og slår seg av av seg selv etter 3 timer. Du må være logget inn som en vanlig spiller (ikke admin) for å spille lukene. → Pretend it is a different date so you can try the advent calendar before 1 December. It applies to everyone who opens the page and switches itself off after 3 hours. You need to be signed in as a regular player (not admin) to play the doors.
- Sett dato → Set date
- Slå av → Turn off
- Nullstill testdata → Reset test data
- Testmodus er på: kalenderen tror det er {0}. Slås av automatisk {1}. → Test mode is on: the calendar thinks it is {0}. Switches off automatically at {1}.
- Testmodus er av - kalenderen følger den ekte datoen. → Test mode is off - the calendar follows the real date.
- Nullstille testdata? → Reset the test data?
- Alle svar fra spillere, dine rettelser og «gjennomgått»-markeringene slettes. Lukene du har fylt ut blir stående. Dette kan bare gjøres før julekalenderen har startet. → All players' answers, your corrections and the "reviewed" marks are deleted. The doors you've filled in stay. This can only be done before the advent calendar has started.
- Kunne ikke endre testmodus. → Couldn't change test mode.
- Kunne ikke nullstille testdata. → Couldn't reset the test data.
- Hvert ulike svar vises én gang, uansett hvor mange som skrev det. Én avgjørelse gjelder alle - og kan huskes til neste gang. → Each different answer is shown once, however many players wrote it. One decision applies to all of them - and can be remembered for next time.
- Svar til gjennomgang → Answers to review
- samme svar rettes automatisk neste gang spørsmålet brukes → the same answer is graded automatically next time the question is used
- Vis også svar som allerede er avgjort → Also show answers that have already been decided
- Godta alle som ser ut som skrivefeil ({0}) → Accept everything that looks like a typo ({0})
- {0} svar venter → {0} answers waiting
- husket: riktig → remembered: correct
- husket: feil → remembered: wrong
- regnet som riktig → counted as correct
- regnet som feil → counted as wrong
- Godta også for alle som skrev det samme - og husk det → Also accept it for everyone who wrote the same - and remember it
- Godta alle skrivefeil? → Accept all typos?
- {0} svar som ser ut som skrivefeil av det riktige svaret regnes som riktige, og huskes til neste gang. Se gjennom listen først hvis du er usikker - noen svar kan se like ut, men være noe annet. → {0} answers that look like typos of the correct answer will count as correct, and be remembered for next time. Look through the list first if you're unsure - some answers can look alike but be something else.
- Godta alle → Accept all
- {0} svar rettet. → {0} answers graded.
- {0} svar godtatt. → {0} answers accepted.
- 3 av 15 → 3 of 15
