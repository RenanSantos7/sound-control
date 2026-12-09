---
createdAt: 2026-12-09T17:45:33-03:00
updatedAt: 2026-12-09T18:39:00-03:00
solvedAt: null        # null = aberto; preencher ao resolver
resolvedAs: null      # null = não decidido | fixed | not-a-bug | duplicate | wontfix
fixCommit: null       # sha curto; só quando fixed
fixedIn: null         # versão do app que carrega a correção
severity: null        # null = não triado | low | medium | high | critical
component: overlay
requirements: 
    - RN002
    - RF006
    - RF007
    - RF019
device: Moto G86 5G (XT2527-1)
apiLevel: 37
appVersion: 0.1
---

# Gesto de voltar ativado com a sobreposição expandida

## 1. Resumo

Com a sobreposição expandida, o gesto de voltar do sistema foi acionado acidentalmente e o app exibido por baixo da sobreposição foi trocado.

## 2. Ambiente

| Campo | Valor |
| --- | --- |
| App em uso por baixo | Youtube Music |
| Estado da sobreposição | expandida |

## 3. Passos para reproduzir (parcial)

1. Abrir um app e iniciar o serviço, deixando a sobreposição expandida por cima.
2. Fazer o gesto de voltar (swipe a partir da borda lateral esquerda) sobre a sobreposição.
3. O app por baixo é trocado.

## 4. Esperado vs. observado

### 4.1 Esperado

Com a sobreposição ativada, toques iniciados na zona reservada aos gestos do sistema (`systemGestureInsets` + 28 dp de margem de segurança) são ignorados pelo detector da sobreposição (RN002). CA007 cobre explicitamente que arrastes iniciados a menos de 28 dp das bordas não disparam troca de faixa nem ajuste de volume. O comportamento esperado do gesto de voltar *em si* não está especificado: o PRD (§riscos) já reconhece o conflito entre alça/aba e o gesto de *Voltar* nativo do Android.

### 4.2 Observado

O gesto de voltar foi executado, apesar da sobreposição cobrir a tela e bloquear toques no app subjacente.

## 5. Evidências

Nada anexado. Recomendado: gravação de tela com toques visíveis (`pointer location`), trecho de `logcat` e captura dos valores de `systemGestureInsets` no momento do gesto.

## 6. Impressões iniciais (não validadas)

- "Zona morta" foi usado no relato original para se referir à **zona de rejeição de borda da RN002** (`systemGestureInsets` + 28 dp).
- A hipótese de "remover a zona morta" não foi avaliada e **conflita com a RN002**, que é requisito de produto. Remover a zona de rejeição faria a sobreposição disputar a borda com a navegação do sistema em qualquer posição, não apenas sobre a alça/aba.

## 7. Hipóteses

| ID | Hipótese | Confiança | Como validar |
| --- | --- | --- | --- |
| H1 | O `ACTION_DOWN` ocorreu dentro da zona de rejeição e a sobreposição não consumiu o evento, deixando o sistema de navegação executar o *Voltar* | baixa | Comparar coordenada do toque com a zona calculada; verificar `onTouchEvent`/`onInterceptTouchEvent` na janela overlay |
| H2 | A sobreposição consumiu o evento, mas a janela `TYPE_APPLICATION_OVERLAY` não impede o gesto de sistema por swipe de borda, que tem precedência | média | Testar com consumo forçado de todos os eventos e observar se o *Voltar* ainda dispara |
| H3 | O toque partiu sobre a alça, a aba flutuante ou o botão **Abrir app**, que são exceções explícitas à RN002 | baixa | Reproduzir com os três elementos desabilitados/movidos |
| H4 | A troca de app observada é efeito do *Voltar* no app de navegação (ele saiu do primeiro plano para o app anterior) e não um toque entregue ao app subjacente | alta | Reproduzir e verificar o histórico de apps |

H1, H2 e H3 não são mutuamente exclusivas.

## 8. Opções de correção e trade-offs

Nenhuma opção foi escolhida. Ajustar a RN002 sem medir antes tende a degradar a convivência com os gestos do sistema.

**Escopo.** O relato ocorre com a sobreposição **expandida**, em tela cheia; alça e aba flutuante não estão visíveis nesse estado. Mitigações sobre esses elementos pertencem ao cenário de sobreposição recolhida e não a este relato.

1. **Aceitar como limitação do sistema e documentar** — o *Voltar* é gesto do sistema e a janela overlay não é focável (`ExpandedOverlayView.kt:92`), então a ação recai sobre o app de baixo. Exige decidir em §4.1 qual é o comportamento esperado; desfecho provável é `resolvedAs: not-a-bug`. Custo: permanece um caminho não intencional para interagir com o app de baixo enquanto a sobreposição cobre a tela.
2. **Área de exclusão de gesto na janela expandida** — a API de exclusão tem limite por borda (~200 dp) e não cobre a altura da tela; além disso não há garantia de que seja honrada em janelas overlay, o que exige spike em API 34 e API 36. Serviria para regiões pontuais, não para o cenário relatado.
3. **Especificar o comportamento do *Voltar* e alterar a RN002** — só se a decisão de produto for bloquear o gesto; exige atualização do requisito, do PRD e dos testes (CA007).

**Eliminado por evidência.** "Garantir consumo total de eventos" descreve a implementação atual: o `blocker` retorna `true` e consome todos os toques (`ExpandedOverlayView.kt:29-33`), e o interpretador apenas os descarta (`GestureInterpreter.kt:30`).

## 9. Perguntas em aberto

- O que exatamente mudou: o app de baixo voltou para o anterior, foi para a tela inicial, ou o app subjacente mudou de tela internamente?
- O swipe partiu da borda ou do meio da tela? Passou por cima da alça/aba?
- Ocorreu uma única vez ou é reprodutível?

## 10. Resolução

Em aberto. Preencher ao concluir: causa raiz confirmada, hipótese descartada, commit da correção e requisito afetado. Só então preencher `solvedAt`, definir `resolvedAs` e atualizar `updatedAt`.
