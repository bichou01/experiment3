# Verification — 28 November 2026

Executed locally inside Experiment 2 with Java 17, MySQL 8, Node.js, and headless Google Chrome.

## Passed checks

- `backend: .\mvnw.cmd test`: four JUnit tests (one application startup, three API integration tests), zero assertion failures/errors. Tests use the real configured database and roll back test CRUD transactions.
- `frontend: npm run build`: Vue/Vite production build succeeds.
- `frontend: npm exec playwright -- test --timeout=60000`: one full browser workflow passes. Covers dashboard, actual database cards, search, category filter, local upload and preview, creation, route details, direct reload, editing with preserved image, external URL replacement, deletion, stock statistics refresh, all collection photographs loaded, mobile width and zero uncaught page errors.
- Direct MySQL schema inspection verified the original six records and additive `image_url` upgrade. Original totals: 6 products, 103 units, $8,535.50 inventory value, 2 low-stock products, 3 categories.
- All six original products received real photographs via multipart upload; the resulting UUID URLs are persisted in MySQL and fetched by Chrome.
- Screenshots captured: dashboard, collection, add form, details, edit form, collection with uploaded images, and mobile dashboard. Desktop dashboard, collection and editor screenshots were visually inspected.

Backend coverage includes collection, detail, create, update, delete, description search, statistics fields, external image persistence, preserve-old-image updates, PNG upload, invalid image signatures, oversized file handling, required fields, negative stock, invalid URL schemes/hosts/credentials and missing records. JPEG upload is also exercised through the browser. WebP support is implemented by MIME/signature validation but was not separately exercised with a WebP fixture.

## Issues found and resolved

- Original Maven wrapper indexed an empty filesystem link target; guarded the target before indexing.
- Aligned the existing Boot 4/MyBatis 4 dependencies with requested Boot 3/Java 17. Removed the resulting duplicate test dependency.
- Cached Maven artifacts inside Experiment 2 because the execution environment default repository path was unwritable.
- Existing backend process occupied port 8081; restarted it with the upgraded implementation.
- First browser attempt occurred before backend readiness; reran after the API was available.
- Initial photo wait timed out while below-screen images were lazy-loaded; images now load normally, and subsequent complete workflow runs passed.
- PowerShell log redirection can label Java's harmless class-sharing stderr warning as a native command error; Surefire XML/text reports show all assertions pass. Final Maven run was checked directly.

## Practical limits

The browser suite tests a complete representative workflow, not every permutation of sort order or every viewport/device. MySQL must be running for backend integration tests. Static production hosting must send SPA routes to `index.html`; Vite development/preview already supports direct route refresh. External URL availability depends on the remote host. Replaced and test-uploaded files remain on disk by design, while test product records are rolled back or deleted.

The application demonstrates database connectivity, CRUD, REST validation/status codes, Axios/Vue integration, inventory calculations, and filesystem image management. It retains the university product-management scope.
