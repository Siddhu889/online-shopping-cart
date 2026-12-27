# Shopping cart database

[Schema](schema.sql) · [Sample catalog](sample-data.sql) · [Relationship diagram](../docs/database-design.md)

The MySQL 8 setup creates ten InnoDB tables using utf8mb4. The catalog includes 52 products across three categories. Prices, stock quantities, features and descriptions are fictional. The image paths refer to files under `frontend/public`.

## Set up a local demo

Open the MySQL client from the repository root. Run each command separately. Stop on any error. If the database name already exists, use a new name throughout.

```sql
CREATE DATABASE cart_portfolio_demo CHARACTER SET utf8mb4;
USE cart_portfolio_demo;
SELECT DATABASE();
```

Confirm the selected database is the new empty demo database. Run each file once.

```sql
SOURCE database/schema.sql
SOURCE database/sample-data.sql
```

## Verify the catalog

```sql
SELECT c.category_name, COUNT(*) AS products,
       SUM(p.stock_quantity > 0) AS in_stock,
       SUM(p.stock_quantity = 0) AS out_of_stock
FROM category c JOIN product p ON p.category_id = c.category_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id;
```

| Category | Products | In stock | Out of stock |
| --- | ---: | ---: | ---: |
| Electronics | 16 | 13 | 3 |
| Fashion | 24 | 16 | 8 |
| Home Appliances | 12 | 9 | 3 |
| **Total** | **52** | **38** | **14** |

## Connect Spring Boot

Set `DB_URL` to the JDBC URL for the demo database. Set `DB_USER` and `DB_PASSWORD` in the local process environment. Hibernate checks the schema at startup.

Register a customer through the application using fictional details. Try adding product 101 to the cart and checking that product 102 appears out of stock. The seed creates no accounts, orders, addresses or payment records. Admin access requires a separately provisioned local account.
