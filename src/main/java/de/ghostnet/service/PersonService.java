package de.ghostnet.service;

import de.ghostnet.dao.PersonDAO;
import de.ghostnet.model.BergendePerson;
import de.ghostnet.util.PasswortHasher;
import de.ghostnet.util.Transaktionen;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

@RequestScoped
public class PersonService {

    public static final int PASSWORT_MINDESTLAENGE = 8;

    @Inject
    private PersonDAO personDao;

    @Inject
    private Transaktionen transaktionen;

    public BergendePerson registrieren(BergendePerson person, String passwort, String passwortWiederholung) {
        if (passwort == null || passwort.length() < PASSWORT_MINDESTLAENGE) {
            throw new GhostNetException("Das Passwort muss mindestens " + PASSWORT_MINDESTLAENGE + " Zeichen lang sein.");
        }
        if (!passwort.equals(passwortWiederholung)) {
            throw new GhostNetException("Die beiden Passwörter stimmen nicht überein.");
        }
        if (person.getBenutzername() == null || person.getName() == null || person.getTelefonnummer() == null) {
            throw new GhostNetException("Bitte alle Felder ausfüllen.");
        }
        person.setBenutzername(person.getBenutzername().trim());
        person.setName(person.getName().trim());
        person.setTelefonnummer(person.getTelefonnummer().trim());
        if (personDao.benutzernameVergeben(person.getBenutzername())) {
            throw new GhostNetException("Der Benutzername \"" + person.getBenutzername() + "\" ist bereits vergeben.");
        }
        person.setPasswortHash(PasswortHasher.hash(passwort));
        try {
            transaktionen.ausfuehren(() -> personDao.persist(person));
        } catch (PersistenceException e) {
            // z. B. gleichzeitige Registrierung mit demselben Namen (Unique-Constraint)
            person.setId(null);
            throw new GhostNetException("Der Benutzername \"" + person.getBenutzername() + "\" ist bereits vergeben.");
        }
        return person;
    }

    /** Liefert die bergende Person bei korrekten Anmeldedaten, sonst null. */
    public BergendePerson anmeldedatenPruefen(String benutzername, String passwort) {
        BergendePerson person = personDao.findBergendeByBenutzername(benutzername);
        if (person == null || !PasswortHasher.pruefen(passwort, person.getPasswortHash())) {
            return null;
        }
        return person;
    }
}
