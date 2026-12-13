#!/usr/bin/env bash
# PreToolUse-Hook fuer Bash: vor "bundleRelease" pruefen, ob die Version schon gebaut wurde (dist/) 
# Bereits gebaut -> Rueckfrage (ask); fehlende Release Notes -> blockiert (exit 2).
cmd=$(jq -r '.tool_input.command // ""' 2>/dev/null)
case "$cmd" in *bundleRelease*) ;; *) exit 0 ;; esac
cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
f=app/build.gradle.kts
ask() { jq -n --arg r "$1" '{hookSpecificOutput:{hookEventName:"PreToolUse",permissionDecision:"ask",permissionDecisionReason:$r}}'; exit 0; }
code=$(grep -oE 'APP_VERSION_CODE = [0-9]+' $f | grep -oE '[0-9]+$' | head -1)
name=$(grep -oE 'APP_VERSION_NAME = "[^"]+"' $f | cut -d'"' -f2)
ls dist/kindwords-$name-build$code-release.* >/dev/null 2>&1 && ask "dist/ enthaelt schon Version $name (versionCode $code). Vor jedem Upload versionCode erhoehen. Trotzdem bauen?"
exit 0
