create table browser_session (
    id varchar(36) primary key,
    account_id bigint not null references app_user(id) on delete cascade,
    session_version bigint not null,
    token_hash char(64) not null unique,
    remembered boolean not null,
    expires_at timestamptz not null
);

create index browser_session_account_idx on browser_session(account_id);
create index browser_session_expiry_idx on browser_session(expires_at);
