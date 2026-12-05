# Tarefas — Sound Control Android

Lista derivada de `.agents/PLAN.md` e `docs/PRD.md`. Antes de executar mudanças, marque a tarefa correspondente, mantenha os critérios verificáveis atualizados e faça commits atômicos conforme `AGENTS.md`. O PRD está em rascunho com aprovação pendente: confirme decisões de produto antes de fixar comportamentos. Convenção de status: `- [ ]` pendente, `- [x]` concluída; registre no commit o ID da tarefa.

## Fase 1 — Fundação e viabilidade técnica

- [x] **T01 — Definir namespace/applicationId e borda inicial da aba**. Decidido: namespace e applicationId `com.renan.soundcontrol`; borda inicial da aba: direita, valor provisório a confirmar no teste em suporte veicular e mantido como constante isolada para calibração. Critério: valores documentados e sem ambiguidade para o scaffold.
- [x] **T02 — Criar scaffold do projeto**. `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/`, `app/build.gradle.kts` e `app/src/main/AndroidManifest.xml`, com Kotlin, Compose, `minSdk` 34 e `targetSdk`/`compileSdk` 36. AGP 9.2.1 usa compilação Kotlin embutida, sem o plugin `kotlin-android`; versões do catálogo fixadas nas mais recentes compatíveis com compileSdk 36. Critério: `gradlew.bat assembleDebug` conclui com sucesso na raiz. Depende de T01.
- [x] **T03 — Protótipo técnico de viabilidade**. Conceder `SYSTEM_ALERT_WINDOW`, validar o tipo de serviço em primeiro plano aceito pela API 34+ (com atenção à API 36), exibir overlay `TYPE_APPLICATION_OVERLAY` que cubra toda a área tocável sem encaminhar eventos ao app de baixo e acessar sessões de mídia via `NotificationListenerService`/`MediaSessionManager`. Critério: validado em emulador Android 14 (API 34), em API 36 ou superior (alvo) e ao menos um dispositivo físico, com logs/trace que comprovem o bloqueio de toque e o acesso às sessões. Depende de T02. Resultado: em API 34 (AVD `Medium_Phone`) e no aparelho físico moto g86 5G (API 37, acima do alvo 36), FGS ativo com `types=0x40000000` (`specialUse`), janela `TYPE_APPLICATION_OVERLAY` com appop `SYSTEM_ALERT_WINDOW`, eventos DOWN/MOVE/UP consumidos pela overlay sem repasse e `active sessions: 1` com `package=com.google.android.apps.youtube.music state=PLAYING`. Parada pela notificação gerou `overlay removed`/`onDestroy`. `assembleDebug` e `lint` OK. Corrigido o registro de sessões para passar o `ComponentName` do listener.
- [x] **T04 — Gate da fase 1**. Documentar restrições encontradas e ajustar o PRD se alguma premissa mudar. Critério: estratégia de FGS confirmada e bloqueio de toque demonstrado; não avançar para T05 sem isso. Resultado: tipo `specialUse` e bloqueio de toque confirmados em API 34 e no aparelho físico API 37; premissa de API mínima revisada no PRD (v1.1) e no plano. Gate fechado; Fase 2 liberada.

## Fase 2 — Onboarding e permissões

- [ ] **T05 — Tela inicial em Compose com checklist**. Explicar e oferecer atalho para cada uma das três permissões: sobreposição, acesso a notificações e postagem de notificações. Critério: botões levam às configurações corretas do sistema. Depende de T04.
- [ ] **T06 — Revalidação e bloqueio de início**. Reverificar o checklist em `onResume`, bloquear o início do serviço enquanto qualquer permissão faltar e indicar visualmente qual falta. Critério: CA001, com liberação em menos de 1 segundo após o retorno do usuário. Depende de T05.
- [ ] **T07 — Manifest e componentes**. Declarar apenas `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE` com o tipo validado na API 34+, `BIND_NOTIFICATION_LISTENER_SERVICE` e `POST_NOTIFICATIONS`, além de Activity, serviço e listener. Critério: instalação e concessão das três permissões em API 34 e 36. Depende de T04 e T06.
- [ ] **T08 — Tratamento de negação e revogação**. Lidar com o retorno das telas de sistema e com mudanças de permissão sem pressupor que o estado concedido permanece válido. Critério: checklist e ações do usuário reagem sem reiniciar o app. Depende de T06 e T07.

## Fase 3 — Serviço e superfícies de overlay

- [ ] **T09 — Serviço em primeiro plano**. Implementar `ControlForegroundService` iniciado por ação explícita, notificação persistente com ação **Parar**, estados idempotentes e encerramento seguro. Critério: RF003 e RF013; iniciar e parar repetidamente sem duplicar janelas ou notificação. Depende de T07.
- [ ] **T10 — Overlay expandida**. Implementar `OverlayWindowController` e `ExpandedOverlayView` com fundo `#B3595959`, cobertura da tela, bloqueio de repasse de toques e alça de recolher com alvo mínimo de 48 × 48 dp. Critério: CA002, incluindo legibilidade do mapa atrás. Depende de T09.
- [ ] **T11 — Aba flutuante lateral**. Implementar `FloatingTabView` com alvo mínimo de 48 × 72 dp, reposicionamento vertical contínuo na borda escolhida em T01 e reabertura da overlay em até 150 ms. Critério: CA003. Depende de T10.
- [ ] **T12 — Controle do timeout de tela**. Aplicar `FLAG_KEEP_SCREEN_ON` somente no estado expandido e restaurar o comportamento padrão ao recolher ou encerrar. Critério: tela ligada enquanto expandida e timeout normal após recolher/parar. Depende de T10 e T11.
- [ ] **T13 — Encerramento e resiliência**. Remover overlays, aba e notificação ao parar, revogar permissões ou encerrar inesperadamente, tratando falhas de anexar/remover janelas. Critério: CA008 e RNF005, sem exigir reinicialização do aparelho. Depende de T09, T11 e T12.

