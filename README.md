# EZCart v2 — Full-Stack E-Commerce Platform

EZCart is a runnable portfolio project rebuilt from the original Node/EJS e-commerce app into a modern Spring Boot + PostgreSQL + React stack.

## Stack

- Backend: Spring Boot 3, Java 21 compatible, Spring Security, JWT, JPA/Hibernate
- Database: PostgreSQL with normalized e-commerce schema and seed data
- Frontend: React + Vite
- Payments: Razorpay order creation and webhook endpoint skeleton
- Cloud-ready: AWS SES/SNS notification service placeholders, EC2/RDS/S3-ready config

## Local database

Create the database in pgAdmin or psql:

```sql
CREATE DATABASE ezcart;
```

Then run these files on the `ezcart` database:

```text
backend/database/schema.sql
backend/database/seed.sql
```

Seed logins:

```text
Admin: username admin / password admin123
Customer: username pranav / password password123
Customer: username demo / password password123
```

## Backend setup

```powershell
cd backend
copy .env.example .env
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

The included `mvnw.cmd` will use Maven if installed. If Maven is missing, it downloads a local copy into your user folder.

Backend runs at:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## Frontend setup

```powershell
cd frontend
copy .env.example .env
npm install
npm run dev
```

Frontend runs at:

```text
http://localhost:5173
```

