package de.ghostnet.service;

import de.ghostnet.dao.GeisternetzDAO;
import de.ghostnet.dao.PersonDAO;
import de.ghostnet.model.BergendePerson;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.MeldendePerson;
import de.ghostnet.model.Status;
import de.ghostnet.util.Transaktionen;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class GeisternetzService {

    @Inject
    private GeisternetzDAO netzDao;

    @Inject
    private PersonDAO personDao;

    @Inject
    private Transaktionen transaktionen;


    public void netzMelden(Geisternetz netz, MeldendePerson melder) {
        if (melder != null) {
            personPruefen(melder);
        }
        transaktionen.ausfuehren(() -> {
            netz.setStatus(Status.GEMELDET);
            netz.setBergendePerson(null);
            if (melder != null) {
                personDao.persist(melder);
            }
            netz.setGemeldetVon(melder);
            netzDao.persist(netz);
        });
    }

    /** Bergende Person trägt sich für ein gemeldetes Netz ein. */
    public void bergungUebernehmen(Long netzId, Long bergendeId) {
        transaktionen.ausfuehren(() -> {
            BergendePerson person = bergendeLaden(bergendeId);
            Geisternetz netz = netzLaden(netzId);
            if (netz.istZugeordnet(bergendeId)) {
                throw new GhostNetException("Du bist für Netz Nr. " + netzId + " bereits als bergende Person eingetragen.");
            }
            if (netz.getBergendePerson() != null) {
                throw new GhostNetException("Für Netz Nr. " + netzId + " ist bereits eine andere bergende Person eingetragen.");
            }
            if (netz.getStatus() != Status.GEMELDET) {
                throw new GhostNetException("Nur Netze mit Status \"Gemeldet\" können zur Bergung übernommen werden.");
            }
            netz.setBergendePerson(person);
            netz.setStatus(Status.BERGUNG_BEVORSTEHEND);
        });
    }

    /** Bergende Person gibt ein übernommenes Netz wieder frei. */
    public void bergungAbgeben(Long netzId, Long bergendeId) {
        transaktionen.ausfuehren(() -> {
            bergendeLaden(bergendeId);
            Geisternetz netz = eigenesNetzLaden(netzId, bergendeId);
            netz.setBergendePerson(null);
            netz.setStatus(Status.GEMELDET);
        });
    }

    /** Zugeordnete bergende Person meldet das Netz als geborgen. */
    public void alsGeborgenMelden(Long netzId, Long bergendeId) {
        transaktionen.ausfuehren(() -> {
            bergendeLaden(bergendeId);
            Geisternetz netz = eigenesNetzLaden(netzId, bergendeId);
            netz.setStatus(Status.GEBORGEN);
        });
    }

    /** Eine angemeldete bergende Person meldet ein Netz als verschollen. */
    public void alsVerschollenMeldenDurchBergende(Long netzId, Long bergendeId) {
        transaktionen.ausfuehren(() -> {
            BergendePerson person = bergendeLaden(bergendeId);
            Geisternetz netz = verschollenMeldbaresNetzLaden(netzId);
            netz.setStatus(Status.VERSCHOLLEN);
            netz.setVerschollenGemeldetVon(person);
        });
    }

    /** Eine nicht angemeldete Person meldet ein Netz als verschollen (Name und Telefon Pflicht). */
    public void alsVerschollenMeldenDurchMelder(Long netzId, MeldendePerson melder) {
        if (melder == null) {
            throw new GhostNetException("Netze können nicht anonym als verschollen gemeldet werden.");
        }
        personPruefen(melder);
        transaktionen.ausfuehren(() -> {
            Geisternetz netz = verschollenMeldbaresNetzLaden(netzId);
            personDao.persist(melder);
            netz.setStatus(Status.VERSCHOLLEN);
            netz.setVerschollenGemeldetVon(melder);
        });
    }


    private void personPruefen(MeldendePerson person) {
        if (istLeer(person.getName()) || istLeer(person.getTelefonnummer())) {
            throw new GhostNetException("Bitte Name und Telefonnummer für Rückfragen angeben.");
        }
        person.setName(person.getName().trim());
        person.setTelefonnummer(person.getTelefonnummer().trim());
    }

    private Geisternetz netzLaden(Long netzId) {
        Geisternetz netz = netzId == null ? null : netzDao.findById(netzId);
        if (netz == null) {
            throw new GhostNetException("Das Netz Nr. " + netzId + " gibt es nicht (mehr).");
        }
        return netz;
    }

    private BergendePerson bergendeLaden(Long bergendeId) {
        if (bergendeId == null) {
            throw new GhostNetException("Bitte melde dich zuerst als bergende Person an.");
        }
        BergendePerson person = personDao.findBergendeById(bergendeId);
        if (person == null) {
            throw new GhostNetException("Dein Benutzerkonto wurde nicht gefunden. Bitte melde dich erneut an.");
        }
        return person;
    }

    private Geisternetz eigenesNetzLaden(Long netzId, Long bergendeId) {
        Geisternetz netz = netzLaden(netzId);
        if (!netz.istZugeordnet(bergendeId)) {
            throw new GhostNetException("Netz Nr. " + netzId + " ist nicht dir zur Bergung zugeordnet.");
        }
        if (netz.getStatus() != Status.BERGUNG_BEVORSTEHEND) {
            throw new GhostNetException("Netz Nr. " + netzId + " hat nicht den Status \"Bergung bevorstehend\".");
        }
        return netz;
    }

    private Geisternetz verschollenMeldbaresNetzLaden(Long netzId) {
        Geisternetz netz = netzLaden(netzId);
        if (!netz.isVerschollenMeldbar()) {
            throw new GhostNetException("Netz Nr. " + netzId + " hat den Status \""
                    + netz.getStatus().getBezeichnung() + "\" und kann nicht als verschollen gemeldet werden.");
        }
        return netz;
    }

    private static boolean istLeer(String s) {
        return s == null || s.isBlank();
    }
}
