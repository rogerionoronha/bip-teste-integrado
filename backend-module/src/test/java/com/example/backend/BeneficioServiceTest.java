package com.example.backend;

import com.example.ejb.Beneficio;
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
class BeneficioServiceTest {

    @Mock
    private EjbClientService ejbClientService;

    @InjectMocks
    private BeneficioService beneficioService;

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
        when(ejbClientService.findAll()).thenReturn(expectedBeneficios);

        // Act
        List<Beneficio> result = beneficioService.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals(expectedBeneficios, result);
        verify(ejbClientService).findAll();
    }

    @Test
    void testFindById_Success() {
        // Arrange
        when(ejbClientService.findById(1L)).thenReturn(Optional.of(beneficio1));

        // Act
        Optional<Beneficio> result = beneficioService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(beneficio1, result.get());
        verify(ejbClientService).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(ejbClientService.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Beneficio> result = beneficioService.findById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(ejbClientService).findById(999L);
    }

    @Test
    void testCreate_Success() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        newBeneficio.setNome("Novo Benefício");
        newBeneficio.setValor(new BigDecimal("750.00"));
        newBeneficio.setAtivo(true);

        when(ejbClientService.create(any(Beneficio.class))).thenReturn(beneficio1);

        // Act
        Beneficio result = beneficioService.create(newBeneficio);

        // Assert
        assertEquals(beneficio1, result);
        verify(ejbClientService).create(newBeneficio);
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        Beneficio beneficioAtualizado = new Beneficio();
        beneficioAtualizado.setNome("Benefício Atualizado");
        beneficioAtualizado.setValor(new BigDecimal("1200.00"));

        when(ejbClientService.update(1L, beneficioAtualizado)).thenReturn(beneficio1);

        // Act
        Beneficio result = beneficioService.update(1L, beneficioAtualizado);

        // Assert
        assertEquals(beneficio1, result);
        verify(ejbClientService).update(1L, beneficioAtualizado);
    }

    @Test
    void testDelete_Success() {
        // Arrange
        doNothing().when(ejbClientService).delete(1L);

        // Act
        beneficioService.delete(1L);

        // Assert
        verify(ejbClientService).delete(1L);
    }

    @Test
    void testTransfer_Success() {
        // Arrange
        BigDecimal amount = new BigDecimal("200.00");
        doNothing().when(ejbClientService).transfer(1L, 2L, amount);

        // Act
        beneficioService.transfer(1L, 2L, amount);

        // Assert
        verify(ejbClientService).transfer(1L, 2L, amount);
    }

    @Test
    void testIsEjbModuleAvailable_True() {
        // Arrange
        when(ejbClientService.isEjbModuleAvailable()).thenReturn(true);

        // Act
        boolean result = beneficioService.isEjbModuleAvailable();

        // Assert
        assertTrue(result);
        verify(ejbClientService).isEjbModuleAvailable();
    }

    @Test
    void testIsEjbModuleAvailable_False() {
        // Arrange
        when(ejbClientService.isEjbModuleAvailable()).thenReturn(false);

        // Act
        boolean result = beneficioService.isEjbModuleAvailable();

        // Assert
        assertFalse(result);
        verify(ejbClientService).isEjbModuleAvailable();
    }

    @Test
    void testFindAll_EjbClientException() {
        // Arrange
        when(ejbClientService.findAll()).thenThrow(new RuntimeException("EJB não disponível"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> beneficioService.findAll());
        verify(ejbClientService).findAll();
    }

    @Test
    void testCreate_EjbClientException() {
        // Arrange
        Beneficio newBeneficio = new Beneficio();
        when(ejbClientService.create(any(Beneficio.class)))
            .thenThrow(new RuntimeException("Erro no EJB"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> beneficioService.create(newBeneficio));
        verify(ejbClientService).create(newBeneficio);
    }
}
