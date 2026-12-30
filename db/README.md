# Base de datos
Scripts SQL versionados: `001_crear_animal.sql`, `002_...`. Las credenciales nunca se suben al repositorio.

## Conectar Tomcat con tu MySQL
La conexión está en `src/main/webapp/META-INF/context.xml`. Solo falta darle tu clave:

1. En IntelliJ: *Run > Edit Configurations > Tomcat > VM options*.
2. Agrega, con tu clave de MySQL:
   ```
   -Dpoliperros.db.clave=TU_CLAVE
   ```
3. No marques *Store as project file*, para que la clave se quede en tu máquina.

Si tu configuración es distinta, agrega también lo que necesites:

| Opción | Valor si no la pones |
|---|---|
| `-Dpoliperros.db.usuario=` | `root` |
| `-Dpoliperros.db.url=` | `jdbc:mysql://localhost:3306/poliperros` |

Para comprobarlo, abre http://localhost:8080/GR01SCRUM26B/animales: debe mostrar el listado.
