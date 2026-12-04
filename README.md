# shopping-cart — Spring Boot (Java 8) demo

A small e-commerce backend: **5 services**, **6 JPA entities**, REST API, H2 in-memory database, sample data and tests.

| | |
|---|---|
| Java | 8 (compiles with `--release 8` on newer JDKs too) |
| Framework | Spring Boot 2.7.18 (the last line that supports Java 8) |
| Persistence | Spring Data JPA + Hibernate, H2 in-memory |
| Build | Maven |

## Structure

```
src/main/java/com/demo/shop
├── ShoppingCartApplication.java
├── entity/       Category, Product, Customer, Order, OrderItem, Payment (+ BaseEntity, enums)
├── repository/   Spring Data JPA repositories, one per entity
├── service/      CategoryService, ProductService, CustomerService, OrderService, PaymentService
├── controller/   REST controllers for the 5 services
├── dto/          CreateOrderRequest, PaymentRequest
├── exception/    ResourceNotFound / Business exceptions + global JSON error handler
└── config/       DataSeeder (sample categories, products, customers)
```

### Entities and relationships

- **Category** 1 — * **Product**
- **Customer** 1 — * **Order**
- **Order** 1 — * **OrderItem** * — 1 **Product**
- **Order** 1 — 1 **Payment**

### Services

| Service | What it does |
|---|---|
| `CategoryService` | CRUD; blocks deleting a category that still has products |
| `ProductService` | CRUD, search by name/category, low-stock report, stock reserve/release |
| `CustomerService` | Register (unique email), lookup, update, delete |
| `OrderService` | Place order (checks stock, computes total), status transitions, cancel (restocks) |
| `PaymentService` | Simulated payment (order → PAID), refund (order → CANCELLED) |

## Java 8 → 25 migration test cases

`com.demo.shop.legacy` and `scripts/run-legacy.sh` contain code that compiles and runs on Java 8 and breaks on Java 25. It covers syntax, removed JDK APIs, runtime-only failures, deprecations and JVM flags. See [MIGRATION_CATALOG.md](MIGRATION_CATALOG.md) for every case and its expected fix. To re-check against real JDKs:

```bash
JAVA8_HOME=/path/to/jdk8 JAVA25_HOME=/path/to/jdk25 scripts/verify-legacy.sh
```

## Build and run

```bash
mvn clean package          # compiles and runs the tests
mvn spring-boot:run        # or: java -jar target/shopping-cart-1.0.0-SNAPSHOT.jar
```

App: http://localhost:8080 · H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:shoppingcartdb`, user `sa`, no password) · Health: http://localhost:8080/actuator/health

## Try it

```bash
curl localhost:8080/api/products
curl localhost:8080/api/customers

# place an order for customer 1
curl -X POST localhost:8080/api/orders -H 'Content-Type: application/json' \
  -d '{"customerId":1,"items":[{"productId":1,"quantity":2},{"productId":3,"quantity":1}]}'

# pay for it
curl -X POST localhost:8080/api/payments -H 'Content-Type: application/json' \
  -d '{"orderId":1,"method":"card"}'

# move it along
curl -X PATCH 'localhost:8080/api/orders/1/status?status=SHIPPED'

# refund a payment (cancels the order and restocks)
curl -X POST localhost:8080/api/payments/1/refund
```

## Endpoints

| Method | Path |
|---|---|
| GET/POST | `/api/categories` |
| GET/PUT/DELETE | `/api/categories/{id}` |
| GET/POST | `/api/products` (`?name=`, `?categoryId=`; POST takes `?categoryId=`) |
| GET | `/api/products/low-stock?threshold=10` |
| GET/PUT/DELETE | `/api/products/{id}` |
| GET/POST | `/api/customers` (`?email=`) |
| GET/PUT/DELETE | `/api/customers/{id}` |
| GET | `/api/customers/{id}/orders` |
| GET/POST | `/api/orders` |
| GET | `/api/orders/{id}` |
| PATCH | `/api/orders/{id}/status?status=PAID\|SHIPPED\|DELIVERED` |
| POST | `/api/orders/{id}/cancel` |
| GET/POST | `/api/payments` (`?orderId=`) |
| GET | `/api/payments/{id}` |
| POST | `/api/payments/{id}/refund` |
