SELECT id, direction, amount,
       SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE -amount END)
         OVER (ORDER BY id) AS running_balance
FROM ledger_entry
WHERE account_id = 'a0000000-0000-0000-0000-000000000001'
ORDER BY id DESC
LIMIT 10;
