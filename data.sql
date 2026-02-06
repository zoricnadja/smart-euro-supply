-- ============================================
-- BRISANJE SVIH PODATAKA IZ TABELA
-- ============================================

-- Iskljuci privremeno strane kljuceve da bi omogucio brisanje
SET CONSTRAINTS ALL DEFERRED;

-- Brisanje podataka iz svih tabela u odgovarajucem redosledu
-- (prvo zavisne tabele, pa onda roditeljske)

TRUNCATE TABLE products RESTART IDENTITY CASCADE;
TRUNCATE TABLE quantity RESTART IDENTITY CASCADE;
TRUNCATE TABLE categories RESTART IDENTITY CASCADE;

TRUNCATE TABLE sectors RESTART IDENTITY CASCADE;
TRUNCATE TABLE warehouses RESTART IDENTITY CASCADE;
TRUNCATE TABLE temperature RESTART IDENTITY CASCADE;
TRUNCATE TABLE sector_status RESTART IDENTITY CASCADE;

TRUNCATE TABLE vehicle RESTART IDENTITY CASCADE;
TRUNCATE TABLE vehicle_location RESTART IDENTITY CASCADE;
TRUNCATE TABLE vehicle_status RESTART IDENTITY CASCADE;
TRUNCATE TABLE vehicle_model RESTART IDENTITY CASCADE;
TRUNCATE TABLE vehicle_brand RESTART IDENTITY CASCADE;

TRUNCATE TABLE company RESTART IDENTITY CASCADE;

TRUNCATE TABLE cities RESTART IDENTITY CASCADE;
TRUNCATE TABLE countries RESTART IDENTITY CASCADE;

TRUNCATE TABLE users RESTART IDENTITY CASCADE;

-- Ponovo ukljuci proveru stranih kljuceva
SET CONSTRAINTS ALL IMMEDIATE;

RAISE NOTICE 'Sve tabele su uspesno obrisane!';

INSERT INTO vehicle_brand (name) VALUES
('Mercedes-Benz'), ('BMW'), ('Audi'), ('Toyota'), ('Honda'), 
('Ford'), ('Chevrolet'), ('Nissan'), ('Volkswagen'), ('Hyundai'),
('Volvo'), ('Scania'), ('MAN'), ('Iveco'), ('Renault'), 
('Peugeot'), ('Skoda'), ('Fiat'), ('Mazda'), ('Kia');

INSERT INTO vehicle_model (name, brand_id) VALUES
('Actros', 1), ('Atego', 1), ('Sprinter', 1),
('X5', 2), ('M4', 2), ('iX', 2),
('Q7', 3), ('e-tron GT', 3), ('RS6', 3),
('Hilux', 4), ('Proace', 4), ('RAV4', 4),
('CR-V', 5), ('Civic Type R', 5), ('HR-V', 5),
-- Ford (6)
('Transit', 6), ('Ranger', 6), ('F-150 Lightning', 6),
-- Chevrolet (7)
('Express', 7), ('Colorado', 7), ('Tahoe', 7),
-- Nissan (8)
('NV400', 8), ('Navara', 8), ('Ariya', 8),
-- Volkswagen (9)
('Crafter', 9), ('Transporter', 9), ('ID. Buzz', 9),
-- Hyundai (10)
('H350', 10), ('Ioniq 5', 10), ('Santa Fe', 10),
-- Volvo (11)
('FH16', 11), ('FM', 11), ('XC90', 11),
-- Scania (12)
('R500', 12), ('P-Series', 12), ('G-Series', 12),
-- MAN (13)
('TGX', 13), ('TGM', 13), ('TGE', 13),
-- Iveco (14)
('S-Way', 14), ('Eurocargo', 14), ('Daily', 14),
-- Renault (15)
('Master', 15), ('Kangoo', 15), ('Trafic', 15),
-- Peugeot (16)
('Boxer', 16), ('Expert', 16), ('Partner', 16),
-- Skoda (17)
('Enyaq', 17), ('Kodiaq', 17), ('Superb', 17),
-- Fiat (18)
('Ducato', 18), ('Scudo', 18), ('Talento', 18),
-- Mazda (19)
('CX-60', 19), ('MX-30', 19), ('BT-50', 19),
-- Kia (20)
('EV9', 20), ('Bongo', 20), ('Sorento', 20);





