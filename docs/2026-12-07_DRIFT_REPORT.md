# Drift-Report: Doku gegen Code (2026-12-07)

Verglichen: alle Dokumente in `docs/` gegen `main` bei `9dc49d4` (Version **1.3.0, versionCode 27**, nicht 1.2.x). Quelle für „Code“: `app/src/main`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, Assets. Gebaut oder auf einem Gerät geprüft wurde nichts; das gemergte Release-Manifest war nicht verfügbar.

Legende: **K** = im PR korrigiert (Code eindeutig) · **U** = unklar, nur vermerkt, nicht geändert.

## 1. Korrekturen (K)

| Dokument | Abweichung | Code-Beleg | Änderung |
|---|---|---|---|
| `datenschutz.html`, `privacy-policy.html` | Stand 26.11.2026; Kiko-Serie (Tage in Folge, letzter Tag, Gnadentag) nicht genannt, nur „einfache Tageszähler“ | `KikoEntity` (`streakDays`, `lastStreakDay`, `graceUsed`), Room v3 | Abschnitt 12b ergänzt, Datum 07.12.2026 |
| ebenso, 12b | „Nur Kikos Erfahrungspunkte“ im Backup | `Backup.kt`: nur `kiko.xp` | Klammer „(nicht die Serie)“ |
| ebenso, 12e Widget | nennt nur „Neu“ und „Teilen“; Kiko/Stufe/Flamme fehlen | `KindWordsWidget.kt`: `FavoriteAction`, `kikoStreak`, Stufentext | Favorit-Herz, Kiko, Flamme ergänzt |
| ebenso, 12d Vorlesen | „Für die Sätze, die zur App gehören“ gibt es Aufnahmen | `assets/voice/de` und `en`: je 670 Dateien, Sätze je Sprache 1250 (1110 Text) | „für einen Teil“; übrige Sätze (neuere, per Abruf geladene, eigene, Emoji, übersetzte) laufen über die Gerätestimme |
| `PRODUCT.md` | „kein Internet im MVP“, „keine Werbung“, nur 10 Kategorien, Nachladen „später“, offene Fragen (Monetarisierung, Zielgruppe, Dynamic Color) | `AndroidManifest.xml` (`INTERNET`), `AdBanner`, `RemoteContent.kt`, 12 Kategorien in `messages_*.json`, `Theme.kt` („bewusst kein Dynamic Color“) | Ist-Stand-Abschnitte, Kategorien, Content v11, Entscheidungen eingetragen |
| `APP-PLAN.md` | Vision „keine Werbung“; Berechtigungsliste ohne Werbung/Supabase; „kein WorkManager“; „keine Server-Schnittstellen“; Offline-/Netz-Abschnitt ohne Supabase und Banner; Backup-Format ohne `kiko`; Tech-Stack ohne Glance/AdMob/Supabase; Status 🟡 für längst ausgelieferte Punkte; Roadmap veraltet; Changelog endet am 23.11. | `build.gradle.kts` (Supabase-Konstanten), `Manifest`, `KindWordsApp.kt`, `data_extraction_rules.xml`, `Backup.kt` | Abschnitte 1, 3, 4, 5, 7, 9 (Art. 8), 11, 13 angepasst |
| `PLAN-SAETZE-V10.md` | Entwurf wirkt offen; plant 1.2.0/Build 18; „jeder Textsatz hat Aufnahme“ | Content-Version 11; Aufnahmen nur 670 je Sprache | Statuskasten oben, Plantext unverändert |
| `TESTER-FEEDBACK-2026-11.md` | Einordnung: „kein Onboarding, kein Bewerten-Button“ | `OnboardingScreen.kt` (4 Schritte), Einstellungen | Stand-Hinweis ergänzt |
| `MASKOTTCHEN.md` | Einführung „Seite 3 Pose 7“; Kiko-Modus, Serie, Widget-Posen nicht erwähnt | `OnboardingScreen.kt` (4 Schritte, Pose 8 auf Seite 3), `Kiko.kt`, `widget_kiko_pose1..4.xml` | Korrektur plus Abschnitt „Stand 1.3.0“ |
| `release/v1.2.1.md` | Pfad `tools\build-release.ps1` durch Steuerzeichen (`\b`) zerstört | Datei `tools/build-release.ps1` existiert | Pfad repariert |

