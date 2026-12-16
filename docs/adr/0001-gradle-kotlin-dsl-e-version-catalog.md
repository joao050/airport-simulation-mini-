# ADR 0001 — Gradle (Kotlin DSL), Version Catalog e Gradle Wrapper

- **Status:** Aceito
- **Data:** 2026-12-16
- **Pilar:** Gerenciador de Dependências & Build

## Contexto

O repositório `airport-simulation-mini` precisa de um sistema de build em Kotlin (JVM) que seja 100% reprodutível em qualquer máquina de desenvolvimento ou pipeline de CI, sem exigir instalação prévia de ferramentas globais além de um JDK compatível (ou permitindo o provisionamento declarativo via *toolchain*). Além disso, o controle de versões de plugins e bibliotecas precisa ser centralizado, legível e tipado.

## Decisão

Adotar **Gradle 8.12.1** com **Kotlin DSL** (`build.gradle.kts` e `settings.gradle.kts`), **Version Catalog** centralizado em `gradle/libs.versions.toml`, **Gradle Wrapper** versionado (`gradlew` / `gradlew.bat`) e **`jvmToolchain(21)`** explícito para compilação em Kotlin `2.0.21` mirando `JvmTarget.JVM_21`.

## Alternativas Avaliadas

| Alternativa | Prós | Motivo da Rejeição |
| :--- | :--- | :--- |
| **Apache Maven (`pom.xml`)** | Maduro, convenção rígida, ampla adoção corporativa em Java. | XML verboso, suporte menos idiomático ao ecossistema Kotlin moderno (plugins de qualidade como Spotless e Detekt têm integração mais enxuta e composicional no Gradle) e menor expressividade para tasks customizadas como `installGitHooks`. |
| **Gradle com Groovy DSL (`build.gradle`)** | Sintaxe mais curta em scripts legados. | Tipagem dinâmica dificulta autocomplete, refatoração segura e detecção precoce de erros de configuração — especialmente quando o próprio projeto já é escrito em Kotlin. |
| **Amper (JetBrains)** | Configuração declarativa enxuta focada em Kotlin. | Ainda em evolução experimental para uso corporativo generalizado e ecossistema de plugins de terceiros (Spotless/Detekt) menos maduro. |

## Consequências

### Positivas
- **Reprodutibilidade imediata:** `./gradlew check` baixa automaticamente o Gradle `8.12.1` exato definido em `gradle/wrapper/gradle-wrapper.properties`.
- **Fonte única de verdade para versões:** `gradle/libs.versions.toml` centraliza versões de Kotlin (`2.0.21`), Spotless (`7.0.2`), `ktfmt` (`0.54`), Detekt (`1.23.7`) e JUnit (`5.11.4`) com acesso *type-safe* via `libs.*`.
- **Unificação de linguagem:** Build scripts e código de produção/teste compartilham a mesma linguagem (Kotlin), reduzindo troca de contexto.
- **Alinhamento de JVM:** `jvmToolchain(21)` evita desvios sutis entre o JDK local e o runner do CI.

### Trade-offs
- **Custo inicial de cold start:** A primeira execução do Gradle Wrapper baixa a distribuição do Gradle e inicializa o daemon, sendo mais lenta que uma compilação direta com `kotlinc`.
- **Compilação de scripts Kotlin DSL:** Pequeno overhead na configuração inicial do build comparado ao Groovy DSL, mitigado pelo cache de build e pelo Gradle Daemon.

## Evidências no Repositório
- `build.gradle.kts`
- `settings.gradle.kts`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.properties`
