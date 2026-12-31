# HUD Speed

Native Android app (Kotlin, Jetpack Compose) that shows speed and elevation. It works fully offline.

## GitHub workflow

Use the `gh` CLI. Follow these steps for every feature or fix:

1. **Issue:** Create a GitHub issue describing the work and what "done" means. One feature or fix per issue.
2. **Branch:** Update `main`, then create a branch from it named `<issue-number>-<short-description>`, for example `12-windshield-mode`.
3. **Commit:** Commit only to that branch, in small commits with clear messages. Push the branch as you go.
4. **Finish:** The feature is done when it meets the issue, the unit tests pass and the debug APK builds.
5. **Pull request:** Only then open a pull request into `main`. Put `Closes #<issue-number>` in the description, with a short summary and how it was tested.
6. **Merge:** Stop after opening the pull request. Merge it only when I ask you to, using a merge commit.

Never commit or push directly to `main`, and never force-push. The one exception is the first commit that sets up an empty repository.

## No Claude attribution

Nothing on GitHub should credit or mention Claude, Anthropic or AI assistance as an author. This covers commits, branch names, issues, pull requests and comments.

- No `Co-Authored-By` lines for Claude.
- No "Generated with Claude Code" text, session links or robot emoji.
- Commit with my existing git name and email. If they are not set, ask me. Never make them up.

## Time estimates

Before starting each task, tell me:

- **Task time:** roughly how long it will take you, as a range. Base this on your own working speed plus downloads, builds and tests, not on how long a human developer would need.
- **Away time:** how long I can be away from my computer before you next need me, and what you will need me for, such as a permission approval, a `sudo` command, a question or a phone test.

Ask your questions and request any approvals you can foresee before I leave, so the work doesn't stall. If you can't predict when you will need me, say so instead of guessing. If an estimate changes a lot, give me an updated one.

## Coding conventions

- Code should usually explain itself through clear names and small, simple functions.
- Keep comments sparse. Add one only when it is necessary, such as to explain why something is done a certain way when the code can't show it.
- Do not write comments that restate what the code does.

## Never commit

- Signing keys (`*.jks`, `*.keystore`), passwords or tokens
- `local.properties`, build output or APK files

Set up `.gitignore` for these before the first commit.
