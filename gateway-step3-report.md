# Gateway – Phase 6, Step 3 verification report

Run on 2026-12-24, 23:22–23:53 IST, on the local machine. Secrets came from the git-ignored `.shopstream.env`. That file has no `INTERNAL_API_KEY`, so, as you agreed, I generated one random key for this run. It was held only in a shell variable and given to inventory, cart and order. No password, key or token value appears in this report.

The only file changed is `gateway-service/src/main/resources/application.yaml`, which now holds exactly the file you gave (SHA-256 `fdadc7d7…4a52d92`; `cmp` against a saved copy: identical). `./mvnw package` in gateway-service: exit 0.

## 1. Contract paths (inventory, cart, order)

All of these match the controllers in the code as well; there are no undocumented endpoints.

| Service | Method | Path | Security in contract |
|---|---|---|---|
| inventory (8082) | GET | `/inventory/{productId}` | public (`security: []`) |
| | PUT | `/inventory/{productId}` | Bearer token |
| | POST | `/inventory/{productId}/reserve` | `X-Internal-Key` (service-to-service) |
| | POST | `/inventory/{productId}/release` | `X-Internal-Key` (service-to-service) |
| cart (8083) | GET | `/carts/me` | Bearer token |
| | DELETE | `/carts/me` | Bearer token |
| | PUT | `/carts/me/items/{productId}` | Bearer token |
| | DELETE | `/carts/me/items/{productId}` | Bearer token |
| | GET | `/internal/carts/{userId}` | `X-Internal-Key` |
| | DELETE | `/internal/carts/{userId}` | `X-Internal-Key` |
| order (8084) | POST | `/orders` | Bearer token |
| | GET | `/orders` | Bearer token |
| | GET | `/orders/{orderId}` | Bearer token |

**Can any other inventory path match `/inventory/{productId}`?** No. `{productId}` captures exactly one path segment. `/inventory/1/reserve` and `/inventory/1/release` have two segments after `/inventory`, so the pattern does not match them. They are also POST, which neither inventory route allows. H7 confirmed this live. The only other thing the pattern matches is a single segment such as `/inventory/reserve`, but only for GET or PUT, which inventory-service would treat as a product id. For POST, H7 shows a 404.

## 2. Checks

| ID | Expected | Actual | Result |
|---|---|---|---|
| H1 | Through the gateway, with `USER_SERVICE_URL=http://localhost:9999` (fake service `nc -l 9999`): `X-Internal-Key` absent; `Authorization` and `X-Test` present | Raw request at nc: no `X-Internal-Key`; `Authorization` present and byte-identical to what was sent; `X-Test: hello-h1` present | PASS |
| H2 | Filter removed from `user-auth` only: header present | Raw request at nc contains `X-Internal-Key: abc`. Filter then restored; file identical to the given version (`cmp` OK, same SHA-256, 8 filters) | PASS |
| H3 | `GET /categories`: 200, same body as direct 8080 | 200 both; 5 categories; bodies identical | PASS |
| H4 | `POST /products` without a token: 401 from product-service | 401 with body `{…,"code":"UNAUTHORIZED","message":"Authentication required","path":"/products","fieldErrors":{}}`. That is product-service's `ApiError` shape; the gateway's own errors have no `code` | PASS |
| H5 | `PATCH /products/1`: 404 from the gateway | 404 `{"timestamp":…,"status":404,"error":"Not Found","path":"/products/1"}`, the gateway's default error shape | PASS |
| H6 | `GET /inventory/1`: same as direct 8082 | 200 both, `{"productId":1,"availableQuantity":20,"reservedQuantity":0}`, identical | PASS |
| H7 | `POST /inventory/1/reserve` and `POST /inventory/reserve`: 404 from the gateway | Both 404 with the gateway's default shape, even with `X-Internal-Key: abc` sent | PASS |
| H8 | `GET /carts/me` with a valid token: same as direct 8083 | 200 both, `{"userId":…,"items":[],"totalQuantity":0}`, identical | PASS |
| H9 | `GET /orders` without a token: 401; with one: same as direct 8084 | 401 (order-service `ApiError`, `code: UNAUTHORIZED`); with the token, 200 both, empty page, identical | PASS |
| H10 | No expected result was given. The config has no route for these paths, so a gateway 404 is what it implies | `/payments`: 404; `/internal/carts/1`: 404; `/v3/api-docs`: 404. All in the gateway's default shape. For reference, direct `8081/v3/api-docs` gives 200 and direct `8083/internal/carts/1` without a key gives 401 | Recorded (consistent with the config) |

