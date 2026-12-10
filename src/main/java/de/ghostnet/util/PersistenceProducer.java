package de.ghostnet.util;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class PersistenceProducer {

    private static final String PERSISTENCE_UNIT = "GhostNetPU";

    private EntityManagerFactory emf;

    private synchronized EntityManagerFactory getEmf() {
        if (emf == null) {
            Map<String, String> overrides = new HashMap<>();
            putIfSet(overrides, "jakarta.persistence.jdbc.url", "GHOSTNET_DB_URL");
            putIfSet(overrides, "jakarta.persistence.jdbc.user", "GHOSTNET_DB_USER");
            putIfSet(overrides, "jakarta.persistence.jdbc.password", "GHOSTNET_DB_PASSWORD");
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, overrides);
        }
        return emf;
    }

    private static void putIfSet(Map<String, String> map, String key, String envVar) {
        String value = System.getenv(envVar);
        if (value != null && !value.isBlank()) {
            map.put(key, value);
        }
    }

    @Produces
    @RequestScoped
    public EntityManager createEntityManager() {
        return getEmf().createEntityManager();
    }

    public void closeEntityManager(@Disposes EntityManager em) {
        if (em.isOpen()) {
            em.close();
        }
    }

    @PreDestroy
    public void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
