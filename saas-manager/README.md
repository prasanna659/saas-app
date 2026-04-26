## SaaS Manager (Subscription Management)

Full-stack SaaS Subscription Management app (inspired by ManageEngine SaaS Manager Plus).

### Tech stack
- **Frontend**: React + TypeScript, Tailwind CSS, React Router v6, Axios, Recharts
- **Backend**: Java 17, Spring Boot 3.x, Spring Security (JWT + refresh tokens), Spring Data JPA (Hibernate)
- **DB**: MySQL 8.x
- **AI**: Anthropic Claude API (`claude-sonnet-4-20250514`) via backend
- **Email**: `JavaMailSender` (SMTP)
- **Deployment**: Docker + Docker Compose (frontend, backend, mysql)

### Project structure
```
saas-manager/
├── frontend/
├── backend/
├── docker-compose.yml
├── schema.sql
├── .env
└── README.md
```

### Quick start (Docker)
From the `saas-manager/` directory:

```bash
docker-compose up --build
```

- **App**: `http://localhost:3000`
- **Backend**: `http://localhost:8080`
- **API docs**: `http://localhost:8080/swagger`

### First login
This repo seeds **org + subscriptions** but does **not** seed an admin password (BCrypt hash would be environment-specific). Create your org + admin via:

- `POST /api/auth/register`

The UI also provides a `/register` page.

### Environment variables
See `.env` for defaults.

- **DB**: `DB_USER`, `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`
- **JWT**: `JWT_SECRET`, `JWT_ISSUER`, `JWT_ACCESS_TTL_MINUTES`, `JWT_REFRESH_TTL_DAYS`
- **CORS**: `CORS_ALLOWED_ORIGINS` (default `http://localhost:3000`)
- **Anthropic**: `ANTHROPIC_API_KEY`, `ANTHROPIC_MODEL`
- **SMTP** (optional): `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`

### API overview (high level)
- **Auth**: `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`
- **Subscriptions**: CRUD + `/expiring-soon`, `/by-category`, `/underutilized`, `PATCH /{id}/status`
- **Vendors**: CRUD
- **Users**: `/api/users` (admin), `/invite`, `PATCH /{id}/role`, assign/unassign to subscriptions
- **Analytics**: totals, spend by category/vendor, trend, ROI, savings opportunities
- **Alerts**: unread list + mark read; scheduled daily renewal reminders (30/15/7 days)
- **Audit logs**: paginated (admin)
- **AI**: `/api/ai/chat`, `/api/ai/optimize`, `/api/ai/categorize`, `/api/ai/anomaly-detect` (+ optional `/chat/stream`)
- **Export**: `/api/export/subscriptions.csv`, `/api/export/spend-report.pdf`

### Security notes
- JWT-protected API except `/api/auth/**` and docs endpoints.
- RBAC via Spring Method Security (`ADMIN/MANAGER/VIEWER`).
- Passwords hashed with BCrypt.
- AI endpoints rate-limited to **20 req/min/user** (in-memory bucket).

### Architecture diagram (description)
- **Browser** → **Frontend (Nginx on :3000)** serves SPA assets
- Frontend proxies **`/api/*`** → **Backend (Spring Boot on :8080)**
- Backend reads/writes **MySQL**
- Backend optionally calls **Anthropic** and **SMTP** providers.

