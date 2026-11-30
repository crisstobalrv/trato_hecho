# Trato Hecho — Gestión Comercial B2B Móvil

Aplicación móvil nativa desarrollada en **Kotlin y Jetpack Compose** bajo arquitectura **MVVM**, orientada a equipos de ventas en terreno. Permite gestionar carteras de clientes con geolocalización y fotografía, emitir cotizaciones con cálculo dinámico de impuestos y sincronizar datos en tiempo real con microservicios propios en **Spring Boot** y una API económica externa.

## 1. Nombre del Proyecto
**Trato Hecho** (Asignatura: Desarrollo de Aplicaciones Móviles — DSY1105).

## 2. Integrantes
* **Cristóbal**

## 3. Funcionalidades Principales
* **Autenticación y Control de Acceso por Roles:**
    * **Administrador (`admin` / `admin`):** Parametriza el porcentaje de impuesto (IVA) vigente para las cotizaciones y administra (CRUD) las cuentas de los vendedores habilitados.
    * **Vendedor (correo y contraseña registrados):** Accede a indicadores económicos diarios, gestiona clientes y administra cotizaciones.
* **Gestión de Clientes (CRUD + Recursos Nativos):** Registro, edición, listado y eliminación de clientes con captura fotográfica (Cámara) y obtención de coordenadas GPS.
* **Gestión de Cotizaciones (CRUD + Reglas de Negocio):** Creación en estado `Borrador`, edición, envío definitivo (`Enviada`, bloqueando ediciones posteriores) y eliminación, aplicando el porcentaje de IVA configurado por el administrador.
* **Persistencia Híbrida (Offline-First):** Almacenamiento local en **SQLite mediante Room** sincronizado automáticamente con **Spring Boot + H2 Database** vía **Retrofit**.
* **Consumo de API Externa:** Consulta en tiempo real del valor diario de la **UF** y el **Dólar** desde `mindicador.cl`.
* **Pruebas Unitarias:** Suite automatizada con **JUnit 4**, **MockK** y **Kotlin Coroutines Test** cubriendo la lógica de `ViewModels` y `Repositories` (>80% de cobertura).

## 4. Endpoints Utilizados

### API Externa (`mindicador.cl`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `https://mindicador.cl/api` | Obtiene los indicadores económicos del día (UF y Dólar en CLP). |

### Microservicio 1: `clientes-service` (Spring Boot — Puerto `8081`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `http://localhost:8081/api/clientes` | Lista todos los clientes registrados en H2. |
| `POST` | `http://localhost:8081/api/clientes` | Registra un nuevo cliente. |
| `PUT` | `http://localhost:8081/api/clientes/{id}` | Actualiza los datos de un cliente existente. |
| `DELETE` | `http://localhost:8081/api/clientes/{id}` | Elimina un cliente por su ID. |
| `GET` | `http://localhost:8081/api/vendedores` | Lista los vendedores creados por el administrador. |
| `POST` | `http://localhost:8081/api/vendedores` | Crea una nueva cuenta de vendedor. |
| `PUT` | `http://localhost:8081/api/vendedores/{id}` | Actualiza los datos de un vendedor. |
| `DELETE` | `http://localhost:8081/api/vendedores/{id}` | Elimina un vendedor por su ID. |

### Microservicio 2: `cotizaciones-service` (Spring Boot — Puerto `8083`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `http://localhost:8083/api/cotizaciones` | Lista todas las cotizaciones almacenadas. |
| `GET` | `http://localhost:8083/api/cotizaciones/{id}` | Obtiene el detalle de una cotización por ID. |
| `POST` | `http://localhost:8083/api/cotizaciones` | Crea una nueva cotización en estado Borrador. |
| `PUT` | `http://localhost:8083/api/cotizaciones/{id}` | Actualiza montos o cambia estado a Enviada. |
| `DELETE` | `http://localhost:8083/api/cotizaciones/{id}` | Elimina una cotización por su ID. |

## 5. Pasos para Ejecutar el Proyecto
1. **Levantar los Microservicios (IntelliJ IDEA):**
    * Ejecutar `clientes-service` (puerto `8081`) y `cotizaciones-service` (puerto `8083`).
    * Verificar en el navegador `http://localhost:8081/api/clientes` y `http://localhost:8083/api/cotizaciones`.
2. **Iniciar el Emulador y Túnel de Red (Android Studio):**
    * Encender el dispositivo virtual Android (AVD).
    * En la terminal de Android Studio ejecutar:
      ```powershell
      & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8081 tcp:8081
      & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8083 tcp:8083
      ```
3. **Ejecutar la Aplicación Móvil:**
    * Presionar **Run** en Android Studio sobre el módulo `:app`.
    * Iniciar sesión como Administrador con usuario **`admin`** y contraseña **`admin`** para crear un vendedor, luego cerrar sesión e ingresar con el correo y contraseña del vendedor creado.

## 6. Captura del APK Firmado y Llave `.jks`
* **Llave de firma:** `app/trato_hecho_key.jks`
* **Ejecutable firmado:** `app/release/app-release.apk`

![Evidencia APK Firmado y JKS](docs/captura_apk_jks.png)