# Discord: templates for forums, feedback and releases

Post guidelines of forum channels are limited to 1024 characters.

## Bug report (`#kw-bugs`, `#rpg-bugs`, `#rpct-bugs`)

```
🐞 Report a bug

Copy the template into your post and fill it in:

**App and version:** (Settings/Options → About, e.g. 0.1.0-rc30)
**Device and Android version:** (e.g. Pixel 7, Android 15)
**What happened?**
**What did you expect?**
**How to reproduce:**
1.
2.
3.
**Does it always happen?** ☐ always ☐ sometimes ☐ once
**Screenshot or video:** (optional)

Important:
1. One bug per post
2. Please search first whether it is already reported and comment there
3. Do not post private data (names, email, entries, save files)
```

Addition for `#rpg-bugs` only:
```
**Hero level and zone:** (e.g. level 340, zone 22)
**Rebirths and rank:** (if relevant)
```
Do not post save files; offer a private way if needed.

Addition for `#rpct-bugs` only: "Please do not post entries, amounts or notes from your log. Only describe what the app does."

Forum tags: `new`, `confirmed`, `in progress`, `fixed (version)`, `cannot reproduce`, `not a bug`
Note: check where the version is shown in Kind Words and RPCT before entering this text. If it is not visible: "Play Store → My apps → version".

## Ideas (`#kw-ideas`, `#rpg-ideas`, `#rpct-ideas`)

```
💡 Submit an idea

Copy the template into your post and fill it in:

**Idea in one sentence:**
**What problem does it solve?** (What annoys you today, what is missing?)
**How do you picture it?** (A sketch, example or screenshot is welcome)
**How important is it to you?** ☐ nice to have ☐ important ☐ essential

Important:
1. One idea per post
2. Please search first whether it exists and vote there with 👍
3. We cannot build everything, but we read everything and will answer with a status
4. Do not post private data
```

Addition for `#rpg-ideas` only:
```
**Area:** ☐ Combat ☐ Monsters/zones ☐ Items/shop ☐ Ranks/rebirth ☐ Look/sound ☐ Other
```
For balance ideas, name the level and zone where you notice it.

Addition for `#rpct-ideas` only: "Please do not post entries or personal numbers from your log. Only describe the feature."

Forum tags: `new`, `under review`, `planned`, `in progress`, `shipped (version)`, `later`, `not planned`
Sort the post list by "Most reactions" to see the most wanted ideas first.

## Feedback (pinned in `#kw-feedback`, `#rpg-feedback`, `#rpct-feedback`)

```
💬 Your feedback counts

Just start writing. If you like, this outline helps:

**What do you like?** 👍
**What bothers you or is missing?** 👎
**How do you use the app?** (daily, now and then, to test it)
**Overall impression:** ⭐ 1 to 5

Good to know:
1. Please report bugs in the bug channel and ideas in the ideas channel
2. Be specific: "the font is too small" helps more than "it looks bad"
3. Criticism is welcome, please stay friendly
4. Do not post private data
5. Like the app? A rating on the Play Store helps us a lot 🙏
```

Addition `#kw-feedback`: "**Sentence quality:** How do you find the sentences? Too sugary, fitting, too plain? Post sentence suggestions in #kw-sentences."
Addition `#rpg-feedback`: "**Progress:** (level and zone) · **Pace:** ☐ too slow ☐ fine ☐ too fast · **Balance:** gold, loot, fights, what feels unfair?"
Addition `#rpct-feedback`: "Please do not post entries, amounts or health data from your log. Only describe how the app helps you or what is missing."

Note: never ask for 5 stars on the Play Store (Play policy: honest ratings only).

## Release announcement (`#releases`)

Post with `tools/discord-release.sh <App> <Version> <notes.de.txt> <notes.en.txt> --send`, or by hand:

```
# 🚀 <App> <Version>

**New**
• <item>

**Improved**
• <item>

**Fixed**
• <item>

📲 Update via Google Play. Found a bug? Post it in #<app>-bugs.
💡 Ideas? Head to #<app>-ideas.
```
