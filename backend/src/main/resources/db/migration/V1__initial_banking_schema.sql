create table users (
    id uuid primary key,
    full_name varchar(255) not null,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    role varchar(32) not null,
    enabled boolean not null,
    created_at timestamp(6) with time zone not null
);

create table accounts (
    id uuid primary key,
    account_number varchar(16) not null unique,
    owner_id uuid not null references users(id),
    balance numeric(19, 2) not null,
    status varchar(32) not null,
    version bigint not null default 0,
    created_at timestamp(6) with time zone not null
);

create table ledger_transactions (
    id uuid primary key,
    source_account_id uuid not null references accounts(id),
    destination_account_id uuid not null references accounts(id),
    amount numeric(19, 2) not null,
    currency varchar(3) not null,
    reference varchar(255) not null,
    type varchar(32) not null,
    status varchar(32) not null,
    created_at timestamp(6) with time zone not null
);

create table fraud_alerts (
    id uuid primary key,
    source_account_id uuid not null,
    amount numeric(19, 2) not null,
    decision varchar(32) not null,
    reason varchar(255) not null,
    resolved boolean not null,
    created_at timestamp(6) with time zone not null
);

create table audit_logs (
    id uuid primary key,
    actor_email varchar(255) not null,
    action varchar(255) not null,
    details varchar(255) not null,
    created_at timestamp(6) with time zone not null
);

create index idx_accounts_owner_id on accounts(owner_id);
create index idx_ledger_source_created_at on ledger_transactions(source_account_id, created_at);
create index idx_fraud_resolved_created_at on fraud_alerts(resolved, created_at);
create index idx_audit_created_at on audit_logs(created_at);
