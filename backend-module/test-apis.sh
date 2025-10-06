#!/bin/bash

# Script para testar as APIs da aplicação BIP Teste Integrado
# Uso: ./test-apis.sh [base_url]

BASE_URL=${1:-"http://localhost:8080"}
API_URL="$BASE_URL/api/v1/beneficios"

echo "🧪 Testando APIs da aplicação BIP Teste Integrado"
echo "📍 Base URL: $BASE_URL"
echo "🔗 API URL: $API_URL"
echo ""

# Função para fazer requisições e exibir resultado
test_api() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4
    
    echo "📋 $description"
    echo "   $method $url"
    
    if [ -n "$data" ]; then
        echo "   Data: $data"
        response=$(curl -s -w "\n%{http_code}" -X $method "$url" \
            -H "Content-Type: application/json" \
            -d "$data")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method "$url")
    fi
    
    # Separar body e status code
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    echo "   Status: $http_code"
    if [ -n "$body" ]; then
        echo "   Response: $body"
    fi
    echo ""
}

# Verificar se a aplicação está rodando
echo "🔍 Verificando se a aplicação está rodando..."
if ! curl -s "$BASE_URL" > /dev/null; then
    echo "❌ Aplicação não está rodando em $BASE_URL"
    echo "   Execute: ./run-backend-module.sh"
    exit 1
fi
echo "✅ Aplicação está rodando!"
echo ""

# Teste 1: Verificar status do módulo EJB
test_api "GET" "$API_URL/status" "" "1. Verificar status do módulo EJB"

# Teste 2: Listar benefícios (deve retornar lista vazia inicialmente)
test_api "GET" "$API_URL" "" "2. Listar benefícios (lista vazia inicial)"

# Teste 3: Criar primeiro benefício
beneficio1='{
    "nome": "Salário",
    "descricao": "Salário mensal do funcionário",
    "valor": 5000.00,
    "ativo": true
}'
test_api "POST" "$API_URL" "$beneficio1" "3. Criar primeiro benefício (Salário)"

# Teste 4: Criar segundo benefício
beneficio2='{
    "nome": "Aluguel", 
    "descricao": "Despesa de moradia",
    "valor": 1500.00,
    "ativo": true
}'
test_api "POST" "$API_URL" "$beneficio2" "4. Criar segundo benefício (Aluguel)"

# Teste 5: Criar terceiro benefício
beneficio3='{
    "nome": "Transporte",
    "descricao": "Custo de deslocamento",
    "valor": 300.00,
    "ativo": true
}'
test_api "POST" "$API_URL" "$beneficio3" "5. Criar terceiro benefício (Transporte)"

# Teste 6: Listar benefícios (deve retornar 3 benefícios)
test_api "GET" "$API_URL" "" "6. Listar benefícios (deve ter 3 benefícios)"

# Teste 7: Buscar benefício por ID (primeiro benefício)
test_api "GET" "$API_URL/1" "" "7. Buscar benefício por ID (ID=1)"

# Teste 8: Buscar benefício por ID inexistente (deve retornar 404)
test_api "GET" "$API_URL/999" "" "8. Buscar benefício por ID inexistente (ID=999)"

# Teste 9: Atualizar benefício
beneficio_atualizado='{
    "nome": "Salário Atualizado",
    "descricao": "Salário mensal com aumento",
    "valor": 5500.00,
    "ativo": true
}'
test_api "PUT" "$API_URL/1" "$beneficio_atualizado" "9. Atualizar benefício (ID=1)"

# Teste 10: Tentar atualizar benefício inexistente (deve retornar 404)
beneficio_inexistente='{
    "nome": "Teste",
    "descricao": "Teste",
    "valor": 100.00,
    "ativo": true
}'
test_api "PUT" "$API_URL/999" "$beneficio_inexistente" "10. Tentar atualizar benefício inexistente (ID=999)"

# Teste 11: Verificar benefícios após atualização
test_api "GET" "$API_URL" "" "11. Listar benefícios após atualização"

# Teste 12: Transferir valor entre benefícios (salário para aluguel)
test_api "POST" "$API_URL/transfer?fromId=1&toId=2&amount=200.00" "" "12. Transferir 200.00 do Salário (ID=1) para Aluguel (ID=2)"

# Teste 13: Verificar benefícios após transferência
test_api "GET" "$API_URL" "" "13. Listar benefícios após transferência"

# Teste 14: Transferir valor entre benefícios (aluguel para transporte)
test_api "POST" "$API_URL/transfer?fromId=2&toId=3&amount=50.00" "" "14. Transferir 50.00 do Aluguel (ID=2) para Transporte (ID=3)"

# Teste 15: Tentar transferir valor maior que o saldo (deve falhar)
test_api "POST" "$API_URL/transfer?fromId=3&toId=1&amount=1000.00" "" "15. Tentar transferir valor maior que saldo (deve falhar)"

# Teste 16: Tentar transferir para o mesmo benefício (deve falhar)
test_api "POST" "$API_URL/transfer?fromId=1&toId=1&amount=100.00" "" "16. Tentar transferir para o mesmo benefício (deve falhar)"

# Teste 17: Tentar transferir valor negativo (deve falhar)
test_api "POST" "$API_URL/transfer?fromId=1&toId=2&amount=-100.00" "" "17. Tentar transferir valor negativo (deve falhar)"

# Teste 18: Tentar transferir para benefício inexistente (deve falhar)
test_api "POST" "$API_URL/transfer?fromId=1&toId=999&amount=100.00" "" "18. Tentar transferir para benefício inexistente (deve falhar)"

# Teste 19: Verificar status do módulo EJB após operações
test_api "GET" "$API_URL/status" "" "19. Verificar status do módulo EJB após operações"

# Teste 20: Listar benefícios finais
test_api "GET" "$API_URL" "" "20. Listar benefícios finais"

# Teste 21: Deletar benefício (soft delete)
test_api "DELETE" "$API_URL/3" "" "21. Deletar benefício (ID=3 - Transporte)"

# Teste 22: Tentar deletar benefício inexistente (deve retornar 404)
test_api "DELETE" "$API_URL/999" "" "22. Tentar deletar benefício inexistente (ID=999)"

# Teste 23: Listar benefícios após deleção
test_api "GET" "$API_URL" "" "23. Listar benefícios após deleção"

# Teste 24: Verificar status final do módulo EJB
test_api "GET" "$API_URL/status" "" "24. Verificar status final do módulo EJB"

echo "✅ Testes concluídos!"
echo ""
echo "📊 Resumo dos endpoints testados:"
echo "   - GET /api/v1/beneficios/status (verificar status do módulo EJB)"
echo "   - GET /api/v1/beneficios (listar todos os benefícios)"
echo "   - POST /api/v1/beneficios (criar novo benefício)"
echo "   - GET /api/v1/beneficios/{id} (buscar benefício por ID)"
echo "   - PUT /api/v1/beneficios/{id} (atualizar benefício)"
echo "   - POST /api/v1/beneficios/transfer (transferir valor entre benefícios)"
echo "   - DELETE /api/v1/beneficios/{id} (deletar benefício - soft delete)"
echo ""
echo "🔍 Cenários de teste incluídos:"
echo "   - ✅ Operações CRUD básicas"
echo "   - ✅ Transferências de valores"
echo "   - ✅ Validações de negócio"
echo "   - ✅ Tratamento de erros"
echo "   - ✅ Verificação de status do módulo EJB"
echo "   - ✅ Casos de sucesso e falha"
echo ""
echo "💡 Dica: Para executar a aplicação:"
echo "   ./run-backend-module.sh"
