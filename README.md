# TaskFlow API

API REST de gestión de tareas y categorías, con estadísticas y autenticación mediante JWT.

## Módulos

| Sección | Tema | Implementación |
| --- | --- | --- |
| 1.1 | Configuración e implementación inicial | [Proyecto Maven](pom.xml), [clase principal](src/main/java/com/taskflow/api/ApiApplication.java) y [configuración](src/main/resources/application.yaml). |
| 1.2 | TaskFlow API | [Controladores](src/main/java/com/taskflow/api/controller) para tareas, categorías, estadísticas y estado de la API. |
| 2.1 | Introducción a JPA y persistencia de datos | [Entidades JPA](src/main/java/com/taskflow/api/model) de tareas, categorías y cuentas. |
| 2.2 | Transición a MySQL y repositorios JPA | [Configuración de MySQL](src/main/resources/application.yaml) y [repositorios](src/main/java/com/taskflow/api/repository). |
| 3.1 | Diseño REST, DTOs y ResponseEntity | [DTOs](src/main/java/com/taskflow/api/dto) y [controladores REST](src/main/java/com/taskflow/api/controller). |
| 3.2 | Documentación con Swagger y OpenAPI 3 | [Configuración de Swagger](src/main/java/com/taskflow/api/config/SwaggerConfig.java). |
| 4.1 | Manejo global de excepciones y validaciones | [Manejador global](src/main/java/com/taskflow/api/exception/GlobalExceptionHandler.java) y [DTOs con validación](src/main/java/com/taskflow/api/dto). |
| 5.1 | Spring Security y JWT | [Configuración de seguridad](src/main/java/com/taskflow/api/config/SecurityConfig.java), [registro e inicio de sesión](src/main/java/com/taskflow/api/controller/AuthController.java) y [provisión y validación de JWT](src/main/java/com/taskflow/api/security). |
| 5.2 | Políticas CORS para clientes externos | [Orígenes permitidos](src/main/resources/application.yaml) y [filtro CORS global](src/main/java/com/taskflow/api/config/SecurityConfig.java). |

## Ejecución local

Usa Java 17 y una instancia de MySQL. Crea una base de datos y configura estas variables antes de iniciar la aplicación.

| Variable | Valor |
| --- | --- |
| `TASKFLOW_DB_URL` | URL JDBC de tu base de datos. Si se omite, se usa la URL local definida en la configuración. |
| `TASKFLOW_DB_USER` | Usuario de MySQL. |
| `TASKFLOW_DB_PASSWORD` | Contraseña de MySQL. |
| `TASKFLOW_JWT_SECRET` | Clave JWT en Base64. Puedes generar una con `openssl rand -base64 32`. |

Ejecuta `./mvnw spring-boot:run`. Con la aplicación en ejecución, abre [Swagger UI](http://localhost:8081/swagger-ui/index.html) o consulta el [documento OpenAPI](http://localhost:8081/v3/api-docs).

Para ejecutar las pruebas, usa `./mvnw test`.


## CORS

La API permite solicitudes de navegador desde `http://localhost:3000` y `http://localhost:5173`. Ajusta `taskflow.security.cors.allowed-origins` para tus clientes. Las solicitudes preflight de orígenes permitidos se procesan antes de JWT. Las rutas protegidas siguen requiriendo un token en la solicitud efectiva.

```bash
curl -i -X OPTIONS http://localhost:8081/api/v1/tasks \
  -H 'Origin: http://localhost:3000' \
  -H 'Access-Control-Request-Method: POST' \
  -H 'Access-Control-Request-Headers: Authorization, Content-Type'
```
