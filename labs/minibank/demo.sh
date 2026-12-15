#!/bin/sh
# Walks through the main cases against the running stack and stops at the first surprise.
set -eu
cd "$(dirname "$0")"
. ./.env
API=http://localhost:8080/api/v1
FROM=a0000000-0000-0000-0000-000000000001

token() {
  curl -sf "http://localhost:8081/realms/minibank/protocol/openid-connect/token" \
    --data-urlencode "grant_type=password" --data-urlencode "client_id=minibank-cli" \
    --data-urlencode "username=$1" --data-urlencode "password=$DEMO_PASSWORD" |
    sed -n 's/.*"access_token":"\([^"]*\)".*/\1/p'
}
expect() { # expected-status description curl-args...
  want=$1; what=$2; shift 2
  got=$(curl -s -o /tmp/minibank-body -w '%{http_code}' "$@")
  [ "$got" = "$want" ] || { echo "FAIL $what: expected $want, got $got"; cat /tmp/minibank-body; exit 1; }
  echo "ok   $want $what"
}
# Keycloak takes a while on first start: wait up to two minutes for a token.
for _ in $(seq 60); do [ -n "$(token dara 2>/dev/null || true)" ] && break; sleep 2; done
DARA=$(token dara); SOPHEA=$(token sophea); MARY=$(token mary); CHAN=$(token chan)
KEY="demo-$(date +%s)"
body() { printf '{"fromAccountId":"%s","toAccountNo":"000-002","amount":"%s","currency":"USD"}' "$FROM" "$1"; }

expect 401 "no token" "$API/accounts"
expect 401 "broken token" -H "Authorization: Bearer ${DARA}x" "$API/accounts"
expect 200 "own accounts" -H "Authorization: Bearer $DARA" "$API/accounts"
expect 404 "someone else's history" -H "Authorization: Bearer $SOPHEA" "$API/accounts/$FROM/transactions"
expect 201 "transfer" -H "Authorization: Bearer $DARA" -H "Idempotency-Key: $KEY" -H "Content-Type: application/json" -d "$(body 5.00)" "$API/transfers"
first=$(cat /tmp/minibank-body)
expect 201 "same key again" -H "Authorization: Bearer $DARA" -H "Idempotency-Key: $KEY" -H "Content-Type: application/json" -d "$(body 5.00)" "$API/transfers"
[ "$first" = "$(cat /tmp/minibank-body)" ] || { echo "FAIL: the repeat returned another transfer"; exit 1; }
echo "ok       the repeat returned the first transfer"
expect 422 "same key, other amount" -H "Authorization: Bearer $DARA" -H "Idempotency-Key: $KEY" -H "Content-Type: application/json" -d "$(body 6.00)" "$API/transfers"
expect 422 "over the daily limit" -H "Authorization: Bearer $DARA" -H "Idempotency-Key: $KEY-b" -H "Content-Type: application/json" -d "$(body 900.00)" "$API/transfers"
expect 401 "large amount needs step-up" -H "Authorization: Bearer $DARA" -H "Idempotency-Key: $KEY-c" -H "Content-Type: application/json" -d "$(body 1000.01)" "$API/transfers"
expect 202 "maker asks for a new limit" -H "Authorization: Bearer $MARY" -H "Content-Type: application/json" \
  -d '{"customerId":"c0000000-0000-0000-0000-000000000001","newLimit":"600.00","currency":"USD"}' "$API/limit-changes"
change=$(sed -n 's/.*"id":"\([^"]*\)".*/\1/p' /tmp/minibank-body)
expect 403 "maker tries to approve" -X POST -H "Authorization: Bearer $MARY" "$API/limit-changes/$change/approve"
expect 204 "checker approves" -X POST -H "Authorization: Bearer $CHAN" "$API/limit-changes/$change/approve"
rm -f /tmp/minibank-body
echo "All demo checks passed."
