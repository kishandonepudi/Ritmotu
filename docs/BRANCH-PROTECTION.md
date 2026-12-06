# Branch protection for `main` (apply manually)
Owner: release-devops · Source: ADR-0003 · Applied by: a human org/repo admin (gate G6)

## 0. Repo creation (human, decision D-007)
1. Create a **private** repo `ritmotu` under the company-owned GitHub org (not a personal account).
2. Do not initialise it with a README, license or .gitignore.
3. Push the local repo: `git remote add origin <url>` then `git push -u origin main`.
4. Create teams `cto`, `release-devops`, `brand`, `legal`; give each **Write** access. Replace `ritmotu-org` in `.github/CODEOWNERS` with the real org slug (via PR once protection is on).

## 1. General settings (Settings → General)
- Default branch: `main`
- Pull Requests: allow **squash merging** and **rebase merging**; **disable** merge commits
- Automatically delete head branches: **on**
- Allow auto-merge: **off**

## 2. Ruleset (Settings → Rules → Rulesets → New branch ruleset)
- Name: `main-protection` · Enforcement status: **Active**
- Bypass list: **empty** (no admins, no apps, no teams)
- Target branches: **Include default branch**
- Rules:
  - Restrict deletions: **on**
  - Require linear history: **on**
  - Require a pull request before merging: **on**
    - Required approvals: **1**
    - Dismiss stale pull request approvals when new commits are pushed: **on**
    - Require review from Code Owners: **on**
    - Require approval of the most recent reviewable push: **on**
    - Require conversation resolution before merging: **on**
  - Require status checks to pass: **on**
    - Require branches to be up to date before merging: **on**
    - Required checks: **`build`**, **`tests`** (add after RIT-003 has run once, so the names exist)
    - For each of the two checks, set the expected source to the **GitHub Actions** app, not "any source", so no other app or token can satisfy them. `tests` is a commit status that `test.yml` posts with `GITHUB_TOKEN`, so GitHub Actions is its source.
  - Block force pushes: **on**

If using classic branch protection instead of rulesets, apply the same values and also tick
**Do not allow bypassing the above settings**.

## 3. Actions (Settings → Actions → General)
- Workflow permissions: **Read repository contents** (read-only `GITHUB_TOKEN`)
- Allow GitHub Actions to create and approve pull requests: **off**
- Fork PR workflows: require approval for all outside collaborators

## 4. Security (Settings → Code security)
- Secret scanning + push protection: **on**
- Dependabot alerts: **on**

## 5. Environments (set up in RIT-003, listed for completeness)
- Environment `release`: deployment branches/tags limited to `v*`; required reviewers = Release owner + CEO (G7). Secrets per ADR-0003 are entered here by a human only.

## Verification
- Direct `git push origin main` from a non-admin and an admin is rejected.
- A PR without approval, or with an approval older than the latest push, cannot merge.
