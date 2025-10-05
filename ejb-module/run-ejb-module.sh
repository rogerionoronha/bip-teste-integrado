#!/bin/bash

# Script para executar o módulo EJB independentemente
# Inicializa o módulo com execução dos scripts SQL

# --- Configurações ---
MODULE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MAIN_CLASS="com.example.ejb.EjbModuleInitializer"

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
log_info "Executando módulo EJB independentemente..."
log_info "Classe principal: $MAIN_CLASS"
echo ""

# Executar o módulo EJB
mvn exec:java -Dexec.mainClass="$MAIN_CLASS" -q
EXECUTION_RESULT=$?

echo ""

# --- Resultado ---
log_header "📋 RESULTADO"

if [ $EXECUTION_RESULT -eq 0 ]; then
    log_success "🎉 MÓDULO EJB EXECUTADO COM SUCESSO!"
    echo ""
    log_info "✅ Compilação: OK"
    log_info "✅ Inicialização: OK"
    log_info "✅ Scripts SQL: OK"
    log_info "✅ Demonstração: OK"
    echo ""
    log_info "O módulo EJB foi executado independentemente!"
    log_info "Scripts schema.sql e seed.sql foram executados."
else
    log_error "❌ MÓDULO EJB FALHOU NA EXECUÇÃO"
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
