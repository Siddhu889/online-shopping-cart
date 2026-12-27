# Shopping cart database

The [MySQL schema](../database/schema.sql) has 10 tables and 10 foreign keys. The diagram shows selected columns. A circle on the parent side means the child can store a null foreign key.

```mermaid
erDiagram
    admin {
        int admin_id PK
        varchar email UK
    }
    category {
        int category_id PK
        varchar category_name
    }
    customer {
        int customer_id PK
        varchar email UK
    }
    product {
        int product_id PK
        varchar product_name
        int category_id FK
    }
    cart {
        int cart_id PK
        int customer_id FK
    }
    cart_item {
        int cart_item_id PK
        int cart_id FK
        int product_id FK
        int quantity
    }
    shipping_address {
        int shipping_address_id PK
        int customer_id FK
    }
    orders {
        int order_id PK
        int customer_id FK
        int shipping_address_id FK
        decimal total_amount
        varchar order_status
        varchar payment_status
    }
    order_item {
        int order_item_id PK
        int order_id FK
        int product_id FK
        int quantity
    }
    payment {
        int payment_id PK
        int order_id FK
        varchar payment_status
    }
    category |o--o{ product : groups
    customer |o--o{ cart : owns
    cart |o--o{ cart_item : contains
    product |o--o{ cart_item : appears_in
    customer ||--o{ shipping_address : saves
    customer ||--o{ orders : places
    shipping_address ||--o{ orders : receives
    orders ||--o{ order_item : contains
    product ||--o{ order_item : appears_in
    orders ||--o{ payment : has
```

## From browsing to checkout

1. A category groups products. The product record holds the current price and stock.
2. Each cart item can link a product to a cart and store the quantity, unit price and subtotal.
3. An order requires a customer and a shipping address. An order item stores the unit price separately so the purchase price can be preserved when the catalog price changes.
4. Each payment references an order. The schema permits multiple payment records per order.

The admin table has its own unique email key and no foreign keys. A customer email must be present and unique. The schema allows a null admin email.

All ten relationships use `NO ACTION` on update and delete. For example, an order item that references a product prevents deletion of that product. The catalog can show it as out of stock while retaining the order history.

## Integrity checks

The two foreign keys on an order establish that the customer and address exist. The application should also check that the address belongs to that customer. Check order ownership before showing a confirmation or order history.
