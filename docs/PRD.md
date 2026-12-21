## 0. Metadados

- **Autores**: Renan Albuquerque Santos
- **Solicitante**: Renan Albuquerque Santos (Usuário Final / Stakeholder)
- **Aprovação**: Renan Albuquerque Santos — Aprovado em 2026-12-08; revisão de escopo aprovada em 2026-12-13
- **Status**: aprovado

### Versionamento

| Versão | Data       | Nota                                        |
|:------:| ---------- | ------------------------------------------- |
| 1.0    | 2026-12-03 | Criação                                     |
| 1.1    | 2026-12-05 | Redução da versão mínima para API 34        |
| 1.2    | 2026-12-05 | Pausa da mídia ao encerrar o serviço        |
| 1.3    | 2026-12-06 | Tile, tema escuro e ajustes visuais         |
| 1.4    | 2026-12-08 | Roadmap de produto v1.1 e v1.2              |
| 1.5    | 2026-12-08 | Aprovação do documento                      |
| 1.6    | 2026-12-13 | Toque longo, borda e renumeração (v1.1)     |
| 1.7    | 2026-12-13 | Automação por activity exportada sem token (v1.1) |
| 1.8    | 2026-12-20 | Critério de carregamento da grade de atalhos (CA020) |
| 1.9    | 2026-12-20 | CA020 passa a contar a partir do primeiro frame da tela |


## 1. Resumo Executivo

- **Declaração do Problema**: Motoristas em veículos sem comandos de mídia no volante precisam interagir com botões pequenos ou controles espalhados na tela enquanto utilizam aplicativos de navegação (como mapas/GPS), aumentando o risco de toques acidentais e de desvio de atenção da via.
- **Solução Proposta**: Aplicativo nativo Android (Kotlin) para Android 14+ (API 34+) que exibe uma sobreposição em tela cheia semitransparente e escura sobre outros aplicativos, bloqueando toques acidentais no conteúdo de fundo, mantendo a tela ativa e convertendo gestos simples em comandos de reprodução e volume com resposta tátil diferenciada, podendo ser recolhida para uma aba flutuante lateral.
- **Critérios de Sucesso**:
  - Taxa de reconhecimento correto dos gestos pretendidos sem olhar para a tela igual ou superior a **95%** em uso veicular.
  - **0** toques acidentais repassados ao aplicativo em segundo plano enquanto a sobreposição estiver expandida.
  - Latência de resposta tátil e acionamento do comando de mídia/volume igual ou inferior a **100 ms** após o reconhecimento do gesto.
  - Estabilidade contínua do serviço em primeiro plano durante trajetos de pelo menos **120 minutos** sem encerramento pelo sistema operacional.
  - Fluxo completo de concessão de permissões e ativação inicial concluído em até **60 segundos** na primeira abertura do aplicativo.

## 2. Visão Geral

### 2.1 Escopo do Produto

O produto consiste em um aplicativo Android nativo (Kotlin), voltado para uso pessoal (instalação direta via APK) em dispositivos com **Android 14 ou superior (API 34+)**, sem prazo rígido de entrega. O escopo do MVP contempla:

- Tela inicial de onboarding e controle do serviço, exibindo o estado das permissões exigidas pelo Android e atalhos diretos para concessão.
- Serviço em segundo plano com notificação persistente que mantém o controle disponível e inicia com a **sobreposição expandida em tela cheia**.
- Sobreposição visual semitransparente (`hsla(0, 0%, 35%, 70%)` / `#B3595959` em ARGB) com manutenção de tela ativa (`FLAG_KEEP_SCREEN_ON` enquanto expandida) e bloqueio de toque para o aplicativo subjacente.
- Motor de gestos com rejeição de bordas laterais, trava de eixo (*Axis Lock*), ajuste contínuo relativo de volume de mídia, controle de sessões de mídia ativas de qualquer player compatível com o Android, retorno háptico diferenciado e HUD visual efêmero.
- Alça discreta para recolher a sobreposição em uma **aba flutuante lateral** arrastável verticalmente, permitindo interagir com o aplicativo de fundo e reabrir a sobreposição com um toque.
- Tile na central de controles rápidos do Android para iniciar ou parar o serviço sem abrir o aplicativo.
- Tema escuro fixo com Material You e ícone de launcher lilás (`#6750A4`), com triângulo de play branco.

### 2.2 Público-Alvo

- **Motorista (uso pessoal)**: condutor de veículo sem controles de áudio integrados no volante, que utiliza o smartphone em suporte veicular executando um aplicativo de navegação em primeiro plano enquanto ouve músicas, podcasts ou áudios em qualquer player compatível do Android.

### 2.3 Valor do Produto

- **Operação sem desvio visual**: gestos em área ampla permitem pausar, retomar, pular faixas e ajustar volume sem localizar botões pequenos na tela.
- **Diferenciação tátil sem olhar**: padrões hápticos distintos informam se a mídia foi pausada ou retomada, cada degrau de volume alterado, os limites de 0% e 100% e a confirmação de troca de faixa.
- **Proteção contra toques acidentais**: impede que toques feitos para controlar o som acionem rotas, anúncios ou menus no aplicativo de navegação exibido atrás.
- **Visibilidade preservada do GPS**: a transparência escura mantém rotas e instruções legíveis, reduz o ofuscamento e preserva o controle imediato ao recolher para a aba lateral.

### 2.4 Roadmap de versões do produto

O escopo descrito nas seções seguintes corresponde ao produto v1.0, em validação final. As versões posteriores ampliam o produto preservando as regras de gesto, mídia e sobreposição já definidas; a v1.1 acrescenta apenas o toque longo ao reconhecimento de gestos (**RF023**, **RN003**):

