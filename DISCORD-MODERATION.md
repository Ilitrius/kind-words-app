# Discord: moderation rules, reply templates, AutoMod (internal, for `#internal`)

## Moderation rules

**Levels**
1. Note: friendly, public or by DM. For small issues (off-topic, wrong channel).
2. Warning: by DM, log it in #mod-log. For repeated or clear violations.
3. Mute (timeout 1 hour to 7 days): for arguments, spam, after a warning.
4. Ban: for hate, harassment, illegal content, doxxing, tobacco promotion towards minors, repeated spam.
Serious violations may go straight to level 3 or 4.

**Always delete at once**
1. Private data (names, addresses, email, save files, health data). Tell the author by DM.
2. Illegal content, pirated copies, cheats that harm others.
3. Foreign server invites and advertising.

**RPCT channels (18+)**
1. No encouragement to smoke, no buying tips, no advertising.
2. Someone who is clearly under 18: remove the role, explain kindly, do not discuss.
3. Hints of addiction: name a help service (BZgA smoke-free hotline 0800 8 31 31 31, Germany only), do not counsel.
4. Hints of acute distress (suicidal thoughts): name the emergency number 112 or the German crisis line (Telefonseelsorge 0800 111 0 111), do not counsel yourself.

**Principles**
1. Ask first, judge second. Stay calm, do not argue in public.
2. Same rules for everyone, testers and regulars included.
3. Log every warning, mute and ban in #mod-log with date, user and reason.
4. When in doubt, do not ban, get a second opinion from the team.
5. For threats or crimes: report to Discord (Trust & Safety), do not investigate yourself.
6. Criticism of the apps is allowed and wanted. Do not delete it.
7. Only name a contact for appeals if the address may be public (see the imprint).

## Reply templates

```
**Wrong channel**
Hi! This fits better in #<channel>. I will move it there so it does not get lost. 🙂

**Warning**
Hello <name>, your post in #<channel> breaks rule <no.> ("<short title>"). Please keep this in mind. Next time we will have to mute you. Questions? Reply here by DM. – Team RP Dev Apps

**Mute**
You have been muted for <duration> because of rule <no.>. After that you can post again. We would be happy to see you back, friendly as ever.

**Ban**
You have been removed from the server because of <reason / rule <no.>>. To appeal, write to <contact>.

**Private data removed**
I removed your post because it contained private data. Please do not post that publicly, everyone can see it. Feel free to describe the problem without details. Thanks!

**Bug confirmed**
Thanks for the report! 🐞 I could reproduce it and noted it. Tag: `confirmed`. We will let you know when it is fixed.

**Bug: need more info**
Thanks! To reproduce it we would need: app version, device/Android version and the exact steps. A template is at the top of the channel.

**Bug fixed**
Fixed in version <x.y.z>. The update arrives via Google Play. Thanks for reporting! ✅ Tag: `fixed (version)`.

**Bug: cannot reproduce**
We could not reproduce this so far. If it happens again, please tell us what you did right before. Tag: `cannot reproduce`.

**Idea accepted**
Good idea, thanks! 💡 It is on our list. Tag: `planned`. We cannot give a date yet, you will see it in #releases.

**Idea later**
Thanks for the idea! We like it, but it does not fit the plan right now. We keep it as `later`. Feel free to vote with 👍.

**Idea declined**
Thanks for your suggestion! Unfortunately we will not build it because <reason, e.g. privacy / effort / does not fit the app>. Tag: `not planned`. We keep reading everything.

**Feedback**
Thanks for your feedback! 🙏 We read everything and will take it into the next planning.
```

## AutoMod (Server Settings → Safety Setup → AutoMod)

Limits: up to 6 keyword rules, 1 spam, 1 mention-spam and 1 profile rule.
First set every rule to "alert to #mod-log" only, watch for a week, then switch to Block. Exempt: Moderator, Admin.

1. **Preset lists:** profanity, sexual content, slurs. Block, alert.
2. **Invite links:** `discord.gg/*`, `discord.com/invite/*`, `discordapp.com/invite/*`; allowed: `discord.gg/BeCMZsvv9V`. Block, alert, timeout 10 min.
3. **Scams/short links:** `*free nitro*`, `*gratis nitro*`, `*steamcommunity.com/gift*`, `*bit.ly/*`, `*tinyurl.com/*`, `*t.me/*`. Block, alert, timeout 1 h.
4. **Private data (regex):** email `[\w.+-]+@[\w-]+\.[\w.-]+`, phone `\+?\d[\d\s/\-()]{8,}\d`. Block, alert, message "Please do not post private data. See #rules, point 4." Also exempt: `#internal`. Careful: the phone regex hits game numbers in `#rpg-*` (e.g. gold `1 234 567 890`); watch or exempt there.
5. **RPCT protection (only `#rpct-*`):** `*zigaretten kaufen*`, `*tabak kaufen*`, `*zigaretten günstig*`, `*buy cigarettes*`, `*cheap cigarettes*`, `*vape shop*`, `*shisha*`. Block, alert. Only a start, extend with real cases.
6. **Spam:** rule "Suspected spam". Block, alert.
7. **Mention spam:** limit 5. Block, timeout 1 h, alert.
8. **Profiles:** `*discord.gg*`, `*nitro*`, `*admin*`, `*moderator*`, `*rpdev*`. Block the user until the name is changed, alert.

Other settings: verification Medium; explicit content filter for all members; raid protection on; block `@everyone`/`@here` for members.
Webhooks (release posts) bypass AutoMod, so keep the webhook URL secret.
