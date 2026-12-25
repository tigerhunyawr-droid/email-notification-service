# Email + Notification Service

Day 5 of the [30-day portfolio challenge](https://github.com/tigerhunyawr-droid) — a production-ready email and notification service in Java 17 + Spring Boot 3.

Send templated transactional email (welcome, password reset, notifications) through a pluggable provider, and deliver in-app notifications that respect each user's channel preferences. Failed sends retry with exponential backoff and end in a dead letter instead of vanishing silently.

## Features

- **Templated email** — `welcome`, `password-reset`, `notification` templates with `{{variable}}` placeholders, HTML + plain-text bodies, HTML-escaped values, and a 400 error when a variable is missing.
- **Pluggable email provider** — in-memory outbox by default (mail is captured, never sent — safe for dev and tests); switch to real SMTP with `notify.email.provider=smtp` and the standard `spring.mail.*` properties.
- **Retry + dead-letter** — configurable attempts (default 3) with exponential backoff; a message that exhausts its attempts lands in `DEAD_LETTER` with the attempt count and last error kept for inspection.
- **In-app notifications** — per-user inbox with read/unread tracking, unread counts, mark-one / mark-all read.
- **Channel preferences** — each user can turn email and in-app delivery on or off; a disabled channel is skipped (and reported as skipped), never sent.
- **API-key auth** — every `/api/**` route requires a valid `X-API-Key` header (same pattern as Day 2), compared in constant time. No sessions, no cookies.
- **Rate limiting** — 100 sends per IP per minute on the send endpoints, 429 in RFC 7807 shape.
- **RFC 7807 errors** — every error is a Problem Detail with `type`, `title`, `status`, `detail`, `instance`; validation errors list the offending fields.
- **Swagger UI** at `/swagger-ui.html`, health at `/actuator/health`.

## Quick start

```bash
# Build and test (needs Java 17)
mvn test

# Run (H2 in-memory database, in-memory mail outbox)
mvn spring-boot:run
# or: java -jar target/email-notification-service-1.0.0.jar
```

The API listens on `http://localhost:8080`. The dev API key is
`dev-secret-key-change-me` — set `APP_API_KEY` to change it.

### Real SMTP with MailHog (local)

```bash
docker compose up
# App on :8080, MailHog web UI on http://localhost:8025
```

With the compose file, set `NOTIFY_EMAIL_PROVIDER=smtp` to send through
MailHog; the default (`inmemory`) captures mail instead.

### Production

Use the `prod` profile with Postgres and real SMTP:

```bash
APP_API_KEY=<long-random-key> \
DATABASE_URL=jdbc:postgresql://<host>:5432/notify \
DATABASE_USER=notify \
DATABASE_PASSWORD=<secret> \
SPRING_MAIL_HOST=smtp.example.com \
SPRING_MAIL_USERNAME=<user> \
SPRING_MAIL_PASSWORD=<secret> \
SPRING_PROFILES_ACTIVE=prod \
java -jar target/email-notification-service-1.0.0.jar
```

## API

All endpoints except docs/health require `X-API-Key: <key>`.

### Send an email

```bash
curl -X POST http://localhost:8080/api/v1/emails \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "user@example.com",
    "templateKey": "welcome",
    "variables": { "name": "Taimoor" }
  }'
```

`202 Accepted` with the message id and status (`SENT`, or `DEAD_LETTER`
if every attempt failed). Unknown template or missing variable → `400`.
Missing/invalid API key → `401`.

### Check an email

```bash
curl http://localhost:8080/api/v1/emails/<id> -H "X-API-Key: dev-secret-key-change-me"
curl "http://localhost:8080/api/v1/emails?status=DEAD_LETTER" -H "X-API-Key: dev-secret-key-change-me"
```

### Send a notification

```bash
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "title": "Your report is ready",
    "body": "The monthly report has been generated.",
    "channels": ["EMAIL", "IN_APP"],
    "email": "user@example.com"
  }'
```

The response lists `deliveredChannels` and `skippedChannels` — a channel
the user turned off is skipped, never sent.

### Notifications and preferences

```bash
# List a user's notifications (newest first), unread only
curl "http://localhost:8080/api/v1/notifications?userId=user-123&unreadOnly=true" \
  -H "X-API-Key: dev-secret-key-change-me"

# Unread count
curl "http://localhost:8080/api/v1/notifications/unread-count?userId=user-123" \
  -H "X-API-Key: dev-secret-key-change-me"

# Mark one read / mark all read
curl -X PATCH http://localhost:8080/api/v1/notifications/<id>/read \
  -H "X-API-Key: dev-secret-key-change-me"
curl -X POST "http://localhost:8080/api/v1/notifications/mark-all-read?userId=user-123" \
  -H "X-API-Key: dev-secret-key-change-me"

# Preferences (defaults: both channels on)
curl http://localhost:8080/api/v1/preferences/user-123 -H "X-API-Key: dev-secret-key-change-me"
curl -X PUT http://localhost:8080/api/v1/preferences/user-123 \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"emailEnabled": false, "inAppEnabled": true}'
```

## Configuration

| Property | Default | Meaning |
|---|---|---|
| `APP_API_KEY` | `dev-secret-key-change-me` | API key clients send in `X-API-Key` |
| `NOTIFY_EMAIL_PROVIDER` | `inmemory` | `inmemory` (capture) or `smtp` (send for real) |
| `NOTIFY_MAX_ATTEMPTS` | `3` | Send attempts before dead-lettering |
| `NOTIFY_BACKOFF_BASE_MS` | `200` | Base delay for exponential backoff |
| `NOTIFY_RATE_LIMIT_PER_MINUTE` | `100` | Sends per IP per minute |
| `SPRING_MAIL_HOST` / `SPRING_MAIL_PORT` | `localhost:1025` | SMTP server (smtp provider only) |

## Project structure

```
src/main/java/com/taimoor/notify/
├── NotifyApplication.java
├── config/          # properties, provider selection, security, OpenAPI
├── security/        # X-API-Key authentication filter
├── filter/          # request-id + rate-limit filters
├── model/           # EmailMessage, Notification, NotificationPreference
├── repository/      # Spring Data JPA repositories
├── email/           # EmailProvider, in-memory + SMTP implementations
├── template/        # template catalogue + rendering ({{variables}})
├── service/         # delivery (retry/dead-letter), notifications, preferences
├── dto/             # request/response records
├── controller/      # REST endpoints
└── exception/       # RFC 7807 global error handling
```

## Tests

```bash
mvn test
```

Tests cover template rendering (including missing variables and HTML
escaping), the in-memory provider, retry and dead-letter behaviour with a
failing provider, preference-gated delivery, and every controller
(auth, validation, happy paths) via MockMvc.

## License

MIT — see [LICENSE](LICENSE).
