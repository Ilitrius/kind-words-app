# Kind Words: Werbematerial (Google Ads, App-Installation)

Stand 2026-11-29. Alle Bilder und das Video sind KI-erzeugt bzw. aus App-Screenshots gebaut. Wo Google es verlangt, als KI-Inhalt kennzeichnen.

## Inhalt
| Ordner | Inhalt |
|---|---|
| `images/` | 5 Motive in je 3 Formaten: `-191x1` (1,91:1, 1402×734), `-1x1` (1122×1122), `-4x5` (898×1122). Motive: `bild2-nachricht` (Frau auf dem Sofa), `bild6-kueche` (Paar in der Küche), `bild-balkon-zwei-maenner`, `bild-aelteres-paar`, `bild-zwei-frauen` |
| `images/source/` | Originale (1.webp bis 5.webp, 1402×1122), aus denen zugeschnitten wurde |
| `video/` | Video 1 "Der Satz, der fehlt": `kindwords-video1-de-final.mp4`, `-en-final.mp4` (9:16, 1080×1920, 15 s, mit Ton), Untertitel `untertitel-video1-de.srt` / `-en.srt`, Endkarte `endkarte-aelteres-paar-de/en-1080x1920.png`, Bauskript `build_video.py` |
| `logo-rpdev911/` | Logo und Favicons von rpdev911 (2:1, auch 320×160), PNG und SVG |

## Bauskript (`video/build_video.py`)
Aufruf `python3 build_video.py de|en`. Braucht Python mit Pillow und numpy sowie `ffmpeg`. Die Pfade am Anfang des Skripts (`SP`, `SHOTS`) zeigen auf die Umgebung, in der es entstand: `SHOTS` = `store/graphics/screenshots` dieses Repos, `SP` = Ordner mit `images/1..5.webp` (hier `store/ads/images/source`) und `scratchpad/video/endkarte-…png` (hier `store/ads/video`). Vor dem Lauf anpassen. Der Ton (Musik, Klicks, Ping) wird im Skript selbst erzeugt, daher keine Lizenzfragen.

## Texte (App-Installationskampagne: bis 5 Überschriften à 30, 5 Beschreibungen à 90 Zeichen)
**DE Überschriften:** Nette Worte für deinen Partner · Sag es liebevoll · Liebe Sätze zum Teilen · Kind Words: Liebe Worte · Erinnerung an liebe Worte
**DE Beschreibungen:**
- Sag es liebevoll: Kind Words schlägt dir nette Sätze vor und erinnert dich daran.
- Kleine Sätze, große Wirkung. Kind Words schlägt dir liebe Worte für deinen Partner vor.
- Liebe Worte für deinen Partner. Mit Erinnerungen und Widget. Kind Words für Android.
- Teile liebe Sätze mit einem Tipp, per Messenger oder persönlich. Mit Widget und Favoriten.
- Eigene Sätze schreiben, Favoriten speichern, Erinnerungen setzen. Kind Words für Android.

**EN Headlines:** Kind words for your partner · Say something sweet today · Share loving messages · Kind Words: Love Messages · Gentle reminders to be kind
**EN Descriptions:**
- Say something sweet today. Kind Words suggests loving messages and gentle reminders.
- Kind words for your partner: share sweet messages, get reminders and a widget. Android.
- Share loving messages with one tap, in any messenger. Includes a home screen widget.
- Write your own messages, save favorites and set reminders. Kind Words for Android.
- Small words, big effect. Kind Words suggests loving messages for your partner.

Bewusst ohne "kostenlos" und "ohne Werbung" (die App zeigt AdMob-Werbung) und ohne Superlative.

## Bild-Prompts (ChatGPT, englisch; Android-Handy ohne Logo, kein Text im Bild)
Grundmuster: *"[Szene], candid lifestyle photography, shallow depth of field, natural skin texture, realistic hands with five fingers. The phone is a generic Android smartphone with a plain back, no brand logo, no Apple-style triple-lens camera module; screen turned away. No text, no letters, no logos, no watermark."* Formatzusatz: Querformat `Wide image, 16:9, subject on the left, empty space on the right` (danach auf 1,91:1 schneiden), Quadrat `Square image, 1:1`, Hochformat `Portrait image, 4:5, faces in the upper third`.
Szenen: Frau auf dem Sofa im Morgenlicht; Paar in heller Küche (eine Person liest am Handy, die andere macht Toast); Mann am Fenster; Frau im Herbstpark; zwei Frauen in der Stadt; zwei Männer auf dem Balkon; älteres Paar am Frühstückstisch.

## Prüfliste vor dem Hochladen
- Hände, Gesichter, Zähne ohne Fehler; kein lesbarer Text (Etiketten, Zeitung); Handy wirkt wie Android ohne Logo
- Video: 9:16, 15 s, Untertitel passen; Teilen-Dialog im Screenshot ist englisch (System), bei Bedarf deutschen Screenshot nachziehen
- KI-Kennzeichnung, wo Google sie verlangt
- Deeplink Play Store: `market://details?id=app.rpkindwords` bzw. `https://play.google.com/store/apps/details?id=app.rpkindwords`
