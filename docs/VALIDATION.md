# Roteiro de validação estacionária

Use este roteiro no aparelho físico, parado, com dois players compatíveis (por exemplo, YouTube Music e Spotify) e um app de navegação em segundo plano. Não declare reconhecimento em condução como validado sem protocolo controlado.

## Preparação

- Instalar o APK de debug conforme `docs/INSTALL.md`.
- Conceder as três permissões pelo onboarding: sobreposição, notificações do app e acesso a notificações.
- Confirmar que o checklist mostra as três permissões como Concedida e que o botão Iniciar serviço está habilitado.

## Checklist por critério de aceite

- [ ] **CA001**: com uma permissão pendente, Iniciar serviço permanece desabilitado; após conceder todas, o botão é liberado em menos de 1 segundo ao retornar ao app.
- [ ] **CA002**: com o mapa aberto, a sobreposição `#B3595959` cobre a tela imediatamente; rotas continuam legíveis; nenhum toque ou arraste chega ao mapa; a tela permanece ligada além do timeout do sistema.
- [ ] **CA003**: tocar na alça recolhe para a aba lateral; arrastar a aba reposiciona verticalmente; tocar na aba reabre em até 150 ms (conferir `overlay reopened in ... ms` no logcat).
- [ ] **CA004**: com dois players instalados, um toque alterna Play/Pause no player selecionado, com HUD e padrões hápticos distintos (1 pulso para Play, 2 para Pause).
- [ ] **CA005**: arraste vertical altera `STREAM_MUSIC` sem salto inicial, com um tick por degrau e pulso mais forte nos limites 0% e 100%; nenhuma faixa é trocada após a trava vertical.
- [ ] **CA006**: arraste horizontal de mais de 64 dp troca exatamente uma faixa, com confirmação háptica única e HUD correspondente, mesmo que o dedo continue deslizando.
- [ ] **CA007**: gestos iniciados a menos de 28 dp das bordas laterais não trocam faixa nem alteram volume (fora da alça e da aba).
- [ ] **CA008**: parar pela notificação ou pelo app remove sobreposição/aba e encerra a notificação imediatamente.
- [ ] **CA009**: com um player em reprodução, parar o serviço pausa a faixa em até 100 ms, sem travar a remoção das janelas; sem sessão ativa, o encerramento ocorre sem erro.
- [ ] **CA010**: o tile inicia/para sem abrir o app; rótulo "Ativar Sound Control"/"Desativar Sound Control" e ícones `play`/`pause`; sem permissões abre o onboarding com `Toast`; com a tela bloqueada não tem efeito; a parada pausa a mídia.
- [ ] **CA011**: tema escuro fixo com Material You no onboarding e nas telas; ícone de launcher `#6750A4` com triângulo branco; ícones brancos na barra de status com o app em primeiro plano e contraste gerenciado pelo sistema sobre outros apps.
- [ ] **CA012**: HUD entra com fade + zoom de 300 ms e sai com fade de 150 ms em `ease-in-out`; nos gestos gerais some em 1.000 ms; no volume aparece no primeiro degrau, permanece durante o arraste e some 300 ms após soltar.
- [ ] **CA013**: bloquear manualmente a tela com a sobreposição expandida recolhe para a aba sem encerrar o serviço; a aba não aparece na tela de bloqueio e volta na mesma posição ao desbloquear.

## Verificações adicionais

- [ ] Revogar `SYSTEM_ALERT_WINDOW` com o serviço ativo: janelas removidas e timeout de tela restaurado em até 2 segundos, sem reiniciar o aparelho.
- [ ] Medir latência entre gesto e háptica/comando com trace ou logcat; meta ≤ 100 ms.
- [ ] Verificar que o tile reflete o estado do serviço após iniciar/parar pelo app, pela notificação e pelo próprio tile.
- [ ] Rodar por 120 minutos alternando expandido/recolhido e inspecionar memória e estabilidade do serviço.

## Evidências

Registre aqui data, aparelho, Android, players usados, resultados e logs de cada item acima antes de marcar as tarefas T32/T33 como concluídas.
