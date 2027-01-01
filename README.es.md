<p align="center">
  <img src="docs/images/logo.jpg" alt="UM Technical Services Logo" width="160" />
</p>

<h1 align="center">UM Technical Services (UMTS)</h1>

<p align="center">
  <strong>Sistema de Información Web para la Gestión de Servicios Técnicos, Órdenes y Técnicos</strong>
</p>

<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md"><strong>Español</strong></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java_EE-7-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java EE 7" />
  <img src="https://img.shields.io/badge/JSF-2.2_%2B_PrimeFaces_8.0-007396?style=flat-square" alt="JSF + PrimeFaces" />
  <img src="https://img.shields.io/badge/JPA_2.1_%2B_EJB-Enterprise-5382A1?style=flat-square" alt="JPA + EJB" />
  <img src="https://img.shields.io/badge/Database-MySQL_%2F_H2-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL / H2" />
  <img src="https://img.shields.io/badge/Deploy-Google_Cloud_Run-4285F4?style=flat-square&logo=googlecloud&logoColor=white" alt="Google Cloud Run" />
</p>

Plataforma web empresarial desarrollada en **Java EE (JSF 2.2, PrimeFaces 8.0, EJB y JPA 2.1)** para digitalizar y optimizar la operación de **UM Technical Services**, empresa dedicada al mantenimiento y reparación de impresoras y equipos de cómputo. El sistema centraliza el control de usuarios y roles, la gestión de técnicos, el agendamiento y seguimiento de órdenes de servicio, reportes estadísticos y notificaciones por correo electrónico.

