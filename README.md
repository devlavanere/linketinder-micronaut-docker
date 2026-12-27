<p align="center">
  <img src="https://capsule-render.vercel.app/api?type=waving&color=0:0F172A,50:1E3A8A,100:2563EB&height=200&section=header&text=Linketinder&fontSize=56&fontColor=FFFFFF&fontAlignY=38&desc=Microsservi%C3%A7os%20Micronaut%20%7C%20Apache%20Kafka%20%7C%20Docker%20Compose&descSize=19&descAlignY=62" alt="Banner Linketinder Micronaut Docker" width="100%" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Groovy-4-4298B8?style=for-the-badge&logo=apachegroovy&logoColor=white" alt="Groovy 4" />
  <img src="https://img.shields.io/badge/Micronaut-4-111827?style=for-the-badge" alt="Micronaut 4" />
  <img src="https://img.shields.io/badge/Gradle-8-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle 8" />
  <img src="https://img.shields.io/badge/Apache%20Kafka-3.9%20(KRaft)-231F20?style=for-the-badge&logo=apachekafka&logoColor=white" alt="Apache Kafka 3.9" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL 16" />
  <img src="https://img.shields.io/badge/Docker%20Compose-v2-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker Compose v2" />
  <img src="https://img.shields.io/badge/Vite-8-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite 8" />
  <img src="https://img.shields.io/badge/TypeScript-6-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript 6" />
  <img src="https://img.shields.io/badge/Nginx-1.27-009639?style=for-the-badge&logo=nginx&logoColor=white" alt="Nginx 1.27" />
  <img src="https://img.shields.io/badge/Mailpit-SMTP%20UI-F97316?style=for-the-badge" alt="Mailpit" />
  <img src="https://img.shields.io/badge/Testes-Spock-22C55E?style=for-the-badge" alt="Spock Tests" />
</p>

Plataforma **Linketinder** em arquitetura de microsserviços com **Micronaut 4**, **Groovy 4**, **PostgreSQL 16** e mensageria assíncrona via **Apache Kafka (modo KRaft)**, totalmente containerizada com **Docker** e **Docker Compose** para o desafio **ZG-Hero — Trilha K4-T4**.

Ao cadastrar uma nova vaga, o `ms-vagas` publica um evento JSON no tópico `novas-vagas` do Kafka. O novo microsserviço `ms-email` consome esse evento de forma assíncrona, consulta os candidatos cadastrados no PostgreSQL e dispara notificações por e-mail via SMTP (capturadas localmente pelo **Mailpit** para inspeção visual em navegador).

---
## Arquitetura

A stack roda isolada na rede bridge interna `linketinder-net`. O frontend multi-página (8 telas HTML compiladas com Vite e servidas pelo Nginx) consome as APIs REST via HTTP, enquanto a notificação de novas vagas ocorre de forma desacoplada por eventos no Kafka.

```mermaid
flowchart LR
    U[Navegador / Usuário] -->|HTTP :5173| FE[frontend<br/>Nginx + Vite]

    FE -->|REST :8081| CAD[ms-cadastro]
    FE -->|REST :8082| COMP[ms-competencias]
    FE -->|REST :8083| VAG[ms-vagas<br/>Kafka Producer]
    FE -->|REST :8084| CURT[ms-curtidas]

    CAD --> PG[(postgres:16-alpine<br/>:5432 interno / :5433 host)]
    COMP --> PG
    VAG --> PG
    CURT --> PG

    VAG -->|Publica NovaVagaEvent<br/>tópico: novas-vagas| K[kafka:3.9.0<br/>KRaft :9092 / :29092]
    K -->|Consome evento<br/>grupo: ms-email-group| EM[ms-email<br/>:8085 / Kafka Consumer]

    EM -->|Consulta candidatos| PG
    EM -->|SMTP :1025| MP[mailpit<br/>Web UI :8025]
```

### Fluxo assíncrono (Caso 1)

1. A empresa envia uma nova vaga via `POST http://localhost:8083/api/vagas`.
2. O `ms-vagas` valida e persiste a vaga no PostgreSQL e, via `KafkaNovaVagaPublisher`, publica o evento `NovaVagaEvent` no tópico `novas-vagas` usando o `idVaga` como chave.
3. O `ms-email` (`NovaVagaKafkaListener`, grupo `ms-email-group`) consome o evento, busca os destinatários na tabela `candidatos` via JDBC/HikariCP e envia os e-mails via Jakarta Mail / Angus Mail (`mailpit:1025` por padrão).
4. Cada disparo contém nome da vaga, descrição, competências, local e data/hora de criação.

