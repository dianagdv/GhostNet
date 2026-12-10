package de.ghostnet.controller;

import de.ghostnet.model.BergendePerson;
import de.ghostnet.service.PersonService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("login")
@RequestScoped
public class LoginController {

    @Inject
    private PersonService personService;

    @Inject
    private Anmeldung anmeldung;

    private String benutzername;
    private String passwort;

    public String anmelden() {
        BergendePerson person;
        try {
            person = personService.anmeldedatenPruefen(benutzername, passwort);
        } catch (RuntimeException e) {
            Meldungen.technischerFehler("Anmelden", e);
            return null;
        } finally {
            passwort = null;
        }
        if (person == null) {
            Meldungen.fehler("Benutzername oder Passwort ist falsch.");
            return null;
        }
        anmeldung.anmelden(person);
        Meldungen.info("Willkommen, " + person.getName() + "! Du bist als bergende Person angemeldet.");
        Meldungen.ueberWeiterleitungBehalten();
        return "/index?faces-redirect=true";
    }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getPasswort() { return passwort; }
    public void setPasswort(String passwort) { this.passwort = passwort; }
}