| Versão do produto | Escopo | Status |
|:-----------------:| ------ | ------ |
| v1.0 | Onboarding, sobreposição, gestos, mídia, feedback, tile e tema escuro. | Em validação final |
| v1.1 | Botão **Abrir app** na sobreposição, **toque longo** com confirmação para encerrar o serviço, borda da sobreposição na cor de destaque do Android, grade **3 × 2** de atalhos de apps e disparo da inicialização e do encerramento pelo MacroDroid. | Planejado |
| v1.2 | Atendimento de chamadas pela sobreposição, com um toque para atender/encerrar, viva voz automático e compatibilidade com Telefone e WhatsApp. | Prospectivo, sujeito a gate técnico |

A numeração de versões do produto é independente da numeração de versões deste documento, registrada em §0.

## 3. Papéis de Usuário

| Papel de Usuário | Permissões e Responsabilidades |
| ---------------- | ------------------------------ |
| **Motorista**    | Conceder as permissões de sistema solicitadas (sobreposição sobre outros apps, acesso a notificações e envio de notificações); iniciar e encerrar o serviço pelo app ou pelo tile da central de controles; operar gestos na sobreposição expandida; recolher a sobreposição pela alça lateral ou ao bloquear manualmente a tela, reposicionar verticalmente a aba flutuante e reexpandir a sobreposição; a partir da v1.1, configurar os atalhos da grade, abrir o app pelo botão da sobreposição e encerrar o serviço pelo toque longo com confirmação. |
| **Automação externa (MacroDroid ou similar)** | A partir da v1.1, configurada pelo motorista para enviar a ação de iniciar ou encerrar o serviço à activity exportada de **RF022**, sem abrir a interface do app. A inicialização respeita o gate de permissões do motorista (**RF002**) e nunca duplica janelas ou notificação. |

## 4. Fluxos de Usuário

### 4.1 Fluxo de Onboarding e Ativação do Serviço

```mermaid
flowchart TD
    A["Abrir aplicativo"] --> B{"Todas as permissoes concedidas?"}
    B -- "Nao" --> C["Exibir checklist de permissoes pendentes"]
    C --> D["Motorista abre configuracao do sistema e concede permissao"]
    D --> B
    B -- "Sim" --> E["Permitir iniciar servico"]
    E --> F["Motorista aciona iniciar servico"]
    F --> G["Iniciar servico com notificacao persistente"]
    G --> H["Exibir sobreposicao expandida em tela cheia e manter tela ativa"]
```

### 4.2 Fluxo de Operação no Carro (Sobreposição, Gestos e Aba Flutuante)

```mermaid
flowchart LR
    A["Sobreposicao expandida ativa"] --> B{"Interacao do motorista"}
    B -- "Toque na alca de recolher" --> C["Ocultar sobreposicao e liberar tempo normal de tela"]
    B -- "Toque no botao Abrir app (v1.1)" --> C2["Ocultar sobreposicao, manter aba e abrir o app"]
    C --> D["Exibir aba flutuante na borda lateral"]
    D -- "Arrastar verticalmente na borda" --> D
    D -- "Toque simples na aba" --> A
    B -- "Toque na area de gestos" --> E["Executar acao de midia com feedback haptico e HUD efemero"]
    E --> A
    B -- "Toque longo na area de gestos (v1.1)" --> G["Exibir modal de confirmacao"]
    G -- "Confirmacao do motorista" --> H["Encerrar servico: pausar midia, remover sobreposicao, aba e notificacao"]
    G -- "Cancelamento" --> A
    B -- "Toque iniciado na borda do sistema" --> F["Ignorar gesto para nao conflitar com navegacao do Android"]
    F --> A
```

### 4.3 Fluxo de Reconhecimento de Gestos e Trava de Eixo

```mermaid
flowchart TD
    A["Touch DOWN na area valida"] --> B{"Iniciou dentro da margem de borda lateral?"}
    B -- "Sim" --> C["Descartar gesto"]
    B -- "Nao" --> D["Aguardar movimento ou Touch UP"]
    D -- "Touch UP antes da deadzone" --> E["Reconhecer toque simples: Play ou Pause"]
    D -- "Toque mantido por pelo menos 500 ms sem sair da deadzone (v1.1)" --> M["Reconhecer toque longo: abrir modal de confirmacao"]
    D -- "Deslocamento maior que deadzone" --> F{"Eixo dominante inicial"}
    F -- "Vertical" --> G["Travar eixo em Volume Continuo ate Touch UP"]
    G --> H["Ajustar STREAM_MUSIC relativamente e emitir ticks hapticos"]
    F -- "Horizontal" --> I["Travar eixo em Troca de Faixa ate Touch UP"]
    I --> J{"Cruzou limiar horizontal?"}
    J -- "Sim" --> K["Disparar Proxima ou Anterior uma unica vez com pulso haptico"]
    J -- "Nao" --> L["Cancelar sem acao ao soltar"]
```

### 4.4 Fluxo do Tile e do Bloqueio Manual

```mermaid
flowchart TD
    A["Toque no Tile"] --> B{"Tela bloqueada?"}
    B -- "Sim" --> C["Nenhuma acao"]
    B -- "Nao" --> D{"Permissoes concedidas?"}
    D -- "Nao" --> E["Abrir onboarding e exibir Toast"]
    D -- "Sim" --> F{"Servico ativo?"}
    F -- "Nao" --> G["Iniciar servico e tile mostra Desativar"]
    F -- "Sim" --> H["Parar servico, pausar midia e tile mostra Ativar"]
    I["Bloqueio manual com sobreposicao expandida"] --> J["Recolher para aba flutuante"]
    J --> K["Aba oculta na tela de bloqueio e restaurada ao desbloquear"]
```

### 4.5 Fluxo da tela inicial com atalhos (v1.1)

