# Contributing

Read [CLAUDE.md](CLAUDE.md) and [docs/05-ENGINEERING-STANDARDS.md](docs/05-ENGINEERING-STANDARDS.md) first. They win over this file.

## Branches
- `main` is protected ([docs/BRANCH-PROTECTION.md](docs/BRANCH-PROTECTION.md)). No direct pushes.
- Branch names: `feat/RIT-nnn-short-desc`, `fix/RIT-nnn-short-desc`, `chore/RIT-nnn-short-desc`.

## Commits
[Conventional Commits](https://www.conventionalcommits.org/): `type(scope): summary`, e.g. `feat(core-data): add TvConnection contract (RIT-010)`.
No AI co-author or "generated with" trailers (D-029).
Types: `feat`, `fix`, `chore`, `docs`, `test`, `refactor`, `build`, `ci`.

## Pull requests
- One concern per PR, ≤400 changed lines (CTO may approve more).
- Fill in the PR template, including the HANDOFF block.
- Strict order: build → code review → fix → build → test. Every new push dismisses approvals.
- Merge needs 1 human approval + green `build` and `tests` checks (gate G6). Squash or rebase only (linear history).

## Secrets
Never commit keys, keystores, `local.properties` or `.env`. Signing material lives only in CI secrets.
