create table actor (
    id integer primary key,
    name varchar(250) not null
);

create table movie_actor (
    movie_id bigint not null references movie(id) on delete cascade,
    actor_id integer not null references actor(id),
    primary key (movie_id, actor_id)
);

create table favorite_actor (
    user_id bigint not null references app_user(id) on delete cascade,
    actor_id integer not null references actor(id),
    primary key (user_id, actor_id)
);

create table entry_actor (
    entry_id bigint not null references library_entry(id) on delete cascade,
    actor_id integer not null references actor(id),
    primary key (entry_id, actor_id)
);

create table hidden_film (
    user_id bigint not null references app_user(id) on delete cascade,
    tmdb_id bigint not null,
    primary key (user_id, tmdb_id)
);
