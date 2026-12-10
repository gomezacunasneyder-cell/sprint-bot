# TaskFlow API

API REST de gestión de tareas desarrollada en el curso de Spring Boot.

**🚀 Despliegue en producción:** https://taskflow-api-prod-v2x3.onrender.com/swagger-ui.html

## Tecnologías
- Java 17 y Spring Boot 4.2 (Maven)
- Spring Data JPA con MySQL (contenedor Docker `mysql-db`)
- Spring Security con JWT (JJWT 0.11.5) y roles ADMIN, DEV y USER
- springdoc-openapi (Swagger UI)

## Sesiones del curso
| Fecha | Sesión | Tema |
|---|---|---|
| 24 nov | 1.1 | Proyecto base y health check |
| 25 nov | 1.2 | Manejo de dependencias y Java Beans (estadísticas) |
| 26 nov | 2.1 | Persistencia con JPA: entidad, repositorio, servicio y controlador de tareas |
| 27 nov | 2.2 | Migración a MySQL y categorías |
| 30 nov | 3.1 | Diseño de API REST: DTOs y ResponseEntity |
| 1 dic | 3.2 | Documentación con Swagger / OpenAPI |
| 2 dic | 4.1 | Manejo global de excepciones y validaciones |
| 3 dic | 5.1 | Spring Security, JWT y roles |
| 4 dic | 5.2 | Políticas CORS |

## Cómo ejecutarla
1. Encender MySQL: `docker run --name mysql-db -e MYSQL_ROOT_PASSWORD=12345678 -p 3306:3306 -d mysql:8` (la primera vez) o encender el contenedor en Docker Desktop.
2. Abrir el proyecto en IntelliJ y ejecutar `ApiApplication`.
3. La API queda en http://localhost:8081 y Swagger en http://localhost:8081/swagger-ui/index.html

## Usuarios de prueba
| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| dev | dev123 | DEV |
| user | user123 | USER (recibe 403) |

## CORS
Orígenes permitidos: `http://localhost:3000` y `http://localhost:5173` (configurables en `application.yaml`).

## Despliegue en la nube (Sesión 6.1)
- **URL pública (Swagger UI):** https://taskflow-api-prod-v2x3.onrender.com/swagger-ui.html
- **URL base de la API:** https://taskflow-api-prod-v2x3.onrender.com
- **Base de datos:** MySQL en Aiven Cloud (conexión SSL).
- **Contenedor:** `Dockerfile` multi-etapa (Maven → JRE 17, `-Xmx384m` para el plan de 512 MB).
- **Hosting:** Render (Web Service, runtime Docker, plan Free).
- **Perfil:** `application-prod.yaml`, activado con `SPRING_PROFILES_ACTIVE=prod`.
- **Variables de entorno en Render:** `SPRING_PROFILES_ACTIVE`, `SPRING_DB_URL`, `SPRING_DB_USER`, `SPRING_DB_PASSWORD`.

### Cómo probar el despliegue
1. Abrir la URL de Swagger UI.
2. `POST /api/v1/auth/register` para crear usuarios (`role`: ADMIN, DEV o USER; por defecto USER).
3. `POST /api/v1/auth/login` → copiar el `token` → botón **Authorize**.
4. Tareas (`/api/v1/tasks`) y categorías (`/api/v1/categories`): solo ADMIN y DEV; un USER recibe **403**.

> Plan gratuito de Render: tras 15 minutos sin tráfico el servicio se duerme y la primera petición tarda ~50 s.