```mermaid
flowchart TD
    abrir(["Abrir aplicativo"])
    perm{"Todas as permissoes concedidas?"}
    subgraph nao[" "]
      n(Não)
      check["Exibir checklist e manter Iniciar desabilitado"]
    end
    s(Sim)
    grade["Exibir grade 3x2 de atalhos e botao Iniciar/Parar"]
    btn["Habilitar botões de Iniciar e Parar Serviço"]
    sv["Salvar atalho no slot e voltar a grade"]
    sel["Abrir seletor de apps instalados"]
    abrapp["Abrir app de destino e expandir a sobreposicao"]
    iniserv["Inicia serviço"]
    ovl["Sobreposição expandida"]
    conf["Modal de confirmação"]
    remov["Remover atalho do slot e voltar a grade"]

    abrir --> perm
    perm --> s --> grade
    perm --> n --> check
    s --> btn
    grade -->|"Toque em um slot vazio"| sel
    sel -->|"App escolhido"| sv
    grade -->|"Toque no atalho"|  abrapp
    abrapp -->|"Serviço ativo"| ovl
    abrapp -->|"Serviço inativo"| iniserv
    iniserv --> ovl
    grade -->|"Toque longo no atalho"| conf
    conf -->|"Confirmação dada pelo usuário"| remov
    btn -->|"Toque"| I["Alternar servico conforme RF003/RF013"]

    style nao fill:none,stroke:none
```

### 4.6 Fluxo de disparo pelo MacroDroid (v1.1)

#### 4.6.1 Iniciar pelo MacroDroid

```mermaid
flowchart TD
    A(["Macro no MacroDroid"]) --> B["Intent explicita para MacroDroidActivity"]
    B --> C{"Acao reconhecida?"}
    C -- "Nao" --> D["Ignorar solicitacao"]
    C -- "Sim" --> E{"Permissoes concedidas?"}
    E -- "Nao" --> F["Nao iniciar servico"]
    E -- "Sim" --> G{"Servico ja ativo?"}
    G --> S("Sim")
    S -->|"Sobreposição recolhida"| H["Expandir sobreposição"]
    S -->|"Sobreposição exibida"| I["Nada a fazer"]
    G --> N("Nao") --> J["Iniciar servico e sobreposicao expandida"]
```

#### 4.6.2 Encerrar pelo MacroDroid

```mermaid
flowchart TD
    A(["Macro no MacroDroid"]) --> B["Intent explicita para MacroDroidActivity"]
    B --> C{"Acao reconhecida?"}
    C -- "Nao" --> D(["Ignorar solicitacao"])
    C -- "Sim" --> E(["Encerrar serviço"])
```

### 4.7 Fluxo de chamada pela sobreposição (v1.2, prospectivo)

```mermaid
flowchart LR
    A["Chamada detectada: Telefone ou WhatsApp"] --> B["Gestos da sobreposicao passam a controlar chamada"]
    B -- "Toque unico com chamada tocando" --> C["Atender, ativar viva voz e emitir feedback proprio"]
    B -- "Toque unico em chamada ativa" --> D["Encerrar chamada e emitir feedback proprio"]
    C --> E["Ao finalizar, restaurar gestos de midia e estado anterior de audio"]
    D --> E
```

## 5. Requisitos Funcionais

- **RF001** (*Motorista*): O aplicativo deve exibir uma tela inicial com checklist verificando o estado das três permissões obrigatórias no Android 14+: exibição sobre outros apps, acesso a notificações e postagem de notificações, fornecendo um botão dedicado para abrir a tela de configuração correspondente de cada permissão pendente.
- **RF002** (*Motorista*): O aplicativo deve impedir o início do serviço de sobreposição enquanto qualquer uma das permissões obrigatórias de **RF001** não estiver concedida, indicando visualmente quais itens faltam.
- **RF003** (*Motorista*): Ao acionar o início do serviço, o aplicativo deve iniciar um serviço em primeiro plano com notificação persistente contendo ação direta para encerrar o serviço e deve exibir imediatamente a **sobreposição expandida em tela cheia** (sem iniciar recolhido).
- **RF004** (*Motorista*): Enquanto a sobreposição expandida estiver ativa, o aplicativo deve manter a tela do dispositivo permanentemente ligada e bloquear o repasse de qualquer evento de toque fora da alça de recolhimento e do botão **Abrir app** (**RF019**) para o aplicativo visível abaixo.
- **RF005** (*Motorista*): A sobreposição expandida deve apresentar fundo escuro semitransparente na cor `hsla(0, 0%, 35%, 70%)` (`#B3595959` em ARGB), permitindo a visualização do aplicativo subjacente.
- **RF006** (*Motorista*): A sobreposição expandida deve exibir uma alça/botão discreto ancorado em uma borda lateral com área de toque mínima de **48 dp × 48 dp**; ao receber um toque simples, deve ocultar a sobreposição em tela cheia, liberar o tempo normal de desligamento de tela do sistema e exibir apenas a **aba flutuante lateral**.
- **RF007** (*Motorista*): A aba flutuante lateral deve possuir área de toque mínima de **48 dp × 72 dp**, permitir reposicionamento vertical contínuo ao ser arrastada ao longo da borda para evitar cobrir elementos do aplicativo de fundo e reabrir a sobreposição expandida ao receber um toque simples.
- **RF008** (*Motorista*): Ao reconhecer um toque simples na área válida da sobreposição expandida (sem exceder a *deadzone* de arraste), o aplicativo deve alternar entre **Play** e **Pause** na sessão de mídia ativa selecionada conforme **RN001**.
- **RF009** (*Motorista*): Ao reconhecer um arraste vertical após a *deadzone*, o aplicativo deve ajustar o volume da stream de mídia do sistema (`STREAM_MUSIC`) de forma **contínua e relativa** ao ponto inicial do toque: arrastar para cima aumenta o volume e arrastar para baixo reduz o volume, avançando ou recuando 1 degrau discreto de volume a cada intervalo fixo de deslocamento vertical (padrão inicial de **20 dp** por degrau).
- **RF010** (*Motorista*): Ao reconhecer um arraste horizontal que ultrapasse o limiar mínimo de distância (padrão inicial de **64 dp**), o aplicativo deve acionar **Próxima música** (arraste para a direita) ou **Música anterior** (arraste para a esquerda) na sessão de mídia ativa selecionada conforme **RN001**, disparando exatamente **1 comando por gesto** independentemente de quanto o dedo continue deslizando antes de soltar.
- **RF011** (*Motorista*): Sempre que um gesto válido for reconhecido ou durante ajuste contínuo de volume, o aplicativo deve exibir um HUD visual efêmero centralizado na sobreposição, com ícones e duração conforme **RF017**.
- **RF012** (*Motorista*): O aplicativo deve emitir feedback háptico diferenciado conforme **RN004** para cada evento reconhecido (Play, Pause, degrau de volume, limite mínimo/máximo de volume, troca de faixa e toque longo).
- **RF013** (*Motorista*): Ao encerrar o serviço pelo botão da tela inicial, pela ação da notificação persistente ou pela automação de **RF022**, o aplicativo deve remover imediatamente a sobreposição e a aba flutuante da tela, restaurar o comportamento padrão de bloqueio/apagamento da tela e finalizar a notificação persistente.
- **RF014** (*Motorista*): Ao encerrar o serviço por qualquer caminho - botão da tela inicial, ação da notificação persistente, tile da central de controles, automação de **RF022**, revogação de permissão ou encerramento inesperado -, o aplicativo deve enviar o comando **Pause** à sessão de mídia selecionada conforme **RN001**, desde que seu estado seja `PLAYING`. A remoção das janelas e da notificação não deve depender da resposta do player.
- **RF015** (*Motorista*): O aplicativo deve oferecer um **Tile na central de controles rápidos** que alterna (*toggle*) iniciar e parar o serviço sem abrir o app. 
  - **RF015.1**: O tile deve usar o ícone do app;
  - **RF015.2**: No estado inativo, o tile deve exibir o rótulo **"Ativar Sound Control"**;
  - **RF015.3**: No estado ativo, o tile deve exibir o rótulo **"Desativar Sound Control"**.
  - **RF015.4**: Sem as permissões de **RF001**, o toque deve abrir o onboarding e exibir um `Toast` explicativo;
  - **RF015.5**: Com a tela bloqueada o toque não deve ter efeito.
