create table users (
    id uuid not null primary key,
    username varchar(100) not null unique,
    password varchar(255),
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    email varchar(255) not null unique,
    role varchar(32) not null,
    phone_number varchar(50),
    balance decimal(12, 2) not null default 0.00,
    account_status boolean not null default true
);

create table vouchers (
    id uuid not null primary key,
    title varchar(255) not null,
    description varchar(1000),
    price double precision not null,
    tour_type varchar(32) not null,
    transfer_type varchar(32) not null,
    hotel_type varchar(32) not null,
    status varchar(32) not null,
    arrival_date date,
    eviction_date date,
    is_hot boolean not null default false,
    user_id uuid,
    constraint fk_vouchers_users foreign key (user_id) references users (id)
);
