create table labels (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    project_id uuid,
    name varchar(50) not null,
    constraint labels_pkey primary key (id),
    constraint labels_project_id_fkey foreign key (project_id) references projects (id) on delete cascade
);

create unique index labels_project_id_lower_name_key on labels (project_id, lower(name)) where project_id is not null;
create unique index labels_system_lower_name_key on labels (lower(name)) where project_id is null;

create table ticket_labels (
    ticket_id uuid not null,
    label_id uuid not null,
    constraint ticket_labels_pkey primary key (ticket_id, label_id),
    constraint ticket_labels_ticket_id_fkey foreign key (ticket_id) references tickets (id) on delete cascade,
    constraint ticket_labels_label_id_fkey foreign key (label_id) references labels (id) on delete cascade
);

create index ticket_labels_label_id_idx on ticket_labels (label_id);

insert into labels (id, created_at, updated_at, project_id, name) values
    ('fbb91abb-e063-435a-890e-1185e33bc0dc', now(), now(), null, 'bug'),
    ('72e24f01-a868-43db-9f7d-5ce04c957b1d', now(), now(), null, 'feature'),
    ('22320633-858d-4378-879d-867f160236ab', now(), now(), null, 'improvement'),
    ('af13f190-228e-406d-afa7-805d36152f31', now(), now(), null, 'documentation'),
    ('40445915-ed7c-43b1-9ad4-569ae30f8fdf', now(), now(), null, 'question'),
    ('315b9255-5b93-4f20-bcd7-e6ae49239a41', now(), now(), null, 'chore');
