# Discord-Server: Checkliste Serverstart

Ein Server für alle Apps (Kind Words, Idle RPG, RPCT). Einladungslink: https://discord.gg/mxK9psn4W
Die Webhook-URL (`DISCORD_WEBHOOK_URL`) gehört nie in ein Repository.

## Phase 1: Grundlagen
1. [ ] Servername, Icon und Banner setzen
2. [ ] Community-Modus aktivieren (braucht Regel- und Updates-Kanal)
3. [ ] Kategorien: START, ANKÜNDIGUNGEN, KIND WORDS, IDLE RPG, RPCT, COMMUNITY, TEAM
4. [ ] Kanäle anlegen; `-bugs` und `-ideen` als Forum, `#releases` als Ankündigungskanal

## Phase 2: Rollen und Rechte
1. [ ] Rollen: Admin, Moderator, Tester, Mitglied, Kind Words, Idle RPG, RPCT
2. [ ] `@everyone`: Ping sperren, Einladungen aus, `#willkommen`/`#regeln`/`#releases` nur lesen
3. [ ] App-Kanäle (`#kw-*`, `#rpg-*`, `#rpct-*`) nur für die jeweilige Rolle sichtbar
4. [ ] `TEAM` nur für Moderator/Admin, `#tester-builds` zusätzlich für Tester
5. [ ] Moderator-Rechte prüfen (Nachrichten verwalten, stummschalten)

## Phase 3: Texte
1. [ ] `#willkommen` (de/en)
2. [ ] `#regeln` (de/en), anpinnen
3. [ ] `#rollen-wählen` (de/en)
4. [ ] Kanalthemen setzen
5. [ ] Beitragsrichtlinien und Tags in Bug- und Ideen-Foren
6. [ ] Feedback-Vorlagen in `#kw-feedback`, `#rpg-feedback`, `#rpct-feedback`, anpinnen
7. [ ] Moderationsregeln und Antwortvorlagen in `#intern`

## Phase 4: Sicherheit
1. [ ] Verifizierung: Mittel
2. [ ] Regel-Screening beim Beitritt
3. [ ] AutoMod-Regeln, zunächst nur Warnung an `#mod-log`
4. [ ] Explizite-Inhalte-Filter: alle Mitglieder
5. [ ] Zwei-Faktor-Pflicht für Moderatoren
6. [ ] Zweiten Admin oder Moderator ernennen

## Phase 5: Onboarding
1. [ ] Fragen eintragen (Apps, Neuigkeiten, Anliegen)
2. [ ] Standardkanäle festlegen
3. [ ] Rolle je Antwort zuordnen, RPCT mit 18+-Hinweis
4. [ ] Mit zweitem Konto beitreten und prüfen, was ein neues Mitglied sieht

## Phase 6: Link und Webhook
1. [ ] Einladungslink prüfen: läuft nicht ab, unbegrenzte Nutzungen
2. [ ] Webhook für `#releases` anlegen, `DISCORD_WEBHOOK_URL` setzen, Trockenlauf mit `tools/discord-release.sh`
3. [ ] Ersten Beitrag in `#releases` und `#news` veröffentlichen

## Phase 7: Vor dem App-Release
1. [ ] Phasen 1 bis 6 erledigt und mit zweitem Konto getestet
2. [ ] Datenschutz-Seiten (GitHub Pages) mit Discord-Hinweis veröffentlichen; RPCT zusätzlich in `Ilitrius/rpct-privacy`
3. [ ] Play Console: Store-Texte mit Discord-Link, Data-Safety-Formular prüfen
4. [ ] Neue App-Versionen bauen (Lint, Tests) und hochladen; Idle RPG: Version erhöhen, falls rc29 schon hochgeladen ist
5. [ ] Release-Ankündigung per `tools/discord-release.sh ... --send`

## Phase 8: Betrieb
1. [ ] Eine Woche AutoMod-Warnungen prüfen, Fehlalarme beheben, dann auf Blockieren umstellen
2. [ ] Jeden Bug- und Ideenbeitrag mit Tag und kurzer Antwort versehen
3. [ ] Alle zwei Wochen Tags aufräumen, Behobenes und Umgesetztes in `#releases` melden
4. [ ] Nach 1 bis 2 Monaten Struktur prüfen, leere Kanäle zusammenlegen

## Hinweise
1. Der Link steht erst mit dem nächsten App-Release in Apps und Store. Server vorher fertig machen.
2. RPCT ist 18+: keine privaten Gesundheitsdaten posten, keine Tabak-Werbung.
