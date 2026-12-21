## Plano: Sound Control Android

Construir do zero um aplicativo Android nativo em Kotlin para API 34+ (com `targetSdk` 36), começando por um protótipo técnico que valide overlay, permissões e serviço em primeiro plano no Android 14 e no Android 16. Depois implementar onboarding, ciclo de vida da sobreposição, gestos, mídia, identidade visual e Tile da central de controles, e fechar com testes automatizados e validação física estacionária. O repositório ainda não tem scaffold ou código Android.

## Etapas

### Fase 1 — Fundação e viabilidade técnica

1. Definir `applicationId`/namespace e criar projeto Android de módulo único com Kotlin, Gradle Wrapper e SDK 36; configurar `minSdk` para API 34 e `targetSdk`/`compileSdk` para API 36 conforme o escopo.
2. Criar uma tela/protótipo mínimo e validar em emulador Android 14 (API 34), em emulador Android 16 (API 36) e ao menos um dispositivo físico: concessão de `SYSTEM_ALERT_WINDOW`, tipo de serviço em primeiro plano compatível com API 34+ e regras atuais, overlay em `TYPE_APPLICATION_OVERLAY`, captura de toda a área tocável sem encaminhar eventos ao app de fundo, e acesso a sessões de mídia por `NotificationListenerService`/`MediaSessionManager`.
3. Gate: não avançar para os fluxos completos até confirmar a estratégia permitida para o serviço e demonstrar que o app de fundo não recebe toques enquanto a tela cheia estiver ativa. Registrar restrições ou ajustes necessários ao PRD.

### Fase 2 — Onboarding e permissões

4. Implementar tela inicial com checklist revalidado em `onResume`, explicação e atalho para cada configuração: sobreposição, acesso a notificações e notificações do app. Bloquear início até as três estarem concedidas, seguindo o requisito do PRD.
5. Declarar permissões, componentes e serviço no manifest; tratar retorno das telas de sistema, negação e revogação sem pressupor que o estado concedido permaneça válido.

### Fase 3 — Serviço e superfícies de overlay

6. Implementar serviço em primeiro plano iniciado pela ação explícita do usuário, notificação persistente com ação Parar, estados idempotentes e encerramento seguro.
7. Criar controlador de janelas para estados expandido e recolhido: tela expandida translúcida e tocável, alça de recolher com alvo mínimo 48×48 dp, aba lateral arrastável com alvo mínimo 48×72 dp, reabertura e remoção imediata ao parar ou detectar revogação/encerramento.
8. Aplicar `FLAG_KEEP_SCREEN_ON` somente no estado expandido e garantir restauração automática ao recolher ou encerrar. Testar ciclo de vida, configuração e falhas ao anexar/remover janelas.

### Fase 4 — Gestos, mídia e feedback

9. Implementar detector como máquina de estados isolada da UI: margem de borda baseada em `systemGestureInsets` + 28 dp (mínimo 28 dp), deadzone 16 dp, trava de eixo após a deadzone, limiar horizontal 64 dp e exatamente um comando de faixa por gesto.
10. Implementar ajuste vertical relativo ao volume atual de `STREAM_MUSIC`, passo inicial de 20 dp por degrau, sem salto inicial; tratar limites sem repetir háptica enquanto parado no limite.
11. Implementar seleção de sessão: primeiro estado `PLAYING`, senão sessão mais recente; comandos Play/Pause/Next/Previous, incluindo `Pause` automático da sessão ao encerrar o serviço (RF014); indisponibilidade neutra sem travar overlay. Adicionar padrões hápticos e HUD com ícones, animações e persistência definidos em RF017.
12. Integrar UI, detector e controladores por interfaces pequenas para testar cálculos e transições sem depender de janelas ou hardware.

### Fase 5 — Identidade visual e Quick Settings Tile

