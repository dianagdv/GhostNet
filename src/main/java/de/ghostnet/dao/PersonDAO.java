package de.ghostnet.dao;

import de.ghostnet.model.BergendePerson;
import de.ghostnet.model.Person;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;

@RequestScoped
public class PersonDAO {

    @Inject
    private EntityManager em;

    public BergendePerson findBergendeById(Long id) {
        return id == null ? null : em.find(BergendePerson.class, id);
    }

    public BergendePerson findBergendeByBenutzername(String benutzername) {
        if (benutzername == null) {
            return null;
        }
        List<BergendePerson> treffer = em.createQuery(
                        "SELECT b FROM BergendePerson b WHERE LOWER(b.benutzername) = :name", BergendePerson.class)
                .setParameter("name", benutzername.trim().toLowerCase())
                .getResultList();
        return treffer.isEmpty() ? null : treffer.get(0);
    }

    public boolean benutzernameVergeben(String benutzername) {
        return findBergendeByBenutzername(benutzername) != null;
    }

    public void persist(Person person) {
        em.persist(person);
    }
}
