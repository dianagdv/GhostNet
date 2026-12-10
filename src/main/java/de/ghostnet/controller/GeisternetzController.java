package de.ghostnet.controller;

import de.ghostnet.dao.GeisternetzDAO;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.MeldendePerson;
import de.ghostnet.model.Status;
import de.ghostnet.service.GeisternetzService;
import de.ghostnet.service.GhostNetException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

@Named("netzController")
@ViewScoped
public class GeisternetzController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDAO dao;

    @Inject
    private GeisternetzService service;

    @Inject
    private Anmeldung anmeldung;

    // --- Formular "Netz melden" ---
    private Geisternetz neuesNetz = new Geisternetz();
    private boolean anonym;
    private MeldendePerson melder = new MeldendePerson();

    // --- Liste und Filter ---
    private List<Geisternetz> netze;
    private Status filterStatus;
    private boolean nurMeineNetze;
    private boolean nurNochZuBergen;

    /** Zähler für die Übersicht über der Liste. */
    private Long anzahlNochZuBergen;
    private Long anzahlOhneBergendePerson;

    // --- Formular "Als verschollen melden" (für nicht angemeldete Personen) ---
    private Long verschollenNetzId;
    private MeldendePerson verschollenMelder = new MeldendePerson();

    @PostConstruct
    void init() {
        // Bergende Personen sehen zuerst nur die Netze, die noch zu bergen sind
        nurNochZuBergen = anmeldung.isAngemeldet();
    }

    // ---------------------------------------------------------------- Liste

    public List<Geisternetz> getNetze() {
        if (netze == null) {
            Long bergendeId = (nurMeineNetze && anmeldung.isAngemeldet()) ? anmeldung.getBergendeId() : null;
            netze = dao.finden(filterStatus, bergendeId, nurNochZuBergen);
        }
        return netze;
    }

    public void neuLaden() {
        netze = null;
        anzahlNochZuBergen = null;
        anzahlOhneBergendePerson = null;
    }

    /** Anzahl aller Netze mit Status "Gemeldet" oder "Bergung bevorstehend". */
    public long getAnzahlNochZuBergen() {
        zaehlen();
        return anzahlNochZuBergen;
    }

    /** Davon: Netze, für die sich noch keine bergende Person eingetragen hat. */
    public long getAnzahlOhneBergendePerson() {
        zaehlen();
        return anzahlOhneBergendePerson;
    }

    private void zaehlen() {
        if (anzahlNochZuBergen == null) {
            List<Geisternetz> offen = dao.nochZuBergen();
            anzahlNochZuBergen = (long) offen.size();
            anzahlOhneBergendePerson = offen.stream().filter(Geisternetz::isBergungMoeglich).count();
        }
    }

    public Status[] getStatusWerte() {
        return Status.values();
    }

    public boolean istMeinNetz(Geisternetz netz) {
        return anmeldung.isAngemeldet() && netz.istZugeordnet(anmeldung.getBergendeId());
    }

    // ---------------------------------------------------------------- Melden

    public void melden() {
        try {
            service.netzMelden(neuesNetz, anonym ? null : melder);
            Meldungen.info("Geisternetz an Position " + neuesNetz.getStandort() + " wurde "
                    + (anonym ? "anonym " : "") + "gemeldet. Vielen Dank!");
            neuesNetz = new Geisternetz();
            melder = new MeldendePerson();
            anonym = false;
        } catch (GhostNetException e) {
            Meldungen.fehler(e.getMessage());
            neuesNetz.setId(null);
            melder.setId(null);
        } catch (RuntimeException e) {
            Meldungen.technischerFehler("Melden des Netzes", e);
            neuesNetz.setId(null);
            melder.setId(null);
        } finally {
            neuLaden();
        }
    }

    // ---------------------------------------------------------------- Bergung

    public void bergungUebernehmen(Geisternetz netz) {
        ausfuehren(() -> service.bergungUebernehmen(netz.getId(), anmeldung.getBergendeId()),
                "Du hast die Bergung von Netz Nr. " + netz.getId() + " übernommen.");
    }

    public void bergungAbgeben(Geisternetz netz) {
        ausfuehren(() -> service.bergungAbgeben(netz.getId(), anmeldung.getBergendeId()),
                "Netz Nr. " + netz.getId() + " ist wieder frei für andere bergende Personen.");
    }

    public void alsGeborgenMelden(Geisternetz netz) {
        ausfuehren(() -> service.alsGeborgenMelden(netz.getId(), anmeldung.getBergendeId()),
                "Netz Nr. " + netz.getId() + " wurde als geborgen gemeldet. Gute Arbeit!");
    }

    // ---------------------------------------------------------------- Verschollen

    public void verschollenMelden(Geisternetz netz) {
        if (anmeldung.isAngemeldet()) {
            ausfuehren(() -> service.alsVerschollenMeldenDurchBergende(netz.getId(), anmeldung.getBergendeId()),
                    "Netz Nr. " + netz.getId() + " wurde als verschollen gemeldet.");
        } else {
            verschollenNetzId = netz.getId();
            verschollenMelder = new MeldendePerson();
        }
    }

    public void verschollenBestaetigen() {
        Long id = verschollenNetzId;
        ausfuehren(() -> service.alsVerschollenMeldenDurchMelder(id, verschollenMelder),
                "Netz Nr. " + id + " wurde als verschollen gemeldet. Danke für den Hinweis!");
        verschollenAbbrechen();
    }

    public void verschollenAbbrechen() {
        verschollenNetzId = null;
        verschollenMelder = new MeldendePerson();
    }

    // ---------------------------------------------------------------- intern

    private void ausfuehren(Runnable aktion, String erfolgsMeldung) {
        try {
            aktion.run();
            Meldungen.info(erfolgsMeldung);
        } catch (GhostNetException e) {
            Meldungen.fehler(e.getMessage());
        } catch (RuntimeException e) {
            Meldungen.technischerFehler("Speichern", e);
        } finally {
            neuLaden();
        }
    }

    // ---------------------------------------------------------------- Getter & Setter

    public Geisternetz getNeuesNetz() { return neuesNetz; }

    public boolean isAnonym() { return anonym; }
    public void setAnonym(boolean anonym) { this.anonym = anonym; }

    public MeldendePerson getMelder() { return melder; }

    public Status getFilterStatus() { return filterStatus; }
    public void setFilterStatus(Status filterStatus) { this.filterStatus = filterStatus; }

    public boolean isNurNochZuBergen() { return nurNochZuBergen; }
    public void setNurNochZuBergen(boolean nurNochZuBergen) { this.nurNochZuBergen = nurNochZuBergen; }

    public boolean isNurMeineNetze() { return nurMeineNetze; }
    public void setNurMeineNetze(boolean nurMeineNetze) { this.nurMeineNetze = nurMeineNetze; }

    public Long getVerschollenNetzId() { return verschollenNetzId; }

    public MeldendePerson getVerschollenMelder() { return verschollenMelder; }
}
