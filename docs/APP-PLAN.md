# App-Plan: RP Kind Words

Stand: 2026-12-07 (Abgleich mit Code 1.3.0, Build 27; ursprünglich 2026-10-27) · Rechtliches nur Orientierung, keine Rechtsberatung.
Ergänzende Dokumente: `PRODUCT.md` (Funktionen), `../BRAIN.md` (Entscheidungen), `../TODO.md` (Aufgaben).

## 1. Vision & Ziele
- **App-Name:** RP Kind Words (`app.rpkindwords`)
- **Kurzbeschreibung:** Nette Worte für deinen Partner oder deine Partnerin – als Vorschlag, Erinnerung und zum Teilen.
- **Langbeschreibung:** Die App schlägt kurze, liebevolle Sätze vor, die man persönlich sagt oder per Messenger schickt. Man speichert Favoriten, schreibt eigene Sätze und lässt sich zufällig oder zu festen Zeiten erinnern. Sätze, Favoriten und Einstellungen bleiben lokal auf dem Gerät: kein Konto, kein eigenes Tracking; die App ist kostenlos und zeigt ein AdMob-Banner (seit Build 17). Deutsch und Englisch.
- **Ziele:** Veröffentlichung im Google Play Store (Alpha läuft), datensparsam, akkuschonend, auch ohne Netz nutzbar (Netz nur für Werbung, Satz-Abruf und optionale Übersetzung).

## 2. Zielgruppe & Personas
- Altersgruppe: ab 13 Jahren (Koordinator-Vorgabe 2026-10-25).
- Persona A: Paar in Beziehung, das sich im Alltag öfter Wertschätzung zeigen will.
- Persona B: Jemand, dem passende Worte schwerfallen und der Inspiration braucht.

## 3. Funktionale Anforderungen (MoSCoW)
| Prio | Anforderung | Status |
|---|---|---|
| Must | Vorschlag/Zufall, Kategorien, „Neuer Vorschlag“ | ✅ |
| Must | Teilen (Share-Dialog), Kopieren | ✅ |
| Must | Favoriten, eigene Sätze (CRUD) | ✅ |
| Must | Erinnerungen (zufällig / feste Zeiten, Wochentage) | ✅ |
| Must | Sprache wählbar (de/en/System) | ✅ |
| Must | Splash-Screen mit Logo | ✅ (seit 1.0.x im Release) |
| Must | Version + Build in den Einstellungen | ✅ |
| Must | Datenschutzerklärung in den Einstellungen verlinkt | ✅ |
| Must | Update-Hinweis (nicht blockierend) | ✅ (nur über Play wirksam) |
| Must | Export/Import (JSON) von eigenen Sätzen, Favoriten, Einstellungen | ✅ (BackupCodecTest) |
| Should | Spenden-Button (aktuell funktionsfähig, Stripe-Link) | ✅ |
| Should | Kiko-Mini-Modus (8 Stufen, XP, Serie mit Gnadentag) | ✅ 1.2.0/1.3.0 |
| Should | Startbildschirm-Widget (3 Größen, Neu/Teilen/Favorit, Kiko) | ✅ 1.1.0 ff. |
| Should | Vorlesen (Aufnahmen + Gerätestimme), optionale Übersetzung (ML Kit) | ✅ 1.0.12 ff. |
| Should | Werbung: AdMob-Banner Home/Favoriten, UMP-Einwilligung | ✅ 1.1.0 ff. |
| Should | Satz-Updates ohne App-Update (Supabase, nur lesen) | ✅ ab Build 23 |
| Could | Weitere Sprachen, weitere Inhaltspakete | offen |

