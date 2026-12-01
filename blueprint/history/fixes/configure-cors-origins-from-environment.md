# Fix: Configure CORS origins from environment

**Type:** Fix
**Status:** verified
**Branch:** fix/configurable-cors-origins

## The problem

The API currently allows only the hard-coded local frontend origin, so changing
or adding the deployed Netlify frontend requires a code change.

## The fix

Read allowed origins from a comma-separated `CORS_ALLOWED_ORIGINS` environment
variable. Keep `http://localhost:5173` as the local default, trim whitespace
around configured entries, and preserve exact-origin matching, API methods,
headers, and existing authentication rules.

## Build steps

- [x] Make the CORS origin allowlist configurable.
  - **Done when:** the local default works, multiple configured origins are
    accepted, unconfigured origins are rejected, and the behavior is covered by
    focused tests.
- [x] Document the Render environment variable format.
  - **Done when:** the README shows how to set the development and Netlify
    origins as a comma-separated value without committing a site-specific URL.

## Verify

- Run the CORS and security tests in `OrdertakerApplicationTests`.
- Run `./mvnw test`.


<!-- blueprint:completion {"schemaVersion":2,"specBytes":1127,"specSha256":"ce5b66352cc9e6111f67020b4d1cffa4395d0f4d997145127fef034272662d2a","branch":"refs/heads/fix/configurable-cors-origins","head":"b8b7d4b637a5f85e4311de4f0d0affb3bd520f19","baseRef":"refs/heads/main","baseCommit":"6df653735c493f72d4e27d6c77ac9d209246a819","sourceTree":"24c170228054c1c279a2a1ae242f22c5abcc9f4e","landing":"local-merge"} -->

## Independent review

**Status:** passed
**Target commit:** b8b7d4b637a5f85e4311de4f0d0affb3bd520f19
**Base commit:** 6df653735c493f72d4e27d6c77ac9d209246a819
**Base ref:** origin/main
**Spec hash:** ce5b66352cc9e6111f67020b4d1cffa4395d0f4d997145127fef034272662d2a
**Prepared by:** copilot
**Builder model:** unknown (runtime did not expose exact model)
**Requested reviewer:** copilot
**Requested model:** runtime default (exact model not known until reviewer starts)
**Requested execution:** automatic
**Requested at:** 2026-12-01T11:36:56+08:00
**Workflow:** regular
**Check required:** no
**Reviewer adapter:** copilot
**Reviewer model:** unknown (runtime did not expose exact model)
**Reviewer context:** fresh subagent
**Actual execution:** automatic
**Reviewed at:** 2026-12-01T11:41:17+08:00
**Scope:** current
**Lenses:** quality, security, performance, tests
**Verdict:** passed
**Check result:** not-required

### Commands

- JAVA_HOME set to the project JDK 21; ./mvnw test: pass (148 tests, 0 failures, 0 errors, 0 skipped).
- git diff --check origin/main..HEAD: pass.
- git rev-parse HEAD and git merge-base origin/main HEAD: pass; target and merge base match the request.

### Evidence

- Reviewed all five paths in origin/main..b8b7d4b637a5f85e4311de4f0d0affb3bd520f19: README.md, blueprint/context/current-feature.md, SecurityConfiguration.java, application.yaml, and CorsAllowedOriginsTests.java.
- The configuration keeps the localhost default, splits and trims configured origins, filters blank entries, and retains exact-origin matching, API route scope, methods, headers, and security rules.
- MockMvc tests cover a trimmed configured Netlify origin and rejection of an unlisted origin; existing OrdertakerApplicationTests cover the localhost default, allowed bearer/content-type headers, unlisted-origin rejection, and unauthenticated protected requests.
- The full test suite passed. No skipped, focused, or placeholder tests were observed.
- Target HEAD, origin/main merge base, and the active-spec SHA-256 matched the pending request. Working tree differed from target only in the two permitted evidence files.

### Findings

- None

### Remaining risk

- The runtime did not expose an exact reviewer model identifier through current-session metadata or session usage; recorded unknown rather than guessing.
- No live-browser or deployed-origin CORS check was run; Check was not required, and no server was started.
- No dedicated lint, security-scanner, or performance-profiling command is configured; no such signal was available.
