UPDATE account
SET balance = balance - 50.00, version = version + 1
WHERE id = 'a0000000-0000-0000-0000-000000000002'
  AND status = 'ACTIVE'
  AND balance >= 50.00;
