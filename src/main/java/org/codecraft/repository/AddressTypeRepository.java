package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.codecraft.entity.AddressType;

@ApplicationScoped
public class AddressTypeRepository {

    @Inject
    EntityManager em;

    public List<AddressType> findAll() {
        return em.createQuery("SELECT a FROM AddressType a", AddressType.class).getResultList();
    }

    public AddressType findById(Long id) {
        return em.find(AddressType.class, id);
    }
}
