# 0001 — Grade de atalhos demora cerca de 1 s para preencher

- Data: 2026-12-20
- Status: corrigida (T47); medição no emulador API 34 pendente (T48)

## Problema

Ao iniciar o aplicativo, a grade de atalhos (3 × 2) demora cerca de 1 segundo para ser preenchida.

## Diagnóstico preliminar (hipótese, não confirmada)

- Em `MainActivity.kt`, o `LaunchedEffect` que carrega os apps só dispara depois que `checklist.allGranted` é verdadeiro. Até lá, a grade fica vazia.
- `InstalledAppsProvider.launchable()` (`shortcut/InstalledApps.kt`) consulta o `PackageManager` duas vezes e chama `loadLabel` e `loadIcon` para todos os apps instalados, mesmo que a grade use apenas os 6 slots salvos.
- O custo provável está em carregar ícones de todos os apps. A suspeita é de que esse trabalho domine o tempo de inicialização.

## Decisão

1. Confirmar a causa antes de alterar o código, medindo o tempo de `launchable()` e de `loadClearingMissing` com logs e, se necessário, `Trace`.
2. Direção de correção a avaliar depois da confirmação:
   - carregar na grade somente os pacotes dos slots salvos;
   - carregar a lista completa apenas ao abrir o seletor (`AppPickerDialog`);
   - carregar ícones de forma preguiçosa ou com cache em memória.
3. Verificar o resultado no aparelho e no emulador, comparando o tempo até a grade estar preenchida antes e depois.

## Critério de aceite sugerido

Atender ao CA020 do PRD (v1.9): a grade totalmente carregada em até 300 ms a partir do primeiro frame da tela, com medição registrada antes e depois da correção.

## Resultado da correção (moto g86 5G)

Medidas de 3 inicializações a frio, com logs temporários removidos depois:

| Execução | Início do efeito até ícones carregados |
|:---:|:---:|
| 1 | 40 ms |
| 2 | 110 ms |
| 3 | 90 ms |

Entre `onCreate` e o início do efeito há cerca de 150 a 540 ms, na abertura da activity e na primeira composição. Essa etapa não é da grade e está fora do CA020, que mede a partir do primeiro frame.

Medição no emulador API 34 e antes/depois da correção pendentes (T48).
