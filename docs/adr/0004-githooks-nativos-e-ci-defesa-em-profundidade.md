# ADR 0004 — Git Hooks Nativos (`.githooks/`) e GitHub Actions CI em Defesa em Profundidade

- **Status:** Aceito
- **Data:** 2026-12-16
- **Pilar:** Proteção de Commits & Integração Contínua

## Contexto

Mesmo com formatador, linter e testes automatizados configurados no build, erros humanos (esquecer de rodar `./gradlew check`, escrever mensagens de commit inconsistentes) ainda podem poluir o histórico do repositório. Além disso, hooks locais do Git podem ser contornados voluntariamente via `git commit --no-verify` ou simplesmente não estar ativados após um `git clone`. Precisamos de proteção de commits leve, sem dependências de runtimes extras (como Node.js ou Python) e com garantia independente no servidor.

## Decisão

Implementar uma estratégia de **Defesa em Profundidade em duas camadas**:

1. **Camada Local — Git Hooks versionados em `.githooks/` (POSIX `sh`):**
   - `.githooks/pre-commit`: executa `./gradlew spotlessCheck detekt test --console=plain` antes de aceitar o commit.
   - `.githooks/commit-msg`: valida a primeira linha da mensagem contra *Conventional Commits* (`feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert`, escopo opcional, descrição de 3 a 72 caracteres), preservando commits automáticos de `Merge` e `Revert`.
   - Ativação em um comando via task Gradle `installGitHooks`, que configura `git config core.hooksPath .githooks`.

2. **Camada Remota — GitHub Actions (`.github/workflows/ci.yml`):**
   - Dispara automaticamente em `push` e `pull_request` para `main` e `develop`.
   - Opera sob princípio do menor privilégio (`permissions: contents: read`), configura JDK 21 (Temurin) e Gradle cache (`gradle/actions/setup-gradle@v4`) e executa `./gradlew check --no-daemon --stacktrace`.

## Alternativas Avaliadas

| Alternativa | Prós | Motivo da Rejeição |
| :--- | :--- | :--- |
| **Husky + commitlint (Node.js)** | Padrão popular em projetos JavaScript/TypeScript. | Introduz dependência de Node.js, `package.json` e `node_modules` em um repositório 100% Kotlin/JVM, violando o objetivo de ambiente enxuto e autossuficiente. |
| **`pre-commit` framework (Python)** | Ecossistema rico de hooks reutilizáveis. | Exige Python e `pip`/`pre-commit` instalados localmente pelo desenvolvedor, adicionando atrito desnecessário a um projeto JVM. |
| **Apenas hooks locais (sem CI)** | Feedback instantâneo na máquina do dev. | Pode ser burlado por `git commit --no-verify` ou ignorado por quem não rodou `./gradlew installGitHooks`. |
| **Apenas CI remoto (sem hooks locais)** | Impossível de burlar em branches protegidas. | Ciclo de feedback lento: o desenvolvedor só descobre erro de formatação ou mensagem fora do padrão após fazer `git push` e aguardar o runner remoto. |

## Consequências

### Positivas
- **Zero runtimes extras:** Usa apenas `sh` (disponível nativamente em Linux, macOS e Git Bash no Windows) e o próprio Gradle Wrapper.
- **Feedback rápido + garantia forte:** O erro é barrado localmente em segundos antes do commit; se houver bypass (`--no-verify`), o GitHub Actions barra a integração na branch protegida.
- **Histórico limpo e auditável:** Mensagens padronizadas em *Conventional Commits* facilitam rastreabilidade por fase/task e geração de changelogs.

### Trade-offs
- **Ativação inicial explícita:** Por segurança do próprio Git, `core.hooksPath` não é aplicado automaticamente no `git clone`; o desenvolvedor precisa rodar `./gradlew installGitHooks` uma única vez.
- **Tempo de `pre-commit`:** Rodar `spotlessCheck detekt test` a cada commit adiciona alguns segundos ao fluxo local — aceitável pelo porte enxuto do projeto e pela garantia de que nenhum commit quebrado entra no histórico.

## Evidências no Repositório
- `.githooks/pre-commit`
- `.githooks/commit-msg`
- `build.gradle.kts` (task `installGitHooks`)
- `.github/workflows/ci.yml`
