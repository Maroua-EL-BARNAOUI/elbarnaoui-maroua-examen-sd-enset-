#!/usr/bin/env bash
set -euo pipefail

base="${GATEWAY_URL:-http://localhost:8080}"
rib='999000000000000000000170'
body="$(mktemp)"
trap 'rm -f "$body"' EXIT
auth=()
if [[ -n "${BANKING_TOKEN:-}" ]]; then
  auth=(-H "Authorization: Bearer $BANKING_TOKEN")
fi

request() {
  local expected="$1" method="$2" path="$3" status
  shift 3
  status="$(curl -sS --max-time 30 -o "$body" -w '%{http_code}' \
    "${auth[@]}" -H 'Content-Type: application/json' -X "$method" "$base$path" "$@")"
  if [[ "$status" != "$expected" ]]; then
    printf 'Échec %s %s. HTTP %s au lieu de %s.\n' "$method" "$path" "$status" "$expected" >&2
    cat "$body" >&2
    exit 1
  fi
}

value() {
  node -e 'const fs = require("node:fs"); let data = JSON.parse(fs.readFileSync(process.argv[1], "utf8")); for (const key of process.argv.slice(2)) data = data?.[key]; if (data == null) process.exit(1); console.log(data);' "$body" "$@"
}

await_transfer() {
  local id="$1" expected="$2" status
  for ((attempt=1; attempt<=40; attempt++)); do
    status="$(curl -sS --max-time 10 -o "$body" -w '%{http_code}' \
      "${auth[@]}" "$base/api/transfers/queries/$id")"
    if [[ "$status" == 200 && "$(value etat)" == "$expected" ]]; then
      return
    fi
    sleep 1
  done
  printf 'État %s absent pour le virement %s.\n' "$expected" "$id" >&2
  exit 1
}

request 200 GET /actuator/health
for route in /api/beneficiaries/queries/all /api/transfers/queries/all; do
  for ((attempt=1; attempt<=45; attempt++)); do
    status="$(curl -sS --max-time 10 -o "$body" -w '%{http_code}' "${auth[@]}" "$base$route")"
    if [[ "$status" != 503 || "$attempt" == 45 ]]; then break; fi
    sleep 1
  done
  if [[ "$status" != 200 ]]; then
    printf 'La route %s répond HTTP %s. Vérifier Eureka et BANKING_TOKEN.\n' "$route" "$status" >&2
    cat "$body" >&2
    exit 1
  fi
done
request 400 POST /api/beneficiaries/commands/create \
  --data '{"nom":"Test","prenom":"Lina","rib":"123456789000000000000000","typePersonne":"PHYSIQUE"}'
request 201 POST /api/beneficiaries/commands/create \
  --data "{\"nom\":\"Test\",\"prenom\":\"Lina\",\"rib\":\"$rib\",\"typePersonne\":\"PHYSIQUE\"}"
beneficiary="$(value id)"
request 200 GET /api/beneficiaries/queries/all
request 400 POST /api/transfers/commands/create \
  --data "{\"beneficiaryId\":\"$beneficiary\",\"ribSource\":\"$rib\",\"montant\":100,\"type\":\"NORMAL\"}"
request 201 POST /api/transfers/commands/create \
  --data "{\"beneficiaryId\":\"$beneficiary\",\"ribSource\":\"$rib\",\"montant\":150.25,\"type\":\"NORMAL\"}"
transfer="$(value id)"
await_transfer "$transfer" PENDING
request 204 PUT "/api/transfers/commands/$transfer/execute"
await_transfer "$transfer" EXECUTED
request 409 PUT "/api/transfers/commands/$transfer/cancel"
request 200 GET "/api/transfers/queries/$transfer/events"
[[ "$(value 0 type)" == TransferCreatedEvent ]]
request 201 POST /api/transfers/commands/create \
  --data "{\"beneficiaryId\":\"$beneficiary\",\"ribSource\":\"$rib\",\"montant\":175,\"type\":\"INSTANTANE\"}"
instant="$(value id)"
await_transfer "$instant" EXECUTED
request 200 GET "/api/transfers/queries/by-beneficiary/$beneficiary"
printf 'Smoke test réussi. Bénéficiaire %s, virements %s et %s.\n' "$beneficiary" "$transfer" "$instant"