INSERT INTO countries (name, is_deleted) VALUES
('Albania', false),
('Austria', false),
('Belgium', false),
('Bosnia and Herzegovina', false),
('Bulgaria', false),
('Croatia', false),
('Cyprus', false),
('Czech Republic', false),
('Denmark', false),
('Estonia', false),
('Finland', false),
('France', false),
('Germany', false),
('Greece', false),
('Hungary', false),
('Iceland', false),
('Ireland', false),
('Italy', false),
('Latvia', false),
('Lithuania', false),
('Luxembourg', false),
('Malta', false),
('Montenegro', false),
('Netherlands', false),
('North Macedonia', false),
('Norway', false),
('Poland', false),
('Portugal', false),
('Romania', false),
('Serbia', false),
('Slovakia', false),
('Slovenia', false),
('Spain', false),
('Sweden', false),
('Switzerland', false),
('Ukraine', false),
('United Kingdom', false);

INSERT INTO cities (name, country_id, is_deleted) VALUES
-- Albania
('Tirana', (SELECT id FROM countries WHERE name = 'Albania'), false),
('Durrës', (SELECT id FROM countries WHERE name = 'Albania'), false),

-- Austria
('Vienna', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Graz', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Salzburg', (SELECT id FROM countries WHERE name = 'Austria'), false),
('Innsbruck', (SELECT id FROM countries WHERE name = 'Austria'), false),

-- Belgium
('Brussels', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Antwerp', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Ghent', (SELECT id FROM countries WHERE name = 'Belgium'), false),
('Bruges', (SELECT id FROM countries WHERE name = 'Belgium'), false),

-- Bosnia and Herzegovina
('Sarajevo', (SELECT id FROM countries WHERE name = 'Bosnia and Herzegovina'), false),
('Banja Luka', (SELECT id FROM countries WHERE name = 'Bosnia and Herzegovina'), false),

-- Bulgaria
('Sofia', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),
('Plovdiv', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),
('Varna', (SELECT id FROM countries WHERE name = 'Bulgaria'), false),

-- Croatia
('Zagreb', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Split', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Dubrovnik', (SELECT id FROM countries WHERE name = 'Croatia'), false),
('Rijeka', (SELECT id FROM countries WHERE name = 'Croatia'), false),

-- Cyprus
('Nicosia', (SELECT id FROM countries WHERE name = 'Cyprus'), false),
('Limassol', (SELECT id FROM countries WHERE name = 'Cyprus'), false),

-- Czech Republic
('Prague', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),
('Brno', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),
('Ostrava', (SELECT id FROM countries WHERE name = 'Czech Republic'), false),

-- Denmark
('Copenhagen', (SELECT id FROM countries WHERE name = 'Denmark'), false),
('Aarhus', (SELECT id FROM countries WHERE name = 'Denmark'), false),
('Odense', (SELECT id FROM countries WHERE name = 'Denmark'), false),

-- Estonia
('Tallinn', (SELECT id FROM countries WHERE name = 'Estonia'), false),
('Tartu', (SELECT id FROM countries WHERE name = 'Estonia'), false),

-- Finland
('Helsinki', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Espoo', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Tampere', (SELECT id FROM countries WHERE name = 'Finland'), false),
('Turku', (SELECT id FROM countries WHERE name = 'Finland'), false),

-- France
('Paris', (SELECT id FROM countries WHERE name = 'France'), false),
('Marseille', (SELECT id FROM countries WHERE name = 'France'), false),
('Lyon', (SELECT id FROM countries WHERE name = 'France'), false),
('Toulouse', (SELECT id FROM countries WHERE name = 'France'), false),
('Nice', (SELECT id FROM countries WHERE name = 'France'), false),
('Nantes', (SELECT id FROM countries WHERE name = 'France'), false),
('Bordeaux', (SELECT id FROM countries WHERE name = 'France'), false),
('Lille', (SELECT id FROM countries WHERE name = 'France'), false),

