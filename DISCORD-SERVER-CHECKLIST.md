# Discord server: setup checklist

One server for all apps (Kind Words, Idle RPG, RPCT). Server language: English. Invite link: https://discord.gg/BeCMZsvv9V
The webhook URL (`DISCORD_WEBHOOK_URL`) never goes into a repository.

## Phase 1: Basics
1. [ ] Server name, icon and banner
2. [ ] Categories: START, ANNOUNCEMENTS, KIND WORDS, IDLE RPG, RPCT, COMMUNITY, TEAM
3. [ ] Enable Community mode (needs `#rules` and an updates channel: choose `#rules` and `#news`)
4. [ ] Create channels: `-bugs` and `-ideas` as **Forum**, `#releases` as **Announcement** channel

## Phase 2: Roles and permissions
1. [ ] Roles: Admin, Moderator, Tester, Member, Kind Words, Idle RPG, RPCT
2. [ ] `@everyone`: no `@everyone` pings, no invites, read-only in `#welcome`, `#rules`, `#releases`
3. [ ] App channels (`#kw-*`, `#rpg-*`, `#rpct-*`) visible only to the matching role
4. [ ] `TEAM` only for Moderator/Admin, `#tester-builds` also for Tester
5. [ ] Check moderator rights (manage messages, timeout)

## Phase 3: Texts
1. [ ] `#welcome`, `#rules` (pin), `#choose-roles`: see DISCORD-WELCOME-RULES.md and DISCORD-ROLES-ONBOARDING.md
2. [ ] Channel topics: DISCORD-CHANNEL-TOPICS.md
3. [ ] Post guidelines and tags in the bug and ideas forums: DISCORD-TEMPLATES.md
4. [ ] Feedback templates in `#kw-feedback`, `#rpg-feedback`, `#rpct-feedback` (pin)
5. [ ] Moderation rules and reply templates in `#internal`: DISCORD-MODERATION.md

## Phase 4: Safety
1. [ ] Verification level: Medium
2. [ ] Rules screening on join
3. [ ] AutoMod rules, first only "alert to `#mod-log`"
4. [ ] Explicit content filter: all members
5. [ ] Two-factor requirement for moderators
6. [ ] Appoint a second admin or moderator

## Phase 5: Onboarding
1. [ ] Enter the questions (apps, news, reason)
2. [ ] Set default channels
3. [ ] Assign a role per answer, RPCT with 18+ note
4. [ ] Join with a second account and check what a new member sees

## Phase 6: Link and webhook
1. [ ] Invite link never expires, unlimited uses
2. [ ] Create a webhook for `#releases`, set `DISCORD_WEBHOOK_URL`, dry run with `tools/discord-release.sh`
3. [ ] Publish a first post in `#releases` and `#news`

## Phase 7: Before the app release
1. [ ] Phases 1 to 6 done and tested with a second account
2. [ ] Privacy pages (GitHub Pages) with the Discord notice published; RPCT: original is the website repo `Ilitrius/rpct-privacy`
3. [ ] Play Console: store texts with Discord link, check the Data safety form
4. [ ] Build the new app versions (lint, tests) and upload
   (Idle RPG 0.1.0-rc30, Kind Words 1.3.1 build 28, RPCT 1.3.1 build 5)
5. [ ] Release post with `tools/discord-release.sh ... --send`

## Phase 8: Operation
1. [ ] Review AutoMod alerts for a week, fix false alarms, then switch to Block
2. [ ] Answer every bug and idea post with a tag and a short reply
3. [ ] Every two weeks: tidy tags, announce fixed and shipped items in `#releases`
4. [ ] After 1 to 2 months: review the structure, merge empty channels

## Notes
1. The link only appears in the apps and the store with the next release. Finish the server first.
2. RPCT is 18+: no private health data, no tobacco promotion.
