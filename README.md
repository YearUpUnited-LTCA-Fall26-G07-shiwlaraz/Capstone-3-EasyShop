# EasyShop | Capstone 3

**E-Commerce REST API · Year Up United · Application Development**

EasyShop is a full-stack online store built with Java, Spring Boot and MySQL. I extended the starter API by fixing product bugs and implementing category management, shopping carts, user profiles and checkout.

Front End GitHub - [Capstone-3-EasyShop/capstone-web-applications/capstone-client-easyshop at main · YearUpUnited-LTCA-Fall26-G07-shiwlaraz/Capstone-3-EasyShop](https://github.com/YearUpUnited-LTCA-Fall26-G07-shiwlaraz/Capstone-3-EasyShop/tree/main/capstone-web-applications/capstone-client-easyshop)

## Tech Stack

| Backend | Frontend | Database & Testing |
| --- | --- | --- |
| Java 17, Spring Boot 4, Spring Security, Spring Data JPA, Hibernate, JWT, Maven | HTML, CSS, JavaScript, Bootstrap, Axios, Mustache | MySQL, H2, JUnit 5, Mockito, Insomnia, Swagger |

## Features

| Phase | Implementation |
| --- | --- |
| 1 · Categories | Category CRUD, product lookup and admin authorization |
| 2 · Bug fixes | Restored complete search results and fixed stock updates |
| 3 · Shopping cart | Add products, update quantities, calculate totals and clear cart |
| 4 · Profile | View and update the authenticated user's information |
| 5 · Checkout | Create orders and line items, then clear the cart in a transaction |

Database credentials and the JWT signing secret are externalized through environment variables. Protected endpoints use authentication and role-based authorization, with CORS enabled for frontend requests.

## Architecture

```mermaid
flowchart LR
    A[Frontend] --> B[REST Controllers]
    B --> C[Services]
    C --> D[JPA Repositories]
    D --> E[(MySQL)]
    F[Spring Security / JWT] -.-> B
```

[Application Architecture](docs/diagrams/EasyShop-App-Diagram.drawio) · [Entity Relationship Diagram](docs/diagrams/Entity%20Relation%20Diagram.drawio)

## Application Screenshots

### 1. EasyShop Homepage

![EasyShop Homepage](./docs/screenshots/homepage.png)

### 2. Product Search and Filtering

![Product Search and Filtering](./docs/screenshots/product-filter.png)

### 3. Shopping Cart

![Shopping Cart](./docs/screenshots/shopping-cart.png)

### 4. User Profile

![User Profile](./docs/screenshots/user-profile.png)

### 5. Swagger API Documentation

![Swagger API Documentation](./docs/screenshots/swagger.png)

### 6. Checkout API Tests

![Checkout API Tests](./docs/screenshots/checkout-test.png)

## Interesting Code: Building the Shopping Cart

The shopping cart was the most challenging part for me. Learning how the controller, service, cart and cart item models worked together helped me understand how a layered API turns database records into a complete response.

```java
public ShoppingCart getByUserId(int userId) {
    List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);
    ShoppingCart cart = new ShoppingCart();

    for (CartItem row : cartRows) {
        Product product = productRepository.findById(row.getProductId())
                .orElseThrow();
        ShoppingCartItem item = new ShoppingCartItem();
        item.setProduct(product);
        item.setQuantity(row.getQuantity());
        cart.add(item);
    }

    return cart;
}
```

The service combines a user's persisted cart records with product details. Each `ShoppingCartItem` represents one product and calculates its line total; `ShoppingCart` groups the items and calculates the overall total. The controller identifies the authenticated user and returns the assembled cart.

[View the full ShoppingCartService](capstone-api-starter/src/main/java/org/yearup/service/ShoppingCartService.java)

## Getting Started

**Prerequisites:** Java 17, MySQL, IntelliJ IDEA and Python 3.

1. **Database:** For a fresh installation, run [create_database_easyshop.sql](capstone-api-starter/database/create_database_easyshop.sql) in MySQL Workbench. **Warning:** the script drops and recreates the EasyShop database.
2. **Environment:** Configure `DB_NAME` (easyshop), `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` in IntelliJ. The JWT secret should be securely generated and Base64-encoded. Never commit actual secrets.
3. **Backend:** Open `capstone-api-starter` and run `ECommerceApplication.java`.
4. **Frontend:** From the repository root, run:

   ```cmd
   cd capstone-web-applications\capstone-client-easyshop
   py -m http.server 5500 --bind 127.0.0.1
   ```

| Service | Local URL |
| --- | --- |
| Frontend | http://127.0.0.1:5500 |
| API | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui.html |

## Testing

JUnit covers cart calculations, product repository access and product service logic. Service tests use `@SpringJUnitConfig` and `@MockitoBean` to isolate dependencies.

Run from the repository root in Windows CMD:

```cmd
cd capstone-api-starter
mvnw.cmd test
```

For endpoint testing, import the [Insomnia collection](docs/insomnia/capstone-insomnia-collection.yaml), configure the environment and run Phase 0 before the feature tests.

| Bug | Fix |
| --- | --- |
| BUG-01: Missing search results | Removed the featured-only filter |
| BUG-02: Stock updates not saved | Assigned the new stock value before saving |

## Project Management & Future Work

GitHub Projects and Issues track feature development, bugs and testing. Draw.io diagrams document the architecture and database relationships.

[Prioritized Future Features](docs/future-features.md)

---

**Shiwlaraz Das** · Year Up United · Capstone 3
