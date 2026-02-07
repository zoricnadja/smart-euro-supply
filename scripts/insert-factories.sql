DELETE FROM product_factory;
DELETE FROM factory_status;
DELETE FROM factories;

ALTER TABLE factories ALTER COLUMN id RESTART WITH 1;

DO $$
DECLARE
    i INTEGER;
    current_factory_id INTEGER;
    v_city_id INTEGER;
    v_country_id INTEGER;
BEGIN
    SET CONSTRAINTS ALL DEFERRED;

    RAISE NOTICE 'Starting factory generation...';

    FOR i IN 1..20000 LOOP
        SELECT id, country_id INTO v_city_id, v_country_id 
        FROM cities 
        ORDER BY random() 
        LIMIT 1;

        INSERT INTO factories (
            name,
            address,
            city_id,
            country_id,
            latitude,
            longitude,
            version,
            is_deleted
        )
        VALUES (
            'Factory_' || i,
            'Factory Address ' || i,
            v_city_id,
            v_country_id,
            (random() * 20 + 35),
            (random() * 30 - 10),
            1,
            false
        ) RETURNING id INTO current_factory_id;

        INSERT INTO factory_status (
            id,
            is_up,
            last_healthcheck
        )
        VALUES (
            current_factory_id,
            false,
            null -- now() - (random() * interval '1 day')
        );

        IF i % 5000 = 0 THEN
            RAISE NOTICE 'Inserted % factories...', i;
        END IF;
    END LOOP;

    RAISE NOTICE 'Successfully inserted 20,000 factories.';
END $$;