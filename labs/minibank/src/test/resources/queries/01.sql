SELECT c.full_name, SUM(a.balance) AS total
FROM customer c
JOIN account a ON a.customer_id = c.id
WHERE a.currency = 'USD'
GROUP BY c.id, c.full_name
HAVING SUM(a.balance) > 1000
ORDER BY total DESC;
