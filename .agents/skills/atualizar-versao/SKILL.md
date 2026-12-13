---
name: atualizar-versao-kotlin
description: Atualiza a versão (release) de um app Kotlin — Android, Compose Desktop, Kotlin Multiplatform ou JVM/Gradle — editando todos os arquivos que guardam a versão (build.gradle(.kts), gradle.properties, libs.versions.toml, AndroidManifest.xml, Info.plist, changelogs, README, AGENTS.md etc.), fazendo o commit e criando a tag git. Use sempre que o usuário pedir para "subir", "incrementar" ou "bumpar" a versão, "preparar/lançar release", "lançar a versão X.Y.Z", "atualizar versionName/versionCode" ou "criar tag de versão" em um projeto Kotlin, mesmo que ele não cite os arquivos.
---

# Atualizar a versão de um app Kotlin

Essa skill deve ser usada sempre que o usuário pedir para atualizar a versão do aplicativo em desenvolvimento.

## Fluxo

```mermaid
flowchart TD
  A([Usuário pede para atualizar a versão]) --> B[Conferir o repositório]
  B --> C[Definir a nova versão]
  C --> D[Editar os arquivos de versão]
  D --> E["Atualizar o changelog (se existir)"]
  E --> E2["Atualizar o ROADMAP (se existir)"]
  E2 --> F{Build passou?}
  F -- Não --> G([Mostrar o erro ao usuário e parar])
  F -- Sim --> H["Commitar (ver AGENTS.md)"]
  H --> I[Criar a tag]
  I --> J([Instruir o usuário a fazer o push])
```

## Regras gerais

- **Não adivinhe.** Se faltar informação (nova versão, esquema do `versionCode`, prefixo da tag, tipo de projeto), pergunte ou diga que não foi possível determinar.
- **Fonte única primeiro.** Se a versão vem de uma só fonte (`gradle.properties`, `libs.versions.toml`, `buildSrc`), edite apenas essa fonte e não os arquivos que a leem.
- **Nunca edite** arquivos gerados: `build/`, `.gradle/`, `BuildConfig.java`, `*.apk`, `*.aab`.
- **Nunca use** `git tag -f`, `git push --force` nem apague tags existentes.
- **Não faça `git push`**, apenas instrua o usuário a fazê-lo.

## Passo 1 — Pré-checagens

```bash
git status --short          # deve estar limpo; se não, avise o usuário
git branch --show-current   # confirme a branch de release (ex.: main)
git tag --sort=-v:refname | head -5   # última tag e o padrão de nome (v1.2.0 ou 1.2.0)
```

Identifique o tipo de projeto (pode haver mais de um):

| Sinal | Tipo |
|---|---|
| `com.android.application` em `build.gradle(.kts)` | Android |
| `org.jetbrains.compose` + `nativeDistributions` | Compose Desktop |
| `kotlin("multiplatform")` ou pasta `iosApp/` | KMP |
| `kotlin("jvm")` / `application` | JVM/Gradle |

## Passo 2 — Definir a nova versão

1. Descubra a versão atual (Passo 3).
2. Se o usuário não informou a nova versão, proponha a partir dos commits desde a última tag (SemVer):

```bash
git log <ultima_tag>..HEAD --oneline
```

- `feat` → incrementa **MINOR**; `fix` → incrementa **PATCH**; `!` ou `BREAKING CHANGE` → incrementa **MAJOR**.
- Apresente a proposta e **peça confirmação**.

3. **`versionCode` (Android):** inteiro que só pode crescer. Descubra o esquema em uso olhando o valor atual e o histórico (`git log -p -S versionCode -- app/`):
   - sequencial (`+1`), ou
   - derivado (ex.: `major*10000 + minor*100 + patch`).
   
   Se não for possível identificar o esquema, pergunte.

## Passo 3 — Localizar onde a versão está

Antes de editar, mapeie **todas** as ocorrências. Primeiro, as chaves conhecidas:

```bash
grep -rnE "versionName|versionCode|packageVersion|VERSION_NAME|VERSION_CODE|MARKETING_VERSION|CURRENT_PROJECT_VERSION|CFBundleShortVersionString|CFBundleVersion" \
  --include=*.kts --include=*.gradle --include=*.properties --include=*.toml \
  --include=*.xml --include=*.plist --include=*.pbxproj --include=*.xcconfig \
  --exclude-dir={.git,build,.gradle,.idea} .
```

Depois, o valor antigo literal, para pegar o que as chaves não cobrem:

```bash
grep -rnF "<versao_antiga>" --exclude-dir={.git,build,.gradle,.idea} .
```

Revise cada resultado: ignore dependências de terceiros que por coincidência tenham o mesmo número.

## Passo 4 — Checklist de arquivos

Marque o que existe no projeto e atualize. Cite no resumo final quais foram alterados.

### Android

| Arquivo | O que atualizar |
|---|---|
| `app/build.gradle.kts` ou `app/build.gradle` | `defaultConfig { versionCode, versionName }` |
| `gradle.properties` | `VERSION_NAME`, `VERSION_CODE` (se o Gradle os lê daqui) |
| `gradle/libs.versions.toml` | entradas `appVersion`/`versionCode` (se existirem) |
| `buildSrc/` ou `build-logic/` | constantes de versão (ex.: `Versions.kt`, `AppConfig.kt`) |
| `app/src/main/AndroidManifest.xml` | `android:versionCode`/`android:versionName`. Atributos legados: o valor do Gradle prevalece. Se existirem, alinhe ou avise o usuário |
| Outros módulos de app (`wear/`, `tv/`, `automotive/`) | seus próprios `versionCode`/`versionName` |
| `productFlavors` | `versionNameSuffix` e `versionCode` por flavor, se definidos |
| `app/src/main/res/values/strings.xml` | strings com a versão escrita à mão (ex.: tela "Sobre"). Se a tela usa `BuildConfig.VERSION_NAME`, não edite |

