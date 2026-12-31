-- Made-up test data. Week 13 is April 1–7 and week 14 is April 8–14.
insert into county (code, name, state, center_latitude, center_longitude) values
    ('T-A', 'Alpha',   'MO', 38.5, -90.5),
    ('T-B', 'Bravo',   'IL', 38.6, -89.9),
    ('T-C', 'Charlie', 'MO', 38.7, -91.0),
    ('T-D', 'Delta',   'IL', 38.8, -89.5),
    ('T-E', 'Echo',    'MO', 38.9, -90.1);

insert into species (id, common_name, scientific_name, taxonomic_order) values
    ('t-duck',  'Test Duck',    'Anas testus',   1),
    ('t-hawk',  'Test Hawk',    'Buteo testus',  2),
    ('t-wren',  'Example Wren', 'Troglo exemplar', 3),
    ('t-finch', 'Test Finch',   'Spinus testus', 4),
    ('t-gull',  'Test Gull',    'Larus testus',  5);

-- Charlie has no row for week 13, Delta has a row with zero checklists.
insert into county_week (county_code, week, checklist_count) values
    ('T-A', 13, 200),
    ('T-A', 14, 10),
    ('T-B', 13, 10),
    ('T-D', 13, 0),
    ('T-E', 13, 50);

-- In Alpha, duck and hawk tie at 5%. Gull has a row, but was never detected.
insert into species_county_week (species_id, county_code, week, detection_count) values
    ('t-hawk',  'T-A', 13, 10),
    ('t-duck',  'T-A', 13, 10),
    ('t-wren',  'T-A', 13, 1),
    ('t-finch', 'T-A', 13, 150),
    ('t-gull',  'T-A', 13, 0),
    ('t-wren',  'T-A', 14, 10),
    ('t-finch', 'T-B', 13, 9);
