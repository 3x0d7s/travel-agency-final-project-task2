create table if not exists users (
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
