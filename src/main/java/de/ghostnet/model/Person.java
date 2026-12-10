package de.ghostnet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

@Entity
@Table(name = "person")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "typ", length = 20)
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TELEFON_MUSTER = "\\+?[0-9 ()/-]{5,25}";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Bitte einen Namen angeben")
    @Size(max = 100, message = "Der Name darf höchstens 100 Zeichen lang sein")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Bitte eine Telefonnummer für Rückfragen angeben")
    @Pattern(regexp = TELEFON_MUSTER, message = "Bitte eine gültige Telefonnummer angeben (z. B. +49 170 1234567)")
    @Column(name = "telefonnummer", nullable = false, length = 30)
    private String telefonnummer;

    protected Person() {
    }

    protected Person(String name, String telefonnummer) {
        this.name = name;
        this.telefonnummer = telefonnummer;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTelefonnummer() { return telefonnummer; }
    public void setTelefonnummer(String telefonnummer) { this.telefonnummer = telefonnummer; }
}
