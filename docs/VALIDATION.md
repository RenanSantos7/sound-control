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

## Verificações adicionais

- [ ] Revogar `SYSTEM_ALERT_WINDOW` com o serviço ativo: janelas removidas e timeout de tela restaurado em até 2 segundos, sem reiniciar o aparelho.
- [ ] Medir latência entre gesto e háptica/comando com trace ou logcat; meta ≤ 100 ms.
- [ ] Rodar por 120 minutos alternando expandido/recolhido e inspecionar memória e estabilidade do serviço.

## Evidências

Registre aqui data, aparelho, Android, players usados, resultados e logs de cada item acima antes de marcar as tarefas T22/T23 como concluídas.
