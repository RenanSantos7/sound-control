# AGENTS.md

Guia para agentes de IA que trabalham neste repositório.

## 1. Fontes de verdade

- `docs/PRD.md` define o produto, os requisitos (RF/RN/RNF) e os critérios de aceite.
- `.agents/PLAN.md` define as fases, os arquivos previstos e os limites de execução.
- `.agents/TASKS.md` contem as tarefas derivadas do plano; sou responsável por defini-las e mantê-las atualizadas antes de executar mudanças.
- Em caso de conflito entre este guia e o PRD/plano, prevalecem o PRD e o plano — e este guia deve ser atualizado.

## 2. Visão geral

App Android nativo em **Kotlin** para uso pessoal (instalação direta via APK, sem Play Store), voltado a motoristas que usam um app de navegação em primeiro plano. Uma **sobreposição (overlay)** translúcida cobre a tela, bloqueia toques no app subjacente e converte **gestos** em comandos de mídia (play/pause, próxima, anterior) e volume, com feedback háptico e HUD efêmero. A sobreposição pode ser recolhida para uma **aba flutuante lateral** arrastável e reaberta com um toque.

## 3. Stack

- **Linguagem**: Kotlin.
- **Plataforma**: Android 14+ (API 34). `minSdk` = 34, `targetSdk` e `compileSdk` = 36; não manter compatibilidade com API < 34.
- **Build**: Gradle com Kotlin DSL, wrapper e versões centralizadas em `gradle/libs.versions.toml`.
- **UI**: Jetpack Compose para onboarding/controle do serviço; `View`/`WindowManager` para as janelas de overlay.
- **Concorrência**: Kotlin Coroutines + Flow, com dispatchers injetáveis.

## 4. Conceitos-chave

