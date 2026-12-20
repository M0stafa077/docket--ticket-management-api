alter table tickets
    add column assignee_id uuid,
    add constraint tickets_assignee_id_fkey foreign key (assignee_id) references users (id);

create index tickets_assignee_id_idx on tickets (assignee_id);

alter table ticket_changes
    add column old_assignee_id uuid,
    add column new_assignee_id uuid,
    add constraint ticket_changes_old_assignee_id_fkey foreign key (old_assignee_id) references users (id),
    add constraint ticket_changes_new_assignee_id_fkey foreign key (new_assignee_id) references users (id),
    add constraint ticket_changes_reason_check check (reason in ('ACCESS_LOST')),
    drop constraint ticket_changes_field_check,
    add constraint ticket_changes_field_check check (field in ('STATUS', 'PRIORITY', 'DUE_DATE', 'ASSIGNEE'));
