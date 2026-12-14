
# PETSALUD - Desarrollo Backend II

## Información del proyecto

- Estudiante: Patricio Muñoz
- Carrera: Analista Programador Computacional
- Institución: Duoc UC
- Asignatura: Desarrollo Backend II (PBY2202)
- Evaluación: Sumativa Semana 8

## Descripción

API REST para la Clínica Veterinaria PETSALUD, orientada a la gestión de usuarios, mascotas, citas veterinarias, expedientes médicos, productos, ventas, recompensas y notificaciones.

El proyecto incorpora documentación estandarizada mediante OpenAPI, visualización interactiva con Swagger UI y navegación entre recursos mediante HATEOAS, manteniendo las funcionalidades de negocio y seguridad desarrolladas previamente.

## Tecnologías utilizadas

- Java 21 LTS
- Spring Boot 3.3.6
- Spring Security
- Spring Data JPA
- Spring HATEOAS
- Springdoc OpenAPI
- Swagger UI
- Hibernate
- MySQL
- H2 Database
- Maven Wrapper
- JUnit 5
- Mockito
- MockMvc
- Spring Security Test
- JaCoCo 0.8.12
- Postman
- Git y GitHub
- Visual Studio Code

## Requisitos

- JDK 21.
- MySQL Server.
- Git.
- IDE compatible con Java.

Maven Wrapper está incluido en el proyecto, por lo que no se requiere una instalación independiente de Maven.

## Configuración de MySQL

Crear la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS petsalud_semana8
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Hibernate genera y actualiza las tablas automáticamente al iniciar la aplicación.

## Variables de entorno

Configurar las credenciales desde PowerShell:

```powershell
$env:DB_USERNAME = "root"
$cred = Get-Credential -UserName "root" -Message "Credenciales de MySQL"
$env:DB_PASSWORD = $cred.GetNetworkCredential().Password
```

Las credenciales reales no deben almacenarse en el repositorio.

## Ejecución del backend

Desde Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Desde Linux o macOS, después de configurar las variables de entorno correspondientes:

```bash
./mvnw spring-boot:run
```

URL base:

http://localhost:8080

## Documentación OpenAPI y Swagger UI

La API dispone de 44 operaciones HTTP documentadas, distribuidas en ocho controladores.

Se utilizaron las anotaciones @Operation y @ApiResponses para describir las operaciones y sus códigos de respuesta.

Swagger UI:

http://localhost:8080/swagger-ui.html

Especificación OpenAPI:

http://localhost:8080/v3/api-docs

El archivo exportado se encuentra en:

docs/openapi.json

Para actualizarlo con el backend en ejecución:

```powershell
curl.exe --fail http://localhost:8080/v3/api-docs -o .\docs\openapi.json
```

## Implementación HATEOAS

Se incorporaron EntityModel, CollectionModel y clases ensambladoras para representar los recursos de la API mediante enlaces hipermedia.

Los enlaces permiten descubrir recursos relacionados sin depender exclusivamente del conocimiento previo de sus rutas.

Por ejemplo, una cita veterinaria puede incluir enlaces hacia:

- Su propio recurso.
- La mascota asociada.
- Las citas de la mascota.
- Los expedientes médicos relacionados.

Las colecciones incluyen enlaces de navegación mediante la propiedad _links.

Las operaciones de eliminación que devuelven HTTP 204 no contienen cuerpo de respuesta.

El acceso a los recursos enlazados continúa sujeto a las restricciones de seguridad.

## Módulos implementados

| Módulo | OpenAPI | HATEOAS |
|---|---|---|
| Usuarios | Sí | Sí |
| Mascotas | Sí | Sí |
| Citas | Sí | Sí |
| Expedientes médicos | Sí | Sí |
| Productos | Sí | Sí |
| Ventas | Sí | Sí |
| Recompensas | Sí | Sí |
| Notificaciones | Sí | Sí |

## Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/citas | Listar todas las citas |
| GET | /api/citas/{id} | Obtener una cita |
| POST | /api/citas | Agendar una cita |
| GET | /api/mascotas/{id} | Obtener una mascota |
| GET | /api/expedientes | Listar expedientes médicos |
| POST | /api/expedientes | Agregar registro médico |
| GET | /api/productos | Listar productos |
| GET | /api/ventas | Listar ventas |
| POST | /api/ventas | Registrar una venta |
| GET | /api/recompensas/usuario/{usuarioId} | Consultar recompensas |
| GET | /api/usuarios/{id} | Consultar usuario |
| GET | /api/notificaciones/usuario/{usuarioId} | Consultar notificaciones |

La documentación completa de las 44 operaciones se encuentra disponible en Swagger UI y en docs/openapi.json.

