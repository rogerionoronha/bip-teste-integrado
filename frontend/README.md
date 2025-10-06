# 🎨 Frontend Angular - BIP Teste Integrado

Frontend desenvolvido em Angular 16 para integração com o backend Spring Boot do sistema BIP Teste Integrado.

## 📋 Funcionalidades

### ✅ Implementadas
- **Dashboard de Benefícios**: Lista todos os benefícios com interface moderna
- **CRUD Completo**: Criar, visualizar, editar e deletar benefícios
- **Transferência de Valores**: Transferir valores entre benefícios com validações
- **Status do Sistema**: Monitoramento do status do backend e módulo EJB
- **Interface Responsiva**: Design adaptável para desktop e mobile
- **Validações**: Validação de formulários e regras de negócio
- **Tratamento de Erros**: Feedback visual para erros e sucessos

### 🎯 Componentes Principais
- `BeneficioListComponent`: Lista e gerencia benefícios
- `BeneficioFormComponent`: Formulário para criar/editar benefícios
- `BeneficioTransferComponent`: Interface para transferências
- `StatusComponent`: Monitoramento do sistema
- `BeneficioService`: Serviço para integração com APIs

## 🚀 Como Executar

### Pré-requisitos
- **Node.js 16+** e **npm**
- **Angular CLI 16+**
- **Backend Spring Boot** rodando na porta 8080

### Instalação e Execução

1. **Instalar dependências**:
```bash
cd frontend/src/main/angular/bip-teste-integrado-frontend
npm install
```

2. **Executar em modo desenvolvimento**:
```bash
ng serve
```

3. **Acessar a aplicação**:
- URL: http://localhost:4200
- A aplicação será recarregada automaticamente quando houver mudanças

### Build para Produção

```bash
# Build de produção
ng build --configuration production

# Build de desenvolvimento
ng build --configuration development
```

## 🔧 Configuração

### Proxy de Desenvolvimento
O frontend está configurado para usar proxy durante o desenvolvimento:
- **Arquivo**: `proxy.conf.json`
- **Configuração**: Redireciona `/api/*` para `http://localhost:8080`

### Variáveis de Ambiente
Para diferentes ambientes, você pode configurar:
- **Desenvolvimento**: Usa proxy automático
- **Produção**: Configure a URL do backend no serviço

## 🧪 Testes

### Executar Testes Unitários
```bash
# Todos os testes
ng test

# Testes com cobertura
ng test --code-coverage

# Testes em modo watch
ng test --watch
```

### Executar Testes de Integração
```bash
# Script de teste completo
./test-frontend-integration.sh

# Ou executar manualmente
curl http://localhost:4200
curl http://localhost:8080/api/v1/beneficios
```

## 📱 Interface do Usuário

### Páginas Principais

#### 1. **Dashboard de Benefícios**
- Lista todos os benefícios em cards responsivos
- Filtros por status (ativo/inativo)
- Ações: visualizar, editar, deletar
- Botões para criar novo benefício e transferir valores

#### 2. **Formulário de Benefícios**
- Campos: nome, descrição, valor, status
- Validações em tempo real
- Pré-visualização do benefício
- Modo criação e edição

#### 3. **Transferência de Valores**
- Seleção de benefício origem e destino
- Validação de saldo disponível
- Pré-visualização da transferência
- Validação de regras de negócio

#### 4. **Status do Sistema**
- Monitoramento do backend
- Status do módulo EJB
- Informações de conectividade
- Botão de verificação manual

### Design System

#### Cores
- **Primária**: #1976d2 (Azul)
- **Secundária**: #ff9800 (Laranja)
- **Sucesso**: #4caf50 (Verde)
- **Erro**: #f44336 (Vermelho)
- **Aviso**: #ff9800 (Laranja)

#### Componentes
- **Angular Material**: Componentes base
- **Cards**: Layout principal para benefícios
- **Formulários**: Validação e feedback visual
- **Botões**: Ações principais e secundárias
- **Ícones**: Material Design Icons

## 🔌 Integração com Backend

### APIs Consumidas

| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/api/v1/beneficios/status` | GET | Status do sistema |
| `/api/v1/beneficios` | GET | Listar benefícios |
| `/api/v1/beneficios/{id}` | GET | Buscar benefício por ID |
| `/api/v1/beneficios` | POST | Criar benefício |
| `/api/v1/beneficios/{id}` | PUT | Atualizar benefício |
| `/api/v1/beneficios/{id}` | DELETE | Deletar benefício |
| `/api/v1/beneficios/transfer` | POST | Transferir valor |

### Tratamento de Erros
- **Erros de Rede**: Feedback visual e opção de retry
- **Erros de Validação**: Mensagens específicas por campo
- **Erros de Negócio**: Alertas contextuais
- **Timeouts**: Indicadores de carregamento

## 📊 Monitoramento e Logs

### Console do Navegador
- Logs de requisições HTTP
- Erros de JavaScript
- Warnings de validação

### DevTools
- **Network**: Monitorar requisições
- **Console**: Logs e erros
- **Application**: Local Storage e Session Storage

## 🚀 Deploy

### Build de Produção
```bash
ng build --configuration production
```

### Configuração de Servidor
- Servir arquivos estáticos do diretório `dist/`
- Configurar redirecionamento para `index.html`
- Configurar proxy para APIs do backend

### Variáveis de Ambiente
```typescript
// environment.prod.ts
export const environment = {
  production: true,
  apiUrl: 'https://api.seudominio.com/api/v1'
};
```

## 🐛 Troubleshooting

### Problemas Comuns

#### 1. **Erro de CORS**
```bash
# Verificar se o backend está configurado para CORS
curl -H "Origin: http://localhost:4200" http://localhost:8080/api/v1/beneficios
```

#### 2. **Proxy não funciona**
```bash
# Verificar se o proxy.conf.json está correto
cat proxy.conf.json

# Verificar se o backend está rodando
curl http://localhost:8080/api/v1/beneficios/status
```

#### 3. **Dependências não instaladas**
```bash
# Limpar cache e reinstalar
rm -rf node_modules package-lock.json
npm install
```

#### 4. **Erro de compilação**
```bash
# Verificar versão do Node.js
node --version

# Verificar versão do Angular CLI
ng version

# Limpar cache
ng cache clean
```

### Logs de Debug
```bash
# Executar com logs detalhados
ng serve --verbose

# Executar com source maps
ng serve --source-map
```

**Desenvolvido usando Angular 16 e Angular Material**