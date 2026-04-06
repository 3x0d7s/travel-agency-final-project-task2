alter table if exists users add column if not exists first_name varchar(100);
alter table if exists users add column if not exists last_name varchar(100);
alter table if exists users add column if not exists email varchar(255);
alter table if exists users add column if not exists phone_number varchar(50);
alter table if exists users add column if not exists balance decimal(12, 2) not null default 0.00;
alter table if exists users add column if not exists account_status boolean not null default true;

update users
set first_name = coalesce(first_name, username),
    last_name = coalesce(last_name, 'User'),
    email = coalesce(email, username || '@travel.local');

alter table if exists users alter column first_name set not null;
alter table if exists users alter column last_name set not null;
alter table if exists users alter column email set not null;
create unique index if not exists uk_users_username on users (username);
create unique index if not exists uk_users_email on users (email);
