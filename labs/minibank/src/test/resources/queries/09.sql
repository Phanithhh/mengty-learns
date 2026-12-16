SELECT account_no, direction, amount
FROM (
  SELECT a.account_no, l.direction, l.amount,
         ROW_NUMBER() OVER (PARTITION BY l.account_id ORDER BY l.id DESC) AS n
  FROM ledger_entry l
  JOIN account a ON a.id = l.account_id
  WHERE a.kind = 'CUSTOMER'
) latest
WHERE n = 1
ORDER BY account_no;