-- Germany
('Berlin', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Hamburg', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Munich', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Cologne', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Frankfurt', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Stuttgart', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Düsseldorf', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Dortmund', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Leipzig', (SELECT id FROM countries WHERE name = 'Germany'), false),
('Dresden', (SELECT id FROM countries WHERE name = 'Germany'), false),

-- Greece
('Athens', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Thessaloniki', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Patras', (SELECT id FROM countries WHERE name = 'Greece'), false),
('Heraklion', (SELECT id FROM countries WHERE name = 'Greece'), false),

-- Hungary
('Budapest', (SELECT id FROM countries WHERE name = 'Hungary'), false),
('Debrecen', (SELECT id FROM countries WHERE name = 'Hungary'), false),
('Szeged', (SELECT id FROM countries WHERE name = 'Hungary'), false),

-- Iceland
('Reykjavik', (SELECT id FROM countries WHERE name = 'Iceland'), false),

-- Ireland
('Dublin', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Cork', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Galway', (SELECT id FROM countries WHERE name = 'Ireland'), false),
('Limerick', (SELECT id FROM countries WHERE name = 'Ireland'), false),

-- Italy
('Rome', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Milan', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Naples', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Turin', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Florence', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Venice', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Bologna', (SELECT id FROM countries WHERE name = 'Italy'), false),
('Genoa', (SELECT id FROM countries WHERE name = 'Italy'), false),

-- Latvia
('Riga', (SELECT id FROM countries WHERE name = 'Latvia'), false),
('Daugavpils', (SELECT id FROM countries WHERE name = 'Latvia'), false),

-- Lithuania
('Vilnius', (SELECT id FROM countries WHERE name = 'Lithuania'), false),
('Kaunas', (SELECT id FROM countries WHERE name = 'Lithuania'), false),

-- Luxembourg
('Luxembourg City', (SELECT id FROM countries WHERE name = 'Luxembourg'), false),

-- Malta
('Valletta', (SELECT id FROM countries WHERE name = 'Malta'), false),

-- Montenegro
('Podgorica', (SELECT id FROM countries WHERE name = 'Montenegro'), false),

-- Netherlands
('Amsterdam', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Rotterdam', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('The Hague', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Utrecht', (SELECT id FROM countries WHERE name = 'Netherlands'), false),
('Eindhoven', (SELECT id FROM countries WHERE name = 'Netherlands'), false),

-- North Macedonia
('Skopje', (SELECT id FROM countries WHERE name = 'North Macedonia'), false),

-- Norway
('Oslo', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Bergen', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Trondheim', (SELECT id FROM countries WHERE name = 'Norway'), false),
('Stavanger', (SELECT id FROM countries WHERE name = 'Norway'), false),

