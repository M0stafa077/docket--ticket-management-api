create table ticket_comments (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    ticket_id uuid not null,
    parent_id uuid,
    author_id uuid not null,
    text varchar(10000),
    edited_at timestamp(6) with time zone,
    deleted boolean not null,
    constraint ticket_comments_pkey primary key (id),
    constraint ticket_comments_id_ticket_id_key unique (id, ticket_id),
    constraint ticket_comments_deleted_check check (deleted = (text is null)),
    constraint ticket_comments_ticket_id_fkey foreign key (ticket_id) references tickets (id) on delete cascade,
    constraint ticket_comments_parent_fkey foreign key (parent_id, ticket_id)
        references ticket_comments (id, ticket_id) on delete cascade,
    constraint ticket_comments_author_id_fkey foreign key (author_id) references users (id)
);

create index ticket_comments_ticket_id_created_at_idx on ticket_comments (ticket_id, created_at, id);
create index ticket_comments_parent_id_created_at_idx on ticket_comments (parent_id, created_at, id);
