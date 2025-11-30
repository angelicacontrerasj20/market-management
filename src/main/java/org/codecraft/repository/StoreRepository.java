package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.codecraft.entity.Store;
import org.springframework.beans.BeanUtils;

@ApplicationScoped
public class StoreRepository {

    @Inject
    EntityManager em;

    public Long persist(Store s) {
        em.persist(s);
        em.flush();
        return s.getStoreId();
    }

    public Long update(Long id, Store entity) {
        Store existing = em.find(Store.class, id);
        if (existing == null) {
            return null;
        }
        // update allowed fields
        existing.setName(entity.getName());
        existing.setPhone(entity.getPhone());
        existing.setEmail(entity.getEmail());
        existing.setDescription(entity.getDescription());
        em.merge(existing);
        em.flush();
        return existing.getStoreId();
    }

    public Store findById(Long id) {
        return em.find(Store.class, id);
    }

    public boolean existsByAdminId(Long adminId) {
        try {
            Long count = em.createQuery("SELECT count(s) FROM Store s WHERE s.adminId = :aid", Long.class)
                    .setParameter("aid", adminId)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("Error checking existsByAdminId: " + e.getMessage());
            return false;
        }
    }
}
