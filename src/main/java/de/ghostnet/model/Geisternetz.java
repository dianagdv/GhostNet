package de.ghostnet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "geisternetz")
public class Geisternetz implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Breitengrad ist erforderlich")
    @DecimalMin(value = "-90.0", message = "Breitengrad muss zwischen -90 und 90 liegen")
    @DecimalMax(value = "90.0", message = "Breitengrad muss zwischen -90 und 90 liegen")
    @Column(name = "breitengrad", nullable = false)
    private Double breitengrad;

    @NotNull(message = "Längengrad ist erforderlich")
    @DecimalMin(value = "-180.0", message = "Längengrad muss zwischen -180 und 180 liegen")
    @DecimalMax(value = "180.0", message = "Längengrad muss zwischen -180 und 180 liegen")
    @Column(name = "laengengrad", nullable = false)
    private Double laengengrad;

    @NotNull(message = "Geschätzte Größe ist erforderlich")
    @Positive(message = "Die Größe muss größer als 0 sein")
    @Column(name = "groesse_qm", nullable = false)
    private Double geschaetzteGroesse;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private Status status = Status.GEMELDET;

    @Column(name = "gemeldet_am", nullable = false, updatable = false)
    private LocalDateTime gemeldetAm;

    /** Wer das Netz gemeldet hat; null = anonyme Meldung. */
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "gemeldet_von_id")
    private MeldendePerson gemeldetVon;

    /** Höchstens eine bergende Person pro Netz. */
    @ManyToOne
    @JoinColumn(name = "bergende_person_id")
    private BergendePerson bergendePerson;

    /** Wer das Netz als verschollen gemeldet hat (nie anonym). */
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "verschollen_gemeldet_von_id")
    private Person verschollenGemeldetVon;


    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    protected void onCreate() {
        if (gemeldetAm == null) {
            gemeldetAm = LocalDateTime.now();
        }
        if (status == null) {
            status = Status.GEMELDET;
        }
    }


    public boolean isAnonymGemeldet() {
        return gemeldetVon == null;
    }

    /** Netz ist gemeldet und noch keiner bergenden Person zugeordnet. */
    public boolean isBergungMoeglich() {
        return status == Status.GEMELDET && bergendePerson == null;
    }

    public boolean isBergungBevorstehend() {
        return status == Status.BERGUNG_BEVORSTEHEND;
    }

    /** Nur Netze, die noch im Wasser vermutet werden, können verschollen sein. */
    public boolean isVerschollenMeldbar() {
        return status == Status.GEMELDET || status == Status.BERGUNG_BEVORSTEHEND;
    }

    public boolean istZugeordnet(Long bergendeId) {
        return bergendeId != null && bergendePerson != null && bergendeId.equals(bergendePerson.getId());
    }

    /** Standort als lesbarer Text, z. B. "54.32100, 10.12300". */
    @Transient
    public String getStandort() {
        if (breitengrad == null || laengengrad == null) return "";
        return String.format(Locale.ROOT, "%.5f, %.5f", breitengrad, laengengrad);
    }

    // --- Getter & Setter ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getBreitengrad() { return breitengrad; }
    public void setBreitengrad(Double breitengrad) { this.breitengrad = breitengrad; }

    public Double getLaengengrad() { return laengengrad; }
    public void setLaengengrad(Double laengengrad) { this.laengengrad = laengengrad; }

    public Double getGeschaetzteGroesse() { return geschaetzteGroesse; }
    public void setGeschaetzteGroesse(Double geschaetzteGroesse) { this.geschaetzteGroesse = geschaetzteGroesse; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getGemeldetAm() { return gemeldetAm; }
    public void setGemeldetAm(LocalDateTime gemeldetAm) { this.gemeldetAm = gemeldetAm; }

    public MeldendePerson getGemeldetVon() { return gemeldetVon; }
    public void setGemeldetVon(MeldendePerson gemeldetVon) { this.gemeldetVon = gemeldetVon; }

    public BergendePerson getBergendePerson() { return bergendePerson; }
    public void setBergendePerson(BergendePerson bergendePerson) { this.bergendePerson = bergendePerson; }

    public Person getVerschollenGemeldetVon() { return verschollenGemeldetVon; }
    public void setVerschollenGemeldetVon(Person verschollenGemeldetVon) { this.verschollenGemeldetVon = verschollenGemeldetVon; }

    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
}
