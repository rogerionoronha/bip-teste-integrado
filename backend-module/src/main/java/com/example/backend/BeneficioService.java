package com.example.backend;

import com.example.ejb.Beneficio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Serviço principal para gerenciamento de benefícios
 * Utiliza o cliente EJB para comunicação com o módulo EJB rodando em background
 */
@Service
@Transactional
public class BeneficioService {

    @Autowired
    private EjbClientService ejbClientService;

    /**
     * Lista todos os benefícios ativos
     */
    public List<Beneficio> findAll() {
        return ejbClientService.findAll();
    }

    /**
     * Busca benefício por ID
     */
    public Optional<Beneficio> findById(Long id) {
        return ejbClientService.findById(id);
    }

    /**
     * Cria um novo benefício
     */
    public Beneficio create(Beneficio beneficio) {
        return ejbClientService.create(beneficio);
    }

    /**
     * Atualiza um benefício existente
     */
    public Beneficio update(Long id, Beneficio beneficioAtualizado) {
        return ejbClientService.update(id, beneficioAtualizado);
    }

    /**
     * Deleta um benefício (soft delete)
     */
    public void delete(Long id) {
        ejbClientService.delete(id);
    }

    /**
     * Transfere valor entre benefícios
     */
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        ejbClientService.transfer(fromId, toId, amount);
    }

    /**
     * Verifica se o módulo EJB está disponível
     */
    public boolean isEjbModuleAvailable() {
        return ejbClientService.isEjbModuleAvailable();
    }
}

