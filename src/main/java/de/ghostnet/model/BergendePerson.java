package de.ghostnet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("BERGEND")
public class BergendePerson extends Person {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Bitte einen Benutzernamen angeben")
    @Pattern(regexp = "[A-Za-z0-9._-]{3,50}",
             message = "Benutzername: 3 bis 50 Zeichen, nur Buchstaben, Ziffern, Punkt, Binde- und Unterstrich")
    @Column(name = "benutzername", unique = true, length = 50)
    private String benutzername;

    @Column(name = "passwort_hash", length = 255)
    private String passwortHash;

    @OneToMany(mappedBy = "bergendePerson")
    private List<Geisternetz> netze = new ArrayList<>();

    public BergendePerson() {
    }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getPasswortHash() { return passwortHash; }
    public void setPasswortHash(String passwortHash) { this.passwortHash = passwortHash; }

    public List<Geisternetz> getNetze() { return netze; }
    public void setNetze(List<Geisternetz> netze) { this.netze = netze; }
}
