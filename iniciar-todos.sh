#!/usr/bin/env bash
# Sobe os 6 micro-serviços em segundo plano. Logs em ./logs. Para parar: ./parar-todos.sh
set -e
cd "$(dirname "$0")"
./mvnw -q clean install -DskipTests
mkdir -p logs
for m in sistema api-clientes api-funcionarios api-catalogo api-vendas api-veiculos; do
  nohup ./mvnw -q -pl "$m" spring-boot:run > "logs/$m.log" 2>&1 &
  echo $! > "logs/$m.pid"
  echo "iniciado $m (pid $(cat logs/$m.pid))"
done
echo "Aguarde ~30s e teste: curl -X POST localhost:8080/auth/login -H 'Content-Type: application/json' -d '{\"username\":\"admin\",\"senha\":\"admin123\"}'"
