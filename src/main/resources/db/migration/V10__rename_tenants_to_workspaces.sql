alter table tenants rename to workspaces;
alter table tenant_memberships rename to workspace_memberships;
alter table tenant_invitations rename to workspace_invitations;

alter table users rename column pinned_tenant_id to pinned_workspace_id;
alter table workspace_memberships rename column tenant_id to workspace_id;
alter table workspace_invitations rename column tenant_id to workspace_id;
alter table groups rename column tenant_id to workspace_id;
alter table projects rename column tenant_id to workspace_id;
alter table project_keys rename column tenant_id to workspace_id;

alter table workspaces rename constraint tenants_pkey to workspaces_pkey;
alter table workspace_memberships rename constraint tenant_memberships_pkey to workspace_memberships_pkey;
alter table workspace_memberships rename constraint tenant_memberships_role_check to workspace_memberships_role_check;
alter table workspace_invitations rename constraint tenant_invitations_pkey to workspace_invitations_pkey;
alter table workspace_invitations rename constraint tenant_invitations_role_check to workspace_invitations_role_check;
alter table workspace_invitations rename constraint tenant_invitations_status_check to workspace_invitations_status_check;
alter table projects rename constraint projects_id_tenant_id_key to projects_id_workspace_id_key;
