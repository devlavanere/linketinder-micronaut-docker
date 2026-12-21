<p align="center">
  <img src="https://capsule-render.vercel.app/api?type=waving&color=0:0F4C81,100:1E88E5&height=180&section=header&text=Linketinder%20Microsservicos&fontSize=42&fontColor=ffffff&desc=Micronaut%204%20%7C%20Groovy%204%20%7C%20PostgreSQL%20%7C%20TypeScript&descAlignY=70" alt="Linketinder Microsserviços Banner" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17%20(Temurin)-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Groovy-4.0.22-4298B8?style=flat-square&logo=apachegroovy&logoColor=white" alt="Groovy 4.0.22" />
  <img src="https://img.shields.io/badge/Micronaut-4.10.18-1A1A1A?style=flat-square&logo=micronaut&logoColor=white" alt="Micronaut 4.10.18" />
  <img src="https://img.shields.io/badge/Gradle-8.14.9-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle 8.14.9" />
  <img src="https://img.shields.io/badge/PostgreSQL-HikariCP%20%2B%20JDBC-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/Testes-Spock%20(23%2F23)-3C99DC?style=flat-square" alt="Spock Tests" />
  <img src="https://img.shields.io/badge/Frontend-TypeScript%20%2B%20Vite-3178C6?style=flat-square&logo=typescript&logoColor=white" alt="TypeScript e Vite" />
  <img src="https://img.shields.io/badge/Node.js-24.18.0-339933?style=flat-square&logo=nodedotjs&logoColor=white" alt="Node.js 24.18.0" />
</p>

Refatoração do backend do **Linketinder** para uma arquitetura de **4 microsserviços independentes** usando **Micronaut Framework 4**, **Groovy 4**, **REST API** e **PostgreSQL** (Trilha ZG-Hero **K4-T2**), preservando o **Princípio do Anonimato** no recrutamento às cegas e adicionando o fluxo de **competências com nível** (`BASICO`, `MEDIO`, `AVANCADO`).

