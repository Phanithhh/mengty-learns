SELECT a.account_no, a.balance AS stored, COALESCE(l.total, 0) AS from_ledger
FROM account a
LEFT JOIN (
  SELECT account_id, SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE -amount END) AS total
  FROM ledger_entry
  GROUP BY account_id
) l ON l.account_id = a.id
WHERE a.balance <> COALESCE(l.total, 0);
