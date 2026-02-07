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
