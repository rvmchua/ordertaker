# Feature: Admin account directory and status management

**From build-plan:** feature 9a
**Build attempt:** 1
**Branch:** feature/admin-account-directory-and-status-management
**Status:** verified

## Goal

Let administrators inspect customer and restaurant-owner accounts and activate
or deactivate them, while preserving the existing restaurant soft-delete
workflow and the agreed login behavior.

This work item also includes the Java 25 LTS project runtime update and the
checked-in Blueprint workflow overlay currently present in the working tree, as
approved by the user during completion.

## In scope

- Add admin-only account list and detail endpoints for customer and
  restaurant-owner accounts.
- Return only the agreed account summary fields: user ID, username, email,
  role, status, and customer or restaurant display name.
- Add admin-only deactivation and reactivation actions for both account types.
- Reject future login attempts for inactive customer and restaurant-owner
  accounts using the existing invalid-credentials response.
- Update the API documentation and add focused service, controller, and
  authentication tests.
- Move the Maven and Docker build/runtime configuration and project runtime
  documentation to Java 25 LTS.
- Check in the Blueprint workflow configuration, project context, and Copilot
  skill adapter files.

## Out of scope

- Permanently deleting accounts or deciding retention for associated orders,
  carts, menus, or other records. That is feature 9b.
- Managing administrator accounts.
- Password reset, credential changes, token revocation, or invalidating
  already-issued JWTs.
- Addresses or credentials in account-directory responses.
- Pagination, filtering, or search for the account directory.
- Database schema changes; existing profile status fields are sufficient.
- Changes to the supported account behavior beyond the admin lifecycle
  operations above.

## Build loop

- Review cadence is feature-level: review the completed implementation packet
  after all steps.
- Checkpoint commits are disabled. Do not create per-step commits; `/complete`
  owns the final feature commit.
- No `Verify` command is configured. Run the documented Maven test command
  during implementation and before completion.

## Build steps

- [x] 1. Add the admin account directory and detail endpoints.
  - Return customer and restaurant-owner accounts using `userId`, `username`,
    `email`, `role`, derived `status`, and `displayName`. Exclude addresses and
    credentials. The list response is an array; detail lookup uses `userId`.
  - **Done when:** `GET /api/v1/admin/accounts` returns the agreed summaries and
    `GET /api/v1/admin/accounts/{userId}` returns one summary; unsupported or
    missing accounts return 404, non-admin requests are denied, and tests prove
    addresses and credentials are not exposed.
- [x] 2. Add admin account deactivation and reactivation.
  - Use `PATCH /api/v1/admin/accounts/{userId}/deactivate` and
    `PATCH /api/v1/admin/accounts/{userId}/reactivate`. Customer status uses
    `Customer.isActive`; restaurant-owner status uses `Restaurant.isActive`.
    Deactivating an owner hides the restaurant from public listings. Preserve
    `Restaurant.toDelete`; the account reactivation action must not restore a
    soft-deleted restaurant.
  - **Done when:** admin actions update and return the account status, a
    soft-deleted restaurant remains deleted and cannot be reactivated through
    the account action (409 Conflict), and tests cover both account types and
    public restaurant visibility.
- [x] 3. Enforce inactive-account login behavior and document the contract.
  - Reject future logins for inactive customer and restaurant-owner accounts
    with the existing generic 401 invalid-credentials response. Already-issued
    JWTs remain usable until their configured expiry; do not add token
    revocation or status checks to the JWT filter.
  - **Done when:** active accounts can log in, inactive accounts receive the
    same 401 response as invalid credentials, existing tokens remain accepted
    until expiry, and `docs/API.md` documents the admin routes and status
    behavior. Focused authentication and API tests pass.
- [x] 4. Upgrade the project runtime configuration and documentation to Java 25
  LTS.
  - Align the Maven compiler target, Docker build/runtime images, README, and
    project and testing documentation.
  - **Done when:** the project consistently targets Java 25 LTS and the full
    Maven test suite passes with Java 25-targeted compilation.
