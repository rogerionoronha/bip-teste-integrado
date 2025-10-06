package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

/**
 * Inicializador independente do módulo EJB
 * Executa scripts SQL de schema e seed na primeira execução
 */
public class EjbModuleInitializer {

    private static final String PERSISTENCE_UNIT = "beneficio-pu";
    private static final String SCHEMA_SQL = "/db/schema.sql";
    private static final String SEED_SQL = "/db/seed.sql";
    
    private static EntityManagerFactory emf;
    private static EntityManager em;
    private static BeneficioEjbService beneficioEjbService;
    private static boolean initialized = false;

    /**
     * Inicializa o módulo EJB com execução dos scripts SQL
     */
    public static synchronized void initialize() {
        if (initialized) {
            System.out.println("🔍 Módulo EJB já foi inicializado");
            return;
        }

        try {
            System.out.println("🚀 Inicializando módulo EJB...");
            
            // 1. Criar EntityManagerFactory
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            em = emf.createEntityManager();
            
            // 2. Executar scripts SQL na primeira execução
            executeSqlScripts();
            
            // 3. Criar e configurar o serviço EJB
            beneficioEjbService = new BeneficioEjbService();
            injectEntityManager();
            
            initialized = true;
            System.out.println("✅ Módulo EJB inicializado com sucesso!");
            
        } catch (Exception e) {
            System.err.println("❌ Erro ao inicializar módulo EJB: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Falha na inicialização do módulo EJB", e);
        }
    }

    /**
     * Executa os scripts SQL de schema e seed
     */
    private static void executeSqlScripts() {
        try {
            System.out.println("📄 Executando scripts SQL...");
            
            // Obter conexão JDBC diretamente
            String jdbcUrl = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
            try (Connection connection = DriverManager.getConnection(jdbcUrl, "sa", "")) {
                
                // Verificar se a tabela já existe (criada pelo Hibernate)
                if (!tableExists(connection, "BENEFICIO")) {
                    // Executar schema.sql apenas se a tabela não existir
                    executeSqlFile(connection, SCHEMA_SQL);
                    System.out.println("✅ Schema SQL executado");
                } else {
                    System.out.println("ℹ️  Tabela BENEFICIO já existe (criada pelo Hibernate)");
                }
                
                // Executar seed.sql (sempre, para garantir dados iniciais)
                executeSqlFile(connection, SEED_SQL);
                System.out.println("✅ Seed SQL executado");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erro ao executar scripts SQL: " + e.getMessage());
            throw new RuntimeException("Falha na execução dos scripts SQL", e);
        }
    }

    /**
     * Verifica se uma tabela existe no banco
     */
    private static boolean tableExists(Connection connection, String tableName) {
        try (Statement stmt = connection.createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = '" + tableName + "'");
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Executa um arquivo SQL
     */
    private static void executeSqlFile(Connection connection, String resourcePath) {
        try (InputStream inputStream = EjbModuleInitializer.class.getResourceAsStream(resourcePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             Statement statement = connection.createStatement()) {
            
            StringBuilder sql = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                // Pular linhas vazias e comentários
                if (line.trim().isEmpty() || line.trim().startsWith("--")) {
                    continue;
                }
                sql.append(line).append("\n");
            }
            
            // Executar comandos SQL separados por ';'
            String[] commands = sql.toString().split(";");
            for (String command : commands) {
                command = command.trim();
                if (!command.isEmpty()) {
                    statement.execute(command);
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erro ao executar arquivo SQL " + resourcePath + ": " + e.getMessage());
            throw new RuntimeException("Falha na execução do arquivo SQL", e);
        }
    }

    /**
     * Injeta EntityManager no serviço EJB usando reflection
     */
    private static void injectEntityManager() {
        try {
            java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
            emField.setAccessible(true);
            emField.set(beneficioEjbService, em);
            System.out.println("✅ EntityManager injetado no serviço EJB");
        } catch (Exception e) {
            System.err.println("❌ Erro ao injetar EntityManager: " + e.getMessage());
            throw new RuntimeException("Falha na injeção do EntityManager", e);
        }
    }

    /**
     * Obtém o serviço EJB inicializado
     */
    public static BeneficioEjbService getBeneficioEjbService() {
        if (!initialized) {
            initialize();
        }
        return beneficioEjbService;
    }

    /**
     * Obtém o EntityManager
     */
    public static EntityManager getEntityManager() {
        if (!initialized) {
            initialize();
        }
        return em;
    }

    /**
     * Fecha recursos do módulo EJB
     */
    public static void shutdown() {
        if (em != null) {
            em.close();
            System.out.println("🔒 EntityManager fechado");
        }
        if (emf != null) {
            emf.close();
            System.out.println("🔒 EntityManagerFactory fechado");
        }
        initialized = false;
        System.out.println("🔒 Módulo EJB finalizado");
    }

    /**
     * Verifica se o módulo está inicializado
     */
    public static boolean isInitialized() {
        return initialized;
    }

    /**
     * Demonstração de uso do módulo EJB
     */
    public static void demonstrateUsage() {
        System.out.println("\n🎯 DEMONSTRAÇÃO DO MÓDULO EJB");
        System.out.println("================================");
        
        try {
            BeneficioEjbService service = getBeneficioEjbService();
            
            // Criar um benefício
            Beneficio beneficio = new Beneficio();
            beneficio.setNome("Benefício Demo");
            beneficio.setDescricao("Demonstração do módulo EJB");
            beneficio.setValor(new java.math.BigDecimal("1000.00"));
            beneficio.setAtivo(true);
            
            em.getTransaction().begin();
            Beneficio created = service.create(beneficio);
            em.getTransaction().commit();
            
            System.out.println("✅ Benefício criado: ID=" + created.getId() + ", Nome=" + created.getNome());
            
            // Buscar o benefício
            Beneficio found = service.findById(created.getId());
            System.out.println("✅ Benefício encontrado: " + found.getNome() + " - R$ " + found.getValor());
            
            // Listar benefícios existentes (incluindo os do seed)
            System.out.println("\n📋 Benefícios existentes:");
            java.util.List<Beneficio> beneficios = em.createQuery("SELECT b FROM Beneficio b", Beneficio.class).getResultList();
            for (Beneficio b : beneficios) {
                System.out.println("  - " + b.getNome() + " (R$ " + b.getValor() + ")");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erro na demonstração: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método principal para teste independente
     */
    public static void main(String[] args) {
        try {
            System.out.println("🏗️  MÓDULO EJB - INICIALIZAÇÃO INDEPENDENTE");
            System.out.println("=============================================");
            
            // Inicializar módulo
            initialize();
            
            // Demonstrar uso
            demonstrateUsage();
            
            // Executar como serviço - aguardar requisições
            System.out.println("\n🔄 SERVIÇO EJB INICIADO");
            System.out.println("   Componente: bip-teste-integrado-ejb-module");
            System.out.println("   Status: Aguardando requisições de outros componentes...");
            System.out.println("   Para finalizar: Pressione CTRL+C");
            System.out.println("");
            
            // Loop infinito para manter o serviço rodando
            while (true) {
                try {
                    Thread.sleep(1000); // Aguardar 1 segundo
                } catch (InterruptedException e) {
                    System.out.println("\n🛑 Serviço interrompido pelo usuário");
                    break;
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erro na execução: " + e.getMessage());
            e.printStackTrace();
        } finally {
            shutdown();
        }
    }
}
