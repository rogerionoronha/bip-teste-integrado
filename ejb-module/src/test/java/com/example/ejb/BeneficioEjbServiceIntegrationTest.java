package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BeneficioEjbServiceIntegrationTest {

    private static EntityManagerFactory emf;
    private static EntityManager em;
    private static BeneficioEjbService beneficioEjbService;

    @BeforeAll
    static void setUpClass() {
        // Criar EntityManagerFactory usando o persistence.xml
        emf = Persistence.createEntityManagerFactory("beneficio-pu");
        em = emf.createEntityManager();
        
        // Criar instância do serviço EJB
        beneficioEjbService = new BeneficioEjbService();
        
        // Injetar EntityManager manualmente (simulando injeção do container EJB)
        try {
            java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
            emField.setAccessible(true);
            emField.set(beneficioEjbService, em);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao injetar EntityManager", e);
        }
    }

    @AfterAll
    static void tearDownClass() {
        if (em != null) {
            em.close();
        }
        if (emf != null) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        // Iniciar transação para cada teste
        em.getTransaction().begin();
    }

    @AfterEach
    void tearDown() {
        // Rollback da transação após cada teste
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    @Test
    @Order(1)
    void testCreateBeneficio() {
        // Arrange
        Beneficio beneficio = new Beneficio();
        beneficio.setNome("Benefício Teste");
        beneficio.setDescricao("Descrição do benefício teste");
        beneficio.setValor(new BigDecimal("1000.00"));
        beneficio.setAtivo(true);

        // Act
        Beneficio resultado = beneficioEjbService.create(beneficio);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getId());
        assertEquals("Benefício Teste", resultado.getNome());
        assertEquals("Descrição do benefício teste", resultado.getDescricao());
        assertEquals(new BigDecimal("1000.00"), resultado.getValor());
        assertTrue(resultado.getAtivo());
        assertEquals(0L, resultado.getVersion());
    }

    @Test
    @Order(2)
    void testFindById() {
        // Arrange - criar um benefício primeiro
        Beneficio beneficio = new Beneficio();
        beneficio.setNome("Benefício para Busca");
        beneficio.setDescricao("Descrição");
        beneficio.setValor(new BigDecimal("500.00"));
        beneficio.setAtivo(true);
        
        em.persist(beneficio);
        em.flush();
        Long id = beneficio.getId();

        // Act
        Beneficio resultado = beneficioEjbService.findById(id);

        // Assert
        assertNotNull(resultado);
        assertEquals(id, resultado.getId());
        assertEquals("Benefício para Busca", resultado.getNome());
    }

    @Test
    @Order(3)
    void testTransferBetweenBeneficios() {
        // Arrange - criar dois benefícios
        Beneficio origem = new Beneficio();
        origem.setNome("Benefício Origem");
        origem.setDescricao("Origem");
        origem.setValor(new BigDecimal("1000.00"));
        origem.setAtivo(true);
        
        Beneficio destino = new Beneficio();
        destino.setNome("Benefício Destino");
        destino.setDescricao("Destino");
        destino.setValor(new BigDecimal("500.00"));
        destino.setAtivo(true);
        
        em.persist(origem);
        em.persist(destino);
        em.flush();
        
        Long origemId = origem.getId();
        Long destinoId = destino.getId();
        BigDecimal valorTransferencia = new BigDecimal("200.00");

        // Act
        beneficioEjbService.transfer(origemId, destinoId, valorTransferencia);

        // Assert
        em.refresh(origem);
        em.refresh(destino);
        
        assertEquals(new BigDecimal("800.00"), origem.getValor());
        assertEquals(new BigDecimal("700.00"), destino.getValor());
    }

    @Test
    @Order(4)
    void testTransferInsufficientFunds() {
        // Arrange - criar benefício com saldo insuficiente
        Beneficio origem = new Beneficio();
        origem.setNome("Benefício Pouco Saldo");
        origem.setDescricao("Pouco saldo");
        origem.setValor(new BigDecimal("100.00"));
        origem.setAtivo(true);
        
        Beneficio destino = new Beneficio();
        destino.setNome("Benefício Destino");
        destino.setDescricao("Destino");
        destino.setValor(new BigDecimal("500.00"));
        destino.setAtivo(true);
        
        em.persist(origem);
        em.persist(destino);
        em.flush();
        
        Long origemId = origem.getId();
        Long destinoId = destino.getId();
        BigDecimal valorMaiorQueSaldo = new BigDecimal("200.00");

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(origemId, destinoId, valorMaiorQueSaldo));
        
        assertTrue(exception.getMessage().contains("Saldo insuficiente"));
    }

    @Test
    @Order(5)
    void testTransferToInactiveBeneficio() {
        // Arrange - criar benefício inativo
        Beneficio origem = new Beneficio();
        origem.setNome("Benefício Origem");
        origem.setDescricao("Origem");
        origem.setValor(new BigDecimal("1000.00"));
        origem.setAtivo(true);
        
        Beneficio destino = new Beneficio();
        destino.setNome("Benefício Inativo");
        destino.setDescricao("Inativo");
        destino.setValor(new BigDecimal("500.00"));
        destino.setAtivo(false); // Inativo
        
        em.persist(origem);
        em.persist(destino);
        em.flush();
        
        Long origemId = origem.getId();
        Long destinoId = destino.getId();
        BigDecimal valorTransferencia = new BigDecimal("200.00");

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(origemId, destinoId, valorTransferencia));
        
        assertTrue(exception.getMessage().contains("Benefício destino está inativo"));
    }

    @Test
    @Order(6)
    void testTransferSameBeneficio() {
        // Arrange
        Beneficio beneficio = new Beneficio();
        beneficio.setNome("Benefício Único");
        beneficio.setDescricao("Único");
        beneficio.setValor(new BigDecimal("1000.00"));
        beneficio.setAtivo(true);
        
        em.persist(beneficio);
        em.flush();
        
        Long id = beneficio.getId();
        BigDecimal valorTransferencia = new BigDecimal("200.00");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(id, id, valorTransferencia));
        
        assertTrue(exception.getMessage().contains("Não é possível transferir para o mesmo benefício"));
    }

    @Test
    @Order(7)
    void testTransferNullParameters() {
        // Test null fromId
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(null, 1L, new BigDecimal("100.00")));

        // Test null toId
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, null, new BigDecimal("100.00")));

        // Test null amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, null));
    }

    @Test
    @Order(8)
    void testTransferInvalidAmount() {
        // Arrange
        Beneficio origem = new Beneficio();
        origem.setNome("Benefício Origem");
        origem.setDescricao("Origem");
        origem.setValor(new BigDecimal("1000.00"));
        origem.setAtivo(true);
        
        Beneficio destino = new Beneficio();
        destino.setNome("Benefício Destino");
        destino.setDescricao("Destino");
        destino.setValor(new BigDecimal("500.00"));
        destino.setAtivo(true);
        
        em.persist(origem);
        em.persist(destino);
        em.flush();
        
        Long origemId = origem.getId();
        Long destinoId = destino.getId();

        // Test zero amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(origemId, destinoId, BigDecimal.ZERO));

        // Test negative amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(origemId, destinoId, new BigDecimal("-100.00")));
    }

    @Test
    @Order(9)
    void testCreateWithValidation() {
        // Test null beneficio
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(null));

        // Test empty nome
        Beneficio beneficioVazio = new Beneficio();
        beneficioVazio.setNome("");
        beneficioVazio.setValor(new BigDecimal("100.00"));
        beneficioVazio.setAtivo(true);
        
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(beneficioVazio));

        // Test negative valor
        Beneficio beneficioNegativo = new Beneficio();
        beneficioNegativo.setNome("Nome");
        beneficioNegativo.setValor(new BigDecimal("-100.00"));
        beneficioNegativo.setAtivo(true);
        
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(beneficioNegativo));
    }

    @Test
    @Order(10)
    void testFindByIdNotFound() {
        // Act
        Beneficio resultado = beneficioEjbService.findById(99999L);

        // Assert
        assertNull(resultado);
    }

    @Test
    @Order(11)
    void testFindByIdNullId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.findById(null));
    }
}
