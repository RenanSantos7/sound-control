# Instalação

Este é um aplicativo pessoal, distribuído apenas por APK de debug. Não há publicação na Play Store.

## Requisitos

- Android 14 (API 34) ou superior. O projeto compila e usa `targetSdk` 36.
- Motor de vibração funcional para o feedback háptico diferenciado.
- Permissões concedidas pelo próprio aplicativo: exibir sobre outros apps, notificações do app e acesso a notificações.

## Build e instalação

Na raiz do repositório, no Windows:

```
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Instale com:

```
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Como usar

1. Abra o app e conceda as três permissões quando solicitado. O botão Iniciar serviço só é habilitado quando todas estiverem concedidas.
2. Toque em Iniciar serviço. A sobreposição expandida aparece imediatamente e mantém a tela ligada.
3. Toque para Play/Pause, arraste verticalmente para volume e horizontalmente para trocar faixa.
4. Toque na alça no topo à direita para recolher para a aba lateral; toque na aba para reabrir.
5. Para encerrar, use a ação **Stop** da notificação persistente, o botão Parar serviço com a sobreposição recolhida ou o tile "Desativar Sound Control" na central de controles. A música em reprodução é pausada.
6. O tile alterna entre "Ativar Sound Control" e "Desativar Sound Control" e mostra o estado do serviço; sem permissões, abre o onboarding. Bloquear a tela manualmente com a sobreposição expandida recolhe para a aba.

## Limitações conhecidas

- A validação em condução (taxa de reconhecimento sem olhar) não foi realizada; o roteiro em `docs/VALIDATION.md` é estacionário.
- O tipo de serviço em primeiro plano `specialUse` precisa ser aceito pelo Android 14+; uma versão futura pode exigir ajuste.
- Se o sistema encerrar o processo à força, pode não ser possível enviar o comando de pausa da mídia.
- Não há tela de personalização de gestos, opacidade ou sensibilidade.
