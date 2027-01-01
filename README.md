<p align="center">
  <img src="docs/images/logo.jpg" alt="UM Technical Services Logo" width="150" />
</p>

<h1 align="center">UM Technical Services (UMTS)</h1>

<p align="center">
  <strong>Layered Java EE Web Application for Technical Service Operations, Orders &amp; Technicians</strong>
</p>

<p align="center">
  <a href="README.md"><strong>English</strong></a> · <a href="README.es.md">Español</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java_EE-7-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java EE 7" />
  <img src="https://img.shields.io/badge/JSF-2.2_%2B_PrimeFaces_8.0-007396?style=flat-square" alt="JSF + PrimeFaces" />
  <img src="https://img.shields.io/badge/JPA_2.1_%2B_EJB-Enterprise-5382A1?style=flat-square" alt="JPA + EJB" />
  <img src="https://img.shields.io/badge/Database-MySQL_%2F_H2-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL / H2" />
  <img src="https://img.shields.io/badge/Deploy-Google_Cloud_Run-4285F4?style=flat-square&logo=googlecloud&logoColor=white" alt="Google Cloud Run" />
</p>

Enterprise **Java EE (JSF 2.2, PrimeFaces 8.0, EJB 3.2, JPA 2.1)** information system engineered to digitize printer maintenance and technical service operations for **UM Technical Services**. Developed as a full-lifecycle software engineering project (**SENA — GAES VI**), **UMTS** demonstrates structured requirements analysis, UML/ERD system design, layered Java EE architecture, relational database modeling (11 normalized tables), and live cloud deployment.

