package de.ghostnet.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MELDEND")
public class MeldendePerson extends Person {

    private static final long serialVersionUID = 1L;

    public MeldendePerson() {
    }

    public MeldendePerson(String name, String telefonnummer) {
        super(name, telefonnummer);
    }
}
