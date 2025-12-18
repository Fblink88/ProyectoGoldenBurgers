# ⚙️ Configuración del Backend - Golden Burgers

## 📋 Requisitos Previos

- **Java 21** instalado
- **Maven 3.8+** instalado
- **Oracle Wallet** descargado desde Oracle Cloud
- **Credenciales de Firebase** (firebase-credentials.json)
- Acceso a las credenciales del proyecto (contactar al equipo)

---

## 🔐 Variables de Entorno Requeridas

Todas las credenciales se manejan mediante el archivo `.env` que **NO se sube a Git**.

### 1. Copiar el archivo de ejemplo

```bash
cd backGoldenBurgers
cp .env.example .env
```

### 2. Editar el archivo `.env` con tus credenciales

```env
# JWT Secret - Token interno entre microservicios
# Generar con: openssl rand -hex 32
JWT_SECRET=tu-jwt-secret-generado-aqui

# Base de datos Oracle Autonomous Database
DB_USERNAME=GOLDENBURGERSDB
DB_PASSWORD=tu-password-real-aqui

# Ruta absoluta al wallet de Oracle
# macOS/Linux: /Users/tu-usuario/Desktop/Proyectos/GoldenBurgers/backGoldenBurgers/wallet
# Windows: C:/Proyectos/GoldenBurgers/backGoldenBurgers/wallet
TNS_ADMIN=/ruta/completa/al/wallet

# Mercado Pago Access Token
# Desarrollo: Usar TEST token (APP_USR-...)
# Producción: Usar PRODUCTION token
MERCADOPAGO_ACCESS_TOKEN=tu-access-token-aqui
```

---

## 📁 Archivos de Configuración Sensibles

### Firebase Credentials (firebase-credentials.json)

**Ubicación actual:**
- `API-GATEWAY/src/main/resources/firebase-credentials.json`
- `GESTIONCATALOGO/gestion-catalogo-main/src/main/resources/firebase-credentials.json`

**Estado de seguridad:**
✅ Archivos están en `.gitignore` y NO se suben a Git
✅ Solo los desarrolladores autorizados deben tener estos archivos

**Cómo obtenerlos:**
1. Ir a Firebase Console: https://console.firebase.google.com/project/goldenburgers-60680/settings/serviceaccounts/adminsdk
2. Click en "Generate new private key"
3. Guardar el archivo descargado en las ubicaciones indicadas arriba

**IMPORTANTE:** Estos archivos contienen la **private key** de Firebase. Nunca compartirlos públicamente.

---

### Oracle Wallet

**Ubicación:** `backGoldenBurgers/wallet/`

**Archivos que debe contener:**
- `cwallet.sso` - Wallet encriptado
- `ewallet.p12` - Wallet en formato PKCS12
- `keystore.jks` - Java KeyStore
- `sqlnet.ora` - Configuración SQL*Net
- `tnsnames.ora` - Nombres de servicio TNS
- `ojdbc.properties` - Propiedades JDBC

**Estado de seguridad:**
✅ Carpeta `wallet/` está en `.gitignore` y NO se sube a Git

**Cómo obtenerlo:**
1. Ir a Oracle Cloud Console
2. Autonomous Database → Tu base de datos → DB Connection
3. Download Wallet
4. Extraer en `backGoldenBurgers/wallet/`

---

## 🚀 Iniciar Microservicios

### Opción 1: Script Automático (Recomendado)

**Linux/macOS:**
```bash
./manage-services.sh start
```

**Windows:**
```powershell
.\manage-services.ps1 -Action start
```

### Opción 2: Manual (cada microservicio)

```bash
# Terminal 1 - API Gateway
cd API-GATEWAY
mvn spring-boot:run

# Terminal 2 - Gestión de Usuarios
cd GESTIONUSUARIO
mvn spring-boot:run

# Terminal 3 - Gestión de Catálogo
cd GESTIONCATALOGO/gestion-catalogo-main
mvn spring-boot:run

# Terminal 4 - Gestión de Pedidos
cd GESTIONPEDIDO/GestionPedidos
mvn spring-boot:run

# Terminal 5 - Gestión de Ventas
cd GESTIONVENTA/Microservicio-Gestion-Venta
mvn spring-boot:run

# Terminal 6 - Gestión de Contacto
cd GESTIONCONTACTO
mvn spring-boot:run
```

