# Architecture

[Project overview](../README.md) · [Controller reference](api.md) · [Database relationships](database-design.md)

## From a click to a stored order

```mermaid
flowchart TD
    A[React storefront] --> C[Axios client]
    B[React admin panel] --> C
    C -->|/api in development| D[Vite proxy]
    D --> E[Spring Boot controllers]
    E --> F[Services]
    F --> G[Spring Data JPA repositories]
    G --> H[(MySQL)]
```

The browser sends the session cookie with requests. Spring keeps the login state in an HTTP session. For an existing customer session, the customer filter checks the account status and identity before the request reaches the controller.

## How the data fits together

| Question | Tables | Design |
| --- | --- | --- |
| What is for sale? | `category`, `product` | Each product has a price, stock quantity and availability. |
| What is in the basket? | `cart`, `cart_item` | The cart groups product selections and quantities. |
| Who receives the order? | `customer`, `shipping_address` | The order references a customer and a delivery address. |
| What was purchased? | `orders`, `order_item` | Each order line stores quantity, unit price and subtotal separately from the catalog price. |
| Has payment been collected? | `payment`, `orders` | Payment and fulfillment have separate statuses. A confirmed cash-on-delivery order can still have a pending payment. |
| Who manages the store? | `admin` | Administrators have separate account records. |

## Follow the code

- [React API client](../frontend/src/services/api.js)
- [Cart controller](../backend/src/main/java/com/onlineshopping/backend/controller/CartController.java)
- [Checkout controller](../backend/src/main/java/com/onlineshopping/backend/controller/CheckoutController.java)
- [MySQL schema](../database/schema.sql)
