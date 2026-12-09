# Results dashboard

Last updated: 2026-12-08. Each owner updates their own row in their Pull Request.

Statuses: `to reproduce` → `confirmed` → `fixed` → `re-tested`.

| ID  | Finding               | Owner        | Branch                        | MASVS v2 (to verify) | Evidence before | Fix     | Evidence after | Status        |
|-----|-----------------------|--------------|-------------------------------|----------------------|-----------------|---------|----------------|---------------|
| F01 | Insecure storage      |              | `fix/F01-storage`             | STORAGE-1            |                 |         |                | to reproduce  |
| F02 | Weak crypto           |              | `fix/F02-crypto`              | CRYPTO-1, CRYPTO-2   |                 |         |                | to reproduce  |
| F03 | Vulnerable WebView    |              | `fix/F03-webview`             | PLATFORM-2, CODE-4   |                 |         |                | to reproduce  |
| F04 | Exposed component     |              | `fix/F04-components`          | PLATFORM-1           |                 |         |                | to reproduce  |
| F05 | SQL injection         |              | `fix/F05-sql`                 | CODE-4               |                 |         |                | to reproduce  |
| F06 | Logging leak          | Zouhair (M4) | `fix/F06-logging`             | STORAGE-2            | done 2026-12-08 | pending | pending        | confirmed     |
| F07 | Hardcoded credentials | Zouhair (M4) | `fix/F07-hardcoded-credentials` | STORAGE / CRYPTO   |                 |         |                | to reproduce  |

## Counters
- Findings confirmed: 1 / 7 (minimum required: 3, target: 5)
- Findings fixed: 0
- Findings re-tested: 0
- MASVS v2 categories covered so far: STORAGE

## Automated scan indicators (optional, only if a scan is run)
| Indicator | Baseline | Fixed | Comment |
|---|---|---|---|
| High findings | | | A scan score is an indicator, not proof |
| Medium findings | | | |
| Findings tied to F01..F07 | | | Separate real findings from false positives |
