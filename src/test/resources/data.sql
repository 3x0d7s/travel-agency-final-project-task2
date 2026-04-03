insert into users (
    id,
    username,
    password,
    first_name,
    last_name,
    email,
    role,
    phone_number,
    balance,
    account_status
) values (
    'f3e02ce0-365d-4c03-90a1-98f00cf6d3d1',
    'admin',
    '$2a$12$lGMyH/q2tkSYyDQ4M6Bp8ObuzHAkrPqDBi/.gp8JWmYjRjRCLRwkW',
    'System',
    'Admin',
    'admin@travel.local',
    'ADMIN',
    null,
    10000.00,
    true
);

insert into vouchers (
    id,
    title,
    description,
    price,
    tour_type,
    transfer_type,
    hotel_type,
    status,
    arrival_date,
    eviction_date,
    is_hot,
    user_id
) values (
    '8d4d9b09-daf4-4f15-8d28-5e5db1f00abc',
    'Barcelona Spring',
    'City tour package',
    799.99,
    'EXCURSION',
    'PLANE',
    'FOUR_STARS',
    'REGISTERED',
    '2026-05-10',
    '2026-05-17',
    true,
    'f3e02ce0-365d-4c03-90a1-98f00cf6d3d1'
);
