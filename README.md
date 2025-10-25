# CourierTrackingSystem

A Redis-powered Spring Boot web application for real-time courier tracking and management.  
The system accepts streaming geolocations (time, courierId, lat, lng), displays courier positions on a map, logs store-entrances (Migros) and provides querying for total travel distances.

## Key features
- Real-time courier location visualization on Google Maps (frontend).
- Admin panel for managing the system and viewing courier activity.
- Stores (Migros) proximity detection: logs when a courier enters a 100m radius of a store (re-entries within 1 minute ignored).
- Total travel distance calculation per courier.
- RESTful API with Swagger documentation.
- Uses Redis for fast location updates and tracking (also stores per-courier running totals like distance/last position).
- Dockerized (Docker Compose) for easy setup.
- Logging and request tracing included.

## Tech stack
- Java, Spring Boot (REST API)
- Redis (location updates, caching, quick state storage)
- MySQL (persistent data)
- Docker & Docker Compose
- Frontend (static SPA served via Docker; Google Maps API for map and markers)
- Swagger (API docs)
- Logging (SLF4J / Logback or similar)

## Design patterns
Implemented design patterns (examples used in this project):
- **Repository Pattern** — Spring Data JPA repositories for DB access.
- **Observer / Event Listener** — event driven handling for "store entrance" detection and logging.
- (Also used) **Strategy Pattern** for pluggable distance-calculation strategies (Haversine vs planar approximation).

## Data
`stores.json` — contains Migros store locations used for proximity checks. Example:
```json
[
  {
    "name": "Ataşehir MMM Migros",
    "lat": 40.9923307,
    "lng": 29.1244229
  },
  ...
]
```

## Quick start (Docker Compose)
> Make sure Docker is installed and running.

From the project root (where your `docker-compose.yml` sits):

```bash
# build and run in detached mode
docker-compose up --build -d
```

This will start:
- Redis (courier-redis) — port `6379`
- Backend (courier-backend) — port `8080`
- Frontend (couriersystem-frontend) — port `80`

> Notes:
> - The compose uses `host.docker.internal` to connect the backend to a MySQL instance on the host. On Linux this may require special settings or using the host network; adjust `SPRING_DATASOURCE_URL` accordingly.
> - Do **not** commit secrets (e.g. DB passwords) to VCS. Use an `.env` file or Docker secrets for production.

## Environment variables (example from docker-compose)
- `SPRING_DATASOURCE_URL` — `jdbc:mysql://host.docker.internal:3306/localfind`
- `SPRING_DATASOURCE_USERNAME` — e.g. `root`
- `SPRING_DATASOURCE_PASSWORD` — (your DB password)
- `SPRING_REDIS_HOST` — `redis`
- `SPRING_REDIS_PORT` — `6379`
- `GOOGLE_MAPS_API_KEY` — (used by frontend to render maps; set in frontend config as needed)

## API & docs
Swagger UI (after running backend):
- `http://localhost:8080/swagger-ui.html` or `http://localhost:8080/swagger-ui/index.html`

Use Swagger to inspect available endpoints (location update, query total distance, admin endpoints, etc).

### Example (mock) endpoints
> Actual endpoint paths may vary — verify in Swagger.

- `POST /api/locations`  
  Payload (example):
  ```json
  {
    "courierId": "courier-123",
    "timestamp": "2025-10-25T12:34:56Z",
    "lat": 40.9923307,
    "lng": 29.1244229
  }
  ```
  Description: push courier location (API used by courier device/service).

- `GET /api/couriers/{courierId}/distance`  
  Returns total travel distance (Double) for the courier.

- `GET /api/admin/couriers`  
  Admin list & status.

(Use Swagger for exact endpoint URLs and request/response details.)

## How proximity (store entrance) is handled
- For each incoming location update:
  - Check distance to each store from `stores.json`.
  - If distance ≤ 100 meters and last entrance for this courier-store was more than 1 minute ago, log an "entrance" event and persist the event.
- Redis is used to quickly store recent courier positions and last entrance timestamps to enforce the 1-minute reentry rule without hitting MySQL on every update.

## How total distance is calculated
- On each location update the backend computes distance from the courier's last stored position and increments an aggregated total (stored in Redis and periodically persisted to MySQL).
- The API `getTotalTravelDistance(courierId)` returns the persisted + in-memory total (Double).

## Frontend
- Static SPA served on port 80.
- Renders couriers on Google Maps, updates positions in near-real-time (via polling or websockets depending on your frontend implementation).
- Admin panel to view couriers, recent store entrances, and system logs.

## Running locally (non-Docker)
If you prefer to run components locally:
1. Start MySQL and Redis locally.
2. Set environment variables (or use application-local.properties).
3. Run backend:
```bash
cd CourierSystem-API/courier
mvn spring-boot:run
```
4. Build/start frontend separately (see `CourierSystem-WEB` README or Dockerfile).

## Testing
- Unit & integration tests provided under the backend module (`src/test/...`).
- You can test the proximity logic by posting sample locations near coordinates in `stores.json`.

## Security & production notes
- Replace hard-coded credentials with environment variables or secrets.
- Rate-limit and authenticate location update endpoints in production (JWT, API keys).
- Use HTTPS in production.
- Consider moving the MySQL container into Docker Compose if you want the whole stack containerized.

## Project structure (high level)
```
/
├─ CourierSystem-API/courier   # Spring Boot backend
├─ CourierSystem-WEB           # Frontend (Google Maps integration)
├─ docker-compose.yml
├─ stores.json
└─ README.md
```

## Troubleshooting
- If backend cannot reach MySQL while inside Docker: adjust JDBC URL (`host.docker.internal` on Windows/Mac; on Linux use host networking or containerized MySQL).
- If Google Maps does not show: ensure `GOOGLE_MAPS_API_KEY` is configured and allowed for `localhost` in Google Cloud Console.
- Check logs:
  - Backend: `docker logs -f courier-backend`
  - Redis: `docker logs -f courier-redis`
  - Frontend: `docker logs -f couriersystem-frontend`

## Next steps / TODOs
- Add authentication & role-based access (admin vs courier).
- Implement WebSocket stream for true push updates to frontend.
- Add tests that simulate store entrance/reentry scenarios.
- Move secrets to `.env` or Docker secrets.

## Contact
For questions, improvements or contributions open an issue or PR in this repository.
