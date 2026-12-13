# Discord: Rollen-Text und Onboarding

Zum Einfügen in Discord. Onboarding: Servereinstellungen → Onboarding.

## #rollen-wählen (Deutsch)

```
# 🎭 Rollen wählen

Wähle die Apps, die dich interessieren. Du bekommst dann Ankündigungen und Updates nur für diese Apps. Ein Klick auf das Symbol gibt dir die Rolle, ein zweiter Klick nimmt sie wieder weg.

**Meine Apps**
1. 💬 **Kind Words**: Neuigkeiten zu den Sätzen und zur App
2. ⚔️ **Idle RPG**: Neuigkeiten zum Spiel, Balance und neue Gebiete
3. 🚬 **RPCT**: Neuigkeiten zum Protokoll (nur für Erwachsene, 18+)

**Tester**
4. 🧪 **Tester**: Du testest neue Versionen vor dem Release? Melde dich bei einem Moderator. Diese Rolle vergeben wir von Hand.

**Hinweise**
1. Du kannst mehrere Apps wählen
2. Die Rollen dienen nur dazu, dich bei Neuigkeiten zu pingen. Du kannst sie jederzeit ändern
3. Ohne Rolle siehst du trotzdem alle Kanäle und kannst überall mitschreiben
4. RPCT ist nur für Personen ab 18. Mit der Rolle bestätigst du, dass du volljährig bist
```

## #choose-roles (English)

```
# 🎭 Choose your roles

Pick the apps you care about. You will get announcements and updates only for those apps. One click on the icon gives you the role, a second click removes it.

**My apps**
1. 💬 **Kind Words**: news about the sentences and the app
2. ⚔️ **Idle RPG**: news about the game, balance and new zones
3. 🚬 **RPCT**: news about the log (adults only, 18+)

**Tester**
4. 🧪 **Tester**: Do you test new versions before release? Ask a moderator. We assign this role by hand.

**Notes**
1. You can pick more than one app
2. Roles only exist so we can ping you about news. You can change them any time
3. Without a role you still see every channel and can write anywhere
4. RPCT is for people aged 18 and over. With the role you confirm that you are an adult
```

Achtung: Die Zeilen "Ohne Rolle siehst du alle Kanäle" gelten nur, wenn die App-Kanäle nicht privat sind. Bei Onboarding mit privaten App-Kanälen den Satz streichen oder anpassen: "Erst mit der Rolle siehst du die Kanäle deiner App."

## Onboarding (Limits: Frage und Antworttitel je max. 50 Zeichen, Beschreibung max. 100)

Alle Fragen **optional**. Frage 1 und 2 Mehrfachauswahl, Frage 3 Einzelauswahl.
Bei gemischtem Server die Frage zweisprachig schreiben (z. B. "Welche Apps nutzt du? / Which apps do you use?").

### Frage 1: Apps

Deutsch
```
Frage: Welche Apps nutzt du?

1. 💬 Kind Words
   Beschreibung: Nette Sätze für jeden Tag
   → Rolle: Kind Words · Kanäle: #kw-feedback, #kw-bugs, #kw-ideen, #kw-sätze
2. ⚔️ Idle RPG
   Beschreibung: Idle-Rollenspiel in Ich-Perspektive
   → Rolle: Idle RPG · Kanäle: #rpg-feedback, #rpg-bugs, #rpg-ideen, #rpg-builds-tipps, #rpg-screenshots
3. 🚬 RPCT (ab 18)
   Beschreibung: Privates Protokoll für Erwachsene. Mit Auswahl bestätigst du: ab 18.
   → Rolle: RPCT · Kanäle: #rpct-feedback, #rpct-bugs, #rpct-ideen
```

English
```
Question: Which apps do you use?

1. 💬 Kind Words
   Description: Kind sentences for every day
   → Role: Kind Words · Channels: #kw-feedback, #kw-bugs, #kw-ideas, #kw-sentences
2. ⚔️ Idle RPG
   Description: First-person idle role-playing game
   → Role: Idle RPG · Channels: #rpg-feedback, #rpg-bugs, #rpg-ideas, #rpg-builds-tips, #rpg-screenshots
3. 🚬 RPCT (18+)
   Description: Private log for adults. By picking it you confirm you are 18+.
   → Role: RPCT · Channels: #rpct-feedback, #rpct-bugs, #rpct-ideas
```

### Frage 2: Neuigkeiten

Deutsch
```
Frage: Worüber möchtest du informiert werden?

1. 🚀 Neue Versionen
   Beschreibung: Release Notes und Updates
   → Kanal: #releases
2. 🗳️ Umfragen und Roadmap
   Beschreibung: Mitentscheiden, was als Nächstes kommt
   → Kanal: #news
3. 💡 Nur lesen, nicht mitreden
   Beschreibung: Ich schaue nur vorbei
   → keine Rolle
```

English
```
Question: What would you like to hear about?

1. 🚀 New versions
   Description: Release notes and updates
   → Channel: #releases
2. 🗳️ Polls and roadmap
   Description: Help decide what comes next
   → Channel: #news
3. 💡 Just reading, not posting
   Description: I am only browsing
   → no role
```

### Frage 3: Anliegen

Deutsch
```
Frage: Was führt dich her?

1. 🐞 Ich habe einen Fehler gefunden
   Beschreibung: Wir zeigen dir die Bug-Kanäle
   → Kanäle: alle -bugs-Kanäle, #hilfe
2. 💭 Ich habe eine Idee
   Beschreibung: Wir zeigen dir die Ideen-Kanäle
   → Kanäle: alle -ideen-Kanäle
3. ❓ Ich brauche Hilfe
   Beschreibung: Allgemeine Fragen zu den Apps
   → Kanal: #hilfe
4. 🧪 Ich möchte testen
   Beschreibung: Melde dich bei einem Moderator, die Rolle vergeben wir von Hand
   → nur Kanal #hilfe, keine Rolle
```

English
```
Question: What brings you here?

1. 🐞 I found a bug
   Description: We show you the bug channels
   → Channels: all -bugs channels, #help
2. 💭 I have an idea
   Description: We show you the idea channels
   → Channels: all -ideas channels
3. ❓ I need help
   Description: General questions about the apps
   → Channel: #help
4. 🧪 I want to test
   Description: Ask a moderator, we assign the role by hand
   → #help only, no role
```

## Einrichtung

1. Standardkanäle für alle: `#willkommen`, `#regeln`, `#rollen-wählen`, `#releases`, `#allgemein`, `#hilfe`
2. App-Kanäle (`#kw-*`, `#rpg-*`, `#rpct-*`) privat für die jeweilige Rolle; sichtbar erst durch Frage 1
3. Rolle Tester nicht über Onboarding anbieten, nur von Hand zuweisen
4. RPCT-Antwort: 18+-Hinweis auch in die Antwortbeschreibung
5. Zum Schluss mit einem zweiten Konto testen, was ein neues Mitglied sieht
