SELECT full_name, amount
FROM (
  SELECT c.full_name, t.amount,
         DENSE_RANK() OVER (PARTITION BY t.requested_by ORDER BY t.amount DESC) AS place
  FROM transfer t
  JOIN customer c ON c.id = t.requested_by
) ranked
WHERE place = 2
GROUP BY full_name, amount;
