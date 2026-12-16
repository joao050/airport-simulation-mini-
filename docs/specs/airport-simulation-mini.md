# Airport Simulation Mini — Especificação Técnica & Engenharia de Ambiente (Kotlin)

## Problem Statement

Em projetos de Engenharia de Software, manter qualidade, consistência de estilo e prevenção de defeitos antes mesmo do código chegar ao repositório remoto exige uma **toolchain integrada e tecnicamente justificada** — indo além de apenas "fazer compilar".

Para demonstrar essas práticas fora do ecossistema Python em um cenário corporativo realista, precisamos de um repositório em **Kotlin (JVM)** com quatro pilares bem fundamentados (gerenciador de dependências, formatador/organizador de imports, linter estático e proteção de commits) aplicados sobre um domínio enxuto, mas com regras de negócio críticas e testáveis: um **simulador discreto de controle de pátio e pista de aeroporto** (embarque, desembarque, alocação de vagas e exclusão mútua anticolisão).

## Solution

Construir o repositório `airport-simulation-mini` em **Kotlin 2.x (JVM)** estruturado em torno de:

1. **Ambiente de Engenharia Reprodutível (4 Pilares + Defesa em Profundidade):**
   - **Dependências & Build:** Gradle (Kotlin DSL) + Version Catalog (`gradle/libs.versions.toml`) + Gradle Wrapper (`gradlew`).
   - **Formatador & Imports:** Spotless + `ktfmt` (estilo `kotlinlang`), garantindo formatação determinística e organização/limpeza automática de imports.
   - **Linter (Análise Estática):** Detekt com regras configuradas em `config/detekt/detekt.yml`, complementado por `kotlinc` com warnings tratados como erro.
   - **Proteção de Commits:** Hooks versionados em `.githooks/` (`pre-commit` e `commit-msg`) instalados automaticamente via task do Gradle (`core.hooksPath = .githooks`), sem exigir runtimes externos (Node.js ou Python), espelhados por um workflow leve de **GitHub Actions** como segunda camada contra `git commit --no-verify`.
   - **Documentação Técnica:** `README.md` executivo + 4 micro-ADRs em `docs/adr/` registrando contexto, alternativas avaliadas e justificativas técnicas de cada pilar.

2. **Núcleo de Simulação Determinístico (Domínio de Aeroporto):**
   - Simula **6 aviões simultâneos** disputando **1 pista compartilhada (`Pista 09L`)** e **3 portões (`G1`, `G2`, `G3`)**, avançando minuto a minuto (`T+01`, `T+02`, ...) sob 4 invariantes de segurança e operação.
   - Exibe o log cronológico de eventos no terminal e, na fase final, exporta a linha do tempo em JSON para um **visualizador estático em HTML/CSS/JS**.

## User Stories