-- Poland
('Warsaw', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Kraków', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Wrocław', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Poznań', (SELECT id FROM countries WHERE name = 'Poland'), false),
('Gdańsk', (SELECT id FROM countries WHERE name = 'Poland'), false),

-- Portugal
('Lisbon', (SELECT id FROM countries WHERE name = 'Portugal'), false),
('Porto', (SELECT id FROM countries WHERE name = 'Portugal'), false),
('Braga', (SELECT id FROM countries WHERE name = 'Portugal'), false),

-- Romania
('Bucharest', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Cluj-Napoca', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Timișoara', (SELECT id FROM countries WHERE name = 'Romania'), false),
('Iași', (SELECT id FROM countries WHERE name = 'Romania'), false),

-- Serbia
('Belgrade', (SELECT id FROM countries WHERE name = 'Serbia'), false),
('Novi Sad', (SELECT id FROM countries WHERE name = 'Serbia'), false),
('Niš', (SELECT id FROM countries WHERE name = 'Serbia'), false),

-- Slovakia
('Bratislava', (SELECT id FROM countries WHERE name = 'Slovakia'), false),
('Košice', (SELECT id FROM countries WHERE name = 'Slovakia'), false),

-- Slovenia
('Ljubljana', (SELECT id FROM countries WHERE name = 'Slovenia'), false),
('Maribor', (SELECT id FROM countries WHERE name = 'Slovenia'), false),

-- Spain
('Madrid', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Barcelona', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Valencia', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Seville', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Zaragoza', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Málaga', (SELECT id FROM countries WHERE name = 'Spain'), false),
('Bilbao', (SELECT id FROM countries WHERE name = 'Spain'), false),

-- Sweden
('Stockholm', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Gothenburg', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Malmö', (SELECT id FROM countries WHERE name = 'Sweden'), false),
('Uppsala', (SELECT id FROM countries WHERE name = 'Sweden'), false),

-- Switzerland
('Zurich', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Geneva', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Basel', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Bern', (SELECT id FROM countries WHERE name = 'Switzerland'), false),
('Lausanne', (SELECT id FROM countries WHERE name = 'Switzerland'), false),

-- Ukraine
('Kyiv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Kharkiv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Odesa', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Dnipro', (SELECT id FROM countries WHERE name = 'Ukraine'), false),
('Lviv', (SELECT id FROM countries WHERE name = 'Ukraine'), false),

-- United Kingdom
('London', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Birmingham', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Manchester', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Glasgow', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Edinburgh', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Liverpool', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Leeds', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Bristol', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Cardiff', (SELECT id FROM countries WHERE name = 'United Kingdom'), false),
('Belfast', (SELECT id FROM countries WHERE name = 'United Kingdom'), false);

-- Verify the data
SELECT 
    c.name as country, 
    COUNT(ci.id) as city_count 
FROM countries c 
LEFT JOIN cities ci ON c.id = ci.country_id 
GROUP BY c.name 
ORDER BY c.name;





INSERT INTO categories (type) VALUES
('Laptops'),
('Gaming Laptops'),
('Ultrabooks'),
('2-in-1 Laptops'),
('Business Laptops'),
('Laptop Chargers'),
('Laptop Batteries'),
('Laptop Screens'),
('Laptop Keyboards'),
('Laptop Touchpads'),
('Laptop Cooling Pads'),
('Laptop Bags'),
('Laptop Sleeves'),
('Docking Stations'),
('External Hard Drives'),
('SSD Drives'),
('RAM Modules'),
('Laptop Motherboards'),
('Laptop Processors'),
('Graphics Cards for Laptops'),
('Laptop Fans'),
('Laptop Hinges'),
('Webcams for Laptops'),
('Laptop Stands'),
('USB Hubs'),
('Laptop Cleaning Kits'),
('Laptop Skins'),
('Laptop Speakers'),
('Laptop Microphones'),
('Laptop Privacy Screens');




TRUNCATE TABLE public.users RESTART IDENTITY CASCADE;

INSERT INTO public.users(
    is_deleted,
    activation_token,
    email,
    last_password_reset_date,
    password,
    role,
    status,
    username
)
SELECT
    false,
    NULL,
    'buyer' || i || '@example.com',
    CURRENT_TIMESTAMP,
    '$2a$10$B3FGa9k5qQ519tCmaE4x5O0I/fW7ebXGJheaJV8IRWfxISs.mqLNK',
    'BUYER',
    'ACTIVE',
    'buyer_' || i
FROM generate_series(1, 2000000) AS i;

INSERT INTO public.users(
    is_deleted,
    activation_token,
    email,
    last_password_reset_date,
    password,
    role,
    status,
    username
)
SELECT
    false,
    NULL,
    'manager' || i || '@example.com',
    CURRENT_TIMESTAMP,
    '$2a$10$B3FGa9k5qQ519tCmaE4x5O0I/fW7ebXGJheaJV8IRWfxISs.mqLNK',
    'MANAGER',
    'ACTIVE',
    'manager_' || i
FROM generate_series(1, 1000000) AS i;

SELECT
    role,
    status,
    COUNT(*) as user_count
FROM public.users
GROUP BY role, status
ORDER BY role, status;

ANALYZE public.users;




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