## Fase 4 — Gestos, mídia e feedback

- [ ] **T14 — Interpretador de gestos puro**. Implementar `GestureInterpreter` como máquina de estados isolada da UI: rejeição de borda com `systemGestureInsets` + 28 dp (mínimo 28 dp), deadzone 16 dp, trava de eixo, limiar horizontal 64 dp, toque simples para Play/Pause e exatamente um comando de faixa por gesto. Critério: constantes isoladas para calibração; insets e medidas injetados, sem consultar o Android dentro do interpretador. Depende de T04.
- [ ] **T15 — Volume relativo**. Ajustar `STREAM_MUSIC` a partir do nível atual no instante da trava do eixo, com passo inicial de 20 dp por degrau, sem salto inicial e sem repetir háptica parado no limite. Critério: RF009, RN005 e CA005; degraus e limites cobertos por testes unitários. Depende de T14.
- [ ] **T16 — Seleção e comandos de sessão**. Implementar `MediaSessionController` e `MediaNotificationListener` com `MediaSessionManager`: primeira sessão `PLAYING`, senão a mais recente, senão feedback neutro sem travar a overlay; comandos Play/Pause/Próxima/Anterior. Critério: RN001 e CA004 com pelo menos dois players; `dispatchMediaKeyEvent` não usado como estratégia principal. Depende de T07 e T14.
- [ ] **T17 — Feedback háptico e HUD**. Implementar `HapticController` com os padrões da RN004 e `GestureHud` central que desaparece 1.000 ms após a última atualização do gesto. Critério: RF011/RF012 e latência combinada comando+háptica ≤ 100 ms (RNF002). Depende de T14, T15 e T16.
- [ ] **T18 — Integração por interfaces**. Conectar UI, interpretador e controladores por interfaces pequenas, sem depender de janelas ou hardware nos testes. Critério: fluxo completo de gesto funcional com as views reais e testes de cálculo/transição executáveis sem dispositivo. Depende de T10, T14, T15, T16 e T17.

- [ ] **T24 — Pausa da mídia ao encerrar o serviço**. Enviar `Pause` à sessão selecionada conforme RN001 quando o serviço for encerrado pelo app, pela notificação ou por revogação detectada, sem bloquear a remoção de janelas e da notificação (RF014/CA009). Critério: com player em `PLAYING`, a faixa pausa em até 100 ms ao parar; sem sessão ativa, o encerramento ocorre normalmente; `dispatchMediaKeyEvent` não é usado como estratégia. Depende de T13 e T16.

## Fase 5 — Verificação e entrega

- [ ] **T19 — Testes unitários das regras**. Cobrir deadzone/eixo/bordas, limiar de 64 dp e unicidade do comando, degraus e limites de volume e seleção de sessão. Critério: `gradlew.bat testDebugUnitTest` verde em API 34 e 36. Depende de T18.
- [ ] **T20 — Testes instrumentados**. Cobrir concessão/revogação de permissões, ciclo de vida do serviço, expandir/recolher e encerramento com remoção das janelas. Critério: `gradlew.bat connectedDebugAndroidTest` verde com dispositivo/emulador. Depende de T18.
- [ ] **T21 — Execução dos comandos de verificação**. Rodar `gradlew.bat testDebugUnitTest`, `gradlew.bat connectedDebugAndroidTest`, `gradlew.bat assembleDebug` e `gradlew.bat lint` na raiz. Critério: todos sem falhas; ktlint/detekt se configurados. Depende de T19 e T20.
- [ ] **T22 — Validação manual estacionária**. Com pelo menos dois players e um app de navegação: bloqueio de toque, latência percebida, notificações, padrões hápticos, limites de volume, revogação de permissões, reconexão da aba e estabilidade de 120 minutos com inspeção de memória. Critério: CA001–CA009 verificados, incluindo a pausa da mídia ao encerrar; não declarar reconhecimento em condução validado sem protocolo controlado. Depende de T21.
- [ ] **T23 — Entrega do APK de debug**. Gerar o APK e documentar instalação e limitações conhecidas. Critério: artefato instalável diretamente e sem publicação na Play Store. Depende de T21 e T22.

## Fora de escopo

Não criar tarefas para Quick Settings Tile, auto-início por Bluetooth, tela de configurações/personalização ou DataStore de remapeamento/sensibilidade, compatibilidade com API < 34 nem publicação na Play Store.

## Dependências entre fases

T01 → T02 → T03 → T04 → T05 → T06 → T07 → T08 → T09 → T10 → T11/T12 → T13 → {T14, T15, T16, T17} → T18 → {T19, T20} → T21 → T22 → T23. T16 depende também de T07; T18 depende de todas as implementações de gesto, mídia e feedback; T24 depende de T13 e T16 e deve ser concluída antes de T22.
