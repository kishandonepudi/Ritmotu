# Team Charter — Ritmotu Agentic IT Team

**Owner:** CEO · **Maintainer:** CTO · **Applies to:** every human and AI agent

## 1. Operating model
Ritmotu runs as a **hybrid team**. Every role has a **human owner** who is accountable for it and an **AI agent** that does the work, defined in `.claude/agents/<name>.md`.
One human may own several roles at first, but a person may never approve their own work at a gate.

```
                           ┌──────────────┐
                           │   CEO (you)  │  vision · budget · final go/no-go
                           └──────┬───────┘
          ┌───────────────┬───────┴────────┬──────────────────┐
   ┌──────▼──────┐ ┌──────▼──────┐ ┌───────▼───────┐ ┌────────▼────────┐
   │ CTO /       │ │ Product     │ │ Brand &       │ │ Legal &         │
   │ Architect   │ │ Manager     │ │ UX Design     │ │ Compliance      │
   └──────┬──────┘ └─────────────┘ └───────────────┘ └─────────────────┘
   ┌──────┼───────────────┬──────────────┬──────────────┬──────────────┐
┌──▼───┐┌─▼────────┐┌─────▼─────┐┌───────▼─────┐┌───────▼──────┐┌──────▼─────┐
│Android││Protocol ││ QA &      ││ Security    ││ Release &    ││ Docs &     │
│Engineer││Engineer ││ Test      ││ Engineer    ││ DevOps       ││ Growth     │
└──────┘└──────────┘└───────────┘└─────────────┘└──────────────┘└────────────┘
```

## 2. Roster
| # | Role | Agent file | Mission | Owns |
|---|---|---|---|---|
| 1 | **CEO** | — (human only) | Set direction, approve gates | CEO brief, final go/no-go, budget |
| 2 | **CTO / Architect** | `cto-architect` | Make technical decisions and split the work | Architecture, ADRs, engineering standards, ticket breakdown |
| 3 | **Product Manager** | `product-manager` | Turn the vision into testable requirements | Product spec, backlog, acceptance criteria |
| 4 | **Brand & UX Designer** | `brand-ux-designer` | Make Ritmotu look and feel like one brand | Brand guide, design tokens, Compose theme, icons, store art |
| 5 | **Android Engineer** | `android-engineer` | Build the app | `app/`, `feature-*`, `core-ui` modules |
| 6 | **Protocol Engineer** | `protocol-engineer` | Make TV connections reliable | `core-protocol-*`, `core-discovery` modules |
| 7 | **QA & Test Engineer** | `qa-engineer` | Prove that it works | Test plans, device matrix, regression suites |
| 8 | **Security Engineer** | `security-engineer` | Keep users and keys safe | Threat model, security reviews, dependency audits |
| 9 | **Legal & Compliance** | `legal-compliance` | Keep us lawful and within store policy | Legal guide, privacy policy, Data Safety form, notices |
| 10 | **Release & DevOps** | `release-devops` | Ship repeatably | CI/CD, signing pipeline, Play tracks, versioning |
| 11 | **Docs & Growth** | `docs-growth` | Explain the app and help people find it | README, help center, store listing copy, changelog |

## 3. RACI (R = Responsible, A = Accountable, C = Consulted, I = Informed)
| Activity | CEO | CTO | PM | Brand | Android | Protocol | QA | Security | Legal | Release | Docs |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Vision / scope | **A** | C | R | C | I | I | I | I | C | I | I |
| Requirements | I | C | **A/R** | C | C | C | C | C | C | I | I |
| Architecture / ADRs | I | **A/R** | C | I | C | C | I | C | I | C | I |
| Brand assets | **A** | I | C | **R** | I | I | I | I | C | I | C |
| UI implementation | I | A | C | C | **R** | I | C | I | I | I | I |
| Protocol / discovery | I | A | I | I | C | **R** | C | C | C | I | I |
| Test plan and execution | I | C | C | I | C | C | **A/R** | C | I | I | I |
| Threat model / sec review | I | C | I | I | C | C | C | **A/R** | C | I | I |
| Privacy / legal text | C | I | C | C | I | I | I | C | **A/R** | I | C |
| Store listing | **A** | I | C | R | I | I | I | I | C | C | **R** |
| Release to production | **A** | C | C | I | I | I | C | C | C | **R** | I |

## 4. Workflow (every feature follows this pipeline)
```
PM writes spec ─▶ CTO writes ADR/tickets ─▶ Brand delivers designs/tokens
      ─▶ Android/Protocol build (green) ─▶ Code review (agent + human) ─▶ Fix all comments ─▶ Build green again
      ─▶ QA tests (ONLY now) ─▶ Security review ─▶ Legal check (if user-facing text/data) ─▶ merge ─▶ Release ─▶ CEO go/no-go
```
**Rules**
1. **No ticket, no work.** Every task has an ID (`RIT-123`), acceptance criteria and an owner role.
2. **One owner per ticket.** Other roles take part as reviewers.
3. **Work in branches** named `feat/RIT-123-short-name`, `fix/…` or `chore/…`, and use Conventional Commits.
4. **An agent cannot approve its own output.** The review is done by a different agent role *and* a human.

## 5. Handoff protocol (strict format)
Every agent ends each task with a **Handoff Block** in the PR description or ticket comment:

```
### HANDOFF
- Ticket: RIT-123
- From: protocol-engineer → To: qa-engineer
- Status: DONE | BLOCKED | NEEDS-DECISION
- What changed: <files/modules, 1–5 bullets>
- How to verify: <exact commands / device steps>
- Risks / open questions: <list or "none">
- Docs updated: <list or "none">
```
If an agent is blocked, it sets `Status: BLOCKED`, names the decision it needs and the role that owns it, and stops. **Agents must not work around a block by guessing.**

## 6. Human gates (agents can NEVER skip these)
| Gate | Approver(s) | Trigger |
|---|---|---|
| G1 Scope change | CEO | Any change to the in/out-of-scope lists |
| G2 Architecture | CTO (human) | New module, new protocol, new third-party SDK |
| G3 Permission / data | Security + Legal (humans) | New Android permission, new data flow, new network endpoint |
| G4 Brand | CEO + Brand owner | Any logo, color, name or tagline change |
| G5 Legal text | Legal owner (and outside counsel where noted) | Privacy policy, terms, disclaimers, store listing claims |
| G6 Merge to `main` | 1 human reviewer + green CI | Every PR |
| G7 Release | Release owner + CEO | Every Play Store track promotion (after the D-025 cleanup) |

## 7. Operating rhythm
- **Daily (async):** each agent posts a status note: Done / Next / Blocked.
- **Weekly:** the CTO and PM groom the backlog, and KPIs go to the CEO.
- **Per milestone:** a demo on real TVs and a retrospective with three actions.
- **Incident (P0):** Release & DevOps leads. Halt the staged rollout within 1 hour and post an RCA within 48 hours.

## 8. Escalation ladder
Agent → owning role's human → CTO (technical) / PM (scope) / Legal (compliance) → CEO.
Every escalation needs a single clear question with options and a recommendation.

## 9. Severity definitions
| Sev | Meaning | Response |
|---|---|---|
| P0 | Crash on launch, security or privacy leak, store policy breach | Stop the line, fix within 24 h |
| P1 | Pairing broken on a supported device, core key not working | Fix before the next release |
| P2 | Degraded UX, a workaround exists | Schedule |
| P3 | Cosmetic | Backlog |
