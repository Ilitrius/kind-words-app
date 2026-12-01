# BRAIN – Gemeinsames Projektwissen

Das „Gehirn“ des Projekts: Entscheidungen, Fakten, Fallstricke. Wird von Menschen und allen Agenten gepflegt (Format: `Datum · Thema · Regel · Warum`). Agentenspezifisches Wissen: `.claude/agent-memory/<agent>/`, agentenübergreifendes: `.claude/agent-memory/SHARED.md`. Aufgaben: `TODO.md`.

## Entscheidungen
- 2026-10-25 · Plattform · Kotlin + Jetpack Compose, Material 3, compileSdk/targetSdk 36, minSdk 26 · Nutzervorgabe SDK 36.
- 2026-10-25 · Sprachen · Englisch (Standard) + Deutsch; Texte ausschließlich in `strings.xml`; Lint erzwingt es · Nutzervorgabe.
- 2026-10-25 · Package · `app.rpkindwords` (Nutzerentscheidung; namespace + applicationId; nach Play-Veröffentlichung unveränderbar) · Nutzervorgabe.
- 2026-10-25 · Hosting · Rechtstexte/Infoseiten in `docs/` via GitHub Pages · Nutzervorgabe: im Repo erreichbar.

## Technik-Fakten
- Gradle 9.8.2, AGP 9.4.1 (eingebautes Kotlin), Kotlin 2.4.21, Compose BOM 2025.12.01 (Compose 1.10; neuere BOMs/lifecycle 2.11/core-ktx 1.19 verlangen compileSdk 37), JDK 17, SDK in `D:\Android\Sdk` (Plattformen 35+36).
- `generateLocaleConfig` braucht `app/src/main/res/resources.properties` (`unqualifiedResLocale=en`).

- Vorlage für Datenschutz/Impressum: Seite der RPCT-App (`D:/AI_KI/rpct-app/docs/privacy-policy.html`, Repo Ilitrius/rpct-privacy); Verantwortlicher: René Puf, Neuburg an der Donau.

- Bibliotheken (compileSdk 36 getestet): Room 2.8.5 + KSP 2.3.12 (`ksp`-Plugin neben AGP-9-Built-in-Kotlin funktioniert ohne Zusatzflags; KSP-Versionierung ist seit 2.3 unabhängig von Kotlin), DataStore 1.2.1, lifecycle-viewmodel-compose 2.10.0, material-icons-core (BOM), Unit-Tests: JUnit 4.13.2 + `org.json:json` (android.jar-org.json ist in Unit-Tests gestubbt).
- Architektur: `KindWordsApp` (manuelle DI: Room, DataStore, `MessageRepository`), eine `MainViewModel`, State-Routing mit 4 Tabs (`ui/MainScreen.kt`), keine Navigation-Lib. Room-Schema-Export: `app/schemas/`.
- Inhalte: `messages` (Room) wird aus `assets/messages/messages_<lang>.json` per `ContentSync.plan` (rein, getestet) abgeglichen; installierte Version je Sprache in DataStore (`content_version_<lang>`); nur wenn Datei-Version > installiert. BUNDLED: einfügen/aktualisieren (favorite/hidden bleiben), nicht mehr vorhandene löschen außer Favoriten; USER nie angefasst. Fehlende/defekte Dateien werden übersprungen. Eigene Sätze: id `user-<uuid>`, Kategorie `custom`. Neue Inhalte also immer `version` erhöhen!
- Erinnerungen: AlarmManager `setAndAllowWhileIdle` (inexakt) – siehe Abschnitt "Erinnerungen" unten (WorkManager wurde ersetzt).
- Inhaltssprache: DataStore-Override (de/en) oder Systemsprache (de/en, sonst en). Dies ist unabhängig von der UI-Sprache (per-App-Sprache über Android-Systemeinstellung).
- Manifest (gemergt): nur `POST_NOTIFICATIONS` und `RECEIVE_BOOT_COMPLETED`; keine INTERNET-Berechtigung.
- Spenden-Button (Einstellungen): `donate_url` in `res/values/donate.xml` (`translatable=false`, gleicher Stripe-Link wie RPCT-App); öffnet per `ACTION_VIEW` den Browser; ist die URL leer/nicht `https://`, wird die Karte ausgeblendet. Freiwillig, schaltet nichts frei; die App übermittelt selbst keine Daten, keine zusätzliche Berechtigung.
- Zielgruppe: ab 13 Jahren; keine Konten, kein Tracking (Vorgabe Koordinator 2026-10-25).

## Pflichtanforderungen-Abgleich (2026-10-27)
- Plan: `docs/APP-PLAN.md`. Neu im Code (versionCode 6, **noch nicht gebaut/getestet**, in der Cloud ohne Android-SDK geschrieben): Splash (`core-splashscreen`, Theme `Theme.KindWords.Starting`), Datenschutzlink in Einstellungen (`privacy_url` je Sprache), Update-Hinweis (`update/UpdateController`, Play `app-update` 2.1.0, flexibel, max. 1×/24 h via DataStore `last_update_check`), Export/Import JSON (`data/Backup.kt`, Format v1, nur ergänzend, Test `BackupCodecTest`).
- Stand 2026-10-27: Branch `feature/pflichtanforderungen-build6` (gepusht, nicht in `main`; `docs/` ist GitHub Pages, deshalb erst nach erfolgreichem Build mergen). Nur `BackupCodec` + `BackupCodecTest` wurden auf der JVM kompiliert und ausgeführt (4/4 grün, Scratch-Projekt mit Kotlin-JVM-Plugin). Voller Android-Build in der Cloud unmöglich: `dl.google.com` (SDK-Plattform 36, Build-Tools) ist per Netzwerkrichtlinie gesperrt; Maven Central, maven.google.com, Gradle sind erreichbar. Entsperren: Cloud-Umgebung > Edit > Network access / Allowed domains. Sonst lokal bauen und Fehler melden.
- Nutzer-Wunsch-Ablauf: erst Plan (`docs/APP-PLAN.md`), dann Umsetzung, dann bauen/testen. Offen: Build, Lint, Emulator, zweite KI-Prüfung, PR.
- Zu prüfen beim ersten Build: Manifest-Merge (fügt `app-update` Berechtigungen hinzu?), Lint, Splash-Optik, Backup-Roundtrip im Emulator. Crash-Reporting bewusst nicht (siehe Plan 8).

## Kiko-Mini-Modus (2026-11-29, Zeitbox 3 Wochen, Entscheidung nach Retention Tag 7/30)
- Room v2: Tabelle `kiko_state` (eine Zeile id=1), `AppDatabase.MIGRATION_1_2`; Regeln rein in `data/Kiko.kt` (`KikoRules`, getestet in `KikoRulesTest`), Zugriff `KikoRepository`, UI `ui/KikoCard.kt` (Vektor-Platzhalter, Atmen respektiert Animator-Skala).
- XP: Teilen/Kopieren 5 (max 3/Tag), Favorit 3 (max 3/Tag), Öffnen über Erinnerung 4 (1/Tag; "abhaken" gibt es nicht), Offline 1 XP je 6 h seit letztem Start (max 4). 8 Stufen bis 450 XP. Kein WorkManager, kein Hintergrunddienst, keine neue Berechtigung, kein Tracking.
- Export/Import: Backup-Format bleibt v1, optionales Feld `kiko.xp` (Import hebt Kiko nur an, nie zurück; Wert außerhalb 0..450 verworfen). Datenschutz entsprechend angepasst.
- Offen: `app/schemas/.../2.json` entsteht erst beim ersten lokalen Build (kein SDK in der Cloud) und muss mit eingecheckt werden; Migrationstest (androidTest) fehlt; Bildrechte Kiko (TODO 7) vor Austausch des Platzhalters klären. Backup: `data_extraction_rules.xml` schließt Cloud-Backup jetzt in allen Domains aus (passt zu Datenschutz "Auto-Backup deaktiviert"); `device-transfer` ebenfalls. Sicherung nur über JSON-Export.

## Fallstricke
- `Icons.Filled.*` braucht `material-icons-core` explizit als Dependency (kommt nicht transitiv durch material3); `ContentCopy` etc. sind nur in `-extended` (bewusst nicht genutzt, zu groß).
- Dynamic Color nur ab API 31 (`Build.VERSION_CODES.S`), minSdk ist 26 – sonst Lint-Fehler.
- Große Bash-Heredocs scheitern unter Windows → Write-Tool; Gradle über `.\gradlew.bat` in PowerShell.

## Offene Fragen
- Zweck/Funktionen der App (Briefing folgt vom Nutzer → `docs/PRODUCT.md`).
- Anbieterdaten: aus RPCT übernommen (René Puf) – bestätigen, ob für diese App identisch.