## 2. Unklar (U), nicht geändert

1. **Berechtigungen im Datenschutz Abschnitt 4:** Der Text nennt `WAKE_LOCK`/`FOREGROUND_SERVICE`, aber nicht `AD_ID` und `ACCESS_ADSERVICES_*`, die laut `BRAIN.md` mit AdMob ins gemergte Manifest kommen. Im Quell-Manifest stehen sie nicht; ohne Build nicht prüfbar. Bitte `aapt dump permissions` am Release-AAB gegen den Text prüfen.
2. **Zielgruppe 13+ gegen DSGVO-Alter 16:** Datenschutz 5b/10 benennen das Risiko; `APP-PLAN.md` führt es als offen. Entscheidung (16+?) liegt bei René, nicht aus dem Code ableitbar.
3. **Menüeintrag „Datenschutzoptionen für Werbung“:** Der Code zeigt ihn nur bei `PrivacyOptionsRequirementStatus.REQUIRED` (stimmt mit dem Text). `BRAIN.md` meldet jedoch einen Emulator-Fall, in dem er trotz fehlendem Formular sichtbar war. Echtgerät-Test steht aus.
4. **Über uns / About, Startseite:** Die Funktionslisten nennen Widget, Kiko, Vorlesen und Übersetzen nicht. Das ist eine Auslassung, kein Fehler; ob Marketing-Text ergänzt werden soll, ist Redaktion. Nicht geändert.
5. **Name „Kiko“:** Markenprüfung laut `BRAIN.md` offen; der Name steht aber in App, Onboarding, Release-Notizen und Datenschutz.
6. **`docs/release/v1.2.1.md`:** Checkliste hat offene Haken, obwohl 1.2.1 und 1.3.0 gebaut sind. Ob sie nachgezogen oder als Historie bleiben soll, ist offen. `v1.3.0-notes.md` passt zum Code (5 Tage, 10 XP, Gnadentag, Flamme).
7. **Tag `v1.3.0`:** zeigt laut `BRAIN.md` noch auf Build 26, aktuelle Version ist Build 27 (kein Dokumentproblem, nur zur Kenntnis).
8. **`V10-STICHPROBE.md`:** alle 100 Beispielsätze stimmen mit den aktuellen JSON-Dateien überein. Kein Drift.
9. **`PLAN-SUPABASE.md`, `PLAN-WERBUNG.md`, `PLAN-WIDGET.md`:** Pläne mit Ist-Abschnitten; die Aussagen zu Seitenlänge 1000, 24-h-Limit, 70-%-Plausibilität (`RemoteContent.plausible`), Test-IDs, Responsive-Größen passen zum Code. Dass `PLAN-WIDGET.md` „klein und breit“ plant, ist durch die später gebauten drei Größen (klein, breit, groß) überholt, aber als Entwurf erkennbar; nicht geändert.
10. **Nicht geprüft:** `store/` (Play-Texte, Data-Safety-Antworten) liegt außerhalb von `docs/`, sollte aber ebenfalls gegen die Änderungen oben gelesen werden. `docs/store-assets/*.png` wurden nicht inhaltlich verglichen.

## 3. Ohne Befund
`app-ads.txt` (Publisher-ID passt zu `BRAIN.md`), `impressum.html`, `index.html`, `release/v1.3.0-notes.md`, Datenschutz 5a/5b/5c (täglicher Abruf, Timeout, EU-Region, Banner nur Home/Favoriten, UMP bei jedem Start, kein Altersflag), Backup-Aussagen, Spendenbitte, Auto-Backup aus.
