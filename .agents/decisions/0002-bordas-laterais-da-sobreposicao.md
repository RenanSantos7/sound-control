# 0002 — Bordas laterais da sobreposição não aparecem no moto g86 5G

- Data: 2026-12-20
- Status: implementada (4 dp); verificação visual com a película pendente

## Problema

No moto g86 5G, com a sobreposição expandida, a borda da sobreposição não aparece nas laterais da tela física. Nas capturas feitas pelo ADB, a borda aparece.

## Investigação

- A janela da sobreposição ocupa a largura total da tela (1220 px) e a borda é desenhada dentro dos limites da view. Hipótese de largura maior que a tela descartada.
- A borda tem 2 dp, cerca de 5 px neste aparelho (450 dpi). Capturas do ADB confirmam a borda nas laterais (x=0 a 4 e x=1215 a 1219), com a cor de destaque.
- O sistema reporta resolução real e resolução do app iguais (1220 × 2712), sem escala forçada nem overscan. Hipótese de interface desenhada menor que a tela física descartada.
- Causa confirmada pelo usuário: a película do aparelho tem uma moldura preta nas bordas, que cobre a borda de 2 dp. A captura do ADB não inclui essa moldura, por isso a borda aparece nela e não na tela física.

## Decisão

Aumentar a espessura da borda da sobreposição expandida, para que ela sobreviva a uma moldura de película comum. A espessura é uma constante isolada para calibração.

- Valor final: 4 dp. Medido no G86: 11 px por lado (450 dpi), contra 5 px antes.
- Manter a borda na cor de destaque do Android e fora da alça de recolher e do botão Abrir app.

## Consequências e verificação

- Após a implementação, verificar no moto g86 5G com a película instalada, em tema escuro com cor dinâmica, nas quatro bordas, conforme RF024 e CA019.
- Verificar que a alça de recolher e o botão Abrir app continuam acessíveis.

## Pendências fora desta decisão

- A borda ainda começa abaixo da barra de status e termina acima da barra de navegação, porque a janela respeita esses insets. Não foi tratado nesta decisão.
