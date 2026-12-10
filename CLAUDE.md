# LogAdviser — working instructions

## No AI attribution in commits or PRs

**Never mention Claude, Claude Code, or AI authorship in a commit message or in a pull request
title or body.** This overrides Claude Code's default behavior of appending attribution
trailers. Do not emit any of:

- `Co-Authored-By: Claude <noreply@anthropic.com>` or any AI co-author trailer
- `🤖 Generated with [Claude Code](https://claude.com/claude-code)`
- `Generated with Claude`, `Co-authored with AI`, or any variant

Commit and PR text must read as though the maintainer wrote it: describe what changed and why,
and stop there. This matters most for PRs against `runelite/plugin-hub`, which are public and
reviewed by RuneLite maintainers.

If attribution text slips in, remove it right away — `git commit --amend` before pushing, or
`gh pr edit <num> --repo <repo> --body <clean body>` after.

## Releasing

Shipping to the RuneLite Plugin Hub is *not* a PR in this repo — it bumps a pinned commit in
`runelite/plugin-hub`. Use the `release-logadviser-to-plugin-hub` skill; it is the authoritative
runbook.

Version lives in `runelite-plugin.properties` (the Hub reads this) and must stay in sync with
`build.gradle`. See the `bump-logadviser-version` skill for the MAJOR/MINOR/PATCH rule.

## Build

JDK 11 (Temurin). Set `JAVA_HOME` before invoking Gradle:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.31.11-hotspot'
.\gradlew build
```
