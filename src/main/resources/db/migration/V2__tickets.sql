create table tickets (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    title varchar(255) not null,
    body varchar(20000) not null,
    status varchar(255) not null,
    priority varchar(255) not null,
    due_date date,
    created_by uuid not null,
    project_id uuid not null,
    constraint tickets_pkey primary key (id),
    constraint tickets_status_check check (status in ('BACKLOG', 'TODO', 'IN_PROGRESS', 'DONE', 'CANCELLED')),
    constraint tickets_priority_check check (priority in ('URGENT', 'HIGH', 'MEDIUM', 'LOW', 'NO_PRIORITY')),
    constraint tickets_created_by_fkey foreign key (created_by) references users (id),
    constraint tickets_project_id_fkey foreign key (project_id) references projects (id) on delete cascade
);

create index tickets_project_id_created_at_idx on tickets (project_id, created_at desc, id);

create table ticket_changes (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    field varchar(255) not null,
    old_value varchar(255),
    new_value varchar(255),
    reason varchar(255),
    changed_by uuid not null,
    ticket_id uuid not null,
    constraint ticket_changes_pkey primary key (id),
    constraint ticket_changes_field_check check (field in ('STATUS', 'PRIORITY', 'DUE_DATE')),
    constraint ticket_changes_changed_by_fkey foreign key (changed_by) references users (id),
    constraint ticket_changes_ticket_id_fkey foreign key (ticket_id) references tickets (id) on delete cascade
);

create index ticket_changes_ticket_id_created_at_idx on ticket_changes (ticket_id, created_at desc, id);
