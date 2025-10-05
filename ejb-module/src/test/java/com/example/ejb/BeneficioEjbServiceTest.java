package com.example.ejb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private BeneficioEjbService beneficioEjbService;

    private Beneficio beneficioOrigem;
    private Beneficio beneficioDestino;

    @BeforeEach
    void setUp() {
        beneficioOrigem = new Beneficio("Benefício A", "Descrição A", new BigDecimal("1000.00"));
        beneficioOrigem.setId(1L);
        beneficioOrigem.setAtivo(true);

        beneficioDestino = new Beneficio("Benefício B", "Descrição B", new BigDecimal("500.00"));
        beneficioDestino.setId(2L);
        beneficioDestino.setAtivo(true);
    }

    @Test
    void testTransfer_Success() {
        // Arrange
        BigDecimal valorTransferencia = new BigDecimal("100.00");
        when(entityManager.find(Beneficio.class, 1L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioOrigem);
        when(entityManager.find(Beneficio.class, 2L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioDestino);

        // Act
        assertDoesNotThrow(() -> beneficioEjbService.transfer(1L, 2L, valorTransferencia));

        // Assert
        assertEquals(new BigDecimal("900.00"), beneficioOrigem.getValor());
        assertEquals(new BigDecimal("600.00"), beneficioDestino.getValor());
        verify(entityManager).merge(beneficioOrigem);
        verify(entityManager).merge(beneficioDestino);
        verify(entityManager).flush();
    }

    @Test
    void testTransfer_NullParameters() {
        // Test null fromId
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(null, 2L, new BigDecimal("100.00")));

        // Test null toId
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, null, new BigDecimal("100.00")));

        // Test null amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, null));
    }

    @Test
    void testTransfer_SameBeneficio() {
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 1L, new BigDecimal("100.00")));
    }

    @Test
    void testTransfer_InvalidAmount() {
        // Test zero amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, BigDecimal.ZERO));

        // Test negative amount
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("-100.00")));
    }

    @Test
    void testTransfer_BeneficioNotFound() {
        when(entityManager.find(Beneficio.class, 1L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(null);

        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    @Test
    void testTransfer_InactiveBeneficio() {
        beneficioOrigem.setAtivo(false);
        when(entityManager.find(Beneficio.class, 1L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioOrigem);
        when(entityManager.find(Beneficio.class, 2L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioDestino);

        assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    @Test
    void testTransfer_InsufficientFunds() {
        BigDecimal valorMaiorQueSaldo = new BigDecimal("2000.00");
        when(entityManager.find(Beneficio.class, 1L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioOrigem);
        when(entityManager.find(Beneficio.class, 2L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioDestino);

        assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, valorMaiorQueSaldo));
    }

    @Test
    void testTransfer_OptimisticLockException() {
        when(entityManager.find(Beneficio.class, 1L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioOrigem);
        when(entityManager.find(Beneficio.class, 2L, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE))
            .thenReturn(beneficioDestino);
        doThrow(new OptimisticLockException()).when(entityManager).flush();

        assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    @Test
    void testFindById_Success() {
        when(entityManager.find(Beneficio.class, 1L)).thenReturn(beneficioOrigem);

        Beneficio result = beneficioEjbService.findById(1L);

        assertNotNull(result);
        assertEquals(beneficioOrigem, result);
        verify(entityManager).find(Beneficio.class, 1L);
    }

    @Test
    void testFindById_NullId() {
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.findById(null));
    }

    @Test
    void testCreate_Success() {
        Beneficio novoBeneficio = new Beneficio("Novo Benefício", "Descrição", new BigDecimal("300.00"));

        Beneficio result = beneficioEjbService.create(novoBeneficio);

        assertNotNull(result);
        verify(entityManager).persist(novoBeneficio);
        verify(entityManager).flush();
    }

    @Test
    void testCreate_NullBeneficio() {
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(null));
    }

    @Test
    void testCreate_InvalidNome() {
        Beneficio beneficioInvalido = new Beneficio("", "Descrição", new BigDecimal("300.00"));
        
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(beneficioInvalido));
    }

    @Test
    void testCreate_InvalidValor() {
        Beneficio beneficioInvalido = new Beneficio("Nome", "Descrição", new BigDecimal("-100.00"));
        
        assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.create(beneficioInvalido));
    }
}