**Exemplo de payload publicado em `novas-vagas`:**

```json
{
  "idVaga": 6,
  "idEmpresa": 1,
  "nome": "Engenheiro Docker e Kafka",
  "descricao": "Atuar na orquestração de microsserviços com Docker Compose, Micronaut e mensageria Kafka.",
  "competencias": ["Micronaut", "Kafka"],
  "local": "João Pessoa, PB",
  "dataHoraCriacao": "27/12/2026 14:47:11"
}
```

---

## Containers, Imagens e Portas

A stack é composta por **9 containers**: **6 imagens customizadas** com `Dockerfile` multi-stage (tamanhos aproximados do build com `gradle:8-jdk17` → `eclipse-temurin:17-jre-alpine` e `node:24-slim` → `nginx:1.27-alpine`) e **3 imagens oficiais de infraestrutura**.

| Serviço | Container | Imagem | Porta (Host → Container) | Responsabilidade |
| :--- | :--- | :--- | :--- | :--- |
| `frontend` | `linketinder-frontend` | `linketinder/frontend:1.0` (~74 MB) | `5173 → 80` | Interface web multi-página (Vite + TypeScript + Chart.js) servida pelo Nginx |
| `ms-cadastro` | `linketinder-ms-cadastro` | `linketinder/ms-cadastro:1.0` (~308 MB) | `8081 → 8081` | Candidatos, empresas, recrutadores e autenticação |
| `ms-competencias` | `linketinder-ms-competencias` | `linketinder/ms-competencias:1.0` (~308 MB) | `8082 → 8082` | Catálogo e vínculo de competências |
| `ms-vagas` | `linketinder-ms-vagas` | `linketinder/ms-vagas:1.0` (~346 MB) | `8083 → 8083` | CRUD de vagas e **Producer Kafka** no tópico `novas-vagas` |
| `ms-curtidas` | `linketinder-ms-curtidas` | `linketinder/ms-curtidas:1.0` (~308 MB) | `8084 → 8084` | Curtidas e listagem de matches |
| `ms-email` | `linketinder-ms-email` | `linketinder/ms-email:1.0` (~346 MB) | `8085 → 8085` | **Consumer Kafka**, envio de e-mails via SMTP e `/api/email/health` |
| `postgres` | `linketinder-postgres` | `postgres:16-alpine` | `5433 → 5432` | Banco PostgreSQL com volume `postgres_data` e seed via `database/init.sql` |
| `kafka` | `linketinder-kafka` | `apache/kafka:3.9.0` | `29092 → 29092` | Broker Kafka em modo **KRaft** (sem ZooKeeper); porta interna `9092` |
| `mailpit` | `linketinder-mailpit` | `axllent/mailpit:latest` | `8025 → 8025`, `1025 → 1025` | Servidor SMTP de testes (`1025`) e caixa de entrada web (`8025`) |

> **Por que a porta `5433` no PostgreSQL?** Para evitar conflito caso já exista um PostgreSQL local instalado na porta `5432` da sua máquina. Dentro da rede Docker (`linketinder-net`), os microsserviços continuam acessando `postgres:5432`.

---

## Estrutura do Repositório

```text
linketinder-micronaut-docker/
├── database/
│   └── init.sql                  # Schema e dados iniciais do PostgreSQL Docker
├── frontend/
│   ├── Dockerfile                # Build Node 24 + servidor estático Nginx 1.27
│   ├── nginx.conf                # Configuração do servidor HTTP
│   ├── vite.config.js            # Entradas multi-página (8 arquivos HTML)
│   ├── package.json
│   └── *.html                    # index, login, cadastros, dashboard e vagas
├── ms-cadastro/                  # Microsserviço Micronaut (8081) + Dockerfile
├── ms-competencias/              # Microsserviço Micronaut (8082) + Dockerfile
├── ms-vagas/                     # Microsserviço Micronaut (8083) + Producer Kafka + Dockerfile
├── ms-curtidas/                  # Microsserviço Micronaut (8084) + Dockerfile
├── ms-email/                     # Novo microsserviço Micronaut (8085) + Consumer Kafka + SMTP
├── .env.example                  # Modelo de variáveis de ambiente
├── docker-compose.yml            # Orquestração completa dos 9 containers
└── README.md
```

