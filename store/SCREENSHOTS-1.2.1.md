# Play-Store-Screenshots 1.2.1: Plan (2026-11-29)

Ziel: 8 Telefon-Bilder je Sprache (Play-Maximum), mit Kiko und Widget. Bestehendes Werkzeug: `store/tools/capture_screenshots.py` (Emulator, Aufnahme) und `frame_screenshots.py` (Rahmen und Überschrift, Texte im Block `CAPTIONS`). Die neuen Schlüssel `1b_kiko` und `1c_widget` sind dort schon eingetragen (sie sortieren zwischen `1_home` und `2_emoji`). Die Rohbilder dazu nimmst du von Hand auf und speicherst sie als `store/graphics/screenshots/<de|en>_1b_kiko.png` und `<de|en>_1c_widget.png` (1080×2400). Fehlen sie, überspringt das Rahmen-Skript sie.

## Reihenfolge und Texte
| Nr. | Motiv (was auf dem Bildschirm steht) | Überschrift DE | Überschrift EN |
|---|---|---|---|
| 1 | Startseite mit einem Satz, Kategorie "Liebe" (vorhanden: `1_home`) | Nette Worte,\nein Tipp entfernt | Kind words,\none tap away |
| 2 | Startseite mit der Kiko-Karte, Kiko mittlere Stufe (z. B. Stufe 4 von 8), Fortschrittsbalken sichtbar (neu: `1b_kiko`) | Kiko wächst\nmit dir | Kiko grows\nwith you |
| 3 | Startbildschirm mit breitem Widget (Satz, Kiko, "Stufe 4", Knöpfe Neu, Teilen, Favorit) auf ruhigem Hintergrundbild (neu: `1c_widget`) | Dein Wort des Tages\nim Widget | Kind word of the day\non your home screen |
| 4 | Teilen-Dialog (vorhanden: `3_share`) | In jedem Messenger\nteilen | Share in any\nmessenger |
| 5 | Kategorien, Emoji (vorhanden: `2_emoji`) | 12 Kategorien,\nauch Emoji & Symbole | 12 categories,\nalso emoji & symbols |
| 6 | Favoriten (vorhanden: `4_favorites`) | Behalte deine\nFavoriten | Keep your\nfavorites |
| 7 | Eigene Sätze (vorhanden: `5_mine`) | Schreibe deine\neigenen Worte | Add your\nown words |
| 8 | Erinnerungen in den Einstellungen (vorhanden: `6_settings`) | Sanfte Erinnerungen,\nnach deinem Takt | Gentle reminders,\nyour way |

Neu sind nur Nr. 2 und 3. Die übrigen sechs gibt es schon (`store/graphics/play-screenshots/<de|en>/`), sie rücken in die neue Reihenfolge. Die Startseite (Nr. 1) und die Kiko-Karte lassen sich auch zu einem Bild verbinden, wenn du sieben statt acht willst.

## Aufnahme
- **Kiko-Stufe einstellen:** Kiko wächst durch Teilen, Favoriten und Erinnerungen (pro Tag gedeckelt). Schneller: eine Sicherungsdatei importieren, die `kiko.xp` enthält (Import hebt Kiko nur an, nie zurück). Schwellen: Stufe 1 ab 0 XP, 2 ab 15, 3 ab 40, 4 ab 80, 5 ab 140, 6 ab 220, 7 ab 320, 8 ab 450. Für "Stufe 4" also `kiko.xp` 80 bis 139. Bei Aufnahme auf einem frischen Emulator zuerst importieren.
- **Widget-Bild:** Emulator `Pixel_API35`, ruhiges Hintergrundbild, nur das breite Widget (4x2) groß in der Mitte, wenige oder keine fremden App-Symbole (keine Marken im Bild). Widget einmal "Neu" tippen, bis ein schöner Satz erscheint (Länge passt in 2 Zeilen). Zusätzlich je ein Bild für klein und groß nur für eigene Prüfung.
- **Sprache:** je einmal DE und EN aufnehmen (Systemsprache umstellen, bei Widget und App stimmt dann die Inhaltssprache).
- **Pixel-Format:** wie bisher 1200×2400 gerahmt, PNG oder JPEG unter 8 MB.

## Regeln und Stolperstellen
- Nur echte App-Bildschirme zeigen, keine Funktionen, die es nicht gibt. Keine Bestwerte, Rangangaben, Preise oder Wörter wie "Beste" und "#1".
- Text lesbar, kurz (zwei Zeilen), verdeckt keine Bedienelemente.
- **Kiko-Grafik ist noch Platzhalter:** Die Kiko-Karte in der App ist ein Vektor-Platzhalter, die Widget-Posen sind Platzhalter. Rechte und endgültige Grafik sind offen (TODO Punkt 7). Bilder mit Platzhaltern veralten, wenn die endgültige Grafik kommt. Wer das vermeiden will, wartet mit Nr. 2 und 3 bis dahin oder tauscht sie dann aus.
- Das Onboarding (Kiko-Posen aus den imagine-Bildern) nicht in Store-Bildern zeigen, solange die Bildrechte nicht geklärt sind (TODO Punkt 7).
- Hinweis KI-Inhalte: Wo Play fragt, die Angabe zu KI-erzeugten Bildern prüfen (TODO Punkt 8).
- Für Tablet und Foldable (Pixel Fold) gilt weiter `store/README.md`. Das Widget-Bild nur für das Telefon nötig.
