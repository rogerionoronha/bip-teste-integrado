#!/bin/bash

# Script para executar o módulo EJB como serviço independente
# O componente fica rodando aguardando requisições de outros componentes

# --- Configurações ---
MODULE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAIN_CLASS="com.example.ejb.EjbModuleInitializer"
COMPONENT_NAME="bip-teste-integrado-ejb-module"

# --- Cores para saída do terminal ---
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# --- Funções Auxiliares ---
log_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

log_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

log_error() {
    echo -e "${RED}❌ $1${NC}"
}

log_warn() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

log_header() {
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}================================${NC}"
}

# --- Verificações Iniciais ---
log_header "🏗️  MÓDULO EJB - EXECUÇÃO INDEPENDENTE"

# Verificar se estamos no diretório correto
if [ ! -f "$MODULE_DIR/pom.xml" ]; then
    log_error "Arquivo pom.xml não encontrado em $MODULE_DIR"
    exit 1
fi

# Verificar se o Maven está disponível
if ! command -v mvn &> /dev/null; then
    log_error "Maven não encontrado. Instale o Maven para continuar."
    exit 1
fi

# Verificar versão do Java
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    log_error "Java 17+ é necessário. Versão atual: $JAVA_VERSION"
    exit 1
fi

log_success "Pré-requisitos verificados"
echo ""

# --- Compilação ---
log_header "🔨 COMPILAÇÃO"
log_info "Compilando o módulo EJB..."
cd "$MODULE_DIR"
mvn clean compile -q
if [ $? -eq 0 ]; then
    log_success "Compilação concluída"
else
    log_error "Falha na compilação"
    exit 1
fi
echo ""

# --- Execução ---
log_header "🚀 EXECUÇÃO"
log_info "Iniciando componente: $COMPONENT_NAME"
log_info "Classe principal: $MAIN_CLASS"
echo ""

# Função para capturar sinais de interrupção
cleanup() {
    echo ""
    log_warn "🛑 Recebido sinal de interrupção..."
    log_info "Finalizando componente $COMPONENT_NAME..."
    kill $JAVA_PID 2>/dev/null
    wait $JAVA_PID 2>/dev/null
    log_success "✅ Componente $COMPONENT_NAME finalizado com sucesso!"
    exit 0
}

# Configurar trap para capturar sinais
trap cleanup SIGINT SIGTERM

# Executar o módulo EJB como serviço
log_info "🔄 Iniciando serviço EJB..."
log_info "   Componente: $COMPONENT_NAME"
log_info "   Status: Aguardando requisições..."
log_info "   Para finalizar: Pressione CTRL+C"
echo ""

# Executar em background e capturar PID
mvn exec:java -Dexec.mainClass="$MAIN_CLASS" -q &
JAVA_PID=$!

# Verificar se o processo iniciou corretamente
sleep 3
if ! kill -0 $JAVA_PID 2>/dev/null; then
    log_error "❌ FALHA AO INICIAR O COMPONENTE $COMPONENT_NAME"
    echo ""
    log_info "Verifique os logs acima para detalhes dos problemas."
    exit 1
fi

log_success "✅ Componente $COMPONENT_NAME iniciado com sucesso!"
log_info "   PID: $JAVA_PID"
log_info "   Status: Rodando e aguardando requisições"
echo ""

# Aguardar o processo Java
wait $JAVA_PID
EXECUTION_RESULT=$?

# --- Resultado ---
echo ""
log_header "📋 RESULTADO"

if [ $EXECUTION_RESULT -eq 0 ]; then
    log_success "🎉 COMPONENTE $COMPONENT_NAME FINALIZADO COM SUCESSO!"
    echo ""
    log_info "✅ Compilação: OK"
    log_info "✅ Inicialização: OK"
    log_info "✅ Scripts SQL: OK"
    log_info "✅ Serviço: OK"
    echo ""
    log_info "O componente EJB foi executado como serviço independente!"
    log_info "Scripts schema.sql e seed.sql foram executados."
else
    log_error "❌ COMPONENTE $COMPONENT_NAME FALHOU NA EXECUÇÃO"
    echo ""
    log_info "Verifique os logs acima para detalhes dos problemas."
fi

echo ""
log_info "Para executar novamente:"
log_info "  ./run-ejb-module.sh"

echo ""
log_info "Para executar testes:"
log_info "  ./test-ejb-module.sh"

exit $EXECUTION_RESULT
