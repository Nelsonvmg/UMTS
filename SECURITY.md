# Security Policy

## Reporting a Vulnerability

If you discover a security issue in **UMTS** or its live demonstration deployment (`https://um-technical-services.cloud.run`), please **do not** open a public GitHub issue with exploit details.

Report vulnerabilities privately via:
- **GitHub Security Advisories** on this repository, or
- Direct contact on [LinkedIn](https://www.linkedin.com/in/nelson-v-medina-g-12b914300/).

## Secret Hygiene

- External SMTP and Google OAuth credentials are configured exclusively via environment variables (`SMTP_*`, `GOOGLE_*`) and are never committed to source control.
- `database/umts_schema_and_demo.sql` contains anonymized demonstration records only.
- Note that UMTS is an academic Java EE portfolio system whose live demo runs on an ephemeral embedded H2 database seeded with demo credentials; do not enter real passwords or sensitive personal information in the live demo.