## 4. Nicht-funktionale Anforderungen
- **Sicherheit:** `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `INTERNET` (ausdrücklich im Manifest; genutzt für AdMob, Satz-Abruf von Supabase und ML-Kit-Modelle) sowie vom SDK/Glance mitgebracht `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `FOREGROUND_SERVICE` und die AdMob-Berechtigungen (`AD_ID`, `ACCESS_ADSERVICES_*`; gemergtes Manifest im Release prüfen). ML-Kit-SDK startet erst nach Einwilligung (`MlKitInitProvider` entfernt), AdMob-SDK erst nach UMP-`canRequestAds()` (`MobileAdsInitProvider` entfernt); Update-Prüfung über Play-Core; Receiver nicht exportiert; keine Secrets im Repo; Eingabevalidierung beim Import (Größenlimit, Format-Prüfung).
- **Performance/Energie (messbare Kriterien):**
  - Kein eigener Hintergrunddienst; Netzwerk nur für die Update-Prüfung (höchstens alle 24 h), den Satz-Abruf bei Supabase (höchstens alle 24 h, nur GET, 8 s Timeout), das AdMob-Banner (nach Einwilligung) und das ausdrücklich ausgelöste Laden der Sprachmodelle (standardmäßig nur WLAN); ohne Einwilligung kein ML-Kit-Start.
  - Sprachausgabe wird bei `onStop` gestoppt und bei `onCleared` freigegeben; Übersetzer werden geschlossen (`TranslationService.close`).
  - Prüfmethode Energie: `adb shell dumpsys batterystats --reset`, 10 Minuten typische Nutzung inkl. Vorlesen, danach `dumpsys batterystats app.rpkindwords`; Sollwert: kein Wakelock, keine Jobs/Syncs im Leerlauf, App-Anteil < 1 % im Hintergrund. Vor jedem Release wiederholen (Ergebnis in `BRAIN.md`).
  - Erinnerungen über inexakte Alarme (`setAndAllowWhileIdle`), kein Polling, kein eigener WorkManager-Einsatz (Jetpack Glance für das Widget bringt WorkManager als Bibliothek mit; Widget-Update alle 6 h inexakt).
  - Kaltstart < 1,5 s auf Mittelklasse-Gerät (Prüfung mit `adb shell am start -W`).
  - Dark Mode unterstützt.
- **Offline:** Die gesamte App ist offline-first (Room + gebündelte JSON-Inhalte). Netzabhängig sind nur Update-Prüfung und Satz-Abruf (stilles Überspringen), das Werbebanner (ohne Netz kein Banner) und das einmalige Laden der Sprachmodelle; nach dem Laden übersetzt die App offline (im Flugmodus getestet). Fehlt das Modell, erscheint ein Hinweis statt eines Absturzes.
- **Datenschutz/DSGVO:** Sätze, Favoriten und Einstellungen verlassen das Gerät nie. Ab Build 17: Werbebanner (Google AdMob, nur Home und Favoriten) mit Einwilligung über Google UMP (EWR/UK/CH), Widerruf in den Einstellungen; Google verarbeitet Werbe-ID, IP/ungefähren Standort, Geräteinfos, Anzeigeninteraktionen, Diagnose (Drittland USA; Datenschutz 5b, Rechtsgrundlage Art. 6 Abs. 1 lit. a DSGVO und § 25 TDDDG). Zweite Ausnahme: optionale Übersetzung, bei der Google ML Kit nach Einwilligung technische Diagnosedaten an Google senden kann (Datenschutz 12d, Data Safety). Dritte Ausnahme: der tägliche Satz-Abruf bei Supabase (EU-Region, nur lesen, keine Nutzerdaten, Datenschutz 5c). Lernen auf dem Gerät, Kiko und Widget bleiben lokal. `allowBackup=false` (Cloud-Backup und Geräteübertragung in `data_extraction_rules.xml` ausgeschlossen); Export liegt in der Hand des Nutzers (Dateiauswahl über Storage Access Framework).

## 5. Architektur & Tech-Stack
Kotlin, Jetpack Compose, Material 3, Room (Schema v3), DataStore, AlarmManager, Jetpack Glance (Widget), Google AdMob + UMP, ML Kit Translate, Supabase-REST per `HttpURLConnection`. Manuelle DI in `KindWordsApp`, eine `MainViewModel`, State-Routing mit 4 Tabs.
- **Splash:** `androidx.core:core-splashscreen` mit Logo-Icon (keine Animation, akkuschonend).
- **Update-Prüfung:** Google Play In-App-Updates (`com.google.android.play:app-update`), flexibler Ablauf, nur Hinweisbanner auf der Startseite; Prüfung beim Start (max. 1×/24 h, Zeitstempel in DataStore). Play Services übernimmt die Netzwerkkommunikation. Dadurch ändern sich Datenschutztext und Data-Safety-Antworten nicht inhaltlich (keine Daten der App), sie werden aber ergänzt (siehe 9).
- **Export/Import:** JSON-Datei (`kindwords-backup.json`) über `ActivityResultContracts.CreateDocument/OpenDocument`; Format siehe 7.

