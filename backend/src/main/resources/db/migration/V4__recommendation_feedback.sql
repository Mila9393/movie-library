alter table hidden_film
    add column reason varchar(32) check (reason in ('POP_MOVIE'));
