alter table tickets
    add column parent_id uuid,
    add constraint tickets_id_project_id_key unique (id, project_id),
    add constraint tickets_parent_fkey foreign key (parent_id, project_id)
        references tickets (id, project_id) on delete set null (parent_id),
    add constraint tickets_parent_not_self_check check (parent_id <> id);

create index tickets_parent_id_idx on tickets (parent_id);