## 6. KI-Agenten & Lernschleife
Gilt nur für den Entwicklungsprozess, die App enthält keine KI.
- Agenten in `.claude/agents/`, Gedächtnis in `.claude/agent-memory/` (+ `SHARED.md`), Protokoll in `CLAUDE.md`.
- Abweichung vom Standard: kein `/knowledge/`-Ordner; `.claude/agent-memory/` erfüllt die Rolle. Konsolidierung und PR-Freigabe: siehe „Offene Punkte“.

## 7. Daten & Schnittstellen
- Room-Tabelle `messages` (siehe `PRODUCT.md`), Einstellungen in DataStore.
- **Backup-Format (v1):**
  ```json
  { "format": "kindwords-backup", "version": 1,
    "customMessages": [ { "language": "de", "category": "custom", "text": "…" } ],
    "favorites": [ "de-love-001" ],
    "settings": { "contentLang": "de",
                   "reminder": { "enabled": true, "mode": "FIXED", "perDay": 1,
                     "windowStartMin": 540, "windowEndMin": 1200,
                     "fixedTimesMin": [1080], "days": [1,2,3,4,5,6,7] } },
    "kiko": { "xp": 120 } }
  ```
  Das Feld `kiko.xp` ist optional (Import hebt Kiko nur an, Werte außerhalb 0..450 werden verworfen); die Serie steht nicht in der Sicherung. Import: Größenlimit, Texte trimmen und auf max. 500 Zeichen begrenzen, unbekannte Felder ignorieren, Werte auf gültige Bereiche begrenzen, Favoriten-IDs nur übernehmen, wenn sie existieren. Nichts wird gelöscht; Duplikate eigener Sätze werden übersprungen.
- Eine Server-Schnittstelle, nur lesend: Supabase-REST (`content_version`, `messages`, RLS: `anon` nur `select`), siehe `PLAN-SUPABASE.md`. Externe Links: Datenschutz (GitHub Pages), Spendenlink, Werbung über das AdMob-SDK.

## 8. Qualitätssicherung & Security-Review
- Unit-Tests (JUnit), Lint (`HardcodedText`, `MissingTranslation`), Emulator-Tests laut `BRAIN.md`.
- **Doppelte KI-Prüfung vor jedem Release (Pflicht, noch nicht durchgeführt):** Code- und UI-Flow-Review durch Claude **und** ein Modell eines anderen Anbieters (z. B. GPT oder Gemini); Befunde abgleichen, Ergebnis hier protokollieren.
  | Release | Claude | 2. Modell | Freigabe |
  |---|---|---|---|
  | 1.0.0 (Build 5) | offen | offen | offen |
- Abhängigkeits-Prüfung vor jedem Release: (1) `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` sichten, (2) direkte Abhängigkeiten in `gradle/libs.versions.toml` gegen die aktuellen Versionen auf Google Maven/Maven Central prüfen (z. B. `curl https://dl.google.com/dl/android/maven2/<gruppe>/<artefakt>/maven-metadata.xml`), (3) Hinweise des Play-Console-Prüfberichts und des Google Play SDK Index (gefährdete SDK-Versionen) beachten, (4) Ergebnis hier eintragen. Stand 2026-11-08: ML Kit Translate 17.0.3 ist die neueste Version auf Google Maven; AGP 9.4.1, Kotlin 2.4.21, Compose BOM 2025.12.01 (an compileSdk 36 gebunden). Ein automatisches Werkzeug (OWASP Dependency-Check) ist bewusst noch nicht eingerichtet (Download- und Pflegeaufwand für ein Ein-Personen-Projekt).
- **Crash-Reporting (Should):** bewusst nicht eingebaut – würde `INTERNET`, Einwilligungsdialog und Datenschutz-Änderungen erfordern. Stattdessen Play Console Android Vitals (anonym, ohne App-SDK). Entscheidung 2026-10-27, Revision möglich.