## Seguridad implementada

- Autenticación HTTP Basic.
- Almacenamiento de contraseñas mediante BCrypt.
- Autorización basada en roles.
- Control de acceso por propietario.
- Restricciones mediante @PreAuthorize.
- Sesiones STATELESS.
- Protección de contraseñas en respuestas JSON.
- Denegación de rutas no contempladas.

Roles disponibles:

- CLIENTE
- VETERINARIO
- ADMIN

Las cuentas privilegiadas deben ser configuradas por un operador autorizado.

### Validaciones de seguridad realizadas

| Escenario | Resultado |
|---|---|
| Solicitudes sin autenticación a rutas protegidas | HTTP 401 |
| Cliente intentando listar todos los usuarios | HTTP 403 |
| Cliente consultando su propio perfil | HTTP 200 |
| Administrador consultando recursos autorizados | HTTP 200 |

## Validación mediante Postman

La especificación docs/openapi.json fue importada correctamente en Postman, generando una colección de solicitudes.

Se realizaron consultas autenticadas sobre citas, mascotas, expedientes médicos, ventas, productos y recompensas, verificando respuestas exitosas y enlaces HATEOAS.

Para reproducir las pruebas:

1. Iniciar el backend.
2. Importar docs/openapi.json en Postman.
3. Configurar la URL base http://localhost:8080.
4. Seleccionar Basic Auth en las solicitudes protegidas.
5. Introducir las credenciales de una cuenta autorizada.
6. Ejecutar las solicitudes.

## Pruebas automatizadas

Las pruebas utilizan H2 y herramientas de testing de Spring Boot.

Ejecutar las pruebas:

```powershell
.\mvnw.cmd clean test
```

Ejecutar la verificación completa:

```powershell
.\mvnw.cmd clean verify
```

## Resultados finales

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 155 |
| Pruebas aprobadas | 155 |
| Fallos | 0 |
| Errores | 0 |
| Pruebas omitidas | 0 |
| Tasa de aprobación | 100% |
| Clases analizadas por JaCoCo | 31 |
| Operaciones HTTP documentadas | 44 |
| Controladores documentados | 8 |
| Compilación | BUILD SUCCESS |

## Cobertura de código

| Métrica | Cubiertas | No cubiertas | Cobertura |
|---|---:|---:|---:|
| Instrucciones | 2133 | 948 | 69,23% |
| Ramas | 135 | 35 | 79,41% |
| Líneas | 495 | 231 | 68,18% |

Para visualizar el reporte JaCoCo:

```powershell
Invoke-Item .\target\site\jacoco\index.html
```

Reportes generados:

- target/surefire-reports/
- target/site/jacoco/

La aprobación de todas las pruebas no implica una cobertura total ni garantiza la ausencia de defectos.

## Estructura del proyecto

```text
PBY2202-Semana8-PETSALUD/
|-- .mvn/
|-- docs/
|   |-- openapi.json
|-- src/
|   |-- main/
|   |   |-- java/com/petsalud/backendpetsalud/
|   |   |   |-- assembler/
|   |   |   |-- controller/
|   |   |   |-- entity/
|   |   |   |-- repository/
|   |   |   |-- security/
|   |   |   |-- service/
|   |   |-- resources/
|   |-- test/
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- .gitignore
|-- README.md
```

## Mejoras incorporadas en Semana 8

- Documentación de las 44 operaciones REST.
- Integración de Swagger UI.
- Implementación de enlaces hipermedia.
- Incorporación de ensambladores de recursos.
- Representación de colecciones mediante CollectionModel.
- Incorporación de consultas generales de citas y expedientes.
- Adaptación de pruebas automatizadas al formato HAL.
- Exportación de la especificación OpenAPI.
- Validación de operaciones mediante Postman.
- Verificación de las restricciones de autenticación y autorización.

## Limitaciones y mejoras futuras

- Implementar HTTPS para proteger las credenciales durante su transmisión.
- Incorporar DTO para controlar los datos expuestos.
- Centralizar el manejo de excepciones.
- Ampliar la cobertura de pruebas de controladores y enlaces HATEOAS.
- Incorporar validaciones automatizadas de la especificación OpenAPI.
- Mantener sincronizada la documentación con los cambios del código.
- Incorporar controles de concurrencia en citas e inventario.

## Contexto académico

Proyecto desarrollado para la evaluación sumativa de Semana 8 de Desarrollo Backend II, sobre el código base proporcionado por Duoc UC.

La integración de OpenAPI y HATEOAS busca mejorar la comprensión, navegación, interoperabilidad y mantenimiento de la API REST.