- [x] 5. Add the checked-in Blueprint workflow overlay for this repository.
  - Include the Copilot skill adapter, workflow configuration, project plans,
    and project-specific context files present in the working tree.
  - **Done when:** the repository contains the configured workflow files and
    the adapter manifest identifies the installed Copilot adapter.

## Files / areas

- `src/main/java/com/rvmc/ordertaker/controller/AdminController.java`
- New cross-account admin workflow in
  `src/main/java/com/rvmc/ordertaker/service/AdminAccountService.java`
- `src/main/java/com/rvmc/ordertaker/service/AuthService.java`
- `pom.xml`, `Dockerfile`, `README.md`, and project/testing documentation for
  the Java 25 LTS update
- `AGENTS.md`, `.agents/skills/`, and `blueprint/` for the workflow overlay
- New account summary and status types under
  `src/main/java/com/rvmc/ordertaker/dto/`
- `src/main/java/com/rvmc/ordertaker/repository/CustomerRepository.java`
- `src/main/java/com/rvmc/ordertaker/repository/RestaurantRepository.java`
- `src/main/java/com/rvmc/ordertaker/repository/UserRepository.java`
- Existing admin, customer, restaurant, and authentication tests under
  `src/test/java/com/rvmc/ordertaker/`
- `docs/API.md`

`SecurityConfiguration` already protects `/api/v1/admin/**` with `ROLE_ADMIN`;
preserve and verify that boundary rather than adding a parallel rule.

## Data / contracts

- Account identity is `User.userId` (`Long`); supported roles are `CUSTOMER`
  and `RESTAURANT`.
- The response summary contains `userId`, `username`, `email`, `role`, `status`,
  and `displayName` (`customerName` or `restaurantName`). Never include
  addresses or `passwordHash`.
- `userId` is a JSON number; `username`, `email`, and `displayName` are strings.
  Serialize `role` and `status` as uppercase enum names. List includes active,
  inactive, and soft-deleted customer/restaurant-owner accounts; detail and
  status actions return one summary.
- Derive status without adding persisted fields: customers are `ACTIVE` when
  `isActive` is true and `INACTIVE` otherwise; restaurant owners are
  `SOFT_DELETED` when `toDelete` is true, otherwise `ACTIVE` when `isActive` is
  true and `INACTIVE` otherwise.
- Reactivating a customer sets `Customer.isActive=true`. Reactivating a
  restaurant owner sets `Restaurant.isActive=true` only when `toDelete` is
  false. A soft-deleted restaurant remains handled by the existing
  `/api/v1/admin/restaurants/{restaurantId}/reactivate` operation.
- Deactivating a customer sets `Customer.isActive=false`. Deactivating a
  restaurant owner sets `Restaurant.isActive=false` and leaves `toDelete`
  unchanged, which removes it from public listings.
- Inactive accounts cannot obtain new tokens. Existing JWTs are not revoked and
  remain valid until their configured expiration.
- Use the existing 404, 401, 403, and 409 response conventions; do not return
  success-shaped placeholders for incomplete account/profile data.

## Testing

Use the existing JUnit 5, Mockito, MockMvc, and H2-backed Spring test patterns.
Cover both account roles, admin authorization, safe response fields, status
transitions, soft-delete preservation, public listing, inactive login, and
continued acceptance of already-issued tokens. Update tests alongside each
behavioral step.

Run:

```sh
./mvnw test
```

## Notes for the AI

- Keep account administration behind the existing `ROLE_ADMIN` boundary.
- Do not merge account reactivation with restaurant soft-delete reactivation.
- The new service coordinates customer and restaurant-owner administration; keep
  HTTP mapping in the controller and login checks in `AuthService`.
- Use `AdminAccountStatus` as a response-only enum; do not persist a second
  status field.
- Feature 9b remains a separate future feature because deletion can cascade
  through order and profile data and needs an explicit retention decision.