🌐 **Demo en producción:** [https://um-technical-services.cloud.run](https://um-technical-services.cloud.run)  
🔐 **Acceso directo al login:** [https://um-technical-services.cloud.run/faces/views/login/login.xhtml](https://um-technical-services.cloud.run/faces/views/login/login.xhtml)

> **Cuentas de demostración (entorno en vivo):**
> - **Administrador:** usuario `admin` / contraseña `admin123` *(o `nelson` / `123`)*
> - **Cliente:** usuario `ian` / contraseña `123`

---

## Tabla de contenidos

- [Descripción y propósito](#descripción-y-propósito)
- [Módulos y funcionalidades](#módulos-y-funcionalidades)
- [Vistas de la aplicación](#vistas-de-la-aplicación)
- [Arquitectura y modelo de datos](#arquitectura-y-modelo-de-datos)
- [Tecnologías utilizadas](#tecnologías-utilizadas)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Ingeniería de software y documentación](#ingeniería-de-software-y-documentación)
- [Instalación y ejecución local](#instalación-y-ejecución-local)
- [Autores](#autores)

---

## Descripción y propósito

Antes de la implementación de **UMTS**, la recepción de solicitudes técnicas, la asignación de técnicos y el control de estado de cada orden dependían de procesos manuales, dificultando el seguimiento en tiempo real y la administración operativa.

**UM Technical Services** resuelve esta necesidad mediante una arquitectura multicapa con separación clara entre vista (**JSF / Facelets + PrimeFaces**), lógica de negocio (**EJB Facades + CDI Managed Beans**) y persistencia relacional (**JPA 2.1**), cubriendo el ciclo completo del servicio técnico desde la solicitud del cliente hasta la asignación, ejecución y retroalimentación.

---

## Módulos y funcionalidades

### 1. Configuración Central (Administrador — `RF001` a `RF015`)
- **Control de acceso por roles (RBAC):** autenticación por sesión con redirección automática según rol (`Administrador`, `Cliente`, `Secretaria`, `Tecnico`).
- **Gestión integral de usuarios y roles:** CRUD completo de cuentas de usuario, roles y perfiles personales.
- **Gestión de técnicos:** consulta, ficha técnica, carga masiva de técnicos mediante archivos **CSV / Excel (OpenCSV & Apache POI)** y flujo de carga de fotografías con integración **Google Photos OAuth 2.0**.
- **Catálogo de servicios:** creación, edición, consulta y deshabilitación de servicios técnicos.

### 2. Administración de Órdenes y Analítica (`RF016` a `RF021`)
- **Gestión de órdenes y rutas:** programación, asignación de técnicos y seguimiento de estados de solicitudes.
- **Envío de correos electrónicos:** módulo de envío personalizado y masivo con adjuntos mediante **JavaMail (SMTP)**.
- **Gráficas y reportes:** panel estadístico de servicios (`ServiciosChartBean`) y soporte para exportación de datos en **PDF (iText)** y **Excel (Apache POI)**.

### 3. Gestión de Servicios — Portal Cliente (`RF022` a `RF025`)
- **Landing page corporativa:** catálogo de servicios, carrusel informativo, acceso rápido a contacto por WhatsApp y formulario de registro.
- **Portal de cliente:** solicitud de servicios, consulta de estado de órdenes activas, historial de servicios y actualización de perfil.

---

## Vistas de la aplicación

| Página principal (Landing Page) | Panel de Administrador |
| :---: | :---: |
| ![Landing Page UMTS](docs/images/landing-page.png) | ![Panel de Administrador](docs/images/panel-administrador.png) |

| Panel de Cliente | Registro de Cliente |
| :---: | :---: |
| ![Panel de Cliente](docs/images/panel-cliente.png) | ![Registro de Cliente](docs/images/registro-cliente.png) |

<details>
  <summary>Ver vista adicional: Importación masiva de técnicos</summary>
  <p align="center">
    <img src="docs/images/importacion-tecnicos.png" alt="Importación de Técnicos" width="760" />
  </p>
</details>

---

## Arquitectura y modelo de datos

### Arquitectura en capas
El sistema implementa una arquitectura empresarial en capas (**Presentación → Controladores CDI/JSF → Capa de Negocio EJB → Entidades JPA → Base de Datos Relacional**):

![Arquitectura en Capas](docs/diagrams/arquitectura-capas.png)

### Modelo Entidad–Relación (ERD)
La base de datos relacional normalizada cuenta con **11 tablas** (`personas`, `usuarios`, `roles`, `usuarios_roles`, `correos`, `direcciones`, `servicios`, `solicitudes_servicio`, `asignaciones_tecnicos`, `feedback_servicio` y `tokens_recuperacion`):

![Diagrama Entidad Relación](docs/diagrams/erd.png)

<details>
  <summary>Ver diagramas UML adicionales (Clases, Componentes y Despliegue)</summary>

  #### Diagrama de Clases UML
  ![Diagrama de Clases UML](docs/diagrams/clases-uml.png)

  #### Diagrama de Componentes
  ![Diagrama de Componentes](docs/diagrams/componentes.png)

  #### Diagrama de Despliegue
  ![Diagrama de Despliegue](docs/diagrams/despliegue.png)
</details>

---

## Tecnologías utilizadas

| Capa | Tecnología |
| :--- | :--- |
| **Lenguaje y plataforma** | Java 8 / 21, Java EE 7 (`javax.javaee-web-api`) |
| **Frontend / UI** | JSF 2.2 (Facelets), PrimeFaces 8.0, HTML5, CSS3, JavaScript, Font Awesome |
| **Capa de negocio** | EJB 3.2 (Stateless Session Beans / Facade Pattern), CDI (`@Named`, `@SessionScoped`, `@ViewScoped`) |
| **Persistencia** | JPA 2.1 (EclipseLink), JTA DataSource (`jdbc/umts`) |
| **Base de datos** | MySQL 8 / MariaDB (producción) · H2 en modo MySQL (demo Cloud Run) |
| **Reportes e importación** | Apache POI 4.1.2 (Excel), OpenCSV 2.3 (CSV), iText 2.1.7 (PDF) |
| **Integraciones** | JavaMail 1.6.2 (SMTP), Google OAuth 2.0 & Google Photos Library API |
| **Build & servidor** | Apache Maven 3, Apache TomEE 8 Plume / GlassFish / Payara |
| **Despliegue** | Google Cloud Run (`us-east1`, dominio personalizado `um-technical-services.cloud.run`) |

---

## Estructura del proyecto

```text
UMTS/
├── pom.xml                                  # Dependencias Maven y empaquetado WAR
├── database/
│   └── umts_schema_and_demo.sql             # Esquema MySQL/MariaDB (11 tablas) y datos demo
├── docs/
│   ├── DOCUMENTACION_TECNICA.md             # Resumen de RF, RNF, modelo de datos y pruebas
│   ├── diagrams/                            # Diagramas ERD, Capas, Clases, Componentes, Despliegue y Casos de Uso
│   └── images/                              # Logo y capturas de interfaz
├── src/
│   └── main/
│       ├── java/
│       │   ├── Controller/                  # Managed Beans JSF/CDI (Login, Usuarios, Personas, Roles, Email, Gráficas, Importación)
│       │   ├── EJB/                         # Facades Stateless JPA (AbstractFacade + 11 facades de negocio)
│       │   ├── Entity/                      # 11 Entidades JPA mapeadas a la base de datos relacional
│       │   └── Services/                    # Integración Google Photos OAuth 2.0
│       ├── resources/
│       │   ├── META-INF/persistence.xml     # Unidad de persistencia JTA (jdbc/umts)
│       │   └── client_secret.example.json   # Plantilla de credenciales OAuth (sin secretos)
│       └── webapp/
│           ├── index.xhtml                  # Página principal
│           ├── templates/                   # Plantillas maestras de Administrador y Cliente
│           ├── views/                       # Vistas JSF organizadas por módulo (login, users, personas, roles, tecnicos, rutas, graficas, email)
│           ├── resources/                   # CSS, JS, fuentes e imágenes
│           └── WEB-INF/                     # web.xml, faces-config.xml y glassfish-web.xml
├── start.sh                                 # Arranque parametrizado de TomEE para Cloud Run
└── Procfile                                 # Entrypoint de despliegue
```

---

## Ingeniería de software y documentación

Este proyecto abarca el ciclo completo de ingeniería de software (análisis, diseño, construcción, pruebas y despliegue), documentado bajo estándares formales:

- **Análisis y Especificación:** Planteamiento del problema, Visión, Especificación **IEEE 830**, 25 Requerimientos Funcionales (`RF001`–`RF025`) y 11 No Funcionales (`RNF01`–`RNF11`), Historias de Usuario y Estimación Scrum.
- **Diseño y Arquitectura:** Documento **DEA**, Diccionario de Datos, ERD, Diagramas de Capas, Clases, Componentes, Secuencia, Estado, Actividades, BPMN y Despliegue.
- **Calidad y Pruebas:** Plan de Pruebas de Aceptación con **25 casos de prueba (`CP001`–`CP025`)** y evaluación bajo la norma **ISO/IEC 25010**.

Consulta el detalle consolidado en [`docs/DOCUMENTACION_TECNICA.md`](docs/DOCUMENTACION_TECNICA.md).

---

## Instalación y ejecución local

### 1. Requisitos previos
- **JDK 8, 17 o 21** y **Apache Maven 3.8+**
- **MySQL 8 / MariaDB 10.4+** (o H2 en modo compatibilidad MySQL)
- Servidor compatible con Java EE 7 / Jakarta EE 8 (**Apache TomEE 8 Plume**, **Payara 5** o **GlassFish 5**)

### 2. Preparar la base de datos
Importa el esquema y los datos de demostración en tu instancia de MySQL:

```bash
mysql -u root -p < database/umts_schema_and_demo.sql
```

Configura en tu servidor de aplicaciones el recurso JNDI **`jdbc/umts`** apuntando a la base de datos `umts`.

### 3. Variables de entorno opcionales (SMTP y Google OAuth)
Las credenciales sensibles no están almacenadas en el código fuente; configúralas mediante variables de entorno si deseas activar el envío SMTP o la carga a Google Photos:

```bash
export SMTP_HOST="smtp-mail.outlook.com"
export SMTP_PORT="587"
export SMTP_USERNAME="tu-correo@ejemplo.com"
export SMTP_PASSWORD="tu-app-password"

export GOOGLE_CLIENT_ID="tu-client-id.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="tu-client-secret"
export GOOGLE_REDIRECT_URI="http://localhost:8080/UMTS/faces/views/personas/ficha_tecnicos.xhtml"
```

### 4. Compilar y desplegar el WAR

```bash
mvn clean package -DskipTests
```

Copia el archivo generado `target/umtechnicalservices-1.0-SNAPSHOT.war` en el directorio `webapps/` de **Apache TomEE 8 Plume** (o despliégalo en GlassFish/Payara) y accede a `http://localhost:8080/`.

---

## Autores

Proyecto formativo de desarrollo de software (**SENA — GAES VI**):

- **Nelson Vladimir Medina Gordillo** — GitHub: [@Nelsonvmg](https://github.com/Nelsonvmg)
- **Fabio Nelson Urquiza Murillo** — GitHub: [@Fabio-Urquiza](https://github.com/Fabio-Urquiza)
