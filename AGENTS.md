# Instructions for AI Coding Agents

## What this is

OrderTaker is a Java 25 LTS REST API for local restaurant pickup ordering. Customers
can discover menus, manage a cart, and place orders; restaurant owners manage
their profile, menu, and incoming orders. The project is also maintained as a
portfolio and capstone-ready backend.

## Project documentation

- [Project and capstone documentation](docs/PROJECT_DOCUMENTATION.md)
- [Architecture and codebase map](docs/CODEBASE_MAP.md)
- [API contract](docs/API.md)
- [Database schema](docs/DATABASE_SCHEMA.md)
- [Testing strategy](docs/TESTING.md)
- [Roadmap and known gaps](docs/ROADMAP.md)

## Blueprint workflow

The AI Blueprint is a portable workflow layer for this existing application,
not an app scaffolder. The workflow skills and project context are checked into
`.agents/skills/` and `blueprint/` so they are available to contributors after
cloning the repository. Do not run a framework scaffolder in this repository.

Use the project overview as the concise product source of truth. Read
`blueprint/context/coding-standards.md` before changing code and
`blueprint/context/current-feature.md` for the active work item. The project and
build plans are user-owned; regenerate the overview with `/overview` after
material plan changes.

The normal feature loop is `/feature` -> `/implement` -> `/check` ->
`/audit current` -> `/complete`. Review and approve the feature spec before
implementation. Other project skills are available under `.agents/skills/`,
including `adopt`, `audit`, `blueprint-doctor`, `blueprint-status`, `brief`,
`check`, `ci`, `complete`, `debug`, `discovery`, `explore`, `feature`, `fix`,
`implement`, `onboard`, `overview`, `prototype`, and `tests`. `autopilot` and
`continuous` are explicit opt-in workflows.

- Keep one active work item per checkout.
- Create a branch for each feature or fix using the prefixes in
  `blueprint/config.json` and the work item's lowercase kebab-case title.
- Do not commit without approval. Run the documented test command for
  logic-bearing changes and before completion.
- Do not edit `blueprint/.state/run.json` directly; workflow skills manage this
  generated activity state.

## Engineering approach

Build for established requirements, not hypothetical scale, threats, or future
flexibility. Reuse existing code, the standard library, native platform
features, and installed dependencies before adding machinery.

- Unknown scale defaults to the smaller reversible design. Do not infer
  enterprise, multi-tenant, hostile-user, or compliance requirements.
- Derive trust and data-integrity boundaries from actual reachability, including
  untrusted input, authentication, ownership, persisted data, and destructive
  operations.
- Ask only when an unknown materially changes behavior, architecture, persisted
  data, interoperability, a real security boundary, or cost.
- Simplicity does not remove real validation, data-loss prevention, explicit
  security requirements, or configured tests.

## Coding conventions

- Use Java 25 LTS, Spring MVC, and the existing layered structure:
  controllers handle HTTP concerns, services coordinate workflows, repositories
  handle persistence, and entities own domain rules where appropriate.
- Keep REST routes under `/api/v1`; use request/response DTOs and Jakarta
  validation at the API boundary.
- Use MapStruct for entity/DTO conversions and follow existing Lombok and
  constructor-injection patterns.
- Derive customer and restaurant ownership from the authenticated principal.
- Make schema changes with a new Flyway migration under
  `src/main/resources/db/migration/`.
- Place tests under the matching package in
  `src/test/java/com/rvmc/ordertaker/`.
- Follow surrounding formatting and naming: lowercase packages, PascalCase Java
  types, and camelCase methods and fields.

## Testing

The project has an established JUnit 5 test suite using Mockito, MockMvc, and
H2-backed Spring tests. Run tests for logic-bearing changes and before
completion. Use a Java 25 LTS JDK as shown in the Test command below.

## Commands

- Run application:
  `./mvnw spring-boot:run`
- Build/package:
  `./mvnw package`
- Test:
  `./mvnw test`
- Lint: No lint command is configured.
- Verify: No combined verification command is configured.