1. Como **desenvolvedor ou avaliador**, quero clonar o repositório e executar `./gradlew check` sem precisar instalar Gradle, Python ou Node.js manualmente, para que o ambiente seja 100% reprodutível.
2. Como **desenvolvedor**, quero rodar `./gradlew spotlessApply` para formatar automaticamente o código Kotlin e organizar/remover imports não utilizados de forma determinística.
3. Como **desenvolvedor**, quero que o linter (`Detekt`) falhe o build diante de *code smells*, complexidade excessiva ou potenciais bugs, para garantir análise estática além do estilo visual.
4. Como **mantenedor**, quero que o hook `pre-commit` bloqueie commits com código mal formatado ou violações do Detekt, e que o hook `commit-msg` rejeite mensagens fora do padrão *Conventional Commits*, para proteger o histórico do repositório.
5. Como **mantenedor**, quero que o CI no GitHub Actions execute as mesmas verificações do hook local, para impedir que código fora do padrão chegue à branch principal via `git commit --no-verify`.
6. Como **avaliador**, quero ler ADRs concisos explicando as alternativas consideradas e os motivos técnicos de cada ferramenta escolhida, para avaliar a profundidade das decisões de Engenharia de Software.
7. Como **operador/usuário da simulação**, quero executar o simulador com 6 aviões, 3 portões e 1 pista compartilhada e acompanhar minuto a minuto no terminal chegadas, pousos, tempos de desembarque/embarque, portão ocupado e decolagens.
8. Como **controlador de tráfego (invariante R1)**, quero que nunca dois aviões ocupem a `Pista 09L` no mesmo minuto (seja pouso+pouso, decolagem+decolagem ou pouso+decolagem), para garantir ausência total de colisões.
9. Como **controlador de tráfego (invariante R2)**, quero que, em caso de disputa pela pista no mesmo minuto entre um avião em aproximação e um pronto para decolar, o pouso tenha prioridade — desde que exista portão livre.
10. Como **controlador de tráfego (invariante R3)**, quero que um avião em aproximação aguarde em órbita caso todos os 3 portões estejam ocupados, e que um avião só libere seu portão ao iniciar a decolagem na pista (evitando *deadlock* quando todos os portões estão cheios e há aviões no ar querendo pousar).
11. Como **apresentador (Fase 4)**, quero exportar a linha do tempo da simulação em JSON e abri-la em uma página HTML/CSS/JS simples, para demonstrar visualmente o fluxo dos aviões na pista e nos portões passo a passo.

## Implementation Decisions

### 1. Arquitetura de Módulos e Seams (`codebase-design`)

Para maximizar **depth**, **leverage** e **locality**, a aplicação Kotlin é dividida em apenas dois módulos principais com interfaces pequenas e explícitas:

- **Módulo Profundo 1 — `AirportSimulator` (Núcleo de Domínio em `com.airport.simulation.domain`):**
  - **Interface (Seam principal):**
    ```kotlin
    fun run(config: AirportConfig, flights: List<FlightPlan>): SimulationResult
    ```
  - **Implementation (oculta atrás da interface):**
    - Validação de pré-condições de entrada (`gateCount >= 1`, `runwayName` não vazio, IDs de voo únicos, durações de embarque/desembarque `>= 1`, `arrivalMinute >= 1`).
    - Máquina de estados discreta por voo:
      ```text
      SCHEDULED ──▶ WAITING_TO_LAND ──▶ LANDING (1 min, usa Pista + reserva Portão)
        ──▶ DEBOARDING (X min, no Portão) ──▶ BOARDING (Y min, no Portão)
        ──▶ WAITING_TO_TAKEOFF (no Portão) ──▶ TAKING_OFF (1 min, usa Pista + libera Portão)
        ──▶ COMPLETED
      ```
    - **Regra de desempate anticolisão e anti-deadlock por minuto (`T`):**
      1. Avança voos já em `LANDING` (vão para `DEBOARDING`) e em `TAKING_OFF` (vão para `COMPLETED`), liberando a pista no início do minuto seguinte.
      2. Decrementa contadores de `DEBOARDING` e `BOARDING` nos portões; ao zerar `DEBOARDING` entra em `BOARDING`; ao zerar `BOARDING` entra em `WAITING_TO_TAKEOFF`.
      3. Registra novos aviões cujo `arrivalMinute == T` em `WAITING_TO_LAND`.
      4. **Alocação da Pista (exatamente 1 operação por minuto no máximo):**
         - Se houver avião em `WAITING_TO_LAND` **e** existir ao menos 1 portão livre → autoriza o primeiro da fila (FIFO) a entrar em `LANDING`, reservando o menor portão livre (`G1`, `G2`, `G3`).
         - Caso contrário, se houver avião em `WAITING_TO_TAKEOFF` → autoriza o primeiro da fila (FIFO) a entrar em `TAKING_OFF` e **libera imediatamente o portão** que ele ocupava.
         - *(Nota arquitetural: essa condição resolve naturalmente o deadlock! Quando os 3 portões estão ocupados, ninguém pode pousar, então o controlador prioriza a decolagem de quem já terminou o embarque, liberando vaga para o próximo pouso.)*
      5. Emite eventos estruturados (`SimulationEvent`) e um snapshot do minuto (`TickSnapshot`) para o `SimulationResult`.
      6. Proteção de término (*safety bound*): limite máximo de ticks configurável para impedir laços infinitos em cenários inválidos.
  - **Invariantes garantidos na saída (`SimulationResult`):**
    - Em qualquer `TickSnapshot`, `runwayOccupants.size <= 1` (R1).
    - Em qualquer `TickSnapshot`, cada portão tem no máximo 1 avião e `occupiedGates <= config.gateCount` (R3).
    - Todos os voos válidos atingem `COMPLETED` após cumprirem exatamente seus minutos de desembarque e embarque (R4).

