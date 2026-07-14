# Inventory Management System (Spring Boot)

A REST API for managing products, categories, suppliers, and stock movements, built with Spring Boot 3, Spring Data JPA, and Bean Validation.

## Frontend (Thymeleaf) — "Stock Ledger" design

A full server-rendered UI sits alongside the REST API, sharing the same service layer (no duplicated business logic). It has its own visual identity rather than default Bootstrap styling:

- **Palette** — ink navy sidebar (`#1b2430`), warm paper background (`#f5f3ec`), amber accent (`#c98a2c`), muted forest green for in-stock / brick red for low-stock signals
- **Type** — Space Grotesk for headings, Inter for body text, IBM Plex Mono for every data value (SKUs, quantities, prices) so numbers read like a real warehouse ledger
- **Signature elements** — SKUs render as dashed-border **bin tags** (like a physical shelf label); stock status renders as a slightly rotated **stamp** badge (like a rubber ink stamp on paperwork)
- **Layout** — persistent dark sidebar nav with active-state highlighting, collapsing to a top bar on mobile; content area uses "ledger" tables (heavy top rule, uppercase mono headers) instead of generic bordered grids
- All custom CSS lives in `static/css/style.css` — no Bootstrap CSS framework, just Bootstrap Icons (glyphs only) and Google Fonts via CDN

| Page | URL |
|---|---|
| Dashboard (stats + low-stock manifest) | `/` |
| Product list / search | `/products` |
| Create / edit product | `/products/new`, `/products/{id}/edit` |
| Stock adjustment + transaction history | `/products/{id}/stock` |
| Category list / create / edit | `/categories`, `/categories/new`, `/categories/{id}/edit` |
| Supplier list / create / edit | `/suppliers`, `/suppliers/new`, `/suppliers/{id}/edit` |

It's built with:
- `web/HomeController`, `web/ProductViewController`, `web/CategoryViewController`, `web/SupplierViewController` — separate from the `/api/v1/...` REST controllers, so the JSON API and the HTML UI don't interfere with each other
- Templates under `src/main/resources/templates/`, using Thymeleaf fragments (`fragments/nav.html` for the sidebar, `fragments/alerts.html` for flash messages) shared across every page
- Standard Spring form binding + Bean Validation, with inline error messages on invalid fields, and `RedirectAttributes` flash messages for success/error banners after redirects

Deleting a product/category/supplier and stock adjustments use plain HTML forms with `method="post"` (browsers don't support native PUT/DELETE), so the view controllers expose `POST /.../{id}` for update and `POST /.../{id}/delete` for delete — the JSON REST API under `/api/v1` still uses proper PUT/DELETE.

## Features

- **Products** — full CRUD, SKU-based lookup, search by name, filter by category/supplier
- **Categories** & **Suppliers** — full CRUD, linked to products
- **Stock transactions** — record STOCK_IN / STOCK_OUT movements with an auditable history per product; quantity is updated atomically and stock-out is blocked if it would go negative
- **Low-stock report** — products at or below their reorder level
- **Inventory valuation** — total value of stock on hand (price × quantity)
- Centralized validation and error handling (404 / 409 / 400 with structured JSON errors)
- H2 in-memory database by default (zero setup) — MySQL config included, just uncomment
- Swagger / OpenAPI UI for exploring the API
- Seeds a handful of sample products/categories/suppliers on first run

## Project structure

```
src/main/java/com/inventory/management/
├── entity/          # JPA entities (Product, Category, Supplier, StockTransaction)
├── repository/      # Spring Data JPA repositories
├── dto/             # Request/Response DTOs
├── service/         # Service interfaces
├── service/impl/    # Service implementations (business logic)
├── controller/      # REST controllers
├── exception/       # Custom exceptions + global handler
└── config/          # OpenAPI config, sample data seeder
```

## Requirements

- Java 17+
- Maven 3.6+ (or use the included `mvnw` wrapper if you generate one with `mvn -N wrapper:wrapper`)

## Running

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console  
  JDBC URL: `jdbc:h2:mem:inventorydb`, user `sa`, empty password

To switch to MySQL, edit `src/main/resources/application.properties`: comment out the H2 block and uncomment/configure the MySQL block, then add your DB credentials.

## API overview

### Categories — `/api/v1/categories`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Create category |
| GET | `/` | List all categories |
| GET | `/{id}` | Get category by id |
| PUT | `/{id}` | Update category |
| DELETE | `/{id}` | Delete category |

### Suppliers — `/api/v1/suppliers`
Same CRUD shape as categories.

### Products — `/api/v1/products`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Create product |
| GET | `/` | List products (optional `?name=`, `?categoryId=`, `?supplierId=` filters) |
| GET | `/{id}` | Get product by id |
| GET | `/sku/{sku}` | Get product by SKU |
| GET | `/low-stock` | Products at/below reorder level |
| GET | `/inventory-value` | Total inventory value |
| PUT | `/{id}` | Update product |
| DELETE | `/{id}` | Delete product |
| POST | `/{id}/stock` | Adjust stock (STOCK_IN / STOCK_OUT), body: `{ "type": "STOCK_IN", "quantity": 50, "reason": "New shipment" }` |
| GET | `/{id}/stock/history` | Full stock transaction history for a product |

### Example requests

Create a category:
```bash
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics","description":"Electronic devices"}'
```

Create a product:
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"sku":"ELEC-100","name":"Bluetooth Speaker","price":29.99,"quantity":40,"reorderLevel":10,"categoryId":1,"supplierId":1}'
```

Record a stock-out:
```bash
curl -X POST http://localhost:8080/api/v1/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"type":"STOCK_OUT","quantity":5,"reason":"Customer order #4521"}'
```

## Notes

- This project was written and reviewed by hand in this environment; it was **not compiled here** because the sandbox's network allowlist doesn't include Maven Central, so dependencies couldn't be downloaded. Run `mvn spring-boot:run` (or open in IntelliJ/VS Code) on a machine with normal internet access to build it — the code follows standard, well-tested Spring Boot 3 patterns throughout.
- To disable the sample data seeder, delete `config/DataSeeder.java` or add a guard (e.g. an `@Profile` check).
