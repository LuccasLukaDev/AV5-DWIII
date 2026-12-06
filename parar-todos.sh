#!/usr/bin/env bash
cd "$(dirname "$0")"
pkill -f spring-boot:run 2>/dev/null || true
pkill -f 'com.autobots' 2>/dev/null || true
rm -f logs/*.pid
echo "serviços encerrados"
