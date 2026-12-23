#!/usr/bin/env bash
# Запускає застосунок, перевіряє ендпоїнти й робить скріншоти в out/
set -euo pipefail
mkdir -p out
mvn -B -ntp jetty:run > out/jetty.log 2>&1 &
trap 'kill %1 2>/dev/null || true' EXIT
for _ in $(seq 60); do curl -sf localhost:8080/comments >/dev/null && break; sleep 2; done

expect() { # очікуваний код, далі аргументи curl
  local want=$1; shift
  local got; got=$(curl -s -o out/body.txt -w '%{http_code}' "$@")
  echo "HTTP $got $(cat out/body.txt)"
  [ "$got" = "$want" ] || { echo "expected $want"; exit 1; }
}
U=localhost:8080/comments
{
  echo '$ POST /comments author=Олена';  expect 204 "$U" --data-urlencode 'author=Олена' --data-urlencode 'text=Чудовий застосунок!'
  echo '$ POST /comments author=Іван';   expect 204 "$U" --data-urlencode 'author=Іван' --data-urlencode 'text=Усе працює, дякую.'
  echo '$ POST /comments без author';    expect 400 "$U" --data-urlencode 'text=Без автора'
  echo '$ POST /comments text 1001';     expect 400 "$U" -d author=A -d "text=$(printf 'x%.0s' $(seq 1001))"
  echo '$ GET /comments';                expect 200 "$U"
} | tee out/requests.txt
python3 -c 'import json; a=[c["author"] for c in json.load(open("out/body.txt"))]; assert a==["Іван","Олена"], a'
python3 ci/screenshots.py
grep -q 'New comment: id=' out/jetty.log
rm -f out/body.txt
