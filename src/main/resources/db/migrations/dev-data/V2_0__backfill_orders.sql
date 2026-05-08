insert into orders (
    id,
    user_id,
    voucher_id,
    order_number,
    total_amount,
    status,
    created_at,
    placed_at,
    updated_at
)
select
    v.id,
    v.user_id,
    v.id,
    'ORD-' || replace(cast(v.id as varchar), '-', ''),
    cast(v.price as decimal(12, 2)),
    case
        when v.status = 'PAID' then 'CONFIRMED'
        when v.status = 'CANCELED' then 'CANCELED'
        else 'PLACED'
    end,
    current_timestamp,
    current_timestamp,
    current_timestamp
from vouchers v
where v.user_id is not null
  and not exists (
      select 1
      from orders o
      where o.voucher_id = v.id
  );
