package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.codecraft.entity.StoreSchedule;

import java.time.LocalTime;
import java.util.List;

@ApplicationScoped
public class StoreScheduleRepository {

    @Inject
    EntityManager em;

    public Long persist(StoreSchedule s) {
        em.persist(s);
        em.flush();
        return s.getStoreScheduleId();
    }

    public boolean existsOverlap(Long storeId, Integer day, Long intervalId, LocalTime open, LocalTime close) {
        try {
            List<StoreSchedule> list = em.createQuery(
                    "SELECT u FROM StoreSchedule u WHERE u.store.storeId = :sid AND u.day = :day AND u.intervalId = :iid AND NOT (u.closeTime <= :open OR u.openTime >= :close)",
                    StoreSchedule.class)
                    .setParameter("sid", storeId)
                    .setParameter("day", day)
                    .setParameter("iid", intervalId)
                    .setParameter("open", open)
                    .setParameter("close", close)
                    .getResultList();
            return list != null && !list.isEmpty();
        } catch (Exception e) {
            System.err.println("Error checking schedule overlap: " + e.getMessage());
            return false;
        }
    }

    public java.util.Set<Long> findExistingIntervals(Long storeId, Integer day, java.util.List<Long> intervalIds) {
        if (intervalIds == null || intervalIds.isEmpty()) return java.util.Collections.emptySet();
        try {
            java.util.List<Long> results = em.createQuery("SELECT s.intervalId FROM StoreSchedule s WHERE s.store.storeId = :sid AND s.day = :day AND s.intervalId IN :ids", Long.class)
                    .setParameter("sid", storeId)
                    .setParameter("day", day)
                    .setParameter("ids", intervalIds)
                    .getResultList();
            return new java.util.HashSet<>(results);
        } catch (Exception e) {
            System.err.println("Error in findExistingIntervals: " + e.getMessage());
            return java.util.Collections.emptySet();
        }
    }

    public boolean existsByStoreAndInterval(Long storeId, Long intervalId, Integer day) {
        try {
            Long count = em.createQuery("SELECT count(s) FROM StoreSchedule s WHERE s.store.storeId = :sid AND s.day = :day AND s.intervalId = :iid", Long.class)
                    .setParameter("sid", storeId)
                    .setParameter("day", day)
                    .setParameter("iid", intervalId)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("Error checking existsByStoreAndInterval: " + e.getMessage());
            return false;
        }
    }

    /**
     * Find existing StoreSchedule rows for given store/day and a set of intervalIds.
     * Returns the matching entities so the caller can check overlaps in-memory.
     */
    public java.util.List<StoreSchedule> findSchedulesByStoreDayAndIntervalIds(Long storeId, Integer day, java.util.List<Long> intervalIds) {
        if (intervalIds == null || intervalIds.isEmpty()) return java.util.Collections.emptyList();
        try {
            return em.createQuery("SELECT s FROM StoreSchedule s WHERE s.store.storeId = :sid AND s.day = :day AND s.intervalId IN :ids", StoreSchedule.class)
                    .setParameter("sid", storeId)
                    .setParameter("day", day)
                    .setParameter("ids", intervalIds)
                    .getResultList();
        } catch (Exception e) {
            System.err.println("Error in findSchedulesByStoreDayAndIntervalIds: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /** Persist without flushing. Useful to batch multiple persists and flush once. */
    public void persistNoFlush(StoreSchedule s) {
        em.persist(s);
    }

    /** Force a flush on the EntityManager. */
    public void flush() {
        em.flush();
    }
}
