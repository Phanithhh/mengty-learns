SELECT id, previous_id
FROM (
  SELECT id, created_at,
         LAG(id)         OVER w AS previous_id,
         LAG(created_at) OVER w AS previous_at
  FROM transfer
  WINDOW w AS (PARTITION BY from_account_id, to_account_id, amount ORDER BY created_at)
) t
WHERE created_at - previous_at <= interval '5 minutes';
