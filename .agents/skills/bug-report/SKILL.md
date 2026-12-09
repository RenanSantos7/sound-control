---
name: bug-report
description: Tracks bugs recorded in .agents/bug-reports/BR*.md — validates the frontmatter, investigates each hypothesis against the codebase, proposes fixes with trade-offs, closes the record and keeps .agents/TASKS.md in sync. Use when the user reports a bug or mentions a BR id ("investigar BR2", "abrir bug report", "encerrar BR1", "quais bugs estão abertos").
---

# Bug Report

One bug per file. The frontmatter is the machine-readable state; the body is the investigation log. The file is never deleted: a closed record is the history that keeps the same bug from being rediscovered and re-investigated.

Read `references/schema.md` before writing into a BR, and start new reports from `resources/template.md`.

## 1. Invariants

- **The file name is the id.** `BR1.md` is BR1; there is no `id` field.
- **Gap is allowed, contradiction is not.** Leave a field `null` and list what is missing. Never keep two conflicting values for the same fact, and never infer device, environment or reproduction data.
- **`updatedAt` moves whenever the file changes.** Read the real clock, never estimate:
  - Windows: `Get-Date -Format "yyyy-MM-ddTHH:mm:sszzz"`
  - POSIX: `date +%Y-%m-%dT%H:%M:%S%:z`
- **Propose, do not implement.** Changing the code needs an explicit decision from the user. The only files this skill edits on its own are the BR file and `.agents/TASKS.md` (§5).
- **Never decide requirements.** `docs/PRD.md` and `AGENTS.md` record product decisions owned by the user; draft the change and ask before writing it.
- **Reference sections by name**, not by number: numbers shift when a section is inserted. Keep the existing numbering as a reading aid only.

## 2. Workflow A — intake (new or reopened report)

1. **Locate or create the file.** For a new report, take the next free number in `.agents/bug-reports/` and copy `resources/template.md`. Record what the user said **verbatim** in §1 before interpreting it.
2. **Normalize the frontmatter.** Derive only what the repository proves: `component` from the affected package, `requirements` by searching the PRD for the behavior. Everything that depends on the device stays `null` until answered. Mark `severity` as a proposal, not a fact.
3. **Investigate statically.** For each hypothesis, find `file:line` evidence and set its state to `aberta`, `confirmada` or `refutada`. A hypothesis refuted by code leaves the table and becomes an "eliminado por evidência" note — it must not stay listed as pending.
4. **Ask once.** Group every question only the user can answer (frequency, exact visual effect, whether it reproduces) into a single round at the end of the turn. Do not interview across multiple turns.
5. **Anchor the expectation.** §4 must cite the RF/RN that governs the behavior. If the requirement is silent, say so explicitly — that silence is a product decision, not a bug, and belongs in §8.
6. **Turn dead expectations into options.** §8 lists options with trade-offs, always including "accept as a system limitation and document" when viable, and explicitly recording the ones eliminated by evidence.
7. **Create the task** in `.agents/TASKS.md` (§5) when the solution is approved by the user.
8. **Report back** with the leading hypothesis, what information is missing, and the decision that blocks progress.

## 3. Workflow B — closing a report

Close only with evidence of the outcome.

1. **Establish the outcome** — a fix commit, or a justification for `not-a-bug`/`wontfix`.
2. **Fill §10 Resolução**: confirmed root cause, hypotheses confirmed or discarded, chosen option, commit, affected requirements.
3. **Update the frontmatter**: `solvedAt`, `resolvedAs`, `fixCommit`, `fixedIn`, `updatedAt`.
4. **Apply the gate for that outcome**:
   - `fixed` — include a test that fails before the change; `gradlew.bat testDebugUnitTest` and `gradlew.bat assembleDebug` must pass; update `docs/PRD.md` and `AGENTS.md` when the behavior or a requirement changed.
   - `not-a-bug` / `wontfix` — record the reason and write the expected behavior into the PRD, so the same report does not return.
   - `duplicate` — point to the original BR instead of rewriting the analysis.
5. **Close the task** in `.agents/TASKS.md` (§5).
6. **Commit** in the repository format: `docs: :memo: close BR1 ...` for the record, `fix: :adhesive_bandage: ...` for the code.

## 4. Workflow C — status and queries

Open reports are the ones with `solvedAt: null`; there is no separate `solved` flag. Answer progress questions from the frontmatter alone, and open the body only when the answer needs its content. `severity: null` means **not triaged** — report it that way instead of assuming a priority.

## 5. `.agents/TASKS.md` sync

Each BR owns one task line, in the style of the surrounding entries:

```md
- [ ] **T<n> — <título>**. <descrição>. Critério: <RF/RN>. Depende de <ids>. Origem: BR<n>.
```

- **Id**: the next free `T<nn>`, continuing the existing sequence. Never renumber existing tasks.
- **Placement**: under the phase whose version scope matches the fix. If none matches, append a new `## Fase <n> — Correções` section at the end, before `## Fora de escopo`.
- **On intake**: create the line unchecked, with the criterion taken from the BR expectation and the origin pointing to the BR.
- **On conclusion**: check the box and append `Resultado:` with the commit and the evidence, mirroring the style of the existing closed tasks.
- **Dependencies**: update the `## Dependências entre fases` paragraph when the new task has dependencies.

## 6. Language

- `SKILL.md` and `references/` are tooling: English.
- Bug reports and PRD changes: Portuguese, matching `docs/PRD.md`.