---

## 🔍 Verificar que todo funciona

```bash
# Verificar API Gateway
curl http://localhost:8080/health

# Verificar Gestión de Usuarios
curl http://localhost:8081/actuator/health

# Verificar Gestión de Catálogo
curl http://localhost:8084/actuator/health

# Verificar Gestión de Pedidos
curl http://localhost:8083/actuator/health

# Verificar Gestión de Ventas
curl http://localhost:8082/actuator/health

# Verificar Gestión de Contacto
curl http://localhost:8085/actuator/health
```

**Todos deben responder:** `{"status":"UP"}`

---

## 📚 Documentación Swagger

Cada microservicio expone su documentación Swagger UI:

- **API Gateway:** http://localhost:8080/swagger-ui.html
- **Gestión de Usuarios:** http://localhost:8081/swagger-ui.html
- **Gestión de Catálogo:** http://localhost:8084/swagger-ui.html
- **Gestión de Pedidos:** http://localhost:8083/swagger-ui.html
- **Gestión de Ventas:** http://localhost:8082/swagger-ui.html
- **Gestión de Contacto:** http://localhost:8085/swagger-ui.html

---

## 🛠️ Configuración de application.properties

Los archivos `application.properties` en cada microservicio usan **variables de entorno** para las credenciales:

```properties
# Ejemplo de configuración SEGURA
jwt.secret=${JWT_SECRET}                           # ✅ Variable de entorno
spring.datasource.password=${DB_PASSWORD}          # ✅ Variable de entorno
mercadopago.access.token=${MERCADOPAGO_ACCESS_TOKEN}  # ✅ Variable de entorno

# NO hacer esto (INSEGURO):
jwt.secret=mi-secret-hardcodeado                   # ❌ NUNCA hardcodear
```

---

## ⚠️ Troubleshooting

### Error: "JWT_SECRET environment variable not found"
**Solución:** Verifica que el archivo `.env` existe y tiene `JWT_SECRET` configurado.

### Error: "Could not connect to Oracle Database"
**Solución:**
1. Verifica que `TNS_ADMIN` apunta correctamente a la carpeta `wallet/`
2. Verifica que `DB_USERNAME` y `DB_PASSWORD` son correctos
3. Verifica que todos los archivos del wallet están presentes

### Error: "Firebase credentials not found"
**Solución:**
1. Verifica que `firebase-credentials.json` existe en las rutas correctas
2. Si no existe, descárgalo desde Firebase Console

### Error: "Mercado Pago authentication failed"
**Solución:**
1. Verifica que `MERCADOPAGO_ACCESS_TOKEN` está configurado en `.env`
2. Verifica que el token es válido (no expirado)
3. Para desarrollo, usa un token TEST

---

## 🔒 Seguridad - Archivos que NUNCA se deben subir a Git

El `.gitignore` protege automáticamente estos archivos:

```
❌ .env                                    # Credenciales reales
❌ firebase-credentials.json               # Private key de Firebase
❌ wallet/                                 # Credenciales de Oracle
❌ *.sso, *.p12, *.jks                    # Archivos de certificados
```

Archivos seguros para subir:

```
✅ .env.example                            # Plantilla sin credenciales
✅ application.properties                  # Usa ${VARIABLES}
✅ application-prod.properties             # Usa ${VARIABLES}
✅ .gitignore                              # Configuración de protección
```

---

## 🔄 Rotación de Credenciales

### JWT Secret
```bash
# Generar nuevo secret
openssl rand -hex 32

# Actualizar en .env
JWT_SECRET=nuevo-secret-aqui

# Reiniciar todos los microservicios
```

### Firebase Credentials
1. Ir a Firebase Console → Service accounts
2. Generate new private key
3. Reemplazar archivo `firebase-credentials.json`
4. Reiniciar API-GATEWAY y GESTIONCATALOGO

### Oracle Database Password
1. Cambiar password en Oracle Cloud Console
2. Descargar nuevo wallet
3. Actualizar `DB_PASSWORD` en `.env`
4. Reiniciar todos los microservicios

---

## 📞 Contacto

Si tienes problemas con la configuración:
- Revisar `SECURITY.md` en la raíz del proyecto
- Contactar al equipo de desarrollo
- Verificar la documentación de cada microservicio

---

**Última actualización:** Diciembre 2024