## 9. Rechtliches & Altersfreigabe
- Angestrebt: **13+**. Begründung: keine Gewalt, keine Glücksspiel-Elemente, keine Nutzerinteraktion/Chat (ab Build 17 mit AdMob-Banner, kein Kinderprogramm, keine Altersangaben an AdMob), kein Standort, nur freiwillige Spende über externen Browser-Link.
- DSGVO Art. 8 (DE: unter 16): _Stand bis Build 11:_ Die App verarbeitete keine personenbezogenen Daten und holte keine Einwilligung ein. **Überholt seit Build 12/17:** ML-Kit-Übersetzung und AdMob holen eine Einwilligung ein (siehe übernächster Punkt und Risiko 13-15-Jährige). Bei jeder künftigen Datenverarbeitung (Crash-Reporting, Konten) neu bewerten.
- Google Play: IARC-Antworten und Zielgruppe in `store/play-console-answers.md`; Ab Build 17 gilt: Werbung = Ja, Werbe-ID = Ja (Zweck Werbung), Data Safety mit Google-Weitergabe (Nachtrag 2026-11-23 in `play-console-answers.md`). 13-15-Jährige gehören zur Zielgruppe; DSGVO-Einwilligung in DE erst ab 16 allein wirksam (Risiko, offen: Zielgruppe auf 16+ anheben?).
- Datenschutz, Über uns, Impressum: `docs/` (de/en), öffentlich unter https://ilitrius.github.io/kind-words-app/ – Anbieterdaten aus RPCT übernommen, **Nutzer soll bestätigen**.
- Einwilligung: für ML Kit eigener Dialog; für Werbung Google UMP (EWR/UK/CH) plus AdMob-Datenschutz-Nachricht (in AdMob anlegen und veröffentlichen). Widerruf: Einstellungen > "Datenschutzoptionen für Werbung".
- Datenschutz-Textbausteine bei Änderungen: Update-Prüfung (Google Play Services, nur Versionsabgleich durch Google, keine Daten der App) und Export/Import (lokal, Datei liegt beim Nutzer).

## 10. Risiken & Annahmen
- Annahme: Verteilung nur über Google Play (In-App-Updates funktionieren nur dort).
- Risiko: Neuinstallation/Gerätewechsel verliert Daten → Export/Import mildert das.
- Risiko: Package-Name nach Veröffentlichung nicht änderbar.
- Risiko: Keystore und Passwörter noch nicht extern gesichert.
- Risiko: Zahlungs-/Spendenhinweis der Play Console noch offen.

## 11. Roadmap & Meilensteine
1. ✅ MVP, Signing, Alpha-Release 4
2. ✅ Pflichtanforderungen aus Abgleich 2026-10-27 (Splash, Datenschutzlink, Update-Hinweis, Export/Import) umgesetzt, seit Build 7 in Releases
3. ✅ Geschlossener Test: ≥12 Tester, 14 Tage (laut Nutzer erledigt, BRAIN 2026-11-23); Play-Upload von 1.3.0 (Build 27) steht aus
4. Doppelte KI-Prüfung dokumentieren, Produktionszugriff beantragen
5. Weitere Inhalte/Sprachen

## 12. Offene Punkte
- Zweites KI-Modell für die Doppelprüfung festlegen (Anbieter, Zugang).
- Konsolidierungs- und PR-Freigabeprozess für Agenten-Wissen (Pflichtanforderung 14) – Aufwand/Nutzen für ein Ein-Personen-Projekt klären.
- Optional: automatisches Abhängigkeits-Scan-Werkzeug (OWASP Dependency-Check oder Renovate) einführen.
- Anbieterdaten und Zahlungskonto-Hinweis bestätigen.
- Weitere Platzierung des Spenden-Buttons (Rückfrage aus `TODO.md`).
- Crash-Reporting später einführen? (Opt-in mit Consent-Dialog nötig.)
- Widerspruch in `PRODUCT.md` („Dynamic Color“) bereinigt: App nutzt festes Marken-Theme.

