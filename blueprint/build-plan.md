# Build Plan

Implemented functionality is checked based on the current codebase and project
documentation. The selected future roadmap items remain unchecked.

## Your features

- [x] 1. **Customer and restaurant-owner accounts** - registration, login,
  password hashing, JWT authentication, and role-based access.
- [x] 2. **Restaurant and menu discovery** - public restaurant listing, search,
  profile, and menu browsing.
- [x] 3. **Profiles and restaurant administration** - customer and owner profile
  updates, restaurant soft deletion, admin reactivation, and hard deletion.
- [x] 4. **Customer cart management** - active-cart creation, retrieval,
  replacement, and clearing.
- [x] 5. **Checkout and customer orders** - transactional checkout, server-side
  totals, price snapshots, order history, and eligible cancellation.
- [x] 6. **Restaurant order fulfillment** - ownership-checked order access,
  allowed status transitions, and optimistic locking.
- [x] 7. **Persistence and schema evolution** - JPA entities, PostgreSQL
  persistence, and versioned Flyway migrations.
- [x] 8. **API validation and documentation** - request validation, centralized
  error responses, and OpenAPI/Swagger documentation.
- [ ] 9. **Expand account lifecycle administration**
  - [x] 9a. **Admin account directory and status management** - list and inspect
    customer and restaurant-owner accounts, and activate or deactivate them.
  - [ ] 9b. **Permanently delete customer and restaurant-owner accounts** -
    permanently remove accounts under an explicit related-data retention policy.
- [ ] 10. **Paginate and filter menus and orders** - add pagination, filtering,
  and sorting for menu and order listings.
