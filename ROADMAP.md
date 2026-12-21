# Roadmap — Sound Control

Este roadmap reflete as versões de produto definidas no [PRD](docs/PRD.md) (§2.4). O plano técnico está em [.agents/PLAN.md](.agents/PLAN.md) e as tarefas executáveis em [.agents/TASKS.md](.agents/TASKS.md). O histórico de mudanças fica no [CHANGELOG](CHANGELOG.md).

**Legenda:** ✅ concluído · 🚧 em validação · 📋 planejado · 🔬 prospectivo (sujeito a gate técnico)

## v1.0 — Base

**Status:** 🚧 em validação final. Recursos implementados na tag `v1.0.0`; roteiro manual estacionário (T32) e entrega final (T33) pendentes.

- [x] Onboarding com checklist das três permissões e bloqueio do início do serviço.
- [x] Serviço em primeiro plano com notificação persistente e ação Parar.
- [x] Sobreposição translúcida com bloqueio de toques e tela ativa apenas expandida.
- [x] Aba flutuante lateral arrastável e reabertura da sobreposição.
- [x] Gestos de Play/Pause, faixa e volume com bordas, *deadzone* e trava de eixo.
- [x] Seleção de sessão de mídia, comandos e pausa automática ao encerrar.
- [x] Feedback háptico diferenciado e HUD efêmero.
- [x] Tile da central de controles rápidos.
- [x] Tema escuro com Material You, ícone do app e recolhimento ao bloquear a tela.
- [ ] Validação manual estacionária completa (CA001–CA013).
- [ ] Entrega final do APK com limitações documentadas.

## v1.1 — Abrir app, toque longo, atalhos e MacroDroid

**Status:** 🚧 em validação final. Recursos implementados na tag `v1.1.0`, com correção do carregamento da grade na tag `v1.1.1`; roteiro manual estacionário (T41) pendente: API 36, aparelho físico com players e app de navegação, borda visual, persistência após reinício, atalhos com serviço ativo e inativo e restrição de segundo plano do MacroDroid.

- [x] Botão **Abrir app** no canto superior esquerdo da sobreposição, com alvo mínimo de 48 × 48 dp; oculta a sobreposição, mantém serviço e aba e abre o app.
- [x] Gesto de **toque longo** na sobreposição exibe modal de confirmação e, se confirmado, encerra o serviço pausando a mídia e removendo janelas e notificação; sem confirmação, nada é disparado.
- [x] Borda da sobreposição expandida na cor de destaque do Android (Material You), ausente no estado recolhido.
- [x] Grade fixa **3 × 2** com 6 atalhos de aplicativos na tela inicial, exibida apenas com as três permissões concedidas e mantendo o botão iniciar/parar.
- [x] Seletor interno de apps instalados com persistência local, preenchimento por toque e remoção por toque longo com confirmação.
- [x] Abertura do app de destino pelo atalho e expansão da sobreposição, iniciando o serviço quando necessário e sem encerrá-lo; app desinstalado volta o slot ao estado vazio.
- [x] Disparo da inicialização e do encerramento do serviço pelo MacroDroid (ou similar) via activity exportada sem interface e sem token, com ação explícita, gate de permissões na inicialização e idempotência.
- [x] Testes unitários e instrumentados das novas regras (botão **Abrir app**, atalhos, toque longo e borda).
- [ ] Validação manual estacionária completa (T41).

## v1.2 — Chamadas na sobreposição

**Status:** 🔬 prospectivo. Só inicia após o gate técnico T42; não há compromisso de compatibilidade antes da validação.

- [ ] Gate de viabilidade para atender/encerrar chamadas do Telefone e do WhatsApp.
- [ ] Gestos da sobreposição alternam temporariamente para controle de chamada enquanto houver chamada recebida ou ativa.
- [ ] Atender e encerrar com um único toque, com feedback háptico e visual próprio.
- [ ] Viva voz automático ao atender.
- [ ] Compatibilidade com chamadas do Telefone e do WhatsApp.
- [ ] Restauração dos gestos de mídia e do estado de áudio ao finalizar.
- [ ] Testes e validação em ambiente controlado, sem captura ou armazenamento de áudio.
- [ ] Colocar apps de música e de mapas à frente dos demais na lista de apps da grade.
- [ ] Campo de pesquisa na lista de apps da grade.

## Fora de escopo

Os itens abaixo estão explicitamente fora do escopo atual, conforme o [PRD](docs/PRD.md) (§10):

- Auto-início por Bluetooth ao conectar ao multimídia do carro.
- Tela de configurações e personalização de gestos, cores, opacidade ou sensibilidade.
- Compatibilidade com versões anteriores ao Android 14 (API < 34).
- Publicação e adequação às políticas da Google Play Store.
