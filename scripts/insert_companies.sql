DO $$
DECLARE
    -- Možemo definisati promenljive ako su potrebne, ali CTE je ovde elegantniji
BEGIN
    -- 1. Koristimo WITH da jednom keširamo mapu city_id -> country_id
    WITH city_map AS (
        SELECT id, country_id 
        FROM public.cities
    )
    -- Prvi veliki INSERT
    INSERT INTO public.company (
        address, latitude, longitude, name, status, version, city_id, cuntry_id, owner_id
    )
    SELECT 
        'Address ' || s.i,
        (44.0 + random() * 2),
        (20.0 + random() * 2),
        'Company Name ' || s.i,
        'ACTIVE',
        1,
        m.id,
        m.country_id,
        s.i
    FROM generate_series(1, 2000000) AS s(i)
    -- Joinujemo sa našim "keširanim" setom gradova
    JOIN city_map m ON m.id = ((s.i % 138) + 1);

    -- 2. Drugi INSERT (za owner_id = 1)
    WITH city_map AS (
        SELECT id, country_id 
        FROM public.cities
    )
    INSERT INTO public.company (
        address, latitude, longitude, name, status, version, city_id, cuntry_id, owner_id
    )
    SELECT 
        'Address ' || s.i,
        (44.0 + random() * 2),
        (20.0 + random() * 2),
        'Company Name - first owner' || s.i,
        'ACTIVE',
        1,
        m.id,
        m.country_id,
        1
    FROM generate_series(1, 100) AS s(i)
    JOIN city_map m ON m.id = ((s.i % 138) + 1);

END $$;