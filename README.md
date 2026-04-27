# Spring Boot Hexagonal Modulith Demo

This project is a small shop-ordering API designed to make hexagonal architecture and Spring Modulith boundaries easy to see.

The important rule is: business code stays inside feature modules and does not depend on Spring MVC, Spring Data JPA, H2, or HTTP. Those technologies sit in adapters around each module's application core.

## Architecture

```text
HTTP client
   |
   v
order/adapter or product/adapter
   |
   v
module/application  <--- use cases and ports
   |
   v
module/domain       <--- business model
   |
   v
module/adapter      <--- persistence, web, generated numbers
   |
   v
shared              <--- common value objects and base exceptions
```

## Package Tour

`order`

Order module. Contains order use cases, order domain objects, the order REST controller, order persistence adapters, and the public `order::api` exception surface.

`product`

Product module. Contains product lookup use cases, product domain objects, product REST/persistence adapters, and the public `product::api` catalog interface used by the order module.

`shared`

Open shared module for cross-cutting value objects such as `Money` and common exceptions.

`web`

Global web error handling that depends only on exposed module APIs.

`ModulithStructureTest`

Verifies the module graph with Spring Modulith so accidental dependencies on internal packages fail in the test suite.

## Run It

```bash
mvn spring-boot:run
```

Open the browser UI:

```text
http://localhost:8080
```

The UI can:

- create orders
- show created orders in a table
- fetch an order by id
- cancel an order
- delete an order from the database
- fetch seeded products
- show the latest API response

If port `8080` is already in use, start on another port:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=18080
```

Then open:

```text
http://localhost:18080
```

## API Examples

Create an order:

```bash
curl -i -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerEmail": "learner@example.com",
    "items": [
      {
        "productId": "11111111-1111-1111-1111-111111111111",
        "quantity": 2
      }
    ]
  }'
```

The response includes the generated `id`. Use it to fetch the order:

```bash
curl http://localhost:8080/orders/{id}
```

List created orders:

```bash
curl http://localhost:8080/orders
```

Cancel an order:

```bash
curl -i -X POST http://localhost:8080/orders/{id}/cancel
```

This keeps the order in the database and changes its status to `CANCELLED`.

Delete an order:

```bash
curl -i -X DELETE http://localhost:8080/orders/{id}
```

This removes the order from the database. A later `GET /orders/{id}` returns `404`.

Fetch a product:

```bash
curl http://localhost:8080/products/11111111-1111-1111-1111-111111111111
```

## Learning Checklist

1. Start with `PlaceOrderService`.
2. Notice that order depends on `product::api`, not product internals.
3. Follow `ProductCatalog` to `ProductPersistenceAdapter`.
4. Notice that JPA entities are not the domain model.
5. Compare `CancelOrderService` with `DeleteOrderService`; one changes domain state, the other removes persistence state.
6. Read `ModulithStructureTest`; it enforces the module boundaries.
7. Read `OrderControllerIntegrationTest`; it tests one full adapter-to-adapter flow.

## Example Products

The app starts with three H2 products from `src/main/resources/data.sql`:

| Product | ID |
| --- | --- |
| Clean Architecture Book | `11111111-1111-1111-1111-111111111111` |
| Domain-Driven Design Notes | `22222222-2222-2222-2222-222222222222` |
| Refactoring Mug | `33333333-3333-3333-3333-333333333333` |