- **RF016** (*Motorista*): O aplicativo deve adotar **tema escuro fixo** com Material You (cores dinâmicas em modo escuro), incluindo o onboarding. O ícone de launcher deve usar `#6750A4` com triângulo de play branco. Com a Activity do app em primeiro plano, o conteúdo da barra de status deve ser branco; sobre **outros apps**, o contraste da barra é definido pelo sistema/app subjacente.
- **RF017** (*Motorista*): O HUD deve usar ícones **Font Awesome Free**, com animações e persistência definidas abaixo.
  - **RF017.1**: Os ícones devem ser `play`, `pause`, `forward-step`, `backward-step` e `volume-high` em `classic/solid`, e `circle-xmark` em `classic/regular` (outline).
  - **RF017.2**: Todos os ícones devem ter `contentDescription`.
  - **RF017.3**: A entrada deve ser **fade + zoom de 300 ms** e a saída **fade de 150 ms**, ambas com `ease-in-out`.
  - **RF017.4**: Para gestos que não sejam de volume, o HUD desaparece **1.000 ms** após a última atualização.
  - **RF017.5**: Para volume, o HUD aparece no **primeiro degrau efetivo**, permanece visível enquanto o dedo estiver no eixo vertical e desaparece **300 ms** após `ACTION_UP`.
- **RF018** (*Motorista*): Ao bloquear manualmente a tela com a sobreposição expandida, o aplicativo deve **recolher a sobreposição para a aba flutuante**, sem encerrar o serviço. A aba não deve ser exibida na tela de bloqueio e deve reaparecer na mesma posição ao desbloquear. `FLAG_KEEP_SCREEN_ON` continua aplicado somente no estado expandido (**RF004**, **RF006**).

### Requisitos da v1.1

- **RF019** (*Motorista*, **v1.1**): A sobreposição expandida deve exibir um botão **Abrir app** no **canto superior esquerdo**, com área de toque mínima de **48 dp × 48 dp**, distinto da alça de recolhimento e tratado como exceção explícita à zona de rejeição de borda da RN002. Um toque nesse botão deve **ocultar a sobreposição expandida, manter o serviço ativo com a aba flutuante disponível e abrir a `MainActivity`**, sem encaminhar o toque ao aplicativo subjacente.
- **RF020** (*Motorista*, **v1.1**): Com as três permissões obrigatórias concedidas, a tela inicial deve substituir o checklist por uma **grade fixa de 3 colunas × 2 linhas (6 slots)** de atalhos de aplicativos, mantendo visível o botão de **iniciar/parar o serviço**. O checklist continua sendo exibido enquanto houver permissão pendente (**RF001**, **RF002**).
- **RF021** (*Motorista*, **v1.1**): Cada slot da grade deve permitir escolher um aplicativo instalado por meio de um **seletor interno ao app** e persistir a escolha localmente entre reinícios. Um toque em um slot preenchido deve **abrir o aplicativo de destino e garantir a sobreposição expandida**: se o serviço não estiver iniciado, deve iniciá-lo respeitando o gate de **RF002**; se já estiver iniciado, deve expandir a sobreposição. A ação nunca encerra o serviço. Um slot vazio deve abrir o seletor, e um slot preenchido deve oferecer a ação de limpar o atalho após toque longo, com confirmação em modal. Se o aplicativo de um atalho não estiver mais instalado, o slot deve **voltar ao estado vazio**, pronto para receber um novo atalho.
- **RF022** (*Automação externa*, **v1.1**): O aplicativo deve aceitar, por uma **activity exportada sem interface** (`MacroDroidActivity`) disparada pelo MacroDroid ou similar, a **inicialização e o encerramento** do serviço, com uma ação explícita que identifique a operação. Não há token secreto: a activity não exibe interface e não devolve dados. A inicialização deve aplicar o mesmo gate de permissões de **RF002**; ambas as operações devem ser idempotentes quando o serviço já estiver no estado desejado, coerentes com a remoção das janelas e da notificação (**RNF005**) no encerramento e não devem exigir a abertura da interface do app.
- **RF023** (*Motorista*, **v1.1**): Ao reconhecer um **toque longo** na área válida da sobreposição expandida, conforme o limiar de tempo da **RN003**, o aplicativo deve exibir um modal de confirmação com feedback háptico da **RN004**. Com a confirmação do usuário, o serviço deve ser encerrado conforme **RF014**; com o cancelamento, nenhuma ação de mídia deve ser disparada e a sobreposição deve permanecer no estado anterior ao toque.
- **RF024** (*Motorista*, **v1.1**): A sobreposição expandida deve exibir uma **borda discreta** na cor de destaque dinâmica do Android (tema Material You, **RF016**), aplicada somente no estado expandido; a aba flutuante mantém o estilo atual e o restante do conteúdo visual permanece como definido em **RNF004**.

