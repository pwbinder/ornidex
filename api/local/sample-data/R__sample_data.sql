-- MADE-UP SAMPLE DATA, FOR LOCAL DEVELOPMENT ONLY.
--
-- Every checklist count and detection count here is invented by a formula. None of it comes from
-- eBird, and it says nothing about real birds. The species ids are also made up, and start with
-- "sample-" so they can't be mistaken for eBird codes. County center points are approximate.
--
-- This file is outside src/, so it is not packaged into the application jar.

-- Stop if this ever runs against anything but the local database.
do $$
begin
    if current_database() <> 'ornidex_local' then
        raise exception 'Sample data may only be loaded into the ornidex_local database';
    end if;
end $$;

insert into county (code, name, state, center_latitude, center_longitude) values
    ('US-MO-189', 'St. Louis', 'MO', 38.6, -90.4),
    ('US-MO-510', 'St. Louis City', 'MO', 38.6, -90.2),
    ('US-MO-183', 'St. Charles', 'MO', 38.8, -90.7),
    ('US-MO-071', 'Franklin',    'MO', 38.4, -91.1),
    ('US-IL-119', 'Madison',     'IL', 38.8, -89.9),
    ('US-IL-133', 'Monroe',      'IL', 38.3, -90.2)
on conflict (code) do update set
    name = excluded.name,
    state = excluded.state,
    center_latitude = excluded.center_latitude,
    center_longitude = excluded.center_longitude;

insert into species (id, common_name, scientific_name, taxonomic_order) values
    ('sample-goose',    'Canada Goose',              'Branta canadensis',        1),
    ('sample-hummer',   'Ruby-throated Hummingbird', 'Archilochus colubris',     2),
    ('sample-eagle',    'Bald Eagle',                'Haliaeetus leucocephalus', 3),
    ('sample-owl',      'Snowy Owl',                 'Bubo scandiacus',          4),
    ('sample-robin',    'American Robin',            'Turdus migratorius',       5),
    ('sample-junco',    'Dark-eyed Junco',           'Junco hyemalis',           6),
    ('sample-cardinal', 'Northern Cardinal',         'Cardinalis cardinalis',    7)
on conflict (id) do update set
    common_name = excluded.common_name,
    scientific_name = excluded.scientific_name,
    taxonomic_order = excluded.taxonomic_order;

-- Monroe County has no checklists, to show the "no data" case.
insert into county_week (county_code, week, checklist_count)
select c.code, w.week, c.base + (w.week * 7) % 40
from (values
    ('US-MO-189', 900), ('US-MO-510', 500), ('US-MO-183', 400), ('US-MO-071', 120), ('US-IL-119', 250)
) as c (code, base)
cross join generate_series(1, 48) as w (week)
on conflict (county_code, week) do update set checklist_count = excluded.checklist_count;

-- Each bird gets an invented percentage, and is present either all year, in summer or in winter.
insert into species_county_week (species_id, county_code, week, detection_count)
select s.id, cw.county_code, cw.week,
       (cw.checklist_count * s.percent * (20 + cw.checklist_count % 7) / 2000)::integer
from (values
    ('sample-goose', 35.0, 'all'), ('sample-hummer', 12.0, 'summer'), ('sample-eagle', 3.0, 'winter'),
    ('sample-owl', 0.3, 'winter'), ('sample-robin', 60.0, 'all'), ('sample-junco', 40.0, 'winter'),
    ('sample-cardinal', 70.0, 'all')
) as s (id, percent, season)
join county_week cw on s.season = 'all'
    or (s.season = 'summer' and cw.week between 15 and 38)
    or (s.season = 'winter' and (cw.week <= 12 or cw.week >= 41))
where cw.county_code in ('US-MO-189', 'US-MO-510', 'US-MO-183', 'US-MO-071', 'US-IL-119')
on conflict (county_code, week, species_id) do update set detection_count = excluded.detection_count;
