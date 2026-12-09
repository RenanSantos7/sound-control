# BR frontmatter schema

The frontmatter of `.agents/bug-reports/BR<n>.md` is the machine-readable state of a report. The body holds the investigation. Keep the two in sync: a fact that changes state belongs in the frontmatter, not only in prose.

## Fields

| Field          | Type            | Required | Values / format                                              | How to fill |
| -------------- | --------------- | -------- | ------------------------------------------------------------ | ----------- |
| `createdAt`    | timestamp       | yes      | ISO 8601 with offset                                         | Report time. Immutable. |
| `updatedAt`    | timestamp       | yes      | ISO 8601 with offset                                         | Real clock, on every change to the file. |
| `solvedAt`     | timestamp, null | yes      | ISO 8601 with offset                                         | `null` while open. This is the only "solved" flag. |
| `resolvedAs`   | enum, null      | yes      | `fixed`, `not-a-bug`, `duplicate`, `wontfix`                 | `null` until the outcome is decided. |
| `fixCommit`    | string, null    | no       | short sha                                                    | Only when `resolvedAs: fixed`. |
| `fixedIn`      | string, null    | no       | app version, e.g. `v1.2`                                     | Release that carries the fix, when known. |
| `severity`     | enum, null      | yes      | `low`, `medium`, `high`, `critical`                          | `null` = not triaged. A proposal until the user confirms. |
| `component`    | enum, null      | yes      | `main`, `service`, `overlay`, `gesture`, `media`, `feedback`, `quicksettings`, `shortcut`, `macro`, `call` | Mirrors the packages under `app/src/main/java/com/renansantos7/soundcontrol/`. |
| `requirements` | list of ids     | yes      | `[RN002, RF006]`                                             | RF/RN from `docs/PRD.md`. Empty list means the requirement is silent. |
| `device`       | string, null    | no       | marketing name + model                                       | Only from the user or the log. |
| `apiLevel`     | integer, null   | no       | e.g. `34`, `36`, `37`                                        | API level of the device. The validation matrix is 34 (min) and 36 (target). |
| `appVersion`   | string, null    | no       | `versionName`                                                | Build under which the bug was seen. |

## Rules

- **No derived values.** Do not store the Android version when `apiLevel` is present, and do not store a `solved` boolean when `solvedAt` exists. Two fields for one fact diverge.
- **`null` means "not evaluated yet".** It does not mean "does not apply". If a field is genuinely inapplicable, say so in the body instead.
- **Timestamps always carry the offset.** `2026-12-09T18:26:56-03:00`, not `2026-12-09T18:26:56`. Ordering across machines depends on it.
- **Unknown is reported as unknown.** An empty field plus an entry in "Perguntas em aberto" is honest; a guessed value is not.

## Queries

| Question | Rule |
| -------- | ---- |
| Which reports are open? | `solvedAt` is `null` |
| What was never triaged? | `severity` is `null` |
| What changed in a release? | `fixedIn` equals the version |
| Which issues touch a requirement? | `requirements` contains the RF/RN |
| Which issues affect a package? | `component` equals the package |

## Hypothesis states (body, §7)

Each hypothesis carries two independent columns:

- **Confiança**: `baixa`, `média`, `alta` — how likely it is, when still open.
- **Estado**: `aberta`, `confirmada`, `refutada`.

Confidence says nothing about whether the hypothesis was already checked. A hypothesis refuted by code is `refutada` with the `file:line` that proves it; keeping it listed as merely "low confidence" makes the next reader redo the check.
