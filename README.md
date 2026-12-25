# TripMate AI

A Spring Boot travel-planning app for destination discovery, trip itineraries, group budgets, nearby attractions, an assistant fallback, wishlists, saved trips, and shareable plans.

## What works

- Responsive Bootstrap 5 experience served by Spring Boot from `src/main/resources/static`.
- Registration, login, logout, and profile name updates. Passwords are stored with BCrypt; account actions use a server-side session.
- Searchable and filterable destination catalog, hidden-gem and budget filters, destination details, attractions with Google Maps links, and two-place comparison.
- Day-by-day itinerary generation with estimated category expenses, per-person cost, group size, and budget fit. Plans can be regenerated, saved, deleted, and shared.
- Budget estimator, local travel-assistant fallback, destination-specific packing checklist, and a clear weather-not-configured state.
- H2 file database out of the box. MySQL profile and complete reference schema are included.

The itinerary assistant is deterministic and runs without a paid API. The weather endpoint returns an explicit unavailable state until a provider is configured; no API credentials are committed.

## Two-role account setup

The application uses exactly `ROLE_USER` and `ROLE_ADMIN`.

- Public registration always creates a `ROLE_USER` account.
- The Admin account is not publicly registrable.
- Configure one Admin account through environment variables before starting Spring Boot:

```powershell
$env:TRIPMATE_ADMIN_NAME = 'TripMate Administrator'
$env:TRIPMATE_ADMIN_EMAIL = 'admin@example.com'
$env:TRIPMATE_ADMIN_PASSWORD = 'replace-with-a-long-random-password'
mvn spring-boot:run
```

If that email already exists, the initializer promotes it to `ROLE_ADMIN`, reactivates it, updates its name, and securely re-encodes the configured password. Never commit a real Admin password.

- User login: `http://localhost:8080/login`
- Admin login: `http://localhost:8080/admin/login`
- User dashboard: `http://localhost:8080/user/dashboard`
- Admin dashboard: `http://localhost:8080/admin/dashboard`

The `/api/auth/login` endpoint remains available as a compatibility redirect endpoint. New UI flows use `/api/auth/user-login` and `/api/auth/admin-login`, which enforce role separation. Admin endpoints under `/api/admin/**` require `ROLE_ADMIN`; private trip and wishlist endpoints require `ROLE_USER` and are owner-checked by the service and repository layer.

## Requirements

- JDK 17 or later (Java must be on `PATH`, and `JAVA_HOME` should point to the JDK directory).
- Maven 3.8 or later.
- MySQL 8 only if using the MySQL profile.

## Run locally

From the project root:

```powershell
mvn spring-boot:run
```

Open <http://localhost:8080>. H2 data is stored under `./data/tripmate` and the initial destination catalog is inserted on first launch. The H2 console is available at <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/tripmate`, user `sa`, blank password).

For a packaged run:

```powershell
mvn clean package
java -jar target/tripmate-ai-1.0.0.jar
```

### MySQL

1. Create a MySQL 8 user with permission to create/use the `tripmate_ai` database, or run `database/schema.sql` as an administrator.
2. Set database credentials in the environment. Do not put real credentials in source control.

```powershell
$env:SPRING_PROFILES_ACTIVE = 'mysql'
$env:DB_URL = 'jdbc:mysql://localhost:3306/tripmate_ai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:DB_USERNAME = 'tripmate'
$env:DB_PASSWORD = 'your-local-password'
mvn spring-boot:run
```

`database/sample-data.sql` is an alternate SQL seed for the destination catalog. The application seeds the same catalog automatically if the destinations table is empty; use one seed path, not both. Hibernate is configured with `ddl-auto=update` for local demonstration convenience. For production, replace this with Flyway/Liquibase migrations and set `ddl-auto=validate`.

## API overview

JSON endpoints are same-origin under `/api`. Monetary amounts are Indian rupees. Errors return a JSON object with `timestamp`, `status`, `error`, and `path`.

| Method   | Endpoint                                         | Access  | Purpose                                          |
| -------- | ------------------------------------------------ | ------- | ------------------------------------------------ |
| `POST`   | `/api/auth/register`                             | Public  | Create a BCrypt-protected account and sign in    |
| `POST`   | `/api/auth/login`                                | Public  | Sign in and create a session                     |
| `POST`   | `/api/auth/logout`                               | Session | Sign out                                         |
| `GET`    | `/api/auth/me`                                   | Public  | Current account status                           |
| `PATCH`  | `/api/auth/profile`                              | Session | Update profile name                              |
| `GET`    | `/api/destinations?q=&category=&budget=&hidden=` | Public  | Browse/search/filter destinations                |
| `GET`    | `/api/destinations/{id}`                         | Public  | Destination details                              |
| `GET`    | `/api/destinations/{id}/attractions`             | Public  | Nearby attractions and map links                 |
| `POST`   | `/api/plan`                                      | Public  | Generate an itinerary and estimate               |
| `POST`   | `/api/budget`                                    | Public  | Calculate group expense estimate                 |
| `POST`   | `/api/chat`                                      | Public  | Local travel assistant fallback                  |
| `GET`    | `/api/checklist/{category}`                      | Public  | Packing checklist                                |
| `GET`    | `/api/weather?destination=`                      | Public  | Weather integration status                       |
| `GET`    | `/api/compare?left={id}&right={id}`              | Public  | Compare destinations                             |
| `GET`    | `/api/trips`                                     | Session | List the current user's trips                    |
| `POST`   | `/api/trips`                                     | Session | Save a generated plan; returns a share code      |
| `PUT`    | `/api/trips/{id}`                                | Session | Update an owned trip and its generated itinerary |
| `GET`    | `/api/trips/shared/{shareCode}`                  | Public  | Read a shared itinerary                          |
| `GET`    | `/api/wishlist`                                  | Session | List saved destinations                          |
| `POST`   | `/api/wishlist/{destinationId}`                  | Session | Save a destination                               |
| `DELETE` | `/api/wishlist/{destinationId}`                  | Session | Remove a destination                             |

Planner body example:

```json
{
  "destination": "Coorg",
  "days": 3,
  "travelers": 2,
  "budget": 20000,
  "startDate": "2027-01-20",
  "preferences": "Nature and scenic walks"
}
```

Registration body: `{ "name": "Asha Rao", "email": "asha@example.com", "password": "at-least-8-chars" }`. Login body: `{ "email": "asha@example.com", "password": "at-least-8-chars" }`. Browser requests keep the session cookie automatically.

## Project layout

```text
src/main/java/com/tripmate/
  config/       Security, seeded sample data
  controller/   REST endpoints and API errors
  entity/       JPA entities
  repository/   Spring Data repositories
  service/      Itinerary, budget, discovery, and saved-trip logic
src/main/resources/
  application.properties
  application-mysql.properties
  static/       Bootstrap HTML, CSS, and JavaScript UI
 database/
  schema.sql
  sample-data.sql
```

## Notes

- Destination photography is loaded from Unsplash and Bootstrap from jsDelivr, so an internet connection is needed for those visual assets. Core APIs and planning logic run locally.
- Estimated costs are illustrative, per-person short-stay estimates, not live quotes. Weather and generative AI APIs are intentionally not called until configured.
- This is a local/academic demonstration baseline. Before public deployment, add CSRF protection, rate limiting, email verification, account recovery, production database migrations, secrets management, and live-provider timeouts/quotas.
