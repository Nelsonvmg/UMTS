# Documentación Técnica e Ingeniería de Software — UM Technical Services (UMTS)

Resumen consolidado de los artefactos de análisis, diseño, arquitectura, base de datos y aseguramiento de calidad elaborados para **UM Technical Services** (Proyecto Formativo SENA — GAES VI).

---

## 1. Contexto y Planteamiento del Problema

**UM Technical Services** presta servicio técnico especializado en mantenimiento y reparación de impresoras. Antes de la implementación del sistema, la recepción de solicitudes, el agendamiento de técnicos y el seguimiento de órdenes se gestionaban de forma manual, lo que generaba retrasos operativos, falta de trazabilidad en tiempo real para los clientes y ausencia de una base de datos centralizada.

- **Objetivo general:** Desarrollar un sistema de información web que automatice y optimice los procesos de gestión del servicio técnico de impresoras de la empresa.
- **Objetivos específicos:**
  1. Administrar de forma centralizada los parámetros del sistema (usuarios, roles, técnicos y catálogo de servicios).
  2. Recibir y gestionar solicitudes de servicio de los clientes en línea.
  3. Coordinar, asignar y monitorear las órdenes de servicio y su trazabilidad.

---

## 2. Requerimientos Funcionales (RF001 – RF025)

### Módulo 1: Configuración Central
| ID | Requerimiento Funcional | Tipo | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF001** | Permitir al Administrador consultar usuarios | Consulta | Alta |
| **RF002** | Permitir al Administrador crear usuarios | Creación | Alta |
| **RF003** | Permitir al Administrador modificar usuarios | Modificación | Alta |
| **RF004** | Permitir al Administrador deshabilitar usuarios | Deshabilitación | Alta |
| **RF005** | Permitir al Administrador consultar técnicos | Consulta | Alta |
| **RF006** | Permitir al Administrador importar técnicos masivamente (CSV/Excel) | Importación | Alta |
| **RF007** | Permitir al Administrador subir fotos de técnicos | Carga de archivos | Media |
| **RF008** | Permitir al Administrador registrar roles | Creación | Alta |
| **RF009** | Permitir al Administrador registrar servicios | Creación | Alta |
| **RF010** | Permitir al Administrador consultar servicios | Consulta | Alta |
| **RF011** | Permitir al Administrador actualizar servicios | Modificación | Alta |
| **RF012** | Permitir al Administrador deshabilitar servicios | Deshabilitación | Alta |
| **RF013** | Permitir al Administrador actualizar roles | Modificación | Alta |
| **RF014** | Permitir al Administrador eliminar roles | Eliminación | Media |
| **RF015** | Permitir al Administrador consultar roles | Consulta | Alta |

### Módulo 2: Administración de Órdenes
| ID | Requerimiento Funcional | Tipo | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF016** | Permitir al Administrador asignar órdenes de servicio a técnicos | Asignación | Alta |
| **RF017** | Permitir al Administrador consultar órdenes asignadas | Consulta | Alta |
| **RF018** | Permitir al Administrador consultar órdenes de servicio | Consulta | Alta |
| **RF019** | Permitir al Administrador actualizar órdenes de servicio | Modificación | Alta |
| **RF020** | Permitir al Administrador enviar correos electrónicos (JavaMail) | Comunicación | Alta |
| **RF021** | Permitir al Administrador consultar estadísticas y gráficas | Analítica | Media |

### Módulo 3: Gestión de Servicios (Portal Cliente)
| ID | Requerimiento Funcional | Tipo | Prioridad |
| :--- | :--- | :--- | :--- |
| **RF022** | Permitir al Cliente solicitar un servicio técnico | Solicitud | Alta |
| **RF023** | Permitir al Cliente consultar el estado de sus servicios | Consulta | Alta |
| **RF024** | Permitir al Cliente consultar el histórico de servicios | Consulta | Alta |
| **RF025** | Permitir al Cliente actualizar su perfil | Actualización | Alta |

---

## 3. Requerimientos No Funcionales (RNF01 – RNF11)

