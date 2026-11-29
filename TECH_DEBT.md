# Tech Debt

Things to clean up or learn more about. Roughly ordered by value within each section.
Size: **S** = minutes, **M** = an evening, **L** = a weekend.

## Data layer (Exposed)

- [x] **Stop using entities outside transactions** (M)
  Repositories return DAO entities (`City`, `CoffeeShop`, `Score`), and the routes then open their own `transaction { }` to read references (`toScoreResponse`, `toCoffeeShopResponse` in `routes/CoffeeShopRoutes.kt`).
  *Why:* reading a `referencedOn` property outside a transaction throws `No transaction in context`, and the blocking `transaction { }` calls run on Ktor's request threads.
  *Idea:* convert to the `@Serializable` response classes inside `dbQuery` so entities never leave the repository and routes don't import Exposed at all.

- [x] **Avoid N+1 queries** (S–M)
  `toScoreResponse` runs 2 extra queries per score (user, coffee shop) just to get IDs; `findByCityWithScores` runs one query per coffee shop.
  *Idea:* read ID columns directly (`score.readValues[Scores.userID]`), add `referrersOn` reverse relations, and/or eager-load with `.with(...)`.

- [ ] **Make deletes atomic** (S–M)
  `CityService.deleteCity` and `CoffeeShopService.deleteCoffeeShop` delete children in separate transactions, so a failure halfway leaves partial data. Repository `delete()` functions also find in one transaction and delete in another.
  *Idea:* `reference(..., onDelete = ReferenceOption.CASCADE)` on `CoffeeShops.cityID` and `Scores.coffeeShopID`, and do find + delete in one `dbQuery`. Needs a DB reset (`data/`) since the schema changes.

- [ ] **Remove nested transactions in seeding** (S)
  `Database.kt` opens `transaction { }` inside the outer `transaction { }` for coffee shops and scores. Not needed.

- [ ] **Use kotlinx `LocalDate` end to end** (S–M)
  Currently: `java.time.LocalDate` in the DB, converted to kotlinx for responses, plus a custom `utils/LocalDateSerializer` for requests.
  *Idea:* `exposed-kotlin-datetime` module, then drop the serializer and conversions.

- [ ] **Schema migrations** (M, only matters before a real deployment)
  `SchemaUtils.create` is fine for dev H2 but won't evolve an existing schema.
  *Options:* Exposed's `exposed-migration` modules, or Flyway.

- [ ] **Production DB path is unfinished** (S)
  `DatabaseFactory.hikari()` uses the MySQL driver, which isn't a dependency, and `init()` defaults to `isDevelopment = true` with nothing wiring it to config.

## Build

- [ ] **Gradle `by project` delegates are deprecated** (S)
  Deprecated in Gradle 9.6, removed in Gradle 10. Lines like `val exposed_version: String by project` in `build.gradle.kts`.
  *Idea:* `project.property("exposed_version") as String`, or move to a version catalog (`gradle/libs.versions.toml`), which is the modern Gradle way.

- [ ] **Duplicate Netty dependency** (S)
  `ktor-server-netty` is declared twice in `build.gradle.kts` (with and without a version).

- [ ] **Compiler warning** (S)
  `services/CoffeeShopService.kt:37`: `?: emptyList()` is unreachable; `findByCoffeeShop` never returns null.

## Code organization

- [ ] **Inconsistent packages** (S–M)
  Mix of `com.lccuellar.*`, bare `routes`/`services`/`utils`, and no package at all (`JWTConfig.kt`, `Database.kt`, `repositories/DatabaseUtils.kt`). Pick `com.lccuellar.*` everywhere.

- [ ] **Unused code and config** (S)
  - `Cities.NewCity` resource in `routes/CityRoutes.kt` is never routed.
  - `jwt:` block in `application.yaml` is never read (either delete it or have `JWTConfig` read from it).
  - Many unused imports in `HTTP.kt`.
  - `allowMethod(HttpMethod.Put)` in CORS, but no route uses PUT.

## Config & security

- [ ] **JWT placeholders** (S)
  `ISSUER = "your-app"` / `AUDIENCE = "your-app-users"` in `JWTConfig.kt`. Set real values, and set `JWT_SECRET` before deploying anywhere.

- [ ] **CORS is wide open** (S, before deploying)
  `anyHost()` with `allowCredentials = true`. Restrict to the frontend's origin once it has one.

## Testing

- [ ] **Route tests** (M)
  Only one test exists (`GET /` → 200). Add `testApplication` tests for login, CRUD on each resource, auth required (401), and the score/coffee-shop 404 check. Probably needs a separate in-memory H2 DB for tests.

## Done

- [x] BCrypt password hashing (`at.favre.lib:bcrypt`)
- [x] CORS allows `PATCH`
- [x] JWT secret read from `JWT_SECRET` env var with dev fallback
- [x] Score update/delete validate the score belongs to the coffee shop in the URL (404)
- [x] `ScoreRepository.update` overwrote `notes` with `scoreType`
- [x] Upgrade to Gradle 9.9.1, Kotlin 2.4.21, Ktor 3.6.1, Exposed 1.6.1
