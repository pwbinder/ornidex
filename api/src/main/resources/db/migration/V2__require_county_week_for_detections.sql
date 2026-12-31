-- Detections need a checklist total for the same county and week. Without it, the API would report
-- "no data" and hide the mistake.
alter table species_county_week
    add constraint species_county_week_county_week_fkey
    foreign key (county_code, week) references county_week (county_code, week);
