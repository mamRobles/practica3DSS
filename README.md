# DSSShop: cliente Android para la tienda Spring Boot (Práctica 3, DSS)

Práctica 3 de **Diseño de Sistemas basados en Servicios**, del Máster en Ingeniería Informática de la Universidad de Granada.
Autora: María del Mar Martínez Robles · Curso 2026-2027

## 1. Descripción

**DSSShop** es una aplicación Android nativa escrita en **Java** que consume la **API REST** de la tienda de comercio electrónico desarrollada en la Práctica 1 (Spring Boot + H2). La app permite:

- ver el **catálogo** de productos (nombre y precio) en un `RecyclerView`;
- **añadir y quitar** productos de un **carrito** que se guarda en memoria;
- **comprar**: el usuario se identifica con su usuario y contraseña de la tienda, el servidor valida el pedido, calcula el total y la app muestra la confirmación;
- ver las **tiendas en un mapa** (OpenStreetMap), con la ubicación del usuario y **cómo llegar** a cada tienda;
- **gestionar productos** (añadir y eliminar), solo para usuarios con rol **ADMIN**.

Para dar servicio a la app, el backend de la P1 se amplió con nuevos endpoints REST y una configuración de seguridad específica para `/api/**`: HTTP Basic, sin estado y sin CSRF. La web Thymeleaf de la P1 sigue funcionando igual.

**El mapa usa OpenStreetMap (librería osmdroid) en lugar de Google Maps.** No requiere clave de API.

<img width="256" height="540" alt="imagen" src="https://github.com/user-attachments/assets/2457a64e-a362-49ba-b1a2-24ecbe102811" />


## 2. Requisitos

| Componente | Versión | 
|---|---|
| JDK para el backend | **21** | 
| Maven | 3.9.16  | 
| Spring Boot | 4.1.1 | 
| Android Studio | Android Studio Rabbit 2 | 2026.2.2 Patch 2 con JBR 25 |
| Android Gradle Plugin | 9.5.1 | 
| Gradle | 9.6.0 (wrapper) | 
| JDK del *daemon* de Gradle | 25 | 
| `compileSdk` | 37 | 
| `minSdk` | **26** (Android 8.0) | 
| `targetSdk` | **35** (Android 15) | 
| Nivel de Java de la app | 11 | 
| Emulador / dispositivo | Android 8.0 o superior, **con Internet**  | 

## 3. Instalación y ejecución

### 3.1 Backend (Spring Boot)

```bash
cd p1
./mvnw spring-boot:run          # Linux/macOS
mvnw.cmd spring-boot:run        # Windows
```

- Arranca en `http://localhost:8080`. La base de datos H2 se guarda en `p1/data/p1db.mv.db` y se crea sola la primera vez.
- Para comprobar que funciona, abrir `http://localhost:8080/api/products` en el navegador. 
- Para tener productos de prueba, se pueden crear desde la web (`http://localhost:8080/admin`, usuario `admin`/`admin`) o con `curl`.

### 3.2 App Android (emulador)

1. Abrir la carpeta `p3Android/` en Android Studio (*File → Open*). Esperar a que termine la sincronización de Gradle.
2. Si falta, instalar el **Android SDK Platform 37** desde *SDK Manager*.
3. Crear o arrancar un emulador (*Device Manager*) con API 26 o superior.
4. **Con el backend ya arrancado**, pulsar *Run* con la configuración `app`.
5. La app se conecta a `http://10.0.2.2:8080/`.
6. Para ver tu posición en el mapa: en el emulador, *⋮ Extended controls → Location*, elegir un punto (por ejemplo en Granada) y pulsar *Set location*.

### 3.3 App Android en un móvil físico

`10.0.2.2` solo existe dentro del emulador. 

- **Depuración por USB:** conectar el móvil con la depuración USB activada y ejecutar
  ```bash
  adb reverse tcp:8080 tcp:8080
  ```
  Después cambiar en `app/src/main/java/es/ugr/dss/dssshop/api/ApiClient.java`:
  ```java
  private static final String BASE_URL = "http://localhost:8080/";
  ```

### 3.4 Usuarios de prueba

