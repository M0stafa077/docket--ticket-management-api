create table users (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    email varchar(255) not null,
    first_name varchar(255),
    last_name varchar(255),
    password_hash varchar(255),
    system_role varchar(255),
    pinned_tenant_id uuid,
    constraint users_pkey primary key (id),
    constraint uk6dotkott2kjsp8vw4d0m25fb7 unique (email),
    constraint users_system_role_check check (system_role in ('USER', 'ADMIN'))
);

create table refresh_tokens (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    expires_at timestamp(6) with time zone not null,
    revoked_at timestamp(6) with time zone,
    token_hash varchar(255) not null,
    user_id uuid not null,
    constraint refresh_tokens_pkey primary key (id),
    constraint uko2mlirhldriil2y7krapq4frt unique (token_hash),
    constraint fk1lih5y2npsf8u5o3vhdb9y0os foreign key (user_id) references users (id) on delete cascade
);

create index idx7tdcd6ab5wsgoudnvj7xf1b7l on refresh_tokens (user_id);

create table tenants (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    name varchar(255) not null,
    created_by uuid not null,
    constraint tenants_pkey primary key (id),
    constraint fkbdy7ld9wmek6lnk4mibjealks foreign key (created_by) references users (id)
);

alter table users
    add constraint fkrodvrws6lg1suoawt4e4se1jc foreign key (pinned_tenant_id) references tenants (id) on delete set null;

create table tenant_memberships (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    role varchar(255) not null,
    tenant_id uuid not null,
    user_id uuid not null,
    constraint tenant_memberships_pkey primary key (id),
    constraint ukqnh36a5lgqdhbg3uhro6x3mtt unique (tenant_id, user_id),
    constraint tenant_memberships_role_check check (role in ('OWNER', 'ADMIN', 'MEMBER')),
    constraint fkdwd7dgwbe15d4xk27cab013do foreign key (tenant_id) references tenants (id) on delete cascade,
    constraint fklluxk8atn1uo5w5nn7irql32c foreign key (user_id) references users (id)
);

create table tenant_invitations (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    email varchar(255) not null,
    expires_at timestamp(6) with time zone not null,
    role varchar(255) not null,
    status varchar(255) not null,
    invited_by uuid not null,
    tenant_id uuid not null,
    constraint tenant_invitations_pkey primary key (id),
    constraint tenant_invitations_role_check check (role in ('OWNER', 'ADMIN', 'MEMBER')),
    constraint tenant_invitations_status_check check (status in ('PENDING', 'ACCEPTED', 'DECLINED', 'REVOKED')),
    constraint fkgn0tka6fo5sd6yesov4pqie1k foreign key (invited_by) references users (id),
    constraint fkuxwwkxcye9np9yxf3ki6rfba foreign key (tenant_id) references tenants (id) on delete cascade
);

create table groups (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    name varchar(255) not null,
    tenant_id uuid not null,
    constraint groups_pkey primary key (id),
    constraint uki6jtg8t6hkpqpdip3ahbugtgx unique (tenant_id, name),
    constraint fk81g0vs0l81kiifj5hn1dkv01n foreign key (tenant_id) references tenants (id) on delete cascade
);

create table group_members (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    added_by uuid,
    group_id uuid not null,
    user_id uuid not null,
    constraint group_members_pkey primary key (id),
    constraint ukp940p7g0r9yihubnf6rtaheog unique (group_id, user_id),
    constraint fkd5kx2v531vqojaes7xpio077a foreign key (added_by) references users (id),
    constraint fkkv9vlrye4rmhqjq4qohy2n5a6 foreign key (group_id) references groups (id) on delete cascade,
    constraint fknr9qg33qt2ovmv29g4vc3gtdx foreign key (user_id) references users (id)
);

create table projects (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    name varchar(255) not null,
    slug varchar(64) not null,
    created_by uuid,
    tenant_id uuid not null,
    constraint projects_pkey primary key (id),
    constraint ukcwljt38txtodamjri0pcwcc1l unique (tenant_id, slug),
    constraint fk7qub36q2kp85c3y1o6cobdgu1 foreign key (tenant_id) references tenants (id) on delete cascade,
    constraint fkf1ph00os6khfle3ub9b50x594 foreign key (created_by) references users (id)
);

create table project_members (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    added_by uuid,
    project_id uuid not null,
    user_id uuid not null,
    constraint project_members_pkey primary key (id),
    constraint ukaydweb1re2g5786xaugww4u0 unique (project_id, user_id),
    constraint fkdki1sp2homqsdcvqm9yrix31g foreign key (project_id) references projects (id) on delete cascade,
    constraint fkduow9vip39kjea19jpknrp171 foreign key (added_by) references users (id),
    constraint fkgul2el0qjk5lsvig3wgajwm77 foreign key (user_id) references users (id)
);

create table project_groups (
    id uuid not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone not null,
    added_by uuid,
    group_id uuid not null,
    project_id uuid not null,
    constraint project_groups_pkey primary key (id),
    constraint uklcixf8damxqc6jh7d639ia5b2 unique (project_id, group_id),
    constraint fk5qcfmaoj7jnpjt4d3e1nq2cew foreign key (project_id) references projects (id) on delete cascade,
    constraint fkd6e8jecgnt8lsg4x8wj7l4nro foreign key (added_by) references users (id),
    constraint fkn3lapm7asfonagxykh68uisbb foreign key (group_id) references groups (id) on delete cascade
);
