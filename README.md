# ornidex

[![API tests](https://github.com/pwbinder/ornidex/actions/workflows/api-tests.yml/badge.svg?branch=main)](https://github.com/pwbinder/ornidex/actions/workflows/api-tests.yml?query=branch%3Amain)

A Pokedex-style bird encyclopedia. See the [spec](docs/SPEC.md), the [architecture](docs/ARCHITECTURE.md) and [how the percentages work](docs/METHODS.md).

## Run the API locally

You need JDK 25 and Docker with Docker Compose. The Maven wrapper downloads Maven. Run every command from `api/`.

Start the database:

```bash
docker compose up -d --wait
```

Run the API with made-up sample data:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Then try:

- http://localhost:8080/actuator/health
- http://localhost:8080/api/v1/counties
- http://localhost:8080/api/v1/species?search=cardinal
- http://localhost:8080/api/v1/counties/US-MO-189/birds?date=2027-04-20
- http://localhost:8080/api/v1/species/sample-cardinal/counties?date=2027-04-20

Press Ctrl+C to stop the API. Stop the database with `docker compose down`, or use `docker compose down -v` to delete its data too.

## Run the tests

Docker must be running, because the tests start their own PostgreSQL. The local database is not needed.

```bash
./mvnw test
```

GitHub Actions also runs them automatically on every pull request to `main` and every push to `main`.

## Database settings

The credentials in `api/compose.yaml` and `api/config/application-local.yaml` are for the local database only. Never reuse them. Everywhere else, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.
