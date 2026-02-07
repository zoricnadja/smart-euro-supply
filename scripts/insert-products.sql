DO $$
DECLARE
    i INTEGER;
    current_product_id INTEGER;
    v_category_id INTEGER;
    v_quantity_id INTEGER;
    v_random_category_name TEXT;
    v_product_name TEXT;
    v_cat_count INTEGER;
    v_factory_count INTEGER;
    v_factory_id INTEGER;
    v_product_id INTEGER;
BEGIN
    SELECT count(*) INTO v_cat_count FROM categories;
    IF v_cat_count = 0 THEN
        RAISE EXCEPTION 'Categories table is empty. Enter categories before starting this script.';
    END IF;

    DELETE FROM product_factory;
    DELETE FROM quantity;
    DELETE FROM products;
    
    ALTER TABLE products ALTER COLUMN id RESTART WITH 1;

    RAISE NOTICE 'Starting product generation...';

    FOR i IN 1..10000 LOOP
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
            version,
            is_deleted
        )
        VALUES (
            v_product_name,
            'High-quality ' || v_random_category_name || ' for smart supply chain.',
            ROUND((random() * 1500 + 10)::numeric, 2),
            ROUND((random() * 5 + 0.5)::numeric, 2),
            true,
            v_category_id,
            1,
            false
        ) RETURNING id INTO current_product_id;

        INSERT INTO quantity (
            id,
            value
        )
        VALUES (
            current_product_id,
            floor(random() * 501)::int
        );

        IF i % 1000 = 0 THEN
            RAISE NOTICE 'Products added: % (Last: %)', i, COALESCE(v_product_name, 'ERROR');
        END IF;
    END LOOP;

    SELECT count(*) INTO v_factory_count FROM factories;

    IF v_factory_count < 1000 THEN
        RAISE EXCEPTION 'Not enough factories. At least 1000 factories are required.';
    END IF;

    RAISE NOTICE 'Starting factory-product connections...';

    FOR i IN 1..1000 LOOP
        SELECT id INTO v_factory_id
        FROM factories
        ORDER BY id
        LIMIT 1 OFFSET i - 1;

        FOR j IN 1..10 LOOP
            v_product_id := ((i - 1) * 10 + j);
            INSERT INTO product_factory (
                product_id,
                factory_id
            )
            VALUES (
                v_product_id,
                v_factory_id
            );
        END LOOP;
    END LOOP;

    RAISE NOTICE 'Successfully added products';
END $$;
