# Airport Simulation Mini (Kotlin)

Simulador discreto de controle de pátio e pista de aeroporto escrito em **Kotlin 2.0.21 (JVM 21)**, projetado como laboratório prático de **Engenharia de Ambiente** — demonstrando como unir gerenciador de dependências reprodutível, formatador determinístico, análise estática rigorosa e proteção de commits em defesa em profundidade sobre um domínio com invariantes críticas de segurança.

---

## 1. Matriz Comparativa da Toolchain (4 Pilares)

Cada escolha de ferramenta está documentada em um micro-ADR em [`docs/adr/`](docs/adr/):

| Pilar | Ferramenta Adotada | Versão | Alternativas Avaliadas | Justificativa Técnica | ADR |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Dependências & Build** | **Gradle (Kotlin DSL)** + Version Catalog (`libs.versions.toml`) + Wrapper (`gradlew`) | Gradle `8.12.1` / Kotlin `2.0.21` / JDK `21` | Maven (`pom.xml`), Gradle Groovy DSL, Amper | Build 100% reprodutível sem Gradle global; scripts tipados na mesma linguagem do projeto; versões centralizadas em `gradle/libs.versions.toml` e `jvmToolchain(21)`. | [ADR 0001](docs/adr/0001-gradle-kotlin-dsl-e-version-catalog.md) |
| **Formatador & Imports** | **Spotless** + **`ktfmt`** (`kotlinlangStyle`) | Spotless `7.0.2` / `ktfmt` `0.54` | `ktlint`, formatação apenas via IDE, `detekt-formatting` | Formatação 100% determinística a partir da AST (4 espaços, `LF`, limpeza automática de imports) cobrindo `src/**/*.kt` e `*.gradle.kts`, separada do linter semântico. | [ADR 0002](docs/adr/0002-spotless-com-ktfmt.md) |
| **Linter (Análise Estática)** | **Detekt** + **`kotlinc` (`allWarningsAsErrors`)** | Detekt `1.23.7` | Apenas `ktlint`, SonarQube/SonarCloud, apenas `kotlinc` | Análise estática local e offline com `maxIssues: 0`, limiares de complexidade (`CyclomaticComplexMethod`, `LongMethod`, `ReturnCount`) e alertas do compilador como erro. | [ADR 0003](docs/adr/0003-detekt-analise-estatica.md) |
| **Proteção de Commits & CI** | **`.githooks/` (POSIX `sh`)** + task `installGitHooks` + **GitHub Actions** | Hooks nativos + `ubuntu-latest` / JDK 21 | Husky + commitlint (Node.js), `pre-commit` (Python), apenas local ou apenas CI | Zero runtimes extras (sem Node/Python); bloqueia código fora do padrão e mensagens fora de *Conventional Commits* localmente e espelha `./gradlew check` no CI contra `--no-verify`. | [ADR 0004](docs/adr/0004-githooks-nativos-e-ci-defesa-em-profundidade.md) |

---

## 2. Domínio da Simulação & As 4 Regras de Ouro

O núcleo simula **6 voos** (`LA3001`, `G31002`, `AD4003`, `LA3004`, `G31005`, `AD4006`) disputando **1 pista compartilhada (`Pista 09L`)** e **3 portões (`G1`, `G2`, `G3`)**, avançando em relógio discreto minuto a minuto (`T+01`, `T+02`, ...).

### Máquina de Estados por Voo

```text
SCHEDULED ──▶ WAITING_TO_LAND ──▶ LANDING (1 min, Pista + reserva Portão)
  ──▶ DEBOARDING (X min, Portão) ──▶ BOARDING (Y min, Portão)
  ──▶ WAITING_TO_TAKEOFF (Portão) ──▶ TAKING_OFF (1 min, Pista + libera Portão)
  ──▶ COMPLETED
```

### Invariantes Garantidas pelo Motor (`AirportSimulator`)

- **R1 — Exclusão Mútua Anticolisão:** No máximo **1 aeronave** ocupa a `Pista 09L` por minuto (jamais dois pousos, duas decolagens ou pouso + decolagem simultâneos).
- **R2 — Prioridade de Pouso:** Em caso de disputa pela pista no mesmo minuto entre uma aeronave em órbita e outra pronta para decolar, o **pouso tem prioridade** — desde que haja ao menos um portão livre.
- **R3 — Capacidade de Portões & Anti-Deadlock:** Se todos os 3 portões estiverem ocupados, aeronaves em aproximação permanecem em órbita (`WAITING_TO_LAND`); aeronaves prontas para decolar recebem a pista e **liberam o portão imediatamente** ao entrar em `TAKING_OFF`, evitando travamento (*deadlock*).
- **R4 — Tempos Exatos de Solo:** Cada voo cumpre exatamente os minutos configurados de `DEBOARDING` e `BOARDING` antes de entrar na fila de decolagem.