13. Aplicar tema escuro fixo com Material You (cores dinâmicas em modo escuro) no onboarding e nas telas do app, ícone de launcher `#6750A4` com triângulo branco e ajuste do conteúdo da barra de status quando o app estiver em primeiro plano (RF016/CA011).
14. Integrar Font Awesome Free como SVGs convertidos em `VectorDrawable`: `chevron-down` na alça, `chevron-left` na aba, `play`, `pause`, `forward-step`, `backward-step` e `volume-high` em `classic/solid`, e `circle-xmark` em `classic/regular` (outline), todos com `contentDescription` (RF017).
15. Ajustar o HUD: entrada fade + zoom de 300 ms e saída fade de 150 ms, ambas com `ease-in-out`; 1.000 ms para gestos gerais; no volume, início no primeiro degrau, persistência durante o arraste e 300 ms após `ACTION_UP` (RF017/CA012).
16. Implementar `TileService` com toggle iniciar/parar, state holder do estado ativo, ícone do app (`#6750A4` com triângulo de play branco), rótulos "Ativar Sound Control"/"Desativar Sound Control", `Toast` e abertura do onboarding sem permissões, nenhuma ação com tela bloqueada e recolhimento para a aba no bloqueio manual (RF015/RF018/CA010/CA013).

### Fase 6 — Verificação e entrega

17. Adicionar testes unitários para deadzone/eixo/bordas, limiar de faixa e unicidade do comando, degraus/limites de volume, seleção de sessão e estado do tile; testes de integração/instrumentação para permissões, ciclo de serviço, expandir/recolher, tile e encerramento.
18. Validar em API 34 (mínimo) e API 36 (alvo) com `gradlew.bat testDebugUnitTest`, `gradlew.bat connectedDebugAndroidTest`, `gradlew.bat assembleDebug` e `gradlew.bat lint` (executar da raiz após criar o wrapper). Executar roteiro manual estacionário em dispositivo físico, com ao menos dois players compatíveis, verificando bloqueio de toque, latência percebida, notificações, feedback háptico, HUD animado, limites, revogação, pausa da mídia ao encerrar (CA009), tile (CA010), tema/barra de status (CA011), bloqueio manual (CA013) e estabilidade de 120 minutos.
19. Gerar APK de debug para instalação direta e documentar instalação/limitações conhecidas. Não implementar publicação na Play Store.

### Fase 7 — Documentação

20. Escrever README com visão geral, requisitos, comandos e licença, e adicionar licença AGPL v3.0 (T34/T35).

### Fase 8 — v1.1: botão Abrir app, toque longo, borda, grade de atalhos e MacroDroid

21. Adicionar na sobreposição expandida um botão **Abrir app** no canto superior esquerdo, com alvo mínimo 48 × 48 dp, fora da zona de gestos da RN002. O toque oculta a sobreposição, mantém o serviço ativo com a aba flutuante e abre a `MainActivity` (RF019/CA014, T36).
22. Reconhecer o toque longo na área válida da sobreposição com o limiar de 500 ms da RN003, sem disparar Play/Pause ao soltar, e exibir modal de confirmação com pulso háptico da RN004; a confirmação encerra o serviço pelo caminho de RF014 e o cancelamento não dispara comandos (RF023/CA017, T45).
23. Aplicar na sobreposição expandida uma borda discreta com a cor de destaque dinâmica do Android (Material You), ausente na aba flutuante e sem cobrir alça ou botão Abrir app, preservando o consumo visual mínimo do RNF004 (RF024/RF016/CA019, T46).
24. Substituir, na tela inicial, o checklist por uma grade fixa **3 × 2** de atalhos somente após todas as permissões concedidas, mantendo o botão iniciar/parar visível e o checklist para os casos de permissão pendente (RF020/CA015, T37).
25. Implementar seletor interno de aplicativos instalados e persistência local dos 6 slots, com preenchimento pelo seletor, remoção por **toque longo** com confirmação em modal e abertura do app de destino com expansão da sobreposição, iniciando o serviço quando necessário e sem encerrá-lo; limpar automaticamente o slot quando o app não estiver mais instalado (RF021, RN007, RNF006, CA015, T38/T39).
26. Expor uma `Activity` exportada e sem interface para o MacroDroid ou automatização similar iniciar e encerrar o serviço por ação explícita, sem token (decisão do usuário, PRD v1.7), aplicando o gate de permissões na inicialização e a idempotência em ambas as operações; documentar a configuração da macro e validar em API 34 e 36 (RF022, RN006, RNF007, CA016, T40).
27. Cobrir as novas regras com testes unitários/instrumentados e executar o roteiro manual estacionário da v1.1, incluindo o botão da sobreposição, o toque longo com confirmação, a borda com cor de destaque, a grade e o broadcast com token válido/inválido nas ações de iniciar e encerrar (CA014–CA017, CA019, T41).

