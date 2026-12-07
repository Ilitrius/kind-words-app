# Produkt-Briefing: Kind Words

## Zweck
Die App schlägt nette Worte oder kleine, liebevolle Sätze vor, die man seinem Partner / seiner Partnerin persönlich sagt oder per Messenger schickt. Außerdem erinnert sie – zufällig oder nach Einstellung – am Tag daran, es zu tun.

## Funktionen (MVP; Stand 1.3.0 siehe „Seit dem MVP“)
1. **Vorschlag des Tages / Zufallsvorschlag:** ein Satz groß dargestellt, „Neuer Vorschlag“-Button, Filter nach Kategorie.
2. **Teilen:** Satz per Android-Share-Dialog in jeden Messenger schicken (keine eigene Messenger-Anbindung, keine Berechtigung nötig); Kopieren in die Zwischenablage.
3. **Favoriten** speichern.
4. **Eigene Sätze** hinzufügen, bearbeiten, löschen (Datenbank ist editierbar).
5. **Erinnerungen:** Modus *Zufällig* (z. B. 1–3× pro Tag innerhalb eines Zeitfensters) oder *Feste Uhrzeiten* (Wochentage wählbar); Benachrichtigung zeigt direkt einen Vorschlag mit Aktion „Teilen“. Berechtigung `POST_NOTIFICATIONS` (Android 13+) wird erst bei Aktivierung erfragt.
6. **Sprachen:** UI und Inhalte Deutsch + Englisch (Sprache folgt dem System, per-App-Sprache einstellbar). Architektur erlaubt weitere Sprachen.

## Datenbank der Texte
- Lokal: Room/SQLite. Erststart-Befüllung aus `app/src/main/assets/messages/messages_<lang>.json`.
- Tabelle `messages`: `id` (String, stabil), `language`, `category`, `text`, `source` (`BUNDLED` | `USER`), `favorite`, `hidden`, `updatedAt`.
- Gebündelte Texte werden bei App-Updates per `id` aktualisiert/ergänzt (Content-Version), Nutzertexte (`USER`) und Favoriten bleiben unangetastet.
- Nachladen neuer Sätze: umgesetzt über Supabase (nur lesen, höchstens 1 Abruf pro 24 h, gebündelte Assets bleiben Erststart und Rückfall; siehe `PLAN-SUPABASE.md`, Datenschutz 5c).
- **UI-Texte** bleiben in `strings.xml`; die Nettigkeiten sind **Inhalte** und liegen in der Datenbank.

## JSON-Format der Inhalte
```json
{ "language": "de", "version": 1,
  "messages": [ { "id": "de-love-001", "category": "love", "text": "…" } ] }
```
Kategorien: `love`, `appreciation`, `morning`, `goodnight`, `encouragement`, `missyou`, `compliment`, `humor`, `thanks`, `apology`, dazu `emoji` und `ascii` (Emoji- bzw. Textsymbol-Sätze); eigene Sätze haben `custom`. Content-Version 11 mit je 1250 Sätzen in `de` und `en`.
Regeln für Texte: kurz (max. ~160 Zeichen, WhatsApp-tauglich), geschlechtsneutral (kein „mein Schatz/Held“ ohne Alternative), keine Namen, keine Floskeln aus Massenzitaten mit Urheberrecht, authentisch statt wörtlich übersetzt, kein Kitsch-Overload, Mischung aus ernst und humorvoll.

## Seit dem MVP (Stand 1.3.0, Build 27)
- **Kiko-Mini-Modus:** Maskottchen-Gecko mit 8 Stufen (bis 450 XP). XP durch Teilen/Kopieren, Favorit, Öffnen über Erinnerung und etwas Offline-Zeit; Serien-Bonus nach 5 Tagen in Folge (ein Gnadentag je Serie), Anzeige als Flamme. Alles lokal; nur die XP stehen in der Sicherung (`docs/MASKOTTCHEN.md`).
- **Startbildschirm-Widget** „Nettes Wort des Tages“ in drei Größen (Neu, Teilen, Favorit; zeigt Kiko, Stufe und Serie).
- **Vorlesen** (mitgelieferte Aufnahmen für einen Teil der Sätze, sonst lokale Gerätestimme) und optionale **Übersetzung** (Google ML Kit, nur nach Einwilligung).
- **Lernen auf dem Gerät** (Vorschlagsgewichte), „Diesen Satz vorschlagen“ per Mail, Bewerten/Feedback, Onboarding, JSON-Export/Import, Update-Hinweis über Google Play, Spendenbitte (jeder 4. Start).
- **Werbung:** AdMob-Banner nur auf Home und Favoriten, Einwilligung über Google UMP (EWR/UK/CH).

## Datenschutz (Ist-Stand)
Kein Konto, kein eigenes Tracking, Sätze/Favoriten/Einstellungen bleiben lokal. Internetzugriff für: AdMob (Einwilligung), Abruf neuer Sätze (Supabase, nur lesen), optionale Übersetzungsmodelle (ML Kit, Einwilligung). Berechtigungen: `INTERNET`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` (plus vom SDK/WorkManager mitgebrachte, siehe Datenschutz Abschnitt 4). Teilen läuft über den Android-Share-Dialog (Nutzer wählt Ziel). Maßgeblich: `datenschutz.html` / `privacy-policy.html`.

## Entschieden (vorher offen)
- Monetarisierung: kostenlos mit AdMob-Banner plus freiwilliger Spenden-Link.
- Zielgruppe: ab 13 Jahren (Risiko DSGVO-Einwilligungsalter 16 siehe `APP-PLAN.md` Abschnitt 9).
- Design: festes Marken-Theme (Rose/Orange), bewusst kein Dynamic Color.
