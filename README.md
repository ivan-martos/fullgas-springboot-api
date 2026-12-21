# Fullgas API

API REST para registrar salidas en bici y caminatas, con estadísticas y logros. Hecha con Java 21, Spring Boot, Hibernate, PostgreSQL y Docker.

![Portada de Swagger UI de Fullgas](docs/img/swagger-portada.png)

## Índice

1. [Introducción](#1-introducción)
2. [Qué hace la aplicación](#2-qué-hace-la-aplicación)
3. [Tecnologías y herramientas](#3-tecnologías-y-herramientas)
4. [Estructura del proyecto](#4-estructura-del-proyecto)
5. [Spring e Hibernate en este proyecto](#5-spring-e-hibernate-en-este-proyecto)
6. [Levantar el servidor con Docker](#6-levantar-el-servidor-con-docker)
7. [Usar la API desde el navegador (Swagger)](#7-usar-la-api-desde-el-navegador-swagger)
8. [Ejecutar y usar la API sin Docker o desde código](#8-ejecutar-y-usar-la-api-sin-docker-o-desde-código)
9. [Endpoints](#9-endpoints)
10. [Pruebas](#10-pruebas)
11. [Problemas frecuentes](#11-problemas-frecuentes)
12. [Limitaciones y mejoras pendientes](#12-limitaciones-y-mejoras-pendientes)
13. [Conclusión](#13-conclusión)

---

## 1. Introducción

Soy alumno de 2º de DAM (Desarrollo de Aplicaciones Multiplataforma) y con Fullgas estoy aprendiendo a construir un backend con **Spring Boot**, a guardar datos con **Hibernate** y a desplegarlo con **Docker**.

La idea es sencilla: cada usuario crea su cuenta, apunta sus salidas en bici o a pie y consulta sus estadísticas y logros. Quería ir un paso más allá del CRUD básico y añadir usuarios, seguridad con tokens, validaciones, pruebas y un entorno que se pueda levantar en cualquier ordenador.

No tiene interfaz gráfica propia: es una API que se prueba desde Swagger y que más adelante podría usar una app móvil o una web.

## 2. Qué hace la aplicación

- Registro e inicio de sesión con contraseña cifrada (BCrypt) y token JWT.
- Crear, consultar, modificar y borrar actividades.
- Filtrar actividades por tipo (`BICI` o `CAMINATA`).
- Cada usuario solo puede ver y tocar **sus propias** actividades.
- Estadísticas: total de actividades, kilómetros totales y por tipo, ruta más larga y velocidad media.
- Logros:

| Logro | Cómo se consigue |
|---|---|
| Primeros pasos | Registrar 1 actividad |
| Constante | Registrar 5 actividades |
| Centenario | Acumular 100 km o más |
| Ruta larga | Hacer una ruta de más de 50 km |
| Doble vida | Tener actividades en bici y caminando |
| Racha de 3 días | Salir 3 días seguidos |

## 3. Tecnologías y herramientas

| Tecnología | Para qué la uso |
|---|---|
| Java 21 | Lenguaje del proyecto |
| Spring Boot 4 | Arranca la aplicación e incluye el servidor Tomcat |
| Spring Web MVC | Controladores REST y conversión a JSON |
| Spring Data JPA + Hibernate | Guardar objetos Java en la base de datos |
| Spring Security + JJWT | Proteger las rutas con tokens JWT |
| Spring Validation | Rechazar datos incorrectos |
| PostgreSQL 16 | Base de datos en Docker |
| H2 | Base de datos en memoria para ejecutar sin Docker |
| Springdoc / Swagger UI | Documentar y probar la API desde el navegador |
| JUnit 5 + Mockito | Pruebas automáticas |
| Maven | Dependencias y compilación |
| Docker + Docker Compose | Levantar la API y la base de datos juntas |

**Herramientas de apoyo:** IntelliJ IDEA para programar, Git y GitHub (una rama por funcionalidad y *pull requests*), Swagger UI para probar, y documentación y asistentes de IA para resolver dudas mientras aprendo.

## 4. Estructura del proyecto

```text
fullgas/
├── Dockerfile              # Cómo se construye la imagen de la API
├── Docker-compose.yml      # API + PostgreSQL
├── pom.xml                 # Dependencias de Maven
├── docs/img/               # Capturas de este README
└── src/
    ├── main/java/com/ivanmartos/fullgas/
    ├── main/resources/application.properties
    └── test/java/com/ivanmartos/fullgas/
```

Todas las clases están en el mismo paquete. Por su función se agrupan así:

| Capa | Clases | Responsabilidad |
|---|---|---|
| Arranque | `FullgasApplication` | Punto de entrada |
| Controladores | `AuthController`, `ActividadController` | Reciben las peticiones HTTP |
| Servicios | `UsuarioService`, `ActividadService` | Lógica de negocio |
| Repositorios | `UsuarioRepository`, `ActividadRepository` | Acceso a la base de datos |
| Entidades | `Usuario`, `Actividad` | Tablas de la base de datos |
| Enumerados | `TipoActividad`, `Rol` | Valores fijos |
| Records | `RegistroRequest`, `LoginRequest`, `LoginResponse`, `UsuarioRespuesta`, `Estadisticas`, `Logro` | Datos que entran y salen |
| Seguridad | `SecurityConfig`, `JwtFiltro`, `JwtService` | Autenticación |
| Otros | `ManejadorErrores`, `OpenApiConfig`, `CargaDatos` | Errores, Swagger y datos de ejemplo |

`CargaDatos` está **desactivada** (su `@Component` está comentado), así que la base de datos empieza vacía.

### Recorrido de una petición

```mermaid
flowchart LR
    C[Cliente] --> F[JwtFiltro y Spring Security]
    F --> CT[Controlador]
    CT --> S[Servicio]
    S --> R[Repositorio]
    R --> DB[(PostgreSQL o H2)]
```

## 5. Spring e Hibernate en este proyecto

**Inyección de dependencias.** No creo los servicios con `new`. Spring los crea y los pasa por el constructor, por ejemplo `ActividadController` recibe un `ActividadService`.

**Entidades.** Con `@Entity`, Hibernate convierte una clase en una tabla. `@Id` y `@GeneratedValue` generan la clave primaria.

**Relaciones.** Un usuario puede tener muchas actividades. En `Actividad` se indica con `@ManyToOne`, que crea una clave foránea hacia `Usuario`. El `@JsonIgnore` evita que el usuario (con su contraseña cifrada) salga en el JSON.

**Repositorios.** Spring Data genera las consultas a partir del nombre del método. `findByIdAndUsuario` busca una actividad por su id **y** por su dueño, por eso nadie puede leer las de otro.

**Creación de tablas.** Con `spring.jpa.hibernate.ddl-auto=update`, Hibernate crea o amplía las tablas al arrancar, sin escribir SQL.

**JWT.** El proceso es:

1. Te registras y la contraseña se guarda cifrada.
2. Inicias sesión y recibes un token válido durante 24 horas.
3. En cada petición privada envías la cabecera `Authorization: Bearer <token>`.

El servidor no guarda sesiones.

## 6. Levantar el servidor con Docker

### Requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado y abierto.
- Git.
- Los puertos `8080` y `5432` libres.

No hace falta tener Java ni Maven instalados: se compila dentro de Docker.

### Pasos

```bash
git clone https://github.com/ivan-martos/fullgas-springboot-api.git
cd fullgas-springboot-api
docker compose -f Docker-compose.yml up --build
```

La primera vez tarda más porque descarga imágenes y dependencias. Cuando en la consola aparezca `Started FullgasApplication`, abre:

**http://localhost:8080/swagger-ui.html**

### Qué hace cada archivo

El `Dockerfile` tiene dos etapas:

1. **Compilar:** una imagen con Maven y Java 21 genera el `.jar` (sin ejecutar las pruebas).
2. **Ejecutar:** una imagen más ligera, solo con Java, arranca ese `.jar`.

`Docker-compose.yml` levanta dos contenedores:

| Servicio | Contenedor | Puerto | Descripción |
|---|---|---|---|
| `db` | `fullgas-db` | 5432 | PostgreSQL 16 |
| `api` | `fullgas-api` | 8080 | La aplicación |

Dentro de Docker, la API se conecta a la base de datos usando el nombre del servicio (`db`), no `localhost`. Las variables de entorno del compose sustituyen la configuración de H2 por la de PostgreSQL. Los datos se guardan en el volumen `pgdata`.

### Comandos útiles

```bash
# Arrancar en segundo plano
docker compose -f Docker-compose.yml up -d --build

# Ver el estado y los logs de la API
docker compose -f Docker-compose.yml ps
docker compose -f Docker-compose.yml logs -f api

# Parar (los datos se conservan)
docker compose -f Docker-compose.yml down

# Parar y BORRAR la base de datos
docker compose -f Docker-compose.yml down -v

# Entrar en PostgreSQL
docker exec -it fullgas-db psql -U postgres -d fullgas
```

Dentro de `psql`: `\dt` lista las tablas y `\q` sale.

## 7. Usar la API desde el navegador (Swagger)

Con el servidor arrancado, entra en http://localhost:8080/swagger-ui.html.

### Paso 1: registrarse

Abre `POST /api/auth/registro`, pulsa **Try it out**, pega esto y pulsa **Execute**:

```json
{
  "nombre": "Ana",
  "email": "ana@example.com",
  "password": "secreto123"
}
```

![Endpoints de autenticación](docs/img/swagger-auth.png)

### Paso 2: iniciar sesión

En `POST /api/auth/login`:

```json
{
  "email": "ana@example.com",
  "password": "secreto123"
}
```

Copia el valor de `token` de la respuesta.

### Paso 3: autorizarse

Pulsa el botón **Authorize** (arriba a la derecha) y pega **solo el token**, sin escribir `Bearer`.

### Paso 4: usar las actividades

En `POST /api/actividades`:

```json
{
  "tipo": "BICI",
  "distanciaKm": 25.5,
  "duracionMinutos": 80,
  "fecha": "2026-12-20",
  "notas": "Vía verde"
}
```

Después prueba `GET /api/actividades`, `/estadisticas` y `/logros`.

![Endpoints de actividades](docs/img/swagger-actividades.png)

Al final de la página, **Schemas** muestra la forma de los datos:

![Esquemas de la API](docs/img/swagger-schemas.png)

La especificación en formato JSON está en http://localhost:8080/v3/api-docs.

## 8. Ejecutar y usar la API sin Docker o desde código

### Desde IntelliJ IDEA

1. Abre la carpeta del proyecto y espera a que Maven descargue las dependencias.
2. Comprueba que el SDK del proyecto es Java 21.
3. Ejecuta `FullgasApplication` con el botón ▶.

### Desde la terminal (necesita JDK 21)

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux o macOS
./mvnw spring-boot:run
```

Se abre igual en http://localhost:8080/swagger-ui.html. No uses a la vez Docker y esta opción, porque las dos ocupan el puerto 8080.

> Sin Docker se usa **H2 en memoria**: al parar la aplicación se pierden los datos.

### Desde PowerShell

```powershell
$base = "http://localhost:8080/api"

# Registro (solo la primera vez)
$registro = @{ nombre = "Ana"; email = "ana@example.com"; password = "secreto123" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/auth/registro" -ContentType "application/json" -Body $registro

# Login
$login = @{ email = "ana@example.com"; password = "secreto123" } | ConvertTo-Json
$token = (Invoke-RestMethod -Method Post -Uri "$base/auth/login" -ContentType "application/json" -Body $login).token

# Petición protegida
Invoke-RestMethod -Uri "$base/actividades" -Headers @{ Authorization = "Bearer $token" }
```

### Desde un programa Java

Este ejemplo inicia sesión y pide las actividades. No forma parte del proyecto: guárdalo aparte como `ClienteFullgas.java` y ejecútalo con `java ClienteFullgas.java`. El usuario tiene que estar ya registrado.

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ClienteFullgas {
    public static void main(String[] args) throws Exception {
        String base = "http://localhost:8080/api";
        HttpClient cliente = HttpClient.newHttpClient();

        HttpRequest login = HttpRequest.newBuilder(URI.create(base + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"email\":\"ana@example.com\",\"password\":\"secreto123\"}"))
                .build();
        String respuesta = cliente.send(login, HttpResponse.BodyHandlers.ofString()).body();

        // Extracción sencilla para el ejemplo; en una app real se usaría una librería JSON
        String token = respuesta.split("\"token\":\"")[1].split("\"")[0];

        HttpRequest actividades = HttpRequest.newBuilder(URI.create(base + "/actividades"))
                .header("Authorization", "Bearer " + token)
                .build();
        System.out.println(cliente.send(actividades, HttpResponse.BodyHandlers.ofString()).body());
    }
}
```

## 9. Endpoints

| Método | Ruta | Descripción | Token | Respuesta correcta |
|---|---|---|---|---|
| POST | `/api/auth/registro` | Crear cuenta | No | 201 |
| POST | `/api/auth/login` | Obtener token | No | 200 |
| GET | `/api/actividades` | Listar (admite `?tipo=BICI`) | Sí | 200 |
| POST | `/api/actividades` | Crear actividad | Sí | 201 |
| GET | `/api/actividades/{id}` | Consultar una | Sí | 200 |
| PUT | `/api/actividades/{id}` | Modificar | Sí | 200 |
| DELETE | `/api/actividades/{id}` | Borrar | Sí | 204 |
| GET | `/api/actividades/estadisticas` | Estadísticas | Sí | 200 |
| GET | `/api/actividades/logros` | Logros | Sí | 200 |

### Validaciones y errores

- El nombre, el email y la contraseña son obligatorios. La contraseña necesita 6 caracteres como mínimo.
- La distancia y la duración deben ser mayores que 0.
- El tipo y la fecha son obligatorios, y la fecha no puede ser futura.

| Código | Cuándo aparece |
|---|---|
| 400 | Datos no válidos |
| 401 | Falta el token, no es válido, ha caducado o el login es incorrecto |
| 404 | La actividad no existe o es de otro usuario |
| 409 | El email ya está registrado |

En los errores de validación, `ManejadorErrores` devuelve cada campo con su mensaje:

```json
{
  "distanciaKm": "La distancia debe ser mayor que 0"
}
```

## 10. Pruebas

```bash
# Windows
.\mvnw.cmd test

# Linux o macOS
./mvnw test
```

- `ActividadServiceTest`: comprueba estadísticas, rachas y logros. Usa Mockito para simular el repositorio, así no necesita base de datos.
- `FullgasApplicationTests`: comprueba que la aplicación arranca.

## 11. Problemas frecuentes

| Problema | Posible solución |
|---|---|
| `Cannot connect to the Docker daemon` | Abre Docker Desktop y espera a que arranque |
| `port is already allocated` | Otro programa usa el 8080 o el 5432 (por ejemplo, un PostgreSQL local). Ciérralo o cambia el número de la izquierda en `ports` |
| La API falla al principio y se reinicia | PostgreSQL puede no estar listo todavía. Revisa los logs; `restart: unless-stopped` la vuelve a arrancar |
| Los cambios de código no se ven | Vuelve a arrancar con `--build` |
| Error 401 en Swagger | Haz login otra vez y repite **Authorize** |

## 12. Limitaciones y mejoras pendientes

Es un proyecto de aprendizaje y **no está preparado para producción**:

- La contraseña de PostgreSQL está escrita en `Docker-compose.yml`.
- La clave JWT por defecto está en `application.properties` y el compose no define `JWT_SECRET`. Habría que pasarla como variable de entorno.
- El puerto de PostgreSQL queda publicado en el ordenador.
- La consola H2 está activada en la configuración, pero Spring Security la bloquea.
- Existe el rol `ADMIN`, pero todavía no tiene funciones.
- `Actividad` se usa a la vez como entidad y como datos de entrada. Sería mejor separar un DTO.

Próximos pasos que me gustaría dar:

- Añadir un `healthcheck` a PostgreSQL.
- Usar un archivo `.env` para las claves.
- Mejorar la gestión de errores.
- Añadir paginación y pruebas de los controladores.
- Crear una app Android o una web que consuma la API.

## 13. Conclusión

Con Fullgas he practicado cómo encajan las piezas de un backend: una petición pasa por la seguridad, el controlador, el servicio y el repositorio hasta llegar a la base de datos.

Con **Spring** he trabajado la inyección de dependencias y la separación por capas. Con **Hibernate**, cómo una clase se convierte en una tabla y cómo se relacionan los datos. Con **Docker**, a levantar la aplicación y PostgreSQL con un solo comando, y la diferencia entre un contenedor (que se puede borrar) y un volumen (que conserva los datos).

Me queda bastante por aprender, sobre todo en seguridad y pruebas, pero el proyecto es una buena base para seguir mejorando.
