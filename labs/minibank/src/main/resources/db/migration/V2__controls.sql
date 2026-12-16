CREATE TABLE audit_event (
  id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  occurred_at timestamptz NOT NULL,
  actor       text NOT NULL,
  action      text NOT NULL,
  target      text NOT NULL,
  outcome     text NOT NULL CHECK (outcome IN ('SUCCESS', 'REJECTED')),
  detail      text NOT NULL
);

-- The application can add and read history, but not change it.
CREATE FUNCTION refuse_change() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  RAISE EXCEPTION '% is append-only', TG_TABLE_NAME;
END $$;
CREATE TRIGGER ledger_append_only BEFORE UPDATE OR DELETE ON ledger_entry
  FOR EACH ROW EXECUTE FUNCTION refuse_change();
CREATE TRIGGER audit_append_only BEFORE UPDATE OR DELETE ON audit_event
  FOR EACH ROW EXECUTE FUNCTION refuse_change();

CREATE TABLE outbox_event (
  id           uuid PRIMARY KEY,
  type         text NOT NULL,
  payload      text NOT NULL,
  created_at   timestamptz NOT NULL,
  published_at timestamptz
);
CREATE INDEX ix_outbox_pending ON outbox_event (created_at) WHERE published_at IS NULL;

CREATE TABLE limit_change (
  id           uuid PRIMARY KEY,
  customer_id  uuid NOT NULL REFERENCES customer(id),
  currency     text NOT NULL CHECK (currency IN ('USD', 'KHR')),
  new_limit    numeric(19,2) NOT NULL CHECK (new_limit >= 0),
  status       text NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
  requested_by text NOT NULL,
  decided_by   text,
  CHECK (decided_by IS NULL OR decided_by <> requested_by),   -- maker is never the checker
  CHECK ((status = 'PENDING') = (decided_by IS NULL))
);
