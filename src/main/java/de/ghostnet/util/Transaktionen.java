package de.ghostnet.util;

import de.ghostnet.service.GhostNetException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;

@RequestScoped
public class Transaktionen {

    @Inject
    private EntityManager em;

    public void ausfuehren(Runnable aktion) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            aktion.run();
            em.flush();
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            em.clear();
            if (istOptimisticLock(ex)) {
                throw new GhostNetException(
                        "Das Netz wurde gerade von jemand anderem geändert. Die Liste ist jetzt aktualisiert, bitte prüfe den neuen Stand.");
            }
            throw ex;
        }
    }

    private static boolean istOptimisticLock(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof OptimisticLockException
                    || t.getClass().getName().equals("org.hibernate.StaleObjectStateException")) {
                return true;
            }
        }
        return false;
    }
}
