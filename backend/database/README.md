# EZCart PostgreSQL Database

This folder contains the local PostgreSQL database setup for the modernized EZCart project.

## Files

- `schema.sql` — production-style normalized schema.
- `seed.sql` — dummy users, products, carts, orders, Razorpay-style payment rows, reviews, and audit events.

## Local setup

```bash
createdb ezcart
psql -U postgres -d ezcart -f backend/database/schema.sql
psql -U postgres -d ezcart -f backend/database/seed.sql
```

Then run the Spring Boot backend from `backend/`.

## Demo logins

Admin:

```text
username: admin
password: Admin@123
```

Customer:

```text
username: pranav
password: Customer@123
```

The schema includes the tables used directly by the Spring Boot APIs and additional realistic e-commerce tables such as addresses, carts, product images, payments, transactions, reviews, wishlists, and audit events.
