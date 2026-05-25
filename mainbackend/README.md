# Main Backend Service

This service is the SaaS control plane for the event engagement platform. It manages customer companies, company users, API keys, free trials, subscription state, event tracking, push campaign orchestration, and ClickHouse analytics access.

## Run

```bash
./mvnw spring-boot:run
```

The service starts on `http://localhost:8080`.

Postgres is used for company, user/member, API key, plan, and subscription data. MongoDB still stores operational event/campaign documents used by this service, while ClickHouse remains the analytics store populated by the Kafka-to-ClickHouse service.

## Responsibilities

- Create a customer company and owner with a 14-day free trial.
- Keep customer companies separated with tenant-scoped members, API keys, billing, usage, and campaigns.
- Allow each company to invite multiple users with roles.
- Issue API keys for SDK/server event tracking.
- Accept event batches at the main backend and forward them to the ingestion service with the company ID.
- Store and trigger push campaigns through the existing push backend.
- Expose checkout and activation hooks for a future payment provider integration.
- Run tenant-scoped ClickHouse queries for dashboard analytics.

## Important Routes

```http
POST /api/v1/auth/signup
POST /api/v1/auth/login
POST /api/v1/auth/totp/verify
POST /api/v1/companies
GET  /api/v1/companies/{companyId}
POST /api/v1/companies/{companyId}/members
POST /api/v1/companies/{companyId}/api-keys
POST /api/v1/events/track
GET  /api/v1/billing/plans
POST /api/v1/billing/companies/{companyId}/checkout
POST /api/v1/billing/companies/{companyId}/activate?planId={planId}
POST /api/v1/companies/{companyId}/campaigns
POST /api/v1/companies/{companyId}/analytics/query
```

## Auth and 2FA

Signup creates a company, owner member, hashed password, TOTP secret, and a login challenge:

```bash
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H 'Content-Type: application/json' \
  -d '{
    "companyName": "Acme Apps",
    "website": "https://acme.example",
    "ownerName": "Asha Kapoor",
    "ownerEmail": "asha@acme.example",
    "password": "correct-horse-battery"
  }'
```

On the authenticator page, scan the returned `otpauthUri` QR code in Google Authenticator, Salesforce Authenticator, Authy, 1Password, or another TOTP app, then verify. The UI does not expose the raw setup secret. If the user cannot scan the QR code, they can enable the manual fallback and enter a two-word phrase such as `river mango`.

```bash
curl -X POST http://localhost:8080/api/v1/auth/totp/verify \
  -H 'Content-Type: application/json' \
  -d '{
    "challengeId": "challenge-id-from-signup-or-login",
    "code": "123456",
    "twoWordPhrase": "river mango"
  }'
```

Run a ClickHouse analytics query:

```bash
curl -X POST http://localhost:8080/api/v1/companies/company_id/analytics/query \
  -H 'Content-Type: application/json' \
  -d '{
    "sql": "SELECT eventName, count() AS events FROM processed_events WHERE appId = {{companyId}} GROUP BY eventName ORDER BY events DESC",
    "limit": 100
  }'
```

## Example

Create a company:

```bash
curl -X POST http://localhost:8080/api/v1/companies \
  -H 'Content-Type: application/json' \
  -d '{
    "companyName": "Acme Apps",
    "website": "https://acme.example",
    "ownerName": "Asha Kapoor",
    "ownerEmail": "asha@acme.example"
  }'
```

Track events with the generated API key:

```bash
curl -X POST http://localhost:8080/api/v1/events/track \
  -H 'Authorization: Bearer trk_generated_key' \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "user-123",
    "deviceId": "device-abc",
    "events": [
      {
        "name": "product_viewed",
        "properties": {
          "productId": "sku-42"
        }
      }
    ]
  }'
```

## Stitch UI

The supplied Stitch IDs are documented in the task, but no hosted export URL was available in this workspace to download with `curl -L`. The current landing page lives in `src/main/resources/static/index.html` and can be replaced with the Stitch-generated HTML/assets once the hosted URLs are available.
