# Changelog

All notable updates to the **UMTS** repository are documented in this file.

## [25.1.1] - 2026-12-31 (International Portfolio Standardization)
### Changed
- Promoted international English `README.md` as primary repository documentation and retained Spanish documentation in `README.es.md`.
- Removed unused academic tutorial document (`Guia 1 para graficar con barras JPA.docx`) from `src/main/webapp/Reportes/graficar/` after confirming zero code or view references.
### Added
- Added `SECURITY.md` responsible disclosure policy and demo safety guidance.
- Added `CHANGELOG.md`.

## [25.1.0] - 2026-12-31 (Full Source Publication & Cloud Run Deployment)
### Added
- Published full Java EE 7 / JSF 2.2 / PrimeFaces 8.0 / EJB / JPA 2.1 source code (`v25.1`) with JDK 8–21 Maven build compatibility.
- Added sanitized MySQL/MariaDB schema and anonymized demo data in `database/umts_schema_and_demo.sql`.
- Added consolidated technical documentation (`docs/DOCUMENTACION_TECNICA.md`), UI screenshots (`docs/images/`), and UML/ERD diagrams (`docs/diagrams/`).
- Deployed live demonstration to Google Cloud Run (`https://um-technical-services.cloud.run`) using Apache TomEE 8 Plume.
### Security
- Replaced hardcoded OAuth and SMTP credentials with environment variables and `client_secret.example.json` template.
- Fixed missing `consulta_cedulas` navigation case in `faces-config.xml` for Client role dashboard rendering.
