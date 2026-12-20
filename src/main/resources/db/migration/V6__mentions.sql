create table ticket_mentions (
    ticket_id uuid not null,
    user_id uuid not null,
    constraint ticket_mentions_pkey primary key (ticket_id, user_id),
    constraint ticket_mentions_ticket_id_fkey foreign key (ticket_id) references tickets (id) on delete cascade,
    constraint ticket_mentions_user_id_fkey foreign key (user_id) references users (id)
);

create index ticket_mentions_user_id_idx on ticket_mentions (user_id);

create table comment_mentions (
    comment_id uuid not null,
    user_id uuid not null,
    constraint comment_mentions_pkey primary key (comment_id, user_id),
    constraint comment_mentions_comment_id_fkey foreign key (comment_id) references ticket_comments (id) on delete cascade,
    constraint comment_mentions_user_id_fkey foreign key (user_id) references users (id)
);

create index comment_mentions_user_id_idx on comment_mentions (user_id);
