DO $$
DECLARE
    i INTEGER;
    v_category_id INTEGER;
    v_quantity_id INTEGER;
    v_random_category_name TEXT;
    v_product_name TEXT;
    v_cat_count INTEGER;
BEGIN
    SELECT count(*) INTO v_cat_count FROM categories;
    IF v_cat_count = 0 THEN
        RAISE EXCEPTION 'Tabela categories je prazna! Unesi kategorije pre pokretanja skripte.';
    END IF;

    DELETE FROM products;
    DELETE FROM quantity;
    
    ALTER TABLE products ALTER COLUMN id RESTART WITH 1;
    ALTER TABLE quantity ALTER COLUMN id RESTART WITH 1;

    RAISE NOTICE 'Započinjem generisanje 40,000 proizvoda...';

    FOR i IN 1..40000 LOOP
        
        INSERT INTO quantity (value) 
        VALUES (floor(random() * 501)::int)
        RETURNING id INTO v_quantity_id;

        SELECT id, type INTO v_category_id, v_random_category_name 
        FROM categories 
        ORDER BY random() 
        LIMIT 1;

        v_random_category_name := COALESCE(v_random_category_name, 'Generic Category');
        v_category_id := COALESCE(v_category_id, (SELECT id FROM categories LIMIT 1));

        v_product_name := v_random_category_name || ' Model #' || i;

        INSERT INTO products (
            type,
            description,
            price,
            weight,
            is_available,
            category_id,
            quantity_id,
            version,
            is_deleted
        )
        VALUES (
            v_product_name,
            'High-quality ' || v_random_category_name || ' for smart supply chain.',
            (random() * 1500 + 10),
            (random() * 5 + 0.5),
            true,
            v_category_id,
            v_quantity_id,
            1,
            false
        );

        IF i % 1000 = 0 THEN
            RAISE NOTICE 'Uneto proizvoda: % (Poslednji: %)', i, COALESCE(v_product_name, 'ERROR');
        END IF;

    END LOOP;

    RAISE NOTICE 'Uspešno završeno!';
END $$;