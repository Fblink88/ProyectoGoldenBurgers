#!/bin/bash

# Script para iniciar los microservicios de Golden Burgers
# Uso: ./start-services.sh

echo "🍔 Golden Burgers - Iniciando microservicios..."
echo ""

# Colores para output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Directorio base
BASE_DIR="$(cd "$(dirname "$0")" && pwd)"

echo -e "${YELLOW}📍 Directorio base: $BASE_DIR${NC}"
echo ""

# Función para verificar si un puerto está en uso
check_port() {
    if lsof -Pi :$1 -sTCP:LISTEN -t >/dev/null ; then
        return 0
    else
        return 1
    fi
}

# Verificar puertos
echo "🔍 Verificando puertos..."
if check_port 8080; then
    echo -e "${GREEN}✅ API Gateway ya está corriendo en puerto 8080${NC}"
else
    echo -e "${YELLOW}⚠️  API Gateway no está corriendo${NC}"
    echo "   Para iniciarlo manualmente:"
    echo "   cd $BASE_DIR/API-GATEWAY && mvn spring-boot:run"
fi

if check_port 8081; then
    echo -e "${GREEN}✅ GESTIONUSUARIO ya está corriendo en puerto 8081${NC}"
else
    echo -e "${YELLOW}⚠️  GESTIONUSUARIO no está corriendo${NC}"
    echo "   Para iniciarlo manualmente:"
    echo "   cd $BASE_DIR/GESTIONUSUARIO && ./mvnw spring-boot:run"
fi

echo ""
echo -e "${GREEN}═══════════════════════════════════════════════════${NC}"
echo -e "${GREEN}  Instrucciones para iniciar los servicios:${NC}"
echo -e "${GREEN}═══════════════════════════════════════════════════${NC}"
echo ""
echo "📝 Necesitas 2 terminales abiertas:"
echo ""
echo "   Terminal 1 (API Gateway - Puerto 8080):"
echo "   ─────────────────────────────────────────"
echo "   cd $BASE_DIR/API-GATEWAY"
echo "   mvn spring-boot:run"
echo ""
echo "   Terminal 2 (GESTIONUSUARIO - Puerto 8081):"
echo "   ───────────────────────────────────────────"
echo "   cd $BASE_DIR/GESTIONUSUARIO"
echo "   ./mvnw spring-boot:run"
echo ""
echo -e "${GREEN}═══════════════════════════════════════════════════${NC}"
echo ""
echo "🧪 Para probar que están funcionando:"
echo ""
echo "   curl http://localhost:8080/actuator/health"
echo "   curl http://localhost:8081/actuator/health"
echo "   curl http://localhost:8080/api/auth/health"
echo ""
echo -e "${GREEN}📖 Ver GUIA-PRUEBAS-ENDPOINTS.md para más detalles${NC}"
echo ""
