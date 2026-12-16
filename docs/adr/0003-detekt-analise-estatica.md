# ADR 0003 — Detekt e `kotlinc` Warnings-as-Errors para Análise Estática

- **Status:** Aceito
- **Data:** 2026-12-16
- **Pilar:** Linter & Análise Estática

## Contexto

Garantir formatação visual consistente não impede problemas estruturais de engenharia, como funções excessivamente longas, alta complexidade ciclomática, exceções engolidas, uso inseguro de `!!`, números mágicos em regras de negócio ou imports curinga (`*`). Precisamos de uma camada de análise estática capaz de falhar o build automaticamente diante de *code smells* e potenciais defeitos.

## Decisão

Adotar o **Detekt `1.23.7`** (`io.gitlab.arturbosch.detekt`) configurado em `config/detekt/detekt.yml` com:
- `buildUponDefaultConfig = true`, `parallel = true` e **`maxIssues: 0`** (tolerância zero a violações);
- `config.validation: true` e `config.warningsAsErrors: true` (falha se o próprio arquivo de configuração ficar obsoleto);
- Limiares explícitos de complexidade (`CyclomaticComplexMethod: 12`, `LongMethod: 50`, `LongParameterList: 6/7`, `TooManyFunctions: 12`);
- Regras de segurança e higiene (`UnsafeCallOnNullableType`, `SwallowedException`, `TooGenericExceptionCaught`, `MagicNumber` fora de testes/constantes, `MaxLineLength: 100`, `ReturnCount: 3`, `UnusedImports`, `UnusedPrivateMember`, `WildcardImport`);
- Relatórios em HTML e TXT habilitados por execução.

Complementarmente, ativar **`allWarningsAsErrors.set(true)`** no compilador `kotlinc` em `build.gradle.kts`, impedindo que alertas do compilador (casts desnecessários, variáveis não usadas, APIs depreciadas) sejam ignorados.

## Alternativas Avaliadas

| Alternativa | Prós | Motivo da Rejeição |
| :--- | :--- | :--- |
| **Apenas `ktlint`** | Rápido e amplamente conhecido. | Foca quase exclusivamente em estilo/convenção visual; não analisa complexidade ciclomática, profundidade de métodos, tratamento de exceções ou *code smells* estruturais. |
| **SonarQube / SonarCloud** | Análise profunda multi-linguagem e painel histórico de dívida técnica. | Exige servidor externo ou serviço SaaS autenticado, quebrando o requisito de execução 100% local, offline e reprodutível no hook `pre-commit`. |
| **Apenas warnings do `kotlinc`** | Zero plugins adicionais. | Detecta apenas alertas sintáticos/semânticos do compilador, sem métricas de complexidade nem regras arquiteturais/estilo semântico. |

## Consequências

### Positivas
- **Feedback imediato e local:** Desenvolvedores recebem falhas determinísticas via `./gradlew detekt` (e automaticamente em `./gradlew check` e no `pre-commit`) antes de abrir PR.
- **Tolerância zero (`maxIssues: 0`):** Evita o acúmulo silencioso de dívida técnica (*broken windows*) ao longo das fases do projeto.
- **Dupla barreira estática:** `kotlinc` (`allWarningsAsErrors`) captura problemas de tipagem/compilação, enquanto Detekt protege legibilidade, simplicidade e segurança idiomática.

### Trade-offs
- **Custo de calibração inicial:** Regras como `MagicNumber` ou `ReturnCount` podem exigir ajustes conscientes (por exemplo, ignorar `**/test/**` e constantes declaradas) para evitar falsos positivos sem enfraquecer a análise no código de produção.
- **Acoplamento à versão do Kotlin:** Versões do Detekt acompanham o compilador Kotlin embarcado, exigindo atenção ao atualizar o Kotlin no Version Catalog.

## Evidências no Repositório
- `config/detekt/detekt.yml`
- `build.gradle.kts` (blocos `detekt { ... }`, `tasks.withType<Detekt>()` e `kotlin.compilerOptions.allWarningsAsErrors`)
- `gradle/libs.versions.toml` (`detekt = "1.23.7"`)
