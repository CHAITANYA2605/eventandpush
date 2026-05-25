# Event Engagement SaaS Frontend

React/Vite dashboard for the main backend.

## Run

```bash
npm install
npm run dev
```

The app runs on `http://localhost:5173` and proxies API calls to `http://localhost:8080`.

## Included Workflows

- Create a customer company and start a free trial.
- Display generated API key and tenant status.
- Invite company users with roles.
- Track a test event through the main backend.
- Create push campaigns through the main backend and existing push service.
- View billing plans and activate a plan.
- Run tenant-scoped ClickHouse queries against `processed_events`.

Custom ClickHouse queries must include `{{companyId}}` or `:companyId`, for example:

```sql
SELECT eventName, count() AS events
FROM processed_events
WHERE appId = {{companyId}}
GROUP BY eventName
ORDER BY events DESC
```