### Arquitetura em Módulos Profundos

- `com.airport.simulation.domain`: `AirportSimulator.run(config, flights) -> SimulationResult` encapsula validações de entrada, filas FIFO, máquina de estados e invariantes estruturais (`AirportConfig`, `FlightPlan`, `SimulationEvent`, `TickSnapshot`, `SimulationResult`).
- `com.airport.simulation.output`: *Adapters* de saída desacoplados que consomem o contrato imutável `SimulationResult` (`ConsoleTimelineRenderer` para o terminal e `JsonReportExporter` exportando `web/data/simulation-report.json` + `simulation-report.js`).

---

## 3. Guia de Uso

### Pré-requisitos

- **JDK 21** (ex.: Eclipse Temurin 21). Não é necessário instalar Gradle, Kotlin, Node.js ou Python globalmente.

> **Dica no Windows:** caso o `java` padrão do seu `PATH` seja mais antigo (ex.: JRE 8), aponte `JAVA_HOME` para o JDK 21 na sessão do PowerShell antes de rodar o wrapper:
> ```powershell
> $env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot'
> ```

### Setup Inicial (1 vez após `git clone`)

Ativa os hooks versionados de `.githooks/` (`pre-commit` e `commit-msg`):

```bash
# Linux / macOS
./gradlew installGitHooks

# Windows (PowerShell)
.\gradlew.bat installGitHooks
```

### Comandos Principais

| Objetivo | Linux / macOS | Windows (PowerShell) |
| :--- | :--- | :--- |
| **Executar o simulador no terminal** | `./gradlew run` | `.\gradlew.bat run` |
| **Verificação completa (CI local)** | `./gradlew check` | `.\gradlew.bat check` |
| **Formatar código e organizar imports** | `./gradlew spotlessApply` | `.\gradlew.bat spotlessApply` |
| **Checar formatação (sem alterar)** | `./gradlew spotlessCheck` | `.\gradlew.bat spotlessCheck` |
| **Rodar análise estática (Detekt)** | `./gradlew detekt` | `.\gradlew.bat detekt` |
| **Rodar suíte de testes (JUnit 5)** | `./gradlew test` | `.\gradlew.bat test` |

### Visualizador Web (`web/index.html`)

Após rodar `./gradlew run` (ou usando o bundle padrão já incluído em `web/data/simulation-report.js`):
- **Abertura direta:** dê duplo clique em `web/index.html` no navegador (funciona via `file://` sem servidor externo); ou
- **Servidor estático opcional:** sirva a pasta `web/` em qualquer servidor HTTP local para leitura direta de `web/data/simulation-report.json` (ou carregue outro relatório pelo botão **Carregar JSON** no topo do painel).

---

## 4. Evidências de Qualidade & Execução

### Saída Real da Simulação (`./gradlew run`)

Trecho da execução real do cenário padrão (6 voos, 3 portões, 1 pista), destacando **R3 anti-deadlock** em `[T+06] → [T+07]` e **R2 prioridade de pouso** em `[T+09]`:

```text
=== Airport Simulation Mini ===
Pista: Pista 09L | Portoes (3): G1, G2, G3 | Voos: 6 voos

[T+01] Pista 09L: LA3001 (LANDING)
  Portoes -> G1: LA3001 (LANDING) | G2: LIVRE | G3: LIVRE
  Filas   -> Orbita: [G31002] | Decolagem: []
  * ARRIVED_IN_ORBIT: LA3001
  * ARRIVED_IN_ORBIT: G31002
  * LANDING_STARTED: LA3001 (pista=Pista 09L, portao=G1)
...
[T+06] Pista 09L: LA3001 (TAKING_OFF)
  Portoes -> G1: LIVRE | G2: G31002 (BOARDING, 2m) | G3: AD4003 (BOARDING, 2m)
  Filas   -> Orbita: [LA3004, G31005] | Decolagem: []
  * READY_FOR_TAKEOFF: LA3001 (portao=G1)
  * BOARDING_STARTED: AD4003 (portao=G3)
  * TAKEOFF_STARTED: LA3001 (pista=Pista 09L)

[T+07] Pista 09L: LA3004 (LANDING)
  Portoes -> G1: LA3004 (LANDING) | G2: G31002 (BOARDING, 1m) | G3: AD4003 (BOARDING, 1m)
  Filas   -> Orbita: [G31005] | Decolagem: []
  * FLIGHT_COMPLETED: LA3001
  * LANDING_STARTED: LA3004 (pista=Pista 09L, portao=G1)
...
[T+09] Pista 09L: G31005 (LANDING)
  Portoes -> G1: LA3004 (BOARDING, 2m) | G2: G31005 (LANDING) | G3: AD4003 (WAITING_TO_TAKEOFF)
  Filas   -> Orbita: [AD4006] | Decolagem: [AD4003]
  * BOARDING_STARTED: LA3004 (portao=G1)
  * FLIGHT_COMPLETED: G31002
  * ARRIVED_IN_ORBIT: AD4006
  * LANDING_STARTED: G31005 (pista=Pista 09L, portao=G2)
...
=== Resumo Final ===
Duracao total: 16 min
Voos concluidos: 6/6
Colisoes na pista: 0
```