### Requisitos da v1.2 (prospectivos, sujeitos ao gate técnico T42)

- **RF025** (*Motorista*, **v1.2**): Enquanto houver chamada recebida ou em andamento, os gestos na sobreposição devem mudar para controlar chamada, sem exigir interação com o app de telefonia:
  - **RF025.1**: **um único toque** para **atender** (chamada tocando) ou **encerrar** (chamada ativa), com feedback háptico e visual próprios.
  - **RF025.2**: outros gestos na área de gestos devem ser ignorados, mantendo funcionando a alça de recolhimento (**RF006**), a aba flutuante (**RF007**) e o botão **Abrir app** (**RF019**).
- **RF026** (*Motorista*, **v1.2**): Toda chamada atendida pelo controle da sobreposição deve ser colocada **automaticamente em viva voz**.
- **RF027** (*Motorista*, **v1.2**): O comportamento deve ser compatível com chamadas do aplicativo **Telefone** e do **WhatsApp**, observando a regra RN008 e as restrições de plataforma documentadas em §9.

## 6. Regras de Negócio

- **RN001 — Seleção da sessão de mídia alvo**: Ao executar comandos de reprodução (Play, Pause, Próxima, Anterior), o aplicativo deve consultar as sessões de mídia ativas no sistema e selecionar: (1) a primeira sessão cujo estado atual seja `PLAYING`; caso nenhuma esteja tocando, (2) a sessão mais recente disponível na lista de sessões ativas. Se não houver sessão ativa disponível, nenhuma ação de mídia deve ser disparada e um feedback tátil/visual neutro de indisponibilidade deve ser exibido (sem travar a sobreposição).
- **RN002 — Rejeição de gestos nas bordas laterais**: Todo evento de toque (`ACTION_DOWN`) cuja coordenada horizontal inicial esteja dentro da zona reservada aos gestos de navegação do sistema (`systemGestureInsets` esquerdo/direito) somada a uma margem de segurança mínima de **28 dp** (aplicando no mínimo **28 dp** de cada borda lateral quando os *insets* retornarem zero) deve ser ignorado pelo detector de gestos da sobreposição, exceto quando o toque ocorrer sobre a alça de recolhimento (**RF006**), sobre a aba flutuante (**RF007**) ou sobre o botão **Abrir app** do canto superior esquerdo (**RF019**).
- **RN003 — Trava de eixo (*Axis Lock*) e zona morta (*Deadzone*)**:
  - Movimentos com deslocamento total inferior a **16 dp** entre toque inicial e liberação devem ser tratados como toque simples (**RF008**), desde que o toque não seja mantido além do limiar de toque longo.
  - Um toque mantido por pelo menos **500 ms** na área válida, com deslocamento inferior a **16 dp** e sem abrir a trava de eixo, deve ser tratado como **toque longo** (**RF023**); uma vez reconhecido, o gesto é finalizado, os deslocamentos seguintes são ignorados até o dedo ser levantado e nenhum Play/Pause é disparado.
  - Ao ultrapassar **16 dp** de deslocamento, o aplicativo deve comparar os deslocamentos absolutos vertical (`|Δy|`) e horizontal (`|Δx|`) e travar o gesto exclusivamente no eixo dominante até que o dedo seja retirado da tela, impedindo que oscilações do veículo disparem troca de faixa durante ajuste de volume ou vice-versa.
- **RN004 — Assinaturas hápticas diferenciadas**:
  - **Retomar reprodução (Play)**: 1 pulso curto e seco.
  - **Pausar reprodução (Pause)**: 2 pulsos curtos sequenciais distintos do padrão de Play.
  - **Volume contínuo (degrau intermediário)**: 1 *tick* leve a cada alteração efetiva de nível inteiro de volume.
  - **Limite de volume (0% ou 100%)**: 1 pulso mais intenso ao atingir exatamente o mínimo (0%) ou o máximo (100%), evitando repetição contínua enquanto o dedo permanecer parado no mesmo nível.
  - **Troca de faixa (Próxima / Anterior)**: 1 pulso firme único no momento em que o limiar horizontal (**RF010**) for cruzado.
  - **Toque longo (v1.1)**: 1 pulso firme no momento em que o modal de confirmação de **RF023** é aberto; a confirmação do encerramento segue os padrões de Pause da **RF014**.
- **RN005 — Sem salto inicial de volume**: O ajuste contínuo de volume deve sempre partir do nível atual de `STREAM_MUSIC` no instante em que o eixo vertical é travado, sendo proibido mapear a posição absoluta Y da tela para um percentual absoluto de volume.

