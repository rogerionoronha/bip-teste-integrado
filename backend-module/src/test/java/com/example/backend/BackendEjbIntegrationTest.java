package com.example.backend;

import com.example.ejb.Beneficio;
import com.example.ejb.BeneficioEjbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Testes de integração entre o backend-module e o ejb-module
 * Simula a comunicação com o EJB rodando em background
 */
@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class BackendEjbIntegrationTest {

    @Autowired
    private BeneficioService beneficioService;

    @MockBean
    private BeneficioEjbService beneficioEjbService;

    private Beneficio beneficio1;
    private Beneficio beneficio2;

    @BeforeEach
    void setUp() {
        beneficio1 = new Beneficio();
        beneficio1.setId(1L);
        beneficio1.setNome("Benefício Integração 1");
        beneficio1.setDescricao("Descrição Integração 1");
        beneficio1.setValor(new BigDecimal("1000.00"));
        beneficio1.setAtivo(true);

        beneficio2 = new Beneficio();
        beneficio2.setId(2L);
        beneficio2.setNome("Benefício Integração 2");
        beneficio2.setDescricao("Descrição Integração 2");
        beneficio2.setValor(new BigDecimal("500.00"));
        beneficio2.setAtivo(true);
    }

    @Test
    void testIntegration_FindAll() {
        // Arrange
        List<Beneficio> expectedBeneficios = Arrays.asList(beneficio1, beneficio2);
        when(beneficioEjbService.findAll()).thenReturn(expectedBeneficios);

        // Act
        List<Beneficio> result = beneficioService.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals(expectedBeneficios, result);
        verify(beneficioEjbService).findAll();
    }

    @Test
    void testIntegration_FindById() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        Optional<Beneficio> result = beneficioService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(beneficio1, result.get());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIntegration_Create() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        newBeneficio.setNome("Novo Benefício Integração");
        newBeneficio.setValor(new BigDecimal("750.00"));
        newBeneficio.setAtivo(true);

        when(beneficioEjbService.create(any(Beneficio.class))).thenReturn(beneficio1);

        // Act
        Beneficio result = beneficioService.create(newBeneficio);

        // Assert
        assertEquals(beneficio1, result);
        verify(beneficioEjbService).create(newBeneficio);
    }

    @Test
    void testIntegration_Update() {
        // Arrange
        Beneficio beneficioAtualizado = new Beneficio();
        beneficioAtualizado.setNome("Benefício Atualizado Integração");
        beneficioAtualizado.setValor(new BigDecimal("1200.00"));

        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        Beneficio result = beneficioService.update(1L, beneficioAtualizado);

        // Assert
        assertEquals("Benefício Atualizado Integração", result.getNome());
        assertEquals(new BigDecimal("1200.00"), result.getValor());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIntegration_Delete() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        beneficioService.delete(1L);

        // Assert
        assertFalse(beneficio1.getAtivo());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIntegration_Transfer() {
        // Arrange
        BigDecimal amount = new BigDecimal("200.00");
        doNothing().when(beneficioEjbService).transfer(1L, 2L, amount);

        // Act
        beneficioService.transfer(1L, 2L, amount);

        // Assert
        verify(beneficioEjbService).transfer(1L, 2L, amount);
    }

    @Test
    void testIntegration_EjbModuleAvailability_Available() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        boolean result = beneficioService.isEjbModuleAvailable();

        // Assert
        assertTrue(result);
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIntegration_EjbModuleAvailability_NotAvailable() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenThrow(new RuntimeException("EJB não disponível"));

        // Act
        boolean result = beneficioService.isEjbModuleAvailable();

        // Assert
        assertFalse(result);
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIntegration_ErrorHandling() {
        // Arrange
        when(beneficioEjbService.findAll()).thenThrow(new RuntimeException("Erro de comunicação com EJB"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> beneficioService.findAll());
        verify(beneficioEjbService).findAll();
    }

    @Test
    void testIntegration_CompleteWorkflow() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        newBeneficio.setNome("Workflow Test");
        newBeneficio.setValor(new BigDecimal("1000.00"));
        newBeneficio.setAtivo(true);

        when(beneficioEjbService.create(any(Beneficio.class))).thenReturn(beneficio1);
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);
        when(beneficioEjbService.findAll()).thenReturn(Arrays.asList(beneficio1));
        doNothing().when(beneficioEjbService).transfer(1L, 2L, new BigDecimal("100.00"));

        // Act - Complete workflow
        // 1. Create
        Beneficio created = beneficioService.create(newBeneficio);
        
        // 2. Find by ID
        Optional<Beneficio> found = beneficioService.findById(1L);
        
        // 3. Find all
        List<Beneficio> all = beneficioService.findAll();
        
        // 4. Transfer
        beneficioService.transfer(1L, 2L, new BigDecimal("100.00"));

        // Assert
        assertEquals(beneficio1, created);
        assertTrue(found.isPresent());
        assertEquals(1, all.size());
        
        // Verify all interactions
        verify(beneficioEjbService).create(newBeneficio);
        verify(beneficioEjbService).findById(1L);
        verify(beneficioEjbService).findAll();
        verify(beneficioEjbService).transfer(1L, 2L, new BigDecimal("100.00"));
    }
}
