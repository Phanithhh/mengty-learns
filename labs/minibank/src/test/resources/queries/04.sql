SELECT d::date AS day, COALESCE(SUM(t.amount), 0) AS total
FROM generate_series(date '2026-03-04', date '2026-03-10', interval '1 day') AS d
LEFT JOIN transfer t
  ON (t.created_at AT TIME ZONE 'Asia/Phnom_Penh')::date = d::date
 AND t.from_account_id = 'a0000000-0000-0000-0000-000000000001'
GROUP BY d
ORDER BY d;
