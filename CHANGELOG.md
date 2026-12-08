# Changelog

Todas as mudanças relevantes do projeto são registradas neste arquivo.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o versionamento segue o [Semantic Versioning](https://semver.org/lang/pt-BR/). As versões do produto são independentes das versões do [PRD](docs/PRD.md); consulte também o [ROADMAP](ROADMAP.md).

## [Não lançado]

### Adicionado

- Pipeline de release acionado por tags `v*`, com testes unitários, build do APK de release e publicação na GitHub Release.
- Planejamento das versões v1.1 e v1.2 no PRD, no plano e no roadmap.

### Alterado

- PRD marcado como aprovado (versão 1.5).

## [1.0.0] - 2026-12-08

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

### Notas

- `applicationId`: `com.renansantos7.soundcontrol`.
- Requer Android 14+ (API 34), com `targetSdk` 36.
