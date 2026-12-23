create table notifications (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    recipient_id uuid not null,
    actor_id uuid not null,
    type varchar(255) not null,
    project_id uuid,
    ticket_id uuid,
    comment_id uuid,
    read_at timestamp(6) with time zone,
    constraint notifications_pkey primary key (id),
    constraint notifications_one_subject_check check (num_nonnulls(project_id, ticket_id) = 1),
    constraint notifications_comment_check check (comment_id is null or ticket_id is not null),
    constraint notifications_recipient_id_fkey foreign key (recipient_id) references users (id),
    constraint notifications_actor_id_fkey foreign key (actor_id) references users (id),
    constraint notifications_project_id_fkey foreign key (project_id) references projects (id) on delete cascade,
    constraint notifications_ticket_id_fkey foreign key (ticket_id) references tickets (id) on delete cascade,
    constraint notifications_comment_fkey foreign key (comment_id, ticket_id)
        references ticket_comments (id, ticket_id) on delete cascade
);

create index notifications_recipient_id_created_at_idx on notifications (recipient_id, created_at desc, id);
create index notifications_unread_idx on notifications (recipient_id) where read_at is null;
create index notifications_project_id_idx on notifications (project_id);
create index notifications_ticket_id_idx on notifications (ticket_id);
create index notifications_comment_id_idx on notifications (comment_id);