| Usuario | Contraseña | Rol | Puede… |
|---|---|---|---|
| `admin` | `admin` | ADMIN | comprar y gestionar productos |
| `user` | `user` | USER | comprar (la gestión de productos devuelve 403) |

Están definidos en memoria en `SecurityConfig.users()`, con contraseñas en BCrypt.

## 4. Dependencias

### App Android (`p3Android/app/build.gradle.kts`)

| Dependencia | Versión | Para qué |
|---|---|---|
| `com.squareup.retrofit2:retrofit` | 2.11.0 | Cliente HTTP declarativo: la interfaz `ApiProduct` se convierte en llamadas REST. |
| `com.squareup.retrofit2:converter-gson` | 2.11.0 | Conversor JSON <-> objetos Java con **Gson**.  |
| `androidx.recyclerview:recyclerview` | 1.4.0 | Listas del catálogo, del carrito y de la gestión. |
| `org.osmdroid:osmdroid-android` | 6.1.20 | **Mapa OpenStreetMap**. **Sustituye a Google Maps API.** |

## 5. Estructura del proyecto

```
.
├── p1/                                   ← backend Spring Boot (P1 modificada)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dss/p1/
│       │   ├── P1Application.java        arranque de Spring Boot
│       │   ├── config/SecurityConfig.java   2 cadenas de seguridad (API Basic / web formulario), usuarios en memoria
│       │   ├── controller/
│       │   │   ├── ApiController.java    API REST /api (productos, tiendas, checkout)  ← usada por la app
│       │   │   ├── AdminController.java  web: panel admin y descarga SQL (P1)
│       │   │   ├── AuthController.java   web: /login (P1)
│       │   │   ├── CartController.java   web: carrito con cookie (P1)
│       │   │   ├── ProductController.java web: catálogo, búsqueda, alta/edición/borrado (P1)
│       │   │   └── ViewController.java   web: página de inicio (P1)
│       │   ├── model/Producto.java       entidad JPA (id, name, price)
│       │   ├── repository/ProductRepo.java  Spring Data JPA
│       │   └── service/
│       │       ├── ProductoService.java  lógica de productos
│       │       └── DatabaseExportService.java  exportar BD a SQL (P1)
│       └── resources/
│           ├── application.properties    H2, JPA, Thymeleaf
│           └── templates/*.html          vistas Thymeleaf de la P1
│
└── p3Android/                            ← app Android (proyecto Android Studio "DSSShop")
    ├── build.gradle.kts, settings.gradle.kts, gradle/libs.versions.toml
    └── app/
        ├── build.gradle.kts              SDKs y dependencias
        └── src/main/
            ├── AndroidManifest.xml       permisos, cleartext, 4 activities
            ├── java/es/ugr/dss/dssshop/
            │   ├── MainActivity.java     catálogo + botones + acceso a gestión (verificación de ADMIN)
            │   ├── CartActivity.java     carrito, diálogo de credenciales y checkout
            │   ├── MapActivity.java      mapa OSM, ubicación, tiendas e indicaciones
            │   ├── AdminActivity.java    añadir y eliminar productos (ADMIN)
            │   ├── api/
            │   │   ├── ApiClient.java    instancia única de Retrofit (URL base + Gson)
            │   │   └── ApiProduct.java   interfaz Retrofit con los 5 endpoints
            │   ├── adapter/
            │   │   ├── ProductAdapter.java       filas del catálogo (botón Añadir)
            │   │   ├── CartAdapter.java          filas del carrito (botón Quitar + total)
            │   │   └── AdminProductAdapter.java  filas de gestión (botón Eliminar)
            │   └── model/
            │       ├── Product.java      producto (id, name, price)
            │       ├── Cart.java         carrito estático en memoria
            │       └── Store.java        tienda (name, lat, lon)
            └── res/
                ├── layout/activity_main.xml, activity_cart.xml, activity_map.xml,
                │          activity_admin.xml, item_product.xml, item_cart.xml
                ├── values/ (strings, colors, themes), values-night/, xml/, drawable/, mipmap-*/
```

## 6. Endpoints de la API utilizados

URL base: `http://localhost:8080` (desde el emulador: `http://10.0.2.2:8080`). Todas las respuestas son JSON.

