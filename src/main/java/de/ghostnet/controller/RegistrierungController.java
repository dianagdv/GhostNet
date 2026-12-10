package de.ghostnet.controller;

import de.ghostnet.model.BergendePerson;
import de.ghostnet.service.GhostNetException;
import de.ghostnet.service.PersonService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("registrierung")
@RequestScoped
public class RegistrierungController {

    @Inject
    private PersonService personService;

    @Inject
    private Anmeldung anmeldung;

    // ------- Formularfelder 
    private BergendePerson person = new BergendePerson();

    private String passwort;
    private String passwortWiederholung;

    public String registrieren() {
        try {
            BergendePerson neu = personService.registrieren(person, passwort, passwortWiederholung);
            anmeldung.anmelden(neu);
            Meldungen.info("Registrierung erfolgreich. Willkommen, " + neu.getName() + "!");
            Meldungen.ueberWeiterleitungBehalten();
            return "/index?faces-redirect=true";
        } catch (GhostNetException e) {
            Meldungen.fehler(e.getMessage());
            return null;
        } catch (RuntimeException e) {
            Meldungen.technischerFehler("Registrieren", e);
            person.setId(null);
            return null;
        } finally {
            passwort = null;
            passwortWiederholung = null;
        }
    }

    public int getPasswortMindestlaenge() {
        return PersonService.PASSWORT_MINDESTLAENGE;
    }

    public BergendePerson getPerson() { return person; }

    public String getPasswort() { return passwort; }
    public void setPasswort(String passwort) { this.passwort = passwort; }

    public String getPasswortWiederholung() { return passwortWiederholung; }
    public void setPasswortWiederholung(String passwortWiederholung) { this.passwortWiederholung = passwortWiederholung; }
}