- **RN006 — Ação externa sem token (v1.1)**: A activity de **RF022** aceita somente as ações explícitas de iniciar e encerrar, sem interface e sem token secreto. Como qualquer aplicativo instalado pode enviar essas ações, a inicialização permanece sujeita ao gate de **RF002** e o encerramento apenas pausa a mídia e remove janelas e notificação. A permissão de sobreposição, de acesso a notificações e de postagem de notificações continua obrigatória para iniciar (**RF002**), mas não é exigida para encerrar. O receptor não abre a interface do app.
- **RN007 — Atalhos da grade (v1.1)**: A grade possui exatamente **6 slots** e cada slot armazena no máximo um aplicativo. Se o aplicativo de um atalho não estiver mais instalado, o slot deve ser **limpo automaticamente**, voltando ao estado vazio e podendo receber um novo app; a verificação deve ocorrer quando a grade é exibida. A ação de abrir um atalho inicia o serviço quando ele não estiver ativo e expande a sobreposição quando já estiver, sem nunca encerrá-lo; a remoção do atalho é feita por **toque longo** no slot, com confirmação em modal (**RF021**).
- **RN008 — Detecção de chamadas (v1.2, prospectivo)**: A origem da chamada deve ser o estado de telefonia do sistema para chamadas do **Telefone** e, se tecnicamente viável, as ações da notificação de chamada do **WhatsApp** via `NotificationListenerService`. O aplicativo não deve capturar, gravar, armazenar nem transmitir áudio ou conteúdo da conversa, utilizando apenas estado de chamada e ações de atendimento/encerramento. Enquanto a chamada estiver ativa, o modo de gestos da sobreposição é temporariamente trocado para controle de chamada (**RF025**) e restaurado para mídia ao finalizar. A validação prévia de viabilidade (**T42**) condiciona a implementação de **RF025**, **RF026** e **RF027**.

## 7. Requisitos Não-Funcionais

- **RNF001 — Plataforma e compatibilidade**: Desenvolvido em linguagem **Kotlin** nativa para **Android 14+ (API 34 ou superior)**, com `targetSdk` 36, compatível com qualquer aplicativo reprodutor de mídia que exponha sessão padrão de mídia do Android.
- **RNF002 — Latência de interação**: O intervalo entre o reconhecimento do gesto (toque simples, cruzamento do limiar horizontal ou mudança de degrau vertical) e o disparo conjunto do comando de mídia/volume e do retorno háptico deve ser **≤ 100 ms**.
- **RNF003 — Estabilidade em longa duração**: O serviço em primeiro plano deve operar continuamente por no mínimo **120 minutos** sem vazamento perceptível de memória e sem interrupção durante a alternância entre estado expandido e aba flutuante.
- **RNF004 — Consumo visual mínimo sobre o app de fundo**: Quando nenhum gesto estiver em andamento (após o desaparecimento do HUD efêmero de **RF011**), a sobreposição expandida deve exibir apenas o fundo `#B3595959`, a borda discreta na cor de destaque (**RF024**), a alça discreta de recolhimento e o botão discreto **Abrir app** no canto superior esquerdo (**RF019**), sem texto contínuo ou cards permanentes no centro da tela. O modal de confirmação da **RF023** é transitório e não conta como card permanente.
- **RNF005 — Segurança contra travamento de tela**: Caso o serviço seja encerrado inesperadamente ou as permissões necessárias sejam revogadas enquanto em execução, as views de sobreposição/aba devem ser removidas e o estado padrão de tempo limite de tela do sistema deve ser restaurado sem exigir reinicialização do aparelho.

- **RNF006 — Persistência dos atalhos (v1.1)**: A configuração dos até 6 atalhos deve ser armazenada apenas no dispositivo, sem envio a serviços externos e sem depender de uma conta do usuário. A leitura e a gravação não devem bloquear a thread principal.
- **RNF007 — Superfície externa de controle (v1.1)**: A activity de **RF022** deve ser o único componente exportado para automação externa, sem interface e sem dados de retorno (**RN006**); nenhum dado de mídia, toque ou configuração do app pode ser exposto por esse caminho.
- **RNF008 — Privacidade em chamadas (v1.2, prospectivo)**: O controle de chamadas deve operar exclusivamente sobre estado e ações de chamada, sem acesso a microfone, captura de áudio, transcrição ou histórico de conversas (**RN008**).

## 8. Critérios de Aceite

- **CA001** (vinculado a **RF001**, **RF002**): Com uma ou mais permissões pendentes, o botão de iniciar serviço permanece bloqueado e exibe claramente a permissão faltante; ao conceder todas as 3 permissões, o início do serviço é liberado em menos de 1 segundo após retorno ao app.
- **CA002** (vinculado a **RF003**, **RF004**, **RF005**): Ao iniciar o serviço com o app de mapas aberto em seguida, a sobreposição em `#B3595959` cobre a tela inteira imediatamente, permite ler as vias/rotas do mapa atrás, impede qualquer clique/arraste no mapa e mantém a tela acesa além do tempo limite configurado no Android.
- **CA003** (vinculado a **RF006**, **RF007**): Tocar na alça de recolhimento remove a sobreposição de tela cheia, permitindo interagir normalmente com o mapa, e exibe a aba flutuante lateral; arrastar a aba flutuante move sua posição vertical na borda; tocar na aba flutuante restaura a sobreposição expandida em ≤ 150 ms.
- **CA004** (vinculado a **RF008**, **RN001**, **RN004**): Um toque simples na área central alterna Play/Pause no player ativo (testado com pelo menos 2 players distintos, como Spotify e YouTube Music), exibindo o ícone correspondente no HUD e emitindo padrões hápticos perceptivelmente distintos entre Play e Pause.
- **CA005** (vinculado a **RF009**, **RN003**, **RN004**, **RN005**): Arrastar o dedo verticalmente a partir de qualquer ponto da área válida altera o volume `STREAM_MUSIC` suavemente sem salto inicial, emite um *tick* por degrau alterado, emite alerta tátil ao chegar em 0% ou 100% e não dispara troca de faixa mesmo se o movimento desviar levemente na horizontal após travar o eixo vertical.
- **CA006** (vinculado a **RF010**, **RN003**, **RN004**): Arrastar horizontalmente por mais de **64 dp** para a direita ou para a esquerda avança ou retrocede exatamente 1 faixa por gesto, emitindo confirmação tátil única e exibindo o HUD correspondente.
- **CA007** (vinculado a **RN002**): Arrastes iniciados a menos de **28 dp** das bordas laterais (fora da alça e da aba flutuante) não disparam troca de faixa nem ajuste de volume.
- **CA008** (vinculado a **RF013**, **RNF005**): Acionar "Parar" na notificação persistente ou no aplicativo remove a sobreposição/aba e encerra a notificação imediatamente.

