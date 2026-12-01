# Project Plan

## 1. Problem - What problem are we solving?

OrderTaker provides a backend workflow for local restaurant pickup ordering.
Customers can discover restaurants and menus, manage a cart, and place orders.
The API validates ownership and menu availability, calculates prices on the
server, and enforces order-state transitions.

The project is also a portfolio and capstone-ready backend demonstrating
practical REST API, security, persistence, and testing patterns.

## 2. Users - Who is this for?

- Customers who want to order pickup from local restaurants.
- Restaurant owners who manage their restaurant profile, menu, and incoming
  orders.
- Backend administrators who perform restaurant reactivation and deletion.
- Developers and reviewers evaluating the project as a portfolio or capstone.

## 3. Features - What does the MVP need?

- Customer and restaurant-owner registration and login with JWT authentication.
- Public restaurant discovery and menu browsing.
- Customer profile and active-cart management.
- Transactional checkout, order history, and eligible customer cancellation.
- Restaurant profile and menu management, including order fulfillment.
- Administrative restaurant reactivation and deletion.
- Persistent order and menu data with ownership, validation, and lifecycle rules.

## 4. Data - What are we storing?

- User identities, credentials (password hashes), and roles.
- Customer and restaurant profiles.
- Restaurant menu items, prices, availability, and deletion state.
- Active carts and their menu-item quantities.
- Orders, order items, price-at-order snapshots, totals, statuses, and timestamps.

## 5. Tech - What stack are we using?

- Java 25 LTS and Spring Boot 4.1.1.
- Spring MVC, Spring Security, Spring Data JPA, and Jakarta validation.
- PostgreSQL with Flyway migrations; H2 for tests.
- JJWT for bearer-token authentication.
- MapStruct and Lombok.
- Maven wrapper, JUnit 5, Mockito, and Spring MVC/JPA test support.
- Springdoc OpenAPI and Swagger UI.
- Dockerfile for a Java 25 runtime container.

## 6. Monetize - How will this make money?

> TODO (confirm): Monetization is not established. The project is documented as
> a portfolio and capstone backend.

## 7. UI/UX - How should this look and feel?

The current project is an API rather than a customer-facing web or mobile
application. Its HTTP contract is documented in `docs/API.md`, with OpenAPI
documentation provided by Springdoc.

> TODO (confirm): If a client application is planned, identify its target
> platform and desired experience.

## 8. Deployment - Where and how will this ship?

The repository includes a Dockerfile that packages the application as a Java
21 container and exposes port 8080. The README documents PostgreSQL settings
(`POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASS`) and `JWT_SECRET`.

> TODO (confirm): No deployment host is established. The README describes
> Docker Compose, but no Compose manifest was found in the current repository.
> Confirm whether Compose deployment is still intended.

`docs/TESTING.md` says a GitHub Actions workflow runs the Maven tests, but no
checked-in `.github/workflows/` file was found.
