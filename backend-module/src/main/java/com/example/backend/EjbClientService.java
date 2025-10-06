package com.example.backend;

import com.example.ejb.Beneficio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Serviço cliente para comunicação com o módulo EJB
 * Simula a comunicação com o EJB rodando em background
 */
@Service
public class EjbClientService {

    @Autowired
    private BeneficioEjbServiceSpring beneficioEjbService;

    /**
     * Lista todos os benefícios
     */
    public List<Beneficio> findAll() {
        try {
            // Simula chamada para o EJB rodando em background
            return beneficioEjbService.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao comunicar com o módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Busca benefício por ID
     */
    public Optional<Beneficio> findById(Long id) {
        try {
            Beneficio beneficio = beneficioEjbService.findById(id);
            return Optional.ofNullable(beneficio);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar benefício no módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Cria um novo benefício
     */
    public Beneficio create(Beneficio beneficio) {
        try {
            return beneficioEjbService.create(beneficio);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar benefício no módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Atualiza um benefício existente
     */
    public Beneficio update(Long id, Beneficio beneficioAtualizado) {
        try {
            // Buscar benefício existente
            Beneficio beneficioExistente = beneficioEjbService.findById(id);
            if (beneficioExistente == null) {
                throw new IllegalArgumentException("Benefício não encontrado: " + id);
            }

            // Atualizar campos
            if (beneficioAtualizado.getNome() != null) {
                beneficioExistente.setNome(beneficioAtualizado.getNome());
            }
            if (beneficioAtualizado.getDescricao() != null) {
                beneficioExistente.setDescricao(beneficioAtualizado.getDescricao());
            }
            if (beneficioAtualizado.getValor() != null) {
                beneficioExistente.setValor(beneficioAtualizado.getValor());
            }
            if (beneficioAtualizado.getAtivo() != null) {
                beneficioExistente.setAtivo(beneficioAtualizado.getAtivo());
            }

            return beneficioExistente;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar benefício no módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Deleta um benefício (soft delete)
     */
    public void delete(Long id) {
        try {
            Beneficio beneficio = beneficioEjbService.findById(id);
            if (beneficio == null) {
                throw new IllegalArgumentException("Benefício não encontrado: " + id);
            }

            // Soft delete - marcar como inativo
            beneficio.setAtivo(false);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar benefício no módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Transfere valor entre benefícios
     */
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        try {
            beneficioEjbService.transfer(fromId, toId, amount);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao transferir valor no módulo EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se o módulo EJB está disponível
     */
    public boolean isEjbModuleAvailable() {
        try {
            // Tentar fazer uma operação simples para verificar conectividade
            beneficioEjbService.findById(1L);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