## Release / Signing
- Upload-Keystore `D:\AI_KI\kind-words-keys\kindwords-upload.jks` (PKCS12, Alias `kindwords-upload`, RSA 4096, gültig ~27 Jahre) + `keystore.properties` (Kopie dort und im Projektroot, gitignored). Key-Passwort = Store-Passwort (PKCS12). SHA-256 des Upload-Zertifikats: 9B:C5:0C:86:B3:54:EE:0E:75:01:C5:2B:95:27:40:93:A2:EC:81:27:3F:AC:24:AD:4F:05:4D:75:03:48:A5:7E
- Gradle liest `keystore.properties`; ohne Datei wird unsigniert gebaut. Release: `.\gradlew.bat lintRelease bundleRelease` · Version 1.0.0 (aktuell versionCode 2; pro Upload erhöhen).
- Release-APK (R8, Room) startet im Emulator ohne Absturz; Erinnerung und Teilen im Release getestet (siehe unten).

## Erinnerungen (Stand 2026-10-25, im Emulator getestet)
- Technik: `AlarmManager.setAndAllowWhileIdle` (inexakt) → `ReminderReceiver` zeigt Benachrichtigung (Teilen-Aktion) und plant den nächsten Alarm; Boot/Update/Zeitwechsel planen neu. Kein WorkManager mehr, Berechtigungen nur `POST_NOTIFICATIONS` + `RECEIVE_BOOT_COMPLETED`.
- Warum nicht WorkManager: Job blieb im App-Standby-Bucket "Rare" (Job-Quota) über zwei Minuten nach Fälligkeit blockiert; selten geöffnete Apps hätten Erinnerungen nicht pünktlich bekommen.
- Getestet (Release-Build, Emulator API 35): Alarm gesetzt, nach Neustart neu geplant, Benachrichtigung erscheint, Teilen öffnet System-Dialog mit dem Satz. Im Emulator steht eine frisch gestartete App nach Reboot im Bucket NEVER/Rare (Alarm +364 Tage) → zum Testen `adb shell am set-standby-bucket app.rpkindwords active`.
- Wochentage-Chips: FlowRow statt horizontalem Scrollen (Sonntag war sonst nicht sichtbar).
- 2026-10-25 · Offen · Sprachumstellung stellt nur die Sätze um, nicht die UI-Texte; Nutzer will beides (siehe TODO.md, nächste Session).

## Sprache & Datenpflege (2026-10-26)
- Sprache: `MainActivity.attachBaseContext` lädt Ressourcen in der gewählten Sprache (DataStore `content_lang`, null = System); Wechsel in den Einstellungen speichert und ruft `recreate()` auf. Benachrichtigungen nutzen `LocaleContext.wrap(…, lang)`.
- Updates: Room ohne Destructive-Fallback; `USER`-Sätze und Favoriten bleiben (getestet). **Jede Schema-Änderung braucht eine Migration + exportiertes Schema, nie `fallbackToDestructiveMigration`.** Bundled-IDs stabil halten (Favoriten hängen an der ID). Neuinstallation/Gerätewechsel verliert Daten (allowBackup=false).

