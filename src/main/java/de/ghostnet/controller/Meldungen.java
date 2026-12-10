package de.ghostnet.controller;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import java.util.logging.Level;
import java.util.logging.Logger;

final class Meldungen {

    private static final Logger LOG = Logger.getLogger("GhostNet");

    private Meldungen() {
    }

    static void technischerFehler(String aktion, Throwable fehler) {
        LOG.log(Level.SEVERE, "Fehler beim " + aktion, fehler);
        Throwable ursache = fehler;
        while (ursache.getCause() != null && ursache.getCause() != ursache) {
            ursache = ursache.getCause();
        }
        fehler("Technischer Fehler beim " + aktion + ": " + ursache.getClass().getSimpleName()
                + (ursache.getMessage() != null ? " – " + ursache.getMessage() : "")
                + " (Details im VS-Code-Terminal)");
    }

    static void info(String text) {
        hinzufuegen(FacesMessage.SEVERITY_INFO, text);
    }

    static void fehler(String text) {
        hinzufuegen(FacesMessage.SEVERITY_ERROR, text);
    }

    static void ueberWeiterleitungBehalten() {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
    }

    private static void hinzufuegen(FacesMessage.Severity art, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(art, text, null));
    }
}
