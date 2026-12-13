# Controle do serviço pelo MacroDroid

A partir da v1.1, o Sound Control aceita um broadcast exportado (RF022) para iniciar e encerrar o serviço sem abrir o app. Isso permite, por exemplo, iniciar o controle quando o celular se conecta ao suporte veicular ou ao Bluetooth do carro, usando o MacroDroid ou outra automação com suporte a *broadcast* explícito.

## Ações e token

Os broadcasts devem conter a ação e o extra abaixo:

| Operação | Ação (action) |
|----------|---------------|
| Iniciar | `com.renansantos7.soundcontrol.action.MACRO_START` |
| Encerrar | `com.renansantos7.soundcontrol.action.MACRO_STOP` |

O extra obrigatório é `com.renansantos7.soundcontrol.extra.MACRO_TOKEN` (tipo texto), com o token secreto exibido na seção **Automação externa** da tela inicial do app. O token é gerado no dispositivo na primeira abertura e nunca sai dele. Se o token for regenerado ou o app for reinstalado sem backup, copie o valor novamente para a macro.

Broadcasts sem token ou com token inválido são ignorados silenciosamente (RN006).

## Regras de execução

- **Iniciar**: exige as três permissões do onboarding (RF002). Com o serviço parado, inicia o serviço e expande a sobreposição. Com o serviço ativo e a sobreposição recolhida, expande a sobreposição. Com a sobreposição já exibida, não faz nada.
- **Encerrar**: remove a sobreposição, a aba e a notificação e pausa a mídia da sessão selecionada (RF014). Não exige permissões. Com o serviço parado, não faz nada.
- Nenhuma das ações abre a interface do app.

## Configuração no MacroDroid

1. Crie uma macro com o gatilho desejado (por exemplo, conexão Bluetooth do carro).
2. Adicione a ação **Enviar Intent** (ou equivalente de *broadcast* explícito) com o alvo **Broadcast Receiver**.
3. Em **Ação**, informe `com.renansantos7.soundcontrol.action.MACRO_START` para iniciar ou `com.renansantos7.soundcontrol.action.MACRO_STOP` para encerrar.
4. Em **Extras**, adicione um extra do tipo texto com a chave `com.renansantos7.soundcontrol.extra.MACRO_TOKEN` e o token copiado do app.
5. Crie uma segunda macro, se desejar, para a operação oposta.

Os nomes exatos dos campos variam conforme a versão do MacroDroid; siga a mesma semântica de ação, extra e alvo.

## Limitações conhecidas

- Desde o Android 12, o sistema pode bloquear o início de um serviço em primeiro plano disparado por um *broadcast* em segundo plano (risco registrado no PRD, §9). Nesse caso o app registra o bloqueio no log e o serviço não inicia; a macro deve então abrir o app antes do disparo ou usar a permissão de depuração do MacroDroid. O comportamento real deve ser confirmado em API 34 e API 36 antes de depender da automação.
- Dispositivos com otimização agressiva de bateria podem encerrar o serviço; nesse caso o encerramento segue o caminho de RNF005.
- O token é o único controle de acesso ao broadcast. Não compartilhe a macro exportada com terceiros.
