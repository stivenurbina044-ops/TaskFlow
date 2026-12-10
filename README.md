# TaskFlow API

API REST de gestión de tareas y categorías, con estadísticas y autenticación mediante JWT.

## Despliegue en Render

Prueba la API pública en [Swagger UI de TaskFlow](https://taskflow-mw5u.onrender.com/swagger-ui.html). La API usa MariaDB en Layerbase.

### Cuentas de prueba

| Usuario | Contraseña de prueba | Rol |
| --- | --- | --- |
| `MariaDB` | `Maria123` | `USER` |
| `Yeison` | `Yeison123` | `USER` |
| `Fray` | `Frayden2006` | `ADMIN` |
| `Fabio` | `Fabio12345` | `DEVELOPER` |

Usa `POST /api/v1/auth/login` en Swagger para iniciar sesión con una de estas cuentas de prueba.

## Ejecución local

El proyecto requiere Java 17 y MySQL. La configuración predeterminada usa el puerto HTTP `8081` y una base de datos MySQL local llamada `taskflowdb`.

| Variable | Descripción |
| --- | --- |
| `TASKFLOW_DB_URL` | URL JDBC opcional. El valor predeterminado apunta a `localhost:3306/taskflowdb`. |
| `TASKFLOW_DB_USER` | Usuario de MySQL. El valor predeterminado es `root`. |
| `TASKFLOW_DB_PASSWORD` | Contraseña del usuario de MySQL. |
| `TASKFLOW_JWT_SECRET` | Clave de firma JWT en Base64. El comando `openssl rand -base64 32` genera una clave para desarrollo local. |

Con MySQL en ejecución y las variables configuradas, la API se inicia desde la raíz del proyecto.

```bash
./mvnw spring-boot:run
```

La documentación interactiva está disponible en [Swagger UI](http://localhost:8081/swagger-ui/index.html) y la especificación en [OpenAPI JSON](http://localhost:8081/v3/api-docs).

## Prueba manual con Swagger

1. En `POST /api/v1/auth/register`, registrar una cuenta de prueba con un nombre único y una contraseña de al menos ocho caracteres. Se espera `201 Created`.
2. En `POST /api/v1/auth/login`, enviar el mismo usuario y contraseña. Se espera `200 OK` con el campo `token`.
3. En **Authorize**, pegar el token para que Swagger envíe el encabezado `Authorization: Bearer …`.
4. En `GET /api/v1/health`, comprobar que la respuesta incluya `"status": "UP"`.
5. En `POST /api/v1/tasks`, crear una tarea con el siguiente JSON. Se espera `201 Created` con la cabecera `Location`. Una consulta a `GET /api/v1/tasks` debe incluir la tarea creada.

```json
{
  "title": "Verificar TaskFlow",
  "description": "Probar la creación y el listado de tareas"
}
```

Una solicitud a `GET /api/v1/tasks` sin token debe devolver `401 Unauthorized`.

## Verificación de CORS

Los orígenes predeterminados son `http://localhost:3000` y `http://localhost:5173`. Se configuran en `taskflow.security.cors.allowed-origins`.

```bash
curl -i -X OPTIONS http://localhost:8081/api/v1/tasks \
  -H 'Origin: http://localhost:3000' \
  -H 'Access-Control-Request-Method: POST' \
  -H 'Access-Control-Request-Headers: Authorization, Content-Type'
```

El preflight debe devolver `200 OK` y `Access-Control-Allow-Origin: http://localhost:3000`. Al repetir la consulta con `Origin: http://localhost:4000`, se espera un `403 Forbidden` sin esa cabecera.

## Pruebas automatizadas

```bash
./mvnw test
```

Las pruebas de integración usan H2 en memoria y cubren autenticación JWT y CORS. Pueden ejecutarse sin una instancia de MySQL.

## Módulos

| Sección | Tema | Implementación |
| --- | --- | --- |
| 1.1 | Configuración e implementación inicial | [Proyecto Maven](pom.xml), [clase principal](src/main/java/com/taskflow/api/ApiApplication.java) y [configuración](src/main/resources/application.yaml). |
| 1.2 | Inyección de dependencias y estadísticas | [Servicio de estadísticas](src/main/java/com/taskflow/api/service/TaskStatsService.java) y [controlador](src/main/java/com/taskflow/api/controller/StatsController.java). |
| 2.1 | Introducción a JPA y persistencia de datos | [Entidades JPA](src/main/java/com/taskflow/api/model) de tareas, categorías y cuentas. |
| 2.2 | Transición a MySQL y repositorios JPA | [Configuración de MySQL](src/main/resources/application.yaml) y [repositorios](src/main/java/com/taskflow/api/repository). |
| 3.1 | Diseño REST, DTOs y ResponseEntity | [DTOs](src/main/java/com/taskflow/api/dto) y [controladores REST](src/main/java/com/taskflow/api/controller). |
| 3.2 | Documentación con Swagger y OpenAPI 3 | [Configuración de Swagger](src/main/java/com/taskflow/api/config/SwaggerConfig.java). |
| 4.1 | Manejo global de excepciones y validaciones | [Manejador global](src/main/java/com/taskflow/api/exception/GlobalExceptionHandler.java) y [DTOs con validación](src/main/java/com/taskflow/api/dto). |
| 5.1 | Spring Security y JWT | [Configuración de seguridad](src/main/java/com/taskflow/api/config/SecurityConfig.java), [registro e inicio de sesión](src/main/java/com/taskflow/api/controller/AuthController.java) y [provisión y validación de JWT](src/main/java/com/taskflow/api/security). |
| 5.2 | Políticas CORS para clientes externos | [Orígenes permitidos](src/main/resources/application.yaml) y [filtro CORS global](src/main/java/com/taskflow/api/config/SecurityConfig.java). |
