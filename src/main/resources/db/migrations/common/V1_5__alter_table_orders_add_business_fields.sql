alter table orders add column if not exists order_number varchar(64);
update orders
set order_number = 'ORD-' || replace(cast(id as varchar), '-', '')
where order_number is null;
alter table orders alter column order_number set not null;
create unique index if not exists uk_orders_order_number on orders (order_number);

alter table orders add column if not exists placed_at timestamp;
update orders
set placed_at = created_at
where placed_at is null;
alter table orders alter column placed_at set not null;