- **Módulo 2 — `SimulationRenderer` (Seam de Apresentação em `com.airport.simulation.output`):**
  - **Seam real com 2 Adapters** consumindo o mesmo contrato imutável `SimulationResult`:
    - **Adapter 1 (`ConsoleTimelineRenderer`):** formata `SimulationResult` em texto cronológico legível para o terminal (`[T+01]`, pista, portão, progresso de embarque/desembarque, fila de espera e resumo final).
    - **Adapter 2 (`JsonReportExporter` — Fase 4):** serializa `SimulationResult` em JSON limpo (sem depender de frameworks pesados; `kotlinx.serialization` ou serialização estruturada simples) para alimentar o visualizador estático em `web/` (`index.html`, `styles.css`, `app.js`).

- **Entrypoint (`Main.kt`):**
  - Instancia o cenário padrão (6 voos configurados, 3 portões `G1`–`G3`, 1 pista `Pista 09L`), invoca `AirportSimulator.run(...)`, imprime via `ConsoleTimelineRenderer` e (na Fase 4) grava `web/data/simulation-report.json`.

### 2. Toolchain & Engenharia de Ambiente

| Pilar | Ferramenta | Configuração / Artefato no Repo |
| :--- | :--- | :--- |
| **Dependências & Build** | Gradle (Kotlin DSL) + Version Catalog + Wrapper | `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat` |
| **Formatador & Imports** | Spotless + `ktfmt` (`kotlinlangStyle`) | Plugin `com.diffplug.spotless` em `build.gradle.kts` (`spotlessCheck` / `spotlessApply`) |
| **Linter** | Detekt + `kotlinc` (`allWarningsAsErrors`) | Plugin `io.gitlab.arturbosch.detekt` + `config/detekt/detekt.yml` |
| **Proteção de Commits** | `.githooks/` (`pre-commit`, `commit-msg`) + Task Gradle `installGitHooks` + GitHub Actions CI | `.githooks/pre-commit`, `.githooks/commit-msg`, `.github/workflows/ci.yml` |
| **Higiene de Repo** | `.editorconfig`, `.gitignore`, `PROJECT_TASKS.md`, `docs/adr/0001..0004` | Raiz do projeto e `docs/adr/` |

### 3. Estrutura Planejada do Repositório

```text
airport-simulation-mini/
├── .github/workflows/ci.yml
├── .githooks/
│   ├── pre-commit
│   └── commit-msg
├── config/detekt/detekt.yml
├── docs/
│   ├── adr/
│   │   ├── 0001-gradle-kotlin-dsl-e-version-catalog.md
│   │   ├── 0002-spotless-com-ktfmt.md
│   │   ├── 0003-detekt-analise-estatica.md
│   │   └── 0004-githooks-nativos-e-ci-defesa-em-profundidade.md
│   └── specs/airport-simulation-mini.md
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── src/
│   ├── main/kotlin/com/airport/simulation/
│   │   ├── Main.kt
│   │   ├── domain/        # AirportSimulator, modelos, eventos, invariantes
│   │   └── output/        # ConsoleTimelineRenderer, JsonReportExporter
│   └── test/kotlin/com/airport/simulation/
│       └── domain/        # AirportSimulatorTest (JUnit 5)
├── web/                   # Fase 4: index.html, styles.css, app.js
├── .editorconfig
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── PROJECT_TASKS.md
└── README.md
```

