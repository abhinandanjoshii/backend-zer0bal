# Mini Expense Manager Backend

Spring Boot backend for tracking daily expenses with rule-based categorization, CSV upload, anomaly detection, and dashboard analytics.

## Technologies Used
- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation)
- PostgreSQL
- Apache Commons CSV
- Maven

## Features Implemented
- Add expense manually (`date`, `amount`, `vendorName`, `description`)
- Automatic category assignment from vendor keyword rules
- CSV upload for bulk expense ingestion
- Rule management API for vendor-to-category mapping
- Anomaly detection: marks expense as anomaly when amount > 3x category historical average
- Dashboard API with:
  - monthly totals per category
  - top 5 vendors by spend
  - anomaly count + anomaly list

## API Endpoints
Base path: `/api/v1`

- `GET /health`
- `POST /expenses`
- `POST /expenses/upload-csv` (multipart form field name: `file`)
- `GET /rules`
- `POST /rules`
- `GET /dashboard?month=YYYY-MM` (optional month; defaults to current month)

## CSV Format
Headers expected (case-insensitive):

```csv
date,amount,vendorName,description
2026-02-19,250.50,Swiggy,Lunch order
2026-02-19,1200.00,Uber,Cab ride
```

## Setup Instructions
1. Create a PostgreSQL database:
   - DB name: `expense_manager` (or configure custom URL)
2. Set environment variables (optional if using defaults):
   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
3. Run the app:
```bash
./mvnw spring-boot:run
```
4. Server starts at:
- `http://localhost:8080/api/v1`

## Assumptions
- Vendor matching is keyword-based and case-insensitive (`contains` match).
- If no rule matches, category defaults to `Uncategorized`.
- The first expense in a category is never anomaly-flagged (no prior baseline).
- CSV rows with parsing errors are skipped and counted in response.
- Currency is assumed uniform (no multi-currency conversion).

## Short Design Note (Mandatory)
Rule-based categorization is handled via a `VendorCategoryRule` table where each rule stores a normalized vendor keyword and a target category. During ingestion (manual or CSV), vendor text is normalized and matched by `contains`; the longest matching keyword wins to reduce ambiguous matches. Expense data is modeled with `Expense` linked to `Category`, and includes `source` and `anomaly` fields so ingestion mode and flags are queryable. Anomaly detection runs after save and compares the new amount against historical average for the same category (excluding the new row itself). If amount is greater than `3 * average`, anomaly is set to `true`. Dashboard aggregation is query-driven (group-by category and vendor) for monthly performance and lightweight top-5 retrieval. Trade-off: matching is simple and deterministic (no NLP/fuzzy matching), which keeps logic explainable but may miss spelling variants unless rules are added.

## Railway Deployment

Set the following environment variables in Railway:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres.railway.internal:5432/railway`
- `SPRING_DATASOURCE_USERNAME=postgres`
- `SPRING_DATASOURCE_PASSWORD=<your_password>`
- `APP_CORS_ALLOWED_ORIGINS=https://<your-frontend-domain>`

Optional public DB fallback:

- `SPRING_DATASOURCE_URL=jdbc:postgresql://switchyard.proxy.rlwy.net:25679/railway?sslmode=require`

Railway service commands:

```bash
# Build
./mvnw clean package -DskipTests

# Start
java -jar target/*.jar
```

Health check URL after deploy:

- `https://<your-backend-domain>/api/v1/health`
