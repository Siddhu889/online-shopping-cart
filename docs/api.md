# REST API

[Project overview](../README.md) · [Architecture](architecture.md)

The React client sends requests to `/api`. During local development Vite forwards them to Spring Boot. Keep the same browser session while testing the cart and checkout.

## Trace a purchase

1. Browse with `GET /api/products` and choose an available product.
2. Sign in through `POST /api/auth/login` and add the product with `POST /api/cart/add`.
3. Read `GET /api/cart`. Use the cart item ID for quantity changes or removal.
4. Validate the shipping address, place the order and open the confirmation with the order ID.

## Controller reference

These 28 mappings come from nine Spring controllers. Follow each controller link for request types and response handling. Braces indicate path variables.

### [AdminDashboardController](../backend/src/main/java/com/onlineshopping/backend/controller/AdminDashboardController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/admin/dashboard` | Read the dashboard summary |

### [AuthController](../backend/src/main/java/com/onlineshopping/backend/controller/AuthController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a customer |
| POST | `/api/auth/login` | Sign in |
| POST | `/api/auth/logout` | End the session |

### [CartController](../backend/src/main/java/com/onlineshopping/backend/controller/CartController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/cart` | Read the cart |
| POST | `/api/cart/add` | Add a product |
| PUT | `/api/cart/{cartItemId}` | Update an item quantity |
| DELETE | `/api/cart/{cartItemId}` | Remove an item |

### [CategoryController](../backend/src/main/java/com/onlineshopping/backend/controller/CategoryController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/categories` | List categories |
| GET | `/api/categories/{id}` | Find a category |
| POST | `/api/categories` | Create a category |
| PUT | `/api/categories/{id}` | Edit a category |
| DELETE | `/api/categories/{id}` | Delete a category |

### [CheckoutController](../backend/src/main/java/com/onlineshopping/backend/controller/CheckoutController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/checkout/validate-address` | Validate a delivery address |
| POST | `/api/checkout/place-order` | Place an order |

### [CustomerController](../backend/src/main/java/com/onlineshopping/backend/controller/CustomerController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/customers` | List customers |
| PATCH | `/api/customers/{id}/status` | Change account status |
| DELETE | `/api/customers/{id}` | Delete a customer |

### [OrderController](../backend/src/main/java/com/onlineshopping/backend/controller/OrderController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/orders` | List orders |
| PUT | `/api/orders/{orderId}/status` | Update order status |
| GET | `/api/orders/{orderId}/confirmation` | Read the order confirmation |

### [OrderHistoryController](../backend/src/main/java/com/onlineshopping/backend/controller/OrderHistoryController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/orders/history` | Read order history |

### [ProductController](../backend/src/main/java/com/onlineshopping/backend/controller/ProductController.java)

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Find a product |
| GET | `/api/products/category/{categoryId}` | Browse a category |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Edit a product |
| DELETE | `/api/products/{id}` | Delete a product |

