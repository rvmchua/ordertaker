# OrderTaker - Project Overview

<!-- blueprint:source-hash b543873728f64a22f58c5620a838c242d70621ceb27e380298e44062ab4da0e9 -->

> Java 25 LTS REST API for local restaurant pickup ordering, maintained as a
> portfolio and capstone-ready backend.

## Problem

OrderTaker supports a pickup-order workflow for local restaurants. Customers
discover menus, manage a cart, and place orders; restaurant owners manage menus
and fulfill incoming orders. The API validates ownership and availability,
calculates checkout prices on the server, and enforces order-state transitions.

## Users

- **Customers** - discover restaurants, manage carts, and place or cancel
  eligible orders.
- **Restaurant owners** - manage restaurant profiles and menus, and advance or
  cancel eligible orders.
- **Backend administrators** - reactivate or delete restaurants.
- **Portfolio and capstone reviewers** - evaluate the backend design and
  implementation.

## Features

1. **Customer and restaurant-owner accounts** - registration, login, password
   hashing, JWT authentication, and role-based access. **Shipped.**
2. **Restaurant and menu discovery** - public restaurant listing, search,
   profiles, and menu browsing. **Shipped.**
3. **Profiles and restaurant administration** - customer and owner profile
   updates, restaurant soft deletion, admin reactivation, and hard deletion.
   **Shipped.**
4. **Customer cart management** - active-cart creation, retrieval, replacement,
   and clearing. **Shipped.**
5. **Checkout and customer orders** - transactional checkout, server-side
   totals, price snapshots, order history, and eligible cancellation.
   **Shipped; headline workflow.**
6. **Restaurant order fulfillment** - ownership-checked order access, allowed
   status transitions, and optimistic locking. **Shipped.**
7. **Persistence and schema evolution** - JPA entities, PostgreSQL persistence,
   and versioned Flyway migrations. **Shipped.**
8. **API validation and documentation** - request validation, centralized error
   responses, and OpenAPI/Swagger documentation. **Shipped.**
9. **Expand account lifecycle administration** - extend admin capabilities
   beyond restaurant operations.
   - **9a. Admin account directory and status management** - list and inspect
     customer and restaurant-owner accounts; activate or deactivate them.
     **Next.**
   - **9b. Permanently delete customer and restaurant-owner accounts** - delete
     accounts under an explicit related-data retention policy. **Planned.**
10. **Paginate and filter menus and orders** - add pagination, filtering, and
    sorting for menu and order listings. **Planned.**

## Data model

The project plan names these data categories but does not define every field.
The fields below summarize the current relational schema and are not a
commitment to additional feature scope.

- **User** - `userId` (`Long`), `username`, `email`, `passwordHash` (`String`),
  `role` (`Role`), and `createdAt` (`ZonedDateTime`). A user may have a customer
  or restaurant profile.
- **Customer** - `customerId` (`Long`), `customerName`, `address1`, and
  `address2` (`String`), `isActive` (`Boolean`), and its `User` relationship.
- **Restaurant** - `restaurantId` (`Long`), `restaurantName`, `address1`, and
  `address2` (`String`), `isActive` and `toDelete` (`Boolean`), and its owner
  `User` relationship.
- **MenuItem** - `menuItemId` (`Long`), `itemName` and `description` (`String`),
  `price` (`BigDecimal`), `isAvailable` and `isDeleted` (`Boolean`), and its
  `Restaurant` relationship.
- **Cart** - `cartId` (`Long`), `isActive` (`Boolean`), its `Customer` and
  `Restaurant`, and a collection of cart items. **CartItem** stores a
  `menuItem` relationship and `quantity` (`Short`).
- **Order** - `orderId` (`Long`), `status` (`OrderStatus`), `totalAmount`
  (`BigDecimal`), `createdAt` (`ZonedDateTime`), `version` (`Long`), and
  `Customer` and `Restaurant` relationships. **OrderItem** stores a `MenuItem`
  relationship, `quantity` (`Short`), and `priceAtOrderTime` (`BigDecimal`).

## Tech stack

- **Java 25 LTS and Spring Boot 4.1.1** - application runtime and framework.
- **Spring MVC, Security, and Data JPA** - REST API, authentication, and
  persistence.
- **PostgreSQL and Flyway** - application database and versioned migrations;
  H2 supports database-backed tests.
- **JJWT** - bearer-token authentication.
- **MapStruct and Lombok** - DTO mapping and established Java boilerplate
  patterns.
- **Maven wrapper, JUnit 5, Mockito, and Spring test support** - build and
  automated tests.
- **Springdoc OpenAPI** - API documentation.
- **Dockerfile** - Java 25 application container.

## Monetization

> TODO: The monetization model is not established; the project is described as
> a portfolio and capstone backend.

## UI/UX

The current deliverable is an API, not a customer-facing web or mobile client.
The API contract is documented in `docs/API.md`, with OpenAPI documentation
provided by Springdoc.

> TODO: Confirm whether a client application is planned and, if so, its target
> platform and desired experience.

## Deployment

The Dockerfile packages a Java 25 application container and exposes port 8080.
The documented database and token environment variables are `POSTGRES_URL`,
`POSTGRES_USER`, `POSTGRES_PASS`, and `JWT_SECRET`. PostgreSQL is the target
database.

> TODO: No deployment host is established. The README describes Docker Compose,
> but no Compose manifest was found in the repository; confirm whether Compose
> deployment is still intended.

`docs/TESTING.md` describes a GitHub Actions test workflow, but no checked-in
`.github/workflows/` file was found. No combined `Verify` command is configured.

## Open questions

- The project plan's feature section describes the MVP, while build-plan items
  9a, 9b, and 10 describe future work not listed there.
- Define account-deletion retention behavior for feature 9b and the supported
  filter and sort fields for feature 10.
- Confirm the monetization, client, and deployment TODOs above.
