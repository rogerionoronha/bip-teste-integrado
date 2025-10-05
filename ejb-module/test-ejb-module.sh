#!/bin/bash

# Script para testar o módulo EJB independentemente
# Este script executa todos os testes do ejb-module sem depender de outros módulos

# --- Configurações ---
MODULE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$MODULE_DIR")"
MAVEN_OPTS="-Xmx2g -XX:+UseG1GC"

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
log_header "🧪 TESTE DO MÓDULO EJB INDEPENDENTE"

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

# --- Limpeza ---
log_header "🧹 LIMPEZA"
log_info "Limpando artefatos anteriores..."
cd "$MODULE_DIR"
mvn clean -q
if [ $? -eq 0 ]; then
    log_success "Limpeza concluída"
else
    log_error "Falha na limpeza"
    exit 1
fi
echo ""

# --- Compilação ---
log_header "🔨 COMPILAÇÃO"
log_info "Compilando o módulo EJB..."
mvn compile -q
if [ $? -eq 0 ]; then
    log_success "Compilação concluída"
else
    log_error "Falha na compilação"
    exit 1
fi
echo ""

# --- Testes Unitários ---
log_header "🧪 TESTES UNITÁRIOS"
log_info "Executando testes unitários com Mockito..."
mvn test -Dtest=BeneficioEjbServiceTest -q
if [ $? -eq 0 ]; then
    log_success "Testes unitários passaram"
else
    log_error "Falha nos testes unitários"
    exit 1
fi
echo ""

# --- Testes de Integração ---
log_header "🔗 TESTES DE INTEGRAÇÃO"
log_info "Executando testes de integração com banco H2..."
mvn test -Dtest=BeneficioEjbServiceIntegrationTest -q
if [ $? -eq 0 ]; then
    log_success "Testes de integração passaram"
else
    log_error "Falha nos testes de integração"
    exit 1
fi
echo ""

# --- Testes Básicos ---
log_header "🎯 TESTES BÁSICOS"
log_info "Executando testes unitários e de integração..."
mvn test -Dtest=BeneficioEjbServiceTest,BeneficioEjbServiceIntegrationTest -q
TEST_RESULT=$?

if [ $TEST_RESULT -eq 0 ]; then
    log_success "Todos os testes básicos passaram!"
else
    log_error "Alguns testes básicos falharam"
fi
echo ""

# --- Relatório de Cobertura ---
log_header "📊 RELATÓRIO DE COBERTURA"
log_info "Gerando relatório de cobertura de código..."
mvn jacoco:report -q 2>/dev/null
if [ $? -eq 0 ]; then
    log_success "Relatório de cobertura gerado em target/site/jacoco/index.html"
else
    log_warn "Falha ao gerar relatório de cobertura (dependência não configurada)"
fi
echo ""

# --- Empacotamento ---
log_header "📦 EMPACOTAMENTO"
log_info "Empacotando o módulo EJB (sem executar testes)..."
mvn package -DskipTests -q
if [ $? -eq 0 ]; then
    log_success "Módulo EJB empacotado com sucesso"
    log_info "JAR gerado: target/ejb-module-0.0.1-SNAPSHOT.jar"
else
    log_error "Falha no empacotamento"
    exit 1
fi
echo ""

# --- Instalação no Repositório Local ---
log_header "📚 INSTALAÇÃO LOCAL"
log_info "Instalando no repositório Maven local (sem executar testes)..."
mvn install -DskipTests -q
if [ $? -eq 0 ]; then
    log_success "Módulo EJB instalado no repositório local"
else
    log_error "Falha na instalação local"
    exit 1
fi
echo ""

# --- Resumo Final ---
log_header "📋 RESUMO FINAL"

if [ $TEST_RESULT -eq 0 ]; then
    log_success "🎉 MÓDULO EJB TESTADO COM SUCESSO!"
    echo ""
    log_info "✅ Compilação: OK"
    log_info "✅ Testes Unitários: OK"
    log_info "✅ Testes de Integração: OK"
    log_info "✅ Empacotamento: OK"
    log_info "✅ Instalação Local: OK"
    echo ""
    log_info "O módulo EJB está pronto para ser usado por outros módulos!"
    log_info "JAR disponível em: $MODULE_DIR/target/ejb-module-0.0.1-SNAPSHOT.jar"
else
    log_error "❌ MÓDULO EJB FALHOU NOS TESTES BÁSICOS"
    echo ""
    log_info "Verifique os logs acima para detalhes dos problemas."
fi

echo ""
log_info "Para executar testes específicos:"
log_info "  mvn test -Dtest=BeneficioEjbServiceTest"
log_info "  mvn test -Dtest=BeneficioEjbServiceIntegrationTest"
log_info "  mvn test -Dtest=BeneficioEjbServicePerformanceTest"
log_info "  mvn test -Dtest=BeneficioEjbServiceStressTest"

echo ""
log_info "Para ver relatório detalhado:"
log_info "  mvn surefire-report:report"
log_info "  open target/site/surefire-report.html"

exit $TEST_RESULT
