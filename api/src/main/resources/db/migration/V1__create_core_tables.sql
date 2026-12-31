create table county (
    code             text primary key,
    name             text not null,
    state            text not null,
    center_latitude  double precision not null,
    center_longitude double precision not null
);

create table species (
    id              text primary key,
    common_name     text not null,
    scientific_name text not null,
    taxonomic_order integer not null
);

create table county_week (
    county_code     text not null references county (code),
    week            integer not null check (week between 1 and 48),
    checklist_count integer not null check (checklist_count >= 0),
    primary key (county_code, week)
);

-- The primary key starts with county and week, so it also serves "birds in one county for one week".
create table species_county_week (
    species_id      text not null references species (id),
    county_code     text not null references county (code),
    week            integer not null check (week between 1 and 48),
    detection_count integer not null check (detection_count >= 0),
    primary key (county_code, week, species_id)
);

-- Serves "one species across all counties for one week".
create index species_county_week_species_week_idx on species_county_week (species_id, week);
