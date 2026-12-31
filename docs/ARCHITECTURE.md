# Ornidex architecture

Updated December 31, 2026

**Status: proposed.** These diagrams show one way to build what [SPEC.md](SPEC.md) describes. If the two disagree, SPEC.md wins.

In the flowcharts, the border shows the status of each part:

- **Solid border:** decided in the spec
- **Dashed border:** proposed
- **Dotted red border with "?":** open

Arrows between parts are proposed, even where both parts are decided.

## 1. Running system

This is the full system, once the frontend exists. The first deployment has only the API and database, and requests go straight to the API. CloudFront and the website files are added when frontend work starts. That order is decided.

```mermaid
flowchart TB
    user["Visitor's browser"]

    subgraph aws["AWS, us-east-2 (region proposed)"]
        cf["CloudFront<br/>caches responses"]
        web["S3<br/>website files"]
        api["Elastic Beanstalk, single instance<br/>Spring Boot API"]
        db[("RDS PostgreSQL 18<br/>smallest size")]
    end

    user -->|HTTPS| cf
    cf -->|"website files"| web
    cf -->|"/api/v1/*"| api
    api -->|SQL| db

    classDef decided fill:#e8f1fb,stroke:#1f5fa8,stroke-width:2px,color:#111
    classDef proposed fill:#fff,stroke:#555,stroke-width:2px,stroke-dasharray:8 4,color:#111
    classDef outside fill:#eee,stroke:#999,color:#111
    class api,db decided
    class cf,web proposed
    class user outside
```

CloudFront is a global service, so it is drawn with the region only for simplicity. RDS is created separately from Beanstalk, so replacing the API environment does not delete the database.

## 2. Data import

```mermaid
flowchart LR
    ebird["eBird<br/>Basic Dataset and<br/>Sampling Event Data"]
    pc["Peter's computer<br/>manual download"]
    raw["S3<br/>private raw data"]
    conv["? Conversion<br/>where and how it runs"]
    yearly[("PostgreSQL<br/>yearly tables")]
    weekly[("PostgreSQL<br/>combined weekly tables")]

    ebird -->|"periodic batch"| pc
    pc -->|upload| raw
    raw --> conv
    conv -->|"complete checklists only"| yearly
    yearly -->|"add up last 10 years"| weekly

    classDef decided fill:#e8f1fb,stroke:#1f5fa8,stroke-width:2px,color:#111
    classDef proposed fill:#fff,stroke:#555,stroke-width:2px,stroke-dasharray:8 4,color:#111
    classDef open fill:#fff,stroke:#c0392b,stroke-width:3px,stroke-dasharray:2 3,color:#111
    class pc,yearly,weekly decided
    class ebird,raw proposed
    class conv open
```

eBird as the source is decided. The choice of these two datasets is proposed. The species codes also need eBird's taxonomy list, and the county center points need another source. The conversion applies the counting rules in [SPEC.md](SPEC.md).

## 3. Data model (decided)

```mermaid
erDiagram
    county ||--o{ county_week : "has weekly totals"
    county ||--o{ species_county_week : "has detections"
    species ||--o{ species_county_week : "is detected in"
    county_week ||--o{ species_county_week : "is the total for"
    county ||--o{ county_week_year : "has yearly totals"
    county ||--o{ species_county_week_year : "has yearly detections"
    species ||--o{ species_county_week_year : "is detected in"

    county {
        text code PK
        text name
        text state
        float center_latitude
        float center_longitude
    }
    species {
        text id PK
        text common_name
        text scientific_name
        int taxonomic_order
    }
    county_week {
        text county_code PK, FK
        int week PK
        int checklist_count
    }
    species_county_week {
        text species_id PK, FK
        text county_code PK, FK
        int week PK
        int detection_count
    }
    county_week_year {
        text county_code PK, FK
        int week PK
        int year PK
        int checklist_count
    }
    species_county_week_year {
        text species_id PK, FK
        text county_code PK, FK
        int week PK
        int year PK
        int detection_count
    }
```