- **CA009** (vinculado a **RF014**, **RN001**): Com um player em reprodução, acionar "Parar" na notificação ou no aplicativo pausa a faixa atual em até 100 ms, sem travar a remoção da sobreposição, da aba e da notificação; sem sessão ativa, o encerramento ocorre normalmente, sem erro.

- **CA010** (vinculado a **RF015**, **RF013**, **RF014**): O tile inicia e para o serviço sem abrir o app; o rótulo alterna entre "Ativar Sound Control" e "Desativar Sound Control" e o ícone é o do app (`#6750A4` com triângulo de play branco); sem permissões, abre o onboarding com `Toast`; toques com a tela bloqueada não têm efeito; a parada pelo tile pausa a mídia e remove janelas/notificação.

- **CA011** (vinculado a **RF016**): O app usa tema escuro fixo com Material You, inclusive no onboarding; o ícone de launcher é `#6750A4` com triângulo branco; com o app em primeiro plano os ícones da barra de status são brancos, e sobre outros apps o contraste é gerenciado pelo sistema.

- **CA012** (vinculado a **RF017**, **RF011**): O HUD entra com fade + zoom de 300 ms e sai com fade de 150 ms, ambos `ease-in-out`, usando os ícones definidos; nos gestos não relacionados a volume desaparece em 1.000 ms; no volume aparece no primeiro degrau, permanece durante o arraste e some 300 ms após soltar.

- **CA013** (vinculado a **RF018**, **RF006**): Bloquear manualmente a tela com a sobreposição expandida recolhe para a aba sem encerrar o serviço; a aba não aparece na tela de bloqueio e volta na mesma posição ao desbloquear.

- **CA014** (vinculado a **RF019**, **RN002**): Com a sobreposição expandida, o botão no canto superior esquerdo mede ao menos 48 dp × 48 dp, abre a tela inicial e oculta a sobreposição mantendo o serviço ativo e a aba flutuante disponível; o toque não repassa eventos ao app de baixo e não dispara gesto de mídia.
- **CA015** (vinculado a **RF020**, **RF021**, **RN007**, **RNF006**): Com as três permissões concedidas, o checklist é substituído por uma grade 3 × 2 com o botão iniciar/parar visível; os 6 slots podem ser preenchidos pelo seletor de apps instalados e limpos por toque longo com confirmação em modal, persistem após reiniciar o app e, ao tocar em um atalho, o app de destino abre e a sobreposição fica expandida, iniciando o serviço quando necessário e sem encerrá-lo; um app desinstalado faz o slot voltar ao estado vazio, pronto para reatribuição, sem travar o app.
- **CA016** (vinculado a **RF022**, **RN006**, **RNF007**): Uma intent do MacroDroid com a ação de iniciar inicia o serviço e a sobreposição sem abrir o app; com o serviço ativo e a sobreposição recolhida, expande-a; com ela exibida, não altera nada; com a ação de encerrar, o serviço é encerrado e as janelas e a notificação são removidas. Com uma ação desconhecida nada acontece; sem permissões o serviço não inicia; com o serviço já ativo não há duplicação de janelas ou notificação.
- **CA017** (vinculado a **RF023**, **RF014**, **RN003**, **RN004**): Manter o dedo pressionado na área central por pelo menos 500 ms, sem arrastar, exibe o modal de confirmação com pulso háptico e **não** dispara Play/Pause ao soltar. Ao confirmar no modal, a mídia em reprodução é pausada e o serviço é encerrado, com remoção da sobreposição, da aba e da notificação; ao cancelar, nenhum comando de mídia é disparado e a sobreposição permanece ativa.
- **CA018** (vinculado a **RF025** e subitens, **RF026**, **RF027**, **RN008**, **RNF008**, apenas após o gate de **T42**): Com chamadas do Telefone e do WhatsApp, os gestos da sobreposição passam a controlar a chamada; um único toque atende (chamada tocando) ou encerra (chamada ativa) com feedback háptico e visual próprio, e o atendimento ativa viva voz automaticamente. Ao finalizar, os gestos de mídia e o estado anterior de áudio são restaurados, sem captura ou armazenamento de áudio.
- **CA019** (vinculado a **RF024**, **RF016**, **RNF004**): Com a sobreposição expandida, a borda exibe a cor de destaque dinâmica do Android e permanece discreta, sem cobrir a alça de recolhimento nem o botão **Abrir app** nem contrariar o fundo `#B3595959`; ao recolher para a aba flutuante, a borda desaparece e a aba mantém o estilo atual.
- **CA020** (vinculado a **RF020**, **RF021**, **RNF006**): Ao iniciar o app a frio com a grade 3 × 2 exibida, a partir do primeiro frame da tela, todos os slots configurados, com ícone e nome dos apps, devem estar totalmente carregados em até **300 ms**, em todas as execuções medidas no moto g86 5G e no emulador API 34; a grade não carrega ícones de apps fora dos slots salvos.

## 9. Análise de Riscos