### Compose Desktop

| Arquivo | O que atualizar |
|---|---|
| `build.gradle.kts` | `nativeDistributions { packageVersion = "X.Y.Z" }` (formato `MAJOR.MINOR.PATCH`; no macOS, `MAJOR` deve ser > 0) |

### Kotlin Multiplatform (iOS)

| Arquivo | O que atualizar |
|---|---|
| `iosApp/**/Info.plist` | `CFBundleShortVersionString`, `CFBundleVersion` |
| `iosApp/*.xcodeproj/project.pbxproj` | `MARKETING_VERSION`, `CURRENT_PROJECT_VERSION` |
| `iosApp/Configuration/*.xcconfig` | os mesmos campos, se o projeto os define aqui |
| `shared/build.gradle.kts` | `version`, se o módulo publica artefato |

### JVM / biblioteca

| Arquivo | O que atualizar |
|---|---|
| `build.gradle.kts` | `version = "X.Y.Z"` |
| `pom.xml` | `<version>` do projeto (não das dependências) |

### Documentação e distribuição

| Arquivo | O que atualizar |
|---|---|
| `CHANGELOG.md` | nova seção `## [X.Y.Z] - AAAA-MM-DD` (Passo 5) |
| `ROADMAP.md` | status da versão lançada e itens concluídos (Passo 5b) |
| `README.md` | badges, links de download, exemplos com número de versão, se houver |
| `AGENTS.md` / `CLAUDE.md` | se citarem a versão do app |
| `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt` | notas da versão (F-Droid / Play Store); o nome do arquivo é o `versionCode` |
| `metadata/*.yml` (F-Droid) | `CurrentVersion`, `CurrentVersionCode`, se mantidos no repositório |
| Testes | asserções com a versão escrita à mão |

## Passo 5 — Changelog

Se existir `CHANGELOG.md`, gere as entradas a partir de `git log <ultima_tag>..HEAD --oneline`, agrupando por tipo (`feat`, `fix`, `refactor`...). Mostre o texto ao usuário antes de gravar. Se não existir changelog, não crie um sem perguntar.

## Passo 5b — ROADMAP

Se existir `ROADMAP.md`, atualize a seção da versão lançada:

- Troque o status para refletir a tag criada (ex.: `🚧 em validação final. Implementado na tag \`vX.Y.Z\``), mantendo pendente qualquer validação manual ainda não concluída.
- Marque como concluídos (`[x]`) os itens entregues na versão, a partir do changelog e dos commits desde a última tag.
- Não marque como concluído item cuja validação ainda não foi feita; se houver dúvida, pergunte.
- Não altere seções de outras versões além do que for necessário para manter a consistência.

Mostre o diff do ROADMAP ao usuário antes de gravar, como no changelog.

## Passo 6 — Validar

```bash
./gradlew clean assembleDebug      # Android
./gradlew build                    # JVM / Compose Desktop / KMP
```

Se o build falhar, **não commite nem crie a tag**; mostre o erro ao usuário.

Confirme que a versão saiu correta, quando aplicável:

```bash
./gradlew :app:properties | grep -E "^version"
```

Releia o diff (`git diff`) e confira se só os arquivos esperados mudaram.

## Passo 7 — Commits

Se o projeto tiver `AGENTS.md` com uma seção de versionamento ou convenção de commits diferente, ela prevalece sobre esta seção.

Caso não haja a referida seção: faça commits atômicos, no formato `tipo: :gitmoji: mensagem` (Conventional Commits com Gitmoji), um commit por tarefa concluída.

```bash
git add <arquivos de versão>
git commit -m "chore: :bookmark: bump version to X.Y.Z"

git add CHANGELOG.md ROADMAP.md fastlane/ README.md
git commit -m "docs: :memo: update changelog and roadmap for X.Y.Z"
```

## Passo 8 — Tag

1. Use o **mesmo padrão** das tags existentes (`v1.2.0` ou `1.2.0`). Se não houver tags anteriores, não é possível inferir o padrão; pergunte (sugestão: `vX.Y.Z`).
2. Confirme que a tag ainda não existe:

```bash
git rev-parse -q --verify "refs/tags/vX.Y.Z" && echo "JÁ EXISTE"
```

3. Crie a tag **anotada** no commit do bump:

```bash
git tag -a vX.Y.Z -m "Release X.Y.Z"
git show vX.Y.Z --stat   # confirmação
```

## Passo 9 — Publicar (feito pelo usuário)

Você jamais deve empurrar commits. Instrua o usuário a fazê-lo:

```bash
git push origin <branch>
git push origin vX.Y.Z
```

## Resumo final

Ao terminar, informe ao usuário:

- versão anterior → nova (`versionName` e `versionCode`);
- lista dos arquivos alterados;
- hashes dos commits criados e o nome da tag;
- qualquer item não verificado ou que não foi possível determinar;
- os comandos exatos de push que o usuário deve executar.
