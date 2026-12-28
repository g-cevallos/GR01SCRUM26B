# Cómo trabajamos

## Ramas
| Rama | Uso | Sale de | Entra a |
|---|---|---|---|
| `main` | Código estable, una versión por sprint | | |
| `develop` | Integración | | `main` (fin del sprint) |
| `feature/…` | Funcionalidad | `develop` | `develop` |
| `fix/…` | Corrección | `develop` | `develop` |
| `chore/…` `docs/…` `test/…` `refactor/…` | Mantenimiento | `develop` | `develop` |
| `hotfix/…` | Corrección urgente | `main` | `main` y luego `develop` |

Nombre: `tipo/id-descripcion`, en minúsculas y con guiones. Ejemplo: `feature/12-registrar-animal`.

## Commits
`tipo: descripción AB#id`. Ejemplo: `feat: validar campos del registro AB#15`.

## Flujo
1. `git switch develop && git pull`
2. `git switch -c feature/12-registrar-animal`
3. TDD: prueba que falla, código, refactor. Verificar con `mvn verify`.
4. `git push -u origin HEAD` y abrir Pull Request hacia `develop`.
5. Aprueba otro integrante y el pipeline pasa. Integrar con **Squash and merge**.

## Cierre del sprint
Pull Request de `develop` a `main` con **Create a merge commit** (no squash). Luego crear la etiqueta `sprint-1`, `sprint-2`, etc.

## Windows y Linux
Linux y el pipeline distinguen mayúsculas de minúsculas; Windows no. Escribir los nombres de archivos, JSP y CSS exactamente igual en el código y en el disco.
