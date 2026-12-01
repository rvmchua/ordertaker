# Coding Standards

These conventions reflect the existing Java and Spring codebase.

## Java and Spring

- Use Java 25 LTS and the Maven wrapper.
- Keep HTTP mapping and request validation in Spring MVC controllers. Delegate
  workflows to services and persistence operations to Spring Data repositories.
- Keep domain invariants and order-state rules with the relevant entities or
  enums when that is the existing pattern.
- Use request and response DTOs at the API boundary, with Jakarta validation
  for request constraints.
- Use MapStruct for entity/DTO conversions and constructor injection through
  Lombok `@RequiredArgsConstructor` where appropriate.
- Use domain exceptions and the centralized exception handler for deliberate
  API error responses.
- Derive customer and restaurant ownership from the authenticated principal;
  verify ownership for protected operations.

## File Organization and Naming

- Production code lives under `src/main/java/com/rvmc/ordertaker/`, grouped by
  `controller/`, `service/`, `repository/`, `entity/`, `dto/`, `mapper/`,
  `security/`, and `exception/`.
- Database migrations live under `src/main/resources/db/migration/`.
- Tests live under the matching package in
  `src/test/java/com/rvmc/ordertaker/`.
- Use lowercase package names, PascalCase Java types, and camelCase methods and
  fields. Keep REST endpoints under `/api/v1`.

## Persistence

- Use Spring Data JPA for persistence and PostgreSQL for the application
  database.
- Make schema changes with a new Flyway migration under
  `src/main/resources/db/migration/`.
- H2 is used for database-backed tests.

## Testing

The project has an established test suite. Use JUnit 5 and Mockito for focused
unit tests, MockMvc and Spring MVC test slices for HTTP behavior, and H2-backed
Spring tests for persistence and integration behavior. Place tests in the
matching package under `src/test/java/`.

The test command is documented in `AGENTS.md` and requires a Java 25 LTS JDK.
Because a `test` command is configured there, tests are a gate for logic-bearing
changes. No browser-test command is currently configured.

When `AGENTS.md` declares a `Verify` command, treat it as the umbrella automated
gate. It combines only checks the project actually has. `/ci` owns Verify and
GitHub workflow setup.

## Code Quality

- Avoid unused imports and variables.
- Keep controllers focused on HTTP concerns and services focused on workflows.
- Follow surrounding formatting and existing package patterns.

## Comments

Write code that explains itself; comment only what the code cannot say.
Over-commenting is a common AI tell, so resist it.

- Comment the **why**, not the **what**. Delete any comment that restates the code.
- No banner/header blocks, section dividers, or step-by-step narration of obvious
  code. A file does not need a comment announcing each region.
- A comment earns its place only when it captures something the code can't: a
  non-obvious decision, a gotcha or workaround, why a value is what it is, or a
  link to a spec or issue.
- Prefer self-documenting names and small functions over explanatory comments.
- Keep doc comments minimal: a one-line purpose on an exported type or function
  is plenty; don't write Javadoc that just repeats the signature.
- When in doubt, leave the comment out.

## Writing

- No em dashes (U+2014) in generated content: docs, comments, commit messages,
  READMEs, specs. They read as AI-generated.
- Use a hyphen for `term - description` separators; rephrase prose with commas,
  parentheses, or a colon. Avoid en dashes and the ellipsis character too.
