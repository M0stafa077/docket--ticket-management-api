# Docket

A ticket management REST API built with Java 21, Spring Boot, PostgreSQL and Redis.

Teams get their own workspace, invite people, organize them into groups, and track work in projects. Tickets have readable keys such as `DCT-88`. Docket is a backend only, with no UI.

I built it as a learning project. The interesting part is what sits behind the CRUD: who can see what, what happens when two requests race, and what happens when someone loses access.

## What it does

- **Workspaces** with three roles (owner, admin, member), invitations, and ownership transfer.
- **Projects** that people reach directly, through a group, or through their workspace role.
- **Tickets** with status, priority, due date, assignee, labels and a change history.
- **Sub-issues** up to five levels deep.
- **Comments** with replies at any depth, plus mentions of users and other tickets.
- **Search** by title, number or key, with filters and totals per section.
- **In-app notifications** for mentions, assignments, comments and new project members.
- **Subscription plans** with limits, a grace period and a read-only mode. There are no real payments.

## Under the hood

**A ticket never keeps an assignee who lost access.** Removing someone from a workspace, group or project also clears their open tickets, in the same transaction.

**Parallel requests can't break the rules.** Row locks in a fixed order protect ticket numbers, the sub-issue depth limit and the plan limits.

**Old ticket keys keep working.** You can change a project key, and links to the old one still resolve.

**Redis is optional at runtime.** It only holds cache entries. If it goes down, the app logs a warning and reads from PostgreSQL.

**Private workspaces stay hidden.** A non-member gets a 404, not a 403, so the API never confirms that a workspace exists.

**Auth is stateless.** Short-lived JWT access tokens, with refresh tokens that rotate on every use.

Modules talk through Spring events where a direct call would create a cycle:

```mermaid
flowchart LR
    workspace -->|member removed| group & project
    workspace & group & project -->|access reduced| ticket
    ticket -->|assigned, mentioned, commented| notification
    project -->|members added| notification
```

## Run it

You need JDK 21 and Docker.

```bash
git clone https://github.com/M0stafa077/docket--ticket-management-api.git
cd docket--ticket-management-api

docker compose -f compose.local.yaml up -d
export JWT_SECRET=$(openssl rand -base64 32)
./gradlew bootRun
```

The API listens on `http://localhost:8080`. Flyway creates the database schema on startup.

To run the app in Docker too, copy `.env.example` to `.env`, set `POSTGRES_PASSWORD` and `JWT_SECRET`, then run `docker compose up -d --build`.

## Try it

Register a user:

```bash
curl http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Sam","lastName":"Lee","email":"sam@example.com","password":"change-me-123"}'
```

Copy the `accessToken` from the response, then create a workspace:

```bash
TOKEN=paste-the-access-token-here

curl http://localhost:8080/workspaces \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Acme"}'
```

Every response with a body has the same shape:

```json
{ "success": true, "data": { "id": "…", "name": "Acme", "role": "OWNER" }, "error": null }
```

## API overview

| Area | Paths |
|---|---|
| Auth | `/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout` |
| Profile and plan | `/me`, `/me/plan` |
| Workspaces | `/workspaces`, `/workspaces/{id}/members`, `/workspaces/{id}/invitations` |
| Your invitations | `/invitations` |
| Groups | `/workspaces/{id}/groups` |
| Projects | `/workspaces/{id}/projects` |
| Tickets | `/workspaces/{id}/projects/{id}/tickets`, plus `/comments` and `/history` under a ticket |
| Labels | `/workspaces/{id}/projects/{id}/labels` |
| Personal views | `/workspaces/{id}/my-tickets`, `/workspaces/{id}/notifications` |
| System admin | `/admin/**` |

## Plans

| Plan | Workspaces you own | Groups per workspace | Members per workspace |
|---|---|---|---|
| Free | 1 | 1 | 3 |
| Professional | 5 | 5 | 15 |
| Enterprise | Unlimited | Unlimited | Unlimited |

A system admin changes plans. If a downgrade puts you over a limit, you have 14 days to fix it. After that, your workspaces turn read-only.

The API can't create the first system admin, so promote one with SQL and log in again:

```bash
docker compose -f compose.local.yaml exec docket-local-postgres \
  psql -U postgres -d docket -c "update users set system_role = 'ADMIN' where email = 'sam@example.com'"
```

## Tests

```bash
./gradlew test
```

The tests call the real API against a PostgreSQL that Testcontainers starts, so Docker must be running. Most of them cover plan limits, the read-only mode and parallel requests.

## Project layout

Code is grouped by feature under `src/main/java/com/docket/docket/`:

```text
auth/          login, tokens, security
user/          profiles, system roles
workspace/     workspaces, members, invitations
group/         groups and their members
project/       projects, keys, project access
ticket/        tickets, comments, labels, search
notification/  in-app notifications
plan/          plans, limits, read-only rule
common/        errors, response format, pagination
```