## Inhalte & Auswahl (2026-10-26)
- Sätze neu formuliert (kurz, alltagsnah, wenig "KI-Klang"): Ø 50/44 Zeichen (de/en), Content-Version 2, ids/Kategorien unverändert (Favoriten bleiben; Update-Pfad im Emulator getestet). Stilregeln: .claude/agent-memory/content/notes.md.
- Zufallsauswahl bevorzugt Favoriten: `FavoriteBias.SHARE = 0.4` (MessageRepository.random), Test FavoriteBiasTest.
- `ndk.debugSymbolLevel = SYMBOL_TABLE` gesetzt; AndroidX-.so sind schon gestrippt → Play-Warnung "keine Debug-Symbole" bleibt (nur Hinweis).
- Store-Grafiken v2 (Icon plastisch mit Glanz/Funkeln, Feature-Graphic mit Sprechblasen, Name "RP Kind Words"); Screenshots 1350x2400 (9:16). Quelle: store/tools/*.py, Veröffentlichung via docs/store-assets.
- App-Name "RP Kind Words" (Launcher, Store). versionCode aktuell 5 (noch nicht hochgeladen; Alpha-Release 4 ist bei Google in Prüfung).

## Stil-Anpassung & Ton (2026-10-26)
- Lokale Stilauswertung der eigenen Sätze (`data/StyleProfile.kt`): Achsen Intensität, Verspieltheit, Energie, Länge, Lockerheit; Profil = Durchschnitt (volle Wirkung ab 3 Sätzen). Ziehgewicht `1 + 4·confidence·sim²` (passende Sätze bis 5× wahrscheinlicher), nie 0. `StyleAdapter` gleicht nur das Satzende an ("!" bzw. kein Punkt, ab 2 eigenen Sätzen und ≥60 %); eigene Sätze bleiben unverändert. Wirkt in Home-Vorschlag und Benachrichtigung. Tests: StyleProfileTest. Datenschutztext ergänzt (nur lokal, nichts gespeichert).
- Ton-Regel (Nutzer): "Ich liebe dich" ist gut; keine Neckereien/Beleidigungen/negativen Wörter (Nervensäge, Schnarchnase, pain in the neck, Mist, leer/leise, schlechter Tag, wehtun …). Durchgesetzt durch `ContentToneTest`; Content-Version 3. Auch Entschuldigungen freundlich formulieren (Wertschätzung statt Schuld).

- 2026-10-27 · Update-Hinweis · `update/InAppUpdater.kt`: Play `app-update` 2.1.0 (Listener-API, kein ktx), flexibler Flow, Check nur in onResume (max. alle 6 h), Fehler still verworfen; Snackbar Aktualisieren/Neu starten. Datenschutz + play-console-answers ergänzt · ungebaut, Manifest auf INTERNET prüfen.
- 2026-10-27 · Sprache · Zeit/Wochentage in Einstellungen nutzen `LocalConfiguration.current.locales[0]` statt `Locale.getDefault()` (JVM-Default folgt dem In-App-Override nicht) · sonst gemischte Sprache.
- 2026-10-27 · Akku · Geprüft: nur inexakter AlarmManager, kein WorkManager/Wakelock/Polling/Endlosanimation, UI-Flows `collectAsStateWithLifecycle`, ViewModel-Flows WhileSubscribed bzw. nur DataStore.

## 2026-10-28 Merge
- `feature/pflichtanforderungen-build6` und Update-Hinweis-Branch zusammengeführt: Es gilt `update/UpdateController` (Banner in MainScreen); `InAppUpdater` entfernt. Play `app-update` zieht Fragment 1.0.0 mit → `androidx.fragment` 1.8.9 explizit (sonst Lint-Fehler InvalidFragmentVersionForActivityResult).
- Compose: Strings in Launcher-Callbacks vorab per `stringResource`/`LocalResources.current` holen (Lint LocalContextGetResourceValueCall).
- Gradle-Cache nach abgebrochenem Build kann korrupte .aar enthalten → `--stop`, `~/.gradle/caches/9.8.2/transforms` und defekte Dateien löschen.

## Stand 2026-10-28 (Abend)
- main = 1c6347e, gepusht. Bundle versionCode 7 (1.0.7) gebaut, noch nicht hochgeladen. QA-Lauf: keine Crashes; Nav-Labels (große Schrift) und Benachrichtigungs-Banner gefixt.
- Morgen: ggf. Spenden-/Datenschutz-Toast ohne Browser im Emulator verifizieren; Upload/Console durch Nutzer; AAB per bundletool testen.

## 2026-11-01 Emoji/ASCII
- Content v5 (290 Sätze/Sprache): Emoji-Sätze in allen Kategorien + neue Kategorien `emoji`, `ascii` (Strings category_emoji/category_ascii, MessageRepository.categories). Im Emulator getestet (Rendering, Teilen, Update 4->5 synct). Home-Karte füllt jetzt die Breite (kurze Texte mittig).

- 2026-11-01: Release 1.0.7 (versionCode 7) gebaut: app/build/outputs/bundle/release/app-release.aab + mapping.txt; nicht hochgeladen.

## 2026-11-01 Spendenbitte
- DonateDialog (ui/DonateDialog.kt): Pop-up mit Spenden (öffnet donate_url) und Abbrechen bei jedem echten App-Start (Flag im MainViewModel, nicht bei Drehen/Sprachwechsel). Nur wenn donate_url https ist. Im Emulator getestet. Noch nicht in einem Release (nächste Version 1.0.8/Build 8 nötig, 1.0.7 ist schon gebaut).

- 2026-11-01: Spendenbitte nur bei jedem 4. Start (DONATE_PROMPT_EVERY, Zähler in DataStore). Release 1.0.8 (versionCode 8) in dist/ gebaut, nicht hochgeladen; 1.0.7 ersetzt.

- 2026-11-01: Content v6 (330 Sätze/Sprache, mehr Emoji-Sätze) committet, NOCH NICHT im Release 1.0.8. Nächster Release: 1.0.9/Build 9, Store-Text "rund 330 Sätze" anpassen.

- 2026-11-01: Release 1.0.9 (Build 9) in dist/ gebaut (Content v6, Store-Text "rund 330"); nicht hochgeladen.

## 2026-11-06 Tester-Feedback
- Bericht der Tester-Community übersetzt (docs/TESTER-FEEDBACK-2026-11.md), 8 Aufgaben in TODO.md übernommen: ASO, Screenshots, Onboarding, Bewerten-Button, Feedback, Reviews. Keine Abstürze gemeldet.

## 2026-11-02 Cloud-Build
- `dl.google.com` ist in der Cloud jetzt erreichbar; der Android-Build läuft dort. SDK per cmdline-tools nach `/opt/android-sdk` (Plattform 36, Build-Tools 36.0.0, platform-tools), `local.properties` mit `sdk.dir=/opt/android-sdk` (gitignored). Ersetzt den Hinweis "Voller Android-Build in der Cloud unmöglich" oben.
- Befehl: `ANDROID_HOME=/opt/android-sdk sh ./gradlew --no-daemon --max-workers=2 lintDebug testDebugUnitTest assembleDebug` (`gradlew` ohne Ausführrecht → `sh`). Stand: Lint sauber, 35 Unit-Tests grün, Debug-APK gebaut; läuft auch mit JDK 21.
- Maven Central liefert beim ersten Lauf oft HTTP 429 → Build mehrfach mit Pause wiederholen, der Gradle-Cache wächst mit jedem Versuch.
- Kein Release-Bundle in der Cloud (Upload-Keystore nur lokal), kein Emulator.

## 2026-11-06 Release 1.0.10 (Build 10)
- 2026-11-29 Play-Store-Texte für 1.2.1 (`store/listings/*`): Beschreibung um Kiko ergänzt (Aufzählung, Widget-Zeile, Datenschutz-Zeile "Kikos Stand bleibt auf deinem Gerät", DE zusätzlich Einführung); `whats_new` nennt Kiko, Widget und Einführung. Längen (Zeichen, nicht Bytes): Titel 28/28, Kurz 77/71, Beschreibung 3984/3800 (Limit 4000), Neuigkeiten 455/401 (Limit 500). Vorsicht: `wc -m` zählt hier Bytes, Länge in Python mit `len()` prüfen.
- 2026-11-29 Cloud-Build ist möglich: Android SDK nach `/opt/android-sdk` (cmdline-tools 11076708, `platforms;android-36`, `build-tools;36.0.0` und `36.1.0`, `platform-tools`), `local.properties` mit `sdk.dir=/opt/android-sdk` (gitignored), JDK 21 reicht, Befehl `bash ./gradlew --no-daemon -Pkotlin.compiler.execution.strategy=in-process :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (rund 3 bis 4 Minuten). Stolperstein: `repo.maven.apache.org` liefert in der Cloud teils 404; Init-Skript `~/.gradle/init.d/mirror.gradle` setzt dort für `mavenCentral()` den Spiegel `https://maven-central.storage-download.googleapis.com/maven2/`. Seit 2026-11-29 steht dieses SDK-Setup als Setup-Skript in der Cloud-Umgebung "Kind Words" (läuft beim Neubau des Containers; bis zum ersten frischen Start ungeprüft, `ANDROID_HOME=/opt/android-sdk` ist gesetzt). Emulator geht in der Cloud nicht: kein KVM (`/dev/kvm` fehlt), und ARM-Abbilder laufen auf dem x86-Host nicht.
- 2026-11-29 Kiko im Widget (Version 1.2.1): Kiko in `widget/KindWordsWidget.kt` in allen drei Größen: breit und groß Kiko mit Stufentext rechts neben dem Satz (feste Bildbox 30 bzw. 48 dp, damit der Satz die ganze Höhe behält), klein eine 20-dp-Zeile über dem Satz; Größe wächst mit der Stufe (`WidgetRules.kikoScale` 75 bis 100 %, Stufe 0 soll sichtbar bleiben), Text "Stufe n" (`widget_kiko_stage`, n = Stufe + 1), vier Platzhalter-Posen als VectorDrawables `widget_kiko_pose1..4.xml`, erzeugt mit `store/graphics/mascot/build_widget_posen.py` (SVG-Vorlagen in `store/graphics/mascot/widget/`; nicht von Hand ändern, Skript neu laufen lassen). Pose wechselt höchstens alle 8 Stunden (`WidgetRules.kikoPoseIndex`, ohne Speicher, nur bei einem Widget-Update sichtbar; Update über `updatePeriodMillis` 6 h, App-Start, Neu-Knopf). `KindWordsApp` zeichnet das Widget bei Stufenwechsel neu. Kleines Widget ist knapp (Satz dort nur etwa 2 Zeilen bei 12 sp, vorher etwa 3). Cloud-Build 2026-11-29 grün (`:app:testDebugUnitTest` 75 Tests, `:app:lintDebug` 0 Fehler, `:app:assembleDebug`, Debug-APK `kindwords-1.2.1-build25-debug.apk`); Emulator-Prüfung auf dem Gerät steht aus; die Widget-Vorschaubilder (`widget_preview*.xml`) zeigen Kiko (Pose 1) ohne Stufentext.
- 2026-11-29 Onboarding um Schritt "Das ist Kiko" erweitert (jetzt 4 Schritte: Willkommen, Vorschlagen/teilen/merken, Kiko mit Pose Sonnenbrille, Erinnerungen/eigene Sätze; Strings `onboarding_kiko_*` de/en). Nur für neue Nutzer, weil `onboarding_seen` gesetzt bleibt; kein Update-Hinweis. Cloud-Build grün (siehe Eintrag Kiko im Widget); Emulator-Prüfung steht aus.
- Onboarding (3 Schritte, Überspringen, DataStore-Flag onboarding_seen; Update-Nutzer sehen es einmal; nie am selben Start wie die Spendenbitte), Einstellungen: "App bewerten" (market:// mit Web-Fallback) + "Feedback senden" (mailto, Adresse aus links.xml wie im Impressum), ASO-Beschreibung de/en erweitert (keine Markennamen, keine Testimonials), Datenschutz 12a. Kein INTERNET, keine neue Bibliothek. Im Emulator getestet (de/en, Release-APK). In-App-Review bewusst nicht umgesetzt.
- Stolperstein: Apostroph in strings.xml als &#8217; (sed/Python-Escape griff nicht).

## 2026-11-08 Lernen auf dem Gerät, Satzvorschlag, Texter-Agent
- On-Device-Lernen (data/Learning.kt, LearningState in DataStore `learning_v1`, max. 600 Einträge, nicht in der Sicherung): positiv = Teilen/Kopieren/Favorit, übersprungen = "Neuer Vorschlag" ohne positive Aktion. Gewichte: pro Satz (0.4-1.6), Frische (24 h), Kategorie (0.6-1.8, ab 20 gezeigten Sätzen); dazu Geschmacksprofil = eigene Sätze + Favoriten (StyleMatcher.pick mit extraWeight). Satzende-Anpassung nutzt weiter nur eigene Sätze. 7 Unit-Tests (LearningTest).
- "Diesen Satz vorschlagen" bei eigenen Sätzen: Dialog, dann Mail-Entwurf (ACTION_SENDTO, Adresse aus links.xml), nutzerinitiiert; Datenschutz 12b/12c ergänzt. Kuratieren übernimmt der texter-Agent, Freigabe durch den Entwickler.
- Neuer Agent `.claude/agents/texter.md` (Opus): schreibt und prüft Sätze/Emojis/Store-Texte (Checkliste, KI-Klang-Marker, Ton-Regel). CLAUDE.md Delegation ergänzt.
- Stolperstein: In Python-Heredocs wurde `\n` zu echtem Zeilenumbruch -> für `\n` in Kotlin/XML `chr(92)+'n'` benutzen.

## 2026-11-08 Content v7 / Release 1.0.11 (Build 11)
- +240 Sätze je Sprache (20 je Kategorie, 12 Kategorien), insgesamt 570 je Sprache. Geschrieben von einem Opus-Agenten, geprüft/überarbeitet vom texter-Agenten (380 ok, 70 überarbeitet, 30 ersetzt). ids: Textkategorien 028-047, emoji/ascii 031-050. ContentToneTest grün. Store-Text "rund 570".
- Lehren: "gemeinsam" enthält Stamm "einsam" (Ton-Test) -> "zusammen"; "lazy", "mist", "awful", "leise/leer/quiet" meiden; Dubletten auch auf 4-Wort-Ebene prüfen.
- Release in dist/kindwords-1.0.11-release.aab/.apk + mapping.txt; Lernen auf dem Gerät und Satzvorschlag sind enthalten.

## 2026-11-08 Vorlesen (Phase 1, offline)
- speech/Speaker.kt (TextToSpeech, nur lokale Stimmen, keine Netzwerk-Stimmen, Tempo 80 %, Tonhöhe 0.95), speech/SpeechText.kt (Emoji/Symbole werden nicht gesprochen; Button deaktiviert, wenn nichts lesbar), Einstellungen: Tempo (70/80/100), Stimme je Sprache, Probehören; <queries> TTS_SERVICE im Manifest. Im Emulator getestet (Google-TTS, lokale Stimme). Phase 2: Übersetzung (ML Kit) mit Einwilligung.

## 2026-11-08 Übersetzen + Vorlesen (Release 1.0.12 / Build 12)
- Option A umgesetzt: Google ML Kit On-Device-Translation (`com.google.mlkit:translate:17.0.3`). Manifest hat jetzt INTERNET + ACCESS_NETWORK_STATE (vom SDK). `MlKitInitProvider` per `tools:node="remove"` entfernt: SDK startet nur nach Einwilligung (TranslationService.init via MlKitContext.initializeIfNeeded). Einwilligung mit Zeitstempel + Version (TRANSLATION_CONSENT_VERSION), Widerruf löscht Zielsprache, Modelle optional löschen. Modelle nur per Knopfdruck, WLAN-Standard.
- Vorlesen: lokale TTS (keine Netzwerk-Stimmen), Tempo 70/80/100, Stimme je Sprache, Probehören; Übersetzung vor dem Vorlesen (12 Zielsprachen), übersetzter Text wird als Toast gezeigt.
- R8-Falle (nur im Release-Build aufgefallen!): ML-Kit-Registrare (`NaturalLanguageTranslateRegistrar`, `CommonComponentRegistrar`) werden nur per Name geladen und von R8 entfernt -> NPE in RemoteModelManager.getInstance(). Fix: Keep-Regeln in app/proguard-rules.pro. IMMER das Release-APK im Emulator testen.
- Datenschutz/Store/Data Safety: Aussagen "keine Internetberechtigung/keine Daten" angepasst, Datenschutz 12d de/en, `store/play-console-answers.md` Nachtrag mit Data-Safety-Entwurf (ML Kit sendet Diagnosedaten an Google). VOR Upload Data Safety in der Console ändern.
- Bundle wächst von 3,8 MB auf ca. 32 MB (ML-Kit-Bibliotheken).


## 2026-11-11 Edge-to-Edge-Hinweis, AAB-Test
- Play-Hinweis "nicht mehr unterstützte APIs für randlose Anzeige": im Release-Dex (dexdump + mapping.txt) rufen nur `androidx.activity.EdgeToEdgeApi*` (activity 1.12.4) `setStatusBarColor`/`setNavigationBarColor` auf. App nutzt bereits `enableEdgeToEdge()`, Theme ohne Bar-Farben. Keine Änderung: ein Ersatz von `enableEdgeToEdge()` würde Android 8-14 riskieren. Prüfweg: APK entpacken, `dexdump -d classes.dex`, nach den Methodennamen suchen, Klasse über `dist/mapping.txt` auflösen.
- AAB ohne bundletool-Installation testen: `.\gradlew.bat :app:makeApkFromBundleForRelease` -> `app/build/intermediates/apks_from_bundle/release/.../bundle.apks` (Zip); Varianten master (minSdk 26), _2 (29), _3 (32); passende Splits per `adb install-multiple -r`. In Git Bash für adb-Pfade `MSYS_NO_PATHCONV=1` setzen.

## 2026-11-11 Content v8 / Release 1.0.13 (Build 13)
- Vorgehen: 4 texter-Agenten (de/en je Kategoriegruppe A = Textkategorien 1-6, B = 7-12 inkl. emoji/ascii) liefern je eine JSON-Datei `{revised:[{id,old,text,reason}], new:[...]}`; Zusammenführen per Skript mit Prüfung (ids, `old` = Bestand, Dubletten, Paar-Emojis), dann `version` = 8. Ergebnis 810 Sätze je Sprache (Textkategorien je 67, emoji/ascii je 70). ids bleiben bei Überarbeitung gleich (Favoriten).
- Typische Befunde: Germanismen im Englischen ("Thank you from the heart", "saved my day"), Selbstanklagen und versteckte Neckereien, die keine Wortliste fängt ("You stole the blanket ... Forgiven"), Fast-Dubletten der Emoji-Sätze zu älteren Sätzen derselben Kategorie, Sätze mit unklarem Bezug ("Oh, and ... too", "Can we talk?" allein).
- Paar-Emojis (💑 👫 👬 👭 💏) vermeiden: auf Android 8-10 Mann/Frau. Merge-Skript prüft darauf.
- Stolperstein: `testDebugUnitTest` kann UP-TO-DATE sein, obwohl Assets sich geändert haben -> `--rerun-tasks` nutzen. Python unter Windows: `PYTHONIOENCODING=utf-8` für Emoji-Ausgabe; Git-Bash `/tmp` ist für Python ein anderer Pfad (`cygpath -w`).
- Agentenlimit: bei "5-hour limit" liegen Ergebnisdateien oft schon fertig im Scratchpad; vor dem Neustart prüfen, ob sie vorhanden sind.

## 2026-11-15 Randlose Anzeige (Play-Hinweise), Release 1.0.14
- Ursache: `androidx.activity.EdgeToEdge*` (hinter `enableEdgeToEdge()`) ruft `Window.setStatusBarColor/setNavigationBarColor` auf; auch activity 1.13.0 tut das, ein Update hilft nicht. R8 entfernt die Klassen, wenn `enableEdgeToEdge()` nirgends genutzt wird.
- Lösung: `WindowCompat.setDecorFitsSystemWindows(window, false)`; Leistenfarben nur per Theme (`android:statusBarColor/navigationBarColor` transparent, `values-v29`: `enforce*Contrast=false`); Symbolfarbe via `WindowCompat.getInsetsController` in `KindWordsTheme` (SideEffect, folgt Hell/Dunkel); Scaffold/Onboarding mit `displayCutout`-Insets. Prüfweg: Release-APK entpacken, `dexdump -d` (Build-Tools), nach `setStatusBarColor|setNavigationBarColor|setNavigationBarDividerColor|LAYOUT_IN_DISPLAY_CUTOUT` suchen, Klasse über `mapping.txt` auflösen; Treffer 0.
- Nicht in unserer Hand: Aufrufer in Fremdbibliotheken (Play `app-update` 2.1.0: `PlayCoreDialogWrapperActivity` nutzt setSystemUiVisibility, steht nicht auf der Play-Liste).

## 2026-11-15 Content v9 / Release 1.0.15 (Build 15)
- Nutzerwunsch: Sätze "fein, geschmeidig, aufeinander abgestimmt, absolut sinnig", nichts Neckendes/Negatives, Füllwort "Schatz" oder "Du bist …", nicht abgehackt. Der Fragment-Stil aus v2-v8 ist damit abgelöst: ganze, fließende Sätze (meist 45-95 Zeichen, max. 110), "Schatz" in rund 28 % der Textsätze (EN "sweetheart"/"honey", 30 %), Emoji nur am Satzende (wichtig fürs Vorlesen, sonst fehlt die Pause). Regeln in `.claude/agents/texter.md`.
- Umfang: alle 670 Textsätze je Sprache von einer Hand durchgesehen, 708 de / 639 en geändert (inkl. einiger emoji/ascii-Zeilen mit "Schatz"), ids gleich, `version` 9. Vorgehen: Sätze als `NNN|Text` je Kategorie schreiben, Prüf- und Schreibskript (Ton-Listen, Emoji-Position, Länge, 5-Wort-Überschneidungen, Satzanfänge, Kosename-Anteil), dann JSON.
- Falle: `ContentToneTest` prüft Stämme als Teilstring, "gemeinsam" enthält "einsam" -> "zusammen" schreiben.
- Release 1.0.15 enthält auch den Sprachdaten-Helfer (`speech/VoiceSetup.kt`), der im 1.0.14-Bundle in `dist/` (gebaut 11:54) noch fehlt. `dist/mapping.txt` gehört zu 1.0.15, `mapping-1.0.14.txt` zu 1.0.14 (per SHA1 gegen `proguard.map` im Bundle geprüft).
- Stimme (Vorlesen): lokale Systemstimmen klingen je nach Gerät synthetisch. Optionen (Stand 2026-11-15, noch keine Entscheidung): A Feinschliff der lokalen Ausgabe, B Netzwerk-Stimmen der Geräte-Engine, C vorab erzeugte Audiodateien einer neuronalen Stimme für die mitgelieferten Sätze (offline, privat), D Cloud-TTS zur Laufzeit, E eigenes neuronales Modell im App-Paket (Piper/sherpa-onnx; Lizenz espeak-ng prüfen).

## 2026-11-15 Natürliche Stimme (Release 1.0.16)
- Nutzerwahl: Jessica (ElevenLabs, eleven_multilingual_v2, stability 0.6, similarity 0.75, style 0.1, speed 0.92, mp3_44100_64, ca. 30 KB/Satz). Erzeugung per `tools/gen_voice.py`; Verbrauch 1 Credit je Zeichen, de ca. 45k + en ca. 39k Zeichen; Tarif payg (Free-Tarif schließt kommerzielle Nutzung aus).
- App: `Speaker.playClip` (MediaPlayer aus Assets, Dateiname mit SHA-1-Hash des Textes, `SpeechText.clipHash`), `MainViewModel.speak` nutzt es nur ohne Übersetzung. Ohne passende Datei springt die Gerätestimme ein (nach Qualität sortiert, Satzpausen 350 ms). Tempo-Einstellung gilt nur für die Gerätestimme.
- Hörprobe-Dateien und Schlüssel liegen nur im Session-Scratchpad, nie im Repo. APK wächst auf 102 MB (AAB 68 MB).

## 2026-11-23 Werbung: Texte und Recht (Schritt 2)
- Rechtstexte beschreiben jetzt AdMob-Banner (nur Home/Favoriten), UMP-Einwilligung EWR/UK/CH, Widerruf in Einstellungen, Datenarten (Werbe-ID, IP/ungefährer Standort, Geräteinfos, Anzeigeninteraktionen, Diagnose), Drittland USA, Art. 6 Abs. 1 lit. a DSGVO + § 25 TDDDG. "Keine Werbung" in Datenschutz, Über-uns, Store-Texten entfernt; Datenschutz sagte außerdem fälschlich "keine eigene Internetberechtigung" (seit Build 12 falsch) und ist korrigiert.
- Annahmen in den Texten, die der Code einhalten muss: Banner nur Home + Favoriten; kein Altersflag an AdMob; SDK startet erst nach `canRequestAds()`; Eintrag "Datenschutzoptionen für Werbung" nur wo UMP ihn verlangt (genau so benannt in strings.xml). Weicht der Code ab, Texte anpassen.
- Offen: Zielgruppe 13-15 vs. DSGVO-Einwilligungsalter 16 (Text benennt es; sauberste Lösung 16+). BayLDA-Anschrift und Google-Links vor Veröffentlichung prüfen.

## 2026-11-23 AdMob Schritt 1 (Code)
- Adaptiver Banner (Home + Favoriten, über NavigationBar), UMP-Einwilligung nach Onboarding, SDK-Start erst nach `canRequestAds` (MobileAdsInitProvider entfernt). IDs per gradle.properties (`ADMOB_APP_ID`, `ADMOB_BANNER_ID`, Standard Test-IDs; Release nutzt dieselben, Gradle warnt bei Test-IDs im Release). Release-APK (R8) im Emulator geprüft. Refresh-Rate im AdMob-Konto auf >= 60 s stellen. Neue Permissions: AD_ID, ACCESS_ADSERVICES_*, WAKE_LOCK, FOREGROUND_SERVICE.
## Stand 2026-11-23 (Hauptprojekt)
- 2026-11-23 · Version · 1.0.16 (Build 16, mit natürlicher Stimme) ist gebaut; Upload (AAB + `dist/mapping.txt`) und weitere Schritte liegen beim Nutzer · Play-Upload macht der Nutzer.
- 2026-11-23 · Play Console · Tester-Anforderung (>=12 Tester, 14 Tage) erledigt (Nutzer); alle drei Apps (Kind Words, RPCT, Idle RPG) sind laut Nutzer produktiv in der Beta-Phase. Genauer Track noch festhalten.
- 2026-11-23 · Offen · ElevenLabs-Lizenz prüfen und Schlüssel widerrufen; Audio (40 MB) ins Git oder LFS entscheiden; Vorlesen auf Galaxy Tab S6 Lite prüfen; Optik API < 35; Keystore extern sichern.
- 2026-11-23 · Lehre aus RPCT · Eigene Klicks auf eigene AdMob-Anzeigen führten zur AdMob-Sperre. Falls je Werbung in Kind Words: nur Test-IDs im Debug-Build, nie im Release auf eigene Anzeigen klicken · Richtlinienverstoß.
- 2026-11-23 · Widget · Jetpack Glance 1.1.1, `widget/` (KindWordsWidget, Receiver, WidgetConfigActivity, WidgetStore, WidgetRules); Satz pro Kalendertag und Sprache, Kategorie je Widget-ID, eigene DataStore-Datei `widgets`; Update beim App-Start (`updateAll`) und alle 6 h (`updatePeriodMillis`, inexakt) · Glance bringt WorkManager mit: neu `WAKE_LOCK`, `FOREGROUND_SERVICE` (bewusst akzeptiert, Datenschutz Abschnitt 4 vermerkt).
- 2026-11-23 · Version 1.1.0 (Build 17) · Widget, Store-Texte, Datenschutz 12e; Bundle baut der Nutzer lokal; Pläne: `docs/PLAN-WIDGET.md`.
- 2026-11-23 · Werbung (Wunsch des Nutzers, später) · Folgen: AdMob, UMP-Einwilligung, Datenschutz, Data Safety, Altersangaben, Store-Angabe "enthält Werbung", `app-ads.txt`; nur Test-IDs im Debug-Build.

## 2026-11-23 Release 1.1.0 (Build 17) gebaut
- Stand: Branch `feature/admob-build17` enthält Merge von `main` (Widget 1.1.0 + Content v10, via PR #2) in den AdMob-Code (Commit db27def). Konflikte gelöst, `lintDebug`, `testDebugUnitTest`, `lintRelease`, `bundleRelease`, `assembleRelease` grün.
- Release: `dist/kindwords-1.1.0-release.aab` (74 MB) / `.apk` (105 MB), `dist/mapping.txt` gehört zu 1.1.0 (alte: `mapping-1.0.16.txt`). Merged Manifest im Release: echte AdMob-App-ID (`~7836980498`), versionCode 17 / 1.1.0. Debug nutzt immer Test-IDs.
- Inhalt: 1110 Sätze je Sprache (Content v10, davon 970 Textsätze), AdMob-Banner (Home/Favoriten) + UMP, Widget "Nettes Wort des Tages".
- Audio: nur 670 Textsätze je Sprache haben eine natürliche Aufnahme; die 300 neuen v10-Sätze je Sprache fallen auf die Gerätestimme zurück (Hash passt nicht). Nachziehen mit `tools/gen_voice.py`, wenn ElevenLabs-Lizenz/Schlüssel geklärt sind.
- Store-Texte nennen keine Satzzahl mehr; "rund 970" ist nirgends nötig.
- Regel: Im Release nie auf eigene Anzeigen klicken (AdMob-Sperre bei RPCT).
- Offen/ungetestet: Widget und Banner im Emulator (API 35 und 26), Release-APK mit echter ID nicht auf Gerät geprüft.
- 2026-11-23 Emulatortest Release-APK 1.1.0 (Pixel_API35, ohne Play Store): Start ohne Absturz, Home/Einstellungen/Favoriten ohne FATAL im Log, AdMob-SDK initialisiert, UMP lief ohne Formular (Region nicht EWR). Banner lädt dort nicht ("Ad failed to load: 3", HTTP 400 = kein Anzeigenangebot; neuer Anzeigenblock/Emulator, kein Codefehler). Eintrag "Privacy options for ads" ist in den Einstellungen sichtbar, obwohl UMP kein Formular verlangte: gegen die Annahme "nur wo UMP ihn verlangt" prüfen. Nicht getestet: Widget, API 26, Update von 1.0.16, echte Anzeige auf Gerät mit Play Store.
- 2026-11-23 Widget-Test im Release (Pixel_API35): Zwei R8-Fehler gefunden und behoben, beide nur im Release (Debug-Build/Unit-Tests zeigen sie nicht). (1) WorkManager `OverwritingInputMerger` ohne Konstruktor -> Widget blieb im Ladekreis; (2) `NextSentenceAction` (Glance-ActionCallback) ohne Konstruktor -> "Neu" tat nichts (`NoSuchMethodException ...NextSentenceAction.<init> []`). Lösung: Keep-Regeln für `InputMerger`, `ListenableWorker` und `ActionCallback` in `app/proguard-rules.pro`. Regel: Jede per Reflection erzeugte Klasse (Glance-Callbacks, WorkManager) im Release-APK prüfen; Release-Dist wurde danach neu gebaut (AAB/APK/mapping.txt in `dist/` ersetzt).
- 2026-11-23 Widget Release-Ergebnis: Hinzufügen, Kategorie-Dialog (Pencil), Satzanzeige, "Neu" laufen. Auffällig: Der Kategorie-Dialog (`WidgetConfigActivity`) überlappt mit der Statusleiste (Titel unter der Uhr, fehlende Insets); Dialog erscheint beim Hinzufügen im Emulator-Launcher nicht von selbst (Widget startet mit "Alle", Konfiguration über den Stift). Ungeprüft: Dunkelmodus, Sprachwechsel, Neustart, API 26.
- 2026-11-23 AdMob: UMP meldet im Emulator "Publisher misconfiguration: no form(s) configured for the input app ID" -> in AdMob (Datenschutz und Mitteilungen) die EWR-Nachricht für `app.rpkindwords` anlegen und veröffentlichen. Alle Werbe-Einstellungen appübergreifend: `~/.claude/ads-playbook.md`.
- 2026-11-23 WidgetConfigActivity: Insets wie im Onboarding (`systemBars` + `displayCutout`) ergänzt, Titel liegt nicht mehr unter der Statusleiste; Release-APK im Emulator geprüft, `dist/` neu gebaut. Dialog direkt öffnen zum Testen: `adb shell am start -n app.rpkindwords/.widget.WidgetConfigActivity --ei appWidgetId <id>`.
- 2026-11-24 Widget: (1) App-Name "RP Kind Words" als Kopfzeile im Widget (`WidgetView.appName`). (2) Sprachwechsel in der laufenden App aktualisierte das Widget nicht: Glance hält die Sitzung eine Weile offen, `update`/`updateAll` berechnet dann nur neu zusammen, `provideGlance` läuft nicht erneut, der vorab berechnete Satz blieb stehen. Lösung: Inhalt lädt sich in `provideContent` selbst neu (`WidgetRefresh.signal`, `LaunchedEffect`); `KindWordsApp` beobachtet `contentLanguageOverride` und signalisiert, "Neu" signalisiert ebenfalls. Im Release-APK geprüft (EN->DE live, Dunkelmodus, Neu). Regel: Bei Glance nie Daten vor `provideContent` einfrieren, wenn sie sich zur Laufzeit ändern.
- 2026-11-24 Windows-Neustart mitten im Schreiben hat `KindWordsWidget.kt` mit Nullbytes überschrieben (git diff zeigte "Bin"); aus Git wiederhergestellt. Nach einem Absturz: `git diff --stat` und Nullbyte-Suche prüfen; Build-Caches (`app/build/kotlin`, `kspCaches`) löschen, sonst "Counters file is corrupted"/KSP-JSON-Fehler.
- 2026-11-24 Widget "Teilen" ging nicht (`ActivityNotFoundException` im Log, Aktion CHOOSER mit `dat=glance-action:/...`): Glance hängt an jeden Intent einer Widget-Aktion eine eigene Daten-URI an, ein Chooser-/SEND-Intent direkt als Widget-Aktion ist damit nicht startbar. Lösung: `widget/WidgetShareActivity` (unsichtbar, `Theme.Translucent.NoTitleBar`, nicht exportiert, noHistory) bekommt den Satz als Parameter (`actionStartActivity<WidgetShareActivity>(actionParametersOf(TEXT to text))`), startet den Teilen-Dialog und beendet sich. Im Release-APK geprüft. Lehre: Widget-Knöpfe immer mit Klick im Emulator testen (Log: `ActivityTaskManager`/`RemoteViews`), Unit-Tests zeigen so etwas nicht.

## 2026-11-24 FINALES Release 1.1.0 (Build 17) zum Hochladen
- Dateien: `dist/kindwords-1.1.0-release.aab` (74 MB, SHA1 c097e5b9fb30 vom Build davor, neu gebaut 07:30) und `dist/mapping.txt` (gehört zu diesem AAB; alte Stände: `mapping-1.0.16.txt` usw.), Test-APK `dist/kindwords-1.1.0-release.apk`. Release-Manifest: echte AdMob-App-ID `...~7836980498`, versionCode 17 / 1.1.0. Version bleibt 1.1.0/17, weil nie hochgeladen.
- Gates grün: `lintDebug`, `testDebugUnitTest`, `lintRelease`, `assembleRelease`, `bundleRelease`; finales Release-APK installiert und gestartet (Emulator API 35, kein FATAL).
- Inhalt: AdMob-Banner (Home + Favoriten) mit UMP, Widget (App-Name, Kategorie, Neu, Teilen, Sprachwechsel live, Dunkelmodus), Content v10 (1110 Sätze je Sprache), R8-Keep-Regeln, Insets-Fix Konfigurationsdialog.
- Banner-Prüfung (Debug, Test-IDs, Emulator): Test-Anzeige lädt, sitzt über der NavigationBar, nur auf Home und Favoriten; Eigene Sätze, Einstellungen und Onboarding ohne Banner. UMP-Dialog ("Publisher Test Ads") erscheint nach dem Onboarding, nach "Consent" lädt der Banner. Im Release mit echter ID: kein Fill im Emulator (Ad failed to load: 3), UMP meldet "no form(s) configured" -> AdMob-Nachricht fehlt noch. Auf eigene echte Anzeigen NIE klicken.
- Test-Fallen: Debug und Release haben andere Signatur -> vor dem Wechsel `adb uninstall app.rpkindwords`; Emulator-Neustart verliert das Widget auf dem Startbildschirm; Windows-Absturz kann Dateien mit Nullbytes zerstören (Nullbyte-Scan über `git ls-files`, Build-Caches `app/build/kotlin`, `kspCaches` löschen).
- PR: https://github.com/Ilitrius/kind-words-app/pull/3 (feature/admob-build17 -> main), nicht gemergt. Datenschutz-Seiten gehen erst mit dem Merge live.
- Upload-Reihenfolge für René: (1) AdMob: Datenschutz-Nachricht (EWR/UK/CH) für app.rpkindwords anlegen + veröffentlichen, Refresh >= 60 s; (2) PR #3 mergen (Datenschutz live); (3) Play Console: Data Safety (Werbung + Widget laut `store/play-console-answers.md`), Anzeigen = ja, Werbe-ID: ja/Werbung; (4) AAB + `dist/mapping.txt` hochladen, `store/listings/*/whats_new.txt` und Beschreibungen eintragen; (5) nach Freigabe AdMob-App mit Play verknüpfen, app-ads.txt prüfen lassen.
- 2026-11-24 PR #3 gemergt (Merge-Commit 54363b0) nach main; GitHub Pages gebaut, datenschutz.html und privacy-policy.html nennen AdMob (geprüft). Offen für René: AdMob-Nachricht, Data Safety, Upload (Reihenfolge siehe oben).

## 2026-11-24 Widget: drei Größen, Favorit-Knopf
- Drei Einträge in der Widget-Auswahl (klein 2x2, breit 4x2, groß 4x3): drei Receiver (`KindWordsWidgetReceiver` open, `…WideReceiver`, `…LargeReceiver`) mit eigener Info-XML (`xml/` und `xml-v31/` mit targetCell + previewLayout) auf derselben `KindWordsWidget`. Glance `SizeMode.Responsive(SMALL 110x110, WIDE 250x110, LARGE 250x180)`; `LocalSize` ist die gewählte Stufe, nicht die echte Größe.
- Knopfleiste (Neu, Teilen, Favorit) steht immer unten und hat Vorrang vor dem Satz: klein nur Symbole, breit/groß mit Beschriftung (Herz immer nur Symbol, 44 dp); App-Name nur in der großen Stufe. Herz = `FavoriteAction` (setzt `favorite` in Room, gleiche Daten wie die App), gefüllt/leer je nach Zustand.
- Prüfen im Emulator: Widget-Auswahl öffnen, Eintrag antippen -> "Add"-Knopf (Drag per adb klappt nicht). Auf dem API-35-Pixel-Launcher hat 4x2 schon ≥180 dp Höhe und landet in der großen Stufe.

## 2026-11-24 UI: Slide-Leiste, Titel-Symbol, Randlos-Hinweise
- Anforderung (René): untere Leiste per Gedrückt-halten und Ziehen bedienbar; ein **durchgehend sichtbarer Balken** folgt dem Finger wie ein Schieber.
- Lösung: `TabBar` in `ui/MainScreen.kt`. `NavigationBar` (Container transparent, Hintergrund in äußerer `Box`), Item-Indikator transparent; Balken per `drawBehind` (64x32 dp, 12 dp von oben, `secondaryContainer`), Position als `Animatable` in Item-Einheiten. `pointerInput` auf `PointerEventPass.Initial`, konsumiert erst bei Bewegung (Taps bleiben bei den Items); beim Ziehen `snapTo`, Reiter wechselt bei `roundToInt`, beim Loslassen animiert der Balken auf den Reiter. RTL gespiegelt. `tab` ist `MutableIntState` (`tabState`), damit die Geste ihn setzen kann.
- Titelzeile: `ui/ScreenTitle.kt` (App-Symbol **links** (40 dp, abgerundet), Name daneben) in Home, Favoriten, Meine Worte, Einstellungen. Symbol = `ic_launcher_background` + vergrößerter (1.45) `ic_launcher_foreground`, weil `painterResource` keine adaptiven Symbole kann.
- Play-Hinweis "randlose Anzeige: veraltete APIs": eigener Code ist sauber (0 Treffer `setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor`). Treffer im Release 1.1.0 nur in Fremdcode: Werbe-SDK (`com.google.android.gms.ads.internal.overlay.zzag`, `…util.zzw/zzx` setzen `layoutInDisplayCutoutMode`, in Hilfsklasse `nv2` von R8 zusammengelegt) und Play Core (`HsdpShimActivity`, `PlayCoreDialogWrapperActivity`: `setSystemUiVisibility`). Versionen am 2026-11-24 bereits die neuesten (play-services-ads 25.5.0, app-update 2.1.0, user-messaging-platform 4.0.0) -> nichts zu tun, bei neuer Version `gradle/libs.versions.toml` anheben und Hinweis erneut prüfen. Blockiert keinen Release. Prüfweg: `dexdump -d` (Build-Tools 36), Klasse über `dist/mapping.txt` (SHA1 gegen Bundle-`proguard.map` prüfen).
- `WidgetConfigActivity` setzt jetzt auch `WindowCompat.setDecorFitsSystemWindows(window, false)` (Insets regelt `ConfigScreen`).
- Emulator-Rezepte (Ergänzung zu `.claude/agent-memory/qa-tester/emulator-howto.md`): Neustart `emulator.exe -avd Pixel_API35 -no-snapshot-load`; Release->Debug erzwingt `adb uninstall`; Spendendialog erscheint beim Start, mit "Cancel" schließen; Wischen in der Leiste `adb shell input swipe 130 2200 700 2200 1500` plus Screenshot nach 0,8 s; Widget hinzufügen: Startbildschirm lang drücken (`input swipe x y x y 900`) -> Widgets -> Suche "Kind" -> Eintrag aufklappen -> Vorschau antippen -> "Add" (Drag per `input swipe/draganddrop` klappt nicht); Dunkelmodus `cmd uimode night yes|no`.

## 2026-11-24 Offene Vorhaben (René)
- **Supabase:** alle Sätze (1110 je Sprache, Content v10) in eine Supabase-Datenbank legen, nach der Widget-Prüfung. Vor dem Start klären: Offline-Fallback (Assets behalten), stabile ids (Favoriten), Content-Version, RLS nur Lesen für anon, Datenschutz/Data Safety/Einwilligung (App hat INTERNET wegen AdMob, Texte laufen bisher lokal).
- **Maskottchen:** Gecko (Name-Vorschlag Kiko), Entwurf v2 (nach sechs Referenzfotos von René: warmer Leopardgecko, riesige Augen mit Goldring, Dauerlächeln, Kopf geneigt, acht Posen, Prompts) in `docs/MASKOTTCHEN.md`; Referenzfotos nie als Generator-Referenz hochladen (Urheberrecht). Nächster Schritt: Bilder für Pose 1 (winkend) und 2 (Herz) erzeugen lassen, dann als Vektor in Titelzeile/Einführung einbauen; Urheberrecht der Bilder vorher klären.
- Git: Branch `feature/nav-slide-title-icon` (Commits 66d0b24 Leiste+Titel-Symbol+Widget-Konfig randlos, 0f96837 Foldable-Screenshots); Widget-Größen, Titel-Symbol links und Maskottchen-Entwurf noch uncommittet; nicht gepusht, kein PR.
- Maskottchen-Entwürfe (2026-11-24): kein Bildgenerator verfügbar, deshalb Vektor-Entwürfe per Skript: `store/graphics/mascot/build_entwuerfe.py` erzeugt `entwuerfe.html` (6 Varianten + Kopf-Symbol, SVG mit CSS-Animation: Blinzeln, Füße wechseln, Winken, Herz pocht, Brillenglanz, Atmen, Zzz). Farben als CSS-Variablen je Figur (warm/mint). Nächster Schritt: René wählt Nummern und Änderungen; danach Wunschfigur als Android-Vector-Drawable/`ImageVector` (Animation später in Compose) und Titelzeilen-Symbol ersetzen.
- OpenArt (2026-11-24): Connector funktioniert (Werkzeuge `openart_*`, Konto Free, 40 Credits, danach nur noch 3: die drei Bilder kosteten zusammen 37 statt der geschätzten 32). Ergebnis Standardpose "winkt" mit demselben Master-Prompt: A GPT Image 2.5 Flare (sauber, flach, trifft Prompt am besten, Goldring und türkise Tupfer, weißer Hintergrund; **Favorit**), B Kling 3 Omni (Kritzel-Stil, kleinere Augen, Funken), C Seedream 5.5 (transparent, aber Bodenszene mit Steinen, offener Mund). Free-Tarif: Wasserzeichen im Ergebnis; Videos erst ab 40+ Credits (günstigstes: MiniMax H3 Swift 480p 5 s = 40), zu teuer. Für die App: gewähltes Bild als Vorlage nachzeichnen und selbst animieren (Vektor/Compose), nicht per Video. Vor Einsatz im Store: Tarif und kommerzielle Nutzungsrechte klären (Free + Wasserzeichen reicht nicht).
- Falle beim Warten: `sleep` im Vordergrund ist blockiert; Hintergrund-Befehl mit `run_in_background` nutzen oder `openart_creation_get` erneut aufrufen (Status RUNNING -> COMPLETED nach etwa 30 s).
- Kling-MCP (2026-11-24): war kurz eingetragen und verbunden, Konto hatte 0 Credits (kostenlos), nichts erzeugt; auf Wunsch von René wieder **entfernt** (`claude mcp remove --scope user kling`). Zugang bei Bedarf neu: `claude mcp add --transport http --scope user kling https://kling.ai/mcp` und per OAuth anmelden. Artlist-MCP ist weiter eingetragen, nicht angemeldet.


