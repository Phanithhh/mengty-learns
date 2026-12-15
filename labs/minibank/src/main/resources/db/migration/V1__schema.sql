CREATE TABLE customer (
  id         uuid PRIMARY KEY,
  subject    text NOT NULL UNIQUE,               -- "sub" claim from the identity provider
  full_name  text NOT NULL
);

CREATE TABLE customer_limit (
  customer_id uuid NOT NULL REFERENCES customer(id),
  currency    text NOT NULL CHECK (currency IN ('USD', 'KHR')),
  daily_limit numeric(19,2) NOT NULL CHECK (daily_limit >= 0),
  PRIMARY KEY (customer_id, currency)
);

CREATE TABLE account (
  id          uuid PRIMARY KEY,
  account_no  text NOT NULL UNIQUE,
  customer_id uuid REFERENCES customer(id),
  kind        text NOT NULL CHECK (kind IN ('CUSTOMER', 'INTERNAL')),
  currency    text NOT NULL CHECK (currency IN ('USD', 'KHR')),
  balance     numeric(19,2) NOT NULL DEFAULT 0,
  status      text NOT NULL CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
  version     bigint NOT NULL DEFAULT 0,
  CHECK (kind = 'INTERNAL' OR balance >= 0),     -- last line of defence against overdrafts
  CHECK ((kind = 'CUSTOMER') = (customer_id IS NOT NULL)),
  CHECK (currency <> 'KHR' OR balance = trunc(balance))
);
CREATE INDEX ix_account_customer ON account (customer_id);

CREATE TABLE transfer (
  id              uuid PRIMARY KEY,
  requested_by    uuid NOT NULL REFERENCES customer(id),
  idempotency_key text NOT NULL,
  request_hash    text NOT NULL,                 -- detects one key reused for a different request
  from_account_id uuid NOT NULL REFERENCES account(id),
  to_account_id   uuid NOT NULL REFERENCES account(id),
  amount          numeric(19,2) NOT NULL CHECK (amount > 0),
  currency        text NOT NULL CHECK (currency IN ('USD', 'KHR')),
  created_at      timestamptz NOT NULL,
  CHECK (from_account_id <> to_account_id),
  UNIQUE (requested_by, idempotency_key)         -- the real guarantee against double payment
);
CREATE INDEX ix_transfer_daily ON transfer (requested_by, currency, created_at);

-- Append-only. Each posting has debits and credits of equal value.
CREATE TABLE ledger_entry (
  id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  posting_id    uuid NOT NULL,
  account_id    uuid NOT NULL REFERENCES account(id),
  direction     text NOT NULL CHECK (direction IN ('DEBIT', 'CREDIT')),
  amount        numeric(19,2) NOT NULL CHECK (amount > 0),
  balance_after numeric(19,2) NOT NULL,
  created_at    timestamptz NOT NULL
);
CREATE INDEX ix_ledger_history ON ledger_entry (account_id, id DESC);
CREATE INDEX ix_ledger_posting ON ledger_entry (posting_id);
