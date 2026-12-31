# Ornidex tech spec

Updated December 31, 2026

This file is the source of truth for Ornidex. Diagrams are in [ARCHITECTURE.md](ARCHITECTURE.md), and the explanation for website visitors is in [METHODS.md](METHODS.md).

Each design choice has one of three labels:

- **Decided:** Peter has settled it. Only Peter changes it.
- **Proposed:** the current plan, not yet confirmed.
- **Open:** no choice made yet.

## Product

- A Pokedex-style bird encyclopedia website, built in at least three parts
- First features: likely birds by county, and likely counties for a species by date
- Goals: learn AWS and practice AI-assisted development

## Decided

### Coverage and data

- Missouri and Illinois counties whose center point is within 100 miles of St. Louis
- Location input: county (for now)
- Source: eBird data in periodic batches, downloaded manually for now
- "Likely" is based on frequency of sightings
- The website includes an eBird citation
- The website explains the counting rules to visitors, using the text in [METHODS.md](METHODS.md)

### Counting rules

- **Shared checklists:** a checklist shared by several birders counts once.
- **Species only:** subspecies are rolled up to their species. Hybrids and entries not identified to one species, such as "gull sp.", are dropped.
- **Weeks:** each year has 48 weeks, four per month: days 1–7, 8–14, 15–21 and 22 to the end of the month. Week 1 starts on January 1.
- **Labels:** Abundant (20%+), Common (5% to under 20%), Uncommon (1% to under 5%), Rare (under 1%).

### Data model

| Table | Columns |
| --- | --- |
| `county` | code, name, state, center latitude and longitude |
| `species` | id, common name, scientific name, taxonomic order |
| `county_week` | county code, week, checklist count |
| `species_county_week` | species id, county code, week, detection count |
| `county_week_year` | county code, week, year, checklist count |
| `species_county_week_year` | species id, county code, week, year, detection count |

- The import fills the two yearly tables, then adds up the last 10 years to build `county_week` and `species_county_week`.
- The API reads the combined tables for both first features. The yearly tables allow for trends later.
- The yearly tables are created when the import is built. The API skeleton does not need them.
- `county.code` is eBird's county code, such as `US-MO-189`.
- `species.id` is eBird's species code, such as `norcar`. It comes from eBird's separate taxonomy list.
- Every `species_county_week` row needs a `county_week` row for the same county and week. The database enforces this.
- The API skeleton's migration is `api/src/main/resources/db/migration/V1__create_core_tables.sql`.

### API

All paths except the health check are under `/api/v1`.

- `GET /counties`
- `GET /species?search=`
- `GET /counties/{code}/birds?date=`
- `GET /species/{id}/counties?date=`

`date` is a full date such as `2027-04-20`. It defaults to today, and the year is ignored. Results include the percentage, the label and the checklist count.

- **Today:** a missing date means today in the America/Chicago time zone.
- **Order:** highest percentage first. Ties are ordered by taxonomic order for birds, and by name for counties.
- **Percentage:** rounded to one decimal. The label uses the exact value, so 4.96% shows as 5.0% but is labeled Uncommon.
- **No checklists:** a county's birds come back with `hasData: false`, `checklistCount: 0` and an empty list. In a species' counties, that county is listed last with `hasData: false` and a null percentage and label.
- **Not reported:** if there are checklists but none include the bird, it is left out of the results.
- **Species search:** matches any part of the common or scientific name, ignoring case. With no search text, it returns all species.
- **Errors:** 404 for an unknown county or species, and 400 for an invalid date, in Spring's standard JSON problem format.
- **Health check:** `GET /actuator/health`.

### Architecture

- API: Java and Spring Boot, prioritizing response speed
- Versions: Java 25 and Spring Boot 4.2, built with Maven
- Database access: JdbcClient, with SQL written by hand
- Database changes: Flyway, with numbered SQL files
- Database tests: Testcontainers, using a real PostgreSQL in Docker
- Hosting: single-instance Elastic Beanstalk
- CloudFront timing: deploy the API first without CloudFront and measure its speed, then add CloudFront when frontend work starts
- Database: PostgreSQL 18 on the smallest RDS size, created separately from Beanstalk
- Infrastructure: AWS CDK in Java
- Deployment: through Jenkins (for now), running in Docker on Peter's computer. Peter starts each deployment, and none are automatic.
- Operations: ability to shut down and restore the project, handled by DevOps jobs to be added later (details later)

### Development

- Claude Code on Claude Pro
- Windows 11 with WSL 2 (Ubuntu), and Docker for the local database
- Local database: PostgreSQL 18.7 in Docker Compose, the same version as the tests
- Made-up sample data and local database settings stay outside the packaged application. Everywhere else, database credentials come from environment variables.
- Automated tests: GitHub Actions runs the API tests on every pull request to `main` and every push to `main`. It never deploys.
- One public GitHub repository, `ornidex`, which also serves as a portfolio project
- Backend first (API, Spring Boot and database), with the frontend later

## Proposed

- Data: eBird Basic Dataset plus Sampling Event Data, using complete checklists only
- Hosting: CloudFront for caching (added with the frontend), S3 for website files and raw data
- AWS region: us-east-2
- Response target: under 300 ms for most requests
- Coverage reference point: Gateway Arch
- Repository layout: `api/`, `frontend/`, `data/`, `infra/` and `docs/`

## Open

- Data conversion process and monthly refresh
  - Requirement: the import must reject any detection count higher than its checklist count.
- Minimum checklist count before showing a percentage
- How Jenkins gets access to AWS
- Frontend framework
- Later features

## Next actions

1. Submit the eBird dataset request, if not done yet.
