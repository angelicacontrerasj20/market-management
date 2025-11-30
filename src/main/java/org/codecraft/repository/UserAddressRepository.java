package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.codecraft.entity.UserAddress;

@ApplicationScoped
public class UserAddressRepository {

    @Inject
    EntityManager em;

    public Long persist(UserAddress entity) {
        em.persist(entity);
        // asegurar que la PK se genere ahora; fuerza el INSERT
        em.flush();
        // refresh to ensure the entity state is loaded from DB (defensive)
        try {
            em.refresh(entity);
        } catch (Exception ignored) {
            // if refresh fails, ignore; we still return the id
        }
        return entity.getAddressId();
    }

    public UserAddress findById(Long id) {
        return em.find(UserAddress.class, id);
    }

    public Optional<UserAddress> findIdByUserIdAndAddressId(Long userId, Long addressId) {
        List<UserAddress> results = em.createQuery(
                "SELECT u FROM UserAddress u WHERE u.addressId = :addressId AND u.userId = :userId",
                UserAddress.class)
                .setParameter("addressId", addressId)
                .setParameter("userId", userId)
                .getResultList();
        return results.stream().findFirst();
    }

    public UserAddress update(UserAddress entity) {
        UserAddress merged = em.merge(entity);
        em.flush();
        return merged;
    }

    public List<UserAddress> findByUserId(Long userId) {
        return em.createQuery("SELECT u FROM UserAddress u WHERE u.userId = :userId", UserAddress.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<UserAddress> findByUserIdAndAddressTypeId(Long userId, Long addressTypeId) {
        try {
            return em.createQuery("SELECT u FROM UserAddress u WHERE u.userId = :userId AND u.addressType.addressTypeId = :typeId", UserAddress.class)
                    .setParameter("userId", userId)
                    .setParameter("typeId", addressTypeId)
                    .getResultList();
        } catch (Exception e) {
            System.err.println("Error in findByUserIdAndAddressTypeId: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }
}
