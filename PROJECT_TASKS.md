# PROJECT_TASKS.md — Airport Simulation Mini (Kotlin)

Controle leve de entregas por fase. Especificação completa em [`docs/specs/airport-simulation-mini.md`](docs/specs/airport-simulation-mini.md).

## Fase 1 — Fundação & Toolchain (Engenharia de Ambiente)
- [x] `#TASK-01` Inicializar repositório Git, `.gitignore`, `.editorconfig` e estrutura de pastas
- [x] `#TASK-02` Configurar Gradle (Kotlin DSL), Version Catalog (`gradle/libs.versions.toml`) e Gradle Wrapper (`gradlew`)
- [x] `#TASK-03` Configurar Spotless (`ktfmt`) e Detekt (`config/detekt/detekt.yml`) + `kotlinc` warnings como erro
- [x] `#TASK-04` Configurar proteção de commits (`.githooks/pre-commit`, `.githooks/commit-msg`, task `installGitHooks`) e CI no GitHub Actions

## Fase 2 — Núcleo da Simulação (Kotlin + JUnit 5)
- [x] `#TASK-05` Modelar domínio e invariantes (`AirportConfig`, `FlightPlan`, `SimulationEvent`, `TickSnapshot`, `SimulationResult`)
- [x] `#TASK-06` Implementar `AirportSimulator.run(...)` com as 4 regras de ouro (6 aviões, 3 portões, 1 pista compartilhada)
- [x] `#TASK-07` Implementar suíte JUnit 5 cobrindo anticolisão (R1), prioridade de pouso (R2), portões/anti-deadlock (R3) e tempos (R4)
- [x] `#TASK-08` Implementar `ConsoleTimelineRenderer` e `Main.kt` com saída cronológica no terminal

## Fase 3 — Documentação & Justificativas Técnicas
- [x] `#TASK-09` Redigir 4 micro-ADRs em `docs/adr/` (Gradle/Catalog, Spotless/ktfmt, Detekt, Git Hooks + CI)
- [x] `#TASK-10` Redigir `README.md` completo com matriz comparativa, guia de uso e evidências de qualidade
- [x] `#TASK-13` Adicionar arquivo `LICENSE` (MIT) e seção de licenciamento no `README.md`

## Fase 4 — Visualizador Web (HTML/CSS/JS)
- [x] `#TASK-11` Implementar `JsonReportExporter` exportando `web/data/simulation-report.json`
- [x] `#TASK-12` Construir painel estático em `web/` (`index.html`, `styles.css`, `app.js`) reproduzindo a simulação minuto a minuto
