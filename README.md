# ShopStream

ShopStream is a small online shop built as Spring Boot microservices. Each service owns one
PostgreSQL database and talks to the others over HTTP. Users register and log in with the User
Service, which issues RS256 JWTs; the other services verify those tokens with the public key.
Service-to-service calls carry a shared internal key instead of a user token.

## Services

| Service | Port | Database | What it does |
|---|---|---|---|
| product-service | 8080 | product_db | Products and categories |
| user-service | 8081 | user_db | Registration, login (issues JWTs), profiles |
| inventory-service | 8082 | inventory_db | Stock levels, reserve and release |
| cart-service | 8083 | cart_db | The logged-in user's cart |
| order-service | 8084 | order_db | Checkout and order history (calls cart, product, inventory, payment) |
| payment-service | 8085 | payment_db | Simulated payments (declines amounts above 100000) |

## Prerequisites

- JDK 21
- PostgreSQL, with a login role and the six databases:

```sql
CREATE ROLE shopstream LOGIN PASSWORD '<choose a password>';
CREATE DATABASE product_db   OWNER shopstream;
CREATE DATABASE user_db      OWNER shopstream;
CREATE DATABASE inventory_db OWNER shopstream;
CREATE DATABASE cart_db      OWNER shopstream;
CREATE DATABASE order_db     OWNER shopstream;
CREATE DATABASE payment_db   OWNER shopstream;
```

- OpenSSL (for the JWT keys)

Maven is not needed: every service has its own Maven wrapper (`./mvnw`).

## JWT keys

```bash
./scripts/generate-jwt-keys.sh
```

This creates `$HOME/.shopstream/jwt-private.pem` (mode 600) and `$HOME/.shopstream/jwt-public.pem`,
refuses to overwrite existing keys, and prints the two paths. Keys never go into the repository.
Only user-service needs the private key; every service needs the public key.

## Environment variables

`.env.example` lists them. Export them in the shell that starts the services (do not commit a `.env`).

| Variable | Needed by | Meaning |
|---|---|---|
| `DB_PASSWORD` | all | Password of the database role. Required, no default |
| `DB_USERNAME` | all | Database role, default `shopstream` |
| `JWT_PRIVATE_KEY_FILE` | user | Path of the PKCS#8 PEM private key |
| `JWT_PUBLIC_KEY_FILE` | all | Path of the X.509 PEM public key |
| `INTERNAL_API_KEY` | inventory, cart, order, payment | Shared key for service-to-service calls, at least 32 characters. Generate one with `openssl rand -base64 36` |
| `SHOW_SQL` | all | `true` to log SQL, default `false` |
| `DDL_AUTO` | all | Hibernate schema mode, default `update` |

A service whose required variable is missing refuses to start and names the variable.

## Running

Start the services in this order: user, product, inventory, cart, payment, order. Order calls the
other four, and every service needs the database.

```bash
cd product-service
./mvnw spring-boot:run
```

## Making an ADMIN

New users always get the USER role. To promote one, update the database directly:

```sql
-- in user_db
UPDATE users SET role = 'ADMIN' WHERE email = 'someone@example.com';
```

The user must log in again to get a token with the new role.

## Contracts

The OpenAPI contracts are the source of truth: change the contract first, then the code.

- `product-service/openapi/product-service.yaml`
- `contracts/user-service.yaml`, `contracts/inventory-service.yaml`, `contracts/cart-service.yaml`,
  `contracts/order-service.yaml`, `contracts/payment-service.yaml`

Every error response has the same `ApiError` shape with a stable `code`.

## Access rules

USER and ADMIN come from the JWT's `role` claim. SERVICE means the `X-Internal-Key` header.
No credential gives 401; a valid credential without the required role gives 403.

| Service | Endpoint | Rule |
|---|---|---|
| user | POST /auth/register, POST /auth/login | public |
| user | GET /users | ADMIN |
| user | GET and PUT /users/me | authenticated |
| product | GET /products, /products/{id}, /categories | public |
| user, product | API docs: /v3/api-docs/**, /swagger-ui/**, /swagger-ui.html | public |
| product | POST, PUT, DELETE /products; POST and DELETE /categories | ADMIN |
| inventory | GET /inventory/{productId} | public |
| inventory | PUT /inventory/{productId} | ADMIN |
| inventory | POST /inventory/{productId}/reserve and /release | SERVICE |
| cart | GET and DELETE /carts/me; PUT and DELETE /carts/me/items/{productId} | authenticated, own cart |
| cart | GET and DELETE /internal/carts/{userId} | SERVICE |
| order | POST /orders, GET /orders, GET /orders/{orderId} | authenticated, own orders only |
| payment | POST /payments, GET /payments/{paymentId} | SERVICE |

The user id is always the token's subject (`sub`), never a value from the path, body or query.
An order that belongs to someone else answers 404.