### Fase 9 — v1.2: chamadas na sobreposição (prospectiva)

28. Gate técnico: validar `TelecomManager`/`ANSWER_PHONE_CALLS` e eventuais restrições de papel de discador para o Telefone, e verificar se as ações da notificação do WhatsApp permitem atender/encerrar via `NotificationListenerService`. Não avançar sem registrar o resultado (T42).
29. Com chamada ativa, fazer os gestos da sobreposição alternarem temporariamente para controle de chamada, com **um toque** para atender/encerrar, feedback háptico e visual próprio e viva voz automático ao atender; ao finalizar, restaurar os gestos de mídia e o estado anterior de áudio, desde que o gate anterior seja favorável (RF025/RF025.1/RF025.2/RF026/RF027, RN008, T43).
30. Validar chamadas reais do Telefone e do WhatsApp em ambiente controlado, confirmando ausência de captura/armazenamento de áudio e atualizando o PRD com as limitações encontradas (RN008, RNF008, CA018, T44).

### Fase 10 — Correções pós v1.1

31. Corrigir o atraso de cerca de 1 s no preenchimento da grade de atalhos (decisão 0001): carregar na grade somente os pacotes dos slots salvos, carregar a lista completa de apps apenas ao abrir o `AppPickerDialog` e carregar ícones de forma preguiçosa ou com cache em memória (T47).
32. Medir a inicialização a frio antes e depois da correção, no moto g86 5G e no emulador API 34, verificando o CA020 (grade totalmente carregada em até 300 ms a partir do primeiro frame da tela), e registrar o resultado na decisão 0001 (T48).

## Arquivos previstos

- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/` — configuração inicial e versões reproduzíveis.
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml` — SDK, dependências, permissões, serviço e componentes.
- `app/src/main/java/<namespace>/MainActivity.kt` — onboarding e estado de permissões.
- `app/src/main/java/<namespace>/service/ControlForegroundService.kt` e `NotificationFactory.kt` — serviço, notificação e ações.
- `app/src/main/java/<namespace>/overlay/OverlayWindowController.kt`, `ExpandedOverlayView.kt`, `FloatingTabView.kt` — janelas e estados da sobreposição.
- `app/src/main/java/<namespace>/gesture/GestureInterpreter.kt` — regras puras de interpretação e trava de eixo.
- `app/src/main/java/<namespace>/media/MediaSessionController.kt`, `MediaNotificationListener.kt`, `VolumeController.kt` — seleção/comandos de mídia e volume.
- `app/src/main/java/<namespace>/feedback/HapticController.kt`, `GestureHud.kt` — resposta tátil e HUD efêmero.
- `app/src/main/java/<namespace>/quicksettings/ControlTileService.kt` — tile da central de controles.
- `app/src/main/java/<namespace>/shortcut/` — grade 3 × 2, seletor de apps instalados e repositório local de atalhos (v1.1).
- `app/src/main/java/<namespace>/macro/MacroDroidActivity.kt` — activity exportada sem interface com ações de iniciar/encerrar (v1.1).
- `app/src/main/java/<namespace>/call/` — fonte de estado de chamada e controle na sobreposição (v1.2, prospectivo).
- `app/src/main/res/drawable/` — ícone de launcher e `VectorDrawable`s convertidos dos SVGs Free do Font Awesome.
- `app/src/test/` e `app/src/androidTest/` — testes unitários e de integração.

## Verificação

