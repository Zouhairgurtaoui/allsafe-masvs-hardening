# Allsafe – MASVS v2 hardening (S5 Sécurité mobile)

Audit, fix and re-test of the Allsafe Android app (upstream: https://github.com/t0thkr1s/allsafe).

## Branches
- `baseline`: untouched upstream code (tag `v0-baseline`), never modified
- `main`: integration, only via reviewed Pull Requests
- `fix/Fxx-<name>`: one branch per finding

## Workflow
1. Reproduce the finding on `baseline`, save evidence in `evidence/Fxx/before/`
2. Fill `docs/findings/Fxx-*.md` (copy `_TEMPLATE.md`)
3. Fix on `fix/Fxx-*`, one commit per fix (`fix(Fxx): ...`)
4. Replay the same test, save evidence in `evidence/Fxx/after/`
5. Pull Request, reviewed by another member, then merge into `main`

## Status
| ID  | Finding                | Owner          | MASVS v2 (to verify) | Status                                  |
|-----|------------------------|----------------|----------------------|-----------------------------------------|
| F01 | Insecure storage       |                | STORAGE              | todo                                    |
| F02 | Weak crypto            |                | CRYPTO               | todo                                    |
| F03 | Vulnerable WebView     |                | PLATFORM             | todo                                    |
| F04 | Exposed component      |                | PLATFORM             | todo                                    |
| F05 | SQL injection          |                | CODE                 | todo                                    |
| F06 | Logging leak           | Zouhair (M4)   | STORAGE-2            | confirmed, evidence before done, fix pending |
| F07 | Hardcoded credentials  | Zouhair (M4)   | STORAGE / CRYPTO     | confirmed                                   |


## Documentation index
- `docs/01-go-no-go.md`: initial checks and decision
- `docs/02-threat-model.md`: assets, threats, attacker profiles
- `docs/03-environment.md`: tool versions, setup issues and fixes
- `docs/masvs-crosswalk.md`: MASVS v1 to v2 correspondence and finding mapping
- `docs/results-dashboard.md`: status of every finding
- `docs/findings/`: one sheet per finding (French, ready for the report)
- `evidence/`: before/after proofs per finding
