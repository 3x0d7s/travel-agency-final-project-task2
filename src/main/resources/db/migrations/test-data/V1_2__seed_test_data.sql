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
) values
(
    '90d7701f-df43-4898-b4a6-9d4873cfdbb1',
    'user',
    '$2y$12$i05hEoVyr42zfovnAKjFb.Op6CUNEOw.Gzz0sXSvfV2Gk.Id9Myc6',
    'John',
    'Traveler',
    'user@travel.local',
    'USER',
    '+380501112233',
    2500.00,
    true
),
(
    '17d4f95e-9742-4a54-bf50-ff405ec180f9',
    'manager',
    '$2y$12$/uv5t3GEM1MTMQt25W.dDO5mM.HKJWYWNjdFAe1UE9yT.T.U4Yu5G',
    'Maria',
    'Manager',
    'manager@travel.local',
    'MANAGER',
    '+380502223344',
    1000.00,
    true
),
(
    'c27737a2-ccb7-43db-b4a8-e933ccb80f2d',
    'admin',
    '$2y$12$bFrpsKt6909n62BM.mht9e6ukhihuFVxVGdHj4j8az6eErfDwQeMa',
    'Alice',
    'Admin',
    'admin@travel.local',
    'ADMIN',
    '+380503334455',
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
) values
(
    'd50796b3-8e7c-48a6-b48d-e13f9fc0b5a0',
    'Barcelona Spring',
    'City tour package with museum passes',
    799.99,
    'CULTURAL',
    'PLANE',
    'FOUR_STARS',
    'REGISTERED',
    '2026-05-10',
    '2026-05-17',
    true,
    null
),
(
    'dfcae3b7-fb1f-46db-927f-6ea7e8e09d80',
    'Alps Adventure',
    'Mountain hiking and weekend spa',
    1200.00,
    'ADVENTURE',
    'BUS',
    'THREE_STARS',
    'REGISTERED',
    '2026-06-15',
    '2026-06-22',
    false,
    '90d7701f-df43-4898-b4a6-9d4873cfdbb1'
),
(
    'e29d6446-c82d-4fb7-a0b9-84f045878421',
    'Lisbon Summer',
    'Historic center and ocean coast combo',
    950.00,
    'LEISURE',
    'PLANE',
    'FIVE_STARS',
    'PAID',
    '2026-07-05',
    '2026-07-13',
    false,
    '90d7701f-df43-4898-b4a6-9d4873cfdbb1'
),
(
    '5f6844ec-4892-45bb-a9fd-a8765cfef344',
    'Prague Weekend',
    'Old town walking routes and castle tour',
    650.00,
    'CULTURAL',
    'TRAIN',
    'THREE_STARS',
    'CANCELED',
    '2026-08-01',
    '2026-08-05',
    false,
    '90d7701f-df43-4898-b4a6-9d4873cfdbb1'
);