---

## Tutorial Passo a Passo de Deploy em Docker (para iniciantes)

Se você nunca executou uma aplicação com Docker antes, siga os passos abaixo na ordem. Em poucos minutos você terá toda a plataforma rodando no seu computador sem precisar instalar Java, Gradle, Node.js, PostgreSQL ou Kafka localmente.

### Entendendo o básico em 3 linhas

* **Imagem:** um "molde" imutável com o programa e tudo o que ele precisa para rodar.
* **Container:** uma instância em execução criada a partir de uma imagem.
* **Docker Compose:** ferramenta que lê o arquivo `docker-compose.yml` e sobe todos os containers, rede e banco de dados de uma só vez.

### Pré-requisitos

* **Git** instalado.
* **Docker Engine** e **Docker Compose v2** (plugin `docker compose`).
    * *Ambiente validado neste projeto:* Docker `29.1.3` e Docker Compose `2.40.3` (Linux / Ubuntu 24.04).
* No Windows/macOS, basta instalar e deixar aberto o **Docker Desktop**.

Confira no terminal se o Docker está ativo:

```bash
docker --version
docker compose version
docker ps
```

*Se `docker ps` retornar uma tabela vazia (apenas o cabeçalho `CONTAINER ID ...`), está tudo pronto. Caso apareça `permission denied` no Linux, veja a seção [Solução de problemas comuns](#solução-de-problemas-comuns).*

---

### Passo 1 — Clonar o repositório

```bash
git clone [https://github.com/devlavanere/linketinder-micronaut-docker.git](https://github.com/devlavanere/linketinder-micronaut-docker.git)
cd linketinder-micronaut-docker
```

### Passo 2 — Criar o arquivo `.env`

O projeto já traz um modelo pronto chamado `.env.example`. Basta copiá-lo para `.env`:

```bash
cp .env.example .env
```

> **Não precisa alterar nada nem informar senha do seu PostgreSQL local.** Os containers criam e acessam o próprio banco `linketinder-postgres` dentro da rede interna usando as credenciais do `.env` (`postgres` / `linketinder_pass`). O arquivo `.env` fica fora do Git (`.gitignore`).

### Passo 3 — Conferir se as portas estão livres

No Linux/macOS, verifique se nenhum programa local está ocupando as portas da stack:

```bash
ss -tulpn | grep -E ':(5173|8081|8082|8083|8084|8085|8025|1025|5433|29092) ' || echo "Todas as portas livres!"
```

Se alguma porta aparecer em uso, pare o serviço local correspondente antes de continuar.

### Passo 4 — Construir as imagens e subir os containers

Na raiz do projeto (onde está o `docker-compose.yml`), execute:

```bash
docker compose up -d --build
```

O parâmetro `--build` compila os 5 microsserviços e o frontend, enquanto `-d` (*detached*) roda tudo em segundo plano. A primeira execução costuma levar alguns minutos porque o Docker baixa as imagens base e dependências Maven/npm; as próximas são bem mais rápidas graças ao cache.

> **Dica para conexões mais lentas:** se ocorrer *timeout* de rede durante o build paralelo, construa uma imagem por vez e depois suba a stack:
>
> ```bash
> for svc in ms-cadastro ms-competencias ms-vagas ms-curtidas ms-email frontend; do
>   echo "=== Building $svc ==="
>   docker compose build "$svc"
> done
> docker compose up -d
> ```

### Passo 5 — Confirmar se os 9 containers estão rodando

Aguarde cerca de 25 a 35 segundos para o PostgreSQL, o Kafka e as 5 JVMs concluírem a inicialização, depois execute:

```bash
docker compose ps
docker images 'linketinder/*' --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}"
```

Você deve ver `postgres`, `kafka` e `mailpit` com status `Up ... (healthy)`, os 5 microsserviços (`ms-cadastro`, `ms-competencias`, `ms-vagas`, `ms-curtidas`, `ms-email`) e o `frontend` com status `Up`, além das 6 imagens `linketinder/*:1.0`.

### Passo 6 — Testar os 5 microsserviços

```bash
for p in 8081/api/candidatos 8082/api/competencias 8083/api/vagas "8084/api/matches?tipo=candidato&id=1" 8085/api/email/health; do
  printf "%-40s -> " "$p"
  curl -s -o /dev/null -w "HTTP %{http_code}\n" "http://localhost:$p"
done
curl -s http://localhost:8085/api/email/health; echo ""
```

Todos os endpoints devem retornar `HTTP 200`, e o último comando exibe `{"status":"UP","service":"ms-email"}`.

### Passo 7 — Testar o fluxo completo (Frontend → Kafka → E-mail no Mailpit)

1. Em uma aba do terminal, abra os logs filtrados do produtor e do consumidor:
   ```bash
   docker compose logs -f --tail=0 ms-vagas ms-email | grep --line-buffered -E "br\.com\.linketinder|ERROR|WARN"
   ```
2. No navegador, acesse **`http://localhost:5173`** e faça login como empresa:
    * **E-mail:** `recrutamento@pastelsoft.com`
    * **Senha:** `senha123`
3. No dashboard, cadastre uma nova vaga (título, descrição, local e competências).
4. Confira a cadeia funcionando:
    * **Logs do terminal:** `ms-vagas` registra a publicação em `novas-vagas` e o `ms-email` registra o recebimento e os 5 envios via `mailpit:1025`.
    * **Caixa de entrada do Mailpit:** abra **`http://localhost:8025`** e visualize os 5 e-mails enviados automaticamente para os candidatos do banco (`sandubinha@email.com`, `maria@email.com`, `carlos@email.com`, `ana@email.com` e `joao@email.com`).
    * **Visão do candidato:** faça logout, entre com `sandubinha@email.com` / `senha123` e veja a vaga listada mantendo o anonimato da empresa até o match.

**Comandos extras para inspecionar o Kafka e o PostgreSQL diretamente nos containers:**

```bash
# Listar tópicos do Kafka
docker exec linketinder-kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server localhost:9092 --list

# Exibir a última mensagem publicada em novas-vagas
docker exec linketinder-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic novas-vagas \
  --from-beginning \
  --property print.key=true \
  --timeout-ms 5000 2>/dev/null | tail -n 1

# Consultar as últimas vagas no PostgreSQL Docker
docker exec -e PGPASSWORD=linketinder_pass linketinder-postgres \
  psql -h 127.0.0.1 -U postgres -d linketinder_micronaut \
  -c "SELECT id, nome, local FROM vagas ORDER BY id DESC LIMIT 5;"
```

### Passo 8 — Comandos úteis do dia a dia (parar, atualizar, resetar)

| Objetivo | Comando |
| :--- | :--- |
| Parar e remover containers (mantendo dados do banco) | `docker compose down` |
| Parar tudo e **apagar o volume do banco** (recria pelo `init.sql`) | `docker compose down -v` |
| Reconstruir apenas um serviço após alterar código | `docker compose build ms-vagas && docker compose up -d ms-vagas` |
| Reiniciar um container | `docker compose restart ms-email` |
| Ver logs de um serviço específico | `docker compose logs --tail=80 ms-vagas` |

---

## Variáveis de Ambiente (`.env`)

| Variável | Padrão | Descrição |
| :--- | :--- | :--- |
| `DB_NAME` | `linketinder_micronaut` | Nome do banco criado no container PostgreSQL |
| `DB_USER` | `postgres` | Usuário do PostgreSQL containerizado |
| `DB_PASSWORD` | `linketinder_pass` | Senha do PostgreSQL containerizado |
| `DB_HOST_PORT` | `5433` | Porta exposta no host para acesso externo (`psql`/pgAdmin) |
| `MAIL_HOST` | `mailpit` | Host SMTP usado pelo `ms-email` |
| `MAIL_PORT` | `1025` | Porta SMTP (`1025` no Mailpit; `587` na maioria dos SMTPs externos) |
| `MAIL_FROM` | `no-reply@linketinder.com` | Endereço remetente dos e-mails |
| `MAIL_USERNAME` | *(vazio)* | Usuário SMTP (preencher apenas ao usar servidor externo) |
| `MAIL_PASSWORD` | *(vazio)* | Senha/App Password SMTP externo |
| `MAIL_AUTH` | `false` | Habilita autenticação SMTP (`true` para SMTP externo) |
| `MAIL_STARTTLS` | `false` | Habilita STARTTLS (`true` para SMTP externo) |

---

## Endpoints Principais e Credenciais de Teste

### Credenciais do seed (`database/init.sql`)

* **Empresa (Pastelsoft):** `recrutamento@pastelsoft.com` / `senha123`
* **Candidato (Sandubinha):** `sandubinha@email.com` / `senha123`

### Rotas verificadas

* **Frontend (`http://localhost:5173`):** `index.html`, `login.html`, `cadastro-candidato.html`, `cadastro-competencias.html`, `cadastro-empresa.html`, `cadastro-recrutador.html`, `dashboard.html`, `vagas.html`.
* **Mailpit UI:** `http://localhost:8025`
* **`ms-cadastro` (`:8081`):** `GET /api/candidatos`
* **`ms-competencias` (`:8082`):** `GET /api/competencias`
* **`ms-vagas` (`:8083`):** `GET /api/vagas`, `GET /api/vagas/{id}`, `GET /api/vagas/empresa/{idEmpresa}`, `POST /api/vagas`, `PUT /api/vagas/{id}`, `DELETE /api/vagas/{id}`, `DELETE /api/vagas?id={id}`
* **`ms-curtidas` (`:8084`):** `GET /api/matches?tipo=candidato&id=1`
* **`ms-email` (`:8085`):** `GET /api/email/health`

---

## Testes Unitários (fora do Docker)

Os microsserviços `ms-vagas` e `ms-email` possuem `src/test/resources/application-test.yml` com `kafka.enabled: false`, permitindo executar os testes Spock sem precisar subir o Kafka:

```bash
export DB_USER=postgres
export DB_PASSWORD='sua_senha_do_postgres_local'

(cd ms-vagas && ./gradlew test --rerun-tasks)
(cd ms-email && ./gradlew test --rerun-tasks)
```

---

## Solução de Problemas Comuns

* **`permission denied` ao rodar `docker ps` (Linux):** adicione seu usuário ao grupo Docker e abra uma nova sessão de terminal:
  ```bash
  sudo usermod -aG docker $USER
  newgrp docker
  ```
* **`FATAL: password authentication failed for user "postgres"`:** o Docker Compose dá prioridade a variáveis exportadas no shell sobre o `.env`, e o PostgreSQL aplica `POSTGRES_PASSWORD` apenas na primeira criação do volume `postgres_data`. Se `DB_PASSWORD` tiver sido exportada anteriormente no terminal, limpe a variável e recrie o volume:
  ```bash
  unset DB_PASSWORD
  docker compose down -v
  docker compose up -d
  ```
* **Erro de *timeout* baixando o Gradle no build:** use o build sequencial descrito no **Passo 4**. Os `Dockerfile`s já usam a imagem `gradle:8-jdk17` (compartilhada entre os 5 microsserviços) para evitar downloads duplicados do Gradle Wrapper.
* **Aviso `GET_TELEMETRY_SUBSCRIPTIONS` ou excesso de `DEBUG` nos logs do `ms-email`:** comportamento inofensivo do cliente Kafka `3.9.1` consultando métricas de telemetria desabilitadas no broker `apache/kafka:3.9.0`. Não impede o consumo de eventos nem o envio dos e-mails; use o comando de filtro com `grep` mostrado no **Passo 7** para acompanhar apenas os logs da aplicação.
* **Data/hora dos e-mails em UTC:** containers Alpine usam UTC por padrão (3 horas à frente de Brasília/João Pessoa). Caso prefira horário local no campo `dataHoraCriacao`, adicione `TZ: America/Fortaleza` em `environment:` do serviço `ms-vagas` no `docker-compose.yml` e recrie o container (`docker compose up -d ms-vagas`).

---

## Autor

**Michel Lavanere Sampaio**  
GitHub: [@devlavanere](https://github.com/devlavanere)  
Repositório: [devlavanere/linketinder-micronaut-docker](https://github.com/devlavanere/linketinder-micronaut-docker)

Projeto desenvolvido no contexto do programa **Acelera ZG — Desafio ZG-Hero (Trilha K4-T4)**. Uso educacional; consulte o repositório para informações sobre licença.
