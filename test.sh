#!/bin/bash

echo "=== Rate Limiter Quick Test ==="
echo ""

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

success_count=0
blocked_count=0

BASE_URL="http://localhost:8080/api/get"

echo "Making 12 requests to $BASE_URL ..."
echo ""

for i in {1..12}
do
    http_code=$(curl.exe -s -o NUL -w "%{http_code}" "$BASE_URL")

    if [ "$http_code" = "200" ]; then
        printf "Request %2d: ${GREEN}Allowed  (200)${NC}\n" "$i"
        ((success_count++))

    elif [ "$http_code" = "429" ]; then
        printf "Request %2d: ${RED}Blocked  (429)${NC}\n" "$i"
        ((blocked_count++))

    else
        printf "Request %2d: ${YELLOW}Unknown  ($http_code)${NC}\n" "$i"
    fi

    sleep 0.1   # 100ms delay between requests
done

echo ""
echo "=== Summary ==="
echo "Successful requests : $success_count"
echo "Blocked requests    : $blocked_count"

echo ""
echo "=== Token Status After Test ==="
curl.exe -s http://localhost:8080/gateway/rate-limit/status