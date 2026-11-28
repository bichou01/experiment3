# Experiment 2 — Productora

Product and inventory management for the university Experiment 2. The existing Vue application, MyBatis SQL persistence and `/api/products` contract are retained. Experiment 1 is untouched.

## Run in PowerShell

Prerequisites: Java 17, Node.js with npm, MySQL 8 running on localhost:3306. The existing database is `experiment2_db`. The current local datasource configuration remains in `backend/src/main/resources/application.yaml`; override credentials with `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` when needed. Do not publish local credentials.

Backend (first terminal):

```powershell
cd D:\Experiments\experiment2\backend
.\mvnw.cmd spring-boot:run
```

Frontend (second terminal):

```powershell
cd D:\Experiments\experiment2\frontend
npm install
npm run dev
```

Open http://localhost:5173. API: http://localhost:8081/api. Stop an existing server using its terminal before restarting it. Maven dependencies are cached inside Experiment 2 via `.mvn/maven.config`.

## Features and architecture

- Java 17 / Spring Boot 3.5.7 controller → service → MyBatis mapper → MySQL; no JPA. Prepared mapper parameters preserve the existing SQL architecture.
- Database-driven dashboard: product count, total quantity, inventory value, low stock (including zero, threshold 10), category counts, recent additions and stock notifications.
- Search across name, description and category; catalogue category filters and sorting by name, price, stock and newest creation order.
- Real product photographs; reusable image component with an explicit unavailable-image state.
- Shared creation/editing form with image preview, upload or external URL, input validation, save notification and cancellation. Editing without a replacement preserves the stored image.
- Route-based details show description, category, price, stock, inventory value, creation date and ID, with edit and confirmed delete actions.
- Responsive desktop/mobile navigation, loading/error/empty states and refresh actions.

## Database and images

`products`: `id BIGINT` primary key; `name VARCHAR(150)`; `description TEXT`; `category VARCHAR(100)`; `price DECIMAL(10,2)`; `stock INT`; `created_at TIMESTAMP`; nullable `image_url VARCHAR(2048)`.

The additive upgrade runs at startup only when `image_url` is absent. The equivalent repeatable SQL is [001_product_images.sql](backend/database/001_product_images.sql). No table is dropped and no existing products are deleted. Fresh installations can use [schema.sql](backend/database/schema.sql). The datasource user needs ALTER permission on the first upgrade.

Uploads live in `backend/uploads/` by default (override `UPLOAD_DIR` with a directory inside Experiment 2). The database stores only the URL. The upload endpoint checks size (5 MB), MIME type and JPEG/PNG/WebP signatures and uses UUID filenames. Spring serves files at `/uploads/{filename}`. Back up the database and uploads directory together. Replaced files are retained to avoid deleting photographs referenced elsewhere; unreferenced files may be archived manually.

The six original records now have photographs downloaded from Unsplash and stored through the upload endpoint. They illustrate the product types; they are not a claim about exact models. All original names, descriptions, prices, stock, IDs and dates were preserved. `backend/database/attach-photos.cjs` is the one-time attachment utility, run from the project root, and skips existing uploaded URLs.

## API

| Method | Endpoint | Result |
|---|---|---|
| GET | `/api/products` | Products, newest first |
| GET | `/api/products/{id}` | Product or 404 |
| GET | `/api/products/search?keyword=...` | Name, description, category search |
| POST | `/api/products` | Validated JSON product; 201 and persisted record |
| PUT | `/api/products/{id}` | Updated product; 200 or 404 |
| DELETE | `/api/products/{id}` | 204 or 404 |
| GET | `/api/products/stats` | Counts, value, stock, categories, recent and low-stock products |
| POST | `/api/uploads` | Multipart `file`; 201 `{imageUrl}` |
| GET | `/uploads/{filename}` | Stored photograph |

Product JSON fields: `name`, optional `description`, `category`, positive `price` (maximum 8 integer digits, 2 decimal digits), nonnegative integer `stock`, optional `imageUrl`. The server generates `id` and `createdAt`. `imageUrl` accepts HTTP(S) URLs with a host and no credentials or UUID upload paths. Omitted/null image URL on update preserves the existing photograph. External images are loaded by the browser; inaccessible hosts show an unavailable-image message. Invalid input returns 400; oversized multipart requests 413; database failures 503. Field validation returns `{message, errors}`. CORS allows the existing frontend origin `http://localhost:5173`.

## Validation and screenshots

```powershell
cd D:\Experiments\experiment2\backend
.\mvnw.cmd test
cd D:\Experiments\experiment2\frontend
npm run build
npm exec playwright -- test
```

Browser tests require both servers running and installed Google Chrome. Backend tests use the real configured MySQL database. CRUD fixtures run in rollback transactions; auto-increment values may advance. Browser fixtures are deleted at the end. Upload tests leave small image files as filesystem writes are not transactional.

See [test results](docs/TESTING.md), [browser report](docs/browser-report/index.html), and [screenshots](docs/screenshots). The screenshots include a temporary browser fixture to demonstrate creation, editing and uploaded images; that fixture is removed after testing.

## Academic demonstration

MySQL connectivity and explicit SQL demonstrate persistence; controller methods demonstrate REST status codes and validation; create/read/update/delete tests demonstrate actual record changes. Axios joins Vue forms and routed details to the backend. Dashboard `price × stock` totals demonstrate inventory calculations. Multipart upload, filesystem resources and a persisted URL demonstrate image management without storing image binaries in the table. The scope remains product and inventory management, without payment, cart or order features.
