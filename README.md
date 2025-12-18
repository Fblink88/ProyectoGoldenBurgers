# Golden Burgers - Sistema Completo de Gestión

**Golden Burgers** es un sistema integral de gestión para restaurantes de comida rápida que incluye una aplicación web administrativa, una aplicación móvil para clientes Android y un backend de microservicios escalable.

---

## Descripción del Proyecto

Sistema completo para la gestión de un restaurante de hamburguesas que permite:

- **Administración web**: Gestión de productos, pedidos, ventas, clientes y trabajadores
- **App móvil Android**: Pedidos en línea, seguimiento en tiempo real y pagos integrados
- **Backend microservicios**: Arquitectura escalable con Spring Boot y Oracle Autonomous Database

---

## Arquitectura del Sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                     CLIENTES / USUARIOS                         │
└────────────┬──────────────────────────┬─────────────────────────┘
             │                          │
      ┌──────▼──────┐          ┌────────▼────────┐
      │  Frontend   │          │   App Móvil     │
      │   Web       │          │    Android      │
      │  React +    │          │   Kotlin +      │
      │   Vite      │          │    Compose      │
      └──────┬──────┘          └────────┬────────┘
             │                          │
             └──────────┬───────────────┘
                        │
                ┌───────▼────────┐
                │  API GATEWAY   │ ← Firebase Auth
                │   Port 8080    │ ← JWT Tokens
                └───────┬────────┘
                        │
      ┌─────────────────┼─────────────────┐
      │                 │                 │
┌─────▼─────┐    ┌──────▼──────┐   ┌─────▼─────┐
│ Gestión   │    │  Gestión    │   │  Gestión  │
│ Usuarios  │    │  Catálogo   │   │  Pedidos  │
│ Port 8081 │    │  Port 8084  │   │ Port 8083 │
└─────┬─────┘    └──────┬──────┘   └─────┬─────┘
      │                 │                 │
      └─────────────────┼─────────────────┘
                        │
                ┌───────▼────────┐
                │    Gestión     │
                │    Ventas      │
                │   Port 8082    │
                └───────┬────────┘
                        │
                ┌───────▼────────┐
                │    Gestión     │
                │   Contacto     │
                │   Port 8085    │
                └───────┬────────┘
                        │
                ┌───────▼────────┐
                │  Oracle Cloud  │
                │  Autonomous DB │
                │   + Wallet     │
                └────────────────┘
```

---

## Componentes del Sistema

### Frontend Web (appBurger-React)

**Tecnologías:**

- React 19.1.1
- Vite 7.1.7
- Firebase Authentication
- Axios para peticiones HTTP
- React Router DOM para navegación

**Características:**

- Panel de administración con dashboard
- Gestión de productos (CRUD completo)
- Gestión de pedidos en tiempo real
- Gestión de clientes y trabajadores
- Gestión de ventas y reportes
- Sistema de autenticación con roles (ADMIN, Trabajador, Cliente)
- Catálogo de productos para clientes
- Carrito de compras
- Sistema de checkout con integración de Mercado Pago

**Estructura:**

```
appBurger-React/
├── src/
│   ├── pages/
│   │   ├── admin/          # Páginas administrativas
│   │   │   ├── dashboard.jsx
│   │   │   ├── gestionProductos.jsx
│   │   │   ├── gestionPedidos.jsx
│   │   │   ├── gestionVenta.jsx
│   │   │   ├── gestionClientes.jsx
│   │   │   └── gestionTrabajadores.jsx
│   │   └── client/         # Páginas de clientes
│   │       ├── InicioPag.jsx
│   │       ├── CatalogoPag.jsx
│   │       ├── CarroPag.jsx
│   │       ├── CheckOut.jsx
│   │       └── MiPerfilPag.jsx
│   ├── components/
│   │   ├── HeaderComp.jsx
│   │   ├── FooterComp.jsx
│   │   └── ProtectedRoute.jsx
│   ├── services/          # Servicios API
│   │   ├── catalogoService.js
│   │   ├── pedidosService.js
│   │   ├── usuariosService.js
│   │   └── ventaService.js
│   ├── config/
│   │   ├── firebase.js    # Configuración Firebase desde .env
│   │   └── api.js         # URL base del API Gateway
│   └── styles/            # Estilos CSS
├── .env.example           # Plantilla de variables de entorno
└── CONFIGURACION.md       # Guía de configuración
```

**Rutas principales:**

- `/` - Página de inicio
- `/catalogo` - Catálogo de productos
- `/carrito` - Carrito de compras
- `/checkout` - Proceso de pago
- `/login` - Autenticación
- `/admin/dashboard` - Panel administrativo
- `/admin/productos` - Gestión de productos
- `/admin/pedidos` - Gestión de pedidos
- `/admin/ventas` - Gestión de ventas

---

### Backend Microservicios (backGoldenBurgers)

**Tecnologías:**

- Spring Boot 3.3.5 - 3.5.7
- Java 21
- Oracle Autonomous Database
- Firebase Admin SDK
- JWT para autenticación interna
- Mercado Pago SDK
- Maven 3.8+

**Arquitectura de Microservicios:**

#### API Gateway (Puerto 8080)

**Responsabilidades:**

- Punto de entrada único para todas las peticiones
- Autenticación con Firebase
- Generación de JWT tokens internos
- Enrutamiento a microservicios
- CORS y seguridad

**Endpoints principales:**

```
POST /auth/login              # Login con Firebase
POST /auth/refresh            # Refresh JWT token
POST /auth/logout             # Logout
GET  /health                  # Health check

