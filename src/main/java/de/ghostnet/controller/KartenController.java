package de.ghostnet.controller;

import de.ghostnet.dao.GeisternetzDAO;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.Person;
import de.ghostnet.service.GeisternetzService;
import de.ghostnet.service.GhostNetException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Named("karte")
@RequestScoped
public class KartenController {

    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Inject
    private GeisternetzDAO dao;

    @Inject
    private GeisternetzService service;

    @Inject
    private Anmeldung anmeldung;

    private Long netzId;

    private List<Geisternetz> offeneNetze;

    public List<Geisternetz> getOffeneNetze() {
        if (offeneNetze == null) {
            offeneNetze = anmeldung.isAngemeldet() ? dao.nochZuBergen() : List.of();
        }
        return offeneNetze;
    }

    public String getNetzeAlsJson() {
        Long ich = anmeldung.getBergendeId();
        StringBuilder json = new StringBuilder("[");
        for (Geisternetz n : getOffeneNetze()) {
            if (json.length() > 1) {
                json.append(',');
            }
            json.append('{');
            feld(json, "id", n.getId()).append(',');
            feld(json, "lat", n.getBreitengrad()).append(',');
            feld(json, "lon", n.getLaengengrad()).append(',');
            feld(json, "groesse", n.getGeschaetzteGroesse()).append(',');
            feld(json, "status", n.getStatus().name()).append(',');
            feld(json, "statusText", n.getStatus().getBezeichnung()).append(',');
            feld(json, "gemeldetAm", n.getGemeldetAm() == null ? null : DATUM.format(n.getGemeldetAm())).append(',');
            feld(json, "melder", name(n.getGemeldetVon())).append(',');
            feld(json, "melderTelefon", telefon(n.getGemeldetVon())).append(',');
            feld(json, "bergende", name(n.getBergendePerson())).append(',');
            feld(json, "bergendeTelefon", telefon(n.getBergendePerson())).append(',');
            feld(json, "meins", n.istZugeordnet(ich)).append(',');
            feld(json, "uebernehmbar", n.isBergungMoeglich()).append(',');
            feld(json, "geborgenMeldbar", n.istZugeordnet(ich) && n.isBergungBevorstehend());
            json.append('}');
        }
        return json.append(']').toString();
    }

    // ---------------------------------------------------------------- Aktionen aus dem Karten-Popup

    public String bergungUebernehmen() {
        Long id = netzId;
        return ausfuehren(() -> service.bergungUebernehmen(id, anmeldung.getBergendeId()),
                "Du hast die Bergung von Netz Nr. " + id + " übernommen.");
    }

    public String alsGeborgenMelden() {
        Long id = netzId;
        return ausfuehren(() -> service.alsGeborgenMelden(id, anmeldung.getBergendeId()),
                "Netz Nr. " + id + " wurde als geborgen gemeldet. Gute Arbeit!");
    }

    private String ausfuehren(Runnable aktion, String erfolg) {
        try {
            aktion.run();
            Meldungen.info(erfolg);
        } catch (GhostNetException e) {
            Meldungen.fehler(e.getMessage());
        } catch (RuntimeException e) {
            Meldungen.technischerFehler("Speichern", e);
        }
        Meldungen.ueberWeiterleitungBehalten();
        return "/karte?faces-redirect=true";
    }

    // ---------------------------------------------------------------- JSON-Hilfen

    private static String name(Person p) {
        return p == null ? null : p.getName();
    }

    private static String telefon(Person p) {
        return p == null ? null : p.getTelefonnummer();
    }

    private static StringBuilder feld(StringBuilder sb, String name, Object wert) {
        sb.append('"').append(name).append("\":");
        if (wert == null) {
            sb.append("null");
        } else if (wert instanceof Number || wert instanceof Boolean) {
            sb.append(wert);
        } else {
            text(sb, wert.toString());
        }
        return sb;
    }

    /** Schreibt einen JSON-String; <, > und & werden zusätzlich maskiert (Schutz vor Script-Einschleusung). */
    static void text(StringBuilder sb, String s) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<', '>', '&' -> sb.append(String.format("\\u%04x", (int) c));
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    public Long getNetzId() { return netzId; }
    public void setNetzId(Long netzId) { this.netzId = netzId; }
}
