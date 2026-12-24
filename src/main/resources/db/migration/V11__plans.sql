alter table users
    add column plan varchar(255) not null default 'FREE',
    add column grace_ends_at timestamp(6) with time zone;

alter table users alter column plan drop default;

update users set grace_ends_at = now() + interval '14 days';