# Proxy a microservicios:
/usuarios/**    → Gestión de Usuarios (8081)
/catalogo/**    → Gestión de Catálogo (8084)
/pedidos/**     → Gestión de Pedidos (8083)
/ventas/**      → Gestión de Ventas (8082)
/contacto/**    → Gestión de Contacto (8085)
```

#### Gestión de Usuarios (Puerto 8081)

**Responsabilidades:**

- CRUD de clientes
- CRUD de trabajadores
- Gestión de direcciones
- Gestión de ciudades disponibles
- Perfiles de usuario

**Endpoints principales:**

```
# Clientes
GET    /clientes                    # Listar todos los clientes
GET    /clientes/{id}               # Obtener cliente por ID
GET    /clientes/firebase/{uid}     # Obtener cliente por Firebase UID
POST   /clientes                    # Crear nuevo cliente
PUT    /clientes/{id}               # Actualizar cliente
DELETE /clientes/{id}               # Eliminar cliente

# Trabajadores
GET    /trabajadores                # Listar todos los trabajadores
GET    /trabajadores/{id}           # Obtener trabajador por ID
POST   /trabajadores                # Crear nuevo trabajador
PUT    /trabajadores/{id}           # Actualizar trabajador
DELETE /trabajadores/{id}           # Eliminar trabajador

# Direcciones
GET    /direcciones/cliente/{id}    # Direcciones de un cliente
POST   /direcciones                 # Crear dirección
PUT    /direcciones/{id}            # Actualizar dirección
DELETE /direcciones/{id}            # Eliminar dirección

# Ciudades
GET    /ciudades                    # Listar ciudades disponibles
```

#### Gestión de Catálogo (Puerto 8084)

**Responsabilidades:**

- CRUD de productos
- Gestión de categorías
- Control de stock
- Imágenes de productos

**Endpoints principales:**

```
# Productos
GET    /productos                   # Listar todos los productos
GET    /productos/{id}              # Obtener producto por ID
GET    /productos/categoria/{id}    # Productos por categoría
GET    /productos/disponibles       # Solo productos con stock
POST   /productos                   # Crear nuevo producto
PUT    /productos/{id}              # Actualizar producto
DELETE /productos/{id}              # Eliminar producto

# Categorías
GET    /categorias                  # Listar categorías
POST   /categorias                  # Crear categoría
PUT    /categorias/{id}             # Actualizar categoría
DELETE /categorias/{id}             # Eliminar categoría
```

#### 🛒 Gestión de Pedidos (Puerto 8083)

**Responsabilidades:**

- CRUD de pedidos
- Seguimiento de estado de pedidos
- Detalles de pedidos
- Asignación a trabajadores

**Endpoints principales:**

```
# Pedidos
GET    /pedidos                     # Listar todos los pedidos
GET    /pedidos/{id}                # Obtener pedido por ID
GET    /pedidos/cliente/{id}        # Pedidos de un cliente
GET    /pedidos/estado/{estado}     # Pedidos por estado
POST   /pedidos                     # Crear nuevo pedido
PUT    /pedidos/{id}                # Actualizar pedido
PUT    /pedidos/{id}/estado         # Cambiar estado del pedido
DELETE /pedidos/{id}                # Cancelar pedido

# Estados de Pedido
GET    /estados-pedido              # Listar estados disponibles
```

#### Gestión de Ventas (Puerto 8082)

**Responsabilidades:**

- Registro de ventas
- Generación de boletas
- Integración con Mercado Pago
- Devoluciones
- Reportes y estadísticas

**Endpoints principales:**

```
# Ventas
GET    /ventas                      # Listar todas las ventas
GET    /ventas/{id}                 # Obtener venta por ID
GET    /ventas/cliente/{id}         # Ventas de un cliente
GET    /ventas/fecha/{fecha}        # Ventas por fecha
POST   /ventas                      # Registrar nueva venta
PUT    /ventas/{id}                 # Actualizar venta

# Boletas
GET    /boletas                     # Listar boletas
GET    /boletas/{id}                # Obtener boleta por ID
GET    /boletas/venta/{id}          # Boleta de una venta
POST   /boletas                     # Generar boleta
GET    /boletas/{id}/pdf            # Descargar boleta en PDF

# Devoluciones
GET    /devoluciones                # Listar devoluciones
POST   /devoluciones                # Crear devolución
PUT    /devoluciones/{id}           # Actualizar devolución

# Mercado Pago
POST   /pagos/crear-preferencia     # Crear preferencia de pago
POST   /pagos/webhook               # Webhook de Mercado Pago
GET    /pagos/{id}/estado           # Estado de un pago

# Dashboard
GET    /dashboard/ventas-totales    # Total de ventas
GET    /dashboard/ventas-mes        # Ventas del mes
GET    /dashboard/productos-top     # Productos más vendidos
```

#### Gestión de Contacto (Puerto 8085)

**Responsabilidades:**

- Formulario de contacto
- Mensajes de clientes
- Notificaciones

**Endpoints principales:**

```
GET    /mensajes                    # Listar mensajes
GET    /mensajes/{id}               # Obtener mensaje por ID
POST   /mensajes                    # Enviar mensaje
PUT    /mensajes/{id}/leido         # Marcar como leído
DELETE /mensajes/{id}               # Eliminar mensaje
```

**Base de Datos:**

- Oracle Autonomous Database
- Conexión mediante Oracle Wallet
- Pool de conexiones configurado
- Transacciones ACID

---

### App Móvil Android (AppMovilGoldenBurgers)

**Tecnologías:**

- Kotlin 1.9.0
- Jetpack Compose (UI moderna)
- MVVM Architecture
- Retrofit 2.9.0 (API calls)
- Firebase Authentication
- Coil (carga de imágenes)
- DataStore (persistencia local)
- Navigation Compose

**Características:**

- Autenticación con Firebase
- Catálogo de productos interactivo
- Carrito de compras
- Proceso de checkout
- Múltiples direcciones de entrega
- Selección en el mapa
- Integración con Mercado Pago
- Historial de pedidos
- Seguimiento de pedidos en tiempo real
- Perfil de usuario editable
- Sistema de favoritos
- Modo oscuro

**Arquitectura MVVM:**

```
AppMovilGoldenBurgers/
├── app/src/main/java/com/example/goldenburgers/
│   ├── model/
│   │   ├── data/              # Modelos de dominio
│   │   │   ├── Producto.kt
│   │   │   ├── Pedido.kt
│   │   │   ├── Cliente.kt
│   │   │   └── Venta.kt
│   │   ├── dto/               # DTOs para API
│   │   ├── mapper/            # Mappers DTO ↔ Domain
│   │   └── SessionManager.kt  # Gestión de sesión
│   ├── view/                  # Pantallas Compose
│   │   ├── WelcomeScreen.kt
│   │   ├── LoginScreen.kt
│   │   ├── RegisterStep1Screen.kt
│   │   ├── HomeScreen.kt
│   │   ├── CartScreen.kt
│   │   ├── CheckoutScreen.kt
│   │   ├── ProfileScreen.kt
│   │   └── OrderHistoryScreen.kt
│   ├── viewmodel/             # ViewModels
│   │   ├── LoginViewModel.kt
│   │   ├── CatalogViewModel.kt
│   │   ├── PedidoViewModel.kt
│   │   └── EditProfileViewModel.kt
│   ├── repository/            # Repositorios
│   │   ├── AuthRepository.kt
│   │   ├── ClienteRepository.kt
│   │   ├── PedidoRepository.kt
│   │   └── FavoritesRepository.kt
│   ├── service/               # API Services
│   │   ├── RetrofitClient.kt
│   │   ├── ApiGatewayService.kt
│   │   ├── CatalogoApiService.kt
│   │   └── PedidoApiService.kt
│   ├── navigation/            # Navegación
│   │   ├── AppNavigation.kt
│   │   └── AppScreens.kt
│   └── BuildConfig.kt         # Configuración centralizada
└── CONFIGURACION.md           # Guía de configuración
```

**Flujo de Usuario:**

1. **Bienvenida** → Pantalla inicial con logo
2. **Login/Registro** → Autenticación con Firebase
3. **Registro paso a paso:**
   - Paso 1: Email y contraseña
   - Paso 2: Datos personales
   - Paso 3: Dirección principal
   - Paso 5: Confirmación
4. **Home** → Catálogo de productos
5. **Carrito** → Gestión de productos
6. **Checkout** → Selección de dirección y método de pago
7. **Pago** → Integración con Mercado Pago
8. **Seguimiento** → Estado del pedido en tiempo real
9. **Perfil** → Edición de datos personales

---

## Seguridad

### Autenticación y Autorización

**Frontend Web:**

- Firebase Authentication (email/password)
- Tokens JWT almacenados en localStorage
- Rutas protegidas con ProtectedRoute
- Roles: ADMIN, Trabajador, Cliente

**Backend:**

- Firebase Admin SDK para validación de tokens
- JWT tokens internos con secret key
- Expiración de tokens: 24 horas
- Refresh tokens disponibles

**App Móvil:**

- Firebase Authentication
- JWT tokens en DataStore (encriptado)
- Auto-refresh de tokens
- Interceptors para agregar Authorization header

### Protección de Datos

- **HTTPS**: Todas las comunicaciones en producción
- **Encriptación**: Contraseñas hasheadas con Firebase
- **CORS**: Configurado en API Gateway
- **SQL Injection**: Uso de PreparedStatements
- **XSS**: Sanitización de inputs en frontend
- **Rate Limiting**: Configurado en API Gateway

---

## Instalación y Configuración

### Prerrequisitos

**Globales:**

- Git instalado
- Node.js 18+ (para frontend)
- Java 21 (para backend)
- Maven 3.8+ (para backend)
- Android Studio Koala+ (para app móvil)

**Credenciales requeridas:**

- Cuenta de Firebase (proyecto: goldenburgers-60680)
- Oracle Cloud Account (Autonomous Database)
- Cuenta de Mercado Pago (para pagos)

### Clonar el Repositorio

```bash
git clone https://github.com/Fblink88/GolgenBurgers.git
cd GolgenBurgers
```

### Frontend (appBurger-React)

**Ver guía completa:** [appBurger-React/CONFIGURACION.md](appBurger-React/CONFIGURACION.md)

```bash
cd appBurger-React

# 1. Instalar dependencias
npm install

# 2. Configurar variables de entorno
cp .env.example .env
# Editar .env con tus credenciales de Firebase

# 3. Iniciar servidor de desarrollo
npm run dev

# Aplicación disponible en: http://localhost:5173
```

**Variables requeridas en `.env`:**

```env
VITE_FIREBASE_API_KEY=tu-api-key
VITE_FIREBASE_AUTH_DOMAIN=tu-proyecto.firebaseapp.com
VITE_FIREBASE_PROJECT_ID=tu-proyecto-id
VITE_FIREBASE_STORAGE_BUCKET=tu-bucket
VITE_FIREBASE_MESSAGING_SENDER_ID=tu-sender-id
VITE_FIREBASE_APP_ID=tu-app-id
VITE_API_BASE_URL=http://localhost:8080/api
```

### Backend (backGoldenBurgers)

**Ver guía completa:** [backGoldenBurgers/CONFIGURACION.md](backGoldenBurgers/CONFIGURACION.md)

```bash
cd backGoldenBurgers

# 1. Configurar variables de entorno
cp .env.example .env
# Editar .env con tus credenciales

# 2. Descargar archivos sensibles:
#    - firebase-credentials.json (desde Firebase Console)
#    - Oracle Wallet (desde Oracle Cloud)

# 3. Iniciar todos los microservicios
./manage-services.sh start

# O iniciar manualmente cada uno:
cd API-GATEWAY && mvn spring-boot:run &
cd GESTIONUSUARIO && mvn spring-boot:run &
cd GESTIONCATALOGO/gestion-catalogo-main && mvn spring-boot:run &
cd GESTIONPEDIDO/GestionPedidos && mvn spring-boot:run &
cd GESTIONVENTA/Microservicio-Gestion-Venta && mvn spring-boot:run &
cd GESTIONCONTACTO && mvn spring-boot:run &
```

**Variables requeridas en `.env`:**

```env
JWT_SECRET=tu-jwt-secret-generado
DB_USERNAME=GOLDENBURGERSDB
DB_PASSWORD=tu-password-bd
TNS_ADMIN=/ruta/completa/al/wallet
MERCADOPAGO_ACCESS_TOKEN=tu-access-token
```

**Verificar microservicios:**

```bash
curl http://localhost:8080/health  # API Gateway
curl http://localhost:8081/actuator/health  # Gestión Usuarios
curl http://localhost:8084/actuator/health  # Gestión Catálogo
curl http://localhost:8083/actuator/health  # Gestión Pedidos
curl http://localhost:8082/actuator/health  # Gestión Ventas
curl http://localhost:8085/actuator/health  # Gestión Contacto
```

### App Móvil (AppMovilGoldenBurgers)

**Ver guía completa:** [AppMovilGoldenBurgers/CONFIGURACION.md](AppMovilGoldenBurgers/CONFIGURACION.md)

```bash
cd AppMovilGoldenBurgers

# 1. Configurar local.properties
cp local.properties.example local.properties
# Editar con la ruta de tu Android SDK

# 2. Descargar google-services.json
# Desde Firebase Console → Configuración del proyecto
# Colocar en: app/google-services.json

# 3. Configurar URL del backend
# Editar: app/src/main/java/com/example/goldenburgers/BuildConfig.kt
# - Para emulador: http://10.0.2.2:8080/api/
# - Para dispositivo: http://tu-ip-local:8080/api/

# 4. Abrir en Android Studio y ejecutar
# O compilar desde línea de comandos:
./gradlew assembleDebug
./gradlew installDebug
```

---

## Uso del Sistema

### Para Administradores (Frontend Web)

1. **Acceder a:** http://localhost:5173/login
2. **Credenciales:** Usuario ADMIN de Firebase
3. **Dashboard:** http://localhost:5173/admin/dashboard

**Funcionalidades disponibles:**

- Ver estadísticas de ventas en tiempo real
- Gestionar productos (crear, editar, eliminar)
- Ver y actualizar pedidos
- Gestionar clientes y trabajadores
- Ver reportes de ventas
- Gestionar mensajes de contacto

### Para Clientes (Frontend Web)

1. **Acceder a:** http://localhost:5173
2. **Navegar por el catálogo**
3. **Agregar productos al carrito**
4. **Realizar checkout**
5. **Pagar con Mercado Pago**

### Para Clientes (App Móvil)

1. **Instalar APK** en dispositivo Android
2. **Registrarse** con email y contraseña
3. **Completar perfil** y agregar dirección
4. **Explorar productos**
5. **Agregar al carrito**
6. **Realizar pedido**
7. **Pagar** con Mercado Pago
8. **Seguir estado** del pedido

---

## Testing

### Frontend (React)

```bash
cd appBurger-React

# Ejecutar tests
npm test

# Ver cobertura
npm run test:coverage

# Tests disponibles:
# - CarroPag.test.jsx
# - CatalogoPag.test.jsx
# - CheckOut.test.jsx
# - Login.test.jsx
# - dashboard.test.jsx
```

### Backend (Spring Boot)

```bash
cd backGoldenBurgers/API-GATEWAY

# Ejecutar tests
mvn test

# Tests de integración
mvn verify

# Ver cobertura con JaCoCo
mvn jacoco:report
```

### App Móvil (Android)

```bash
cd AppMovilGoldenBurgers

# Tests unitarios
./gradlew test

# Tests de instrumentación (requiere emulador/dispositivo)
./gradlew connectedAndroidTest

# Tests disponibles:
# - LoginViewModelTest
# - CatalogViewModelTest
# - PedidoRepositoryTest
# - HomeScreenTest
```

---

## Puertos y Servicios

| Servicio           | Puerto | URL                   |
| ------------------ | ------ | --------------------- |
| Frontend Web       | 5173   | http://localhost:5173 |
| API Gateway        | 8080   | http://localhost:8080 |
| Gestión Usuarios  | 8081   | http://localhost:8081 |
| Gestión Ventas    | 8082   | http://localhost:8082 |
| Gestión Pedidos   | 8083   | http://localhost:8083 |
| Gestión Catálogo | 8084   | http://localhost:8084 |
| Gestión Contacto  | 8085   | http://localhost:8085 |

---

## Base de Datos

**Oracle Autonomous Database**

**Tablas principales:**

```sql
-- Usuarios
CLIENTES
TRABAJADORES
DIRECCIONES_CLIENTES
CIUDADES

-- Catálogo
PRODUCTOS
CATEGORIAS_PRODUCTO

-- Pedidos
PEDIDOS
DETALLES_PEDIDO
ESTADOS_PEDIDO

-- Ventas
VENTAS
BOLETAS
DEVOLUCIONES

-- Contacto
MENSAJES_CONTACTO
```

**Diagrama ER:** Ver documentación de cada microservicio

---

## Tecnologías Utilizadas

### Frontend

- **React** 19.1.1 - Biblioteca UI
- **Vite** 7.1.7 - Build tool
- **React Router DOM** - Navegación
- **Axios** - Peticiones HTTP
- **Firebase** - Autenticación
- **Bootstrap** - Estilos

### Backend

- **Spring Boot** 3.3.5 - 3.5.7 - Framework
- **Java** 21 - Lenguaje
- **Oracle JDBC** - Conexión BD
- **Firebase Admin SDK** - Autenticación
- **JWT** - Tokens
- **Mercado Pago SDK** - Pagos
- **Maven** - Gestión de dependencias

### App Móvil

- **Kotlin** 1.9.0 - Lenguaje
- **Jetpack Compose** - UI moderna
- **Retrofit** 2.9.0 - API calls
- **Coil** - Carga de imágenes
- **DataStore** - Persistencia
- **Navigation Compose** - Navegación
- **Firebase Auth** - Autenticación

### Base de Datos

- **Oracle Autonomous Database** - Base de datos principal
- **Oracle Wallet** - Conexión segura

### Infraestructura

- **Firebase** - Autenticación y hosting
- **Oracle Cloud** - Base de datos
- **Mercado Pago** - Procesamiento de pagos

---

## Solución de Problemas

### Frontend no se conecta al backend

```bash
# Verificar que el API Gateway esté corriendo
curl http://localhost:8080/health

# Verificar la URL en .env
cat .env | grep VITE_API_BASE_URL

# Verificar CORS en el navegador (abrir consola del navegador)
```

### App móvil no se conecta

```bash
# Para emulador Android, usar:
# http://10.0.2.2:8080/api/

# Para dispositivo físico, obtener IP de tu computadora:
ipconfig getifaddr en0  # macOS
ipconfig               # Windows
ifconfig              # Linux

# Actualizar BuildConfig.kt con la IP correcta
```

### Error de Firebase

```bash
# Verificar que firebase-credentials.json existe
ls -la API-GATEWAY/src/main/resources/firebase-credentials.json

# Verificar que google-services.json existe (Android)
ls -la app/google-services.json

# Descargar desde Firebase Console si no existen
```

### Error de Oracle Database

```bash
# Verificar que TNS_ADMIN apunta al wallet
echo $TNS_ADMIN

# Verificar archivos del wallet
ls -la $TNS_ADMIN

# Debe contener: cwallet.sso, ewallet.p12, sqlnet.ora, tnsnames.ora
```

---

## 🤝 Contribuir

1. Fork el repositorio
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

**Estándares de código:**

- Frontend: ESLint + Prettier
- Backend: Google Java Style Guide
- App Móvil: Kotlin Coding Conventions

---

## 📝 Licencia

Este proyecto es privado.

---

## Equipo

**Proyecto desarrollado por:** Fabián Basaes Olmos - Camilo Calderón

**Contacto:** fabian.basaes@gmail.com - cam.calderono@duocuc.cl

**GIT**:  https://github.com/Fblink88 - https://github.com/Kamilo14

---

**Última actualización:** Diciembre 2025
