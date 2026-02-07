DELETE FROM sectors;
DELETE FROM warehouses;
DELETE FROM temperature;
DELETE FROM sector_status;

ALTER TABLE temperature ALTER COLUMN id RESTART WITH 1;
ALTER TABLE sector_status ALTER COLUMN id RESTART WITH 1;
ALTER TABLE warehouses ALTER COLUMN id RESTART WITH 1;
ALTER TABLE sectors ALTER COLUMN id RESTART WITH 1;

DO $$
DECLARE
    i INTEGER;
    current_warehouse_id INTEGER;
    current_status_id INTEGER;
    current_temp_id INTEGER;
    num_sectors INTEGER;
    j INTEGER;
    v_city_id INTEGER;
    v_country_id INTEGER;
BEGIN
    SET CONSTRAINTS ALL DEFERRED;

    FOR i IN 1..40000 LOOP
        SELECT id, country_id INTO v_city_id, v_country_id 
        FROM cities 
        ORDER BY random() 
        LIMIT 1;

        INSERT INTO warehouses (name, address, city_id, country_id, latitude, longitude, version, is_deleted)
        VALUES (
            'Warehouse_' || i, 
            'Street ' || i, 
            v_city_id, 
            v_country_id, 
            (random() * 20 + 35), 
            (random() * 30 - 10), 
            1,
            false
        ) RETURNING id INTO current_warehouse_id;

        IF i <= 100 THEN
            num_sectors := 3;
        ELSE
            num_sectors := 1;
        END IF;

        FOR j IN 1..num_sectors LOOP
            INSERT INTO temperature (value, is_deleted) 
            VALUES (random() * 25 + 2, false)
            RETURNING id INTO current_temp_id;

            INSERT INTO sector_status (is_up, last_healthcheck) 
            VALUES (false, now() - (random() * interval '1 hour')) 
            RETURNING id INTO current_status_id;

            INSERT INTO sectors (
                name, 
                description, 
                temperature_setpoint, 
                version, 
                status_id, 
                last_measured_temperature_id, 
                warehouse_id,
                is_deleted
            )
            VALUES (
                'Sector_' || i || '_' || j,
                'Sector description ' || j || ' of warehouse ' || i,
                random() * 20 + 4, 
                1,
                current_status_id, 
                current_temp_id,   
                current_warehouse_id, 
                false
            );
        END LOOP;

        IF i % 5000 = 0 THEN
            RAISE NOTICE 'Progress: Processed % warehouses...', i;
        END IF;
    END LOOP;

    RAISE NOTICE 'Successfully inserted 40,000 warehouses (first 100 with 3 sectors, others with 1).';
END $$;