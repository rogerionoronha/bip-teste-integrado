package com.example.backend;

import com.example.ejb.Beneficio;
import com.example.ejb.BeneficioEjbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EjbClientServiceTest {

    @Mock
    private BeneficioEjbService beneficioEjbService;

    @InjectMocks
    private EjbClientService ejbClientService;

    private Beneficio beneficio1;
    private Beneficio beneficio2;

    @BeforeEach
    void setUp() {
        beneficio1 = new Beneficio();
        beneficio1.setId(1L);
        beneficio1.setNome("Benefício Teste 1");
        beneficio1.setDescricao("Descrição 1");
        beneficio1.setValor(new BigDecimal("1000.00"));
        beneficio1.setAtivo(true);

        beneficio2 = new Beneficio();
        beneficio2.setId(2L);
        beneficio2.setNome("Benefício Teste 2");
        beneficio2.setDescricao("Descrição 2");
        beneficio2.setValor(new BigDecimal("500.00"));
        beneficio2.setAtivo(true);
    }

    @Test
    void testFindAll_Success() {
        // Arrange
        List<Beneficio> expectedBeneficios = Arrays.asList(beneficio1, beneficio2);
        when(beneficioEjbService.findAll()).thenReturn(expectedBeneficios);

        // Act
        List<Beneficio> result = ejbClientService.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals(expectedBeneficios, result);
        verify(beneficioEjbService).findAll();
    }

    @Test
    void testFindAll_EjbException() {
        // Arrange
        when(beneficioEjbService.findAll()).thenThrow(new RuntimeException("EJB Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.findAll());
        assertTrue(exception.getMessage().contains("Erro ao comunicar com o módulo EJB"));
        verify(beneficioEjbService).findAll();
    }

    @Test
    void testFindById_Success() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        Optional<Beneficio> result = ejbClientService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(beneficio1, result.get());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(beneficioEjbService.findById(999L)).thenReturn(null);

        // Act
        Optional<Beneficio> result = ejbClientService.findById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(beneficioEjbService).findById(999L);
    }

    @Test
    void testFindById_EjbException() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenThrow(new RuntimeException("EJB Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.findById(1L));
        assertTrue(exception.getMessage().contains("Erro ao buscar benefício no módulo EJB"));
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testCreate_Success() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        newBeneficio.setNome("Novo Benefício");
        newBeneficio.setValor(new BigDecimal("750.00"));
        newBeneficio.setAtivo(true);

        when(beneficioEjbService.create(any(Beneficio.class))).thenReturn(beneficio1);

        // Act
        Beneficio result = ejbClientService.create(newBeneficio);

        // Assert
        assertEquals(beneficio1, result);
        verify(beneficioEjbService).create(newBeneficio);
    }

    @Test
    void testCreate_EjbException() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        when(beneficioEjbService.create(any(Beneficio.class)))
            .thenThrow(new RuntimeException("EJB Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.create(newBeneficio));
        assertTrue(exception.getMessage().contains("Erro ao criar benefício no módulo EJB"));
        verify(beneficioEjbService).create(newBeneficio);
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        Beneficio beneficioAtualizado = new Beneficio();
        beneficioAtualizado.setNome("Benefício Atualizado");
        beneficioAtualizado.setValor(new BigDecimal("1200.00"));

        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        Beneficio result = ejbClientService.update(1L, beneficioAtualizado);

        // Assert
        assertEquals("Benefício Atualizado", result.getNome());
        assertEquals(new BigDecimal("1200.00"), result.getValor());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testUpdate_BeneficioNotFound() {
        // Arrange
        Beneficio beneficioAtualizado = new Beneficio();
        when(beneficioEjbService.findById(999L)).thenReturn(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.update(999L, beneficioAtualizado));
        assertTrue(exception.getMessage().contains("Benefício não encontrado: 999"));
        verify(beneficioEjbService).findById(999L);
    }

    @Test
    void testUpdate_EjbException() {
        // Arrange
        Beneficio beneficioAtualizado = new Beneficio();
        when(beneficioEjbService.findById(1L)).thenThrow(new RuntimeException("EJB Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.update(1L, beneficioAtualizado));
        assertTrue(exception.getMessage().contains("Erro ao atualizar benefício no módulo EJB"));
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        ejbClientService.delete(1L);

        // Assert
        assertFalse(beneficio1.getAtivo());
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testDelete_BeneficioNotFound() {
        // Arrange
        when(beneficioEjbService.findById(999L)).thenReturn(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.delete(999L));
        assertTrue(exception.getMessage().contains("Benefício não encontrado: 999"));
        verify(beneficioEjbService).findById(999L);
    }

    @Test
    void testDelete_EjbException() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenThrow(new RuntimeException("EJB Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.delete(1L));
        assertTrue(exception.getMessage().contains("Erro ao deletar benefício no módulo EJB"));
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testTransfer_Success() {
        // Arrange
        BigDecimal amount = new BigDecimal("200.00");
        doNothing().when(beneficioEjbService).transfer(1L, 2L, amount);

        // Act
        ejbClientService.transfer(1L, 2L, amount);

        // Assert
        verify(beneficioEjbService).transfer(1L, 2L, amount);
    }

    @Test
    void testTransfer_EjbException() {
        // Arrange
        BigDecimal amount = new BigDecimal("200.00");
        doThrow(new RuntimeException("EJB Error")).when(beneficioEjbService).transfer(1L, 2L, amount);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> ejbClientService.transfer(1L, 2L, amount));
        assertTrue(exception.getMessage().contains("Erro ao transferir valor no módulo EJB"));
        verify(beneficioEjbService).transfer(1L, 2L, amount);
    }

    @Test
    void testIsEjbModuleAvailable_True() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenReturn(beneficio1);

        // Act
        boolean result = ejbClientService.isEjbModuleAvailable();

        // Assert
        assertTrue(result);
        verify(beneficioEjbService).findById(1L);
    }

    @Test
    void testIsEjbModuleAvailable_False() {
        // Arrange
        when(beneficioEjbService.findById(1L)).thenThrow(new RuntimeException("EJB Error"));

        // Act
        boolean result = ejbClientService.isEjbModuleAvailable();

        // Assert
        assertFalse(result);
        verify(beneficioEjbService).findById(1L);
    }
}
