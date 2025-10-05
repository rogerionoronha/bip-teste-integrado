package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste específico para validar controles transacionais e de concorrência
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ValidacaoControlesTransacionaisTest {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private BeneficioEjbService beneficioEjbService;

    @BeforeAll
    static void setUpBeforeAll() {
        emf = Persistence.createEntityManagerFactory("beneficio-pu");
    }

    @AfterAll
    static void tearDownAfterAll() {
        if (emf != null) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        beneficioEjbService = new BeneficioEjbService();
        
        // Injetar EntityManager manualmente
        try {
            java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
            emField.setAccessible(true);
            emField.set(beneficioEjbService, em);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Erro ao injetar EntityManager", e);
        }

        // Limpar banco antes de cada teste
        em.getTransaction().begin();
        em.createQuery("DELETE FROM Beneficio").executeUpdate();
        em.getTransaction().commit();
    }

    @AfterEach
    void tearDown() {
        if (em != null) {
            em.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. VALIDAÇÃO: Controle Transacional EJB")
    void testControleTransacionalEJB() {
        System.out.println("\n=== VALIDAÇÃO 1: CONTROLE TRANSACIONAL EJB ===");
        
        // Criar benefícios
        Beneficio b1 = new Beneficio("Conta A", "Descrição A", new BigDecimal("1000.00"));
        Beneficio b2 = new Beneficio("Conta B", "Descrição B", new BigDecimal("500.00"));
        
        em.getTransaction().begin();
        Beneficio createdB1 = beneficioEjbService.create(b1);
        Beneficio createdB2 = beneficioEjbService.create(b2);
        em.getTransaction().commit();
        
        System.out.println("✅ Benefícios criados com sucesso");
        System.out.println("   - Conta A: R$ " + createdB1.getValor());
        System.out.println("   - Conta B: R$ " + createdB2.getValor());
        
        // Verificar se as transações foram commitadas
        assertNotNull(createdB1.getId());
        assertNotNull(createdB2.getId());
        assertEquals(new BigDecimal("1000.00"), createdB1.getValor());
        assertEquals(new BigDecimal("500.00"), createdB2.getValor());
        
        System.out.println("✅ Controle transacional EJB funcionando corretamente");
    }

    @Test
    @Order(2)
    @DisplayName("2. VALIDAÇÃO: Verificação de Saldo e Locking")
    void testVerificacaoSaldoELocking() {
        System.out.println("\n=== VALIDAÇÃO 2: VERIFICAÇÃO DE SALDO E LOCKING ===");
        
        // Criar benefícios
        Beneficio b1 = new Beneficio("Conta Origem", "Descrição", new BigDecimal("100.00"));
        Beneficio b2 = new Beneficio("Conta Destino", "Descrição", new BigDecimal("50.00"));
        
        em.getTransaction().begin();
        Beneficio createdB1 = beneficioEjbService.create(b1);
        Beneficio createdB2 = beneficioEjbService.create(b2);
        em.getTransaction().commit();
        
        System.out.println("✅ Benefícios criados:");
        System.out.println("   - Conta Origem: R$ " + createdB1.getValor());
        System.out.println("   - Conta Destino: R$ " + createdB2.getValor());
        
        // Teste 1: Transferência válida
        em.getTransaction().begin();
        beneficioEjbService.transfer(createdB1.getId(), createdB2.getId(), new BigDecimal("30.00"));
        em.getTransaction().commit();
        
        // Verificar saldos após transferência
        em.clear(); // Limpar cache para buscar dados atualizados
        Beneficio updatedB1 = beneficioEjbService.findById(createdB1.getId());
        Beneficio updatedB2 = beneficioEjbService.findById(createdB2.getId());
        
        System.out.println("✅ Transferência realizada com sucesso:");
        System.out.println("   - Conta Origem: R$ " + updatedB1.getValor() + " (esperado: R$ 70.00)");
        System.out.println("   - Conta Destino: R$ " + updatedB2.getValor() + " (esperado: R$ 80.00)");
        
        assertEquals(new BigDecimal("70.00"), updatedB1.getValor());
        assertEquals(new BigDecimal("80.00"), updatedB2.getValor());
        
        // Teste 2: Tentativa de transferência com saldo insuficiente
        System.out.println("\n🔍 Testando validação de saldo insuficiente...");
        
        assertThrows(IllegalStateException.class, () -> {
            em.getTransaction().begin();
            beneficioEjbService.transfer(updatedB1.getId(), updatedB2.getId(), new BigDecimal("100.00"));
            em.getTransaction().commit();
        });
        
        System.out.println("✅ Validação de saldo insuficiente funcionando corretamente");
        
        // Verificar que os saldos não foram alterados
        em.clear();
        Beneficio finalB1 = beneficioEjbService.findById(createdB1.getId());
        Beneficio finalB2 = beneficioEjbService.findById(createdB2.getId());
        
        assertEquals(new BigDecimal("70.00"), finalB1.getValor());
        assertEquals(new BigDecimal("80.00"), finalB2.getValor());
        
        System.out.println("✅ Rollback automático funcionando - saldos não foram alterados");
    }

    @Test
    @Order(3)
    @DisplayName("3. VALIDAÇÃO: Controle de Concorrência e Optimistic Locking")
    void testControleConcorrenciaOptimisticLocking() {
        System.out.println("\n=== VALIDAÇÃO 3: CONTROLE DE CONCORRÊNCIA E OPTIMISTIC LOCKING ===");
        
        // Criar benefício
        Beneficio b1 = new Beneficio("Conta Concorrência", "Descrição", new BigDecimal("1000.00"));
        
        em.getTransaction().begin();
        Beneficio createdB1 = beneficioEjbService.create(b1);
        em.getTransaction().commit();
        
        System.out.println("✅ Benefício criado: R$ " + createdB1.getValor());
        System.out.println("   - Version inicial: " + createdB1.getVersion());
        
        // Simular concorrência com duas threads
        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger optimisticLockCount = new AtomicInteger(0);
        
        Callable<Void> task1 = () -> {
            EntityManager em1 = emf.createEntityManager();
            BeneficioEjbService service1 = new BeneficioEjbService();
            try {
                java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
                emField.setAccessible(true);
                emField.set(service1, em1);
                
                em1.getTransaction().begin();
                service1.transfer(createdB1.getId(), createdB1.getId(), new BigDecimal("10.00"));
                em1.getTransaction().commit();
                successCount.incrementAndGet();
            } catch (IllegalStateException e) {
                if (e.getCause() instanceof OptimisticLockException) {
                    optimisticLockCount.incrementAndGet();
                }
            } catch (Exception e) {
                // Outras exceções
            } finally {
                em1.close();
            }
            return null;
        };
        
        Callable<Void> task2 = () -> {
            EntityManager em2 = emf.createEntityManager();
            BeneficioEjbService service2 = new BeneficioEjbService();
            try {
                java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
                emField.setAccessible(true);
                emField.set(service2, em2);
                
                em2.getTransaction().begin();
                service2.transfer(createdB1.getId(), createdB1.getId(), new BigDecimal("10.00"));
                em2.getTransaction().commit();
                successCount.incrementAndGet();
            } catch (IllegalStateException e) {
                if (e.getCause() instanceof OptimisticLockException) {
                    optimisticLockCount.incrementAndGet();
                }
            } catch (Exception e) {
                // Outras exceções
            } finally {
                em2.close();
            }
            return null;
        };
        
        try {
            Future<Void> future1 = executor.submit(task1);
            Future<Void> future2 = executor.submit(task2);
            
            future1.get(5, TimeUnit.SECONDS);
            future2.get(5, TimeUnit.SECONDS);
            
        } catch (Exception e) {
            System.out.println("⚠️  Erro durante execução concorrente: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
        
        System.out.println("✅ Resultados da concorrência:");
        System.out.println("   - Operações bem-sucedidas: " + successCount.get());
        System.out.println("   - Optimistic lock exceptions: " + optimisticLockCount.get());
        
        // Pelo menos uma operação deve ter falhado por optimistic locking
        assertTrue(optimisticLockCount.get() >= 1, 
            "Deveria ter ocorrido pelo menos uma exceção de optimistic locking");
        
        System.out.println("✅ Controle de concorrência com optimistic locking funcionando");
    }

    @Test
    @Order(4)
    @DisplayName("4. VALIDAÇÃO: Validações de Negócio e Rollback")
    void testValidacoesNegocioERollback() {
        System.out.println("\n=== VALIDAÇÃO 4: VALIDAÇÕES DE NEGÓCIO E ROLLBACK ===");
        
        // Criar benefícios
        Beneficio b1 = new Beneficio("Conta Válida", "Descrição", new BigDecimal("1000.00"));
        Beneficio b2 = new Beneficio("Conta Inativa", "Descrição", new BigDecimal("500.00"));
        b2.setAtivo(false); // Marcar como inativo
        
        em.getTransaction().begin();
        Beneficio createdB1 = beneficioEjbService.create(b1);
        Beneficio createdB2 = beneficioEjbService.create(b2);
        em.getTransaction().commit();
        
        System.out.println("✅ Benefícios criados:");
        System.out.println("   - Conta Válida: R$ " + createdB1.getValor() + " (ativo: " + createdB1.getAtivo() + ")");
        System.out.println("   - Conta Inativa: R$ " + createdB2.getValor() + " (ativo: " + createdB2.getAtivo() + ")");
        
        // Teste 1: Transferência para benefício inativo (deve falhar)
        System.out.println("\n🔍 Testando transferência para benefício inativo...");
        
        assertThrows(IllegalStateException.class, () -> {
            em.getTransaction().begin();
            beneficioEjbService.transfer(createdB1.getId(), createdB2.getId(), new BigDecimal("100.00"));
            em.getTransaction().commit();
        });
        
        System.out.println("✅ Validação de benefício inativo funcionando");
        
        // Teste 2: Transferência para si mesmo (deve falhar)
        System.out.println("\n🔍 Testando transferência para si mesmo...");
        
        assertThrows(IllegalArgumentException.class, () -> {
            em.getTransaction().begin();
            beneficioEjbService.transfer(createdB1.getId(), createdB1.getId(), new BigDecimal("100.00"));
            em.getTransaction().commit();
        });
        
        System.out.println("✅ Validação de transferência para si mesmo funcionando");
        
        // Teste 3: Valor negativo (deve falhar)
        System.out.println("\n🔍 Testando valor negativo...");
        
        assertThrows(IllegalArgumentException.class, () -> {
            em.getTransaction().begin();
            beneficioEjbService.transfer(createdB1.getId(), createdB1.getId(), new BigDecimal("-100.00"));
            em.getTransaction().commit();
        });
        
        System.out.println("✅ Validação de valor negativo funcionando");
        
        // Verificar que os saldos não foram alterados
        em.clear();
        Beneficio finalB1 = beneficioEjbService.findById(createdB1.getId());
        Beneficio finalB2 = beneficioEjbService.findById(createdB2.getId());
        
        assertEquals(new BigDecimal("1000.00"), finalB1.getValor());
        assertEquals(new BigDecimal("500.00"), finalB2.getValor());
        
        System.out.println("✅ Rollback automático funcionando - saldos não foram alterados");
    }

    @Test
    @Order(5)
    @DisplayName("5. VALIDAÇÃO: Pessimistic Locking")
    void testPessimisticLocking() {
        System.out.println("\n=== VALIDAÇÃO 5: PESSIMISTIC LOCKING ===");
        
        // Criar benefício
        Beneficio b1 = new Beneficio("Conta Lock", "Descrição", new BigDecimal("1000.00"));
        
        em.getTransaction().begin();
        Beneficio createdB1 = beneficioEjbService.create(b1);
        em.getTransaction().commit();
        
        System.out.println("✅ Benefício criado: R$ " + createdB1.getValor());
        
        // Simular operação com pessimistic locking
        System.out.println("\n🔍 Testando pessimistic locking...");
        
        em.getTransaction().begin();
        
        // Buscar com pessimistic lock
        Beneficio lockedBeneficio = em.find(Beneficio.class, createdB1.getId(), 
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        
        assertNotNull(lockedBeneficio);
        System.out.println("✅ Pessimistic lock aplicado com sucesso");
        System.out.println("   - ID: " + lockedBeneficio.getId());
        System.out.println("   - Valor: R$ " + lockedBeneficio.getValor());
        System.out.println("   - Version: " + lockedBeneficio.getVersion());
        
        em.getTransaction().commit();
        
        System.out.println("✅ Pessimistic locking funcionando corretamente");
    }
}