1. **Onboarding**: a tela inicial verifica as três permissões obrigatórias — sobreposição (`SYSTEM_ALERT_WINDOW`), acesso a notificações (`NotificationListenerService`, necessário para enumerar sessões) e postagem de notificações (`POST_NOTIFICATIONS`). O checklist é revalidado em `onResume`; o início do serviço fica bloqueado até todas serem concedidas (RF001/RF002).
2. **Serviço em primeiro plano**: iniciado por ação explícita do usuário, com notificação persistente e ação **Parar**; estados idempotentes e encerramento seguro. O tipo de serviço em primeiro plano exigido pela API 34+ (com atenção especial à API 36) precisa ser validado no protótipo da fase 1 — não assumir que qualquer tipo é permitido.
3. **Overlay expandida**: `View` adicionada via `WindowManager` com `TYPE_APPLICATION_OVERLAY`; fundo `#B3595959` (`hsla(0, 0%, 35%, 70%)`), tocável sem repassar eventos ao app de baixo, `FLAG_KEEP_SCREEN_ON` **somente** enquanto expandida. Alça de recolher com alvo mínimo de 48 × 48 dp; aba flutuante arrastável na borda com alvo mínimo de 48 × 72 dp e reabertura em até 150 ms. Remover as janelas ao parar, revogar permissões ou encerrar o serviço (RNF005).
4. **Gestos**: implemente o detector como máquina de estados isolada da UI, produzindo ações de domínio (`GestureAction`). Regras puras e constantes isoladas para calibração: borda = `systemGestureInsets` + 28 dp (mínimo 28 dp de cada lado), *deadzone* 16 dp, trava de eixo após a deadzone, limiar horizontal 64 dp, exatamente um comando de faixa por gesto e volume relativo ao nível atual de `STREAM_MUSIC` no instante da trava (20 dp por degrau, sem salto inicial). Injete os *insets* e as medidas no detector em vez de consultar o Android dentro dele.
5. **Mídia**: use `MediaSessionManager` + `MediaController`, habilitados pelo acesso a notificações. Selecione a primeira sessão `PLAYING`; se nenhuma estiver tocando, a mais recente; se não houver sessão, emita feedback neutro sem travar a overlay (RN001). `AudioManager.dispatchMediaKeyEvent` não permite essa seleção e não deve ser usado como implementação principal. Ao encerrar o serviço, envie `Pause` à sessão selecionada por RN001 se ela estiver `PLAYING` (RF014), sem bloquear a remoção das janelas e da notificação. Encapsule a escolha atrás de uma interface de domínio (por exemplo, `MediaController` do domínio, implementada por `MediaSessionController`) para trocar a estratégia sem afetar o restante. Ajuste de volume via `AudioManager` sobre `STREAM_MUSIC`.
6. **Feedback**: padrões hápticos distintos por evento (RN004); comando e háptica em até 100 ms (RNF002). O HUD central usa ícones com `contentDescription`, entra com fade + zoom de 300 ms e sai com fade de 150 ms, ambos `ease-in-out`; desaparece em 1.000 ms nos gestos gerais e, no volume, aparece no primeiro degrau, permanece durante o arraste e some 300 ms após `ACTION_UP` (RF017).
7. **Tema e ícones**: tema escuro fixo com Material You (cores dinâmicas em modo escuro) inclusive no onboarding, ícone de launcher `#6750A4` com triângulo de play branco e conteúdo branco na barra de status com o app em primeiro plano; sobre outros apps o contraste é do sistema (RF016). Use Font Awesome Free (SVGs convertidos em `VectorDrawable`): `chevron-down` na alça, `chevron-left` na aba, `play`/`pause`/`forward-step`/`backward-step`/`volume-high` em `classic/solid`, `circle-xmark` em `classic/regular` (outline).
8. **Tile e bloqueio**: tile da central com toggle iniciar/parar, ícone do app (`#6750A4` com triângulo de play branco), rótulos "Ativar Sound Control"/"Desativar Sound Control", state holder do estado ativo e `Toast` quando faltam permissões; sem efeito com a tela bloqueada (RF015). Bloqueio manual com a sobreposição expandida recolhe para a aba, que não aparece na tela de bloqueio e retorna ao desbloquear; `FLAG_KEEP_SCREEN_ON` continua apenas no estado expandido (RF018).
9. **Botão Abrir app** (v1.1): a sobreposição expandida tem um botão no canto superior esquerdo (mínimo 48 × 48 dp) que oculta a sobreposição, mantém serviço e aba e abre o app (RF019).
10. **Toque longo e confirmação** (v1.1): um toque longo na área válida, reconhecido com o limiar de 500 ms da RN003 sem disparar Play/Pause, abre modal de confirmação e, se confirmado, encerra o serviço pausando a mídia (RF023/CA017).
11. **Borda da sobreposição (v1.1)**: a borda da sobreposição expandida segue a cor de destaque do Android e não aparece no estado recolhido (RF024).
12. **Grade de atalhos (v1.1)**: após todas as permissões, o checklist dá lugar a uma grade fixa de 3 × 2 atalhos, mantendo o botão iniciar/parar; cada atalho é escolhido em seletor interno de apps instalados, persistido localmente, removido por toque longo com confirmação e abre o app de destino garantindo a sobreposição expandida, iniciando o serviço quando necessário e sem encerrá-lo (RF020/RF021/RN007).
13. **MacroDroid** (v1.1): o MacroDroid ou automatização similar inicia e encerra o serviço por uma activity exportada sem interface e sem token, com ações explícitas, gate de permissões na inicialização e idempotência em ambas as operações (RF022/RN006/RNF007).
14. **Chamadas (prospectivo)** (v1.2): com chamada recebida ou ativa, os gestos da sobreposição mudam temporariamente para controle de chamada, com um único toque para atender/encerrar, feedback háptico e visual próprio, viva voz automático ao atender e restauração dos gestos de mídia e do áudio ao finalizar; compatibilidade desejada com Telefone e WhatsApp (RF025/RF025.1/RF025.2/RF026/RF027). Só implementar após o gate técnico **T42**; usar apenas estado/ações de chamada, sem captura nem armazenamento de áudio (RN008/RNF008). Não declarar compatibilidade não validada.

## 5. Estrutura prevista

```
app/src/main/java/<namespace>/
├── MainActivity.kt          # onboarding, checklist de permissões e controle do serviço
├── service/                 # ControlForegroundService.kt, NotificationFactory.kt
├── overlay/                 # OverlayWindowController.kt, ExpandedOverlayView.kt, FloatingTabView.kt
├── gesture/                 # GestureInterpreter.kt — regras puras de interpretação e trava de eixo
├── media/                   # MediaSessionController.kt, MediaNotificationListener.kt, VolumeController.kt
├── feedback/                # HapticController.kt, GestureHud.kt
├── quicksettings/           # ControlTileService.kt — tile da central de controles (RF015)
├── shortcut/                # ShortcutRepository.kt, AppPicker.kt — grade 3 × 2 de atalhos (v1.1)
├── macro/                   # MacroDroidActivity.kt — activity exportada sem interface com ações iniciar/encerrar (v1.1)
└── call/                    # CallStateSource.kt, CallOverlayController.kt — v1.2, prospectivo
app/src/main/res/drawable/   # ícone de launcher e VectorDrawables do Font Awesome
app/src/test/                # testes unitários
app/src/androidTest/         # testes instrumentados
```

