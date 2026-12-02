# Pastelería Mil Sabores - Backend

API REST de la tienda en línea Pastelería Mil Sabores. Evaluación Parcial 3 de DSY1104 Desarrollo FullStack II (Duoc UC).

Entrega el catálogo de productos, la autenticación con JWT, la gestión de usuarios y el registro de compras (boletas) al frontend en React: [pagina-pasteleria](https://github.com/fernaanndo/pagina-pasteleria).

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 y Spring Boot 4.2 | Aplicación y API REST |
| Spring Data JPA | Acceso a la base de datos |
| MySQL 8.4 en Docker | Base de datos persistente (volumen `mysql_data`) |
| Spring Security y JWT (jjwt) | Autenticación sin estado y permisos por rol |
| BCrypt | Encriptación de contraseñas |
| springdoc-openapi | Documentación Swagger |
| JUnit 5, Mockito y H2 | Pruebas |

## Requisitos

- JDK 21
- Docker Desktop

Maven no hace falta instalarlo: el proyecto trae el wrapper `mvnw`.

## Cómo ejecutar

1. Levantar la base de datos:

   ```
   docker compose up -d
   ```

2. Iniciar la aplicación:

   ```
   ./mvnw spring-boot:run
   ```

   En Windows: `mvnw.cmd spring-boot:run`.

3. Abrir Swagger en <http://localhost:8080/swagger-ui.html>.

La primera vez que arranca, la aplicación crea las tablas y carga 8 categorías, 16 productos y 3 usuarios de prueba. Los datos se conservan aunque se detenga el contenedor.

Si aparece el error `release version 21 not supported`, la terminal está usando otra versión de Java. En macOS se corrige con:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `ana.perez@duoc.cl` | `admin123` |
| Vendedor | `carlos.munoz@profesor.duoc.cl` | `vende123` |
| Cliente | `maria.gonzalez@gmail.com` | `cliente1` |

## Endpoints

Ruta base: `/api/v1`. Los errores se responden siempre con el formato `{ "mensaje": "..." }`.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/auth/login` | Público | Inicia sesión y entrega el token |
| POST | `/auth/registro` | Público | Registra un cliente |
| GET | `/auth/me` | Con token | Datos del usuario del token |
| POST | `/auth/refresh` | Con token | Renueva el token |
| GET | `/categorias` | Público | Lista las categorías |
| GET | `/productos` | Público | Lista los productos |
| GET | `/productos/{codigo}` | Público | Detalle de un producto |
| POST | `/productos` | Administrador | Crea un producto |
| PUT | `/productos/{codigo}` | Administrador | Actualiza un producto |
| DELETE | `/productos/{codigo}` | Administrador | Elimina un producto |
| GET | `/usuarios` | Administrador | Lista los usuarios |
| GET | `/usuarios/{run}` | Administrador | Detalle de un usuario |
| POST | `/usuarios` | Administrador | Crea un usuario con cualquier rol |
| PUT | `/usuarios/{run}` | Administrador | Actualiza un usuario |
| DELETE | `/usuarios/{run}` | Administrador | Elimina un usuario |
| POST | `/boletas` | Con token | Registra una compra y descuenta el stock |
| GET | `/boletas` | Administrador y Vendedor | Lista las órdenes |
| GET | `/boletas/{id}` | Administrador y Vendedor | Detalle de una orden |

## Cómo probar un endpoint protegido en Swagger

1. Ejecutar `POST /api/v1/auth/login` con el correo y la contraseña de un usuario de prueba.
2. Copiar el valor de `token` de la respuesta.
3. Pulsar **Authorize**, pegar el token y confirmar.

El token dura 60 minutos.

## Estructura

```
src/main/java/cl/duoc/pasteleria
├── config       Datos iniciales y configuración de Swagger
├── controller   Endpoints REST
├── dto          Objetos que entran y salen de la API
├── exception    Excepciones propias y manejo global de errores
├── model        Entidades JPA
├── repository   Repositorios Spring Data
├── security     JWT, filtro de autenticación, reglas por rol y CORS
└── service      Lógica de negocio
```

## Configuración

Los valores por defecto sirven para desarrollo local. Se pueden cambiar con variables de entorno:

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/pasteleria...` | Conexión a MySQL |
| `DB_USER` | `root` | Usuario de la base |
| `DB_PASSWORD` | la definida en `compose.yml` | Contraseña de la base |
| `JWT_SECRET` | clave de desarrollo | Clave para firmar los tokens (mínimo 32 caracteres) |
| `CORS_ORIGENES` | `http://localhost:5173` | Orígenes del frontend permitidos |

La clave JWT y la contraseña de la base que vienen por defecto son solo para desarrollo local. En un despliegue deben definirse con las variables de entorno.

## Pruebas

```
./mvnw test
```

Son 10 pruebas: 3 unitarias de la compra (`BoletaServiceTest`, con Mockito) y 7 de integración de la API (`ApiIntegracionTest`). Usan una base H2 en memoria, por lo que no necesitan Docker ni modifican los datos de MySQL.

## Conexión con el frontend

En el proyecto `pagina-pasteleria`, el archivo `.env` debe quedar así:

```
VITE_API_URL=http://localhost:8080/api/v1
VITE_USE_MOCK=false
```

Con el backend corriendo, se inicia el frontend con `npm run dev` y se abre <http://localhost:5173>.

## Ramas

- `main`: versión de entrega.
- `develop`: integración del trabajo del equipo.
- `felipe` y `fernando`: ramas de trabajo de cada integrante, unidas a `develop` mediante pull requests.

## Equipo

- Felipe: base del proyecto, base de datos, entidades, manejo de errores, catálogo de productos y Swagger.
- Fernando: seguridad JWT, datos iniciales, autenticación, usuarios, boletas y pruebas.