**Live Demo:** [https://um-technical-services.cloud.run](https://um-technical-services.cloud.run)  
**Direct Login:** [https://um-technical-services.cloud.run/faces/views/login/login.xhtml](https://um-technical-services.cloud.run/faces/views/login/login.xhtml)

> **Demo Accounts (Live Environment):**
> - **Administrator:** `admin` / `admin123`
> - **Client:** `ian` / `123`

---

## Problem Statement & Engineering Scope

Before **UMTS**, service requests, technician dispatching, and order tracking at UM Technical Services were managed manually, causing operational bottlenecks and limited customer visibility.

This project documents and implements the complete software engineering lifecycle:
- **Analysis & Specification:** Problem framing, IEEE 830 SRS, 25 Functional Requirements (`RF001`–`RF025`), 11 Non-Functional Requirements (`RNF01`–`RNF11`), User Stories, and Scrum estimation.
- **Design & Architecture:** Layered Architecture (DEA), Entity-Relationship Diagram (11 tables), Use Case, Class, Component, Sequence, State, Activity, and Deployment diagrams.
- **Quality Assurance:** 25 Acceptance Test Cases (`CP001`–`CP025`) and ISO/IEC 25010 quality evaluation.

> **Verified Domain Evolution:** UMTS represents the original layered Java EE + relational SQL architecture built for UM Technical Services. Its domain concepts later informed **[N Services](https://github.com/Nelsonvmg/N-Services-Showcase)**, a separate cloud-native full-stack platform implemented with Python FastAPI, React, Cloud Firestore, Google Maps Platform, and DIAN UBL 2.1 electronic invoicing.

---

## Core Modules

### 1. Central Configuration (`RF001`–`RF015`)
- **Role-Based Access Control (RBAC):** Session authentication with role-based redirection (`Administrador`, `Cliente`, `Secretaria`, `Tecnico`).
- **Users, Roles & Personnel Management:** Complete CRUD workflows backed by EJB Facades and JPA entities.
- **Technician Operations:** Technical profiles, bulk CSV/Excel technician import (**OpenCSV / Apache POI**), and Google Photos OAuth 2.0 upload workflow.
- **Service Catalog:** Registration, query, update, and deactivation of technical services.

### 2. Order Administration & Reporting (`RF016`–`RF021`)
- **Service Orders & Routes:** Technician dispatch assignment, scheduling, and route tracking views.
- **Email Notifications:** Custom and bulk email dispatch with file attachments using **JavaMail (SMTP)**.
- **Analytics & Exports:** Service analytics chart view (`ServiciosChartBean`) and PDF/Excel export capabilities (**iText / Apache POI**).

### 3. Client Service Portal (`RF022`–`RF025`)
- **Corporate Landing Page:** Service overview, interactive slider, registration flow, and login gateway.
- **Client Dashboard:** Service request workflows, status tracking, service history, and profile management.

---

## Application Screenshots

| Landing Page | Administrator Dashboard |
| :---: | :---: |
| ![Landing Page](docs/images/landing-page.png) | ![Administrator Dashboard](docs/images/panel-administrador.png) |

| Client Dashboard | Client Registration |
| :---: | :---: |
| ![Client Dashboard](docs/images/panel-cliente.png) | ![Client Registration](docs/images/registro-cliente.png) |

<details>
  <summary>Additional view: Bulk technician import</summary>
  <p align="center">
    <img src="docs/images/importacion-tecnicos.png" alt="Bulk Technician Import" width="760" />
  </p>
</details>

---

## Architecture & Database Model

### Layered Architecture
![Layered Architecture](docs/diagrams/arquitectura-capas.png)

### Entity-Relationship Diagram (11 Normalized Tables)
![Entity-Relationship Diagram](docs/diagrams/erd.png)

<details>
  <summary>Additional UML diagrams (Classes, Components, Deployment)</summary>

  #### UML Class Diagram
  ![UML Class Diagram](docs/diagrams/clases-uml.png)

  #### Component Diagram
  ![Component Diagram](docs/diagrams/componentes.png)

  #### Deployment Diagram
  ![Deployment Diagram](docs/diagrams/despliegue.png)
</details>

Full consolidated specifications (`RF001`–`RF025`, `RNF01`–`RNF11`, Data Dictionary, Use Cases, and Acceptance Test Plan) are available in [docs/DOCUMENTACION_TECNICA.md](docs/DOCUMENTACION_TECNICA.md).

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Platform** | Java 8 / 21, Java EE 7 (`javax.javaee-web-api`) |
| **Frontend / UI** | JSF 2.2 (Facelets), PrimeFaces 8.0, HTML5, CSS3, JavaScript, Font Awesome |
| **Business Layer** | EJB 3.2 (Stateless Session Facades), CDI (`@Named`, `@SessionScoped`, `@ViewScoped`) |
| **Persistence** | JPA 2.1 (EclipseLink), JTA DataSource (`jdbc/umts`) |
| **Database** | MySQL 8 / MariaDB (production schema) · H2 MySQL-mode (Cloud Run live demo) |
| **Reporting & Integrations** | Apache POI 4.1.2 (Excel), OpenCSV 2.3 (CSV), iText 2.1.7 (PDF), JavaMail 1.6.2, Google OAuth 2.0 |
| **Build & Server** | Apache Maven 3, Apache TomEE 8 Plume / Payara 5 / GlassFish 5 |
| **Cloud Deployment** | Google Cloud Run (`us-east1`, custom domain `um-technical-services.cloud.run`) |

---

## Project Structure

```text
UMTS/
├── pom.xml                                  # Maven build & WAR packaging configuration
├── database/
│   └── umts_schema_and_demo.sql             # Normalized MySQL/MariaDB schema (11 tables) & anonymized demo seed
├── docs/
│   ├── DOCUMENTACION_TECNICA.md             # Consolidated RF/RNF specs, data dictionary, UML & test summary
│   ├── diagrams/                            # ERD, Layered Architecture, Class, Component, Deployment & Use Cases
│   └── images/                              # Logo & UI screenshots
├── src/
│   └── main/
│       ├── java/
│       │   ├── Controller/                  # JSF/CDI Managed Beans (Login, Users, Persons, Roles, Email, Charts, Import)
│       │   ├── EJB/                         # Stateless JPA Facades (AbstractFacade + 11 domain facades)
│       │   ├── Entity/                      # 11 JPA entity classes
│       │   └── Services/                    # Google Photos OAuth 2.0 integration
│       ├── resources/
│       │   ├── META-INF/persistence.xml     # JTA persistence unit (jdbc/umts)
│       │   └── client_secret.example.json   # OAuth credentials template (no real secrets)
│       └── webapp/
│           ├── index.xhtml                  # Main entry page
│           ├── templates/                   # Admin & Client master Facelet templates
│           ├── views/                       # Modular JSF views (login, users, personas, roles, tecnicos, rutas, graficas, email)
│           └── WEB-INF/                     # web.xml, faces-config.xml, glassfish-web.xml
├── start.sh                                 # Parameterized TomEE startup script for Cloud Run
├── Procfile                                 # Cloud Run entrypoint
├── SECURITY.md                              # Responsible disclosure & secret hygiene policy
└── CHANGELOG.md                             # Version & documentation history
```

---

## Local Installation & Execution

### Prerequisites
- JDK 8, 17, or 21 & Apache Maven 3.8+
- MySQL 8 / MariaDB 10.4+ (or H2 in MySQL compatibility mode)
- Java EE 7 / Jakarta EE 8 server (**Apache TomEE 8 Plume**, **Payara 5**, or **GlassFish 5**)

### 1. Database Setup
```bash
mysql -u root -p < database/umts_schema_and_demo.sql
```
Configure the JNDI datasource **`jdbc/umts`** in your application server pointing to the `umts` database.

### 2. Optional Environment Variables (SMTP & Google OAuth)
All external credentials are read from environment variables and are never stored in source control:
```bash
export SMTP_HOST="smtp-mail.outlook.com"
export SMTP_PORT="587"
export SMTP_USERNAME="your-email@example.com"
export SMTP_PASSWORD="your-app-password"

export GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="your-client-secret"
export GOOGLE_REDIRECT_URI="http://localhost:8080/UMTS/faces/views/personas/ficha_tecnicos.xhtml"
```

### 3. Build & Deploy WAR
```bash
mvn clean package -DskipTests
```
Deploy `target/umtechnicalservices-1.0-SNAPSHOT.war` into Apache TomEE 8 Plume `webapps/` (or GlassFish/Payara) and open `http://localhost:8080/`.

---

## Authors & Intellectual Property

Software Engineering Project (**SENA — GAES VI**):

- **Nelson Vladimir Medina Gordillo** — GitHub: [@Nelsonvmg](https://github.com/Nelsonvmg)
- **Fabio Nelson Urquiza Murillo** — GitHub: [@Fabio-Urquiza](https://github.com/Fabio-Urquiza)

**All Rights Reserved.** No open-source license is assigned unless explicitly added in a `LICENSE` file.