1. Em API 34 e 36, conceder permissões uma a uma e confirmar que o início continua bloqueado até todas as três; ao retornar às configurações, o checklist atualiza sem reiniciar o app.
2. Com app de mapas em primeiro plano, confirmar overlay `#B3595959`, nenhum toque/arraste repassado fora da alça, tela ligada apenas expandida, aba reposicionável e reabertura em até 150 ms.
3. Com pelo menos dois players, validar seleção de sessão, comandos, gestos, HUD, padrões hápticos e volume sem salto inicial; medir latência automatizável onde possível e inspecionar logs/trace para a meta de 100 ms.
4. Parar pela Activity e pela notificação; revogar permissões e simular encerramento do serviço; confirmar remoção das janelas, restauração do timeout e remoção da notificação.
5. Fazer teste de duração de 120 minutos e inspeção de memória em dispositivo físico. Ensaios de interação devem ocorrer estacionados; a meta de reconhecimento em condução não deve ser declarada validada sem estudo controlado e apropriado.
6. Usar o tile para iniciar e parar sem abrir o app, conferindo rótulo, ícone, `Toast` de permissões e nenhum efeito com a tela bloqueada.
7. Confirmar tema escuro com Material You, ícone lilás do launcher e contraste branco da barra de status com o app em primeiro plano; sobre outros apps, o contraste fica com o sistema.
8. Bloquear manualmente a tela com a sobreposição expandida e confirmar recolhimento para a aba, que não aparece na tela de bloqueio e retorna na mesma posição ao desbloquear.

## Decisões e limites

- Recomendação: onboarding em Jetpack Compose e overlays como Views tradicionais via `WindowManager`, que se encaixam melhor na gestão de janelas e eventos de toque. Confirmar no protótipo antes de fixar a escolha.
- O PRD está aprovado (v1.6, 2026-12-13). Namespace e borda inicial da aba já estão definidos; manter borda e sensibilidades como constantes isoladas para calibração posterior.
- Incluído: app pessoal por APK, Android 14+ (API 34+), três permissões requeridas no PRD, controle de players compatíveis, ciclo completo de overlay, tile da central de controles e tema escuro com Material You.
- Excluído: auto-início por Bluetooth, UI de personalização, suporte abaixo da API 34 e publicação na Play Store.
- Ícones: Font Awesome Free (catálogo 7.3.1), SVGs oficiais convertidos em `VectorDrawable`; `circle-xmark` em `classic/regular` (outline), demais em `classic/solid`. Instalação do CLI `fa` autorizada; a busca de SVG via API exige `fa login` feito pelo usuário em terminal separado.
- Numeração: T25–T28 pertencem à nova Fase 5; a antiga Fase 5 passa a ser Fase 6 com T29–T33; T24 permanece na Fase 4.
- Risco principal: requisitos de tipo de serviço em primeiro plano e overlay no Android 14/16 precisam de validação técnica e documental antes de depender deles; não assumir que qualquer tipo de FGS é permitido.
- Limite do RF014: o comando de pausa é confiável nos encerramentos controlados (botão, notificação e revogação detectada); um kill forçado do processo pelo sistema pode não permitir enviá-lo.
- Segurança de uso: os critérios de uso veicular são objetivos do produto, mas o plano limita os testes a ambiente estacionário/simulação até existir protocolo controlado adequado.
- v1.1 fixado com o usuário: o botão Abrir app fica no canto superior esquerdo e oculta a sobreposição mantendo serviço e aba; o toque longo na área válida abre modal de confirmação e, se confirmado, encerra o serviço pausando a mídia; a borda da sobreposição expandida segue a cor de destaque do Android e não aparece no estado recolhido; a grade 3 × 2 substitui apenas o checklist, preservando o botão iniciar/parar; tocar em um atalho abre o app de destino e garante a sobreposição expandida, iniciando o serviço quando necessário e sem encerrá-lo; a configuração usa seletor interno de apps instalados com persistência local e remoção por toque longo com confirmação em modal; o MacroDroid ou automatização similar inicia e encerra o serviço por activity exportada sem interface e sem token.
- v1.2 é prospectivo: RF025/RF025.1/RF025.2/RF026/RF027 e T42–T44 só avançam após o gate técnico de chamadas, com troca temporária dos gestos da sobreposição para controle de chamada. Limitações de atendimento programático ou de ações do WhatsApp devem ser registradas no PRD sem declarar compatibilidade não validada.