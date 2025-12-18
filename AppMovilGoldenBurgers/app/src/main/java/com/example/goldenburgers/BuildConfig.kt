package com.example.goldenburgers

/**
 * Configuración de build centralizada
 * Este objeto proporciona acceso a constantes de configuración
 */
object BuildConfig {
    /**
     * URL base del API Gateway
     *
     * IMPORTANTE: Esta URL se puede configurar de varias formas:
     * 1. Hardcoded aquí (no recomendado para producción)
     * 2. Desde build.gradle con buildConfigField
     * 3. Desde un archivo de configuración externo
     *
     * Para desarrollo, apunta a tu servidor local o de desarrollo
     * Para producción, usa la URL del servidor en la nube
     */
    const val API_GATEWAY_BASE_URL = "http://161.153.219.128:8080/api/"

    /**
     * Indica si estamos en modo debug
     */
    const val DEBUG = true

    /**
     * Versión de la aplicación
     */
    const val VERSION_NAME = "1.0"
}