A configuração fica em `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/` e `app/src/main/AndroidManifest.xml`. Não criar pacote de configurações/personalização de gestos nem DataStore para remapeamento ou sensibilidade: isso está fora de escopo (PRD, §10). Ajuste os nomes à estrutura real do projeto; não mova pastas sem necessidade.

## 6. Comandos

Executar na raiz do repositório, no Windows:

```
gradlew.bat assembleDebug             # compila o APK de debug
gradlew.bat testDebugUnitTest         # testes unitários
gradlew.bat connectedDebugAndroidTest # testes instrumentados (exige dispositivo/emulador)
gradlew.bat lint                      # análise estática do Android
```

Se o projeto usar ktlint ou detekt, rode-os antes de finalizar uma tarefa.

## 7. Convenções de código

- Siga as [convenções oficiais do Kotlin](https://kotlinlang.org/docs/coding-conventions.html).
- Prefira `val` a `var` e tipos imutáveis (`data class`).
- Use `sealed interface`/`sealed class` para modelar ações e estados (`GestureAction`, `OverlayState`).
- Mantenha a lógica de domínio (gestos → ação) isolada do Android, recebendo *insets*, medidas e dispatchers como parâmetros, para testá-la com testes unitários.
- Mantenha `deadzone`, passo de volume, limiar horizontal e margem de borda como constantes isoladas para calibração em campo.
- Evite trabalho pesado na thread principal; use coroutines com dispatchers injetáveis.
- Libere recursos do overlay (`removeView`) em `onDestroy` do serviço e restaure o timeout de tela para evitar vazamentos e tela presa.
- Textos visíveis ao usuário ficam em `strings.xml`.

## 8. Permissões e privacidade

- Declare no `AndroidManifest.xml` apenas o necessário: `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE` (com o tipo adequado à API 34+) e `POST_NOTIFICATIONS`; `BIND_NOTIFICATION_LISTENER_SERVICE` e `BIND_QUICK_SETTINGS_TILE` são aplicadas como `android:permission` dos respectivos serviços, nunca como `uses-permission` (são protegidas, só para apps do sistema).
- Sempre explique ao usuário **por que** cada permissão é pedida, antes de abrir a tela de configurações do sistema, e trate negação e revogação sem pressupor que o estado concedido permanece válido.
- Não colete, armazene nem envie dados de mídia ou de toque para fora do dispositivo.

## 9. Testes

- **Unitários**: deadzone, trava de eixo e rejeição de bordas; limiar de 64 dp e unicidade do comando de faixa; degraus e limites de volume; seleção de sessão conforme RN001.
- **Instrumentados**: concessão/revogação de permissões, ciclo de vida do serviço, expandir/recolher, tile (toggle, rótulo e permissões) e encerramento com remoção das janelas.
- Corrija ou adicione testes junto com toda mudança de comportamento.
- Validação em API 34 (mínimo) e API 36 (alvo): `gradlew.bat testDebugUnitTest`, `gradlew.bat connectedDebugAndroidTest` e `gradlew.bat assembleDebug`. Ensaios de interação devem ocorrer estacionados; metas de uso veicular não devem ser declaradas validadas sem protocolo controlado.

## 10. Fluxo de trabalho

1. Leia o PRD, o plano e o código relacionado antes de alterar.
2. Faça mudanças pequenas e focadas; valide a viabilidade técnica da fase 1 antes de depender de FGS e acesso a sessões.
3. Compile e rode os testes antes de concluir a tarefa.
4. Faça o commit conforme a seção 10.1.

### 10.1 Versionamento com git

- **Commits atômicos**: faça commits focados e logicamente isolados.
- **Conventional Commits com Gitmoji**: siga o formato `flag: :gitmoji: message`, com mensagens em inglês. Exemplos:
    - `feat: :sparkles: implement axis lock in gesture interpreter`
    - `fix: :adhesive_bandage: restore screen timeout on service stop`
    - `refactor: :recycle: isolate media session selection`
    - `docs: :memo: align AGENTS.md with PRD and plan`
- **Faça o commit do código** depois de cada fase do plano de implementação que for concluída.
