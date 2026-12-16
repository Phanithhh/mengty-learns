SELECT c.full_name
FROM customer c
WHERE NOT EXISTS (
  SELECT 1 FROM transfer t
  WHERE t.requested_by = c.id
    AND t.created_at >= timestamptz '2026-03-10 12:00+07' - interval '90 days'
);
