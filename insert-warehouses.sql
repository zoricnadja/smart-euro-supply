DELETE FROM sectors;
DELETE FROM warehouses;
DELETE FROM temperature;
DELETE FROM sector_status;

-- Resetovanje brojača na 1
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
    -- Odlažemo provere stranih ključeva radi brzine masovnog unosa
    SET CONSTRAINTS ALL DEFERRED;

    RAISE NOTICE 'Započinjem generisanje 40,000 magacina i sektora...';

    FOR i IN 1..40000 LOOP
        -- Uzimamo nasumičan grad i državu koji već postoje u bazi
        SELECT id, country_id INTO v_city_id, v_country_id 
        FROM cities 
        ORDER BY random() 
        LIMIT 1;

        -- 1. Unos Magacina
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

        -- Prvih 100 magacina imaju 3 sektora (zbog tvoje InfluxDB skripte), ostali 1
        IF i <= 100 THEN
            num_sectors := 3;
        ELSE
            num_sectors := 1;
        END IF;

        FOR j IN 1..num_sectors LOOP
            -- 2. Unos Temperature
            INSERT INTO temperature (value, is_deleted) 
            VALUES (random() * 25 + 2, false)
            RETURNING id INTO current_temp_id;

            -- 3. Unos Statusa Sektora
            INSERT INTO sector_status (is_up, last_healthcheck) 
            VALUES (true, now() - (random() * interval '1 hour')) 
            RETURNING id INTO current_status_id;

            -- 4. Unos Sektora (Sa direktnom vezom na warehouse_id)
            INSERT INTO sectors (
                name, 
                description, 
                temperature_setpoint, 
                version, 
                status_id, 
                last_measured_temperature_id, 
                warehouse_id, -- FK kolona koja podržava bidirekcionu vezu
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

        -- Progres log na svakih 5000 unosa
        IF i % 5000 = 0 THEN
            RAISE NOTICE 'Progres: Obrađeno % magacina...', i;
        END IF;
    END LOOP;

    -- SINHRONIZACIJA SEKVENCI (Ovo sprečava Error 409 u Spring-u)
    -- Postavljamo brojač sekvence na najveći postojeći ID u tabeli
    PERFORM setval('warehouses_id_seq', (SELECT MAX(id) FROM warehouses));
    PERFORM setval('sectors_id_seq', (SELECT MAX(id) FROM sectors));
    PERFORM setval('temperature_id_seq', (SELECT MAX(id) FROM temperature));
    PERFORM setval('sector_status_id_seq', (SELECT MAX(id) FROM sector_status));

    RAISE NOTICE 'Sinhronizacija sekvenci završena. Spring Boot sada može bezbedno da dodaje nove zapise.';
END $$;