package db.migration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import com.docket.docket.project.services.ProjectKeys;

public class V8__ticket_keys extends BaseJavaMigration {

    private static final String FALLBACK_KEY = "PRJ";

    @Override
    public void migrate(Context context) throws SQLException {
        Connection connection = context.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                alter table projects
                    add column key varchar(10),
                    add column ticket_counter integer not null default 0,
                    add constraint projects_id_tenant_id_key unique (id, tenant_id),
                    add constraint projects_ticket_counter_check check (ticket_counter >= 0)
                """);
            statement.execute("""
                create table project_keys (
                    tenant_id uuid not null,
                    key varchar(10) not null,
                    project_id uuid not null,
                    is_current boolean not null,
                    constraint project_keys_pkey primary key (tenant_id, key),
                    constraint project_keys_key_check check (key ~ '^[A-Z][A-Z0-9]{1,9}$'),
                    constraint project_keys_project_fkey foreign key (project_id, tenant_id)
                        references projects (id, tenant_id) on delete cascade
                )
                """);
            statement.execute("create unique index project_keys_current_idx on project_keys (project_id) where is_current");
            statement.execute("create index project_keys_project_id_idx on project_keys (project_id)");
        }

        assignProjectKeys(connection);

        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                alter table projects
                    alter column key set not null,
                    add constraint projects_key_check check (key ~ '^[A-Z][A-Z0-9]{1,9}$')
                """);
            statement.execute("alter table tickets add column number integer");
            statement.execute("""
                update tickets t set number = n.number
                from (
                    select id, row_number() over (partition by project_id order by created_at, id) as number
                    from tickets
                ) n
                where t.id = n.id
                """);
            statement.execute("""
                alter table tickets
                    alter column number set not null,
                    add constraint tickets_number_check check (number > 0),
                    add constraint tickets_project_id_number_key unique (project_id, number)
                """);
            statement.execute("""
                update projects p set ticket_counter = coalesce(
                    (select max(t.number) from tickets t where t.project_id = p.id), 0)
                """);
        }
    }

    private static void assignProjectKeys(Connection connection) throws SQLException {
        Map<UUID, Set<String>> takenByTenant = new HashMap<>();
        try (
            Statement select = connection.createStatement();
            ResultSet projects = select.executeQuery("select id, tenant_id, name from projects order by created_at, id");
            PreparedStatement setKey = connection.prepareStatement("update projects set key = ? where id = ?");
            PreparedStatement insertKey = connection.prepareStatement(
                "insert into project_keys (tenant_id, key, project_id, is_current) values (?, ?, ?, true)")
        ) {
            while (projects.next()) {
                UUID projectId = projects.getObject("id", UUID.class);
                UUID tenantId = projects.getObject("tenant_id", UUID.class);
                Set<String> taken = takenByTenant.computeIfAbsent(tenantId, id -> new HashSet<>());
                String base = ProjectKeys.fromName(projects.getString("name"));
                String key = ProjectKeys.firstFree(base.isEmpty() ? FALLBACK_KEY : base, taken::contains);
                taken.add(key);

                setKey.setString(1, key);
                setKey.setObject(2, projectId);
                setKey.addBatch();
                insertKey.setObject(1, tenantId);
                insertKey.setString(2, key);
                insertKey.setObject(3, projectId);
                insertKey.addBatch();
            }
            setKey.executeBatch();
            insertKey.executeBatch();
        }
    }
}
