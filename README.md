# GR01SCRUM26B: Poliperros
Sistema web de gestión de un refugio de animales. Java Web (Servlets y JSP), monolito en 3 capas con MVC.

- `presentacion/` y `webapp/`: controladores y vistas
- `negocio/`: reglas del negocio
- `datos/`: acceso a datos (DAO)

## Requisitos
JDK 21, Maven 3.8 o superior, Tomcat 10.1, MySQL, Git, IntelliJ IDEA. Instalación en Windows y Linux: [docs/CONFIGURACION.md](docs/CONFIGURACION.md) (Omarchy: [docs/CONFIGURACION-OMARCHY.md](docs/CONFIGURACION-OMARCHY.md)).

## Ejecutar
1. `mvn verify`
2. Copiar `target/GR01SCRUM26B.war` a `webapps` de Tomcat.
3. Abrir http://localhost:8080/GR01SCRUM26B/

Reglas de trabajo en [CONTRIBUTING.md](CONTRIBUTING.md). Configuración inicial en [docs/CONFIGURACION.md](docs/CONFIGURACION.md).
