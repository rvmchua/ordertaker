# Findings

> **Generated file.** The findings ledger: review findings raised by `/audit`
> against the work in progress, each with a durable ID, severity (P0-P3), and
> status. `/implement` marks repaired findings `fixed`, a later `/audit` pass
> moves them to `closed`, and `/complete` refuses to land while any P0 or P1
> finding is `open` or `fixed`, then archives resolved findings with the work
> and resets this file.

### F-01 [P2] open - Blueprint project plan still documents Java 21

**File:** blueprint/project-plan.md:66-67
**Found:** 2026-12-01 by /audit (scope: current; lens: quality)
**Why it matters:** The deployment section says the Dockerfile packages a Java 21 application, while the same plan's technology section, the active feature's done-when criteria, `pom.xml`, and the Dockerfile all target Java 25. This gives maintainers and reviewers contradictory runtime requirements.
**Suggested fix:** Update the deployment text to Java 25. None.
**Resolution:**

### F-02 [P2] open - Existing-token acceptance lacks protected-flow integration coverage

**File:** src/test/java/com/rvmc/ordertaker/controller/AdminAccountApiIntegrationTest.java:152-174
**Found:** 2026-12-01 by /audit (scope: current; lens: tests)
**Why it matters:** The inactive-login test confirms new logins are denied and confirms two tokens receive 403 only on the admin routes, but it does not exercise an existing customer or restaurant-owner token on its own protected customer or restaurant flow after deactivation. The spec explicitly requires coverage that already-issued JWTs remain accepted until expiry.
**Suggested fix:** Add integration assertions that the pre-deactivation customer and restaurant-owner tokens still reach their permitted protected endpoints after account status changes, while retaining the existing 401 checks for future logins. None.
**Resolution:**