**Desenvolvedor:** [Michel Lavanere Sampaio](https://github.com/devlavanere)

---

## Arquitetura dos Microsserviços

| Microsserviço | Porta | Responsabilidades | Endpoints Principais |
| :--- | :---: | :--- | :--- |
| **`ms-cadastro`** | `8081` | Login, CRUD de Candidatos, Empresas e Recrutadores (com DTOs anônimos/seguros) | `POST /api/login`, `GET/POST/DELETE /api/candidatos`, `GET/POST/DELETE /api/empresas`, `GET/POST/DELETE /api/recrutadores` |
| **`ms-competencias`** | `8082` | CRUD de Competências e vínculo com Candidatos incluindo **nível** (`BASICO`, `MEDIO`, `AVANCADO`) | `GET/POST/PUT/DELETE /api/competencias`, `POST /api/competencias/candidato`, `GET /api/competencias/candidato/{idCandidato}` |
| **`ms-vagas`** | `8083` | CRUD de Vagas e competências exigidas, sem expor dados sensíveis da empresa | `GET/POST/PUT/DELETE /api/vagas`, `GET /api/vagas/{id}`, `GET /api/vagas/empresa/{idEmpresa}` |
| **`ms-curtidas`** | `8084` | Registro de curtidas (Candidato, Empresa e Recrutador), detecção e consulta de Matches | `POST /api/curtidas`, `GET /api/matches?tipo={candidato\|empresa}&id={id}`, `GET /api/matches/candidato/{id}`, `GET /api/matches/empresa/{id}` |

### Fluxo Arquitetural (PlantUML)

```plantuml
@startuml
skinparam componentStyle rectangle
skinparam shadowing false
skinparam roundcorner 8

actor "Candidato / Empresa /\nRecrutador" as User

package "Frontend (localhost:5173)" {
  component "TypeScript + Vite\n(cadastro-competencias,\nvagas, dashboard, matches)" as FE
}

package "Microsserviços Micronaut 4 (Groovy 4 + Netty)" {
  component "ms-cadastro\n:8081" as MS1
  component "ms-competencias\n:8082" as MS2
  component "ms-vagas\n:8083" as MS3
  component "ms-curtidas\n:8084" as MS4
}

database "PostgreSQL\nlinketinder_micronaut\n(:5432)" as DB

User --> FE
FE --> MS1 : Auth, Candidatos,\nEmpresas, Recrutadores
FE --> MS2 : Competências\n+ Nível (Caso 1)
FE --> MS3 : Listagem e Gestão\nde Vagas
FE --> MS4 : Curtidas e\nMatches

MS1 --> DB : JDBC / HikariCP
MS2 --> DB : JDBC / HikariCP
MS3 --> DB : JDBC / HikariCP
MS4 --> DB : JDBC / HikariCP

note right of MS1
  Pré-match: oculta nome,
  e-mail, CPF e CNPJ.
end note

note right of MS4
  Pós-match: revela nome
  e e-mail apenas quando
  há interesse mútuo.
end note
@enduml
```

---

## Principais Decisões Técnicas

* **JDBC puro com HikariCP:** o módulo `io.micronaut.data` (`micronaut-data-jdbc`) foi removido dos quatro `build.gradle` porque seu proxy transacional bloqueava chamadas diretas a `dataSource.connection` (`NoConnectionException`). Os repositórios usam `micronaut-jdbc-hikari` com controle explícito de `commit`/`rollback`.
* **Testes isolados de Docker e de portas:** o plugin `io.micronaut.test-resources` foi removido dos módulos para conectar diretamente ao PostgreSQL local, e cada serviço define `micronaut.server.port: -1` em `src/test/resources/application-test.yml` para evitar conflito de porta ao rodar `./gradlew test`.
* **Anonimato garantido na camada de DTO:** endpoints públicos de candidatos, vagas e recrutadores retornam projeções sem CPF, CNPJ, e-mail ou senha; a revelação de contato acontece somente em `ms-curtidas` após match mútuo.
* **Fluxo de Competências com Nível (Caso 1):** após concluir o cadastro do candidato (`ms-cadastro`), o frontend inicia a sessão local e redireciona automaticamente para `/cadastro-competencias.html`, permitindo vincular competências existentes ou novas com nível `BASICO`, `MEDIO` ou `AVANCADO` (`ms-competencias`).

---

## Pré-requisitos e Banco de Dados

* **Java 17**, **Groovy 4.0.22**, **Micronaut 4.10.18** e **Gradle 8.14.9** (padronizados no `.sdkmanrc` da raiz)
* **PostgreSQL** em execução em `localhost:5432`
* **Node.js 24.18.0** (definido em `frontend/.nvmrc`, gerenciado via `nvm`)

Crie o banco e aplique o schema consolidado:

```bash
psql -h localhost -U postgres -c "CREATE DATABASE linketinder_micronaut;"
psql -h localhost -U postgres -d linketinder_micronaut -f database/init.sql
```

Defina as variáveis de ambiente de conexão em cada aba de terminal usada para backend ou testes:

```bash
export DB_USER=postgres
export DB_PASSWORD='sua_senha_do_postgres'
```

---

## Como Executar

### Backend (uma aba de terminal por microsserviço)

Em 4 abas separadas, a partir da raiz do projeto:

```bash
# Aba 1 — ms-cadastro (8081)
export DB_USER=postgres DB_PASSWORD='sua_senha_do_postgres'
cd ms-cadastro && ./gradlew run

# Aba 2 — ms-competencias (8082)
export DB_USER=postgres DB_PASSWORD='sua_senha_do_postgres'
cd ms-competencias && ./gradlew run

# Aba 3 — ms-vagas (8083)
export DB_USER=postgres DB_PASSWORD='sua_senha_do_postgres'
cd ms-vagas && ./gradlew run

# Aba 4 — ms-curtidas (8084)
export DB_USER=postgres DB_PASSWORD='sua_senha_do_postgres'
cd ms-curtidas && ./gradlew run
```

### Frontend (`http://localhost:5173`)

Em uma 5ª aba:

```bash
cd frontend
nvm use
npm install
npm run dev
```

### Credenciais iniciais do seed (`database/init.sql`)

* **Candidato:** `sandubinha@email.com` / `senha123`
* **Empresa:** `recrutamento@pastelsoft.com` / `senha123`

---

## Testes Automatizados (Spock)

Execute a suíte de cada microsserviço (com `DB_USER` e `DB_PASSWORD` exportados para o spec `@MicronautTest` de contexto):

```bash
cd ms-cadastro && ./gradlew test       # 6 unitários + 1 contexto (7)
cd ms-competencias && ./gradlew test   # 2 unitários + 1 contexto (3)
cd ms-vagas && ./gradlew test          # 5 unitários + 1 contexto (6)
cd ms-curtidas && ./gradlew test       # 6 unitários + 1 contexto (7)
```

Total validado: **23 testes aprovados** (19 unitários BDD com Spock + 4 testes de contexto Micronaut).
