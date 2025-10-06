package com.example.backend;

import com.example.ejb.Beneficio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BeneficioServiceSpring {

    @Autowired
    private EntityManager em;

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        // Validações de entrada
        if (fromId == null || toId == null || amount == null) {
            throw new IllegalArgumentException("Parâmetros não podem ser nulos");
        }
        
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Não é possível transferir para o mesmo benefício");
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }

        // Busca com locking pessimista para evitar lost updates
        Beneficio from = em.find(Beneficio.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        Beneficio to = em.find(Beneficio.class, toId, LockModeType.PESSIMISTIC_WRITE);

        // Validações de negócio
        if (from == null) {
            throw new IllegalArgumentException("Benefício origem não encontrado: " + fromId);
        }
        
        if (to == null) {
            throw new IllegalArgumentException("Benefício destino não encontrado: " + toId);
        }
        
        if (!from.getAtivo()) {
            throw new IllegalStateException("Benefício origem está inativo: " + fromId);
        }
        
        if (!to.getAtivo()) {
            throw new IllegalStateException("Benefício destino está inativo: " + toId);
        }

        // Validação de saldo suficiente
        if (from.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente. Saldo atual: " + 
                from.getValor() + ", Valor solicitado: " + amount);
        }

        try {
            // Operação de transferência
            from.setValor(from.getValor().subtract(amount));
            to.setValor(to.getValor().add(amount));

            // Persistência com controle de versão (optimistic locking)
            em.merge(from);
            em.merge(to);
            
            // Flush para garantir que as operações sejam executadas
            em.flush();
            
        } catch (OptimisticLockException e) {
            throw new IllegalStateException("Conflito de concorrência detectado. Tente novamente.", e);
        }
    }
    
    @Transactional(readOnly = true)
    public Beneficio findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo");
        }
        return em.find(Beneficio.class, id);
    }
    
    @Transactional
    public Beneficio create(Beneficio beneficio) {
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não pode ser nulo");
        }
        
        if (beneficio.getNome() == null || beneficio.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do benefício é obrigatório");
        }
        
        if (beneficio.getValor() == null || beneficio.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor deve ser maior ou igual a zero");
        }
        
        em.persist(beneficio);
        em.flush();
        return beneficio;
    }

    @Transactional(readOnly = true)
    public List<Beneficio> findAll() {
        return em.createQuery("SELECT b FROM Beneficio b WHERE b.ativo = true", Beneficio.class)
                .getResultList();
    }

    @Transactional
    public Beneficio update(Long id, Beneficio beneficioAtualizado) {
        Beneficio beneficioExistente = findById(id);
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

        return em.merge(beneficioExistente);
    }

    @Transactional
    public void delete(Long id) {
        Beneficio beneficio = findById(id);
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não encontrado: " + id);
        }
        
        // Soft delete - marcar como inativo
        beneficio.setAtivo(false);
        em.merge(beneficio);
    }
}
