# 🚀 Backend Module - BIP Teste Integrado

Este módulo contém a implementação do backend Spring Boot que integra com o módulo EJB para gerenciamento de benefícios.

## 📋 Índice

- [Visão Geral](#-visão-geral)
- [Pré-requisitos](#-pré-requisitos)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Configuração](#-configuração)
- [Execução](#-execução)
- [Scripts Disponíveis](#-scripts-disponíveis)
- [APIs Disponíveis](#-apis-disponíveis)
- [Testes](#-testes)
- [Arquitetura](#-arquitetura)

## 🎯 Visão Geral

O Backend Module é uma aplicação Spring Boot que fornece APIs REST para gerenciamento de benefícios, integrando com um módulo EJB para operações de negócio e persistência de dados.

### Características Principais:
- ✅ **Spring Boot 3.2.5** com Java 17
- ✅ **APIs REST** completas para CRUD de benefícios
- ✅ **Integração EJB** via BeneficioEjbServiceSpring
- ✅ **Banco H2** em memória para desenvolvimento
- ✅ **Validações de negócio** robustas
- ✅ **Transferências** entre benefícios com controle de saldo
- ✅ **Soft Delete** para benefícios
- ✅ **Status do módulo EJB** em tempo real
- ✅ **Documentação Swagger/OpenAPI** automática

## 🔧 Pré-requisitos

### Software Necessário:
- **Java 17+** (recomendado: OpenJDK 17)
- **Maven 3.6+** (recomendado: Maven 3.9+)
- **Git** (para clonagem do repositório)

### Verificar Instalações:
```bash
# Verificar Java
java -version
# Deve mostrar: openjdk version "17.x.x"

# Verificar Maven
mvn -version
# Deve mostrar: Apache Maven 3.x.x

# Verificar Git
git --version
# Deve mostrar: git version 2.x.x
```

## 📁 Estrutura do Projeto

```
backend-module/
├── src/
│   ├── main/
│   │   ├── java/com/example/backend/
│   │   │   ├── BackendApplication.java          # Aplicação principal Spring Boot
│   │   │   ├── BeneficioController.java        # Controller REST
│   │   │   ├── BeneficioService.java           # Serviço principal
│   │   │   ├── EjbClientService.java           # Cliente para módulo EJB
│   │   │   ├── BeneficioEjbServiceSpring.java  # Implementação Spring do EJB
│   │   │   └── BeneficioServiceSpring.java     # Serviço Spring (legado)
│   │   └── resources/
│   │       └── application.yml                 # Configurações da aplicação
│   └── test/
│       ├── java/com/example/backend/
│       │   ├── BeneficioServiceTest.java       # Testes unitários
│       │   ├── EjbClientServiceTest.java       # Testes do cliente EJB
│       │   └── BackendEjbIntegrationTest.java  # Testes de integração
│       └── resources/
│           └── application-test.yml            # Configurações de teste
├── pom.xml                                     # Configuração Maven
├── run-backend-module.sh                      # Script de execução
├── test-apis.sh                               # Script de testes de API
└── README.md                                  # Este arquivo
```

## ⚙️ Configuração

### Arquivo `application.yml`:
```yaml
server:
  port: 8080

spring:
  application:
    name: bip-teste-integrado-backend-module
  datasource:
    url: jdbc:h2:mem:testdb-backend;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    username: sa
    password:
    driverClassName: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true
        connection.pool_size: 5
        connection.autocommit: false
        cache.use_second_level_cache: false
        cache.use_query_cache: false
        transaction.coordinator_class: jdbc
        current_session_context_class: thread
        default_schema: PUBLIC
    open-in-view: false
  h2:
    console:
      enabled: true
      path: /h2-console

logging:
  level:
    root: INFO
    org.springframework: INFO
    org.hibernate: INFO
    com.example: DEBUG
```

## 🚀 Execução

### 1. Execução Rápida (Recomendado)
```bash
# Navegar para o diretório
cd backend-module

# Executar o script de execução
./run-backend-module.sh
```

### 2. Execução Manual
```bash
# Compilar o projeto
mvn clean compile

# Executar a aplicação
mvn spring-boot:run
```

### 3. Execução com JAR
```bash
# Compilar e gerar JAR
mvn clean package

# Executar JAR
java -jar target/bip-teste-integrado-backend-module.jar
```

## 📜 Scripts Disponíveis

### `run-backend-module.sh`
Script principal para execução da aplicação.

**Funcionalidades:**
- ✅ Verificação de pré-requisitos (Java 17+, Maven)
- ✅ Compilação automática do projeto
- ✅ Execução do Spring Boot
- ✅ Logs coloridos e informativos
- ✅ Tratamento de erros

**Uso:**
```bash
./run-backend-module.sh
```

**Saída Esperada:**
```
🏗️  BACKEND MODULE - EXECUÇÃO AUTOMÁTICA
================================
✅ Pré-requisitos verificados

🔨 COMPILAÇÃO
================================
ℹ️  Compilando o backend-module...
✅ Compilação concluída

🚀 EXECUÇÃO
================================
ℹ️  Iniciando componente: bip-teste-integrado-backend-module
ℹ️  O módulo EJB será iniciado automaticamente em background

🔄 Iniciando Spring Boot com execução automática do EJB...
   Componente: bip-teste-integrado-backend-module
   Status: Aguardando requisições...
   Para finalizar: Pressione CTRL+C
```

### `test-apis.sh`
Script para testar todas as APIs da aplicação.

**Funcionalidades:**
- ✅ Teste de todos os endpoints REST
- ✅ Validação de cenários de sucesso e erro
- ✅ Verificação de status do módulo EJB
- ✅ Testes de transferências e validações de negócio
- ✅ Relatório detalhado dos testes

**Uso:**
```bash
# Testar na URL padrão (localhost:8080)
./test-apis.sh

# Testar em URL específica
./test-apis.sh http://localhost:8081
```

**Saída Esperada:**
```
🧪 Testando APIs da aplicação BIP Teste Integrado
📍 Base URL: http://localhost:8080
🔗 API URL: http://localhost:8080/api/v1/beneficios

🔍 Verificando se a aplicação está rodando...
✅ Aplicação está rodando!

📋 1. Verificar status do módulo EJB
   GET http://localhost:8080/api/v1/beneficios/status
   Status: 200
   Response: {"component":"bip-teste-integrado-backend-module","status":"ONLINE","message":"Módulo EJB disponível"}

... (24 testes completos)
```

## 📚 Documentação Swagger/OpenAPI

A aplicação inclui documentação automática das APIs usando Swagger/OpenAPI 3.

### Acessar a Documentação:
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Características da Documentação:
- ✅ **Interface interativa** para testar APIs
- ✅ **Exemplos de requisições** e respostas
- ✅ **Validações de parâmetros** em tempo real
- ✅ **Códigos de status** detalhados
- ✅ **Modelos de dados** completos
- ✅ **Filtros e busca** por operações

### Como Usar:
1. Execute a aplicação: `./run-backend-module.sh`
2. Acesse: http://localhost:8080/swagger-ui/index.html
3. Explore as APIs disponíveis na seção "Benefícios"
4. Teste as operações diretamente na interface
5. Use o botão "Try it out" para testar cada endpoint

## 🌐 APIs Disponíveis

### Base URL
```
http://localhost:8080/api/v1/beneficios
```

### Endpoints

#### 1. **GET /status**
Verifica o status do módulo EJB.

**Resposta:**
```json
{
  "component": "bip-teste-integrado-backend-module",
  "status": "ONLINE|OFFLINE|ERROR",
  "message": "Descrição do status"
}
```

#### 2. **GET /**
Lista todos os benefícios ativos.

**Resposta:**
```json
[
  {
    "id": 1,
    "nome": "Salário",
    "descricao": "Salário mensal",
    "valor": 5000.00,
    "ativo": true,
    "version": 0
  }
]
```

#### 3. **POST /**
Cria um novo benefício.

**Request:**
```json
{
  "nome": "Salário",
  "descricao": "Salário mensal",
  "valor": 5000.00,
  "ativo": true
}
```

**Resposta:** `201 Created` com o benefício criado

#### 4. **GET /{id}**
Busca benefício por ID.

**Resposta:** `200 OK` com o benefício ou `404 Not Found`

#### 5. **PUT /{id}**
Atualiza um benefício existente.

**Request:**
```json
{
  "nome": "Salário Atualizado",
  "descricao": "Salário mensal com aumento",
  "valor": 5500.00,
  "ativo": true
}
```

**Resposta:** `200 OK` com o benefício atualizado

#### 6. **DELETE /{id}**
Deleta um benefício (soft delete).

**Resposta:** `204 No Content`

#### 7. **POST /transfer**
Transfere valor entre benefícios.

**Parâmetros:**
- `fromId`: ID do benefício origem
- `toId`: ID do benefício destino
- `amount`: Valor a transferir

**Exemplo:**
```
POST /transfer?fromId=1&toId=2&amount=100.00
```

**Resposta:** `200 OK` com mensagem de sucesso

## 🧪 Testes

### Executar Todos os Testes
```bash
mvn test
```

### Testes Específicos
```bash
# Apenas testes unitários
mvn test -Dtest=BeneficioServiceTest

# Apenas testes de integração
mvn test -Dtest=BackendEjbIntegrationTest
```

### Testes de API
```bash
# Executar script de testes de API
./test-apis.sh

### Logs Importantes

#### Logs de Inicialização:
```
✅ bip-teste-integrado-backend-module iniciado com sucesso!
📡 APIs disponíveis em: http://localhost:8080/api/v1/beneficios
🔍 Status do módulo EJB: http://localhost:8080/api/v1/beneficios/status
```

#### Logs de Erro:
```
❌ Aplicação não está rodando em http://localhost:8080
   Execute: ./run-backend-module.sh
```

## 🏗️ Arquitetura

### Diagrama de Componentes
```
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                  │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐    ┌─────────────────┐                │
│  │ BeneficioController │    │ BeneficioService │                │
│  │ (REST APIs)     │◄──►│ (Business Logic)│                │
│  └─────────────────┘    └─────────────────┘                │
│           │                       │                        │
│           │                       ▼                        │
│           │              ┌─────────────────┐                │
│           │              │ EjbClientService │                │
│           │              │ (EJB Client)    │                │
│           │              └─────────────────┘                │
│           │                       │                        │
│           │                       ▼                        │
│           │              ┌─────────────────┐                │
│           │              │BeneficioEjbService│                │
│           │              │Spring (EJB Impl)│                │
│           │              └─────────────────┘                │
│           │                       │                        │
│           │                       ▼                        │
│           │              ┌─────────────────┐                │
│           │              │  EntityManager  │                │
│           │              │  (JPA/Hibernate)│                │
│           │              └─────────────────┘                │
│           │                       │                        │
│           │                       ▼                        │
│           │              ┌─────────────────┐                │
│           │              │   H2 Database   │                │
│           │              │   (In-Memory)   │                │
│           │              └─────────────────┘                │
└─────────────────────────────────────────────────────────────┘
```

### Fluxo de Dados
1. **Cliente** faz requisição HTTP para `BeneficioController`
2. **Controller** delega para `BeneficioService`
3. **Service** delega para `EjbClientService`
4. **EjbClientService** delega para `BeneficioEjbServiceSpring`
5. **EjbServiceSpring** usa `EntityManager` para persistir dados
6. **EntityManager** persiste no banco H2
7. **Resposta** retorna pela cadeia de componentes

### Tecnologias Utilizadas
- **Spring Boot 3.2.5** - Framework principal
- **Spring Web** - APIs REST
- **Spring Data JPA** - Persistência de dados
- **Hibernate** - ORM
- **H2 Database** - Banco em memória
- **SpringDoc OpenAPI** - Documentação Swagger
- **Maven** - Gerenciamento de dependências
- **JUnit 5** - Testes unitários
- **Mockito** - Mocks para testes

## 📞 Suporte

Para dúvidas ou problemas:

1. **Verificar logs** da aplicação
2. **Executar testes** para identificar problemas
3. **Consultar documentação** do Spring Boot
4. **Verificar pré-requisitos** (Java 17+, Maven)

---

**Desenvolvido para o projeto BIP Teste Integrado** 🚀
