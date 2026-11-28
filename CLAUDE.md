# CLAUDE.md

## About this project

A personal coffee shop rating API (Ktor + Exposed + H2). It's a **for-fun learning project**: the point is to have fun and learn the technologies, not to ship fast.

## How AI should be used here

AI assistance in this repo is for **ideation, debugging, and troubleshooting, not for development**.

- Explain, review, diagnose, compare options, and point to docs or the relevant code.
- Show short snippets to illustrate an idea when asked, but don't write or edit project source code. I write the code myself.
- When something is broken, help find the cause and explain the fix. Let me implement it.
- Housekeeping is fine when I ask for it (updating `TECH_DEBT.md`, notes, commits).

## Tech debt

Known tech debt is tracked in [`TECH_DEBT.md`](TECH_DEBT.md).

- Check it before suggesting changes, so suggestions line up with what's already planned.
- When I finish an item, help me mark it done or remove it.
- If you spot new debt while helping, suggest adding it to the list.

## Project decisions (don't flag these as issues)

- **Only 2 users will ever use this app.** Any authenticated user may edit or delete any score; no per-user ownership checks are wanted. The score-belongs-to-coffee-shop check on score routes exists for URL correctness (404), not authorization.
- **H2 file database** (`data/`, gitignored) is the dev database. Delete `data/` to reset; `DatabaseFactory.init()` recreates and seeds it.
- **Typed routes** use Ktor's Resources plugin. Import `io.ktor.server.resources.get/post/patch/delete` explicitly; the plain `io.ktor.server.routing` versions have the same names and conflict.

## Stack

- Kotlin 2.4, Ktor 3.6 (Resources, JWT auth, CORS, kotlinx.serialization), Exposed 1.6 (DAO, JDBC), H2, BCrypt (`at.favre.lib:bcrypt`)
- Gradle 9.9 wrapper; plugin versions live in `gradle.properties` and are applied via `settings.gradle.kts` `pluginManagement`
- Build: `./gradlew build` · Run: `./gradlew run` (port 8080) · Seeded login: `lccuellar` / `password`
- `JWT_SECRET` env var sets the JWT signing secret (falls back to a dev-only value)