| Risco | Probabilidade | Impacto | Mitigação |
| ----- | ------------- | ------- | --------- |
| Mudanças de comportamento ou restrições de serviço em primeiro plano e `SYSTEM_ALERT_WINDOW` no Android 14+, com atenção especial ao Android 16 | Média | Alto | Declarar corretamente o tipo de serviço em primeiro plano exigido pela API 34+, testar em dispositivo físico/emulador com API 34 e 36 desde o início e tratar revogação de permissão em tempo de execução (**RNF005**). |
| Calibração inadequada da sensibilidade de volume (`20 dp`/degrau) ou limiar horizontal (`64 dp`) em carro com trepidação | Alta | Médio | Isolar as constantes de *deadzone*, passo de volume e limiar horizontal em parâmetros bem definidos para ajuste rápido após testes reais dirigindo. |
| Conflito entre a alça/aba flutuante na borda e o gesto de *Voltar* nativo do Android | Média | Médio | Posicionar a alça/aba preferencialmente fora da zona de maior incidência ou aplicar área de exclusão de gesto do sistema pontual apenas sobre o retângulo da aba flutuante, mantendo o restante da borda rejeitado pelo detector (**RN002**). |
| Players específicos ignorarem comandos de sessão quando suspensos há muito tempo em segundo plano | Média | Baixo | Priorizar sessão `PLAYING` e recorrer à sessão mais recente via controle de transporte padrão (**RN001**), validando nos principais apps de mídia instalados no dispositivo pessoal. |
| Opacidade de 70% (`#B3595959`) prejudicar leitura do GPS sob luz solar intensa direta | Média | Médio | Validar visibilidade sob sol forte nos primeiros testes reais no veículo antes de congelar o valor final no build de uso pessoal. |
| Início de FGS a partir do tile da central de controles ser bloqueado por restrições de segundo plano | Média | Médio | Tratar o clique do tile como ação explícita do usuário, validar em API 34 e 36 e manter o fallback de abrir o app quando faltarem permissões. |
| Início do FGS pela activity do MacroDroid ser bloqueado pelas restrições de segundo plano do Android 12+ | Alta | Médio | Documentar a macro com a ação correta, validar em API 34 e 36 e, se necessário, exigir a permissão de depuração/ADB do MacroDroid ou abrir brevemente o app na macro antes de disparar o broadcast (**RF022**). |
| Qualquer aplicativo instalado iniciar ou encerrar o serviço pela activity exportada | Média | Médio | Aceitar somente ações explícitas, sem dados de retorno, manter o gate de **RF002** na inicialização e revisar o manifesto com `lint` (**RN006**, **RNF007**). Risco aceito pelo motorista para uso pessoal por instalação direta. |
| Atendimento programático de chamadas ser bloqueado por permissões ou papéis do sistema | Alta | Alto | Validar `ANSWER_PHONE_CALLS` e eventuais restrições de *default dialer* no gate **T42** antes de implementar **RF025**; manter v1.1 independente dessa funcionalidade. |
| Ações de notificação do WhatsApp para chamadas mudarem ou não existirem | Alta | Alto | Tratar a integração como experimental no gate **T42**, sem prometer compatibilidade em v1.1, e limitar-se a detecção/ações expostas pelo sistema (**RN008**). |
| Ativação automática de viva voz não refletir o estado real do dispositivo | Média | Médio | Validar o estado de áudio após atender em aparelho físico e restaurar o estado anterior ao finalizar, conforme fluxo de §4.7. |

## 10. Não-Objetivos

Ficam explicitamente **fora do escopo** deste produto/versão:

- **Auto-início por Bluetooth** (detecção automática de conexão com o som/multimídia do carro para iniciar ou parar o serviço).
- **Atendimento de chamadas pela sobreposição em v1.0/v1.1**: tratado como v1.2 prospectivo (§2.4) e condicionado ao gate técnico **T42**; não é entregável antes da validação de viabilidade.
- **Tela de configurações e personalização** (sliders de opacidade, escolha de cores, remapeamento de gestos ou ajuste de sensibilidade via interface pelo usuário).
- **Publicação e adequação às políticas da Google Play Store** (app destinado exclusivamente a uso pessoal com instalação direta).
- **Suporte a versões anteriores ao Android 14** (compatibilidade retroativa com API < 34 não será mantida).

## 11. Premissas e Questões em Aberto

### Premissas
- O smartphone pessoal utilizado no carro executa **Android 14 ou superior (API 34+)** e possui motor de vibração funcional para feedback háptico diferenciado.
- O usuário utiliza navegação por gestos do sistema Android e instala o aplicativo diretamente no dispositivo para uso pessoal.
- Os aplicativos de mídia utilizados no veículo implementam corretamente a API padrão de sessões de mídia do Android.

### Questões em Aberto
- **Posicionamento padrão da alça/aba flutuante**: definir após o primeiro teste em suporte veicular se a borda direita ou esquerda é mais ergonômica como posição inicial padrão.
- **Calibração fina em campo**: confirmar em uso real no carro se **20 dp** por degrau de volume, **16 dp** de *deadzone* e **64 dp** de limiar horizontal oferecem o melhor equilíbrio entre conforto e prevenção de toques acidentais por trepidação.
- **Legibilidade diurna de `#B3595959`**: validar em condução sob sol direto se `hsla(0, 0%, 35%, 70%)` mantém contraste suficiente do mapa ao fundo ou se o valor fixo no código precisará de pequeno ajuste de alfa.
- **Disparo do MacroDroid em segundo plano (v1.1)**: confirmar em API 34 e 36 se a activity iniciada pelo MacroDroid consegue iniciar o FGS sem restrição, ou se a macro precisa abrir o app ou usar a permissão de depuração do MacroDroid (**RF022**).
- **Atendimento de chamadas do WhatsApp (v1.2)**: confirmar no gate **T42** se as ações da notificação de chamada permitem atender e encerrar de forma estável, e o que fazer caso não permitam (**RN008**).
- **Estado do áudio após a chamada (v1.2)**: definir se o viva voz deve retornar ao estado anterior ao atendimento e como detectar o fim da chamada no Telefone e no WhatsApp.
