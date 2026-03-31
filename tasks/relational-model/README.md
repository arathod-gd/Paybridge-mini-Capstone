# Relational Model Task

This folder contains the relational design artifacts for PayBridge.

## Relationships

- One-to-One: `transactions` -> `transaction_details` (unique FK)
- One-to-Many: `raw_messages` -> `logs`
- Many-to-Many: `transactions` <-> `tags` via `transaction_tags`

## Files

- `tasks/relational-model/schema.sql`: schema SQL (idempotent with `IF NOT EXISTS`)
- `tasks/relational-model/diagram.mmd`: ER diagram in Mermaid

## Docker Init

The active init script used by Docker is `src/main/resources/init.sql`. It matches the schema here and is mounted in `docker-compose.yml`.
