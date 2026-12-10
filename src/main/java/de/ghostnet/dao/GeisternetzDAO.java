package de.ghostnet.dao;

import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.Status;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

@RequestScoped
public class GeisternetzDAO {

    @Inject
    private EntityManager em;

    public static final List<Status> NOCH_ZU_BERGEN = List.of(Status.GEMELDET, Status.BERGUNG_BEVORSTEHEND);

    public List<Geisternetz> nochZuBergen() {
        return finden(null, null, true);
    }

    public List<Geisternetz> finden(Status status, Long bergendePersonId, boolean nurNochZuBergen) {
        StringBuilder jpql = new StringBuilder("SELECT g FROM Geisternetz g WHERE 1 = 1");
        if (status != null) {
            jpql.append(" AND g.status = :status");
        }
        if (nurNochZuBergen) {
            jpql.append(" AND g.status IN :offen");
        }
        if (bergendePersonId != null) {
            jpql.append(" AND g.bergendePerson.id = :bergendeId");
        }
        jpql.append(" ORDER BY g.gemeldetAm DESC");

        TypedQuery<Geisternetz> query = em.createQuery(jpql.toString(), Geisternetz.class);
        if (status != null) {
            query.setParameter("status", status);
        }
        if (nurNochZuBergen) {
            query.setParameter("offen", NOCH_ZU_BERGEN);
        }
        if (bergendePersonId != null) {
            query.setParameter("bergendeId", bergendePersonId);
        }
        return query.getResultList();
    }

    public Geisternetz findById(Long id) {
        return em.find(Geisternetz.class, id);
    }

    public void persist(Geisternetz netz) {
        em.persist(netz);
    }
}
