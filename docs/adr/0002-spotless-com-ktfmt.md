# ADR 0002 — Spotless com `ktfmt` (Estilo `kotlinlang`)

- **Status:** Aceito
- **Data:** 2026-12-16
- **Pilar:** Formatador de Código & Organização de Imports

## Contexto

Discussões sobre indentação, quebras de linha, espaços em branco no final de linha e ordenação/limpeza de imports desperdiçam tempo em *code reviews* e geram *diffs* ruidosos no histórico Git. Precisamos de um formatador determinístico (*opinionated*) integrado diretamente ao ciclo de build e capaz de verificar (`check`) e corrigir (`apply`) tanto código-fonte Kotlin quanto os scripts Gradle em Kotlin DSL.

## Decisão

Adotar o plugin **Spotless `7.0.2`** (`com.diffplug.spotless`) utilizando **`ktfmt 0.54`** no perfil **`kotlinlangStyle()`** (4 espaços, alinhado ao guia oficial de estilo da JetBrains/Kotlin), com finais de linha padronizados em `LF` (`LineEnding.UNIX`), remoção de espaços à direita (`trimTrailingWhitespace()`) e quebra de linha final obrigatória (`endWithNewline()`), cobrindo `src/**/*.kt` e `*.gradle.kts`.

A task `spotlessCheck` é acoplada diretamente à task `check` do Gradle (`tasks.named("check") { dependsOn("spotlessCheck", "detekt") }`).

## Alternativas Avaliadas

| Alternativa | Prós | Motivo da Rejeição |
| :--- | :--- | :--- |
| **ktlint (via plugin dedicado ou Spotless)** | Muito popular na comunidade Kotlin e altamente configurável via `.editorconfig`. | Mistura papel de formatador com regras de lint (sobrepondo-se ao Detekt) e oferece mais dialetos configuráveis; o `ktfmt` (inspirado no `gofmt` / `google-java-format`) entrega formatação 100% determinística a partir da AST, eliminando ambiguidades. |
| **Formatação apenas pela IDE (IntelliJ / `.editorconfig`)** | Sem dependência de plugin de build. | Não é auditável no CI nem em hooks de commit; desenvolvedores usando editores diferentes produzem formatações divergentes. |
| **Detekt Formatting (`detekt-formatting`)** | Uma única ferramenta para lint e formatação. | Baseado no `ktlint` como wrapper, mistura preocupações de estilo mecânico com análise semântica/complexidade e não formata `*.gradle.kts` com a mesma simplicidade do Spotless. |

## Consequências

### Positivas
- **Separação limpa de responsabilidades:** Spotless + `ktfmt` cuida exclusivamente de formatação mecânica e organização/remoção de imports; Detekt foca em *code smells*, complexidade e potenciais bugs.
- **Determinismo total:** `./gradlew spotlessApply` produz exatamente o mesmo layout em Windows, Linux ou macOS (forçando `LF`), eliminando ruído de CRLF/LF nos commits.
- **Cobertura completa de Kotlin:** Inclui tanto o código de aplicação/testes (`src/**/*.kt`) quanto os scripts de build (`*.gradle.kts`).

### Trade-offs
- **Pouca flexibilidade estética:** Por ser estritamente *opinionated*, o `ktfmt` não permite exceções pontuais de alinhamento manual sem diretivas ou ajustes de estrutura.
- **Dependência de versão sincronizada:** Atualizações do `ktfmt` podem alterar pontualmente o layout de linhas longas, exigindo fixação explícita de versão em `gradle/libs.versions.toml`.

## Evidências no Repositório
- `build.gradle.kts` (bloco `spotless { ... }` e `tasks.named("check")`)
- `gradle/libs.versions.toml` (`spotless = "7.0.2"`, `ktfmt = "0.54"`)
- `.editorconfig`
