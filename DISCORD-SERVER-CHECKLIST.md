# Discord server: setup checklist

One server for all apps (Kind Words, Idle RPG, RPCT). Server language: English. Invite link: https://discord.gg/mxK9psn4W
The webhook URL (`DISCORD_WEBHOOK_URL`) never goes into a repository.

## Phase 1: Basics
1. [x] Server name and icon (banner optional, still open)
2. [x] Categories: START, ANNOUNCEMENTS, KIND WORDS, IDLE RPG, RPCT, COMMUNITY, TEAM
3. [x] Enable Community mode (needs `#rules` and an updates channel: choose `#rules` and `#news`)
4. [x] Create channels: `-bugs` and `-ideas` as **Forum**, `#releases` as **Announcement** channel

## Phase 2: Roles and permissions
1. [x] Roles: Moderator, Tester, Member, Kind Words, Idle RPG, RPCT (the owner acts as admin, no separate Admin role)
2. [ ] `@everyone`: read-only in `#welcome`, `#rules`, `#releases` is set; still open by hand: no `@everyone` pings, no invites
3. [x] Final design: only the **RPCT** category is private (role RPCT + Moderator, 18+). Kind Words and Idle RPG channels stay public so that people can look around
4. [x] `TEAM` only for Moderator/Admin, `#tester-builds` also for Tester
5. [x] Check moderator rights (manage messages, timeout)

## Phase 3: Texts
1. [x] `#welcome`, `#rules` (pin), `#choose-roles`: see DISCORD-WELCOME-RULES.md and DISCORD-ROLES-ONBOARDING.md
2. [x] Channel topics: DISCORD-CHANNEL-TOPICS.md
3. [x] Post guidelines and tags in the bug and ideas forums: DISCORD-TEMPLATES.md
4. [ ] Feedback templates in `#kw-feedback`, `#rpg-feedback`, `#rpct-feedback` (pin)
5. [ ] Moderation rules and reply templates in `#internal`: DISCORD-MODERATION.md

## Phase 4: Safety
1. [x] Verification level: Medium
2. [ ] Rules screening on join (Server Settings → Safety Setup, by hand)
3. [ ] AutoMod rules, first only "alert to `#mod-log`"
4. [x] Explicit content filter: all members
5. [ ] Two-factor requirement for moderators
6. [ ] Appoint a second admin or moderator

## Phase 5: Onboarding
1. [x] Enter the questions: only question 1 (apps) is set up; news and reason were left out on purpose
2. [x] Set default channels
3. [x] Assign a role per answer, RPCT with 18+ note
4. [ ] Join with a second account and check what a new member sees (open, needs a second account)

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

## Done by Claude on 2026-12-13
Channels, forums with guidelines and tags, roles, permissions, Community mode, onboarding (question 1), `#releases` as announcement channel, texts in `#welcome`, `#rules` (pinned, ✅), `#choose-roles`. Not done yet: feedback templates (pin), moderation text in `#internal`, AutoMod, webhook. Unused system channel `#moderator-only` still to be decided.

## Notes
1. The link only appears in the apps and the store with the next release. Finish the server first.
2. RPCT is 18+: no private health data, no tobacco promotion.
