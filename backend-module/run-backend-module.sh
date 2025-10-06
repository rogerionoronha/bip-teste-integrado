#!/bin/bash

# Script para executar o backend-module
# O componente executa automaticamente o ejb-module em background

# --- Configurações ---
MODULE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPONENT_NAME="bip-teste-integrado-backend-module"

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
log_header "🏗️  BACKEND MODULE - EXECUÇÃO AUTOMÁTICA"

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
log_info "Compilando o backend-module..."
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
log_info "O módulo EJB será iniciado automaticamente em background"
echo ""

# Função para capturar sinais de interrupção
cleanup() {
    echo ""
    log_warn "🛑 Recebido sinal de interrupção..."
    log_info "Finalizando componente $COMPONENT_NAME..."
    log_info "O módulo EJB também será finalizado automaticamente"
    exit 0
}

# Configurar trap para capturar sinais
trap cleanup SIGINT SIGTERM

# Executar o backend-module
log_info "🔄 Iniciando Spring Boot com execução automática do EJB..."
log_info "   Componente: $COMPONENT_NAME"
log_info "   Status: Aguardando requisições..."
log_info "   Para finalizar: Pressione CTRL+C"
echo ""

# Executar o Spring Boot
mvn spring-boot:run -q
EXECUTION_RESULT=$?

# --- Resultado ---
echo ""
log_header "📋 RESULTADO"

if [ $EXECUTION_RESULT -eq 0 ]; then
    log_success "🎉 COMPONENTE $COMPONENT_NAME FINALIZADO COM SUCESSO!"
    echo ""
    log_info "✅ Compilação: OK"
    log_info "✅ Spring Boot: OK"
    log_info "✅ Módulo EJB: Finalizado automaticamente"
    echo ""
    log_info "O backend-module foi executado com sucesso!"
    log_info "O módulo EJB foi gerenciado automaticamente."
else
    log_error "❌ COMPONENTE $COMPONENT_NAME FALHOU NA EXECUÇÃO"
    echo ""
    log_info "Verifique os logs acima para detalhes dos problemas."
fi

echo ""
log_info "Para executar novamente:"
log_info "  ./run-backend-module.sh"

echo ""
log_info "Para executar testes:"
log_info "  mvn test"

exit $EXECUTION_RESULT
