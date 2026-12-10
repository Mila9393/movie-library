alter table app_user
    add column email_verified_at timestamptz,
    add column enabled boolean not null default true,
    add column session_version bigint not null default 0;

alter table library_entry drop constraint library_entry_user_id_fkey;
alter table library_entry
    add constraint library_entry_user_id_fkey foreign key (user_id) references app_user(id) on delete cascade;

create table account_email_link (
    email varchar(254) not null,
    purpose varchar(16) not null check (purpose in ('VERIFY', 'RESET', 'INVITE')),
    account_id bigint references app_user(id) on delete cascade,
    token_hash char(64) not null unique,
    issued_at timestamptz not null,
    expires_at timestamptz not null,
    primary key (email, purpose),
    check ((account_id is null) = (purpose = 'INVITE'))
);

create index account_email_link_account_idx on account_email_link(account_id);
