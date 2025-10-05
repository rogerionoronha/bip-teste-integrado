package com.example.backend;

import com.example.ejb.Beneficio;
import com.example.ejb.BeneficioEjbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BeneficioService {

    @Autowired
    private BeneficioEjbService beneficioEjbService;

    public List<Beneficio> findAll() {
        // Em um cenário real, implementaria busca com JPA
        // Por enquanto, retorna lista vazia
        return List.of();
    }

    public Optional<Beneficio> findById(Long id) {
        try {
            Beneficio beneficio = beneficioEjbService.findById(id);
            return Optional.ofNullable(beneficio);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Beneficio create(Beneficio beneficio) {
        return beneficioEjbService.create(beneficio);
    }

    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        beneficioEjbService.transfer(fromId, toId, amount);
    }

    public Beneficio update(Long id, Beneficio beneficioAtualizado) {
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
    }

    public void delete(Long id) {
        Beneficio beneficio = beneficioEjbService.findById(id);
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não encontrado: " + id);
        }
        
        // Soft delete - marcar como inativo
        beneficio.setAtivo(false);
    }
}

