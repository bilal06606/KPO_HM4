create table if not exists accounts (
  user_id varchar(64) primary key,
  balance bigint not null
);

create table if not exists inbox (
  message_id uuid primary key,
  received_at timestamptz not null
);

create table if not exists payment_transactions (
  order_id uuid primary key,
  user_id varchar(64) not null,
  amount bigint not null,
  status varchar(32) not null,
  created_at timestamptz not null
);

create table if not exists outbox (
  id uuid primary key,
  message_id uuid not null,
  aggregate_id uuid not null,
  type varchar(64) not null,
  payload text not null,
  status varchar(16) not null,
  created_at timestamptz not null,
  sent_at timestamptz null
);

create unique index if not exists uq_outbox_message_id on outbox(message_id);
create unique index if not exists uq_outbox_aggregate_type on outbox(aggregate_id, type);
create index if not exists ix_outbox_status_created_at on outbox(status, created_at);
