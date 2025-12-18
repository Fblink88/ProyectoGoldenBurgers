# ⚙️ Configuración de la App Móvil - Golden Burgers Android

## 📋 Requisitos Previos

- **Android Studio** Koala (2024.1.1) o superior
- **JDK 11** o superior
- **Android SDK** con API Level 33 (Android 13) como mínimo
- **Credenciales de Firebase** (google-services.json)
- Acceso al servidor backend (local o remoto)

---

## 🔐 Archivos de Configuración Sensibles

### 1. Google Services (Firebase)

**Archivo:** `app/google-services.json`

**Estado de seguridad:**
✅ Está en `.gitignore` y NO se sube a Git
✅ Solo los desarrolladores autorizados deben tener este archivo

**Cómo obtenerlo:**
1. Ir a Firebase Console: https://console.firebase.google.com/project/goldenburgers-60680/settings/general
2. Descargar el archivo `google-services.json` para Android
3. Colocar en: `AppMovilGoldenBurgers/app/google-services.json`

**IMPORTANTE:** Este archivo contiene credenciales de Firebase. Nunca compartirlo públicamente.

---

### 2. Local Properties

**Archivo:** `local.properties`

**Estado de seguridad:**
✅ Está en `.gitignore` y NO se sube a Git
✅ Se genera automáticamente por Android Studio

**Configuración:**

```bash
# Copiar el archivo de ejemplo
cp local.properties.example local.properties
```

Editar `local.properties`:

```properties
# Ruta del Android SDK (auto-generada por Android Studio)
sdk.dir=/Users/TU_USUARIO/Library/Android/sdk

# URL del API Gateway (OPCIONAL - se usa BuildConfig)
# Desarrollo local (emulador): http://10.0.2.2:8080/api/
# Desarrollo local (dispositivo): http://192.168.X.X:8080/api/
# Producción: http://161.153.219.128:8080/api/
api.gateway.url=http://161.153.219.128:8080/api/
```

**Nota sobre IPs:**
- `10.0.2.2` → IP especial del emulador Android para acceder a `localhost` de tu computadora
- `192.168.X.X` → IP local de tu computadora (para dispositivo físico en misma red)

---

## 🛠️ Configuración de la URL del Backend

La URL del servidor se configura en `BuildConfig.kt` para facilitar cambios:

**Archivo:** `app/src/main/java/com/example/goldenburgers/BuildConfig.kt`

```kotlin
object BuildConfig {
    /**
     * URL base del API Gateway
     *
     * Para desarrollo, apunta a tu servidor local o de desarrollo
     * Para producción, usa la URL del servidor en la nube
     */
    const val API_GATEWAY_BASE_URL = "http://161.153.219.128:8080/api/"

    const val DEBUG = true
    const val VERSION_NAME = "1.0"
}
```

**Ambientes disponibles:**

| Ambiente | URL | Cuándo usar |
|----------|-----|-------------|
| **Emulador Android** | `http://10.0.2.2:8080/api/` | Desarrollo local con emulador |
| **Dispositivo físico** | `http://192.168.X.X:8080/api/` | Desarrollo con dispositivo en misma red |
| **Servidor de desarrollo** | `http://161.153.219.128:8080/api/` | Testing en servidor de desarrollo |
| **Producción** | `http://tu-servidor.com:8080/api/` | App en producción |

**Para cambiar la URL:**

1. Editar `BuildConfig.kt` línea 19
2. Rebuild del proyecto (Build → Rebuild Project)
3. La URL se aplicará automáticamente en `RetrofitClient.kt`

---

## 🚀 Compilar y Ejecutar la App

### Opción 1: Android Studio (Recomendado)

1. **Abrir proyecto:**
   ```bash
   cd AppMovilGoldenBurgers
   # Abrir con Android Studio
   ```

2. **Esperar sincronización de Gradle**
   - Android Studio descargará dependencias automáticamente

3. **Configurar Firebase:**
   - Asegurarse de que `app/google-services.json` existe

4. **Ejecutar en emulador:**
   - Click en el botón "Run" (▶️)
   - Seleccionar emulador o dispositivo

### Opción 2: Línea de Comandos (Gradle)

