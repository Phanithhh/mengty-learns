-- The app logs in as minibank_app. It can add history but has no right to change it,
-- and it can't alter tables. Migrations run as the owner.
DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'minibank_app') THEN
    CREATE ROLE minibank_app NOLOGIN;
  END IF;
END $$;

GRANT USAGE ON SCHEMA public TO minibank_app;
GRANT SELECT ON customer, customer_limit, account, transfer, ledger_entry, audit_event, outbox_event, limit_change TO minibank_app;
GRANT INSERT ON customer_limit, transfer, ledger_entry, audit_event, outbox_event, limit_change TO minibank_app;
GRANT UPDATE (balance, status, version) ON account TO minibank_app;
GRANT UPDATE (daily_limit) ON customer_limit TO minibank_app;
GRANT UPDATE (published_at) ON outbox_event TO minibank_app;
GRANT UPDATE (status, decided_by) ON limit_change TO minibank_app;
GRANT UPDATE (full_name) ON customer TO minibank_app;   -- SELECT ... FOR UPDATE needs some UPDATE right