| ID | Requisito No Funcional | Categoría | Prioridad |
| :--- | :--- | :--- | :--- |
| **RNF01** | Control de acceso basado en roles de usuario (RBAC) | Seguridad | Alta |
| **RNF02** | Interfaz amigable e intuitiva orientada al usuario final | Usabilidad | Alta |
| **RNF03** | Tiempos de consulta y respuesta menores a 3 segundos | Eficiencia | Media |
| **RNF04** | Trazabilidad y registro de transacciones del sistema | Seguridad | Alta |
| **RNF05** | Disponibilidad continua 24/7 en entorno web | Fiabilidad | Alta |
| **RNF06** | Integridad referencial y confidencialidad de los datos | Seguridad | Alta |
| **RNF07** | Capacidad de integración mediante interfaces definidas (OAuth / SMTP) | Compatibilidad | Media |
| **RNF08** | Documentación técnica y de usuario completa y actualizada | Usabilidad | Media |
| **RNF09** | Compatibilidad con los principales navegadores modernos | Portabilidad | Media |
| **RNF10** | Mensajes de validación y error claros ante fallos | Usabilidad | Media |
| **RNF11** | Restricción estricta de funciones administrativas a usuarios autorizados | Seguridad | Alta |

---

## 4. Modelo de Datos (11 Tablas)

El esquema relacional completo está disponible en [`database/umts_schema_and_demo.sql`](../database/umts_schema_and_demo.sql).

| Tabla | Descripción | Relación principal |
| :--- | :--- | :--- |
| `personas` | Datos personales y de contacto de clientes, administradores y técnicos | Entidad base (`id_cliente`) |
| `usuarios` | Credenciales de acceso, última conexión y estado de cuenta | `N:1` con `personas` |
| `roles` | Catálogo de roles (`Cliente`, `Administrador`, `Secretaria`, `Tecnico`) | Catálogo RBAC |
| `usuarios_roles` | Tabla puente de asignación de roles por usuario | `N:M` entre `usuarios` y `roles` |
| `correos` | Direcciones de correo electrónico únicas por persona | `N:1` con `personas` |
| `direcciones` | Ubicaciones detalladas (casa, edificio, conjunto, centro comercial) | `N:1` con `personas` |
| `servicios` | Catálogo de servicios técnicos, descripción, precio y estado | Catálogo de servicios |
| `solicitudes_servicio` | Órdenes solicitadas con fechas de solicitud, programación y cierre | `N:1` con `personas` y `servicios` |
| `asignaciones_tecnicos` | Asignación de técnicos a cada solicitud de servicio y observaciones | `N:1` con `solicitudes_servicio` y `usuarios` |
| `feedback_servicio` | Calificación numérica y comentarios del cliente por servicio | `N:1` con `solicitudes_servicio` |
| `tokens_recuperacion` | Tokens temporales con expiración para recuperación de contraseña | `N:1` con `usuarios` |

---

## 5. Diagramas de Ingeniería de Software

### Casos de Uso
| Configuración Central | Administración de Órdenes | Gestión de Servicios |
| :---: | :---: | :---: |
| ![Casos de Uso - Configuración Central](diagrams/casos-uso-configuracion.png) | ![Casos de Uso - Administración de Órdenes](diagrams/casos-uso-ordenes.png) | ![Casos de Uso - Gestión de Servicios](diagrams/casos-uso-servicios.png) |

### Diagrama de Clases UML
![Diagrama de Clases UML](diagrams/clases-uml.png)

### Diagrama de Componentes
![Diagrama de Componentes](diagrams/componentes.png)

### Diagrama de Despliegue
![Diagrama de Despliegue](diagrams/despliegue.png)

---

## 6. Aseguramiento de Calidad y Entregables del Ciclo de Vida

El proyecto fue documentado y validado siguiendo estándares de ingeniería de software:
- **Especificación IEEE 830** y **Documento de Especificación de Arquitectura (DEA)**.
- **Estimación Scrum**, **Historias de Usuario** y **Cronograma de iteraciones**.
- **Plan de Pruebas de Aceptación (CP001 – CP025):** cobertura funcional completa de los 25 casos de prueba correspondientes a los 3 módulos del sistema.
- **Evaluación de calidad bajo norma ISO/IEC 25010** (funcionalidad, fiabilidad, usabilidad, eficiencia, mantenibilidad, portabilidad y seguridad).
- **Manuales entregables:** Manual Técnico, Manual de Instalación, Manual de Implantación, Manual de Capacitación y Manual de Usuario.