| Método | Ruta | Autenticación / rol | Cuerpo de la petición | Respuesta | Códigos |
|---|---|---|---|---|---|
| GET | `/api/products` | Pública | — | Lista de productos ordenada por nombre | 200 |
| GET | `/api/stores` | Pública | — | Lista fija de tiendas | 200 |
| POST | `/api/checkout` | Autenticada por cualquier usuario | `{"items":[{"productId":1,"quantity":2}]}` (`quantity` opcional, por defecto 1) | `username`, `items`, `total` | 200, 400, 401 |
| POST | `/api/products` | Autenticada por **ADMIN** | `{"name":"…","price":…}` | Producto creado | 201, 400, 401, 403 |
| DELETE | `/api/products/{id}` | Autenticada por **ADMIN** | — | Sin cuerpo | 204, 404, 401, 403 |

Errores 400/404 devueltos por el controlador: `{"error": "mensaje"}`. Los 401 y 403 los genera Spring Security y no llevan cuerpo JSON.

### `GET /api/products`
```bash
curl http://localhost:8080/api/products
```
Ejemplo de resultado:
```json
[{"id":1,"name":"Ratón","price":12.5},{"id":2,"name":"Teclado","price":19.99}]
```

### `GET /api/stores`
```bash
curl http://localhost:8080/api/stores
```
Ejemplo de resultado:
```json
[{"name":"Tango Bar Granada","lat":37.17682169613821,"lon":-3.6089943048461643},
 {"name":"Café Fútbol","lat":37.17237669859643,"lon":-3.5969862029986657},
 {"name":"Restaurante Chikito","lat":37.1720404714834,"lon":-3.5977276925021227}]
```

### `POST /api/checkout`
```bash
curl -u user:user -H "Content-Type: application/json" \
     -d '{"items":[{"productId":1,"quantity":2},{"productId":2}]}' \
     http://localhost:8080/api/checkout
```
Ejemplo de resultado:
```json
{"username":"user",
 "items":[{"id":1,"name":"Ratón","price":12.5,"quantity":2},
          {"id":2,"name":"Teclado","price":19.99,"quantity":1}],
 "total":44.99}
```

- 400 `{"error":"El carrito está vacío"}` si `items` falta o está vacío.
- 400 `{"error":"Producto o cantidad no válidos: 99"}` si un id no existe o la cantidad es ≤ 0.
- 401 sin credenciales o con credenciales incorrectas.

### `POST /api/products`
```bash
curl -i -u admin:admin -H "Content-Type: application/json" \
     -d '{"name":"Auriculares","price":29.9}' \
     http://localhost:8080/api/products
```
Ejemplo de resultado:
```json
{"id":3,"name":"Auriculares","price":29.9}
```
- 201 Created.
- 400 si `name` falta o está en blanco, o si `price` falta o es negativo.
- 401 con credenciales incorrectas.
- **403** con `user:user`.

### `DELETE /api/products/{id}`
```bash
curl -i -u admin:admin -X DELETE http://localhost:8080/api/products/3
```
- 204 No Content (sin cuerpo).
- 404 `{"error":"No existe ningún producto con id 3"}`.
- 401 / **403** como en el alta.

## 7. Capturas

<img width="224" height="410" alt="imagen" src="https://github.com/user-attachments/assets/4075fbb2-81cb-415b-b02c-973032fffeee" />
 · <img width="233" height="519" alt="imagen" src="https://github.com/user-attachments/assets/c5b55d71-6b45-44bf-beef-a28b9d38b09a" />
· <img width="211" height="141" alt="imagen" src="https://github.com/user-attachments/assets/bb875b0a-58b1-42dd-97c6-27fa593e0a09" />
 · <img width="229" height="519" alt="imagen" src="https://github.com/user-attachments/assets/ec741032-ff72-4cfd-ab4f-fe9a5aba5137" />
 · <img width="238" height="529" alt="imagen" src="https://github.com/user-attachments/assets/3c304e6e-e0c7-4ba9-bf7d-97bb221692a9" />
 · <img width="234" height="525" alt="imagen" src="https://github.com/user-attachments/assets/f8521f99-081f-41e0-9c8c-ad0e060d9319" />
 · <img width="236" height="532" alt="imagen" src="https://github.com/user-attachments/assets/5ab8c29e-3605-4fb3-bf33-d330da23e62b" />
