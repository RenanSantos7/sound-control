# Controle do serviço pelo MacroDroid

A partir da v1.1, o Sound Control expõe uma activity sem interface (`MacroDroidActivity`) que o MacroDroid ou outra automação pode abrir para iniciar e encerrar o serviço sem abrir o app (RF022). Isso permite, por exemplo, iniciar o controle quando o celular se conecta ao Bluetooth do carro.

## Ações

A intent deve ser explícita quanto à ação, sem extras obrigatórios:

| Operação | Ação (action) |
|----------|---------------|
| Iniciar | `com.renansantos7.soundcontrol.action.MACRO_START` |
| Encerrar | `com.renansantos7.soundcontrol.action.MACRO_STOP` |

A activity não usa token. Ações desconhecidas são ignoradas e a activity se encerra imediatamente, sem exibir nenhuma tela.

## Regras de execução

- **Iniciar**: exige as três permissões do onboarding (RF002). Com o serviço parado, inicia o serviço e expande a sobreposição. Com o serviço ativo, expande a sobreposição se ela estiver recolhida e não faz nada se já estiver exibida.
- **Encerrar**: pausa a mídia da sessão selecionada e remove a sobreposição, a aba e a notificação (RF014). Não exige permissões. Com o serviço parado, não faz nada.
- Nenhuma das ações abre a interface do app.

## Configuração no MacroDroid

1. Crie uma macro com o gatilho desejado (por exemplo, conexão Bluetooth do carro).
2. Adicione a ação de abrir uma activity (ou *Enviar Intent* com alvo de activity explícita).
3. Informe o componente `com.renansantos7.soundcontrol/.macro.MacroDroidActivity`.
4. Em **Ação**, informe `com.renansantos7.soundcontrol.action.MACRO_START` para iniciar ou `com.renansantos7.soundcontrol.action.MACRO_STOP` para encerrar.
5. Crie uma segunda macro, se desejar, para a operação oposta.

Os nomes exatos dos campos variam conforme a versão do MacroDroid; siga a mesma semântica de componente e ação.

## Limitações conhecidas

- Desde o Android 12, o sistema pode bloquear o início de um serviço em primeiro plano disparado a partir de um contexto em segundo plano. Se isso acontecer, o app registra o bloqueio no log e o serviço não inicia. O comportamento real deve ser confirmado em API 34 e API 36 antes de depender da automação (risco no PRD, §9).
- Como a activity é exportada, qualquer aplicativo instalado pode iniciar ou encerrar o serviço. A inicialização continua sujeita às permissões, e o encerramento apenas pausa a mídia e remove as janelas. Esse risco foi aceito pelo motorista para uso pessoal por instalação direta (PRD v1.7).
- Dispositivos com otimização agressiva de bateria podem encerrar o serviço; nesse caso o encerramento segue o caminho de RNF005.
