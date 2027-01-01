# Changelog

All notable updates to the **UMTS** repository are documented in this file.

## [25.2.0] - 2026-12-31 (Módulo 1 — Configuración Central Completo: RF001–RF015)
### Added
- **Users Management (`RF001`–`RF004`):** Complete search, Excel/PDF export, role & persona assignment on creation, full edit modal (optional password update), and soft-disable/reactivation preventing disabled users from signing in.
- **Technicians & Photos (`RF005`–`RF007`):** Dedicated technicians query/filter view with export, CSV/Excel (`.xlsx`) bulk importer with duplicate protection and downloadable template, and direct server photo upload (`UploadsServlet`) + inline URL editing.
- **Services Catalog (`RF009`–`RF012`):** Full CRUD (`ServiciosController` + 4 JSF views) for creating, searching/exporting, updating, and soft-disabling/reactivating technical services.
- **Roles Management (`RF008`, `RF013`–`RF015`):** Active search filtering, safe logical disable with assigned-user validation, and role reactivation.
- **Security:** Role-aware admin session guard (`PlantillaController.verificarSesionAdmin`) enforced across admin templates and `eclipselink.target-database=MySQL` portability fix for MySQL 8 and H2 2.2.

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
