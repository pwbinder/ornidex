# Ornidex tech spec

Updated December 31, 2026

This file is the source of truth for Ornidex. Diagrams are in [ARCHITECTURE.md](ARCHITECTURE.md).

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

### Architecture

- API: Java and Spring Boot, prioritizing response speed
- Hosting: single-instance Elastic Beanstalk
- CloudFront timing: deploy the API first without CloudFront and measure its speed, then add CloudFront when frontend work starts
- Database: PostgreSQL on the smallest RDS size, created separately from Beanstalk
- Infrastructure: AWS CDK in Java
- Operations: ability to shut down and restore the project, handled by DevOps jobs to be added later (details later)

### Development

- Claude Code on Claude Pro
- Windows 11 with WSL 2 (Ubuntu), and Docker for the local database
- One private GitHub repository, `ornidex`
- Backend first (API, Spring Boot and database), with the frontend later

## Proposed

### Data model

| Table | Columns |
| --- | --- |
| `county` | code, name, state, center latitude and longitude |
| `species` | id, common name, scientific name, taxonomic order |
| `county_week` | county code, week, checklist count |
| `species_county_week` | species id, county code, week, detection count |

48 weeks per year, combining several years of data.

### API

All paths are under `/api/v1`.

- `GET /counties`
- `GET /species?search=`
- `GET /counties/{code}/birds?date=`
- `GET /species/{id}/counties?date=`

### Other proposals

- Data: eBird Basic Dataset plus Sampling Event Data, using complete checklists only
- Labels: Abundant (20%+), Common (5% to under 20%), Uncommon (1% to under 5%), Rare (under 1%)
- Spring Boot: JdbcClient, Flyway and Testcontainers
- Hosting: CloudFront for caching (added with the frontend), S3 for website files and raw data
- AWS region: us-east-2
- Response target: under 300 ms for most requests
- Coverage reference point: Gateway Arch
- Repository layout: `api/`, `frontend/`, `data/`, `infra/` and `docs/`

## Open

- Data conversion process and monthly refresh
- Minimum checklist count before showing a percentage
- Frontend framework
- Later features

### Raised while reviewing the spec

Claude raised these, and Peter has not answered them. Each suggestion is only a starting point.

- **Week rule:** how do dates map to the 48 weeks? Suggestion: split each month at days 1–7, 8–14, 15–21 and 22 to the end.
- **Shared checklists:** does a checklist shared by several birders count once? Suggestion: yes, so group outings don't inflate the percentages.
- **Species only:** what happens to entries such as "gull sp.", hybrids and subspecies? Suggestion: roll subspecies up to species and drop the rest.

## Next actions

1. Submit the eBird dataset request, if not done yet.
2. Confirm the data model and API, then build the Spring Boot skeleton.
