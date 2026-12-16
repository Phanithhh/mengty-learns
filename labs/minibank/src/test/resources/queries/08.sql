SELECT posting_id
FROM ledger_entry
GROUP BY posting_id
HAVING SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE -amount END) <> 0;
