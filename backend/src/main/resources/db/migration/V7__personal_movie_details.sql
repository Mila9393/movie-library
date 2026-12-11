alter table library_entry
    add column edited_title varchar(250),
    add column edited_release_year integer check (edited_release_year between 1870 and 2200),
    add column edited_year_set boolean not null default false,
    add column edited_director varchar(250),
    add column edited_description varchar(8000);