The spec names the columns. The first four tables exist in the API's migrations, with these types and keys (`float` is `double precision`). The types and keys of the yearly tables are suggestions, and those tables are created with the import.

The primary key of `species_county_week` starts with county and week, which serves birds in a county. A second index on species and week serves counties for a species. A foreign key on county and week means detections cannot be stored without a checklist total for the same county and week.

For one species, county and week:

`frequency = detection_count / checklist_count`

That percentage gives the label: Abundant, Common, Uncommon or Rare.

## 4. Request: likely birds in a county (proposed)

Until CloudFront is added, every request goes straight to the API and follows the "Not cached" path.

```mermaid
sequenceDiagram
    actor V as Visitor
    participant C as CloudFront
    participant A as Spring Boot API
    participant D as PostgreSQL

    V->>C: GET /api/v1/counties/{code}/birds?date=
    alt Response is cached
        C-->>V: Cached list
    else Not cached
        C->>A: Forward request
        A->>A: Turn date into week
        A->>D: Look up county and its checklist count
        D-->>A: County and checklist count
        opt County has checklists that week
            A->>D: Read detections for county and week
            D-->>A: Birds and detection counts
            A->>A: Calculate frequency and label
        end
        A-->>C: Bird list
        C-->>V: Bird list
    end
```

`GET /species/{id}/counties?date=` works the same way, but reads one species across all covered counties. An unknown county or species returns 404, and an invalid date returns 400. The target is under 300 ms for most requests.

## 5. Development and deployment

```mermaid
flowchart LR
    subgraph pc["Windows 11 with WSL 2 (Ubuntu)"]
        cc["Claude Code"]
        code["ornidex working copy"]
        local[("PostgreSQL 18<br/>in Docker Compose")]
        jenkins["Jenkins in Docker<br/>started by Peter"]
    end
    gh["GitHub<br/>public repo ornidex"]
    tests["GitHub Actions<br/>runs the API tests,<br/>never deploys"]
    cdk["AWS CDK in Java"]
    aws["AWS resources"]

    cc --> code
    code -->|"runs against"| local
    code -->|push| gh
    gh -->|"pull requests and main"| tests
    gh -->|"approved code"| jenkins
    jenkins --> cdk
    cdk --> aws

    classDef decided fill:#e8f1fb,stroke:#1f5fa8,stroke-width:2px,color:#111
    class cc,code,local,jenkins,gh,tests,cdk,aws decided
```

## Open architecture questions

The spec does not answer these yet.

- **Conversion:** where does it run, and what starts the monthly refresh?
- **Jenkins access to AWS:** how does Jenkins sign in to AWS, and what is it allowed to change? Suggestion: make Jenkins reachable only from Peter's computer, because it can deploy.
- **Shutdown and restore:** DevOps jobs will handle this later. What do they remove, and what do they keep? A stopped RDS instance [restarts by itself after seven days](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_StopInstance.html), and its storage is still billed. A longer shutdown needs another method, such as a snapshot.
- **HTTPS to the API:** a single-instance environment has no load balancer to handle HTTPS, so [HTTPS has to be set up on the instance](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/https-singleinstance.html). Is it needed for the first deployment, when requests go straight to the API? Is it needed later, between CloudFront and the API?
- **Network access:** can the database be reached only from the API, and how does the import reach it?
- **Cache time:** how long does CloudFront keep responses, and is the cache cleared after an import?

## eBird terms that affect the design

From the [eBird Data Access Terms of Use](https://www.birds.cornell.edu/home/ebird-data-access-terms-of-use), checked December 31, 2026:

- The original data must not be published or passed on. Keep raw files in a private bucket and out of Git.
- Commercial use needs written permission.
- Products made from the data need an acknowledgement and citation, so the website will include an eBird citation.
- Derived datasets that are passed on must carry the same terms. Check whether this applies to the public API.