```bash
cd AppMovilGoldenBurgers

# Compilar proyecto
./gradlew build

# Instalar en dispositivo/emulador conectado
./gradlew installDebug

# O generar APK
./gradlew assembleDebug
# APK en: app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Ejecutar Tests

### Tests Unitarios (locales):
```bash
./gradlew test
```

### Tests Instrumentados (requieren dispositivo/emulador):
```bash
./gradlew connectedAndroidTest
```

### Ver cobertura de tests:
```bash
./gradlew jacocoTestReport
# Reporte en: app/build/reports/jacoco/
```

---

## 📱 Generar APK de Producción

### Debug APK (para testing):
```bash
./gradlew assembleDebug
# APK en: app/build/outputs/apk/debug/
```

### Release APK (para distribución):

**IMPORTANTE:** Requiere configurar keystore para firmar la app.

1. **Crear keystore (solo primera vez):**
   ```bash
   keytool -genkey -v -keystore golden-burgers.keystore \
     -alias golden-burgers -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **Crear `key.properties` en la raíz:**
   ```properties
   storeFile=../golden-burgers.keystore
   storePassword=tu-password
   keyAlias=golden-burgers
   keyPassword=tu-password
   ```

3. **Generar release APK:**
   ```bash
   ./gradlew assembleRelease
   # APK en: app/build/outputs/apk/release/
   ```

**Nota:** `key.properties` está en `.gitignore` y NO se sube a Git.

---

## 🔍 Verificar Configuración

### 1. Verificar Firebase:
- Abrir la app
- Intentar login/registro
- Si funciona → Firebase configurado correctamente ✅

### 2. Verificar conexión con backend:
- Abrir la app
- Ver el catálogo de productos
- Si carga productos → Backend conectado ✅

### 3. Ver logs en Android Studio:
- Pestaña "Logcat"
- Filtrar por "RetrofitClient" para ver peticiones HTTP
- Verificar que las URLs son correctas

---

## ⚠️ Troubleshooting

### Error: "google-services.json not found"
**Solución:**
1. Descargar desde Firebase Console
2. Colocar en `app/google-services.json`
3. Rebuild proyecto

### Error: "Unable to connect to server"
**Solución:**
1. **Si usas emulador:** Cambiar URL a `http://10.0.2.2:8080/api/`
2. **Si usas dispositivo:**
   - Verificar que está en la misma red WiFi
   - Usar IP local de tu computadora (`ipconfig` o `ifconfig`)
3. **Verificar que el backend está corriendo:**
   ```bash
   curl http://localhost:8080/health
   ```

### Error: "Cleartext HTTP traffic not permitted"
**Solución:** La app ya está configurada para permitir HTTP en desarrollo.
Archivo: `app/src/main/res/xml/network_security_config.xml`

Si el problema persiste, verificar que `AndroidManifest.xml` tiene:
```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    ...>
```

### Error: "Firebase Authentication failed"
**Solución:**
1. Verificar que `google-services.json` es el correcto
2. Verificar que el usuario existe en Firebase Console
3. Verificar que el backend está recibiendo el token

---

## 🔒 Seguridad - Archivos que NUNCA se deben subir a Git

El `.gitignore` protege automáticamente estos archivos:

```
❌ google-services.json                    # Credenciales Firebase
❌ local.properties                        # Configuración local
❌ key.properties                          # Credenciales de firma
❌ *.jks, *.keystore                      # Keystores
❌ *.p12, *.pem                           # Certificados
```

Archivos seguros para subir:

```
✅ local.properties.example                # Plantilla
✅ BuildConfig.kt                          # Configuración (con URL genérica)
✅ RetrofitClient.kt                       # Lee de BuildConfig
✅ Todo el código Kotlin (*.kt)            # Sin credenciales
```

---

## 🔄 Cambiar entre Ambientes

### Desarrollo Local:
```kotlin
// BuildConfig.kt
const val API_GATEWAY_BASE_URL = "http://10.0.2.2:8080/api/"
const val DEBUG = true
```

### Testing en Servidor:
```kotlin
// BuildConfig.kt
const val API_GATEWAY_BASE_URL = "http://161.153.219.128:8080/api/"
const val DEBUG = true
```

### Producción:
```kotlin
// BuildConfig.kt
const val API_GATEWAY_BASE_URL = "https://api.goldenburgers.com/api/"
const val DEBUG = false
```

**Después de cambiar:**
1. Build → Rebuild Project
2. Desinstalar app del dispositivo
3. Reinstalar desde Android Studio

---

## 📚 Documentación Adicional

- **Arquitectura:** Ver archivos MD en la carpeta raíz
- **Firebase Console:** https://console.firebase.google.com/project/goldenburgers-60680
- **Kotlin Docs:** https://kotlinlang.org/docs/home.html
- **Jetpack Compose:** https://developer.android.com/jetpack/compose

---

## 📞 Contacto

Si tienes problemas con la configuración:
- Revisar `SECURITY.md` en la raíz del proyecto
- Contactar al equipo de desarrollo
- Ver logs en Logcat de Android Studio

---

**Última actualización:** Diciembre 2024