### Cobertura de Verificação (`./gradlew check`)

- **Spotless (`ktfmt`):** `spotlessKotlinCheck` e `spotlessKotlinGradleCheck` verdes.
- **Detekt:** `0 issues` com `maxIssues: 0` e `warningsAsErrors: true` (`config/detekt/detekt.yml`).
- **Compilador Kotlin:** `allWarningsAsErrors = true` com zero warnings.
- **Suíte JUnit 5 (`21/21 PASSED`):**
  - `AirportSimulatorTest` (9 testes): cenário padrão 6 voos, exclusão mútua R1, prioridade de pouso R2, lotação de portões/anti-deadlock R3, tempos exatos R4, rajada simultânea de 8 voos, preservação FIFO, lacunas ociosas, entradas inválidas e `maxTicks`.
  - `DomainModelInvariantsTest` (5 testes): invariantes estruturais de `AirportConfig`, `FlightPlan`, `SimulationEvent`, `TickSnapshot` e `SimulationResult`.
  - `ConsoleTimelineRendererTest` (3 testes): cabeçalho, ticks/filas/eventos e resumo final determinístico.
  - `JsonReportExporterTest` (3 testes): serialização JSON estruturada com escape de caracteres, linha do tempo completa e exportação do bundle web (`simulation-report.json` + `simulation-report.js`).
  - `SmokeTest` (1 teste): sanidade da execução JUnit 5.
- **Proteção de Commits & CI:** `.githooks/pre-commit` + `.githooks/commit-msg` ativos localmente e espelhados em [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

---

## 5. Estrutura do Repositório

```text
airport-simulation-mini/
├── .github/workflows/ci.yml          # CI (JDK 21 + ./gradlew check)
├── .githooks/
│   ├── pre-commit                    # Spotless + Detekt + JUnit 5
│   └── commit-msg                    # Validador Conventional Commits
├── config/detekt/detekt.yml          # Regras estáticas (maxIssues: 0)
├── docs/
│   ├── adr/                          # 4 micro-ADRs da toolchain
│   └── specs/airport-simulation-mini.md
├── gradle/
│   ├── libs.versions.toml            # Version Catalog centralizado
│   └── wrapper/                      # Gradle Wrapper 8.12.1
├── src/
│   ├── main/kotlin/com/airport/simulation/
│   │   ├── Main.kt
│   │   ├── domain/                   # AirportSimulator e modelos/invariantes
│   │   └── output/                   # ConsoleTimelineRenderer e JsonReportExporter
│   └── test/kotlin/com/airport/simulation/
├── web/                              # Painel visual estático (index.html, styles.css, app.js)
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                           # Licença MIT
├── PROJECT_TASKS.md                  # Controle de entregas por fase
└── README.md
```

---

## 6. Roadmap por Fases

Acompanhamento detalhado em [`PROJECT_TASKS.md`](PROJECT_TASKS.md) e especificação completa em [`docs/specs/airport-simulation-mini.md`](docs/specs/airport-simulation-mini.md):

- [x] **Fase 1:** Fundação & Toolchain (Gradle/Catalog, Spotless/ktfmt, Detekt, `.githooks` + CI)
- [x] **Fase 2:** Núcleo da Simulação (Domínio, R1–R4, JUnit 5 e `ConsoleTimelineRenderer`)
- [x] **Fase 3:** Documentação & Justificativas Técnicas (4 micro-ADRs + `README.md` + `LICENSE` MIT)
- [x] **Fase 4:** Visualizador Web estático (`JsonReportExporter` + painel HTML/CSS/JS em `web/`)

---

## 7. Licença

Distribuído sob a licença **MIT**. Consulte o arquivo [`LICENSE`](LICENSE) para o texto completo.

As ferramentas de build, análise estática e testes utilizadas neste repositório (Gradle Wrapper, Kotlin, Spotless/`ktfmt`, Detekt e JUnit 5) operam sob licenças Open Source permissivas compatíveis (Apache-2.0 e EPL-2.0 em escopo exclusivo de testes).