## Testing Decisions

- **Framework:** JUnit 5 (`org.junit.jupiter`) via `./gradlew test`.
- **Seam principal de teste:** `AirportSimulator.run(config, flights)` — todos os testes de regra de negócio cruzam diretamente essa interface pública, sem mocks e sem acessar helpers privados.
- **Casos obrigatórios cobertos pela suíte:**
  1. **Invariante R1 (Anticolisão):** No cenário padrão com 6 aviões (e em cenário de estresse com chegadas simultâneas), nenhum `TickSnapshot` apresenta mais de 1 avião usando a pista.
  2. **Invariante R2 (Prioridade de Pouso):** Quando um avião está pronto para decolar e outro chega para pousar no mesmo minuto (com portão livre), o pouso é autorizado primeiro.
  3. **Invariante R3 (Capacidade de Portões & Anti-Deadlock):** Com 3 portões ocupados e novos aviões chegando, os aviões aguardam em órbita; assim que um voo termina embarque, ele tem prioridade para decolar e liberar o portão sem travar a simulação.
  4. **Invariante R4 (Tempos de Desembarque e Embarque):** Cada voo permanece exatamente o número configurado de minutos em `DEBOARDING` e `BOARDING` antes de solicitar decolagem.
  5. **Validação de Entrada:** Configurações inválidas (ex.: 0 portões, IDs duplicados, tempos `<= 0`) falham rápido com exceção explícita (`IllegalArgumentException`).
  6. **Adapter de Saída:** `ConsoleTimelineRenderer` gera saída determinística contendo ticks, identificadores de voo, pista e portões; `JsonReportExporter` (Fase 4) produz JSON válido com a linha do tempo completa.
- **Verificação da Toolchain (Gate de Ambiente):**
  - `./gradlew spotlessCheck` passa em código limpo e falha em código fora de padrão / import não usado.
  - `./gradlew detekt` passa em código limpo e falha em violação de regra estática.
  - Teste manual controlado dos hooks `.githooks/pre-commit` e `.githooks/commit-msg` confirmando bloqueio de commit inválido.

## Out of Scope

- Simulação física em tempo real (`Thread.sleep` / concorrência real com threads ou corrotinas de relógio de parede) — o relógio é discreto e determinístico.
- Múltiplas pistas, meteorologia, cancelamentos de voo, combustível finito ou atrasos aleatórios (RNG).
- Banco de dados, API REST ou frameworks frontend (React/Vue/Angular) — a Fase 4 usa apenas HTML, CSS e JS puro lendo o JSON exportado.
- Publicação de artefatos em Maven Central ou empacotamento Docker.

## Further Notes

- **Pré-requisito de ambiente local (Windows):** O `java` padrão atual no PATH é JRE 8 (`1.8.0_401`). Na abertura da **Fase 1**, vamos verificar se há um JDK 17/21 instalado em outro diretório ou instalar o **Eclipse Temurin JDK 21** para executar o Gradle Wrapper e Kotlin 2.x localmente.
- **Execução por Fases (com controle em `PROJECT_TASKS.md`):**
  - **Fase 1:** Bootstrap do repo em `C:\Users\ADM\.gemini\antigravity\scratch\airport-simulation-mini`, Gradle + Version Catalog + Wrapper, Spotless/ktfmt, Detekt, `.githooks` + CI e cópia desta spec para `docs/specs/`.
  - **Fase 2:** Domínio da simulação + testes JUnit 5 (via TDD se desejar) + saída no terminal.
  - **Fase 3:** `README.md` + 4 micro-ADRs em `docs/adr/`.
  - **Fase 4:** Exportador JSON + visualizador estático HTML/CSS/JS em `web/`.
