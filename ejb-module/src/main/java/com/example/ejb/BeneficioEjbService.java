package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.OptimisticLockException;
import java.math.BigDecimal;
import java.util.List;

@Stateless
public class BeneficioEjbService {

    @PersistenceContext(unitName = "beneficio-pu")
    private EntityManager em;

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
    
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Beneficio findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo");
        }
        return em.find(Beneficio.class, id);
    }
    
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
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

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<Beneficio> findAll() {
        return em.createQuery("SELECT b FROM Beneficio b WHERE b.ativo = true", Beneficio.class)
                .getResultList();
    }
}
