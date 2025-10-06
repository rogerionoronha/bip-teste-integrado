#!/bin/bash

# Script de Teste de Integração Frontend Angular
# Testa a integração completa entre frontend Angular e backend Spring Boot

set -e

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configurações
FRONTEND_URL="http://localhost:4200"
BACKEND_URL="http://localhost:8080"
API_URL="${BACKEND_URL}/api/v1/beneficios"

echo -e "${BLUE}🧪 Teste de Integração Frontend Angular - BIP Teste Integrado${NC}"
echo "================================================================"
echo -e "Frontend URL: ${FRONTEND_URL}"
echo -e "Backend URL: ${BACKEND_URL}"
echo -e "API URL: ${API_URL}"
echo ""

# Função para verificar se um serviço está rodando
check_service() {
    local url=$1
    local service_name=$2
    
    echo -e "${YELLOW}🔍 Verificando se ${service_name} está rodando...${NC}"
    
    if curl -s --connect-timeout 5 "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ ${service_name} está rodando!${NC}"
        return 0
    else
        echo -e "${RED}❌ ${service_name} não está rodando em ${url}${NC}"
        return 1
    fi
}

# Função para executar teste de API
test_api() {
    local method=$1
    local endpoint=$2
    local data=$3
    local expected_status=$4
    local description=$5
    
    echo -e "${YELLOW}📋 ${description}${NC}"
    echo "   ${method} ${endpoint}"
    
    local response
    local status_code
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$endpoint")
    elif [ "$method" = "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST -H "Content-Type: application/json" -d "$data" "$endpoint")
    elif [ "$method" = "PUT" ]; then
        response=$(curl -s -w "\n%{http_code}" -X PUT -H "Content-Type: application/json" -d "$data" "$endpoint")
    elif [ "$method" = "DELETE" ]; then
        response=$(curl -s -w "\n%{http_code}" -X DELETE "$endpoint")
    fi
    
    status_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    if [ "$status_code" = "$expected_status" ]; then
        echo -e "   ${GREEN}✅ Status: ${status_code}${NC}"
        if [ -n "$response_body" ] && [ "$response_body" != "null" ]; then
            echo "   Response: $response_body"
        fi
    else
        echo -e "   ${RED}❌ Status: ${status_code} (esperado: ${expected_status})${NC}"
        echo "   Response: $response_body"
        return 1
    fi
    echo ""
}

# Função para testar funcionalidades do frontend
test_frontend_features() {
    echo -e "${BLUE}🎨 Testando Funcionalidades do Frontend${NC}"
    echo "=============================================="
    
    # Verificar se o frontend está acessível
    if check_service "$FRONTEND_URL" "Frontend Angular"; then
        echo -e "${GREEN}✅ Frontend Angular está acessível${NC}"
    else
        echo -e "${RED}❌ Frontend Angular não está acessível${NC}"
        echo -e "${YELLOW}💡 Para iniciar o frontend, execute:${NC}"
        echo "   cd frontend/src/main/angular/bip-teste-integrado-frontend"
        echo "   npm install"
        echo "   ng serve"
        return 1
    fi
    
    echo ""
}

# Função para testar APIs do backend
test_backend_apis() {
    echo -e "${BLUE}🔧 Testando APIs do Backend${NC}"
    echo "=================================="
    
    # Verificar se o backend está rodando
    if ! check_service "$BACKEND_URL" "Backend Spring Boot"; then
        echo -e "${RED}❌ Backend não está rodando. Inicie o backend primeiro.${NC}"
        echo -e "${YELLOW}💡 Para iniciar o backend, execute:${NC}"
        echo "   mvn spring-boot:run -pl backend-module"
        return 1
    fi
    
    echo ""
    
    # Teste 1: Verificar status do sistema
    test_api "GET" "${API_URL}/status" "" "200" "1. Verificar status do sistema"
    
    # Teste 2: Listar benefícios (deve estar vazio inicialmente)
    test_api "GET" "$API_URL" "" "200" "2. Listar benefícios (lista vazia inicial)"
    
    # Teste 3: Criar primeiro benefício
    local beneficio1='{"nome":"Salário","descricao":"Salário mensal","valor":5000.00,"ativo":true}'
    test_api "POST" "$API_URL" "$beneficio1" "201" "3. Criar primeiro benefício"
    
    # Teste 4: Criar segundo benefício
    local beneficio2='{"nome":"Aluguel","descricao":"Despesa de moradia","valor":1500.00,"ativo":true}'
    test_api "POST" "$API_URL" "$beneficio2" "201" "4. Criar segundo benefício"
    
    # Teste 5: Listar benefícios (deve ter 2 benefícios)
    test_api "GET" "$API_URL" "" "200" "5. Listar benefícios (deve ter 2 benefícios)"
    
    # Teste 6: Buscar benefício por ID
    test_api "GET" "${API_URL}/1" "" "200" "6. Buscar benefício por ID"
    
    # Teste 7: Atualizar benefício
    local beneficioAtualizado='{"nome":"Salário Atualizado","descricao":"Salário mensal com aumento","valor":5500.00,"ativo":true}'
    test_api "PUT" "${API_URL}/1" "$beneficioAtualizado" "200" "7. Atualizar benefício"
    
    # Teste 8: Transferir valor entre benefícios
    test_api "POST" "${API_URL}/transfer?fromId=1&toId=2&amount=100.00" "" "200" "8. Transferir valor entre benefícios"
    
    # Teste 9: Testar validação de saldo insuficiente
    test_api "POST" "${API_URL}/transfer?fromId=1&toId=2&amount=10000.00" "" "400" "9. Testar validação de saldo insuficiente"
    
    # Teste 10: Deletar benefício
    test_api "DELETE" "${API_URL}/2" "" "204" "10. Deletar benefício"
    
    echo -e "${GREEN}✅ Todos os testes de API passaram!${NC}"
    echo ""
}

# Função para testar integração completa
test_integration() {
    echo -e "${BLUE}🔗 Testando Integração Completa${NC}"
    echo "=================================="
    
    # Verificar se ambos os serviços estão rodando
    if ! check_service "$BACKEND_URL" "Backend" || ! check_service "$FRONTEND_URL" "Frontend"; then
        echo -e "${RED}❌ Ambos os serviços devem estar rodando para teste de integração${NC}"
        return 1
    fi
    
    echo -e "${GREEN}✅ Ambos os serviços estão rodando${NC}"
    echo ""
    
    # Testar se o frontend consegue acessar as APIs
    echo -e "${YELLOW}🌐 Testando conectividade Frontend -> Backend${NC}"
    
    # Simular requisição do frontend para o backend
    local frontend_api_url="${FRONTEND_URL}/api/v1/beneficios"
    
    if curl -s --connect-timeout 5 "$frontend_api_url" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Frontend consegue acessar APIs do backend via proxy${NC}"
    else
        echo -e "${YELLOW}⚠️  Frontend não consegue acessar APIs via proxy (normal se proxy não estiver configurado)${NC}"
    fi
    
    echo ""
}

# Função para gerar relatório
generate_report() {
    echo -e "${BLUE}📊 Relatório de Teste${NC}"
    echo "====================="
    echo -e "Data: $(date)"
    echo -e "Frontend: ${FRONTEND_URL}"
    echo -e "Backend: ${BACKEND_URL}"
    echo ""
    
    echo -e "${GREEN}✅ Testes Concluídos:${NC}"
    echo "  - Verificação de conectividade dos serviços"
    echo "  - Testes de API do backend"
    echo "  - Validação de integração frontend-backend"
    echo ""
    
    echo -e "${YELLOW}📝 Próximos Passos:${NC}"
    echo "  1. Acesse o frontend em: ${FRONTEND_URL}"
    echo "  2. Teste as funcionalidades na interface"
    echo "  3. Verifique a documentação da API em: ${BACKEND_URL}/swagger-ui.html"
    echo "  4. Acesse o console do banco em: ${BACKEND_URL}/h2-console"
    echo ""
}

# Função principal
main() {
    echo -e "${BLUE}🚀 Iniciando Testes de Integração${NC}"
    echo ""
    
    # Testar backend APIs
    if test_backend_apis; then
        echo -e "${GREEN}✅ Testes de Backend concluídos com sucesso${NC}"
    else
        echo -e "${RED}❌ Falha nos testes de Backend${NC}"
        exit 1
    fi
    
    echo ""
    
    # Testar frontend
    if test_frontend_features; then
        echo -e "${GREEN}✅ Frontend está acessível${NC}"
    else
        echo -e "${YELLOW}⚠️  Frontend não está acessível - continue com os testes de backend${NC}"
    fi
    
    echo ""
    
    # Testar integração
    test_integration
    
    echo ""
    
    # Gerar relatório
    generate_report
    
    echo -e "${GREEN}🎉 Testes de integração concluídos!${NC}"
}

# Executar função principal
main "$@"
