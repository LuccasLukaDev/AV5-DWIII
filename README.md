# ATVV – APIs RESTful do automanager (Autobots)

Micro-serviços em **Java 17 + Spring Boot 2.7** que entregam aos grupos **Toyota** e **Volkswagen** as informações das
lojas em tempo real. Todas as APIs são **RESTful** e protegidas por **autenticação e autorização com JWT**.

## Arquitetura

```
 CIO/CEO ──login──► sistema :8080 (POST /auth/login → JWT)
    │
    └─ Bearer JWT ─► api-clientes     :8081 ┐
                     api-funcionarios :8082 │  validam o JWT, consultam o "sistema"
                     api-catalogo     :8083 │  repassando o mesmo token e compõem a resposta
                     api-vendas       :8084 │
                     api-veiculos     :8085 ┘
                              │
                              ▼
                       sistema :8080  (banco H2, dados por empresa, regra de autorização por grupo)
```

| Módulo | Porta | Responsabilidade |
|---|---|---|
| `comum` | – | Biblioteca compartilhada: DTOs (contratos), filtro/serviço JWT, configuração de segurança e cliente HTTP |
| `sistema` | 8080 | Dono dos dados (automanager). Emite o JWT e expõe consultas por empresa |
| `api-clientes` | 8081 | Clientes por empresa (documentos, telefones, endereço...) |
| `api-funcionarios` | 8082 | Funcionários por empresa (documentos, perfil, telefones, endereço...) |
| `api-catalogo` | 8083 | Serviços e mercadorias à venda por empresa (nome, descrição, valor, data de cadastro...) |
| `api-vendas` | 8084 | Serviços/peças vendidos por empresa em um período |
| `api-veiculos` | 8085 | Veículos atendidos por empresa |

A estrutura `sistema` + `api` do projeto de exemplo da Toyota foi mantida (a API consulta o sistema com `RestTemplate`),
agora com um micro-serviço por informação pedida, JWT e dados completos.

## Segurança

* **Autenticação**: `POST /auth/login` (no `sistema`) devolve um JWT HS256 (expira em 60 min). Todas as demais rotas
  exigem `Authorization: Bearer <token>`; sem token válido → **401**.
* **Autorização** (perfis no token):
  * `ADMIN` – enxerga as lojas de todos os grupos.
  * `DIRETORIA` (CIO/CEO) – enxerga **somente** as lojas do próprio grupo (Toyota **ou** Volkswagen). Pedir uma loja
    de outro grupo → **403**; loja inexistente → **404**.
* A API é *stateless* (sem sessão/cookie, CSRF desabilitado por não usar cookie). Senhas ficam com **BCrypt**.
* O segredo do JWT deve ser **o mesmo em todos os serviços**. Em produção defina `JWT_SECRET` (mínimo 32 caracteres):
  `export JWT_SECRET="uma-chave-bem-grande-e-aleatoria-com-mais-de-32-caracteres"`

### Usuários de teste (dados fictícios)

| username | senha | perfil | grupo |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | todos |
| `toyota.cio` | `toyota123` | DIRETORIA | TOYOTA |
| `vw.ceo` | `vw123` | DIRETORIA | VOLKSWAGEN |

> Troque estas senhas e o segredo antes de qualquer uso real.

## Como executar

Requisitos: **JDK 17+** (o Maven Wrapper já está no projeto).

```bash
./mvnw clean install          # Windows: mvnw.cmd clean install

# um terminal por serviço (ou use ./iniciar-todos.sh  /  iniciar-todos.bat)
./mvnw -pl sistema spring-boot:run
./mvnw -pl api-clientes spring-boot:run
./mvnw -pl api-funcionarios spring-boot:run
./mvnw -pl api-catalogo spring-boot:run
./mvnw -pl api-vendas spring-boot:run
./mvnw -pl api-veiculos spring-boot:run
```

No **Eclipse**: *File → Import → Existing Maven Projects* na pasta raiz; execute cada `*Application` como *Spring Boot App*
(ou *Java Application*). Instale o Lombok na IDE se ela ainda não o tiver.

O `sistema` usa H2 em memória: os dados fictícios (4 lojas: 2 Toyota e 2 Volkswagen) são recarregados a cada execução.

## Endpoints

Todos são `GET` (consulta) e exigem o JWT. `{empresaId}` é o id da loja (1 e 2 = Toyota, 3 e 4 = Volkswagen).

| Informação pedida | Todas as lojas visíveis | Uma loja |
|---|---|---|
| Clientes por empresa | `GET :8081/clientes` | `GET :8081/empresas/{empresaId}/clientes` |
| Funcionários por empresa | `GET :8082/funcionarios` | `GET :8082/empresas/{empresaId}/funcionarios` |
| Serviços e mercadorias à venda | `GET :8083/catalogo` | `GET :8083/empresas/{empresaId}/catalogo` |
| Serviços/peças vendidos no período | `GET :8084/vendas?inicio=AAAA-MM-DD&fim=AAAA-MM-DD[&tipo=SERVICO\|MERCADORIA]` | `GET :8084/empresas/{empresaId}/vendas?inicio=...&fim=...[&tipo=...]` |
| Veículos atendidos | `GET :8085/veiculos` | `GET :8085/empresas/{empresaId}/veiculos` |

Autenticação: `POST :8080/auth/login` com `{"username":"...","senha":"..."}`.

Códigos: `200` ok · `400` parâmetros inválidos (ex.: `inicio` > `fim`) · `401` sem token/token inválido ·
`403` loja de outro grupo · `404` loja inexistente · `503` micro-serviço `sistema` fora do ar.

### Exemplo com curl

```bash
TOKEN=$(curl -s -X POST localhost:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"toyota.cio","senha":"toyota123"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

curl -H "Authorization: Bearer $TOKEN" localhost:8081/clientes
curl -H "Authorization: Bearer $TOKEN" "localhost:8084/empresas/1/vendas?inicio=2026-10-01&fim=2026-12-31"
curl -H "Authorization: Bearer $TOKEN" localhost:8085/empresas/3/veiculos      # 403: loja da Volkswagen
```

O arquivo `requests.http` traz as mesmas chamadas para o plugin *REST Client* (VS Code) ou o HTTP Client do IntelliJ.

## Decisões de projeto

* **Um micro-serviço por informação**, cada um com sua porta e responsabilidade única; a composição das respostas
  (agrupar por empresa, juntar mercadorias + serviços, totalizar vendas, filtrar por tipo) acontece na API.
* O JWT é **repassado** da API para o `sistema`, que aplica a regra de grupo. Assim a autorização não depende de a
  API "lembrar" de filtrar.
* Os DTOs ficam no módulo `comum` (contrato único entre serviços) e as entidades JPA só existem no `sistema`.
* Variáveis úteis: `JWT_SECRET`, `SISTEMA_URL` (padrão `http://localhost:8080`).
