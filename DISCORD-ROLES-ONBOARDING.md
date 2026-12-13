# Discord: roles text and onboarding

Paste into Discord. Onboarding: Server Settings → Onboarding.

## #choose-roles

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
3. The channels of an app become visible once you pick its role
4. RPCT is for people aged 18 and over. With the role you confirm that you are an adult
```

## Onboarding

Limits: question and answer title max. 50 characters each, description max. 100. All questions **optional**. Questions 1 and 2 multiple choice, question 3 single choice.

### Question 1: Apps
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

### Question 2: News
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

### Question 3: Reason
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

## Setup
1. Default channels for everyone: `#welcome`, `#rules`, `#choose-roles`, `#releases`, `#general`, `#help`
2. App channels (`#kw-*`, `#rpg-*`, `#rpct-*`) private for the matching role; visible after question 1
3. Do not offer the Tester role in onboarding, assign it by hand
4. RPCT answer: put the 18+ note in the answer description too
5. Finally test with a second account what a new member sees