### H1 raw request received by `nc -l 9999` (Authorization masked)

```
POST /auth/login HTTP/1.1
Connection: Upgrade, HTTP2-Settings
Host: localhost:9999
HTTP2-Settings: AAEAAEAAAAIAAAAAAAMAAAAAAAQBAAAAAAUAAEAAAAYABgAA
Transfer-encoding: chunked
Upgrade: h2c
Accept: */*
Accept-Encoding: gzip
Accept-Encoding: deflate
Authorization: <masked>
Content-Type: application/json;charset=UTF-8
User-Agent: curl/8.7.1
X-Test: hello-h1
```

The request sent by curl to 8090 carried `X-Internal-Key: abc`, `X-Test: hello-h1` and a fake `Authorization: Bearer h1-fake-…` value. H2's raw request was identical, except that it also had `X-Internal-Key: abc` (between `User-Agent` and `X-Test`).

## 3. Surprises and observations

1. **The gateway tries HTTP/2 upstream.** Its HTTP client sends `Connection: Upgrade, HTTP2-Settings` and `Upgrade: h2c` on every forwarded request. The real services accepted this fine (H3–H9), but it is worth knowing when reading downstream logs or putting a proxy in between.
2. **The request is rewritten in small ways on the way through:**
   - `Host` becomes the downstream host (`localhost:9999`), not `localhost:8090`.
   - The body is sent with `Transfer-encoding: chunked` rather than `Content-Length`.
   - `Content-Type` gains `;charset=UTF-8`.
   - `Accept-Encoding` is split into two header lines.
   - No `X-Forwarded-*` headers are added, so downstream services cannot see the original client address or host.
3. **nc showed only the headers.** No request body appeared before nc was stopped. The fake service never answered, so the gateway returned **500** to curl. That matches the Step 2 finding: an unreachable or silent downstream service gives 500, not 502 or 504.
4. **PATCH answers differ between direct and gateway.** Direct `PATCH :8080/products/1` without a token gives 401, because product-service's security runs before method matching. Through the gateway it gives 404, because no route allows PATCH. Neither is wrong, but clients see different codes depending on the path they take.
5. **`/carts/me/**` also matches plain `/carts/me`** (H8), and `/categories/**` matches plain `/categories` (H3). `**` matches zero or more segments.
6. **`user-users` exposes every `/users/**` path**, including the contract's `GET /users` (the list of all users). The gateway leaves access control for it to user-service. Not tested here.
7. **Public docs are no longer reachable through the gateway.** `/v3/api-docs` and Swagger UI on each service are not routed; this matches the config (H10).
8. **Leftover data:** test user `gw-step3-944915460@example.com` now exists in `user_db`. Whether `GET /carts/me` (H8) also stored an empty cart for it in cart-service's database was not checked. No product, inventory or order data changed. H4, H5 and H7 were rejected before reaching any handler, or reached none.
9. **Process trees:** each `./mvnw spring-boot:run` produced three processes: a shell, Maven, and the forked application. All were stopped by pid. Ports 8080–8084, 8090 and 9999 were confirmed free afterwards.
   - Services: app 36236/36257/36252/36256/36262, Maven 35610/35615/35619/35612/35621, shells 35608/35611/35614/35617/35620.
   - Gateway runs: 36360/36483, 36535/36658, 36709/36832.
10. **Git history moved** since the Step 2 report: commit `a6e538e feat(gateway): intial` now contains gateway-service, so only `application.yaml` shows as modified.

## 4. Final `git status --short`

```
 M gateway-service/src/main/resources/application.yaml
?? gateway-step3-report.md
```