- Kiko-Maskottchen eingebaut (Einführung, leere Zustände Favoriten und Meine Worte), Details in docs/MASKOTTCHEN.md. Pose 1+2 aus imagine, Pose 3-8 als eigene SVGs (build_posen.py).

- Kategorie-Chips (Home): `ui/CategoryBar.kt` mit gleitendem Balken wie die untere Leiste. Tippen wählt, Wischen scrollt, **Gedrückt halten (ca. 0,5 s) und Ziehen** lässt den Balken dem Finger folgen (Haptik, Rand scrollt mit, RTL gespiegelt). Grund fürs Halten: normales Wischen scrollt die Reihe, sonst Konflikt. Test im Emulator: `adb shell input draganddrop 100 430 800 430 3000` (hält erst, dann zieht); Spendendialog vorher mit Cancel (606,1410) schließen.

## 2026-11-24 Release 1.1.1 (Build 19) zum Hochladen
- Version 1.1.0/17 ist durch 1.1.1 ersetzt (Build 18 wurde auf Wunsch von René auf 19 erhöht, damit der Upload nicht an der Versionsnummer scheitert) (enthält zusätzlich: Maskottchen-Gecko, Widget in drei Größen, Titelzeile mit animiertem Herz, Kategorie-Balken, Leiste mit Balken). Dateien: `dist/kindwords-1.1.1-release.aab` (74 MB, SHA1 8d10e344a8f4) + `dist/mapping.txt` (SHA1 a7bc50d610c1, stimmt mit `proguard.map` im Bundle überein; alter Stand `mapping-1.1.0.txt`), Test-APK `dist/kindwords-1.1.1-release.apk`.
- Geprüft: `lintRelease`, `testDebugUnitTest`, `bundleRelease`, `assembleRelease` grün; Bundle mit Upload-Zertifikat (SHA-256 9B:C5:0C:86...) signiert; Release-Manifest versionCode 19 / 1.1.1, echte AdMob-App-ID, Berechtigungen unverändert zu 1.1.0; Release-APK startet im Emulator ohne FATAL.
- Nicht getestet: Widget 4x2 niedrig, Sprachwechsel, API 26, Dunkelmodus und RTL bei Kategorie-Balken, Update von 1.0.16.
- `whats_new.txt` de/en aktualisiert (ohne Namen "Kiko": Name/Marke noch ungeprüft). Datenschutz/Data Safety unverändert (reine Grafik).

