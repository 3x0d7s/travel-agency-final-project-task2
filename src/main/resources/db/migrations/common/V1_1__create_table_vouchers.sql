create table if not exists vouchers (
    id uuid not null primary key,
    title varchar(255) not null,
    description varchar(1000),
    price double precision not null check (price >= 0),
    tour_type varchar(32) not null,
    transfer_type varchar(32) not null,
    hotel_type varchar(32) not null,
    status varchar(32) not null default 'REGISTERED',
    arrival_date date,
    eviction_date date,
    is_hot boolean not null default false,
    user_id uuid,
    constraint fk_vouchers_users foreign key (user_id) references users (id) on delete set null,
    constraint chk_vouchers_dates check (eviction_date is null or arrival_date is null or eviction_date >= arrival_date)
);

create index if not exists idx_vouchers_tour_type on vouchers (tour_type);
create index if not exists idx_vouchers_transfer_type on vouchers (transfer_type);
create index if not exists idx_vouchers_hotel_type on vouchers (hotel_type);
create index if not exists idx_vouchers_status on vouchers (status);
create index if not exists idx_vouchers_is_hot on vouchers (is_hot desc);