## 13. Änderungsprotokoll
- 2026-10-27 · Plan angelegt aus Abgleich mit den Pflichtanforderungen; Umsetzung Splash, Datenschutzlink, Update-Hinweis, Export/Import beschlossen.
- 2026-10-27 · Umsetzung der vier Punkte im Code (versionCode 6); Datenschutz de/en (Abschnitt 5a, Sicherung) und `store/play-console-answers.md` ergänzt. Status 🟡 = ungebaut/ungetestet.
- 2026-11-01 · Release 1.0.7 (Build 7): Content v5 (Emoji + Textsymbole, 290 Sätze je Sprache, neue Kategorien), überarbeitete Store-Texte, Fixes aus dem QA-Lauf (Navigationsleiste bei großer Schrift, Banner-Aktualisierung). Pflichtanforderung 13: Version/Build wird in den Einstellungen aus der Build-Konfiguration angezeigt. Build, Lint, Unit-Tests und Emulator-Lauf (Claude); zweite unabhängige KI-Prüfung (Pflichtanforderung 9) steht noch aus.
- 2026-11-01 · Release 1.0.8 (Build 8): Spendenbitte als Pop-up bei jedem 4. App-Start (lokaler Zähler); Store-Beschreibung überarbeitet. Build, Lint, Unit-Tests, Emulator (Start 1-5) durch Claude; zweite KI-Prüfung (Pflichtanforderung 9) weiter offen.
- 2026-11-01 · Content v6 (mehr Emoji-Sätze) vorgemerkt für Release 1.0.9.
- 2026-11-01 · Release 1.0.9 (Build 9): Content v6 (330 Sätze je Sprache, mehr Emoji-Sätze), Store-Beschreibung auf "rund 330" angepasst. Build, Lint, Tests durch Claude.
- 2026-11-06 · Tester-Feedback (Onboarding, Bewerten-Button, ASO, Screenshots) in TODO.md übernommen; Übersetzung unter docs/TESTER-FEEDBACK-2026-11.md.
- 2026-11-06 · Release 1.0.10 (Build 10): Onboarding, App bewerten, Feedback senden, erweiterte Beschreibung (Tester-Feedback). Pflichtanforderung 9: zweite KI-Prüfung weiter offen.
- 2026-11-08 · Release 1.0.11 (Build 11): Content v7 (570 Sätze je Sprache), Lernen auf dem Gerät (Gewichte aus Teilen/Kopieren/Favorit/Überspringen), "Satz vorschlagen" per Mail, texter-Agent (Opus). Datenschutz 12b/12c. Build, Lint, Tests, Emulator durch Claude; zweite KI-Prüfung offen.
- 2026-11-08 · Release 1.0.12 (Build 12): Vorlesen (lokale TTS) und optionale Übersetzung mit Google ML Kit (Einwilligung, INTERNET nur dafür). Datenschutz 12d, Store-Text und Data-Safety-Entwurf angepasst. R8-Keep-Regeln für ML Kit. Tests: Build, Lint, Unit-Tests, Emulator (Debug + Release, Flugmodus).
- 2026-11-15 · Release 1.0.15 (Build 15): randlose Anzeige ohne veraltete Fenster-APIs, Hilfe bei fehlenden Sprachdaten, Content v9 (alle Sätze als fließende ganze Sätze, Anrede "Schatz", 810 je Sprache). Tests: Unit-Tests, Lint, Release-Build, Emulator-Update 1.0.13 -> 1.0.15.
- 2026-11-23 · Werbung (Plan `docs/PLAN-WERBUNG.md`, Schritt 2 Texte/Recht): Datenschutz de/en (Abschnitt 5b, Stand 23.11.2026), Über-uns/About, Store-Beschreibungen und Play-Console-Antworten (Werbung ja, Werbe-ID ja, Data Safety mit Google) auf AdMob-Banner umgestellt. Code (Build 17) separat; vor Upload Console-Schritte aus `store/play-console-answers.md` erledigen.
- 2026-11-23 · Build 17 / Release 1.1.0: AdMob-Banner + UMP, Widget (Glance), Content v10. Danach 1.1.1 (Build 19: Kiko-Maskottchen, Widget in drei Größen, Leisten-Slider), Build 20-23: Content v11 mit 1250 Sätzen, 20er-Wiederholungssperre, Supabase als Update-Kanal (Build 23), Datenschutz 5c.
- 2026-11-29 · 1.2.0/1.2.1 (Build 24/25): Kiko-Mini-Modus (Room v2), Kiko im Widget, Onboarding mit 4 Schritten. 1.2.0 wurde nie in Play hochgeladen.
- 2026-12-01 · 1.3.0 (Build 26, dann 27): Serien-Bonus mit Gnadentag (Room v3), Flamme in Karte und Widget. Doku-Abgleich 2026-12-07 siehe `2026-12-07_DRIFT_REPORT.md`.