## 2026-11-25 Emulator-Test 1.1.1
- Update 1.0.16 -> 1.1.1, Widget (breit), Dunkelmodus, Sprachwechsel und Neu/Teilen bestanden (Details in TODO.md). Systemsprache pro App (`cmd locale set-app-locales`) ändert die App nicht; die Sprache steht in der App-Einstellung. `adb install` braucht Windows-Pfade (`D:/...`), nicht `/d/...`. Tippen auf das Datum im Startbildschirm öffnet Kalender.

## 2026-11-25 Entwicklername
- Entwicklername ist **rpdev911 Studios**. Er steht auf den Über-uns-Seiten (de/en). Impressum und Verantwortlicher im Datenschutz bleiben bei der natürlichen Person René Puf (gesetzlich nötig). GitHub-Konto `Ilitrius` bleibt (URLs). Offen für René: Play Console / AdMob Entwicklername, Rechtsform, zweiter Kontaktweg. Doku: Obsidian `Firma/`.

## 2026-11-25 Release 1.1.2 (Build 20)
- Content v11: de und en je 1250 Sätze (1110 Textsätze + 70 Emoji + 70 ASCII), Store-Zahl "rund 1250". AAB: `dist/kindwords-1.1.2-release.aab`. Content-Tests laufen nach reiner JSON-Änderung nur mit `--rerun` (sonst UP-TO-DATE).