<!-- blueprint:completion {"schemaVersion":2,"specBytes":8485,"specSha256":"587c3ba472b02ec7020778c331b2d4f95b28278eb25d37d93398b7aed419acbf","branch":"refs/heads/feature/admin-account-directory-and-status-management","head":"8156f9ffa29aafc5833d6a90634db596d6fff923","baseRef":"refs/heads/main","baseCommit":"4065791d323f2dede9bfad44612428a9e7ccb37e","sourceTree":"286f726f949dc3a9eb132873c0f40591a2202f9a","landing":"local-merge","absentOptional":[]} -->

## Independent review

**Status:** passed
**Target commit:** 8156f9ffa29aafc5833d6a90634db596d6fff923
**Base commit:** 4065791d323f2dede9bfad44612428a9e7ccb37e
**Base ref:** main
**Spec hash:** 587c3ba472b02ec7020778c331b2d4f95b28278eb25d37d93398b7aed419acbf
**Prepared by:** copilot
**Builder model:** unknown (runtime did not expose exact model)
**Requested reviewer:** copilot
**Requested model:** runtime default (exact model not known until reviewer starts)
**Requested execution:** automatic
**Requested at:** 2026-12-01T13:39:03+08:00
**Workflow:** regular
**Check required:** no

## Handoff

Review the active spec and the complete `main..8156f9ffa29aafc5833d6a90634db596d6fff923` delta in a fresh
session or isolated subagent without the builder conversation. Run all Audit lenses from scratch.
Run Check when required above. Do not edit product code, accept findings, or
reuse the existing findings as the review scope.

**Reviewer adapter:** copilot
**Reviewer model:** mai-code-2-flash
**Reviewer context:** fresh subagent
**Actual execution:** automatic
**Reviewed at:** 2026-12-01T13:40:20+08:00
**Scope:** current
**Lenses:** quality, security, performance, tests
**Verdict:** passed
**Check result:** not-required

## Commands

- `git rev-parse HEAD && git merge-base main HEAD && sha256sum blueprint/context/current-feature.md`: pass
- `git diff --name-status 4065791d323f2dede9bfad44612428a9e7ccb37e..HEAD` plus working-tree parity check: pass
- `./mvnw test`: pass, 167 tests, 0 failures, 0 errors, 0 skipped

## Evidence

- Verified HEAD `8156f9ffa29aafc5833d6a90634db596d6fff923`, merge base `4065791d323f2dede9bfad44612428a9e7ccb37e`, base ref `main`, and spec SHA-256 `587c3ba472b02ec7020778c331b2d4f95b28278eb25d37d93398b7aed419acbf`.
- Reviewed the complete committed delta and reachable account, authentication, restaurant visibility, security, documentation, runtime, and test code.
- The implementation uses the existing `/api/v1/admin/**` `ROLE_ADMIN` boundary and does not expose private account fields or alter existing-JWT filtering.
- Local session usage metadata identifies the isolated reviewer model as `mai-code-2-flash`.

## Findings

- `F-01`, `F-02`

## Remaining risk

- F-01: `blueprint/project-plan.md:66-67` still describes a Java 21 Docker deployment while the implementation and feature target Java 25.
- F-02: the existing-token integration test does not prove a pre-deactivation token can still use a permitted customer or restaurant endpoint.

## Findings

No findings were resolved. Open findings F-01 and F-02 remain in the live ledger.

## Try it now

Run or do:

With the API and database running, and a valid existing administrator JWT available as `ADMIN_TOKEN`, run:

`curl -i -H "Authorization: Bearer $ADMIN_TOKEN" http://localhost:8080/api/v1/admin/accounts`

Expected:

`200 OK` with an array of account summaries containing only `userId`, `username`, `email`, `role`, `status`, and `displayName`; no address or credential fields.

This proves:

The admin-only account directory returns the documented safe summaries.

Prerequisite: the project does not document seed administrator credentials, so use an administrator account and token already provisioned for your environment.
