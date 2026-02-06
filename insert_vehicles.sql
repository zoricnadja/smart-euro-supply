DO $$
DECLARE
    num_vehicles INTEGER := 100000;
BEGIN
    -- Koristimo generate_series za masovno kreiranje podataka
    WITH rows AS (
        SELECT 
            'ABC-' || (1000 + floor(random() * 9000))::text || '-' || i AS plate,
            floor(random() * 10 + 1)::int AS ver,
            floor(random() * 6500 + 1500)::int AS weight,
            floor(random() * 60 + 1)::int AS model,
            round((random() * 180 - 90)::numeric, 6) AS lat,
            round((random() * 360 - 180)::numeric, 6) AS lon,
            i -- index
        FROM generate_series(1, num_vehicles) AS i
    ),
    ins_loc AS (
        -- Prvo insertujemo lokacije i uzimamo generisane ID-eve
        INSERT INTO public.vehicle_location (latitude, longitude)
        SELECT lat, lon FROM rows
        RETURNING id
    ),
    loc_with_idx AS (
        -- Mapiramo ID-eve lokacija sa rednim brojem (koristeći row_number da bi se poklopilo sa rows)
        SELECT id, row_number() OVER () as rn FROM ins_loc
    ),
    ins_status AS (
        -- Insertujemo statuse
        INSERT INTO public.vehicle_status (is_up, last_healthcheck)
        SELECT false, NOW() FROM rows
        RETURNING id
    ),
    status_with_idx AS (
        -- Mapiramo ID-eve statusa
        SELECT id, row_number() OVER () as rn FROM ins_status
    ),
    indexed_rows AS (
        -- Mapiramo originalne podatke sa rednim brojem
        SELECT *, row_number() OVER () as rn FROM rows
    )
    -- Na kraju spajamo sve u finalnu tabelu vehicle
    INSERT INTO public.vehicle (license_plate, version, weight_limit, location_id, model_id, status_id)
    SELECT 
        r.plate, 
        r.ver, 
        r.weight, 
        l.id, 
        r.model, 
        s.id
    FROM indexed_rows r
    JOIN loc_with_idx l ON r.rn = l.rn
    JOIN status_with_idx s ON r.rn = s.rn;

END $$;