# Sound Control

App Android nativo em Kotlin voltado para motoristas e uso veicular. Ele disponibiliza uma sobreposição (*overlay*) translúcida sobre a tela que captura gestos e os converte em comandos de mídia (Play/Pause, Próxima, Anterior) e ajuste de volume relativo, mantendo feedback háptico e HUD efêmero sem bloquear a visualização do app subjacente (ex: Waze ou Google Maps).

## Funcionalidades principais

- **Sobreposição Translúcida**: Janela `TYPE_APPLICATION_OVERLAY` com bloqueio de repasse de toques e controle de tempo limite de tela (`FLAG_KEEP_SCREEN_ON`).
- **Aba Flutuante Lateral**: Permite recolher a sobreposição para uma aba arrastável na borda da tela e reabri-la com um toque.
- **Gestos de Mídia & Volume**:
  - *Toque simples*: Play / Pause.
  - *Deslize horizontal*: Próxima faixa (direita) / Faixa anterior (esquerda).
  - *Deslize vertical*: Ajuste cadenciado do volume de mídia (`STREAM_MUSIC`).
- **Feedback Háptico & HUD Efêmero**: Resposta háptica imediata e HUD central em ícones Font Awesome Free para confirmação dos comandos.
- **Quick Settings Tile**: Atalho na central de controle do Android para ativar e desativar o serviço rapidamente.
- **Pausa Automática**: Envio automático do comando `Pause` para a sessão de mídia ativa ao encerrar o serviço.

## Documentação

- [CHANGELOG](CHANGELOG.md) — histórico de versões e mudanças.
- [ROADMAP](ROADMAP.md) — próximos passos e versões planejadas.
- [PRD](docs/PRD.md) — requisitos, regras de negócio e critérios de aceite.
- [Instalação](docs/INSTALL.md) — instalação direta do APK e limitações conhecidas.
- [Validação](docs/VALIDATION.md) — roteiro de validação manual.

## Requisitos técnicos

- **Android 14+** (`minSdk` 34, `targetSdk` / `compileSdk` 36).
- **Linguagem**: Kotlin & Jetpack Compose (UI de onboarding).
- **Permissões necessárias**:
  - Sobreposição sobre outros apps (`SYSTEM_ALERT_WINDOW`)
  - Acesso a notificações / Sessões de mídia (`NotificationListenerService`)
  - Postagem de notificações (`POST_NOTIFICATIONS`)

## Estrutura do projeto

```
app/src/main/java/com/renansantos7/soundcontrol/
├── MainActivity.kt          # Onboarding e controle de permissões
├── service/                 # ControlForegroundService e gerenciamento de notificações
├── overlay/                 # OverlayWindowController, ExpandedOverlayView, FloatingTabView
├── gesture/                 # GestureInterpreter, GestureConfig, GestureCoordinator
├── media/                   # MediaSessionController, MediaNotificationListener, VolumeController
├── feedback/                # AndroidHapticController, GestureHudView
└── quicksettings/           # ControlTileService (Quick Settings Tile)
```

## Compilação, Instalação e Testes

```sh
# Compilar o APK de release (assinado para instalação direta)
./gradlew assembleRelease

# Instalar o APK de release via ADB
adb install -r app/build/outputs/apk/release/app-release.apk

# Compilar e instalar o APK de debug diretamente via Gradle
./gradlew installDebug

# Conceder permissão de sobreposição via ADB (opcional para testes)
adb shell appops set com.renansantos7.soundcontrol SYSTEM_ALERT_WINDOW allow

# Iniciar o aplicativo no dispositivo
adb shell am start -n com.renansantos7.soundcontrol/.MainActivity

# Executar testes unitários
./gradlew testDebugUnitTest

# Executar testes instrumentados
./gradlew connectedDebugAndroidTest

# Executar análise estática (lint)
./gradlew lint
```
>[!tip]
>No Windows, use `.\gradlew.bat` ao invés de `./gradlew`.

## Licença

Este projeto é distribuído sob os termos da licença **GNU Affero General Public License v3.0 (AGPL-3.0)**. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
