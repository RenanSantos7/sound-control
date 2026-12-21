# Changelog

Todas as mudanças relevantes do projeto são registradas neste arquivo.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o versionamento segue o [Semantic Versioning](https://semver.org/lang/pt-BR/). As versões do produto são independentes das versões do [PRD](docs/PRD.md); consulte também o [ROADMAP](ROADMAP.md).

## \[1.1.1] - 2026-12-20

### Corrigido

- A grade de atalhos passou a carregar apenas os apps dos slots salvos, e a lista completa só é lida ao abrir o seletor; os ícones são carregados sob demanda. Com isso, a grade fica totalmente carregada em até 300 ms a partir do primeiro frame da tela no moto g86 5G (CA020).

## \[1.1.0] - 2026-12-13

### Adicionado

- Botão **Abrir app** no canto superior esquerdo da sobreposição: oculta a sobreposição, mantém o serviço e a aba e abre o app.
- **Toque longo** na área de gestos (500 ms) abre confirmação para encerrar o serviço, pausando a mídia; cancelar não dispara comandos.
- Borda da sobreposição expandida na cor de destaque do Android (Material You).
- Grade **3 × 2** de atalhos na tela inicial, substituindo o checklist após todas as permissões, com seletor de apps instalados, persistência local e remoção por toque longo com confirmação.
- Abertura de atalho que expande a sobreposição, inicia o serviço quando necessário e nunca o encerra.
- Controle do serviço pelo MacroDroid ou automação similar, por uma activity exportada sem interface que aceita as ações de iniciar e encerrar.

### Corrigido

- O seletor de apps passou a listar os apps instalados, declarando a consulta de apps lançáveis exigida pelo Android 11+.
- O seletor deixou de listar o próprio app, Configurações, câmeras, Google Drive, e-mail e o SIM Toolkit.

## \[1.0.0] - 2026-12-08

### Adicionado

- Onboarding com checklist das três permissões obrigatórias e bloqueio do início do serviço enquanto alguma estiver pendente.
- Serviço em primeiro plano com notificação persistente e ação **Parar**.
- Sobreposição translúcida `TYPE_APPLICATION_OVERLAY` com bloqueio de repasse de toques e `FLAG_KEEP_SCREEN_ON` apenas no estado expandido.
- Aba flutuante lateral arrastável para recolher e reabrir a sobreposição.
- Gestos de toque simples (Play/Pause), deslize horizontal (Próxima/Anterior) e deslize vertical (volume relativo), com rejeição de bordas, *deadzone* e trava de eixo.
- Seleção de sessão de mídia conforme RN001 e pausa automática ao encerrar o serviço.
- Feedback háptico diferenciado por evento e HUD central efêmero com ícones Font Awesome.
- Tile na central de controles rápidos para iniciar e parar o serviço.
- Tema escuro fixo com Material You e ícone de launcher `#6750A4`.
- Recolhimento automático para a aba ao bloquear manualmente a tela.
- APK de release assinado para instalação direta (sem Play Store).
- Documentação de instalação, validação manual e licença AGPL-3.0.
