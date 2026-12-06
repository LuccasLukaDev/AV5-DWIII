@echo off
cd /d "%~dp0"
call mvnw.cmd -q clean install -DskipTests
for %%m in (sistema api-clientes api-funcionarios api-catalogo api-vendas api-veiculos) do (
  start "%%m" cmd /k mvnw.cmd -pl %%m spring-boot:run
)
