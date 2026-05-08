create table if not exists orders (
    id uuid not null primary key,
    user_id uuid not null,
    voucher_id uuid not null unique,
    total_amount decimal(12, 2) not null check (total_amount >= 0),
    status varchar(32) not null,
    created_at timestamp not null,
    updated_at timestamp not null,
    constraint fk_orders_users foreign key (user_id) references users (id) on delete restrict,
    constraint fk_orders_vouchers foreign key (voucher_id) references vouchers (id) on delete restrict
);

create index if not exists idx_orders_user_id on orders (user_id);
create index if not exists idx_orders_status on orders (status);
