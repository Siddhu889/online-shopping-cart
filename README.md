# Online Shopping Cart

![Online Shopping Cart built with React, Spring Boot and MySQL by Siddhesh Bhujbal](docs/images/shopping-cart-preview.jpg)

A full-stack store built with **React, Spring Boot and MySQL**. Customers browse 52 sample products, manage a cart and place orders. Administrators manage inventory, categories, accounts and order status.

I originally built the store with JSP, Servlets and JDBC. I moved the interface to React and exposed the shopping workflows through Spring Boot REST APIs.

[View all 17 screenshots](docs/gallery.md) · [Architecture](docs/architecture.md) · [REST API](docs/api.md) · [Database design](docs/database-design.md)

| Storefront | Shopping cart |
| --- | --- |
| ![Browse departments](docs/images/customer/storefront.png) | ![Cart items and order total](docs/images/customer/shopping-cart.png) |
| **Order confirmation** | **Order management** |
| ![Cash on delivery confirmation](docs/images/customer/order-confirmation.png) | ![Administrator order status controls](docs/images/admin/order-management.png) |

## Follow an order

Register as a customer, select an in-stock product and change its quantity in the cart. Enter a fictional shipping address and choose **Cash on Delivery**. The order confirmation shows why order status and payment status are separate. An order can be confirmed while payment is pending.

In a separate browser profile, sign in as an administrator to find the order and update its status. Card and UPI flows are simulations. Use fictional payment details only.

## Project structure

| Directory | Contents |
| --- | --- |
| [frontend](frontend/) | React pages, React Router, Axios and Vite |
| [backend](backend/) | Spring Boot REST controllers, HTTP sessions, services and Spring Data JPA |
| [database](database/) | MySQL schema and sample catalog with three categories |
| [docs](docs/) | Screenshots, architecture, database relationships and 28 API mappings |

## Run locally

Use a JDK that supports Java 21, Node.js 24 with npm, MySQL 8 and Git Bash. The backend includes the Maven wrapper. Run each terminal block from the repository root.

### 1. Prepare a fresh database

In the MySQL client, from the repository root, run the following once. Skip this step if the demo database is already populated.

```sql
CREATE DATABASE cart_portfolio_demo CHARACTER SET utf8mb4;
USE cart_portfolio_demo;
SOURCE database/schema.sql
SOURCE database/sample-data.sql
```

The seed contains 52 products and no user accounts. See the [database guide](database/README.md) for details.

### 2. Start the backend

Enter the local JDBC URL for the demo database, MySQL username and password when prompted. Keep this terminal open.

```bash
(
  cd backend || exit 1
  read -rp "Demo database JDBC URL: " DB_URL </dev/tty
  read -rp "MySQL username: " DB_USER </dev/tty
  read -rsp "MySQL password: " DB_PASSWORD </dev/tty
  echo
  [ -n "$DB_URL" ] && [ -n "$DB_USER" ] && [ -n "$DB_PASSWORD" ] || exit 1
  export DB_URL DB_USER DB_PASSWORD SERVER_PORT=8080
  bash ./mvnw spring-boot:run
)
```

### 3. Start the frontend

Open a second Git Bash terminal.

```bash
cd frontend
npm ci
npm run dev -- --port 5173 --strictPort
```

Open [the storefront](http://localhost:5173/) and register a demo customer. Keep port 5173 available for the configured development origin.

### 4. Optional admin setup

For a fresh local demo database with an empty admin table, run the setup tool once in a separate terminal. Enter the JDBC URL for your local `cart_portfolio_demo` database when prompted.

```bash
cd backend
bash tools/create-demo-admin.sh
```

Choose a separate demo password when prompted. Open [admin login](http://localhost:5173/admin/login) with the demo email `admin@example.com`, phone `9000000001` and the password you chose. Keep database credentials and local backups outside the repository.

## Author

[Siddhesh Bhujbal](https://github.com/Siddhu889)