## 2026-11-26 Keine Wiederholung (20 Klicks)
- Feste Sperre statt nur Gewichtung: `LearningState.recentIds(20)` = die 20 zuletzt gezeigten Satz-IDs (nach `lastShown`, in den Learning-Daten persistent, max. 600 Einträge). `MessageRepository.random` filtert sie aus Favoriten- und Normalpfad (neue DAO-Abfrage `favoriteCandidates` statt `randomFavorite`); ist die Auswahl danach leer, fällt sie auf alle Kandidaten zurück. Erinnerungs-Benachrichtigungen zählen nicht als "gezeigt" (kein recordShown).
- 2026-11-26 Build 21 (1.1.2): enthält die 20er-Sperre. Emulator-Test ohne Fremdhilfe: `uiautomator dump` je Klick, "New suggestion" aus den Bounds lesen (Position springt mit der Satzlänge, feste Koordinaten treffen sonst Copy/Share und verfälschen die Lerndaten), Satztext mitschreiben, Abstände auswerten; Skript lag im Scratchpad (clicks.py). Lerndaten lesen: `adb exec-out run-as app.rpkindwords cat files/datastore/settings.preferences_pb` (Debug-Build). UMP-Dialog beim ersten Start blockiert Taps ("Do not consent").

## 2026-11-26 Supabase als Update-Kanal (Build 23)
- Entscheidung: Supabase ist nur Update-Kanal über den gebündelten Assets (Assets = Erststart + Rückfall). Plan: `docs/PLAN-SUPABASE.md`. Projekt `kind-words-app` (ref jqpmwwjffmtlhrnyatlc, eu-west-1, Free-Tarif), Tabellen `messages` + `content_version`, RLS: `anon` nur `select`. Import v11 (de/en je 1250) aus den JSON-Dateien; `tools/content_to_sql.py` erzeugt SQL-Chunks (Chunks zuerst, Version zuletzt).
- App: `data/RemoteContent.kt` + `MessageRepository.refreshFromRemote`, Abgleich über das bestehende `ContentSync`. Höchstens 1 Abruf pro 24 h (Zeitpunkt erst nach erfolgreicher Prüfung), nur GET, `HttpURLConnection`, 8 s Timeout. **Falle: PostgREST liefert höchstens 1000 Zeilen je Anfrage** (je Sprache 1250), daher seitenweise (`limit`/`offset`, Ordnung `sort,id`) und Version nach dem Laden erneut prüfen. Plausibilität: Remote unter 70 % des Bestands oder leer wird abgelehnt. Neue/geänderte Sätze haben keine Aufnahme (Hash), es spricht die Gerätestimme.
- Neue Inhalte: JSON ändern, `version` erhöhen, nach Supabase importieren, Version zuletzt setzen; gelöschte Sätze `active = false`. Neue Kategorien brauchen weiter ein App-Update.
- Datenschutz: Abschnitt 5c (de/en). Vertragspartner ist **Supabase Pte. Ltd., Singapur**; der AVV ist Teil der Nutzungsbedingungen (Annahme = Unterschrift, SCC Klausel 12.2), nichts zu unterschreiben. Logs im Free-Tarif 1 Tag (Pro 7, Team 28, Enterprise 90). Data Safety: bei "Ungefährer Standort" Zweck "App-Funktionen" ergänzen (Console, durch René). Nachtrag in `store/play-console-answers.md`.
- Versionierung: `APP_VERSION_CODE` / `APP_VERSION_NAME` stehen nur in `app/build.gradle.kts`, AAB/APK heißen `kindwords-<version>-build<code>-release.*` (`base.archivesName`). Vor jedem Upload den versionCode erhöhen. `INTERNET` steht jetzt ausdrücklich im Manifest.
- Build-Falle: `packageRelease` scheiterte an einer kaputten Zwischendatei ("Could not find EOCD ... compressed_assets"); `:app:compressReleaseAssets --rerun`, dann neu bauen.
- Emulator-Trick: mit `adb root` + `date @<epoch>` (und `settings put global auto_time 0`) lässt sich der 24-h-Abruf prüfen. Release-APK ist nicht debuggable (`run-as` geht nicht): Remote-Test über sichtbare Markierung (`[EMU]` an allen en-Sätzen, Version 12) per `uiautomator dump`. Test-Daten in Supabase danach zurücksetzen.
- Git: Merge nach `main` per PR 5 bis 7 (Build 23, Datenschutz-TODO entfernt, Vertragspartner korrigiert).
- Release 1.2.0 (Build 24, Kiko-Mini-Modus): signiertes AAB/APK/mapping in `dist/` (Upload-Zertifikat CN=Rene Puf, SHA-256 9B:C5:0C:86:...:48:A5:7E), Tag `v1.2.0` auf main-Commit 0246854 (nur androidTest-Config nach 2ce7e56), GitHub-Release mit AAB (ohne mapping.txt, Repo öffentlich). Play-Upload steht aus.
- 2026-11-29 Release 1.2.1 lokal gebaut: `tools/build-release.ps1` läuft (Lint, Tests, signiertes AAB 70,7 MB, APK, mapping.txt in `dist/`, Signatur OK). Tag `v1.2.1` auf `981a96d` gepusht, GitHub-Release angelegt. Emulator-Test mit Release-APK (EN): Onboarding und breites Widget mit Kiko/"Level 1" ok. Widget per adb auf den Startbildschirm: `input draganddrop` aus dem Widget-Picker (ein `swipe` scrollt nur). Offen: Play-Upload durch René. Untracked `store/adds/` enthält Dateien, die nicht in `store/ads/` sind (webp, logo.png, video.mp4, abweichende SRT): nicht löschen ohne Rückfrage.
- 2026-11-29 Serien-Bonus (Branch `feature/kiko-streak`, für 1.3.0): 5 gezählte Tage in Folge (eine XP-Aktion genügt, auch über der Tagesgrenze) geben einmal 10 XP, danach Zyklus von vorn. Gnadentag: ein verpasster Tag je Zyklus ist verziehen (`graceUsed`), zweite Lücke oder mehr als 1 verpasster Tag = Neustart bei 1; zurückgestellte Uhr zählt nicht. Room v3 (`MIGRATION_2_3`, Spalten `streakDays`, `lastStreakDay`, `graceUsed`), Migrationstest grün auf Emulator. Anzeige in der Kiko-Karte als "🔥 n von 5 Tagen am Stück" (nur bei n > 0), kein Druck-Text, keine Push-Drohung. Nicht in der Sicherungsdatei. Version noch nicht erhöht (nach Play-Upload von 1.2.1 als 1.3.0). Optik der Karte nicht auf dem Gerät geprüft.
- 2026-11-29 Flamme im Widget: `WidgetView.kikoStreak` ("🔥 n", leer bei 0) unter der Stufe (breit/groß) bzw. neben der Stufe (klein); `KindWordsApp` zeichnet das Widget bei Stufen- oder Serienwechsel neu. Auf dem Emulator (Debug, Serie per `sqlite3 ... update kiko_state set streakDays=3` gesetzt) in App-Karte, breitem und kleinem Widget gesehen; großes Widget nutzt dieselbe Komponente wie breit. Test-DB liegt unter `/data/data/app.rpkindwords/databases/kindwords.db` (adb root).
- 2026-11-29 Version 1.3.0 (Build 26) mit Serien-Bonus gebaut (`build-release.ps1` grün, Signatur OK, AAB 70,7 MB). Fallstrick: das Skript schreibt immer `dist/mapping.txt`; der Bau von 1.3.0 hat das mapping.txt von 1.2.1 überschrieben. Für den Upload von 1.2.1 muss es neu erzeugt werden (Build am Tag `v1.2.1`), sonst fehlt der Stack-Trace-Abgleich. Noch offen für 1.3.0: Store-Neuigkeiten (`store/listings/*/whats_new.txt` beschreiben noch 1.2.1), Release-Notiz, Tag `v1.3.0`.
- 2026-12-01 Release-Texte für 1.3.0 geschrieben: `store/listings/de-DE|en-US/whats_new.txt` (237/225 Zeichen, Limit 500) und `docs/release/v1.3.0-notes.md` (DE+EN, Serie, Gnadentag, Flamme). Offen: Tag `v1.3.0` + GitHub-Release (erst nach Rückfrage), Obsidian auf 1.3.0 nachziehen.
- 2026-12-01 Build 27 (1.3.0, nur versionCode von 26 auf 27 erhöht, Code unverändert): `build-release.ps1` grün, AAB 70,7 MB, `dist/kindwords-1.3.0-build27-release.aab` + `mapping.txt` (Kopie `mapping-1.3.0-build27.txt`) für den Play-Upload. Tag `v1.3.0` und GitHub-Release zeigen noch auf Build 26 (nicht verschoben).
